package mx.com.ficachi.master.tiposDeCorreo.controllers;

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
import mx.com.ficachi.master.tiposDeCorreo.models.entities.Correos;
import mx.com.ficachi.master.tiposDeCorreo.models.entities.TiposCorreos;
import mx.com.ficachi.master.tiposDeCorreo.models.entities.conteoCorreo;
import mx.com.ficachi.master.tiposDeCorreo.repositories.CorreosRepository;
import mx.com.ficachi.master.tiposDeCorreo.repositories.TipoCorreoRepository;
import mx.com.ficachi.master.tiposDeCorreo.repositories.vistaCorreoRepository;
import mx.com.ficachi.master.tiposDeCorreo.services.TipoCorreoService;

@RestController
@RequestMapping("/fch-fiscal/tipos-correos")
@CrossOrigin(origins = "http://localhost:4200")
public class TipoCorreoController {
    
    @Autowired
    private TipoCorreoService service;

    @Autowired
    private TipoCorreoRepository repository;

    @Autowired
    private CorreosRepository repositoryCorreo;

    @Autowired
    private vistaCorreoRepository repositoryVista;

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
    public ResponseEntity<Map<String, Object>> getAllTiposCorreosPage(
        @RequestParam(required = false) String title,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "60") int size,
        @RequestParam(defaultValue = "nombre_tipo, asc") String[] sort) {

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

            List<conteoCorreo> tiposCorreos = new ArrayList<conteoCorreo>();
            Pageable pagingSort = PageRequest.of(page, size, Sort.by(orders));

            Page<conteoCorreo> pageTiposCorreos;
            if(title == null) {
                pageTiposCorreos = repositoryVista.vistaConteoPage(pagingSort);
            } else {
                pageTiposCorreos = repositoryVista.findByNombre(title, pagingSort);
            }

            tiposCorreos = pageTiposCorreos.getContent();

            Map<String, Object> response = new HashMap<>();
            response.put("PaginasTotales", pageTiposCorreos.getTotalPages());
            response.put("TiposCorreos", tiposCorreos);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SuppressWarnings("null")
    @PostMapping("filtro")
    public ResponseEntity<Object> filtroManual(@RequestBody(required = false) String filtro , @RequestParam(defaultValue = "0") int page) {
        try {
            List<conteoCorreo> tiposCorreos = new ArrayList<conteoCorreo>();
            Pageable pagingSort = PageRequest.of(page, 30, Sort.by("nombre_tipo"));

            Page<conteoCorreo> pageTiposCorreos;
            if(filtro == null) {
                pageTiposCorreos = repositoryVista.vistaConteoPage(pagingSort);
            } else {
                pageTiposCorreos = repositoryVista.findByNombre(filtro, pagingSort);
            }

            tiposCorreos = pageTiposCorreos.getContent();

            Map<String, Object> response = new HashMap<>();
            response.put("PaginasTotales", pageTiposCorreos.getTotalPages());
            response.put("TiposCorreos", tiposCorreos);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping()
    public ResponseEntity<Object> list(@RequestParam(required = false) String name) {
        List<conteoCorreo> tiposTelefonos = repositoryVista.vistaConteo();
        List<conteoCorreo> encontrados;
        
        if(tiposTelefonos.isEmpty()) {
            return ResponseEntity.notFound().build();
        } else {
            if (name == null) {
                return ResponseEntity.ok(tiposTelefonos);  // Si no se ingresó un nombre, se solicitan todos los datos de la tabla
            } else {
                encontrados = repositoryVista.findByNombreTipoContaining(name); // Si se ingresó un nombre, se solicitan todos los datos de la tabla que contengan el nombre ingresado
                return ResponseEntity.ok(encontrados);
            }
        }
    }
    
    @GetMapping("{id}")
    public ResponseEntity<Object> show(@PathVariable Long id) {
        Optional<TiposCorreos> buscado = repository.findById(id);

        if(buscado.isPresent()) {
            return ResponseEntity.ok(buscado.orElseThrow());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public int create(@Valid @RequestBody TiposCorreos tipoCorreo, BindingResult result) {
        Boolean isDuplicate = service.isDuplicate(tipoCorreo.getNombreTipo());

        if(isDuplicate) { // Si es duplicado
            tipoCorreo.setTipoFabrica(2);
        } 
        else if(1 == tipoCorreo.getTipoFabrica()) { // Si es de tipo fábrica
            tipoCorreo.setTipoFabrica(1);
        }
        else if(0 == tipoCorreo.getTipoFabrica()) { // Si es un dato normal
            service.save(tipoCorreo);
        }
        return tipoCorreo.getTipoFabrica();
    }

    @DeleteMapping("{id}")
    public int remove(@PathVariable Long id) {      
        Optional<TiposCorreos> o = null;
        try {
            o = service.findById(id);
            
            if(o.get().getTipoFabrica() == 1) {
                return 1;
            }
            if(o.get().getTipoFabrica() == 0) {
                List<Correos> correos = repositoryCorreo.findByIdTipoCorreo(id);
                for (Correos correo : correos) { // Se buscan los correos con el mismo tipo
                    correo.setIdTipoCorreo(64); // Se asigna el tipo Trabajo
                }
                service.remove(id);
                return 0;
            }
        } catch(Exception e) {
            return 3;
        }
        return 2;
    } 
}

