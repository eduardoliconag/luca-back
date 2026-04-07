package mx.com.ficachi.fch_luca_back.master.login.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;
import mx.com.ficachi.fch_luca_back.master.login.auth.filters.JwtValidationFilter;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

/**
 * Clase que contiene todos los métodos para la comunicación con el servidor de Redis, los tiempos para el token fusion y
 *  tiempos límite para los tokens de Luca.
 */
@Service
public class SessionService {

    @Autowired
    UsuarioRepository usuarioRepo;

    private static final String USER_SESSION_PREFIX = "user_session:";
    private static final String USER_CACHE_PREFIX = "user_cache:";
    private static final String MAIN = ":main";
    private static final String TEMPORAL = ":temporal";
    private static final String ULTIMO_TEMPORAL = ":ultimo_temporal";
    private static final String FUSION = ":fusion";
    private static final String RECUPERACION = ":recuperacion";
    private static final String BOT = ":bot";
    private static final String DESCARGA = ":descarga";
    private static final String SUBIDA = ":subida";
    private static final String ZONA_HORARIA = ":zona_horaria";
    private static final String PERMISOS = ":permisos";
    private static final String SESIONES = ":sessions";
    private String sessionsKey(String email) {
        return USER_SESSION_PREFIX + email + SESIONES;
    }

    /**
     * Tiempo de vida que tendrán los tokens fusion en minutos.
     */
    private static final long FUSION_TOKEN_TIMEOUT = 61;

    /**
     * Limite de tiempo que debe cumplir un token Main para poder generar uno nuevo, y de esta manera no generar tokens
     *  basura que se mantenga en el sistema sin que los esten usando.
     */
    public static final long TIME_FOR_NEW_MNTKN = 600;


    /**
     * Limite de tiempo que debe cumplir un token Temporal para poder generar uno nuevo, y de esta manera no generar
     *  tokens basura que se mantenga en el sistema sin que los esten usando.
     */
    public static final long TIME_FOR_NEW_TMPTKN = 20;

    /**
     * Tiempo limite en minutos de vida de un bot desde su ultima interacción registrada, se usa para que en caso de
     * que falle la comunicación con el bot este tenga un limite de tiempo antes de destruirse en automatico.
     */
    public static final long BOT_TIMEOUT = 10;

    public static final long TIME_FOR_NEW_ZH = 600;

    public static final long TIME_FOR_NEW_PERMISOS = 600;

    /** 10 minutos en segundos: solo renovar la lista :sessions si su TTL restante es menor a esto. */
    private static final long SESSIONS_LIST_RENEW_THRESHOLD_SEC = 600;



    Logger logger = Logger.getLogger(SessionService.class.getName());

    /**
     * Contiene todos los valores de redis.
     */
    private final RedisTemplate<String, Object> redisTemplate;

    public SessionService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Revisa en redis si el correo tiene un token ya sea temporal o main.
     * @param email Correo del usuario a validar.
     * @param isMn Indica que tipo de token quieres revisar.
     */
    public boolean isUserLoggedIn(String email, boolean isMn) {
        String tipo = isMn ? MAIN : TEMPORAL;
        boolean isLogged = redisTemplate.hasKey(USER_SESSION_PREFIX + email + tipo);
        return isLogged;
    }

    public Boolean isUserLoggedInBySessions(String email) {
        return redisTemplate.hasKey(USER_SESSION_PREFIX + email + SESIONES);
    }

    /**
     * Revisa en redis si el token Fusion existe.
     * @param key Fracción del token Fusion a validar.
     */
    public boolean isFusionLoggedIn(String key) {
        return redisTemplate.hasKey(USER_SESSION_PREFIX + key + FUSION);
    }

    public boolean isSessionLoggedIn(String key) {
        return redisTemplate.hasKey(USER_SESSION_PREFIX + key + SESIONES);
    }


    /**
     * Revisa en redis si el token Recuperacion existe.
     * @param correo Correo a validar.
     */
    public boolean isRecuperacionLoggedIn(String correo) {
        return redisTemplate.hasKey(USER_SESSION_PREFIX + correo + RECUPERACION);
    }

    /**
     * Revisa en redis si el RFC ingresado tiene un bot vivo.
     * @param rfc RFC del propietario del bot a validar.
     */
    public boolean isBotLoggedIn(String rfc) {
        return redisTemplate.hasKey(USER_SESSION_PREFIX + rfc.toUpperCase() + BOT);
    }

    /**
     * Registra en redis el correo del usuario que se está logueando con 2 diferentes tókenes.
     * @param email Correo del usuario que se loguea.
     * @param tempToken Token temporal que se va a guardar en redis.
     * @param mnToken Token main que se va a guardar en redis.
     */
    public void registerSession(String email, String uuid, String tempToken, String mnToken) {
        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + email + uuid + TEMPORAL, tempToken,
                TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION, TimeUnit.SECONDS);
        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + email + uuid + MAIN, mnToken,
                TokenJwtConfig.MAIN_TOKEN_EXPIRATION, TimeUnit.SECONDS);
    }

    /**
     * Actualizar en redis el token main.
     * @param email Correo del usuario.
     * @param mnToken Nuevo token a guardar.
     */
    public void registerSessionMain(String email, String mnToken, boolean fullTime) {
        long time = fullTime ? TokenJwtConfig.MAIN_TOKEN_EXPIRATION : TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION;
        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + email + MAIN, mnToken,
                time, TimeUnit.SECONDS);
    }

    public void registerMainTiempoGracia(String email, String mnToken) {
        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + email + MAIN, mnToken,
                TokenJwtConfig.MAIN_TOKEN_EXPIRATION, TimeUnit.SECONDS);
    }

    /**
     * Actualizar en redis el token temporal.
     * @param email Correo del usuario.
     * @param tempToken Nuevo token a guardar.
     */
    public void registerSessionTemp(String email, String tempToken) {
        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + email + TEMPORAL, tempToken,
                TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION, TimeUnit.SECONDS);
    }

    public void registerLastTemp(String email, String lastTempToken) {
        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + email + ULTIMO_TEMPORAL, lastTempToken,
                TokenJwtConfig.MAIN_TOKEN_EXPIRATION, TimeUnit.SECONDS);
    }

    /**
     * Actualizar en redis el token recuperacion.
     * @param email Correo del usuario.
     * @param token Nuevo token a guardar.
     */
    public void registerSessionRecp(String email, String token) {
        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + email + RECUPERACION, token,
                TokenJwtConfig.RECUPERACION_TOKEN_EXPIRATION, TimeUnit.SECONDS);
    }

    /**
     * Actualiza en redis el token fusion.
     * @param mn Token main.
     * @param tmp Token temporal.
     * @param dispositivo Dispositivo del usuario.
     */
    public String registerSessionFusion(String mn, String tmp, String dispositivo, String correo, String ip, HttpServletResponse response) {
        String fusion = String.format(CONCATENACIONCONARROBA_4_VALORES, mn, dispositivo, tmp, ip);

        if(response != null) {
            SessionService.setCookie(response, TOKEN_FUSION, fusion, TokenJwtConfig.MAIN_TOKEN_EXPIRATION);
        }
        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + correo + FUSION, fusion, FUSION_TOKEN_TIMEOUT, TimeUnit.MINUTES);
        return fusion;
    }

    public void registerSessionFusionActivo(String correo, String fusion, HttpServletResponse response, boolean fullTime) {
        if(response != null) {
            SessionService.setCookie(response, TOKEN_FUSION, fusion, TokenJwtConfig.MAIN_TOKEN_EXPIRATION);
        }
        long time = fullTime ? FUSION_TOKEN_TIMEOUT : TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION;
        TimeUnit timeUnit = fullTime ? TimeUnit.MINUTES : TimeUnit.SECONDS;
        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + correo + FUSION, fusion,
                time, timeUnit);
    }


    /**
     * Actualizar/Crea en redis un registro de un bot asociado al RFC del propietario.
     * @param rfc RFC del propietario.
     * @param id Identificador asociado al bot.
     */
    public void registerBot(String rfc, String id, String month, String year) {
        String armado = String.format(CONCATENACIONCONARROBA_3_VALORES, id, month, year);

        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + rfc.toUpperCase() + BOT, armado,
                BOT_TIMEOUT, TimeUnit.MINUTES);
    }

    /**
     * Actualizar/Crea en redis un registro para controlar el progreso de la decarga de un bot en especifico.
     * @param porcentaje Progreso que se tiene en valor númerico.
     * @param id Identificador asociado al bot.
     * @param ubicacion En que día se encuentra el bot.
     * @param descargados Número de CFDIs descargados hasta el momento.
     */
    public void registerDescargaBot(int porcentaje, int ubicacion, int descargados, int diaLimite, String id) {
        String armado = String.format(CONCATENACIONCONARROBA_4_VALORES_V2, porcentaje, ubicacion, descargados, diaLimite);

        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + id + DESCARGA, armado,
                BOT_TIMEOUT, TimeUnit.MINUTES);
    }

    /** Agrega una sesión a la lista (no duplica si ya existe). */
    public void addSession(String email, String uuid) {
        String key = sessionsKey(email);
        redisTemplate.opsForList().remove(key, 0, uuid);
        redisTemplate.opsForList().rightPush(key, uuid);

        redisTemplate.expire(key, TokenJwtConfig.SESSION_LIST_EXPIRATION, java.util.concurrent.TimeUnit.SECONDS);

    }



    /**
     * Renueva el TTL de la lista :sessions solo cuando se regenera el token main (crearTokens).
     * Solo renueva si la lista existe y su tiempo de vida restante es menor a 10 minutos.
     */
    public void renewSessionsListTtl(String email) {
        if (email == null || email.isBlank()) return;
        String plainEmail = email.contains(":") ? email.split(":")[0] : email;
        String key = sessionsKey(plainEmail);
        try {
            if (!Boolean.TRUE.equals(redisTemplate.hasKey(key))) return;
            Long ttlSec = getSessionsListTTL(plainEmail);
            if (ttlSec == null || ttlSec < 0 || ttlSec >= SESSIONS_LIST_RENEW_THRESHOLD_SEC) return;
            redisTemplate.expire(key, TokenJwtConfig.SESSION_LIST_EXPIRATION, TimeUnit.SECONDS);
        } catch (Exception e) {
            logger.log(Level.FINE, "renewSessionsListTtl: skip renew for " + key, e);
        }
    }

    /**
     * Quita de la lista :sessions los UUIDs cuya sesión ya expiró en Redis (no existe :main).
     * Si la lista queda vacía, elimina la clave en Redis.
     * Se llama de forma perezosa al leer la lista para no bloquear logins por sesiones fantasmas.
     * <p>Si Redis falla (timeout, conexión), no se modifica la lista para evitar falsos positivos.
     * Existe una ventana de carrera muy pequeña: entre size()==0 y delete(), otro hilo podría
     * haber hecho addSession(); en ese caso la clave se borra y la nueva sesión queda fuera de
     * la lista hasta el próximo addSession/getSessions (la sesión sigue siendo válida por tokens).
     */
    public void cleanupStaleSessions(String email) {
        String key = sessionsKey(email);
        List<Object> uuids;
        try {
            uuids = redisTemplate.opsForList().range(key, 0, -1);
        } catch (Exception e) {
            logger.log(Level.WARNING, "cleanupStaleSessions: Redis range failed for " + key, e);
            return;
        }
        if (uuids == null || uuids.isEmpty()) return;

        for (Object o : uuids) {
            String uuid = String.valueOf(o);
            if ("null".equals(uuid) || uuid.isBlank()) continue;
            String mainKey = USER_SESSION_PREFIX + email + uuid + MAIN;
            Boolean exists;
            try {
                exists = redisTemplate.hasKey(mainKey);
            } catch (Exception e) {
                logger.log(Level.WARNING, "cleanupStaleSessions: Redis hasKey failed for " + mainKey, e);
                continue; // No eliminar si no estamos seguros
            }
            if (!Boolean.TRUE.equals(exists)) {
                try {
                    redisTemplate.opsForList().remove(key, 0, uuid);
                } catch (Exception e) {
                    logger.log(Level.WARNING, "cleanupStaleSessions: Redis remove failed for " + key, e);
                }
            }
        }
        try {
            Long size = redisTemplate.opsForList().size(key);
            if (size != null && size == 0) {
                redisTemplate.delete(key);
            }
        } catch (Exception e) {
            logger.log(Level.WARNING, "cleanupStaleSessions: Redis size/delete failed for " + key, e);
        }
    }

    /** Lista de sesiones activas, índice 0 es la principal. Limpia antes UUIDs cuya sesión ya expiró. */
    public List<Object> getSessions(String email) {
        cleanupStaleSessions(email);
        String key = sessionsKey(email);
        List<Object> list = redisTemplate.opsForList().range(key, 0, -1);
        return (list != null) ? list : List.of();
    }

    /** Devuelve la principal (índice 0) o null si no hay. */
    public String getPrimarySessionFromList(String email) {
        String key = sessionsKey(email);
        return String.valueOf(redisTemplate.opsForList().index(key, 0));
    }

    /** Quita una sesión de la lista. */
    public void removeSession(String email, String uuid) {
        String key = sessionsKey(email);
        redisTemplate.opsForList().remove(key, 0, uuid);
    }

    /** Promueve una sesión a principal (moverla a índice 0). */
    public void promoteAsPrimary(String email, String uuid) {
        String key = sessionsKey(email);
        // Lógica simple: LREM y LPUSH para ponerla en cabeza
        redisTemplate.opsForList().remove(key, 0, uuid);
        redisTemplate.opsForList().leftPush(key, uuid);
    }

    /**
     * Actualizar/Crea en redis un registro para controlar el progreso de la subida de un bot en especifico.
     * @param porcentaje Progreso que se tiene en valor númerico.
     * @param id Identificador asociado al bot.
     * @param ubicacion Es el número de archivo que se esta subiendo en ese momento.
     * @param total Cantidad total de archivos a subir.
     */
    public void registerSubidaBot(int porcentaje, int ubicacion, int total, String id) {
        String armado = String.format(CONCATENACIONCONARROBA_3_VALORES, porcentaje, ubicacion, total);
        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + id + SUBIDA, armado,
                BOT_TIMEOUT, TimeUnit.MINUTES);
    }

    /**
     * Actualizar en redis la variable de zona horaria.
     * @param email Correo del usuario.
     * @param zonaHoraria Nuevo zona horaria a guardar.
     */
    public void registerZonaHoraria(String email, String zonaHoraria) {

        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + email + ZONA_HORARIA, zonaHoraria,
                TokenJwtConfig.MAIN_TOKEN_EXPIRATION, TimeUnit.SECONDS);
    }

    public void registerPermisos(String email, Map<String, Object> permisos) {
        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + email + PERMISOS, permisos,
                TokenJwtConfig.MAIN_TOKEN_EXPIRATION, TimeUnit.SECONDS);
    }

    public void registerPermisosTTLRestante(String email, Map<String, Object> permisos, long ttlRestante) {
        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + email + PERMISOS, permisos,
                ttlRestante, TimeUnit.SECONDS);
    }

    //ALERTAAAAAAAAAAAAAAAA
    //Esta madre es totalmente provisional, es un parche, hay que quitarla
    public void registerIdEmpresa(String email, Long idEmpresa) {

        redisTemplate.opsForValue().set(USER_SESSION_PREFIX + email + ":idEmpresa", idEmpresa,
                TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION, TimeUnit.SECONDS);
    }

    public Integer getIdEmpresa(String usuario) {
        return (Integer) redisTemplate.opsForValue().get(USER_SESSION_PREFIX + usuario + ":idEmpresa");
    }

    public void eliminarIdEmpresa(String email) {
        redisTemplate.delete(USER_SESSION_PREFIX + email + ":idEmpresa");
    }

    /**
     * Se encarga de eliminar los 3 tokens que tiene el usuario en el servidor de Redis.
     * @param email Correo del usuario que solicito cerra su sesión.
     */
    public void logoutUser(String email) {
        redisTemplate.delete(USER_SESSION_PREFIX + email + TEMPORAL);
        redisTemplate.delete(USER_SESSION_PREFIX + email + MAIN);
        redisTemplate.delete(USER_SESSION_PREFIX + email + FUSION);
        redisTemplate.delete(USER_SESSION_PREFIX + email + ZONA_HORARIA);
        redisTemplate.delete(USER_SESSION_PREFIX + email + PERMISOS);
        eliminarCacheRedis(email);
        eliminarTknRecp(email);
    }

    public void logoutPorSesion(String email, String uuid, boolean fullLogout) {
        redisTemplate.delete(USER_SESSION_PREFIX + email + uuid + TEMPORAL);
        redisTemplate.delete(USER_SESSION_PREFIX + email + uuid + MAIN);
        redisTemplate.delete(USER_SESSION_PREFIX + email + uuid + FUSION);
        eliminarCacheRedis(email);
        if (fullLogout) {
            redisTemplate.delete(USER_SESSION_PREFIX + email + ZONA_HORARIA);
            redisTemplate.delete(USER_SESSION_PREFIX + email + PERMISOS);
            eliminarTknRecp(email);
            redisTemplate.delete(sessionsKey(email));
        } else {
            // Logout de una sola sesión => quitar solo ese uuid de la lista
            removeSession(email, uuid);
        }
    }

    private void eliminarCacheRedis(String email) {
        redisTemplate.delete("test");
        redisTemplate.delete(USER_CACHE_PREFIX + email + ":listaFacturas:" + TenantContext.getCurrentTenant());
        redisTemplate.delete("user_cache:" + email + ":listaCentroCostos:" + TenantContext.getCurrentTenant());
        redisTemplate.delete(redisTemplate.keys(USER_CACHE_PREFIX + email + ":estatusTemporal:*"));

    }

    /**
     * Se encarga de eliminar el token de Recuperacion que tiene el usuario en el servidor de Redis.
     * @param email Correo del usuario que solicito cerra su sesión.
     */
    public void eliminarTknRecp(String email) {
        redisTemplate.delete(USER_SESSION_PREFIX + email + RECUPERACION);
    }

    public void eliminarPermisos(String email) {
        redisTemplate.delete(USER_SESSION_PREFIX + email + PERMISOS);
    }

    /**
     * Se encarga de eliminar el registro del Bot asociado al RFC dado.
     * @param rfc RFC del solicitante.
     * @param idBot identificador del bot, es opcional.
     */
    public void eliminarRegistrosBot(String rfc, String idBot) {
        String id = idBot != null ? idBot : getInfoBot(rfc).get(CADENA_IDBOT).toString();

        redisTemplate.delete(USER_SESSION_PREFIX + rfc.toUpperCase() + BOT);
        redisTemplate.delete(USER_SESSION_PREFIX + id + SUBIDA);
        redisTemplate.delete(USER_SESSION_PREFIX + id + DESCARGA);
    }

    public void eliminarBotDescarga(String rfc, String idBot) {
        String id = idBot != null ? idBot : getInfoBot(rfc).get(CADENA_IDBOT).toString();

        redisTemplate.delete(USER_SESSION_PREFIX + id + DESCARGA);
    }

    public void deleteSessionSet(String email) {
        redisTemplate.delete(USER_SESSION_PREFIX + email + SESIONES);
    }

    public String getTempToken(String email) {
        return (String) redisTemplate.opsForValue().get(USER_SESSION_PREFIX + email + TEMPORAL);
    }

    public String getMainToken(String email) {
        return (String) redisTemplate.opsForValue().get(USER_SESSION_PREFIX + email + MAIN);
    }

    public String getFusionToken(String usuario) {
        return (String) redisTemplate.opsForValue().get(USER_SESSION_PREFIX + usuario + FUSION);
    }

    public String getRecuperacionToken(String usuario) {
        return (String) redisTemplate.opsForValue().get(USER_SESSION_PREFIX + usuario + RECUPERACION);
    }

    public String getZonaHorariaRedis(String usuario) {
        return (String) redisTemplate.opsForValue().get(USER_SESSION_PREFIX + usuario + ZONA_HORARIA);
    }

    public Map<String, Object> getPermisosRedis(String usuario) {
        ObjectMapper objectMapper = new ObjectMapper();

        Map<String, Object> permisosRaw = (Map<String, Object>) redisTemplate.opsForValue()
                .get(USER_SESSION_PREFIX + usuario + PERMISOS);

        // Convertimos el ObjectNode a Map
        return objectMapper.convertValue(permisosRaw, new TypeReference<>() {});
    }

    public Map<String, Object> getInfoBot(String rfc) {
        String key = USER_SESSION_PREFIX + rfc.toUpperCase() + BOT;
        Object value = redisTemplate.opsForValue().get(key);

        Map<String, Object> resultado = new HashMap<>();

        if (value != null) {
            String[] partes = value.toString().split(CARACTER_ARROBA);

            if (partes.length == 3) {
                try {
                    resultado.put(CADENA_IDBOT, partes[0]);
                    resultado.put(CADENA_MONTH, Integer.parseInt(partes[1]));
                    resultado.put(CADENA_YEAR, Integer.parseInt(partes[2]));
                    return resultado;
                } catch (NumberFormatException e) {
                    logger.log(Level.SEVERE, LOGGER_ERROR_PARSEARVALORESREDIS);
                }
            } else {
                logger.log(Level.SEVERE, LOGGER_ERROR_FORMATOREDIS);
            }
        } else {
            logger.log(Level.SEVERE, "No se encontró el bot.");
        }

        return Collections.emptyMap();
    }

    @Deprecated
    public int getPorcentajeBotSubida(String id) {

        if (Objects.equals(id, ""))
            return -2;

        String key = USER_SESSION_PREFIX + id + SUBIDA;
        Object value = redisTemplate.opsForValue().get(key);
        if (value != null) {
            String[] partes = value.toString().split(CARACTER_ARROBA);
            return Integer.parseInt(partes[0]);
        } else {
            logger.log(Level.SEVERE, "No se encontró el bot. SessionService.java-445", key);
        }
        return -1;
    }


    public Map<String, Object> getAvanceDescargaBot(String id) {
        String key = USER_SESSION_PREFIX + id + DESCARGA;
        Object value = redisTemplate.opsForValue().get(key);

        Map<String, Object> resultado = new HashMap<>();

        if (value != null) {
            String[] partes = value.toString().split(CARACTER_ARROBA);

            if (partes.length == 3 || partes.length == 4) {
                try {
                    int ubicacion = Integer.parseInt(partes[1]);
                    int ubicacionMostrada = ubicacion + 1;
                    if (partes.length == 4) {
                        int diaLimite = Integer.parseInt(partes[3]);
                        ubicacionMostrada = Math.min(ubicacionMostrada, diaLimite);
                    }
                    resultado.put(CADENA_PORCENTAJE, Integer.parseInt(partes[0]));
                    resultado.put(CADENA_UBICACION, ubicacionMostrada);
                    resultado.put(CADENA_DESCARGADOS, Integer.parseInt(partes[2]));
                    return resultado;
                } catch (NumberFormatException e) {
                    logger.log(Level.SEVERE, LOGGER_ERROR_PARSEARVALORESREDIS);
                }
            } else {
                logger.log(Level.SEVERE, LOGGER_ERROR_FORMATOREDIS);
            }
        } else {
            logger.log(Level.SEVERE, LOGGER_ERROR_AVANCEREDIS);
        }

        return Collections.emptyMap();
    }

    public Map<String, Object> getAvanceSubidaBot(String id) {

        String key = USER_SESSION_PREFIX + id + SUBIDA;
        Object value = redisTemplate.opsForValue().get(key);

        Map<String, Object> resultado = new HashMap<>();

        if (value != null) {
            String[] partes = value.toString().split(CARACTER_ARROBA);

            if (partes.length == 3) {
                try {
                    resultado.put(CADENA_PORCENTAJE, Integer.parseInt(partes[0]));
                    resultado.put(CADENA_UBICACION, Integer.parseInt(partes[1]));
                    resultado.put(DATOSCFDIXML_TOTAL, Integer.parseInt(partes[2]));
                    return resultado;
                } catch (NumberFormatException e) {
                    logger.log(Level.SEVERE, LOGGER_ERROR_PARSEARVALORESREDIS);
                }
            } else {
                logger.log(Level.SEVERE, LOGGER_ERROR_FORMATOREDIS);
            }
        } else {
            logger.log(Level.SEVERE, LOGGER_ERROR_AVANCEREDIS);
        }

        return Collections.emptyMap();
    }

    /**
     * Obtiene el TTL (Tiempo de Vida) de una sesión en Redis.
     * @param correo Correo del usuario.
     * @param isMn Indica que tipo de token quieres revisar.
     * @return TTL en segundos, o -2 si la clave no existe, -1 si no expira.
     */
    public Long getSessionTTL(String correo, boolean isMn) {
        String tipo = isMn ? MAIN : TEMPORAL;
        String key = USER_SESSION_PREFIX + correo + tipo;

        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    public Long getSessionsListTTL(String correo) {
        return redisTemplate.getExpire(sessionsKey(correo), TimeUnit.SECONDS);
    }

    public Long getZonaHorariaTTL(String correo) {
        return redisTemplate.getExpire(USER_SESSION_PREFIX + correo + ZONA_HORARIA, TimeUnit.SECONDS);
    }

    public Long getPermisosTTL(String correo) {
        return redisTemplate.getExpire(USER_SESSION_PREFIX + correo + PERMISOS, TimeUnit.SECONDS);
    }

    public void setSessionTTL(String correo, String token) {
        try {
            redisTemplate.expire(USER_SESSION_PREFIX + correo + token,
                    TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION, TimeUnit.SECONDS);
        }
        catch (Exception e){
            logger.log(Level.SEVERE, "Error al establecer el TTL de la sesión: {}", e.getMessage());
        }
    }

        /**
         * Combinamos ambos tokens junto con el dispositivo y lo comparamos con el token fusion de redis para en caso de ser
         *  válido retornar los nuevos tokens.
         */
        public Map<String, Object> comprobarFusion(String correo, String mn, String tmp, String dispositivo,
                                                   String ip, boolean reconexion, HttpServletResponse response) {
            Map<String, Object> body = new HashMap<>();
            String fusionActual = String.format(CONCATENACIONCONARROBA_4_VALORES, mn, dispositivo, tmp, ip);
            String fusionRedis = getFusionToken(correo);

            if (Objects.equals(fusionRedis, fusionActual)) {
                crearTokens(correo, body, tmp, reconexion);
                if (body.containsKey(KEY_TOKENPRINCIPAL_TIME)) { // Validamos si el token Main actual sigue siendo el mismo.
                    body.put(KEY_TOKENPRINCIPAL, mn);
                }
                registerSessionFusion(body.get(KEY_TOKENPRINCIPAL).toString(), body.get(KEY_TOKENTEMPORAL).toString(), dispositivo, correo, ip, response);
                if (response != null && body.containsKey(KEY_TOKENTEMPORAL)) {
                    SessionService.setCookie(response, TOKEN_TEMPORAL, body.get(KEY_TOKENTEMPORAL).toString(), TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION);
                }
                return body;
            }
            body.put(KEY_MENSAJE, MENSAJE_ERROR_VALIDARROKENS_RECONEXION);
            return body;
        }

    /**
     * Encargado de crear los tokens válidos y regitrarlos en el sistema y Redis.
     * @param correo Correo del usuario que quiere generar Tokens.
     * @param body Mapeo de valores que se le regresaran.
     * @param tmp Token temporal actual.
     */
    private void crearTokens(String correo, Map<String, Object> body, String tmp, boolean reconexion) {
        Long ttlMain = getSessionTTL(correo, true);
        Long ttlTemp = getSessionTTL(correo, false);
        Long ttlZona = getZonaHorariaTTL(correo.split(":")[0]);
        Long ttlPermisos = getPermisosTTL(correo.split(":")[0]);
        String newTokenMn;
        String newTokenTmp = "";

        if(ttlZona < TIME_FOR_NEW_ZH && ttlZona != -2) {
                registerZonaHoraria(correo, getZonaHorariaRedis(TenantContext.getCurrentUser()));
            }

        if(ttlPermisos < TIME_FOR_NEW_PERMISOS) { // Validamos con el tiempo de vida del token Permisos actual si es necesario actualizarlo.
            registerPermisos(correo, getPermisosRedis(TenantContext.getCurrentUser()));
        }
        if (ttlMain < TIME_FOR_NEW_MNTKN && Boolean.TRUE.equals(TenantContext.getCurrentInteraction())) { // Validamos con el tiempo de vida del token Main actual si es necesario actualizarlo  y que la ultima solicitud sea por parte del usuario.
            newTokenMn = TokenJwtConfig.generateMainToken(correo);
            registerSessionMain(correo, newTokenMn, true);
            body.put(KEY_TOKENPRINCIPAL, newTokenMn);
        } else { // Devolvemos el tiempo de vida del token Main actual.
            body.put(KEY_TOKENPRINCIPAL_TIME, ttlMain);
        }
        if(reconexion && ttlTemp < TIME_FOR_NEW_TMPTKN) { // Validamos con el tiempo de vida del token Temporal actual si es necesario actualizarlo.
            registerLastTemp(correo, tmp);
            String fusion = getFusionToken(correo);

            String [] fusionArray = fusion.split("\\|");
            String temporalFusion = fusionArray[2];
            if(tmp.equals(temporalFusion)) {
                newTokenTmp = TokenJwtConfig.generateTemporalToken(correo);
                registerSessionTemp(correo, newTokenTmp);
            }
        } else { // Devolvemos el mismo token que recibimos.
            newTokenTmp = tmp;
        }
        body.put(KEY_TOKENTEMPORAL, newTokenTmp);

        renewSessionsListTtl(correo);
    }

    public void actualizarUltimaConexion(String correo){
        String fechaFormateada = LocalDateTime.now(ZoneId.of(FECHA_ZONA_MEXICO))
                .format(DateTimeFormatter.ofPattern(FECHA_SMALLDATETIME, Locale.US));
        usuarioRepo.cambiarUltimaConexion(correo, fechaFormateada);
    }

    public Map<String, Object> sesionActiva(HttpServletRequest request) {
        String mn = trimOrNull(getCookieValue(request, TOKEN_MAIN));
        String fusion = trimOrNull(getCookieValue(request, TOKEN_FUSION));
        String sessionId = trimOrNull(getCookieValue(request, CADENA_UUID));

        if (mn == null || fusion == null || sessionId == null) {
            return Map.of(CADENA_SESION_ACTIVA, false);
        }

        Claims claims;
        try {
            claims = TokenJwtConfig.parseToken(mn);
            if (claims == null) {
                return Map.of(CADENA_SESION_ACTIVA, false);
            }
        } catch (Exception ex) {
            return Map.of(CADENA_SESION_ACTIVA, false);
        }

        String correo;
        try {
            correo = trimOrNull(JwtValidationFilter.obtenerCorreoSinUUID(claims));
            if (correo == null) {
                return Map.of(CADENA_SESION_ACTIVA, false);
            }
        } catch (Exception ex) {
            return Map.of(CADENA_SESION_ACTIVA, false);
        }

        String key = correo + sessionId;
        String mnRedis = trimOrNull(getMainToken(key));
        String fusionRedis = trimOrNull(getFusionToken(key));

        if (mnRedis == null || fusionRedis == null) {
            return Map.of(CADENA_SESION_ACTIVA, false);
        }

        boolean sesionActiva = mn.equals(mnRedis) && fusion.equals(fusionRedis);
        return Map.of(CADENA_SESION_ACTIVA, sesionActiva);
    }

    private static String trimOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    public static void eliminarCookies(HttpServletResponse response) {
        eliminarCookie(TOKEN_MAIN, response);
        eliminarCookie(CADENA_UUID, response);
        eliminarCookie(TOKEN_FUSION, response);
        eliminarCookie(TOKEN_TEMPORAL, response);
    }

    public static void eliminarCookiesRecuperacion(HttpServletResponse response) {
        eliminarCookie(TOKEN_RECUPERACION, response);
    }

    private static void eliminarCookie(String nombre, HttpServletResponse response) {
        Cookie cookie = new Cookie(nombre, null);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setSecure(true); // solo si usas HTTPS
        cookie.setMaxAge(0); // Esto indica al navegador que elimine la cookie
        response.addCookie(cookie);
    }

    public static String getCookieValue(HttpServletRequest request, String name) {
        if (request.getCookies() != null) {
            for (jakarta.servlet.http.Cookie cookie : request.getCookies()) {
                if (cookie.getName().equals(name)) {

                    String encoded = cookie.getValue();
                    return URLDecoder.decode(encoded, StandardCharsets.UTF_8);
                }
            }
        }
        return null;
    }

    public static void setCookie(HttpServletResponse response, String name, String value, Long maxAge) {
        value = URLEncoder.encode(value.trim(), StandardCharsets.UTF_8); // <-- codificamos aquí
        jakarta.servlet.http.Cookie cookie = new jakarta.servlet.http.Cookie(name, value);
        int intMaxAge = maxAge.intValue();
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // true solo si estás en HTTPS
        cookie.setPath("/");
        cookie.setMaxAge(intMaxAge);
        cookie.setAttribute("SameSite", "Lax"); // <-- luego lo cambiamos a "Strict"
        response.addCookie(cookie);
    }
}
