package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.impuestosdelpago; // Ajusta tu paquete

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ImpuestosP {

    // Nota la "P" en el localName. Eso es lo que busca en el XML.
    @JacksonXmlProperty(localName = "TrasladosP")
    private TrasladosP trasladosP;

    @JacksonXmlProperty(localName = "RetencionesP")
    private RetencionesP retencionesP;
}