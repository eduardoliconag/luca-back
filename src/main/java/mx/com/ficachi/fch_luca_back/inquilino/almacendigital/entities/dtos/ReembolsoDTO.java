package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import lombok.Getter;
import lombok.Setter;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;

import java.util.List;

@Getter
@Setter
public class ReembolsoDTO {

    private List<Cheques> altaCheques;
    private List<VinculacionCheques> vinculacionCheques;

    @Getter
    @Setter
    public static class VinculacionCheques{
        private Long idCheque;
        private List<Long> idDatosXML;
        private List<Long> idAbonos;
    }
}
