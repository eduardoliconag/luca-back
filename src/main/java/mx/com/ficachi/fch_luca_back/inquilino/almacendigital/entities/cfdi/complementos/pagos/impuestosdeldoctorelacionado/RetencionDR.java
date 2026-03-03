package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.impuestosdeldoctorelacionado;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class RetencionDR {

    @JacksonXmlProperty(isAttribute = true, localName = "BaseDR")
    private BigDecimal baseDR;

    @JacksonXmlProperty(isAttribute = true, localName = "ImpuestoDR")
    private String impuestoDR;

    @JacksonXmlProperty(isAttribute = true, localName = "TipoFactorDR")
    private String tipoFactorDR;

    @JacksonXmlProperty(isAttribute = true, localName = "TasaOCuotaDR")
    private BigDecimal tasaOCuotaDR;

    @JacksonXmlProperty(isAttribute = true, localName = "ImporteDR")
    private BigDecimal importeDR;
}