package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.ArchivoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.Archivo;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import org.json.JSONObject;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class ArchivoServiceImpl implements ArchivoService{

    private final ArchivoRepository archivoRepo;

    public ArchivoServiceImpl(ArchivoRepository archivoRepo) {
        this.archivoRepo = archivoRepo;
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
     * Asignamos la ruta donde se ubicara el archivo con base al tenant actual.
     *  haya duplicidad.
     * @param inputStream Archivo a subir.
     * @param name Nombre del archivo.
     */
    @Override
    public JSONObject subirArchivo(InputStream inputStream, String name) throws IOException {
        JSONObject body = new JSONObject();
        if (inputStream == null || name == null || name.isEmpty()) {
            body.put(KEY_ESTATUS, CODIGO_VACIO);
            return body;
        }

        String rutaCompleta = FilesPath.pathGenerator(
                TenantContext.getCurrentRfc(),
                "M04", "M04-AD", "M05-AD01", "ARC", name);


        body = FilesPath.saveFile(inputStream, rutaCompleta, true);
        if(body.getInt(KEY_ESTATUS) == CODIGO_EXITO){
            Archivo nuevoArchivo = new Archivo();

            nuevoArchivo.setNombre(body.getString(KEY_NOMBREARCHIVO));
            nuevoArchivo.setRuta(body.getString(ARCHIVO_RUTA));
            archivoRepo.save(nuevoArchivo);
        }
        return body;
    }

    /**
     * Nos permite eliminar el archivo en la BD por medio de su nombre.
     * @param name Nombre del archivo.
     */
    @Override
    public void eliminarArchivo(String name) {
        archivoRepo.eliminarArchivoByNombre(name);
    }

}