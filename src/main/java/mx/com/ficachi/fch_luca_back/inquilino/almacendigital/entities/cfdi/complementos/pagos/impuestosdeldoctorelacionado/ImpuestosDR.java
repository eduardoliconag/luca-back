package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.impuestosdeldoctorelacionado;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ImpuestosDR {

    @JacksonXmlProperty(localName = "RetencionesDR")
    private RetencionesDR retencionesDR;

    @JacksonXmlProperty(localName = "TrasladosDR")
    private TrasladosDR trasladosDR;


}