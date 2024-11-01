package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Grupo;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.GrupoRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class GrupoServiceImpl implements GrupoService {

    // Implementación de métodos para la gestión de grupos de empresas
    @Autowired
    GrupoRepository grupoRepository;
    @Autowired
    EmpresaRepository empresaRepository;

    /**
     * Metodo para buscar grupo
     * @param idEmpresa el id de la empresa a buscar
     */
    @Override
    public void buscarGrupo( Long idEmpresa ) {
        grupoRepository.findByIdGrupo( idEmpresa );
    }
    @Override
    public int comprobarCreacionGrupo(String nombreGrupo) {
        if (!nombreGrupo.isBlank()) {
            if (ComDatosGen.comprobarNombreGrupo(nombreGrupo)) {
                if (!(grupoRepository.countByNombreGrupo(nombreGrupo) > 0)) {return 0; //paso con éxito
                }return 3; // ya existe ese nombre
            }return 2; //el patron no coincide con el patron
        }return 1; //el nombre esta vacio o tiene solo espacios en blanco
    }

    @Override
    public void guardarGrupo ( Grupo grupo ) {
        grupoRepository.save( grupo );
    }

    @Override
    public List<Map<String, Object>> obtenerGruposDeUnaEmpresa(String correo){
        List<Map<String, Object>> grupos = empresaRepository.obtenerEmpresa(correo);
        return (correo != null) ? grupos:Collections.emptyList();
    }

    /**
     * Busca un grupo
     * @param correo El correo del usuario del cuál se pretende obtener a los grupos a los que pertenece
     * @return envia una lista de los grupos que pertenecen a la usuario
     */
    @Override
    public List<Map<String,Object>> obtenerGrupo ( String correo, String busqueda, int pagina){
        Pageable pageable = PageRequest.of(pagina,10);
        return (correo!= null)? grupoRepository.obtenerGrupo(correo,busqueda, pageable).getContent():
                Collections.emptyList();
    }

    @Override
    public void asignarGrupoEmpresa(Grupo grupo, Empresa empresa) {
        if(grupo!=null && !grupo.getNombreGrupo().isEmpty()) {
            grupoRepository.asignarGrupoEmpresa(grupo.getIdGrupo(), empresa.getIdEmpresa());
        }
    }

    @Override
    public Grupo buscarGrupoPorNombreGrupo(String nombreGrupo) {
        return grupoRepository.findByNombreGrupo(nombreGrupo);
    }

    @Override
    public Object comprobarGrupo(Grupo grupo) {
        if(grupo != null && !grupo.getNombreGrupo().isEmpty()) {
            Optional<Grupo> grupoOp = grupoRepository.findByIdGrupo(grupo.getIdGrupo());
            if (grupoOp.isPresent()) {
                return "Correcto";
            }
            return 1;//el grupo no existe
        }return "Correcto"; //el grupo es null
    }

}
