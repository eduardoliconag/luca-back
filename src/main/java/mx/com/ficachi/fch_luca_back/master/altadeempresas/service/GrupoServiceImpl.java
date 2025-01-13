package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Grupo;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.GrupoRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class GrupoServiceImpl implements GrupoService {
    private static final String GRUPO = "nombre_grupo";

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
        grupoRepository.findPorIdGrupo( idEmpresa );
    }
    @Override
    public int comprobarCreacionGrupo(String nombreGrupo) {
        if (!nombreGrupo.isBlank()) {
            if (ComDatosGen.comprobarNombreGrupo(nombreGrupo)) {
                if (grupoRepository.existsPorNombreGrupo(nombreGrupo) == 0) {return 0; //paso con éxito
                }return 3; // ya existe ese nombre
            }return 2; //el patron no coincide con el patron
        }return 1; //el nombre esta vacio o tiene solo espacios en blanco
    }

    // Obtiene el nombre del nuevo grupo y lo guarda
    @Override
    public void guardarGrupo ( Grupo grupo ) {
        String lastTenant = TenantContext.getCurrentTenant();
        TenantContext.regresarAGeneral();
        grupoRepository.save( grupo );
        TenantContext.regresarALastTenant();

    }

    /**
     * Busca un grupo
     * @param busqueda El correo del usuario del cuál se pretende obtener a los grupos a los que pertenece
     * @param estatus Define el estatus que deben tener los grupos para tomarlos en cuenta.
     * @param elementos Número de elementos por pagina.
     * @return envia una lista de los grupos que pertenecen a la usuario
     */
    @Override
    public List<Map<String,Object>> obtenerGrupos(String busqueda, int estatus, int pagina, int elementos){
        Pageable pageable = PageRequest.of(pagina, elementos);
        return grupoRepository.obtenerGrupo(busqueda, estatus, pageable).getContent();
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
        return grupoRepository.findPorNombreGrupo(nombreGrupo);
    }

    //Hace la comprobación de que el grupo no tiene un nombre vacio, y comprueba que existe.
    @Override
    public Object comprobarGrupo(Grupo grupo) {
        Map<String,Object> body = new HashMap<>();
        if(grupo == null){
            body.put(GRUPO, 0);
            return body;
        }
        body.put(GRUPO,2);

        Optional<Grupo> grupoOp = grupoRepository.findPorIdGrupo(grupo.getIdGrupo());
        if (!grupoOp.isPresent()) {
            body.replace(GRUPO,3);
            return body;
        }
        body.replace(GRUPO,0);
        return body;
    }

    /**
     * Obtenemos el nombre y estatus de un grupo.
     * @param idGrupo Identificador del grupo a buscar.
     */
    @Override
    public Object obtenerGrupo(Long idGrupo) {
        Map<String,Object> body = new HashMap<>();
        Optional<Grupo> grupo = grupoRepository.findPorIdGrupo(idGrupo);

        if(grupo.isPresent()){
            body.put(GRUPO,grupo.get().getNombreGrupo());
            body.put("Estatus",grupo.get().getEstatus());
        } else {
            body.put("Estado", 4);
        }
        return body;
    }

    /**
     * Realizamos la edición de un grupo siempre y cuando exista y no busque repetir el nombre de otro grupo.
     * @param request Contiene los datos necesarios para realizar la edición.
     */
    @Override
    public Map<String, Object> editarGrupo(String request) {
        Map<String, Object> body = new HashMap<>();
        JSONObject jsonObject = new JSONObject(request);
        Long id = jsonObject.getLong("idGrupo");
        String nombre = jsonObject.get("nombre").toString();
        Optional<Grupo> grupo;

        if(id == null || nombre == null || nombre.trim().isEmpty()){
            body.put("Estado",1);
            return body;
        }

        nombre = nombre.trim();
        grupo = grupoRepository.findPorIdGrupo(id);

        if(grupoRepository.existsPorIdGrupo(id) == 0){
            body.put("Estado",4);
        } else if(!ComDatosGen.comprobarNombreGrupo(nombre)) {
            body.put("Estado", 2);
        } else  if(grupoRepository.existsPorNombreGrupo(nombre) > 0){
            body.put("Estado",3);
        } else {
            grupo.get().setNombreGrupo(nombre);
            TenantContext.regresarAGeneral();
            grupoRepository.save(grupo.get());
            TenantContext.regresarALastTenant();
            body.put("Estado",0);
        }
        return body;
    }

    /**
     * Cambiamos el estatus ya sea a 0 o 1 con ayuda del id que se nos proporciona.
     * @param request Contiene los datos necsario para realizar el cambio de estatus.
     */
    @Override
    public Map<String, Object> actualizarEstatusGrupo(String request) {
        Map<String, Object> body = new HashMap<>();
        JSONObject jsonObject = new JSONObject(request);
        Long id = jsonObject.getLong("idGrupo");
        int estatus = (int) jsonObject.getLong("estatus");
        Optional<Grupo> grupo;

        if(id == null){
            body.put("Estado",1);
            return body;
        }

        grupo = grupoRepository.findPorIdGrupo(id);

        if(grupoRepository.existsPorIdGrupo(id) == 0){
            body.put("Estado",4);
        } else if(estatus != 1 && estatus != 0) {
            body.put("Estado", 2);
        } else {
            grupo.get().setEstatus(estatus);
            TenantContext.regresarAGeneral();
            grupoRepository.save(grupo.get());
            TenantContext.regresarALastTenant();
            body.put("Estado",0);
        }
        return body;
    }
}