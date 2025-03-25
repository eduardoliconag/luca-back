package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public interface ModificacionesBDService {

    Map<String,Object> existeAlgunRegistro();

    Map<String,Object> subirNuevoArchivoSQL(InputStream archivo, String ip) throws IOException;

    List<Map<String,Object>> obtenerListadoDeModificaciones(int elementos, Date filtroInicio, Date filtroFinal,
                                                            int pagina);

}