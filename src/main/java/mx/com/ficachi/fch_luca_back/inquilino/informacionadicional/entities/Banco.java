package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Getter
@Setter
@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "bancos")
public class Banco {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = BANCO_ID )
    @JsonProperty(BANCO_ID)
    private Long idBanco;

    @NotNull
    @Column ( name = BANCO_NOMBRE )
    @JsonProperty ( BANCO_NOMBRE)
    private String nombreBanco;

    @NotNull
    @Column ( name = MORAL_RAZONSOCIAL )
    @JsonProperty ( MORAL_RAZONSOCIAL)
    private String razonSocial;

    @NotNull
    @Column ( name = CADENA_CLAVE)
    @JsonProperty (CADENA_CLAVE)
    private Character clave;

}