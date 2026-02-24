package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.validators;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.ChequesRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.springframework.stereotype.Service;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.MENSAJE_ERROR_CAMPO_VACIO;

@Service
public class ChequesValidator{

    private final ChequesRepository chequesRepository;

    public ChequesValidator(ChequesRepository chequesRepository) {
        this.chequesRepository = chequesRepository;
    }

    /**VALIDACIONES**/
    public RespuestaAPI<Void> validarAltaCheques(Cheques cheque) {
        if (cheque.getIdCheque() == null && chequesRepository.getChequesByIdCheque(cheque.getNoOperacion()) >= 1) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new RespuestaAPI<>(3, "El numero de operacion ya existe", null);
        }
        if (cheque.getFechaExpedicion().isAfter(LocalDateTime.now())) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new RespuestaAPI<>(2, "La fecha de expedicion no puede ser mayor a la fecha actual", null);
        }
        if (cheque.getImporte().compareTo(BigDecimal.ZERO) < 0) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new RespuestaAPI<>(4, "El importe no puede ser menor a 0", null);
        }
        if (cheque.getBeneficiario() == null || cheque.getBeneficiario().isBlank()) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new RespuestaAPI<>(1, String.format(MENSAJE_ERROR_CAMPO_VACIO, "beneficiario"), null);
        }
        if (cheque.getIdCuentaBancaria() == null) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new RespuestaAPI<>(1, "Debe seleccionar una cuenta bancaria", null);
        }
        if (cheque.getNoOperacion() == null || cheque.getNoOperacion().isBlank()) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new RespuestaAPI<>(1, String.format(MENSAJE_ERROR_CAMPO_VACIO, "numero de operacion"), null);
        }
        return new RespuestaAPI<>(0, "OK", null);
    }

    public RespuestaAPI<Void> validarChequesValidacion(Long idCheque){
        if (idCheque == null) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new RespuestaAPI<>(1, String.format(MENSAJE_ERROR_CAMPO_VACIO, "cheque"), null);
        }

        Optional<Cheques> cheque = chequesRepository.findByIdCheque(idCheque);
        if (cheque.isEmpty()) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new RespuestaAPI<>(1, "El cheque no existe", null);
        }
        if (cheque.get().getEstatus() == 4) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new RespuestaAPI<>(2, "El cheque se encuentra Cancelado", null);
        }
        BigDecimal sumaMontoCfdiXml = chequesRepository.getSumaMontoCfdiXmlByIdCheque(idCheque);
        sumaMontoCfdiXml = sumaMontoCfdiXml != null ? sumaMontoCfdiXml : BigDecimal.ZERO;
        if (sumaMontoCfdiXml.compareTo(cheque.get().getImporte()) >= 0) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new RespuestaAPI<>(5, "El monto del cheque ya ha sido liquidado", null);
        }
        return new RespuestaAPI<>( null, null);
    }
}
