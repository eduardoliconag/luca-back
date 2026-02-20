package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FiltroChequesDTO {

    String beneficiario;
    String cuentaOrigen;
    String noOperacion;
    String referencia;
    String concepto;
    Integer page = 0;
}
