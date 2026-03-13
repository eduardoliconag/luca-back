package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VinculacionXMLChequeDTO {

    private List<Long> idXMLs;
    private Long idCheque;
    private boolean vincular = true;

}
