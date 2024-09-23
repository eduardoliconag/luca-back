package mx.com.ficachi.master.listaDeEmpresas.controller;

import java.util.HashMap;
import java.util.Map;

import mx.com.ficachi.inquilino.utilities.UsuarioActual;
import mx.com.ficachi.master.login.repositories.VistaUsuariosRepository;
import mx.com.ficachi.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.master.multitenant.services.TenantService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import mx.com.ficachi.master.listaDeEmpresas.services.EmpresaService;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/fch-fiscal/lista-empresas")
public class EmpresaController {
		
	  /**se instacia al servicio*/
	  @Autowired
	  private EmpresaService empresaService;
	  @Autowired
	  private TenantService tenantService;
	  @Autowired
	  private UsuarioActual usuarioActual;
	  @Autowired
	  private VistaUsuariosRepository vistaUsuariosRepository;

	  @GetMapping
	  public ResponseEntity<?> obtenerEmpresas(@RequestParam String correo){
		  Map<String, Object> map = new HashMap<>();
		  map.put("Empresas", empresaService.obtenerEmpresas(correo));
		  return ResponseEntity.ok().body(map);
	  }

	@GetMapping("/ejercicios")
	public ResponseEntity<?> obtenerEjercicio(@RequestParam String correo){
		Map<String, Object> map = new HashMap<>();
		map.put("Ejercicio", empresaService.obtenerEjercicio(correo));
		return ResponseEntity.ok().body(map);
	}
	@PostMapping("/seleccionar-empresa")
	public ResponseEntity<?> seleccionarEmpresa(@RequestBody Map<String, String> request) {
		String url = request.get("url");
		String ejercicioActivo = request.get("ejercicio");


		try{

			usuarioActual.setUsuario(vistaUsuariosRepository.findByCorreo(usuarioActual.getCorreo()).get());
			usuarioActual.setEjercicioActivo(ejercicioActivo);
			tenantService.changeTenant(url);
			return ResponseEntity.ok("Empresa Seleccionada: " + url + " \nEjercicio selecionado: "+ ejercicioActivo);
		}catch (Exception e){
			return ResponseEntity.badRequest().body("empresa no seleccionada :c" + e.getMessage());
		}

	}
	  
}
