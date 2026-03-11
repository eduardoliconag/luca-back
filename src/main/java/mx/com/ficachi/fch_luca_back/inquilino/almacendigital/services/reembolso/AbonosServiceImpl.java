package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Abonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.AltaAbonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.AbonosProjection;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.AbonosRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.validators.AbonosValidator;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.MENSAJE_EXITO;

@Service
public class AbonosServiceImpl implements AbonosService {

    private final AbonosRepository abonosRepository;
    private final AbonosValidator abonosValidator;
    private final DetallesChequesService detallesChequesService;

    public AbonosServiceImpl(AbonosRepository abonosRepository, AbonosValidator abonosValidator,
            DetallesChequesService detallesChequesService) {
        this.abonosRepository = abonosRepository;
        this.abonosValidator = abonosValidator;
        this.detallesChequesService = detallesChequesService;
    }

    public RespuestaAPI<Abonos> obtenerAbono(Long idAbono) {
        Abonos abono = abonosRepository.findAbonosByIdAbono(idAbono);
        if (abono == null) {
            return new RespuestaAPI<>(1, "El abono no existe", null);
        }
        return new RespuestaAPI<>(0, "OK", abono);
    }

    public RespuestaAPI<Void> altaAbono(AltaAbonos nuevoAbono) {
        RespuestaAPI<Void> respuesta = abonosValidator.validarAltaAbono(nuevoAbono);
        if (respuesta.getEstatus() != 0)
            return respuesta;
        Abonos abono = new Abonos();

        if (nuevoAbono.getIdAbono() != null) {
            abono = abonosRepository.findAbonosByIdAbono(nuevoAbono.getIdAbono());
            abono.setIdAbono(nuevoAbono.getIdAbono());
        }
        abono.setFechaAbono(nuevoAbono.getFechaAbono());
        abono.setImporte(nuevoAbono.getImporte());
        abono.setIdPersona(nuevoAbono.getIdPersona());
        abono.setConcepto(nuevoAbono.getConcepto());
        abono.setIdAnexoGeneral(nuevoAbono.getIdAnexoGeneral());
        abonosRepository.save(abono);

        detallesChequesService.vincularChequesConAbonos(abono.getIdAbono(), nuevoAbono.getIdCheque());
        return new RespuestaAPI<>(MENSAJE_EXITO, null);
    }

    @Override
    public RespuestaAPI<Void> editarAbono(Abonos abono) {
        //RespuestaAPI<Void> respuesta = abonosValidator.validarAltaAbono(nuevoAbono);
        //if (respuesta.getEstatus() != 0) {
        //    return respuesta;
        //}
//
        //abonosRepository.save(abono);
        return new RespuestaAPI<>(MENSAJE_EXITO, null);
    }

    @Override
    public RespuestaAPI<Void> cancelarAbono(Long idAbono) {
        
        return new RespuestaAPI<>(MENSAJE_EXITO, null);
    }

    public Paginacion<AbonosProjection> getAbonosVinculados(String emisor, Long idCheque, int page) {
        Pageable pageable = PageRequest.of(page, 30);
        Page<AbonosProjection> abonos = abonosRepository.getAbonosVinculados(emisor, idCheque, pageable);
        return Paginacion.paginacion(abonos);
    }
}
