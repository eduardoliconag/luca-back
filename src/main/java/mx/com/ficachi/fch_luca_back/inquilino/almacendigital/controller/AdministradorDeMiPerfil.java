package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controller;

import mx.com.ficachi.fch_luca_back.master.login.services.EmailService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@RequestMapping( "/fch-luca/mi-perfil" )
public class AdministradorDeMiPerfil {

    @Autowired
    private final EmailService emailServ;

    Logger logger = Logger.getLogger(AdministradorDeMiPerfil.class.getName());

    public AdministradorDeMiPerfil(EmailService emailServ) {
        this.emailServ = emailServ;
    }

    /**
     * Se encarga de modificar la contraseña que esta almacenada en la BD siempre y cuando los valores dados sean validos.
     * @param datos Contiene cadenas que funjen como la contraseña actual, la nueva y la confirmación de la nueva.
     * @return <li>Estado - 0 Se realizo el cambio correctamente</li>
     * <li>Estado - 5 Hubo un problema con los valores ingresados.</li>
     * <li>Mensaje - Define el error que ocurrio durante el proceso.</li>
     */
    @PutMapping("/cambiar-contrasena")
    public ResponseEntity<?> cambiarContrasena(@RequestBody String datos){
        try{
            JSONObject json = new JSONObject(datos);

            String actual = json.getString("pswActual");
            String nueva = json.getString("pswNueva");
            String confirmacion = json.getString("pswConfirmacion");
            Map<String,Object> body = emailServ.cambiarContrasena(actual, nueva, confirmacion);

            if(body.get("Estado").equals(0)){
                return ResponseEntity.ok().body(body);
            }
            return ResponseEntity.badRequest().body(body);
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

}