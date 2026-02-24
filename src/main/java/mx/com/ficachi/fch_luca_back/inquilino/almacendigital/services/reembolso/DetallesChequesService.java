package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;

import java.util.List;

public interface DetallesChequesService {

    RespuestaAPI<Void> vincularChequesConXML(List<Long> idXMLs, Long idCheque);

    RespuestaAPI<Void> vincularChequesConAbonos(List<Long> idAbonos, Long idCheque);
}
