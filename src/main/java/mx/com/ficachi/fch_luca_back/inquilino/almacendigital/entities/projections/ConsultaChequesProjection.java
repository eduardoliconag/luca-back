package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.consultaChequesDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface ConsultaChequesProjection {

    Integer getIdCheque();

    LocalDateTime getFechaExpedicion();

    String getBeneficiario();

    String getCuentaOrigen();

    String getNoOperacion();

    String getReferencia();

    String getConcepto();

    BigDecimal getImporte();

    default consultaChequesDTO toDto() {
        return new consultaChequesDTO(
                getIdCheque(),
                getFechaExpedicion(),
                getBeneficiario(),
                getCuentaOrigen(),
                getNoOperacion(),
                getReferencia(),
                getConcepto(),
                getImporte()
        );
    }

}
