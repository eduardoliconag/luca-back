package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

//import com.sat.ws.auth.*;
//import com.sat.ws.check.*;
////import com.sat.ws.request.*;
//import jakarta.xml.ws.BindingProvider;
//import jakarta.xml.ws.handler.Handler;
//import jakarta.xml.ws.handler.MessageContext;
//import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.Descarga;
//import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.Solicitud;
//import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.Verificacion;
//import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.WSSecurityHandler;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import org.json.JSONObject;
import org.springframework.stereotype.Service;


import java.io.*;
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

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Fechas.obtenerNombreMes;

@Service
public class ConexionSATImpl implements ConexionSAT{

    private final SessionService sessionServ;
    private final EmpresaRepository empresaRepo;

    private static final Map<String, Process> procesosActivos = new ConcurrentHashMap<>();
    private static final Map<String, Future<?>> hilosActivos = new ConcurrentHashMap<>();
    private static final Map<String, Map<String,Object>> resultadosHilos = new ConcurrentHashMap<>();
    private static final Map<String, String> procesosErrores = new ConcurrentHashMap<>();
    private static final int limiteBots = 5;

    private final ExecutorService executorService = Executors.newCachedThreadPool();

    Logger logger = Logger.getLogger(ConexionSATImpl.class.getName());

    public ConexionSATImpl(SessionService sessionServ, EmpresaRepository empresaRepo) {
        this.sessionServ = sessionServ;
        this.empresaRepo = empresaRepo;
    }

    /**
     * Método para buscar credenciales (llave y certificado) de una empresa en el sistema.
     *  <li>0 - Ambos archivos encontrados.</li>
     *  <li>4 - Error o archivos no encontrados.</li>
     */
    @Override
    public Map<String, Object> buscarCredenciales() {
        // Inicialización de variables para almacenar la llave, el certificado y el estado
        String llave = CARACTER_VACIO;
        String cert = CARACTER_VACIO;
        int est;

        String rfc = TenantContext.getCurrentRfc();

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
            if (keyExists) {
                llave = keyPath.getFileName().toString();
            }

            // Si el certificado existe, obtiene solo el nombre del archivo
            if (cerExists) {
                cert = cerPath.getFileName().toString();
            }

            // Determina el estado basado en la existencia de los archivos
            if (keyExists && cerExists) {
                est = CODIGO_EXITO; // Ambos archivos encontrados
            } else {
                est = CODIGO_SNCOINCIDENCIAS; // Al menos uno de los archivos no fue encontrado
            }

        } catch (Exception e) {
            // Manejo de errores: si ocurre una excepción, establece el estado en 4
            est = CODIGO_SNCOINCIDENCIAS;
            logger.log(Level.SEVERE, "Error al consultar credenciales: " + e.getMessage(), e);
        }

        // Retorna un mapa con la información de la llave, certificado y estado
        return Map.of(EMPRESA_CLAVEPRIVADA, llave, EMPRESA_CERTIFICADODIGITAL, cert, KEY_ESTATUS, est);
    }

    /**
     * Método para subir credenciales del SAT (.key y .cer).
     * @param llave Archivo .key.
     * @param certificado Archivo .cer.
     * @return
     *  <li>Estado - 0 Si se subieron correctamente los archivos.</li>
     *  <li>Estado - 5 Si fallo el proceso de subida.</li>
     */
    @Override
    public Map<String, Object> subirCredenciales(InputStream llave, InputStream certificado) throws IOException {
        // Obtener el RFC y validar que no sea "GENERAL"
        String tenantActual = TenantContext.getCurrentTenant();
        String rfc = TenantContext.getCurrentRfc();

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
     * Se encarga por medio del RFC de la empresa actual revisar si hay algún mensaje de error relacionado al uso
     *  de un bot con anterioridad.
     */
    @Override
    public Map<String, Object> existeMensajeErrorBot() {
        String rfc = TenantContext.getCurrentRfc();
        String mensaje = procesosErrores.get(rfc);

        if(mensaje == null){
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
        }

        sessionServ.eliminarBot(rfc);
        return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, mensaje);
    }

    /**
     * Se encarga por medio del RFC de la empresa actual revisar si hay algún resultado sin revisar.
     */
    @Override
    public Map<String, Object> existeResultado() {
        String rfc = TenantContext.getCurrentRfc();
        Map<String, Object> resultado = resultadosHilos.get(rfc);

        if(resultado == null){
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
        }

        sessionServ.eliminarBot(rfc);
        return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_RESULTADO, resultado);
    }

    /**
     * Se encarga de darle seguimiento a los procesos de descarga o subida en redis dependiendo lo que se necesite.
     * @param isDescarga <li>True - Consultar Descarga</li>
     *                   <li>False - Consultar Subida</li>
     */
    @Override
    public Map<String, Object> seguirProceso(Boolean isDescarga) {
        String rfc = TenantContext.getCurrentRfc();

        if(!sessionServ.isBotLoggedIn(rfc)){
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS, KEY_MENSAJE, "No existe un bot activo de tu empresa.");
        }

        String idBot = sessionServ.getInfoBot(rfc).get(CADENA_IDBOT).toString();

        Integer avance = isDescarga ? (Integer) sessionServ.getAvanceDescargaBot(idBot).get(CADENA_PORCENTAJE) :
                (Integer) sessionServ.getAvanceSubidaBot(idBot).get(CADENA_PORCENTAJE);
        Integer descarga = isDescarga ? (Integer) sessionServ.getAvanceDescargaBot(idBot).get(CADENA_DESCARGADOS) :
                (Integer) sessionServ.getAvanceSubidaBot(idBot).get(DATOSCFDIXML_TOTAL);
        Integer dia = isDescarga ? (Integer) sessionServ.getAvanceDescargaBot(idBot).get(CADENA_UBICACION) :
                (Integer) sessionServ.getAvanceSubidaBot(idBot).get(CADENA_UBICACION);

        if(avance == null){
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIASREDIS, KEY_MENSAJE, "El bot no se encuentra " +
                    (isDescarga ? "descargando" : "subiendo") + " nada.");
        }

        return Map.of(KEY_ESTATUS, CODIGO_EXITO, CADENA_PORCENTAJE, avance, isDescarga ? CADENA_DESCARGADOS :
                DATOSCFDIXML_TOTAL, descarga, CADENA_UBICACION, dia);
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
////    @Override
//    public Map<String, Object> hacerDescarga(X509Certificate certificado, PrivateKey llave, String idPaquete, String token, String rfc) throws Exception {
//        Descarga descarga = new Descarga();
//
//        return descarga.generarSolicitudDescarga(certificado, llave, rfc, idPaquete, token);
//    }

    @Override
    public Map<String, Object> validacionesBot() {
        Map<String, Object> respuesta = new HashMap<>();
        String rfc = TenantContext.getCurrentRfc();
        respuesta.put(KEY_ESTATUS, CODIGO_EXITO);

        if(rfc.equals(CADENA_GENERAL)){
            respuesta.put(KEY_ERROR, "Debes seleccionar una empresa valida.");
            respuesta.put(KEY_ESTATUS, CODIGO_SNFORMATO);
        } else if(sessionServ.isBotLoggedIn(rfc)){
            Map<String, Object> info = sessionServ.getInfoBot(rfc);
            respuesta.put(KEY_ERROR, "Su empresa ya se encuentra usando un bot en el periodo <strong>" +
                    obtenerNombreMes((Integer) info.get(CADENA_MONTH)) + "</strong> y ejercicio <strong>" + info.get(CADENA_YEAR) + "</strong>.");
            respuesta.put(KEY_ESTATUS, CODIGO_EXISTENTE);
        } else if((procesosActivos.size() + hilosActivos.size()) >= limiteBots){
            respuesta.put(KEY_ERROR, "Se ha alcanzado el limite de bots activos.");
            respuesta.put(KEY_ESTATUS, CODIGO_VACIO);
        }
        return respuesta;
    }

    /**
     * Se encarga de crear el BOT que se conecta al Portal del SAT y descarga en automatico CFDIs que cumplan los
     *  parametros dados.
     * @param rutaCert Ubicación del archivo .cer del solicitante en el servidor.
     * @param rutaKey Ubicación del archivo .key del solicitante en el servidor.
     * @param passwordFiel Contraseña para decifrar la llave privada del solicitante.
     * @param selectedYear Año donde se ubican los CFDIs que se buscan descargar.
     * @param selectedMonth Mes donde se ubican los CFDIs que se buscan descargar.
     * @param diaInicio Día desde el que se buscaran y descargaran los CFDIs.
     * @param diaFin Día donde se terminara de buscar y descargar los CFDIs.
     * @param rfc RFC del solicitante.
     */
    @Override
    public Map<String, Object> botPortalSAT(String rutaCert, String rutaKey, String passwordFiel, String selectedYear,
                                            String selectedMonth, String diaInicio, String diaFin, String rfc) {
        Map<String, Object> body = new HashMap<>();
        String botId = UUID.randomUUID().toString();

        String isMesCompleto = String.valueOf(verificarRango(selectedYear, selectedMonth, diaInicio, diaFin));

        try (InputStream inputStream = ConexionSATImpl.class.getClassLoader()
                .getResourceAsStream(RUTA_JSBOT)) {

            // Crear archivo temporal para el script
            File tempScript = File.createTempFile(CADENA_JSTEMP, EXTENSION_JS);
            Files.copy(inputStream, tempScript.toPath(), StandardCopyOption.REPLACE_EXISTING);
            tempScript.deleteOnExit();  // Marcar para eliminación automática

            // Ruta de trabajo
            String rutaCom = controlDeCarpetaDescargaMasiva(rfc);

            // Construcción del proceso
            ProcessBuilder processBuilder = new ProcessBuilder(
                    CADENA_NODE, tempScript.getAbsolutePath(),
                    rutaCert, rutaKey, passwordFiel, selectedYear, selectedMonth, diaInicio, diaFin, rutaCom, botId, isMesCompleto
            );

            processBuilder.environment().put(KEY_NODEPATH, RUTA_LIBRERIAS_NODE);
            processBuilder.directory(new File(RUTA_PROYECTO)); // Ruta base

            // Iniciar proceso y capturar salida
            sessionServ.registerBot(rfc, botId, selectedMonth, selectedYear);
            procesosErrores.remove(rfc);
            Process process = processBuilder.start();
            procesosActivos.put(botId, process); // Guardar el proceso con su ID

            crearHiloAsincrono(diaInicio, diaFin, rfc, process, botId, selectedMonth, selectedYear);
            body.put(KEY_ESTATUS, CODIGO_EXITO);
        } catch (Exception e) {
            sessionServ.eliminarBot(rfc);
            procesosActivos.remove(botId);
            logger.log(Level.SEVERE, "Error en el bot: " + e.getMessage(), e);
            body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            body.put(KEY_ERROR, e.getMessage());
        }
        return body;
    }

    /**
     * Se encarga de crear un hilo para el manejo del proceso del bot de manera asincrona a la solicitud inicial.
     * @param diaInicio Día desde el que se buscaran y descargaran los CFDIs.
     * @param diaFin Día donde se terminara de buscar y descargar los CFDIs.
     * @param rfc RFC del solicitante.
     * @param process Proceso donde se esta ejecutando el bot en cuestión.
     * @param botId Identificador del bot dueño del proceso.
     */
    private void crearHiloAsincrono(String diaInicio, String diaFin, String rfc, Process process, String botId,
                                    String selectedMonth, String selectedYear) {
        executorService.submit(() -> {
            try {
                manejarProceso(diaInicio, diaFin, rfc, process, botId, selectedMonth, selectedYear);
                if((Integer) sessionServ.getAvanceDescargaBot(botId).get(CADENA_PORCENTAJE) == 100){
                    sessionServ.registerSubidaBot(1, 0,
                            (Integer) sessionServ.getAvanceDescargaBot(botId).get(CADENA_DESCARGADOS), botId);
                }
            } catch (IOException e) {
                logger.log(Level.SEVERE, "Error de IO en el proceso: " + e.getMessage(), e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.log(Level.SEVERE, "Proceso interrumpido: " + e.getMessage(), e);
            }
        });
    }

    /**
     * Como su nombre lo indica se encarga de llevar el control del proceso, del mismo modo crea los lectores de las
     *  respuestas que recibimos del bot.
     */
    private void manejarProceso(String diaInicio, String diaFin, String rfc, Process process, String botId,
                                String selectedMonth, String selectedYear) throws
            IOException, InterruptedException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
             BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {

            sessionServ.registerDescargaBot(3, Integer.parseInt(diaInicio), 0, botId);

            leerSalidaProceso(reader, diaInicio, diaFin, rfc, botId, selectedMonth, selectedYear);
            leerErroresProceso(errorReader, rfc, botId);

            procesosActivos.remove(botId);
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new RuntimeException("Error en el proceso Node.js.");
            }
        }
    }

    /**
     * Se encarga de revisar las respuestas que recibimos del bot para poder llevar un control del avance del proceso.
     */
    private void leerSalidaProceso(BufferedReader reader, String diaInicio, String diaFin, String rfc, String botId,
                                   String selectedMonth, String selectedYear)
            throws IOException {
        String line;
        int totalElementos = 1;
        int nLinea = 1;
        int porcentaje;
        int ubicacion;
        int diasTotales = Integer.parseInt(diaFin) - Integer.parseInt(diaInicio) + 1;

        while ((line = reader.readLine()) != null) {
            JSONObject jsnObj = new JSONObject(line);

            System.out.println(" Actualización Bot (" + rfc.toUpperCase() + "): " + line);
            sessionServ.registerBot(rfc, botId, selectedMonth, selectedYear);

            if (nLinea == 1) {
                totalElementos = calcularTotalElementos(jsnObj, diaInicio, diaFin);
            }

            porcentaje = (int) Math.round((nLinea * 100.0) / totalElementos);

            if(jsnObj.getInt(CADENA_ISFORDAY) == 1){
                ubicacion = jsnObj.getInt(CADENA_DIAORPAG);
            } else {
                ubicacion = jsnObj.getInt(CADENA_TOTALPAG) == 0 ? diasTotales :
                        (int) Math.round((double) jsnObj.getInt(CADENA_DIAORPAG) /
                                jsnObj.getInt(CADENA_TOTALPAG) * diasTotales);
                ubicacion = Math.max(1, ubicacion);
            }

            sessionServ.registerDescargaBot(porcentaje, ubicacion,  jsnObj.getInt(CADENA_DESCARGADOS), botId);
            nLinea++;
        }
    }

    /**
     * En caso de que exista una respusta de un warning o error lo manejamos en este método, donde solo nos interesa la
     *  primer linea del error que es donde devuelve la causa del error especifico.
     */
    private void leerErroresProceso(BufferedReader errorReader, String rfc, String botId) throws IOException {
        String line = errorReader.readLine(); // Leer la primera línea de error

        if (line != null) {
            procesosErrores.put(rfc, line.replace(KEY_ERROR, CARACTER_VACIO));
            sessionServ.registerDescargaBot(-1, 0, 0, botId);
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
     * Se encarga de generar una ruta para la carpeta que almacenará los CFDIs descargados y en caso de que ya exista
     *  la elimina.
     * @param rfc RFC de la empresa que va a crear una carpeta.
     */
    private static String controlDeCarpetaDescargaMasiva(String rfc) {
        String rutaCom = FilesPath.pathGenerator(
                String.valueOf(FilesPath.ABSOLUTE_PATH), rfc, CADENA_NOMBRE_CARPETACFDI);
        File carpeta = new File(rutaCom);

        if (carpeta.exists() && carpeta.isDirectory()){
            FilesPath.eliminarCarpetaConContenido(carpeta);
        }
        return rutaCom;
    }

    /**
     * Encargado de detener al bot (en caso de existir) perteneciente a la empresa seleccionada.
     */
    @Override
    public Map<String, Object> detenerBot() {
        String rfc = TenantContext.getCurrentRfc();
        String id = sessionServ.getInfoBot(rfc).get(CADENA_IDBOT).toString();

        if(id == null){
            return Map.of(KEY_MENSAJE, "Bot no encontrado",
                    KEY_ESTATUS, CODIGO_SNCOINCIDENCIASREDIS);
        }

        Process proceso = procesosActivos.remove(id);

        if (proceso != null) {
            try {
                procesosErrores.put(rfc, "El bot fue detenido de manera manual.");
                sessionServ.eliminarBot(rfc);
                proceso.destroy();
                if (!proceso.waitFor(3, TimeUnit.SECONDS)) { // Esperar hasta 3 segundos
                    proceso.destroyForcibly(); // Forzar si no se detuvo
                    proceso.waitFor(3, TimeUnit.SECONDS);
                }

                return Map.of(KEY_MENSAJE, "El bot (" + id + ") ha sido detenido correctamente.",
                        KEY_ESTATUS, CODIGO_EXITO);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // Restablecer la interrupción
                return Map.of(KEY_MENSAJE, "Error al detener el bot: " + e.getMessage(),
                        KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            }
        } else {
            return Map.of(KEY_MENSAJE, "Bot no encontrado",
                    KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
        }
    }

    public static void setHilo(String id, Future<?> hilo){
        hilosActivos.put(id, hilo);
    }

    public static void setResultado(String rfc, Map<String,Object> resultado){
        resultadosHilos.put(rfc, resultado);
    }

    public static void detenerHiloPorId(String id){
        Future<?> tarea = hilosActivos.get(id);
        if (tarea != null && !tarea.isDone()) {
            tarea.cancel(true);
            eliminarHiloPorId(id);
        }
    }

    public static void eliminarHiloPorId(String id){
            hilosActivos.remove(id);
    }

    public static void setErrorDeProceso (String rfc, String mensaje){
        procesosErrores.put(rfc, mensaje);
    }

    public static void eliminarResultadoPorRFC(String rfc){
        resultadosHilos.remove(rfc);
    }

}