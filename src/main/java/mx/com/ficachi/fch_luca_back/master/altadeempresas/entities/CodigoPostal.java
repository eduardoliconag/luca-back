package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGOPOSTAL_CODIGO;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGOPOSTAL_ID;

@Setter
@Getter
@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "codigos_postales" )
public class CodigoPostal {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = CODIGOPOSTAL_ID)
    @JsonProperty(CODIGOPOSTAL_ID)
    private Long idCodigoPostal;

    @Column ( name = CODIGOPOSTAL_CODIGO)
    @JsonProperty (CODIGOPOSTAL_CODIGO)
    private String cp;

}