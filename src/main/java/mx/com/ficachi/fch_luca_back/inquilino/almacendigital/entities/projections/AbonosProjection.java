package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.AbonosManualesDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface AbonosProjection {

    Long getIdAbono();
    Long getIdPersona();
    String getEmisor();
    String getConcepto();
    BigDecimal getImporte();
    Long getIdAnexoGeneral();
    LocalDateTime getFechaReembolso();
    String getNombreAnexo();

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
