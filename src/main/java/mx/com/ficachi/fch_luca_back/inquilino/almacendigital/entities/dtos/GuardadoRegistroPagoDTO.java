package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class GuardadoRegistroPagoDTO {

    private List<CambioCuentaDTO> cambioCuenta;
    private List<AltaAbonoDTO> altaAbono;
    private List<VinculacionDTO> vinculacion;
    private List<CambioEstatusDTO> cambioEstatus;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @ToString
    public static class CambioCuentaDTO {

        @JsonProperty("id_dato_cfdi_xml_padre")
        private Long idDatoCfdiXmlPadre;

        @JsonProperty("id_detalle")
        private Long idDetalle;

        @JsonProperty("id_cuenta_bancaria")
        private Long idCuentaBancaria;

        @JsonProperty("id_forma_pago")
        private String idFormaPago;

        private Integer advertencia;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @ToString
    public static class AltaAbonoDTO {

        @JsonProperty("id_dato_cfdi_xml_padre")
        private Long idDatoCfdiXmlPadre;

        @JsonProperty("id_cuenta_bancaria")
        private Long idCuentaBancaria;

        @JsonProperty("monto_pago")
        private BigDecimal montoPago;

        private Integer advertencia;

        @JsonProperty("fecha_pago")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime fechaPago;

        @JsonProperty("id_registro_pago")
        private Long idRegistroPago;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @ToString
    public static class VinculacionDTO {

        @JsonProperty("id_dato_cfdi_xml_padre")
        private Long idDatoCfdiXmlPadre;

        @JsonProperty("id_registro_pago")
        private Long idRegistroPago;

        @JsonProperty("cfdis_para_vincular")
        private List<Long> cfdisParaVincular;

        @JsonProperty("id_cuenta_bancaria")
        private Long idCuentaBancaria;

        private Integer advertencia;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @ToString
    public static class CambioEstatusDTO {

        @JsonProperty("id_detalle")
        private Long idDetalle;

        @JsonProperty("id_dato_cfdi_xml_padre")
        private Long idDatoCfdiXmlPadre;

        private Integer estatus;
    }
}