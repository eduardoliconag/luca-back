package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.controller;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.BancoEmpresaService;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.BancoService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping( "/fch-luca/cuenta-bancaria" )
public class AdministradorDeCuentaBancaria {

    @Autowired
    private final BancoService bancoServ;
    @Autowired
    private final BancoEmpresaService bancoEmpresaServ;

    public AdministradorDeCuentaBancaria(BancoService bancoServ, BancoEmpresaService bancoEmpresaServ) {
        this.bancoServ = bancoServ;
        this.bancoEmpresaServ = bancoEmpresaServ;
    }

    /**
     * Permite obtener una lista con los bancos oficiales y los bancos pertenecientes a la empresa acutal.
     * @param filtro Cadena que se compara con los nombres de los bancos para filtrar los resultados.
     */
    @GetMapping("/obtener-bancos")
    public ResponseEntity<?> obtenerBancos(@RequestParam String filtro,
                                             @RequestParam int pagina) {
        return ResponseEntity.ok().body(bancoServ.obtenerFusionDeBancos(filtro, pagina));
    }

    /**
     * Permite crear un nuevo Banco de la empresa.
     * @param datos Cadena que contiene los datos necesarios para crear un Banco Empresa.
     */
    @PostMapping("/alta-banco-empresa")
    public ResponseEntity<?> altaBancoEmpresa(@RequestBody String datos) {
        JSONObject json = new JSONObject(datos);
        String nombre = json.getString("nombre");
        String razon = json.getString("razon");
        Map<String, Object> body = bancoEmpresaServ.darDeAltaBancoEmpresa(nombre.trim(), razon.trim());
        if(body.get("Estado").equals(0)){
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.badRequest().body(body);
    }
}