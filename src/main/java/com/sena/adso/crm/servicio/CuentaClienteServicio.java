
package com.sena.adso.crm.servicio;

import com.sena.adso.crm.dto.ActivarCuentaDTO;
import com.sena.adso.crm.dto.ActualizarPerfilDTO;
import com.sena.adso.crm.dto.ClienteSesionDTO;
import com.sena.adso.crm.dto.LoginClienteDTO;
import com.sena.adso.crm.dto.RegistroClienteDTO;
import com.sena.adso.crm.entidades.Cliente;
import com.sena.adso.crm.repository.ClienteRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CuentaClienteServicio {

    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    public CuentaClienteServicio(
            ClienteRepository clienteRepository,
            PasswordEncoder passwordEncoder) {

        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Registrar un cliente nuevo desde la tienda
    @Transactional
    public ClienteSesionDTO registrarCliente(RegistroClienteDTO datos) {

        if (datos == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Los datos del registro son obligatorios"
            );
        }

        validarPassword(datos.getPassword());

        if (datos.getNombres() == null || datos.getNombres().isBlank()
                || datos.getApellidos() == null || datos.getApellidos().isBlank()
                || datos.getDocumento() == null || datos.getDocumento().isBlank()
                || datos.getCorreo() == null || datos.getCorreo().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nombres, apellidos, documento y correo son obligatorios"
            );
        }

        String documento = datos.getDocumento().trim();
        String correo = datos.getCorreo().trim().toLowerCase();

        validarCorreo(correo);

        if (clienteRepository.existsByDocumento(documento)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un cliente con ese documento"
            );
        }

        if (clienteRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un cliente con ese correo"
            );
        }

        Cliente cliente = new Cliente();

        cliente.setNombres(datos.getNombres().trim());
        cliente.setApellidos(datos.getApellidos().trim());
        cliente.setDocumento(documento);
        cliente.setCorreo(correo);
        cliente.setTelefono(datos.getTelefono());
        cliente.setDireccion(datos.getDireccion());

        cliente.setEstado(true);
        cliente.setBloqueadoPorAdmin(false);

        cliente.setPasswordHash(
                passwordEncoder.encode(datos.getPassword())
        );

        Cliente guardado = clienteRepository.save(cliente);

        return convertirSesion(guardado);
    }

    // Habilitar cuenta de un cliente existente
    @Transactional
    public ClienteSesionDTO activarCuenta(ActivarCuentaDTO datos) {

        validarPassword(datos.getPassword());

        if (datos.getDocumento() == null ||
                datos.getDocumento().isBlank() ||
                datos.getCorreo() == null ||
                datos.getCorreo().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El documento y el correo son obligatorios"
            );
        }

        String documento = datos.getDocumento().trim();
        String correo = datos.getCorreo().trim().toLowerCase();

        Cliente cliente = clienteRepository
                .findByDocumentoAndCorreoIgnoreCase(documento, correo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No encontramos un cliente con esos datos"
                ));

        if (Boolean.FALSE.equals(cliente.getEstado()) ||
                Boolean.TRUE.equals(cliente.getBloqueadoPorAdmin())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No es posible habilitar esta cuenta"
            );
        }

        if (cliente.getPasswordHash() != null &&
                !cliente.getPasswordHash().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este cliente ya tiene una cuenta habilitada"
            );
        }

        cliente.setPasswordHash(
                passwordEncoder.encode(datos.getPassword())
        );

        Cliente guardado = clienteRepository.save(cliente);

        return convertirSesion(guardado);
    }

    // Iniciar sesión
    public ClienteSesionDTO iniciarSesion(LoginClienteDTO datos) {

        if (datos.getCorreo() == null ||
                datos.getCorreo().isBlank() ||
                datos.getPassword() == null ||
                datos.getPassword().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El correo y la contraseña son obligatorios"
            );
        }

        String correo = datos.getCorreo().trim().toLowerCase();

        Cliente cliente = clienteRepository
                .findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Correo o contraseña incorrectos"
                ));

        if (Boolean.FALSE.equals(cliente.getEstado()) ||
                Boolean.TRUE.equals(cliente.getBloqueadoPorAdmin()) ||
                cliente.getPasswordHash() == null ||
                !passwordEncoder.matches(
                        datos.getPassword(),
                        cliente.getPasswordHash()
                )) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Correo o contraseña incorrectos"
            );
        }

        return convertirSesion(cliente);
    }

    // Recuperar contraseña de un cliente
    @Transactional
    public void restablecerPassword(
            String documento,
            String correo,
            String nuevaPassword) {

        if (documento == null || documento.isBlank() ||
                correo == null || correo.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El documento y el correo son obligatorios"
            );
        }

        validarPassword(nuevaPassword);

        String documentoLimpio = documento.trim();
        String correoLimpio = correo.trim().toLowerCase();

        validarCorreo(correoLimpio);

        Cliente cliente = clienteRepository
                .findByDocumentoAndCorreoIgnoreCase(
                        documentoLimpio,
                        correoLimpio
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No encontramos un cliente con esos datos"
                ));

        if (Boolean.FALSE.equals(cliente.getEstado()) ||
                Boolean.TRUE.equals(cliente.getBloqueadoPorAdmin())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No es posible recuperar esta cuenta"
            );
        }

        cliente.setPasswordHash(
                passwordEncoder.encode(nuevaPassword)
        );

        clienteRepository.save(cliente);
    }

    // Actualizar datos personales del perfil
    @Transactional
    public ClienteSesionDTO actualizarPerfil(
            Integer idCliente,
            ActualizarPerfilDTO datos) {

        if (idCliente == null || datos == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Los datos del perfil son obligatorios"
            );
        }

        if (datos.getNombres() == null || datos.getNombres().isBlank()
                || datos.getApellidos() == null || datos.getApellidos().isBlank()
                || datos.getCorreo() == null || datos.getCorreo().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Los nombres, apellidos y correo son obligatorios"
            );
        }

        String nombres = datos.getNombres().trim();
        String apellidos = datos.getApellidos().trim();
        String correo = datos.getCorreo().trim().toLowerCase();

        validarCorreo(correo);

        Cliente cliente = clienteRepository
                .findById(idCliente)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No encontramos el cliente"
                ));

        if (Boolean.FALSE.equals(cliente.getEstado()) ||
                Boolean.TRUE.equals(cliente.getBloqueadoPorAdmin())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No es posible actualizar este perfil"
            );
        }

        if (clienteRepository.existsByCorreoIgnoreCaseAndIdClienteNot(
                correo,
                idCliente
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ese correo electrónico ya está registrado por otro cliente"
            );
        }

        cliente.setNombres(nombres);
        cliente.setApellidos(apellidos);
        cliente.setCorreo(correo);
        cliente.setTelefono(datos.getTelefono());
        cliente.setDireccion(datos.getDireccion());

        Cliente actualizado = clienteRepository.save(cliente);

        return convertirSesion(actualizado);
    }

    // Validar contraseña
    private void validarPassword(String password) {

        if (password == null || password.length() < 8) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener al menos 8 caracteres"
            );
        }
    }

    // Validar formato del correo
    private void validarCorreo(String correo) {

        if (correo == null ||
                !correo.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El formato del correo electrónico no es válido"
            );
        }
    }

    // Convertir entidad en DTO seguro
    private ClienteSesionDTO convertirSesion(Cliente cliente) {

        return new ClienteSesionDTO(
                cliente.getIdCliente(),
                cliente.getNombres(),
                cliente.getApellidos(),
                cliente.getDocumento(),
                cliente.getCorreo(),
                cliente.getTelefono(),
                cliente.getDireccion()
        );
    }
}
