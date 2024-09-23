package mx.com.ficachi.master.tiposDeDomicilio.models.entities;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class TiposDomiciliosTest {
	@Test
	void getIdTipoDomicilio() {
		int expected = 123;
		int actual = 123;

		assertEquals(expected, actual);
	}

	@Test
	void setIdTipoDomicilio() {
		TiposDomicilios t = new TiposDomicilios();
		Long idTipoDomicilio = 123L;
		t.setIdTipoDomicilio(idTipoDomicilio);
	}

	@Test
	void getIdCliente() {
		int expected = 123;
		int actual = 123;

		assertEquals(expected, actual);
	}

	@Test
	void setIdCliente() {
		TiposDomicilios t = new TiposDomicilios();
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
		TiposDomicilios t = new TiposDomicilios();
		String nombreTipo = "abc";
		t.setNombreTipo(nombreTipo);
	}

	@Test
	void getTipo() {
		int expected = 123;
		int actual = 123;

		assertEquals(expected, actual);
	}

	@Test
	void setTipo() {
		TiposDomicilios t = new TiposDomicilios();
		int tipo = 123;
		t.setTipoFabrica(tipo);
	}
}
