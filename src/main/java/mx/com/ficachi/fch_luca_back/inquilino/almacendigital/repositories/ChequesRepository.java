package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.ConsultaChequesProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Repository
public interface ChequesRepository extends JpaRepository<Cheques, Long> {

    @Transactional(readOnly = true)
    @Query(value = """
            select
            ch.id_cheque as idCheque,
            ch.fecha_expedicion as fechaExpedicion,
            ch.beneficiario,
            CONCAT_WS(' *', alias, SUBSTRING(cuenta_bancaria, 5, 4)) AS cuentaOrigen,
            ch.no_operacion as noOperacion,
            ch.referencia,
            ch.concepto,
            ch.importe
            from cheques ch
            join cuentas_bancarias cb on cb.id_cuenta_bancaria = ch.id_cuenta_bancaria\s
            where (:beneficiario is null or ch.beneficiario like Concat('%',:beneficiario,'%'))
            and (:cuentaOrigen is  null or CONCAT_WS(' *', alias, SUBSTRING(cuenta_bancaria, 5, 4))  like Concat('%',:cuentaOrigen,'%'))
            and (:noOperacion is null or ch.no_operacion  like Concat('%',:noOperacion,'%'))
            and (:referencia is null or ch.referencia  like Concat('%',:referencia,'%'))
            and (:concepto is null or ch.concepto  like Concat('%',:concepto,'%'))
            """, nativeQuery = true)
    Page<ConsultaChequesProjection> obtenerCheques(@Param("beneficiario") String beneficiario,
                                                   @Param("cuentaOrigen") String cuentaOrigen,
                                                   @Param("noOperacion") String noOperacion,
                                                   @Param("referencia") String referencia,
                                                   @Param("concepto") String concepto,
                                                   Pageable pageable);

    @Transactional(readOnly = true)
    @Query(value = """
        SELECT count(*)
        FROM fch_luca_gca950503pt4.cheques ch
        where ch.no_operacion = :noOperacion
        """, nativeQuery = true)
    Long getChequesByIdCheque(@Param("noOperacion") String noOperacion);
}
