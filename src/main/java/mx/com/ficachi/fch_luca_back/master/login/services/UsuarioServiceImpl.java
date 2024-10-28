package mx.com.ficachi.fch_luca_back.master.login.services;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.Permisos.Acciones;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> findAll() {
        return (List<Usuario>) usuarioRepository.findAll(); // Buscar todos los usuarios
    }

    @SuppressWarnings("null")
    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> findById(Long id) {
        return usuarioRepository.findById(id); // Buscar un usuario por medio de un id ingresado
    }

    /*
     * El código Regex valida mínimo 8 caracteres, una letra mayúscula, una letra minúscula,
     * un número y un caracter especial
     */
    @Override
    @Transactional
    public Usuario save(Usuario user) { 
        Pattern pattern = Pattern.compile("^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{8,}$");
        Matcher matcher = pattern.matcher(user.getPassword());
        if(matcher.find()) { // Si la contraseña es validada
            String password = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt(14)); // Encriptación de contraseña
            user.setPassword(password.substring(7)); // Asignación de contraseña
            return usuarioRepository.save(user);
        }
        return null;
    }
    
    @SuppressWarnings("null")
    @Override
    @Transactional
    public void remove(Long id) { // Elimina un usuario ingresado
        usuarioRepository.deleteById(id);
    }

    @Override
    public List<Map<String, Object>> buscarUsuariosPorNombre(String nombre) {
        return usuarioRepository.obtenerUsuariosPorNombre(nombre);
    }
    @Override
    public List<Map<String, Object>> buscarUsuariosPorCorreo(String correo) {
        return usuarioRepository.obtenerUsuariosPorCorreo(correo);
    }

    @Override
    public List<Map<String, Object>> buscarPorNombreOPorCorreo(String busqueda) {
        if(busqueda.isEmpty()){
            return Collections.emptyList();
        }
        return usuarioRepository.buscarPorNombreOCorreo(busqueda);
    }

    public boolean validacionCorreo(String correo) {
        Pattern pattern = Pattern.compile("^(?! )[a-zA-Z][\\w._-]*[\\w]@(?!-)[a-zA-Z0-9]+(-[a-zA-Z0-9]+)*(\\.[a-zA-Z]{2,})+$");
        Matcher matcher = pattern.matcher(correo);
        return matcher.find();
    }

    /**
     * Obtiene los tipos de usuarios que hay
     * @return retorna una lista de tipos de usuarios
     */
    public List<String> getTiposDeUsuario() {
        return new ArrayList<>(Arrays.asList("Cliente", "Colaborador", "Fabrica"));

    }


    @Override
    public JSONObject guardarPermisos(String obtenerPermisos) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JSONObject jsonObject = new JSONObject(obtenerPermisos);
            // Convertir el JSON a un objeto Configuracion
            Acciones acciones = objectMapper.readValue(jsonObject.getJSONObject("acciones").toString(), Acciones.class);

        } catch (Exception e) {
            return null; // Mostrar mensaje de error
        }
    }


}
