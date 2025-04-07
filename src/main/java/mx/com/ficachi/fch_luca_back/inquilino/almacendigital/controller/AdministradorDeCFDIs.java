package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controller;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.Main;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.CFDIService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.ConexionSAT;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.security.*;
import java.security.cert.CertificateException;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@RestController
@RequestMapping( "/fch-luca/cfdi" )
public class AdministradorDeCFDIs {

    private final CFDIService cfdiServ;
    private final ConexionSAT conexionSATServ;
    private final EmpresaRepository empresaRepo;
    private final UsuarioRepository usuarioRepo;

    Logger logger = Logger.getLogger(AdministradorDeCFDIs.class.getName());

    public AdministradorDeCFDIs(CFDIService cfdiServ, ConexionSAT conexionSATServ,
                                EmpresaRepository empresaRepo, UsuarioRepository usuarioRepo) {
        this.cfdiServ = cfdiServ;
        this.conexionSATServ = conexionSATServ;
        this.empresaRepo = empresaRepo;
        this.usuarioRepo = usuarioRepo;
    }

    /**
     * Endpoint para validar un certificado (.cer) antes de subirlo.
     */
    @PostMapping("/validar-certificado")
    public ResponseEntity<?> validarCertificado(@RequestParam("certificado") MultipartFile certificado) {
        try {
            if (certificado == null || !StringUtils.hasText(certificado.getOriginalFilename())){
                return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_VACIO, KEY_MENSAJE,
                        "Debe seleccionar el archivo .cer para continuar."));
            }
            if(!certificado.getOriginalFilename().endsWith(EXTENSION_CER)){
                return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_SNFORMATO, KEY_MENSAJE,
                        "Cargue un archivo con extensión .cer"));
            }
            return ResponseEntity.ok(Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, "Archivo Valido."));
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al validar certificado", e);
            return ResponseEntity.status(500).body(Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,
                    "Error interno en la validación."));
        }
    }

    /**
     * Endpoint para validar una llave (.key) antes de subirlo.
     */
    @PostMapping("/validar-key")
    public ResponseEntity<?> validarLlave(@RequestParam("llave") MultipartFile llave) {
        try {
            if (llave == null || !StringUtils.hasText(llave.getOriginalFilename())){
                return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_VACIO, KEY_MENSAJE,
                        "Debe seleccionar el archivo .key para continuar."));
            }
            if(!llave.getOriginalFilename().endsWith(EXTENSION_KEY)){
                return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_SNFORMATO, KEY_MENSAJE,
                        "Cargue un archivo con extensión .key"));
            }
            return ResponseEntity.ok(Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, "Archivo Valido."));
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al validar llave", e);
            return ResponseEntity.status(500).body(Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, "Error interno en la validación."));
        }
    }


    /**
     * Verificamos que existan las credenciales del SAT del usuario actual (.cer y .key).
     */
    @GetMapping("/validar-credenciales")
    public ResponseEntity<?> existenCredencialesSAT() {
        Map<String,Object> body = new HashMap<>();
        try {
            body = conexionSATServ.buscarCredenciales();

            return ResponseEntity.ok(body);
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            body.put(KEY_MENSAJE, e.getMessage());
            return ResponseEntity.status(500).body(body);
        }
    }

    /**
     * Endpoint para subir credenciales del SAT (.key y .cer).
     */
    @PostMapping("/subir-credenciales")
    public ResponseEntity<?> ingresarCredencialesSAT(@RequestParam("credenciales") MultipartFile[] credenciales) {
        try {
            Map<String, Object> response;

            // Mapear archivos a sus respectivas variables
            Map<String, MultipartFile> archivos = Arrays.stream(credenciales)
                    .filter(cred -> cred.getOriginalFilename().endsWith(EXTENSION_KEY) ||
                            cred.getOriginalFilename().endsWith(EXTENSION_CER))
                    .collect(Collectors.toMap(
                            cred -> cred.getOriginalFilename().endsWith(EXTENSION_KEY) ? EMPRESA_CLAVEPRIVADA
                                    : EMPRESA_CERTIFICADODIGITAL,
                            cred -> cred
                    ));

            // Validaciones para que se conserve la integridad.
            response = validarArchivosDeCredencialesSAT(credenciales, archivos);

            if(!response.isEmpty()){
                return ResponseEntity.badRequest().body(response);
            }

            // Procesar credenciales con el servicio de conexión SAT
            response = conexionSATServ.subirCredenciales(
                    archivos.get(EMPRESA_CLAVEPRIVADA).getInputStream(),
                    archivos.get(EMPRESA_CERTIFICADODIGITAL).getInputStream()
            );

            if(!response.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
                return ResponseEntity.badRequest().body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    /**
     * Se encarga de revisar los archivos para saber si son los correctos  y avanzar en el proceso.
     * @param credenciales Lista de archivos.
     * @param archivos Lista filtrada de archivos.
     */
    private Map<String, Object> validarArchivosDeCredencialesSAT(MultipartFile[] credenciales,
                                                                 Map<String, MultipartFile> archivos) {
        // Validar que se reciban exactamente dos archivos
        if (credenciales == null || credenciales.length != 2) {
            return Map.of(KEY_ESTATUS, CODIGO_VACIO, KEY_MENSAJE,
                    "Se requieren exactamente dos archivos (.key y .cer).");
        }

        // Validar que ambos archivos hayan sido proporcionados
        if (!archivos.containsKey(EMPRESA_CLAVEPRIVADA) || !archivos.containsKey(EMPRESA_CERTIFICADODIGITAL)) {
            return Map.of(KEY_ESTATUS, CODIGO_SNFORMATO, KEY_MENSAJE, "Se requieren archivos con extensión .key y .cer.");
        }
        return Map.of();
    }


    /**
     * Permite leer los archivos y filtrarlos para solo dejar los XML de CFDIs validos.
     * @param files Archivos a subir.
     */
    @PostMapping("/subir-cfdi")
    public ResponseEntity<?> subirCFDI(@RequestParam("files") MultipartFile[] files) {
        try {
            Map<String,Object> body = new HashMap<String,Object>();
            List<String> archInva = new ArrayList<>();
            List<String> archVali = new ArrayList<>();
            Long idUsuario = usuarioRepo.findIDPorCorreo(TenantContext.getCurrentUser());

            if (files == null || files.length == 0) {
                body.put("Estatus", 1);
                body.put("Detalle", "No se recibieron archivos.");
                return ResponseEntity.badRequest().body(body);
            }

            for (MultipartFile file : files) {
                if (validacionesDeCFDI(file, null, file.getOriginalFilename(), archInva, archVali, idUsuario)) {
                }
            }

            body.put("Validos", archVali);
            body.put("Invalidos", archInva);

            return ResponseEntity.ok(body);
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    /**
     * Se hacen las validaciones iniciales que nos permiten asegurar que el archivo subido sea valido para luego
     *  revisarlo como un CFDI.
     * @param suelto Archivo a revisar donde se procedencia es de un MultiPartFile.
     * @param comprimido Archivo a revisar que procede de un File.
     * @param archInva Lista que almacena cadenas referentes a archivos invalidos.
     * @param archVali Lista que almacena cadenas referentes a archivos validos.
     * @param id Identificador del usuario general que subio el archivo.
     * @return <li>True - No es valido.</li> <li>False - Es valido.</li>
     */
    private boolean validacionesDeCFDI(MultipartFile suelto, File comprimido, String fileName, List<String> archInva,
                                       List<String> archVali, Long id) throws IOException {
        String resultado;
        if (fileName == null || fileName.isBlank()) {
            archInva.add("No se recibío el archivo.");
            return true;
        }
        if (!fileName.endsWith(".xml")) {
            archInva.add("El archivo <strong>" + fileName + "</strong> no es de tipo '<strong>XML</strong>'.");
            return true;
        }

        if(suelto == null){
            resultado = cfdiServ.subirCFDI(convertirFileAInputStream(comprimido), convertirFileAInputStream(comprimido),
                    fileName, id);
        } else {
            resultado = cfdiServ.subirCFDI(suelto.getInputStream(), suelto.getInputStream(), fileName, id);
        }

        if(resultado == null){

            archVali.add("El archivo <strong>" + fileName + "</strong> se subió correctamente.");
        } else {
            archInva.add(resultado);
        }
        return false;
    }

    /**
     * Permite extraer archivos de un ZIP y filtrarlos para solo dejar los XML de CFDIs validos.
     * @param zipFile Archivo de tipo ZIP.
     */
    @PostMapping("/subir-cfdi-zip")
    public ResponseEntity<?> subirCFDIDesdeZip(@RequestParam("file") MultipartFile zipFile) {
        try {
            Map<String, Object> body = new HashMap<>();
            String name = zipFile.getOriginalFilename();

            if (zipFile.isEmpty()) {
                body.put("Estatus", 1);
                body.put("Detalle", "No se recibio el archivo.");
                return ResponseEntity.badRequest().body(body);
            }
            if (!name.endsWith(".zip")) {
                body.put("Estatus", 2);
                body.put("Detalle", "El archivo <strong>" + name + "</strong> no es de tipo '<strong>ZIP</strong>'.");
                return ResponseEntity.badRequest().body(body);
            }

            List<File> extractedFiles = unzip(zipFile);
            List<String> archInva = new ArrayList<>();
            List<String> archVali = new ArrayList<>();
            Long idUsuario = usuarioRepo.findIDPorCorreo(TenantContext.getCurrentUser());

            for (File file : extractedFiles) {
                if (validacionesDeCFDI(null, file, file.getName(), archInva, archVali, idUsuario)) continue;
            }

            body.put("Validos", archVali);
            body.put("Invalidos", archInva);

            return ResponseEntity.ok(body);
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    /**
     * Descomprime el ZIP que recibe y lo convierte en una lista de objetos File.
     * @param zipFile Archivo a descomprimir.
     */
    private List<File> unzip(MultipartFile zipFile) throws IOException {
        List<File> extractedFiles = new ArrayList<>();
        File tempDir = Files.createTempDirectory("uploaded_cfdi").toFile();

        try (ZipInputStream zis = new ZipInputStream(zipFile.getInputStream())) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                File newFile = new File(tempDir, entry.getName());
                if (entry.isDirectory()) {
                    newFile.mkdirs();
                    continue;
                }

                try (FileOutputStream fos = new FileOutputStream(newFile)) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        fos.write(buffer, 0, len);
                    }
                }
                extractedFiles.add(newFile);
            }
        }
        return extractedFiles;
    }

    /**
     * Convierte un objeto de File a InputStream.
     * @param file Objeto a convertir.
     */
    public static InputStream convertirFileAInputStream(File file) throws IOException {
        return Files.newInputStream(file.toPath());
    }

    /**
     * Este método es el que hace uso de los servicios web del SAT por medio de solicitudes SOAP, es completamente funcional
     *  sin embargo, solo es la estructura base, así que le hace falta darle un formato más modular para que se adapte al
     *  sistema, del mismo modo solicita muchos parametros ya que esta desarrollado para hacer pruebas, actualmente hay
     *  partes comentadas para evitar hacer solicitudes y solo deje la autenticación, verificación y descarga.
     *  NOTA: Recomiendo que antes de mover algo te informes sobre este manejo de solicitudes ya que si se hace un uso
     *  incorrecto podría causar penitencias por parte del SAT, así que se debe interactuar con precaución.
     * @param certificado Archivo .pfx que es la combinación de los archivos .cer y .key.
     * @param password Contraseña asignada al .pfx para decifrarlo.
     * @param rfc RFC del interesado.
     * @param inicio Fecha desde la que se consultaran los CFDIs.
     * @param fin Fechas final la cual limitara la consulta de los CFDIs.
     * @param idSolicitud Identificador de una solicitud hecha anteriormente, para saltarnos ese paso y testear la
     *                    verificación.
     * @param idPaquete Identificador de un paquete proveniente de una verificación ya hecha, para testear la descarga.
     * @param tokenAux Token de autenticación previamente solicitado para reutilizarlo y no estar generando uno sin
     *                 necesidad.
     */
//    @PostMapping("/cliente-soap-sat")
//    public ResponseEntity<?> conexionSAT(@RequestParam("certificado") MultipartFile certificado,
//                                         @RequestParam("password") String password, @RequestParam("rfc") String rfc,
//                                         @RequestParam("inicio") String inicio, @RequestParam("fin") String fin,
//                                         @RequestParam("idSolicitud") String idSolicitud, @RequestParam("idPaquete") String idPaquete,
//                                         @RequestParam("tokenAux") String tokenAux) {
//        Map<String, Object> body = new HashMap<>();
//        try {
////            JSONObject json = new JSONObject(datos);
////
////            String password = json.getString("psw");
////            String rfc = json.getString("rfc");
////            LocalDate inicio = LocalDate.parse(json.getString("inicio"));
////            LocalDate fin = LocalDate.parse(json.getString("fin"));
//
//            borrarActivarDebuggers();
//
////            borrarSinStubs(certificado);
//
//            // Cargar el archivo PFX en el KeyStore
//            KeyStore keyStore = KeyStore.getInstance("PKCS12");
//            String alias = obtenerAliasDelPFX(certificado, password, keyStore);
//
//            // Extraer clave privada y certificado
//            PrivateKey privateKey = (PrivateKey) keyStore.getKey(alias, password.toCharArray());
//            X509Certificate certificate = (X509Certificate) keyStore.getCertificate(alias);
//            String certBase64 = Base64.getEncoder().encodeToString(certificate.getEncoded());
//
//            String token = conexionSATServ.obtenerToken(certBase64, privateKey);
//            body.put("Token: ", token);
//
////            Map<String, Object> respuestaSolicitud = conexionSATServ.hacerSolicitud(certificate, privateKey, LocalDate.parse(inicio),
////                    LocalDate.parse(fin), token, rfc);
////
////            body.put("Solicitud.Estatus: ", respuestaSolicitud.get("Estatus"));
////            body.put("Solicitus.ID: ", respuestaSolicitud.get("IdSolicitud"));
////            body.put("Solicitud.Mensaje: ", respuestaSolicitud.get("Mensaje"));
////
////            if(!respuestaSolicitud.get("IdSolicitud").equals("null")) {
//                Map<String, Object> respuestaVerificacion = conexionSATServ.hacerVerificacion(certificate, privateKey,
//                        idSolicitud, token, rfc);
//
//                body.put("Verificacion.Estatus: ", respuestaVerificacion.get("Estatus"));
//                body.put("Verificacion.EstadoSolicitud: ", respuestaVerificacion.get("Estado"));
//                body.put("Verificacion.CodigoEstadoSolicitud: ", respuestaVerificacion.get("CodigoEstado"));
//                body.put("Verificacion.NumeroDeCFDIs: ", respuestaVerificacion.get("NumCFDIs"));
//                body.put("Verificacion.Mensaje: ", respuestaVerificacion.get("Mensaje"));
//                body.put("Verificacion.IdsPaquetes: ", respuestaVerificacion.get("IdsPaquetes"));
//
//                List<String> idsPaquetes = (List<String>) respuestaVerificacion.get("IdsPaquetes");
//
//            if(idsPaquetes.size() > 0) {
//                Map<String, Object> respuestaDescarga = conexionSATServ.hacerDescarga(certificate, privateKey,
//                        idsPaquetes.get(0), token, rfc);
//
//                body.put("Descarga.Estatus: ", respuestaDescarga.get("Estatus"));
//                body.put("Descarga.CodigoEstado: ", respuestaDescarga.get("CodigoEstado"));
//                body.put("Descarga.Mensaje: ", respuestaDescarga.get("Mensaje"));
//            }
////            }
//
//            return ResponseEntity.ok(body);
//
//        } catch (Exception e) {
//            logger.log(Level.SEVERE, "Error en autenticación SAT: " + e.getMessage(), e);
//            body.put("Error en autenticación SAT: ", e.getMessage());
//            return ResponseEntity.status(500).body(body);
//        }
//    }

    /**
     * Se encarga de descifrar el archivo PFX para obtener el Alias.
     * @param certificado Archivo pfx.
     * @param password Contraseña para poder manipular el archivo.
     * @param keyStore Objeto para desencriptar el archivo.
     */
    private static String obtenerAliasDelPFX(MultipartFile certificado, String password, KeyStore keyStore) throws IOException, NoSuchAlgorithmException, CertificateException, KeyStoreException {
        try (InputStream pfxInputStream = certificado.getInputStream()) {
            keyStore.load(pfxInputStream, password.toCharArray());
        }

        // Obtener alias correcto del certificado
        String alias = null;
        for (Enumeration<String> e = keyStore.aliases(); e.hasMoreElements(); ) {
            String currentAlias = e.nextElement();
            if (keyStore.isKeyEntry(currentAlias)) {  // Solo entradas con clave privada
                alias = currentAlias;
                break;
            }
        }
        if (alias == null) {
            throw new RuntimeException("No se encontró un alias válido en el archivo PFX.");
        }
        return alias;
    }

    /**
     * Hacemos uso de un proyecto de git adaptado aqui para probar que los métodos desarrollados funcionen como se espera,
     *  lo ideal sería cuando la implementación propia este finalizada se elimine este método.
     * @param certificado Archivo .pfx.
     */
    private static void borrarSinStubs(MultipartFile certificado) throws KeyStoreException, IOException, CertificateException, NoSuchAlgorithmException, UnrecoverableKeyException, SignatureException, InvalidKeyException {
        String token;
        Main mn = new Main();
        mn.setCertificate(mn.getCertificate(certificado.getInputStream()));
        mn.setPrivateKey(mn.getPrivateKey(certificado.getInputStream()));

        // Get Token
        token = "WRAP access_token=\"" + mn.decodeValue(mn.getToken()) + "\"";
        System.out.println("Token: " + token);
        String id = mn.getRequest(token);
        System.out.println("ID: " + id);
        String idP = mn.getVerifyRequest(token, id);
        System.out.println("ID Pack: " + idP);
        System.out.println("Descarga: " + mn.getDownload(token, idP));
    }

    /**
     * Nos ayuda a visualizar las solicitudes y despuestas SOAP, para darles seguimiento, sin embargo cuando ya este
     *  finalizada la implementación podría borrarse.
     */
//    private static void borrarActivarDebuggers() {
//        // Activar logs para depuración
//        System.setProperty("com.sun.xml.ws.transport.http.HttpAdapter.dumpThreshold", "9999999");
//        System.setProperty("com.sun.xml.ws.transport.http.client.HttpTransportPipe.dump", "true");
//        System.setProperty("com.sun.xml.internal.ws.transport.http.client.HttpTransportPipe.dump", "true");
//        System.setProperty("com.sun.xml.ws.transport.http.HttpAdapter.dump", "true");
//        System.setProperty("com.sun.xml.internal.ws.transport.http.HttpAdapter.dump", "true");
//        System.setProperty("com.sun.xml.ws.handler.dump", "true");
//        System.setProperty("com.sun.xml.internal.ws.handler.dump", "true");
//        System.setProperty("java.util.logging.ConsoleHandler.level", "ALL");
//        System.setProperty("com.sun.xml.ws.transport.http.client.HttpTransportPipe.level", "ALL");
//        System.setProperty("com.sun.xml.internal.ws.transport.http.client.HttpTransportPipe.level", "ALL");
//
//    }

    /**
     * Se encarga de verificar que se pueda ejecutar el bot correctamente.
     */
    @GetMapping("/validar-bot")
    public ResponseEntity<?> validarBot(){
        Map<String, Object> respuesta = conexionSATServ.validacionesBot();

        if(respuesta.get(KEY_ESTATUS).equals(CODIGO_EXITO)) {
            return ResponseEntity.ok(respuesta);
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
    }

    /**
     * Método que crea un bot por medio de JS y de esa manera agiliza la descarga de CFDIs desde el Portal del SAT.
     * @param request Incluye los parametros necesarios para usar el BOT.
     */
    @PostMapping("/usar-bot")
    public ResponseEntity<?> activarBot(@RequestBody String request) {
        Map<String, Object> respuesta = new HashMap<>();
        JSONObject jsonObject = new JSONObject(request);
        String rfc = TenantContext.getCurrentRfc();

        if(!conexionSATServ.validacionesBot().get(KEY_ESTATUS).equals(CODIGO_EXITO)){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(KEY_ESTATUS, CODIGO_SNFORMATO,
                    KEY_ERROR, "No cumple con las validaciones."));
        }

        try {
            String rutaKey = empresaRepo.obtenerRutaLlave(rfc);
            String rutaCert = empresaRepo.obtenerRutaCertificado(rfc);
            String passwordFiel = jsonObject.getString(USUARIOGENERAL_PASSWORD);
            String selectedYear = jsonObject.getString(CADENA_YEAR);
            String selectedMonth = jsonObject.getString(CADENA_MONTH);
            String diaInicio = jsonObject.getString(CADENA_INICIO);
            String diaFin = jsonObject.getString(CADENA_FIN);

            respuesta = conexionSATServ.botPortalSAT(rutaCert, rutaKey, passwordFiel, selectedYear, selectedMonth,
                    diaInicio, diaFin, rfc);

            if(!respuesta.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
            }

            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al cargar datos al bot: " + e.getMessage(), e);
            respuesta.put(KEY_ERROR, e.getMessage());
            respuesta.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
        }
    }

    /**
     * Método que puede detener un bot activo, debido a que solo se puede tener un bot por empresa no es necesario
     *  indicarles el bot ya que en automatico el sistema ya sabe cual bot debe detener.
     */
    @PostMapping("/detener-bot")
    public ResponseEntity<?> detenerBot() {
        Map<String, Object> respuesta;

        respuesta = conexionSATServ.detenerBot();

        if(!respuesta.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
        }
        return ResponseEntity.ok(respuesta);
    }

    /**
     * Método que obtiene en caso de existir el mensaje de error que se guarda cuando hubo un fallo en el bot de la
     *  empresa donde esta loggeado.
     */
    @GetMapping("/obtener-mensaje")
    public ResponseEntity<?> revisarMensajeErrorBot() {
        Map<String, Object> respuesta;

        respuesta = conexionSATServ.existeMensajeErrorBot();

        if(!respuesta.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
        }
        return ResponseEntity.ok(respuesta);
    }

    /**
     * Nos permite consultar el porcentaje de avance que lleva el proceso de subida del bot creado.
     */
    @GetMapping("/seguimiento-subida")
    public ResponseEntity<?> revisarProcesoSubida() {
        Map<String, Object> respuesta;

        respuesta = conexionSATServ.seguirProceso(false);

        if(!respuesta.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
        }
        return ResponseEntity.ok(respuesta);
    }

    /**
     * Nos permite consulta el porcentaje de avance que lleva el proceso de descarga del bot creado.
     */
    @GetMapping("/seguimiento-descarga")
    public ResponseEntity<?> revisarProcesoDescarga() {
        Map<String, Object> respuesta;

        respuesta = conexionSATServ.seguirProceso(true);

        if(!respuesta.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
        }
        return ResponseEntity.ok(respuesta);
    }

}