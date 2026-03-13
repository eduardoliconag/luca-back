package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import mx.com.ficachi.fch_luca_back.configuration.SessionNotifier;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.*;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.conceptos.Concepto;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.general.CFDI;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.general.CfdiRelacionado;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.cfdi.general.CfdiRelacionados;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Generar;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.logging.Level;
import java.util.logging.Logger;


import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Fechas.obtenerNombreMes;

@Slf4j
@Service
public class CFDIServiceImpl implements CFDIService{

    private final DatosCFDIXMLRepository datosCFDIXMLRepo;
    private final SessionService sessionServ;
    private final CFDIGuardadoService cfdiGuardadoServ;
    private final UsuarioRepository usuarioRepo;
    private final DatosCFDIXMLRepository datosCFDIRepository;

    private final ExecutorService executorService = Executors.newCachedThreadPool();
    private final SessionNotifier sessionNotifier;

    Logger logger = Logger.getLogger(CFDIServiceImpl.class.getName());
    boolean esSubida = false;

    public CFDIServiceImpl(DatosCFDIXMLRepository datosCFDIXMLRepo, SessionService sessionServ,
                           CFDIGuardadoService cfdiGuardadoServ, UsuarioRepository usuarioRepo,
                           DatosCFDIXMLRepository datosCFDIRepository, SessionNotifier sessionNotifier) {
        this.datosCFDIXMLRepo = datosCFDIXMLRepo;
        this.sessionServ = sessionServ;
        this.cfdiGuardadoServ = cfdiGuardadoServ;
        this.usuarioRepo = usuarioRepo;
        this.datosCFDIRepository = datosCFDIRepository;
        this.sessionNotifier = sessionNotifier;
    }

    /**
     * Procesa la subida de CFDIs de manera asíncrona.
     * <li>Clona los archivos MultipartFile recibidos a archivos temporales o usa los que vienen de un zip.</li>
     * <li>Inicia un hilo que se encarga de validar y subir los CFDIs.</li>
     * <li>Reporta el progreso al sistema de sesión.</li>
     * <li>Al finalizar, limpia los archivos temporales.</li>
     *
     * @param files Archivos XML recibidos vía Multipart.
     * @param filesZip Archivos persistentes extraidos desde un zip.
     * @param solicitud Contiene el mes, año y RFC del solicitante.
     * @param idBotDescarga Cuando el proceso se manda a llamar desde la descarga este valor no será null.
     */
    @Override
    public void subirMultiplesCFDIs(MultipartFile[] files, List<File> filesZip, SolicitudCrearBotDTO solicitud, String idBotDescarga) {
        boolean esBot = idBotDescarga != null;
        String botId = esBot ? idBotDescarga : UUID.randomUUID().toString();
        String usuario = TenantContext.getCurrentUser();
        String rfc = solicitud.getRfc();
        String month = solicitud.getMonth();
        String year = solicitud.getYear();
        esSubida = true;

        String key = String.format(CONCATENACIONCONARROBA_2_VALORES, rfc.toUpperCase(), usuario);
        String keyProceso = String.format(CONCATENACIONCONARROBA_2_VALORES, botId, usuario);

        ConexionSATImpl.eliminarResultado(key);
        List<File> archivosTemporales = filesZip == null ? clonarArchivosTemporales(files) : filesZip;
        sessionServ.registerSubidaBot(1, 0, archivosTemporales.size(), botId);

        Future<?> hilo = executorService.submit(() -> {
            TenantContext.setTenantContext(usuario, rfc);
            Map<String, Object> body = new HashMap<>();
            List<String> archivosInvalidos = new ArrayList<>();
            List<String> archivosValidos = new ArrayList<>();
            List<CFDIProcesado> archivosProcesados = new ArrayList<>();
            int totalArchivos = archivosTemporales.size();
            Long idUsuario = usuarioRepo.findIDPorCorreo(usuario);

            try {
                sessionServ.registerBot(rfc, botId, month, year);
                procesarArchivos(archivosTemporales, solicitud, archivosProcesados,
                                    archivosValidos, archivosInvalidos, key, botId);
                cfdiGuardadoServ.guardarCFDIsProcesados(archivosProcesados, archivosValidos,
                                            botId, idUsuario, archivosTemporales.size(), archivosInvalidos, esSubida);
                cargarResultadoFinal(body, archivosValidos, archivosInvalidos, botId, year, month);
                ConexionSATImpl.setResultado(key, body);

            } catch (Exception e) {
                String mensajeDeError = e.getMessage();
                logger.log(Level.SEVERE, mensajeDeError, e);
                ConexionSATImpl.setErrorDeProceso(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
                        botId, MENSAJE_ERROR_SUBIDACFDIS));
            } finally {
                limpiezaDeArchivosTemporales(archivosTemporales, esBot, rfc);
                esSubida = false;
                ConexionSATImpl.eliminarHiloPorId(keyProceso);
                sessionServ.registerSubidaBot(100, totalArchivos, totalArchivos, botId);


//                // ABRIR EL WEB SOCKET
//                String sesionActual = TenantContext.getCurrentSession();  TODO: web socket
//                sessionNotifier.devolverSesion(sesionActual);


                if (Thread.currentThread().isInterrupted()) {
                    ConexionSATImpl.setErrorDeProceso(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
                            botId, MENSAJE_ERROR_BOT));
                }
                TenantContext.clear();
            }
        });

        logger.log(Level.INFO, "Key del proceso de subida: " + keyProceso);
        ConexionSATImpl.setHilo(keyProceso, hilo);
    }

    /**
     * Se encarga por completo del procesado de archivos.
     * @param archivosTemporales Listado de archivos temporales.
     * @param solicitud Contiene la fecha seleccionada y el rfc del solicitante.
     * @param archivosProcesados Listado de archivos que se subiran a la BD.
     * @param archivosValidos Registro de archivos que son validos.
     * @param archivosInvalidos Registro de archivos que son invalidos.
     * @param key Concatenación rfc@correo para ubicar el hilo.
     * @param botId Identificador del bot.
     */
    private void procesarArchivos(List<File> archivosTemporales, SolicitudCrearBotDTO solicitud,
                                  List<CFDIProcesado> archivosProcesados, List<String> archivosValidos,
                                  List<String> archivosInvalidos, String key, String botId) throws IOException {
        int total = archivosTemporales.size();
        Set<String> uuidsProcesados = new HashSet<>();

        for (int i = 0; i < total; i++) {
            if (deteccionDeInterrupcionDeHilo(key, botId)) return;

            File file = archivosTemporales.get(i);
            int firstAt = file.getName().indexOf(CARACTER_ARROBA);
            String nombreOriginal = file.getName().substring(firstAt + 1);

            CFDIProcesado procesado = validacionesDeCFDI(file, null, nombreOriginal, solicitud);
            procesado.setNombreOriginal(nombreOriginal);
            filtroDeListados(archivosProcesados, procesado, archivosValidos, archivosInvalidos, uuidsProcesados);

            if (deteccionDeInterrupcionDeHilo(key, botId)) return;

            sessionServ.registerBot(solicitud.getRfc(), botId, solicitud.getMonth(), solicitud.getYear());
            int porcentaje = Generar.calcularPorcentajeRango(i + 1, total, 1, 90);
            logger.log(Level.INFO, "Ubicacion: {0}", i + 1);
            logger.log(Level.INFO, "Porcentaje: {0}", porcentaje);
            sessionServ.registerSubidaBot(porcentaje, i + 1, total, botId);
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // Respetar la interrupción del hilo
                return;
            }
        }

    }

    /**
     * Simplemente setea los datos para el resultado de la subdia.
     * @param body Mapeo del resultado.
     * @param archivosValidos Listado textual de archivos validos.
     * @param archivosInvalidos Listado textual de archivos invalidos.
     * @param botId Identificador del bot que se encargo del proceso.
     * @param year Año seleccionado por el solicitante.
     * @param month Mes seleccionado por el solicitante.
     */
    private void cargarResultadoFinal(Map<String, Object> body, List<String> archivosValidos,
                                      List<String> archivosInvalidos, String botId,
                                      String year, String month) {




        comprobarArchivosInvalidos(archivosInvalidos, archivosValidos);




        body.put(KEY_INVALIDO, archivosInvalidos);
        body.put(KEY_VALIDO, archivosValidos);
        body.put(CADENA_IDBOT, botId != null ? botId : "");
        String yearSafe = year != null && !year.isBlank() ? year : String.valueOf(LocalDate.now().getYear());
        String monthSafe = month != null && !month.isBlank() ? month : "1";
        body.put(CADENA_YEAR, yearSafe);
        try {
            body.put(CADENA_MONTH, obtenerNombreMes(Integer.parseInt(monthSafe)));
        } catch (NumberFormatException e) {
            body.put(CADENA_MONTH, obtenerNombreMes(1));
        }
        body.put(KEY_TOTALVALIDOS, archivosValidos.size());
        body.put(KEY_TOTALINVALIDOS, archivosInvalidos.size());
        body.put(KEY_TOTALPROCESADOS, archivosInvalidos.size() + archivosValidos.size());
        try {
            int y = Integer.parseInt(yearSafe);
            int m = Integer.parseInt(monthSafe);
            if (y >= 2000 && y <= 2100 && m >= 1 && m <= 12) {
                body.put("fechaPeriodo", LocalDate.of(y, m, 1).format(DateTimeFormatter.ISO_LOCAL_DATE));
            }
        } catch (NumberFormatException e) {
            // year/month no numéricos: no se agrega fechaPeriodo; el front puede usar year/month por separado
        }
    }


    private void comprobarArchivosInvalidos(List<String> archivosInvalidos, List<String> archivosValidos) {
        List<String> archivosConErrores = new ArrayList<>();
        for (String archivoInvalido : archivosInvalidos) {
            //Si el archivo ya se encuentra cargado en el almacen Digital
            if(archivoInvalido.contains(MENSAJE_ERROR_CONCATENADO_CFDI_EXISTENTE)){
                archivosConErrores.add(archivoInvalido);

                continue;
            }
            // El RFC Receptor del XML no correspondiente con el de la Empresa.
            if(archivoInvalido.contains(MENSAJE_ERROR_CONCATENADO_CFDI_RECEPTOR)){
                archivosConErrores.add(archivoInvalido);
                continue;
            }
            // La versión del XML es diferente a la actual.
            if(archivoInvalido.contains(MENSAJE_ERROR_CONCATENADO_CFDI_VERSION)){
                archivosConErrores.add(archivoInvalido);
                continue;
            }
            //No coincide con el periodo solicitado
            if (archivoInvalido.contains(MENSAJE_ERROR_CONCATENADO_CFDI_EJERCICIO)){
                archivosConErrores.add(archivoInvalido);
                continue;
            }
            //No coincide con el periodo solicitado
            if(archivoInvalido.contains(MENSAJE_ERROR_CONCATENADO_CFDI_PERIODO)){
                archivosConErrores.add(archivoInvalido);
                continue;
            }
            archivosValidos.add(archivoInvalido);
        }

        archivosInvalidos.clear();
        archivosInvalidos.addAll(archivosConErrores);

    }


    /**
     * Se encarga de separar los archivos dependiendo de si son validos, invalidos o repetidos.
     * @param archivosProcesados Archivos que ya fueron procesados y se subiran a la BD.
     * @param procesado Archivo recién procesado.
     * @param archivosValidos Listado textual de los archivos validos.
     * @param archivosInvalidos Listado textual de los archivos invalidos.
     * @param uuids Listado de uuids procesados para evitar duplicidad.
     */
    private static void filtroDeListados(List<CFDIProcesado> archivosProcesados, CFDIProcesado procesado,
                                         List<String> archivosValidos, List<String> archivosInvalidos, Set<String> uuids) {
        String uuidProcesado = procesado.getUuid();
        boolean yaExiste = uuids.contains(uuidProcesado);

        if(procesado.isEsValido()) {
            if(yaExiste || procesado.isExiste()){
                if(!procesado.getMensajeError().isEmpty()){
                    archivosInvalidos.addAll(procesado.getMensajeError());
                    archivosProcesados.add(procesado);
                }
                archivosValidos.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, procesado.getNombreOriginal()) + MENSAJE_EXITO_CONCATENADO_CFDI_SUBIDA);
            } else {
                archivosProcesados.add(procesado);
                uuids.add(uuidProcesado);
            }
        } else {
            archivosInvalidos.addAll(procesado.getMensajeError());
        }
    }

    /**
     * Se encarga de estar al tanto de si el hilo ha recibido una interrupción para fabricar y guardar el registro del
     *  error.
     * @param key Identificador del hilo.
     * @param botId Identificador del bot.
     */
    private boolean deteccionDeInterrupcionDeHilo(String key, String botId) {
        if (Thread.currentThread().isInterrupted()) {
            ConexionSATImpl.setErrorDeProceso(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
                    botId, MENSAJE_ERROR_BOT));
            return true;
        }
        return false;
    }

    /**
     * Dependiendo de si la subida fue hecha por un bot o de manera manual se eliminan los archivos temporales usados.
     * @param archivosTemporales Listado de archivos a eliminar.
     * @param esBot Indicador de si los archivos se subieron de manera manual o automatica.
     * @param rfc RFC del solicitante.
     */
    private void limpiezaDeArchivosTemporales(List<File> archivosTemporales, boolean esBot, String rfc) {
        if (esBot) {
            FilesPath.controlDeCarpetaDescargaMasiva(rfc, false);
        } else {
            for (File temp : archivosTemporales) {
                try {
                    Files.deleteIfExists(temp.toPath());
                } catch (IOException e) {
                    logger.log(Level.WARNING, "Error al eliminar el archivo temporal {0}: {1}",
                            new Object[]{temp.getName(), e.getMessage()});
                }
            }
        }
    }


    /**
     * Clona los archivos MultipartFile a archivos temporales, agregando un UUID al nombre original.
     *
     * @param files Archivos Multipart recibidos.
     * @return Lista de archivos temporales clonados.
     */
    private List<File> clonarArchivosTemporales(MultipartFile[] files) {
        List<File> archivosTemporales = new ArrayList<>();

        for (MultipartFile file : files) {
            try {
                String nombreOriginal = file.getOriginalFilename();
                String nombreSeguro = String.format(CONCATENACIONCONARROBA_2_VALORES, UUID.randomUUID(), nombreOriginal);
                File temp = new File(System.getProperty("java.io.tmpdir"), nombreSeguro);
                file.transferTo(temp);
                if (temp.exists()) {
                    archivosTemporales.add(temp);
                }
            } catch (IOException e) {
                logger.log(Level.SEVERE, String.format(LOGGER_ERROR_GUARDADODETEMPORAL, e.getMessage()), e);
            }
        }

        return archivosTemporales;
    }

    /**
     * Se hacen las validaciones iniciales que nos permiten asegurar que el archivo subido sea valido para luego
     * revisarlo como un CFDI.
     * @param suelto     Archivo a revisar donde se procedencia es de un MultiPartFile.
     * @param comprimido Archivo a revisar que procede de un File.
     * @param solicitud Contiene el mes y año seleccionados y el rfc del solicitante.
     */
    @Override
    public CFDIProcesado  validacionesDeCFDI(File suelto, File comprimido, String fileName, SolicitudCrearBotDTO solicitud)
            throws IOException {
        CFDIProcesado procesado = new CFDIProcesado();

        if (fileName == null || fileName.isBlank()) {
            procesado.setMensajeError(List.of(MENSAJE_ERROR_ARCHIVOVACIO));
            return procesado;
        }
        if (!fileName.endsWith(EXTENSION_XML)) {
            procesado.setMensajeError(List.of(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, fileName) + MENSAJE_ERROR_CONCATENADO_CFDI_XML));
            return procesado;
        }

        if(suelto == null){
            return subirCFDI(convertirFileAInputStream(comprimido), convertirFileAInputStream(comprimido),
                    fileName, solicitud, false);
        } else {
            return subirCFDI(convertirFileAInputStream(suelto), convertirFileAInputStream(suelto), fileName, solicitud, false);
        }
    }

    /**
     * Convierte un objeto de File a InputStream.
     * @param file Objeto a convertir.
     */
    public static InputStream convertirFileAInputStream(File file) throws IOException {
        return Files.newInputStream(file.toPath());
    }

    /**
     * Se hacen validaciones especificas para un archivo XML que contenga un CFDI, donde en caso que sea valido se subiran
     *  sus datos en las tablas archivos -> catalogo_cfdi -> jerarquia_cfdi -> datos_cfdi_xml.
     * @param fileRead Archivo a comprobar y extraer su información.
     * @param fileSave Archivo que se sube al servidor.
     * @param name Nombre original del archivo.
     * @return <li>null - Se subío correctamente.</li> <li>Otro mensaje - Indica el problema que hice que le archivo fuera
     *  inválido.</li>
     */
    public CFDIProcesado subirCFDI(InputStream fileRead, InputStream fileSave, String name, SolicitudCrearBotDTO solicitud, boolean esConsulta) {
        XmlMapper mapeoDeXML = new XmlMapper();
        mapeoDeXML.registerModule(new JavaTimeModule());
        String nameNegrita = String.format(CONCATENAMIENTO_NEGRITAHTML, name);
        String rfc = solicitud.getRfc();
        String month = solicitud.getMonth();
        String year = solicitud.getYear();
        CFDIProcesado procesado = new CFDIProcesado();

        try {
            CFDI cfdi = mapeoDeXML.readValue(fileRead, CFDI.class);

            String fecha =ajustarFechaPorZonaHoraria(cfdi, TenantContext.getCurrentUser());
            String tipoComprobante = cfdi.getTipoDeComprobante();
            String uuidOriginal = cfdi.getComplemento().getTimbreFiscalDigital().getUuid();
            boolean esValido = true;

            //Si el archivo ya se encuentra cargado en el almacen Digital
            if(datosCFDIXMLRepo.existPorUUID(uuidOriginal) != 0 && !esConsulta){
                procesado.setMensajeError(List.of(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                        MENSAJE_ERROR_CONCATENADO_CFDI_EXISTENTE));
                procesado.setExiste(true);
                esValido = false;
            }

            // El RFC Receptor del XML no correspondiente con el de la Empresa.
            if(!cfdi.getReceptor().getRfc().equals(rfc)){
                procesado.setMensajeError(List.of(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                        MENSAJE_ERROR_CONCATENADO_CFDI_RECEPTOR));
                esValido = false;
            }

            // La versión del XML es diferente a la actual.
            if(!cfdi.getVersion().equals(CADENA_VERSION4)){
                procesado.setMensajeError(List.of(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                        MENSAJE_ERROR_CONCATENADO_CFDI_VERSION));
                esValido = false;
            }
// TODO: DESCOMENTAR PARA PODER SUBIR POR MES
//            //No coincide con el periodo solicitado
//            if(!fecha.substring(0, 4).equals(year)){
//                procesado.setMensajeError(List.of(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
//                        MENSAJE_ERROR_CONCATENADO_CFDI_EJERCICIO));
//                esValido = false;
//            }
//            //No coincide con el periodo solicitado
//            if(!Objects.equals(Integer.valueOf(fecha.substring(5, 7)), Integer.valueOf(month))){
//                procesado.setMensajeError(List.of(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
//                        MENSAJE_ERROR_CONCATENADO_CFDI_PERIODO ));
//                esValido = false;
//            }

            if(!esValido) return procesado;
            List<String> erroresProcesado = new ArrayList<>();
            esValido = validarIncidencias(tipoComprobante, erroresProcesado, nameNegrita, cfdi, esValido);
            procesado.setEsValido(esValido);
            procesado.setUuid(uuidOriginal);

            int incidencias = 0;
            if(!erroresProcesado.isEmpty()){
                procesado.setMensajeError(erroresProcesado);
                incidencias = 1;
            }
            if(!esConsulta) {
                procesado.setAdvertencias(incidencias);
                procesado.setCfdi(cfdi);
                procesado.setRutaArchivo(guardarArchivoCFDI(fileSave, uuidOriginal + EXTENSION_XML, cfdi, rfc));
            }

            return procesado;

        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            List<String> erroresProcesado = List.of(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita)
                    + MENSAJE_ERROR_CONCATENADO_CFDI_XML);
            procesado.setMensajeError(erroresProcesado);
            return procesado;
        }
    }

    /**
     * Metodo que permite ajustar la fecha por la zona horaria del usuario.
     * @param cfdi el objeto que contiene los datos del CFDI, entre ellos la fecha de emisión y de timbre
     * @param usuario el correo del usuario actual, del cual se obtiene la zona horaria
     * @return retorna la fecha ajustada en formato ISO segun la zona horaria del usuario
     */
    public String ajustarFechaPorZonaHoraria(CFDI cfdi, String usuario) {
        // Obtener la zona horaria del usuario
        String zonaHoraria = sessionServ.getZonaHorariaRedis(usuario); // Por ejemplo "America/Mexico_City"

        // Leer la fecha desde el CFDI
        Timestamp fechaOriginal = cfdi.getFecha();

        // Convertir el Timestamp a ZonedDateTime en la zona horaria del usuario
        ZonedDateTime fechaConZonaHoraria = fechaOriginal.toInstant()
                .atZone(ZoneId.of(zonaHoraria)) // Aplica la zona horaria del usuario
                .withZoneSameInstant(ZoneId.of("America/Mexico_City")); // Puedes definir la zona horaria destino si necesitas

        // Formatear la fecha ajustada en formato ISO
        return fechaConZonaHoraria.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
    }

    /**
     * Metodo que permite validar las incidencias de un CFDI
     * @param tipoComprobante el tipo de comprobante obtenido del CFDI
     * @param erroresProcesado la lista en la cual se guardarán los errores encontrados dentro del CFDI
     * @param nameNegrita el nombre original del archivo, con las llaves que le dan formato en negritas
     * @param cfdi el objeto que contiene los datos del CFDI
     * @param esValido el booleano que demuestra si el CFDI es válido o no
     * @return retorna el booleano que demuestra si el CFDI es válido o no
     */
    private boolean validarIncidencias(String tipoComprobante, List<String> erroresProcesado,
                                            String nameNegrita, CFDI cfdi, boolean esValido) {
        if(!CONJUNTO_TIPOSCFDIVALIDOS.contains(tipoComprobante)){
            erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                    MENSAJE_ERROR_CONCATENADO_CFDI_TIPO);
            esValido = false;
        }

        if(cfdi.getDescuento() != null && cfdi.getDescuento().compareTo(cfdi.getSubTotal()) > 0){
            erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                    MENSAJE_ERROR_CONCATENADO_CFDI_DESCUENTO_SUBTOTAL);
            esValido = false;
        }

        if("02".equals(cfdi.getExportacion()) && cfdi.getComplemento().getComercioExterior() == null) {
            erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                    MENSAJE_ERROR_CONCATENADO_CFDI_COMERCIO_EXTERIOR);
            esValido = false;
        }

        if(tipoComprobante.equals("P")) {
            esValido = validarComprobantesPagos(cfdi, erroresProcesado, nameNegrita, esValido);
        }
        validacionesMetodoPago(cfdi, erroresProcesado, nameNegrita);
        validacionMonedas(cfdi, erroresProcesado, nameNegrita);
        validacionTotales(cfdi, tipoComprobante, erroresProcesado, nameNegrita);
        validacionesObjetosImp(cfdi, erroresProcesado, nameNegrita);
        List<CfdiRelacionados> cfdiRelacionados = cfdi.getCfdiRelacionados();
        if(cfdiRelacionados != null && !cfdiRelacionados.isEmpty()) {
            validarCFDIRelacionados(cfdiRelacionados, erroresProcesado, nameNegrita, tipoComprobante);
        }
        return esValido;
    }

    /**
     * Metodo auxiliar que permite validar el metodo de pago de un CFDI
     * @param cfdi el objeto que contiene los datos del CFDI
     * @param erroresProcesado la lista en la cual se guardarán los errores encontrados dentro del CFDI
     * @param nameNegrita el nombre original del archivo, con las llaves que le dan formato en negritas
     */
    private void validacionesMetodoPago(CFDI cfdi, List<String> erroresProcesado,
                                               String nameNegrita) {
        String metodoPago = cfdi.getMetodoPago();
        if("PPD".equals(metodoPago) && !cfdi.getFormaPago().contains("99")){
            erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                    String.format(MENSAJE_ERROR_CONCATENADO_CFDI_COMPROBANTE_METODO_PAGO, metodoPago) +
                    MENSAJE_ERROR_CONCATENADO_CFDI_PPD);
        }

        if("PUE".equals(metodoPago) && cfdi.getFormaPago().contains("99")){
            erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                    String.format(MENSAJE_ERROR_CONCATENADO_CFDI_COMPROBANTE_METODO_PAGO, metodoPago) +
                    MENSAJE_ERROR_CONCATENADO_CFDI_PUE);
        }
    }

    /**
     * Metodo auxiliar que permite validar la moneda de un CFDI
     * @param cfdi el objeto que contiene los datos del CFDI
     * @param erroresProcesado la lista en la cual se guardarán los errores encontrados dentro del CFDI
     * @param nameNegrita el nombre original del archivo, con las llaves que le dan formato en negritas
     */
    private void validacionMonedas(CFDI cfdi, List<String> erroresProcesado, String nameNegrita) {
        String moneda = cfdi.getMoneda();
        if(!moneda.equals("XXX")) {
            if (!moneda.equals("MXN") && cfdi.getTipoCambio() == null) {
                erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) + MENSAJE_ERROR_CONCATENADO_CFDI_TIPO_CAMBIO_OBLIGATORIO);
            }
            if (moneda.equals("MXN") && cfdi.getTipoCambio() != null && cfdi.getTipoCambio().compareTo(BigDecimal.ONE) != 0) {
                erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) + MENSAJE_ERROR_CONCATENADO_CFDI_TIPO_CAMBIO_INCORRECTO);
            }
        }
    }

    /**
     * Metodo auxiliar que permite validar los objetos impuestos de un CFDI
     * @param cfdi el objeto que contiene los datos del CFDI
     * @param erroresProcesado la lista en la cual se guardarán los errores encontrados dentro del CFDI
     * @param nameNegrita el nombre original del archivo, con las llaves que le dan formato en negritas
     */
    private void validacionesObjetosImp(CFDI cfdi, List<String> erroresProcesado, String nameNegrita) {
        List<Concepto> objetos = new ArrayList<>(cfdi.getConcepto().getValores());
        for (Concepto concepto : objetos) {
            String objetoImp = concepto.getObjetoImp();
            switch (objetoImp) {
                case "01" -> {
                    if (concepto.getImpuestos() != null) {
                        erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                                MENSAJE_ERROR_CONCATENADO_CFDI_PRODUCTO_SERVICIO +
                                MENSAJE_ERROR_CONCATENADO_CFDI_OBJETO_IMP_01);
                    }
                }
                case "02" -> {
                    if (concepto.getImpuestos() == null) {
                        erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                                MENSAJE_ERROR_CONCATENADO_CFDI_PRODUCTO_SERVICIO +
                                MENSAJE_ERROR_CONCATENADO_CFDI_OBJETO_IMP_02);
                    }
                }
                case "03" -> {
                    if (concepto.getImpuestos() != null) {
                        erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                                MENSAJE_ERROR_CONCATENADO_CFDI_PRODUCTO_SERVICIO +
                                MENSAJE_ERROR_CONCATENADO_CFDI_OBJETO_IMP_03);
                    }
                }
                default -> logger.log(Level.WARNING, "Objeto de impuesto no reconocido: {0}", objetoImp);
            }
        }
    }

    /**
     * Metodo auxiliar que permite validar el total de un CFDI
     * @param cfdi el objeto que contiene los datos del CFDI
     * @param tipoComprobante el tipo de comprobante obtenido del CFDI
     * @param erroresProcesado la lista en la cual se guardarán los errores encontrados dentro del CFDI
     * @param nameNegrita el nombre original del archivo, con las llaves que le dan formato en negritas
     */
    private void validacionTotales(CFDI cfdi, String tipoComprobante, List<String> erroresProcesado,
                                   String nameNegrita) {
        if(cfdi.getTotal() != null && cfdi.getTotal().compareTo(BigDecimal.ZERO) == 0) {

            if (tipoComprobante.equals("I")) {
                erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                        MENSAJE_ERROR_CONCATENADO_CFDI_TOTAL_INGRESOS);
            }
            if (tipoComprobante.equals("E")) {
                erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                        MENSAJE_ERROR_CONCATENADO_CFDI_TOTAL_EGRESOS);
            }
        }
    }

    /**
     * Metodo auxiliar que permite validar los comprobantes de pago
     * @param cfdi el objeto que contiene los datos del CFDI
     * @param erroresProcesado la lista en la cual se guardarán los errores encontrados dentro del CFDI
     * @param nameNegrita el nombre original del archivo, con las llaves que le dan formato en negritas
     * @param esValido el booleano que demuestra si el CFDI es válido o no
     * @return retorna el booleano que demuestra si el CFDI es válido o no
     */
    private  boolean validarComprobantesPagos(CFDI cfdi, List<String> erroresProcesado,
                                              String nameNegrita, boolean esValido) {
        if(cfdi.getDescuento() != null){
            erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                    MENSAJE_ERROR_CONCATENADO_CFDI_PAGO_CON_DESCUENTO);
            esValido = false;
        }
        if(cfdi.getSubTotal() != null && !cfdi.getSubTotal().equals(BigDecimal.ZERO)) {
            erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                    MENSAJE_ERROR_CONCATENADO_CFDI_TIPO_COMPROBANTE +
                    MENSAJE_ERROR_CONCATENADO_CFDI_PAGO);
            esValido = false;
        }

        if(cfdi.getTotal() != null && cfdi.getTotal().compareTo(BigDecimal.ZERO) != 0){
            erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                    MENSAJE_ERROR_CONCATENADO_CFDI_TIPO_COMPROBANTE +
                    MENSAJE_ERROR_CONCATENADO_CFDI_DESCUENTO_TOTAL);
            esValido = false;
        }
        if(cfdi.getCondicionesDePago()!= null){
            erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                    MENSAJE_ERROR_CONCATENADO_CFDI_TIPO_COMPROBANTE +
                    MENSAJE_ERROR_CONCATENADO_CFDI_CONDICIONES_PAGO);
            esValido = false;
        }
        if(cfdi.getImpuestos() != null){
            erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                    MENSAJE_ERROR_CONCATENADO_CFDI_TIPO_COMPROBANTE +
                    MENSAJE_ERROR_CONCATENADO_CFDI_PAGO_CON_IMPUESTOS);
            esValido = false;
        }
        if(cfdi.getFormaPago() != null || cfdi.getMetodoPago() != null){
            erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                    MENSAJE_ERROR_CONCATENADO_CFDI_TIPO_COMPROBANTE +
                    MENSAJE_ERROR_CONCATENADO_CFDI_FORMA_METODO_PAGO);
            esValido = false;
        }
        if(cfdi.getTotal() != null && cfdi.getTotal().compareTo(BigDecimal.ZERO) != 0){
            erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                    MENSAJE_ERROR_CONCATENADO_CFDI_TIPO_COMPROBANTE +
                    MENSAJE_ERROR_CONCATENADO_CFDI_TOTAL_PAGOS);
            esValido = false;
        }
        return esValido;
    }

    /**
     *Metodo auxiliar que permite validar los comprobantes relacionados
     * @param cfdiRelacionados la lista que contiene los comprobantes relacionados
     * @param erroresProcesado la lista en la cual se guardarán los errores encontrados dentro del CFDI
     * @param nameNegrita el nombre original del archivo, con las llaves que le dan formato en negritas
     * @param tipoComprobante el tipo de comprobante que se encuentra en el CFDI
     */
    private void validarCFDIRelacionados(List<CfdiRelacionados> cfdiRelacionados, List<String> erroresProcesado, String nameNegrita, String tipoComprobante) {

        for(CfdiRelacionados cfdiRelacionado : cfdiRelacionados){
            String tipoRelacion = cfdiRelacionado.getTipoRelacion();
            CfdiRelacionado relacionado = cfdiRelacionado.getRelacionado();
            String uuid = relacionado.getUuid();
            if(datosCFDIRepository.existPorUUID(uuid) > 0) {
                String tipoComprobanteRelacionado = datosCFDIRepository.obtenerTipoComprobante(uuid);
                validacionesPorRelacion(erroresProcesado, nameNegrita, tipoComprobante, tipoRelacion, tipoComprobanteRelacionado);
            }
        }
    }

    /**
     * Metodo auxiliar que permite validar las validaciones de los comprobantes relacionados
     * @param erroresProcesado la lista en la cual se guardarán los errores encontrados dentro del CFDI
     * @param nameNegrita el nombre original del archivo, con las llaves que le dan formato en negritas
     * @param tipoComprobante el tipo de comprobante que se encuentra en el CFDI
     * @param tipoRelacion el tipo de relacion que se encuentra en el CFDI
     * @param tipoComprobanteRelacionado el tipo de comprobante del CFDI relacionado que se encuentra en el archivo
     */
    private void validacionesPorRelacion(List<String> erroresProcesado, String nameNegrita, String tipoComprobante, String tipoRelacion, String tipoComprobanteRelacionado) {
        switch (tipoRelacion) {
            case "01", "02" -> {
                if(tipoComprobanteRelacionado.equals("P")) {
                erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                                String.format(MENSAJE_ERROR_CONCATENADO_CFDI_RELACION, tipoRelacion) +
                        MENSAJE_ERROR_CONCATENADO_CFDI_RELACION_1_2);
                }
            }
            case "03" -> {
                if(tipoComprobanteRelacionado.equals("P")) {
                    erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                            String.format(MENSAJE_ERROR_CONCATENADO_CFDI_RELACION, tipoRelacion) +
                                MENSAJE_ERROR_CONCATENADO_CFDI_RELACION_3);
                }
            }
            case "04" -> validacionRelacion4(tipoComprobanteRelacionado, tipoComprobante, erroresProcesado,
                                                nameNegrita, tipoRelacion);

            case "05" -> {
                if (!tipoComprobante.equals("T") || !(tipoComprobanteRelacionado.equals("I") ||
                        tipoComprobanteRelacionado.equals("E"))) {
                    erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                            String.format(MENSAJE_ERROR_CONCATENADO_CFDI_RELACION, tipoRelacion) +
                            MENSAJE_ERROR_CONCATENADO_CFDI_RELACION_5);
                }
            }
            case "06" -> {
                if(!tipoComprobanteRelacionado.equals("T")) {
                    erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                            String.format(MENSAJE_ERROR_CONCATENADO_CFDI_RELACION, tipoRelacion) +
                            MENSAJE_ERROR_CONCATENADO_CFDI_RELACION_6);
                }
            }
            case "07" -> {
                if(tipoComprobanteRelacionado.equals("P") && tipoComprobante.equals("P")) {
                    erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                            String.format(MENSAJE_ERROR_CONCATENADO_CFDI_RELACION, tipoRelacion) +
                            MENSAJE_ERROR_CONCATENADO_CFDI_RELACION_7);
                }
            }
            default -> logger.log(Level.WARNING, MENSAJE_ERROR_NOCONTROLADO, "Tipo de relación no controlado");

        }
    }

    /**
     * Metodo auxiliar que permite validar la relacion 4 (Esto para evitar la complejidad en el metodo validacionesPorRelacion)
     * @param tipoComprobanteRelacionado el tipo de comprobante que se encuentra en el CFDI relacionado
     * @param tipoComprobante el tipo de comprobante que se encuentra en el CFDI
     * @param erroresProcesado la lista en la cual se guardarán los errores encontrados dentro del CFDI
     * @param nameNegrita el nombre original del archivo, con las llaves que le dan formato en negritas
     * @param tipoRelacion el tipo de relacion que se encuentra en el CFDI
     */
    private void validacionRelacion4(String tipoComprobanteRelacionado, String tipoComprobante,
                                     List<String> erroresProcesado, String nameNegrita, String tipoRelacion) {
        if(!(tipoComprobanteRelacionado.equals("I") && tipoComprobante.equals("E") ||
                !(tipoComprobanteRelacionado.equals("E") && tipoComprobante.equals("I")))) {
            erroresProcesado.add(String.format(MENSAJE_ERROR_CONCATENADO_ARCHIVO, nameNegrita) +
                    String.format(MENSAJE_ERROR_CONCATENADO_CFDI_RELACION, tipoRelacion) +
                    MENSAJE_ERROR_CONCATENADO_CFDI_RELACION_4);
        }
    }

    /**
     * Se encarga de subir el archivo al servidor cambiandole el nombre para darle el formato correcto.
     * @param inputStream Archivo a subir al servidor.
     * @param name Nombre que se le va a asignar al documento ('UUID' + .xml).
     * @return Identificaodr de la tabla archivos que ahora tiene el archivo subido.
     */
    private String guardarArchivoCFDI(InputStream inputStream, String name, CFDI cfdi, String rfc)
            throws IOException {
        String fecha = String.valueOf(cfdi.getFecha());
        String rutaCom = FilesPath.pathGenerator(rfc,
                "M01", "M01-AL", "M01-AL01", fecha.substring(0, 4),
                obtenerNombreMes(Integer.parseInt(fecha.substring(5, 7))), CFDI_RECEPTOR, name);
        JSONObject body = FilesPath.saveFile(inputStream, rutaCom, false);

        return body.getString(ARCHIVO_RUTA);
    }

    public boolean isEsSubida() {
        return esSubida;
    }

    public void setEsSubida(boolean esSubida) {
        this.esSubida = esSubida;
    }

}