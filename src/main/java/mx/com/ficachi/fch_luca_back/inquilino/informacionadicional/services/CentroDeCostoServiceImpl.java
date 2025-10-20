package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CentroDeCosto;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CentroDeCostoRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.NodeTree;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CADENA_ESTADO;

@Service
public class CentroDeCostoServiceImpl implements CentroDeCostoService{

    private final CentroDeCostoRepository centroDeCostoRepo;

    public CentroDeCostoServiceImpl(CentroDeCostoRepository centroDeCostoRepo) {
        this.centroDeCostoRepo = centroDeCostoRepo;
    }

    /**
     * Obtenemos la lista completa de los centros de costos de la BD actual en formato de arbol.
     */
    @Override
    public List<Map<String, Object>>  obtenerCentrosDeCostos() {
        List<Map<String, Object>> nodosBD = centroDeCostoRepo.obtenerCentrosDeCostos();
        return NodeTree.buildTree(nodosBD, null);
    }

    /**
     * Comprobamos que los datos recibidos sean consistentes con el formato de la BD y luego se suben a la misma.
     * @param sup Identificador del padre del centro que se quiere crear.
     * @param nom Nombre del centro que se quiere crear.
     */
    @Override
    public Map<String, Object> darDeAltaCentro(int sup, String nom) {
        Map<String, Object> resultado = new HashMap<>();
        CentroDeCosto padre = centroDeCostoRepo.findPorId(sup);
        if(sup != 0 && padre == null){
            resultado.put(CADENA_ESTADO, 4);
        } else if(!nom.matches("^.{1,45}$")){
            resultado.put(CADENA_ESTADO, 2);
        } else {
            CentroDeCosto nuevo = new CentroDeCosto();
            if (sup != 0) {
                nuevo.setCategoriaSuperior(sup);
                nuevo.setNivel(padre.getNivel() + 1);
            } else {
                nuevo.setCategoriaSuperior(null);
                nuevo.setNivel(1);
            }
            nuevo.setNombre(nom);
            centroDeCostoRepo.save(nuevo);
            resultado.put(CADENA_ESTADO, 0);
        }
        return resultado;
    }

    /**
     * Comprobamos que el Centro al que le pertenece el identificador dado exista  y luego se comprueba que el nuevo
     *  nombre sea valida, para finalmente actualizar este ultimo.
     * @param id Identificador de la cadena a actualizar.
     * @param nom Nuevo nombre de la cadena a actualizar.
     */
    @Override
    public Map<String, Object> actualizarCentro(int id, String nom) {
        Map<String, Object> resultado = new HashMap<>();
        CentroDeCosto current = centroDeCostoRepo.findPorId(id);
        if(current == null){
            resultado.put(CADENA_ESTADO, 4);
        } else if(!nom.matches("^.{1,45}$")){
            resultado.put(CADENA_ESTADO, 2);
        } else {
            current.setNombre(nom);
            centroDeCostoRepo.save(current);
            resultado.put(CADENA_ESTADO, 0);
        }
        return resultado;
    }

    /**
     * Encargado de comprobar que el elemento exista y luego comprobar si cuenta con descendencia para finalmente
     *  eliminarlo(s).
     * @param id Identificador del objeto padre a eliminar.
     */
    @Override
    public Map<String, Object> eliminarCentro(int id) {
        Map<String, Object> resultado = new HashMap<>();
        CentroDeCosto centro = centroDeCostoRepo.findPorId(id);

        if(centro == null){
            resultado.put(CADENA_ESTADO, 4);
            return resultado;
        }

        List<Map<String, Object>> nodosBD = NodeTree.buildTree(centroDeCostoRepo.obtenerCentrosDeCostos(), id);
        List<Integer> eliminados = buscadorDeDescendencia(nodosBD);
        eliminados.forEach(current -> centroDeCostoRepo.deleteById((long) current));
        resultado.put(CADENA_ESTADO, 0);
        return resultado;
    }

    /**
     * Buscamos los id de toda la descendencia del objeto padre a eliminar, esto se logra de manera recursiva.
     * @param lista Contiene a los objetos a eliminar.
     * @return Lista con los identifacdores.
     */
    private List<Integer> buscadorDeDescendencia(List<Map<String, Object>> lista){
        List<Integer> familia = new ArrayList<>();

        for(int i = 0; i < lista.size(); i++){
            if(!((List) lista.get(i).get("hijos")).isEmpty()){
                familia.addAll(buscadorDeDescendencia((List<Map<String, Object>>) lista.get(i).get("hijos")));
                familia.add((int) lista.get(i).get("id"));
            } else {
                familia.add((int) lista.get(i).get("id"));
            }
        }
        return familia;
    }

    /***********************************PRUEBA**********************************/

    @Override
    public Map<String, Object> postCentro(int superior, String nombre) {
        Map<String, Object> resultado = new HashMap<>();
        CentroDeCosto centroDeCosto = new  CentroDeCosto();
        CentroDeCosto ccsup = centroDeCostoRepo.findPorId(superior);
        centroDeCosto.setNombre(nombre);
        centroDeCosto.setCategoriaSuperior(superior);
        centroDeCosto.setNivel(ccsup.getNivel()+1);
        centroDeCostoRepo.save(centroDeCosto);
        resultado.put(CADENA_ESTADO, 0);
        return resultado;
    }

    @Override
    public Page<CentroDeCosto> paginaPage(Pageable pageable) {
        return centroDeCostoRepo.findAll(pageable);
    }


    @Override
    public Map<String, Object> page(Pageable pageable) {
        Page<CentroDeCosto> pageCentroDeCosto = centroDeCostoRepo.findAll(pageable);
        List<CentroDeCosto> pageList = pageCentroDeCosto.getContent();
        Map<String, Object> resultado = new HashMap<>();

        if (pageCentroDeCosto.getTotalElements() == 0) {
            resultado.put(CADENA_ESTADO, 2);
            return resultado;
        }

        resultado.put(CADENA_ESTADO, 0);
        resultado.put("List<CentroDeCosto", pageList);
        return resultado;


    }


}