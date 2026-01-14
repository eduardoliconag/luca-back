package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.general;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CADENA_UUID;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class CfdiRelacionado {

    @JacksonXmlProperty(isAttribute = true, localName = CADENA_UUID)
    private String uuid;

}