package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.validators;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Abonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.AltaAbonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.AbonosRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.ChequesRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.PersonasRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.MENSAJE_ERROR_CAMPO_VACIO;

@Service
public class AbonosValidator {

    private PersonasRepository personasRepository;
    private AbonosRepository abonosRepository;
    private final ChequesRepository chequesRepository;

    public  AbonosValidator(PersonasRepository personasRepository,
                            AbonosRepository abonosRepository,
                            ChequesRepository chequesRepository) {
        this.personasRepository = personasRepository;
        this.abonosRepository = abonosRepository;
        this.chequesRepository = chequesRepository;
    }
    public RespuestaAPI<Void> validarAltaAbono(AltaAbonos abono) {
        if (abono.getFechaAbono().isAfter(LocalDateTime.now())) {
            return new RespuestaAPI<>(2, "La fecha de expedicion no puede ser mayor a la fecha actual", null);
        }
        if (abono.getImporte().compareTo(BigDecimal.ZERO) < 0) {
            return new RespuestaAPI<>(4, "El importe no puede ser menor a 0", null);
        }
        if(abono.getIdPersona() == null){
            return new RespuestaAPI<>(1, String.format(MENSAJE_ERROR_CAMPO_VACIO, "Id del Emisor"), null);
        }
        if(abono.getIdPersona() < 1 || !personasRepository.existsById(abono.getIdPersona())) {
            return new RespuestaAPI<>(1, "Ingrese un emisor valido", null);
        }
        if(abono.getIdAbono() != null && (abono.getIdAbono() < 1 || !abonosRepository.existsById(abono.getIdAbono()))){
            return new RespuestaAPI<>(1, "Ingrese el id de un abono valido", null);
        }
        if(chequesRepository.existByIdCheque(abono.getIdCheque()) <= 0){
            return new RespuestaAPI<>(1, "Ingrese el id de un cheque valido", null);
        }

        Optional<Cheques> cheque = chequesRepository.findByIdCheque(abono.getIdCheque());
        BigDecimal sumaMontoCfdiXml = chequesRepository.getSumaMontoCfdiXmlByIdCheque(abono.getIdCheque());
        BigDecimal sumaTotalXML = abono.getImporte().add(sumaMontoCfdiXml);

        if(abono.getIdAbono() != null){
            Abonos abonoExistente = abonosRepository.findAbonosByIdAbono(abono.getIdAbono());
            sumaTotalXML = sumaTotalXML.subtract(abonoExistente.getImporte());
        }

        if(sumaTotalXML.compareTo(cheque.get().getImporte()) > 0){
            return new RespuestaAPI<>(1, "El monto del cheque ya ha sido liquidado", null);
        }

        return new RespuestaAPI<>(0, "OK", null);
    }
}
