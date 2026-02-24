package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.ReembolsoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.consultaChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter.FiltroChequesDTO;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ManejoChequesService {

    Page<consultaChequesDTO> obtenerCheques(FiltroChequesDTO filtros);

    RespuestaAPI<Void> altaCheques(List<Cheques> listaCheques);

    RespuestaAPI<Void> vinculacionCheques(List<ReembolsoDTO.VinculacionCheques> listaVinculacionCheques);
}
