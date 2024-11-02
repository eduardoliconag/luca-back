package mx.com.ficachi.fch_luca_back.master.seleccionempresa.services;


import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Cliente;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Fisica;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Moral;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Fechas;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;

@Service
public class EmpresaServiceImpl implements EmpresaService{
    @Autowired
    private final EmpresaRepository empresaRepository;
    @Autowired
    private final UsuarioRepository usuarioRepository;

    public EmpresaServiceImpl(EmpresaRepository empresaRepository, UsuarioRepository usuarioRepository){
        this.empresaRepository = empresaRepository;
        this.usuarioRepository=usuarioRepository;
    }

    @Override
    public List<Empresa> findAll() {
        return empresaRepository.findAll();
    }

    @Override
    public Optional<Empresa> findById(Long id) {
        return empresaRepository.findById(id);
    }

    @Override
    public Empresa save(Empresa user) {
        return empresaRepository.save(user);
    }

    @Override
    public void remove(Long id) {
    empresaRepository.deleteById(id);
    }

    @Override
    public List<Map<String,Object>> obtenerEmpresas(String correo){
        Optional<Usuario> usuario=usuarioRepository.findByCorreo(correo);
        if(usuario.isPresent()){
            return empresaRepository.obtenerEmpresa(correo);
        }else{
            return Collections.emptyList();
        }
    }

    //Obtiene una lista de años, desde el año de operación hasta cuatro años después de la fecha actual
    @Override
    public List<Integer> obtenerOperacion(String url){
        Optional<Empresa> empresa = empresaRepository.findByUrl( url );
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
        Optional<Empresa> empresa = empresaRepository.findByUrl( urlEmpresa );

        if( empresa.isPresent() ) {
            int mesInicio = empresa.get().getFechaOperacion().getMonthValue();
            if( year != empresa.get().getFechaOperacion().getYear()) mesInicio=1;
            return Fechas.obtenerMesString( mesInicio );
        }
        return Collections.emptyList();
    }

    @Override
public Object comprobarFechas( Empresa empresa) {
    if (empresa.getFechaOperacion() == null) {
        if(empresa.getFechaUso() == null){return "Campo requerido no capturado, y/o no se cumple con el formato correcto";
        }return "Campo requerido no capturado, y/o no se cumple con el formato correcto";
    }

    LocalDate fechaOperacion = empresa.getFechaOperacion();
    LocalDate fechaUso = empresa.getFechaUso();
    
    if (fechaOperacion.isBefore(fechaUso) || fechaUso.equals(fechaOperacion) ) {
        return "Correcto"; // Fecha correcta
    } else if (fechaOperacion.isAfter(fechaUso)) {
        return "Fecha no valida"; // La fecha de inicio operación no debe ser posterior a la fecha de inicio de uso de la aplicación
    } else {
        return "Correcto"; // Fecha correcta
    }
}

    /**
     * Guarda una empresa
     * @param empresa la empresa la cuál se piensa guardar
     * @param correo el correo de un usuario al que corresponde para asignar el idCliente
     * @param persona la persona de la cuál piensa guardarse el idPersona
     */
    @Override
    public void guardarEmpresa (Empresa empresa, Cliente cliente, Persona persona){
        empresa.setIdPersona(persona.getIdPersona());
        empresa.setIdCliente( cliente.getIdCliente());
        empresa.setUrl("fch_luca_"+persona.getRfc());
        empresa.setEjercicioActivo(LocalDate.now().getYear());
        empresa.setPeriodoActivo(LocalDate.now().getMonthValue());
        empresaRepository.save( empresa );
    }

    @Override
    public Long obtenerIdClientePorCorreo(String correo) {
        return empresaRepository.obtenerIdClientePorCorreo(correo);
    }

    @Override
    public Empresa buscarPorUrl(String url) {
        Optional<Empresa> empresa = empresaRepository.findByUrl(url);
        return (empresa.isPresent())? empresa.get():null;
    }

    @Override
    public int obtenerEstatus(Persona persona, Fisica fisica) {
        if(!fisica.getNombre().isEmpty() && !fisica.getNombres().isEmpty() && !fisica.getPrimerApellido().isEmpty() &&
        !fisica.getSegundoApellido().isEmpty() && !persona.getRfc().isEmpty()) {
            Optional<Integer> resultado = empresaRepository.estatusEmpresaFisica(fisica.getNombre(), fisica.getNombres(), fisica.getPrimerApellido(),
                    fisica.getSegundoApellido(), persona.getRfc());
            if(resultado.isPresent()){
                return resultado.get();
            }
        }return -1;

    }

    @Override
    public int obtenerEstatus(Persona persona, Moral moral) {
        if(!moral.getRazonSocial().isEmpty() && !persona.getRfc().isEmpty()) {
            Optional<Integer> resultado =empresaRepository.estatusEmpresaMoral(moral.getRazonSocial(), persona.getRfc());
            if(resultado.isPresent()){
                return resultado.get();
            }
        }return -1;
    }

    @Override
    public Map<String,Object> obtenerAltaEmpresa(Long idEmpresa) {

        Optional<Empresa> empresa = empresaRepository.findByIdEmpresa(idEmpresa);
        if(empresa.isPresent()){
            return empresaRepository.obtenerAltaEmpresa(idEmpresa);
        }
        return null;
    }


}
