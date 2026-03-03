package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.CFDIProcesado;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.SolicitudCrearBotDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
public interface CFDIService {

    void subirMultiplesCFDIs(MultipartFile[] files, List<File> filesZip, SolicitudCrearBotDTO solicitud, String idBotDescarga);

    CFDIProcesado validacionesDeCFDI(File suelto, File comprimido, String fileName, SolicitudCrearBotDTO solicitud)
            throws IOException;

    CFDIProcesado subirCFDI(InputStream fileRead, InputStream fileSave,String name, SolicitudCrearBotDTO solicitud, boolean esConsulta)
            throws IOException;


}