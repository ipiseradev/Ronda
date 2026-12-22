package app.ronda.rondas.service;

import app.ronda.rondas.domain.EstadoLugar;
import app.ronda.rondas.domain.EstadoRonda;
import app.ronda.rondas.domain.Lugar;
import app.ronda.rondas.domain.Ronda;
import app.ronda.rondas.dto.LugarResumenResponse;
import app.ronda.rondas.dto.RondaResumenResponse;
import app.ronda.rondas.repository.RondaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class RondaService {

    private static final double RADIO_TIERRA_KM = 6371.0;

    private static final OffsetDateTime DESDE_POR_DEFECTO = OffsetDateTime.parse("0001-01-01T00:00:00Z");
    private static final OffsetDateTime HASTA_POR_DEFECTO = OffsetDateTime.parse("9999-12-31T23:59:59Z");

    private final RondaRepository rondaRepository;

    public RondaService(RondaRepository rondaRepository) {
        this.rondaRepository = rondaRepository;
    }

    @Transactional(readOnly = true)
    public List<RondaResumenResponse> explorar(Double lat, Double lng, Double radioKm,
                                                OffsetDateTime desde, OffsetDateTime hasta) {
        validarCoordenadas(lat, lng, radioKm);
        boolean conUbicacion = lat != null && lng != null;

        OffsetDateTime desdeEfectivo = desde != null ? desde : DESDE_POR_DEFECTO;
        OffsetDateTime hastaEfectivo = hasta != null ? hasta : HASTA_POR_DEFECTO;

        List<Ronda> rondas = rondaRepository.buscarExplorables(
                EstadoRonda.ABIERTA, EstadoLugar.APROBADO, desdeEfectivo, hastaEfectivo);

        List<RondaResumenResponse> resultado = rondas.stream()
                .map(ronda -> aResumen(ronda, conUbicacion ? lat : null, conUbicacion ? lng : null))
                .filter(r -> radioKm == null || r.distanciaKm() == null || r.distanciaKm() <= radioKm)
                .toList();

        if (conUbicacion) {
            resultado = resultado.stream()
                    .sorted(Comparator.comparingDouble(RondaResumenResponse::distanciaKm))
                    .toList();
        }

        return resultado;
    }

    private void validarCoordenadas(Double lat, Double lng, Double radioKm) {
        boolean soloUnaCoordenada = (lat == null) != (lng == null);
        if (soloUnaCoordenada) {
            throw new IllegalArgumentException("lat y lng deben enviarse juntos");
        }
        if (radioKm != null && (lat == null || lng == null)) {
            throw new IllegalArgumentException("radioKm requiere lat y lng");
        }
    }

    private RondaResumenResponse aResumen(Ronda ronda, Double lat, Double lng) {
        Lugar lugar = ronda.getLugar();
        LugarResumenResponse lugarResumen = new LugarResumenResponse(
                lugar.getId(), lugar.getNombre(), lugar.getBarrio(), lugar.getCiudad());

        Double distanciaKm = null;
        if (lat != null && lng != null) {
            distanciaKm = redondear(distanciaHaversineKm(
                    lat, lng, lugar.getLat().doubleValue(), lugar.getLng().doubleValue()));
        }

        return new RondaResumenResponse(
                ronda.getId(),
                ronda.getTitulo(),
                ronda.getDescripcion(),
                ronda.getInicio(),
                ronda.getDuracionMin(),
                ronda.getCupoMaximo(),
                ronda.getCupoOcupado(),
                ronda.getEstado().name(),
                lugarResumen,
                distanciaKm);
    }

    private static double distanciaHaversineKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return RADIO_TIERRA_KM * c;
    }

    private static double redondear(double valor) {
        return Math.round(valor * 10) / 10.0;
    }
}
