package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class AbonosManualesDTO {

    private Long idAbono;
    private String emisor;
    private String concepto;
    private BigDecimal importe;
    private Long idAnexoGeneral;
}
