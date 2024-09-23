package mx.com.ficachi.master.listaDeEmpresas.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.w3c.dom.ls.LSException;

import com.fasterxml.jackson.databind.jsontype.impl.AsDeductionTypeDeserializer;

import mx.com.ficachi.master.login.repositories.VistaUsuariosRepository;	



@Service
public class EmpresaService {

	/**se llama a UsuarioRepository*/
	@Autowired
	private VistaUsuariosRepository vistaUsuarioRepo;
	
	/**utiliza el UsuarioRepository para obtener una lista de empresas asociadas al correo*/
	public List<Map<String, Object>> obtenerEmpresas (String correo){
		List<Map<String, Object>> listaEmpresas = vistaUsuarioRepo.busquedaEmpresas(correo);
		return listaEmpresas;
	}
	/**utiliza el UsuarioRepository para obtener los Ejercicios activos*/
	public List<Map<String, Object>> obtenerEjercicio (String correo){
		List<Map<String, Object>> listaEjercicio = vistaUsuarioRepo.busquedaEjercicio(correo);
		return listaEjercicio;
	}

}
