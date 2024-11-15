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

import java.util.*;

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
                if (!grupoRepository.existsByNombreGrupo(nombreGrupo)) {return 0; //paso con éxito
                }return 3; // ya existe ese nombre
            }return 2; //el patron no coincide con el patron
        }return 1; //el nombre esta vacio o tiene solo espacios en blanco
    }

    // Obtiene el nombre del nuevo grupo y lo guarda
    @Override
    public void guardarGrupo ( Grupo grupo ) {
        grupoRepository.save( grupo );
    }

    /**
     * Busca un grupo
     * @param correo El correo del usuario del cuál se pretende obtener a los grupos a los que pertenece
     * @return envia una lista de los grupos que pertenecen a la usuario
     */
    @Override
    public List<Map<String,Object>> obtenerGrupo (String busqueda, int pagina){
        Pageable pageable = PageRequest.of(pagina,10);
        return grupoRepository.obtenerGrupo(busqueda, pageable).getContent();
    }

    //Recibe un grupo y recibe una empresa y asigna a la empresa el grupo correspondiente
    @Override
    public void asignarGrupoEmpresa(Grupo grupo, Empresa empresa) {
        if(grupo!=null && !grupo.getNombreGrupo().isEmpty()) {
            grupoRepository.asignarGrupoEmpresa(grupo.getIdGrupo(), empresa.getIdEmpresa());
        }
    }

    //Obtiene un grupo mediante un match con el nombre del grupo
    @Override
    public Grupo buscarPorNombre(String nombreGrupo) {
        return grupoRepository.findByNombreGrupo(nombreGrupo);
    }

    //Hace la comprobación de que el grupo no tiene un nombre vacio, y comprueba que existe
    @Override
    public Object comprobarGrupo(Grupo grupo) {
        Map<String,Object> body = new HashMap<String,Object>();
        body.put("nombre_grupo","Sin verificar");

        if(grupo == null || grupo.getNombreGrupo().isEmpty()) {
            body.replace("nombre_grupo",1);
            return body;
        }//el grupo es null
        Optional<Grupo> grupoOp = grupoRepository.findByIdGrupo(grupo.getIdGrupo());
        if (!grupoOp.isPresent()) {
            body.replace("nombre_grupo",3);
            return body;
        }
        body.replace("nombre_grupo","Correcto");
        return body;
    }

}
