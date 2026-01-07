package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.registrodepago;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.RegistroPago;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.XmlPadreDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Repository
public interface RegistroPagoRepository extends JpaRepository<RegistroPago, Long> {


    @Transactional(readOnly = true)
    @Query(value = """
            
            
            
            SELECT
                    dcx.id_dato_cfdi_xml AS idDatoCfdiXml,
                    dcx.id_catalogo_cfdi AS UUID,
                    DATE_FORMAT(dcx.fecha_emision, '%d-%m-%Y') as fecha_emision,
                    CONCAT_WS(' - ',
                        CASE WHEN dcx.nombre_completo IS NOT NULL AND dcx.nombre_completo <> ''
                        THEN dcx.nombre_completo
                        ELSE dcx.razon_social END,
                        dcx.RFC_emisor
                    ) AS emisor_RFC,
            		cuc.id_catalogo_uso_cfdi AS uso,
                    dcx.tipo_comprobante,
                    dcx.metodo_pago,
                    dcx.id_forma_pago as forma_pago,
                    dcx.subtotal AS importe,
                    dcx.id_moneda as moneda,
                    (
            			SELECT COUNT(id_catalogo_cfdi) FROM jerarquia_cfdi WHERE id_catalogo_cfdi_superior = UUID
                    ) AS cantidad_jerarquia
            
            	FROM datos_cfdi_xml dcx
                JOIN fch_luca_general.catalogo_uso_cfdi cuc ON cuc.id_catalogo_uso_cfdi = dcx.id_catalogo_uso_cfdi
                WHERE
                tipo_comprobante = "I" AND
                dcx.estatus = 3
                ORDER BY dcx.fecha_emision ASC
            
            
            
            
            """, nativeQuery = true)
    List<XmlPadreDTO> obtenerListaXML(@Param("id") long id);  // TODO AÑADIR FILTROS
}
