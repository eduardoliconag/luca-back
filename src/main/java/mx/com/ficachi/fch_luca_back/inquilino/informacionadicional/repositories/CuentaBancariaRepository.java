package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CuentaBancaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CuentaBancariaRepository extends JpaRepository<CuentaBancaria, Long> {

    /**
     * Compara el alias dado con los alias de cada uno de las cuentas bancarias existentes en la tabla
     *  cuentas_bancarias y busca coincidencias.
     * @param alias Cadena que se valida para encontrar coincidencias.
     */
    @Query( value = """
            SELECT CASE WHEN COUNT(*) > 0 THEN 3 ELSE 0 END AS resultado FROM cuentas_bancarias WHERE alias = :alias
            """, nativeQuery = true)
    int existPorAlias(@Param("alias") String alias);

    /**
     * Compara el número de la cuenta dado con las cuentas de cada uno de las cuentas bancarias existentes en la tabla
     *  cuentas_bancarias y busca coincidencias.
     * @param cuenta Cadena que se valida para encontrar coincidencias.
     */
    @Query( value = """
            SELECT CASE WHEN COUNT(*) > 0 THEN 3 ELSE 0 END AS resultado FROM cuentas_bancarias WHERE cuenta_bancaria = 
            :cuenta
            """, nativeQuery = true)
    int existPorNCuenta(@Param("cuenta") String cuenta);

}