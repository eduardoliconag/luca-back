package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name="jerarquia_cfdi")
@JsonIgnoreProperties( ignoreUnknown = true)
public class JerarquiaCFDI {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_jerarquia_cfdi")
    @JsonProperty( "id_jerarquia_cfdi")
    private Long idJerarquiaCfdi;

    @NotNull
    @Column(name = "id_catalogo_cfdi")
    @JsonProperty ( "id_catalogo_cfdi")
    private String idCatalogoCfdi;

    @NotNull
    @Column(name = "id_catalogo_cfdi_superior")
    @JsonProperty ( "id_catalogo_cfdi_superior")
    private String idCatalogoCfdiSuperior;

    @NotNull
    @Column(name = "id_tipo_relacion_cfdi")
    @JsonProperty ( "id_tipo_relacion_cfdi")
    private String idTipoRelacionCfdi;

    public String getIdTipoRelacionCfdi() {
        return idTipoRelacionCfdi;
    }

    public void setIdTipoRelacionCfdi(String idTipoRelacionCfdi) {
        this.idTipoRelacionCfdi = idTipoRelacionCfdi;
    }

    public Long getIdJerarquiaCfdi() {
        return idJerarquiaCfdi;
    }

    public void setIdJerarquiaCfdi(Long idJerarquiaCfdi) {
        this.idJerarquiaCfdi = idJerarquiaCfdi;
    }

    public String getIdCatalogoCfdiSuperior() {
        return idCatalogoCfdiSuperior;
    }

    public void setIdCatalogoCfdiSuperior(String idCatalogoCfdiSuperior) {
        this.idCatalogoCfdiSuperior = idCatalogoCfdiSuperior;
    }

    public String getIdCatalogoCfdi() {
        return idCatalogoCfdi;
    }

    public void setIdCatalogoCfdi(String idCatalogoCfdi) {
        this.idCatalogoCfdi = idCatalogoCfdi;
    }
}