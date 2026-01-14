package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import lombok.Getter;
import lombok.Setter;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.general.CFDI;

import java.util.List;

@Setter
@Getter
public class CFDIProcesado {

    private String uuid;
    private List<String> mensajeError;
    private String rutaArchivo;
    private CFDI cfdi;
    private boolean existe;
    private String nombreOriginal;
    private boolean esValido;
    private int advertencias;

}