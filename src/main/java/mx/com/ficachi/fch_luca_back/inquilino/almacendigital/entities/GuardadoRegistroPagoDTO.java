package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GuardadoRegistroPagoDTO {

    @JsonProperty("cambioCuenta")
    private List<CambioCuentaDTO> cambioCuenta;

    @JsonProperty("altaAbono")
    private List<AltaAbonoDTO> altaAbono;

    @JsonProperty("vinculacion")
    private List<VinculacionDTO> vinculacion;

    @JsonProperty("cambioEstatus")
    private List<CambioEstatusDTO> cambioEstatus;

    // AÑADE 'static' A TODAS LAS CLASES INTERNAS
    @Setter
    @Getter
    public static class CambioCuentaDTO {
        private Long id_dato_cfdi_xml_padre;
        private Long id_detalle;
        private Long id_cuenta_bancaria;
        private String id_forma_pago;
        private Integer advertencia;
    }

    @Setter
    @Getter
    public static class AltaAbonoDTO {
        private Long id_dato_cfdi_xml_padre;
        private Long id_cuenta_bancaria;
        private BigDecimal monto_pago;
        private Integer advertencia;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime fecha_pago;
    }

    @Setter
    @Getter
    public static class VinculacionDTO {
        private Long id_dato_cfdi_xml;  // El padre
        private Long id_registro_pago;  // El abono
        private List<Long> cfdis_vinculados;  // Lista de idsDetalles
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime fecha_pago; // Fecha
    }

    @Setter
    @Getter
    public static class CambioEstatusDTO {
        private Long id_registro_pago;
        private Integer estatus;
    }
}

