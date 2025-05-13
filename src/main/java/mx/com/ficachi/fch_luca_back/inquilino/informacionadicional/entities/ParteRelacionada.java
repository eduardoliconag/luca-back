package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "partes_relacionadas")
public class ParteRelacionada {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = PARTE_RELACIONADA_ID )
    @JsonProperty(PARTE_RELACIONADA_ID)
    private Long idParteRelacionada;

    @NotNull
    @Column ( name = PERSONA_TIPO )
    @JsonProperty ( PERSONA_TIPO)
    private String tipoPersona;

    @Column ( name = CADENA_NOMBRE)
    @JsonProperty (CADENA_NOMBRE)
    private String nombre;

    @Column ( name = CADENA_NOMBRES)
    @JsonProperty (CADENA_NOMBRES)
    private String nombres;

    @Column ( name = CADENA_PRIMERAPELLIDO)
    @JsonProperty (CADENA_PRIMERAPELLIDO)
    private String primerApellido;

    @Column ( name = CADENA_SEGUNDOAPELLIDO)
    @JsonProperty (CADENA_SEGUNDOAPELLIDO)
    private String segundoApellido;

    @Column ( name = REGIMENSOCIETARIO_ID )
    @JsonProperty ( REGIMENSOCIETARIO_ID)
    private Long idRegimenSocietario;

    @Column ( name = MORAL_RAZONSOCIAL )
    @JsonProperty ( MORAL_RAZONSOCIAL)
    private String razonSocial;

    @Column ( name = PERSONA_RFC )
    @JsonProperty ( PERSONA_RFC)
    private String rfc;

}