package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.ESTADO_ID;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.ESTADO_NOMBRE;

@Setter
@Getter
@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "estados" )
public class Estado {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = ESTADO_ID )
    @JsonProperty(ESTADO_ID)
    private Long idEstado;

    @NotNull
    @Column ( name = ESTADO_NOMBRE)
    @JsonProperty (ESTADO_NOMBRE)
    private String nombre;

}