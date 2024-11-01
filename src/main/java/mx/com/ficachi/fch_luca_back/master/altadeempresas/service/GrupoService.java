package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Grupo;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface GrupoService {
    void buscarGrupo( Long idEmpresa );
    List<Map<String, Object>> obtenerGruposDeUnaEmpresa(String correo );
    int comprobarCreacionGrupo(String nombreGrupo);
    List<Map<String,Object>> obtenerGrupo (String correo, String busqueda, int pagina);
    void guardarGrupo ( Grupo grupo );
    void asignarGrupoEmpresa(Grupo grupo, Empresa empresa );
    Grupo buscarGrupoPorNombreGrupo(String nombreGrupo);
    Object comprobarGrupo(Grupo grupo);

}
