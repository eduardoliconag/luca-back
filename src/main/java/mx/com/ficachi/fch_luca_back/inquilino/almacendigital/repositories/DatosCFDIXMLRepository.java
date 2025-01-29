package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DatosCFDIXML;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface DatosCFDIXMLRepository extends JpaRepository<DatosCFDIXML, Long> {

    /**
     * Compara el UUID con todos los registros de la tabla datos_cfdi_xml para buscar coincidencias.
     * @param uuid Es el identificador que se usa en la tabla.
     */
    @Transactional(readOnly = true)
    @Query( value = """
            SELECT CASE WHEN COUNT(*) > 0 THEN 3 ELSE 0 END AS resultado FROM datos_cfdi_xml WHERE id_catalogo_cfdi = :uuid
            """, nativeQuery = true)
    int existPorUUID(@Param("uuid") String uuid);

    /**
     * Se encarga de actualizar el valor de las columnas estatus por medio del UUID dado.
     * @param uuid Identificador del CFDI a modificar.
     * @param estatus Estatus a asignar.
     */
    @Modifying
    @Transactional
    @Query (value = """
			UPDATE datos_cfdi_xml SET estatus_sat = :estatus, estatus = :estatus WHERE id_catalogo_cfdi = :uuid;
			""", nativeQuery = true)
    void actualizarEstatusSistemaANDSAT (@Param("uuid") String uuid, @Param ("estatus") int estatus);

}