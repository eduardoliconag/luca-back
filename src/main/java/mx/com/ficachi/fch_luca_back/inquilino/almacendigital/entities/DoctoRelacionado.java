package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CFDI_DOCUMENTOID;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctoRelacionado {

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_DOCUMENTOID)
    private String idDocumento;

    @JacksonXmlProperty(isAttribute = true, localName = "NumParcialidad")
    private Integer noParcialidad;

    @JacksonXmlProperty(isAttribute = true, localName = "ImpSaldoAnt")
    private BigDecimal saldoAnterior;

    @JacksonXmlProperty(isAttribute = true, localName = "ImpPagado")
    private BigDecimal pago;

    @JacksonXmlProperty(isAttribute = true, localName = "ImpSaldoInsoluto")
    private BigDecimal saldoInsoluto;

}