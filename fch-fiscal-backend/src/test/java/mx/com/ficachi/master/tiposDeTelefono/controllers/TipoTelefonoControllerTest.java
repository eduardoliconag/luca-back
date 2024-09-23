package mx.com.ficachi.master.tiposDeTelefono.controllers;

import mx.com.ficachi.master.tiposDeTelefono.models.entities.TiposTelefonos;
import mx.com.ficachi.master.tiposDeTelefono.services.TipoTelefonoService;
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
class TipoTelefonoControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private TipoTelefonoService tipoTelefonoService;

	@Test
	void list() throws Exception {
		List<TiposTelefonos> lista = tipoTelefonoService.findAll();
		
		when(tipoTelefonoService.findAll()).thenReturn(lista);
		this.mockMvc.perform(get("/fch-fiscal/tipos-telefonos")).andDo(print()).andExpect(status().isOk());
	}

	@Test
	void show() throws Exception {
		Optional<TiposTelefonos> tipoTelefono = tipoTelefonoService.findById(17L);
		when(tipoTelefonoService.findById(25L)).thenReturn(tipoTelefono);
		this.mockMvc.perform(get("/fch-fiscal/tipos-telefonos")).andDo(print()).andExpect(status().isOk());
	}

	@SuppressWarnings("null")
	@Test
	void create() throws Exception {
		TiposTelefonos tipoTelefono = new TiposTelefonos();
		tipoTelefono.setNombreTipo("Hedra-Tui");
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
		String json = ow.writeValueAsString(tipoTelefono);

		Mockito.when(tipoTelefonoService.save(Mockito.any(TiposTelefonos.class))).thenReturn(tipoTelefono);

		this.mockMvc.perform(MockMvcRequestBuilders.post("/fch-fiscal/tipos-telefonos").
		 content(json).contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)).
		 andExpect(status().isOk());
	}

	@Test
	void remove() throws Exception {
		this.mockMvc.perform(MockMvcRequestBuilders.delete("/fch-fiscal/tipos-telefonos/{id}", 17L))
			.andExpect(status().isNotFound());
	}
}
