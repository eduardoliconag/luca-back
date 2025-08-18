package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Acentamiento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Repository
public interface AcentamientoRepository extends JpaRepository<Acentamiento, Long> {

    /**
     * Consulta para obtener los acentamientos de la BD con 4 parametros de filtro.
     * @param idEst Filtro del identificador del estado al que pertenecen.
     * @param idMun Filtro del identificador del municipio al que pertenecen.
     * @param idCiu Filtro del identificador de la ciduad a la que pertenecen.
     * @param nombre Filtro para nombre_acentamiento.
     */
    @Transactional(readOnly = true)
    @Query(value = """
            
            SELECT a.id_acentamiento, a.nombre_acentamiento, a.tipo_acentamiento, cp.codigo_postal, c.id_ciudad, c.nombre_ciudad
            FROM fch_recursos.acentamientos a
            LEFT JOIN fch_recursos.codigos_postales cp ON a.id_codigo_postal = cp.id_codigo_postal
            LEFT JOIN fch_recursos.ciudades c On c.id_ciudad = a.id_ciudad
            WHERE (:idEst is null or a.id_estado = :idEst)
            AND (:idMun is null or a.id_municipio = :idMun)
            AND (:idCiu is null or a.id_ciudad = :idCiu)
            AND LOWER(a.nombre_acentamiento) LIKE CONCAT('%', LOWER(:nombre), '%')
            ORDER BY a.nombre_acentamiento
            """, nativeQuery = true)
    Page<Map<String, Object>> obtenerListaAcentamiento(@Param("idEst")Integer idEst, @Param("idMun")Integer idMun,
                                                       @Param("idCiu")Integer idCiu, @Param("nombre")String nombre,
                                                       Pageable pageable);

}