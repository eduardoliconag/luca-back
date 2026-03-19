package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controllers;

import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Abonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.AnexosGenerales;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.*;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter.FiltroChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter.FiltroDetallesChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.AbonosService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.DetallesChequesService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.ManejoChequesService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.PersonasService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.ReembolsoService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.MENSAJE_CONEXCEPCION;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("fch-luca/almacen-digital/reembolso")
public class ReembolsoController {

    private final ReembolsoService reembolsoService;
    private final ManejoChequesService manejoChequesService;
    private final PersonasService personasService;
    private final AbonosService abonosService;
    private final DetallesChequesService detallesChequesService;

    public ReembolsoController(ReembolsoService reembolsoService,
                               ManejoChequesService manejoChequesService,
                               PersonasService personasService,
                               AbonosService abonosService,
                               DetallesChequesService detallesChequesService) {
        this.reembolsoService = reembolsoService;
        this.manejoChequesService = manejoChequesService;
        this.personasService = personasService;
        this.abonosService = abonosService;
        this.detallesChequesService = detallesChequesService;
    }

    @PostMapping("/obtenerXMLVinculados")
    public ResponseEntity<?> obtenerXMLVinculados(@RequestBody XMLReembolsoDTO.filtro filtro){
        try{
            Paginacion<XMLReembolsoDTO> xmlReembolsoDTOPage = reembolsoService.obtenerXMLVinculadosReembolsos(filtro);
            return ResponseEntity.ok(xmlReembolsoDTOPage);
        }catch (Exception e){
            ResponseEntity.badRequest().body(e.getMessage());
            throw new UnsupportedOperationException(e.getMessage());
        }
    }

    @PostMapping("/obtener-cheques")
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

    @PostMapping("/cancelar-cheque")
    @Transactional
    public ResponseEntity<?> cancelarCheque(@RequestParam Long idCheque){
        RespuestaAPI<Void> estatus;
        try{
            estatus = manejoChequesService.cancelarCheque(idCheque);    
            if(estatus.getEstatus() == 0){
                return ResponseEntity.ok().body(estatus);
            }else{
                return ResponseEntity.badRequest().body(estatus);
            }
        }catch (Exception e){
            estatus = new RespuestaAPI<>(5, String.format(MENSAJE_CONEXCEPCION, e.getMessage()), null);
            return ResponseEntity.badRequest().body(estatus);
        }
    }

    @GetMapping("/obtener-abono")
    public ResponseEntity<?> obtenerAbono(@RequestParam Long idAbono){
        RespuestaAPI<Abonos> estatus;
        try{
            estatus = abonosService.obtenerAbono(idAbono);
            if(estatus.getEstatus() == 0){
                return ResponseEntity.ok().body(estatus);
            }else{
                return ResponseEntity.badRequest().body(estatus);
            }   
        }catch (Exception e){
            estatus = new RespuestaAPI<>(5, String.format(MENSAJE_CONEXCEPCION, e.getMessage()), null);
            return ResponseEntity.badRequest().body(estatus);
        }
    }

    @PostMapping("/alta-abono")
    @Transactional
    public ResponseEntity<?> altaAbono(@RequestBody AltaAbonos nuevoAbono){
        RespuestaAPI<Void> estatus;
        try{
            estatus = abonosService.altaAbono(nuevoAbono);
            if(estatus.getEstatus() == 0){
                return ResponseEntity.ok().body(estatus);
            }else{
                return ResponseEntity.badRequest().body(estatus);
            }
        }catch (Exception e){
            estatus = new RespuestaAPI<>(5, String.format(MENSAJE_CONEXCEPCION, e.getMessage()), null);
            return ResponseEntity.badRequest().body(estatus);
        }

    }

    @PutMapping("/editar-abono")
    @Transactional
    public ResponseEntity<?> editarAbono(@RequestBody AltaAbonos abono){
        RespuestaAPI<Void> estatus;
        try {
            estatus = abonosService.editarAbono(abono);
            if(estatus.getEstatus() == 0){
                return ResponseEntity.ok().body(estatus);
            }else{
                return ResponseEntity.badRequest().body(estatus);
            }
        }catch (Exception e){
            estatus = new RespuestaAPI<>(5, String.format(MENSAJE_CONEXCEPCION, e.getMessage()), null);
            return ResponseEntity.badRequest().body(estatus);
        }
    }

    @DeleteMapping("/eliminar-abono")
    @Transactional
    public ResponseEntity<?> eliminarAbono(@RequestParam Long idAbono, @RequestParam Long idCheque){
        RespuestaAPI<Void> estatus;
        try{
            estatus = abonosService.eliminarAbono(idAbono, idCheque);
            return ResponseEntity.ok().body(estatus);
        }catch (Exception e){
            estatus = new RespuestaAPI<>(5, String.format(MENSAJE_CONEXCEPCION, e.getMessage()), null);
            return ResponseEntity.badRequest().body(estatus);
        }
    }

    @PostMapping("/eliminar-abonos")
    @Transactional
    public ResponseEntity<?> eliminarAbonos(@RequestBody Map<String, Object> params){
        RespuestaAPI<Void> estatus;
        try{
            List<Long> idAbonos = ((List<Integer>) params.get("idAbonos")).stream().map(Integer::longValue).collect(Collectors.toList());
            Long idCheque = ((Integer) params.get("idCheque")).longValue();
            estatus = abonosService.eliminarAbonos(idAbonos, idCheque);
            return ResponseEntity.ok().body(estatus);
        }catch (Exception e){
            estatus = new RespuestaAPI<>(5, String.format(MENSAJE_CONEXCEPCION, e.getMessage()), null);
            return ResponseEntity.badRequest().body(estatus);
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

    @PostMapping("/vincular-cheques-xml")
    @Transactional
    public ResponseEntity<?> vincularChequesConXML(@RequestBody VinculacionXMLChequeDTO vinculacionXMLChequeDTO) {
        RespuestaAPI<Void> estatus;
        try{
            estatus = detallesChequesService.vincularChequesConXML(vinculacionXMLChequeDTO.getIdXMLs(), vinculacionXMLChequeDTO.getIdCheque());
            if(estatus.getEstatus() == 0){
                return ResponseEntity.ok().body(estatus);
            }else{
                return ResponseEntity.badRequest().body(estatus);
            }
        }catch (Exception e){
            estatus = new RespuestaAPI<>(5, String.format(MENSAJE_CONEXCEPCION, e.getMessage()), null);
            return ResponseEntity.badRequest().body(estatus);
        }
    }

    @PostMapping("/desvincular-cheques-xml")
    @Transactional
    public ResponseEntity<?> desvincularChequesConXML(@RequestBody VinculacionXMLChequeDTO vinculacionXMLChequeDTO) {
        RespuestaAPI<Void> estatus;
        try{
            estatus = detallesChequesService.desvincularChequesConXML(vinculacionXMLChequeDTO.getIdXMLs(), vinculacionXMLChequeDTO.getIdCheque(), vinculacionXMLChequeDTO.isTodos());
            return ResponseEntity.ok().body(estatus);
        } catch (Exception e){
            estatus = new RespuestaAPI<>(5, String.format(MENSAJE_CONEXCEPCION, e.getMessage()), null);
            return ResponseEntity.badRequest().body(estatus);
        }
    }

    @PostMapping("/obtener-emisores")
    public ResponseEntity<?> obtenerEmisores(@RequestBody Map<String, Object> params){
        try{
            Integer page = (Integer) params.get("page");
            String nombre = (String) params.get("nombre");
            String rfc = (String) params.get("rfc");
            return ResponseEntity.ok(personasService.obtenerEmisores(nombre, rfc, page));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/xml-vinculados-cheque")
    public ResponseEntity<?> obtenerXMLVinculados(@RequestBody FiltroDetallesChequesDTO filtro){
        try{
            return ResponseEntity.ok(detallesChequesService.obtenerXMLVinculadosCheque(filtro));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/total-detalles-cheque")
    public ResponseEntity<?> obtenerTotalDetallesCheque(@RequestParam Long idCheque) {
        try{
            return ResponseEntity.ok(detallesChequesService.getTotalDetallesCheques(idCheque));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/obtener-abonos-vinculados")
    public ResponseEntity<?> obtenerAbonosVinculados(@RequestBody Map<String, Object> filtro){
        try{
            String emisor = (String) filtro.get("emisor");
            Long idCheque = (Long) ((Integer) filtro.get("idCheque")).longValue();
            Integer page = (Integer) filtro.get("page");
            return ResponseEntity.ok(abonosService.getAbonosVinculados(emisor, idCheque, page));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/obtener-anexo-abono")
    public ResponseEntity<?> obtenerNombreEmisor(@RequestParam Long idAnexoGeneral){
        RespuestaAPI<AnexosGenerales> estatus;
        try{
            estatus = abonosService.obtenerAnexoAbono(idAnexoGeneral);
            if(estatus.getEstatus() == 0){
                AnexosGenerales anexo = estatus.getData();
                Path ruta = Paths.get(anexo.getRuta() + anexo.getNombre());
                Resource recurso = new UrlResource(ruta.toUri());

                String tipoMime = Files.probeContentType(ruta);
                if (tipoMime == null) {
                    tipoMime = MediaType.APPLICATION_OCTET_STREAM_VALUE; 
                }

                return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + recurso.getFilename() + "\"")
                    .contentType(MediaType.parseMediaType(tipoMime))
                    .body(recurso);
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
