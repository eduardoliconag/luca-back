package mx.com.ficachi.fch_luca_back.master.login.services;

import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class JpaUsuarioDetailsService implements UserDetailsService { // UserDetailsService hereda método loadUserByUsername

	private final UsuarioRepository repository;

    public JpaUsuarioDetailsService(UsuarioRepository repository) {
        this.repository = repository;
    }
    
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
    	Optional<mx.com.ficachi.fch_luca_back.master.login.entities.Usuario> o = repository.findPorCorreo(correo); // Se realiza la busqueda de un usuario ingresado por el parametro
        
        if (o.isEmpty()) {
            throw new UsernameNotFoundException("Correo %s no existe en el sistema!".formatted(correo)); // Mensaje si el usuario ingresado no es encontrado
        }
        mx.com.ficachi.fch_luca_back.master.login.entities.Usuario user = o.orElseThrow(); // Si se encuentra el usuario, este es retornado

        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER")); // Es asignado el rol "ROLE_USER" para ser asignado al usuario a construir.

        return new User( // Construccion y autenticacion del usuario
        		user.getCorreo(),
                user.getPassword(),
                true,
                true,
                true,
                true,
                authorities);

    }

}
