package app.ronda.chat.config;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Exige un access token en el CONNECT y permite suscribirse solo a la cola propia. Es una lista
 * cerrada a propósito: el broker acepta comodines, y "/queue/**" recibiría los mensajes de todos.
 */
@Component
public class SeguridadStomp implements ChannelInterceptor {

    static final String COLA_PROPIA = "/user/queue/mensajes";
    private static final String PREFIJO = "Bearer ";

    private final JwtDecoder jwtDecoder;

    public SeguridadStomp(JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        var accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        StompCommand comando = accessor == null ? null : accessor.getCommand();
        if (comando == null) {
            return message; // latido
        }
        switch (comando) {
            case CONNECT, STOMP -> autenticar(accessor);
            case SUBSCRIBE -> {
                if (accessor.getUser() == null || !COLA_PROPIA.equals(accessor.getDestination())) {
                    throw new MessagingException("Suscripción no permitida");
                }
            }
            case UNSUBSCRIBE, DISCONNECT -> {
            }
            default -> throw new MessagingException("Operación no permitida");
        }
        return message;
    }

    private void autenticar(StompHeaderAccessor accessor) {
        String header = accessor.getFirstNativeHeader("Authorization");
        if (header == null || !header.startsWith(PREFIJO)) {
            throw new MessagingException("Falta un token válido");
        }
        try {
            accessor.setUser(new JwtAuthenticationToken(jwtDecoder.decode(header.substring(PREFIJO.length()))));
        } catch (JwtException ex) {
            throw new MessagingException("Falta un token válido");
        }
    }
}
