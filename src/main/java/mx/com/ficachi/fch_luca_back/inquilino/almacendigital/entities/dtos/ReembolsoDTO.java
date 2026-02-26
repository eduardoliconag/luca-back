package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ReembolsoDTO {

    private List<VinculacionCheques> vinculacionCheques;

    @Getter
    @Setter
    public static class VinculacionCheques{
        private Long idCheque;
        private List<Long> idDatosXML;
        private List<Long> idAbonos;
    }
}
