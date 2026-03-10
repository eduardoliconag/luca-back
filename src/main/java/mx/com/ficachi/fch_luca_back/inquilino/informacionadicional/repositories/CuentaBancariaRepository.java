package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CuentaBancaria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

@Repository
public interface CuentaBancariaRepository extends JpaRepository<CuentaBancaria, Long> {

    /**
     * Compara el alias dado con los alias de cada una de las cuentas bancarias existentes en la tabla
     *  cuentas_bancarias y busca coincidencias.
     * @param alias Cadena que se valida para encontrar coincidencias.
     */
    @Transactional(readOnly = true)
    @Query( value = """
            SELECT CASE WHEN COUNT(*) > 0 THEN 3 ELSE 0 END AS resultado FROM cuentas_bancarias WHERE alias = :alias
            """, nativeQuery = true)
    int existPorAlias(@Param("alias") String alias);

    /**
     * Compara el número de la cuenta dado con las cuentas de cada uno de las cuentas bancarias existentes en la tabla
     *  cuentas_bancarias y busca coincidencias.
     * @param cuenta Cadena que se valida para encontrar coincidencias.
     */
    @Transactional(readOnly = true)
    @Query( value = """
            SELECT CASE WHEN COUNT(*) > 0 THEN 3 ELSE 0 END AS resultado FROM cuentas_bancarias WHERE cuenta_bancaria = 
            :cuenta
            """, nativeQuery = true)
    int existPorNCuenta(@Param("cuenta") String cuenta);

    /**
     * Con ayuda de 2 subconsultas obtenermos toda la información necesaria para extraer las cuentas bancarias de
     *  la BD actual.
     * @param fAlias Filtro para alias.
     * @param fBanco Filtro para nombre del banco.
     * @param fCuenta Filtro para el número de cuenta.
     */
    @Transactional(readOnly = true)
    @Query(value = """

            WITH bancosG AS (
                              SELECT
                                  b.id_banco AS id,
                                  b.nombre_banco AS nombre
                              FROM fch_luca_general.bancos b
                          ),
                          bancosEmp AS (
                              SELECT
                                  be.id_banco_empresa AS id,
                                  be.nombre
                              FROM bancos_empresa be
                          )
                          SELECT
                              c.id_cuenta_bancaria AS id,
                              c.alias,
                              CASE
                                  WHEN c.id_banco IS NOT NULL THEN bG.nombre
                                  ELSE bE.nombre
                              END AS banco,
                              c.cuenta_bancaria,
                              CASE
                                  WHEN EXISTS (
                                      SELECT 1
                                      FROM registro_pago rp
                                      WHERE rp.id_cuenta_bancaria = c.id_cuenta_bancaria
                                  ) THEN 1
                                  ELSE 0
                              END AS en_uso
                          
                          FROM cuentas_bancarias c
                          LEFT JOIN bancosG bG ON c.id_banco = bG.id
                          LEFT JOIN bancosEmp bE ON c.id_banco_empresa = bE.id
                          WHERE c.alias LIKE CONCAT('%', :fAlias, '%')
                            AND (
                                  CASE
                                      WHEN c.id_banco IS NOT NULL THEN bG.nombre
                                      ELSE bE.nombre
                                  END
                                ) LIKE CONCAT('%', :fBanco, '%')
                            AND c.cuenta_bancaria LIKE CONCAT('%', :fCuenta, '%')
                          ORDER BY c.alias;
            """, nativeQuery = true)
    Page<Map<String, Object>> obtenerCuentasBan(String fAlias, String fBanco, String fCuenta, Pageable pageable);

    /**
     * Extrae una cuenta bancaria por medio de su id.
     * @param idCuenta Identificador de la cuenta.
     */
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM cuentas_bancarias WHERE id_cuenta_bancaria = :idCuenta
            """,nativeQuery = true )
    Optional<CuentaBancaria> findPorIdCuenta(Long idCuenta);

    /**
     * Eliminar cuenta por medio de su id.
     * @param id Identificador de la cuenta bancaria.
     */
    @Transactional
    @Modifying
    @Query(value = "DELETE FROM cuentas_bancarias WHERE id_cuenta_bancaria = :id", nativeQuery = true)
    void eliminarCuentaBancariaPorId(Long id);

    @Transactional(readOnly = true)
    @Modifying
    @Query(value = """
            SELECT count(*)
            FROM fch_luca_gca950503pt4.registro_pago rp
            where rp.id_cuenta_bancaria = :idCuentaBancaria
            """, nativeQuery = true)
    Long cuentaBancariaEnUso(@Param("idCuenta") Long idCuentaBancaria);
}