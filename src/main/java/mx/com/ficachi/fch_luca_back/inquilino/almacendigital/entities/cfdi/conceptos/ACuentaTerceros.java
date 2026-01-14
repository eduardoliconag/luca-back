package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.conceptos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ACuentaTerceros {

    @JacksonXmlProperty(isAttribute = true, localName = "RfcACuentaTerceros")
    private String rfcACuentaTerceros;

    @JacksonXmlProperty(isAttribute = true, localName = "NombreACuentaTerceros")
    private String nombreACuentaTerceros;

    @JacksonXmlProperty(isAttribute = true, localName = "RegimenFiscalACuentaTerceros")
    private String regimenFiscalACuentaTerceros;

    @JacksonXmlProperty(isAttribute = true, localName = "DomicilioFiscalACuentaTerceros")
    private String domicilioFiscalACuentaTerceros;
}