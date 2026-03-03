package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.JerarquiaCFDI;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface JerarquiaCFDIRepository extends JpaRepository<JerarquiaCFDI, Long> {

    /**
     * Compara el UUID con todos los registros de la tabla jerarquia_cfdi para verificar si tiene una relación y si
     *  esta misma es de tipo '04' (Cancalada).
     * @param uuid Es el identificador que se usa en la tabla.
     * @return <li>0 - No cuenta con relación o está no es de tipo 04.</li>
     *         <li>1 - La relación que tiene es de tipo 04.</li>
     */
    @Transactional(readOnly = true)
    @Query( value = """
            SELECT CASE WHEN COUNT(*) > 0 THEN 0 ELSE 1 END AS resultado FROM jerarquia_cfdi WHERE 
                id_catalogo_cfdi_superior = :uuid AND id_tipo_relacion_cfdi = '04'
            """, nativeQuery = true)
    int validarRelacionPorUUID(@Param("uuid") String uuid);



    @Query(value = "SELECT j.* FROM jerarquia_cfdi j " +
            "INNER JOIN catalogo_cfdi padre ON j.id_catalogo_cfdi_superior = padre.id_catalogo_cfdi " +
            "INNER JOIN catalogo_cfdi hijo ON j.id_catalogo_cfdi = hijo.id_catalogo_cfdi " +
            "WHERE padre.id_catalogo_cfdi = :uuidOrigen AND hijo.id_catalogo_cfdi = :uuidDestino",
            nativeQuery = true)
    Optional<JerarquiaCFDI> findByUuidOrigenAndUuidRelacion(
            @Param("uuidOrigen") String uuidOrigen,
            @Param("uuidDestino") String uuidDestino
    );

}