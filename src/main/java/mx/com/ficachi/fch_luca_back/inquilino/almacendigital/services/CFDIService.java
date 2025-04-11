package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

@Service
public interface CFDIService {

    void subirCFDIs(MultipartFile[] files, String month, String year);

    void subirZip(List<File> files, String month, String year);

    void validacionesDeCFDI(File suelto, File comprimido, String fileName, List<String> archInva,
                              List<String> archVali, Long id, String month, String year, String rfc) throws IOException;

    String subirCFDI(InputStream fileRead, InputStream fileSave,String name, Long id, String month, String year,
                     String rfc) throws IOException;

}