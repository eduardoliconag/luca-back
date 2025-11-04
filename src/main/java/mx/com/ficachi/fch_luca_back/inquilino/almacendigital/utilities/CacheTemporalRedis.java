package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities;

import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.stereotype.Component;
import java.io.Serializable;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Esta clase funciona para permitir guardar idsTemporales de xmls y sus estatus
 * de AlmacenDigital en redis
 *         * 0=Cancelado
 *         * 1=Vigente
 *         * 2=Descartado
 *         * 3=Verificado
 *         * 4=Descartado y Cancelado
 *
 */

@Component
public class CacheTemporalRedis implements Serializable{
    private static final String KEY = "TEMP_STATUS:XML";
    private static final List<Integer> TODOS_LOS_ESTATUS = List.of(0, 1, 2, 3, 4);
    private final SetOperations<String, String> setOps;
    private final RedisTemplate<String, String> redisTemplate;

    private String getKeyForStatus(Integer estatus) {
        return KEY + estatus;
    }

    public CacheTemporalRedis(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.setOps = redisTemplate.opsForSet();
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

    public void removerEstatus(Long id, Integer estatus){
        String key = getKeyForStatus(estatus);
        setOps.remove(key,id.toString());
    }

    public List<Long> obtenerIdsPorEstatus(Integer estatus) {
        String key = getKeyForStatus(estatus);
        Set<String> idsComoString = setOps.members(key);

        if (idsComoString == null) {
            return Collections.emptyList();
        }
        return idsComoString.stream()
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }

    public boolean contieneIdEnEstatus(Long id, Integer estatus) {
        String key = getKeyForStatus(estatus);
        Boolean existe = setOps.isMember(key, id.toString());
        return Boolean.TRUE.equals(existe);
    }

    public Map<String, String> obtenerTodosLosEstatus() {
        Map<String, String> mapaConsolidado = new HashMap<>();

        // Itera sobre cada estatus que definiste (0, 1, 2, 3, 4)
        for (Integer estatus : TODOS_LOS_ESTATUS) {
            String estatusKey = getKeyForStatus(estatus);

            // Pide todos los IDs de ese Set
            Set<String> idsEnSet = setOps.members(estatusKey);

            if (idsEnSet != null) {
                // Por cada ID encontrado, ponlo en el mapa con su estatus
                for (String id : idsEnSet) {
                    mapaConsolidado.put(id, estatus.toString());
                }
            }
        }
        return mapaConsolidado;
    }


    public boolean estaVacio() {
        Set<String> keys = redisTemplate.keys(KEY + "*");
        return (keys == null || keys.isEmpty());
    }

    public void limpiarCache() {
        Set<String> keys = redisTemplate.keys(KEY + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    public boolean contieneId(Long id) {
        String idStr = id.toString();
        for (Integer estatus : TODOS_LOS_ESTATUS) {
            String estatusKey = getKeyForStatus(estatus);
            Boolean existe = setOps.isMember(estatusKey, idStr);
            if (Boolean.TRUE.equals(existe)) {
                return true;
            }
        }
        return false;
    }

}
