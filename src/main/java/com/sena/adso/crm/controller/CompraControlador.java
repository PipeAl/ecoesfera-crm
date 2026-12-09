
package com.sena.adso.crm.controller;

import com.sena.adso.crm.dto.CompraDTO;
import com.sena.adso.crm.entidades.Venta;
import com.sena.adso.crm.servicio.CompraServicio;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/compras")
@CrossOrigin(origins = "*")
public class CompraControlador {

    private final CompraServicio compraServicio;

    public CompraControlador(CompraServicio compraServicio) {
        this.compraServicio = compraServicio;
    }

    // Registrar una compra completa
    @PostMapping
    public ResponseEntity<Venta> registrarCompra(
            @RequestBody CompraDTO compraDTO) {

        Venta venta = compraServicio.registrarCompra(compraDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(venta);
    }
}
