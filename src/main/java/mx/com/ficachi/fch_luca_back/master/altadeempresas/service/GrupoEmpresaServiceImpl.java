package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Grupo;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.GrupoEmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class GrupoEmpresaServiceImpl implements  GrupoEmpresaService  {

    // Implementación de métodos para la gestión de grupos de empresas
    @Autowired
    GrupoEmpresaRepository grupoEmpresaRepository;

    // Método para dar de alta un grupo de empresas
    @Override
    public void buscarGrupo( Long idEmpresa ) {
        grupoEmpresaRepository.findByIdGrupo( idEmpresa );
    }
    @Override
    public int darDeAltaGrupo( String nombreGrupo, int estatus) {
        Grupo grupo = new Grupo();
        if(!nombreGrupo.isEmpty() ) {
            if( !(grupoEmpresaRepository.countByNombreGrupo(nombreGrupo) > 0) ) {
                grupo.setNombreGrupo(nombreGrupo);
                if (estatus == 0 || estatus == 1) {
                    grupo.setEstatus(estatus);
                    grupoEmpresaRepository.save(grupo);
                    return 0; //paso con éxito
                }return 3; //el estatus es diferente al permitido
            }return 2; // ya existe ese nombre
        }return 1; //nombreGrupo esta vacio o ya existe
    }

    @Override
    public List<Map<String, Object>> obtenerUnGrupoDeUnaEmpresa(Long idCliente){
        return (idCliente != null) ?grupoEmpresaRepository.obtenerGrupo( idCliente ):Collections.emptyList();
    }

}
