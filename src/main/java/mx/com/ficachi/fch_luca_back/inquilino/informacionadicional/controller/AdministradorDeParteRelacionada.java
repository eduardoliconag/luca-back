package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.controller;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.ParteRelacionadaService;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping( "/fch-luca/parte-relacionada" )
public class AdministradorDeParteRelacionada {

    @Autowired
    private final ParteRelacionadaService parteRelacionadaServ;

    public AdministradorDeParteRelacionada(ParteRelacionadaService parteRelacionadaServ) {
        this.parteRelacionadaServ = parteRelacionadaServ;
    }

    /**
     * Permite dar de alta una parte relacionada usando los datos dados.
     * @param datos Información necesaria que se validará para el alta.
     */
    @PostMapping("/alta-parte-relacionada")
    public ResponseEntity<?> altaParteRelacionada(@RequestBody String datos) {
        Map<String, Object> body = new HashMap<>();
        try {
            JSONObject json = new JSONObject(datos);
            String tip = json.getString("tipo").toLowerCase();
            String rfc = json.getString("rfc").trim().toUpperCase();

            if (tip.equals("f")) {
                String nombre = json.getString("nombre").trim();
                String nombres = json.isNull("nombres") || json.getString("nombres").isBlank() ? null :
                        json.getString("nombres").trim();
                String primerA = json.getString("primerA").trim();
                String segundoA = json.isNull("segundoA") || json.getString("segundoA").isBlank() ? null :
                        json.getString("segundoA").trim();
                body = parteRelacionadaServ.darDeAltaParteRelacionadaFisica(nombre, nombres, primerA, segundoA, rfc);
            } else {
                Long idRS = json.getLong("idRS");
                String razonS = json.getString("razonS").trim();
                body = parteRelacionadaServ.darDeAltaParteRelacionadaMoral(idRS, razonS, rfc);
            }
        } catch (JSONException e){
            body.put("Estado", 5);
            return ResponseEntity.badRequest().body(body);
        }
        if(body.get("Estado").equals(0)){
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Permite obtener una lista con las partes relacionadas pertenecientes a la empresa acutal.
     * @param nombre Cadena que se compara con los nombres para filtrar los resultados.
     * @param rfc Cadena que se compara con los rfc de las demás partes para filtrar los resultados.
     * @param elementos Número de elementos por pagina.
     */
    @GetMapping("/obtener-partes-relacionadas")
    public ResponseEntity<?> obtenerPartesRelacionadas(@RequestParam String nombre, @RequestParam String rfc,
                                           @RequestParam int pagina, @RequestParam int elementos) {
        return ResponseEntity.ok().body(parteRelacionadaServ.obtenerPartesRelacionadas(nombre, rfc, pagina, elementos));
    }
}