package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.ConsultaChequesProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface ChequesRepository extends JpaRepository<Cheques, Long> {

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT
                ch.id_cheque AS idCheque,
                ch.estatus AS estatus,
                ch.fecha_expedicion AS fechaExpedicion,
                ch.beneficiario,
                CONCAT_WS(' *', cb.alias, SUBSTRING(cb.cuenta_bancaria, 5, 4)) AS cuentaOrigen,
                ch.no_operacion AS noOperacion,
                ch.referencia,
                ch.concepto,
                ch.importe,
                IFNULL(SUM(dc.monto_cfdi_xml),0) + IFNULL(SUM(a.importe),0) AS vinculado,
                ch.importe - (IFNULL(SUM(dc.monto_cfdi_xml),0) + IFNULL(SUM(a.importe),0)) AS pendVincular
            FROM cheques ch
                JOIN cuentas_bancarias cb ON cb.id_cuenta_bancaria = ch.id_cuenta_bancaria
                LEFT JOIN detalles_cheques dc ON dc.id_cheque = ch.id_cheque
                LEFT JOIN abonos a ON a.id_abono = dc.id_abono
            WHERE (:beneficiario IS NULL OR ch.beneficiario LIKE Concat('%',:beneficiario,'%'))
                AND (:cuentaOrigen IS NULL OR CONCAT_WS(' *', cb.alias, SUBSTRING(cb.cuenta_bancaria, 5, 4)) LIKE Concat('%',:cuentaOrigen,'%'))
                AND (:noOperacion IS NULL OR ch.no_operacion LIKE Concat('%',:noOperacion,'%'))
                AND (:referencia IS NULL OR ch.referencia LIKE Concat('%',:referencia,'%'))
                AND (:concepto IS NULL OR ch.concepto LIKE Concat('%',:concepto,'%'))
            GROUP BY
                ch.id_cheque, ch.estatus, ch.fecha_expedicion, ch.beneficiario,
                cb.alias, cb.cuenta_bancaria,
                ch.no_operacion, ch.referencia, ch.concepto, ch.importe
            ORDER BY ch.fecha_expedicion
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
        FROM cheques ch
        where ch.no_operacion = :noOperacion
        """, nativeQuery = true)
    Long getChequesByNoOperacion(@Param("noOperacion") String noOperacion);

    @Transactional(readOnly = true)
    @Query(value = """
        SELECT *
        FROM cheques ch
        WHERE ch.id_cheque = :idCheque
        LIMIT 1
        """, nativeQuery = true)
    Optional<Cheques> findByIdCheque(@Param("idCheque") Long idCheque);

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT IFNULL(SUM(dc.monto_cfdi_xml), 0)
            FROM detalles_cheques dc
            WHERE dc.id_cheque = :idCheque
        """, nativeQuery = true)
    BigDecimal getSumaMontoCfdiXmlByIdCheque(@Param("idCheque") Long idCheque);

    @Transactional(readOnly = true)
    @Query(value = """
        SELECT count(*)
        FROM cheques ch
        where ch.id_cheque = :idCheque
        """, nativeQuery = true)
    Integer existByIdCheque(@Param("idCheque") Long idCheque);

    @Transactional
    @Modifying
    @Query(value = """
        UPDATE cheques c SET c.estatus = :estatus WHERE c.id_cheque = :idCheque
        """, nativeQuery = true)
    void actualizarEstatusCheque(@Param("idCheque") Long idCheque, @Param("estatus") Integer estatus);
}
