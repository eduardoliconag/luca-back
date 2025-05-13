package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.Archivo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Repository
public interface ArchivoRepository  extends JpaRepository<Archivo, Long > {

    /**
     * Nos retorna la lista de archivos que existen en la BD actual.
     */
    @Transactional(readOnly = true)
    @Query(value = """
            SELECT * FROM archivos WHERE ruta LIKE CONCAT('%', 'M05-AD01', '%') ORDER BY nombre;
            """, nativeQuery = true)
    Page<Map<String, Object>> obtenerArchivos(Pageable pageable);

    /**
     * Se encarga de eliminar un archivo por medio del nombre que se le da.
     * @param nombre Nombre del archivo a eliminar.
     */
    @Transactional
    @Modifying
    @Query(value = "DELETE FROM archivos WHERE nombre = :nombre", nativeQuery = true)
    void eliminarArchivoByNombre(@Param("nombre") String nombre);

}