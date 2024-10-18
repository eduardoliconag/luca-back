package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Fisica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface FisicaRepository extends JpaRepository <Fisica, Long> {

    @Transactional ( readOnly = true )
    public Fisica findByIdFisica(Long idPersonaFisica );

}
