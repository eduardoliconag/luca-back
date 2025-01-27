package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JacksonXmlRootElement(localName = "Comprobante")
public class CFDI {

    @JacksonXmlProperty(isAttribute = true, localName = "Version")
    private String version;

    @JacksonXmlProperty(localName = "Complemento")
    private Complemento complemento;

    @JacksonXmlProperty(isAttribute = true, localName = "TipoDeComprobante")
    private String tipoDeComprobante;

    @JacksonXmlProperty(localName = "Emisor")
    private Emisor emisor;

    @JacksonXmlProperty(localName = "Receptor")
    private Receptor receptor;

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "CfdiRelacionados")
    private List<CfdiRelacionados> cfdiRelacionados;

    @JacksonXmlProperty(isAttribute = true, localName = "Folio")
    private String folio;

    @JacksonXmlProperty(isAttribute = true, localName = "Serie")
    private String serie;

    @JacksonXmlProperty(isAttribute = true, localName = "SubTotal")
    private BigDecimal subTotal;

    @JacksonXmlProperty(isAttribute = true, localName = "Moneda")
    private String moneda;

    @JacksonXmlProperty(isAttribute = true, localName = "FormaPago")
    private String formaPago;

    @JacksonXmlProperty(isAttribute = true, localName = "Total")
    private BigDecimal total;

    @JacksonXmlProperty(isAttribute = true, localName = "MetodoPago")
    private String metodoPago;

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getTipoDeComprobante() {
        return tipoDeComprobante;
    }

    public void setTipoDeComprobante(String tipoDeComprobante) {
        this.tipoDeComprobante = tipoDeComprobante;
    }

    public Complemento getComplemento() {
        return complemento;
    }

    public void setComplemento(Complemento complemento) {
        this.complemento = complemento;
    }

    public BigDecimal getSubTotal() {
        return subTotal;
    }

    public void setSubTotal(BigDecimal subTotal) {
        this.subTotal = subTotal;
    }

    public String getSerie() {
        return serie;
    }

    public void setSerie(String serie) {
        this.serie = serie;
    }

    public Receptor getReceptor() {
        return receptor;
    }

    public void setReceptor(Receptor receptor) {
        this.receptor = receptor;
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = folio;
    }

    public Emisor getEmisor() {
        return emisor;
    }

    public void setEmisor(Emisor emisor) {
        this.emisor = emisor;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }

    public String getFormaPago() {
        return formaPago;
    }

    public void setFormaPago(String formaPago) {
        this.formaPago = formaPago;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public List<CfdiRelacionados> getCfdiRelacionados() {
        return cfdiRelacionados;
    }

    public void setCfdiRelacionados(List<CfdiRelacionados> cfdiRelacionados) {
        this.cfdiRelacionados = cfdiRelacionados;
    }

    @Override
    public String toString() {
        StringBuilder resultado = new StringBuilder();
        resultado.append("CFDI{\n" +
                "   Version = '" + version + "'\n" +
                "   Tipo de Comprobante = '" + tipoDeComprobante + "'\n" +
                "   UUID = '" + complemento.getTimbreFiscalDigital().getUuid() + "'\n" +
                "   RFC Emisor = '" + emisor.getRfc() + "'\n" +
                "   RFC Receptor = '" + receptor.getRfc() + "'\n" +
                "   Fecha de Timbrado = '" + complemento.getTimbreFiscalDigital().getFechaTimbrado() + "'\n" +
                "   Folio = '" + folio + "'\n" +
                "   Serie = '" + serie + "'\n" +
                "   Sub Total = '" + subTotal + "'\n" +
                "   Moneda = '" + moneda + "'\n" +
                "   Forma de Pago = '" + formaPago + "'\n" +
                "   Total = '" + total + "'\n" +
                "   Metodo de Pago = '" + metodoPago + "'\n");
        if(cfdiRelacionados != null){
            resultado.append("   RELACIONES [\n");
            cfdiRelacionados.forEach(relacion ->
                    resultado.append("      Tipo Relación = '" + relacion.getTipoRelacion() + "'\n" +
                            "      UUID = '" + relacion.getRelacionado().getUuid() + "'\n"));
            resultado.append("   ] \n");
        }
        resultado.append("}");
        return resultado.toString();
    }
}