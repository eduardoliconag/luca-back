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
@Table( name = "acentamientos" )
public class Acentamiento {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = ACENTAMIENTO_ID )
    @JsonProperty(ACENTAMIENTO_ID)
    private Long idAcentamiento;

    @Column ( name = CODIGOPOSTAL_ID)
    @JsonProperty (CODIGOPOSTAL_ID)
    private Long idCodigoPostal;

    @Column ( name = MUNICIPIO_ID )
    @JsonProperty ( MUNICIPIO_ID)
    private Long idMunicipio;

    @NotNull
    @Column ( name = ACENTAMIENTO_NOMBRE )
    @JsonProperty ( ACENTAMIENTO_NOMBRE)
    private String nombreAcentamiento;

    @Column ( name = ACENTAMIENTO_TIPO )
    @JsonProperty ( ACENTAMIENTO_TIPOV2)
    private String tipoAcentamiento;

    @Column ( name = EMPRESA_ID )
    @JsonProperty ( EMPRESA_ID)
    private Long idEstado;

    @Column ( name = CIUDAD_ID )
    @JsonProperty ( CIUDAD_ID)
    private Long idCiudad;

}