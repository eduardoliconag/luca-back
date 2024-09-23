package mx.com.ficachi.master.tiposDeTelefono.controllers;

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
import mx.com.ficachi.master.tiposDeTelefono.models.entities.Telefonos;
import mx.com.ficachi.master.tiposDeTelefono.models.entities.TiposTelefonos;
import mx.com.ficachi.master.tiposDeTelefono.models.entities.conteoTelefono;
import mx.com.ficachi.master.tiposDeTelefono.repositories.TelefonoRepository;
import mx.com.ficachi.master.tiposDeTelefono.repositories.vistaTelefonoRepository;
import mx.com.ficachi.master.tiposDeTelefono.services.TipoTelefonoService;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/fch-fiscal/tipos-telefonos")
public class TipoTelefonoController {

    @Autowired
    private TipoTelefonoService service;

    @Autowired
    private TelefonoRepository telefonoRepository;

    @Autowired
    private vistaTelefonoRepository repositoryVista;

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
    public ResponseEntity<Map<String, Object>> getAllTiposTelefonosPage(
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

            List<conteoTelefono> tiposTelefonos = new ArrayList<conteoTelefono>();
            Pageable pagingSort = PageRequest.of(page, size, Sort.by(orders));

            Page<conteoTelefono> pageTiposTelefonos;
            if(title == null) {
                pageTiposTelefonos = repositoryVista.vistaConteoPage(pagingSort);
            } else {
                pageTiposTelefonos = repositoryVista.findByNombreTipo(title, pagingSort);
            }

            tiposTelefonos = pageTiposTelefonos.getContent();

            Map<String, Object> response = new HashMap<>();
            response.put("PaginasTotales", pageTiposTelefonos.getTotalPages());
            response.put("TiposTelefonos", tiposTelefonos);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SuppressWarnings("null")
    @PostMapping("filtro")
    public ResponseEntity<Object> filtroManual(@RequestBody(required = false) String filtro , @RequestParam(defaultValue = "0") int page) {
        try {
            List<conteoTelefono> tiposTelefonos = new ArrayList<conteoTelefono>();
            Pageable pagingSort = PageRequest.of(page, 30, Sort.by("nombre_tipo"));

            Page<conteoTelefono> pageTiposTelefonos;
            if(filtro == null) {
                pageTiposTelefonos = repositoryVista.vistaConteoPage(pagingSort);
            } else {
                pageTiposTelefonos = repositoryVista.findByNombreTipo(filtro, pagingSort);
            }

            tiposTelefonos = pageTiposTelefonos.getContent();

            Map<String, Object> response = new HashMap<>();
            response.put("PaginasTotales", pageTiposTelefonos.getTotalPages());
            response.put("TiposTelefonos", tiposTelefonos);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

	@GetMapping()
    public ResponseEntity<Object> list(@RequestParam(required = false) String name) {
        List<conteoTelefono> tiposTelefonos = repositoryVista.vistaConteo();
        List<conteoTelefono> encontrados;
        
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
        Optional<TiposTelefonos> tipoTelefonoOption = service.findById(id);

        if(tipoTelefonoOption.isPresent()) {
            return ResponseEntity.ok(tipoTelefonoOption.orElseThrow());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public int create(@Valid @RequestBody TiposTelefonos tipoTelefono, BindingResult result) {
        Boolean isDuplicate = service.isDuplicate(tipoTelefono.getNombreTipo());

        if(isDuplicate) { // Si es duplicado
            tipoTelefono.setTipoFabrica(2);
        } 
        else if(1 == tipoTelefono.getTipoFabrica()) { // Si es de tipo fábrica
            tipoTelefono.setTipoFabrica(1);
        }
        else if(0 == tipoTelefono.getTipoFabrica()) { // Si es un dato normal
            service.save(tipoTelefono);
        }
        return tipoTelefono.getTipoFabrica();
    }

    @DeleteMapping("{id}")
    public int remove(@PathVariable Long id) {
        Optional<TiposTelefonos> o = null;
        try {
            o = service.findById(id);

            if(o.get().getTipoFabrica() == 1) {
                return 1;
            }
            if(o.get().getTipoFabrica() == 0) {
                List<Telefonos> telefonos = telefonoRepository.findByIdTipoTelefono(id);
                for (Telefonos telefono : telefonos) { // Se buscan los correos con el mismo tipo
                    telefono.setIdTipoTelefono(21); // Se asigna el tipo Trabajo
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
