package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.ExportacionDetallesXML;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Repository
public interface ExportacionDetallesXMLRepository extends JpaRepository<ExportacionDetallesXML, Long> {

    @Transactional (readOnly = true)
    @Query(value = """
            SELECT * 
            FROM exportacion_detalles_xml 
            WHERE fecha_emision LIKE CONCAT('%', :fecha, '%')
            and tipo != 'P'
            order by fecha_emision
            """, nativeQuery = true)
    List<Map<String, Object>> obtenerDetallesPorFecha(@Param("fecha") String fecha);

    @Transactional (readOnly = true)
    @Query(value = """
            SELECT * FROM exportacion_detalles_xml WHERE emisor_RFC LIKE CONCAT('%', :emisor, '%')
            and tipo != 'P'
            order by fecha_emision
            """, nativeQuery = true)
    List<Map<String, Object>> obtenerDetallesPorEmisor(@Param("emisor") String emisor);
}