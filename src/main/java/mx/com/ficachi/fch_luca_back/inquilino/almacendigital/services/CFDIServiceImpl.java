package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.*;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.CatalogoCFDIRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.JerarquiaCFDIRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.Archivo;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.ArchivoRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.service.TipoRegimenServiceImpl;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDateTime;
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
    private final CatalogoCFDIRepository catalogoCFDIRepo;
    private final JerarquiaCFDIRepository jerarquiaCFDIRepo;
    private final ArchivoRepository archivoRepo;
    private final DetallesXMLRepository detallesXMLRepo;
    private final TipoRegimenServiceImpl tipoRegimenServ;
    private final UsuarioRepository usuarioRepo;
    private final SessionService sessionServ;

    private final ExecutorService executorService = Executors.newCachedThreadPool();

    Logger logger = Logger.getLogger(CFDIServiceImpl.class.getName());

    public CFDIServiceImpl(DatosCFDIXMLRepository datosCFDIXMLRepo, CatalogoCFDIRepository catalogoCFDIRepo,
                           JerarquiaCFDIRepository jerarquiaCFDIRepo, ArchivoRepository archivoRepo,
                           DetallesXMLRepository detallesXMLRepo, TipoRegimenServiceImpl tipoRegimenServ,
                           UsuarioRepository usuarioRepo, SessionService sessionServ) {
        this.datosCFDIXMLRepo = datosCFDIXMLRepo;
        this.catalogoCFDIRepo = catalogoCFDIRepo;
        this.jerarquiaCFDIRepo = jerarquiaCFDIRepo;
        this.archivoRepo = archivoRepo;
        this.detallesXMLRepo = detallesXMLRepo;
        this.tipoRegimenServ = tipoRegimenServ;
        this.usuarioRepo = usuarioRepo;
        this.sessionServ = sessionServ;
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
     * @param month Mes a procesar.
     * @param year  Año a procesar.
     * @param idBotDescarga Cuando el proceso se manda a llamar desde la descarga este valor no será null.
     */
    @Override
    public void subirCFDIs(MultipartFile[] files, List<File> filesZip, String month, String year, String idBotDescarga) {
        // Se obtienen datos del usuario actual
        String rfc = TenantContext.getCurrentRfc();
        boolean esBot = idBotDescarga != null;
        String botId = esBot ? idBotDescarga : UUID.randomUUID().toString();
        String usuario = TenantContext.getCurrentUser();


        // Claves para identificar el proceso actual
        String key = String.format(CONCATENACIONCONARROBA_2_VALORES, rfc.toUpperCase(), usuario);
        String keyProceso = String.format(CONCATENACIONCONARROBA_2_VALORES, botId, usuario);

        // Limpieza previa de resultados anteriores
        ConexionSATImpl.eliminarResultado(key);

        // Conversión de MultipartFile a archivos temporales
        List<File> archivosTemporales = filesZip == null ? clonarArchivosTemporales(files) : filesZip;

        // Actualización del total real de archivos procesables
        sessionServ.registerSubidaBot(1, 0, archivosTemporales.size(), botId);

        // Hilo asíncrono para procesar la subida
        Future<?> hilo = executorService.submit(() -> {
            TenantContext.setCurrentUserByCorreo(usuario); // Probablemente sea necesario moverlos a más profundidad o setearlos en las consultas.
            TenantContext.setCurrentTenant(CADENA_PRETENANT + rfc); // Probablemente sea necesario moverlos a más profundidad o setearlos en las consultas.
            Map<String, Object> body = new HashMap<>();
            List<String> archivosInvalidos = new ArrayList<>();
            List<String> archivosValidos = new ArrayList<>();
            Long idUsuario = usuarioRepo.findIDPorCorreo(usuario);
            int total = archivosTemporales.size();
            int i = 0;

            try {
                sessionServ.registerBot(rfc, botId, month, year);

                for (File file : archivosTemporales) {
                    // Verifica si el proceso fue detenido
                    if (deteccionDeInterrupcionDeHilo(key, botId)) return;

                    // Extrae el nombre original para mostrarlo al usuario
                    int firstAt = file.getName().indexOf(CARACTER_ARROBA);
                    String nombreOriginal = file.getName().substring(firstAt + 1);

                    // Valida el archivo CFDI
                    validacionesDeCFDI(file, null, nombreOriginal, archivosInvalidos, archivosValidos,
                            idUsuario, month, year, rfc);

                    if (deteccionDeInterrupcionDeHilo(key, botId)) return;

                    // Registro del progreso
                    sessionServ.registerBot(rfc, botId, month, year);
                    i++;
                    int porcentaje = (int) Math.round((i * 100.0) / total);
                    sessionServ.registerSubidaBot(porcentaje, i, total, botId);
                }

                // Resultado final de archivos válidos e inválidos
                body.put(KEY_VALIDO, archivosValidos);
                body.put(KEY_INVALIDO, archivosInvalidos);
                body.put(CADENA_IDBOT, botId);
                body.put(CADENA_YEAR, year);
                body.put(CADENA_MONTH, obtenerNombreMes(Integer.parseInt(month)));
                ConexionSATImpl.setResultado(key, body);

            } catch (IOException e) {
                logger.log(Level.SEVERE, e.getMessage(), e);
                sessionServ.registerSubidaBot(-1, 0, 0, botId);
                ConexionSATImpl.setErrorDeProceso(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
                        botId, "Ocurrió un error al subir los CFDIs."));
            } finally {
                limpiezaDeArchivosTemporales(archivosTemporales, esBot, rfc);
                ConexionSATImpl.eliminarHiloPorId(keyProceso);
                if (Thread.currentThread().isInterrupted()) {
                    ConexionSATImpl.setErrorDeProceso(key, String.format(CONCATENACIONCONARROBA_2_VALORES,
                            botId, MENSAJE_ERROR_BOT));
                }
            }
        });

        // Registro del hilo en ejecución
        ConexionSATImpl.setHilo(keyProceso, hilo);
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
     * @param invalidos   Lista que almacena cadenas referentes a archivos invalidos.
     * @param validos   Lista que almacena cadenas referentes a archivos validos.
     * @param id         Identificador del usuario general que subio el archivo.
     */
    @Override
    public void validacionesDeCFDI(File suelto, File comprimido, String fileName, List<String> invalidos,
                                   List<String> validos, Long id, String month, String year, String rfc) throws IOException {
        String resultado;

        if (fileName == null || fileName.isBlank()) {
            invalidos.add("El archivo no se recibió correctamente.");
            return;
        }
        if (!fileName.endsWith(EXTENSION_XML)) {
            invalidos.add("El archivo <strong>" + fileName + "</strong> no es de tipo '<strong>XML</strong>'.");
            return;
        }

        if(suelto == null){
            resultado = subirCFDI(convertirFileAInputStream(comprimido), convertirFileAInputStream(comprimido),
                    fileName, id, month, year, rfc);
        } else {
            resultado = subirCFDI(convertirFileAInputStream(suelto), convertirFileAInputStream(suelto),
                    fileName, id, month, year, rfc);
        }

        if(resultado == null){

            validos.add("El archivo <strong>" + fileName + "</strong> se subió correctamente.");
        } else {
            invalidos.add(resultado);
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
     * @param id Identificador del usuario general que subio el archivo.
     * @return <li>null - Se subío correctamente.</li> <li>Otro mensaje - Indica el problema que hice que le archivo fuera
     *  invalido.</li>
     */
    @Override
    public String subirCFDI(InputStream fileRead, InputStream fileSave, String name, Long id, String month,  String year,
                            String rfc)
            throws IOException {
        String resultado;
        XmlMapper mapeoDeXML = new XmlMapper();
        mapeoDeXML.registerModule(new JavaTimeModule());
        Set<String> tiposValidos = Set.of("I", "E", "P");
        String nameNegrita = "<strong>" + name + "</strong>";
        try {
            CFDI cfdi = mapeoDeXML.readValue(fileRead, CFDI.class);

            logger.log(Level.INFO, cfdi.toString());

            if(!cfdi.getVersion().equals("4.0")){
                resultado = nameNegrita + " : El CFDI no es versión 4.0.";
                return resultado;
            }

            if(!cfdi.getReceptor().getRfc().equals(rfc)){
                resultado = nameNegrita + " : El RFC del receptor no coincide con la empresa actual.";
                return resultado;
            }

            String fecha = String.valueOf(cfdi.getComplemento().getTimbreFiscalDigital().getFechaTimbrado());

            if(!fecha.substring(0, 4).equals(year)){
                resultado = nameNegrita + " : El ejercicio no correponde con el seleccionado en la tabla.";
                return resultado;
            }

            if(!Objects.equals(Integer.valueOf(fecha.substring(5, 7)), Integer.valueOf(month))){
                resultado = nameNegrita + " : El periodo no corresponde con el seleccionado en la tabla";
                return resultado;
            }

           if(datosCFDIXMLRepo.existPorUUID(cfdi.getComplemento().getTimbreFiscalDigital().getUuid()) != 0){
//                resultado = nameNegrita + " : El CFDI ya existe en la BD.";
               return null;
           }

            if(!tiposValidos.contains(cfdi.getTipoDeComprobante())){
                resultado = nameNegrita + " : El tipo de comprobante del CFDI ingresado no es admitido.";
                return resultado;
            }

            String uuidOriginal = cfdi.getComplemento().getTimbreFiscalDigital().getUuid();

            guardarCatalogodeCFDI(uuidOriginal, false);
            cfdi.setIdArchivo(guardarArchivoCFDI(fileSave, uuidOriginal + EXTENSION_XML, cfdi, rfc));
            cfdi.setIdUsuarioGeneral(id);
            guardarDatosCFDI(cfdi);
            guardarRelaciones(cfdi, uuidOriginal);
            return null;
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            return nameNegrita + " : No es un archivo XML valido.";
        }
    }

    /**
     * Se verifica el tipo de comprobante para luego comprobar si cuenta con relaciones, donde en caso de ser así se
     *  suben a catalogo_cfdi para luego relacionarlo en jerarquia_cfdi.
     * @param cfdi Objeto que contiene toda la información extraida del CFDI.
     * @param uuidOriginal Identificador del archivo que se esta subiendo ahora mismo.
     */
    private void guardarRelaciones(CFDI cfdi, String uuidOriginal) {
        if(cfdi.getTipoDeComprobante().equals("P")){
            if(cfdi.getComplemento().getPagos() != null){
                cfdi.getComplemento().getPagos().getPago().getDoctoRelacionado().forEach(relacion -> {
                    String uuidRelacion = relacion.getIdDocumento();
                    guardarCatalogodeCFDI(uuidRelacion, true);
                    guardarJerarquiaCFDI(uuidOriginal, uuidRelacion, "P01");
                });
            }
        } else {
            if(cfdi.getCfdiRelacionados() != null){
                cfdi.getCfdiRelacionados().forEach(relacion -> {
                    String uuidRelacion = relacion.getRelacionado().getUuid();
                    guardarCatalogodeCFDI(uuidRelacion, true);
                    guardarJerarquiaCFDI(uuidOriginal, uuidRelacion, relacion.getTipoRelacion());
                });
            }
        }
    }

    /**
     * Se encarga de subir el archivo al servidor cambiandole el nombre para darle el formato correcto.
     * @param inputStream Archivo a subir al servidor.
     * @param name Nombre que se le va a asignar al documento ('UUID' + .xml).
     * @return Identificaodr de la tabla archivos que ahora tiene el archivo subido.
     */
    private Long guardarArchivoCFDI(InputStream inputStream, String name, CFDI cfdi, String rfc) throws IOException {
        String fecha = String.valueOf(cfdi.getComplemento().getTimbreFiscalDigital().getFechaTimbrado());
        String rutaCom = FilesPath.pathGenerator(rfc,
                "M01", "M01-AL", "M01-AL01", fecha.substring(0, 4),
                obtenerNombreMes(Integer.valueOf(fecha.substring(5, 7))), CFDI_RECEPTOR, name);
        JSONObject body = FilesPath.saveFile(inputStream, rutaCom, false);
        Archivo nuevo = new Archivo();

        nuevo.setNombre(body.getString(KEY_NOMBREARCHIVO));
        nuevo.setRuta(body.getString(ARCHIVO_RUTA));
        archivoRepo.save(nuevo);
        return nuevo.getIdArchivo();
    }

    /**
     * Se encarga de extraer todos los datos necesarios del CFDI para subirlo a la tabla datos_cfdi_xml.
     * @param cfdi Objeto que extrajo toda la información del CFDI.
     */
    private void guardarDatosCFDI(CFDI cfdi) {
        DatosCFDIXML nuevo = new DatosCFDIXML();

        String uuidActual = cfdi.getComplemento().getTimbreFiscalDigital().getUuid();
        nuevo.setIdCatalogoCfdi(uuidActual);
        nuevo.setIdMoneda(cfdi.getMoneda());
        nuevo.setIdFormaPago(cfdi.getFormaPago());
        nuevo.setIdArchivo(cfdi.getIdArchivo());
        nuevo.setIdUsuarioGeneral(cfdi.getIdUsuarioGeneral());
        nuevo.setFechaTimbrado(cfdi.getComplemento().getTimbreFiscalDigital().getFechaTimbrado());
        nuevo.setFechaAlta(LocalDateTime.now().minusHours(6));
        nuevo.setRfcEmisor(cfdi.getEmisor().getRfc());
        if(tipoRegimenServ.obtenerPorFisica(cfdi.getEmisor().getRegimen(), 0).isEmpty()){
            nuevo.setRazonSocial(cfdi.getEmisor().getNombre());
        } else {
            nuevo.setNombreCompleto(cfdi.getEmisor().getNombre());
        }
        nuevo.setRfcReceptor(cfdi.getReceptor().getRfc());
        nuevo.setTotal(cfdi.getTotal());
        nuevo.setEstatusSat(jerarquiaCFDIRepo.validarRelacionPorUUID(uuidActual));
        nuevo.setEstatus(nuevo.getEstatusSat());
        nuevo.setSerie(cfdi.getSerie());
        nuevo.setFolio(cfdi.getFolio());
        nuevo.setTipoComprobante(cfdi.getTipoDeComprobante());
        nuevo.setMetodoPago(cfdi.getMetodoPago());
        nuevo.setSubtotal(cfdi.getSubTotal());
        Impuestos imps = cfdi.getImpuestos();

        if(imps != null){
            Retencion reten = imps.getRetencion();
            Traslado trasl = imps.getTrasladado();

            if(reten != null){
                nuevo.setImpuestoRetenidoIsr(reten.getIsr());
                nuevo.setImpuestosRetenidoIva(reten.getIva());
                nuevo.setImpuestoRetenidoIeps(reten.getIeps());
            }
            if(trasl != null){
                nuevo.setImpuestosTrasladadoIva(trasl.getIva());
                nuevo.setImpuestoTrasladadoIeps(trasl.getIeps());
            }
        }
        ImpuestosLocales impsLoc = cfdi.getComplemento().getImpuestosLocales();

        if(impsLoc != null){
            BigDecimal retLoc = impsLoc.getTotaldeRetenciones();
            BigDecimal trasLoc = impsLoc.getTotaldeTraslados();

            if(retLoc != null){
                nuevo.setImpuestosRetenidoLocal(retLoc);
            }
            if(trasLoc != null){
                nuevo.setImpuestosTrasladadoLocal(trasLoc);
            }
        }

        if(cfdi.getDescuento() != null) {
            nuevo.setDescuento(cfdi.getDescuento());
        }
        datosCFDIXMLRepo.save(nuevo);
        guardarDetallesXML(cfdi, nuevo.getIdDatoCfdiXml());
    }

    /**
     * Se encarga de extraer todos los datos necesarios del CFDI para subirlo a la tabla detalles_xml.
     * @param cfdi Objeto que extrajo toda la información del CFDI.
     * @param id Identificador del objeto DatosCFDIXML.
     */
    private void guardarDetallesXML(CFDI cfdi, Long id) {
        cfdi.getConcepto().getValores().forEach(ccpt -> {
            DetallesXML nuevo = new DetallesXML();

            nuevo.setIdDatoCfdiXml(id);
            nuevo.setProducto(ccpt.getDescripcion());
            nuevo.setIdUnidadMedida(ccpt.getClaveUnidad());
            nuevo.setIdClaveProductoServicio(ccpt.getClaveProdServ());
            nuevo.setCantidad(ccpt.getCantidad());
            nuevo.setPrecioUnitario(ccpt.getValorUnitario());
            nuevo.setSubtotal(ccpt.getSubTotal());
            if(ccpt.getDescuento() != null){
                nuevo.setDescuento(ccpt.getDescuento());
            }
            Impuestos imps = ccpt.getImpuestos();

            if(imps != null){
                Retencion reten = imps.getRetencion();
                Traslado trasl = imps.getTrasladado();

                if(trasl != null){
                    nuevo.setImpuestoTrasladadoIva(trasl.getIva());
                    nuevo.setImpuestoTrasladadoIeps(trasl.getIeps());
                }
                if(reten != null){
                    nuevo.setImpuestoTrasladadoIva(reten.getIva());
                    nuevo.setImpuestoRetenidoIsr(reten.getIsr());
                    nuevo.setImpuestoTrasladadoIeps(reten.getIeps());
                }
            }
            nuevo.setTotal(ccpt.getTotal());
            detallesXMLRepo.save(nuevo);
        });

    }

    /**
     * Se encarga de subir un nuevo valor para la tabla catalogo_cfdi a partir de los pocos datos que se pueden extraer
     *  de las relaciones en un CFDI, siendo que para asignarle el estatus se toma en cuenta primero si el nuevo valor
     *  que se subira a la tabla proviene de una relación, en caso que sea así entonces se comprueba su existencia para
     *  decidir el estatus que se le asignara, pero si no lo es entonces simplemente se le asigna un 1 indicando que
     *  sus datos se encuentran en datos_cfdi_xml.
     * @param uuid Identificador del CFDI.
     * @param relacionado Valor que indica si el CFDI se obtuvo por relación o del propio CFDI que se esta subiendo.
     */
    private void guardarCatalogodeCFDI(String uuid, boolean relacionado) {
        CatalogoCFDI nuevo = new CatalogoCFDI();

        nuevo.setEstatus(relacionado ? catalogoCFDIRepo.getEstatusPorExistencia(uuid) : 1);
        nuevo.setIdCatalogoCfdi(uuid);
        catalogoCFDIRepo.save(nuevo);
    }

    /**
     * Se encarga de guardar la relación entre 2 CFDIs con ayuda de sus identifacadores y el tipo de la relación que
     *  tienen.
     * @param uuidOr Identificador del CFDI que se esta leyendo actualmente.
     * @param uuidRel Identificador del CFDI que esta relacionado al CFDI antes mencionado.
     * @param tipo identificador del tipo de relación que tienen los CFDIs.
     */
    private void guardarJerarquiaCFDI(String uuidOr, String uuidRel, String tipo){
        JerarquiaCFDI nuevo = new JerarquiaCFDI();

        nuevo.setIdCatalogoCfdiSuperior(uuidRel);
        nuevo.setIdCatalogoCfdi(uuidOr);
        nuevo.setIdTipoRelacionCfdi(tipo);
        if(tipo.equals("04") && datosCFDIXMLRepo.existPorUUID(uuidRel) > 0){
            datosCFDIXMLRepo.actualizarEstatusSistemaANDSAT(uuidRel, 0);
        }
        jerarquiaCFDIRepo.save(nuevo);
    }

}