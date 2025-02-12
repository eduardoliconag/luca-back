package mx.com.ficachi.fch_luca_back.configuration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class RedisConnectionChecker implements CommandLineRunner {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public void run(String... args) {
        try {
            redisTemplate.opsForValue().set("test", "Redis Connected!");
            String value = (String) redisTemplate.opsForValue().get("test");
            System.out.println("✅ Redis Connection Successful! Value: " + value);
        } catch (Exception e) {
            System.err.println("❌ Redis Connection Failed: " + e.getMessage());
        }
    }
}
