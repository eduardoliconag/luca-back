package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.ConsultaChequesDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface ConsultaChequesProjection {

    Integer getIdCheque();

    Integer getEstatus();

    LocalDateTime getFechaExpedicion();

    String getBeneficiario();

    String getCuentaOrigen();

    String getNoOperacion();

    String getReferencia();

    String getConcepto();

    BigDecimal getImporte();
    BigDecimal getVinculado();
    BigDecimal getPendVincular();

    default ConsultaChequesDTO toDto() {
        return new ConsultaChequesDTO(
                getIdCheque(),
                getEstatus(),
                getFechaExpedicion(),
                getBeneficiario(),
                getCuentaOrigen(),
                getNoOperacion(),
                getReferencia(),
                getConcepto(),
                getImporte(),
                getVinculado(),
                getPendVincular()
        );
    }

}
