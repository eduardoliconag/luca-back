package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Estado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Repository
public interface EstadoRepository extends JpaRepository<Estado, Long> {

    public Estado findByIdEstado( Long idEstado );

    /**
     * Consulta para obtener lso estados de la BD con un parametro de filtro.
     * @param nombre - Filtro para nombre_estado.
     */
    @Transactional(readOnly = true)
    @Query(value = """
            SELECT *
               FROM fch_recursos.estados e
               WHERE LOWER(e.nombre_estado) LIKE CONCAT('%', LOWER(:nombre), '%');    
            """, nativeQuery = true)
    Page<Map<String, Object>> obtenerListaEstado(@Param("nombre")String nombre, Pageable pageable);

}