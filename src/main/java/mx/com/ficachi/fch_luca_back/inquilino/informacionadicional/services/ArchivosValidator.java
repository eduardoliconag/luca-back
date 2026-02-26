package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import org.apache.tika.Tika;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;

import static mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.FormatosPermitidos.*;
import static mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.FormatosPermitidos.mimePermitidosEnReembolso;

@Component
public class ArchivosValidator {

    private static final Tika tika = new Tika();

    public String validarFormato(MultipartFile file, Integer carpeta) throws IOException {
        if(file == null || file.isEmpty()) return "1";

        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isBlank()){
            return "1";
        }

        int puntoIndx = fileName.lastIndexOf(".");
        if(puntoIndx < 0) return "2";
        String extension = fileName.substring(puntoIndx).toLowerCase(Locale.ROOT);
        String detectedMime = tika.detect(file.getInputStream());

        switch (carpeta) {
            case 1 : {
                if (!formatosInformacionAdicional.contains(extension) ||
                        !mimePermitidosEnInformacionAdicional.contains(detectedMime)) {
                    return "2";
                }
            }break;
            case 2 : {
                if (!formatosImagen.contains(extension) ||
                        !mimePermitidosEnReembolso.contains(detectedMime)) {
                    return "2";
                }
            } break;
            default: return "5";
        }

        long maxBytes = 50L * 1024 * 1024;
        if (file.getSize() > maxBytes) {
            return "2";
        }
        return "0";
    }
}
