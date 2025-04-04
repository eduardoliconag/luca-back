package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CIUDAD_ID;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CIUDAD_NOMBRE;

@Setter
@Getter
@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "ciudades" )
public class Ciudad {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = CIUDAD_ID )
    @JsonProperty(CIUDAD_ID)
    private Long idCiudad;

    @NotNull
    @Column ( name = CIUDAD_NOMBRE )
    @JsonProperty ( CIUDAD_NOMBRE)
    private String nombreCiudad;

}