package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.XMLReembolsoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DatosCFDIXMLRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class ReembolsoServiceImpl implements ReembolsoService {

    private final DatosCFDIXMLRepository datosCFDIXMLRepository;

    public ReembolsoServiceImpl(DatosCFDIXMLRepository datosCFDIXMLRepository){
        this.datosCFDIXMLRepository = datosCFDIXMLRepository;
    }

    @Override
    public Page<XMLReembolsoDTO> obtenerXMLVinculadosReembolsos(XMLReembolsoDTO.filtro filtro){
        return  datosCFDIXMLRepository.getXMLVinculadosReembolso(filtro.getEmisor(),
                filtro.getUso(), filtro.getTipo(), filtro.getMetodo(),
                filtro.getFormaPago(), PageRequest.of(filtro.getPage(), 30))
                .map(XMLReembolsoDTO::fromProjection);
    }



}
