package mx.com.ficachi.fch_luca_back.master.login.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class EmailServiceImpl implements EmailService {
    
	@Autowired
    private JavaMailSender javaMailSender; // Creador de correos

    @Autowired
    private TemplateEngine templateEngine; // Para utilizar el template

    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Value("${spring.mail.username}") // Asignación de remitente
    private String sender;
    
    SecureRandom rnd = new SecureRandom(); // Objeto para la generacion de codigo de recuperacion

   
    
    @SuppressWarnings("null")
    //Envia un correo con el código de Verficación
    @Override
    public String sendMailWithTemplate(String destinatario) throws MessagingException {
        Context context = new Context();
        Optional <Usuario> usuario=usuarioRepository.findByCorreo(destinatario);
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
                usuarioRepository.save( usuarioUpdate );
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
        Optional <Usuario> usuarioOptional = usuarioRepository.findByCorreo(correo);
        if( usuarioOptional.isPresent() ) {
            if(usuarioOptional.get().getCodigoAcceso().equals(codigoAcceso)) {
                usuarioOptional.get().setCodigoAcceso(null);
                usuarioRepository.save(usuarioOptional.get());
                return 0; //El código paso con éxito
            }return 2;//El código de acceso no es igual al que esta en la base de datos
        }return 1; //El usuario no existe
    }

    //Recibe una contraseña y entraga un valor dependiendo de si la contraseña se parece a la que esta en la base de
    //o si es que no coincide con el patro o si el usuario no existe
    @Override
    public Integer resetPassword(String correo, String password) { // Método de reseteo de contraseña
        Optional<Usuario> usuarioOptional = usuarioRepository.findByCorreo(correo);
        Matcher matcher = Pattern.compile("^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{8,}$")
                .matcher(password);
        if(usuarioOptional.isPresent()) {
            Usuario usuario = usuarioOptional.get();
            if (!BCrypt.checkpw(password, usuario.getPassword())) {
                //2: Contraseña igual a la anterior
                if (matcher.find()) {
                    usuario.setPassword(BCrypt.hashpw(password, BCrypt.gensalt(14)));
                    usuarioRepository.save(usuario);
                    return 0; //usuario se guardo con éxito
                }return 3; //contraseña no coincide con el patron
            }return 2; //contraseña es igual a la anterior
        }return 1; //usuario no se ecuentra
    }

    /**
     * Metodo para obtener el nombre de usuario
     * @param correo correo del usuario del cuál se pretende obtener el nombre de usuario
     * @param token token del usuario del cuál se pretende obtener el nombre de usuario
     * @return regresa el nombre o regresa nulo
     */
    @Override
    public String obtenerNombreUsuario(String correo){
        Optional<Usuario> usuariotemp = usuarioRepository.findByCorreo( correo );
        Usuario usuario;
        if( usuariotemp.isPresent()){
             usuario = usuariotemp.get();
             if(correo.equals( usuario.getCorreo() ) ) {
                 return usuario.getNombre();
             }return null;
        }return null;
    }




}
