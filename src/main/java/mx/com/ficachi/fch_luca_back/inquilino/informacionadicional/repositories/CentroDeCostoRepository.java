package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CentroDeCosto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Repository
public interface CentroDeCostoRepository  extends JpaRepository<CentroDeCosto, Long > {

    /**
     * Nos retorna la lista de centros de costos que existen en la BD actual.
     */
    @Transactional(readOnly = true)
    @Query(value = """
            SELECT id_centro_de_costo AS id, categoria_superior AS superior, nombre, nivel FROM centros_de_costos;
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

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT
                COUNT(*)
            FROM
                centros_de_costos
            WHERE
                id_centro_de_costo = :id
            """, nativeQuery = true)
    int findPorIdCentroDeCosto(@Param("id") Long id);

}