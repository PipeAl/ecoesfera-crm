package com.sena.adso.crm.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OfertaDTO(
        Integer idOferta,
        Integer idProducto,
        String nombreProducto,
        String imagen,
        BigDecimal precioOriginal,
        BigDecimal porcentajeDescuento,
        BigDecimal precioPromocional,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        Boolean estado
) {
}