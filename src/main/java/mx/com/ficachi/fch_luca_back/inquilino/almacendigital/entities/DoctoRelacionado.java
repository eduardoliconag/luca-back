package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CFDI_DOCUMENTOID;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctoRelacionado {

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_DOCUMENTOID)
    private String idDocumento;

}