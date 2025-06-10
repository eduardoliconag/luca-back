package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Grupo;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.GrupoRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.json.JSONObject;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class GrupoServiceImpl implements GrupoService {

    // Implementación de métodos para la gestión de grupos de empresas
    private final GrupoRepository grupoRepository;

    public GrupoServiceImpl(GrupoRepository grupoRepository) {
        this.grupoRepository = grupoRepository;
    }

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
                if (grupoRepository.existsPorNombreGrupo(nombreGrupo) == CODIGO_EXITO) {
                    return CODIGO_EXITO;
                }
                return CODIGO_EXISTENTE;
            }
            return CODIGO_SNFORMATO;
        }
        return CODIGO_VACIO;
    }

    // Obtiene el nombre del nuevo grupo y lo guarda
    @Override
    public void guardarGrupo ( Grupo grupo ) {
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
    @Transactional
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
    public Map<String,Object> comprobarGrupo(Grupo grupo) {
        Map<String,Object> body = new HashMap<>();

        if(grupo == null){
            body.put(GRUPO_NOMBRE, CODIGO_EXITO);
            return body;
        }
        body.put(GRUPO_NOMBRE, CODIGO_SNFORMATO);

        Optional<Grupo> grupoOp = grupoRepository.findPorIdGrupo(grupo.getIdGrupo());
        if (grupoOp.isEmpty()) {
            body.replace(GRUPO_NOMBRE, CODIGO_SNCOINCIDENCIAS);
            return body;
        }
        body.replace(GRUPO_NOMBRE, CODIGO_EXITO);
        return body;
    }

    /**
     * Obtenemos el nombre y estatus de un grupo.
     * @param idGrupo Identificador del grupo a buscar.
     */
    @Override
    public Map<String,Object> obtenerGrupo(Long idGrupo) {
        Map<String,Object> body = new HashMap<>();
        Optional<Grupo> grupo = grupoRepository.findPorIdGrupo(idGrupo);

        if(grupo.isPresent()){
            body.put(GRUPO_NOMBRE, grupo.get().getNombreGrupo());
            body.put(KEY_ESTATUS, grupo.get().getEstatus());
        } else {
            body.put(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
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
        Long id = jsonObject.getLong(GRUPO_ID);
        String nombre = jsonObject.get(CADENA_NOMBRE).toString();

        if(nombre == null || nombre.trim().isEmpty()){
            body.put(KEY_ESTATUS, CODIGO_VACIO);
            return body;
        }

        nombre = nombre.trim();
        Optional<Grupo> grupo = grupoRepository.findPorIdGrupo(id);

        if(grupo.isEmpty()){
            body.put(KEY_ESTATUS, CODIGO_VACIO);
            return body;
        }

        if(grupoRepository.existsPorIdGrupo(id) == 0){
            body.put(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
        } else if(!ComDatosGen.comprobarNombreGrupo(nombre)) {
            body.put(KEY_ESTATUS, CODIGO_SNFORMATO);
        } else  if(grupoRepository.existsPorNombreGrupo(nombre) > 0){
            body.put(KEY_ESTATUS, CODIGO_EXISTENTE);
        } else {
            grupo.get().setNombreGrupo(nombre);
            TenantContext.regresarAGeneral();
            grupoRepository.save(grupo.get());
            TenantContext.regresarALastTenant();
            body.put(KEY_ESTATUS, CODIGO_EXITO);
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
        Long id = jsonObject.getLong(GRUPO_ID);
        int estatus = (int) jsonObject.getLong(KEY_ESTATUS);
        Optional<Grupo> grupo  = grupoRepository.findPorIdGrupo(id);

        if(grupo.isEmpty()){
            body.put(KEY_ESTATUS, CODIGO_VACIO);
            return body;
        }

        if(grupoRepository.existsPorIdGrupo(id) == CODIGO_EXITO){
            body.put(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
        } else if(estatus != CODIGO_VACIO && estatus != CODIGO_EXITO) {
            body.put(KEY_ESTATUS, CODIGO_SNFORMATO);
        } else {
            grupo.get().setEstatus(estatus);
            TenantContext.regresarAGeneral();
            grupoRepository.save(grupo.get());
            TenantContext.regresarALastTenant();
            body.put(KEY_ESTATUS, CODIGO_EXITO);
        }
        return body;
    }
}