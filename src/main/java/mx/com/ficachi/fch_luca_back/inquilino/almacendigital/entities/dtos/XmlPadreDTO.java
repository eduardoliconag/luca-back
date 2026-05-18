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
    private String uuid;
    private Timestamp fechaEmision;
    private String emisorRFC;
    private String tipoComprobante;
    private String metodoPago;
    private String formaPago;
    private BigDecimal importe;
    private String moneda;
    private Integer cantidadjeraquia;
}
