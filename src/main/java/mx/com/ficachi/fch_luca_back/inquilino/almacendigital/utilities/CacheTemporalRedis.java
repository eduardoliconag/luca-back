package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities;

import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.*;

@Component
public class CacheTemporalRedis implements Serializable {

    private static final List<Integer> TODOS_LOS_ESTATUS = List.of(0, 1, 2, 3, 4);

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

    public void moverEstatus(Long id, Integer estatusAnterior, Integer estatusNuevo) {

        String idStr = id.toString();
        String keyNuevo = getKeyForStatus(estatusNuevo);

        if (estatusAnterior != null) {
            String keyAnterior = getKeyForStatus(estatusAnterior);
            setOps.move(keyAnterior, idStr, keyNuevo);
        } else {
            setOps.add(keyNuevo, idStr);
        }
    }

    public void removerEstatus(Long id, Integer estatus) {
        String key = getKeyForStatus(estatus);
        setOps.remove(key, id.toString());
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

    public boolean estaVacio() {
        String correo = TenantContext.getCurrentUser();
        Set<String> keys = redisTemplate.keys("user_session:" + correo + ":estatusTemporal:*");
        return keys == null || keys.isEmpty();
    }

    public void limpiarCache() {
        String correo = TenantContext.getCurrentUser();
        Set<String> keys = redisTemplate.keys("user_session:" + correo + ":estatusTemporal:*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    public boolean contieneId( Long id) {

        String idStr = id.toString();

        for (Integer estatus : TODOS_LOS_ESTATUS) {
            String key = getKeyForStatus(estatus);

            Boolean existe = setOps.isMember(key, idStr);
            if (Boolean.TRUE.equals(existe)) {
                return true;
            }
        }

        return false;
    }

}
