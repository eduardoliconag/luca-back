package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controllers;

import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Abonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.ConsultaChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.PersonaDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.ReembolsoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.XMLReembolsoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter.FiltroChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.AbonosService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.ManejoChequesService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.PersonasService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.ReembolsoService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("fch-luca/almacen-digital/reembolso")
public class ReembolsoController {

    private final ReembolsoService reembolsoService;
    private final ManejoChequesService manejoChequesService;
    private final PersonasService personasService;
    private final AbonosService abonosService;

    public ReembolsoController(ReembolsoService reembolsoService,
                               ManejoChequesService manejoChequesService,
                               PersonasService personasService,
                               AbonosService abonosService) {
        this.reembolsoService = reembolsoService;
        this.manejoChequesService = manejoChequesService;
        this.personasService = personasService;
        this.abonosService = abonosService;
    }

    @PutMapping("/obtenerXMLVinculados")
    public ResponseEntity<?> obtenerXMLVinculados(@RequestBody XMLReembolsoDTO.filtro filtro){
        try{
            Paginacion<XMLReembolsoDTO> xmlReembolsoDTOPage =
                    reembolsoService.obtenerXMLVinculadosReembolsos(filtro);
            return ResponseEntity.ok(xmlReembolsoDTOPage.getContent());
        }catch (Exception e){
            ResponseEntity.badRequest().body(e.getMessage());
            throw new UnsupportedOperationException(e.getMessage());
        }
    }

    @PutMapping("/obtener-cheques")
    public ResponseEntity<?> obtenerCheques(@RequestBody FiltroChequesDTO filtros){
        try{
            Paginacion<ConsultaChequesDTO> consultaCheques = manejoChequesService.obtenerCheques(filtros);
            return  ResponseEntity.ok(consultaCheques);
        } catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/alta-cheques")
    @Transactional
    public ResponseEntity<?> altaCheque(@RequestBody Cheques cheque){
        try{
            RespuestaAPI<Void> estatus = manejoChequesService.altaCheques(cheque);
            if(estatus.getEstatus() == 0){
                return ResponseEntity.ok().body(estatus);
            }else{
                return ResponseEntity.badRequest().body(estatus);
            }
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    @PostMapping("/alta-abono")
    @Transactional
    public ResponseEntity<?> altaAbono(@RequestBody Abonos nuevoAbono){
        try{
            RespuestaAPI<Long> estatus = abonosService.altaAbono(nuevoAbono);
            if(estatus.getEstatus() == 0){
                return ResponseEntity.ok().body(estatus);
            }else{
                return ResponseEntity.badRequest().body(estatus);
            }
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    @PostMapping("/alta-personas")
    @Transactional
    public ResponseEntity<?> altaPersonas(@RequestBody PersonaDTO nuevaPersona){
        try{
            RespuestaAPI<PersonaDTO.PersonaReturn> estatus = personasService.altaPersona(nuevaPersona);
            if(estatus.getEstatus() == 0){
                return ResponseEntity.ok().body(estatus);
            }else{
                return ResponseEntity.badRequest().body(estatus);
            }
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @PostMapping("/guardado-temporal")
    @Transactional
    public ResponseEntity<?> guardadoTemporalReembolso(@RequestBody ReembolsoDTO jsonSuperMamalon){
        try{
            RespuestaAPI<Void> estatus = reembolsoService.guardarDatosTemporalmente(jsonSuperMamalon);
            if(estatus.getEstatus() == 0){
                return ResponseEntity.ok().body(estatus);
            }else{
                return ResponseEntity.badRequest().body(estatus);
            }
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }
}
