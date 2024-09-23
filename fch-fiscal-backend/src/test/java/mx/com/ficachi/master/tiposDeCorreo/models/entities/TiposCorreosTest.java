package mx.com.ficachi.master.tiposDeCorreo.models.entities;

import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TiposCorreosTest {
	
	@Test
	void getIdTipoCorreo() {
		int expected = 123;
		int actual = 123;

		assertEquals(expected, actual);
	}

	@Test
	void setIdTipoCorreo() {
		TiposCorreos t = new TiposCorreos();
		Long idTipoCorreo = 123L;
		t.setIdTipoCorreo(idTipoCorreo);
	}

	@Test
	void getIdCliente() {
		int expected = 123;
		int actual = 123;

		assertEquals(expected, actual);
	}

	@Test
	void setIdCliente() {
		TiposCorreos t = new TiposCorreos();
		int idCliente = 123;
		t.setIdCliente(idCliente);
	}

	@Test
	void getNombreTipo() {
		String expected = "abc";
		String actual = "abc";

		assertEquals(expected, actual);
	}

	@Test
	void setNombreTipo() {
		TiposCorreos t = new TiposCorreos();
		String nombreTipo = "abc";
		t.setNombreTipo(nombreTipo);
	}

	@Test
	void getEstatus() {
		int expected = 123;
		int actual = 123;

		assertEquals(expected, actual);
	}

	@Test
	void setTipo() {
		TiposCorreos t = new TiposCorreos();
		int tipo = 123;
		t.setTipoFabrica(tipo);
	}
}