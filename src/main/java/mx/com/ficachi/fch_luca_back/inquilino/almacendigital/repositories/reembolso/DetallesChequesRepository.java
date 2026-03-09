package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DetallesCheques;
import org.springframework.data.jpa.repository.JpaRepository;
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
}
