package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections;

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

    String getId_moneda();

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
        dto.setIdMoneda(getId_moneda());
        dto.setIdDetalleXML(getIdDetalleXML());
        dto.setTotalProd(getTotalProd());
        dto.setPrecioU(getPrecioU());

        // detalleTotal (anidado)
        ProductosDTO.DetalleTotalDTO detalle = new ProductosDTO.DetalleTotalDTO();
        detalle.setDescuento(getDescuento());
        detalle.setTotal(getTotal());
        detalle.setTrasladado(getTrasladado());
        detalle.setSubtotal(getSubtotal());
        detalle.setRetenido(getRetenido());
        detalle.setIdMoneda(getId_moneda());
        dto.setDetalleTotal(detalle);

        // centroDeCostos (anidado)
        ProductosDTO.CentroDeCostosDTO cc = new ProductosDTO.CentroDeCostosDTO();
        cc.setNombre(getNombre());
        cc.setId(getId());
        dto.setCentroDeCostos(cc);

        return dto;
    }

}
