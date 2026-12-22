package app.ronda.rondas.service;

import app.ronda.common.error.ApiException;
import app.ronda.perfil.service.UsuarioService;
import app.ronda.rondas.domain.EstadoLugar;
import app.ronda.rondas.domain.Lugar;
import app.ronda.rondas.dto.LugarResponse;
import app.ronda.rondas.dto.ProponerLugarRequest;
import app.ronda.rondas.repository.LugarRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class LugarService {

    private final LugarRepository lugarRepository;
    private final UsuarioService usuarioService;
    private final Clock clock;

    public LugarService(LugarRepository lugarRepository, UsuarioService usuarioService, Clock clock) {
        this.lugarRepository = lugarRepository;
        this.usuarioService = usuarioService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<LugarResponse> aprobados(String ciudad) {
        List<Lugar> lugares = ciudad == null || ciudad.isBlank()
                ? lugarRepository.findByEstadoOrderByNombre(EstadoLugar.APROBADO)
                : lugarRepository.findByEstadoAndCiudadIgnoreCaseOrderByNombre(EstadoLugar.APROBADO, ciudad.trim());
        return lugares.stream().map(LugarResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<LugarResponse> porEstado(EstadoLugar estado) {
        return lugarRepository.findByEstadoOrderByNombre(estado).stream().map(LugarResponse::de).toList();
    }

    public LugarResponse proponer(UUID usuarioId, ProponerLugarRequest pedido) {
        String barrio = pedido.barrio() == null || pedido.barrio().isBlank() ? null : pedido.barrio().trim();
        return LugarResponse.de(lugarRepository.save(new Lugar(
                pedido.nombre().trim(), pedido.direccion().trim(), barrio, pedido.ciudad().trim(),
                pedido.lat().setScale(6, RoundingMode.HALF_UP), pedido.lng().setScale(6, RoundingMode.HALF_UP),
                pedido.tipo(), usuarioService.obtener(usuarioId), OffsetDateTime.now(clock))));
    }

    public LugarResponse revisar(UUID moderadorId, UUID lugarId, EstadoLugar resultado) {
        if (resultado == EstadoLugar.PENDIENTE) {
            throw ApiException.validacion("El lugar se aprueba o se rechaza.");
        }
        Lugar lugar = lugarRepository.findById(lugarId)
                .orElseThrow(() -> ApiException.noEncontrado("No existe ese lugar."));
        lugar.revisar(resultado, usuarioService.obtener(moderadorId));
        return LugarResponse.de(lugar);
    }

    /** El único camino para usar un lugar en una ronda. No distingue inexistente de no aprobado. */
    @Transactional(readOnly = true)
    public Lugar obtenerAprobado(UUID lugarId) {
        return lugarRepository.findById(lugarId)
                .filter(l -> l.getEstado() == EstadoLugar.APROBADO)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "LUGAR_NO_APROBADO",
                        "Las rondas se hacen solo en lugares públicos aprobados."));
    }
}
