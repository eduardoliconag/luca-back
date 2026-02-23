package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.ReembolsoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.XMLReembolsoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.consultaChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter.FiltroChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.ConsultaChequesProjection;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.ChequesRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class ManejoChequesServiceImpl implements ManejoChequesService{

    private final ChequesRepository chequesRepository;
    private final DatosCFDIXMLRepository datosCFDIXMLRepository;

    public ManejoChequesServiceImpl(ChequesRepository chequesRepository,
                                    DatosCFDIXMLRepository datosCFDIXMLRepository){
        this.chequesRepository = chequesRepository;
        this.datosCFDIXMLRepository = datosCFDIXMLRepository;
    }

    /**
     * Obtiene los cheques que cumplen con los filtros dados.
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
    public Page<consultaChequesDTO> obtenerCheques(FiltroChequesDTO filtros){
        return chequesRepository.obtenerCheques(filtros.getBeneficiario(), filtros.getCuentaOrigen(),
                            filtros.getNoOperacion(), filtros.getReferencia(), filtros.getConcepto(),
                            PageRequest.of(filtros.getPage(), 30))
                            .map(ConsultaChequesProjection::toDto);
    }

    @Override
    public RespuestaAPI<Void> altaCheques(List<Cheques> listaCheques) {
        try {
            for (Cheques cheque : listaCheques) {
                RespuestaAPI<Void> response = validarCheques(cheque);
                if (response.getEstatus() != 0) return response;
                chequesRepository.save(cheque);
            }
        } catch (Exception e) {
            return new RespuestaAPI<>("Error al guardar el cheque: " + e.getMessage());
        }
        return new RespuestaAPI<>( 0, "Cheques guardados correctamente", null);
    }

    private RespuestaAPI<Void> validarCheques(Cheques cheque) {
        if(cheque.getIdCheque() == null && chequesRepository.getChequesByIdCheque(cheque.getNoOperacion()) >= 1){
            return new RespuestaAPI<>(3, "El numero de operacion ya existe", null);
        }
        if (cheque.getFechaExpedicion().isAfter(LocalDateTime.now())) {
            return new RespuestaAPI<>(2, "La fecha de expedicion no puede ser mayor a la fecha actual", null);
        }
        if(cheque.getImporte().compareTo(BigDecimal.ZERO) < 0){
            return new RespuestaAPI<>(4, "El importe no puede ser menor a 0", null);
        }
        if(cheque.getBeneficiario() == null || cheque.getBeneficiario().isBlank()){
            return new RespuestaAPI<>(1, String.format(MENSAJE_ERROR_CAMPO_VACIO, "beneficiario"), null);
        }
        if(cheque.getIdCuentaBancaria() == null){

            return new RespuestaAPI<>(1,"Debe seleccionar una cuenta bancaria", null);
        }
        if(cheque.getNoOperacion() == null || cheque.getNoOperacion().isBlank()){
            return new RespuestaAPI<>(1, String.format(MENSAJE_ERROR_CAMPO_VACIO, "numero de operacion"), null);
        }
        return new RespuestaAPI<>(0,"OK", null);
    }

    private RespuestaAPI<Void> validarChequesVinculacion(List<ReembolsoDTO.VinculacionCheques> listaVinculacionCheques){
        for(ReembolsoDTO.VinculacionCheques vinculacion : listaVinculacionCheques){
            if(vinculacion.getIdCheque() == null) return new RespuestaAPI<>(1, String.format(MENSAJE_ERROR_CAMPO_VACIO, "id del cheque"), null);

            Optional<Cheques> cheque = chequesRepository.findByIdCheque(vinculacion.getIdCheque());

            if(cheque.isEmpty()){
                return new RespuestaAPI<>(1, "El cheque no existe", null);
            }
            if(cheque.get().getEstatus() == 4){
                return new RespuestaAPI<>(1, "El cheque se encuentra Cancelado", null);
            }
            BigDecimal sumaMontoCfdiXml = chequesRepository.getSumaMontoCfdiXmlByIdCheque(vinculacion.getIdCheque());
            if(sumaMontoCfdiXml.compareTo(cheque.get().getImporte()) >= 0){
                return new RespuestaAPI<>(1, "El monto del cheque ya ha sido liquidado", null);
            }
            List<Long> idXMLs = vinculacion.getIdDatosXML();
            for(Long idDatoXML: idXMLs){
//                Optional<XMLReembolsoDTO> datosCFDIXML = datosCFDIXMLRepository.findById(idDatoXML);
//                if(datosCFDIXML.isEmpty()){
//                    return new RespuestaAPI<>(1, "El CFDI no existe", null);
//                }
            }


        }
        return new RespuestaAPI<>("ok", null);
    }
}
