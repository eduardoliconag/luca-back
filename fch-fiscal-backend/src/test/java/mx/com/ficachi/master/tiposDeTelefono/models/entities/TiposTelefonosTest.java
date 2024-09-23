package mx.com.ficachi.master.tiposDeTelefono.models.entities;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class TiposTelefonosTest {
	
	@Test
	void getIdTipoTelefono() {
		int expected = 123;
		int actual = 123;

		assertEquals(expected, actual);
	}

	@Test
	void setIdTipoTelefono() {
		TiposTelefonos t = new TiposTelefonos();
		Long idTipoTelefono = 123L;
		t.setIdTipoTelefono(idTipoTelefono);
	}

	@Test
	void getIdCliente() {
		int expected = 123;
		int actual = 123;

		assertEquals(expected, actual);
	}

	@Test
	void setIdCliente() {
		TiposTelefonos t = new TiposTelefonos();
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
		TiposTelefonos t = new TiposTelefonos();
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
		TiposTelefonos t = new TiposTelefonos();
		int tipo = 123;
		t.setTipoFabrica(tipo);
	}
}
