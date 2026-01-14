package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.conceptos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class InformacionAduanera {
    @JacksonXmlProperty(isAttribute = true, localName = "NumeroPedimento")
    private String numeroPedimento;
}