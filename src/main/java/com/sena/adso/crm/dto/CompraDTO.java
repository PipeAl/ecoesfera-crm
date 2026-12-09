
package com.sena.adso.crm.dto;

import com.sena.adso.crm.entidades.Cliente;
import java.util.List;

public class CompraDTO {

    private Cliente cliente;
    private List<DetalleVentaDTO> detalles;

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public List<DetalleVentaDTO> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleVentaDTO> detalles) {
        this.detalles = detalles;
    }
}
