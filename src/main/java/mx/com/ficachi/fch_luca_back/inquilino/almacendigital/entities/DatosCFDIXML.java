package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.sql.Timestamp;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@Table(name="datos_cfdi_xml")
@JsonIgnoreProperties( ignoreUnknown = true)
public class DatosCFDIXML {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DATOSCFDIXML_ID)
    @JsonProperty(DATOSCFDIXML_ID)
    private Long idDatoCfdiXml;

    @NotNull
    @Column(name = CATALOGOCFDI_ID)
    @JsonProperty ( CATALOGOCFDI_ID)
    private String idCatalogoCfdi;

    @NotNull
    @Column(name = USUARIOGENERAL_ID)
    @JsonProperty ( USUARIOGENERAL_ID)
    private Long idUsuarioGeneral;

    @NotNull
    @Column(name = MONEDA_ID)
    @JsonProperty ( MONEDA_ID)
    private String idMoneda;

    @Column(name = FORMAPAGO_ID)
    @JsonProperty (FORMAPAGO_ID)
    private String idFormaPago;

    @NotNull
    @Column(name = ARCHIVO_ID)
    @JsonProperty ( ARCHIVO_ID)
    private Long idArchivo;

    @NotNull
    @Column(name = CATALOGOUSOCFDI_ID)
    @JsonProperty ( CATALOGOUSOCFDI_ID)
    private String idCatalogoUsoCFDI;

    @NotNull
    @Column(name = DATOSCFDIXML_FECHAEMISION)
    @JsonProperty ( DATOSCFDIXML_FECHAEMISION)
    private Timestamp fechaEmision;

    @NotNull
    @Column(name = DATOSCFDIXML_FECHATIMBRADO)
    @JsonProperty ( DATOSCFDIXML_FECHATIMBRADO)
    private Timestamp fechaTimbrado;

    @NotNull
    @Column(name = DATOSCFDIXML_FECHAALTA)
    @JsonProperty ( DATOSCFDIXML_FECHAALTA)
    private Timestamp fechaAlta;

    @Column( name = DATOSCFDIXML_FECHAPAGO)
    @JsonProperty ( DATOSCFDIXML_FECHAPAGO)
    private Timestamp fechapago;

    @Column(name = MORAL_RAZONSOCIAL)
    @JsonProperty ( MORAL_RAZONSOCIAL)
    private String razonSocial;

    @Column(name = CADENA_NOMBRE_COMPLETO)
    @JsonProperty ( CADENA_NOMBRE_COMPLETO)
    private String nombreCompleto;

    @NotNull
    @Column(name = DATOSCFDIXML_RFCEMISOR)
    @JsonProperty ( DATOSCFDIXML_RFCEMISOR)
    private String rfcEmisor;

    @NotNull
    @Column(name = DATOSCFDIXML_RFCRECEPTOR)
    @JsonProperty ( DATOSCFDIXML_RFCRECEPTOR)
    private String rfcReceptor;

    @NotNull
    @Column(name = DATOSCFDIXML_TOTAL)
    @JsonProperty ( DATOSCFDIXML_TOTAL)
    private BigDecimal total = BigDecimal.ZERO;

    @NotNull
    @Column(name = DATOSCFDIXML_ESTATUSSAT)
    @JsonProperty ( DATOSCFDIXML_ESTATUSSAT)
    private int estatusSat;

    @NotNull
    @Column(name = KEY_ESTATUS)
    @JsonProperty ( KEY_ESTATUS)
    private int estatus;

    @Column(name = DATOSCFDIXML_SERIE)
    @JsonProperty ( DATOSCFDIXML_SERIE)
    private String serie;

    @Column(name = DATOSCFDIXML_FOLIO)
    @JsonProperty ( DATOSCFDIXML_FOLIO)
    private String folio;

    @Column(name = DATOSCFDIXML_TIPOCOMPROBANTE)
    @JsonProperty ( DATOSCFDIXML_TIPOCOMPROBANTE)
    private String tipoComprobante;

    @Column(name = DATOSCFDIXML_METODOPAGO)
    @JsonProperty ( DATOSCFDIXML_METODOPAGO)
    private String metodoPago;

    @Column(name = DATOSCFDIXML_SUBTOTAL)
    @JsonProperty ( DATOSCFDIXML_SUBTOTAL)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = DATOSCFDIXML_IMPUESTOSRETENIDOIVA)
    @JsonProperty ( DATOSCFDIXML_IMPUESTOSRETENIDOIVA)
    private BigDecimal impuestosRetenidoIva = BigDecimal.ZERO;

    @Column(name = DATOSCFDIXML_IMPUESTORETENIDOISR)
    @JsonProperty ( DATOSCFDIXML_IMPUESTORETENIDOISR)
    private BigDecimal impuestoRetenidoIsr = BigDecimal.ZERO;

    @Column(name = DATOSCFDIXML_IMPUESTORETENIDOIEPS)
    @JsonProperty ( DATOSCFDIXML_IMPUESTORETENIDOIEPS)
    private BigDecimal impuestoRetenidoIeps = BigDecimal.ZERO;

    @Column(name = DATOSCFDIXML_IMPUESTOSRETENIDOLOCAL)
    @JsonProperty ( DATOSCFDIXML_IMPUESTOSRETENIDOLOCAL)
    private BigDecimal impuestosRetenidoLocal = BigDecimal.ZERO;

    @Column(name = DATOSCFDIXML_IMPUESTOSTRASLADADOIVA)
    @JsonProperty ( DATOSCFDIXML_IMPUESTOSTRASLADADOIVA)
    private BigDecimal impuestosTrasladadoIva = BigDecimal.ZERO;

    @Column(name = DATOSCFDIXML_IMPUESTOTRASLADADOIEPS)
    @JsonProperty ( DATOSCFDIXML_IMPUESTOTRASLADADOIEPS)
    private BigDecimal impuestoTrasladadoIeps = BigDecimal.ZERO;

    @Column(name = DATOSCFDIXML_IMPUESTOSTRASLADADOLOCAL)
    @JsonProperty ( DATOSCFDIXML_IMPUESTOSTRASLADADOLOCAL)
    private BigDecimal impuestosTrasladadoLocal = BigDecimal.ZERO;

    @Column(name = DATOSCFDIXML_DESCUENTO)
    @JsonProperty ( DATOSCFDIXML_DESCUENTO)
    private BigDecimal descuento = BigDecimal.ZERO;

    @Column(name = DATOSCFDIXML_IDTIPOREGIMEN)
    @JsonProperty ( DATOSCFDIXML_IDTIPOREGIMEN)
    private Integer idTipoRegimen;

    @Column(name = DATOSCFDIXML_LUGAR_EXPEDICION)
    @JsonProperty ( DATOSCFDIXML_LUGAR_EXPEDICION)
    private Integer lugarExpedicion;

    @Column(name = DATOSCFDIXML_TIPO_CAMBIO)
    @JsonProperty ( DATOSCFDIXML_TIPO_CAMBIO)
    private BigDecimal tipoCambio;

    @Column(name = DATOSCFDIXML_ADVERTENCIA)
    @JsonProperty ( DATOSCFDIXML_ADVERTENCIA)
    private int advertencia;
}