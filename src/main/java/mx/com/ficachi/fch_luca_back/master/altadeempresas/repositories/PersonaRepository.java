package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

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

    @Query ( value = """
            SELECT\s
                COUNT(id_persona) + ifnull( (SELECT\s
                        COUNT(id_empresa)
                    FROM
                        empresas
                    WHERE
                        url LIKE CONCAT('fch_luca_', :rfc) AND estatus = 0
                    GROUP BY url),0) AS cuenta
            FROM
                personas
            WHERE
                rfc LIKE :rfc
            GROUP BY rfc
            """, nativeQuery = true)
    int rfcExistente(@Param ("rfc") String rfc );
}
