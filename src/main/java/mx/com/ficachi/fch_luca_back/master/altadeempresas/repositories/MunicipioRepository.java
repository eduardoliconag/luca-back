package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Municipio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Repository
public interface MunicipioRepository extends JpaRepository<Municipio, Long> {

    public Municipio findByIdMunicipio( Long idMunicipio );

    /**
     * Consulta para obtener los municipios de la BD con 2 parametros de filtro.
     * @param id Filtro del identificador del estado al que pertenecen.
     * @param nombre Filtro para nombre_municipio.
     */
    @Transactional(readOnly = true)
    @Query(value = """
            
            SELECT DISTINCT m.id_municipio, m.nombre_municipio
            FROM fch_recursos.municipios m
            LEFT JOIN fch_recursos.acentamientos a ON m.id_municipio = a.id_municipio
            WHERE a.id_estado = :id AND LOWER(m.nombre_municipio) LIKE CONCAT('%', LOWER(:nombre), '%')
            GROUP BY m.id_municipio, m.nombre_municipio, a.id_estado
            ORDER BY m.nombre_municipio;  
            """, nativeQuery = true)
    Page<Map<String, Object>> obtenerListaMunicipio(@Param("id")Long id, @Param("nombre")String nombre, Pageable pageable);

}