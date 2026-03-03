package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties (ignoreUnknown = true)
@Table ( name = "personas" )
public class Persona {

    @Id
    @GeneratedValue ( strategy = GenerationType.IDENTITY )
    @Column ( name = PERSONA_ID )
    @JsonProperty (PERSONA_ID)
    private Long idPersona;

    @NotNull
    @Column ( name = TIPOREGIMEN_TIPO )
    @JsonProperty ( PERSONA_TIPO)
    private String tipo;

    @NotNull
    @Column ( name = PERSONA_RFC )
    private String rfc;

    @Column ( name = PERSONA_NOMBRECOMERCIAL )
    @JsonProperty ( PERSONA_NOMBRECOMERCIAL)
    private String nombreComercial=null;

    @NotNull
    @Column ( name = KEY_ESTATUS)
    @JsonProperty ( PERSONA_ESTATUS)
    private Integer estatus=1;

    public Persona(){
    }
    public Persona( String tipo, String rfc, String nombreComercial, Integer estatus ) {
        this.tipo = tipo;
        this.rfc = rfc;
        this.nombreComercial = nombreComercial.isBlank() ? null : nombreComercial;
        this.estatus = estatus;
    }

}