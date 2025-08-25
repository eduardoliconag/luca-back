package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Fisica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface FisicaRepository extends JpaRepository <Fisica, Long> {

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.fisica WHERE id_fisica = :idPersonaFisica
            """,nativeQuery = true )
    Optional<Fisica> findPorIdFisica(Long idPersonaFisica );

}
