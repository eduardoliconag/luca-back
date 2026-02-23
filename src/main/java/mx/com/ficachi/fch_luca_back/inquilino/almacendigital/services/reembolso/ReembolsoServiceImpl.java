package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.ReembolsoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.XMLReembolsoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReembolsoServiceImpl implements ReembolsoService {

    private final DatosCFDIXMLRepository datosCFDIXMLRepository;
    private final ManejoChequesService manejoChequesService;

    public ReembolsoServiceImpl(DatosCFDIXMLRepository datosCFDIXMLRepository,
                                ManejoChequesService manejoChequesService){
        this.datosCFDIXMLRepository = datosCFDIXMLRepository;
        this.manejoChequesService = manejoChequesService;
    }

    @Override
    public Page<XMLReembolsoDTO> obtenerXMLVinculadosReembolsos(XMLReembolsoDTO.filtro filtro){
        return  datosCFDIXMLRepository.getXMLVinculadosReembolso(filtro.getEmisor(),
                filtro.getUso(), filtro.getTipo(), filtro.getMetodo(),
                filtro.getFormaPago(), PageRequest.of(filtro.getPage(), 30))
                .map(XMLReembolsoDTO::fromProjection);
    }

    public void guardarDatosTemporalmente(ReembolsoDTO dto){
        List<Cheques> listaCheques = dto.getAltaCheques();
        if(!listaCheques.isEmpty()){
            RespuestaAPI<Void> estatus = manejoChequesService.altaCheques(listaCheques);
            if(estatus.getEstatus() != 0){
                throw new IllegalArgumentException(estatus.getMensaje());
            }
        }
    }


}
