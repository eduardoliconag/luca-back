package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos.impuestosdeldoctorelacionado.ImpuestosDR;

import java.math.BigDecimal;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CFDI_DOCUMENTOID;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctoRelacionado {

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_DOCUMENTOID)
    private String idDocumento;

    @JacksonXmlProperty(isAttribute = true, localName = "Serie")
    private String serie;

    @JacksonXmlProperty(isAttribute = true, localName = "Folio")
    private String folio;

    @JacksonXmlProperty(isAttribute = true, localName = "MonedaDR")
    private String monedaDR;

    @JacksonXmlProperty(isAttribute = true, localName = "EquivalenciaDR")
    private BigDecimal equivalenciaDR;

    @JacksonXmlProperty(isAttribute = true, localName = "NumParcialidad")
    private Integer noParcialidad;

    @JacksonXmlProperty(isAttribute = true, localName = "ImpSaldoAnt")
    private BigDecimal saldoAnterior;

    @JacksonXmlProperty(isAttribute = true, localName = "ImpPagado")
    private BigDecimal pago;

    @JacksonXmlProperty(isAttribute = true, localName = "ImpSaldoInsoluto")
    private BigDecimal saldoInsoluto;

    @JacksonXmlProperty(isAttribute = true, localName = "ObjetoImpDR")
    private String objetoImpDR;

    @JacksonXmlProperty(localName = "ImpuestosDR")
    private ImpuestosDR impuestosDR;

}