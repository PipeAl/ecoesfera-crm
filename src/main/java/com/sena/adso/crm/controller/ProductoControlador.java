
package com.sena.adso.crm.controller;

import com.sena.adso.crm.entidades.Producto;
import com.sena.adso.crm.servicio.ProductoServicio;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoControlador {

    private final ProductoServicio productoServicio;

    // Carpeta donde se almacenarán las imágenes
    private final Path carpetaImagenes =
            Paths.get("src/main/resources/static/img").toAbsolutePath().normalize();

    public ProductoControlador(ProductoServicio productoServicio) {
        this.productoServicio = productoServicio;
    }

    @GetMapping
    public java.util.List<Producto> listarProductos() {
        return productoServicio.listarProductos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> buscarProducto(@PathVariable Integer id) {
        Producto producto = productoServicio.buscarProducto(id);

        if (producto == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(producto);
    }

    // REGISTRAR PRODUCTO
    @PostMapping
    public ResponseEntity<Producto> crearProducto(@RequestBody Producto producto) {
        producto.setIdProducto(null);

        Producto guardado = productoServicio.guardarProducto(producto);

        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    // ACTUALIZAR PRODUCTO
    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizarProducto(
            @PathVariable Integer id,
            @RequestBody Producto datos) {

        Producto actualizado = productoServicio.actualizarProducto(id, datos);

        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(actualizado);
    }

    // SUBIR IMAGEN DESDE EL EXPLORADOR DE ARCHIVOS
    @PostMapping("/imagen")
    public ResponseEntity<Map<String, String>> subirImagen(
            @RequestParam("archivo") MultipartFile archivo) {

        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes seleccionar una imagen."
            );
        }

        if (archivo.getSize() > 5 * 1024 * 1024) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La imagen no puede superar los 5 MB."
            );
        }

        String nombreOriginal = archivo.getOriginalFilename();

        if (nombreOriginal == null || nombreOriginal.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El archivo seleccionado no tiene un nombre válido."
            );
        }

        String extension = "";

        int punto = nombreOriginal.lastIndexOf('.');

        if (punto >= 0) {
            extension = nombreOriginal.substring(punto).toLowerCase(Locale.ROOT);
        }

        if (!extension.matches("\\.(jpg|jpeg|png|webp)")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Formato no permitido. Usa JPG, JPEG, PNG o WEBP."
            );
        }

        String tipo = archivo.getContentType();

        if (tipo == null || !tipo.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El archivo seleccionado no parece ser una imagen."
            );
        }

        // Nombre único para evitar sobrescribir imágenes
        String nuevoNombre = UUID.randomUUID() + extension;

        try {
            Files.createDirectories(carpetaImagenes);

            Path destino = carpetaImagenes.resolve(nuevoNombre).normalize();

            if (!destino.startsWith(carpetaImagenes)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Nombre de archivo no válido."
                );
            }

            archivo.transferTo(destino);

            return ResponseEntity.ok(
                    Map.of("nombreArchivo", nuevoNombre)
            );

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No fue posible guardar la imagen.",
                    e
            );
        }
    }

    // ACTUALIZAR ÚNICAMENTE EL STOCK
    @PatchMapping("/{id}/stock")
    public ResponseEntity<?> actualizarStock(
            @PathVariable Integer id,
            @RequestBody Map<String, Integer> datos) {

        Integer nuevoStock = datos.get("stock");

        Producto actualizado =
                productoServicio.actualizarStock(id, nuevoStock);

        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(actualizado);
    }

    // ELIMINACIÓN LÓGICA
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Integer id) {

        if (productoServicio.buscarProducto(id) == null) {
            return ResponseEntity.notFound().build();
        }

        productoServicio.eliminarProducto(id);

        return ResponseEntity.noContent().build();
    }
}
