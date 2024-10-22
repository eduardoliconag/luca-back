package mx.com.ficachi.fch_luca_back.master.seleccionempresa.services;


import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRespository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Fechas;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;

@Service
public class EmpresaServiceImpl implements EmpresaService{
    @Autowired
    private final EmpresaRespository empresaRespository;
    @Autowired
    private final UsuarioRepository usuarioRepository;

    public EmpresaServiceImpl(EmpresaRespository empresaRespository, UsuarioRepository usuarioRepository){
        this.empresaRespository=empresaRespository;
        this.usuarioRepository=usuarioRepository;
    }

    @Override
    public List<Empresa> findAll() {
        return empresaRespository.findAll();
    }

    @Override
    public Optional<Empresa> findById(Long id) {
        return empresaRespository.findById(id);
    }

    @Override
    public Empresa save(Empresa user) {
        return empresaRespository.save(user);
    }

    @Override
    public void remove(Long id) {
    empresaRespository.deleteById(id);
    }

    @Override
    public List<Map<String,Object>> obtenerEmpresas(String correo){
        Optional<Usuario> usuario=usuarioRepository.findByCorreo(correo);
        if(usuario.isPresent()){
            return empresaRespository.obtenerEmpresa(correo);
        }else{
            return Collections.emptyList();
        }
    }

    //Obtiene una lsita de años, desde el año de operación hasta cuatro años después de la fecha actal
    @Override
    public List<Integer> obtenerOperacion(String url){
        Optional<Empresa> empresa = empresaRespository.findByUrl( url );
        List<Integer> fechas=new ArrayList<>();
        if( empresa.isPresent() ) {
            int operacion = empresa.get().getFechaOperacion().getYear();
            for ( int i = operacion; i <= LocalDate.now().getYear() + 4; i++ ) {
                fechas.add( i );
            }
           return fechas;
        }
        else{
            return Collections.emptyList();
        }
    }

    //Obtiene una lista de meses, si es igual al año de inicio solo retorna los meses subsecuentes al de inicio
    @Override
    public List<String> obtenerPeriodo ( String urlEmpresa , int year){
        Optional<Empresa> empresa = empresaRespository.findByUrl( urlEmpresa );

        if( empresa.isPresent() ) {
            int mesInicio = empresa.get().getFechaOperacion().getMonthValue();
            if( year != empresa.get().getFechaOperacion().getYear()) mesInicio=1;
            return Fechas.obtenerMesString( mesInicio );
        }
        return Collections.emptyList();
    }

    /**
     * compara dos fechas, validando si son correctas
     * @param empresa la empresa de la cuál se van a extraer las fechas
     * @return regresa un int con el estado de la validacion
     */
    @Override
    public int comprobarFechas( Empresa empresa) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            LocalDate fechaOperacion = empresa.getFechaOperacion();
            LocalDate fechaUso = empresa.getFechaUso();
            if (fechaOperacion.isBefore(fechaUso) || fechaUso.equals(fechaOperacion) ) {
                return 0; //fecha correcta
            } else if (fechaOperacion.isAfter(fechaUso)) {
                return 1;// La fecha de inicio operacion no debe ser posterior a la fecha
                //de inicio de uso de la aplicación
            } else {
                return 0;//fecha correcta
            }
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Guarda una empresa
     * @param empresa la empresa la cuál se piensa guardar
     * @param correo el correo de un usuario al que corresponde para asignar el idCliente
     * @param persona la persona de la cuál piensa guardarse el idPersona
     */
    @Override
    public void guardarEmpresa ( Empresa empresa, String correo, Persona persona){
        empresa.setIdPersona(persona.getIdPersona());
        empresa.setIdCliente( empresaRespository.obtenerIdClientePorCorreo( correo ) );
        empresa.setUrl("fch-luca_"+persona.getRfc());
        empresaRespository.save( empresa );
    }

    @Override
    public Long obtenerIdClientePorCorreo(String correo) {
        return empresaRespository.obtenerIdClientePorCorreo(correo);
    }


}
