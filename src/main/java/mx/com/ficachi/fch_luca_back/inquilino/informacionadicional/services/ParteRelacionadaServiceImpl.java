package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.ParteRelacionada;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.ParteRelacionadaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ParteRelacionadaServiceImpl implements ParteRelacionadaService{

    @Autowired
    ParteRelacionadaRepository parteRelacionadaRepo;

    /**
     *  Permite dar de alta una parte relacionada del tipo Física despues de que se validen sus datos.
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

        resultado.put("RFC", 0);
        resultado.put("Nombres", 0);
        resultado.put("SegundoA", 0);
        resultado.put("Estado", 5);
        resultado.put("Nombre", ComDatosGen.comprobarCadenas(nombre));
        resultado.put("PrimerA",ComDatosGen.comprobarCadenas(primerA));
        if(rfc.isEmpty()) {
            resultado.put("RFC", 1);
        } else if (rfc.length() != 13 || rfc.contains("&") || !ComDatosGen.comprobarRfc(rfc)) {
            resultado.put("RFC", 2);
        } else if (parteRelacionadaRepo.existsPorRFC(rfc) != 0){
            resultado.put("RFC", 3);
        }
        if (nombres != null) {
            resultado.put("Nombres", ComDatosGen.comprobarCadenas(nombres));
        }
        if (segundoA != null) {
            resultado.put("SegundoA", ComDatosGen.comprobarCadenas(segundoA));
        }
        if(!resultado.containsValue(1) && !resultado.containsValue(2) && !resultado.containsValue(3)){
            ParteRelacionada nuevo = new ParteRelacionada();
            nuevo.setTipoPersona("Física");
            nuevo.setNombre(ComDatosGen.capitalizeWords(nombre));
            nuevo.setNombres(ComDatosGen.capitalizeWords(nombres));
            nuevo.setPrimerApellido(ComDatosGen.capitalizeWords(primerA));
            nuevo.setSegundoApellido(ComDatosGen.capitalizeWords(segundoA));
            nuevo.setRfc(rfc);
            parteRelacionadaRepo.save(nuevo);
            resultado.put("Estado", 0);
        }
        return resultado;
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

        resultado.put("RFC", 0);
        resultado.put("IdRegimenSocietario", 0);
        resultado.put("Estado", 5);
        resultado.put("RazonSocial", ComDatosGen.comprobarRazonSocial(rSocial));
        if(resultado.get("RazonSocial").equals(0)){
            resultado.put("RazonSocial", parteRelacionadaRepo.existsPorRS(rSocial) > 0 ? 3 : 0);
        }
        if(rfc == null && rfc.isEmpty()) {
            resultado.put("RFC", 1);
        } else if (rfc.length() != 12 || !ComDatosGen.comprobarRfc(rfc)) {
            resultado.put("RFC", 2);
        } else if (parteRelacionadaRepo.existsPorRFC(rfc) != 0){
            resultado.put("RFC", 3);
        }
        if(idRS == null){
            resultado.put("IdRegimenSocietario", 1);
        }
        if(!resultado.containsValue(1) && !resultado.containsValue(2) && !resultado.containsValue(3)){
            ParteRelacionada nuevo = new ParteRelacionada();
            nuevo.setTipoPersona("Moral");
            nuevo.setRazonSocial(rSocial);
            nuevo.setIdRegimenSocietario(idRS);
            nuevo.setRfc(rfc);
            parteRelacionadaRepo.save(nuevo);
            resultado.put("Estado", 0);
        }
        return resultado;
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
}