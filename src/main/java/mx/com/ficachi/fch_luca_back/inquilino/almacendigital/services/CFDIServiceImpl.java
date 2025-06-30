package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.*;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Generar;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Fechas.obtenerNombreMes;

@Service
public class CFDIServiceImpl implements CFDIService{

    private final DatosCFDIXMLRepository datosCFDIXMLRepo;
    private final SessionService sessionServ;
    private final CFDIGuardadoService cfdiGuardadoServ;
    private final UsuarioRepository usuarioRepo;

    private final ExecutorService executorService = Executors.newCachedThreadPool();

    Logger logger = Logger.getLogger(CFDIServiceImpl.class.getName());

    public CFDIServiceImpl(DatosCFDIXMLRepository datosCFDIXMLRepo, SessionService sessionServ,
                           CFDIGuardadoService cfdiGuardadoServ, UsuarioRepository usuarioRepo) {
        this.datosCFDIXMLRepo = datosCFDIXMLRepo;
        this.sessionServ = sessionServ;
        this.cfdiGuardadoServ = cfdiGuardadoServ;
        this.usuarioRepo = usuarioRepo;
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
    public void subirCFDIs(MultipartFile[] files, List<File> filesZip, SolicitudCrearBotDTO solicitud, String idBotDescarga) {
        boolean esBot = idBotDescarga != null;
        String botId = esBot ? idBotDescarga : UUID.randomUUID().toString();
        String usuario = TenantContext.getCurrentUser();
        String rfc = solicitud.getRfc();
        String month = solicitud.getMonth();
        String year = solicitud.getYear();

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
            Long idUsuario = usuarioRepo.findIDPorCorreo(usuario);

            try {
                sessionServ.registerBot(rfc, botId, month, year);

                procesarArchivos(archivosTemporales, solicitud, archivosProcesados, archivosValidos, archivosInvalidos,
                        key, botId);

                cfdiGuardadoServ.guardarCFDIsProcesadosConRollback(archivosProcesados, archivosValidos, botId, idUsuario,
                        archivosTemporales.size());

                cargarResultadoFinal(body, archivosValidos, archivosInvalidos, botId, year, month);
                ConexionSATImpl.setResultado(key, body);

            } catch (Exception e) {
                String mensajeDeError = e.getMessage();
                logger.log(Level.SEVERE, mensajeDeError, e);
                ConexionSATImpl.setErrorDeProceso(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
                        botId, MENSAJE_ERROR_SUBIDACFDIS));
            } finally {
                limpiezaDeArchivosTemporales(archivosTemporales, esBot, rfc);
                ConexionSATImpl.eliminarHiloPorId(keyProceso);
                if (Thread.currentThread().isInterrupted()) {
                    ConexionSATImpl.setErrorDeProceso(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
                            botId, MENSAJE_ERROR_BOT));
                }
                TenantContext.clear();
            }
        });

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
            sessionServ.registerSubidaBot(porcentaje, i + 1, total, botId);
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
        body.put(KEY_VALIDO, archivosValidos);
        body.put(KEY_INVALIDO, archivosInvalidos);
        body.put(CADENA_IDBOT, botId);
        body.put(CADENA_YEAR, year);
        body.put(CADENA_MONTH, obtenerNombreMes(Integer.parseInt(month)));
        body.put(KEY_TOTALVALIDOS, archivosValidos.size());
        body.put(KEY_TOTALINVALIDOS, archivosInvalidos.size());
        body.put(KEY_TOTALPROCESADOS, archivosValidos.size() + archivosInvalidos.size());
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

        if(procesado.esValido()){
            if(yaExiste || procesado.isExiste()){
                archivosValidos.add(String.format(MENSAJE_EXITO_CONCATENADO_CFDI_SUBIDA, procesado.getNombreOriginal()));
            } else {
                archivosProcesados.add(procesado);
                uuids.add(uuidProcesado);
            }
        } else {
            archivosInvalidos.add(procesado.getMensajeError());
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
        if (esBot){
            FilesPath.controlDeCarpetaDescargaMasiva(rfc, false);
        } else {
            for (File temp : archivosTemporales) {
                if (temp.exists()) temp.delete();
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
     *
     * @param suelto     Archivo a revisar donde se procedencia es de un MultiPartFile.
     * @param comprimido Archivo a revisar que procede de un File.
     * @param solicitud Contiene el mes y año seleccionados y el rfc del solicitante.
     */
    @Override
    public CFDIProcesado validacionesDeCFDI(File suelto, File comprimido, String fileName, SolicitudCrearBotDTO solicitud)
            throws IOException {
        CFDIProcesado procesado = new CFDIProcesado();

        if (fileName == null || fileName.isBlank()) {
            procesado.setMensajeError(MENSAJE_ERROR_ARCHIVOVACIO);
            return procesado;
        }
        if (!fileName.endsWith(EXTENSION_XML)) {
            procesado.setMensajeError(String.format(MENSAJE_ERROR_CONCATENADO_CFDI_XML, fileName));
            return procesado;
        }

        if(suelto == null){
            return subirCFDI(convertirFileAInputStream(comprimido), convertirFileAInputStream(comprimido),
                    fileName, solicitud);
        } else {
            return subirCFDI(convertirFileAInputStream(suelto), convertirFileAInputStream(suelto), fileName, solicitud);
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
     *  invalido.</li>
     */
    @Override
    public CFDIProcesado subirCFDI(InputStream fileRead, InputStream fileSave, String name, SolicitudCrearBotDTO solicitud) {
        XmlMapper mapeoDeXML = new XmlMapper();
        mapeoDeXML.registerModule(new JavaTimeModule());
        String nameNegrita = String.format(CONCATENAMIENTO_NEGRITAHTML, name);
        String rfc = solicitud.getRfc();
        String month = solicitud.getMonth();
        String year = solicitud.getYear();
        CFDIProcesado procesado = new CFDIProcesado();

        try {
            CFDI cfdi = mapeoDeXML.readValue(fileRead, CFDI.class);

            logger.info(cfdi.toString());

            if(!cfdi.getVersion().equals(CADENA_VERSION4)){
                procesado.setMensajeError(String.format(MENSAJE_ERROR_CONCATENADO_CFDI_VERSION, nameNegrita));
                return procesado;
            }

            if(!cfdi.getReceptor().getRfc().equals(rfc)){
                procesado.setMensajeError(String.format(MENSAJE_ERROR_CONCATENADO_CFDI_RECEPTOR, nameNegrita));
                return procesado;
            }

            String fecha = String.valueOf(cfdi.getComplemento().getTimbreFiscalDigital().getFechaTimbrado());

            if(!fecha.substring(0, 4).equals(year)){
                procesado.setMensajeError(String.format(MENSAJE_ERROR_CONCATENADO_CFDI_EJERCICIO, nameNegrita));
                return procesado;
            }

            if(!Objects.equals(Integer.valueOf(fecha.substring(5, 7)), Integer.valueOf(month))){
                procesado.setMensajeError(String.format(MENSAJE_ERROR_CONCATENADO_CFDI_PERIODO, nameNegrita));
                return procesado;
            }

            String uuidOriginal = cfdi.getComplemento().getTimbreFiscalDigital().getUuid();

            if(datosCFDIXMLRepo.existPorUUID(uuidOriginal) != 0){
//               procesado.setMensajeError(String.format(MENSAJE_ERROR_CONCATENADO_CFDI_EXISTENTE, nameNegrita));
               procesado.setExiste(true);
               return procesado;
            }

            if(!CONJUNTO_TIPOSCFDIVALIDOS.contains(cfdi.getTipoDeComprobante())){
                procesado.setMensajeError(String.format(MENSAJE_ERROR_CONCATENADO_CFDI_TIPO, nameNegrita));
                return procesado;
            }
            procesado.setUuid(uuidOriginal);
            procesado.setCfdi(cfdi);
            procesado.setRutaArchivo(guardarArchivoCFDI(fileSave, uuidOriginal + EXTENSION_XML, cfdi, rfc));

            return procesado;
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            procesado.setMensajeError(String.format(MENSAJE_ERROR_CONCATENADO_CFDI_XML, nameNegrita));
            return procesado;
        }
    }

    /**
     * Se encarga de subir el archivo al servidor cambiandole el nombre para darle el formato correcto.
     * @param inputStream Archivo a subir al servidor.
     * @param name Nombre que se le va a asignar al documento ('UUID' + .xml).
     * @return Identificaodr de la tabla archivos que ahora tiene el archivo subido.
     */
    private String guardarArchivoCFDI(InputStream inputStream, String name, CFDI cfdi, String rfc) throws IOException {
        String fecha = String.valueOf(cfdi.getFecha());
        String rutaCom = FilesPath.pathGenerator(rfc,
                "M01", "M01-AL", "M01-AL01", fecha.substring(0, 4),
                obtenerNombreMes(Integer.valueOf(fecha.substring(5, 7))), CFDI_RECEPTOR, name);
        JSONObject body = FilesPath.saveFile(inputStream, rutaCom, false);

        return body.getString(ARCHIVO_RUTA);
    }

}