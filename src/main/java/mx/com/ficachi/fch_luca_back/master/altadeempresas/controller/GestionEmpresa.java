package mx.com.ficachi.fch_luca_back.master.altadeempresas.controller;

import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping ("/fch-luca/gestion-empresas")
public class GestionEmpresa {
    @Autowired
    EmpresaService empresaService;


    /**
     * Recibe las empresas registradas en la base de datos
     * @param nombre corresponde al nombre completo o la razon social dependiendo del tipo de persona
     * @param nombreComercial filtro capturable
     * @param rfc el rfc a hacer match
     * @param nombreGrupo filtro captuable, que es opcional en la base de datos
     * @param numeroPagina el valor que por defecto es 0
     * @return retorna una lista de usuarios con la cual haya hecho match con: nombre, nombreComercial, rfc,
     * nombreGrupo, numeroPagina
     */
    @GetMapping ("/obtener-empresas")
    public ResponseEntity<?> obtenerEmpresasRegistradas(
            @RequestParam String nombre, @RequestParam String nombreComercial, @RequestParam String rfc,
            @RequestParam String nombreGrupo, @RequestParam int numeroPagina){
        try {
            return ResponseEntity.ok().body(
                    empresaService.obtenerEmpresasRegistradas(
                            nombre, nombreComercial, rfc, nombreGrupo, numeroPagina).getContent());
        }catch (Exception e){
            return ResponseEntity.badRequest().body("Error inesperado");
        }
    }

}
