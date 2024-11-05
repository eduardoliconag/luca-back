package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table( name = "moral" )
@JsonIgnoreProperties (ignoreUnknown = true)
public class Moral {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column ( name = "id_moral" )
    @JsonProperty ( "id_moral")
    private Long idMoral;

    @NotNull
    @Column ( name = "id_persona" )
    @JsonProperty ( "id_persona")
    private Long  idPersona;

    @NotNull
    @Column ( name = "id_regimen_societario" )
    @JsonProperty ( "id_regimen_societario")
    private Long idRegimenSocietario;

    @Column ( name = "razon_social" )
    @JsonProperty ("razon_social")
    private String razonSocial;

    public Moral() {
    }

    public Moral(Long idPersona, Long idRegimenSocietario, String razonSocial ) {
        this.idPersona = idPersona;
        this.idRegimenSocietario = idRegimenSocietario;
        this.razonSocial = razonSocial;
    }

    public  Long getIdMoral() {
        return idMoral;
    }

    public void setIdMoral( Long idMoral) {
        this.idMoral = idMoral;
    }

    public @NotNull Long getIdPersona() {
        return idPersona;
    }

    public void setIdPersona(@NotNull Long idPersona) {
        this.idPersona = idPersona;
    }

    public @NotNull Long getIdRegimenSocietario() {
        return idRegimenSocietario;
    }

    public void setIdRegimenSocietario(@NotNull Long idRegimenSocietario) {
        this.idRegimenSocietario = idRegimenSocietario;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }
}
