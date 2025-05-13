package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@Table( name = "fisica")
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties (ignoreUnknown = true)
@NoArgsConstructor
public class Fisica {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY)
    @Column( name = FISICA_ID )
    @JsonProperty(FISICA_ID )
    private Long idFisica;

    @NotNull
    @Column ( name = PERSONA_ID )
    @JsonProperty (PERSONA_ID)
    private Long idPersona;

    @NotNull
    @Column ( name = CADENA_NOMBRE)
    private String nombre;

    @Column ( name = CADENA_NOMBRES)
    private String nombres;

    @NotNull
    @Column ( name = CADENA_PRIMERAPELLIDO)
    @JsonProperty (CADENA_PRIMERAPELLIDO)
    private String primerApellido;

    @Column ( name = CADENA_SEGUNDOAPELLIDO)
    @JsonProperty (CADENA_SEGUNDOAPELLIDO)
    private String segundoApellido;

    @Autowired
    public Fisica(Long idPersona, String nombre, String nombres, String primerApellido, String segundoApellido) {
        this.idPersona = idPersona;
        this.nombre = nombre;
        this.nombres = nombres.isBlank() ? null : nombres;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido.isBlank() ? null : segundoApellido;
    }

}