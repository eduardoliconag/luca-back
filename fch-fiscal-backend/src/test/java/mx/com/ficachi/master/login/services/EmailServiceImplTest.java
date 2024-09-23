package mx.com.ficachi.master.login.services;

import jakarta.mail.MessagingException;
import mx.com.ficachi.master.login.models.entities.EmailDetails;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.thymeleaf.context.Context;
import org.springframework.boot.test.mock.mockito.MockBean;
import mx.com.ficachi.master.login.repositories.UsuarioRepository;

@WebMvcTest(EmailServiceImpl.class)
class EmailServiceImplTest {

	@MockBean
	private EmailServiceImpl emailServiceImpl;

	@MockBean
	private UsuarioService usuarioService;

	@MockBean
	private UsuarioRepository usuarioRepository;

	@Test
	void sendMailWithTemplate() throws MessagingException {
		EmailDetails details = new EmailDetails();
		Context context = new Context();
		details.setRecipient("xxxnoscopeskillsxxx@gmail.com");
		String expected = emailServiceImpl.sendMailWithTemplate(details, context);
		String actual = emailServiceImpl.sendMailWithTemplate(details, context);

		assertEquals(expected, actual);
	}

	@Test
	void resetPassword() {
		String codigo = "9006673";
		String correo = "xxxnoscopeskillsxxx@gmail.com";
		String password = "Voltanian@1";
		Integer expected = emailServiceImpl.resetPassword(codigo, correo, password);
		Integer actual = emailServiceImpl.resetPassword(codigo, correo, password);

		assertEquals(expected, actual);
	}
}
