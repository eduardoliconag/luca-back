package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.CFDIProcesado;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CFDIGuardadoService {

    void guardarCFDIsProcesados(List<CFDIProcesado> archivosProcesados, List<String> archivosValidos,
                                           String botId, Long idUsuario, int totalAux, List<String> archivosInvalidos, boolean esSubida);

}