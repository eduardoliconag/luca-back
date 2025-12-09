package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor

public class CentroCostoDTO {
    private Long idDetalle;
    private Long idDato;
    private Long idCentroCosto;
    private Boolean asignarTodos;
    private Boolean esDato;
    private Boolean confirmar;
}
