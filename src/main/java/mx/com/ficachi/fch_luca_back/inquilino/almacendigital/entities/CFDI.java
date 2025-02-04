package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import org.apache.poi.ss.formula.functions.Subtotal;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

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
    private RFC emisor;

    @JacksonXmlProperty(localName = "Receptor")
    private RFC receptor;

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

    @JacksonXmlProperty(localName = "Impuestos")
    private Impuestos impuestos;

    @JacksonXmlProperty(isAttribute = true, localName = "Descuento")
    private BigDecimal descuento;

    @JacksonXmlProperty(localName = "Conceptos")
    private Conceptos concepto;

    private Long idArchivo;

    private Long idUsuarioGeneral;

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

    public RFC getReceptor() {
        return receptor;
    }

    public void setReceptor(RFC receptor) {
        this.receptor = receptor;
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = folio;
    }

    public RFC getEmisor() {
        return emisor;
    }

    public void setEmisor(RFC emisor) {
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

    public Impuestos getImpuestos() {
        return impuestos;
    }

    public void setImpuestos(Impuestos impuestos) {
        this.impuestos = impuestos;
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
    }

    public Conceptos getConcepto() {
        return concepto;
    }

    public void setConcepto(Conceptos concepto) {
        this.concepto = concepto;
    }

    public Long getIdArchivo() {
        return idArchivo;
    }

    public void setIdArchivo(Long idArchivo) {
        this.idArchivo = idArchivo;
    }

    public Long getIdUsuarioGeneral() {
        return idUsuarioGeneral;
    }

    public void setIdUsuarioGeneral(Long idUsuarioGeneral) {
        this.idUsuarioGeneral = idUsuarioGeneral;
    }

    @Override
    public String toString() {
        StringBuilder resultado = new StringBuilder();
        resultado.append(String.format(
                "CFDI{\n   Version = '%s'\n   Tipo de Comprobante = '%s'\n   UUID = '%s'\n   RFC Emisor = '%s'\n   " +
                        "RFC Receptor = '%s'\n   Fecha de Timbrado = '%s'\n   Folio = '%s'\n   Serie = '%s'\n   " +
                        "Sub Total = '%s'\n   Moneda = '%s'\n   Forma de Pago = '%s'\n   Total = '%s'\n   " +
                        "Metodo de Pago = '%s'\n   Descuento = '%s'\n",
                version, tipoDeComprobante, complemento.getTimbreFiscalDigital().getUuid(),
                emisor.getRfc(), receptor.getRfc(), complemento.getTimbreFiscalDigital().getFechaTimbrado(),
                folio, serie, subTotal, moneda, formaPago, total, metodoPago, descuento
        ));

        appendCfdiRelacionados(resultado);
        appendConceptos(resultado);
        appendRelacionPagos(resultado);
        appendImpuestosLocales(resultado);
        appendImpuestos(resultado);

        resultado.append("}");
        return resultado.toString();
    }

    /**
     * En caso que existan CFDI relacionados se imprimen con el siguiente formato.
     *    RELACIONES [
     *       Tipo Relación = ''
     *       UUID = ''
     *    ]
     */
    private void appendCfdiRelacionados(StringBuilder resultado) {
        if (cfdiRelacionados != null) {
            resultado.append("   RELACIONES [\n");
            cfdiRelacionados.forEach(relacion ->
                    resultado.append(String.format("      Tipo Relación = '%s'\n      UUID = '%s'\n",
                            relacion.getTipoRelacion(), relacion.getRelacionado().getUuid())));
            resultado.append("   ] \n");
        }
    }

    /**
     * Se imprimen todos los conceptos con el siguiente formato.
     *    CONCEPTO(S) [
     *       Descripción = ''
     *       ClaveUnidad = ''
     *       ClaveProdServ = ''
     *       Cantidad = ''
     *       ValorUnitario = ''
     *       SubTotal = ''
     *       Descuento = ''
     *       Total = ''
     *    ]
     */
    private void appendConceptos(StringBuilder resultado) {
        resultado.append("   CONCEPTO(S) [\n");
        concepto.getConceptos().forEach(concp -> {

            resultado.append(String.format(
                    "      Descripción = '%s'\n      ClaveUnidad = '%s'\n      ClaveProdServ = '%s'\n      " +
                            "Cantidad = '%s'\n      ValorUnitario = '%s'\n      SubTotal = '%s'\n",
                    concp.getDescripcion(), concp.getClaveUnidad(), concp.getClaveProdServ(),
                    concp.getCantidad(), concp.getValorUnitario(), concp.getSubTotal()
            ));

            if (concp.getDescuento() != null) {
                resultado.append(String.format("      Descuento = '%s'\n", concp.getDescuento()));
            }

            if (concp.getImpuestos() != null) {
                retenciones(resultado, concp.getImpuestos().getRetencion(), true);
                trasladados(resultado, concp.getImpuestos().getTrasladado(), true);
            }

            resultado.append(String.format("      Total = '%s'\n\n", concp.getTotal()));
        });
        resultado.append("   ]\n");
    }

    /**
     * Cuando se tiene un CFDI de tipo 'P' y cuenta con relaciones entonces se imprimen de la siguiente manera.
     *    RELACIONES PAGOS [
     *       Tipo Relación = 'P01'
     *       UUID = ''
     *    ]
     */
    private void appendRelacionPagos(StringBuilder resultado) {
        if (complemento.getPagos() != null) {
            resultado.append("   RELACIONES PAGOS [\n");
            complemento.getPagos().getPago().getDoctoRelacionado().forEach(relacion ->
                    resultado.append(String.format("      Tipo Relación = 'P01'\n      UUID = '%s'\n",
                            relacion.getIdDocumento())));
            resultado.append("   ] \n");
        }
    }

    /**
     * Cuando se cuenta con impuestos Locales se imprimen de la siguiente manera.
     *    TotalImpuestosLocalesRetenidos = ''
     *    TotalImpuestosLocalesTrasladados = ''
     */
    private void appendImpuestosLocales(StringBuilder resultado) {
        ImpuestosLocales impLoc = complemento.getImpuestosLocales();
        if (impLoc != null) {
            if (impLoc.getTotaldeRetenciones() != null) {
                resultado.append(String.format("   TotalImpuestosLocalesRetenidos = '%s'\n", impLoc.getTotaldeRetenciones()));
            }
            if (impLoc.getTotaldeTraslados() != null) {
                resultado.append(String.format("   TotalImpuestosLocalesTrasladados = '%s'\n", impLoc.getTotaldeTraslados()));
            }
        }
    }

    /**
     * En caso que existan impuestos se manda a llamar este método el cual se hará cargo de imprimirlos dependiendo si
     *  son por traslado o retención.
     */
    private void appendImpuestos(StringBuilder resultado) {
        if (impuestos != null) {
            retenciones(resultado, impuestos.getRetencion(), false);
            trasladados(resultado, impuestos.getTrasladado(), false);
        }
    }

    /**
     * Imprime las retenciones que se encuentren y en caso que sea llamado a nivel de concepto devolvera la suma de las
     *   mismas.
     *   TotalImpuestosRetenidos = ''
     *       ImpuestosRetenidosISR = ''
     *       ImpuestosRetenidosIVA = ''
     *       ImpuestosRetenidosIEPS = ''
      */
    private void retenciones(StringBuilder resultado, Retencion reten, boolean isConceptLevel) {

        if (reten != null) {

            if (!isConceptLevel) {
                resultado.append(String.format("   TotalImpuestosRetenidos = '%s'\n", impuestos.getTotalImpuestosRetenidos()));
            }

            resultado.append(String.format(
                    "      ImpuestosRetenidosISR = '%s'\n      ImpuestosRetenidosIVA = '%s'\n      ImpuestosRetenidosIEPS = '%s'\n",
                    reten.getIsr(), reten.getIva(), reten.getIeps()
            ));
        }
    }

    /**
     * Imprime los trasladados que se encuentren y en caso que sea llamado a nivel de concepto devolvera la suma de los
     *   mismos.
     *   TotalImpuestosTrasladados = ''
     *       ImpuestosTrasladadosIVA = ''
     *       ImpuestosTrasladadosIEPS = ''
     */
    private void trasladados(StringBuilder resultado, Traslado trasl, boolean isConceptLevel) {

        if (trasl != null) {

            if (!isConceptLevel) {
                resultado.append(String.format("   TotalImpuestosTrasladados = '%s'\n", impuestos.getTotalImpuestosTrasladados()));
            }

            resultado.append(String.format(
                    "      ImpuestosTrasladadosIVA = '%s'\n      ImpuestosTrasladadosIEPS = '%s'\n",
                    trasl.getIva(), trasl.getIeps()
            ));
        }
    }

}