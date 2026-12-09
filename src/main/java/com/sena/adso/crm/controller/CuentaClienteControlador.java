
package com.sena.adso.crm.controller;

import com.sena.adso.crm.dto.ActivarCuentaDTO;
import com.sena.adso.crm.dto.ActualizarPerfilDTO;
import com.sena.adso.crm.dto.ClienteSesionDTO;
import com.sena.adso.crm.dto.LoginClienteDTO;
import com.sena.adso.crm.dto.RegistroClienteDTO;
import com.sena.adso.crm.servicio.CuentaClienteServicio;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cuenta")
public class CuentaClienteControlador {

    private final CuentaClienteServicio cuentaClienteServicio;

    public CuentaClienteControlador(
            CuentaClienteServicio cuentaClienteServicio) {

        this.cuentaClienteServicio = cuentaClienteServicio;
    }

    // Registrar un cliente nuevo desde la tienda
    @PostMapping("/registro")
    public ResponseEntity<ClienteSesionDTO> registrarCliente(
            @RequestBody RegistroClienteDTO datos,
            HttpServletRequest request) {

        ClienteSesionDTO cliente =
                cuentaClienteServicio.registrarCliente(datos);

        iniciarSesionEnServidor(request, cliente);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cliente);
    }

    // Activar cuenta de un cliente existente
    @PostMapping("/activar")
    public ResponseEntity<ClienteSesionDTO> activarCuenta(
            @RequestBody ActivarCuentaDTO datos,
            HttpServletRequest request) {

        ClienteSesionDTO cliente =
                cuentaClienteServicio.activarCuenta(datos);

        iniciarSesionEnServidor(request, cliente);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cliente);
    }

    // Iniciar sesión
    @PostMapping("/login")
    public ResponseEntity<ClienteSesionDTO> iniciarSesion(
            @RequestBody LoginClienteDTO datos,
            HttpServletRequest request) {

        ClienteSesionDTO cliente =
                cuentaClienteServicio.iniciarSesion(datos);

        iniciarSesionEnServidor(request, cliente);

        return ResponseEntity.ok(cliente);
    }

    // Recuperar contraseña
    @PostMapping("/recuperar-password")
    public ResponseEntity<Void> recuperarPassword(
            @RequestBody RecuperarPasswordDTO datos) {

        if (datos == null) {
            return ResponseEntity.badRequest().build();
        }

        cuentaClienteServicio.restablecerPassword(
                datos.documento(),
                datos.correo(),
                datos.nuevaPassword()
        );

        return ResponseEntity.noContent().build();
    }

    // DTO para recibir los datos de recuperación
    public record RecuperarPasswordDTO(
            String documento,
            String correo,
            String nuevaPassword
    ) {}

    // Actualizar perfil del cliente autenticado
    @PutMapping("/perfil")
    public ResponseEntity<ClienteSesionDTO> actualizarPerfil(
            @RequestBody ActualizarPerfilDTO datos,
            HttpSession session) {

        ClienteSesionDTO clienteSesion =
                (ClienteSesionDTO) session.getAttribute("clienteSesion");

        if (clienteSesion == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        ClienteSesionDTO clienteActualizado =
                cuentaClienteServicio.actualizarPerfil(
                        clienteSesion.getIdCliente(),
                        datos
                );

        // Actualizar los datos almacenados en la sesión
        session.setAttribute("clienteSesion", clienteActualizado);

        return ResponseEntity.ok(clienteActualizado);
    }

    // Consultar sesión actual
    @GetMapping("/sesion")
    public ResponseEntity<ClienteSesionDTO> consultarSesion(
            HttpSession session) {

        ClienteSesionDTO cliente =
                (ClienteSesionDTO) session.getAttribute("clienteSesion");

        if (cliente == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        return ResponseEntity.ok(cliente);
    }

    // Cerrar sesión
    @PostMapping("/logout")
    public ResponseEntity<Void> cerrarSesion(
            HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return ResponseEntity.noContent().build();
    }

    // Crear sesión autenticada en el servidor
    private void iniciarSesionEnServidor(
            HttpServletRequest request,
            ClienteSesionDTO cliente) {

        HttpSession sesionAnterior = request.getSession(false);

        if (sesionAnterior != null) {
            sesionAnterior.invalidate();
        }

        HttpSession nuevaSesion = request.getSession(true);

        nuevaSesion.setAttribute("clienteSesion", cliente);
    }
}
