package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.ParteRelacionada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface ParteRelacionadaRepository extends JpaRepository<ParteRelacionada, Long> {

    /**
     * Validamos cuantas partes relacionadas existen con el rfc recibido.
     * @param rfc Cadena que contiene un RFC a validar.
     */
    @Transactional( readOnly = true )
    @Query(value = """
            SELECT COUNT(*) FROM partes_relacionadas WHERE rfc = :rfc
            """,nativeQuery = true )
    int existsPorRFC(String rfc);

    /**
     * Validamos cuantas partes relacionadas existen con la razon social recibida.
     * @param rSocial Cadena que contiene la razon social a validar.
     */
    @Transactional( readOnly = true )
    @Query(value = """
            SELECT COUNT(*) FROM partes_relacionadas WHERE razon_social = :rSocial
            """,nativeQuery = true )
    int existsPorRS(String rSocial);
}