package mx.com.ficachi.fch_luca_back.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Esta configuración permite a Spring Boot usar Redis fácilmente y manejar la serialización de objetos de forma
 *  automática.
 */
@Configuration
public class RedisConfig {

    /**
     * Permite usar RedisTemplate en cualquier servicio de Spring para interactuar con Redis.
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();

        template.setConnectionFactory(redisConnectionFactory); // Comando de redis para interactuar con el servidor.
        template.setKeySerializer(new StringRedisSerializer()); // Identificador del valor a consultar.
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer()); // Valor que contiene un identificador.
        return template;
    }
}