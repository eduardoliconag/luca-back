package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.AbonosManualesDTO;

import java.math.BigDecimal;

public interface AbonosProjection {

    Long getIdAbono();
    String getEmisor();
    String getConcepto();
    BigDecimal getImporte();
    Long getIdAnexoGeneral();

    default AbonosManualesDTO toDto() {
        return new AbonosManualesDTO(
                getIdAbono(),
                getEmisor(),
                getConcepto(),
                getImporte(),
                getIdAnexoGeneral()
        );
    }
}
