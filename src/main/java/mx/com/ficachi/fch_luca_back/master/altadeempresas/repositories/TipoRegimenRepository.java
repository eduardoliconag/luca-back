package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.TipoRegimen;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Repository
public interface TipoRegimenRepository extends JpaRepository<TipoRegimen, Long > {

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.tipos_regimenes WHERE id_tipo_regimen = :idTipoRegimen
            """,nativeQuery = true )
    public TipoRegimen findPorIdTipoRegimen(Long idTipoRegimen);

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.tipos_regimenes WHERE regimen_fiscal = :regimenFiscal
            """,nativeQuery = true )
    public TipoRegimen findPorRegimenFiscal(String regimenFiscal);


    @Transactional( readOnly = true )
    @Query(value = """
            SELECT
                id_tipo_regimen, concat(regimen_fiscal, ' - ', nombre_tipo) as nombre
            FROM
                fch_luca_general.tipos_regimenes
            WHERE
                tipo = 1 AND CONCAT_WS(' ', regimen_fiscal, LOWER(nombre_tipo)) COLLATE utf8_general_ci LIKE 
                    CONCAT('%', LOWER(:busqueda), '%') AND estatus = 1 
                OR tipo = 3 AND CONCAT_WS(' ', regimen_fiscal, LOWER(nombre_tipo)) COLLATE utf8_general_ci LIKE 
                    CONCAT('%', LOWER(:busqueda), '%') AND estatus = 1
            ORDER BY nombre_tipo
            """, nativeQuery = true)
    Page<Map<String, Object>> buscarFisica(@Param("busqueda") String busqueda, Pageable pageable);

    @Transactional( readOnly = true )
    @Query(value = """
                SELECT
                id_tipo_regimen, concat(regimen_fiscal, ' - ', nombre_tipo) as nombre
            FROM
                fch_luca_general.tipos_regimenes
            WHERE
                tipo = 2 AND CONCAT_WS(' ', regimen_fiscal, LOWER(nombre_tipo)) COLLATE utf8_general_ci LIKE 
                    CONCAT('%', LOWER(:busqueda), '%') AND estatus = 1 
                OR tipo = 3 AND CONCAT_WS(' ', regimen_fiscal, LOWER(nombre_tipo)) COLLATE utf8_general_ci LIKE 
                    CONCAT('%', LOWER(:busqueda), '%') AND estatus = 1
            ORDER BY nombre_tipo
        """,
            nativeQuery = true)
    Page<Map<String, Object>> buscarMoral(@Param("busqueda") String busqueda, Pageable pageable);

    @Transactional( readOnly = true )
    @Query(value = """
        SELECT COUNT(id_tipo_regimen) AS regimenes_encontrados FROM fch_luca_general.tipos_regimenes WHERE id_tipo_regimen = :idTipoRegimen
        """, nativeQuery = true)
    int existeTipoRegimen(@Param("idTipoRegimen") Long idTipoRegimen);


    @Transactional( readOnly = true )
    @Query(value = """
        SELECT id_tipo_regimen FROM fch_luca_general.tipos_regimenes WHERE regimen_fiscal = :regimenFiscal
        """, nativeQuery = true)
    Integer obtenerIdTipoRegimen(Integer regimenFiscal);

    @Transactional( readOnly = true )
    @Query(value = """
            SELECT Concat(regimen_fiscal, ' - ', nombre_tipo) FROM fch_luca_general.tipos_regimenes where regimen_fiscal = :id
            """, nativeQuery = true)
    String obtenerRegimenFiscal(@Param("id") Integer id);
}
