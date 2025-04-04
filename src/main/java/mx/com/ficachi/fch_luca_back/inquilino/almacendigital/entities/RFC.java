package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.PERSONA_RFC;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RFC {

    @JacksonXmlProperty(isAttribute = true, localName = PERSONA_RFC)
    private String codigo;

    public String getRfc() {
        return codigo;
    }

    public void setRfc(String codigo) {
        this.codigo = codigo;
    }

}