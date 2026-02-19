package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.CentroDeCostosDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.DetalleTotalDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.ProductosDTO;

import java.math.BigDecimal;

public interface ProductosProjection {

    Long getIdDetalleXML();
    String getProducto();
    String getClaveDescripcion();
    BigDecimal getCantidad();
    BigDecimal getPrecioU();
    BigDecimal getDescuento();
    BigDecimal getTotalProd();

    String getMoneda();

    BigDecimal getTrasladado();
    BigDecimal getRetenido();
    BigDecimal getSubtotal();
    BigDecimal getTotal();

    String getNombre();
    Long getId();

    default ProductosDTO toDto() {
        ProductosDTO dto = new ProductosDTO();

        dto.setClaveDescripcion(getClaveDescripcion());
        dto.setDescuento(getDescuento());
        dto.setCantidad(getCantidad());
        dto.setProducto(getProducto());
        dto.setIdMoneda(getMoneda());
        dto.setIdDetalleXML(getIdDetalleXML());
        dto.setTotalProd(getTotalProd());
        dto.setPrecioU(getPrecioU());

        // detalleTotal (anidado)
        DetalleTotalDTO detalle = new DetalleTotalDTO();
        detalle.setDescuento(getDescuento());
        detalle.setTotal(getTotal());
        detalle.setTrasladado(getTrasladado());
        detalle.setSubtotal(getSubtotal());
        detalle.setRetenido(getRetenido());
        detalle.setIdMoneda(getMoneda());
        dto.setDetalleTotal(detalle);

        // centroDeCostos (anidado)
        CentroDeCostosDTO cc = new CentroDeCostosDTO();
        cc.setNombre(getNombre());
        cc.setId(getId());
        dto.setCentroDeCostos(cc);

        return dto;
    }

}
