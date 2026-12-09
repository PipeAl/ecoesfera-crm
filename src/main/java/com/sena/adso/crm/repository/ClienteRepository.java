
package com.sena.adso.crm.repository;

import com.sena.adso.crm.entidades.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    // Consultar clientes activos
    List<Cliente> findByEstadoTrue();

    // Buscar un cliente activo por su ID
    Optional<Cliente> findByIdClienteAndEstadoTrue(Integer idCliente);

    // Buscar un cliente activo por su documento
    Optional<Cliente> findByDocumentoAndEstadoTrue(String documento);

    // Buscar un cliente por documento sin importar su estado
    Optional<Cliente> findByDocumento(String documento);

    // Verificar cliente mediante documento y correo electrónico
    Optional<Cliente> findByDocumentoAndCorreoIgnoreCase(
            String documento, String correo
    );

    // Buscar cliente por correo electrónico
    Optional<Cliente> findByCorreoIgnoreCase(String correo);

    // Buscar cliente por documento, correo y sin contraseña
    Optional<Cliente> findByDocumentoAndCorreoIgnoreCaseAndPasswordHashIsNull(
            String documento, String correo
    );

    // Verificar si el documento ya está registrado
    boolean existsByDocumento(String documento);

    // Verificar documento duplicado al actualizar
    boolean existsByDocumentoAndIdClienteNot(
            String documento, Integer idCliente
    );

    // Verificar si el correo ya está registrado
    boolean existsByCorreoIgnoreCase(String correo);

    // Verificar correo duplicado al actualizar
    boolean existsByCorreoIgnoreCaseAndIdClienteNot(
            String correo, Integer idCliente
    );
    // Buscar clientes que todavía no tienen contraseña
        List<Cliente> findByPasswordHashIsNull();

// Buscar clientes cuya contraseña está vacía
        List<Cliente> findByPasswordHash(String passwordHash);
}
