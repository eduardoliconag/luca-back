package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Abonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.AltaAbonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.AbonosRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.validators.AbonosValidator;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.MENSAJE_EXITO;

@Service
public class AbonosServiceImpl implements AbonosService {

    private final AbonosRepository abonosRepository;
    private final AbonosValidator abonosValidator;
    private final DetallesChequesService detallesChequesService;

    public  AbonosServiceImpl(AbonosRepository abonosRepository,
                              AbonosValidator abonosValidator,
                              DetallesChequesService detallesChequesService) {
        this.abonosRepository = abonosRepository;
        this.abonosValidator = abonosValidator;
        this.detallesChequesService = detallesChequesService;
    }

    public RespuestaAPI<Void> altaAbono(AltaAbonos nuevoAbono) {
        RespuestaAPI<Void> respuesta = abonosValidator.validarAltaAbono(nuevoAbono);
        if (respuesta.getEstatus() != 0) return respuesta;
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
        return new RespuestaAPI<>( MENSAJE_EXITO, null);
    }
}
