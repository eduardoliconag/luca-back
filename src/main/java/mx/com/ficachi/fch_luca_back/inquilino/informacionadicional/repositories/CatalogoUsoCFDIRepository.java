package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CatalogoUsoCFDI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Repository
public interface CatalogoUsoCFDIRepository extends JpaRepository<CatalogoUsoCFDI, Integer> {

    @Transactional
    @Query(value = """
            SELECT id_catalogo_uso_cfdi, CONCAT(id_catalogo_uso_cfdi, ' - ',  descripcion) as clave_descripcion  FROM fch_luca_general.catalogo_uso_cfdi 
            WHERE (:filtro IS NULL OR CONCAT(id_catalogo_uso_cfdi, ' - ',  descripcion) LIKE CONCAT('%', :filtro, '%')) 
            """, nativeQuery = true)
    Page<Map<String, Object>> obtenerUsosCFDI(@Param("filtro") String filtro, Pageable pageable);


    @Transactional
    @Query(value = """
            SELECT CONCAT(id_catalogo_uso_cfdi, ' - ',  descripcion) as clave_descripcion  FROM fch_luca_general.catalogo_uso_cfdi 
            WHERE id_catalogo_uso_cfdi = :filtro 
            """, nativeQuery = true)
    String obtenerUsoCFDI(@Param("filtro") String filtro);
}
