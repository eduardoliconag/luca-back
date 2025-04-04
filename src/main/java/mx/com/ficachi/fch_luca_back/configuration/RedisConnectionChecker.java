package mx.com.ficachi.fch_luca_back.configuration;

import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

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
        try {
            redisTemplate.opsForValue().set("test", "Redis Connected!");
            String value = (String) redisTemplate.opsForValue().get("test");
            logger.log(Level.INFO, String.format("✅ Redis Connection Successful! Value: %s", value), message);
        } catch (Exception e) {
            logger.log(Level.SEVERE, String.format("❌ Redis Connection Failed:  %s", e.getMessage()), e);
        }
    }
}
