package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Fisica;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.FisicaRepository;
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
        body.put("nombre", "Sin validar");
        body.put("nombres", "Sin validar");
        body.put("primer_apellido", "Sin validar");
        body.put("segundo_apellido", "Sin validar");

        try{
            if( fisica.getNombre() == null && fisica.getNombre().isEmpty() ||
                    !ComDatosGen.comprobarCadena(fisica.getNombre())){
                body.replace("nombre","Campo requerido no capturado, y/o no se cumple con el formato correcto.");
            }body.replace("nombre","Correcto");
            if (fisica.getNombres()!=null || !fisica.getNombres().isEmpty()
                    || ComDatosGen.comprobarCadenas(fisica.getNombres()) != 0) {

                body.replace("nombres",1); //Nombres no es una cadena valida
            }body.replace("nombres","Correcto");
            if (fisica.getPrimerApellido() == null && fisica.getPrimerApellido().isEmpty()) {
                body.replace("primer_apellido","Campo requerido no capturado, y/o no se cumple con el formato correcto.");
            }body.replace("primer_apellido","Correcto");
            if (fisica.getSegundoApellido() != null || !fisica.getSegundoApellido().isEmpty()) {
                //El segundo apellido no es una cadena valida
                body.replace("segundo_apellido",1);
            }
            if(ComDatosGen.comprobarCadenas(fisica.getSegundoApellido())== 0){
                body.replace("segundo_apellido",2);
            }
            body.replace("segundo_apellido","Correcto");

            return body; //Se guardo exitosamente
        }catch ( Exception e ){
            return e.getMessage();
        }
    }
    @Override
    public void guardarFisica(Fisica fisica, Persona persona){
        fisica.setIdPersona(persona.getIdPersona());
        fisica.setNombre(ComDatosGen.capitalizeWords(fisica.getNombre()).trim());
        if(fisica.getNombres() != null && !fisica.getNombres().isEmpty()) {
            fisica.setNombres(ComDatosGen.capitalizeWords(fisica.getNombres()).trim());
        }
        fisica.setPrimerApellido(ComDatosGen.capitalizeWords(fisica.getPrimerApellido()).trim());
        if(fisica.getSegundoApellido() != null && !fisica.getSegundoApellido().isEmpty()) {
            fisica.setSegundoApellido(ComDatosGen.capitalizeWords(fisica.getSegundoApellido()).trim());
        }
        fisicaRepository.save(fisica);
    }

    @Override
    public void guardarFisica(Fisica fisica) {
        fisicaRepository.save(fisica);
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
        return fisicaRepository.findByIdFisica(id);
    }

}
