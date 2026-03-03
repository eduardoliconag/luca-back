package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.complementos.pagos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Totales {

    @JacksonXmlProperty(isAttribute = true, localName = "MontoTotalPagos")
    private BigDecimal montoTotalPagos;

    @JacksonXmlProperty(isAttribute = true, localName = "TotalRetencionesIVA")
    private BigDecimal totalRetencionesIVA;

    @JacksonXmlProperty(isAttribute = true, localName = "TotalRetencionesISR")
    private BigDecimal totalRetencionesISR;

    @JacksonXmlProperty(isAttribute = true, localName = "TotalRetencionesIEPS")
    private BigDecimal totalRetencionesIEPS;

    @JacksonXmlProperty(isAttribute = true, localName = "TotalTrasladosBaseIVA16")
    private BigDecimal totalTrasladosBaseIVA16;

    @JacksonXmlProperty(isAttribute = true, localName = "TotalTrasladosImpuestoIVA16")
    private BigDecimal totalTrasladosImpuestoIVA16;

    @JacksonXmlProperty(isAttribute = true, localName = "TotalTrasladosBaseIVA8")
    private BigDecimal totalTrasladosBaseIVA8;

    @JacksonXmlProperty(isAttribute = true, localName = "TotalTrasladosImpuestoIVA8")
    private BigDecimal totalTrasladosImpuestoIVA8;

    @JacksonXmlProperty(isAttribute = true, localName = "TotalTrasladosBaseIVA0")
    private BigDecimal totalTrasladosBaseIVA0;

    @JacksonXmlProperty(isAttribute = true, localName = "TotalTrasladosImpuestoIVA0")
    private BigDecimal totalTrasladosImpuestoIVA0;

    @JacksonXmlProperty(isAttribute = true, localName = "TotalTrasladosBaseIVAExento")
    private BigDecimal totalTrasladosBaseIVAExento;
}