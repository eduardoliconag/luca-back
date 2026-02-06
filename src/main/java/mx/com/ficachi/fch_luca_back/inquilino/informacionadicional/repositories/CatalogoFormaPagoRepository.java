package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CatalogoFormaPago;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Repository
public interface CatalogoFormaPagoRepository extends JpaRepository<CatalogoFormaPago, Integer> {

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT id_forma_pago, CONCAT(id_forma_pago, ' - ', descripcion) as clave_descripcion
            FROM fch_luca_general.catalogo_forma_pago
            WHERE id_forma_pago <> '00' -- Excluimos el ID 00
             AND (:filtro IS NULL OR CONCAT(id_forma_pago, ' - ', descripcion) LIKE CONCAT('%', :filtro, '%'))
            """, nativeQuery = true)
    Page<Map<String, Object>> obtenerFormasPago(@Param("filtro") String filtro, Pageable pageable);

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT CONCAT(id_forma_pago, ' - ', descripcion) as clave_descripcion FROM fch_luca_general.catalogo_forma_pago
            WHERE id_forma_pago = :id
            """, nativeQuery = true)
    String obtenerFormaPago(@Param("id") String id);
}