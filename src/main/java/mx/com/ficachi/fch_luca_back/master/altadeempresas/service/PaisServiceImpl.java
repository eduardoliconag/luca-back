package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.PaisRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class PaisServiceImpl implements PaisService{

    private final PaisRepository paisRepo;

    public PaisServiceImpl(PaisRepository paisRepo) {
        this.paisRepo = paisRepo;
    }

    /**
     * Extraemos todos los paises que contengan la cadena de la variable nombre
     *  en su columna 'nombre_pais'.
     * @param nombre Cadena para filtrar lista.
     * @return Lista de paises.
     */
    @Override
    public List<Map<String, Object>> obtenerListPais(String nombre, int pagina) {
        Pageable pageable = PageRequest.of(pagina,15);
        return paisRepo.obtenerListaPais(nombre, pageable).getContent();
    }
}