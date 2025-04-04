package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@Table(name = "regimenes_fiscales")
@JsonIgnoreProperties(ignoreUnknown = true)
public class RegimenFiscal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = REGIMENFISCAL_ID)
    @JsonProperty(REGIMENFISCAL_ID)
    private Long idRegimenFiscal;

    @Column(name = TIPOREGIMEN_ID)
    @JsonProperty(TIPOREGIMEN_ID)
    private Long idTipoRegimen;

    @Column(name = PERSONA_ID)
    @JsonProperty(PERSONA_ID)
    private Long idPersona;

    public RegimenFiscal() {
    }

    public RegimenFiscal(Long idTipoRegimen) {
        this.idTipoRegimen = idTipoRegimen;
    }

}