package mx.com.ficachi.fch_luca_back.master.seleccionempresa.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.*;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;

@Service
public interface EmpresaService {

    List<Empresa> findAll();
    Optional<Empresa> findById(Long id);
    Empresa save(Empresa user);
    void remove(Long id);
    List<Map<String,Object>> obtenerEmpresas(String filtro, String correo, int pagina);
    List<Integer> obtenerOperacion(String urlEmpresa);
    List<String> obtenerPeriodo ( String urlEmpresa, int year );
    Object comprobarFechas( Empresa empresa);
    void guardarEmpresa (Empresa empresa, Cliente cliente, Persona persona);
    Long obtenerIdClientePorCorreo (String correo);
    Empresa buscarPorUrl (String url);
    Map<String,Object> obtenerAltaEmpresa (Long idEmpresa) throws JsonProcessingException;
    Map<String,Object> ordenarJsonEmpresa (String json);
    Map<String, Object> actualizarEmpresa(String request);
    Map<String, Object> guardarDatos( String request);
    void guardarEmpresa(Persona persona, Moral moral, Empresa empresa, Cliente cliente, Grupo grupo,
                        Domicilio domicilio,RegimenFiscal regimenFiscal, String request);
    void guardarEmpresa(Persona persona, Fisica fisica, Empresa empresa, Cliente cliente, Grupo grupo,
                        Domicilio domicilio, String request);
    Map<String, Object> obtenerEntidadesEmpresa (Long idEmpresa);
    void actualizarPersona(Map<String, Object> entidadesEmpresa, Persona persona);
    void actualizarMoral(Map<String, Object> entidadesEmpresa, Moral moral);
    void actualizarFisica(Map<String, Object> entidadesEmpresa, Fisica fisica);
    void actualizarGrupoEmpresa(Map<String, Object> entidadesEmpresa, Empresa empresa, Grupo grupo);
    void actualizarRegimenesFiscales(Map<String, Object> entidadesEmpresa, List<Long> idTipoRegimenNuevo);
    void actualizarUsuarioEmpresa(Map<String, Object> entidadesEmpresa, String request);
    void actualizarEmpresa(Map<String, Object> entidadesEmpresa, Empresa empresa);
    void actualizarDomicilio(Map<String, Object> entidadesEmpresa, Domicilio domicilio);
    void actualizarCliente(Map<String, Object> entidadesEmpresa, Cliente cliente);
    String comprobarEmpresa (Persona persona, Fisica fisica, Cliente cliente,
                                           Grupo grupo, Domicilio domicilio, Empresa empresa);
    String comprobarEmpresa (Persona persona, Moral moral, Cliente cliente,
                                           Grupo grupo, Domicilio domicilio, Empresa empresa, Boolean sNCambi);
    Page<Map<String, Object>> obtenerEmpresasRegistradas(
            String nombre, String nombreComercial, String rfc, String nombreGrupo,Long idCliente,int estatus, int numeroPagina);
    void exportarAExcel(String newFilePath, Long idCliente);
    JSONObject leerDeExcel(InputStream inputStream);
    boolean verificarCorrecto(JSONObject jsonObject);
    int repetidas (String rfc);

    Map<String, Object> actualizarEstatusEmpresa(String request);

    Map<String, Object> validarUrl(String url);
}
