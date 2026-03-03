package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.impuestos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Impuestos {

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_TOTALIMPUESTOSTRALADADOS)
    private BigDecimal totalImpuestosTrasladados;

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_TOTALIMPUESTOSRETENIDOS)
    private BigDecimal totalImpuestosRetenidos;

    @JacksonXmlProperty(localName = CFDI_RETENCIONES)
    private Retencion retencion;

    @JacksonXmlProperty(localName = CFDI_TRASLADOS)
    private Traslado trasladado;

}