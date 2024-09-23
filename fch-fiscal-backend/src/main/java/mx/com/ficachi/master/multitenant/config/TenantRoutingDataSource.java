package mx.com.ficachi.master.multitenant.config;

import mx.com.ficachi.master.multitenant.models.entities.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Component
public class TenantRoutingDataSource extends AbstractRoutingDataSource {

	private final Map<Object, Object> targetDataSources = new HashMap<>();

	@Override
	public void afterPropertiesSet(){
		super.setTargetDataSources(this.targetDataSources);
		super.afterPropertiesSet();
	}

	public void addDataSource(String tenantId, DataSource dataSource){
		this.targetDataSources.put(tenantId, dataSource);
		super.setTargetDataSources(this.targetDataSources);
		super.initialize();
	}

    /**
     * Determina la clave de la DataSource actual, basada en el contexto del tenant
     * @return la clave del tenant acutal con la que se buscarán los datos.
     */
	@Override
	protected Object determineCurrentLookupKey() {
	    return TenantContext.getTenantActual();
	}

}
