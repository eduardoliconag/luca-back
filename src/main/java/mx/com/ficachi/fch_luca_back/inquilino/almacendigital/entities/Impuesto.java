package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Impuesto {

    @JacksonXmlProperty(isAttribute = true, localName = "Impuesto")
    private String impuesto;

    @JacksonXmlProperty(isAttribute = true, localName = "Importe")
    private BigDecimal importe;

    public BigDecimal getImporte() {
        return importe;
    }

    public void setImporte(BigDecimal importe) {
        this.importe = importe;
    }

    public String getImpuesto() {
        return impuesto;
    }

    public void setImpuesto(String impuesto) {
        this.impuesto = impuesto;
    }

}