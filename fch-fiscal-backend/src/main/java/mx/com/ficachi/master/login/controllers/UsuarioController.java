package mx.com.ficachi.master.login.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import mx.com.ficachi.master.login.models.entities.Usuario;
import mx.com.ficachi.master.login.models.entities.VistaUsuarios;
import mx.com.ficachi.master.login.repositories.VistaUsuariosRepository;
import mx.com.ficachi.master.login.services.UsuarioService;

@RestController
@RequestMapping("/fch-fiscal/usuarios") // Declaracion de url /usuarios
@CrossOrigin(origins = "http://localhost:4200")
public class UsuarioController {
    
    @Autowired
    private UsuarioService service;

    @Autowired
    private VistaUsuariosRepository repositoryVista;

    private Sort.Direction getSortDirection(String direction) {
        if(direction.equals("asc")) {
            return Sort.Direction.ASC;
        } else if (direction.equals("desc")) {
            return Sort.Direction.DESC;
        }
        return Sort.Direction.ASC;
    }

    @SuppressWarnings("null")
    @GetMapping("paginado")
    public ResponseEntity<Map<String, Object>> getAllUsuariosPage(
        @RequestParam(required = false) String title,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "60") int size,
        @RequestParam(defaultValue = "nombre_usuario, asc") String[] sort) {
        try {
            List<Order> orders = new ArrayList<Order>();

            if(sort[0].contains(",")) {
                for(String sortOrder : sort) {
                    String[] _sort = sortOrder.split(",");
                    orders.add(new Order(getSortDirection(_sort[1]), _sort[0]));
                }
            } else {
                orders.add(new Order(getSortDirection(sort[1]), sort[0]));
            }

            List<VistaUsuarios> usuarios = new ArrayList<VistaUsuarios>();
            Pageable pagingSort = PageRequest.of(page, size, Sort.by(orders));

            Page<VistaUsuarios> pageUsuarios;
            if(title == null) {
                pageUsuarios = repositoryVista.vistaUsuarioPage(pagingSort);
            } else {
                pageUsuarios = repositoryVista.findByNombreUsuario(title, pagingSort);
            }

            usuarios = pageUsuarios.getContent();

            Map<String, Object> response = new HashMap<>();
            response.put("PaginasTotales", pageUsuarios.getTotalPages());
            response.put("Usuarios", usuarios);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SuppressWarnings("null")
    @PostMapping("filtro")
    public ResponseEntity<Object> filtroManual(@RequestBody(required = false) String filtro , @RequestParam(defaultValue = "0") int page) {
        try {
            List<VistaUsuarios> usuarios = new ArrayList<VistaUsuarios>();
            Pageable pagingSort = PageRequest.of(page, 30, Sort.by("nombre_usuario"));

            Page<VistaUsuarios> pageUsuarios;
            if(filtro == null) {
                pageUsuarios = repositoryVista.vistaUsuarioPage(pagingSort);
            } else {
                pageUsuarios = repositoryVista.findByNombreUsuario(filtro, pagingSort);
            }

            usuarios = pageUsuarios.getContent();

            Map<String, Object> response = new HashMap<>();
            response.put("PaginasTotales", pageUsuarios.getTotalPages());
            response.put("Usuarios", usuarios);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("{id}")
    public ResponseEntity<Object> show(@PathVariable("id") Long id) { // Buscar usuario ingresado por id
        Optional<VistaUsuarios> usuario = repositoryVista.findByIdUsuario(id);

        if (usuario.isPresent()) {
            return ResponseEntity.ok(usuario.orElseThrow());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("getByCorreo/{correo}")
    public ResponseEntity<Object> getByCorreo(@PathVariable String correo) {
        try {
            Optional<VistaUsuarios> usuario = repositoryVista.findByCorreo(correo);
            return ResponseEntity.ok(usuario);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping
    public ResponseEntity<Object> create(@Valid @RequestBody Usuario user, BindingResult result) { // Crea un usuario nuevo
        Usuario status = service.save(user);

        if(status == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("{id}")
    public ResponseEntity<Object> remove(@PathVariable("id") Long id) { // Elimina un usuario ingresado
        Optional<Usuario> o = service.findById(id);

        if (o.isPresent()) {
            service.remove(id);
            return ResponseEntity.noContent().build(); // 204
        }
        return ResponseEntity.notFound().build();
    }
}
