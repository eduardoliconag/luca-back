package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
public class DetalleTotalDTO {

    private BigDecimal descuento;
    private BigDecimal total;
    private BigDecimal trasladado;
    private BigDecimal subtotal;
    private BigDecimal retenido;

    @JsonProperty("id_moneda")
    private String idMoneda;
}