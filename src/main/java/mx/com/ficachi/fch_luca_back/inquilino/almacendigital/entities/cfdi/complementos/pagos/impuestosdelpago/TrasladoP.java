package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.impuestosdelpago;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class TrasladoP {

    @JacksonXmlProperty(isAttribute = true, localName = "BaseP")
    private BigDecimal baseP;

    @JacksonXmlProperty(isAttribute = true, localName = "ImpuestoP")
    private String impuestoP;

    @JacksonXmlProperty(isAttribute = true, localName = "TipoFactorP")
    private String tipoFactorP;

    @JacksonXmlProperty(isAttribute = true, localName = "TasaOCuotaP")
    private BigDecimal tasaOCuotaP;

    @JacksonXmlProperty(isAttribute = true, localName = "ImporteP")
    private BigDecimal importeP;
}
