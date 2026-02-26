package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.ReembolsoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.XMLReembolsoDTO;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
public interface ReembolsoService {

    Page<XMLReembolsoDTO> obtenerXMLVinculadosReembolsos(XMLReembolsoDTO.filtro filtro);


    RespuestaAPI<Void> guardarDatosTemporalmente(ReembolsoDTO dto);
}
