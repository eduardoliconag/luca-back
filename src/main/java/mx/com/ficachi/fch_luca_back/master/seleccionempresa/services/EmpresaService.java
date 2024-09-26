package mx.com.ficachi.fch_luca_back.master.seleccionempresa.services;

import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public interface EmpresaService {

    List<Empresa> findAll();

    Optional<Empresa> findById(Long id);

    Empresa save(Empresa user);

    void remove(Long id);

    List<Map<String,Object>> existeCorreo(String correo);
}
