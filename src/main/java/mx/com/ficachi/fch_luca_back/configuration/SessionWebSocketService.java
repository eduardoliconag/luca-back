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

    public String sendInactivityAlert(String userEmail, String message) {
        String safe = UriUtils.encodePathSegment(userEmail, StandardCharsets.UTF_8);
        String destination = "/topic/inactivity/" + safe;
        messagingTemplate.convertAndSend(destination, message); // text/plain por StringMessageConverter
        return "10 minutos de sesion restantes";
    }
    // en tu Service
    public void sendPing() {
        messagingTemplate.convertAndSend("/topic/ping", "pong");
    }

}
