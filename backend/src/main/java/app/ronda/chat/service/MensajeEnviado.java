package app.ronda.chat.service;

import app.ronda.chat.dto.MensajeResponse;

import java.util.List;
import java.util.UUID;

/** Se publica al guardar un mensaje, con los destinatarios ya resueltos. */
public record MensajeEnviado(MensajeResponse mensaje, List<UUID> destinatarios) {
}
