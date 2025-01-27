package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.CatalogoCFDI;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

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

}