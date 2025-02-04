package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Impuestos {

    @JacksonXmlProperty(isAttribute = true, localName = "TotalImpuestosTrasladados")
    private BigDecimal totalImpuestosTrasladados;

    @JacksonXmlProperty(isAttribute = true, localName = "TotalImpuestosRetenidos")
    private BigDecimal totalImpuestosRetenidos;

    @JacksonXmlProperty(localName = "Retenciones")
    private Retencion retencion;

    @JacksonXmlProperty(localName = "Traslados")
    private Traslado trasladado;

    public BigDecimal getTotalImpuestosRetenidos() {
        return totalImpuestosRetenidos;
    }

    public void setTotalImpuestosRetenidos(BigDecimal totalImpuestosRetenidos) {
        this.totalImpuestosRetenidos = totalImpuestosRetenidos;
    }

    public BigDecimal getTotalImpuestosTrasladados() {
        return totalImpuestosTrasladados;
    }

    public void setTotalImpuestosTrasladados(BigDecimal totalImpuestosTrasladados) {
        this.totalImpuestosTrasladados = totalImpuestosTrasladados;
    }

    public Retencion getRetencion() {
        return retencion;
    }

    public void setRetencion(Retencion retencion) {
        this.retencion = retencion;
    }

    public Traslado getTrasladado() {
        return trasladado;
    }

    public void setTrasladado(Traslado trasladado) {
        this.trasladado = trasladado;
    }
}