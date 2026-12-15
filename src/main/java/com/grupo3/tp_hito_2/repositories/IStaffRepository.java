package com.grupo3.tp_hito_2.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.grupo3.tp_hito_2.entities.Staff;

@Repository("staffRepository")
public interface IStaffRepository extends JpaRepository<Staff, Long> {

    Optional<Staff> findByDni(int dni);

    List<Staff> findByUnidadDeVenta_IdUnidadDeVenta(Long idUnidadDeVenta);

    Optional<Staff> findByUser_Username(String username);

    // Solo personal activo (no dado de baja lógicamente)
    List<Staff> findByUnidadDeVenta_IdUnidadDeVentaAndActivoTrue(Long idUnidadDeVenta);

    //--------------------------GET END POINT HITO 3 (empleados)--------------------------------
    // Filtros opcionales sobre atributos comunes a todo el Staff. Los de Cocinero/Cajero se aplican en el service.
    @Query("""
        SELECT s FROM Staff s
        LEFT JOIN s.unidadDeVenta u
        LEFT JOIN u.festival f
        WHERE (:festivalId IS NULL OR f.idFestival = :festivalId)
          AND (:unidadId IS NULL OR u.idUnidadDeVenta = :unidadId)
          AND (:nombre IS NULL OR LOWER(s.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
          AND (:apellido IS NULL OR LOWER(s.apellido) LIKE LOWER(CONCAT('%', :apellido, '%')))
          AND (:activo IS NULL OR s.activo = :activo)
        ORDER BY s.apellido, s.nombre
        """)
    List<Staff> filtrar(@Param("festivalId") Long festivalId, @Param("unidadId") Long unidadId,
                        @Param("nombre") String nombre, @Param("apellido") String apellido,
                        @Param("activo") Boolean activo);
}
