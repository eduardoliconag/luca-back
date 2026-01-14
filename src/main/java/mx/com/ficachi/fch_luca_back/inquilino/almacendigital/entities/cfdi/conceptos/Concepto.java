package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.conceptos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.impuestos.Impuestos;

import java.math.BigDecimal;
import java.util.List;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Concepto {

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_DESCRIPCION)
    private String descripcion;

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_CLAVEUNIDAD)
    private String claveUnidad;


    @JacksonXmlProperty(isAttribute = true, localName = CFDI_CLAVEPRODSERV)
    private String claveProdServ;


    @JacksonXmlProperty(isAttribute = true, localName = CFDI_CANTIDAD)
    private BigDecimal cantidad;

    @JacksonXmlProperty(isAttribute = true, localName = CFDI_VALORUNITARIO)
    private BigDecimal valorUnitario;


    @JacksonXmlProperty(isAttribute = true, localName = CFDI_DESCUENTO)
    private BigDecimal descuento;


    @JacksonXmlProperty(isAttribute = true, localName = "ObjetoImp")
    private String objetoImp;

    @JacksonXmlProperty(localName = CFDI_IMPUESTOS)
    private Impuestos impuestos;

    @JacksonXmlProperty(isAttribute = true, localName = "NoIdentificacion")
    private String noIdentificacion;

    @JacksonXmlProperty(localName = "CuentaPredial")
    private CuentaPredial cuentaPredial;

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "InformacionAduanera")
    private List<InformacionAduanera> informacionAduanera;

    @JacksonXmlProperty(localName = "ACuentaTerceros")
    private ACuentaTerceros aCuentaTerceros;

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "Parte")
    private List<Parte> partes;

    private BigDecimal subTotal;

    private BigDecimal total;

    /**
     * Se debe utilizar si se desea asignarle un valor a la variable 'subTotal'.
     */
    private void calcularSubTotal(){
        subTotal = cantidad.multiply(valorUnitario);
        if (descuento != null) {
            subTotal = subTotal.subtract(descuento);
        }
    }

    public BigDecimal getSubTotal() {
        if(subTotal == null){
            calcularSubTotal();
        }
        return subTotal;
    }

    /**
     * Se encarga de añadirle los impuestos al subtotal para obtener el total.
     */
    private void calcularTotal(){
        total = getSubTotal();
        if(impuestos != null) {
            if (impuestos.getTrasladado() != null) {
                total = total.add(impuestos.getTrasladado().getTotal());
            }
            if (impuestos.getRetencion() != null) {
                total = total.subtract(impuestos.getRetencion().getTotal());
            }
        }
    }

    public BigDecimal getTotal() {
        if(total == null){
            calcularTotal();
        }
        return total;
    }
}