package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.impuestosdelpago.ImpuestosP;

import java.math.BigDecimal;
import java.util.List;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Pago {

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = CFDI_DOCTORELACIONADO)
    private List<DoctoRelacionado> doctoRelacionado;

    @JacksonXmlProperty(isAttribute = true,localName = PAGO_RFC_EMISOR_CTA_ORD)
    private String rfcEmisorCtaOrd;

    @JacksonXmlProperty(isAttribute = true,localName = PAGO_RFC_EMISOR_CTA_BEN)
    private String rfcEmisorCtaBen;

    @JacksonXmlProperty(isAttribute = true,localName = PAGO_NUM_OPERACION)
    private String numOperacion;

    @JacksonXmlProperty(isAttribute = true,localName = PAGO_NOM_BANCO_ORD_EXT)
    private String nomBancoOrdExt;

    @JacksonXmlProperty(isAttribute = true,localName = PAGO_CTA_BENEFICIARIO)
    private String ctaBeneficiario;

    @JacksonXmlProperty(isAttribute = true,localName = PAGO_FECHA_PAGO)
    private String fechaPago;

    @JacksonXmlProperty(isAttribute = true,localName = PAGO_CTA_ORDENANTE)
    private String ctaOrdenante;

    @JacksonXmlProperty(isAttribute = true,localName = PAGO_MONEDA_P)
    private String monedaP;

    @JacksonXmlProperty(isAttribute = true,localName = PAGO_TIPO_CAMBIO_P)
    private String tipoCambioP;

    @JacksonXmlProperty(isAttribute = true,localName = PAGO_FORMA_DE_PAGO_P)
    private Integer formaDePagoP;   // CONSIDERAR que para validaciones debe de ser el conjunto de caracteres  (01, 02, 03)

    @JacksonXmlProperty(isAttribute = true,localName = PAGO_MONTO)
    private BigDecimal monto;

    @JacksonXmlProperty(localName = PAGO_IMPUESTOS)
    private ImpuestosP impuestosP;

    @JacksonXmlProperty(localName = PAGO_CADENA)
    private String cadenaPago;
}
