package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.conceptos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CFDI_CONCEPTO;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Conceptos {

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = CFDI_CONCEPTO)
    private List<Concepto> valores;

}