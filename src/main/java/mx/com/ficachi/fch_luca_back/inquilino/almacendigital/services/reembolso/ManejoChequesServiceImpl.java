package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.ReembolsoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.ConsultaChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter.FiltroChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.ConsultaChequesProjection;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.ChequesRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.validators.ChequesValidator;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.apache.poi.ss.formula.functions.T;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.List;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.MENSAJE_EXITO;

@Service
public class ManejoChequesServiceImpl implements ManejoChequesService {

    private final ChequesRepository chequesRepository;
    private final DetallesChequesService detallesChequesService;
    private final ChequesValidator chequesValidator;
    public ManejoChequesServiceImpl(ChequesRepository chequesRepository,
                                    DetallesChequesService detallesChequesService,
                                    ChequesValidator chequesValidator) {
        this.chequesRepository = chequesRepository;
        this.detallesChequesService = detallesChequesService;
        this.chequesValidator = chequesValidator;
    }

    /**
     * Obtiene los cheques que cumplen con los filtros dados.
     *
     * @param filtros filtra por:
     *                - beneficiario
     *                - cuenta origen
     *                - número de operación
     *                - referencia
     *                - concepto
     *                - página
     * @return lista paginada de cheques que cumplen con los filtros dados
     */
    @Override
    public Paginacion<ConsultaChequesDTO> obtenerCheques(FiltroChequesDTO filtros) {
        int page = filtros.getPage();
        Pageable pageable = PageRequest.of(page, 30);

        Page<ConsultaChequesDTO> consultaCheques = chequesRepository.obtenerCheques(filtros.getBeneficiario(), filtros.getCuentaOrigen(),
                        filtros.getNoOperacion(), filtros.getReferencia(), filtros.getConcepto(), pageable)
                .map(ConsultaChequesProjection::toDto);

        return Paginacion.paginacion(consultaCheques);
    }

    @Override
    public RespuestaAPI<Void> altaCheques(Cheques cheque) {
        try {
            RespuestaAPI<Void> response = chequesValidator.validarAltaCheques(cheque);
            if (response.getEstatus() != 0) return response;
            chequesRepository.save(cheque);
        } catch (Exception e) {
            return new RespuestaAPI<>("Error al guardar el cheque: " + e.getMessage());
        }
        return new RespuestaAPI<>(0, MENSAJE_EXITO, null);
    }
    
    @Override
    public RespuestaAPI<Void> cancelarCheque(Long idCheque) {
        try {
            chequesRepository.actualizarEstatusCheque(idCheque, 4);
            return new RespuestaAPI<>(0, MENSAJE_EXITO, null);
        } catch (Exception e) {
            return new RespuestaAPI<>("Error al cancelar el cheque: " + e.getMessage());
        }
    }

    public RespuestaAPI<Void> vinculacionCheques(List<ReembolsoDTO.VinculacionCheques> listaVinculacionCheques) {
        RespuestaAPI<Void> response = new RespuestaAPI<>(null);
        for (ReembolsoDTO.VinculacionCheques vinculacion : listaVinculacionCheques) {
            Long idCheque = vinculacion.getIdCheque();
            List<Long> idXMLs = vinculacion.getIdDatosXML();

            RespuestaAPI<Void> chequeValido = chequesValidator.validarChequesVinculacion(idCheque);
            if(chequeValido.getEstatus() != 0) return chequeValido;

            if (idXMLs == null || idXMLs.isEmpty()) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return new RespuestaAPI<>(1, "Debes enviar al menos un XML o un abono", null);
            }

            response = detallesChequesService.vincularChequesConXML(idXMLs, idCheque);
            if(response.getEstatus() != 0) return response;

        }
        return response;
    }
}
