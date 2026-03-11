package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.validators;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.ChequesRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.MENSAJE_ERROR_CAMPO_VACIO;

@Service
public class ChequesValidator{

    private final ChequesRepository chequesRepository;
    private final DatosCFDIXMLRepository datosCFDIXMLRepository;

    public ChequesValidator(ChequesRepository chequesRepository, DatosCFDIXMLRepository datosCFDIXMLRepository) {
        this.chequesRepository = chequesRepository;
        this.datosCFDIXMLRepository = datosCFDIXMLRepository;
    }

    /**VALIDACIONES**/
    public RespuestaAPI<Void> validarAltaCheques(Cheques cheque) {
//        if (chequesRepository.getChequesByNoOperacion(cheque.getNoOperacion()) >= 1) {
//            return new RespuestaAPI<>(3, "El numero de operacion ya existe", null);
//        }
        if (cheque.getFechaExpedicion().isAfter(LocalDateTime.now())) {
            return new RespuestaAPI<>(2, "La fecha de expedicion no puede ser mayor a la fecha actual", null);
        }
        if (cheque.getImporte().compareTo(BigDecimal.ZERO) < 0) {
            return new RespuestaAPI<>(4, "El importe no puede ser menor a 0", null);
        }
        if (cheque.getBeneficiario() == null || cheque.getBeneficiario().isBlank()) {
            return new RespuestaAPI<>(1, String.format(MENSAJE_ERROR_CAMPO_VACIO, "beneficiario"), null);
        }
        if (cheque.getIdCuentaBancaria() == null) {
            return new RespuestaAPI<>(1, "Debe seleccionar una cuenta bancaria", null);
        }
        if (cheque.getNoOperacion() == null || cheque.getNoOperacion().isBlank()) {
            return new RespuestaAPI<>(1, String.format(MENSAJE_ERROR_CAMPO_VACIO, "numero de operacion"), null);
        }
        return new RespuestaAPI<>(0, "OK", null);
    }


    public RespuestaAPI<Void> validarChequesVinculacion(Long idCheque){
        if (idCheque == null) {
            return new RespuestaAPI<>(1, String.format(MENSAJE_ERROR_CAMPO_VACIO, "cheque"), null);
        }

        Optional<Cheques> cheque = chequesRepository.findByIdCheque(idCheque);
        if (cheque.isEmpty()) {
            return new RespuestaAPI<>(1, "El cheque no existe", null);
        }
        if (cheque.get().getEstatus() == 4) {
            return new RespuestaAPI<>(2, "El cheque se encuentra Cancelado", null);
        }
        BigDecimal sumaMontoCfdiXml = chequesRepository.getSumaMontoCfdiXmlByIdCheque(idCheque);
        sumaMontoCfdiXml = sumaMontoCfdiXml != null ? sumaMontoCfdiXml : BigDecimal.ZERO;
        if (sumaMontoCfdiXml.compareTo(cheque.get().getImporte()) >= 0) {
            return new RespuestaAPI<>(5, "El monto del cheque ya ha sido liquidado", null);
        }
        return new RespuestaAPI<>( null, null);
    }

    public boolean validarMontoVinculacion(Long idCheque, List<Long> idXMLs){ 
        Optional<Cheques> cheque = chequesRepository.findByIdCheque(idCheque);
        BigDecimal sumaMontoCfdiXml = chequesRepository.getSumaMontoCfdiXmlByIdCheque(idCheque);
        
        BigDecimal sumaTotalXML = idXMLs.stream()
            .map(idDatoXML -> datosCFDIXMLRepository.obtenerTotalDatos(idDatoXML))
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, (a, b) -> a.add(b)).add(sumaMontoCfdiXml);

        if(cheque.get().getEstatus() == 1 || sumaTotalXML.compareTo(cheque.get().getImporte()) > 0){
            return false;
        }

        return true;
    }
}
