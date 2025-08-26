package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Ciudad;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Repository
public interface CiudadRepository extends JpaRepository<Ciudad, Long>{

    /**
     * Consulta para obtener las ciudades de la BD con 3 parametros de filtro.
     * @param idEst Filtro del identificador del estado al que pertenecen.
     * @param idMun Filtro del identificador del municipio al que pertenecen.
     * @param nombre Filtro para nombre_ciudad.
     */
    @Transactional(readOnly = true)
    @Query(value = """
            
            SELECT a.id_ciudad, c.nombre_ciudad
            FROM fch_recursos.municipios m
            LEFT JOIN fch_recursos.acentamientos a ON m.id_municipio = a.id_municipio
            LEFT JOIN fch_recursos.ciudades c ON a.id_ciudad = c.id_ciudad
            where (:idEst is null or a.id_estado = :idEst)
            and (:idMun is null or a.id_municipio = :idMun)
            AND LENGTH(c.nombre_ciudad) > 0
            and (:nombre is null or LOWER(c.nombre_ciudad) LIKE CONCAT('%', LOWER(:nombre), '%'))
            GROUP BY a.id_ciudad, c.nombre_ciudad
            """, nativeQuery = true)
    Page<Map<String, Object>> obtenerListaCiudad(@Param("idEst") Integer idEst, @Param("idMun") Integer idMun,
                                                 @Param("nombre")String nombre, Pageable pageable);


}