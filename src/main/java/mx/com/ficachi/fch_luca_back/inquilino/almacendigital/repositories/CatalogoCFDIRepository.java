package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.CatalogoCFDI;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface CatalogoCFDIRepository extends JpaRepository<CatalogoCFDI, Long> {

    /**
     * Compara el UUID con todos los registros de la tabla catalogo_cfdi para buscar coincidencias.
     * @param uuid Es el identificador que se usa en la tabla.
     */
    @Transactional(readOnly = true)
    @Query( value = """
            SELECT CASE WHEN COUNT(*) > 0 THEN 3 ELSE 0 END AS resultado FROM catalogo_cfdi WHERE id_catalogo_cfdi = :uuid
            """, nativeQuery = true)
    int existPorUUID(@Param("uuid") String uuid);

    /**
     * Compara el UUID con todos los registros de la tabla catalogo_cfdi para buscar coincidencias, siendo que si encuentra
     *  que ya existe la uuid entonces quiere decir que algun CFDI hijo/relacionado a esté lo creo pero no le creo sus
     *  datos en datos_cfdi_xml, por ende cuando encuentre coincidencias devuelve un 1 (indicando que ahora mismo se le
     *  crearan sus datos).
     * @param uuid Es el identificador que se usa en la tabla.
     */
    @Transactional(readOnly = true)
    @Query( value = """
            SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END AS resultado FROM catalogo_cfdi WHERE id_catalogo_cfdi = :uuid
            """, nativeQuery = true)
    int getEstatusPorExistencia(@Param("uuid") String uuid);

    @Query(value = """
        SELECT id_catalogo_cfdi FROM fch_luca_cdj201230ag6.catalogo_cfdi 
        WHERE id_catalogo_cfdi IN (:uuids)
        """, nativeQuery = true)
    List<String> obtenerUUIDsExistentes(@Param("uuids") List<String> uuids);
}