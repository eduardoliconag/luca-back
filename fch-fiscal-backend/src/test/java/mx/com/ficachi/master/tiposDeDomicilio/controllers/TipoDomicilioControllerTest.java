package mx.com.ficachi.master.tiposDeDomicilio.controllers;

import mx.com.ficachi.master.tiposDeDomicilio.models.entities.TiposDomicilios;
import mx.com.ficachi.master.tiposDeDomicilio.services.TipoDomicilioService;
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
class TipoDomicilioControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private TipoDomicilioService tipoDomicilioService;

	@Test
	void list() throws Exception {
		List<TiposDomicilios> lista = tipoDomicilioService.findAll();
		when(tipoDomicilioService.findAll()).thenReturn(lista);
		this.mockMvc.perform(get("/fch-fiscal/tipos-domicilios")).andDo(print()).andExpect(status().isOk());
	}

	@Test
	void show() throws Exception {
		Optional<TiposDomicilios> tipoDomicilio = tipoDomicilioService.findById(2L);
		when(tipoDomicilioService.findById(2L)).thenReturn(tipoDomicilio);
		this.mockMvc.perform(get("/fch-fiscal/tipos-domicilios")).andDo(print()).andExpect(status().isOk());
	}

	@SuppressWarnings("null")
	@Test
	void create() throws Exception {
		TiposDomicilios tipoDomicilio = new TiposDomicilios();
		tipoDomicilio.setNombreTipo("Azkaban");
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
		String json = ow.writeValueAsString(tipoDomicilio);

		Mockito.when(tipoDomicilioService.save(Mockito.any(TiposDomicilios.class))).thenReturn(tipoDomicilio);
	
		this.mockMvc.perform(MockMvcRequestBuilders.post("/fch-fiscal/tipos-domicilios").
			content(json).contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)).
				andExpect(status().isOk());
	}

	@Test
	void remove() throws Exception {
		this.mockMvc.perform(MockMvcRequestBuilders.delete("/fch-fiscal/tipos-domicilios/{id}", 13L))
			.andExpect(status().isNotFound());
	}
}
