# ADR 0004: Nunca exponer la ubicación exacta de un usuario

**Estado:** aceptada · **Fecha:** 2026-12-21

## Decisión
- La tabla `usuario` **no tiene campos de ubicación**. No se guarda historial de posiciones.
- Las rondas solo ocurren en **lugares públicos de una lista aprobada** (`lugar.estado = 'APROBADO'`).
  Las únicas coordenadas que la API devuelve son las del lugar, que es público.
- Explorar recibe `lat`/`lng` del dispositivo como parámetros de búsqueda: se usan para filtrar
  y calcular distancia en la request y **no se persisten ni se loguean** (filtro de logs para esos parámetros).
- La distancia se devuelve redondeada (pasos de 500 m), nunca la posición del que consulta.
- La ubicación en el teléfono se pide "mientras se usa la app", nunca en segundo plano.

## Consecuencias
- No se puede mostrar "quién está cerca"; es intencional.
