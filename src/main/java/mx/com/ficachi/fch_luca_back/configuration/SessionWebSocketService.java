package mx.com.ficachi.fch_luca_back.configuration;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

@Service
public class SessionWebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public SessionWebSocketService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }
    /**
     * Envía una alerta de inactividad a un usuario específico a través de WebSocket.
     * @param userEmail Correo electrónico del usuario destinatario de la alerta
     * @param message Mensaje de alerta a enviar
     * @return String que confirma el envío del mensaje indicando "10 minutos de sesión restantes"
     * Detalles de implementación:
     * 1. Codifica el correo electrónico para usarlo de forma segura en la URL
     * 2. Construye el destino del mensaje en el formato "/topic/inactivity/{email}"
     * 3. Envía el mensaje al topic correspondiente usando la plantilla de mensajería
     * 4. Retorna un mensaje indicando que quedan 10 minutos de sesión
     * Notas:
     * - Utiliza UTF-8 para la codificación de caracteres
     * - El mensaje se envía a un topic específico para el usuario
     * - El mensaje se convierte a text/plain automáticamente por StringMessageConverter
     */
    public String sendInactivityAlert(String userEmail, String message) {
        String safe = UriUtils.encodePathSegment(userEmail, StandardCharsets.UTF_8);
        String destination = "/topic/inactivity/" + safe;
        messagingTemplate.convertAndSend(destination, message); // text/plain por StringMessageConverter
        return "10 minutos de sesion restantes";
    }

}
