package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DetallesCheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.TotalDetallesChequesProjection;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface DetallesChequesRepository extends JpaRepository<DetallesCheques, Long> {

    @Transactional(readOnly = true)
    @Query(value = """
        select count(*) FROM detalles_cheques dc where dc.id_abono = :idAbono
    """, nativeQuery = true)
    int abonoYaAsignado(@Param("idAbono") Long idAbono);

    @Transactional(readOnly = true)
    @Query(value = """
        SELECT
            SUM(IF(dc.id_dato_cfdi_xml IS NOT NULL, dc.monto_cfdi_xml, 0)) AS totalXmlVinculados,
            SUM(IF(dc.id_abono IS NOT NULL, dc.monto_cfdi_xml, 0)) AS totalAbonosManuales,
            SUM(dc.monto_cfdi_xml) AS total
        FROM detalles_cheques dc WHERE dc.id_cheque = :idCheque
    """, nativeQuery = true)
    TotalDetallesChequesProjection getTotalDetallesCheques(@Param("idCheque") Long idCheque);

    @Transactional
    @Modifying
    @Query(value = """
        DELETE FROM detalles_cheques dc
        WHERE IF(:idCheque IS NOT NULL,
            dc.id_cheque = :idCheque AND dc.id_dato_cfdi_xml IS NOT NULL,
            dc.id_dato_cfdi_xml IN (:idDatoCfdiXmls)
        )
    """, nativeQuery = true)
    void desvincularChequesConXML(@Param("idDatoCfdiXmls") List<Long> idDatoCfdiXmls, @Param("idCheque") Long idCheque);

    @Transactional(readOnly = true)
    @Query(value = """
        SELECT * FROM detalles_cheques dc WHERE id_cheque = :idCheque AND id_abono = :idAbono
    """, nativeQuery = true)
    DetallesCheques obtenerPorIdChequeIdAbono(@Param("idCheque") Long idCheque, @Param("idAbono") Long idAbono);

    @Transactional
    @Modifying
    @Query(value = """
        DELETE FROM detalles_cheques dc WHERE dc.id_abono = :idAbono
    """, nativeQuery = true)
    void desvincularAbono(@Param("idAbono") Long idAbono);

    @Transactional
    @Modifying
    @Query(value = """
        DELETE FROM detalles_cheques dc WHERE dc.id_cheque = :idCheque AND dc.id_abono IS NOT NULL
    """, nativeQuery = true)
    void desvincularAbonos(@Param("idCheque") Long idCheque);

    @Transactional(readOnly = true)
    @Query(value = """
        SELECT id_abono FROM detalles_cheques dc WHERE dc.id_cheque = :idCheque AND dc.id_abono IS NOT NULL
    """, nativeQuery = true)
    List<Long> getAbonosVinculados(@Param("idCheque") Long idCheque);
}
