package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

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
@Table( name = "municipios" )
public class Municipio {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = MUNICIPIO_ID )
    @JsonProperty(MUNICIPIO_ID)
    private Long idMunicipio;

    @NotNull
    @Column ( name = MUNICIPIO_NOMBRE)
    @JsonProperty ( MUNICIPIO_NOMBRE)
    private String nombreMunicipio;

}