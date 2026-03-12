package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CentroDeCosto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface CentroDeCostoRepository  extends JpaRepository<CentroDeCosto, Long > {

    /**
     * Nos retorna la lista de centros de costos que existen en la BD actual.
     */
    @Transactional(readOnly = true)
    @Query(value = """
            SELECT
            cdc.id_centro_de_costo AS id,
            cdc.categoria_superior AS superior,
            cdc.nombre,
            cdc.nivel,
            CASE
                    WHEN EXISTS (
                        SELECT 1
                        FROM detalles_xml dx1
                        WHERE dx1.id_centro_de_costo = cdc.id_centro_de_costo
                    ) THEN 1
                    ELSE 0
                END AS en_uso
            FROM centros_de_costos cdc
            left join detalles_xml dx on dx.id_centro_de_costo = cdc.id_centro_de_costo
            group by cdc.id_centro_de_costo
            """, nativeQuery = true)
    List<Map<String, Object>> obtenerCentrosDeCostos();

    /**
     * Obtenemos el Centro de Costo por medio de su id.
     */
    @Transactional(readOnly = true)
    @Query(value = """
            SELECT * FROM centros_de_costos WHERE id_centro_de_costo = :id
            """, nativeQuery = true)
    CentroDeCosto findPorId(@Param("id") int id);

    Page<CentroDeCosto> findByNombreStartsWithIgnoreCase(String nombre, Pageable pageable);
    Optional<CentroDeCosto> findByNombreIgnoreCase(String nombre);
    List<CentroDeCosto> findByNombreStartingWithIgnoreCase(String nombre);
    List<CentroDeCosto>  findByNombreContainingIgnoreCase(String nombre);

    @Query(value = """
        WITH RECURSIVE ascendientes AS (
            SELECT * FROM centros_de_costos WHERE id_centro_de_costo IN (:nodeIds)
            UNION ALL
            SELECT c.* FROM centros_de_costos c
            JOIN ascendientes a ON c.id_centro_de_costo = a.categoria_superior
        )
        SELECT id_centro_de_costo AS id, categoria_superior AS superior, nombre, nivel 
        FROM ascendientes;
        """, nativeQuery = true)
    List<Map<String, Object>> obtenerAscendientes(@Param("nodeIds") List<Long> nodeIds);


    @Query(value = """
        WITH RECURSIVE descendientes AS (
            SELECT * FROM centros_de_costos WHERE id_centro_de_costo IN (:nodeIds)
            UNION ALL
            SELECT c.* FROM centros_de_costos cccDetalles
            JOIN descendientes d ON c.categoria_superior = d.id_centro_de_costo
        )
        SELECT id_centro_de_costo AS id, categoria_superior AS superior, nombre, nivel 
        FROM descendientes;
        """, nativeQuery = true)
    List<Map<String, Object>> obtenerDescendientes(@Param("nodeIds") List<Long> nodeIds);

    @Transactional(readOnly = true)
    @Query(value = """
        select distinct(dx.id_centro_de_costo) from detalles_xml dx where dx.id_dato_cfdi_xml = :idDato
    """,nativeQuery = true)
    List<Long> obtenerCentroDeCostosDetalles(@Param("idDato") Long idDato);

    @Transactional(readOnly = true)
    @Query(value = """
                select cc.nombre from centros_de_costos cc where cc.id_centro_de_costo = :cc
                    limit 1
    """,nativeQuery = true)
    String getNameByID(@Param("cc") Long cc);

}