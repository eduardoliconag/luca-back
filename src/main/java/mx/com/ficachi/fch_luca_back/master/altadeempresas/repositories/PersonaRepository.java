package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonaRepository extends JpaRepository <Persona, Long > {

    public Persona findByIdPersona( Long idPersona );
    public Persona findByNombreComercial ( String nombreComercial );
    public int countByNombreComercial( String nombreComercial );
}
