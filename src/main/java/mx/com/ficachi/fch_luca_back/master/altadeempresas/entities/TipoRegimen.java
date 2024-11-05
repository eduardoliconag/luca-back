package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table ( name = "tipos_regimenes")
@JsonIgnoreProperties (ignoreUnknown = true)
public class TipoRegimen {

    @Id
    @GeneratedValue ( strategy = GenerationType.IDENTITY )
    @Column ( name = "id_tipo_regimen" )
    @JsonProperty("id_tipo_regimen")
    private Long idTipoRegimen;

    @Column ( name = "regimen_fiscal" )
    @JsonProperty ( "regimen_fiscal")
    private String regimenFiscal;

    @Column ( name = "nombre_tipo")
    @JsonProperty ("nombre_tipo")
    private String nombreTipo;

    @JsonIgnoreProperties
    @Column ( name = "tipo")
    private int tipo;

    @Column ( name = "estatus")
    private int estatus = 1;

    TipoRegimen(){
    }

    public Long getIdTipoRegimen() {
        return idTipoRegimen;
    }

    public void setIdTipoRegimen(Long idTipoRegimen) {
        this.idTipoRegimen = idTipoRegimen;
    }

    public String getRegimenFiscal() {
        return regimenFiscal;
    }

    public void setRegimenFiscal(String regimenFiscal) {
        this.regimenFiscal = regimenFiscal;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public void setNombreTipo(String nombreTipo) {
        this.nombreTipo = nombreTipo;
    }

    public int getTipo() {
        return tipo;
    }

    public void setTipo(int tipo) {
        this.tipo = tipo;
    }

    public int getEstatus() {
        return estatus;
    }

    public void setEstatus(int estatus) {
        this.estatus = estatus;
    }
}
