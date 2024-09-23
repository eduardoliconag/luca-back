package mx.com.ficachi.master.tiposDeCorreo.controllers;

import mx.com.ficachi.master.tiposDeCorreo.models.entities.TiposCorreos;
import mx.com.ficachi.master.tiposDeCorreo.services.TipoCorreoService;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class TipoCorreoControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private TipoCorreoService tipoCorreoService;

	@Test
	void list() throws Exception {
		List<TiposCorreos> lista = tipoCorreoService.findAll();
		when(tipoCorreoService.findAll()).thenReturn(lista);
		this.mockMvc.perform(get("/fch-fiscal/tipos-correos")).andDo(print()).andExpect(status().isOk());
	}

	@Test
	void show() throws Exception {
		Optional<TiposCorreos> tipoCorreo = tipoCorreoService.findById(25L);
		when(tipoCorreoService.findById(25L)).thenReturn(tipoCorreo);
		this.mockMvc.perform(get("/fch-fiscal/tipos-correos")).andDo(print()).andExpect(status().isOk());
	}

	@SuppressWarnings("null")
	@Test
	void create() throws Exception {
		TiposCorreos tipoCorreo = new TiposCorreos();
		tipoCorreo.setNombreTipo("Alakazam");
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
		String json = ow.writeValueAsString(tipoCorreo);

		Mockito.when(tipoCorreoService.save(Mockito.any(TiposCorreos.class))).thenReturn(tipoCorreo);

		this.mockMvc.perform(MockMvcRequestBuilders.post("/fch-fiscal/tipos-correos").
		 content(json).contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)).
		 andExpect(status().isOk());
	}

	@Test
	void remove() throws Exception {
		this.mockMvc.perform(MockMvcRequestBuilders.delete("/fch-fiscal/tipos-correos/{id}", 35)).
		  andExpect(status().isNotFound());
	}
}
