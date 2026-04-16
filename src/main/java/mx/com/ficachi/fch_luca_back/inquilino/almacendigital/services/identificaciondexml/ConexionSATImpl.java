package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.SolicitudCrearBotDTO;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import java.util.concurrent.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Fechas.obtenerNombreMes;

@Service
public class ConexionSATImpl implements ConexionSAT{

    private final SessionService sessionServ;
    private final EmpresaRepository empresaRepo;
    private final CFDIService cfdiServ;


    private static final Map<String, Process> procesosActivos = new ConcurrentHashMap<>();
    private static final Map<String, Future<?>> hilosActivos = new ConcurrentHashMap<>();
    private static final Map<String, Map<String,Object>> resultadosHilos = new ConcurrentHashMap<>();
    private static final Map<String, String> procesosErrores = new ConcurrentHashMap<>();
    private static final int LIMITE_BOTS = 5;

    private final ExecutorService executorService = Executors.newCachedThreadPool();
    private String lastIdBot = "";

    Logger logger = Logger.getLogger(ConexionSATImpl.class.getName());
    private static final Map<String, String> ERRORES;

    static {
        Map<String, String> temp = new HashMap<>();
        temp.put("E-NoAcceso", "Error en el portal. Inténtelo nuevamente más tarde.");
        temp.put("E-In", "Error en el portal. Inténtelo nuevamente más tarde.");
        temp.put("E-Cert",
                "Error al cargar el archivo. Verifique que el archivo <strong>.cer</strong> o <strong>.key</strong> "
                        + "sea válido e inténtelo nuevamente.");
        temp.put("E-Rfc",
                "Las credenciales no corresponden al <strong>RFC</strong> registrado. Verifique e intentelo nuevamente.");
        temp.put("E-Portal", "Error en el portal. Inténtelo nuevamente.");
        temp.put("E-Sesion", "Se ha excedido el número de sesiones permitidas. Cierre otra sesion para continuar.");
        temp.put("E_Desc", "Se ha alcancado el límite de <strong>2,000</strong> descargas por día");
        temp.put("Certificado, clave privada o contraseña de clave privada inválidos, inténtelo nuevamente.",
                "Certificado, clave privada o contraseña de clave privada inválidos. Inténtelo nuevamente.");
        temp.put("E-credenciales",
                "Certificado, clave privada o contraseña de clave privada inválidos. Inténtelo nuevamente.");
        ERRORES = Collections.unmodifiableMap(temp);
    }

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
        if (rfc != null) {
            rfc = rfc.toUpperCase();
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
        if (rfc != null) {
            rfc = rfc.toUpperCase();
        }
        String tenantActual = "fch_luca_" + rfc;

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
            mensaje = getMessageError(mensajeCifrado.substring(firstAt + 1));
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
    public Map<String, Object> existeResultado(boolean resultsByEndProcess) {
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

        return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_RESULTADO, resultado,
                KEY_MENSAJE, resultsByEndProcess ? "<strong>El proceso ha finalizado con el siguiente resultado:</strong>" : "La descarga y procesamiento de los archivos se completaron en <strong>segundo " +
                        "plano</strong>, aun cuando la sesión fue interrumpida.");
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



        if(!sessionServ.isBotLoggedIn(rfc)){
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS, KEY_MENSAJE, "No existe un bot activo de tu empresa.");
        }

        String idBot = sessionServ.getInfoBot(rfc).get(CADENA_IDBOT).toString();
        lastIdBot = idBot;

        Integer avance = isDescarga ? (Integer) sessionServ.getAvanceDescargaBot(idBot).get(CADENA_PORCENTAJE) :
                (Integer) sessionServ.getAvanceSubidaBot(idBot).get(CADENA_PORCENTAJE);
        Integer descarga = isDescarga ? (Integer) sessionServ.getAvanceDescargaBot(idBot).get(CADENA_DESCARGADOS) :
                (Integer) sessionServ.getAvanceSubidaBot(idBot).get(DATOSCFDIXML_TOTAL);
        Integer dia = isDescarga ? (Integer) sessionServ.getAvanceDescargaBot(idBot).get(CADENA_UBICACION) :
                (Integer) sessionServ.getAvanceSubidaBot(idBot).get(CADENA_UBICACION);
        String error = isDescarga ? (String) sessionServ.getAvanceDescargaBot(idBot).get(CADENA_ERROR) :
                (String) sessionServ.getAvanceSubidaBot(idBot).get(CADENA_ERROR);

//        if(avance == null){
//            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIASREDIS, KEY_MENSAJE, "El bot no se encuentra " +
//                    (isDescarga ? "descargando" : "subiendo") + " nada.");
//        }
        return Map.of(KEY_ESTATUS, CODIGO_EXITO, CADENA_PORCENTAJE, avance, isDescarga ? CADENA_DESCARGADOS :
                DATOSCFDIXML_TOTAL, descarga, CADENA_UBICACION, dia, CADENA_ERROR, error == null ? "" : error);
    }

    /**
     * Se encarga de revisar que se pueda crear un bot.
     */
    @Override
    public Map<String, Object> validacionesBot(boolean isZIP) {
        String rfc = TenantContext.getCurrentRfc();
        String user = TenantContext.getCurrentUser();
        String key = String.format(CONCATENACIONCONARROBA_2_VALORES, rfc, user);
        logger.log(Level.INFO, String.format("Errores de proceso: %s", procesosErrores));

        if(rfc.equals(CADENA_GENERAL)){ // Cuando la BD en uso es 'BD_GENERAL'
            return Map.of(KEY_ESTATUS, CODIGO_SNFORMATO, KEY_ERROR, "Debes seleccionar una empresa valida.");
        }

        if(sessionServ.isBotLoggedIn(rfc)){ // La empresa actual ya esta ejecutando un bot.
            String error = "";
            if(sessionServ.isBotLoggedInCurrentUser(rfc)){
                if(isZIP){
                    error = "Ya existe una carga de archivos <strong>XML</strong> en proceso.<br>" +
                            "Espere a que finalice antes de intentar cargar otra carpeta <strong>ZIP</strong>.";
                } else {
                    error = "Ya existe una descarga de archivos <strong>XML</strong> en proceso, desde el <strong>portal del " +
                            "SAT</strong>. Espere a que finalice antes de iniciar una nueva descarga.";
                }
            } else {
                if(isZIP){
                    error = "Ya existe una carga de archivos <strong>XML</strong> en proceso para la empresa " +
                            "seleccionada, iniciada por otro usuario. " +
                            "Espere a que finalice antes de iniciar una nueva carga o descarga de " +
                            "archivos.";
                } else {
                    error = "Ya existe una descarga de archivos <strong>XML</strong> desde el <strong>portal del SAT</strong> en " +
                            "proceso para la empresa seleccionada, iniciada por otro usuario. <br><br>" +
                            "Espere a que finalice antes de iniciar una nueva descarga o carga de " +
                            "archivos.";
                }
            }

            Map<String, Object> info = sessionServ.getInfoBot(rfc);
            return Map.of(KEY_ESTATUS, CODIGO_MULTIESTADO, KEY_ERROR, String.format(error));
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

        String isMesCompleto = "false"; // El mes completo presenta fallas en busqueda por pagina, así que será por día

        body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);

        try (InputStream inputStream = ConexionSATImpl.class.getClassLoader()
                .getResourceAsStream(RUTA_JSBOT + File.separator + RUTA_JSBOT_DESCARGA)) {

            // Crear archivo temporal para el script
            File tempScript = File.createTempFile(CADENA_JSTEMP, EXTENSION_JS);
            Files.copy(inputStream, tempScript.toPath(), StandardCopyOption.REPLACE_EXISTING);
            tempScript.deleteOnExit();  // Marcar para eliminación automática

            // Ruta de trabajo
            String rutaCom = FilesPath.controlDeCarpetaDescargaMasiva(rfc, false);
            String rfcActual = TenantContext.getCurrentRfc();

            // Configurar el proceso
            ProcessBuilder processBuilder = new ProcessBuilder(
                    CADENA_NODE, tempScript.getAbsolutePath(),
                    rutaCert, rutaKey, solicitud.getPassword(), solicitud.getYear(), solicitud.getMonth(),
                    solicitud.getDiaInicio(), solicitud.getDiaFin(), rutaCom, botId, isMesCompleto, rfcActual);

            processBuilder.environment().put(KEY_NODEPATH, RUTA_LIBRERIAS_NODE);
            processBuilder.directory(new File(RUTA_PROYECTO)); // Ruta base

            // Registrar el bot y comenzar el proceso
            sessionServ.registerBot(rfc, botId, solicitud.getMonth(), solicitud.getYear());

            Process process = processBuilder.start();

            // Guardar el proceso y crear hilo para seguimiento
            procesosActivos.put(keyProceso, process);
            crearHiloAsincrono(solicitud, process, botId);

            // Resultado exitoso
            body.put(KEY_ESTATUS, CODIGO_EXITO);
        } catch (Exception e) {
            procesosActivos.remove(keyProceso);
            procesosErrores.put(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
                    botId, MENSAJE_ERROR_CREARBOT));
            logger.log(Level.SEVERE, String.format(LOGGER_ERROR_NOCONTROLADOBOT, botId, e.getMessage()), e);
        }
        return body;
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
                if ((Integer) sessionServ.getAvanceDescargaBot(botId).getOrDefault(CADENA_PORCENTAJE, 0) == 100) {
                    sessionServ.registerSubidaBot(1, 0,
                            (Integer) sessionServ.getAvanceDescargaBot(botId).get(CADENA_DESCARGADOS), botId);
                    iniciarSubidaBot(rfc, solicitud.getMonth(), solicitud.getYear(), botId);
                }

            } catch (IOException e) {
                // Manejo de error en el proceso de entrada/salida
                procesosActivos.remove(keyProceso);
//                procesosErrores.put(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
//                        botId, MENSAJE_ERROR_BOT));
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
//                procesosErrores.put(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
//                        botId, MENSAJE_ERROR_BOT));
                logger.log(Level.SEVERE, String.format(LOGGER_ERROR_NOCONTROLADOBOT, botId, e.getMessage()), e);
            } finally {
                TenantContext.clear();
            }
        });
    }

    /* Obtiene el mensaje de error del MAP */
    private String getMessageError(String error) {
        if (error == null || error.isBlank() || !ERRORES.containsKey(error)) {
            return ERRORES.get("E-In");
        }
        return ERRORES.get(error);
    }

    /* Obtiene el mensaje de error del MAP */
    private String getErrorSeguimiento(String error) {
        if (error == null || error.isBlank()) {
            return ERRORES.get("E-In");
        }

        if(!ERRORES.containsKey(error))
            return error;

        return ERRORES.get(error);
    }

    private String resolverMensajeError(String error) {
        if (error == null || error.isBlank()) {
            return ERRORES.get("E-In");
        }

        String errorNormalizado = error.trim();

        if (errorNormalizado.startsWith("{")) {
            try {
                JSONObject json = new JSONObject(errorNormalizado);
                String codigoError = json.optString("error", "").trim();
                if (!codigoError.isEmpty()) {
                    return getMessageError(codigoError);
                }
            } catch (Exception e) {
                logger.log(Level.WARNING, "No se pudo interpretar el error del bot como JSON: {0}", errorNormalizado);
            }
        }

        if (ERRORES.containsKey(errorNormalizado)) {
            return ERRORES.get(errorNormalizado);
        }

        return errorNormalizado;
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
        String rutaCFDIsSAT = FilesPath.controlDeCarpetaDescargaMasiva(rfc, true);
        File carpeta = new File(rutaCFDIsSAT);
        List<File> cfdisDescargados = obtenerArchivosDesdeCarpeta(carpeta);

        SolicitudCrearBotDTO solicitud = new SolicitudCrearBotDTO(month, year, rfc);

        cfdiServ.subirMultiplesCFDIs(null, cfdisDescargados, solicitud, botId);
    }

    /**
     * Extrae los archivos descargados por medio del bot del PortalDelSat.
     * @param carpeta Ubicación de la carpeta.
     */
    public List<File> obtenerArchivosDesdeCarpeta(File carpeta) {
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
            sessionServ.registerDescargaBot(0, Integer.parseInt(solicitud.getDiaInicio()) - 1, 0,
                    Integer.parseInt(solicitud.getDiaFin()), botId, "");

            // Lectura de salida y errores del proceso
            leerSalidaProceso(reader, solicitud, botId, key, keyProceso, Integer.parseInt(solicitud.getDiaFin()));
            leerErroresProceso(errorReader, botId, key, keyProceso, Integer.parseInt(solicitud.getDiaFin()));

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
    private void leerSalidaProceso(BufferedReader reader, SolicitudCrearBotDTO solicitud, String botId ,String key, String keyProceso,
                                   int diaFin)
            throws IOException {
        String line;
        int totalElementos = 1;
        int nLinea = 1;
        int porcentaje;
        int ubicacion;
        int diasTotales = Integer.parseInt(solicitud.getDiaFin()) - Integer.parseInt(solicitud.getDiaInicio()) + 1;
        String rfc = solicitud.getRfc();

        // Leer cada línea de la salida del bot
        while (reader != null && (line = reader.readLine()) != null) {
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

                // Calcular porcentaje de avance basado en las líneas procesadas
                int nDia = ((ubicacion + 1) - Integer.parseInt(solicitud.getDiaInicio()));
                porcentaje = (int) Math.round((nDia * 100.0) / totalElementos);

                String error = "";
                if(jsnObj.has("error") && !jsnObj.getString("error").isEmpty()) {
                    error = jsnObj.getString("error");
                }

                // Registrar el progreso del bot en términos de porcentaje y ubicación
                sessionServ.registerDescargaBot(porcentaje, ubicacion, jsnObj.getInt(CADENA_DESCARGADOS),
                        Integer.parseInt(solicitud.getDiaFin()), botId, error);

                if(!error.isEmpty()) {
                    error = getErrorSeguimiento(error);
                    procesosErrores.put(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
                            botId, error));
                    sessionServ.registerDescargaBot(-1, 0, 0, diaFin, botId, error);
                    procesosActivos.remove(keyProceso);
                    return;
                }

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
    private void leerErroresProceso(BufferedReader errorReader, String botId, String key, String keyProceso,
                                    int diaFin) throws IOException, InterruptedException {
        //cambio para poder leer los errores del archivo js para leerlos con el reader
//        StringBuilder errorBuilder = new StringBuilder();
//        String line;
//        while ((line = errorReader.readLine()) != null) {
//            logger.severe(line);
//
//            if (line.startsWith("$")
//                    || line.contains("$$$")
//                    || line.toLowerCase().contains("execution context was destroyed")
//                    || line.toLowerCase().contains("protocol error")
//                    || line.toLowerCase().contains("protocoltimeout")
//                        ) {
//
//                errorBuilder = new StringBuilder(line);
//                break;
//            }else if(line.startsWith("Debugger listening")){
//                break;
//            }
//            else {
//                errorBuilder = new StringBuilder(line);
//            }
//        }
//        if (!errorBuilder.isEmpty()) {
//            String error = resolverMensajeError(errorBuilder.toString());
//            procesosErrores.put(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
//                    botId, error));
//            sessionServ.registerDescargaBot(-1, 0, 0, diaFin, botId, error);
//            procesosActivos.remove(keyProceso);
//        }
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
//        if(botInfo.isEmpty()){
//            return Map.of(KEY_MENSAJE, MENSAJE_ERROR_EXISTENCIABOT,
//                    KEY_ESTATUS, CODIGO_SNCOINCIDENCIASREDIS);
//        }
//
        String id = botInfo.get(CADENA_IDBOT).toString();
        String correoActual = TenantContext.getCurrentUser();
        String keyProceso = String.format(CONCATENACIONCONARROBA_2_VALORES, id, correoActual);
//        if(!procesosActivos.containsKey(keyProceso)){
//            logger.log(Level.INFO, LOGGER_ERROR_DETENERBOTNOPROPIO,
//                    new Object[]{correoActual, id});
//            return Map.of(KEY_MENSAJE, MENSAJE_ERROR_DETENERBOTNOPROPIETARIO,
//                    KEY_ESTATUS, CODIGO_VACIO);
//        }

        Process proceso = procesosActivos.remove(keyProceso);

        String botId = String.valueOf(botInfo.get("idBot"));
        sessionServ.eliminarRegistrosBot(rfc, botId);

//        Integer descargados = (Integer) sessionServ.getAvanceDescargaBot(id).get(CADENA_DESCARGADOS);

        procesosErrores.remove(keyProceso);
        if(proceso != null) {
           proceso.destroy();
          try {
              if (!proceso.waitFor(3, TimeUnit.SECONDS)) { // Esperar hasta 3 segundos
                  proceso.destroyForcibly(); // Forzar si no se detuvo
                  proceso.waitFor(3, TimeUnit.SECONDS);
              }
          } catch (InterruptedException e) {
              Thread.currentThread().interrupt();
          }
        }

        return Map.of(KEY_MENSAJE, "El bot (" + id + ") ha sido detenido correctamente.",
                        KEY_ESTATUS, CODIGO_EXITO);

//        if (proceso != null) {
//            try {
//                Integer descargados = (Integer) sessionServ.getAvanceDescargaBot(id).get(CADENA_DESCARGADOS);
//                sessionServ.eliminarBotDescarga(rfc, null);
//                procesosErrores.remove(keyProceso);
//                proceso.destroy();
//                if (!proceso.waitFor(3, TimeUnit.SECONDS)) { // Esperar hasta 3 segundos
//                    proceso.destroyForcibly(); // Forzar si no se detuvo
//                    proceso.waitFor(3, TimeUnit.SECONDS);
//                }
//
//                sessionServ.registerSubidaBot(1, 0, descargados, botId);
//                iniciarSubidaBot(rfc, String.valueOf(botInfo.get("month")),
//                        String.valueOf(botInfo.get("year")), botId);
//
//                return Map.of(KEY_MENSAJE, "El bot (" + id + ") ha sido detenido correctamente.",
//                        KEY_ESTATUS, CODIGO_EXITO);
//            } catch (InterruptedException e) {
//                Thread.currentThread().interrupt(); // Restablecer la interrupción
//                logger.log(Level.SEVERE, String.format("No se pudo detener el bot %s: %s", id, e.getMessage()));
//                return Map.of(KEY_MENSAJE, "Error al detener el bot: " + e.getMessage(),
//                        KEY_ESTATUS, CODIGO_ERRORINESPERADO);
//            }
//        } else {
//            return Map.of(KEY_MENSAJE, MENSAJE_ERROR_EXISTENCIABOT,
//                    KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
//        }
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

    public byte[] downloadCFDIS(List<File> cfdis) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(baos, StandardCharsets.UTF_8)) {

            for (File file : cfdis) {
                zos.putNextEntry(new ZipEntry(file.getName()));
                Files.copy(file.toPath(), zos);
                zos.closeEntry();
            }

            zos.finish();
            return baos.toByteArray();

        } catch (Exception e) {
            logger.log(Level.SEVERE, "No fue posible generar el ZIP de CFDIS", e);
            throw new RuntimeException("No fue posible generar el ZIP", e);
        }
    }
}
