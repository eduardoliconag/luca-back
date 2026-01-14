package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.conceptos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Parte {

    @JacksonXmlProperty(isAttribute = true, localName = "ClaveProdServ")
    private String claveProdServ;

    @JacksonXmlProperty(isAttribute = true, localName = "NoIdentificacion")
    private String noIdentificacion; // SKU de la parte

    @JacksonXmlProperty(isAttribute = true, localName = "Cantidad")
    private BigDecimal cantidad;

    @JacksonXmlProperty(isAttribute = true, localName = "Unidad")
    private String unidad;

    @JacksonXmlProperty(isAttribute = true, localName = "Descripcion")
    private String descripcion;

    @JacksonXmlProperty(isAttribute = true, localName = "ValorUnitario")
    private BigDecimal valorUnitario;

    @JacksonXmlProperty(isAttribute = true, localName = "Importe")
    private BigDecimal importe;

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "InformacionAduanera")
    private List<InformacionAduanera> informacionAduanera;
}