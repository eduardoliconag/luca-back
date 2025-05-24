package mx.com.ficachi.fch_luca_back.configuration;

import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import static io.lettuce.core.pubsub.PubSubOutput.Type.message;

@Component
public class RedisConnectionChecker implements CommandLineRunner {

    private final RedisTemplate<String, Object> redisTemplate;

    Logger logger = Logger.getLogger(RedisConnectionChecker.class.getName());

    public RedisConnectionChecker(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void run(String... args) {
//        try {
//            redisTemplate.opsForValue().set("test", "Conexión establecida!");
//            String value = (String) redisTemplate.opsForValue().get("test");
//            logger.log(Level.INFO, String.format("✅ Conexión con redis Exitosa! Mensaje de Redis: %s", value), message);
//
//            Set<String> sessionKeys = redisTemplate.keys("user_session:*");
//            if (sessionKeys != null && !sessionKeys.isEmpty()) {
//                redisTemplate.delete(sessionKeys);
//                logger.log(Level.INFO, "🧹 Se limpiaron los registros de redis correctamente.");
//            }
//        } catch (Exception e) {
//            logger.log(Level.SEVERE, String.format("❌ Falló la conexión con Redis:  %s", e.getMessage()), e);
//        }
    }
}
