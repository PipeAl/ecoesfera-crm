
package com.sena.adso.crm.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class HistorialCompraDTO {

    private Integer idVenta;
    private LocalDateTime fecha;
    private BigDecimal total;
    private List<DetalleHistorialDTO> detalles;

    public HistorialCompraDTO() {
    }

    public Integer getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(Integer idVenta) {
        this.idVenta = idVenta;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<DetalleHistorialDTO> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleHistorialDTO> detalles) {
        this.detalles = detalles;
    }
}
