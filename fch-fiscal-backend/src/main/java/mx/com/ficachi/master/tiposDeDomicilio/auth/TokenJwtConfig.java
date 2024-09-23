package mx.com.ficachi.master.tiposDeDomicilio.auth;

public class TokenJwtConfig {
    
    private TokenJwtConfig() {
        throw new IllegalStateException("Utility class");
    }
    
	// Tokens para simplificar código
	
    public static final String SECRET_KEY = "algun_token_con_alguna_frase_secreta";
    public static final String PREFIX_TOKEN = "Bearer ";
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String PREFIX_ROUND = "$2a$14$";
}
