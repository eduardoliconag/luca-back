package mx.com.ficachi.fch_luca_back.master.seleccionempresa.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.*;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;

@Service
public interface EmpresaService {

    Empresa save(Empresa user);
    List<Map<String,Object>> obtenerEmpresas(String filtro, String correo, int pagina);
    List<Integer> obtenerOperacion(String urlEmpresa);
    List<String> obtenerPeriodo ( String urlEmpresa, int year );
    Map<String, Object> comprobarEmpresa(Empresa empresa);
    void guardarEmpresa (Empresa empresa, Cliente cliente, Persona persona);
    Empresa buscarPorUrl (String url);

    Map<String,Object> obtenerAltaEmpresa (Long idEmpresa) throws JsonProcessingException;

    Map<String,Object> ordenarJsonEmpresa (String json);
    Map<String, Object> guardarDatos( String request);
    void guardarEmpresaMoral(Persona persona, Moral moral, Empresa empresa, Cliente cliente, Grupo grupo,
                             Domicilio domicilio, RegimenFiscal regimenFiscal, String request);
    void guardarEmpresaFisica(Persona persona, Fisica fisica, Empresa empresa, Cliente cliente, Grupo grupo,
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
    void actualizarCliente(Cliente cliente);
    String comprobarEmpresaFisica(Persona persona, Fisica fisica, Cliente cliente,
                                  Grupo grupo, Domicilio domicilio, Empresa empresa);
    String comprobarEmpresaMoral(Persona persona, Moral moral, Cliente cliente,
                                 Grupo grupo, Domicilio domicilio, Empresa empresa, boolean sNCambi);
    Page<Map<String, Object>> obtenerEmpresasRegistradas(
            String nombre, String nombreComercial, String rfc, String nombreGrupo,int estatus, int numeroPagina);
    void exportarAExcel(String newFilePath);
    JSONObject leerDeExcel(InputStream inputStream);
    boolean verificarCorrecto(JSONObject jsonObject);

    Map<String, Object> actualizarEstatusEmpresa(String request);

    Map<String, Object> validarUrl(String url);

    Map<String, Object> comprobarFechasEmpresa(Empresa empresa);

    String obtenerZonaHoraria(String urlEmpresa);

    Page<Map<String, Object>> listaEmpresasGestionUsuario(String nombreRazon, int page);

}
