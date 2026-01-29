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


    @Setter
    @Getter
    public class CambioCuentaDTO {
        private Long id_dato_cfdi_xml_padre;
        private Long id_detalle;
        private Long id_cuenta_bancaria;
        private String id_forma_pago; //
        private Integer advertencia;
    }

    @Setter
    @Getter
    public class AltaAbonoDTO {
        private Long id_dato_cfdi_xml_padre;
        private Long id_cuenta_bancaria;
        BigDecimal monto_pago;
        private Integer advertencia;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime fecha_pago;
    }

    @Setter
    @Getter
    public class VinculacionDTO {
        private Long id_dato_cfdi_xml;
        private Long id_registro_pago;
        private List<Long> cfdis_vinculados;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime fecha_pago;
    }

    @Setter
    @Getter
    public class CambioEstatusDTO {
        private Long id_registro_pago;
        private Integer estatus;
    }

}


