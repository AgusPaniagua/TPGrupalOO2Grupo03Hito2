package com.grupo3.tp_hito_2.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;
import com.grupo3.tp_hito_2.entities.UnidadDeVenta;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository("unidadDeVentaRepository")
public interface IUnidadDeVentaRepository extends JpaRepository<UnidadDeVenta, Long> {

    public abstract Optional<UnidadDeVenta> findByCodigoUnico(String codigoUnico);

    public List<UnidadDeVenta> findByFestival_IdFestival(Long id);

    Optional<UnidadDeVenta> findByResponsableUsername(String userName);

    List<UnidadDeVenta> findByResponsable_Id(Long idUsuario);
    //--------------------------GET END POINT HITO 3--------------------------------
    @Query("""
    SELECT u FROM UnidadDeVenta u
    WHERE (:festivalId IS NULL OR u.festival.idFestival = :festivalId)
        
      AND (:nombre IS NULL OR LOWER(u.nombreComercial) LIKE LOWER(CONCAT('%', :nombre, '%')))
      AND (:superficieMin IS NULL OR u.superficie >= :superficieMin)
      AND (:superficieMax IS NULL OR u.superficie <= :superficieMax)
          """)
    List<UnidadDeVenta> filtrar(@Param("festivalId") Long festivalId,@Param("nombre") String nombre,
                                @Param("superficieMin") Double superficieMin, @Param("superficieMax") Double superficieMax);
}
