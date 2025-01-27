package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name="catalogo_cfdi")
@JsonIgnoreProperties( ignoreUnknown = true)
public class CatalogoCFDI {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_catalogo_cfdi")
    @JsonProperty( "id_catalogo_cfdi")
    private String idCatalogoCfdi;

    @NotNull
    @Column(name = "estatus")
    @JsonProperty ( "estatus")
    private int estatus;

    public String getIdCatalogoCfdi() {
        return idCatalogoCfdi;
    }

    public void setIdCatalogoCfdi(String idCatalogoCfdi) {
        this.idCatalogoCfdi = idCatalogoCfdi;
    }

    public int getEstatus() {
        return estatus;
    }

    public void setEstatus(int estatus) {
        this.estatus = estatus;
    }
}