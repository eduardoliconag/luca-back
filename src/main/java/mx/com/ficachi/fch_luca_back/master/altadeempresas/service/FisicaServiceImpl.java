package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Fisica;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.FisicaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FisicaServiceImpl implements FisicaService {

    @Autowired
    FisicaRepository fisicaRepository;
    @Autowired
    PersonaService personaService;

    @Override
    public int comprobarFisica(Fisica fisica) {
        try{
            if( fisica.getNombre() != null ){
                if( ComDatosGen.comprobarCadenase( fisica.getNombres() ) || fisica.getNombres().isEmpty()) {
                    if ( fisica.getPrimerApellido() != null ) {
                        if(ComDatosGen.comprobarCadenase( fisica.getSegundoApellido() )) {
                                return 0; //Se guardo exitosament
                        }return 4;//El segundo apellido no es una cadena valida
                    }return 3;//primer apellido esta vacio
                }return 2; //Nombres no es una cadena valida
            }return 1;
        }catch ( Exception e ){
            return -1;
        }
    }
    @Override
    public void guardarFisica(Fisica fisica){
        fisicaRepository.save(fisica);
    }
    /**
     *Permite comprobar un nombre de una persona
     * @param nombre recibe el nombre al comprobar
     * @return devuelve un 0 cuando el nombre cumple con el patron
     */
    @Override
    public Integer comprobarNombre ( String nombre ) {
        return (ComDatosGen.comprobarCadenase(nombre))?0:1;
    }

}
