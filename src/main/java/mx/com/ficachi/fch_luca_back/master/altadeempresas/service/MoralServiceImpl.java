package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Moral;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.MoralRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.RegimenSocietarioRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class MoralServiceImpl implements MoralService {

    @Autowired
    MoralRepository moralRepository;
    @Autowired
    RegimenSocietarioService regimenSocietarioService;

    //Comprueba que la razon social no este vacia y que el nombre cumpla con el patron
    @Override
    public Object comprobarMoral(Moral moral) {
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("razon_social",2);
        if (moral.getRazonSocial()==null && moral.getRazonSocial().isEmpty()) {
            body.replace("razon_social", 1); // La razón social se encuentra vacia o es nula
            return body;
        }
        if (ComDatosGen.comprobarRazonSocial(moral.getRazonSocial()) != 0) {
            body.replace("razon_social",2);
            //La razon Social no cumple con el patron
            return body;
        }
        if (moralRepository.existsByPropiedadIgnoreCaseAndAccent(moral.getRazonSocial()) == 1) {
            body.replace("razon_social", 3); //La razón social ya existe
            return body;
        }
        body.replace("razon_social",0);
        return body; //Se guardo exitosament
    }

    /**
     * Guarda una persona moral
     * @param moral obtiene todas las propiedades del objeto de persona moral
     * @param persona de este objeto obtiene el id_persona para asignarla a la persona moral
     */
    @Override
    public void guardarMoral(Moral moral, Persona persona){
        moral.setIdPersona(persona.getIdPersona());
        String rS = ComDatosGen.capitalizeWords(moral.getRazonSocial().trim());
        moral.setRazonSocial(rS.isEmpty() ? null : rS);
        TenantContext.regresarAGeneral();
        moralRepository.save(moral);
        TenantContext.regresarALastTenant();

    }

    //Hace el guardado de una persona moral
    @Override
    public void guardarMoral(Moral moral) {
        String rS = ComDatosGen.capitalizeWords(moral.getRazonSocial().trim());
        moral.setRazonSocial(rS.isEmpty() ? null : rS);
        TenantContext.regresarAGeneral();
        moralRepository.save(moral);
        TenantContext.regresarALastTenant();
    }

    //Metodo independiente para comprobar que la razon social fue correctamente ingresada respecto al patron
    @Override
    public int comprobarRazonSocial (String razonSocial){
        return ComDatosGen.comprobarRazonSocial(razonSocial);
    }

    //Busca una persona moral por el id
    @Override
    public Optional<Moral> buscarPersonaMoral(Long idMoral) {
        return moralRepository.findPorIdMoral(idMoral);
    }
}
