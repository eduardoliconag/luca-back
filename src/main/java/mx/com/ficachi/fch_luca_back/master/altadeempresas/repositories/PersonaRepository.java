package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface PersonaRepository extends JpaRepository <Persona, Long > {

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.personas WHERE id_persona = :idPersona
            """,nativeQuery = true )
    public Persona findPorIdPersona( Long idPersona );

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.personas WHERE nombre_comercial = :nombreComercial
            """,nativeQuery = true )
    public Persona findPorNombreComercial ( String nombreComercial);;

    @Transactional( readOnly = true )
    @Modifying
    @Query ( value = """
            INSERT INTO fch_luca_general.regimenes_fiscales ( id_tipo_regimen, id_persona) 
            VALUES (:tipoRegimen,:idPersona);
            """, nativeQuery = true)
    public void asignariTipoRegimen(@Param("tipoRegimen")Long tipoRegimen,
                                     @Param("idPersona") Long idPersona );

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT COUNT(*) > 0 FROM fch_luca_general.personas WHERE rfc = :rfc
            """,nativeQuery = true )
    int existsPorRfc(String rfc);
}
