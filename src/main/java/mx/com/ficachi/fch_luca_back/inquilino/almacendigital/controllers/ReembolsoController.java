package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controllers;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.XMLReembolsoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.ReembolsoService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("fch-luca/almacen-digital/reembolso")
public class ReembolsoController {

    private final ReembolsoService reembolsoService;

    public ReembolsoController(ReembolsoService reembolsoService){
        this.reembolsoService = reembolsoService;
    }

    @PostMapping("/obtenerXMLVinculados")
    public ResponseEntity<?> obtenerXMLVinculados(@RequestBody XMLReembolsoDTO.filtro filtro){
        try{
            Page<XMLReembolsoDTO> xmlReembolsoDTOPage =
                    reembolsoService.obtenerXMLVinculadosReembolsos(filtro);
            return ResponseEntity.ok(xmlReembolsoDTOPage.getContent());
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
