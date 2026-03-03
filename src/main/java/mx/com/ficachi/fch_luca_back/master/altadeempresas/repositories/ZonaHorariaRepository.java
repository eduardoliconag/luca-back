package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.ZonaHoraria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Repository
public interface ZonaHorariaRepository extends JpaRepository<ZonaHoraria, Long> {

    /**
     * Se encarga de extraer todas las zonas horarias existentes de manera paginada y filtrada por el nombre.
     * @param nombre Cadena que funje como filtro.
     */
    @Transactional(readOnly = true)
    @Query(value = """
            SELECT * FROM fch_recursos.zonas_horarias WHERE nombre LIKE '%America%'
            AND (:nombre IS NULL OR LOWER(nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
            ORDER BY nombre;
            """, nativeQuery = true)
    Page<Map<String, Object>> obtenerZonasPorNombre(@Param("nombre") String nombre, Pageable pageable);

    /**
     * Se encarga de revisar si la cadena ingresada es un elemento existente en la tabla zonas_horarias.
     * @param nombre Cadena que contiene el nombre de la zona horaria a validar.
     */
    @Transactional(readOnly = true)
    @Query(value = """
        SELECT
            COUNT(nombre)
        FROM fch_recursos.zonas_horarias
        WHERE
            nombre = :nombre;
        """, nativeQuery = true)
    int existeZonaHorariaPorNombre(@Param("nombre") String nombre);
}