package mx.com.ficachi.inquilino.controllers.fchfiscalempresa;

import mx.com.ficachi.inquilino.models.fchfiscalempresa.ConfiguracionEmpresa;
import mx.com.ficachi.inquilino.services.configuracionEmpresa.ConfiguracionEmpresaService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Este controlador maneja solicitudes relacionadas con la configuración fiscal de las empresas.
 */
@RestController
@RequestMapping("/fch-fiscal")
public class ConfiguracionEmpresaController {

    @Autowired
    private ConfiguracionEmpresaService configuracionService;

    /**
     * Recupera una lista de configuraciones fiscales para todas las empresas.
     *
     * @return Una lista de objetos {@link ConfiguracionEmpresa}.
     */
    @GetMapping("/configuracion-empresa")
    public List<ConfiguracionEmpresa> obtenerConfigEmp(){
        return configuracionService.obtenerConfiguracionesEmpresa();
    }


}