package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.impuestos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CFDI_TOTALDERETENCIONES;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CFDI_TOTALDETRASLADOS;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ImpuestosLocales {

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_TOTALDERETENCIONES)
    private BigDecimal totaldeRetenciones;

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_TOTALDETRASLADOS)
    private BigDecimal totaldeTraslados;

}