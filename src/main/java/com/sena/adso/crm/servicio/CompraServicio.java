
package com.sena.adso.crm.servicio;

import com.sena.adso.crm.dto.CompraDTO;
import com.sena.adso.crm.dto.VentaDTO;
import com.sena.adso.crm.entidades.Cliente;
import com.sena.adso.crm.entidades.Venta;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


@Service
public class CompraServicio {

    private final ClienteServicio clienteServicio;
    private final VentaServicio ventaServicio;

    public CompraServicio(
            ClienteServicio clienteServicio,
            VentaServicio ventaServicio) {

        this.clienteServicio = clienteServicio;
        this.ventaServicio = ventaServicio;
    }

    // Registrar una compra completa
    @Transactional
    public Venta registrarCompra(CompraDTO compraDTO) {

        if (compraDTO == null || compraDTO.getCliente() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe ingresar los datos del comprador"
            );
        }

        Cliente datosCliente = compraDTO.getCliente();

        if (datosCliente.getDocumento() == null ||
                datosCliente.getDocumento().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El documento del comprador es obligatorio"
            );
        }

        // Buscar cliente por documento, activo o inactivo
    Cliente cliente = clienteServicio.buscarClientePorDocumento(
        datosCliente.getDocumento()
    );

    // Registrar o reactivar cliente según su estado
    if (cliente == null) {

    cliente = clienteServicio.guardarCliente(datosCliente);

    } 
    else if (Boolean.FALSE.equals(cliente.getEstado())) {

    cliente = clienteServicio.reactivarClientePorCompra(
            cliente,
            datosCliente
    );
    }

        // Preparar información de la venta
        VentaDTO ventaDTO = new VentaDTO();

        ventaDTO.setIdCliente(cliente.getIdCliente());
        ventaDTO.setDetalles(compraDTO.getDetalles());

        // Registrar venta y descontar inventario
        return ventaServicio.registrarCompraConOfertas(ventaDTO);
    }
}
