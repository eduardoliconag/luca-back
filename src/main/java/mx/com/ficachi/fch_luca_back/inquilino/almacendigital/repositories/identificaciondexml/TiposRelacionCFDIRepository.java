package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.TiposRelacionCFDI;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface TiposRelacionCFDIRepository extends JpaRepository<TiposRelacionCFDI, String> {

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT concat(id_tipo_relacion_cfdi, ' - ', descripcion)
            FROM fch_luca_general.tipos_relacion_cfdi
            WHERE id_tipo_relacion_cfdi = :id
            """, nativeQuery = true)
    String obtenerTipoRelacion(@Param("id") String id);
}
