package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Abonos;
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


}
