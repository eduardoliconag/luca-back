package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Grupo;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface GrupoService {
    public void buscarGrupo( Long idEmpresa );
    public List<Map<String, Object>> obtenerGruposDeUnaEmpresa(String correo );
    public int comprobarGrupo(String nombreGrupo);
    List<Map<String,Object>> obtenerGrupo (String correo );
    public void guardarGrupo ( Grupo grupo );
    public void asignarGrupoEmpresa(Grupo grupo, Empresa empresa );
    public Grupo buscarGrupoPorNombreGrupo(String nombreGrupo);
}
