package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.CentroDeCostosDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.DetalleTotalDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.FacturasDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.ProductosDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface FacturaProjection {

    Long getIdDatoXML();

    LocalDateTime getFecha();

    String getUso();

    String getFormaPago();

    BigDecimal getSubtotal();

    BigDecimal getDescuentoTotal();

    BigDecimal getTotal();

    String getTipo();

    String getMoneda();

    String getPago();

    String getRfcEmisor();

    String getEmisor();

    BigDecimal getTrasladado();

    BigDecimal getRetenido();

    String getCentroDeCostos();

    Long getIdCentroDeCostos();

    default FacturasDTO toDto() {
        FacturasDTO dto = new FacturasDTO();

        dto.setIdDatoXML(getIdDatoXML());
        dto.setFecha(getFecha());
        dto.setUso(getUso());
        dto.setFormaPago(getFormaPago());

        // detalleTotal (anidado)
        DetalleTotalDTO detalle = new DetalleTotalDTO();
        detalle.setDescuento(getDescuentoTotal());
        detalle.setTotal(getTotal());
        detalle.setTrasladado(getTrasladado());
        detalle.setSubtotal(getSubtotal());
        detalle.setRetenido(getRetenido());
        detalle.setIdMoneda(getMoneda());
        dto.setDetallesXML(detalle);

        dto.setTipo(getTipo());
        dto.setMoneda(getMoneda());
        dto.setPago(getPago());
        dto.setRfcEmisor(getRfcEmisor());
        dto.setEmisor(getEmisor());

        // centroDeCostos (anidado)
        CentroDeCostosDTO cc = new CentroDeCostosDTO();
        cc.setNombre(getCentroDeCostos());
        cc.setId(getIdCentroDeCostos());
        dto.setCentroDeCostos(cc);

        return dto;
    }

}
