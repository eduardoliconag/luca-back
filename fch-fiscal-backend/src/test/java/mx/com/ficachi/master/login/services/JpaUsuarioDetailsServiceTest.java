package mx.com.ficachi.master.login.services;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import mx.com.ficachi.master.login.repositories.UsuarioRepository;

@SpringBootTest
class JpaUsuarioDetailsServiceTest {

	/* 
	@Autowired
	private JpaUsuarioDetailsService jpaUsuarioDetailsService;
	*/
	
	@MockBean
	private UsuarioRepository usuarioRepository;

	/*
	@Test
	void loadUserByUsername() throws UsernameNotFoundException {
		String correo = "cf.axelfernando@gmail.com";
		UserDetails expected = jpaUsuarioDetailsService.loadUserByUsername("cf.axelfernando@gmail.com");
		UserDetails actual = jpaUsuarioDetailsService.loadUserByUsername(correo);

		assertEquals(expected, actual);
		
	}
	*/
}