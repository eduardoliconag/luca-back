package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.general;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CFDI_CFDIRELACIONADO;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CFDI_TIPORELACION;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class CfdiRelacionados {

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_TIPORELACION)
    private String tipoRelacion;

    @JacksonXmlProperty(localName = CFDI_CFDIRELACIONADO)
    private CfdiRelacionado relacionado;

}