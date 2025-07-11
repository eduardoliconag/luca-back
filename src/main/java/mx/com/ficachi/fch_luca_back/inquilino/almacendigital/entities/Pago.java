package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CFDI_DOCTORELACIONADO;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Pago {

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = CFDI_DOCTORELACIONADO)
    private List<DoctoRelacionado> doctoRelacionado;

    @JacksonXmlProperty(isAttribute = true,localName = "RfcEmisorCtaOrd")
    private String rfcEmisorCtaOrd;

    @JacksonXmlProperty(isAttribute = true,localName = "RfcEmisorCtaBen")
    private String rfcEmisorCtaBen;

    @JacksonXmlProperty(isAttribute = true,localName = "NumOperacion")
    private String numOperacion;

    @JacksonXmlProperty(isAttribute = true,localName = "NomBancoOrdExt")
    private String nomBancoOrdExt;

    @JacksonXmlProperty(isAttribute = true,localName = "CtaBeneficiario")
    private String ctaBeneficiario;

    @JacksonXmlProperty(isAttribute = true,localName = "FechaPago")
    private String fechaPago;

    @JacksonXmlProperty(isAttribute = true,localName = "CtaOrdenante")
    private String ctaOrdenante;

    @JacksonXmlProperty(isAttribute = true,localName = "MonedaP")
    private String monedaP;

    @JacksonXmlProperty(isAttribute = true,localName = "TipoCambioP")
    private String tipoCambioP;

    @JacksonXmlProperty(isAttribute = true,localName = "FormaDePagoP")
    private Integer formaDePagoP;

    @JacksonXmlProperty(isAttribute = true,localName = "Monto")
    private BigDecimal monto;


}
