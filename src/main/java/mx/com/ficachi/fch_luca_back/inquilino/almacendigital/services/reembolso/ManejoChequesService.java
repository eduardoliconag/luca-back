package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.ConsultaChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.ReembolsoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter.FiltroChequesDTO;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;

import java.util.List;

public interface ManejoChequesService {

    Paginacion<ConsultaChequesDTO> obtenerCheques(FiltroChequesDTO filtros);

    RespuestaAPI<Void> altaCheques(Cheques cheques);

    RespuestaAPI<Void> cancelarCheque(Long idCheque);

    RespuestaAPI<Void> vinculacionCheques(List<ReembolsoDTO.VinculacionCheques> listaVinculacionCheques);
}
