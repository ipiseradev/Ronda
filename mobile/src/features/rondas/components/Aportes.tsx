import { useState } from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';

import { Boton } from '@/components/Boton';
import { Campo } from '@/components/Campo';
import {
  agregarAporte,
  quitarAporte,
  type Aporte,
  type CategoriaAporte,
} from '@/features/rondas/api/rondasApi';
import { Tarjeta } from '@/features/rondas/components/Tarjeta';
import { mensajeDeError } from '@/lib/http';
import { usuarioActualId } from '@/lib/sesion';
import { colores } from '@/theme/colores';

const CATEGORIAS: Record<CategoriaAporte, string> = {
  YERBA: 'Yerba',
  TERMO: 'Termo',
  MATE: 'Mate',
  COMIDA: 'Comida',
  OTRO: 'Otro',
};

type Props = {
  rondaId: string;
  aportes: Aporte[];
  puedeEditar: boolean;
  /** Recarga la ronda después de un cambio. */
  onCambio: () => Promise<void>;
};

export function Aportes({ rondaId, aportes, puedeEditar, onCambio }: Props) {
  const [categoria, setCategoria] = useState<CategoriaAporte>('YERBA');
  const [descripcion, setDescripcion] = useState('');
  const [errorCampo, setErrorCampo] = useState<string>();
  const [error, setError] = useState<string | null>(null);
  const [ocupado, setOcupado] = useState(false);
  const yo = usuarioActualId();

  async function hacer(accion: () => Promise<unknown>) {
    if (ocupado) return;
    setOcupado(true);
    setError(null);
    try {
      await accion();
    } catch (e) {
      setError(mensajeDeError(e));
    }
    await onCambio();
    setOcupado(false);
  }

  function agregar() {
    const texto = descripcion.trim();
    setErrorCampo(texto ? undefined : 'Contá qué vas a llevar.');
    if (!texto) return;
    hacer(async () => {
      await agregarAporte(rondaId, categoria, texto);
      setDescripcion('');
    });
  }

  return (
    <Tarjeta titulo="Qué lleva cada uno">
      {aportes.length === 0 ? <Text style={styles.texto}>Todavía nadie anotó nada.</Text> : null}
      {aportes.map((aporte) => (
        <View key={aporte.id} style={styles.fila}>
          <View style={styles.flex}>
            <Text style={styles.descripcion}>
              {CATEGORIAS[aporte.categoria]}: {aporte.descripcion}
            </Text>
            <Text style={styles.texto}>{aporte.usuario.nombreVisible}</Text>
          </View>
          {puedeEditar && aporte.usuario.id === yo ? (
            <Pressable
              accessibilityRole="button"
              accessibilityLabel={`Quitar ${aporte.descripcion}`}
              disabled={ocupado}
              hitSlop={12}
              onPress={() => hacer(() => quitarAporte(rondaId, aporte.id))}>
              <Text style={styles.quitar}>Quitar</Text>
            </Pressable>
          ) : null}
        </View>
      ))}

      {puedeEditar ? (
        <>
          <View accessibilityRole="radiogroup" accessibilityLabel="Categoría" style={styles.categorias}>
            {(Object.keys(CATEGORIAS) as CategoriaAporte[]).map((opcion) => {
              const elegida = opcion === categoria;
              return (
                <Pressable
                  key={opcion}
                  accessibilityRole="radio"
                  aria-checked={elegida}
                  onPress={() => setCategoria(opcion)}
                  style={[styles.categoria, elegida && styles.categoriaElegida]}>
                  <Text style={[styles.categoriaTexto, elegida && styles.categoriaTextoElegido]}>
                    {CATEGORIAS[opcion]}
                  </Text>
                </Pressable>
              );
            })}
          </View>
          <Campo
            etiqueta="Qué llevás"
            value={descripcion}
            onChangeText={setDescripcion}
            error={errorCampo}
            placeholder="1 kg de yerba suave"
            maxLength={120}
            returnKeyType="done"
            onSubmitEditing={agregar}
          />
          <Boton texto="Agregar" variante="secundario" onPress={agregar} cargando={ocupado} />
        </>
      ) : null}
      {error ? (
        <Text accessibilityRole="alert" style={styles.error}>
          {error}
        </Text>
      ) : null}
    </Tarjeta>
  );
}

const styles = StyleSheet.create({
  flex: {
    flex: 1,
  },
  fila: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  texto: {
    color: colores.tinta,
    fontSize: 14,
    opacity: 0.8,
  },
  descripcion: {
    color: colores.tinta,
    fontSize: 15,
    fontWeight: '600',
  },
  quitar: {
    color: colores.rojo,
    fontSize: 14,
    fontWeight: '700',
  },
  categorias: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 8,
  },
  categoria: {
    minHeight: 40,
    justifyContent: 'center',
    paddingHorizontal: 14,
    borderRadius: 20,
    borderWidth: 2,
    borderColor: colores.tinta,
  },
  categoriaElegida: {
    backgroundColor: colores.tinta,
  },
  categoriaTexto: {
    color: colores.tinta,
    fontSize: 14,
    fontWeight: '700',
  },
  categoriaTextoElegido: {
    color: colores.papel,
  },
  error: {
    color: colores.rojo,
    fontSize: 14,
    fontWeight: '600',
  },
});
