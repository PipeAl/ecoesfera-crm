
package com.sena.adso.crm.controller;

import com.sena.adso.crm.dto.OfertaDTO;
import com.sena.adso.crm.entidades.Oferta;
import com.sena.adso.crm.servicio.OfertaServicio;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ofertas")
@CrossOrigin(origins = "*")
public class OfertaControlador {

    private final OfertaServicio ofertaServicio;

    public OfertaControlador(OfertaServicio ofertaServicio) {
        this.ofertaServicio = ofertaServicio;
    }

    // Listar todas las ofertas
    @GetMapping
    public List<OfertaDTO> listarOfertas() {
        return ofertaServicio.listarOfertas();
    }

    // Listar solamente las ofertas vigentes
    @GetMapping("/vigentes")
    public List<OfertaDTO> listarOfertasVigentes() {
        return ofertaServicio.listarOfertasVigentes();
    }

    // Buscar una oferta por su ID
    @GetMapping("/{id}")
    public ResponseEntity<OfertaDTO> buscarOferta(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                ofertaServicio.buscarPorId(id));
    }

    // Registrar una nueva oferta
    @PostMapping
    public ResponseEntity<OfertaDTO> crearOferta(
            @RequestBody Oferta oferta) {

        oferta.setIdOferta(null);

        OfertaDTO guardada =
                ofertaServicio.registrarOferta(oferta);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(guardada);
    }

    // Actualizar una oferta existente
    @PutMapping("/{id}")
    public ResponseEntity<OfertaDTO> actualizarOferta(
            @PathVariable Integer id,
            @RequestBody Oferta datos) {

        OfertaDTO actualizada =
                ofertaServicio.actualizarOferta(id, datos);

        return ResponseEntity.ok(actualizada);
    }

    // Desactivar una oferta
    @DeleteMapping("/{id}")
    public ResponseEntity<OfertaDTO> desactivarOferta(
            @PathVariable Integer id) {

        OfertaDTO desactivada =
                ofertaServicio.desactivarOferta(id);

        return ResponseEntity.ok(desactivada);
    }

    // Manejar errores de validación de ofertas
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> manejarErrorValidacion(
        IllegalArgumentException error) {

    return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(error.getMessage());
    }
}
