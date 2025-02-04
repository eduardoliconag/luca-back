package mx.com.ficachi.fch_luca_back.master.login.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class EmailServiceImpl implements EmailService {
    
	@Autowired
    private JavaMailSender javaMailSender; // Creador de correos

    @Autowired
    private TemplateEngine templateEngine; // Para utilizar el template

    @Autowired
    private UsuarioRepository usuarioRepo;
    
    @Value("${spring.mail.username}") // Asignación de remitente
    private String sender;
    
    SecureRandom rnd = new SecureRandom(); // Objeto para la generacion de codigo de recuperacion

   
    
    @SuppressWarnings("null")
    //Envia un correo con el código de Verficación
    @Override
    public String sendMailWithTemplate(String destinatario) throws MessagingException {
        Context context = new Context();
        Optional <Usuario> usuario=usuarioRepo.findPorCorreo(destinatario);
        if(usuario.isPresent()) {
            try {
                MimeMessage mailMessage = javaMailSender.createMimeMessage(); // Cuerpo de objeto correo
                MimeMessageHelper helper = new MimeMessageHelper( mailMessage, true, "UTF-8" );
                // Generacion de codigo de recuperacion
                int codigo = 1000000 + rnd.nextInt( 9000000 );
                context.setVariable( "codigo", "" + codigo );
                helper.setFrom( sender ); // Remitente
                helper.setTo( destinatario ); // Destinatario
                mailMessage.setSubject( "Cambio de contraseña – FCH Luca" ); // Asunto
                String htmlContent = templateEngine.process( "correo.html", context ); // Uso de template
                helper.setText( htmlContent, true );
                List<ClassPathResource> recursos = new ArrayList<>(Arrays.asList(
                        new ClassPathResource( "images/logo_fch.png" ), new ClassPathResource( "images/gif_fch.gif" )));
                helper.addInline( "logo_id", recursos.get( 0 ) );
                helper.addInline( "fch_id", recursos.get( 1 ) );
                Usuario usuarioUpdate = usuario.get();
                String codigoCadena = Integer.toString( codigo );
                usuarioUpdate.setCodigoAcceso( codigoCadena ); // Asignación de codigo de recuperación
                TenantContext.regresarAGeneral();
                usuarioRepo.save( usuarioUpdate );
                TenantContext.regresarALastTenant();
                javaMailSender.send( mailMessage ); // Envío de email
                return codigoCadena;

            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    //Verifica que el código que se ingresa es igual al que está en la base de datos
    @Override
    public Integer codigoAccesoValido( String correo, String codigoAcceso){
        Optional <Usuario> usuarioOptional = usuarioRepo.findPorCorreo(correo);
        if( usuarioOptional.isPresent() ) {
            if(usuarioOptional.get().getCodigoAcceso().equals(codigoAcceso)) {
                usuarioOptional.get().setCodigoAcceso(null);
                TenantContext.regresarAGeneral();
                usuarioRepo.save(usuarioOptional.get());
                TenantContext.regresarALastTenant();
                return 0; //El código paso con éxito
            }return 2;//El código de acceso no es igual al que esta en la base de datos
        }return 1; //El usuario no existe
    }

    //Recibe una contraseña y entraga un valor dependiendo de si la contraseña se parece a la que esta en la base de
    //o si es que no coincide con el patro o si el usuario no existe
    @Override
    public Integer resetPassword(String correo, String password) { // Método de reseteo de contraseña
        Optional<Usuario> usuarioOptional = usuarioRepo.findPorCorreo(correo);
        Matcher matcher = Pattern.compile("^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{8,}$")
                .matcher(password);
        if(usuarioOptional.isPresent()) {
            Usuario usuario = usuarioOptional.get();
            if (!BCrypt.checkpw(password, usuario.getPassword())) {
                //2: Contraseña igual a la anterior
                if (matcher.find()) {
                    usuario.setPassword(BCrypt.hashpw(password, BCrypt.gensalt(14)));
                    TenantContext.regresarAGeneral();
                    usuarioRepo.save(usuario);
                    TenantContext.regresarALastTenant();
                    return 0; //usuario se guardo con éxito
                }return 3; //contraseña no coincide con el patron
            }return 2; //contraseña es igual a la anterior
        }return 1; //usuario no se ecuentra
    }

    /**
     * Metodo para obtener el nombre de usuario
     *
     * @param correo correo del usuario del cuál se pretende obtener el nombre de usuario
     * @return regresa el nombre o regresa nulo
     */
    @Override
    public Object obtenerDatosUsuario(String correo){
        Optional<Usuario> usuariotemp = usuarioRepo.findPorCorreo( correo );
        Usuario usuario;
        Map<String, Object> body = new HashMap<>();

        if(usuariotemp.isPresent()){
             usuario = usuariotemp.get();
            body.put("nombre", usuario.getNombre());
            body.put("idCliente", usuario.getIdCliente());
            body.put("Estado", 0);
        } else {
            body.put("Estado", 4);
        }
        
        return body;
    }

    /**
     * Validamos las 3 cadenas recibidas, donde en caso que todas cumplan con lo requerido se realizara la actualización
     *  de la contraseña en la BD.
     * @param currentPsw Contraseña actual del usuario.
     * @param newPsw Contraseña nueva que reemplazara a la actual.
     * @param confPsw Contraseña que debe ser igual a la nueva para confirmar que es la que el usuario quiere.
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
        resultado.put("Estado", 5);

        int validCurrent = ComDatosGen.comprobarCadenaPassword(currentPsw);
        int validNew = ComDatosGen.comprobarCadenaPassword(newPsw);
        int validConfirm = ComDatosGen.comprobarCadenaPassword(confPsw);

        resultado.put("Actual", validCurrent);
        resultado.put("Nueva", validNew);
        resultado.put("Confirmacion", validConfirm);

        if (usuario == null || validCurrent != 0 || validNew != 0 || validConfirm != 0) {
            return resultado;
        }

        if (!BCrypt.checkpw(currentPsw, usuario.getPassword())) {
            resultado.put("Actual", 4);
            return resultado;
        }

        if (currentPsw.equals(newPsw)) {
            resultado.put("Nueva", 3);
            return resultado;
        }

        if (!newPsw.equals(confPsw)) {
            resultado.put("Confirmacion", 4);
            return resultado;
        }
        usuario.setPassword(BCrypt.hashpw(confPsw, BCrypt.gensalt(14)));
        TenantContext.regresarAGeneral();
        usuarioRepo.save(usuario);
        TenantContext.regresarALastTenant();
        resultado.put("Estado", 0);
        return resultado;
    }


}