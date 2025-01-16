package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.controller;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.SucursalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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



}