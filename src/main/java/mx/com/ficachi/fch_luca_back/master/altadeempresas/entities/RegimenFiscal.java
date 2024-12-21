package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "regimenes_fiscales")
@JsonIgnoreProperties (ignoreUnknown = true)
public class RegimenFiscal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_regimen_fiscal")
    @JsonProperty ("id_regimen_fiscal")
    private Long idRegimenFiscal;

    @Column(name = "id_tipo_regimen")
    @JsonProperty ("id_tipo_regimen")
    private Long idTipoRegimen;

    @Column (name = "id_persona")
    @JsonProperty ("id_persona")
    private Long idPersona;

    public RegimenFiscal() {
    }

    public RegimenFiscal(Long idTipoRegimen){
        this.idTipoRegimen = idTipoRegimen;
    }

    public Long getIdRegimenFiscal() {
        return idRegimenFiscal;
    }

    public void setIdRegimenFiscal(Long idRegimenFiscal) {
        this.idRegimenFiscal = idRegimenFiscal;
    }

    public Long getIdTipoRegimen() {
        return idTipoRegimen;
    }

    public void setIdTipoRegimen(Long idTipoRegimen) {
        this.idTipoRegimen = idTipoRegimen;
    }

    public Long getIdPersona() {
        return idPersona;
    }

    public void setIdPersona(Long idPersona) {
        this.idPersona = idPersona;
    }
}
