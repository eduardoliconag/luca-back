package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.impuestos;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CFDI_IMPORTE;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CFDI_IMPUESTO;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Impuesto {

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_IMPUESTO)
    private String impuesto;

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_IMPORTE)
    private BigDecimal importe;

    public BigDecimal getImporteSeguro() {
        return importe != null ? importe : BigDecimal.ZERO;
    }

}