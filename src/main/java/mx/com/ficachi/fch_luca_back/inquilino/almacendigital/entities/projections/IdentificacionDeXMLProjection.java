package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface IdentificacionDeXMLProjection {
    Long getIdDatoCFDIXML();
    String getFecha();
    LocalDate getFechaConFormato();
    Integer getPeriodo();
    Integer getEjercicio();
    String getEmisor();
    String getUuid();
    String getUso();
    String getTipo();
    String getMetodoPago();
    String getFormaPago();
    String getProducto();
    String getNombres();
    String getCentroDeCosto();
    BigDecimal getSubTotal();
    BigDecimal getDescuento();
    BigDecimal getImpuestoTrasladado();
    BigDecimal getImpuestoRetenido();
    BigDecimal getTotal();
    String getMoneda();
    Integer getEstatus();
}