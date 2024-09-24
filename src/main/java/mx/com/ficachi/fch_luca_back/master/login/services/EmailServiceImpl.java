package mx.com.ficachi.fch_luca_back.master.login.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import mx.com.ficachi.fch_luca_back.master.login.entities.EmailDetails;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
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
    private UsuarioService usuarioService; 
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Value("${spring.mail.username}") // Asignación de remitente
    private String sender;
    
    SecureRandom rnd = new SecureRandom(); // Objeto para la generacion de codigo de recuperacion

   
    
    @SuppressWarnings("null")
    @Override
    public String sendMailWithTemplate(String destinatario) throws MessagingException { // Método de para envío de correo
        Context context = new Context();
        Optional <Usuario> usuario=usuarioRepository.findByCorreo(destinatario);
        if(usuario.isPresent()) {
            try {
                MimeMessage mailMessage = javaMailSender.createMimeMessage(); // Cuerpo de objeto correo
                MimeMessageHelper helper = new MimeMessageHelper(mailMessage, true, "UTF-8");
                // Generacion de codigo de recuperacion
                int codigo = 1000000 + rnd.nextInt(9000000);
                context.setVariable("codigo", "" + codigo);
                helper.setFrom(sender); // Remitente
                helper.setTo(destinatario); // Destinatario
                mailMessage.setSubject("Cambio de contraseña – FCH Luca"); // Asunto
                String htmlContent = templateEngine.process("correo.html", context); // Uso de template
                helper.setText(htmlContent, true);
                ClassPathResource logo = new ClassPathResource("images/logo_fch.png");
                helper.addInline("logo_id", logo);
                ClassPathResource image = new ClassPathResource("images/gif_fch.gif");
                helper.addInline("fch_id", image);
                Usuario usuarioUpdate = usuario.get();
                usuarioUpdate.setCodigoAcceso(Integer.toString(codigo)); // Asignación de codigo de recuperación
                usuarioRepository.save(usuarioUpdate);
                javaMailSender.send(mailMessage); // Envío de email
                return Integer.toString(codigo);

            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    /*
     * El código Regex valida mínimo 8 caracteres, una letra mayúscula, una letra minúscula,
     * un número y un caracter especial
     */
    //Método antes
    public Integer resetPassword(String codigo, String correo, String password) { // Método de reseteo de contraseña
        Optional<Usuario> usuarioOptional = usuarioRepository.findByCorreo(correo);
        String nuevoPassword = BCrypt.hashpw(password, BCrypt.gensalt(14)); // Encriptación de la nueva contraseña

        if(BCrypt.checkpw(password, usuarioOptional.get().getPassword())) {
            return 2; //2: Contraseña igual a la anterior
        }

        if(codigo.equals(usuarioRepository.findByCorreo(correo).get().getCodigoAcceso())) { // Si el código es igual al código de acceso guardado en la bd
            Usuario usuario = usuarioOptional.get();
            Pattern pattern = Pattern.compile("^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{8,}$");
            Matcher matcher = pattern.matcher(password); // Validación de contraseña
            if(matcher.find()) {
                usuario.setPassword(nuevoPassword); // Eliminación de prefijo "$2a$14$"
                usuario.setCodigoAcceso(null);
    
                usuarioRepository.save(usuario);
                return 1; //1: la contraseña se guardó con exito
            }
        }
        return 0; //0: No se pudo cambiar la contraseña
    }
    //Método después
    public Integer resetPassword2(String codigo, String correo, String password) { // Método de reseteo de contraseña
        Optional<Usuario> usuarioOptional = usuarioRepository.findByCorreo(correo);
        Pattern pattern = Pattern.compile("^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{8,}$");
        Matcher matcher=pattern.matcher(password);
        if(usuarioOptional.isPresent()) {
            Usuario usuario = usuarioOptional.get();

            if (BCrypt.checkpw(password, usuario.getPassword())) {
                return 2; //2: Contraseña igual a la anterior
            } else if (codigo.equals(usuario.getCodigoAcceso()) && matcher.find()) { // Si el código es igual al código de acceso guardado en la bd
                usuario.setCodigoAcceso(null);
                usuarioRepository.save(usuario);
                return 1; //1: la contraseña se guardó con exito
            }
        }
        return 0; //0: No se pudo cambiar la contraseña
    }

}
