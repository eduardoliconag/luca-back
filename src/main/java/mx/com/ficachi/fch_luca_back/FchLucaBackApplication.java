package mx.com.ficachi.fch_luca_back;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan
public class  FchLucaBackApplication {

	public static void main(String[] args) {
		SpringApplication.run(FchLucaBackApplication.class, args);
	}
} 