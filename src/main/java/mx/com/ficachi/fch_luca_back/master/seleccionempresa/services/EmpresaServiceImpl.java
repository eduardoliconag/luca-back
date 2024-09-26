package mx.com.ficachi.fch_luca_back.master.seleccionempresa.services;

import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRespository;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.util.*;

@Service
public class EmpresaServiceImpl implements EmpresaService{

    @Autowired
    private EmpresaRespository empresaRespository;

    @Autowired
    private UsuarioRepository usuarioRepository;
    @Override
    public List<Empresa> findAll() {
        return empresaRespository.findAll();
    }

    @Override
    public Optional<Empresa> findById(Long id) {
        return empresaRespository.findById(id);
    }

    @Override
    public Empresa save(Empresa user) {
        return empresaRespository.save(user);
    }

    @Override
    public void remove(Long id) {
    empresaRespository.deleteById(id);
    }
    @Override
    public List<Map<String,Object>> existeCorreo(String correo){
        Optional<Usuario> usuario=usuarioRepository.findByCorreo(correo);
        if(usuario.isPresent()){
            return empresaRespository.obtenerEmpresa(correo);
        }else{
            return Collections.emptyList();
        }
    }

}
