package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface XMLReembolsoProjection {

    Long getIdDato();

    LocalDateTime getFechaEmision();

    String getEmisorRFC();

    String getCatalogoUso();

    String getTipoComprobante();

    String getMetodoPago();

    Integer getIdFormaPago();

    BigDecimal getTotal();

    String getAbonosBancarios();

    BigDecimal getSaldo();

    Integer getEstatus();
}
