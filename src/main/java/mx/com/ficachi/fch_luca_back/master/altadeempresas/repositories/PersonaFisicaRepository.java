package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.PersonaFisica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface PersonaFisicaRepository extends JpaRepository <PersonaFisica , Long> {

    @Transactional ( readOnly = true )
    public PersonaFisica findByIdFisica( Long idPersonaFisica );

}
