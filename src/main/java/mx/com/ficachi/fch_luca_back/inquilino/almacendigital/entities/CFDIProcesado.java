package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CFDIProcesado {

    private String uuid;
    private String mensajeError;
    private String rutaArchivo;
    private CFDI cfdi;

    public CFDIProcesado(String uuid, String rutaArchivo, String mensajeError, CFDI cfdi) {
        this.uuid = uuid;
        this.rutaArchivo = rutaArchivo;
        this.mensajeError = mensajeError;
        this.cfdi = cfdi;
    }

    public boolean esValido(){
        return mensajeError == null;
    }

}