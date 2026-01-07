package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.registrodepago;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.registrodepago.RegistroPagoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.CacheTemporalRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class RegistroPagoServiceImpl implements RegistroPagoService {

    private final RegistroPagoRepository registroPagoRepository;
    private final CacheTemporalRedis cacheTemporalRedis;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    Logger logger = Logger.getLogger(RegistroPagoServiceImpl.class.getName());

    @Autowired
    public RegistroPagoServiceImpl(RegistroPagoRepository registroPagoRepository,
                                   CacheTemporalRedis cacheTemporalRedis,
                                   RedisTemplate redisTemplate,
                                   ObjectMapper objectMapper) {
        this.registroPagoRepository = registroPagoRepository;
        this.cacheTemporalRedis = cacheTemporalRedis;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }


    @Override
    public List<Map<String, Object>> obtenerListaXML(String filtros, HttpServletRequest request) throws JsonProcessingException {

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> filtrosMap = mapper.readValue(filtros, new TypeReference<>() {});
        int page = filtrosMap.get("page") != null ? (Integer) filtrosMap.get("page") : 0;
        String emisor = (String) filtrosMap.get("emisor");
        String uso = (String) filtrosMap.get("uso");
        String tipo = (String) filtrosMap.get("tipo");
        String metodo =  (String) filtrosMap.get("metodo");
        String forma =  (String) filtrosMap.get("forma");
        Pageable pageable = PageRequest.of(page, 50);


        List<Map<String, Object>> listaOriginal = registroPagoRepository.obtenerListaXML(emisor, uso, "I", metodo, forma);
        List<Map<String, Object>> listaXml = hacerModificable(listaOriginal);

        List<String> listaUuidsPadres = listaXml.stream()
                .map(p -> (String) p.get("UUID"))
                .toList();

        List<Map<String, Object>> listaHijos = registroPagoRepository.obtenerHijosXML(listaUuidsPadres);


        List<Map<String, Object>> listaFinal = unirPadresEHijos(listaXml, listaHijos);

        return listaFinal;
    }


    /**
     * Metodo helper que relaciona los cfids de tipo ingreso que se encuentran en la jerarquia
     * @param padres lista de los padres
     * @param hijos lista de los hijos
     * @return lista anidada
     */
    private List<Map<String, Object>> unirPadresEHijos(List<Map<String, Object>> padres, List<Map<String, Object>> hijos) {
        Map<String, List<Map<String, Object>>> mapaHijosPorPadre = hijos.stream()
                .map(HashMap::new)
                .collect(Collectors.groupingBy(hijo -> (String) hijo.get("uuidPadre")));
        return padres.stream()
                .map(padre -> {
                    String uuidDelPadreActual = (String) padre.get("UUID");
                    List<Map<String, Object>> susHijos = mapaHijosPorPadre.getOrDefault(uuidDelPadreActual, new ArrayList<>());
                    padre.put("cfdis_relacionados", susHijos);
                    padre.put("conteo_relacionados", susHijos.size());
                    return padre;
                })
                .toList();
    }


    /**
     * Metodo helper que hace una lista traida de consulta SQL
     * @param listaOriginal
     * @return
     */
    private List<Map<String, Object>> hacerModificable(List<Map<String, Object>> listaOriginal) {
        return  listaOriginal.stream()
                .map(filaOriginal -> {
                    return (Map<String, Object>) new HashMap<>(filaOriginal);
                })
                .toList();
    }

    @Override
    public Map<String, Object> cambiarStatusRedis(Long idXMLCambiarEstatus, Integer estatusNuevo, HttpServletRequest request) {
        try {
            Integer estatusAnterior = obtenerEstatusAnterior(idXMLCambiarEstatus);

            if (estatusAnterior != null) {
                cacheTemporalRedis.moverEstatus(idXMLCambiarEstatus, estatusAnterior, estatusNuevo, request);
            } else {
                cacheTemporalRedis.moverEstatus(idXMLCambiarEstatus, null, estatusNuevo, request);
            }

            logger.log(Level.INFO, "Estados de xml temporales: {0}", cacheTemporalRedis.obtenerTodosLosEstatus());
            return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, MENSAJE_EXITO);

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error en cambio de estatus masivo.", e);
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,  e.getMessage());
        }
    }

    /**
     * Obtiene el estatus que tenia una factura en Redis
     * @param idFactura
     * @return
     */
    private Integer obtenerEstatusAnterior(Long idFactura) {
        int[] estatusConocidos = {0, 1, 2, 3, 4};
        for (int estatus : estatusConocidos) {
            if (cacheTemporalRedis.contieneIdEnEstatus(idFactura, estatus)) {
                return estatus;
            }
        }
        return null;
    }
}