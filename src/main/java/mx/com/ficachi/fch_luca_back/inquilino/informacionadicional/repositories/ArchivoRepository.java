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


    @Transactional(readOnly = true)
    @Query(value = """
            SELECT id_archivo FROM archivos WHERE nombre LIKE CONCAT('%',  :nombre , '%') LIMIT 1
            """, nativeQuery = true)
    Integer archivoExistente(@Param("nombre") String nombre);

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT Concat(ruta, nombre) FROM fch_luca_cdj201230ag6.archivos where id_archivo = :id
            """, nativeQuery = true)
    String obtenerRutaArchivo(@Param("id") Integer id);

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT Concat(ruta, nombre) FROM fch_luca_cdj201230ag6.archivos where nombre = :nombre LIMIT 1
            """, nativeQuery = true)
    String obtenerRutaArchivoPorNombre(@Param("nombre") String nombre);

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT Concat(ruta, nombre) FROM archivos a
            join datos_cfdi_xml dcx ON a.nombre = CONCAT(dcx.id_catalogo_cfdi, '.xml')
            join detalles_xml dx ON dx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
            where dcx.id_dato_cfdi_xml = :id
            LIMIT 1
            """, nativeQuery = true)
    String obtenerRutaArchivoPorDatoCFDIXML(@Param("id") Integer id);
}