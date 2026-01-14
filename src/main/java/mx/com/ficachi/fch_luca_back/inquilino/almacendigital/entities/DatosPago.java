package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.sql.Timestamp;

import java.math.BigDecimal;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@Table(name="datos_pago")
@JsonIgnoreProperties( ignoreUnknown = true)
public class DatosPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DATOSPAGO_ID)
    @JsonProperty(DATOSPAGO_ID)
    private Long idDatoPago;

    @NotNull
    @Column(name = DATOSPAGO_IDDATOSCFDIXML)
    @JsonProperty(DATOSPAGO_IDDATOSCFDIXML)
    private Long idDatoCfdiXml;

    @NotNull
    @Column(name = DATOSPAGO_METODO_PAGO)
    @JsonProperty(DATOSPAGO_METODO_PAGO)
    private String metodoPago;

    @NotNull
    @Column(name = DATOSPAGO_FECHAPAGO)
    @JsonProperty(DATOSPAGO_FECHAPAGO)
    private Timestamp fechaPago;

    @NotNull
    @Column(name = DATOSPAGO_FORMAPAGO)
    @JsonProperty(DATOSPAGO_FORMAPAGO)
    private String formaPago;

    @NotNull
    @Column(name = DATOSPAGO_MONEDA)
    @JsonProperty(DATOSPAGO_MONEDA)
    private String moneda;

    @NotNull
    @Column(name = DATOSPAGO_MONTO)
    @JsonProperty(DATOSPAGO_MONTO)
    private BigDecimal monto;

    @Column(name = DATOSPAGO_IMPUESTORETENIDOIEPS)
    @JsonProperty(DATOSPAGO_IMPUESTORETENIDOIEPS)
    private BigDecimal impuestosRetenidoIeps = BigDecimal.ZERO;

    @Column(name = DATOSPAGO_IMPUESTOSRETENIDOIVA)
    @JsonProperty(DATOSPAGO_IMPUESTOSRETENIDOIVA)
    private BigDecimal impuestosRetenidoIva = BigDecimal.ZERO;

    @Column(name = DATOSPAGO_IMPUESTOSTRASLADADOIVA)
    @JsonProperty(DATOSPAGO_IMPUESTOSTRASLADADOIVA)
    private BigDecimal impuestosTrasladadoIva = BigDecimal.ZERO;

    @Column(name = DATOSPAGO_IMPUESTOTRASLADADOIEPS)
    @JsonProperty(DATOSPAGO_IMPUESTOTRASLADADOIEPS)
    private BigDecimal impuestosTrasladadoIeps = BigDecimal.ZERO;

    @NotNull
    @Column(name = DATOSPAGO_TOTAL)
    @JsonProperty(DATOSPAGO_TOTAL)
    private BigDecimal total = BigDecimal.ZERO;
}
