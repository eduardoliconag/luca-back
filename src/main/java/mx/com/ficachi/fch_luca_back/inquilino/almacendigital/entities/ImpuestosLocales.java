package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ImpuestosLocales {

    @JacksonXmlProperty(isAttribute = true, localName = "TotaldeRetenciones")
    private BigDecimal totaldeRetenciones;

    @JacksonXmlProperty(isAttribute = true, localName = "TotaldeTraslados")
    private BigDecimal totaldeTraslados;

    public BigDecimal getTotaldeRetenciones() {
        return totaldeRetenciones;
    }

    public void setTotaldeRetenciones(BigDecimal totaldeRetenciones) {
        this.totaldeRetenciones = totaldeRetenciones;
    }

    public BigDecimal getTotaldeTraslados() {
        return totaldeTraslados;
    }

    public void setTotaldeTraslados(BigDecimal totaldeTraslados) {
        this.totaldeTraslados = totaldeTraslados;
    }
}