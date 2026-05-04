package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.CentroCostoDTO;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CADENA_UUID;

@Component
public class CacheTemporalRedis implements Serializable {

    private static final List<Integer> TODOS_LOS_ESTATUS = List.of(0, 1, 2, 3, 4);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final SetOperations<String, String> setOps;
    private final RedisTemplate<String, String> redisTemplate;

    public CacheTemporalRedis(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.setOps = redisTemplate.opsForSet();
    }

    private String getKeyForStatus(Integer estatus) {
        String correo = TenantContext.getCurrentUser();
        return "user_cache:" + correo + ":estatusTemporal:" + estatus;
    }

    private String getKeyForCentroCostos() {
        String correo = TenantContext.getCurrentUser();
        String empresa = TenantContext.getCurrentTenant();
        return "user_cache:" + correo + ":listaCentroCostos:" + empresa;
    }

    public void moverEstatus(Long id, Integer estatusAnterior, Integer estatusNuevo, HttpServletRequest request) {

        String idStr = id.toString();
        String keyNuevo = getKeyForStatus(estatusNuevo);


        String email = TenantContext.getCurrentUser();
        String uuid = SessionService.getCookieValue(request, CADENA_UUID);
        String tknFusion = "user_session:" + email + uuid + ":fusion";

        Long ttlTknFusion = redisTemplate.getExpire(tknFusion, TimeUnit.SECONDS);

        if (ttlTknFusion < 1199 && ttlTknFusion > 0) {
            redisTemplate.expire(tknFusion, 3600, TimeUnit.SECONDS);
            ttlTknFusion = 3600L;
        }
        if (ttlTknFusion == -2 || ttlTknFusion == -1) {
            ttlTknFusion = 3600L;
        }
        if (estatusAnterior != null) {
            setOps.move(getKeyForStatus(estatusAnterior), idStr, keyNuevo);
        } else {
            setOps.add(keyNuevo, idStr);
        }
        redisTemplate.expire(keyNuevo, ttlTknFusion, TimeUnit.SECONDS);



    }

    public List<Long> obtenerIdsPorEstatus(Integer estatus) {

        String key = getKeyForStatus(estatus);
        Set<String> idsComoString = setOps.members(key);

        if (idsComoString == null) {
            return Collections.emptyList();
        }

        return idsComoString.stream()
                .map(Long::parseLong)
                .toList();
    }

    public boolean contieneIdEnEstatus(Long id, Integer estatus) {
        String key = getKeyForStatus(estatus);
        Boolean existe = setOps.isMember(key, id.toString());
        return Boolean.TRUE.equals(existe);
    }

    /**
     * Devuelve todos los IDs con su estatus, ejemplo:
     * { "123" -> "1", "887" -> "0" }
     */
    public Map<String, String> obtenerTodosLosEstatus() {

        Map<String, String> mapa = new HashMap<>();

        for (Integer estatus : TODOS_LOS_ESTATUS) {

            String key = getKeyForStatus(estatus);
            Set<String> ids = setOps.members(key);

            if (ids != null) {
                for (String id : ids) {
                    mapa.put(id, estatus.toString());
                }
            }
        }

        return mapa;
    }

    public List<CentroCostoDTO> obtenerListaCentrosCostosRedis() throws JsonProcessingException {
        String keyRedis = getKeyForCentroCostos();
        Boolean existeEnRedis = redisTemplate.hasKey(keyRedis);

        if (!existeEnRedis) {
            return List.of();
        }
        String jsonGuardado = (String) redisTemplate.opsForValue().get(keyRedis);

        return objectMapper.readValue(
                jsonGuardado,
                new TypeReference<List<CentroCostoDTO>>(){}
        );
    }


    public Map<Long, Long> obtenerMapCentrosCostosRedis() throws JsonProcessingException {
        String keyRedis = getKeyForCentroCostos();
        if (!redisTemplate.hasKey(keyRedis)) {
            return new HashMap<>();
        }

        String jsonGuardado = redisTemplate.opsForValue().get(keyRedis);
        if (jsonGuardado == null || jsonGuardado.isEmpty()) {
            return new HashMap<>();
        }
        List<CentroCostoDTO> listaRedis = objectMapper.readValue(
                jsonGuardado,
                new TypeReference<>(){}
        );
        Map<Long, Long> mapaResultado = new HashMap<>();
        for (CentroCostoDTO dto : listaRedis) {
            if (dto.getIdDetalle() != null) {
                mapaResultado.put(dto.getIdDetalle(), dto.getIdCentroCosto());
            }
        }
        return mapaResultado;
    }




    public void borrarListaCentrosCostosRedis() {
        String keyRedis = getKeyForCentroCostos();
        redisTemplate.delete(keyRedis);
    }

    public boolean existenCambiosCentroCostos(){
        String keyRedis = getKeyForCentroCostos();
        if (!redisTemplate.hasKey(keyRedis)) {
            return false;
        } else
            return true;
    }
}
