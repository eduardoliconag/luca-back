package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DetallesXML;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.ProductosProjection;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml.DetallesXMLServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Repository
public interface DetallesXMLRepository extends JpaRepository<DetallesXML, Long> {

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT * from detalles_xml where id_dato_cfdi_xml = :id
            """, nativeQuery = true)
    List<Map<String, Object>> obtenerListaDetallesXML(@Param("id") long id);

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT id_dato_cfdi_xml from datos_cfdi_xml where id_dato_cfdi_xml = :id LIMIT 1
            """, nativeQuery = true)
    int cosnultarIdDatoCFDI(@Param("id") long id);

    @Transactional(readOnly = true)
    @Query(value = """
    SELECT DISTINCT
        dcx.id_dato_cfdi_xml AS idDatoCfdiXml,
        dcx.estatus AS estatus,
        DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') as fecha_emision,
        DATE_FORMAT(dcx.fecha_timbrado, '%d-%m-%Y') as fecha_timbrado,
        CONCAT_WS('-', dcx.serie, dcx.folio) as serie_folio,
        dcx.serie as serie,
        dcx.folio as folio,
        Concat(dcx.razon_social , ' - ', dcx.RFC_emisor) as emisor_RFC,
        dcx.id_catalogo_cfdi as UUID,
        cuc.id_catalogo_uso_cfdi as uso,
        dcx.tipo_comprobante,
        dcx.metodo_pago,
        dcx.id_moneda,
        dcx.id_forma_pago,
        dcx.tipo_cambio,
        dx.producto,
        cc.nombre AS centro_de_costo,
        dx.subtotal,
        dx.descuento,
        dx.impuesto_trasladado_iva,
        dx.impuesto_trasladado_ieps,
        dcx.impuestos_trasladado_local,
        dx.impuesto_retenido_iva,
        dx.impuesto_retenido_ieps,
        dx.impuesto_retenido_isr,
        dcx.impuestos_retenido_local,
        dx.total,
        dcx.advertencia
    FROM detalles_xml dx
    JOIN datos_cfdi_xml dcx ON dx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
    JOIN fch_luca_general.catalogo_uso_cfdi cuc ON cuc.id_catalogo_uso_cfdi = dcx.id_catalogo_uso_cfdi
    LEFT JOIN centros_de_costos cc ON cc.id_centro_de_costo = dx.id_centro_de_costo
    WHERE
        (:fechaEmision IS NULL OR DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') LIKE CONCAT('%', :fechaEmision, '%'))
        AND (:fechaTimbrado IS NULL OR DATE_FORMAT(dcx.fecha_timbrado, '%d-%m-%Y') LIKE CONCAT('%', :fechaTimbrado, '%'))
        AND (((:serie IS NULL OR dcx.serie = :serie) AND (:folio IS NULL OR dcx.folio = :folio)))
        AND (:serieFolio IS NULL OR (dcx.serie LIKE CONCAT('%', :serieFolio, '%') OR dcx.folio LIKE CONCAT('%', :serieFolio, '%')))
        AND (:emisor IS NULL OR CONCAT(dcx.razon_social , ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%'))
        AND (:uso IS NULL OR cuc.id_catalogo_uso_cfdi = :uso)
        AND (:tipo IS NULL OR dcx.tipo_comprobante = :tipo)
        AND (:metodo IS NULL OR dcx.metodo_pago = :metodo)
        AND (:formaPago IS NULL OR dcx.id_forma_pago = :formaPago)
        AND (:producto IS NULL OR dx.producto LIKE CONCAT('%', :producto, '%'))
        AND (:centro IS NULL OR dx.id_centro_de_costo = :centro)
        AND (
            (:filtrarNulos = FALSE AND (:estatus IS NULL OR dcx.estatus = :estatus))
            OR (:filtrarNulos = TRUE AND dcx.estatus IS NULL)
        )
        AND dcx.id_dato_cfdi_xml IN :idsABuscar
    """, nativeQuery = true)
    List<Map<String, Object>> obtenerFacturasPorIds(
            @Param("idsABuscar") List<Long> idsABuscar,
            @Param("fechaEmision") String fechaEmision,
            @Param("fechaTimbrado") String fechaTimbrado,
            @Param("serieFolio") String serieFolio,
            @Param("emisor") String emisor,
            @Param("uso") String uso,
            @Param("tipo") String tipo,
            @Param("metodo") String metodo,
            @Param("formaPago") Integer formaPago,
            @Param("producto") String producto,
            @Param("centro") Integer centro,
            @Param("estatus") Integer estatus,
            @Param("filtrarNulos") boolean filtrarNulos,
            @Param("serie") String serie,
            @Param("folio") String folio
    );

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE detalles_xml 
        SET id_centro_de_costo = :idCentroCostos 
        WHERE id_detalle_xml IN :ids
                """, nativeQuery = true)
    void actualizarCentroDeCostoParaIds(
            @Param("ids") List<Long> ids,
            @Param("idCentroCostos") Long idCentroCostos
    );

    @Query(value = """
            SELECT id_dato_cfdi_xml FROM detalles_xml where id_detalle_xml = :id;
            """, nativeQuery = true)
    Long getIdDatoCfdiXml(@Param("id" ) Long id);

    @Query(value = """
            SELECT total FROM detalles_xml where id_detalle_xml = :id;
            """, nativeQuery = true)
    BigDecimal getTotalDetalle(@Param("id" ) Long id);


    @Modifying
    @Transactional
    @Query(value = """
        UPDATE detalles_xml SET id_centro_de_costo = :idCentroCostos 
        WHERE id_detalle_xml = :id
                """, nativeQuery = true)
    void actualizarCentroDeCostoDeUnId(
            @Param("id") Long id,
            @Param("idCentroCostos") Long idCentroCostos
    );

    @Transactional(readOnly = true)
    @Query(value = """
    SELECT DISTINCT 
        dcx.id_dato_cfdi_xml AS idDatoCfdiXml, 
        dcx.estatus AS estatus,
        DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') as fecha_emision,
        DATE_FORMAT(dcx.fecha_timbrado, '%d-%m-%Y') as fecha_timbrado,
        CONCAT_WS('-', dcx.serie, dcx.folio) as serie_folio,    
        dcx.serie as serie,
        dcx.folio as folio, 
        Concat(dcx.razon_social , ' - ', dcx.RFC_emisor) as emisor_RFC,
        dcx.id_catalogo_cfdi as UUID,
        cuc.id_catalogo_uso_cfdi as uso,
        dcx.tipo_comprobante,
        dcx.metodo_pago,
        dcx.id_moneda,
        dcx.id_forma_pago,
        dcx.tipo_cambio,
        dx.producto,
        cc.nombre AS centro_de_costo,
        dx.subtotal,
        dx.descuento,
        dx.impuesto_trasladado_iva,
        dx.impuesto_trasladado_ieps,
        dcx.impuestos_trasladado_local,
        dx.impuesto_retenido_iva,
        dx.impuesto_retenido_ieps,
        dx.impuesto_retenido_isr,
        dcx.impuestos_retenido_local,
        dx.total,
        dcx.advertencia
    FROM detalles_xml dx
    JOIN datos_cfdi_xml dcx ON dx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
    JOIN fch_luca_general.catalogo_uso_cfdi cuc ON cuc.id_catalogo_uso_cfdi = dcx.id_catalogo_uso_cfdi
    LEFT JOIN centros_de_costos cc ON cc.id_centro_de_costo = dx.id_centro_de_costo
    WHERE 
        (:fechaEmision IS NULL OR DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') LIKE CONCAT('%', :fechaEmision, '%'))
        AND (:fechaTimbrado IS NULL OR DATE_FORMAT(dcx.fecha_timbrado, '%d-%m-%Y') LIKE CONCAT('%', :fechaTimbrado, '%'))
        AND (((:serie IS NULL OR dcx.serie = :serie) AND (:folio IS NULL OR dcx.folio = :folio)))
        AND (:serieFolio IS NULL OR (dcx.serie LIKE CONCAT('%', :serieFolio, '%') OR dcx.folio LIKE CONCAT('%', :serieFolio, '%')))
        AND (:emisor IS NULL OR CONCAT(dcx.razon_social , ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%'))
        AND (:uso IS NULL OR cuc.id_catalogo_uso_cfdi = :uso)
        AND (:tipo IS NULL OR dcx.tipo_comprobante = :tipo)
        AND (:metodo IS NULL OR dcx.metodo_pago = :metodo)
        AND (:formaPago IS NULL OR dcx.id_forma_pago = :formaPago)
        AND (:producto IS NULL OR dx.producto LIKE CONCAT('%', :producto, '%'))
        AND (:centro IS NULL OR dx.id_centro_de_costo = :centro)
        AND (
            (:filtrarNulos = FALSE AND (:estatus IS NULL OR dcx.estatus = :estatus))
            OR (:filtrarNulos = TRUE AND dcx.estatus IS NULL)
        )
    """, nativeQuery = true)
    List<Map<String, Object>> obtenerTodosDetallesXML_SinPaginacion(
            @Param("fechaEmision") String fechaEmision,
            @Param("fechaTimbrado") String fechaTimbrado,
            @Param("serieFolio") String serieFolio,
            @Param("emisor") String emisor,
            @Param("uso") String uso,
            @Param("tipo") String tipo,
            @Param("metodo") String metodo,
            @Param("formaPago") Integer formaPago,
            @Param("producto") String producto,
            @Param("centro") Integer centro,
            @Param("estatus") Integer estatus,
            @Param("filtrarNulos") boolean filtrarNulos,
            @Param("serie") String serie,
            @Param("folio") String folio
    );

    @Query(value = """
        SELECT 
            id_detalle_xml AS idDetalleXML,
            producto AS producto,
            id_clave_producto_servicio AS claveDescripcion, 
            cantidad AS cantidad,
            precio_unitario AS precioU, 
            descuento AS descuento,
            total AS totalProd
        FROM detalles_xml 
        WHERE id_detalle_xml IN (:idsDetalleXML)
        ORDER BY id_detalle_xml
    """, nativeQuery = true)
    List<Map<String, Object>> findProductosByIds(
            @Param("idsDetalleXML") List<Long> idsDetalleXML);

    @Query(value = """
        SELECT
    dx.id_detalle_xml AS idDetalleXML,
    dx.producto AS producto,
    dx.id_clave_producto_servicio AS claveDescripcion,
    dx.cantidad AS cantidad,
    dx.precio_unitario AS precioU,
    dx.descuento AS descuento,
    dx.total AS totalProd,
    dcx.id_moneda as id_moneda,
    SUM(dx.impuesto_trasladado_iva + dx.impuesto_trasladado_ieps) AS trasladado,
    SUM(dx.impuesto_retenido_iva + dx.impuesto_retenido_isr + dx.impuesto_retenido_ieps) AS retenido,
    dx.descuento,
    dx.subtotal,
    dx.total,
    cc.nombre AS nombre,
	cc.id_centro_de_costo AS id
    FROM datos_cfdi_xml dcx
	LEFT JOIN detalles_xml dx ON dx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
	LEFT JOIN centros_de_costos cc ON dx.id_centro_de_costo = cc.id_centro_de_costo
            WHERE dcx.id_dato_cfdi_xml = :idDato
        AND (:producto IS NULL OR dx.producto LIKE CONCAT('%', :producto, '%'))
        group by dx.id_detalle_xml, dcx.id_moneda
    """,
            countQuery = """
        SELECT COUNT(DISTINCT dx.id_detalle_xml)
        FROM datos_cfdi_xml dcx
        LEFT JOIN detalles_xml dx ON dx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
        WHERE dcx.id_dato_cfdi_xml = :idDato
          AND (:producto IS NULL OR dx.producto LIKE CONCAT('%', :producto, '%'))

""", nativeQuery = true)
    Page<ProductosProjection> findProductos(
            @Param("idDato") Long idDato,
            @Param("producto") String producto,
            Pageable pageable);

    @Query(value = """
            SELECT
                    SUM(dx.impuesto_trasladado_iva+dx.impuesto_trasladado_ieps) AS trasladado,
                    SUM(dx.impuesto_retenido_iva+dx.impuesto_retenido_isr+dx.impuesto_retenido_ieps) AS retenido,
                    dx.descuento,
                    dx.subtotal,
                    dx.total,
                    dcx.id_moneda
                FROM datos_cfdi_xml dcx
        		LEFT JOIN detalles_xml dx ON dx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
                WHERE id_detalle_xml = :idDetalleXML
        """, nativeQuery = true)
    Map<String, Object> findProductoTotalDetalleById(@Param("idDetalleXML") Long idDetalleXML);

    @Query(value = """
            SELECT
        		cc.nombre AS nombre,
                cc.id_centro_de_costo AS id
            FROM detalles_xml dx
            LEFT JOIN centros_de_costos cc ON dx.id_centro_de_costo = cc.id_centro_de_costo
            WHERE dx.id_detalle_xml = :idDetalleXML
        """, nativeQuery = true)
    Map<String, Object> findProductoCentroCostoDetalleById(@Param("idDetalleXML") Long idDetalleXML);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE detalles_xml
            SET id_centro_de_costo = :idCentroCosto
            WHERE id_detalle_xml = :idDetalle;
        """, nativeQuery = true)
    void cambiarCentroCosto(@Param("idCentroCosto") Long idCentroCosto,
                            @Param("idDetalle") Long idDetalle);

    @Query(value = """
        SELECT
            id_centro_de_costo
        FROM detalles_xml
        WHERE id_detalle_xml = :idDetalle
        """, nativeQuery = true)
    Long findCentrosCostobyDetalle(@Param("idDetalle") Long idDetalle);

    @Query(value = """
        SELECT id_detalle_xml AS idDetalle,
        	id_dato_cfdi_xml AS idDato,
        	id_centro_de_costo AS idCentroCosto
        FROM detalles_xml
        WHERE id_dato_cfdi_xml IN :idDato
        """, nativeQuery = true)
    List<DetallesXMLServiceImpl.ProductoProyeccion> findDatosCentroCosto(@Param("idDato") List<Long> idDato);

    @Query(value = """
        SELECT id_detalle_xml AS idDetalle,
        	id_dato_cfdi_xml AS idDato,
        	id_centro_de_costo AS idCentroCosto
        FROM detalles_xml
        WHERE id_dato_cfdi_xml = :idDato
        """, nativeQuery = true)
    List<DetallesXMLServiceImpl.ProductoProyeccion> findDatosCentroCostoParaDetalleFactura(@Param("idDato") Long idDato);

    @Query(value = """
        SELECT nombre
        FROM centros_de_costos
        WHERE id_centro_de_costo = :idCentroCosto
        """, nativeQuery = true)
    String findNombreCentroCosto(@Param("idCentroCosto") Long idCentroCosto);

    @Query(value = """
    SELECT id_centro_de_costo AS id, nombre AS nombre
    FROM centros_de_costos
    WHERE id_centro_de_costo IN (:ids)
    """, nativeQuery = true)
    List<Map<String, Object>> findNombresCentroCosto(@Param("ids") List<Long> ids);

}