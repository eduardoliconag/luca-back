package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import jakarta.persistence.*;

@Entity
@Table (name = "regimenes_societario")
public class RegimenSocietario {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column(name = "id_regimen_societario")
    private Long idRegimenSocietario;

    @Column (name = " id_tipo_regimen_societario")
    private Long idTipoRegimenSocietario;

    @Column (name = "nombre_regimen_societario")
    private String nombreRegimenSocietario;

    @Column (name = "clave")
    private String clave;

    public RegimenSocietario() {
    }

    public Long getIdRegimenSocietario() {
        return idRegimenSocietario;
    }

    public void setIdRegimenSocietario(Long idRegimenSocietario) {
        this.idRegimenSocietario = idRegimenSocietario;
    }

    public Long getIdTipoRegimenSocietario() {
        return idTipoRegimenSocietario;
    }

    public void setIdTipoRegimenSocietario(Long idTipoRegimenSocietario) {
        this.idTipoRegimenSocietario = idTipoRegimenSocietario;
    }

    public String getNombreRegimenSocietario() {
        return nombreRegimenSocietario;
    }

    public void setNombreRegimenSocietario(String nombreRegimenSocietario) {
        this.nombreRegimenSocietario = nombreRegimenSocietario;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }
}