package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CATALOGOCFDI_ID;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.KEY_ESTATUS;

@Setter
@Getter
@Entity
@Table(name="catalogo_cfdi")
@JsonIgnoreProperties( ignoreUnknown = true)
public class CatalogoCFDI {

    @Id
    @Column(name = CATALOGOCFDI_ID)
    @JsonProperty( CATALOGOCFDI_ID)
    private String idCatalogoCfdi;

    @NotNull
    @Column(name = KEY_ESTATUS)
    @JsonProperty ( KEY_ESTATUS)
    private int estatus;

}