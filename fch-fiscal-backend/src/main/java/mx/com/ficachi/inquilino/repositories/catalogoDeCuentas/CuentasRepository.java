package mx.com.ficachi.inquilino.repositories.catalogoDeCuentas;

import mx.com.ficachi.inquilino.models.catalogoDeCuentas.Cuentas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Repository
public interface CuentasRepository extends JpaRepository<Cuentas, Long> {
    Cuentas findByNoCuenta(String noCuenta);

    @Transactional
    @Modifying
    @Query(value = """
            UPDATE cuentas c 
                SET c.id_cuenta_acumuladora = :idCuentaAcomuladora 
            WHERE c.id_cuenta = :idCuenta
            """, nativeQuery = true)
    void updateCuentaAcomuladora(@Param ("idCuenta") Integer idCuenta,
                                 @Param ("idCuentaAcomuladora") Integer idCuentaAcomuladora);

    @Transactional
    @Modifying
    @Query(value = """
                    update cuentas c
                    set c.naturaleza = :naturaleza,
                    c.descripcion = :descripcion,
                    c.tipo_moneda = :tipoMoneda,
                    c.estatus = :estatus
                    where c.no_cuenta = :noCuenta
            """,nativeQuery = true)
    void updateCuenta (@Param("noCuenta") String noCuenta,
                       @Param("naturaleza")String naturaleza,
                       @Param("descripcion") String descripcion,
                       @Param("tipoMoneda") String tipoMoneda,
                       @Param("estatus") Integer estatus);

    @Transactional
    @Modifying
    @Query(value = """
            WITH RECURSIVE CuentasDescendientes AS (
                        SELECT id_cuenta
                        FROM cuentas
                        WHERE id_cuenta = :idCuenta
                        UNION ALL
                        SELECT c.id_cuenta
                        FROM cuentas c
                        INNER JOIN CuentasDescendientes cd ON c.id_cuenta_acumuladora = cd.id_cuenta
                    )
                    UPDATE cuentas
                    SET naturaleza = :naturaleza
                    WHERE id_cuenta IN (SELECT id_cuenta FROM CuentasDescendientes)
            """, nativeQuery = true)
    void actualizarNaturalezaHeredada(@Param("idCuenta") Integer idCuenta, @Param("naturaleza") String naturaleza);

    @Transactional
    @Modifying
    @Query(value = """
            UPDATE cuentas SET naturaleza = :naturaleza 
            WHERE id_cuenta = :idCuenta
            """, nativeQuery = true)
    void actualizarNaturaleza(@Param("idCuenta") Integer idCuenta, @Param("naturaleza") String naturaleza);
}
