package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.ReembolsoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.consultaChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter.FiltroChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.ConsultaChequesProjection;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.ChequesRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.validators.ChequesValidator;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.List;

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
     *                - numero de operacion
     *                - referencia
     *                - concepto
     *                - pagina
     * @return lista paginada de cheques que cumplen con los filtros dados
     */
    @Override
    public Page<consultaChequesDTO> obtenerCheques(FiltroChequesDTO filtros) {
        return chequesRepository.obtenerCheques(filtros.getBeneficiario(), filtros.getCuentaOrigen(),
                        filtros.getNoOperacion(), filtros.getReferencia(), filtros.getConcepto(),
                        PageRequest.of(filtros.getPage(), 30))
                .map(ConsultaChequesProjection::toDto);
    }

    @Override
    public RespuestaAPI<Void> altaCheques(List<Cheques> listaCheques) {
        try {
            for (Cheques cheque : listaCheques) {
                RespuestaAPI<Void> response = chequesValidator.validarAltaCheques(cheque);
                if (response.getEstatus() != 0) return response;
                chequesRepository.save(cheque);
            }
        } catch (Exception e) {
            return new RespuestaAPI<>("Error al guardar el cheque: " + e.getMessage());
        }
        return new RespuestaAPI<>(0, "Cheques guardados correctamente", null);
    }

    public RespuestaAPI<Void> vinculacionCheques(List<ReembolsoDTO.VinculacionCheques> listaVinculacionCheques) {
        RespuestaAPI<Void> response = new RespuestaAPI<>(null);
        for (ReembolsoDTO.VinculacionCheques vinculacion : listaVinculacionCheques) {
            Long idCheque = vinculacion.getIdCheque();
            List<Long> idXMLs = vinculacion.getIdDatosXML();
            List<Long> idAbonos = vinculacion.getIdAbonos();

            RespuestaAPI<Void> chequeValido = chequesValidator.validarChequesValidacion(idCheque);
            if(chequeValido.getEstatus() != 0) return chequeValido;

            boolean xmlVacio = (idXMLs == null || idXMLs.isEmpty());
            boolean abonosVacio = (idAbonos == null || idAbonos.isEmpty());

            if (xmlVacio && abonosVacio) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return new RespuestaAPI<>(1, "Debes enviar al menos un XML o un abono", null);
            }

            response = detallesChequesService.vincularChequesConXML(idXMLs, idCheque);
            if(response.getEstatus() != 0) return response;

            response = detallesChequesService.vincularChequesConAbonos(idAbonos, idCheque);
            if(response.getEstatus() != 0) return response;

        }
        return response;
    }
}
