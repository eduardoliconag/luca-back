package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DTOs;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class IdentificacionXMLConsulta {

    private Long idDatoCfdiXml;

    private String emisorRFC;
    private String producto;
    private String uso;

    private BigDecimal impuestosTrasladadoIva;
    private BigDecimal impuestoTrasladadoIeps;
    private BigDecimal impuestosTrasladadoLocal;

    private BigDecimal impuestosRetenidoIva;
    private BigDecimal impuestoRetenidoIeps;
    private BigDecimal impuestoRetenidoIsr;
    private BigDecimal impuestosRetenidoLocal;

    private BigDecimal subtotal;
    private BigDecimal descuento;
    private BigDecimal total;

    private String fechaEmision;     // si después quieres, lo migras a LocalDate
    private String fechaTimbrado;

    private String centroDeCosto;
    private Long idCentroCosto;

    private String metodoPago;
    private String idFormaPago;

    private String uuid;
    private String tipoComprobante;

    private String serieFolio;
    private String serie;
    private String folio;

    private BigDecimal tipoCambio;
    private String idMoneda;

    private Integer estatus;
    private Integer advertencia;

}
