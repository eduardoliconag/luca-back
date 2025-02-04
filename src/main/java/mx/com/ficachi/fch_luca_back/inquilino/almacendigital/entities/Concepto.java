package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Concepto {

    @JacksonXmlProperty(isAttribute = true, localName = "Descripcion")
    private String descripcion;

    @JacksonXmlProperty(isAttribute = true, localName = "ClaveUnidad")
    private String claveUnidad;

    @JacksonXmlProperty(isAttribute = true, localName = "ClaveProdServ")
    private String claveProdServ;

    @JacksonXmlProperty(isAttribute = true, localName = "Cantidad")
    private BigDecimal cantidad;

    @JacksonXmlProperty(isAttribute = true, localName = "ValorUnitario")
    private BigDecimal valorUnitario;

    @JacksonXmlProperty(isAttribute = true, localName = "Descuento")
    private BigDecimal descuento;

    @JacksonXmlProperty(localName = "Impuestos")
    private Impuestos impuestos;

    private BigDecimal subTotal;

    private BigDecimal total;

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }

    public String getClaveProdServ() {
        return claveProdServ;
    }

    public void setClaveProdServ(String claveProdServ) {
        this.claveProdServ = claveProdServ;
    }

    public String getClaveUnidad() {
        return claveUnidad;
    }

    public void setClaveUnidad(String claveUnidad) {
        this.claveUnidad = claveUnidad;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
    }

    public BigDecimal getValorUnitario() {
        return valorUnitario;
    }

    public void setValorUnitario(BigDecimal valorUnitario) {
        this.valorUnitario = valorUnitario;
    }

    public Impuestos getImpuestos() {
        return impuestos;
    }

    public void setImpuestos(Impuestos impuestos) {
        this.impuestos = impuestos;
    }

    /**
     * Se debe utilizar este método si se desea asignarle un valor a la variable 'subTotal'.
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