package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.TipoRegimen;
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
                *
            FROM
                tipos_regimenes
            WHERE
                tipo = 2 OR tipo = 3
            ORDER BY nombre_tipo LIKE '%:busqueda';
            """, nativeQuery = true)
    public List<Map<String, Object>> buscarFisica(@Param("busqueda") String busqueda);

    @Query(value = """
            SELECT
                *
            FROM
                tipos_regimenes
            WHERE
                tipo = 2 OR tipo = 3
            ORDER BY nombre_tipo LIKE '%:busqueda';
            """, nativeQuery = true)
    public List<Map<String, Object>> buscarMoral(@Param("busqueda") String busqueda);


}
