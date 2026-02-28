package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.IdentificacionXMLConsulta;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DatosCFDIXML;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.XMLReembolsoProjection;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.IdentificacionDeXMLProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
public interface DatosCFDIXMLRepository extends JpaRepository<DatosCFDIXML, Long> {
    /**
     * Compara el UUID con todos los registros de la tabla datos_cfdi_xml para buscar coincidencias.
     * @param uuid Es el identificador que se usa en la tabla.
     */
    @Transactional(readOnly = true)
    @Query( value = """
            SELECT CASE WHEN COUNT(*) > 0 THEN 3 ELSE 0 END AS resultado FROM datos_cfdi_xml WHERE id_catalogo_cfdi = :uuid
            """, nativeQuery = true)
    int existPorUUID(@Param("uuid") String uuid);

    @Transactional(readOnly = true)
    @Query( value = """
            SELECT COUNT(*) AS resultado FROM datos_cfdi_xml WHERE id_dato_cfdi_xml = :idDato
            """, nativeQuery = true)
    int existPorId(@Param("idDato") Long idDato);

    /**
     * Se encarga de actualizar el valor de las columnas estatus por medio del UUID dado.
     * @param uuid Identificador del CFDI a modificar.
     * @param estatus Estatus a asignar.
     */
    @Modifying
    @Transactional
    @Query (value = """
            UPDATE datos_cfdi_xml SET estatus_sat = :estatus, estatus = :estatus WHERE id_catalogo_cfdi = :uuid;
            """, nativeQuery = true)
    void actualizarEstatusSistemaANDSAT (@Param("uuid") String uuid, @Param ("estatus") int estatus);

    /**
     * Encargado de traer toda la información de los CFDIs almacenados en la BD para rellenar la lista de identificación
     *  de xml.
     * @param zona Zona horaria que se le aplicara a las fechas.
     * @param ejercicio Año seleccionado.
     * @param periodo Mes seleccionado.
     * @param emisor Cadena para filtrar con información de emisor.
     * @param fecha Cadena que contiene una fecha especifica para filtrar por fecha de emisión.
     * @param uso Cadena para filtrar la clave del catalogo_uso.
     * @param tipo Cadena para filtrar por tipo de CFDI.
     * @param metodo Cadena para filtrar el metdo de pago.
     * @param forma Cadena para filtrar la forma de pago.
     * @param nombre Cadena para filtrar por el nombre de los productos relacionados al CFDI.
     */
    @SuppressWarnings("java:S107")
    @Transactional(readOnly = true)
    @Query(value = """
            SELECT
                -- IDENTIFICADOR DE DATOCFDIXML '#'.
                dcx.id_dato_cfdi_xml AS idDatoCFDIXML,
                -- FECHA APLICANDO LA ZONA HORARIA RECIBIDA Y CON FORMATO 'DD-MMM-YYYY'.
                DATE_FORMAT(CONVERT_TZ(dcx.fecha_emision, 'UTC', :zona), '%d-%b-%Y') AS fecha,
                -- FECHA APLICANDO LA ZONA HORARIA RECIBIDA Y CON FORMATO DATE 'YYYY-MM-DD'.
                DATE(CONVERT_TZ(dcx.fecha_emision, 'UTC', :zona)) AS fecha_con_formato,
                -- CONCATENACION DE (RAZON SOCIAL PARA MORAL O NOMBRE COMPLETO PARA FISICA) Y RFC 'TEXTO - RFC'.
                CONCAT_WS(' - ',
                    CASE
                        WHEN dcx.razon_social IS NOT NULL THEN dcx.razon_social
                        ELSE dcx.nombre_completo
                    END,
                dcx.RFC_emisor) AS emisor,
                -- CONCATENACION DEL UUID CON FOLIO Y/O SERIE 'UUID - SERIE-FOLIO'.
                CASE
                    WHEN dcx.serie IS NOT NULL AND dcx.folio IS NOT NULL
                        THEN CONCAT(dcx.id_catalogo_cfdi, ' - ', CONCAT_WS('-', dcx.serie, dcx.folio))
                    WHEN dcx.serie IS NOT NULL
                        THEN CONCAT(dcx.id_catalogo_cfdi, ' - ', dcx.serie)
                    WHEN dcx.folio IS NOT NULL
                        THEN CONCAT(dcx.id_catalogo_cfdi, ' - ', dcx.folio)
                    ELSE
                        dcx.id_catalogo_cfdi
                END AS uuid,
                -- IDENTIFICADOR DEL CATALOGO USO 'TT#'.
                dcx.id_catalogo_uso_cfdi AS uso,
                -- TIPO DE COMPROBANTE 'I o E o P'.
                dcx.tipo_comprobante AS tipo,
                -- METODO DE PAGO 'PPD o PUE o -'.
                COALESCE(dcx.metodo_pago, '-') AS metodoPago, 
                -- IDENTIFICADOR DE LA FORMA DE PAGO '## o -'.
                COALESCE(dcx.id_forma_pago, '-') AS formaPago,
                -- OBTENEMOS EL NOMBRE DE UN SOLO PRODUCTO RELACIONADO AL DATO 'TTT'.
                MAX(dx.producto) AS producto,
                -- OBTENEMOS UNA CONCATENACION DE TODOS LOS PRODUCTOS PARA USAR CON EL FILTRO.
                GROUP_CONCAT(DISTINCT dx.producto SEPARATOR ', ') AS nombres,
                -- OBTENEMOS EL NOMBRE DEL CENTRO DE COSTO RELACIONADO 'TTT o $--$-$--$ o -'.
                CASE
                    WHEN COUNT(DISTINCT dx.id_centro_de_costo) > 1 THEN '$--$-$--$'
                    WHEN COUNT(DISTINCT dx.id_centro_de_costo) = 1 THEN MAX(cc.nombre)
                    ELSE '-'
                END AS centroDeCosto,
                -- CORTAMOS EL SUBTOTAL PARA SOLO MOSTRAR HASTA SUS DECIMALES '##.##'.
                TRUNCATE(dcx.subtotal, 2) AS subTotal,
                -- CORTAMOS EL DESCUENTO PARA SOLO MOSTRAR HASTA SUS DECIMALES '##.##'.
                TRUNCATE(dcx.descuento, 2) AS descuento,
                -- SUMAMOS LOS IMPUESTOS USADOS PARA EL TRASLADO Y CORTAMOS EL RESULTADO PARA SOLO MOSTRAR HASTA SUS DECIMALES '##.##'.
                TRUNCATE(dcx.impuestos_trasladado_iva + dcx.impuesto_trasladado_ieps + dcx.impuestos_trasladado_local, 2) AS impuestoTrasladado,
                -- SUMAMOS LOS IMPUESTOS USADOS PARA LA RETENCION Y CORTAMOS EL RESULTADO PARA SOLO MOSTRAR HASTA SUS DECIMALES '##.##'.
                TRUNCATE(dcx.impuestos_retenido_iva + dcx.impuesto_retenido_isr + dcx.impuesto_retenido_ieps + dcx.impuestos_retenido_local, 2) AS impuestoRetenido,
                -- CORTAMOS EL TOTAL PARA SOLO MOSTRAR HASTA SUS DECIMALES '##.##'.
                TRUNCATE(dcx.total, 2) AS total,
                -- IDENTIFICADOR DE LA MONEADA SELECCIONADA 'TTT'.
                dcx.id_moneda AS moneda,
                -- ESTATUS QUE TIENE EL DATO EN LUCA '#'.
                dcx.estatus AS estatus
            FROM datos_cfdi_xml dcx
            LEFT JOIN detalles_xml dx ON dx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
            LEFT JOIN centros_de_costos cc ON dx.id_centro_de_costo = cc.id_centro_de_costo
            WHERE
                YEAR(CONVERT_TZ(dcx.fecha_emision, 'UTC', :zona)) = :ejercicio AND
                MONTH(CONVERT_TZ(dcx.fecha_emision, 'UTC', :zona)) = :periodo
            GROUP BY dcx.id_dato_cfdi_xml
            HAVING
                (:fecha IS NULL OR fecha_con_formato = :fecha) AND
                emisor LIKE CONCAT('%', :emisor, '%') AND
                (:uso IS NULL OR uso = :uso) AND
                (:tipo IS NULL OR tipo = :tipo) AND
                (:metodo IS NULL OR metodoPago = :metodo) AND
                (:forma IS NULL OR formaPago = :forma) AND
                nombres LIKE CONCAT('%', :nombre, '%')
            ORDER BY dcx.fecha_emision;
            """, nativeQuery = true)
    Page<IdentificacionDeXMLProjection> obtenerCFDIsFiltrados(@Param("zona") String zona,
                                                              @Param("ejercicio") String ejercicio,
                                                              @Param("periodo") String periodo,
                                                              @Param("emisor") String emisor,
                                                              @Param("fecha") String fecha, @Param("uso") String uso,
                                                              @Param("tipo") String tipo, @Param("metodo") String metodo,
                                                              @Param("forma") String forma,
                                                              @Param("nombre") String nombre,
                                                              Pageable pageable);

    @Transactional
    @Modifying
    @Query(value = """
            UPDATE datos_cfdi_xml dcx
            join detalles_xml dx ON dcx.id_dato_cfdi_xml = dx.id_dato_cfdi_xml
            SET estatus = :estatus
            where id_detalle_xml = :id
            """, nativeQuery = true)
    void cambiarEstatus(@Param("id") long id, @Param("estatus") int estatus);

    @Transactional(readOnly = true)
    @Query(value = """
            select estatus from datos_cfdi_xml dcx
            join detalles_xml dx ON dcx.id_dato_cfdi_xml = dx.id_dato_cfdi_xml
            where id_detalle_xml = :id
            """, nativeQuery = true)
    int obtenerEstatusCFDI(@Param("id") long id);


    @Transactional(readOnly = true)
    @Query(value = """
            SELECT * from datos_cfdi_xml where id_dato_cfdi_xml = :id
            """, nativeQuery = true)
    Map<String, Object> obtenerCFDI(@Param("id") long id);

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT id_catalogo_cfdi from datos_cfdi_xml where id_dato_cfdi_xml = :id
            """, nativeQuery = true)
    String obtenerIdCatalogoCFDI(@Param("id") int id);

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT tipo_comprobante from datos_cfdi_xml where id_catalogo_cfdi = :id
            """, nativeQuery = true)
    String obtenerTipoComprobante(@Param("id") String id);

    @Transactional
    @Modifying
    @Query(value = """
            UPDATE detalles_xml
            SET id_centro_de_costo = :idCentroCosto
            WHERE id_detalle_xml = :idDetalleXML
            """, nativeQuery = true)
    void asignarCentroCosto(Integer idDetalleXML, Integer idCentroCosto);

    @Transactional (readOnly = true)
    @Query(value = """
           SELECT dcx.id_dato_cfdi_xml FROM datos_cfdi_xml dcx
           join detalles_xml dx ON dx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
           where advertencia = 1
           and (:id is null or dcx.id_dato_cfdi_xml = :id)
           """, nativeQuery = true)
    List<Integer> obtenerCFDIsConAdvertencia(@Param("id") Integer id);



    @Transactional (readOnly = true)
    @Query(value = """
        SELECT dcx.id_dato_cfdi_xml
           FROM datos_cfdi_xml dcx
           JOIN detalles_xml dx ON dx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
           WHERE advertencia = 1
                      and (dcx.fecha_emision LIKE (:fecha))
           """, nativeQuery = true)
    List<Integer> obtenerCFDIsConAdvertenciaPeriodoEjercicio(@Param("fecha") String fecha);


    @Transactional(readOnly = true)
    @Query(value = """
        SELECT 
            COALESCE(dcx.razon_social, dcx.nombre_completo) as emisor,
            dcx.RFC_emisor as rfc, 
            dcx.total,
            CONCAT(cuc.id_catalogo_uso_cfdi, ' - ', cuc.descripcion) as uso,
            dcx.tipo_comprobante as tipo, 
            dcx.id_moneda 
        FROM datos_cfdi_xml dcx
        JOIN fch_luca_general.catalogo_uso_cfdi cuc ON cuc.id_catalogo_uso_cfdi = dcx.id_catalogo_uso_cfdi
        WHERE dcx.id_dato_cfdi_xml = :id
       """, nativeQuery = true)
    Map<String, Object> obtenerDatosVentanaXML(@Param("id") Long id);

    @Transactional (readOnly = true)
    @Query(value = """
            select id_detalle_xml from datos_cfdi_xml dcx
            join detalles_xml dx ON dcx.id_dato_cfdi_xml = dx.id_dato_cfdi_xml
            where id_detalle_xml not in :listaId
            and estatus = 1
            """, nativeQuery = true)
    List<Integer> obtenerListaCFDIConOmitidos(@Param("listaId") List<Integer> listaId);

    @Query(value = """
            select id_detalle_xml from datos_cfdi_xml dcx
            join detalles_xml dx ON dcx.id_dato_cfdi_xml = dx.id_dato_cfdi_xml
            where estatus = 1
            """, nativeQuery = true)
    List<Integer> obtenerListaCFDI();

    @Query(value = """
            SELECT id_dato_cfdi_xml FROM datos_cfdi_xml WHERE estatus = 1 and fecha_emision
                        BETWEEN :fechaInicio AND :fechaFin
            """, nativeQuery = true)
    List<Long> obtenerIdsXMLVigentes(@Param("fechaInicio") LocalDateTime fechaInicio,
                                     @Param("fechaFin") LocalDateTime fechaFin);


    @Query(value = """
            SELECT id_detalle_xml FROM detalles_xml where id_dato_cfdi_xml = :id
            """,nativeQuery = true)
    List<Long> obtenerIdsDetalles(@Param("id") Long id);


//    @Transactional(readOnly = true)
//    @Query(value = """
//SELECT
//        dcx.id_dato_cfdi_xml AS idDatoCfdiXml,
//        dcx.estatus AS estatus,
//        DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') as fecha_emision,
//        DATE_FORMAT(dcx.fecha_timbrado, '%d-%m-%Y') as fecha_timbrado,
//        CONCAT_WS('-', dcx.serie, dcx.folio) as serie_folio,
//        dcx.serie AS serie,
//        dcx.folio AS folio,
//        CONCAT_WS(' - ',
//            CASE WHEN dcx.nombre_completo IS NOT NULL AND dcx.nombre_completo <> ''
//            THEN dcx.nombre_completo
//            ELSE dcx.razon_social END,
//            dcx.RFC_emisor
//        ) AS emisor_RFC,
//        dcx.id_catalogo_cfdi AS UUID,
//        cuc.id_catalogo_uso_cfdi AS uso,
//        dcx.tipo_comprobante,
//        dcx.metodo_pago,
//        dcx.id_moneda,
//        dcx.id_forma_pago,
//        dcx.tipo_cambio,
//        dx.producto,
//        (SELECT
//                CASE
//                    WHEN COUNT(DISTINCT d2.id_centro_de_costo) > 1 THEN 'Varios...'
//                    ELSE MAX(c2.nombre)
//                END
//            FROM detalles_xml d2
//            LEFT JOIN centros_de_costos c2 ON d2.id_centro_de_costo = c2.id_centro_de_costo
//            WHERE d2.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
//        ) AS centro_de_costo,
//        dx.id_centro_de_costo AS idCentroCosto,
//        dcx.subtotal,
//        dcx.descuento,
//        dcx.total,
//        dcx.impuestos_trasladado_iva,
//        dcx.impuesto_trasladado_ieps,
//        dcx.impuestos_trasladado_local,
//        dcx.impuestos_retenido_iva,
//        dcx.impuesto_retenido_ieps,
//        dcx.impuesto_retenido_isr,
//        dcx.impuestos_retenido_local,
//        dcx.advertencia
//
//
//    FROM datos_cfdi_xml dcx
//    LEFT JOIN detalles_xml dx ON dx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
//        AND dx.id_detalle_xml = (
//            SELECT MIN(d2.id_detalle_xml)
//            FROM detalles_xml d2
//            WHERE d2.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
//        )
//
//    LEFT JOIN centros_de_costos cc ON cc.id_centro_de_costo = dx.id_centro_de_costo
//    JOIN fch_luca_general.catalogo_uso_cfdi cuc ON cuc.id_catalogo_uso_cfdi = dcx.id_catalogo_uso_cfdi
//
//    WHERE
//        (:fechaEmision IS NULL OR DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') LIKE CONCAT('%', :fechaEmision, '%'))
//        AND (:fechaTimbrado IS NULL OR DATE_FORMAT(dcx.fecha_timbrado, '%d-%m-%Y') LIKE CONCAT('%', :fechaTimbrado, '%'))
//        AND (((:serie IS NULL OR dcx.serie = :serie)
//        AND (:folio IS NULL OR dcx.folio = :folio)))
//        AND (:serieFolio IS NULL OR (dcx.serie LIKE CONCAT('%', :serieFolio, '%') OR dcx.folio LIKE CONCAT('%', :serieFolio, '%')))
//        AND (:emisor IS NULL
//            OR CONCAT(dcx.razon_social, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
//            OR CONCAT(dcx.nombre_completo, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
//        )
//        AND (:uso IS NULL OR cuc.id_catalogo_uso_cfdi = :uso)
//        AND (
//             (:tipo IS NOT NULL AND dcx.tipo_comprobante = :tipo)
//             OR
//             (:tipo IS NULL AND dcx.tipo_comprobante IN ('I', 'E'))
//        )
//        AND (:metodo IS NULL OR dcx.metodo_pago = :metodo)
//        AND (:formaPago IS NULL OR dcx.id_forma_pago = :formaPago)
//        AND (:producto IS NULL OR EXISTS (
//            SELECT 1 FROM detalles_xml dx_search
//            WHERE dx_search.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
//            AND dx_search.producto LIKE CONCAT('%', :producto, '%')
//        ))
//        AND (:centro IS NULL OR EXISTS (
//            SELECT 1 FROM detalles_xml dx_search
//            WHERE dx_search.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
//            AND dx_search.id_centro_de_costo = :centro
//        ))
//        AND (
//            (:filtrarNulos = FALSE AND (:estatus IS NULL OR dcx.estatus = :estatus))
//            OR (:filtrarNulos = TRUE AND dcx.estatus IS NULL)
//        )
//    ORDER BY dcx.fecha_emision ASC, dcx.id_dato_cfdi_xml ASC
//    """, nativeQuery = true)
//    List<Map<String, Object>> obtenerFacturasSinPaginacion(
//            @Param("fechaEmision") String fechaEmision,
//            @Param("fechaTimbrado") String fechaTimbrado,
//            @Param("serieFolio") String serieFolio,
//            @Param("emisor") String emisor,
//            @Param("uso") String uso,
//            @Param("tipo") String tipo,
//            @Param("metodo") String metodo,
//            @Param("formaPago") Integer formaPago,
//            @Param("producto") String producto,
//            @Param("centro") Integer centro,
//            @Param("estatus") Integer estatus,
//            @Param("filtrarNulos") boolean filtrarNulos,
//            @Param("serie") String serie,
//            @Param("folio") String folio
//    );

    @Query(
            value = """
        SELECT 
            dcx.id_dato_cfdi_xml AS idDatoCfdiXml,
            dcx.estatus AS estatus,
            DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y')AS fechaEmision,
            DATE_FORMAT(dcx.fecha_timbrado, '%d-%m-%Y') AS fechaTimbrado,
            CONCAT_WS('-', dcx.serie, dcx.folio) AS serieFolio,
            dcx.serie AS serie,
            dcx.folio AS folio,
            CONCAT_WS(' - ',
                CASE
                    WHEN dcx.nombre_completo IS NOT NULL AND dcx.nombre_completo <> '' THEN dcx.nombre_completo
                    ELSE dcx.razon_social
                END,
                dcx.RFC_emisor
            ) AS emisorRFC,
            dcx.id_catalogo_cfdi AS uuid,
            cuc.id_catalogo_uso_cfdi AS uso,
            dcx.tipo_comprobante AS tipoComprobante,
            dcx.metodo_pago AS metodoPago,
            dcx.id_moneda AS idMoneda,
            dcx.id_forma_pago AS idFormaPago,
            dcx.tipo_cambio as tipoCambio,
            dx.producto AS producto,
            ccx.centro_de_costo AS centroDeCosto,
            dx.id_centro_de_costo AS idCentroCosto,
            dcx.subtotal,
            dcx.descuento,
            dcx.total,
            dcx.impuestos_trasladado_iva AS impuestosTrasladadoIva,
            dcx.impuesto_trasladado_ieps AS impuestoTrasladadoIeps,
            dcx.impuestos_trasladado_local AS impuestosTrasladadoLocal,
            dcx.impuestos_retenido_iva AS impuestosRetenidoIva,
            dcx.impuesto_retenido_ieps AS impuestoRetenidoIeps,
            dcx.impuesto_retenido_isr AS impuestoRetenidoIsr,
            dcx.impuestos_retenido_local AS impuestosRetenidoLocal,
            dcx.advertencia
        FROM datos_cfdi_xml dcx
        LEFT JOIN (
            SELECT d.*
            FROM detalles_xml d
            JOIN (
                SELECT id_dato_cfdi_xml, MIN(id_detalle_xml) AS min_id
                FROM detalles_xml
                GROUP BY id_dato_cfdi_xml
            ) m ON m.id_dato_cfdi_xml = d.id_dato_cfdi_xml
               AND m.min_id = d.id_detalle_xml
        ) dx ON dx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
        JOIN fch_luca_general.catalogo_uso_cfdi cuc
            ON cuc.id_catalogo_uso_cfdi = dcx.id_catalogo_uso_cfdi
        LEFT JOIN (
            SELECT d2.id_dato_cfdi_xml,
                   CASE
                       WHEN COUNT(DISTINCT d2.id_centro_de_costo) > 1 THEN 'Varios...'
                       ELSE MAX(c2.nombre)
                   END AS centro_de_costo
            FROM detalles_xml d2
            LEFT JOIN centros_de_costos c2 ON c2.id_centro_de_costo = d2.id_centro_de_costo
            GROUP BY d2.id_dato_cfdi_xml
        ) ccx ON ccx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
        WHERE
            (:emisionInicio IS NULL OR (dcx.fecha_emision >= :emisionInicio AND dcx.fecha_emision < :emisionFin))
            AND (:timbradoInicio IS NULL OR (dcx.fecha_timbrado >= :timbradoInicio AND dcx.fecha_timbrado < :timbradoFin))
            AND (
                :serieFolio IS NULL
                OR (INSTR(:serieFolio, '-') > 0 AND CONCAT(dcx.serie, '-', dcx.folio) = :serieFolio)
                OR (INSTR(:serieFolio, '-') = 0 AND (
                    dcx.serie LIKE CONCAT('%', :serieFolio, '%')
                    OR dcx.folio LIKE CONCAT('%', :serieFolio, '%')
                ))
            )
            AND (
                :emisor IS NULL
                OR dcx.razon_social LIKE CONCAT('%', :emisor, '%')
                OR dcx.nombre_completo LIKE CONCAT('%', :emisor, '%')
                OR dcx.RFC_emisor LIKE CONCAT('%', :emisor, '%')
            )
            AND (:uso IS NULL OR dcx.id_catalogo_uso_cfdi = :uso)
            AND (
                (:tipo IS NOT NULL AND dcx.tipo_comprobante = :tipo)
                OR (:tipo IS NULL AND dcx.tipo_comprobante IN ('I','E'))
            )
            AND (:metodo IS NULL OR dcx.metodo_pago = :metodo)
            AND (:formaPago IS NULL OR dcx.id_forma_pago = :formaPago)
            AND (
                :producto IS NULL
                OR EXISTS (
                    SELECT 1
                    FROM detalles_xml dx_search
                    WHERE dx_search.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
                      AND dx_search.producto LIKE CONCAT('%', :producto, '%')
                )
            )
            AND (
                (:filtrarNulos = FALSE AND (:estatus IS NULL OR dcx.estatus = :estatus))
                OR (:filtrarNulos = TRUE AND dcx.estatus IS NULL)
            )
            ORDER BY dcx.fecha_emision ASC , dcx.id_dato_cfdi_xml ASC
        """,
            nativeQuery = true
    )
    List<Map<String, Object>> obtenerFacturasSinPaginacion(
            @Param("emisionInicio") LocalDateTime emisionInicio,
            @Param("emisionFin") LocalDateTime emisionFin,
            @Param("timbradoInicio") LocalDateTime timbradoInicio,
            @Param("timbradoFin") LocalDateTime timbradoFin,
            @Param("serieFolio") String serieFolio,
            @Param("emisor") String emisor,
            @Param("uso") String uso,
            @Param("tipo") String tipo,
            @Param("metodo") String metodo,
            @Param("formaPago") Integer formaPago,
            @Param("producto") String producto,
            @Param("estatus") Integer estatus,
            @Param("filtrarNulos") boolean filtrarNulos
    );

    @Transactional(readOnly = true)
    @Query(value = """
        SELECT
                dcx.id_dato_cfdi_xml AS idDatoCfdiXml,
                dcx.estatus AS estatus,
                DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') as fechaEmision,
                DATE_FORMAT(dcx.fecha_timbrado, '%d-%m-%Y') as fechaTimbrado,
                CONCAT_WS('-', dcx.serie, dcx.folio) as serieFolio,
                dcx.serie AS serie,
                dcx.folio AS folio,
                CONCAT_WS(' - ',
                    CASE WHEN dcx.nombre_completo IS NOT NULL AND dcx.nombre_completo <> ''
                    THEN dcx.nombre_completo
                    ELSE dcx.razon_social END,
                    dcx.RFC_emisor
                ) AS emisorRFC,
                dcx.id_catalogo_cfdi AS uuid,
                cuc.id_catalogo_uso_cfdi AS uso,
                dcx.tipo_comprobante AS tipoComprobante,
                dcx.metodo_pago AS metodoPago,
                dcx.id_moneda AS idMoneda,
                dcx.id_forma_pago AS idFormaPago,
                dx.producto AS producto,
                dcx.tipo_cambio AS tipoCambio,
                ccx.centro_de_costo AS centroDeCosto,
                dx.id_centro_de_costo AS idCentroCosto,
                dcx.subtotal,
                dcx.descuento,
                dcx.total,
                dcx.impuestos_trasladado_iva AS impuestosTrasladadoIva,
                dcx.impuesto_trasladado_ieps AS impuestoTrasladadoIeps,
                dcx.impuestos_trasladado_local AS impuestosTrasladadoLocal,
                dcx.impuestos_retenido_iva AS impuestosRetenidoIva,
                dcx.impuesto_retenido_ieps AS impuestoRetenidoIeps,
                dcx.impuesto_retenido_isr AS impuestoRetenidoIsr,
                dcx.impuestos_retenido_local AS impuestosRetenidoLocal,
                dcx.advertencia
        
            FROM datos_cfdi_xml dcx
            LEFT JOIN detalles_xml dx ON dx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
                AND dx.id_detalle_xml = (
                    SELECT MIN(d2.id_detalle_xml)
                    FROM detalles_xml d2
                    WHERE d2.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
                )
            LEFT JOIN centros_de_costos cc ON cc.id_centro_de_costo = dx.id_centro_de_costo
            JOIN fch_luca_general.catalogo_uso_cfdi cuc ON cuc.id_catalogo_uso_cfdi = dcx.id_catalogo_uso_cfdi
        LEFT JOIN
            (SELECT
                d2.id_dato_cfdi_xml,
                    CASE
                        WHEN COUNT(DISTINCT d2.id_centro_de_costo) > 1 THEN 'Varios...'
                        ELSE MAX(c2.nombre)
                    END AS centro_de_costo
            FROM
                detalles_xml d2
            LEFT JOIN centros_de_costos c2 ON c2.id_centro_de_costo = d2.id_centro_de_costo
            GROUP BY d2.id_dato_cfdi_xml) ccx ON ccx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
            WHERE
                (:emisionInicio IS NULL OR (
                dcx.fecha_emision >= :emisionInicio
                AND dcx.fecha_emision < :emisionFin))
                AND (:timbradoInicio IS NULL
                OR (dcx.fecha_timbrado >= :timbradoInicio
                AND dcx.fecha_timbrado < :timbradoFin))
                AND (:serieFolio IS NULL
                OR (INSTR(:serieFolio, '-') > 0
                AND CONCAT(dcx.serie, '-', dcx.folio) = :serieFolio)
                OR (INSTR(:serieFolio, '-') = 0
                AND (dcx.serie LIKE CONCAT('%', :serieFolio, '%')
                OR dcx.folio LIKE CONCAT('%', :serieFolio, '%'))))
                AND (:emisor IS NULL
                    OR CONCAT(dcx.razon_social, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                    OR CONCAT(dcx.nombre_completo, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                )
                AND (:uso IS NULL OR cuc.id_catalogo_uso_cfdi = :uso)
                AND (
                     (:tipo IS NOT NULL AND dcx.tipo_comprobante = :tipo)
                     OR
                     (:tipo IS NULL AND dcx.tipo_comprobante IN ('I', 'E'))
                )        
                AND (:metodo IS NULL OR dcx.metodo_pago = :metodo)
                AND (:formaPago IS NULL OR dcx.id_forma_pago = :formaPago)
                AND (:producto IS NULL OR EXISTS (
                    SELECT 1 FROM detalles_xml dx_search
                    WHERE dx_search.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
                    AND dx_search.producto LIKE CONCAT('%', :producto, '%')
                ))
                AND (
                    (:filtrarNulos = FALSE AND (:estatus IS NULL OR dcx.estatus = :estatus))
                    OR (:filtrarNulos = TRUE AND dcx.estatus IS NULL)
                )
        AND dcx.id_dato_cfdi_xml IN :idsABuscar    
    ORDER BY dcx.fecha_emision ASC       
        """, nativeQuery = true)
    List<IdentificacionXMLConsulta> obtenerDatosCfdi(@Param("idsABuscar") List<Long> idsABuscar,
                                               @Param("emisionInicio") LocalDateTime emisionInicio,
                                               @Param("emisionFin") LocalDateTime emisionFin,
                                               @Param("timbradoInicio") LocalDateTime timbradoInicio,
                                               @Param("timbradoFin") LocalDateTime timbradoFin,
                                               @Param("serieFolio") String serieFolio,
                                               @Param("emisor") String emisor,
                                               @Param("uso") String uso,
                                               @Param("tipo") String tipo,
                                               @Param("metodo") String metodo,
                                               @Param("formaPago") Integer formaPago,
                                               @Param("producto") String producto,
                                               @Param("estatus") Integer estatus,
                                               @Param("filtrarNulos") boolean filtrarNulos,
                                               Pageable pageable);


    @Query(value = """
        SELECT
            id_dato_cfdi_xml AS idDatoXML,
            DATE_FORMAT(fecha_emision, '%d-%m-%Y') as fecha,
            id_catalogo_uso_cfdi as uso,
            id_forma_pago as formaPago,
            total as total,
            tipo_comprobante as tipo,
            id_moneda as moneda,
            metodo_pago as pago,
                        RFC_emisor as rfcEmisor,
                        CASE WHEN razon_social IS NOT NULL AND razon_social <> ''
                        THEN razon_social
                        ELSE nombre_completo END AS emisor
        FROM datos_cfdi_xml
        WHERE id_dato_cfdi_xml = :idDatoXML
        ORDER BY id_dato_cfdi_xml
        """, nativeQuery = true)
    Map<String, Object> findFacturabyId(@Param("idDatoXML") Long idDatoXML);

    @Query(value = """
        SELECT
            SUM(impuestos_trasladado_iva+impuesto_trasladado_ieps+impuestos_trasladado_local) AS trasladado,
            SUM(impuestos_retenido_iva+impuesto_retenido_isr+impuesto_retenido_ieps+impuestos_retenido_local) AS retenido,
            descuento AS descuentoTotal,
            subtotal,
            total,
            id_moneda AS moneda
        FROM datos_cfdi_xml
        WHERE id_dato_cfdi_xml = :idDatoXML
        """, nativeQuery = true)
    Map<String, Object> facturaTotalDetalleById(@Param("idDatoXML") Long idDatoXML);

    @Query(value = """
            SELECT id_detalle_xml
            FROM detalles_xml
            WHERE id_dato_cfdi_xml = :idDatoXML
            ORDER BY id_detalle_xml ASC
            LIMIT 1
        """, nativeQuery = true)
    Long findFirstProducto(@Param("idDatoXML") Long idDatoXML);

    @Query(value = """
                    SELECT
                        (SELECT
                            CASE
                                WHEN COUNT(DISTINCT d2.id_centro_de_costo) > 1 THEN 'Varios...'
                                ELSE MAX(c2.nombre)
                            END
            				FROM detalles_xml d2
            				LEFT JOIN centros_de_costos c2 ON d2.id_centro_de_costo = c2.id_centro_de_costo
            				WHERE d2.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
            			) AS centro_de_costo,
                        cc.id_centro_de_costo
                    FROM datos_cfdi_xml dcx
            		LEFT JOIN detalles_xml dx ON dx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
            			AND dx.id_detalle_xml = (
            				SELECT MIN(d2.id_detalle_xml)
            				FROM detalles_xml d2
            				WHERE d2.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
            			)
            		LEFT JOIN centros_de_costos cc ON cc.id_centro_de_costo = dx.id_centro_de_costo
                    WHERE id_detalle_xml = :idDatoXML
        """, nativeQuery = true)
    Map<String, Object> findCentroCostoFactura(@Param("idDatoXML") Long idDatoXML);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE datos_cfdi_xml
            SET estatus = :estatus
            WHERE id_dato_cfdi_xml IN :listaIds;
        """, nativeQuery = true)
    void modificarVariosEstatus(@Param("listaIds") List<Long> listaIds,
                                @Param("estatus") Integer estatus);

    @Transactional (readOnly = true)
    @Query(value = """
            SELECT total
            FROM datos_cfdi_xml
            WHERE id_dato_cfdi_xml = :idDato
            """, nativeQuery = true)
    BigDecimal obtenerTotalDatos(@Param("idDato") Long idDato);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE datos_cfdi_xml SET saldo_pago = :montoPagado WHERE id_dato_cfdi_xml = :idDato
            """, nativeQuery = true)
    void settearSaldoPagado(@Param("montoPagado") BigDecimal montoPagado, @Param("idDato") Long idDato);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE datos_cfdi_xml SET estatus_pago = :pagado WHERE id_dato_cfdi_xml = :idDato
            """, nativeQuery = true)
    void reciboLiquidado(@Param("idDato") Long idDato, @Param("pagado") int pagado);

    @Transactional(readOnly = true)
    @Query(value =
            """
            SELECT
    dcx.id_dato_cfdi_xml AS idDato,
    dcx.fecha_emision AS fechaEmision,
    CONCAT(
            COALESCE(dcx.razon_social, dcx.nombre_completo),
                      '-',
    dcx.RFC_emisor
                  ) AS emisorRFC,
    dcx.id_catalogo_uso_cfdi AS catalogoUso,
    dcx.tipo_comprobante AS tipoComprobante,
    dcx.metodo_pago AS metodoPago,
    dcx.id_forma_pago AS idFormaPago,
    dcx.total AS total,
    '-' AS abonosBancarios,
    dcx.total AS saldo
    FROM datos_cfdi_xml dcx
    where (:emisor IS NULL
                    OR CONCAT(COALESCE(dcx.razon_social, dcx.nombre_completo), '-', dcx.RFC_emisor)
    LIKE CONCAT('%', :emisor, '%')
                  )
    AND (:uso IS NULL OR dcx.id_catalogo_uso_cfdi = :uso)
    AND dcx.metodo_pago = 'PUE'
    AND dcx.tipo_comprobante = 'I'
    AND dcx.id_forma_pago = 1
    AND (:tipo IS NULL OR :tipo = 'I')
    AND (:metodo IS NULL OR :metodo = 'PUE')
    AND (:formaPago IS NULL OR :formaPago = 1)
    order by dcx.fecha_emision desc
           """, nativeQuery = true)
    Page<XMLReembolsoProjection> getXMLVinculadosReembolso(@Param("emisor") String emisor,
                                                           @Param("uso") String uso,
                                                           @Param("tipo") String tipo,
                                                           @Param("metodo") String metodo,
                                                           @Param("formaPago") Integer formaPago,
                                                           Pageable pageable);
    @Transactional(readOnly = true)
    @Query(value =
            """
            select
            dcx.id_dato_cfdi_xml AS idDato,
            dcx.fecha_emision AS fechaEmision,
            CONCAT(
            COALESCE(dcx.razon_social, dcx.nombre_completo), '-', dcx.RFC_emisor) AS emisorRFC,
            dcx.id_catalogo_uso_cfdi AS catalogoUso,
            dcx.tipo_comprobante AS tipoComprobante,
            dcx.metodo_pago AS metodoPago,
            dcx.id_forma_pago AS idFormaPago,
            dcx.total AS total,
            dcx.total AS saldo
            FROM datos_cfdi_xml dcx
            left join detalles_cheques dc on dc.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml\s
            where dc.id_cheque = :idCheque
            and (:emisor IS null OR CONCAT(COALESCE(dcx.razon_social, dcx.nombre_completo), '-', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%'))
            AND (:uso IS NULL OR dcx.id_catalogo_uso_cfdi = :uso)
            AND dcx.metodo_pago = 'PUE'
            AND dcx.tipo_comprobante = 'I'
            AND dcx.id_forma_pago = 1
            AND (:tipo IS NULL OR :tipo = 'I')
            AND (:metodo IS NULL OR :metodo = 'PUE')
            AND (:formaPago IS NULL OR :formaPago = 1)
            order by dcx.fecha_emision desc
           """, nativeQuery = true)
    Page<XMLReembolsoProjection> getXMLVinculadosAUnCheque(@Param("emisor") String emisor,
                                                           @Param("uso") String uso,
                                                           @Param("tipo") String tipo,
                                                           @Param("metodo") String metodo,
                                                           @Param("formaPago") String formaPago,
                                                           @Param("idCheque") Long idCheque,
                                                           Pageable pageable);



}