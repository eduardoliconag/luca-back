package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Entity
@Table(name="detalles_xml")
@JsonIgnoreProperties( ignoreUnknown = true)
public class DetallesXML {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle_xml")
    @JsonProperty( "id_detalle_xml")
    private Long idDetalleXml;

    @NotNull
    @Column(name = "id_dato_cfdi_xml")
    @JsonProperty ( "id_dato_cfdi_xml")
    private Long idDatoCfdiXml;

    @NotNull
    @Column(name = "producto")
    @JsonProperty ( "producto")
    private String producto;

    @NotNull
    @Column(name = "id_unidad_medida")
    @JsonProperty ( "id_unidad_medida")
    private String idUnidadMedida;

    @NotNull
    @Column(name = "id_clave_producto_servicio")
    @JsonProperty ( "id_clave_producto_servicio")
    private String idClaveProductoServicio;

    @NotNull
    @Column(name = "cantidad")
    @JsonProperty ( "cantidad")
    private BigDecimal cantidad = BigDecimal.ZERO;

    @NotNull
    @Column(name = "precio_unitario")
    @JsonProperty ( "precio_unitario")
    private BigDecimal precioUnitario = BigDecimal.ZERO;

    @NotNull
    @Column(name = "subtotal")
    @JsonProperty ( "subtotal")
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "descuento")
    @JsonProperty ( "descuento")
    private BigDecimal descuento = BigDecimal.ZERO;

    @Column(name = "impuesto_trasladado_iva")
    @JsonProperty ( "impuesto_trasladado_iva")
    private BigDecimal impuestoTrasladadoIva = BigDecimal.ZERO;

    @Column(name = "impuesto_trasladado_ieps")
    @JsonProperty ( "impuesto_trasladado_ieps")
    private BigDecimal impuestoTrasladadoIeps = BigDecimal.ZERO;

    @Column(name = "impuesto_retenido_iva")
    @JsonProperty ( "impuesto_retenido_iva")
    private BigDecimal impuestoRetenidoIva = BigDecimal.ZERO;

    @Column(name = "impuesto_retenido_isr")
    @JsonProperty ( "impuesto_retenido_isr")
    private BigDecimal impuestoRetenidoIsr = BigDecimal.ZERO;

    @Column(name = "impuesto_retenido_ieps")
    @JsonProperty ( "impuesto_retenido_ieps")
    private BigDecimal impuestoRetenidoIeps = BigDecimal.ZERO;

    @NotNull
    @Column(name = "total")
    @JsonProperty ( "total")
    private BigDecimal total = BigDecimal.ZERO;

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public BigDecimal getImpuestoTrasladadoIva() {
        return impuestoTrasladadoIva;
    }

    public void setImpuestoTrasladadoIva(BigDecimal impuestoTrasladadoIva) {
        this.impuestoTrasladadoIva = impuestoTrasladadoIva;
    }

    public BigDecimal getImpuestoTrasladadoIeps() {
        return impuestoTrasladadoIeps;
    }

    public void setImpuestoTrasladadoIeps(BigDecimal impuestoTrasladadoIeps) {
        this.impuestoTrasladadoIeps = impuestoTrasladadoIeps;
    }

    public BigDecimal getImpuestoRetenidoIva() {
        return impuestoRetenidoIva;
    }

    public void setImpuestoRetenidoIva(BigDecimal impuestoRetenidoIva) {
        this.impuestoRetenidoIva = impuestoRetenidoIva;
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

    public String getIdUnidadMedida() {
        return idUnidadMedida;
    }

    public void setIdUnidadMedida(String idUnidadMedida) {
        this.idUnidadMedida = idUnidadMedida;
    }

    public Long getIdDatoCfdiXml() {
        return idDatoCfdiXml;
    }

    public void setIdDatoCfdiXml(Long idDatoCfdiXml) {
        this.idDatoCfdiXml = idDatoCfdiXml;
    }

    public String getIdClaveProductoServicio() {
        return idClaveProductoServicio;
    }

    public void setIdClaveProductoServicio(String idClaveProductoServicio) {
        this.idClaveProductoServicio = idClaveProductoServicio;
    }

    public Long getIdDetalleXml() {
        return idDetalleXml;
    }

    public void setIdDetalleXml(Long idDetalleXml) {
        this.idDetalleXml = idDetalleXml;
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }
}