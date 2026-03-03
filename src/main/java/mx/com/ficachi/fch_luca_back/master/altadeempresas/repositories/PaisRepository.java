package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Pais;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Repository
public interface PaisRepository extends JpaRepository<Pais, Long > {

    @Transactional(readOnly = true)
    @Query(value = """
        SELECT COUNT(*) > 0 FROM fch_recursos.paises p WHERE p.nombre_pais = :nombre
        """, nativeQuery = true)
    int existsNombrePais(@Param("nombre") String nombre);

    /**
     * Consulta para obtener los paises de la BD con un parametro de filtro.
     * @param nombre Filtro para nombre_pais.
     */
    @Transactional(readOnly = true)
    @Query(value = """
            SELECT *
               FROM fch_recursos.paises p
               WHERE LOWER(p.nombre_pais) LIKE CONCAT('%', LOWER(:nombre), '%')
               order by p.nombre_pais
            """, nativeQuery = true)
    Page<Map<String, Object>> obtenerListaPais(@Param("nombre")String nombre, Pageable pageable);

}