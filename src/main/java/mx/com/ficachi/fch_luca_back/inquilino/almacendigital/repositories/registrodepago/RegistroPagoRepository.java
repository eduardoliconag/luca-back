package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.registrodepago;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.RegistroPago;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Repository
public interface RegistroPagoRepository extends JpaRepository<RegistroPago, Long> {

    boolean existsByIdDatoCfdiXmlAndIdDatoCfdiXmlInferior(Long idPadre, Long idHijo);




    @Transactional(readOnly = true)
    @Query(value = """
            
            SELECT
                dcx.id_dato_cfdi_xml AS idDatoCfdiXml,
                dcx.id_catalogo_cfdi AS UUID,
                DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') as fecha_emision,
                CASE WHEN dcx.nombre_completo IS NOT NULL AND dcx.nombre_completo <> '' THEN dcx.nombre_completo ELSE dcx.razon_social END AS emisor_nombre,
                dcx.RFC_emisor AS emisor_RFC,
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
                            
                    (:fechaEmision IS NULL OR DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') LIKE CONCAT('%', :fechaEmision, '%'))
                    
            		AND dcx.estatus = 3
                    AND (:emisor IS NULL
                        OR CONCAT(dcx.razon_social, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                        OR CONCAT(dcx.nombre_completo, ' - ', dcx.RFC_emisor) LIKE CONCAT('%', :emisor, '%')
                    )
                    AND (:uso IS NULL OR cuc.id_catalogo_uso_cfdi = :uso)
                    AND (:tipo IS NULL OR dcx.tipo_comprobante = :tipo)
                    AND (:metodo IS NULL OR dcx.metodo_pago = :metodo)
            		AND (:forma IS NULL OR dcx.id_forma_pago = :forma)
            
                ORDER BY dcx.fecha_emision ASC
            
            """, nativeQuery = true)
    List<Map<String, Object>> obtenerListaXML(@Param("emisor") String emisor,
                                      @Param("uso") String uso,
                                      @Param("tipo") String tipo,
                                      @Param("metodo") String metodo,
                                      @Param("forma") String forma,
                                              @Param("fechaEmision") String fechaEmision);



    @Transactional(readOnly = true)
    @Query(value = """
            
            SELECT
                dcx.id_dato_cfdi_xml AS idDatoCfdiXml,
                dcx.id_catalogo_cfdi AS UUID,
                j.id_catalogo_cfdi_superior AS uuidPadre,
                dcx.tipo_comprobante AS tipo_comprobante,
                IF (dcx.tipo_comprobante = "P",
                    "PUE",
                    dcx.id_forma_pago
                ) AS forma_pago,
                IF (dcx.tipo_comprobante = "P",
                    dp.id_moneda,
                    dcx.id_moneda
                ) AS moneda,
                dcx.estatus AS estatus,
                DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') AS fecha_emision,
                DATE_FORMAT(dp.fecha_pago, '%d-%m-%Y') AS fecha_abono,
                IF((SELECT COUNT(sub_j.id_catalogo_cfdi_superior) FROM jerarquia_cfdi sub_j WHERE sub_j.id_catalogo_cfdi = dcx.id_catalogo_cfdi)   >  0,
                    "VINCULADO",
                    "PENDIENTE"
                ) AS estatus_vinculacion,
                 -- cuenta_bancaria_id
                 -- cuenta_bancaria_alias
                CASE
                    WHEN dcx.nombre_completo IS NOT NULL AND dcx.nombre_completo <> '' THEN dcx.nombre_completo
                    ELSE dcx.razon_social
                END AS emisor_nombre,
                dcx.RFC_emisor AS emisor_rfc,
                dx.total AS abono

            
            FROM datos_cfdi_xml dcx
            JOIN detalles_xml dx ON dx.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
            LEFT JOIN datos_pago dp ON dp.id_dato_cfdi_xml = dcx.id_dato_cfdi_xml
            LEFT JOIN jerarquia_cfdi j ON dcx.id_catalogo_cfdi = j.id_catalogo_cfdi
            WHERE            
                j.id_catalogo_cfdi_superior IN (:uuidsPadres)
                AND dcx.estatus = 3
            
            ORDER BY dcx.fecha_emision ASC
            
            """, nativeQuery = true)
    List<Map<String, Object>> obtenerHijosXML(@Param("uuidsPadres") List<String> uuidsPadres);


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





}
