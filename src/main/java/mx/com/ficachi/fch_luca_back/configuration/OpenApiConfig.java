package mx.com.ficachi.fch_luca_back.configuration;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.core.converter.ResolvedSchema;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Abonos;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.AnexosGenerales;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.CatalogoCFDI;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.ClavesProductosServicios;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DatosCFDIXML;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DatosPago;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DetallesCheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DetallesXML;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.ExportacionDetallesXML;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.JerarquiaCFDI;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Personas;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.RegistroPago;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.TiposRelacionCFDI;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.Archivo;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.Banco;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.BancoEmpresa;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CatalogoFormaPago;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CatalogoUsoCFDI;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CentroDeCosto;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CuentaBancaria;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.ParteRelacionada;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.Sucursal;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Acentamiento;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Ciudad;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Cliente;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.CodigoPostal;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Domicilio;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Estado;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Fisica;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Grupo;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.GrupoEmpresa;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.ModificacionesBD;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Moral;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Municipio;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Pais;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenFiscal;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenSocietario;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.TipoRegimen;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.UsuarioEmpresa;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.ZonaHoraria;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;

@Configuration
@ConditionalOnProperty(name = "app.swagger.enabled", havingValue = "true")
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .servers(List.of(
                        new Server().url("/api").description("Public API context")
                ));
    }

    @Bean
    public OpenApiCustomizer entitySchemasCustomizer() {
        return openApi -> {
            Components components = openApi.getComponents();
            if (components == null) {
                components = new Components();
                openApi.setComponents(components);
            }

            registerSchema(components, Abonos.class);
            registerSchema(components, AnexosGenerales.class);
            registerSchema(components, CatalogoCFDI.class);
            registerSchema(components, Cheques.class);
            registerSchema(components, ClavesProductosServicios.class);
            registerSchema(components, DatosCFDIXML.class);
            registerSchema(components, DatosPago.class);
            registerSchema(components, DetallesCheques.class);
            registerSchema(components, DetallesXML.class);
            registerSchema(components, ExportacionDetallesXML.class);
            registerSchema(components, JerarquiaCFDI.class);
            registerSchema(components, Personas.class);
            registerSchema(components, RegistroPago.class);
            registerSchema(components, TiposRelacionCFDI.class);

            registerSchema(components, Archivo.class);
            registerSchema(components, Banco.class);
            registerSchema(components, BancoEmpresa.class);
            registerSchema(components, CatalogoFormaPago.class);
            registerSchema(components, CatalogoUsoCFDI.class);
            registerSchema(components, CentroDeCosto.class);
            registerSchema(components, CuentaBancaria.class);
            registerSchema(components, ParteRelacionada.class);
            registerSchema(components, Sucursal.class);

            registerSchema(components, Acentamiento.class);
            registerSchema(components, Ciudad.class);
            registerSchema(components, Cliente.class);
            registerSchema(components, CodigoPostal.class);
            registerSchema(components, Domicilio.class);
            registerSchema(components, Estado.class);
            registerSchema(components, Fisica.class);
            registerSchema(components, Grupo.class);
            registerSchema(components, GrupoEmpresa.class);
            registerSchema(components, ModificacionesBD.class);
            registerSchema(components, Moral.class);
            registerSchema(components, Municipio.class);
            registerSchema(components, Pais.class);
            registerSchema(components, Persona.class);
            registerSchema(components, RegimenFiscal.class);
            registerSchema(components, RegimenSocietario.class);
            registerSchema(components, TipoRegimen.class);
            registerSchema(components, UsuarioEmpresa.class);
            registerSchema(components, ZonaHoraria.class);

            registerSchema(components, Usuario.class);
            registerSchema(components, Empresa.class);

            if (components.getSchemas() != null && !components.getSchemas().isEmpty()) {
                components.setSchemas(new TreeMap<>(components.getSchemas()));
            }
        };
    }

    private void registerSchema(Components components, Class<?> type) {
        ResolvedSchema resolvedSchema = ModelConverters.getInstance()
                .resolveAsResolvedSchema(new io.swagger.v3.core.converter.AnnotatedType(type));

        if (resolvedSchema == null || resolvedSchema.schema == null) {
            return;
        }

        Schema<?> rootSchema = resolvedSchema.schema;
        components.addSchemas(type.getSimpleName(), rootSchema);

        if (resolvedSchema.referencedSchemas != null && !resolvedSchema.referencedSchemas.isEmpty()) {
            resolvedSchema.referencedSchemas.forEach(components::addSchemas);
        }
    }
}
