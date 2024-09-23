package mx.com.ficachi.master.login.controllers;

import mx.com.ficachi.master.login.services.EmailService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

@WebMvcTest(EmailController.class)
@AutoConfigureMockMvc(addFilters = false)
class EmailControllerTest {

	@Autowired
	private MockMvc mockMvc;

	
	@MockBean
	private EmailService emailService;

	@Test
	void sendMailWithTemplate() throws Exception {
		mockMvc.perform(post("/fch-fiscal/forgot-password").
		 content("xxxnoscopeskillsxxx@gmail.com").
		 contentType(MediaType.APPLICATION_JSON_VALUE));
	}

	@Test
	void resetPassword() throws Exception {
		mockMvc.perform(put("/fch-fiscal/reset-password").
		   param("codigo", "9006673").
		   param("correo", "xxxnoscopeskillsxxx@gmail.com").
		   param("password", "Voltanian@2"));
	}
}
