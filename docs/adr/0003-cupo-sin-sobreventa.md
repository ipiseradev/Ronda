# ADR 0003: Cupo sin sobreventa

**Estado:** aceptada · **Fecha:** 2026-12-21

## Contexto
Una ronda admite de 4 a 10 personas (contando al organizador). Dos personas pueden anotarse al mismo tiempo al último lugar.

## Decisión
Tres barreras, en la misma transacción:
1. **Update condicional atómico** sobre la fila de la ronda:
   ```sql
   UPDATE ronda SET cupo_ocupado = cupo_ocupado + 1
   WHERE id = :id AND estado = 'ABIERTA' AND cupo_ocupado < cupo_maximo;
   ```
   Si afecta 0 filas → `409 RONDA_LLENA`. Postgres serializa los updates sobre la misma fila,
   así que solo uno de dos pedidos simultáneos gana el último lugar.
2. **`CHECK (cupo_ocupado BETWEEN 0 AND cupo_maximo)`** en la tabla: si algún camino de código se equivoca, la base rechaza.
3. **Índice único parcial** `(ronda_id, usuario_id) WHERE estado = 'ACTIVA'`: nadie se anota dos veces.

Bajarse decrementa `cupo_ocupado` en la misma transacción que cancela la participación.
Bajarse, editar y cancelar toman antes la fila de la ronda (`SELECT ... FOR UPDATE`), así se ordenan con quien se anota.

## Alternativas descartadas
- `SELECT ... FOR UPDATE` + conteo: correcto pero más código y más tiempo con el lock.
- Solo `@Version` (optimista): obliga a reintentar en el caso más común (ronda con lugar).

## Verificación
Test de integración con Testcontainers que lanza N anotaciones concurrentes sobre una ronda con 1 lugar libre y espera exactamente 1 éxito.
