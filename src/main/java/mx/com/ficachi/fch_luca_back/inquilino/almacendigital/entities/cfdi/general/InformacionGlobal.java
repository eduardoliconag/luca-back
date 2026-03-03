package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.general;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class InformacionGlobal {

    @JacksonXmlProperty(isAttribute = true, localName = "Periodicidad")
    private String periodicidad;

    @JacksonXmlProperty(isAttribute = true, localName = "Meses")
    private String meses;

    @JacksonXmlProperty(isAttribute = true, localName = "Año")
    private Integer año;
}
