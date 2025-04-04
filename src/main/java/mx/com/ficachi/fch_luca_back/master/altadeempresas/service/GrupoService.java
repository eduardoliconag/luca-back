package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Grupo;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface GrupoService {
    void buscarGrupo( Long idEmpresa );
    int comprobarCreacionGrupo(String nombreGrupo);
    List<Map<String,Object>> obtenerGrupos(String busqueda, int estatus, int pagina, int elementos);
    void guardarGrupo ( Grupo grupo );
    void asignarGrupoEmpresa(Grupo grupo, Empresa empresa );
    Grupo buscarPorNombre(String nombreGrupo);
    Map<String,Object> comprobarGrupo(Grupo grupo);
    Map<String,Object> obtenerGrupo(Long idGrupo);
    Map<String, Object> editarGrupo(String request);
    Map<String, Object> actualizarEstatusGrupo(String request);

}