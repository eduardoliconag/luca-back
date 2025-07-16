package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CentroDeCostoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.SucursalRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.NodeTree;
import org.json.JSONObject;

import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class AlmacenDigitalServiceImpl implements AlmacenDigitalService{

    private final CentroDeCostoRepository centroDeCostoRepo;
    private final SucursalRepository sucursalRepo;

    Logger logger = Logger.getLogger(AlmacenDigitalServiceImpl.class.getName());

    public AlmacenDigitalServiceImpl(CentroDeCostoRepository centroDeCostoRepo, SucursalRepository sucursalRepo) {
        this.centroDeCostoRepo = centroDeCostoRepo;
        this.sucursalRepo = sucursalRepo;
    }

    @Override
    public Map<String, Object> validarFiltrosCFDIs(JSONObject jsonFiltros) {
        Map<String, Object> resultado = new HashMap<>();
        String emisorMinuscula = CFDI_EMISOR.toLowerCase();

        try {
            String ejercicio = jsonFiltros.optString(CADENA_EJERCICIO);
            String periodo = jsonFiltros.optString(CADENA_PERIODO);
            String emisor = jsonFiltros.optString(emisorMinuscula);
            String uso = jsonFiltros.optString(CADENA_USO, null);
            String tipo = jsonFiltros.optString(TIPOREGIMEN_TIPO, null);
            String metodo = jsonFiltros.optString(CADENA_METODO, null);
            String forma = jsonFiltros.optString(CADENA_FORMA, null);
            String nombre = jsonFiltros.optString(CADENA_NOMBRE);
            resultado.put(CADENA_EJERCICIO, verificarNulos(ejercicio, false, false, true));
            resultado.put(CADENA_PERIODO, verificarNulos(periodo, false, false, true));
            resultado.put(emisorMinuscula, verificarNulos(emisor, false, true, false));
            resultado.put(CADENA_USO, verificarNulos(uso, true, false, false));
            resultado.put(TIPOREGIMEN_TIPO, verificarNulos(tipo, true, false, false));
            resultado.put(CADENA_METODO,  verificarNulos(metodo, true, false, false));
            resultado.put(CADENA_FORMA, verificarNulos(forma, true, false, false));
            resultado.put(CADENA_NOMBRE, verificarNulos(nombre, false, true, false));
        } catch (Exception e){
            logger.log(Level.SEVERE, e.getMessage(), e);
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_ERROR, e.getMessage(), KEY_RESULTADO,
                    Collections.emptyList());
        }

        if(resultado.containsValue(CODIGO_VACIO)){
            resultado.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            resultado.put(KEY_RESULTADO, Collections.emptyList());
        } else {
            resultado.put(KEY_ESTATUS, CODIGO_EXITO);
            // datosCFDIXMLRepo.obtenerCFDIsFiltrados(zonaHoraria, );
        }
        return resultado;
    }

    /**
     * Se encarga de verificar que la cadena que funje como filtro tenga el formato correcto.
     * @param cadena Cadena que sirve como filtro y puede ser nula.
     * @param puedeSerNulo Bandera que se encarga de indicar si el valor puede ser nulo.
     * @param puedeEstarVacio Bandera que se encarga de indicar si el valor puede estar vacio.
     * @param esNumero Bandera que se encarga de indicar si el valor debe ser evaluado como número.
     *          <li>0 - Valido.</li>
     *          <li>1 - Esta vacio o nulo y no debería serlo.</li>
     *          <li>2 - No tiene el formato correcto.</li>
     */
    private int verificarNulos(String cadena, boolean puedeSerNulo, boolean puedeEstarVacio, boolean esNumero){
        if(esNumero){
            return ComDatosGen.comprobarCadenasNum10Dig(cadena);
        }
        if(cadena == null){
            return puedeSerNulo ? CODIGO_EXITO : CODIGO_VACIO;
        }
        if(cadena.isEmpty()){
            return puedeEstarVacio ? CODIGO_EXITO : CODIGO_VACIO;
        }
        return CODIGO_EXITO;
    }


    public Map<String, Object> obtenerCentrosDeCostosYSucursales() {
        Map<String, Object> resultado = new HashMap<>();
        List<Map<String, Object>> nodosBD = centroDeCostoRepo.obtenerCentrosDeCostos();
        resultado.put("CentrosDeCostos", NodeTree.buildTree(nodosBD, null));
        resultado.put("Sucursales",sucursalRepo.obtenerSucursalesSinPaginacion());

        return resultado;
    }





}