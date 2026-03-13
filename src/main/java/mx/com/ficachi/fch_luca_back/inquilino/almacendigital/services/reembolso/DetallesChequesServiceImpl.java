package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DetallesCheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.AltaAbonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.DetallesChequeVinculado;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.XMLReembolsoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter.FiltroDetallesChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.TotalDetallesChequesProjection;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.XMLReembolsoProjection;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.AbonosRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.ChequesRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.DetallesChequesRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.validators.ChequesValidator;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.math.BigDecimal;
import java.util.List;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.MENSAJE_CONEXCEPCION;

@Service
public class DetallesChequesServiceImpl implements DetallesChequesService{

    private final DetallesChequesRepository detallesChequesRepository;
    private final DatosCFDIXMLRepository datosCFDIXMLRepository;
    private final AbonosRepository abonosRepository;
    private final ChequesRepository chequesRepository;
    private final ChequesValidator chequesValidator;

    public DetallesChequesServiceImpl(DatosCFDIXMLRepository datosCFDIXMLRepository,
                                      DetallesChequesRepository detallesChequesRepository,
                                      AbonosRepository abonosRepository,
                                      ChequesRepository chequesRepository,
                                      ChequesValidator chequesValidator) {
        this.datosCFDIXMLRepository = datosCFDIXMLRepository;
        this.detallesChequesRepository = detallesChequesRepository;
        this.abonosRepository = abonosRepository;
        this.chequesRepository = chequesRepository;
        this.chequesValidator = chequesValidator;
    }

    @Override
    public RespuestaAPI<Void> vincularChequesConXML(List<Long> idXMLs, Long idCheque) {
        try {

            if(!chequesValidator.validarMontoVinculacion(idCheque, idXMLs)){
                return new RespuestaAPI<>(1, "El monto del cheque ya ha sido liquidado", null);
            }

            for (Long idDatoXML : idXMLs) {
                int datosCFDIXML = datosCFDIXMLRepository.existPorId(idDatoXML);
                if (datosCFDIXML < 1) {
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    return new RespuestaAPI<>(1, "El CFDI no existe", null);
                }
                BigDecimal totalXML = datosCFDIXMLRepository.obtenerTotalDatos(idDatoXML);
                DetallesCheques nuevoDetalle = new DetallesCheques();
                nuevoDetalle.setIdCheque(idCheque);
                nuevoDetalle.setIdDatoCFDIXML(idDatoXML);
                nuevoDetalle.setMotoCFDI(totalXML);
                nuevoDetalle.setIdAbono(null);
                detallesChequesRepository.save(nuevoDetalle);
            }

            Cheques cheque = chequesRepository.findByIdCheque(idCheque).get();
            BigDecimal sumaMontoCfdiXml = chequesRepository.getSumaMontoCfdiXmlByIdCheque(idCheque);
            chequesRepository.actualizarEstatusCheque(idCheque, sumaMontoCfdiXml.compareTo(cheque.getImporte()) == 0 ? 1 : 2);

            RespuestaAPI<Void> response = chequesValidator.validarChequesVinculacion(idCheque);
            if(response.getEstatus() != 0) return response;
            return new RespuestaAPI<>(null, null);

        } catch (Exception e) {
            return new RespuestaAPI<>(String.format(MENSAJE_CONEXCEPCION, e.getMessage()));
        }
    }

    @Override
    public void vincularChequesConAbonos(Long idAbono, Long idCheque) {
        if(detallesChequesRepository.abonoYaAsignado(idAbono) > 0){
            return;
        }
        BigDecimal importeAbono = abonosRepository.obtenerImporteAbono(idAbono);
        importeAbono = importeAbono != null ? importeAbono : BigDecimal.ZERO;

        DetallesCheques nuevoDetalle = new DetallesCheques();
        nuevoDetalle.setIdCheque(idCheque);
        nuevoDetalle.setIdDatoCFDIXML(null);
        nuevoDetalle.setMotoCFDI(importeAbono);
        nuevoDetalle.setIdAbono(idAbono);
        detallesChequesRepository.save(nuevoDetalle);

        Cheques cheque = chequesRepository.findByIdCheque(idCheque).get();
        BigDecimal sumaMontoCfdiXml = chequesRepository.getSumaMontoCfdiXmlByIdCheque(idCheque);
        chequesRepository.actualizarEstatusCheque(idCheque, sumaMontoCfdiXml.compareTo(cheque.getImporte()) == 0 ? 1 : 2);
    }

    @Override
    public void actualizarVinculacionCheque(AltaAbonos abono, Long idCheque) {
        DetallesCheques detalle = detallesChequesRepository.obtenerPorIdChequeIdAbono(idCheque, abono.getIdAbono());
        detalle.setMotoCFDI(abono.getImporte());
        detalle.setIdAbono(abono.getIdAbono());
        detallesChequesRepository.save(detalle);

        Cheques cheque = chequesRepository.findByIdCheque(idCheque).get();
        BigDecimal sumaMontoCfdiXml = chequesRepository.getSumaMontoCfdiXmlByIdCheque(idCheque);
        chequesRepository.actualizarEstatusCheque(idCheque, sumaMontoCfdiXml.compareTo(cheque.getImporte()) == 0 ? 1 : 2);
    }

    public DetallesChequeVinculado obtenerDetallesChequeVinculado(FiltroDetallesChequesDTO filtro){
        if(filtro == null){
            return new DetallesChequeVinculado();
        }
        DetallesChequeVinculado detalle = new DetallesChequeVinculado();
        return detalle;
    }

    @Override
    public Paginacion<XMLReembolsoDTO> obtenerXMLVinculadosCheque(FiltroDetallesChequesDTO filtro){
        int page = filtro.getPage();
        Pageable pageable = PageRequest.of(page, 30);

        Page<XMLReembolsoProjection> xmlVinculados = datosCFDIXMLRepository.getXMLVinculadosCheque(filtro.getEmisor(),
                    filtro.getUso(), filtro.getTipo(), filtro.getMetodo(),
                    filtro.getFormaPago(), filtro.getIdCheque(), pageable);
        
        return  Paginacion.paginacion(xmlVinculados.map(XMLReembolsoDTO::fromProjection));
    }

    @Override
    public TotalDetallesChequesProjection getTotalDetallesCheques(Long idCheque) {
        return detallesChequesRepository.getTotalDetallesCheques(idCheque);
    }

    @Override
    public RespuestaAPI<Void> desvincularChequesConXML(List<Long> idXMLs, Long idCheque, boolean todos) {
        detallesChequesRepository.desvincularChequesConXML(idXMLs, todos ? idCheque : null);
        BigDecimal sumaMontoCfdiXml = chequesRepository.getSumaMontoCfdiXmlByIdCheque(idCheque);
        chequesRepository.actualizarEstatusCheque(idCheque, sumaMontoCfdiXml.compareTo(BigDecimal.ZERO) == 0 ? 3 : 2);
        return new RespuestaAPI<>(null, null);
    }
}

