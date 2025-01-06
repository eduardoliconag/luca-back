package mx.com.ficachi.fch_luca_back.master.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.master.informacionadicional.repositories.ArchivoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ArchivoServiceImpl implements ArchivoService{

    @Autowired
    ArchivoRepository archivoRepo;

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
}