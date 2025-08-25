package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.ParteRelacionada;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.ParteRelacionadaRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenSocietario;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.RegimenSocietarioRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.json.JSONObject;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class ParteRelacionadaServiceImpl implements ParteRelacionadaService{

    private final ParteRelacionadaRepository parteRelacionadaRepo;

    private final RegimenSocietarioRepository regimenSocietarioRepo;
    
    public ParteRelacionadaServiceImpl(ParteRelacionadaRepository parteRelacionadaRepo, RegimenSocietarioRepository regimenSocietarioRepo) {
        this.parteRelacionadaRepo = parteRelacionadaRepo;
        this.regimenSocietarioRepo = regimenSocietarioRepo; 
    }

    /**
     *  Permite dar de alta una parte relacionada del tipo Física después de que se validen sus datos.
     * @param nombre Nombre de la parte relacionada.
     * @param nombres Nombres de la parte relacionada.
     * @param primerA Primer apellido de la parte relacionada.
     * @param segundoA Segundo apellido de la parte relacionada.
     * @param rfc RFC de la parte relacionada.
     */
    @Override
    public Map<String, Object> darDeAltaParteRelacionadaFisica(String nombre, String nombres, String primerA,
                                                               String segundoA, String rfc) {
        Map<String, Object> resultado = new HashMap<>();

        resultado.put(CADENA_NOMBRES_CAPITAL, 0);
        resultado.put(CADENA_SEGUNDO_A_CAPITAL, 0);
        resultado.put(CADENA_ESTADO, 5);
        resultado.put(CADENA_CAPITAL_NOMBRE, ComDatosGen.comprobarCadenas(nombre));
        resultado.put("PrimerA",ComDatosGen.comprobarCadenas(primerA));
        validarRFCFisica(rfc, resultado, false);
        if (nombres != null) {
            resultado.put(CADENA_NOMBRES_CAPITAL, ComDatosGen.comprobarCadenas(nombres));
        }
        if (segundoA != null) {
            resultado.put(CADENA_SEGUNDO_A_CAPITAL, ComDatosGen.comprobarCadenas(segundoA));
        }
        if(!resultado.containsValue(1) && !resultado.containsValue(2) && !resultado.containsValue(3)){
            ParteRelacionada nuevo = new ParteRelacionada();
            nuevo.setTipoPersona(CADENA_FISICA_CAPITAL);
            nuevo.setNombre(ComDatosGen.capitalizeWords(nombre));
            nuevo.setNombres(ComDatosGen.capitalizeWords(nombres));
            nuevo.setPrimerApellido(ComDatosGen.capitalizeWords(primerA));
            nuevo.setSegundoApellido(ComDatosGen.capitalizeWords(segundoA));
            nuevo.setRfc(rfc);
            parteRelacionadaRepo.save(nuevo);
            resultado.put(CADENA_ESTADO, 0);
        }
        return resultado;
    }

    /**
     * Como su nombre lo indica valida que la cadena 'rfc' no este vacía, cumpla con el formato de fisica y no exista.
     * @param rfc Cadena a validar.
     * @param resultado Mapeo de los resultados.
     * @param actualizar Indicador si se debe o no comprobar su duplicidad.
     */
    private void validarRFCFisica(String rfc, Map<String, Object> resultado, boolean actualizar) {
        if(rfc.isEmpty()) {
            resultado.put("RFC", 1);
        } else if (rfc.length() != 13 || rfc.contains("&") || !ComDatosGen.comprobarRfc(rfc)) {
            resultado.put("RFC", 2);
        } else if (!actualizar && parteRelacionadaRepo.existsPorRFC(rfc) != 0){
            resultado.put("RFC", 3);
        } else {
            resultado.put("RFC", 0);
        }
    }

    /**
     * Permite dar de alta una parte relacionada del tipo Moral despues de que se validen sus datos.
     * @param idRS Identificador del Regimen Societario de la parte relacionada.
     * @param razonS Razón Social de la parte relacionada.
     * @param rfc RFC de la parte relacionada.
     */
    @Override
    public Map<String, Object> darDeAltaParteRelacionadaMoral(Long idRS, String razonS, String rfc) {
        Map<String, Object> resultado = new HashMap<>();
        String rSocial = ComDatosGen.capitalizeWords(razonS);

        resultado.put(REGIMENSOCIETARIO_IDREGIMENSOCIETARIO, 0);
        resultado.put(CADENA_ESTADO, 5);
        resultado.put(CADENA_RAZONSOCIAL, ComDatosGen.comprobarRazonSocial(rSocial));
        if(resultado.get(CADENA_RAZONSOCIAL).equals(0)){
            resultado.put(CADENA_RAZONSOCIAL, parteRelacionadaRepo.existsPorRS(rSocial) > 0 ? 3 : 0);
        }
        validarRFCMoral(rfc, resultado, false);
        if(idRS == null){
            resultado.put(REGIMENSOCIETARIO_IDREGIMENSOCIETARIO, 1);
        }
        if(!resultado.containsValue(1) && !resultado.containsValue(2) && !resultado.containsValue(3)){
            ParteRelacionada nuevo = new ParteRelacionada();
            nuevo.setTipoPersona("Moral");
            nuevo.setRazonSocial(rSocial);
            nuevo.setIdRegimenSocietario(idRS);
            nuevo.setRfc(rfc);
            parteRelacionadaRepo.save(nuevo);
            resultado.put(CADENA_ESTADO, 0);
        }
        return resultado;
    }

    /**
     * Como su nombre lo indica valida que la cadena 'rfc' no este vacía, cumpla con el formato de moral y no exista.
     * @param rfc Cadena que será validada.
     * @param resultado Mapeo de los resultados.
     * @param actualizar Indicador si se debe o no comprobar su duplicidad.
     */
    private void validarRFCMoral(String rfc, Map<String, Object> resultado, boolean actualizar) {
        if(rfc == null || rfc.isEmpty()) {
            resultado.put("RFC", 1);
        } else if (rfc.length() != 12 || !ComDatosGen.comprobarRfc(rfc)) {
            resultado.put("RFC", 2);
        } else if (!actualizar && parteRelacionadaRepo.existsPorRFC(rfc) != 0){
            resultado.put("RFC", 3);
        } else {
            resultado.put("RFC", 0);
        }
    }

    /**
     * Extraemos todas las cuentas bancarias que cumplan con los filtro asignados.
     * @param nombre Filtro para los nombres.
     * @param rfc Filtro para los rfcs.
     * @param elementos Número de elementos por pagina.
     */
    @Override
    public List<Map<String, Object>> obtenerPartesRelacionadas(String nombre, String rfc, int pagina, int elementos) {
        Pageable pageable = PageRequest.of(pagina, elementos);
        return parteRelacionadaRepo.obtenerPartesRelacionadas(nombre, rfc, pageable).getContent();
    }

    /**
     * Extraemos una parte relacionada de la BD por medio del identificador dado.
     * @param id Identificador de la parte relacionada a buscar.
     */
    @Override
    public Map<String, Object> obtenerParteRelacionada(Long id) throws JsonProcessingException {
        Optional<ParteRelacionada> parteROptional = parteRelacionadaRepo.findPorId(id);

        if(!parteROptional.isPresent()){
            return Collections.emptyMap();
        }

        ParteRelacionada original = parteROptional.get();
        Map<String,Object> resultado = new HashMap<>();

        resultado.put("Tipo", original.getTipoPersona());
        resultado.put("RFC", original.getRfc());
        if(original.getRazonSocial() != null){
            resultado.put(CADENA_RAZONSOCIAL, original.getRazonSocial());
            resultado.put("IdRegimenS", original.getIdRegimenSocietario());
            RegimenSocietario extraccion = regimenSocietarioRepo.findPorId(original.getIdRegimenSocietario());
            resultado.put("RegimenSocietario", extraccion.getNombreRegimenSocietario());
            resultado.put("ClaveRegimenS", extraccion.getClave());
        } else {
            resultado.put(CADENA_CAPITAL_NOMBRE, original.getNombre());
            resultado.put("Nombre(s)", original.getNombres());
            resultado.put("PrimerApellido", original.getPrimerApellido());
            resultado.put("SegundoApellido", original.getSegundoApellido());
        }

        return resultado;
    }

    /**
     * Método que sirve de filtro para determinar que tipo de parte relacionada es y extraer la información del json.
     * @param json Contiene los nuevos datos para la actualización.
     */
    @Override
    public Map<String, Object> actualizarParteRelacionada(JSONObject json) {
        Map<String,Object> resultado = new HashMap<>();
        Optional<ParteRelacionada> parteROptional = parteRelacionadaRepo.findPorId(json.getLong("id"));

        if(!parteROptional.isPresent()){
            resultado.put(CADENA_ESTADO, 4);
            return resultado;
        }

        String rfc = json.getString("rfc").trim().toUpperCase();

        if(parteROptional.get().getTipoPersona().equals(CADENA_FISICA_CAPITAL)){
            resultado.put("Tipo", CADENA_FISICA_CAPITAL);
            String primerA = json.getString("primerA").trim();
            String segundoA = json.isNull(CADENA_SEGUNDO_A) || json.getString(CADENA_SEGUNDO_A).isBlank() ? null :
                    json.getString(CADENA_SEGUNDO_A).trim();
            String nombre = json.getString(CADENA_NOMBRE).trim();
            String nombres = json.isNull(CADENA_NOMBRES) || json.getString(CADENA_NOMBRES).isBlank() ? null :
                    json.getString(CADENA_NOMBRES).trim();
            modificarFisica(rfc, nombre, nombres, primerA, segundoA, parteROptional.get(), resultado);
        } else {
            resultado.put("Tipo", "Moral");
            Long idRS = json.getLong("idRS");
            String razonS = json.getString("razonS").trim();
            modificarMoral(rfc, idRS, razonS, parteROptional.get(), resultado);
        }
        return resultado;
    }

    /**
     * Valida los datos recibidos y en caso que no haya problema actualizara la parte relacionada.
     * @param rfc Cadena para el RFC.
     * @param idRS Identificador del Regimen Societario.
     * @param razonS Cadena para la Razón Social.
     * @param parteRelacionada Antigua Parte Relacionada a actualizar.
     * @param resultado Mapeo de los resultados.
     */
    private void modificarMoral(String rfc, Long idRS, String razonS, ParteRelacionada parteRelacionada,
                                Map<String, Object> resultado) {
        String rSocial = ComDatosGen.capitalizeWords(razonS);

        resultado.put(CADENA_ESTADO, 5);
        resultado.put(REGIMENSOCIETARIO_IDREGIMENSOCIETARIO, 0);
        resultado.put(CADENA_RAZONSOCIAL, ComDatosGen.comprobarRazonSocial(rSocial));
        validarRFCMoral(rfc, resultado, parteRelacionada.getRfc().equals(rfc));
        if(idRS == null){
            resultado.put(REGIMENSOCIETARIO_IDREGIMENSOCIETARIO, 1);
        }
        if(resultado.get(CADENA_RAZONSOCIAL).equals(0)){
            resultado.put(CADENA_RAZONSOCIAL, parteRelacionadaRepo.existsPorRS(rSocial) > 0 ? 3 : 0);
        }
        if(!resultado.containsValue(1) && !resultado.containsValue(2) && !resultado.containsValue(3)){
            parteRelacionada.setRazonSocial(rSocial);
            parteRelacionada.setIdRegimenSocietario(idRS);
            parteRelacionada.setRfc(rfc);
            parteRelacionadaRepo.save(parteRelacionada);
            resultado.put(CADENA_ESTADO, 0);
        }
    }

    /**
     * Por medio de los datos recibidos actualizara la Parte Relacionada siempre y cuadno sean validos.
     * @param rfc Cadena del RFC.
     * @param nombre Cadena del Nombre.
     * @param nombres Cadena de los Nombres.
     * @param primerA Cadena del Primer Apellido.
     * @param segundoA Cadena del Segundo Apellido.
     * @param parteRelacionada Contiene la Parte Relacionada a Actualizar.
     * @param resultado Mapeo de los resultados hasta el momento.
     */
    private void modificarFisica(String rfc, String nombre, String nombres, String primerA, String segundoA,
                                 ParteRelacionada parteRelacionada, Map<String, Object> resultado) {
        resultado.put(CADENA_ESTADO, 5);
        resultado.put(CADENA_CAPITAL_NOMBRE, ComDatosGen.comprobarCadenas(nombre));
        resultado.put(CADENA_NOMBRES_CAPITAL, 0);
        resultado.put("PrimerA",ComDatosGen.comprobarCadenas(primerA));
        resultado.put(CADENA_SEGUNDO_A_CAPITAL, 0);
        if (nombres != null) {
            resultado.put(CADENA_NOMBRES_CAPITAL, ComDatosGen.comprobarCadenas(nombres));
        }
        validarRFCFisica(rfc, resultado, parteRelacionada.getRfc().equals(rfc));
        if (segundoA != null) {
            resultado.put(CADENA_SEGUNDO_A_CAPITAL, ComDatosGen.comprobarCadenas(segundoA));
        }
        if(!resultado.containsValue(1) && !resultado.containsValue(2) && !resultado.containsValue(3)){
            parteRelacionada.setNombre(ComDatosGen.capitalizeWords(nombre));
            parteRelacionada.setNombres(ComDatosGen.capitalizeWords(nombres));
            parteRelacionada.setPrimerApellido(ComDatosGen.capitalizeWords(primerA));
            parteRelacionada.setSegundoApellido(ComDatosGen.capitalizeWords(segundoA));
            parteRelacionada.setRfc(rfc);
            parteRelacionadaRepo.save(parteRelacionada);
            resultado.put(CADENA_ESTADO, 0);
        }
    }

    /**
     * Encargado de comprobar que la Parte Relacionada exista para luego eliminarla.
     * @param id Identificador de la Parte Relacionada a eliminar.
     */
    @Override
    public Map<String, Object> eliminarParteRelacionada(Long id) {
        Map<String, Object> resultado = new HashMap<>();
        Optional<ParteRelacionada> parteROptional = parteRelacionadaRepo.findPorId(id);

        if(!parteROptional.isPresent()){
            resultado.put(CADENA_ESTADO, 4);
            return resultado;
        }

        parteRelacionadaRepo.eliminarParteRelacionadaPorId(id);
        resultado.put(CADENA_ESTADO, 0);
        return resultado;
    }
}