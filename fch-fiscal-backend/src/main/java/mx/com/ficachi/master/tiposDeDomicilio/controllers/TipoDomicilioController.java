package mx.com.ficachi.master.tiposDeDomicilio.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import mx.com.ficachi.master.tiposDeDomicilio.models.entities.Domicilios;
import mx.com.ficachi.master.tiposDeDomicilio.models.entities.TiposDomicilios;
import mx.com.ficachi.master.tiposDeDomicilio.models.entities.conteoDomicilio;
import mx.com.ficachi.master.tiposDeDomicilio.repositories.DomiciliosRepository;
import mx.com.ficachi.master.tiposDeDomicilio.repositories.vistaDomicilioRepository;
import mx.com.ficachi.master.tiposDeDomicilio.services.TipoDomicilioService;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/fch-fiscal/tipos-domicilios")
public class TipoDomicilioController {
    
    @Autowired
    private TipoDomicilioService service;

    @Autowired
    private DomiciliosRepository repositoryDomicilio;

    @Autowired
    private vistaDomicilioRepository repositoryVista;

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
    public ResponseEntity<Map<String, Object>> getAllTiposDomiciliosPage(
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

            List<conteoDomicilio> tiposDomicilios = new ArrayList<conteoDomicilio>();
            Pageable pagingSort = PageRequest.of(page, size, Sort.by(orders));

            Page<conteoDomicilio> pageTiposDomicilios;
            if(title == null) {
                pageTiposDomicilios = repositoryVista.vistaConteoPage(pagingSort);
            } else {
                pageTiposDomicilios = repositoryVista.findByNombreTipo(title, pagingSort);
            }

            tiposDomicilios = pageTiposDomicilios.getContent();

            Map<String, Object> response = new HashMap<>();
            response.put("TotalPaginas", pageTiposDomicilios.getTotalPages());
            response.put("TiposDomicilio", tiposDomicilios);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            System.out.println(e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SuppressWarnings("null")
    @PostMapping("filtro")
    public ResponseEntity<Object> filtroManual(@RequestBody(required = false) String filtro , @RequestParam(defaultValue = "0") int page) {
        try {
            List<conteoDomicilio> tiposDomicilios = new ArrayList<conteoDomicilio>();
            Pageable pagingSort = PageRequest.of(page, 30, Sort.by("nombre_tipo"));

            Page<conteoDomicilio> pageTiposDomicilios;
            if(filtro == null) {
                pageTiposDomicilios = repositoryVista.vistaConteoPage(pagingSort);
            } else {
                pageTiposDomicilios = repositoryVista.findByNombreTipo(filtro, pagingSort);
            }

            tiposDomicilios = pageTiposDomicilios.getContent();

            Map<String, Object> response = new HashMap<>();
            response.put("PaginasTotales", pageTiposDomicilios.getTotalPages());
            response.put("TiposDomicilio", tiposDomicilios);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping()
    public ResponseEntity<Object> list(@RequestParam(required = false) String name) {
        List<conteoDomicilio> tiposTelefonos = repositoryVista.vistaConteo();
        List<conteoDomicilio> encontrados;
        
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
        Optional<TiposDomicilios> tipoDomicilioOption = service.findById(id);

        if(tipoDomicilioOption.isPresent()) {
            return ResponseEntity.ok(tipoDomicilioOption.orElseThrow());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public int create(@Valid @RequestBody TiposDomicilios tipoDomicilio) {
        Boolean isDuplicate = service.isDuplicate(tipoDomicilio.getNombreTipo());
        
        if(isDuplicate) {
            tipoDomicilio.setTipoFabrica(2); // Si es duplicado
        } 
        else if(1 == tipoDomicilio.getTipoFabrica()) { // Si es de tipo fábrica
            tipoDomicilio.setTipoFabrica(1); 
        }
        else if(0 == tipoDomicilio.getTipoFabrica()) { // Si es un dato normal
            service.save(tipoDomicilio);
        }
        return tipoDomicilio.getTipoFabrica();
    }

    @DeleteMapping("{id}")
    public int remove(@PathVariable Long id) {
        Optional<TiposDomicilios> o = null;
        try {
            o = service.findById(id);
            List<Object[]> isUsed = service.isUsed(o.get().getIdTipoDomicilio());

            if(o.get().getTipoFabrica() == 1) {
                return 1;
            }
            if(!isUsed.isEmpty()) {
                return 2;
            }
            if(o.get().getTipoFabrica() == 0 && isUsed.isEmpty()) {
                List<Domicilios> domicilios = repositoryDomicilio.findByIdTipoDomicilio(id);
                for (Domicilios domicilio : domicilios) { // Se buscan los domicilios con el mismo tipo
                    domicilio.setIdTipoDomicilio(30); // Se asigna el tipo Trabajo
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
