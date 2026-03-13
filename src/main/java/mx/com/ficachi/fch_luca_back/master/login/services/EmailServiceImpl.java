package mx.com.ficachi.fch_luca_back.master.login.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeUtility;

import java.io.UnsupportedEncodingException;
import jakarta.servlet.http.HttpServletResponse;
import mx.com.ficachi.fch_luca_back.configuration.SessionNotifier;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender javaMailSender; // Creador de correos
    private final TemplateEngine templateEngine; // Para utilizar el template
    private final UsuarioRepository usuarioRepo;
    private final SessionService sessionServ;
    private final SessionNotifier sessionNotifier;

    @Value("${spring.mail.username}") // Asignación de remitente
    private String sender;

    Logger logger = Logger.getLogger(EmailServiceImpl.class.getName());

    SecureRandom rnd = new SecureRandom(); // Objeto para la generacion de codigo de recuperacion

    @Autowired
    public EmailServiceImpl(JavaMailSender javaMailSender, TemplateEngine templateEngine,
                            UsuarioRepository usuarioRepo, SessionService sessionServ,
                            SessionNotifier sessionNotifier) {
        this.javaMailSender = javaMailSender;
        this.templateEngine = templateEngine;
        this.usuarioRepo = usuarioRepo;
        this.sessionServ = sessionServ;
        this.sessionNotifier = sessionNotifier;
    }

    /**
     * Codifica el asunto del correo en UTF-8 para que acentos y caracteres especiales (á, é, ñ, etc.)
     * se muestren correctamente en todos los clientes de correo.
     */
    private static String encodeSubject(String subject) {
        if (subject == null || subject.isBlank()) return subject;
        try {
            return MimeUtility.encodeText(subject, "UTF-8", "B");
        } catch (UnsupportedEncodingException e) {
            return subject;
        }
    }

    /**
     * Se encarga de generar un codigo de verificación para recuperar una cuenta y este mismo se le envia al asignado
     * como destinatario por medio de un correo, siempre y cuando pase todas las validaciones.
     *
     * @param destinatario Correo del usuario que intenta recuperar su cuenta.
     * @return <li>0 - Se genero y envio correctamente el codigo de verificación al destinatario.</li>
     * <li>1 - El parametro 'destinatario' esta vacío.</li>
     * <li>3 - La cuenta del destinatario esta en uso.</li>
     * <li>4 - No existe un usuario con el correo recibido.</li>
     * <li>5 - Ocurrio un error al generar el código y correo.</li>
     */
    @SuppressWarnings("null")
    @Override
    public int sendMailWithTemplate(String destinatario) throws MessagingException {
        if (destinatario.isBlank()) {
            return CODIGO_VACIO;
        }
        Context context = new Context();
        Optional<Usuario> usuario = usuarioRepo.findPorCorreo(destinatario);

        if (usuario.isPresent()) {
            logger.log(Level.INFO, "Correo encontrado: {0}", usuario.get().getCorreo());
            if (sessionServ.isUserLoggedIn(destinatario, false)) {
                return CODIGO_EXISTENTE;
            }
            try {
                TenantContext.setCurrentUserByCorreo(destinatario);

                MimeMessage mailMessage = javaMailSender.createMimeMessage(); // Cuerpo de objeto correo
                MimeMessageHelper helper = new MimeMessageHelper(mailMessage, true, "UTF-8");
                // Generacion de codigo de recuperacion
                int codigo = ThreadLocalRandom.current().nextInt(1000000, 9999999);
                context.setVariable(CADENA_CODIGO, String.valueOf(codigo));

                helper.setFrom(sender); // Remitente
                helper.setTo(destinatario); // Destinatario
                // Asunto con acentos: se setea como header ya codificado para que JavaMail no lo vuelva a codificar en ASCII
                mailMessage.setHeader("Subject", encodeSubject("Recuperación de contraseña en Luca – Código de verificación"));

                String htmlContent = templateEngine.process(CORREO_PLANTILLA_RECUPERACION, context); // Uso de template
                helper.setText(htmlContent, true);

                attachInlineImages(helper, false);

                Usuario usuarioUpdate = usuario.get();
                String codigoCadena = Integer.toString(codigo);
                usuarioUpdate.setCodigoAcceso(codigoCadena); // Asignación de codigo de recuperación

                logger.log(Level.INFO, TENANTCONTEXT_AUTOMATICA + TENANTCONTEXT_CODIGOACCESO);
                TenantContext.setCurrentTenant(TENANTCONTEXT_GENERALDB);
                usuarioRepo.save(usuarioUpdate);

                javaMailSender.send(mailMessage); // Envío de email
                logger.log(Level.INFO, "Correo enviado: " + codigoCadena);
                sessionServ.registerSessionRecp(destinatario, usuarioUpdate.getNombre()); // Activamos o Actualizamos en redis el tokenRecuperacion.
                return CODIGO_EXITO;

            } catch (Exception e) {
                logger.log(Level.SEVERE,
                        "Error al enviar el 'Cambio de contraseña – FCH Luca' a {0}: {1}",
                        new Object[]{destinatario, e.getMessage()});
                return CODIGO_ERRORINESPERADO;
            }
        }
        return CODIGO_SNCOINCIDENCIAS;
    }

    /**
     * Se encarga de generar un correo que le indique al nuevo usuario que puede hacer uso del sistema Luca.
     *||
     */
    @SuppressWarnings("null")
    @Override
    public void sendMailNewUser(String destinatario, String psw) throws MessagingException {
        if (destinatario.isBlank()) {
            return;
        }
        Context context = new Context();

        try {
            MimeMessage mailMessage = javaMailSender.createMimeMessage(); // Cuerpo de objeto correo
            MimeMessageHelper helper = new MimeMessageHelper(mailMessage, true, "UTF-8");

            context.setVariable("user", destinatario);
            context.setVariable("password", psw);

            helper.setFrom(sender); // Remitente
            helper.setTo(destinatario); // Destinatario
            mailMessage.setHeader("Subject", encodeSubject("Activación de cuenta en Luca"));

            String htmlContent = templateEngine.process("correoNuevoUsuario.html", context); // Uso de template
            helper.setText(htmlContent, true);

            attachInlineImages(helper, true);
            javaMailSender.send(mailMessage); // Envío de email

        } catch (Exception e) {
            logger.log(Level.SEVERE,
                    "Error al enviar la 'Activación de cuenta en Luca' a {0}: {1}",
                    new Object[]{ destinatario, e.getMessage()});
        }
    }

    /**
     * Se encarga de cargar las imagenes en el email.
     *
     * @param helper Email al que se le implementaran las imagenes.
     */
    private void attachInlineImages(MimeMessageHelper helper, boolean changeFromLuca) throws MessagingException {
        Map<String, String> images = new HashMap<>();
        images.put("logo_id", "images/logo_fch_soluciones_WBG.png");
        images.put("fch_id", "images/logo_fch_soluciones.png");
        images.put("fch_qr", "images/qr_fch_soluciones.png");
        if (changeFromLuca) {
            images.put("fch_change_psw", "images/cambiar_psw_luca.png");
        }
        for (Map.Entry<String, String> entry : images.entrySet()) {
            helper.addInline(entry.getKey(), new ClassPathResource(entry.getValue()));
        }
    }


    /**
     * Se encarga de generar el tokenRecuperacion que solicita el cambio de contraseña siempre y cuando pase los filtros.
     *
     * @param correo       Correo del usuario que solicito la recuperación.
     * @param codigoAcceso Código que le llego al usuario por medio de correo.
     * @return <li>2 - El código no coincide con la BD.</li>
     * <li>4 - El usuario con el correo proporcionado no existe.</li>
     * <li>6 - Ya expiro el tiempo del codigo de acceso.</li>
     * <li>tkn - Se genero correctamente el tokenRecuperación.</li>
     */
    @Override
    public Map<String, Object> codigoAccesoValido(String correo, String codigoAcceso, HttpServletResponse response) {
        Optional<Usuario> usuarioOptional = usuarioRepo.findPorCorreo(correo);

        if (usuarioOptional.isEmpty() || usuarioOptional.get().getCodigoAcceso() == null) {
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
        }
        if (!sessionServ.isRecuperacionLoggedIn(correo)) {
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIASREDIS);
        }
        if (!usuarioOptional.get().getCodigoAcceso().equals(codigoAcceso)) {
            return Map.of(KEY_ESTATUS, CODIGO_SNFORMATO);
        }
        
        TenantContext.setCurrentUserByCorreo(correo);
        usuarioOptional.get().setCodigoAcceso(null);
        logger.log(Level.INFO, TENANTCONTEXT_AUTOMATICA + TENANTCONTEXT_VALIDACIONCODIGO);
        TenantContext.setCurrentTenant(TENANTCONTEXT_GENERALDB);
        usuarioRepo.save(usuarioOptional.get());
        String tkn = TokenJwtConfig.generateRecpToken(correo);
        sessionServ.registerSessionRecp(correo, tkn);
        SessionService.setCookie(response, TOKEN_RECUPERACION, tkn, TokenJwtConfig.RECUPERACION_TOKEN_EXPIRATION);
        return Map.of(KEY_ESTATUS, CODIGO_EXITO);
    }

    /**
     * Se encarga de cambiar la contraseña de un usuario existente siempre y cuando sea valida.
     *
     * @param password Nueva contraseña.
     * @return <li>0 - La contraseña ha sido cambiada con exito.</li>
     * <li>1 - El parametro recibido es nulo o vacío.</li>
     * <li>2 - El parametro recibido no cumple con la estructura de una contraseña.</li>
     * <li>3 - La nueva contraseña es igual a la actual.</li>
     * <li>4 - El usuario con el correo proporcionado no existe.</li>
     */
    @Override
    public Integer resetPassword(String password, HttpServletResponse response) { // Method de reseteo de contraseña
        Optional<Usuario> usuarioOptional = usuarioRepo.findPorCorreo(TenantContext.getCurrentUser());
        int validCurrent = ComDatosGen.comprobarCadenaPassword(password);

        if (usuarioOptional.isEmpty()) {
            return CODIGO_SNCOINCIDENCIAS;
        }

        if (validCurrent != CODIGO_EXITO) {
            return validCurrent;
        }
        Usuario usuario = usuarioOptional.get();

        if (BCrypt.checkpw(password, usuario.getPassword())) {
            return CODIGO_EXISTENTE;
        }

        usuario.setPassword(BCrypt.hashpw(password, BCrypt.gensalt(14)));

        String correo = TenantContext.getCurrentUser();
        List<Object> sessions = sessionServ.getSessions(correo);
        if (!sessions.isEmpty()) {
            String sessionA = sessionServ.getPrimarySessionFromList(correo);
            sessionNotifier.notificarCierreSesionEspecifica(correo, sessionA);
        }

        logger.log(Level.INFO, TENANTCONTEXT_AUTOMATICA + TENANTCONTEXT_CAMBIOCONTRASENA);
        TenantContext.setCurrentTenant(TENANTCONTEXT_GENERALDB);
        usuarioRepo.save(usuario);
        sessionServ.logoutUser(TenantContext.getCurrentUser());
        SessionService.eliminarCookiesRecuperacion(response);
        TenantContext.limpiarListasPorLogOut();
        return CODIGO_EXITO; //usuario se guardo con éxito
    }

    /**
     * Metodo para obtener el nombre de usuario
     *
     * @param correo correo del usuario del cuál se pretende obtener el nombre de usuario
     * @return regresa el nombre o regresa nulo
     */
    @Override
    public Map<String, Object> obtenerDatosUsuario(String correo) {
        Optional<Usuario> usuariotemp = usuarioRepo.findPorCorreo(correo);
        Usuario usuario;

        if (usuariotemp.isPresent()) {
            usuario = usuariotemp.get();
            return Map.of(KEY_ESTATUS, CODIGO_EXITO, CADENA_NOMBRE, usuario.getNombre(), CLIENTE_ID, usuario.getIdCliente());
        } else {
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
        }
    }

    /**
     * Validamos las 3 cadenas recibidas, donde en caso que todas cumplan con lo requerido se realizara la actualización
     * de la contraseña en la BD.
     *
     * @param currentPsw Contraseña actual del usuario.
     * @param newPsw     Contraseña nueva que reemplazara a la actual.
     * @param confPsw    Contraseña que debe ser igual a la nueva para confirmar que es la que el usuario quiere.
     * @return <li>0 - Cumplio con las validaciones.</li>
     * <li>1 - La cadena se encuentra vacia.</li>
     * <li>2 - La cadena no cumple con el formato necesario.</li>
     * <li>3 - La contraseña nueva es la misma que la actual.</li>
     * <li>4 - La contraseña actual no coincide con la de la BD.</li>
     */
    @Override
    public Map<String, Object> cambiarContrasena(String currentPsw, String newPsw, String confPsw) {
        Usuario usuario = usuarioRepo.findPorCorreo(TenantContext.getCurrentUser()).orElse(null);
        Map<String, Object> resultado = new HashMap<>();
        resultado.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);

        int validCurrent = ComDatosGen.comprobarCadenaPassword(currentPsw);
        int validNew = ComDatosGen.comprobarCadenaPassword(newPsw);
        int validConfirm = ComDatosGen.comprobarCadenaPassword(confPsw);

        resultado.put(CADENA_ACTUAL, validCurrent);
        resultado.put(CADENA_NUEVA, validNew);
        resultado.put(CADENA_CONFIRMACION, validConfirm);

        if (usuario == null || validCurrent != CODIGO_EXITO || validNew != CODIGO_EXITO || validConfirm != CODIGO_EXITO) {
            return resultado;
        }

        if (!BCrypt.checkpw(currentPsw, usuario.getPassword())) {
            resultado.put(CADENA_ACTUAL, CODIGO_SNCOINCIDENCIAS);
            return resultado;
        }

        if (currentPsw.equals(newPsw)) {
            resultado.put(CADENA_NUEVA, CODIGO_EXISTENTE);
            return resultado;
        }

        if (!newPsw.equals(confPsw)) {
            resultado.put(CADENA_CONFIRMACION, CODIGO_SNCOINCIDENCIAS);
            return resultado;
        }
        usuario.setPassword(BCrypt.hashpw(confPsw, BCrypt.gensalt(14)));
        TenantContext.regresarAGeneral();
        usuarioRepo.save(usuario);
        TenantContext.regresarALastTenant();
        resultado.put(KEY_ESTATUS, CODIGO_EXITO);
        return resultado;
    }

}