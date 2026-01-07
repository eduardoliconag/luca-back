package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.ClavesProductosServicios;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface ClavesProductosServiciosRepository extends JpaRepository<ClavesProductosServicios, String> {

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT CONCAT(id_claves_productos_servicios, ' - ', descripcion)
            FROM fch_luca_general.claves_productos_servicios 
            WHERE id_claves_productos_servicios = :clave
            """, nativeQuery = true)
    String obtenerClaveDescripcion(@Param("clave") String clave);
}
