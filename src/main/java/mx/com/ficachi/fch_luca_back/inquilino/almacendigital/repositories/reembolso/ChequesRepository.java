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
            select
              ch.id_cheque as idCheque,
              ch.estatus as estatus,
              ch.fecha_expedicion as fechaExpedicion,
              ch.beneficiario,
              CONCAT_WS(' *', cb.alias, SUBSTRING(cb.cuenta_bancaria, 5, 4)) AS cuentaOrigen,
              ch.no_operacion as noOperacion,
              ch.referencia,
              ch.concepto,
              ch.importe,
              IFNULL(SUM(dc.monto_cfdi_xml),0) + IFNULL(SUM(a.importe),0) as vinculado,
              ch.importe - (IFNULL(SUM(dc.monto_cfdi_xml),0) + IFNULL(SUM(a.importe),0)) as pendVincular
            from cheques ch
            join cuentas_bancarias cb on cb.id_cuenta_bancaria = ch.id_cuenta_bancaria
            left join detalles_cheques dc on dc.id_cheque = ch.id_cheque
            left join abonos a on a.id_abono = dc.id_abono
            where ch.estatus <> 4
              and (:beneficiario is null or ch.beneficiario like Concat('%',:beneficiario,'%'))
              and (:cuentaOrigen is null or CONCAT_WS(' *', cb.alias, SUBSTRING(cb.cuenta_bancaria, 5, 4)) like Concat('%',:cuentaOrigen,'%'))
              and (:noOperacion is null or ch.no_operacion like Concat('%',:noOperacion,'%'))
              and (:referencia is null or ch.referencia like Concat('%',:referencia,'%'))
              and (:concepto is null or ch.concepto like Concat('%',:concepto,'%'))
            group by
              ch.id_cheque, ch.estatus, ch.fecha_expedicion, ch.beneficiario,
              cb.alias, cb.cuenta_bancaria,
              ch.no_operacion, ch.referencia, ch.concepto, ch.importe
            having ABS(
                ch.importe - (IFNULL(SUM(dc.monto_cfdi_xml),0) + IFNULL(SUM(a.importe),0))
            ) > 1
            order by ch.fecha_expedicion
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
            SELECT SUM(dc.monto_cfdi_xml )
            FROM cheques ch
            left join detalles_cheques dc on ch.id_cheque = dc.id_cheque\s
            where ch.id_cheque = :idCheque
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
