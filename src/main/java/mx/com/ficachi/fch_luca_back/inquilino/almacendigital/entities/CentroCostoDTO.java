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
    private Long id;
    private Long idCentroCostos;
    private boolean asignarTodos;
    private boolean esDato;
}
