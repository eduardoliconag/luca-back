package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "centros_de_costos")
public class CentroDeCosto {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = CENTRODECOSTO_ID)
    @JsonProperty(CENTRODECOSTO_ID)
    private Long idCentroDeCosto;

    @Column ( name = CENTRODECOSTO_CATEGORIASUPERIOR)
    @JsonProperty (CENTRODECOSTO_CATEGORIASUPERIOR)
    private Integer categoriaSuperior;

    @Column ( name = CADENA_NOMBRE)
    @JsonProperty (CADENA_NOMBRE)
    private String nombre;

    @Column ( name = CENTRODECOSTO_NIVEL)
    @JsonProperty (CENTRODECOSTO_NIVEL)
    private int nivel;

}