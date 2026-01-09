package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.registrodepago;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.registrodepago.RegistroPagoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.CacheTemporalRedis;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class RegistroPagoServiceImpl implements RegistroPagoService {

    private final RegistroPagoRepository registroPagoRepository;
    private final CacheTemporalRedis cacheTemporalRedis;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final UsuarioRepository usuarioRepository;

    Logger logger = Logger.getLogger(RegistroPagoServiceImpl.class.getName());

    @Autowired
    public RegistroPagoServiceImpl(RegistroPagoRepository registroPagoRepository,
                                   CacheTemporalRedis cacheTemporalRedis,
                                   RedisTemplate redisTemplate,
                                   ObjectMapper objectMapper,
                                   UsuarioRepository usuarioRepository) {
        this.registroPagoRepository = registroPagoRepository;
        this.cacheTemporalRedis = cacheTemporalRedis;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Metodo que se encarga de devolver la lista de facturas
     * @param filtros que se aplicaran a la consulta SQL
     * @param request para cuestion de servicio
     * @return Lista de facturas y sus hijos
     * @throws JsonProcessingException s
     */
    @Override
    public List<Map<String, Object>> obtenerListaXML(String filtros, HttpServletRequest request) throws JsonProcessingException {
// TODO hacer pageable
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> filtrosMap = mapper.readValue(filtros, new TypeReference<>() {});
        int page = filtrosMap.get("page") != null ? (Integer) filtrosMap.get("page") : 0;
        String ejercicio = (String) filtrosMap.get("ejercicio");
        String periodo = (String) filtrosMap.get("periodo");
        String emisor = (String) filtrosMap.get("emisor");
        String uso = (String) filtrosMap.get("uso");
        String tipo = (String) filtrosMap.get("tipo");
        String metodo =  (String) filtrosMap.get("metodo");
        String forma =  (String) filtrosMap.get("forma");
        Pageable pageable = PageRequest.of(page, 50);

        String fechaEmision = periodo + "-" + ejercicio;


        List<Map<String, Object>> listaOriginal = registroPagoRepository.obtenerListaXML(emisor, uso, "I", metodo, forma, fechaEmision);
        List<Map<String, Object>> listaXml = hacerModificable(listaOriginal);

        List<String> listaUuidsPadres = listaXml.stream()
                .map(p -> (String) p.get("UUID"))
                .toList();

        List<Map<String, Object>> listaHijos = registroPagoRepository.obtenerHijosXML(listaUuidsPadres);


        List<Map<String, Object>> listaFinal = unirPadresEHijos(listaXml, listaHijos);
        //guardarAbonos(listaHijos);

        return listaFinal;
    }


    /**
     * Metodo helper que relaciona los cfids de tipo ingreso que se encuentran en la jerarquia
     * @param padres lista de los padres
     * @param hijos lista de los hijos
     * @return lista anidada
     */
    private List<Map<String, Object>> unirPadresEHijos(List<Map<String, Object>> padres, List<Map<String, Object>> hijos) {
        Map<String, List<Map<String, Object>>> mapaHijosPorPadre = hijos.stream()
                .map(HashMap::new)
                .collect(Collectors.groupingBy(hijo -> (String) hijo.get("uuidPadre")));
        return padres.stream()
                .map(padre -> {
                    String uuidDelPadreActual = (String) padre.get("UUID");
                    List<Map<String, Object>> susHijos = mapaHijosPorPadre.getOrDefault(uuidDelPadreActual, new ArrayList<>());
                    padre.put("cfdis_relacionados", susHijos);
                    padre.put("conteo_relacionados", susHijos.size());
                    calcularSaldoYAbonos(padre, susHijos);
                    return padre;
                })
                .toList();
    }


    /**
     * Metodo helper que hace una lista traida de consulta SQL
     * @param listaOriginal lista padre
     * @return lista modificable
     */
    private List<Map<String, Object>> hacerModificable(List<Map<String, Object>> listaOriginal) {
        return  listaOriginal.stream()
                .map(filaOriginal -> {
                    return (Map<String, Object>) new HashMap<>(filaOriginal);
                })
                .toList();
    }


    /**
     * Metodo helper que se encarga de calcular el saldo y abono que tiene un cfdi respecto a sus hijos
     * @param padre lista de padres
     * @param hijos lista de hijos
     */
    private void calcularSaldoYAbonos(Map<String, Object> padre, List<Map<String, Object>> hijos) {
        BigDecimal sumaAbonoHijos = BigDecimal.ZERO;
        int cantidadAbonos = 0;
        for (Map<String, Object> mapaHijo : hijos) {
            BigDecimal abono = (BigDecimal)  mapaHijo.get("abono");
            Character tipo =  (Character)  mapaHijo.get("tipo_comprobante");
            if (abono != null) {

                if (tipo.equals('I')) {
                    sumaAbonoHijos = sumaAbonoHijos.subtract(abono);
                    mapaHijo.put("importe", abono);
                    mapaHijo.remove("abono");
                }
                if (tipo.equals('P')) {
                    sumaAbonoHijos = sumaAbonoHijos.subtract(abono);
                }
                if (tipo.equals('E')) {
                    sumaAbonoHijos = sumaAbonoHijos.add(abono);
                    if (abono.compareTo(BigDecimal.ZERO) == 1) {
                        abono = abono.multiply(BigDecimal.valueOf(-1));
                    }
                    mapaHijo.put("importe", abono);

                    mapaHijo.remove("abono");
                }
            }
            cantidadAbonos++;
        }
        padre.put("abono", sumaAbonoHijos);
        padre.put("cantidadAbonos", cantidadAbonos);

        BigDecimal importe = (BigDecimal) padre.get("importe");
        if (importe != null) {
            BigDecimal saldo = (BigDecimal) importe.subtract(sumaAbonoHijos);

            padre.put("saldo", padre.get("importe"));
            padre.put("importe", saldo);
        }
    }


    private void guardarAbonos(List<Map<String, Object>> hijos){
        for (Map<String, Object> mapaHijo : hijos) {
            System.out.println("########################################");
            Long idUsuarioActual = usuarioRepository.findIDPorCorreo(TenantContext.getCurrentUser());
            System.out.println(idUsuarioActual);
            System.out.println(mapaHijo.get("idDatoCfdiXml")); // xml inferior
            System.out.println(mapaHijo.get("forma_pago"));

            // cuenta bancaria NO LA TOCAMOS
            System.out.println(mapaHijo.get("tipo_comprobante"));
            if (mapaHijo.get("tipo_comprobante").equals('I')) {
                System.out.println(mapaHijo.get("importe"));
                System.out.println(mapaHijo.get("abono"));

            }
            if (mapaHijo.get("tipo_comprobante") == "P") {
                System.out.println(mapaHijo.get("abono"));
            }
            if (mapaHijo.get("tipo_comprobante").equals('E')) {
                System.out.println(mapaHijo.get("importe"));
                System.out.println(mapaHijo.get("abono"));
            }

            // fecha pago
            System.out.println("XML"); // Tipo
            System.out.println(mapaHijo.get("estatus"));
            System.out.println("1"); // estatus Sat
            System.out.println("0");// advertencia




        }
    }

    /**
     * Metodo que cambia el estatus de una factura y lo guarda en cache
     * @param idXMLCambiarEstatus el xml que se cambio el estatus
     * @param estatusNuevo el estatus que se le pondra
     * @param request auxiliar para identificar sesiones
     * @return mapa de estado
     */
    @Override
    public Map<String, Object> cambiarStatusRedis(Long idXMLCambiarEstatus, Integer estatusNuevo, HttpServletRequest request) {
        try {
            Integer estatusAnterior = obtenerEstatusAnterior(idXMLCambiarEstatus);

            if (estatusAnterior != null) {
                cacheTemporalRedis.moverEstatus(idXMLCambiarEstatus, estatusAnterior, estatusNuevo, request);
            } else {
                cacheTemporalRedis.moverEstatus(idXMLCambiarEstatus, null, estatusNuevo, request);
            }

            logger.log(Level.INFO, "Estados de xml temporales: {0}", cacheTemporalRedis.obtenerTodosLosEstatus());
            return MAP_EXITO;

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error en cambio de estatus masivo.", e);
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,  e.getMessage());
        }
    }

    /**
     * Obtiene el estatus que tenia una factura en Redis
     * @param idFactura
     * @return
     */
    private Integer obtenerEstatusAnterior(Long idFactura) {
        int[] estatusConocidos = {0, 1, 2, 3, 4};
        for (int estatus : estatusConocidos) {
            if (cacheTemporalRedis.contieneIdEnEstatus(idFactura, estatus)) {
                return estatus;
            }
        }
        return null;
    }


    /**
     * Metodo que devuelve la lista de cuentas bancarias que tiene la empresa en un pageable
     * @param page el numero de pagina a consultar
     * @return la pagina consultada
     */
    public Map<String, Object> obtenerCuentasBancarias(int page) {
        Pageable pageable = PageRequest.of(page, 10);
        Page<Map<String, Object>> pageCuentasBancarias = registroPagoRepository.obtenerCuentasBancarias(pageable);
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("contenido", pageCuentasBancarias.getContent());
        respuesta.put("total_paginas", pageCuentasBancarias.getTotalPages());
        respuesta.put("total_elementos", pageCuentasBancarias.getTotalElements());
        respuesta.put("pagina_actual", page);
        return respuesta;
    }
}