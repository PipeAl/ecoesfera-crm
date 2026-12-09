
package com.sena.adso.crm.servicio;

import com.sena.adso.crm.dto.VentaDTO;
import com.sena.adso.crm.dto.DetalleVentaDTO;

import com.sena.adso.crm.entidades.Venta;
import com.sena.adso.crm.entidades.DetalleVenta;
import com.sena.adso.crm.entidades.Producto;
import com.sena.adso.crm.entidades.Oferta;
import com.sena.adso.crm.entidades.Cliente;

import com.sena.adso.crm.repository.VentaRepository;
import com.sena.adso.crm.repository.DetalleVentaRepository;
import com.sena.adso.crm.repository.ProductoRepository;
import com.sena.adso.crm.repository.ClienteRepository;
import com.sena.adso.crm.repository.OfertaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

import com.sena.adso.crm.dto.ConsultaHistorialDTO;
import com.sena.adso.crm.dto.HistorialCompraDTO;
import com.sena.adso.crm.dto.DetalleHistorialDTO;

@Service
public class VentaServicio {

    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final OfertaRepository ofertaRepository;

    public VentaServicio(
            VentaRepository ventaRepository,
            DetalleVentaRepository detalleVentaRepository,
            ProductoRepository productoRepository,
            ClienteRepository clienteRepository,
            OfertaRepository ofertaRepository) {

        this.ventaRepository = ventaRepository;
        this.detalleVentaRepository = detalleVentaRepository;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
        this.ofertaRepository = ofertaRepository;
    }

    // Listar todas las ventas
    public List<Venta> listarVentas() {
        return ventaRepository.findAll();
    }

    // Buscar una venta por su ID
    public Venta buscarVenta(Integer id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "La venta no existe"
                ));
    }

    // Consultar las ventas de un cliente
    public List<Venta> listarVentasPorCliente(Integer idCliente) {
        return ventaRepository.findByIdCliente(idCliente);
    }

    // Consultar el historial de compras de un cliente
    public List<HistorialCompraDTO> consultarHistorialCompras(
            ConsultaHistorialDTO consulta) {

        if (consulta == null ||
                consulta.getDocumento() == null ||
                consulta.getDocumento().isBlank() ||
                consulta.getCorreo() == null ||
                consulta.getCorreo().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe ingresar el documento y el correo electrónico"
            );
        }

        Cliente cliente = clienteRepository
                .findByDocumentoAndCorreoIgnoreCase(
                        consulta.getDocumento().trim(),
                        consulta.getCorreo().trim()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró un cliente con esos datos"
                ));

        List<Venta> ventas = ventaRepository.findByIdCliente(
                cliente.getIdCliente()
        );

        List<HistorialCompraDTO> historial = new ArrayList<>();

        for (Venta venta : ventas) {

            HistorialCompraDTO compraDTO = new HistorialCompraDTO();

            compraDTO.setIdVenta(venta.getIdVenta());
            compraDTO.setFecha(venta.getFecha());
            compraDTO.setTotal(venta.getTotal());

            List<DetalleHistorialDTO> detallesDTO = new ArrayList<>();

            List<DetalleVenta> detalles =
                    detalleVentaRepository.findByIdVenta(
                            venta.getIdVenta()
                    );

            for (DetalleVenta detalle : detalles) {

                DetalleHistorialDTO detalleDTO =
                        new DetalleHistorialDTO();

                detalleDTO.setIdProducto(detalle.getIdProducto());
                detalleDTO.setCantidad(detalle.getCantidad());
                detalleDTO.setPrecioUnitario(
                        detalle.getPrecioUnitario()
                );
                detalleDTO.setSubtotal(detalle.getSubtotal());

                productoRepository.findById(detalle.getIdProducto())
                        .ifPresentOrElse(
                                producto -> {
                                    detalleDTO.setNombreProducto(
                                            producto.getNombre()
                                    );
                                    detalleDTO.setImagen(
                                            producto.getImagen()
                                    );
                                },
                                () -> detalleDTO.setNombreProducto(
                                        "Producto no disponible"
                                )
                        );

                detallesDTO.add(detalleDTO);
            }

            compraDTO.setDetalles(detallesDTO);
            historial.add(compraDTO);
        }

        return historial;
    }

    // Registrar una venta administrativa
    // Conserva el cálculo del precio normal
    @Transactional
    public Venta registrarVenta(VentaDTO ventaDTO) {

        if (ventaDTO == null || ventaDTO.getIdCliente() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe seleccionar un cliente"
            );
        }

        if (ventaDTO.getDetalles() == null ||
                ventaDTO.getDetalles().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La venta debe contener al menos un producto"
            );
        }

        if (clienteRepository.findByIdClienteAndEstadoTrue(
                ventaDTO.getIdCliente()).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El cliente no existe o está inactivo"
            );
        }

        return registrarVentaInterna(ventaDTO, false);
    }

    // Registrar una compra de la tienda virtual
    // Aplica automáticamente las ofertas vigentes
    @Transactional
    public Venta registrarCompraConOfertas(VentaDTO ventaDTO) {

        if (ventaDTO == null || ventaDTO.getIdCliente() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe seleccionar un cliente"
            );
        }

        if (ventaDTO.getDetalles() == null ||
                ventaDTO.getDetalles().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La compra debe contener al menos un producto"
            );
        }

        if (clienteRepository.findByIdClienteAndEstadoTrue(
                ventaDTO.getIdCliente()).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El cliente no existe o está inactivo"
            );
        }

        return registrarVentaInterna(ventaDTO, true);
    }

    // Proceso interno compartido de registro
    private Venta registrarVentaInterna(
            VentaDTO ventaDTO,
            boolean aplicarOfertas) {

        Venta venta = new Venta();
        venta.setIdCliente(ventaDTO.getIdCliente());
        venta.setTotal(BigDecimal.ZERO);

        venta = ventaRepository.save(venta);

        BigDecimal total = BigDecimal.ZERO;

        for (DetalleVentaDTO detalleDTO : ventaDTO.getDetalles()) {

            if (detalleDTO == null ||
                    detalleDTO.getIdProducto() == null) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Debe indicar un producto válido"
                );
            }

            if (detalleDTO.getCantidad() == null ||
                    detalleDTO.getCantidad() <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La cantidad debe ser mayor que cero"
                );
            }

            Producto producto = productoRepository
                    .buscarProductoParaVenta(
                            detalleDTO.getIdProducto())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "El producto no existe o está inactivo"
                    ));

            if (producto.getStock() < detalleDTO.getCantidad()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Stock insuficiente para el producto: "
                                + producto.getNombre()
                );
            }

            // Obtener precio original desde la base de datos
            BigDecimal precio = producto.getPrecioVenta();

            // Aplicar oferta únicamente a compras de la tienda
            if (aplicarOfertas) {

                precio = calcularPrecioConOferta(producto, precio);
            }

            // Calcular subtotal
            BigDecimal subtotal = precio.multiply(
                    BigDecimal.valueOf(detalleDTO.getCantidad())
            ).setScale(2, RoundingMode.HALF_UP);

            // Crear detalle de venta
            DetalleVenta detalle = new DetalleVenta();

            detalle.setIdVenta(venta.getIdVenta());
            detalle.setIdProducto(producto.getIdProducto());
            detalle.setCantidad(detalleDTO.getCantidad());
            detalle.setPrecioUnitario(precio);
            detalle.setSubtotal(subtotal);

            detalleVentaRepository.save(detalle);

            // Descontar inventario
            producto.setStock(
                    producto.getStock() - detalleDTO.getCantidad()
            );

            productoRepository.save(producto);

            total = total.add(subtotal);
        }

        venta.setTotal(total);

        return ventaRepository.save(venta);
    }

    // Calcular el precio promocional según la oferta vigente
    private BigDecimal calcularPrecioConOferta(
            Producto producto,
            BigDecimal precioOriginal) {

        LocalDate hoy = LocalDate.now();

        Optional<Oferta> ofertaOpcional = ofertaRepository
                .findByProducto_IdProductoAndEstadoTrue(
                        producto.getIdProducto()
                );

        if (ofertaOpcional.isEmpty()) {
            return precioOriginal;
        }

        Oferta oferta = ofertaOpcional.get();

        // Comprobar vigencia de la oferta
        if (hoy.isBefore(oferta.getFechaInicio()) ||
                hoy.isAfter(oferta.getFechaFin())) {

            return precioOriginal;
        }

        BigDecimal porcentaje = oferta.getPorcentajeDescuento();

        BigDecimal descuento = precioOriginal
                .multiply(porcentaje)
                .divide(
                        new BigDecimal("100"),
                        2,
                        RoundingMode.HALF_UP
                );

        return precioOriginal
                .subtract(descuento)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
