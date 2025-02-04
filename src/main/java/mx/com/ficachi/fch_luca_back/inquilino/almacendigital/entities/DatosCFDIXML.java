package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name="datos_cfdi_xml")
@JsonIgnoreProperties( ignoreUnknown = true)
public class DatosCFDIXML {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_dato_cfdi_xml")
    @JsonProperty( "id_dato_cfdi_xml")
    private Long idDatoCfdiXml;

    @NotNull
    @Column(name = "id_catalogo_cfdi")
    @JsonProperty ( "id_catalogo_cfdi")
    private String idCatalogoCfdi;

    @NotNull
    @Column(name = "id_usuario_general")
    @JsonProperty ( "id_usuario_general")
    private Long idUsuarioGeneral;

    @NotNull
    @Column(name = "id_moneda")
    @JsonProperty ( "id_moneda")
    private String idMoneda;

    @Column(name = "id_forma_pago")
    @JsonProperty ( "id_forma_pago")
    private String idFormaPago;

    @NotNull
    @Column(name = "id_archivo")
    @JsonProperty ( "id_archivo")
    private Long idArchivo;

    @NotNull
    @Column(name = "fecha_timbrado")
    @JsonProperty ( "fecha_timbrado")
    private LocalDateTime fechaTimbrado;

    @NotNull
    @Column(name = "fecha_alta")
    @JsonProperty ( "fecha_alta")
    private LocalDateTime fechaAlta;

    @NotNull
    @Column(name = "RFC_emisor")
    @JsonProperty ( "RFC_emisor")
    private String rfcEmisor;

    @NotNull
    @Column(name = "RFC_receptor")
    @JsonProperty ( "RFC_receptor")
    private String rfcReceptor;

    @NotNull
    @Column(name = "total")
    @JsonProperty ( "total")
    private BigDecimal total = BigDecimal.ZERO;

    @NotNull
    @Column(name = "estatus_sat")
    @JsonProperty ( "estatus_sat")
    private int estatusSat;

    @NotNull
    @Column(name = "estatus")
    @JsonProperty ( "estatus")
    private int estatus;

    @Column(name = "serie")
    @JsonProperty ( "serie")
    private String serie;

    @Column(name = "folio")
    @JsonProperty ( "folio")
    private String folio;

    @Column(name = "tipo_comprobante")
    @JsonProperty ( "tipo_comprobante")
    private String tipoComprobante;

    @Column(name = "metodo_pago")
    @JsonProperty ( "metodo_pago")
    private String metodoPago;

    @Column(name = "subtotal")
    @JsonProperty ( "subtotal")
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "impuestos_retenido_iva")
    @JsonProperty ( "impuestos_retenido_iva")
    private BigDecimal impuestosRetenidoIva = BigDecimal.ZERO;

    @Column(name = "impuesto_retenido_isr")
    @JsonProperty ( "impuesto_retenido_isr")
    private BigDecimal impuestoRetenidoIsr = BigDecimal.ZERO;

    @Column(name = "impuesto_retenido_ieps")
    @JsonProperty ( "impuesto_retenido_ieps")
    private BigDecimal impuestoRetenidoIeps = BigDecimal.ZERO;

    @Column(name = "impuestos_retenido_local")
    @JsonProperty ( "impuestos_retenido_local")
    private BigDecimal impuestosRetenidoLocal = BigDecimal.ZERO;

    @Column(name = "impuestos_trasladado_iva")
    @JsonProperty ( "impuestos_trasladado_iva")
    private BigDecimal impuestosTrasladadoIva = BigDecimal.ZERO;

    @Column(name = "impuesto_trasladado_ieps")
    @JsonProperty ( "impuesto_trasladado_ieps")
    private BigDecimal impuestoTrasladadoIeps = BigDecimal.ZERO;

    @Column(name = "impuestos_trasladado_local")
    @JsonProperty ( "impuestos_trasladado_local")
    private BigDecimal impuestosTrasladadoLocal = BigDecimal.ZERO;

    @Column(name = "descuento")
    @JsonProperty ( "descuento")
    private BigDecimal descuento = BigDecimal.ZERO;

    public String getIdCatalogoCfdi() {
        return idCatalogoCfdi;
    }

    public void setIdCatalogoCfdi(String idCatalogoCfdi) {
        this.idCatalogoCfdi = idCatalogoCfdi;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getTipoComprobante() {
        return tipoComprobante;
    }

    public void setTipoComprobante(String tipoComprobante) {
        this.tipoComprobante = tipoComprobante;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public String getSerie() {
        return serie;
    }

    public void setSerie(String serie) {
        this.serie = serie;
    }

    public String getRfcReceptor() {
        return rfcReceptor;
    }

    public void setRfcReceptor(String rfcReceptor) {
        this.rfcReceptor = rfcReceptor;
    }

    public String getRfcEmisor() {
        return rfcEmisor;
    }

    public void setRfcEmisor(String rfcEmisor) {
        this.rfcEmisor = rfcEmisor;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public BigDecimal getImpuestosTrasladadoLocal() {
        return impuestosTrasladadoLocal;
    }

    public void setImpuestosTrasladadoLocal(BigDecimal impuestosTrasladadoLocal) {
        this.impuestosTrasladadoLocal = impuestosTrasladadoLocal;
    }

    public BigDecimal getImpuestoTrasladadoIeps() {
        return impuestoTrasladadoIeps;
    }

    public void setImpuestoTrasladadoIeps(BigDecimal impuestoTrasladadoIeps) {
        this.impuestoTrasladadoIeps = impuestoTrasladadoIeps;
    }

    public BigDecimal getImpuestosTrasladadoIva() {
        return impuestosTrasladadoIva;
    }

    public void setImpuestosTrasladadoIva(BigDecimal impuestosTrasladadoIva) {
        this.impuestosTrasladadoIva = impuestosTrasladadoIva;
    }

    public BigDecimal getImpuestosRetenidoIva() {
        return impuestosRetenidoIva;
    }

    public void setImpuestosRetenidoIva(BigDecimal impuestosRetenidoIva) {
        this.impuestosRetenidoIva = impuestosRetenidoIva;
    }

    public BigDecimal getImpuestoRetenidoIsr() {
        return impuestoRetenidoIsr;
    }

    public void setImpuestoRetenidoIsr(BigDecimal impuestoRetenidoIsr) {
        this.impuestoRetenidoIsr = impuestoRetenidoIsr;
    }

    public BigDecimal getImpuestoRetenidoIeps() {
        return impuestoRetenidoIeps;
    }

    public void setImpuestoRetenidoIeps(BigDecimal impuestoRetenidoIeps) {
        this.impuestoRetenidoIeps = impuestoRetenidoIeps;
    }

    public BigDecimal getImpuestosRetenidoLocal() {
        return impuestosRetenidoLocal;
    }

    public void setImpuestosRetenidoLocal(BigDecimal impuestosRetenidoLocal) {
        this.impuestosRetenidoLocal = impuestosRetenidoLocal;
    }

    public Long getIdUsuarioGeneral() {
        return idUsuarioGeneral;
    }

    public void setIdUsuarioGeneral(Long idUsuarioGeneral) {
        this.idUsuarioGeneral = idUsuarioGeneral;
    }

    public String getIdMoneda() {
        return idMoneda;
    }

    public void setIdMoneda(String idMoneda) {
        this.idMoneda = idMoneda;
    }

    public String getIdFormaPago() {
        return idFormaPago;
    }

    public void setIdFormaPago(String idFormaPago) {
        this.idFormaPago = idFormaPago;
    }

    public Long getIdDatoCfdiXml() {
        return idDatoCfdiXml;
    }

    public void setIdDatoCfdiXml(Long idDatoCfdiXml) {
        this.idDatoCfdiXml = idDatoCfdiXml;
    }

    public Long getIdArchivo() {
        return idArchivo;
    }

    public void setIdArchivo(Long idArchivo) {
        this.idArchivo = idArchivo;
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = folio;
    }

    public LocalDateTime getFechaTimbrado() {
        return fechaTimbrado;
    }

    public void setFechaTimbrado(LocalDateTime fechaTimbrado) {
        this.fechaTimbrado = fechaTimbrado;
    }

    public LocalDateTime getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(LocalDateTime fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public int getEstatusSat() {
        return estatusSat;
    }

    public void setEstatusSat(int estatusSat) {
        this.estatusSat = estatusSat;
    }

    public int getEstatus() {
        return estatus;
    }

    public void setEstatus(int estatus) {
        this.estatus = estatus;
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
    }
}