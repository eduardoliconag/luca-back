package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.AnexosGenerales;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.AnexosGeneralesRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.ArchivoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.Archivo;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.apache.tika.Tika;
import org.json.JSONObject;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.FormatosPermitidos.*;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class ArchivoServiceImpl implements ArchivoService{

    private final ArchivoRepository archivoRepo;
    private final AnexosGeneralesRepository anexosGeneralesRepository;
    public ArchivoServiceImpl(ArchivoRepository archivoRepo,
                              AnexosGeneralesRepository anexosGeneralesRepository) {
        this.archivoRepo = archivoRepo;
        this.anexosGeneralesRepository = anexosGeneralesRepository;
    }


    /**
     * Obtenemos todos los archivos paginados en el número de elementos dados.
     * @param elementos Cantidad de elementos por pagina.
     * @param pagina Ubicación de la pagina actual de la lista.
     * @return Lista de archivos.
     */
    @Override
    public List<Map<String, Object>> obtenerArchivosByElementos(int elementos, int pagina) {
        Pageable pageable = PageRequest.of(pagina, elementos);

        return archivoRepo.obtenerArchivos(pageable).getContent();
    }

    /**
     * Códigos para tipos de archivos y a qué carpeta corresponden:
     * 1 = Módulo Archivos (Información Adicional)
     * 2 = Archivos Anexos (Almacén Digital / Reembolso)
     * @param rfc
     * @param name
     * @return
     */
    public String obtenerRuta(String rfc, String name, Integer carpeta){
        String rutaCompleta;

        rutaCompleta = switch (carpeta){
            case 1 -> FilesPath.pathGenerator(rfc, "M04", "M04-AD", "M04-AD01", "ARC", name);
            case 2 ->  FilesPath.pathGenerator(rfc, "M01", "M01-AL", "M01-AL01", "REM", name);
            default -> throw new IllegalStateException("Unexpected value: " + carpeta);
        };
        return rutaCompleta;
    }
    /**
     * Asignamos la ruta donde se ubicara el archivo con base al tenant actual.
     *  haya duplicidad.
     * @param inputStream Archivo a subir.
     * @param name Nombre del archivo.
     */
    @Override
    public JSONObject subirArchivo(InputStream inputStream, String name, Integer carpeta) throws IOException {
        JSONObject body = new JSONObject();
        if (inputStream == null) {
            body.put(KEY_ESTATUS, CODIGO_VACIO);
            return body;
        }

        String rutaCompleta = obtenerRuta(TenantContext.getCurrentRfc().toLowerCase(), name, carpeta);
        body = FilesPath.saveFile(inputStream, rutaCompleta, true);
        if(body.getInt(KEY_ESTATUS) != CODIGO_EXITO) {
            return body;
        }

        switch (carpeta){
            case 1 -> guardadoEnArchivos(body);
            case 2 -> guardadoEnAnexos(body);
            default ->  throw new IllegalStateException("Unexpected value: " + carpeta);
        }

        return body.put(KEY_ESTATUS, CODIGO_EXITO);
    }

    private void guardadoEnArchivos(JSONObject body){
        Archivo nuevoArchivo = new Archivo();
        nuevoArchivo.setNombre(body.getString(KEY_NOMBREARCHIVO));
        nuevoArchivo.setRuta(body.getString(ARCHIVO_RUTA));
        archivoRepo.save(nuevoArchivo);
    }

    private void guardadoEnAnexos(JSONObject body){
        AnexosGenerales nuevoAnexo = new AnexosGenerales();
        nuevoAnexo.setNombre(body.getString(KEY_NOMBREARCHIVO));
        nuevoAnexo.setRuta(body.getString(ARCHIVO_RUTA));
        anexosGeneralesRepository.save(nuevoAnexo);
        body.put("idAnexoGeneral", nuevoAnexo.getIdAnexoGeneral());
    }

    /**
     * Nos permite eliminar el archivo en la BD por medio de su nombre.
     * @param name Nombre del archivo.
     */
    @Override
    public void eliminarArchivo(String name) {
        archivoRepo.eliminarArchivoByNombre(name);
    }

    @Override
    public RespuestaAPI<Void> obtenerRespuesta (String estatus){
        int estatusNum = Integer.parseInt(estatus);
        return switch(estatusNum){
            case 1 -> new RespuestaAPI<>(estatusNum, MENSAJE_VACIO, null);
            case 2 -> new RespuestaAPI<>(estatusNum, MENSAJE_SNFORMATO, null);
            case 5 -> new RespuestaAPI<>(estatusNum, MENSAJE_ERRORINESPERADO, null);
            default ->  new RespuestaAPI<>(5, MENSAJE_SNCOINCIDENCIAS, null);

        };
    }
}