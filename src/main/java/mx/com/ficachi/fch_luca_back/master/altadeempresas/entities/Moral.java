package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@Table( name = "moral" )
@JsonIgnoreProperties (ignoreUnknown = true)
public class Moral {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column ( name = MORAL_ID)
    @JsonProperty ( MORAL_ID)
    private Long idMoral;

    @NotNull
    @Column ( name = PERSONA_ID )
    @JsonProperty ( PERSONA_ID)
    private Long  idPersona;

    @NotNull
    @Column ( name = REGIMENSOCIETARIO_ID )
    @JsonProperty ( REGIMENSOCIETARIO_ID)
    private Long idRegimenSocietario;

    @Column ( name = MORAL_RAZONSOCIAL )
    @JsonProperty (MORAL_RAZONSOCIAL)
    private String razonSocial;

    public Moral() {
    }

    public Moral(Long idPersona, Long idRegimenSocietario, String razonSocial ) {
        this.idPersona = idPersona;
        this.idRegimenSocietario = idRegimenSocietario;
        this.razonSocial = razonSocial;
    }

}
