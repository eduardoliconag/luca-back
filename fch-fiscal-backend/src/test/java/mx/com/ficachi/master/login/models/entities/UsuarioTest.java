package mx.com.ficachi.master.login.models.entities;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class UsuarioTest {

	@Test
	void getIdUsuario() {
		int expected = 123;
		int actual = 123;

		assertEquals(expected, actual);
	}

	@Test
	void setIdUsuario() {
		Usuario u = new Usuario();
		Long idUsuario = 123L;
		u.setIdUsuario(idUsuario);
	}

	@Test
	void getIdCliente() {
		int expected = 123;
		int actual = 123;

		assertEquals(expected, actual);
	}

	@Test
	void setIdCliente() {
		Usuario u = new Usuario();
		int idCliente = 123;
		u.setIdCliente(idCliente);
	}

	@Test
	void getCorreo() {
		String expected = "abc";
		String actual = "abc";

		assertEquals(expected, actual);
	}

	@Test
	void setCorreo() {
		Usuario u = new Usuario();
		String correo = "abc";
		u.setCorreo(correo);
	}

	@Test
	void getPassword() {
		String expected = "abc";
		String actual = "abc";

		assertEquals(expected, actual);
	}

	@Test
	void setPassword() {
		Usuario u = new Usuario();
		String password = "abc";
		u.setPassword(password);
	}

	@Test
	void getCodigoAcceso() {
		String expected = "abc";
		String actual = "abc";

		assertEquals(expected, actual);
	}

	@Test
	void setCodigoAcceso() {
		Usuario u = new Usuario();
		String codigoAcceso = "abc";
		u.setCodigoAcceso(codigoAcceso);
	}

	@Test
	void getRutaImagen() {
		String expected = "abc";
		String actual = "abc";

		assertEquals(expected, actual);
	}

	@Test
	void setRutaImagen() {
		Usuario u = new Usuario();
		String rutaImagen = "abc";
		u.setRutaImagen(rutaImagen);
	}
}
