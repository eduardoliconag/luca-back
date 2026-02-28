package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import lombok.Getter;
import lombok.Setter;
import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;

import java.math.BigDecimal;

@Getter
@Setter
public class DetallesChequeVinculado {

    private Long idCheque;
    private BigDecimal totalXMLVinculados;
    private BigDecimal totalAbonosManuales;
    private BigDecimal totalCheque;

    private Paginacion<XMLReembolsoDTO> xmlVinculados;
}
