package mx.com.ficachi.fch_luca_back.master.seleccionempresa.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Cliente;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Fisica;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Moral;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public interface EmpresaService {

    List<Empresa> findAll();
    Optional<Empresa> findById(Long id);
    Empresa save(Empresa user);
    void remove(Long id);
    List<Map<String,Object>> obtenerEmpresas(String correo);
    List<Integer> obtenerOperacion(String urlEmpresa);
    List<String> obtenerPeriodo ( String urlEmpresa, int year );
    public Object comprobarFechas( Empresa empresa);
    public void guardarEmpresa (Empresa empresa, Cliente cliente, Persona persona);
    public Long obtenerIdClientePorCorreo (String correo);
    Empresa buscarPorUrl (String url);
    int obtenerEstatus(Persona persona, Fisica fisica);
    int obtenerEstatus(Persona persona, Moral moral);
    Map<String,Object> obtenerAltaEmpresa (Long idEmpresa) throws JsonProcessingException;
    Map<String,Object> ordenarJsonEmpresa (String json , int vuelta);
    Map<String, Object> actualizarEmpresa(String request);
    public Map<String, Object> guardarDatos( String request);


}
