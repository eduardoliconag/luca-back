package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.controller;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.SucursalService;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@RequestMapping( "/fch-luca/sucursal" )
public class AdministradorDeSucursales {

    @Autowired
    private final SucursalService sucursalServ;

    Logger logger = Logger.getLogger(AdministradorDeSucursales.class.getName());

    public AdministradorDeSucursales(SucursalService sucursalServ) {
        this.sucursalServ = sucursalServ;
    }

    /**
     * Permite crear una nueva Sucursal de la empresa.
     * @param datos Cadena que contiene los datos necesarios para crear una Sucursal.
     */
    @PostMapping("/alta-sucursal")
    public ResponseEntity<?> altaSucursal(@RequestBody String datos) {
        try{
            JSONObject json = new JSONObject(datos);
            String nombre = json.isNull("nombre") ? "" : json.getString("nombre");
            String codigo = json.isNull("codigo") ? "" : json.getString("codigo");
            Map<String, Object> body = sucursalServ.darDeAltaSucursal(nombre.trim(), codigo.trim());
            if(body.get("Estado").equals(0)){
                return ResponseEntity.ok(body);
            }
            return ResponseEntity.badRequest().body(body);
        }catch (JSONException e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}