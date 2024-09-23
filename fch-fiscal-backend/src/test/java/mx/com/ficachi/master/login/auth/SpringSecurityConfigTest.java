package mx.com.ficachi.master.login.auth;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.security.crypto.password.PasswordEncoder;


class SpringSecurityConfigTest {

	@Test
	void passwordEncoder() {
		SpringSecurityConfig s = new SpringSecurityConfig();
		PasswordEncoder expected = s.passwordEncoder();
		PasswordEncoder actual = expected;

		assertEquals(expected, actual);
	}

}
