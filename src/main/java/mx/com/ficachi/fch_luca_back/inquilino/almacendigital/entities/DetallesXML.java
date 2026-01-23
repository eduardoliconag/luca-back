package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@Table(name="detalles_xml")
@JsonIgnoreProperties( ignoreUnknown = true)
public class DetallesXML {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DETALLESXML_ID)
    @JsonProperty( DETALLESXML_ID)
    private Long idDetalleXml;

    @NotNull
    @Column(name = DATOSCFDIXML_ID)
    @JsonProperty ( DATOSCFDIXML_ID)
    private Long idDatoCfdiXml;

    @NotNull
    @Column(name = DETALLESXML_PRODUCTO)
    @JsonProperty ( DETALLESXML_PRODUCTO)
    private String producto;

    @NotNull
    @Column(name = UNIDADMEDIDA_ID)
    @JsonProperty ( UNIDADMEDIDA_ID)
    private String idUnidadMedida;

    @NotNull
    @Column(name = CLAVEPRODUCTOSERVICIO_ID)
    @JsonProperty ( CLAVEPRODUCTOSERVICIO_ID)
    private String idClaveProductoServicio;


    @Column(name = MONEDA_ID)
    @JsonProperty ( MONEDA_ID)
    private String idMoneda;


    @NotNull
    @Column(name = DETALLESXML_CANTIDAD)
    @JsonProperty ( DETALLESXML_CANTIDAD)
    private BigDecimal cantidad = BigDecimal.ZERO;

    @NotNull
    @Column(name = DETALLESXML_PRECIOUNITARIO)
    @JsonProperty ( DETALLESXML_PRECIOUNITARIO)
    private BigDecimal precioUnitario = BigDecimal.ZERO;

    @NotNull
    @Column(name = DATOSCFDIXML_SUBTOTAL)
    @JsonProperty ( DATOSCFDIXML_SUBTOTAL)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = DATOSCFDIXML_DESCUENTO)
    @JsonProperty ( DATOSCFDIXML_DESCUENTO)
    private BigDecimal descuento = BigDecimal.ZERO;

    @Column(name = DETALLESXML_IMPUESTOTRASLADADOIVA)
    @JsonProperty ( DETALLESXML_IMPUESTOTRASLADADOIVA)
    private BigDecimal impuestoTrasladadoIva = BigDecimal.ZERO;

    @Column(name = DATOSCFDIXML_IMPUESTOTRASLADADOIEPS)
    @JsonProperty ( DATOSCFDIXML_IMPUESTOTRASLADADOIEPS)
    private BigDecimal impuestoTrasladadoIeps = BigDecimal.ZERO;

    @Column(name = DETALLESXML_IMPUESTORETENIDOIVA)
    @JsonProperty ( DETALLESXML_IMPUESTORETENIDOIVA)
    private BigDecimal impuestoRetenidoIva = BigDecimal.ZERO;

    @Column(name = DATOSCFDIXML_IMPUESTORETENIDOISR)
    @JsonProperty ( DATOSCFDIXML_IMPUESTORETENIDOISR)
    private BigDecimal impuestoRetenidoIsr = BigDecimal.ZERO;

    @Column(name = DATOSCFDIXML_IMPUESTORETENIDOIEPS)
    @JsonProperty ( DATOSCFDIXML_IMPUESTORETENIDOIEPS)
    private BigDecimal impuestoRetenidoIeps = BigDecimal.ZERO;

    @NotNull
    @Column(name = DATOSCFDIXML_TOTAL)
    @JsonProperty ( DATOSCFDIXML_TOTAL)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(name = DATOSCFDIXML_IDCENTROCOSTOS)
    @JsonProperty ( DATOSCFDIXML_IDCENTROCOSTOS)
    private Long idCentroCosto;

    @Column(name = DETALLESXML_FECHAPAGO)
    @JsonProperty ( DETALLESXML_FECHAPAGO)
    private String fechapago;

    @Column(name = DETALLESXML_FORMAPAGO)
    @JsonProperty ( DETALLESXML_FORMAPAGO)
    private String formaPago;

    @Column(name = DETALLESXML_METODOPAGO)
    @JsonProperty ( DETALLESXML_METODOPAGO)
    private String metodoPago;

    @Column(name = DETALLESXML_MONTO)
    @JsonProperty ( DETALLESXML_MONTO)
    private BigDecimal montoPago = BigDecimal.ZERO;

    @Column(name = DETALLESXML_IDDATOPAGO)
    @JsonProperty ( DETALLESXML_IDDATOPAGO)
    private Long idDatoPago;

    @Column(name = DETALLESXML_IDJERARQUIA)
    @JsonProperty ( DETALLESXML_IDJERARQUIA)
    private Long idJerarquia;
}