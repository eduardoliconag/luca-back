package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.sql.Timestamp;

@Setter
@Getter
@Entity
@Table(name="registro_pago")
@JsonIgnoreProperties(ignoreUnknown = true)
public class RegistroPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = REGISTROPAGO_ID)
    @JsonProperty(REGISTROPAGO_ID)
    private Long idRegistroPago;

    @NotNull
    @Column(name=USUARIOGENERAL_ID)
    @JsonProperty(USUARIOGENERAL_ID)
    private Long idUsuarioGeneral;

    @Column(name=DATOSCFDIXML_ID)
    @JsonProperty(DATOSCFDIXML_ID)
    private Long idDatoCfdiXml;

    @Column (name = REGISTROPAGO_IDDATOFDIINFERIOR)
    @JsonProperty(REGISTROPAGO_IDDATOFDIINFERIOR)
    private Long idDatoCfdiXmlInferior;

    @Column (name = REGISTROPAGO_IDDETALLE)
    @JsonProperty(REGISTROPAGO_IDDETALLE)
    private Long idDetalleXml;

    @Column(name=FORMAPAGO_ID)
    @JsonProperty(FORMAPAGO_ID)
    private String idFormaPago;

    @Column(name = CUENTABANCARIA_ID)
    @JsonProperty(CUENTABANCARIA_ID)
    private Long idCuentaBancaria;

    @NotNull
    @Column(name=REGISTROPAGO_MONTOPAGO)
    @JsonProperty(REGISTROPAGO_MONTOPAGO)
    private BigDecimal montoPago;

    @Column(name=REGISTROPAGO_FECHAPAGO)
    @JsonProperty(REGISTROPAGO_FECHAPAGO)
    private Timestamp fechaPago;

    @NotNull
    @Column(name = REGISTROPAGO_TIPO)
    @JsonProperty(REGISTROPAGO_TIPO)
    private String tipoRegistroPago;

    // 'Estatus Oficial del SAT donde:1= Vigente, 0=Cancelado'
    @NotNull
    @Column(name = REGISTROPAGO_ESTATUSSAT)
    @JsonProperty(REGISTROPAGO_ESTATUSSAT)
    private Integer estatusSat;

    // Estatus que tiene el XML en el ERP donde: 0=Cancelado, 1=Vigente, 2=Descartado, 4=Descartado y Cancelado
    @NotNull
    @Column(name = REGISTROPAGO_ESTATUS)
    @JsonProperty(REGISTROPAGO_ESTATUS)
    private Integer estatus;

    // Campo que indicará si al subir el XML mostró una de las advertencias configuradas. Donde 1=Sí y 0=No
    @Column(name = REGISTROPAGO_ADVERTENCIA)
    @JsonProperty(REGISTROPAGO_ADVERTENCIA)
    private Integer advertencia;


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"idRegistroPago\": ").append(idRegistroPago).append(", ");
        sb.append("\"idUsuarioGeneral\": ").append(idUsuarioGeneral).append(", ");
        sb.append("\"idDatoCfdiXml\": ").append(idDatoCfdiXml).append(", ");
        sb.append("\"idDatoCfdiXmlInferior\": ").append(idDatoCfdiXmlInferior).append(", ");
        sb.append("\"idFormaPago\": ").append(idFormaPago).append(", ");
        sb.append("\"idCuentaBancaria\": ").append(idCuentaBancaria).append(", ");
        sb.append("\"MontoPago\": ").append(montoPago).append(", ");
        sb.append("\"fechaPago\": \"").append(fechaPago).append("\", "); // Entre comillas por ser fecha
        sb.append("\"tipoRegistroPago\": \"").append(tipoRegistroPago).append("\", ");
        sb.append("\"estatusSat\": \"").append(estatusSat).append("\", ");
        sb.append("\"estatus\": \"").append(estatus).append("\", ");
        sb.append("\"advertencia\": \"").append(advertencia).append("\"");
        sb.append("}");
        return sb.toString();
    }




}
