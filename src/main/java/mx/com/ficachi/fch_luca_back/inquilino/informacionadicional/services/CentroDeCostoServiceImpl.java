package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CentroDeCosto;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CentroDeCostoRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.NodeTree;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CentroDeCostoServiceImpl implements CentroDeCostoService{

    @Autowired
    CentroDeCostoRepository centroDeCostoRepo;

    /**
     * Obtenemos la lista completa de los centros de costos de la BD actual en formato de arbol.
     */
    @Override
    public List<Map<String, Object>>  obtenerCentrosDeCostos() {
        List<Map<String, Object>> nodosBD = centroDeCostoRepo.obtenerCentrosDeCostos();
        return NodeTree.buildTree(nodosBD);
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
            resultado.put("Estado", 4);
        } else if(!nom.matches("^.{1,45}$")){
            resultado.put("Estado", 2);
        } else {
            CentroDeCosto nuevo = new CentroDeCosto();
            if (sup != 0) {
                nuevo.setCategoriaSuperior(sup);
                nuevo.setNivel(padre.getNivel() + 1);
            } else {
                nuevo.setNivel(1);
            }
            nuevo.setNombre(nom);
            centroDeCostoRepo.save(nuevo);
            resultado.put("Estado", 0);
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
            resultado.put("Estado", 4);
        } else if(!nom.matches("^.{1,45}$")){
            resultado.put("Estado", 2);
        } else {
            current.setNombre(nom);
            centroDeCostoRepo.save(current);
            resultado.put("Estado", 0);
        }
        return resultado;
    }

}