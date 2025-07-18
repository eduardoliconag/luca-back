package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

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


    public boolean esValido(){
        return mensajeError == null;
    }

}