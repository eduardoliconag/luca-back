package mx.com.ficachi.fch_luca_back.master.altadeempresas.controller;

import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping ("/fch-luca/gestion-empresas")
public class GestionEmpresa {
    @Autowired
    EmpresaService empresaService;


    @GetMapping ("/obtener-empresas")
    public ResponseEntity<?> obtenerEmpresasRegistradas(
            String nombre, String nombreComercial, String rfc, String nombreGrupo, int numeroPagina){
        try {
            return ResponseEntity.ok().body(
                    empresaService.obtenerEmpresasRegistradas(
                            nombre, nombreComercial, rfc, nombreGrupo, numeroPagina).getContent());
        }catch (Exception e){
            return ResponseEntity.badRequest().body("Error inesperado");
        }
    }

}
