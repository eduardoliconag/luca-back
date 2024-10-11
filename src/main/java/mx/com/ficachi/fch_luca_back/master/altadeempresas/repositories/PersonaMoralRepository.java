package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.PersonaMoral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonaMoralRepository extends JpaRepository <PersonaMoral, Long > {

    public Integer findByIdMoral( Long idPersonaMoral);

}
