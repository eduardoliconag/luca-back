package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DetallesXML;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Repository
public interface DetallesXMLRepository extends JpaRepository<DetallesXML, Long> {

    @Transactional(readOnly = true)
    @Query(value = """
        SELECT dx.id_detalle_xml,
        DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') as fecha_emision,
        DATE_FORMAT(dcx.fecha_timbrado, '%d-%m-%Y') as fecha_timbrado,
        CONCAT(dcx.serie, '-', dcx.folio) as serie_folio,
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
        dcx.estatus,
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
        left JOIN centros_de_costos cc ON cc.id_centro_de_costo = dx.id_centro_de_costo
        WHERE (:fechaEmision IS NULL OR DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') LIKE CONCAT('%', :fechaEmision, '%'))
        AND (:fechaTimbrado IS NULL OR DATE_FORMAT(dcx.fecha_timbrado, '%d-%m-%Y') LIKE CONCAT('%', :fechaTimbrado, '%'))
        AND (:serieFolio IS NULL OR CONCAT(dcx.serie, '-', dcx.folio) LIKE CONCAT('%', :serieFolio, '%'))
        AND (:serie IS NULL OR dcx.serie = :serie)
        AND (:folio IS NULL OR dcx.folio = :folio)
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
        ORDER BY  dcx.fecha_emision, dcx.id_catalogo_cfdi  
        """, nativeQuery = true)
    Page<Map<String, Object>> obtenerDetallesXML(@Param("fechaEmision") String fechaEmision,
                                                 @Param("fechaTimbrado") String fechaTimbrado,
                                                 @Param("serieFolio") String serieFolio,@Param("emisor") String emisor,
                                                 @Param("uso") String uso, @Param("tipo") String tipo, @Param("metodo") String metodo,
                                                 @Param("formaPago") Integer formaPago, @Param("producto") String producto,
                                                 @Param("centro") Integer centro, @Param("estatus") Integer estatus,
                                                 @Param("filtrarNulos") boolean filtrarNulos, Pageable pageable,
                                                 @Param("serie") String serie, @Param("folio") String folio);

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT * from detalles_xml where id_dato_cfdi_xml = :id
            """, nativeQuery = true)
    List<Map<String, Object>> obtenerListaDetallesXML(@Param("id") long id);

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT id_dato_cfdi_xml from detalles_xml where id_detalle_xml = :id
            """, nativeQuery = true)
    int cosnultarIdDatoCFDI(@Param("id") long id);

    @Transactional(readOnly = true)
    @Query(value = """
        SELECT dx.id_detalle_xml,
            DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') as fecha_emision,
            DATE_FORMAT(dcx.fecha_timbrado, '%d-%m-%Y') as fecha_timbrado,
            CONCAT(dcx.serie, '-', dcx.folio) as serie_folio,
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
            dcx.estatus,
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
            left JOIN centros_de_costos cc ON cc.id_centro_de_costo = dx.id_centro_de_costo
            WHERE (:fechaEmision IS NULL OR DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') LIKE CONCAT('%', :fechaEmision, '%'))
            AND (:fechaTimbrado IS NULL OR DATE_FORMAT(dcx.fecha_timbrado, '%d-%m-%Y') LIKE CONCAT('%', :fechaTimbrado, '%'))
            AND (:serieFolio IS NULL OR CONCAT(dcx.serie, '-', dcx.folio) LIKE CONCAT('%', :serieFolio, '%'))
            AND (:serie IS NULL OR dcx.serie = :serie)
            AND (:folio IS NULL OR dcx.folio = :folio)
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
            AND  dx.id_detalle_xml IN :idsABuscar
            ORDER BY dcx.fecha_emision
        """, nativeQuery = true)
    List<Map<String, Object>> obtenerDetalleDeVariosXML(@Param("idsABuscar") List<Long> idsABuscar, @Param("fechaEmision") String fechaEmision,
                                                        @Param("fechaTimbrado") String fechaTimbrado,
                                                        @Param("serieFolio") String serieFolio,@Param("emisor") String emisor,
                                                        @Param("uso") String uso, @Param("tipo") String tipo, @Param("metodo") String metodo,
                                                        @Param("formaPago") Integer formaPago, @Param("producto") String producto,
                                                        @Param("centro") Integer centro, @Param("estatus") Integer estatus,
                                                        @Param("filtrarNulos") boolean filtrarNulos, Pageable pageable,
                                                        @Param("serie") String serie, @Param("folio") String folio);


    @Query("SELECT COUNT(dx) FROM DetallesXML dx WHERE dx.idDetalleXml IN :ids")
    long countByIdInList(@Param("ids") List<Long> ids);


    @Modifying
    @Transactional
    @Query(value = """
        UPDATE detalles_xml SET id_centro_de_costo = :idCentroCostos 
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

    @Query(value = """
        SELECT 
            dx.id_detalle_xml AS idDetalleXML,
            dx.producto AS producto,
            dx.id_clave_producto_servicio AS claveDescripcion, 
            dx.cantidad AS cantidad,
            dx.precio_unitario AS precioU, 
            dx.descuento AS descuento,
            dx.total AS totalProd, 
            cc.nombre AS centroCosto
        FROM detalles_xml dx
        LEFT JOIN centros_de_costos cc ON dx.id_centro_de_costo = cc.id_centro_de_costo
        WHERE dx.id_detalle_xml = :idDetalleXML
        """, nativeQuery = true)
    Map<String, Object> findProductoDetalleById(@Param("idDetalleXML") Long idDetalleXML);


//    @Transactional(readOnly = true)
//    @Query(value = """
//        SELECT dx.id_detalle_xml,
//        DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') as fecha_emision,
//        DATE_FORMAT(dcx.fecha_timbrado, '%d-%m-%Y') as fecha_timbrado,
//        CONCAT(dcx.serie, '-', dcx.folio) as serie_folio,
//        dcx.serie as serie,
//        dcx.folio as folio,
//        Concat(dcx.razon_social , ' - ', dcx.RFC_emisor) as emisor_RFC,
//        dcx.id_catalogo_cfdi as UUID,
//        cuc.id_catalogo_uso_cfdi as uso,
//        dcx.tipo_comprobante,
//        dcx.metodo_pago,
//        dcx.id_moneda,
//        dcx.id_forma_pago,
//        dcx.tipo_cambio,
//        dx.producto,
//        cc.nombre AS centro_de_costo,
//        dcx.estatus,
//        dx.subtotal,
//        dx.descuento,
//        dx.impuesto_trasladado_iva,
//        dx.impuesto_trasladado_ieps,
//        dcx.impuestos_trasladado_local,
//        dx.impuesto_retenido_iva,
//        dx.impuesto_retenido_ieps,
//        dx.impuesto_retenido_isr,
//        dcx.impuestos_retenido_local,
//        dx.total,
//        dcx.advertencia
//        FROM detalles_xml dx
//        JOIN datos_cfdi_xml dcx ON dx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
//        JOIN fch_luca_general.catalogo_uso_cfdi cuc ON cuc.id_catalogo_uso_cfdi = dcx.id_catalogo_uso_cfdi
//        left JOIN centros_de_costos cc ON cc.id_centro_de_costo = dx.id_centro_de_costo
//        WHERE (:fechaEmision IS NULL OR DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') LIKE CONCAT('%', :fechaEmision, '%'))
//        AND (:fechaTimbrado IS NULL OR DATE_FORMAT(dcx.fecha_timbrado, '%d-%m-%Y') LIKE CONCAT('%', :fechaTimbrado, '%'))
//        AND (:serieFolio IS NULL OR CONCAT(dcx.serie, '-', dcx.folio) LIKE CONCAT('%', :serieFolio, '%'))
//        AND (:serie IS NULL OR dcx.serie = :serie)
//        AND (:folio IS NULL OR dcx.folio = :folio)
//        AND (:emisor IS NULL OR CONCAT(dcx.razon_social , ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%'))
//        AND (:uso IS NULL OR cuc.id_catalogo_uso_cfdi = :uso)
//        AND (:tipo IS NULL OR dcx.tipo_comprobante = :tipo)
//        AND (:metodo IS NULL OR dcx.metodo_pago = :metodo)
//        AND (:formaPago IS NULL OR dcx.id_forma_pago = :formaPago)
//        AND (:producto IS NULL OR dx.producto LIKE CONCAT('%', :producto, '%'))
//        AND (:centro IS NULL OR dx.id_centro_de_costo = :centro)
//        AND (
//        (:filtrarNulos = FALSE AND (:estatus IS NULL OR dcx.estatus = :estatus))
//        OR (:filtrarNulos = TRUE AND dcx.estatus IS NULL)
//        )
//        ORDER BY  dcx.fecha_emision, dcx.id_catalogo_cfdi
//        """, nativeQuery = true)
//    Page<Map<String, Object>> obtenerTodosDetallesXML(@Param("fechaEmision") String fechaEmision,
//                                                 @Param("fechaTimbrado") String fechaTimbrado,
//                                                 @Param("serieFolio") String serieFolio,@Param("emisor") String emisor,
//                                                 @Param("uso") String uso, @Param("tipo") String tipo, @Param("metodo") String metodo,
//                                                 @Param("formaPago") Integer formaPago, @Param("producto") String producto,
//                                                 @Param("centro") Integer centro, @Param("estatus") Integer estatus,
//                                                 @Param("filtrarNulos") boolean filtrarNulos,
//                                                 @Param("serie") String serie, @Param("folio") String folio);

}