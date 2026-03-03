package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class FacturasDTO {

    private Long idDatoXML;
    private LocalDateTime fecha;
    private String uso;
    private String formaPago;
    private DetalleTotalDTO detallesXML;
    private String tipo;
    private String moneda;
    private String pago;
    private String rfcEmisor;
    private String emisor;
    @Getter
    @Setter
    private CentroDeCostosDTO centroDeCostos;

}
