package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Domicilio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface DomicilioRepository extends JpaRepository<Domicilio, Long> {

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT CONCAT(calle, ', ', no_exterior, ', ',
            CASE WHEN no_interior IS NULL OR no_interior = '' THEN ''
            ELSE CONCAT(no_interior, ', ') END,
            cp, ', ', estado, ', ', pais)
            FROM fch_luca_general.domicilios where id_empresa = :id
            """, nativeQuery = true)
    String obtenerDomicilio(@Param("id") Long id);
    

}