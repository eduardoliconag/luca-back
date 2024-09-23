package mx.com.ficachi.master.login.services;

import java.util.ArrayList;
import java.util.List;
import mx.com.ficachi.master.login.models.entities.Usuario;
import mx.com.ficachi.master.login.repositories.UsuarioRepository;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import java.util.Optional;

@SpringBootTest
class UsuarioServiceImplTest {

	@Autowired
	private UsuarioServiceImpl usuarioServiceImpl;

	@MockBean
	private UsuarioRepository usuarioRepository;

	@Test
	void findAll() {
		List<Usuario> expected = new ArrayList<>();
		List<Usuario> actual = usuarioServiceImpl.findAll();

		assertEquals(expected, actual);
	}

	@Test
	void findById() {
		Long id = 35L;
		Optional<Usuario> expected = null;
		Optional<Usuario> actual = Optional.empty();
		if (usuarioServiceImpl.findById(id) == usuarioServiceImpl.findById(id)){
			actual = null;
		}

		assertEquals(expected, actual);
	}

	@Test
	void save() {
		Usuario user = new Usuario();
		Usuario expected = null;
		user.setPassword("Percebes1@");
		Usuario actual = usuarioServiceImpl.save(user);

		assertEquals(expected, actual);
	}

	@Test
	void remove() {
		Long id = 35L;
		usuarioServiceImpl.remove(id);
	}
}
