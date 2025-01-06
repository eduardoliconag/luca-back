package mx.com.ficachi.fch_luca_back.master.informacionadicional.repositories;

import mx.com.ficachi.fch_luca_back.master.informacionadicional.entities.Archivo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Repository
public interface ArchivoRepository  extends JpaRepository<Archivo, Long > {

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT *
               FROM archivos ORDER BY nombre;
            """, nativeQuery = true)
    Page<Map<String, Object>> obtenerArchivos(Pageable pageable);

}