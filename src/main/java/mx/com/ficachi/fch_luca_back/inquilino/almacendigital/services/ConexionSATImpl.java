package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.sat.ws.auth.*;
import com.sat.ws.check.*;
import com.sat.ws.request.*;
import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.handler.Handler;
import jakarta.xml.ws.handler.MessageContext;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.Descarga;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.Solicitud;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.Verificacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.WSSecurityHandler;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.time.LocalDate;
import java.util.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class ConexionSATImpl implements ConexionSAT{

    @Autowired
    private SessionService sessionServ;
    @Autowired
    EmpresaRepository empresaRepo;

    private static final Map<String, Process> procesosActivos = new ConcurrentHashMap<>();
    private static final int limiteBots = 5;

    Logger logger = Logger.getLogger(ConexionSATImpl.class.getName());

    /**
     * Método para buscar credenciales (llave y certificado) de una empresa en el sistema.
     *  <li>0 - Ambos archivos encontrados.</li>
     *  <li>4 - Error o archivos no encontrados.</li>
     */
    @Override
    public Map<String, Object> buscarCredenciales() {
        // Inicialización de variables para almacenar la llave, el certificado y el estado
        String llave = "";
        String cert = "";
        int est;

        // Obtiene el tenant actual (empresa o usuario en contexto)
        String tenantActual = TenantContext.getCurrentTenant();
        String rfc = TenantContext.getCurrentRfc();

        try {
            // Obtiene las rutas de la llave y el certificado desde la base de datos
            String rutaLlave = empresaRepo.obtenerRutaLlave(tenantActual);
            String rutaCert = empresaRepo.obtenerRutaCertificado(tenantActual);

            // Si cualquiera de las rutas es null, devuelve un estado de error (4)
            if (rutaLlave == null || rutaCert == null) {
                return Map.of("Llave", "", "Certificado", "", "Estatus", 4);
            }

            // Convierte las rutas a objetos Path
            Path keyPath = Paths.get(rutaLlave + rfc + ".key");
            Path cerPath = Paths.get(rutaCert + rfc + ".cer");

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
                est = 0; // Ambos archivos encontrados
            } else {
                est = 4; // Al menos uno de los archivos no fue encontrado
            }

        } catch (Exception e) {
            // Manejo de errores: si ocurre una excepción, establece el estado en 4
            est = 4;
            logger.log(Level.SEVERE, "Error al consultar credenciales: " + e.getMessage(), e);
        }

        // Retorna un mapa con la información de la llave, certificado y estado
        return Map.of("Llave", llave, "Certificado", cert, "Estatus", est);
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

        if ("GENERAL".equals(rfc)) {
            return Map.of(
                    "Estado", "5",
                    "Mensaje", "No ha seleccionado una empresa válida para subir las credenciales."
            );
        }

        // Generar la ruta base donde se almacenarán los archivos
        String rutaBase = FilesPath.pathGenerator(rfc, "M01", "M01-AL", "M01-AL01", "CER_KEY", rfc);

        // Guardar los archivos
        JSONObject bodyKey = FilesPath.saveFile(llave, rutaBase + ".key", false);
        JSONObject bodyCer = FilesPath.saveFile(certificado, rutaBase + ".cer", false);

        // Obtener estados de guardado
        String estadoKey = bodyKey.getString("Estado");
        String estadoCer = bodyCer.getString("Estado");

        // Si algún archivo falló, retornar estado de error
        if (!Objects.equals(estadoKey, "0") || !Objects.equals(estadoCer, "0")) {
            return Map.of(
                    "Estado", "5",
                    "EstadoLlave", estadoKey,
                    "EstadoCertificado", estadoCer
            );
        }

        // Asignar rutas en la base de datos si los archivos se guardaron correctamente
        empresaRepo.asignarRutaDeCredenciales(bodyCer.getString("Ruta"), bodyKey.getString("Ruta"), tenantActual);

        // Retornar estados exitosos
        return Map.ofEntries(
                Map.entry("Estado", "0"),
                Map.entry("EstadoLlave", estadoKey),
                Map.entry("EstadoCertificado", estadoCer)
        );
    }

    /**
     * Obtenemos el token del SAT por medio de nuestras credenciales
     * @param certificado Certificado ya desencriptado,
     * @param llave Llave desencriptada.
     * @return
     */
    @Override
    public String obtenerToken(String certificado, PrivateKey llave) {
        Autenticacion service = new Autenticacion();
        IAutenticacion port = service.getBasicHttpBindingIAutenticacion();
        BindingProvider bindingProvider = (BindingProvider) port;
        List<Handler> handlerChain = new ArrayList<>();
        handlerChain.add(new WSSecurityHandler(certificado, llave));
        bindingProvider.getBinding().setHandlerChain(handlerChain);

        // Llamar al WS del SAT
        return "WRAP access_token=\"" + port.autentica() + "\"";
    }

    /**
     * Obtenemos el identificador de la solicitud que se realiza para luego proceder a su consulta y/o descarga.
     * @param certificado Certificado del solicitante.
     * @param llave Llave Privada del solicitante.
     * @param inicio Fecha desde la que se consultaran los CFDIs.
     * @param fin Fecha hasta la que se consultaran los CFDIs.
     * @param token Token generado.
     * @param rfc RFC del solicitante.
     * @return Identificador de la solicitud.
     */
    @Override
    public Map<String, Object> hacerSolicitud(X509Certificate certificado, PrivateKey llave, LocalDate inicio,
                                              LocalDate fin, String token, String rfc)
            throws Exception {
        // Crear la instancia del servicio y el puerto
        SolicitaDescargaService service = new SolicitaDescargaService();
        ISolicitaDescargaService port = service.getBasicHttpBindingISolicitaDescargaService();

        BindingProvider bindingProvider = (BindingProvider) port;

        // Crear mapa para headers HTTP personalizados
        Map<String, List<String>> httpHeaders = new HashMap<>();
        httpHeaders.put("Authorization", Collections.singletonList(token));  // Agregar el token
        httpHeaders.put("User-Agent", Collections.singletonList("MiClienteSOAP/1.0"));  // Cambiar el User-Agent
        httpHeaders.put("Host", Collections.singletonList("cfdidescargamasivasolicitud.clouda.sat.gob.mx"));
        httpHeaders.put("Connection", Collections.singletonList("keep-alive"));
        httpHeaders.put("Accept-Encoding", Collections.singletonList("gzip, deflate"));

        bindingProvider.getRequestContext().put(MessageContext.HTTP_REQUEST_HEADERS, httpHeaders);

        // Crear la solicitud
        SolicitudDescargaMasivaTercero solicitud = new SolicitudDescargaMasivaTercero();

        Solicitud.armarSolicitud(certificado, llave, inicio, fin, rfc, solicitud);

        // Llamar al servicio web y obtener la respuesta
        RespuestaSolicitudDescMasTercero response = port.solicitaDescarga(solicitud);

        // Procesar la respuesta
        return Map.of(
                "Estatus", response.getCodEstatus(),
                "Mensaje", response.getMensaje(),
                "IdSolicitud", response.getIdSolicitud() == null ? "null" : response.getIdSolicitud()
        );
    }

    /**
     * Se encarga de mandar la solicitud de verificación al SAT.
     * @param certificado Certificado del solicitante.
     * @param llave Llave Privada del solicitante.
     * @param idSolicitud Identificadir de la solicitud a verificar.
     * @param token Token generado.
     * @param rfc RFC del solicitante.
     */
    @Override
    public Map<String, Object> hacerVerificacion(X509Certificate certificado, PrivateKey llave, String idSolicitud,
                                                 String token, String rfc) throws Exception {
        VerificaSolicitudDescargaService service = new VerificaSolicitudDescargaService();
        IVerificaSolicitudDescargaService port = service.getBasicHttpBindingIVerificaSolicitudDescargaService();

        BindingProvider bindingProvider = (BindingProvider) port;
        Map<String, List<String>> httpHeaders = new HashMap<>();
        httpHeaders.put("Authorization", Collections.singletonList(token));
        bindingProvider.getRequestContext().put(MessageContext.HTTP_REQUEST_HEADERS, httpHeaders);
        VerificaSolicitudDescargaMasivaTercero verificacion = new VerificaSolicitudDescargaMasivaTercero();

        Verificacion.armarVerificacion(certificado, llave, idSolicitud, rfc, verificacion);

        RespuestaVerificaSolicitudDescMasTercero response = port.verificaSolicitudDescarga(verificacion);
        return Map.of(
                "Estatus", response.getCodEstatus() == null ? "null" : response.getCodEstatus(),
                "Estado", response.getEstadoSolicitud(),
                "CodigoEstado", response.getCodigoEstadoSolicitud() == null ? "null" : response.getCodigoEstadoSolicitud(),
                "NumCFDIs", response.getNumeroCFDIs(),
                "Mensaje", response.getMensaje() == null ? "null" : response.getMensaje(),
                "IdsPaquetes", response.getIdsPaquetes()
        );
    }

    /**
     * Se encarga de descargar los CFDIs por medio de una solicitud SOAP de descarga hacía el SAT.
     * @param certificado Certificado del solicitante.
     * @param llave Llave Privada del solicitante.
     * @param idPaquete Identificador del paquete a descargar.
     * @param token Token generado.
     * @param rfc RFC del solicitante.
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> hacerDescarga(X509Certificate certificado, PrivateKey llave, String idPaquete, String token, String rfc) throws Exception {
        Descarga descarga = new Descarga();

        return descarga.generarSolicitudDescarga(certificado, llave, rfc, idPaquete, token);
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

        if(procesosActivos.size() >= limiteBots){
            throw new RuntimeException("Se alcanzó el limite de bots en uso, intentenlo nuevamente más tarde.");
        }
        try (InputStream inputStream = ConexionSATImpl.class.getClassLoader()
                .getResourceAsStream("jsBot/Descarga_CFDIs_PortalSAT.js")) {

            if (inputStream == null) {
                throw new FileNotFoundException("⚠️ No se encontró el archivo Descarga_CFDIs_PortalSAT.js en resources");
            }

            // Crear archivo temporal para el script
            File tempScript = File.createTempFile("Descarga_CFDIs_PortalSAT", ".js");
            Files.copy(inputStream, tempScript.toPath(), StandardCopyOption.REPLACE_EXISTING);
            tempScript.deleteOnExit();  // Marcar para eliminación automática

            // Ruta de trabajo
            String rutaCom = FilesPath.pathGenerator(
                    String.valueOf(FilesPath.ABSOLUTE_PATH), rfc, "DescargaMasivaTemp"
            );

            // Verificar que Node.js está instalado
            if (!verificarNodeInstalado()) {
                throw new RuntimeException("⚠️ Node.js no está en el PATH del sistema.");
            }

            // Construcción del proceso
            ProcessBuilder processBuilder = new ProcessBuilder(
                    "node", tempScript.getAbsolutePath(),
                    rutaCert, rutaKey, passwordFiel, selectedYear, selectedMonth, diaInicio, diaFin, rutaCom, botId, "false"
            );

            processBuilder.environment().put("NODE_PATH", "C:\\git\\fch-luca-back\\node_modules");
            processBuilder.directory(new File("C:\\git\\fch-luca-back")); // Ruta base

            // Iniciar proceso y capturar salida
            sessionServ.registerBot(rfc, botId);
            Process process = processBuilder.start();
            procesosActivos.put(botId, process); // Guardar el proceso con su ID

            // Leer salida estándar
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                 BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    try {
                        JSONObject jsnObj = new JSONObject(line);
                        body.putAll(jsnObj.toMap());
                        System.out.println(" Actualización Bot (" + rfc.toUpperCase() +  "): " + line);
                        sessionServ.registerBot(rfc, botId);
                    } catch (Exception e) {
                        System.out.println(" Mensaje de consola Bot (" + rfc.toUpperCase() +  "): " + line);
                        sessionServ.registerBot(rfc, botId);
                    }
                }

                // Capturar errores del proceso
                StringBuilder errorOutput = new StringBuilder();
                while ((line = errorReader.readLine()) != null) {
                    errorOutput.append(line).append("\n");
                }
                sessionServ.eliminarBot(rfc);

                int exitCode = process.waitFor();
                if (exitCode != 0) {
                    throw new RuntimeException("Error en el proceso Node.js: " + errorOutput);
                }

            }
        } catch (Exception e) {
            sessionServ.eliminarBot(rfc);
            logger.log(Level.SEVERE, "Error en el bot: " + e.getMessage(), e);
            body.put("error", e.getMessage());
        }
        return body;
    }

    /**
     * Verifica si Node.js está instalado y accesible en el sistema.
     */
    private boolean verificarNodeInstalado() {
        try {
            ProcessBuilder checkNode = new ProcessBuilder("node", "--version");
            Process process = checkNode.start();
            return process.waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Encargado de detener al bot (en caso de existir) perteneciente a la empresa seleccionada.
     */
    @Override
    public Map<String, Object> detenerBot() {

        String id = sessionServ.getIdBot(TenantContext.getCurrentRfc());

        Process proceso = procesosActivos.remove(id);

        if (proceso != null) {
            proceso.destroy();
            return Map.of("Mensaje", "El bot (" + id + ") ha sido detenido correctamente.",
                    "Estatus", "0");
        } else {
            return Map.of("Mensaje", "Bot no encontrado",
                                "Estatus", "4");
        }
    }

}