package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DetallesCheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.AbonosManualesDTO;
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
import java.util.Objects;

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
            BigDecimal sumaMontoCfdiXml = chequesRepository.getSumaMontoCfdiXmlByIdCheque(idCheque);
            BigDecimal sumaTotalXML = idXMLs.stream()
                .map(idDatoXML -> datosCFDIXMLRepository.obtenerTotalDatos(idDatoXML))
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, (a, b) -> a.add(b));

            BigDecimal sumaTotal = (sumaMontoCfdiXml != null ? sumaMontoCfdiXml : BigDecimal.ZERO).add(sumaTotalXML != null ? sumaTotalXML : BigDecimal.ZERO);
            if(sumaTotal.compareTo(chequesRepository.findByIdCheque(idCheque).get().getImporte()) >= 0){
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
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
            chequesRepository.actualizarEstatusCheque(idCheque, 1);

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
}

