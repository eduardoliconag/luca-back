package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.impuestosdelpago;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class RetencionesP {

    @JacksonXmlProperty(localName = "RetencionP")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<RetencionP> retencionP;
}