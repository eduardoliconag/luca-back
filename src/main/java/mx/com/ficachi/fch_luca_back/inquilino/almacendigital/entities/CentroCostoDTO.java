package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor

public class CentroCostoDTO {
    private List<Long> idDetalleXML;
    private Long idCentroCostos;

}
