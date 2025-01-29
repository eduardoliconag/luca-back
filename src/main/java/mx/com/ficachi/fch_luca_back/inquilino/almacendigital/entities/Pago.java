package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Pago {

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "DoctoRelacionado")
    private List<DoctoRelacionado> doctoRelacionado;

    public List<DoctoRelacionado> getDoctoRelacionado() {
        return doctoRelacionado;
    }

    public void setDoctoRelacionado(List<DoctoRelacionado> doctoRelacionado) {
        this.doctoRelacionado = doctoRelacionado;
    }
}