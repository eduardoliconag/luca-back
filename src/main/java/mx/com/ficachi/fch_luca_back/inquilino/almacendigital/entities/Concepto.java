package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Concepto {

    @Getter
    @JacksonXmlProperty(isAttribute = true, localName = CFDI_DESCRIPCION)
    private String descripcion;

    @Getter
    @JacksonXmlProperty(isAttribute = true, localName = CFDI_CLAVEUNIDAD)
    private String claveUnidad;

    @Getter
    @JacksonXmlProperty(isAttribute = true, localName = CFDI_CLAVEPRODSERV)
    private String claveProdServ;

    @Setter
    @Getter
    @JacksonXmlProperty(isAttribute = true, localName = CFDI_CANTIDAD)
    private BigDecimal cantidad;

    @Getter
    @JacksonXmlProperty(isAttribute = true, localName = CFDI_VALORUNITARIO)
    private BigDecimal valorUnitario;

    @Getter
    @JacksonXmlProperty(isAttribute = true, localName = CFDI_DESCUENTO)
    private BigDecimal descuento;

    @Getter
    @JacksonXmlProperty(isAttribute = true, localName = "ObjetoImp")
    private String objetoImp;

    @Getter
    @JacksonXmlProperty(localName = CFDI_IMPUESTOS)
    private Impuestos impuestos;

    private BigDecimal subTotal;

    private BigDecimal total;

    public void setClaveProdServ(String claveProdServ) {
        this.claveProdServ = claveProdServ;
    }

    public void setClaveUnidad(String claveUnidad) {
        this.claveUnidad = claveUnidad;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
    }

    public void setValorUnitario(BigDecimal valorUnitario) {
        this.valorUnitario = valorUnitario;
    }

    public void setImpuestos(Impuestos impuestos) {
        this.impuestos = impuestos;
    }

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