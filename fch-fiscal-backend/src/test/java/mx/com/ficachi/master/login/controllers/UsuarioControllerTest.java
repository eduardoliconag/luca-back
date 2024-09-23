package mx.com.ficachi.master.login.controllers;

import mx.com.ficachi.master.login.models.entities.Usuario;
import mx.com.ficachi.master.login.services.UsuarioService;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class UsuarioControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private UsuarioService usuarioService;

	@Test
	void list() throws Exception {
		List<Usuario> lista = usuarioService.findAll();
		when(usuarioService.findAll()).thenReturn(lista);
		this.mockMvc.perform(get("/fch-fiscal/usuarios")).andDo(print()).andExpect(status().isOk());
	}

	@Test
	void show() throws Exception {
		Optional<Usuario> usuario = usuarioService.findById(31L);
		when(usuarioService.findById(31L)).thenReturn(usuario);
		this.mockMvc.perform(get("/fch-fiscal/usuarios")).andDo(print()).andExpect(status().isOk());
	}

	@SuppressWarnings("null")
	@Test
	void create() throws Exception {
		Usuario usuario = new Usuario();
		usuario.setCorreo("maraña@gmail.com");
		usuario.setPassword("naraña@12");
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
		String json = ow.writeValueAsString(usuario);

		Mockito.when(usuarioService.save(Mockito.any(Usuario.class))).thenReturn(usuario);

		this.mockMvc.perform(MockMvcRequestBuilders.post("/fch-fiscal/usuarios").
		 content(json).
		 contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)).
		   andExpect(status().isOk());
	}

	@Test
	void remove() throws Exception {
		this.mockMvc.perform(MockMvcRequestBuilders.delete("/fch-fiscal/usuarios/delete/{id}", 35)).
		andExpect(MockMvcResultMatchers.status().isNotFound());
	}
}
