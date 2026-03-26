package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Abonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.AnexosGenerales;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.AbonosProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.util.List;

@Repository
public interface AbonosRepository extends JpaRepository<Abonos, Long> {

    @Transactional(readOnly = true)
    @Query( value = """
            SELECT COUNT(*) AS resultado FROM abonos WHERE id_abono = :idAbono 
            """, nativeQuery = true)
    int existPorId(@Param("idAbono") Long idAbono);

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT importe FROM abonos WHERE id_abono = :idAbono 
            """, nativeQuery = true)
    BigDecimal obtenerImporteAbono(@Param("idAbono") Long idAbono);

    @Transactional(readOnly = true)
    @Query( value = """
            SELECT * FROM abonos WHERE id_abono = :idAbono 
            """, nativeQuery = true)
    Abonos findAbonosByIdAbono(@Param("idAbono") Long idAbono);

    
    @Transactional(readOnly = true)
    @Query(value = 
        """
            WITH abonos_vinculados AS (
                SELECT
                    a.id_abono AS idAbono,
                    a.id_persona AS idPersona,
                    IF(p.tipo = 'Física',
                        CONCAT(
                            p.nombre, ' ',
                            COALESCE(p.nombres, ''), ' ',
                            p.primer_apellido, ' ',
                            COALESCE(p.segundo_apellido, ''),
                            ' - ', p.rfc
                        ),
                        CONCAT(
                            p.razon_social,
                            ' - ', p.rfc
                        )
                    ) AS emisor,
                    a.concepto as concepto,
                    a.importe as importe,
                    a.id_anexo_general as idAnexoGeneral,
                    a.fecha_abono as fechaReembolso,
                    ag.nombre as nombreAnexo
                FROM abonos a
                    JOIN personas p ON p.id_persona = a.id_persona
                    JOIN detalles_cheques dc ON dc.id_abono = a.id_abono
                    LEFT JOIN anexos_generales ag ON ag.id_anexo_general = a.id_anexo_general
                WHERE dc.id_cheque = :idCheque
            )
            SELECT
                av.idAbono,
                av.idPersona,
                av.emisor,
                av.concepto,
                av.importe,
                av.idAnexoGeneral,
                av.fechaReembolso,
                av.nombreAnexo
            FROM abonos_vinculados av
            WHERE (:emisor IS NULL OR av.emisor LIKE CONCAT('%', :emisor, '%'))
        """, nativeQuery = true)
    Page<AbonosProjection> getAbonosVinculados(@Param("emisor") String emisor, @Param("idCheque") Long idCheque, Pageable pageable);

    @Transactional
    @Modifying
    @Query(value = """
        DELETE FROM abonos a WHERE a.id_abono = :idAbono
    """, nativeQuery = true)
    void eliminarAbono(@Param("idAbono") Long idAbono);

    @Transactional
    @Modifying
    @Query(value = """
        DELETE FROM abonos a WHERE a.id_abono IN (:idAbonos)
    """, nativeQuery = true)
    void eliminarAbonos(@Param("idAbonos") List<Long> idAbonos);
}
