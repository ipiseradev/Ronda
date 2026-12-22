package app.ronda.chat.controller;

import app.ronda.chat.dto.ChatResumenResponse;
import app.ronda.chat.dto.EnviarMensajeRequest;
import app.ronda.chat.dto.MensajeResponse;
import app.ronda.chat.service.ChatService;
import app.ronda.common.security.Sesion;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/me/chats")
    public List<ChatResumenResponse> misChats(@AuthenticationPrincipal Jwt jwt) {
        return chatService.misChats(Sesion.usuarioId(jwt));
    }

    @GetMapping("/rondas/{rondaId}/mensajes")
    public List<MensajeResponse> historial(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID rondaId,
                                           @RequestParam(required = false) UUID antesDe,
                                           @RequestParam(defaultValue = "50") int limite) {
        return chatService.historial(rondaId, Sesion.usuarioId(jwt), antesDe, limite);
    }

    @PostMapping("/rondas/{rondaId}/mensajes")
    @ResponseStatus(HttpStatus.CREATED)
    public MensajeResponse enviar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID rondaId,
                                  @Valid @RequestBody EnviarMensajeRequest pedido) {
        return chatService.enviar(rondaId, Sesion.usuarioId(jwt), pedido.contenido());
    }
}
