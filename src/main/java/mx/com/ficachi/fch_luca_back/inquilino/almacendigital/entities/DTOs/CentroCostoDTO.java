package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DTOs;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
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


    public CentroCostoDTO(Long idDetalle, Long idCentroCosto) {
        this.idDetalle = idDetalle;
        this.idCentroCosto = idCentroCosto;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CentroCostoDTO that = (CentroCostoDTO) o;
        return Objects.equals(idDetalle, that.idDetalle);
    }
    @Override
    public int hashCode() {
        return Objects.hash(idDetalle);
    }


}
