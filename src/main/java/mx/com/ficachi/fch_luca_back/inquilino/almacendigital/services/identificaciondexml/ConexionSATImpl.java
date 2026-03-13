package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.SolicitudCrearBotDTO;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Fechas.obtenerNombreMes;

@Service
public class ConexionSATImpl implements ConexionSAT{

    private final SessionService sessionServ;
    private final EmpresaRepository empresaRepo;
    private final CFDIService cfdiServ;

    @Value("${bot-sat.api.url:}")
    private String botSatApiUrl;
    @Value("${bot-sat.download-path-base:}")
    private String botSatDownloadPathBase;

    private static final Map<String, Process> procesosActivos = new ConcurrentHashMap<>();
    private static final Map<String, Future<?>> hilosActivos = new ConcurrentHashMap<>();
    private static final Map<String, Map<String,Object>> resultadosHilos = new ConcurrentHashMap<>();
    private static final Map<String, String> procesosErrores = new ConcurrentHashMap<>();
    private static final int LIMITE_BOTS = 5;
    private static final String KEY_DATE_INIT = "dateInit";

    private final ExecutorService executorService = Executors.newCachedThreadPool();
    private String lastIdBot = "";

    Logger logger = Logger.getLogger(ConexionSATImpl.class.getName());

    public Map<String, Object> obtenerResultadosHilos() {
        String rfc = TenantContext.getCurrentRfc();
        String usuario = TenantContext.getCurrentUser();
        String key = String.format(CONCATENACIONCONARROBA_2_VALORES, rfc, usuario);
        return resultadosHilos.get(key);
    }

    public ConexionSATImpl(SessionService sessionServ, EmpresaRepository empresaRepo, CFDIService cfdiServ ) {
        this.sessionServ = sessionServ;
        this.empresaRepo = empresaRepo;
        this.cfdiServ = cfdiServ;
    }

    /**
     * Méthod para buscar credenciales (llave y certificado) de una empresa en el sistema.
     *  <li>0 - Ambos archivos encontrados.</li>
     *  <li>4 - Error o archivos no encontrados.</li>
     */
    public Map<String, Object> buscarCredenciales(Integer idEmpresa,  String rfcEmpresa) {
        // Inicialización de variables para almacenar la llave, el certificado y el estado
        String llave = CARACTER_VACIO;
        String cert = CARACTER_VACIO;
        int est;
        String rfc = rfcEmpresa;
        if(idEmpresa != null){
            rfc = empresaRepo.obtenerRfcPorId(idEmpresa);
        }

        try {
            // Obtiene las rutas de la llave y el certificado desde la base de datos
            String rutaLlave = empresaRepo.obtenerRutaLlave(rfc);
            String rutaCert = empresaRepo.obtenerRutaCertificado(rfc);

            // Si cualquiera de las rutas es null, devuelve un estado de error (4)
            if (rutaLlave == null || rutaCert == null) {
                return Map.of(EMPRESA_CLAVEPRIVADA, CARACTER_VACIO, EMPRESA_CERTIFICADODIGITAL, CARACTER_VACIO,
                        KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
            }

            // Convierte las rutas a objetos Path
            Path keyPath = Paths.get(rutaLlave);
            Path cerPath = Paths.get(rutaCert);

            // Verifica si los archivos existen en el sistema de archivos
            boolean keyExists = Files.exists(keyPath);
            boolean cerExists = Files.exists(cerPath);

            // Si la llave existe, obtiene solo el nombre del archivo
            if (keyExists) llave = keyPath.getFileName().toString();


            // Si el certificado existe, obtiene solo el nombre del archivo
            if (cerExists) cert = cerPath.getFileName().toString();

            // Determina el estado basado en la existencia de los archivos
            est = keyExists && cerExists ? CODIGO_EXITO : CODIGO_SNCOINCIDENCIAS;

        } catch (Exception e) {
            // Manejo de errores: si ocurre una excepción, establece el estado en 4
            est = CODIGO_SNCOINCIDENCIAS;
            logger.log(Level.SEVERE, String.format("Error al consultar credenciales: %s", e.getMessage()));
        }

        // Retorna un mapa con la información de la llave, certificado y estado
        return Map.of(EMPRESA_CLAVEPRIVADA, llave, EMPRESA_CERTIFICADODIGITAL, cert, KEY_ESTATUS, est);
    }

    /**
     * Méthod para subir credenciales del SAT (.key y .cer).
     * @param llave Archivo .key.
     * @param certificado Archivo .cer.
     * @return
     *  <li>Estado - 0 Si se subieron correctamente los archivos.</li>
     *  <li>Estado - 5 Si fallo el proceso de subida.</li>
     */
    @Override
    public Map<String, Object> subirCredenciales(InputStream llave, InputStream certificado, Integer idEmpresa, String rfcEmpresa)
            throws IOException {
        // Obtener el RFC y validar que no sea "GENERAL"
        String rfc = rfcEmpresa;
        if(idEmpresa != null && idEmpresa != 0){
            rfc = empresaRepo.obtenerRfcPorId(idEmpresa);
        }
        String tenantActual = "fch_luca_" + rfc.toUpperCase();

        if (CADENA_GENERAL.equals(rfc)) {
            return Map.of(
                    KEY_ESTATUS, CODIGO_ERRORINESPERADO,
                    KEY_MENSAJE, "No ha seleccionado una empresa válida para subir las credenciales."
            );
        }

        // Generar la ruta base donde se almacenarán los archivos
        String rutaBase = FilesPath.pathGenerator(rfc, "M01", "M01-AL", "M01-AL01", "CER_KEY", rfc);

        // Guardar los archivos
        JSONObject bodyKey = FilesPath.saveFile(llave, rutaBase + EXTENSION_KEY, false);
        JSONObject bodyCer = FilesPath.saveFile(certificado, rutaBase + EXTENSION_CER, false);

        // Obtener estados de guardado
        int estadoKey = bodyKey.getInt(KEY_ESTATUS);
        int estadoCer = bodyCer.getInt(KEY_ESTATUS);

        // Si algún archivo falló, retornar estado de error
        if (!Objects.equals(estadoKey, CODIGO_EXITO) || !Objects.equals(estadoCer, CODIGO_EXITO)) {
            return Map.of(
                    KEY_ESTATUS, CODIGO_ERRORINESPERADO,
                    EMPRESA_CLAVEPRIVADA, estadoKey,
                    EMPRESA_CERTIFICADODIGITAL, estadoCer
            );
        }

        // Asignar rutas en la base de datos si los archivos se guardaron correctamente
        empresaRepo.asignarRutaDeCredenciales(bodyCer.getString(ARCHIVO_RUTA), bodyKey.getString(ARCHIVO_RUTA), tenantActual);

        // Retornar estados exitosos
        return Map.ofEntries(
                Map.entry(KEY_ESTATUS, CODIGO_EXITO),
                Map.entry(EMPRESA_CLAVEPRIVADA, estadoKey),
                Map.entry(EMPRESA_CERTIFICADODIGITAL, estadoCer)
        );
    }

    /**
     * Revisamos si el usuario tiene un mensaje de error relacionado a la empresa actual.
     * @param month Mes que se consulta.
     * @param year Año que se consulta.
     */
    @Override
    public Map<String, Object> existeMensajeErrorBot(String month, String year) {
        String rfc = TenantContext.getCurrentRfc();
        String usuario = TenantContext.getCurrentUser();
        String key = String.format(CONCATENACIONCONARROBA_2_VALORES, rfc, usuario);

        // Recuperar mensaje de error pendiente (formato: "idBot@mensaje")
        String mensajeCifrado = procesosErrores.get(key);
        String idBotMensaje = null;
        String mensaje = null;

        if (mensajeCifrado != null) { // Existe un mensaje
            int firstAt = mensajeCifrado.indexOf(CARACTER_ARROBA);
            idBotMensaje = mensajeCifrado.substring(0, firstAt);
            mensaje = mensajeCifrado.substring(firstAt + 1);
        }

        if (sessionServ.isBotLoggedIn(rfc)) { // Hay un bot activo
            Map<String, Object> info = sessionServ.getInfoBot(rfc);

            if (info.get(CADENA_MONTH).equals(Integer.parseInt(month)) &&
                    info.get(CADENA_YEAR).equals(Integer.parseInt(year))) { // El bot se esta ejecutando en la fecha actual

                String idBotActivo = (String) info.get(CADENA_IDBOT);
                String keyProceso = String.format(CONCATENACIONCONARROBA_2_VALORES, idBotActivo, usuario);

                if (mensajeCifrado != null && idBotActivo.equals(idBotMensaje)) { // El bot ejecutandose es el que mando el mensaje
                    return manejarBotConErrorPendiente(rfc, idBotMensaje, mensaje, key);
                }

                return propiedadBotExistente(keyProceso); // No hay un mensaje pero si se está ejecutando un bot.
            }
        }

        if (mensajeCifrado == null) { // No hay bot en ejecución y tampoco un mensaje.
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
        }

        return manejarBotConErrorPendiente(rfc, idBotMensaje, mensaje, key);
    }

    /**
     * Determina si el bot existente es propiedad del que mando la solicitud o es de alguien más.
     * @param keyProceso Key cifrada (id@correo) que se relaciona con el proceso en curso.
     */
    private Map<String, Object> propiedadBotExistente(String keyProceso) {
        Map<String, Object> resultado = new HashMap<>();
        resultado.put(KEY_ESTATUS, CODIGO_EXISTENTE);
        resultado.put(KEY_MENSAJE, "Hay un bot ejecutándose.");

        if(procesosActivos.containsKey(keyProceso) || hilosActivos.containsKey(keyProceso)){
            resultado.put(KEY_PROPIEDAD, CODIGO_EXITO); // El bot le pertenece al solicitante.
        } else {
            resultado.put(KEY_PROPIEDAD, CODIGO_VACIO); // El bot no le pertenece al solicitante.
        }
        return resultado;
    }

    /**
     * Encargado de eliminar el registro del bot que mando el mensaje en caso de que aún exista.
     * @param rfc RFC de la empresa actual.
     * @param idBotMensaje Identificador del bot que mando el mensaje.
     * @param mensaje Mensaje que esta relacionado al bot.
     * @param key Concatenación de rfc@correo.
     */
    private Map<String, Object> manejarBotConErrorPendiente(String rfc, String idBotMensaje, String mensaje, String key) {
        if (!sessionServ.getAvanceDescargaBot(idBotMensaje).isEmpty() ||
                !sessionServ.getAvanceSubidaBot(idBotMensaje).isEmpty()) { // Si el bot dueño del mensaje aún tiene registros en redis.
            sessionServ.eliminarRegistrosBot(rfc, idBotMensaje);
        }
        procesosErrores.remove(key);
        return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, mensaje);
    }

    /**
     * Revisa si existen resultados de la ejecución de un bot para el RFC y usuario actuales.
     * <li>Si hay un bot activo pero aún no hay resultados, retorna SNFORMATO.</li>
     * <li>Si no hay bot ni resultados, retorna SNCOINCIDENCIAS.</li>
     * <li>Si hay resultados y el bot pertenece al usuario, se eliminan y se retornan.</li>
     *
     * @return Mapa con estatus y, en su caso, los resultados disponibles.
     */
    @Override
    public Map<String, Object> existeResultado() {
        // Datos del usuario actual
        String rfc = TenantContext.getCurrentRfc();
        String usuario = TenantContext.getCurrentUser();
        String key = String.format(CONCATENACIONCONARROBA_2_VALORES, rfc, usuario);
        // Intentamos obtener resultados previos
        Map<String, Object> resultado = resultadosHilos.get(key);
        boolean hayResultados = resultado != null;

        // Verificamos si hay un bot activo para este RFC
        if (sessionServ.isBotLoggedIn(rfc)) {
            Map<String, Object> info = sessionServ.getInfoBot(rfc);
            String idBotActivo = (String) info.get(CADENA_IDBOT);

            // Si hay resultados, verificamos si pertenecen al mismo bot activo
            if (hayResultados) {
                Object idBotResultado = resultado.get(CADENA_IDBOT);
                if (idBotResultado != null && idBotResultado.equals(idBotActivo)) {
                    // El bot que generó los resultados aún está activo, se puede cerrar
                    sessionServ.eliminarRegistrosBot(rfc, null);
                }
            } else {
                // Bot activo pero aun sin resultados
                return Map.of(KEY_ESTATUS, CODIGO_SNFORMATO, KEY_MENSAJE, "Bot activo pero aun sin resultados");
            }
        }
        // No hay resultados ni bot activo
        if (!hayResultados) {
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS, KEY_MENSAJE, "No hay resultados ni bot activo");
        }
        return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_RESULTADO, resultado);
    }

    public Map<String, Object> eliminarResultados() {
        String rfc = TenantContext.getCurrentRfc();
        String usuario = TenantContext.getCurrentUser();
        String key = String.format(CONCATENACIONCONARROBA_2_VALORES, rfc, usuario);
        Map<String, Object> resultado = resultadosHilos.get(key);

        if (resultado == null) {
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
        }
        resultadosHilos.remove(key);
        resultado.remove(CADENA_IDBOT);

        return Map.of(KEY_ESTATUS, CODIGO_EXITO);
    }
    /**
     * Se encarga de darle seguimiento a los procesos de descarga o subida en redis dependiendo lo que se necesite.
     * @param isDescarga <li>True - Consultar Descarga</li>
     *                   <li>False - Consultar Subida</li>
     */
    @Override
    public Map<String, Object> seguirProceso(boolean isDescarga) {
        String rfc = TenantContext.getCurrentRfc();
        if (rfc == null || rfc.isBlank()) {
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS, KEY_MENSAJE, "RFC no disponible en sesión.");
        }

        if (!sessionServ.isBotLoggedIn(rfc)) {
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS, KEY_MENSAJE, "No existe un bot activo de tu empresa.");
        }

        Map<String, Object> infoBot = sessionServ.getInfoBot(rfc);
        Object idBotObj = infoBot != null ? infoBot.get(CADENA_IDBOT) : null;
        if (idBotObj == null) {
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS, KEY_MENSAJE, "No se encontró información del bot activo.");
        }
        String idBot = idBotObj.toString();
        lastIdBot = idBot;

        Map<String, Object> avanceDescarga = sessionServ.getAvanceDescargaBot(idBot);
        Map<String, Object> avanceSubida = sessionServ.getAvanceSubidaBot(idBot);

        Integer avance;
        Integer descarga;
        Integer dia;

        if (isDescarga) {
            avance = toInteger(avanceDescarga, CADENA_PORCENTAJE);
            descarga = toInteger(avanceDescarga, CADENA_DESCARGADOS);
            dia = toInteger(avanceDescarga, CADENA_UBICACION);
        } else {
            avance = toInteger(avanceSubida, CADENA_PORCENTAJE);
            descarga = toInteger(avanceSubida, DATOSCFDIXML_TOTAL);
            dia = toInteger(avanceSubida, CADENA_UBICACION);

            // Transición: descarga al 100% pero subida aún no registrada en Redis (hilo async acaba de disparar la subida)
            if (avance == null && avanceDescarga != null && Integer.valueOf(100).equals(toInteger(avanceDescarga, CADENA_PORCENTAJE))) {
                Integer totalDescargados = toInteger(avanceDescarga, CADENA_DESCARGADOS);
                Map<String, Object> trans = new HashMap<>();
                trans.put(KEY_ESTATUS, CODIGO_EXITO);
                trans.put(CADENA_PORCENTAJE, 0);
                trans.put(DATOSCFDIXML_TOTAL, totalDescargados != null ? totalDescargados : 0);
                trans.put(CADENA_UBICACION, 0);
                trans.put(KEY_DATE_INIT, buildDateInitFromInfoBot(infoBot, 1));
                return trans;
            }
        }

        if (avance == null) {
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIASREDIS, KEY_MENSAJE, "El bot no se encuentra " +
                    (isDescarga ? "descargando" : "subiendo") + " nada.");
        }
        Map<String, Object> ok = new HashMap<>();
        ok.put(KEY_ESTATUS, CODIGO_EXITO);
        ok.put(CADENA_PORCENTAJE, avance);
        ok.put(isDescarga ? CADENA_DESCARGADOS : DATOSCFDIXML_TOTAL, descarga != null ? descarga : 0);
        ok.put(CADENA_UBICACION, dia != null ? dia : 0);
        ok.put(KEY_DATE_INIT, buildDateInitFromInfoBot(infoBot, dia != null ? dia : 1));
        return ok;
    }

    private static String buildDateInitFromInfoBot(Map<String, Object> infoBot, int dia) {
        if (infoBot == null) return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        Integer y = infoBot.get(CADENA_YEAR) instanceof Integer ? (Integer) infoBot.get(CADENA_YEAR) : null;
        Integer m = infoBot.get(CADENA_MONTH) instanceof Integer ? (Integer) infoBot.get(CADENA_MONTH) : null;
        if (y == null) y = LocalDate.now().getYear();
        if (m == null) m = 1;
        int mes = Math.max(1, Math.min(12, m));
        int d = Math.max(1, Math.min(31, dia));
        try {
            return LocalDate.of(y, mes, d).format(DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (Exception e) {
            return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        }
    }

    private static Integer toInteger(Map<String, Object> map, String key) {
        if (map == null) return null;
        Object v = map.get(key);
        if (v == null) return null;
        if (v instanceof Integer) return (Integer) v;
        if (v instanceof Number) return ((Number) v).intValue();
        try {
            return Integer.parseInt(String.valueOf(v));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Se encarga de revisar que se pueda crear un bot.
     */
    @Override
    public Map<String, Object> validacionesBot() {
        String rfc = TenantContext.getCurrentRfc();
        String key = String.format(CONCATENACIONCONARROBA_2_VALORES, rfc, TenantContext.getCurrentUser());
        logger.log(Level.INFO, String.format("Errores de proceso: %s", procesosErrores));

        if(rfc.equals(CADENA_GENERAL)){ // Cuando la BD en uso es 'BD_GENERAL'
            return Map.of(KEY_ESTATUS, CODIGO_SNFORMATO, KEY_ERROR, "Debes seleccionar una empresa valida.");
        }


        if(procesosErrores.get(key) != null){ // Por algún motivo no ha revisado el error que genero el ultimo bot que creó.
            return Map.of(KEY_ESTATUS, CODIGO_MULTIESTADO, KEY_ERROR, "Hay un mensaje de error sin consultar.\n Por favor recarga la pagina");
        }

        if(resultadosHilos.get(key) != null){ // Por algún motivo no ha revisado los resultados que genero el ultimo bot que creó.
           return Map.of(KEY_ESTATUS, CODIGO_MULTIESTADO, KEY_ERROR, "Existen resultados sin consultar. \n Por favor recarga la pagina");
        }

        if(sessionServ.isBotLoggedIn(rfc)){ // La empresa actual ya esta ejecutando un bot.
            Map<String, Object> info = sessionServ.getInfoBot(rfc);
            String error = "Su empresa ya se encuentra usando un bot en el periodo <strong>%s</strong> y ejercicio <strong>%s</strong>.";
            String mes = obtenerNombreMes((Integer) info.get(CADENA_MONTH));
            String year = info.get(CADENA_YEAR).toString();
            return Map.of(KEY_ESTATUS, CODIGO_MULTIESTADO, KEY_ERROR, String.format(error, mes, year));
        }

        if((procesosActivos.size() + hilosActivos.size()) >= LIMITE_BOTS){ // El limite de bots que soporta el sistema ya se alcanzo.
            return Map.of(KEY_ESTATUS, CODIGO_MULTIESTADO, KEY_ERROR, "Se ha alcanzado el limite de bots activos.");
        }

        return Map.of(KEY_ESTATUS, CODIGO_EXITO); // Se puede crear un nuevo bot.
    }

    /**
     * Se encarga de crear el BOT que se conecta al Portal del SAT y descarga en automático CFDIs
     * que cumplan los parámetros dados.
     * @param rutaCert Ubicación del archivo .cer del solicitante en el servidor.
     * @param rutaKey Ubicación del archivo .key del solicitante en el servidor.
     * @param solicitud Contiene los parámetros recibidos por parte del usuario.
     */
    @Override
    public Map<String, Object> botPortalSAT(String rutaCert, String rutaKey, SolicitudCrearBotDTO solicitud) {
        Map<String, Object> body = new HashMap<>();
        String botId = UUID.randomUUID().toString();
        String correoActual = TenantContext.getCurrentUser();
        String rfc = solicitud.getRfc();
        String keyProceso = String.format(CONCATENACIONCONARROBA_2_VALORES, botId, correoActual);
        String key = String.format(CONCATENACIONCONARROBA_2_VALORES, rfc, correoActual);

        String isMesCompleto = String.valueOf(verificarRango(solicitud.getYear(), solicitud.getMonth(),
                solicitud.getDiaInicio(), solicitud.getDiaFin()));

        body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);

        if (botSatApiUrl != null && !botSatApiUrl.isBlank()) {
            try {
                sessionServ.registerBot(rfc, botId, solicitud.getMonth(), solicitud.getYear());
                crearHiloAsincronoViaApi(solicitud, botId, key, keyProceso, rutaCert, rutaKey);
                body.put(KEY_ESTATUS, CODIGO_EXITO);
                body.put(KEY_DATE_INIT, buildDateInit(solicitud.getYear(), solicitud.getMonth(), solicitud.getDiaInicio()));
            } catch (Exception e) {
                procesosErrores.put(key, String.format(CONCATENACIONCONARROBA_2_VALORES, botId, MENSAJE_ERROR_CREARBOT));
                logger.log(Level.SEVERE, String.format(LOGGER_ERROR_NOCONTROLADOBOT, botId, e.getMessage()), e);
            }
            return body;
        }

        try (InputStream inputStream = ConexionSATImpl.class.getClassLoader()
                .getResourceAsStream(RUTA_JSBOT + File.separator + RUTA_JSBOT_DESCARGA)) {

            File tempScript = File.createTempFile(CADENA_JSTEMP, EXTENSION_JS);
            Files.copy(inputStream, tempScript.toPath(), StandardCopyOption.REPLACE_EXISTING);
            tempScript.deleteOnExit();

            String rutaCom = FilesPath.controlDeCarpetaDescargaMasiva(rfc, false);
            String rfcActual = TenantContext.getCurrentRfc();

            ProcessBuilder processBuilder = new ProcessBuilder(
                    CADENA_NODE, tempScript.getAbsolutePath(),
                    rutaCert, rutaKey, solicitud.getPassword(), solicitud.getYear(), solicitud.getMonth(),
                    solicitud.getDiaInicio(), solicitud.getDiaFin(), rutaCom, botId, isMesCompleto, rfcActual);

            processBuilder.environment().put(KEY_NODEPATH, RUTA_LIBRERIAS_NODE);
            processBuilder.directory(new File(RUTA_PROYECTO));

            sessionServ.registerBot(rfc, botId, solicitud.getMonth(), solicitud.getYear());

            Process process = processBuilder.start();

            procesosActivos.put(keyProceso, process);
            crearHiloAsincrono(solicitud, process, botId);

            body.put(KEY_ESTATUS, CODIGO_EXITO);
            body.put(KEY_DATE_INIT, buildDateInit(solicitud.getYear(), solicitud.getMonth(), solicitud.getDiaInicio()));
        } catch (Exception e) {
            procesosActivos.remove(keyProceso);
            procesosErrores.put(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
                    botId, MENSAJE_ERROR_CREARBOT));
            logger.log(Level.SEVERE, String.format(LOGGER_ERROR_NOCONTROLADOBOT, botId, e.getMessage()), e);
        }
        return body;
    }

    /**
     * Construye una fecha en formato ISO (yyyy-MM-dd) para que el front (DatePipe) no reciba Invalid Date.
     */
    private static String buildDateInit(String year, String month, String dia) {
        try {
            int y = year != null && !year.isBlank() ? Integer.parseInt(year.trim()) : LocalDate.now().getYear();
            int m = month != null && !month.isBlank() ? Integer.parseInt(month.trim()) : 1;
            int d = dia != null && !dia.isBlank() ? Integer.parseInt(dia.trim()) : 1;
            m = Math.max(1, Math.min(12, m));
            d = Math.max(1, Math.min(31, d));
            return LocalDate.of(y, m, d).format(DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (NumberFormatException e) {
            return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        }
    }

    /**
     * Hilo asíncrono cuando el bot se usa vía API HTTP: llama al servicio bot-sat, lee el stream NDJSON
     * y actualiza Redis igual que con el proceso local.
     */
    private void crearHiloAsincronoViaApi(SolicitudCrearBotDTO solicitud, String botId, String key,
                                          String keyProceso, String rutaCert, String rutaKey) {
        String correoActual = TenantContext.getCurrentUser();
        String rfc = solicitud.getRfc();

        executorService.submit(() -> {
            try {
                TenantContext.setTenantContext(correoActual, rfc);
                manejarProcesoViaApi(solicitud, botId, rutaCert, rutaKey);

                Map<String, Object> avance = sessionServ.getAvanceDescargaBot(botId);
                if (avance != null && Integer.valueOf(100).equals(avance.get(CADENA_PORCENTAJE))) {
                    sessionServ.registerSubidaBot(1, 0,
                            (Integer) avance.get(CADENA_DESCARGADOS), botId);
                    iniciarSubidaBot(rfc, solicitud.getMonth(), solicitud.getYear(), botId);
                }
            } catch (IOException e) {
                sessionServ.eliminarRegistrosBot(rfc, botId);
                procesosErrores.put(key, String.format(CONCATENACIONCONARROBA_2_VALORES, botId, e.getMessage()));
                logger.log(Level.SEVERE, String.format(LOGGER_ERROR_IOBOT, botId, e.getMessage()), e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                sessionServ.eliminarRegistrosBot(rfc, botId);
                procesosErrores.put(key, String.format(CONCATENACIONCONARROBA_2_VALORES, botId, e.getMessage()));
                logger.log(Level.WARNING, String.format(LOGGER_ERROR_INTERRUPCIONBOT, botId, e.getMessage()), e);
            } catch (Exception e) {
                sessionServ.eliminarRegistrosBot(rfc, botId);
                procesosErrores.put(key, String.format(CONCATENACIONCONARROBA_2_VALORES, botId, e.getMessage()));
                logger.log(Level.SEVERE, String.format(LOGGER_ERROR_NOCONTROLADOBOT, botId, e.getMessage()), e);
            } finally {
                TenantContext.clear();
            }
        });
    }

    /**
     * Llama al API del bot-sat, lee la respuesta en streaming (NDJSON) y actualiza Redis con el avance.
     */
    private void manejarProcesoViaApi(SolicitudCrearBotDTO solicitud, String botId, String rutaCert, String rutaKey)
            throws IOException, InterruptedException {
        String rfc = solicitud.getRfc();
        String baseUrl = botSatApiUrl.replaceAll("/$", "");
        String downloadPathRel = rfc + File.separator + CADENA_NOMBRE_CARPETACFDI;

        byte[] certBytes = Files.readAllBytes(Paths.get(rutaCert));
        byte[] keyBytes = Files.readAllBytes(Paths.get(rutaKey));
        String certBase64 = Base64.getEncoder().encodeToString(certBytes);
        String keyBase64 = Base64.getEncoder().encodeToString(keyBytes);

        String jsonBody = new JSONObject()
                .put("certBase64", certBase64)
                .put("keyBase64", keyBase64)
                .put("passwordFiel", solicitud.getPassword())
                .put("year", solicitud.getYear())
                .put("month", solicitud.getMonth())
                .put("diaInicio", solicitud.getDiaInicio())
                .put("diaFin", solicitud.getDiaFin())
                .put("downloadPath", downloadPathRel.replace(File.separator, "/"))
                .put("botId", botId)
                .put("todoElMes", String.valueOf(verificarRango(solicitud.getYear(), solicitud.getMonth(),
                        solicitud.getDiaInicio(), solicitud.getDiaFin())))
                .put("rfc", rfc)
                .toString();

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/sat/descargar"))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofHours(2))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());

        if (response.statusCode() != 200) {
            try (InputStream err = response.body()) {
                String errBody = new String(err.readAllBytes(), StandardCharsets.UTF_8);
                throw new IOException("Bot SAT API respondió " + response.statusCode() + ": " + errBody);
            }
        }

        sessionServ.registerDescargaBot(3, Integer.parseInt(solicitud.getDiaInicio()), 0, botId);

        int totalElementos = 1;
        int nLinea = 1;
        int diasTotales = Integer.parseInt(solicitud.getDiaFin()) - Integer.parseInt(solicitud.getDiaInicio()) + 1;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(response.body(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                logger.info(line);
                try {
                    JSONObject jsnObj = new JSONObject(line);
                    sessionServ.registerBot(rfc, botId, solicitud.getMonth(), solicitud.getYear());
                    if (nLinea == 1) {
                        totalElementos = calcularTotalElementos(jsnObj, solicitud.getDiaInicio(), solicitud.getDiaFin());
                    }
                    int porcentaje = (int) Math.round((nLinea * 100.0) / totalElementos);
                    int ubicacion;
                    if (jsnObj.getInt(CADENA_ISFORDAY) == 1) {
                        ubicacion = jsnObj.getInt(CADENA_DIAORPAG);
                    } else {
                        ubicacion = jsnObj.getInt(CADENA_TOTALPAG) == 0
                                ? diasTotales
                                : (int) Math.round((double) jsnObj.getInt(CADENA_DIAORPAG)
                                        / jsnObj.getInt(CADENA_TOTALPAG) * diasTotales);
                        ubicacion = Math.max(1, ubicacion);
                    }
                    sessionServ.registerDescargaBot(porcentaje, ubicacion, jsnObj.getInt(CADENA_DESCARGADOS), botId);
                    nLinea++;
                } catch (Exception e) {
                    throw new IOException(e.getMessage());
                }
            }
        }
    }

    /**
     * Se encarga de crear un hilo para el manejo del proceso del bot de manera asincrona a la solicitud inicial.
     * @param solicitud Parametros recibidos.
     * @param process Proceso donde se esta ejecutando el bot en cuestión.
     * @param botId Identificador del bot dueño del proceso.
     */
    private void crearHiloAsincrono(SolicitudCrearBotDTO solicitud, Process process, String botId) {
        String correoActual = TenantContext.getCurrentUser();
        String rfc = solicitud.getRfc();
        String key = String.format(CONCATENACIONCONARROBA_2_VALORES, rfc, correoActual);
        String keyProceso = String.format(CONCATENACIONCONARROBA_2_VALORES, botId, correoActual);

        // Usamos submit para enviar el trabajo al executorService
        executorService.submit(() -> {
            try {
                TenantContext.setTenantContext(correoActual, rfc);
                manejarProceso(solicitud, process, botId, key, keyProceso);

                // Revisamos si el avance es del 100% y registramos la subida del bot
                if ((Integer) sessionServ.getAvanceDescargaBot(botId).get(CADENA_PORCENTAJE) == 100) {
                    sessionServ.registerSubidaBot(1, 0,
                            (Integer) sessionServ.getAvanceDescargaBot(botId).get(CADENA_DESCARGADOS), botId);
                    iniciarSubidaBot(rfc, solicitud.getMonth(), solicitud.getYear(), botId);
                }

            } catch (IOException e) {
                // Manejo de error en el proceso de entrada/salida
                procesosActivos.remove(keyProceso);
                procesosErrores.put(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
                        botId, MENSAJE_ERROR_BOT));
                logger.log(Level.SEVERE, String.format(LOGGER_ERROR_IOBOT, botId, e.getMessage()), e);

            } catch (InterruptedException e) {
                // Manejo de interrupciones del hilo
                Thread.currentThread().interrupt(); // Marcamos el hilo como interrumpido
                procesosActivos.remove(keyProceso);
                procesosErrores.put(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
                        botId, /*MENSAJE_ERROR_BOT+ ": " + */e.getMessage()));
                logger.log(Level.WARNING, String.format(LOGGER_ERROR_INTERRUPCIONBOT, botId, e.getMessage()), e);

            } catch (Exception e) {
                // Manejo de excepciones
                procesosActivos.remove(keyProceso);
                procesosErrores.put(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
                        botId, MENSAJE_ERROR_BOT));
                logger.log(Level.SEVERE, String.format(LOGGER_ERROR_NOCONTROLADOBOT, botId, e.getMessage()), e);
            } finally {
                TenantContext.clear();
            }
        });
    }

    /**
     * Se encarga de terminar la segunda fase de usar el bot del PortalSAT, siendo que sube los archivos a la BD y a su
     *  carpeta respectiva.
     * @param rfc RFC de la empresa solicitante.
     * @param month Número del 1 al 12 respectivo al mes seleccionado.
     * @param year Año al que pertenecen los CFDIs.
     * @param botId Identificador del bot de la descarga que se reutiliza para la subida.
     */
    private void iniciarSubidaBot(String rfc, String month, String year, String botId) {
        String rutaCFDIsSAT = (botSatDownloadPathBase != null && !botSatDownloadPathBase.isBlank())
                ? FilesPath.pathGenerator(botSatDownloadPathBase, rfc, CADENA_NOMBRE_CARPETACFDI)
                : FilesPath.controlDeCarpetaDescargaMasiva(rfc, true);
        File carpeta = new File(rutaCFDIsSAT.replace("//", "/"));
        List<File> cfdisDescargados = obtenerArchivosDesdeCarpeta(carpeta);

        SolicitudCrearBotDTO solicitud = new SolicitudCrearBotDTO(month, year, rfc);

        cfdiServ.subirMultiplesCFDIs(null, cfdisDescargados, solicitud, botId);
    }

    /**
     * Extrae los archivos descargados por medio del bot del PortalDelSat.
     * @param carpeta Ubicación de la carpeta.
     */
    private List<File> obtenerArchivosDesdeCarpeta(File carpeta) {
        List<File> archivos = new ArrayList<>();

        if (carpeta.exists() && carpeta.isDirectory()) {
            File[] contenidos = carpeta.listFiles();
            if (contenidos != null) {
                for (File archivo : contenidos) {
                    if (archivo.isDirectory()) {
                        archivos.addAll(obtenerArchivosDesdeCarpeta(archivo));
                    } else {
                        archivos.add(archivo);
                    }
                }
            }
        }

        return archivos;
    }

    /**
     * Como su nombre lo indica se encarga de llevar el control del proceso, del mismo modo crea los lectores de las
     *  respuestas que recibimos del bot.
     */
    private void manejarProceso(SolicitudCrearBotDTO solicitud, Process process, String botId, String key,
                                String keyProceso) throws
            IOException, InterruptedException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
             BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {

            // Registro inicial de la descarga en el bot
            sessionServ.registerDescargaBot(3, Integer.parseInt(solicitud.getDiaInicio()), 0, botId);

            // Lectura de salida y errores del proceso
            leerSalidaProceso(reader, solicitud, botId);
            leerErroresProceso(errorReader, botId, key, keyProceso);

            // Esperar a que el proceso termine y obtener el código de salida
            int exitCode = process.waitFor();

            // Si el código de salida es diferente a 0, indicar un error
            if (exitCode == 1) {
                logger.log(Level.INFO, String.format("Bot cancelado, exitCode %s", exitCode));
            }

            // Si el código de salida es diferente a 0, indicar un error
            if (exitCode != 0 && exitCode != 1) {
                logger.log(Level.SEVERE, LOGGER_ERROR_NOCONTROLADOBOT, exitCode);
                throw new InterruptedException("Error inesperado. Inténtelo nuevamente.");
            }

        } finally {
            // Nos aseguramos de eliminar el proceso de los procesos activos, incluso si hubo una excepción
            procesosActivos.remove(keyProceso);
        }
    }

    /**
     * Se encarga de revisar las respuestas que recibimos del bot para poder llevar un control del avance del proceso.
     */
    private void leerSalidaProceso(BufferedReader reader, SolicitudCrearBotDTO solicitud, String botId)
            throws IOException {
        String line;
        int totalElementos = 1;
        int nLinea = 1;
        int porcentaje;
        int ubicacion;
        int diasTotales = Integer.parseInt(solicitud.getDiaFin()) - Integer.parseInt(solicitud.getDiaInicio()) + 1;
        String rfc = solicitud.getRfc();

        // Leer cada línea de la salida del bot
        while ((line = reader.readLine()) != null) {
            logger.info(line);
            try {
                JSONObject jsnObj = new JSONObject(line);

                // Log con más contexto sobre el bot y el RFC
                logger.log(Level.INFO,
                        "Actualización del Bot (RFC: {0}, Bot ID: {1}): {2}",
                        new Object[]{rfc.toUpperCase(), botId, line});

                // Registrar avance en el proceso del bot
                sessionServ.registerBot(rfc, botId, solicitud.getMonth(), solicitud.getYear());

                // Solo calcular el total de elementos en la primera línea
                if (nLinea == 1) {
                    totalElementos = calcularTotalElementos(jsnObj, solicitud.getDiaInicio(), solicitud.getDiaFin());
                }

                // Calcular porcentaje de avance basado en las líneas procesadas
                porcentaje = (int) Math.round((nLinea * 100.0) / totalElementos);

                // Determinar la ubicación del día o el porcentaje de descarga
                if (jsnObj.getInt(CADENA_ISFORDAY) == 1) {
                    ubicacion = jsnObj.getInt(CADENA_DIAORPAG);
                } else {
                    ubicacion = jsnObj.getInt(CADENA_TOTALPAG) == 0 ?
                            diasTotales :
                            (int) Math.round((double) jsnObj.getInt(CADENA_DIAORPAG) /
                                    jsnObj.getInt(CADENA_TOTALPAG) * diasTotales);
                    ubicacion = Math.max(1, ubicacion); // Evitar valores negativos o cero
                }

                // Registrar el progreso del bot en términos de porcentaje y ubicación
                sessionServ.registerDescargaBot(porcentaje, ubicacion, jsnObj.getInt(CADENA_DESCARGADOS), botId);

                // Incrementar el número de línea procesada
                nLinea++;
            } catch (Exception e) {
               throw new IOException(e.getMessage());
            }
        }
    }

    /**
     * En caso de que exista una respuesta de un warning o error, lo manejamos aqui.
     * Solo nos interesa la primera línea del error, que es donde devuelve la causa del error específico.
     */
    private void leerErroresProceso(BufferedReader errorReader, String botId, String key, String keyProceso) throws IOException, InterruptedException {
        //cambio para poder leer los errores del archivo js para leerlos con el reader
        StringBuilder errorBuilder = new StringBuilder();
        String line;
        while ((line = errorReader.readLine()) != null) {
            logger.severe(line);

            if (line.startsWith("$")
                    || line.contains("$$$")
                    || line.toLowerCase().contains("execution context was destroyed")
                    || line.toLowerCase().contains("protocol error")
                    || line.toLowerCase().contains("protocoltimeout")
                        ) {

                errorBuilder = new StringBuilder(MENSAJE_ERROR_ERRORGENERAL);
                break;
            }else if(line.startsWith("Debugger listening")){
                break;
            }
            else {
                errorBuilder.append(line);
            }
        }
        if (!errorBuilder.isEmpty()) {

            procesosErrores.put(key, String.format("%s @ %s", botId, errorBuilder));
            sessionServ.registerDescargaBot(-1, 0, 0, botId);
            procesosActivos.remove(keyProceso);
            throw new InterruptedException(errorBuilder.toString());
        }
    }

    /**
     * Dependiendo de si el bot esta trabajando con la consulta por dia o por pagina determinaremos la cantidad
     *  de respuestas que esperamos obtener del bot para determinar el porcentaje de cada una.
     */
    private int calcularTotalElementos(JSONObject jsnObj, String diaInicio, String diaFin) {
        if (jsnObj.getInt(CADENA_ISFORDAY) == 1) {
            return (Integer.parseInt(diaFin) - Integer.parseInt(diaInicio)) + 1;
        } else {
            return jsnObj.getInt(CADENA_TOTALPAG) + 1;
        }
    }

    /**
     * Verificamos si los días de inicio y fin cubren el mes completo del año seleccionado.
     * @param selectedYear Año recibido con formato de 4 digitos.
     * @param selectedMonth Mes recibido en 1 o 2 digitos.
     * @param diaInicio Dia inicial recibido en formato de 1 o 2 digitos.
     * @param diaFin Dia final recibido en formato de 1 o 2 digitos.
     */
    private static boolean verificarRango(String selectedYear, String selectedMonth, String diaInicio, String diaFin) {
        // Normalizar la entrada de mes y días para tener 2 dígitos
        selectedMonth = String.format(TEXTO_DOBLECIFRA, Integer.parseInt(selectedMonth));
        diaInicio = String.format(TEXTO_DOBLECIFRA, Integer.parseInt(diaInicio));
        diaFin = String.format(TEXTO_DOBLECIFRA, Integer.parseInt(diaFin));

        // Crear las fechas de inicio y fin con el año y mes seleccionados
        String fechaInicioStr = selectedYear + CARACTER_GUION + selectedMonth + CARACTER_GUION + diaInicio;
        String fechaFinStr = selectedYear + CARACTER_GUION + selectedMonth + CARACTER_GUION + diaFin;

        // Parsear las fechas a objetos LocalDate
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(FECHA_ISO8601);
        LocalDate fechaInicio = LocalDate.parse(fechaInicioStr, formatter);
        LocalDate fechaFin = LocalDate.parse(fechaFinStr, formatter);

        // Obtener el primer y último día del mes
        LocalDate primerDiaMes = LocalDate.of(Integer.parseInt(selectedYear), Integer.parseInt(selectedMonth), 1);
        LocalDate ultimoDiaMes = primerDiaMes.withDayOfMonth(primerDiaMes.lengthOfMonth());

        // Verificar si el rango de fechas abarca el mes completo.
        return fechaInicio.isEqual(primerDiaMes) && fechaFin.isEqual(ultimoDiaMes);
    }

    /**
     * Encargado de detener al bot (en caso de existir) perteneciente a la empresa seleccionada.
     */
    @Override
    public Map<String, Object> detenerBot() {

        String rfc = TenantContext.getCurrentRfc();
        Map<String, Object> botInfo = sessionServ.getInfoBot(rfc);
        if(botInfo.isEmpty()){
            return Map.of(KEY_MENSAJE, MENSAJE_ERROR_EXISTENCIABOT,
                    KEY_ESTATUS, CODIGO_SNCOINCIDENCIASREDIS);
        }

        String id = botInfo.get(CADENA_IDBOT).toString();
        String correoActual = TenantContext.getCurrentUser();
        String keyProceso = String.format(CONCATENACIONCONARROBA_2_VALORES, id, correoActual);
        if(!procesosActivos.containsKey(keyProceso)){
            logger.log(Level.INFO, LOGGER_ERROR_DETENERBOTNOPROPIO,
                    new Object[]{correoActual, id});
            return Map.of(KEY_MENSAJE, MENSAJE_ERROR_DETENERBOTNOPROPIETARIO,
                    KEY_ESTATUS, CODIGO_VACIO);
        }

        Process proceso = procesosActivos.remove(keyProceso);

        if (proceso != null) {
            try {
                Integer descargados = (Integer) sessionServ.getAvanceDescargaBot(id).get(CADENA_DESCARGADOS);
                sessionServ.eliminarBotDescarga(rfc, null);
                procesosErrores.remove(keyProceso);
                proceso.destroy();
                if (!proceso.waitFor(3, TimeUnit.SECONDS)) { // Esperar hasta 3 segundos
                    proceso.destroyForcibly(); // Forzar si no se detuvo
                    proceso.waitFor(3, TimeUnit.SECONDS);
                }

                String botId = String.valueOf(botInfo.get("idBot"));
                sessionServ.registerSubidaBot(1, 0, descargados, botId);
                iniciarSubidaBot(rfc, String.valueOf(botInfo.get("month")),
                        String.valueOf(botInfo.get("year")), botId);

                return Map.of(KEY_MENSAJE, "El bot (" + id + ") ha sido detenido correctamente.",
                        KEY_ESTATUS, CODIGO_EXITO);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // Restablecer la interrupción
                logger.log(Level.SEVERE, String.format("No se pudo detener el bot %s: %s", id, e.getMessage()));
                return Map.of(KEY_MENSAJE, "Error al detener el bot: " + e.getMessage(),
                        KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            }
        } else {
            return Map.of(KEY_MENSAJE, MENSAJE_ERROR_EXISTENCIABOT,
                    KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
        }
    }

    /**
     * Extensión de hilosActivos para crear hilos desde otras clases.
     * @param key Cifrado de idBot@correo para identificar al hilo.
     */
    public static void setHilo(String key, Future<?> hilo){
        hilosActivos.put(key, hilo);
    }

    /**
     * Extensión de hilosActivos para registrar el resultado de un hilo.
     * @param key Cifrado de rfc@correo para identificar al hilo.
     */
    public static void setResultado(String key, Map<String,Object> resultado){
        resultadosHilos.put(key, resultado);
    }

    /**
     * Extensión de hilosActivos para detener y eliminar hilos desde otras clases.
     */
    @Override
    public Map<String, Object> detenerHiloPorId(){
        String rfc = TenantContext.getCurrentRfc();
        Map<String, Object> info = sessionServ.getInfoBot(rfc);

        if(info.isEmpty()){
            return Map.of(KEY_MENSAJE, MENSAJE_ERROR_EXISTENCIABOT,
                    KEY_ESTATUS, CODIGO_SNCOINCIDENCIASREDIS);
        }

        String idBot = info.get(CADENA_IDBOT).toString();
        String solicitante = TenantContext.getCurrentUser();
        String keyHilo = String.format(CONCATENACIONCONARROBA_2_VALORES, idBot, solicitante);

        if(!hilosActivos.containsKey(keyHilo)){
            logger.log(Level.INFO, LOGGER_ERROR_DETENERBOTNOPROPIO,
                    new Object[]{solicitante, idBot});
            return Map.of(KEY_MENSAJE, MENSAJE_ERROR_DETENERBOTNOPROPIETARIO,
                    KEY_ESTATUS, CODIGO_VACIO);
        }

        Future<?> tarea = hilosActivos.get(keyHilo);

        if (tarea != null && !tarea.isDone()) {
            tarea.cancel(true);
            eliminarHiloPorId(keyHilo);
            sessionServ.eliminarRegistrosBot(rfc, null);
            logger.log(Level.INFO, "El bot ha sido detenido correctamente.");
            return Map.of(KEY_MENSAJE, "El bot (" + idBot + ") ha sido detenido correctamente.",
                    KEY_ESTATUS, CODIGO_EXITO);
        } else {
            return Map.of(KEY_MENSAJE, MENSAJE_ERROR_EXISTENCIABOT,
                    KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
        }
    }

    /**
     * Extensión de hilosActivos para eliminar hilos desde otras clases.
     * @param key Cifrado de idBot@correo para identificar al hilo.
     */
    public static void eliminarHiloPorId(String key){
            hilosActivos.remove(key);
    }

    /**
     * Extensión de procesosErrores para ser usado en otras clases.
     * @param key Cifrado de rfc@correo para identificar a quien le pertenece el error.
     * @param mensaje Mensaje cifrado idBot@Mensaje para identificar al bot que mando el error.
     */
    public static void setErrorDeProceso (String key, String mensaje){
        procesosErrores.put(key, mensaje);
    }

    /**
     * Extensión de resultadosHilos para ser usado en otras clases.
     * @param key Cifrado de rfc@correo para identificar a quien le pertenece el error.
     */
    public static void eliminarResultado(String key){
        resultadosHilos.remove(key);
    }





    //    /**
//     * Obtenemos el token del SAT por medio de nuestras credenciales
//     * @param certificado Certificado ya desencriptado,
//     * @param llave Llave desencriptada.
//     */
//    @Override
//    public String obtenerToken(String certificado, PrivateKey llave) {
//        Autenticacion service = new Autenticacion();
//        IAutenticacion port = service.getBasicHttpBindingIAutenticacion();
//        BindingProvider bindingProvider = (BindingProvider) port;
//        List<Handler> handlerChain = new ArrayList<>();
//        handlerChain.add(new WSSecurityHandler(certificado, llave));
//        bindingProvider.getBinding().setHandlerChain(handlerChain);
//
//        // Llamar al WS del SAT
//        return "WRAP access_token=\"" + port.autentica() + "\"";
//    }

//    /**
//     * Obtenemos el identificador de la solicitud que se realiza para luego proceder a su consulta y/o descarga.
//     * @param certificado Certificado del solicitante.
//     * @param llave Llave Privada del solicitante.
//     * @param inicio Fecha desde la que se consultaran los CFDIs.
//     * @param fin Fecha hasta la que se consultaran los CFDIs.
//     * @param token Token generado.
//     * @param rfc RFC del solicitante.
//     * @return Identificador de la solicitud.
//     */
//    @Override
//    public Map<String, Object> hacerSolicitud(X509Certificate certificado, PrivateKey llave, LocalDate inicio,
//                                              LocalDate fin, String token, String rfc)
//            throws Exception {
//        // Crear la instancia del servicio y el puerto
//        SolicitaDescargaService service = new SolicitaDescargaService();
//        ISolicitaDescargaService port = service.getBasicHttpBindingISolicitaDescargaService();
//
//        BindingProvider bindingProvider = (BindingProvider) port;
//
//        // Crear mapa para headers HTTP personalizados
//        Map<String, List<String>> httpHeaders = new HashMap<>();
//        httpHeaders.put("Authorization", Collections.singletonList(token));  // Agregar el token
//        httpHeaders.put("User-Agent", Collections.singletonList("MiClienteSOAP/1.0"));  // Cambiar el User-Agent
//        httpHeaders.put("Host", Collections.singletonList("cfdidescargamasivasolicitud.clouda.sat.gob.mx"));
//        httpHeaders.put("Connection", Collections.singletonList("keep-alive"));
//        httpHeaders.put("Accept-Encoding", Collections.singletonList("gzip, deflate"));
//
//        bindingProvider.getRequestContext().put(MessageContext.HTTP_REQUEST_HEADERS, httpHeaders);
//
//        // Crear la solicitud
//        SolicitudDescargaMasivaTercero solicitud = new SolicitudDescargaMasivaTercero();
//
//        Solicitud.armarSolicitud(certificado, llave, inicio, fin, rfc, solicitud);
//
//        // Llamar al servicio web y obtener la respuesta
//        RespuestaSolicitudDescMasTercero response = port.solicitaDescarga(solicitud);
//
//        // Procesar la respuesta
//        return Map.of(
//                "Estatus", response.getCodEstatus(),
//                "Mensaje", response.getMensaje(),
//                "IdSolicitud", response.getIdSolicitud() == null ? "null" : response.getIdSolicitud()
//        );
//    }

//    /**
//     * Se encarga de mandar la solicitud de verificación al SAT.
//     * @param certificado Certificado del solicitante.
//     * @param llave Llave Privada del solicitante.
//     * @param idSolicitud Identificadir de la solicitud a verificar.
//     * @param token Token generado.
//     * @param rfc RFC del solicitante.
//     */
//    @Override
//    public Map<String, Object> hacerVerificacion(X509Certificate certificado, PrivateKey llave, String idSolicitud,
//                                                 String token, String rfc) throws Exception {
//        VerificaSolicitudDescargaService service = new VerificaSolicitudDescargaService();
//        IVerificaSolicitudDescargaService port = service.getBasicHttpBindingIVerificaSolicitudDescargaService();
//
//        BindingProvider bindingProvider = (BindingProvider) port;
//        Map<String, List<String>> httpHeaders = new HashMap<>();
//        httpHeaders.put("Authorization", Collections.singletonList(token));
//        bindingProvider.getRequestContext().put(MessageContext.HTTP_REQUEST_HEADERS, httpHeaders);
//        VerificaSolicitudDescargaMasivaTercero verificacion = new VerificaSolicitudDescargaMasivaTercero();
//
//        Verificacion.armarVerificacion(certificado, llave, idSolicitud, rfc, verificacion);
//
//        RespuestaVerificaSolicitudDescMasTercero response = port.verificaSolicitudDescarga(verificacion);
//        return Map.of(
//                "Estatus", response.getCodEstatus() == null ? "null" : response.getCodEstatus(),
//                "Estado", response.getEstadoSolicitud(),
//                "CodigoEstado", response.getCodigoEstadoSolicitud() == null ? "null" : response.getCodigoEstadoSolicitud(),
//                "NumCFDIs", response.getNumeroCFDIs(),
//                "Mensaje", response.getMensaje() == null ? "null" : response.getMensaje(),
//                "IdsPaquetes", response.getIdsPaquetes()
//        );
//    }

//    /**
//     * Se encarga de descargar los CFDIs por medio de una solicitud SOAP de descarga hacía el SAT.
//     * @param certificado Certificado del solicitante.
//     * @param llave Llave Privada del solicitante.
//     * @param idPaquete Identificador del paquete a descargar.
//     * @param token Token generado.
//     * @param rfc RFC del solicitante.
//     */
//   @Override
//    public Map<String, Object> hacerDescarga(X509Certificate certificado, PrivateKey llave, String idPaquete, String token, String rfc) throws Exception {
//        Descarga descarga = new Descarga();
//
//        return descarga.generarSolicitudDescarga(certificado, llave, rfc, idPaquete, token);
//    }

}