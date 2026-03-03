package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.general;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RFC {

    @JacksonXmlProperty(isAttribute = true, localName = CADENA_CAPITAL_RFC)
    private String codigo;

    @Setter
    @Getter
    @JacksonXmlProperty(isAttribute = true, localName = CADENA_REGIMENFISCAL)
    private String regimen;

    @Setter
    @Getter
    @JacksonXmlProperty(isAttribute = true, localName = CADENA_CAPITAL_NOMBRE)
    private String nombre;

    @Setter
    @Getter
    @JacksonXmlProperty(isAttribute = true, localName = CFDI_USOCFDI)
    private String usoCFDI;

    public String getRfc() {
        return codigo;
    }

    public void setRfc(String codigo) {
        this.codigo = codigo;
    }

}