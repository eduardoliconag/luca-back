package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.ZonaHorariaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Service
public class ZonaHorariaServiceImpl implements ZonaHorariaService{

    private final ZonaHorariaRepository zonaHorariaRepo;

    Logger logger = Logger.getLogger(ZonaHorariaServiceImpl.class.getName());

    public ZonaHorariaServiceImpl(ZonaHorariaRepository zonaHorariaRepo) {
        this.zonaHorariaRepo = zonaHorariaRepo;
    }

    /**
     * Verifica si la cadena recibida coincide con alguna zona horaria.
     * @param zonaHoraria Cadena que contiene la zona a validar.
     */
    @Override
    public boolean existeZona(String zonaHoraria) {
        return zonaHorariaRepo.existeZonaHorariaPorNombre(zonaHoraria) > 0;
    }

    /**
     * Se encarga de obtener las zonas horarias de la BD de manera paginada y aplicando un filtro.
     * @param nombre Cadena que filtra los nombres de las zonas.
     * @param elementos Cantidad de elementos que tendrá cada pagina.
     * @param pagina Ubicación del solicitante sobre la paginación.
     */
    @Override
    public List<Map<String, Object>> obtenerZonas(String nombre, int elementos, int pagina) {
        Pageable pageable = PageRequest.of(pagina, elementos);

        return zonaHorariaRepo.obtenerZonasPorNombre(nombre, pageable).getContent();
    }
}