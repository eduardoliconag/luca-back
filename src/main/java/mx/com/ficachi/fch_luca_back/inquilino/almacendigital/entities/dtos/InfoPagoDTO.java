package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import java.math.BigDecimal;
import java.sql.Timestamp;

public interface InfoPagoDTO {
    Long getIdDatoCfdiXml();
    Long getIdDetalleXml();
    String getFormaPago();
    Timestamp getFechaPagoFull();
    BigDecimal getMonto();
    Integer getEstatus();
    Integer getEstatusSat();
    Integer getAdvertencia();
    Long getCuentaBancariaId();
}