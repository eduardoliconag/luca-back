package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CFDI_DOCTORELACIONADO;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Pago {

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = CFDI_DOCTORELACIONADO)
    private List<DoctoRelacionado> doctoRelacionado;

}