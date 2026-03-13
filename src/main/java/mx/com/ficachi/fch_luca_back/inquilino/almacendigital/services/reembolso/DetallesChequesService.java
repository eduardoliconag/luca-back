package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.AltaAbonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.XMLReembolsoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter.FiltroDetallesChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.TotalDetallesChequesProjection;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;

import java.util.List;

public interface DetallesChequesService {

    RespuestaAPI<Void> vincularChequesConXML(List<Long> idXMLs, Long idCheque);

    void vincularChequesConAbonos(Long idAbonos, Long idCheque);

    void actualizarVinculacionCheque(AltaAbonos abono, Long idCheque);

    Paginacion<XMLReembolsoDTO> obtenerXMLVinculadosCheque(FiltroDetallesChequesDTO filtro);

    TotalDetallesChequesProjection getTotalDetallesCheques(Long idCheque);

    RespuestaAPI<Void> desvincularChequesConXML(List<Long> idXMLs, Long idCheque, boolean todos);
}
