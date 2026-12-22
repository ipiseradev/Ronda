package app.ronda.chat.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/** Tiempo real del chat: solo entrega. Para enviar se usa el endpoint REST. */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final SeguridadStomp seguridad;
    private final String[] origenes;

    public WebSocketConfig(SeguridadStomp seguridad, @Value("${ronda.ws.origenes:}") String[] origenes) {
        this.seguridad = seguridad;
        this.origenes = origenes;
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOrigins(origenes);
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        var latidos = new ThreadPoolTaskScheduler();
        latidos.setPoolSize(1);
        latidos.setThreadNamePrefix("ws-latidos-");
        latidos.setDaemon(true);
        latidos.initialize();
        registry.enableSimpleBroker("/queue")
                .setHeartbeatValue(new long[] {10_000, 10_000})
                .setTaskScheduler(latidos);
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(seguridad);
    }
}
