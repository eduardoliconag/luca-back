package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.sql.Timestamp;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor


public class XmlPadreDTO {
    private Long idDatoCfdiXml;
    private String UUID;
    private Timestamp fecha_emision;
    private String emisor_RFC;
    private String tipo_comprobante;
    private String metodo_pago;
    private String forma_pago;
    private BigDecimal importe;
    private String moneda;
    private Integer cantidad_jeraquia;
}
