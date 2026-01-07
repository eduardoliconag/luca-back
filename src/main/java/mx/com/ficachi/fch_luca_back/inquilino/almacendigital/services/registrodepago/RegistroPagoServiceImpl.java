package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.registrodepago;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.registrodepago.RegistroPagoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.CacheTemporalRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.logging.Logger;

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
    public Page<Map<String, Object>> obtenerListaXML(String filtros, HttpServletRequest request) throws JsonProcessingException {
        // Desglosar filtros



        return null;
    }
}
