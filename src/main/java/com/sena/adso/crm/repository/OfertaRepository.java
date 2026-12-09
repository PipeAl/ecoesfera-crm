
package com.sena.adso.crm.repository;

import com.sena.adso.crm.entidades.Oferta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OfertaRepository extends JpaRepository<Oferta, Integer> {

    List<Oferta> findAllByOrderByIdOfertaDesc();

    List<Oferta> findByProducto_IdProducto(Integer idProducto);

    // Buscar una oferta activa de un producto.
    // Este método también es utilizado por VentaServicio.
    Optional<Oferta> findByProducto_IdProductoAndEstadoTrue(
            Integer idProducto
    );

    // Consultar ofertas vigentes para la tienda.
    List<Oferta> findByEstadoTrueAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
            LocalDate fechaInicio,
            LocalDate fechaFin
    );

    // Comprobar si existe otra oferta activa con fechas cruzadas.
    boolean existsByProducto_IdProductoAndEstadoTrueAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
            Integer idProducto,
            LocalDate fechaFin,
            LocalDate fechaInicio
    );

    // Comprobar fechas cruzadas excluyendo la oferta que se está editando.
    boolean existsByProducto_IdProductoAndEstadoTrueAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqualAndIdOfertaNot(
            Integer idProducto,
            LocalDate fechaFin,
            LocalDate fechaInicio,
            Integer idOferta
    );
}
