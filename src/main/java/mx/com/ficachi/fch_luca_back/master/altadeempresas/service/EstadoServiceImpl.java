package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.EstadoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class EstadoServiceImpl implements EstadoService {

    private final EstadoRepository estadoRepo;

    public EstadoServiceImpl(EstadoRepository estadoRepo) {
        this.estadoRepo = estadoRepo;
    }

    /**
     * Extraemos todos los estados que contengan la cadena de la variable nombre
     *  en su columna 'nombre_estado'.
     * @param nombre - Cadena para filtrar lista.
     * @return Lista de estados.
     */
    @Override
    public List<Map<String, Object>> obtenerListEstado(String nombre, int pagina) {
        Pageable pageable = PageRequest.of(pagina,15);
        return estadoRepo.obtenerListaEstado(nombre, pageable).getContent();
    }
}
