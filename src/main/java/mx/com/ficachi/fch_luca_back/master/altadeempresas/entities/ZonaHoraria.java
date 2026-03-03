package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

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
public class ZonaHoraria {
    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column( name = ZONAHORARIA_ID )
    @JsonProperty(ZONAHORARIA_ID)
    private Long idZonaHoraria;

    @Column ( name = CADENA_NOMBRE )
    @JsonProperty ( CADENA_NOMBRE)
    private String nombreZona;
}