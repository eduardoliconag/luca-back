package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
public class ProductosDTO {

    private String claveDescripcion;
    private BigDecimal descuento;
    private BigDecimal cantidad;
    private String producto;

    private DetalleTotalDTO detalleTotal;

    @JsonProperty("id_moneda")
    private String idMoneda;

    private Long idDetalleXML;
    private BigDecimal totalProd;

    private CentroDeCostosDTO centroDeCostos;

    private BigDecimal precioU;

    // ===== Nested DTOs (mismo archivo) =====

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Getter
    @Setter
    public static class DetalleTotalDTO {

        private BigDecimal descuento;
        private BigDecimal total;
        private BigDecimal trasladado;
        private BigDecimal subtotal;
        private BigDecimal retenido;

        @JsonProperty("id_moneda")
        private String idMoneda;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Getter
    @Setter
    public static class CentroDeCostosDTO {
        private String nombre;
        private Long id;

    }
}
