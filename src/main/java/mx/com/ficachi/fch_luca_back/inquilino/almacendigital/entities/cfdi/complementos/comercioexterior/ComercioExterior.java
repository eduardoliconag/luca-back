package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.comercioexterior;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ComercioExterior {

    @JacksonXmlProperty(isAttribute = true, localName = "Version")
    private String version;
}
