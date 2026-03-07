package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Abonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.AbonosProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;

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
    @Query(value = """
            SELECT
            a.id_abono AS idAbono,
            IF(p.tipo = 'Física',
            CONCAT(
                p.nombre, ' ',
                COALESCE(p.nombres, ''), ' ',
                p.primer_apellido, ' ',
                COALESCE(p.segundo_apellido, ''),\s
                ' - ', p.rfc
            ),
            CONCAT(
                p.razon_social,\s
                ' - ', p.rfc
            )
            ) AS emisor,
            a.concepto as concepto,
            a.importe as importe,
            a.id_anexo_general as idAnexoGeneral
            FROM abonos a
            JOIN personas p ON p.id_persona = a.id_persona
            join detalles_cheques dc on dc.id_abono = a.id_abono
            where dc.id_cheque = @idCheque;
            """, nativeQuery = true)
    Page<AbonosProjection> getAbonosVinculados(@Param("idCheque") Long idCheque, Pageable pageable);
    

}
