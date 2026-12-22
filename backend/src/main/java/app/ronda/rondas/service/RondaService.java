package app.ronda.rondas.service;

import app.ronda.common.error.ApiException;
import app.ronda.moderacion.service.BloqueoConsultas;
import app.ronda.perfil.domain.Usuario;
import app.ronda.perfil.service.UsuarioService;
import app.ronda.rondas.domain.EstadoLugar;
import app.ronda.rondas.domain.EstadoRonda;
import app.ronda.rondas.domain.Lugar;
import app.ronda.rondas.domain.Participacion;
import app.ronda.rondas.domain.RolParticipacion;
import app.ronda.rondas.domain.Ronda;
import app.ronda.rondas.dto.AporteResponse;
import app.ronda.rondas.dto.CrearRondaRequest;
import app.ronda.rondas.dto.EditarRondaRequest;
import app.ronda.rondas.dto.LugarResponse;
import app.ronda.rondas.dto.ParticipanteResponse;
import app.ronda.rondas.dto.RondaDetalleResponse;
import app.ronda.rondas.dto.RondaResumenResponse;
import app.ronda.rondas.dto.TipoMisRondas;
import app.ronda.rondas.repository.AporteRepository;
import app.ronda.rondas.repository.ParticipacionRepository;
import app.ronda.rondas.repository.RondaRepository;
import org.springframework.data.domain.Limit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

@Service
@Transactional
public class RondaService {

    private static final double RADIO_TIERRA_KM = 6371.0;
    private static final double KM_POR_GRADO = 111.0;
    private static final double RADIO_MAXIMO_KM = 500;
    private static final double PASO_DISTANCIA_KM = 0.5;
    private static final int MAX_RESULTADOS = 100;
    private static final int MAX_DIAS_DE_ANTICIPACION = 365;

    private static final OffsetDateTime HASTA_POR_DEFECTO = OffsetDateTime.parse("9999-12-31T23:59:59Z");

    private final RondaRepository rondaRepository;
    private final ParticipacionRepository participacionRepository;
    private final AporteRepository aporteRepository;
    private final LugarService lugarService;
    private final UsuarioService usuarioService;
    private final BloqueoConsultas bloqueos;
    private final Clock clock;

    public RondaService(RondaRepository rondaRepository, ParticipacionRepository participacionRepository,
                        AporteRepository aporteRepository, LugarService lugarService,
                        UsuarioService usuarioService, BloqueoConsultas bloqueos, Clock clock) {
        this.rondaRepository = rondaRepository;
        this.participacionRepository = participacionRepository;
        this.aporteRepository = aporteRepository;
        this.lugarService = lugarService;
        this.usuarioService = usuarioService;
        this.bloqueos = bloqueos;
        this.clock = clock;
    }

    // ---------- Explorar ----------

    private record Cercana(Ronda ronda, double distanciaKm) {
    }

    /** {@code visorId} es null si la consulta es anónima. Sin {@code desde}, arranca ahora. */
    @Transactional(readOnly = true)
    public List<RondaResumenResponse> explorar(UUID visorId, Double lat, Double lng, Double radioKm,
                                               OffsetDateTime desde, OffsetDateTime hasta) {
        validarUbicacion(lat, lng, radioKm);
        OffsetDateTime desdeEfectivo = desde != null ? desde : OffsetDateTime.now(clock);
        OffsetDateTime hastaEfectivo = hasta != null ? hasta : HASTA_POR_DEFECTO;
        validarAnio(desdeEfectivo);
        validarAnio(hastaEfectivo);
        Set<UUID> bloqueados = visorId == null ? Set.of() : bloqueos.idsConBloqueo(visorId);

        // Con radio, la base descarta por un rectángulo y acá se afina con la distancia real.
        double latMin = -90, latMax = 90, lngMin = -180, lngMax = 180;
        if (radioKm != null) {
            double dLat = radioKm / KM_POR_GRADO;
            double dLng = dLat / Math.max(Math.cos(Math.toRadians(lat)), 0.01);
            latMin = Math.max(lat - dLat, -90);
            latMax = Math.min(lat + dLat, 90);
            if (lng - dLng >= -180 && lng + dLng <= 180) {
                lngMin = lng - dLng;
                lngMax = lng + dLng;
            }
        }

        // Con ubicación se ordena por distancia, así que el tope se aplica después de ordenar.
        List<Ronda> rondas = rondaRepository.buscarExplorables(
                EstadoRonda.ABIERTA, EstadoLugar.APROBADO, desdeEfectivo, hastaEfectivo,
                BigDecimal.valueOf(latMin), BigDecimal.valueOf(latMax),
                BigDecimal.valueOf(lngMin), BigDecimal.valueOf(lngMax), bloqueados,
                lat == null ? Limit.of(MAX_RESULTADOS) : Limit.unlimited());

        if (lat == null) {
            return rondas.stream().map(r -> RondaResumenResponse.de(r, null)).toList();
        }
        return rondas.stream()
                .map(r -> new Cercana(r, distanciaKm(lat, lng, r.getLugar())))
                .filter(c -> radioKm == null || c.distanciaKm() <= radioKm)
                .sorted(Comparator.comparingDouble(Cercana::distanciaKm))
                .limit(MAX_RESULTADOS)
                .map(c -> RondaResumenResponse.de(c.ronda(), redondear(c.distanciaKm())))
                .toList();
    }

    private static void validarUbicacion(Double lat, Double lng, Double radioKm) {
        if ((lat == null) != (lng == null)) {
            throw ApiException.validacion("lat y lng deben enviarse juntos");
        }
        if (radioKm != null && lat == null) {
            throw ApiException.validacion("radioKm requiere lat y lng");
        }
        // Escrito en positivo para que NaN también se rechace.
        if (lat != null && !(Math.abs(lat) <= 90 && Math.abs(lng) <= 180)) {
            throw ApiException.validacion("lat o lng fuera de rango");
        }
        if (radioKm != null && !(radioKm > 0 && radioKm <= RADIO_MAXIMO_KM)) {
            throw ApiException.validacion("radioKm debe ser mayor que 0 y hasta 500");
        }
    }

    private static void validarAnio(OffsetDateTime fecha) {
        if (fecha.getYear() < 1 || fecha.getYear() > 9999) {
            throw ApiException.validacion("Fecha fuera de rango");
        }
    }

    private static double distanciaKm(double lat, double lng, Lugar lugar) {
        double lat2 = lugar.getLat().doubleValue();
        double dLat = Math.toRadians(lat2 - lat);
        double dLng = Math.toRadians(lugar.getLng().doubleValue() - lng);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return RADIO_TIERRA_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    /** En pasos de 500 m (ADR 0004). */
    private static double redondear(double km) {
        return Math.round(km / PASO_DISTANCIA_KM) * PASO_DISTANCIA_KM;
    }

    // ---------- Detalle y mis rondas ----------

    @Transactional(readOnly = true)
    public RondaDetalleResponse detalle(UUID rondaId, UUID visorId) {
        Ronda ronda = rondaRepository.findById(rondaId).orElseThrow(ParticipacionService::rondaInexistente);
        List<Participacion> activas = participacionRepository.activasDeRonda(rondaId);
        Set<UUID> bloqueados = bloqueos.idsConBloqueo(visorId);
        boolean participa = exigirVisible(ronda, activas, bloqueados, visorId);

        return new RondaDetalleResponse(
                ronda.getId(), ronda.getTitulo(), ronda.getDescripcion(), ronda.getInicio(), ronda.getDuracionMin(),
                ronda.getCupoMaximo(), ronda.getCupoOcupado(), ronda.getEstado().name(),
                ronda.getCupoOcupado() >= Ronda.MINIMO_CONFIRMADA, ronda.getChatCierraEn(),
                LugarResponse.de(ronda.getLugar()),
                activas.stream()
                        .filter(p -> !bloqueados.contains(p.getUsuario().getId()))
                        .map(ParticipanteResponse::de).toList(),
                aportesVisibles(rondaId, bloqueados),
                participa, ronda.esOrganizador(visorId));
    }

    @Transactional(readOnly = true)
    public List<AporteResponse> aportes(UUID rondaId, UUID visorId) {
        Ronda ronda = rondaRepository.findById(rondaId).orElseThrow(ParticipacionService::rondaInexistente);
        Set<UUID> bloqueados = bloqueos.idsConBloqueo(visorId);
        exigirVisible(ronda, participacionRepository.activasDeRonda(rondaId), bloqueados, visorId);
        return aportesVisibles(rondaId, bloqueados);
    }

    /**
     * Quien participa la ve siempre. El resto, solo mientras esté abierta y sin bloqueos de por
     * medio; si no, 404 para no revelar el motivo. Devuelve si el visor participa.
     */
    private static boolean exigirVisible(Ronda ronda, List<Participacion> activas, Set<UUID> bloqueados,
                                         UUID visorId) {
        if (activas.stream().anyMatch(p -> p.getUsuario().getId().equals(visorId))) {
            return true;
        }
        boolean hayBloqueo = bloqueados.contains(ronda.getOrganizador().getId())
                || activas.stream().anyMatch(p -> bloqueados.contains(p.getUsuario().getId()));
        if (ronda.getEstado() != EstadoRonda.ABIERTA || hayBloqueo) {
            throw ParticipacionService.rondaInexistente();
        }
        return false;
    }

    private List<AporteResponse> aportesVisibles(UUID rondaId, Set<UUID> bloqueados) {
        return aporteRepository.deRonda(rondaId).stream()
                .filter(a -> !bloqueados.contains(a.getParticipacion().getUsuario().getId()))
                .map(AporteResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public void exigirExistente(UUID rondaId) {
        if (!rondaRepository.existsById(rondaId)) {
            throw ParticipacionService.rondaInexistente();
        }
    }

    /** Próximas incluye las canceladas que todavía no pasaron, para que se enteren. */
    @Transactional(readOnly = true)
    public List<RondaResumenResponse> misRondas(UUID usuarioId, TipoMisRondas tipo) {
        OffsetDateTime ahora = OffsetDateTime.now(clock);
        Stream<Ronda> rondas = participacionRepository.activasDeUsuario(usuarioId).stream()
                .map(Participacion::getRonda)
                .filter(r -> switch (tipo) {
                    case PROXIMAS -> r.getFin().isAfter(ahora);
                    case PASADAS -> !r.getFin().isAfter(ahora);
                    case ORGANIZADAS -> r.esOrganizador(usuarioId);
                });
        if (tipo != TipoMisRondas.PROXIMAS) {
            rondas = rondas.sorted(Comparator.comparing(Ronda::getInicio).reversed());
        }
        return rondas.map(r -> RondaResumenResponse.de(r, null)).toList();
    }

    // ---------- Armar, editar, cancelar ----------

    public RondaDetalleResponse crear(UUID usuarioId, CrearRondaRequest pedido) {
        validarInicio(pedido.inicio());
        Usuario organizador = usuarioService.obtener(usuarioId);
        OffsetDateTime ahora = OffsetDateTime.now(clock);
        Ronda ronda = rondaRepository.save(new Ronda(
                organizador, lugarService.obtenerAprobado(pedido.lugarId()), pedido.titulo().trim(),
                vacioANulo(pedido.descripcion()), pedido.inicio(), pedido.duracionMin(), pedido.cupoMaximo(), ahora));
        participacionRepository.save(new Participacion(ronda, organizador, RolParticipacion.ORGANIZADOR, ahora));
        return detalle(ronda.getId(), usuarioId);
    }

    public RondaDetalleResponse editar(UUID rondaId, UUID usuarioId, EditarRondaRequest pedido) {
        Ronda ronda = tomarParaOrganizar(rondaId, usuarioId);
        if (pedido.lugarId() != null && !pedido.lugarId().equals(ronda.getLugar().getId())) {
            ronda.setLugar(lugarService.obtenerAprobado(pedido.lugarId()));
        }
        if (pedido.titulo() != null) {
            ronda.setTitulo(pedido.titulo().trim());
        }
        if (pedido.descripcion() != null) {
            ronda.setDescripcion(vacioANulo(pedido.descripcion()));
        }
        if (pedido.inicio() != null) {
            validarInicio(pedido.inicio());
        }
        if (pedido.inicio() != null || pedido.duracionMin() != null) {
            ronda.reprogramar(
                    pedido.inicio() != null ? pedido.inicio() : ronda.getInicio(),
                    pedido.duracionMin() != null ? pedido.duracionMin() : ronda.getDuracionMin());
        }
        if (pedido.cupoMaximo() != null) {
            if (pedido.cupoMaximo() < ronda.getCupoOcupado()) {
                throw ApiException.conflicto("CUPO_MENOR_A_ANOTADOS",
                        "Ya hay " + ronda.getCupoOcupado() + " personas anotadas.");
            }
            ronda.setCupoMaximo(pedido.cupoMaximo());
        }
        return detalle(rondaId, usuarioId);
    }

    public RondaDetalleResponse cancelar(UUID rondaId, UUID usuarioId) {
        tomarParaOrganizar(rondaId, usuarioId).cancelar();
        return detalle(rondaId, usuarioId);
    }

    @Scheduled(fixedDelayString = "PT5M", initialDelayString = "PT10S")
    public void finalizarTerminadas() {
        rondaRepository.finalizarTerminadas(OffsetDateTime.now(clock));
    }

    /** Con lock: nadie se anota mientras se edita. */
    private Ronda tomarParaOrganizar(UUID rondaId, UUID usuarioId) {
        Ronda ronda = rondaRepository.buscarParaModificar(rondaId)
                .orElseThrow(ParticipacionService::rondaInexistente);
        if (!ronda.esOrganizador(usuarioId)) {
            throw ApiException.prohibido("SOLO_ORGANIZADOR", "Solo quien organiza puede hacer esto.");
        }
        if (!ronda.estaVigente(OffsetDateTime.now(clock))) {
            throw ParticipacionService.noDisponible();
        }
        return ronda;
    }

    private void validarInicio(OffsetDateTime inicio) {
        OffsetDateTime ahora = OffsetDateTime.now(clock);
        if (!inicio.isAfter(ahora) || inicio.isAfter(ahora.plusDays(MAX_DIAS_DE_ANTICIPACION))) {
            throw ApiException.validacion("El inicio tiene que ser futuro y dentro del próximo año.");
        }
    }

    private static String vacioANulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
