package mx.com.ficachi.master.multitenant.config;

import mx.com.ficachi.master.multitenant.services.TenantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.util.Map;

@Configuration
public class DataSourceConfig {

    private TenantRoutingDataSource routingDataSource;

    @Bean
    public DataSource dataSource(){
        routingDataSource = new TenantRoutingDataSource();
        routingDataSource.setDefaultTargetDataSource(generalDataSource());
        return routingDataSource;
    }
    /**
     * Configura la DataSource por defecto para la aplicación
     * @return un DriverManagerDataSource configurada como la DataSource default
     */
    @Bean
    @Qualifier
    public DataSource generalDataSource() {
        return DataSourceBuilder.create()
                .url("jdbc:mysql://localhost:3306/fch_fiscal_general?useSSL=false&useUnicode=true&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=UTC")
                .username("fch_fiscal")
                .password("fchsolu")
                .driverClassName("com.mysql.cj.jdbc.Driver")
                .build();
    }



    public DataSource createAndAddDataSource(String url){
        DataSource dataSource = DataSourceBuilder.create()
                .url("jdbc:mysql://localhost:3306/" + url + "?useSSL=false&useUnicode=true&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=UTC")
                .username("fch_fiscal")
                .password("fchsolu")
                .driverClassName("com.mysql.cj.jdbc.Driver")
                .build();
        return dataSource;
    }

    public TenantRoutingDataSource getRoutingDataSource() {
        return routingDataSource;
    }
}
