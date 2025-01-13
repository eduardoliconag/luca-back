package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Fisica;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.FisicaRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class FisicaServiceImpl implements FisicaService {

    @Autowired
    FisicaRepository fisicaRepository;
    @Autowired
    PersonaService personaService;

    @Override
    public Object comprobarFisica(Fisica fisica) {
        Map<String, Object> body = new HashMap<>();
        body.put("nombre", 2);
        body.put("nombres", 2);
        body.put("primer_apellido", 2);
        body.put("segundo_apellido", 2);

        try{
            if( fisica.getNombre() == null || fisica.getNombre().isEmpty()){
                body.replace("nombre",1);
            } else if (!ComDatosGen.comprobarCadena(fisica.getNombre())){
                body.replace("nombre",2);
            } else {
                body.replace("nombre",0);
            }
            if (fisica.getNombres() !=null && !fisica.getNombres().isEmpty() && (fisica.getNombres().isEmpty()
                    || ComDatosGen.comprobarCadenas(fisica.getNombres()) != 0)) {
                body.replace("nombres",2); //Nombres no es una cadena valida
            } else {
                body.replace("nombres",0);
            }
            if (fisica.getPrimerApellido() == null || fisica.getPrimerApellido().isEmpty()) {
                body.replace("primer_apellido",1);
            } else if(ComDatosGen.comprobarCadenas(fisica.getPrimerApellido()) != 0){
                body.replace("primer_apellido",2);
            } else {
                body.replace("primer_apellido",0);
            }
            if (fisica.getSegundoApellido() != null && !fisica.getSegundoApellido().isEmpty() && (fisica.getSegundoApellido().isEmpty() ||
                    ComDatosGen.comprobarCadenas(fisica.getSegundoApellido()) != 0)){
                body.replace("segundo_apellido",2);
            } else {
                body.replace("segundo_apellido",0);
            }
            return body; //Se guardo exitosamente
        }catch ( Exception e ){
            return e.getMessage();
        }
    }
    @Override
    public void guardarFisica(Fisica fisica, Persona persona){
        fisica.setIdPersona(persona.getIdPersona());
        fisica.setNombre(ComDatosGen.capitalizeWords(fisica.getNombre()).trim());
        if(fisica.getNombres() != null && !fisica.getNombres().trim().isEmpty()) {
            fisica.setNombres(ComDatosGen.capitalizeWords(fisica.getNombres()));
        }
        fisica.setPrimerApellido(ComDatosGen.capitalizeWords(fisica.getPrimerApellido()).trim());
        if(fisica.getSegundoApellido() != null && !fisica.getSegundoApellido().trim().isEmpty()) {
            fisica.setSegundoApellido(ComDatosGen.capitalizeWords(fisica.getSegundoApellido()));
        }
        TenantContext.regresarAGeneral();
        fisicaRepository.save(fisica);
        TenantContext.regresarALastTenant();
    }

    @Override
    public void guardarFisica(Fisica fisica) {
        fisica.setNombre(ComDatosGen.capitalizeWords(fisica.getNombre()).trim());
        if(fisica.getNombres() != null && !fisica.getNombres().trim().isEmpty()) {
            fisica.setNombres(ComDatosGen.capitalizeWords(fisica.getNombres()));
        }
        fisica.setPrimerApellido(ComDatosGen.capitalizeWords(fisica.getPrimerApellido()).trim());
        if(fisica.getSegundoApellido() != null && !fisica.getSegundoApellido().trim().isEmpty()) {
            fisica.setSegundoApellido(ComDatosGen.capitalizeWords(fisica.getSegundoApellido()));
        }
        TenantContext.regresarAGeneral();
        fisicaRepository.save(fisica);
        TenantContext.regresarALastTenant();
    }

    /**
     *Permite comprobar un nombre de una persona
     * @param nombre recibe el nombre al comprobar
     * @return devuelve un 0 cuando el nombre cumple con el patron
     */
    @Override
    public Integer comprobarNombre ( String nombre ) {
        if(!nombre.isEmpty()) {
            if (ComDatosGen.comprobarCadena(nombre)) {
                return 0;
            }return 2;//si el dato ingresado no coincide con el patron
        }return 1; //si el dato ingresado esta vacio
    }

    @Override
    public Optional<Fisica> buscarPorId(Long id) {
        return fisicaRepository.findPorIdFisica(id);
    }

}
