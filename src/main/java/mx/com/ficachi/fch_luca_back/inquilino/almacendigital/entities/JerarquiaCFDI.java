package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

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
@Table(name="jerarquia_cfdi")
@JsonIgnoreProperties( ignoreUnknown = true)
public class JerarquiaCFDI {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = JERARQUIACFDI_ID)
    @JsonProperty( JERARQUIACFDI_ID)
    private Long idJerarquiaCfdi;

    @NotNull
    @Column(name = CATALOGOCFDI_ID)
    @JsonProperty ( CATALOGOCFDI_ID)
    private String idCatalogoCfdi;

    @NotNull
    @Column(name = JERARQUIACFDI_CATALOGOCFDISUPERIORID)
    @JsonProperty ( JERARQUIACFDI_CATALOGOCFDISUPERIORID)
    private String idCatalogoCfdiSuperior;

    @NotNull
    @Column(name = TIPORELACIONCFDI_ID)
    @JsonProperty ( TIPORELACIONCFDI_ID)
    private String idTipoRelacionCfdi;

}