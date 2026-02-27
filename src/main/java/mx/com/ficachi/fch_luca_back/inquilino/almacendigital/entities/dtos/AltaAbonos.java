package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class AltaAbonos {

    private Long idAbono;
    private LocalDateTime fechaAbono;
    private BigDecimal importe;
    private Long idPersona;
    private String concepto;
    private Long idAnexoGeneral;
    private Long idCheque;

}
