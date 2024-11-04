package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.TipoRegimen;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface TipoRegimenRepository extends JpaRepository<TipoRegimen, Long > {

    public TipoRegimen findByIdTipoRegimen(Long idTipoRegimen);

    @Query(value = """
            SELECT
                id_tipo_regimen,nombre_tipo
            FROM
                tipos_regimenes
            WHERE
                tipo = 1 AND LOWER(nombre_tipo) COLLATE utf8_general_ci LIKE CONCAT('%', LOWER(:busqueda), '%') AND estatus = 1 
                OR tipo = 3 AND LOWER(nombre_tipo) COLLATE utf8_general_ci LIKE CONCAT('%', LOWER(:busqueda), '%') AND estatus = 1
            ORDER BY nombre_tipo 
            """, nativeQuery = true)
    Page<Map<String, Object>> buscarFisica(@Param("busqueda") String busqueda, Pageable pageable);

    @Query(value = """
                SELECT
                id_tipo_regimen,nombre_tipo
            FROM
                tipos_regimenes
            WHERE
                tipo = 2 AND LOWER(nombre_tipo) COLLATE utf8_general_ci LIKE CONCAT('%', LOWER(:busqueda), '%') AND estatus = 1 
                OR tipo = 3 AND LOWER(nombre_tipo) COLLATE utf8_general_ci LIKE CONCAT('%', LOWER(:busqueda), '%') AND estatus = 1
            ORDER BY nombre_tipo 
        """,
            nativeQuery = true)
    Page<Map<String, Object>> buscarMoral(@Param("busqueda") String busqueda, Pageable pageable);


    @Query(value = """
        SELECT COUNT(id_tipo_regimen) AS regimenes_encontrados FROM tipos_regimenes WHERE id_tipo_regimen = :idTipoRegimen
        """, nativeQuery = true)
    int existeTipoRegimen(@Param("idTipoRegimen") Long idTipoRegimen);


}
