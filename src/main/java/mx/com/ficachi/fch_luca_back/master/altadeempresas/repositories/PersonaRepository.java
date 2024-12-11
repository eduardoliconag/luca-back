package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PersonaRepository extends JpaRepository <Persona, Long > {

    public Persona findByIdPersona( Long idPersona );
    public Persona findByNombreComercial ( String nombreComercial );
    public int countByNombreComercial( String nombreComercial );

    @Modifying
    @Query ( value = """
            INSERT INTO regimenes_fiscales ( id_tipo_regimen, id_persona) 
            VALUES (:tipoRegimen,:idPersona);
            """, nativeQuery = true)
    public void asignariTipoRegimen(@Param("tipoRegimen")Long tipoRegimen,
                                     @Param("idPersona") Long idPersona );



    boolean existsByRfc(String rfc);
}
