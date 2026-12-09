
package com.sena.adso.crm.servicio;

import com.sena.adso.crm.dto.OfertaDTO;
import com.sena.adso.crm.entidades.Oferta;
import com.sena.adso.crm.entidades.Producto;
import com.sena.adso.crm.repository.OfertaRepository;
import com.sena.adso.crm.repository.ProductoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class OfertaServicio {

    private final OfertaRepository ofertaRepository;
    private final ProductoRepository productoRepository;

    public OfertaServicio(
            OfertaRepository ofertaRepository,
            ProductoRepository productoRepository) {

        this.ofertaRepository = ofertaRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<OfertaDTO> listarOfertas() {
        return ofertaRepository.findAllByOrderByIdOfertaDesc()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public OfertaDTO buscarPorId(Integer id) {
        Oferta oferta = ofertaRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No se encontró la oferta con ID: " + id));

        return convertirDTO(oferta);
    }

    public OfertaDTO registrarOferta(Oferta oferta) {
        validarOferta(oferta);

        Integer idProducto = oferta.getProducto().getIdProducto();

        Producto producto = productoRepository
                .findByIdProductoAndEstadoTrue(idProducto)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El producto no existe o está inactivo."));

        if (Boolean.TRUE.equals(oferta.getEstado())
                && ofertaRepository
                .existsByProducto_IdProductoAndEstadoTrueAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
                        idProducto,
                        oferta.getFechaFin(),
                        oferta.getFechaInicio())) {

            throw new IllegalArgumentException(
                    "El producto ya tiene otra oferta activa durante ese periodo.");
        }

        oferta.setProducto(producto);

        return convertirDTO(ofertaRepository.save(oferta));
    }

    public OfertaDTO actualizarOferta(Integer id, Oferta datos) {
        Oferta ofertaActual = ofertaRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No se encontró la oferta con ID: " + id));

        validarOferta(datos);

        Integer idProducto = datos.getProducto().getIdProducto();

        Producto producto = productoRepository
                .findByIdProductoAndEstadoTrue(idProducto)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El producto no existe o está inactivo."));

        if (Boolean.TRUE.equals(datos.getEstado())
                && ofertaRepository
                .existsByProducto_IdProductoAndEstadoTrueAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqualAndIdOfertaNot(
                        idProducto,
                        datos.getFechaFin(),
                        datos.getFechaInicio(),
                        id)) {

            throw new IllegalArgumentException(
                    "El producto ya tiene otra oferta durante ese periodo.");
        }

        ofertaActual.setProducto(producto);
        ofertaActual.setPorcentajeDescuento(datos.getPorcentajeDescuento());
        ofertaActual.setFechaInicio(datos.getFechaInicio());
        ofertaActual.setFechaFin(datos.getFechaFin());
        ofertaActual.setEstado(datos.getEstado());

        return convertirDTO(ofertaRepository.save(ofertaActual));
    }

    @Transactional(readOnly = true)
    public List<OfertaDTO> listarOfertasVigentes() {
        LocalDate hoy = LocalDate.now();

        return ofertaRepository
                .findByEstadoTrueAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
                        hoy, hoy)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public OfertaDTO desactivarOferta(Integer id) {
        Oferta oferta = ofertaRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No se encontró la oferta con ID: " + id));

        oferta.setEstado(false);

        return convertirDTO(ofertaRepository.save(oferta));
    }

    private OfertaDTO convertirDTO(Oferta oferta) {
        Producto producto = oferta.getProducto();

        BigDecimal descuento = producto.getPrecioVenta()
                .multiply(oferta.getPorcentajeDescuento())
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        BigDecimal precioPromocional = producto.getPrecioVenta()
                .subtract(descuento)
                .setScale(2, RoundingMode.HALF_UP);

        return new OfertaDTO(
                oferta.getIdOferta(),
                producto.getIdProducto(),
                producto.getNombre(),
                producto.getImagen(),
                producto.getPrecioVenta(),
                oferta.getPorcentajeDescuento(),
                precioPromocional,
                oferta.getFechaInicio(),
                oferta.getFechaFin(),
                oferta.getEstado()
        );
    }

    private void validarOferta(Oferta oferta) {

        if (oferta == null) {
            throw new IllegalArgumentException(
                    "Los datos de la oferta son obligatorios.");
        }

        if (oferta.getProducto() == null
                || oferta.getProducto().getIdProducto() == null) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un producto.");
        }

        BigDecimal descuento = oferta.getPorcentajeDescuento();

        if (descuento == null
                || descuento.compareTo(BigDecimal.ZERO) <= 0
                || descuento.compareTo(new BigDecimal("100")) > 0) {

            throw new IllegalArgumentException(
                    "El descuento debe ser mayor que 0 y máximo del 100 %.");
        }

        if (oferta.getFechaInicio() == null
                || oferta.getFechaFin() == null) {

            throw new IllegalArgumentException(
                    "Las fechas de inicio y finalización son obligatorias.");
        }

        if (oferta.getFechaFin().isBefore(oferta.getFechaInicio())) {

            throw new IllegalArgumentException(
                    "La fecha final no puede ser anterior a la fecha inicial.");
        }

        if (oferta.getEstado() == null) {
            throw new IllegalArgumentException(
                    "Debe indicar el estado de la oferta.");
        }
    }
}
