package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import java.util.List;

import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Abonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.AnexosGenerales;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.AltaAbonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.AbonosProjection;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;

public interface AbonosService {

    RespuestaAPI<Abonos> obtenerAbono(Long idAbono);

    RespuestaAPI<Void> altaAbono(AltaAbonos nuevoAbono);

    RespuestaAPI<Void> editarAbono(AltaAbonos abono);

    RespuestaAPI<Void> eliminarAbono(Long idAbono, Long idCheque);

    RespuestaAPI<Void> eliminarAbonos(List<Long> idAbonos, Long idCheque);

    Paginacion<AbonosProjection> getAbonosVinculados(String emisor, Long idCheque, int page);

    RespuestaAPI<AnexosGenerales> obtenerAnexoAbono(Long idAnexoGeneral);
}
