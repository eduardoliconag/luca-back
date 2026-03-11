package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import lombok.Getter;
import lombok.Setter;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.XMLReembolsoProjection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class XMLReembolsoDTO {

    private Long idDato;
    private LocalDateTime fechaEmision;
    private String emisorRFC;
    private String catalogoUso;
    private String tipoComprobante;
    private String metodoPago;
    private Integer idFormaPago;
    private BigDecimal total;
    private String abonosBancarios = "-";
    private BigDecimal saldo;
    private Integer estatus;

    public XMLReembolsoDTO() {
    }

    public XMLReembolsoDTO(Long idDato, LocalDateTime fechaEmision, String emisorRFC, String catalogoUso,
                            String tipoComprobante, String metodoPago, Integer idFormaPago,
                            BigDecimal total, String abonosBancarios, BigDecimal saldo, Integer estatus) {
        this.idDato = idDato;
        this.fechaEmision = fechaEmision;
        this.emisorRFC = emisorRFC;
        this.catalogoUso = catalogoUso;
        this.tipoComprobante = tipoComprobante;
        this.metodoPago = metodoPago;
        this.idFormaPago = idFormaPago;
        this.total = total;
        this.abonosBancarios = abonosBancarios;
        this.saldo = saldo;
        this.estatus = estatus;
    }
    @Getter
    @Setter
    public static class filtro {
        private String emisor;
        private String uso;
        private String tipo;
        private String metodo;
        private Integer formaPago;
        private Integer page;

    }

    public static XMLReembolsoDTO fromProjection(XMLReembolsoProjection p) {
        return new XMLReembolsoDTO(
                p.getIdDato(),
                p.getFechaEmision(),
                p.getEmisorRFC(),
                p.getCatalogoUso(),
                p.getTipoComprobante(),
                p.getMetodoPago(),
                p.getIdFormaPago(),
                p.getTotal(),
                p.getAbonosBancarios(),
                p.getSaldo(),
                p.getEstatus()
        );
    }
}
