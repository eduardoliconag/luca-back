package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConsultaChequesDTO {

    private Integer idCheque;
    private Integer estatus;
    private LocalDateTime fechaExpedicion;
    private String beneficiario;
    private String cuentaOrigen;
    private String noOperacion;
    private String referencia;
    private String concepto;
    private BigDecimal importe;
    private BigDecimal vinculado;
    private BigDecimal pendVincular;

}
