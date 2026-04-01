package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Abonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.AnexosGenerales;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.AltaAbonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.AbonosProjection;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.AbonosRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.AnexosGeneralesRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.ChequesRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.DetallesChequesRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.validators.AbonosValidator;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.MENSAJE_EXITO;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AbonosServiceImpl implements AbonosService {

    private final AbonosRepository abonosRepository;
    private final AbonosValidator abonosValidator;
    private final DetallesChequesRepository detallesChequesRepository;
    private final DetallesChequesService detallesChequesService;
    private final ChequesRepository chequesRepository;
    private final AnexosGeneralesRepository anexosGeneralesRepository;

    public AbonosServiceImpl(AbonosRepository abonosRepository, AbonosValidator abonosValidator,
            DetallesChequesRepository detallesChequesRepository,
            DetallesChequesService detallesChequesService,
            ChequesRepository chequesRepository,
            AnexosGeneralesRepository anexosGeneralesRepository) {
        this.abonosRepository = abonosRepository;
        this.abonosValidator = abonosValidator;
        this.detallesChequesRepository = detallesChequesRepository;
        this.detallesChequesService = detallesChequesService;
        this.chequesRepository = chequesRepository;
        this.anexosGeneralesRepository = anexosGeneralesRepository;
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
    public RespuestaAPI<Void> editarAbono(AltaAbonos abono) {
        RespuestaAPI<Void> respuesta = abonosValidator.validarAltaAbono(abono);
        if (respuesta.getEstatus() != 0) {
            return respuesta;
        }
        Abonos abonoEditado = new Abonos();
        abonoEditado.setIdAbono(abono.getIdAbono());
        abonoEditado.setFechaAbono(abono.getFechaAbono());
        abonoEditado.setImporte(abono.getImporte());
        abonoEditado.setIdPersona(abono.getIdPersona());
        abonoEditado.setConcepto(abono.getConcepto());
        abonoEditado.setIdAnexoGeneral(abono.getIdAnexoGeneral());
        abonosRepository.save(abonoEditado);

        detallesChequesService.actualizarVinculacionCheque(abono, abono.getIdCheque());
        return new RespuestaAPI<>(MENSAJE_EXITO, null);
    }

    @Override
    public RespuestaAPI<Void> eliminarAbono(Long idAbono, Long idCheque) {
        detallesChequesRepository.desvincularAbono(idAbono);
        abonosRepository.eliminarAbono(idAbono);
        
        BigDecimal sumaMontoCfdiXml = chequesRepository.getSumaMontoCfdiXmlByIdCheque(idCheque);
        chequesRepository.actualizarEstatusCheque(idCheque, sumaMontoCfdiXml.compareTo(BigDecimal.ZERO) == 0 ? 3 : 2);

        return new RespuestaAPI<>(MENSAJE_EXITO, null);
    }

    @Override
    public RespuestaAPI<Void> eliminarAbonos(Long idCheque) {
        List<Long> idAbonos = detallesChequesRepository.getAbonosVinculados(idCheque);
        detallesChequesRepository.desvincularAbonos(idCheque);
        abonosRepository.deleteAllById(idAbonos);

        BigDecimal sumaMontoCfdiXml = chequesRepository.getSumaMontoCfdiXmlByIdCheque(idCheque);
        chequesRepository.actualizarEstatusCheque(idCheque, sumaMontoCfdiXml.compareTo(BigDecimal.ZERO) == 0 ? 3 : 2);

        return new RespuestaAPI<>(MENSAJE_EXITO, null);
    }

    public Paginacion<AbonosProjection> getAbonosVinculados(String emisor, Long idCheque, int page) {
        Pageable pageable = PageRequest.of(page, 30);
        Page<AbonosProjection> abonos = abonosRepository.getAbonosVinculados(emisor, idCheque, pageable);
        return Paginacion.paginacion(abonos);
    }

    public RespuestaAPI<AnexosGenerales> obtenerAnexoAbono(Long idAnexoGeneral) {
        AnexosGenerales anexo = anexosGeneralesRepository.findById(idAnexoGeneral).orElse(null);
        if (anexo == null) {
            return new RespuestaAPI<>(1, "El anexo no existe", null);
        }
        return new RespuestaAPI<>(0, "OK", anexo);
    }
}
