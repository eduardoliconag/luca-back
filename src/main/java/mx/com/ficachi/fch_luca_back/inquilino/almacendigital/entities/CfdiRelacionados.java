package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CfdiRelacionados {

    @JacksonXmlProperty(isAttribute = true, localName = "TipoRelacion")
    private String tipoRelacion;

    @JacksonXmlProperty(localName = "CfdiRelacionado")
    private CfdiRelacionado relacionado;

    public CfdiRelacionado getRelacionado() {
        return relacionado;
    }

    public void setRelacionado(CfdiRelacionado relacionado) {
        this.relacionado = relacionado;
    }

    public String getTipoRelacion() {
        return tipoRelacion;
    }

    public void setTipoRelacion(String tipoRelacion) {
        this.tipoRelacion = tipoRelacion;
    }
}