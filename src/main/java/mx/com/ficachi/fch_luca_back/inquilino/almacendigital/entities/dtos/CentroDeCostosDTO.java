package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
public class CentroDeCostosDTO {
    private String nombre;
    private Long id;

}