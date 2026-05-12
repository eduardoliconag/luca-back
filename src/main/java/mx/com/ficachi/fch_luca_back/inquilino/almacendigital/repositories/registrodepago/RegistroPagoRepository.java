package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.registrodepago;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.InfoPagoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.RegistroPago;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface RegistroPagoRepository extends JpaRepository<RegistroPago, Long> {

    Optional<RegistroPago> findByIdDatoCfdiXmlAndIdDetalleXml(Long idDatoCfdiXml, Long idDetalleXml);

    Optional<RegistroPago> findRegistroPagoByIdRegistroPago(Long idRegistroPago);

    @Transactional(readOnly = true)
    @Query(value = """
        SELECT
                dcx.id_dato_cfdi_xml AS idDatoCfdiXml,
                dcx.id_catalogo_cfdi AS UUID,
                DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') as fecha_emision,
                CASE WHEN dcx.nombre_completo IS NOT NULL AND dcx.nombre_completo <> '' THEN dcx.nombre_completo ELSE dcx.razon_social END AS emisor_nombre,
                dcx.RFC_emisor AS emisor_rfc,
                cuc.id_catalogo_uso_cfdi AS uso,
                dcx.tipo_comprobante,
                dcx.metodo_pago,
                dcx.id_forma_pago as forma_pago,
                dcx.total AS importe,
                dcx.id_moneda as moneda,
                dcx.estatus AS estatus
                
        FROM datos_cfdi_xml dcx
        JOIN fch_luca_general.catalogo_uso_cfdi cuc ON cuc.id_catalogo_uso_cfdi = dcx.id_catalogo_uso_cfdi
        
        WHERE
            dcx.estatus = 3
            AND dcx.tipo_comprobante = "I"
            AND (dcx.estatus_pago = 0 or dcx.estatus_pago is null)
            AND (:uso IS NULL OR cuc.id_catalogo_uso_cfdi = :uso)
            AND (:metodo IS NULL OR dcx.metodo_pago = :metodo)
            AND (
                (
                   (:forma IS NULL OR dcx.id_forma_pago = :forma)
                   AND (:emisor IS NULL 
                        OR CONCAT(dcx.razon_social, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                        OR CONCAT(dcx.nombre_completo, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                   )
                ) 
                OR 
                (
                   EXISTS (
                       SELECT 1 
                       FROM jerarquia_cfdi j_sub
                       JOIN datos_cfdi_xml child_sub ON child_sub.id_catalogo_cfdi = j_sub.id_catalogo_cfdi
                       LEFT JOIN datos_pago dp_sub ON dp_sub.id_dato_cfdi_xml = child_sub.id_dato_cfdi_xml
                       WHERE j_sub.id_catalogo_cfdi_superior = dcx.id_catalogo_cfdi 
                       AND child_sub.estatus = 3
                       AND (:forma IS NULL OR IF(child_sub.tipo_comprobante = 'P', dp_sub.id_forma_pago, child_sub.id_forma_pago) = :forma)
                       AND (:emisor IS NULL 
                            OR CONCAT(child_sub.razon_social, ' - ', child_sub.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                            OR CONCAT(child_sub.nombre_completo, ' - ', child_sub.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                       )
                   )
                )
            )
        AND NOT (
            	dcx.tipo_comprobante = 'I'
            	AND dcx.metodo_pago = 'PUE'
           		AND dcx.id_forma_pago = '01'
           		)
        ORDER BY dcx.fecha_emision DESC
""", nativeQuery = true)
    List<Map<String, Object>> obtenerListaXML(
            @Param("uso") String uso,
            @Param("metodo") String metodo,
            @Param("forma") String forma,
            @Param("emisor") String emisor,
            Pageable pageable);

    @Transactional(readOnly = true)
    @Query(value = """
        SELECT combinado.*
        FROM (
            SELECT
                0 AS origen_orden,
                'LISTA' AS origen_consulta,
                lista.idDatoCfdiXml,
                lista.UUID,
                NULL AS uuidPadre,
                NULL AS fecha_pago,
                NULL AS fecha_pago_full,
                NULL AS fecha_emision_formateada,
                lista.fecha_emision,
                lista.emisor_nombre,
                lista.emisor_rfc,
                lista.uso,
                lista.tipo_comprobante,
                lista.metodo_pago,
                lista.forma_pago,
                lista.importe,
                lista.moneda,
                lista.estatus,
                NULL AS estatus_sat,
                NULL AS advertencia,
                NULL AS estatus_vinculacion,
                NULL AS cuenta_bancaria_id,
                NULL AS cuenta_bancaria_alias,
                lista.fecha_orden
            FROM (
                SELECT
                    dcx.id_dato_cfdi_xml AS idDatoCfdiXml,
                    dcx.id_catalogo_cfdi AS UUID,
                    DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') AS fecha_emision,
                    CASE
                        WHEN dcx.nombre_completo IS NOT NULL AND dcx.nombre_completo <> '' THEN dcx.nombre_completo
                        ELSE dcx.razon_social
                    END AS emisor_nombre,
                    dcx.RFC_emisor AS emisor_rfc,
                    cuc.id_catalogo_uso_cfdi AS uso,
                    dcx.tipo_comprobante,
                    dcx.metodo_pago,
                    dcx.id_forma_pago AS forma_pago,
                    dcx.total AS importe,
                    dcx.id_moneda AS moneda,
                    dcx.estatus AS estatus,
                    dcx.fecha_emision AS fecha_orden
                FROM datos_cfdi_xml dcx
                JOIN fch_luca_general.catalogo_uso_cfdi cuc ON cuc.id_catalogo_uso_cfdi = dcx.id_catalogo_uso_cfdi
                WHERE
                    dcx.estatus = 3
                    AND dcx.tipo_comprobante = 'I'
                    AND (dcx.estatus_pago = 0 OR dcx.estatus_pago IS NULL)
                    AND (:uso IS NULL OR cuc.id_catalogo_uso_cfdi = :uso)
                    AND (:metodo IS NULL OR dcx.metodo_pago = :metodo)
                    AND (
                        (
                            (:forma IS NULL OR dcx.id_forma_pago = :forma)
                            AND (:emisor IS NULL
                                OR CONCAT(dcx.razon_social, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                                OR CONCAT(dcx.nombre_completo, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                            )
                        )
                        OR
                        (
                            EXISTS (
                                SELECT 1
                                FROM jerarquia_cfdi j_sub
                                JOIN datos_cfdi_xml child_sub ON child_sub.id_catalogo_cfdi = j_sub.id_catalogo_cfdi
                                LEFT JOIN datos_pago dp_sub ON dp_sub.id_dato_cfdi_xml = child_sub.id_dato_cfdi_xml
                                WHERE j_sub.id_catalogo_cfdi_superior = dcx.id_catalogo_cfdi
                                    AND child_sub.estatus = 3
                                    AND (:forma IS NULL OR IF(child_sub.tipo_comprobante = 'P', dp_sub.id_forma_pago, child_sub.id_forma_pago) = :forma)
                                    AND (:emisor IS NULL
                                        OR CONCAT(child_sub.razon_social, ' - ', child_sub.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                                        OR CONCAT(child_sub.nombre_completo, ' - ', child_sub.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                                    )
                            )
                        )
                    )
                    AND NOT (
                        dcx.tipo_comprobante = 'I'
                        AND dcx.metodo_pago = 'PUE'
                        AND dcx.id_forma_pago = '01'
                    )
                ORDER BY dcx.fecha_emision DESC
                LIMIT :limit OFFSET :offset
            ) lista

            UNION ALL

            SELECT
                1 AS origen_orden,
                'HUERFANO' AS origen_consulta,
                dcx.id_dato_cfdi_xml AS idDatoCfdiXml,
                dcx.id_catalogo_cfdi AS UUID,
                cat_padre.id_catalogo_cfdi AS uuidPadre,
                DATE_FORMAT(IF(dcx.tipo_comprobante = 'P', dp.fecha_pago, NULL), '%d-%m-%Y') AS fecha_pago,
                IF(dcx.tipo_comprobante = 'P', dp.fecha_pago, dcx.fecha_emision) AS fecha_pago_full,
                DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') AS fecha_emision_formateada,
                DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') AS fecha_emision,
                CASE
                    WHEN dcx.nombre_completo IS NOT NULL AND dcx.nombre_completo <> '' THEN dcx.nombre_completo
                    ELSE dcx.razon_social
                END AS emisor_nombre,
                dcx.RFC_emisor AS emisor_rfc,
                dcx.id_catalogo_uso_cfdi AS uso,
                dcx.tipo_comprobante,
                IF(dcx.tipo_comprobante = 'P', dp.metodo_pago, dcx.metodo_pago) AS metodo_pago,
                CASE
                    WHEN dcx.tipo_comprobante = 'P' THEN dp.id_forma_pago
                    ELSE dcx.id_forma_pago
                END AS forma_pago,
                IF(dcx.tipo_comprobante = 'P', dx.total, dcx.total) AS importe,
                IF(dcx.tipo_comprobante = 'P', dp.id_moneda, dcx.id_moneda) AS moneda,
                dcx.estatus,
                dcx.estatus_sat,
                dcx.advertencia,
                'HUERFANO' AS estatus_vinculacion,
                rp.id_cuenta_bancaria AS cuenta_bancaria_id,
                CONCAT_WS(' *', cb.alias, SUBSTRING(cuenta_bancaria, 5, 4)) AS cuenta_bancaria_alias,
                dcx.fecha_emision AS fecha_orden
            FROM detalles_xml dx
            INNER JOIN jerarquia_cfdi j ON dx.id_jerarquia_cfdi = j.id_jerarquia_cfdi
            INNER JOIN catalogo_cfdi cat_padre ON j.id_catalogo_cfdi_superior = cat_padre.id_catalogo_cfdi
            INNER JOIN datos_cfdi_xml dcx ON dcx.id_catalogo_cfdi = j.id_catalogo_cfdi
            LEFT JOIN datos_pago dp ON dp.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
            LEFT JOIN registro_pago rp ON dcx.id_dato_cfdi_xml = rp.id_dato_cfdi_xml_inferior
            LEFT JOIN cuentas_bancarias cb ON rp.id_cuenta_bancaria = cb.id_cuenta_bancaria
            LEFT JOIN datos_cfdi_xml padre_xml ON padre_xml.id_catalogo_cfdi = j.id_catalogo_cfdi_superior
            WHERE
                dcx.estatus = 1
                AND dcx.tipo_comprobante IN ('P', 'E', 'I')
                AND (cat_padre.estatus IS NULL OR cat_padre.estatus = 0)
                AND (:forma IS NULL OR IF(dcx.tipo_comprobante = 'P', dp.id_forma_pago, dcx.id_forma_pago) = :forma)
                AND (:emisor IS NULL
                    OR CONCAT(dcx.razon_social, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                    OR CONCAT(dcx.nombre_completo, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                )
                AND (:uso IS NULL OR dcx.id_catalogo_uso_cfdi = :uso)
                AND (:metodo IS NULL OR dcx.metodo_pago = :metodo)
        ) combinado
        ORDER BY combinado.origen_orden ASC, combinado.fecha_orden DESC
        """, nativeQuery = true)
    List<Map<String, Object>> obtenerListaXMLConHuerfanos(
            @Param("uso") String uso,
            @Param("metodo") String metodo,
            @Param("forma") String forma,
            @Param("emisor") String emisor,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    @Query(value = """
        SELECT COUNT(*)
        FROM detalles_xml dx
        INNER JOIN jerarquia_cfdi j ON dx.id_jerarquia_cfdi = j.id_jerarquia_cfdi
        INNER JOIN catalogo_cfdi cat_padre ON j.id_catalogo_cfdi_superior = cat_padre.id_catalogo_cfdi
        INNER JOIN datos_cfdi_xml dcx ON dcx.id_catalogo_cfdi = j.id_catalogo_cfdi
        LEFT JOIN datos_pago dp ON dp.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
        LEFT JOIN registro_pago rp ON dcx.id_dato_cfdi_xml = rp.id_dato_cfdi_xml_inferior
        LEFT JOIN cuentas_bancarias cb ON rp.id_cuenta_bancaria = cb.id_cuenta_bancaria
        LEFT JOIN datos_cfdi_xml padre_xml ON padre_xml.id_catalogo_cfdi = j.id_catalogo_cfdi_superior
        WHERE
            dcx.estatus = 1
            AND dcx.tipo_comprobante IN ('P', 'E', 'I')
            AND (cat_padre.estatus IS NULL OR cat_padre.estatus = 0)
            AND (:forma IS NULL OR IF(dcx.tipo_comprobante = 'P', dp.id_forma_pago, dcx.id_forma_pago) = :forma)
            AND (:emisor IS NULL
                OR CONCAT(dcx.razon_social, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                OR CONCAT(dcx.nombre_completo, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
            )
            AND (:uso IS NULL OR dcx.id_catalogo_uso_cfdi = :uso)
            AND (:metodo IS NULL OR dcx.metodo_pago = :metodo)
        """, nativeQuery = true)
    long contarHuerfanos(
            @Param("forma") String forma,
            @Param("emisor") String emisor,
            @Param("uso") String uso,
            @Param("metodo") String metodo
    );


    @Query(value = """
            SELECT COUNT(*)
            FROM datos_cfdi_xml dcx
            JOIN fch_luca_general.catalogo_uso_cfdi cuc
                ON cuc.id_catalogo_uso_cfdi = dcx.id_catalogo_uso_cfdi
            WHERE
                dcx.estatus = 3
                AND dcx.tipo_comprobante = 'I'
                AND (dcx.estatus_pago = 0 or dcx.estatus_pago is null)
            
                /* FILTROS PRINCIPALES */
                AND ( :uso IS NULL OR cuc.id_catalogo_uso_cfdi = :uso )
                AND ( :metodo IS NULL OR dcx.metodo_pago = :metodo )
            
                AND (
                    /* CONDICION 1: EL PADRE CUMPLE LOS FILTROS DIRECTAMENTE */
                    (
                   (:forma IS NULL OR dcx.id_forma_pago = :forma)
                        AND (
                            :emisor IS NULL
                            OR CONCAT(dcx.razon_social, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                            OR CONCAT(dcx.nombre_completo, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                        )
                    )
            
                    OR
            
                    /* CONDICION 2: EL PADRE TIENE UN HIJO QUE CUMPLE */
                    (
                        EXISTS (
                            SELECT 1
                            FROM jerarquia_cfdi j
                            JOIN datos_cfdi_xml child
                                ON child.id_catalogo_cfdi = j.id_catalogo_cfdi
                            LEFT JOIN datos_pago dp
                                ON dp.id_dato_cfdi_xml = child.id_dato_cfdi_xml
                            WHERE
                                j.id_catalogo_cfdi_superior = dcx.id_catalogo_cfdi
                                AND child.estatus = 3
            
                                AND (
                                    :forma IS NULL
                                    OR IF(
                                        child.tipo_comprobante = 'P',
                                        dp.id_forma_pago,
                                        child.id_forma_pago
                                    ) = :forma
                                )
                                AND (
                                    :emisor IS NULL
                                    OR CONCAT(child.razon_social, ' - ', child.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                                    OR CONCAT(child.nombre_completo, ' - ', child.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                                )
                        )
                    )
                )
                        AND NOT (
                            	dcx.tipo_comprobante = 'I'
                            	AND dcx.metodo_pago = 'PUE'
                           		AND dcx.id_forma_pago = '01'
                           		)
            """, nativeQuery = true)
    long contarTotalPadres(
            @Param("uso") String uso,
            @Param("metodo") String metodo,
            @Param("forma") String forma,
            @Param("emisor") String emisor
    );


    @Transactional(readOnly = true)
    @Query(value = """

            SELECT DISTINCT
                    DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y'),
                    dcx.id_dato_cfdi_xml AS idDatoCfdiXml,
                    dx.id_detalle_xml AS idDetalleXml,
                    dcx.id_catalogo_cfdi AS UUID,
                    j.id_catalogo_cfdi_superior AS uuidPadre,
                    dcx.tipo_comprobante AS tipo_comprobante,
            
                    CASE
                        WHEN dcx.tipo_comprobante = 'P' THEN dp.id_forma_pago
                        ELSE dcx.id_forma_pago
                    END AS forma_pago,
            
                    IF (dcx.tipo_comprobante = "P", dp.id_moneda, dcx.id_moneda) AS moneda,
                    COALESCE(rp.estatus, dcx.estatus) AS estatus,
                    DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') AS fecha_emision_formateada,
                    IF (dcx.tipo_comprobante = "P", DATE_FORMAT(dp.fecha_pago, '%d-%m-%Y'), DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y')) AS fecha_pago,
                    IF (dcx.tipo_comprobante = "P", dp.fecha_pago, dcx.fecha_emision) AS fecha_pago_full,
                    IF (j.id_catalogo_cfdi_superior IS NOT NULL, "VINCULADO", "PENDIENTE") AS estatus_vinculacion,
            
                    CASE
                        WHEN dcx.nombre_completo IS NOT NULL AND dcx.nombre_completo <> '' THEN dcx.nombre_completo
                        ELSE dcx.razon_social
                    END AS emisor_nombre,
                    dcx.RFC_emisor AS emisor_rfc,
            
                    IF (dcx.tipo_comprobante = "P", dx.total, dcx.total) AS monto,
            
                    dcx.estatus_sat,
                    dcx.advertencia,
                    rp.id_cuenta_bancaria AS cuenta_bancaria_id,
                    CONCAT_WS(' *', cb.alias, SUBSTRING(cuenta_bancaria, 5, 4)) AS cuenta_bancaria_alias
            
            FROM datos_cfdi_xml dcx
            LEFT JOIN jerarquia_cfdi j ON dcx.id_catalogo_cfdi = j.id_catalogo_cfdi
            LEFT JOIN detalles_xml dx ON dx.id_jerarquia_cfdi = j.id_jerarquia_cfdi
            LEFT JOIN datos_cfdi_xml padre ON padre.id_catalogo_cfdi = j.id_catalogo_cfdi_superior
            LEFT JOIN datos_pago dp ON dp.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml            
            LEFT JOIN registro_pago rp ON
                rp.id_dato_cfdi_xml = padre.id_dato_cfdi_xml
                AND (
                    (dcx.tipo_comprobante = 'P' AND rp.id_detalle_xml = dx.id_detalle_xml)
                    OR
                    (dcx.tipo_comprobante != 'P' AND rp.id_dato_cfdi_xml_inferior = dcx.id_dato_cfdi_xml)
                )
            LEFT JOIN cuentas_bancarias cb ON rp.id_cuenta_bancaria = cb.id_cuenta_bancaria
            
            WHERE 
            -- Por defecto    
            (
                dcx.tipo_comprobante = 'P'  -- Si es Pago, pasa sin importar el estatus
                OR
                dcx.estatus = 3             -- Si NO es pago (ej. Nota Crédito), debe estar activo
            )
            AND j.id_catalogo_cfdi_superior IS NOT NULL
            AND j.id_catalogo_cfdi_superior IN (:uuidsPadres)
        
            
            AND (:forma IS NULL OR IF(dcx.tipo_comprobante = 'P', dp.id_forma_pago, dcx.id_forma_pago) = :forma)
            AND (:emisor IS NULL 
                OR CONCAT(dcx.razon_social, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                OR CONCAT(dcx.nombre_completo, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
            )
            ORDER BY dcx.fecha_emision DESC;
""", nativeQuery = true)
    List<Map<String, Object>> obtenerHijosXML(
            @Param("uuidsPadres") List<String> uuidsPadres,
            @Param("forma") String forma,
            @Param("emisor") String emisor
    );


    @Query(value = """

            SELECT
                rp.id_registro_pago AS id_registro_pago,
                null as idDatoCfdiXml,
                null as idDetalleXml,
                null as UUID,
                padre.id_catalogo_cfdi AS uuidPadre,
                "P" AS tipo_comprobante,
                rp.id_forma_pago AS forma_pago,
                padre.id_moneda AS moneda,
                rp.estatus AS estatus,
                    DATE_FORMAT(rp.fecha_pago, '%d-%m-%Y') AS fecha_emision_formateada,
                DATE_FORMAT(rp.fecha_pago, '%d-%m-%Y') AS fecha_pago,
                rp.fecha_pago AS fecha_pago_full,
                rp.fecha_pago AS fecha_emision,
                'ABONO' AS estatus_vinculacion,
        
                CASE
                    WHEN padre.nombre_completo IS NOT NULL AND padre.nombre_completo <> '' THEN padre.nombre_completo
                    ELSE padre.razon_social
                END AS emisor_nombre,
                padre.RFC_emisor AS emisor_rfc,
                rp.monto_pago AS monto,
                rp.estatus_sat,
                rp.advertencia,
                rp.id_cuenta_bancaria AS cuenta_bancaria_id,
                CONCAT_WS(' *', cb.alias, SUBSTRING(cuenta_bancaria, 5, 4)) AS cuenta_bancaria_alias
        
            FROM registro_pago rp
            JOIN datos_cfdi_xml padre ON padre.id_dato_cfdi_xml = rp.id_dato_cfdi_xml
            LEFT JOIN cuentas_bancarias cb ON rp.id_cuenta_bancaria = cb.id_cuenta_bancaria
        
            WHERE
                (rp.tipo = 'Abono')
                AND padre.id_catalogo_cfdi IN (:uuidsPadres)
                    AND (:emisor IS NULL
                    OR CONCAT(padre.razon_social, ' - ', padre.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                    OR CONCAT(padre.nombre_completo, ' - ', padre.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                    )
                AND (:forma IS NULL OR rp.id_forma_pago = :forma)
        
            ORDER BY rp.fecha_pago ASC
        """, nativeQuery = true)
    List<Map<String, Object>> obtenerAbonos(
            @Param("uuidsPadres") List<String> uuidsPadres,
            @Param("forma") String forma,
            @Param("emisor") String emisor
    );

    @Query(value = """
        SELECT id_usuario_general 
        FROM fch_luca_general.usuario_general
        WHERE correo = :email;
        """, nativeQuery = true)
    Long obtenerIdByEmail(@Param("email") String email);

    @Query(value = """
        SELECT 
            id_cuenta_bancaria AS id,
            CONCAT_WS(' *', alias, SUBSTRING(cuenta_bancaria, 5, 4)) AS etiqueta
        FROM cuentas_bancarias
        """,
            countQuery = """
            SELECT COUNT(*) 
            FROM cuentas_bancarias
        """,
            nativeQuery = true)
    Page<Map<String, Object>> obtenerCuentasBancarias(Pageable pageable);

    @Query(value = """
            SELECT
                padre.id_dato_cfdi_xml AS idDatoCfdiXml,
                dx.id_detalle_xml AS idDetalleXml,
                        dp.id_forma_pago AS formaPago,
                dp.fecha_pago AS fechaPagoFull,
                dx.total AS monto,
                padre.estatus AS estatus,
                padre.estatus_sat AS estatusSat,
                padre.advertencia AS advertencia,
                rp.id_cuenta_bancaria AS cuentaBancariaId
            FROM detalles_xml dx
            INNER JOIN jerarquia_cfdi j ON dx.id_jerarquia_cfdi = j.id_jerarquia_cfdi
            INNER JOIN datos_cfdi_xml cfdi_pago ON cfdi_pago.id_catalogo_cfdi = j.id_catalogo_cfdi
            LEFT JOIN datos_pago dp ON dp.id_dato_cfdi_xml = cfdi_pago.id_dato_cfdi_xml
            INNER JOIN datos_cfdi_xml padre ON padre.id_dato_cfdi_xml = :idDato
            LEFT JOIN registro_pago rp ON
                rp.id_dato_cfdi_xml = padre.id_dato_cfdi_xml
                AND rp.id_detalle_xml = dx.id_detalle_xml
            WHERE
                dx.id_detalle_xml = :idDetalle
                AND cfdi_pago.tipo_comprobante = 'P'
        """, nativeQuery = true)
    InfoPagoDTO obtenerInfoPago(@Param("idDato") Long idDato,
                                @Param("idDetalle") Long idDetalle);

    @Transactional(readOnly = true)
    @Query(value = """
            SELECT sum(monto_pago) FROM registro_pago where id_dato_cfdi_xml = :idDato and estatus = 1
            """, nativeQuery = true)
    BigDecimal getMontoPagoByIdRegistroPago(Long idDato);

}
