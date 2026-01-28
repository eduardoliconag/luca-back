package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
        private Long id_dato_cfdi_xml_hijo;
        private Long id_detalle;
        private Long id_cuenta_bancaria;
        private String id_forma_pago; //
        private Integer advertencia;
    }

    @Setter
    @Getter
    public class AltaAbonoDTO {
        private Long id_dato_cfdi_xml_padre;
        private Integer id_cuenta_bancaria;
        private String fecha_pago;
        private Double monto_pago;
        private Integer advertencia;
    }

    @Setter
    @Getter
    public class VinculacionDTO {
        private Long id_dato_cfdi_xml;
        private Integer id_registro_pago;
        private String fecha_pago;
        private List<Integer> cfdis_vinculados;

    }

    @Setter
    @Getter
    public class CambioEstatusDTO {
        private Integer id;
        private Integer estatus;
    }

}


