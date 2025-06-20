package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Entity
@Table(name = "exportacion_detalles_xml")
public class ExportacionDetallesXML {

    @Id
    @Column(name = "id_detalle_xml")
    private Long idDetalleXml;

    @Column(name = "fecha")
    private Date fecha;

    @Column(name = "emisor_RFC")
    private String emisorRFC;

    @Column(name = "estatus")
    private String estatus;

    @Column(name = "uso")
    private String uso;

    @Column(name = "tipo")
    private String tipo;

    @Column(name = "metodo_pago")
    private String metodoPago;

    @Column(name = "forma_pago")
    private Integer formaPago;

    @Column(name = "producto")
    private String producto;

    @Column(name = "UUUID_serie_folio")
    private String UUUIDserieFolio;

    @Column(name = "serie_folio")
    private String serieFolio;

    @Column(name = "centro_de_costos")
    private String centroDeCostos;

    @Column(name ="subtotal")
    private BigDecimal subtotal;

    @Column(name ="descuento")
    private BigDecimal descuento;

    @Column(name = "impuesto_trasladado_iva")
    private BigDecimal impuestoTrasladadoIva;

    @Column(name = "impuesto_trasladado_ieps")
    private BigDecimal impuestoTrasladadoIeps;

    @Column(name ="impuesto_retenido_iva")
    private BigDecimal impuestoRetenidoIva;

    @Column(name = "impuesto_retenido_isr")
    private BigDecimal impuestoRetenidoIsr;

    @Column(name = "impuesto_retenido_ieps")
    private BigDecimal impuestoRetenidoIeps;

    @Column(name = "total")
    private BigDecimal total;

}
