package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DTOs;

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

    @JsonProperty("cambioCuenta")
    private List<CambioCuentaDTO> cambioCuenta;

    @JsonProperty("altaAbono")
    private List<AltaAbonoDTO> altaAbono;

    @JsonProperty("vinculacion")
    private List<VinculacionDTO> vinculacion;

    @JsonProperty("cambioEstatus")
    private List<CambioEstatusDTO> cambioEstatus;

    @Setter
    @Getter
    @AllArgsConstructor
    @ToString
    public static class CambioCuentaDTO {
        private Long id_dato_cfdi_xml_padre;
        private Long id_detalle;
        private Long id_cuenta_bancaria;
        private String id_forma_pago;
        private Integer advertencia;
    }

    @Setter
    @Getter
    @ToString
    public static class AltaAbonoDTO {
        private Long id_dato_cfdi_xml_padre;
        private Long id_cuenta_bancaria;
        private BigDecimal monto_pago;
        private Integer advertencia;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime fecha_pago;
        private Long id_registro_pago;
    }

    @Setter
    @Getter
    @ToString
    public static class VinculacionDTO {
        private Long id_dato_cfdi_xml_padre;  // El padre
        private Long id_registro_pago;  // El abono
        private List<Long> cfdis_vinculados;  // Lista de idsDetalles
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime fecha_pago; // Fecha
        private Long id_cuenta_bancaria;
        private Integer advertencia;
        private String id_forma_pago;
    }

    @Setter
    @Getter
    @ToString
    public static class CambioEstatusDTO {
        private Long id_detalle;
        private Long id_dato_cfdi_xml_padre;
        private Integer estatus;
    }
}

