import { useState } from 'react';
import { KeyboardAvoidingView, Platform, ScrollView, StyleSheet, Text, View } from 'react-native';

import { Boton } from '@/components/Boton';
import { Campo } from '@/components/Campo';
import { Contador } from '@/components/Contador';
import type { DatosRonda, RondaDetalle } from '@/features/rondas/api/rondasApi';
import { SelectorDeLugar } from '@/features/rondas/components/SelectorDeLugar';
import { aInstante, aTextoLocal } from '@/lib/fechaBuenosAires';
import { esHoraValida, fechaAIso, formatearFecha, formatearHora } from '@/lib/fechaTexto';
import { ApiError, mensajeDeError } from '@/lib/http';
import { colores } from '@/theme/colores';

const CUPO_MINIMO = 4;
const CUPO_MAXIMO = 10;
const MAX_DIAS_DE_ANTICIPACION = 365;

type Errores = Partial<Record<'lugarId' | 'titulo' | 'descripcion' | 'fecha' | 'hora' | 'duracionMin' | 'cupoMaximo', string>>;

type Props = {
  /** La ronda a editar; sin ella, el formulario arranca vacío. */
  ronda?: RondaDetalle;
  textoBoton: string;
  onEnviar: (datos: DatosRonda) => Promise<void>;
};

/** Lo usan Armar y Editar. */
export function FormularioRonda({ ronda, textoBoton, onEnviar }: Props) {
  const [lugar, setLugar] = useState(ronda?.lugar ?? null);
  const [titulo, setTitulo] = useState(ronda?.titulo ?? '');
  const [descripcion, setDescripcion] = useState(ronda?.descripcion ?? '');
  const [cuando, setCuando] = useState(ronda ? aTextoLocal(ronda.inicio) : { fecha: '', hora: '' });
  const [duracion, setDuracion] = useState(ronda?.duracionMin ?? 120);
  const [cupo, setCupo] = useState(ronda?.cupoMaximo ?? 6);
  const [errores, setErrores] = useState<Errores>({});
  const [errorGeneral, setErrorGeneral] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  async function enviar() {
    if (enviando) return;
    const fechaIso = fechaAIso(cuando.fecha);
    const inicio = fechaIso && esHoraValida(cuando.hora) ? aInstante(fechaIso, cuando.hora) : null;
    const nuevos: Errores = {
      lugarId: lugar ? undefined : 'Elegí un lugar.',
      titulo: titulo.trim() ? undefined : 'Ponele un título.',
      fecha: fechaIso ? errorDeInicio(inicio) : 'Escribí una fecha válida: DD/MM/AAAA.',
      hora: esHoraValida(cuando.hora) ? undefined : 'Escribí la hora: HH:MM.',
    };
    setErrores(nuevos);
    setErrorGeneral(null);
    if (Object.values(nuevos).some(Boolean) || !lugar || !inicio) {
      setErrorGeneral('Revisá los datos marcados.');
      return;
    }

    setEnviando(true);
    try {
      await onEnviar({
        lugarId: lugar.id,
        titulo: titulo.trim(),
        descripcion: descripcion.trim(),
        inicio: inicio.toISOString(),
        duracionMin: duracion,
        cupoMaximo: cupo,
      });
    } catch (error) {
      mostrarError(error);
    }
    setEnviando(false);
  }

  function mostrarError(error: unknown) {
    if (error instanceof ApiError && error.codigo === 'LUGAR_NO_APROBADO') {
      setErrores({ lugarId: 'Ese lugar ya no está disponible. Elegí otro.' });
    } else if (error instanceof ApiError && error.codigo === 'CUPO_MENOR_A_ANOTADOS') {
      setErrores({ cupoMaximo: error.message });
    } else if (error instanceof ApiError) {
      setErrores(error.errores);
    }
    setErrorGeneral(mensajeDeError(error));
  }

  return (
    <KeyboardAvoidingView
      style={styles.pantalla}
      behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
      keyboardVerticalOffset={Platform.OS === 'ios' ? 96 : 0}>
      <ScrollView contentContainerStyle={styles.contenido} keyboardShouldPersistTaps="handled">
        <View style={styles.tarjeta}>
          <Campo
            etiqueta="Título"
            value={titulo}
            onChangeText={setTitulo}
            error={errores.titulo}
            placeholder="Mate y facturas en la plaza"
            maxLength={80}
          />
          <Campo
            etiqueta="Descripción (opcional)"
            value={descripcion}
            onChangeText={setDescripcion}
            error={errores.descripcion}
            maxLength={500}
            multiline
          />
          <SelectorDeLugar elegido={lugar} onElegir={setLugar} error={errores.lugarId} />
          <View style={styles.fila}>
            <View style={styles.flex}>
              <Campo
                etiqueta="Fecha"
                value={cuando.fecha}
                onChangeText={(texto) => setCuando({ ...cuando, fecha: formatearFecha(texto) })}
                error={errores.fecha}
                placeholder="DD/MM/AAAA"
                inputMode="numeric"
                maxLength={10}
              />
            </View>
            <View style={styles.flex}>
              <Campo
                etiqueta="Hora"
                value={cuando.hora}
                onChangeText={(texto) => setCuando({ ...cuando, hora: formatearHora(texto) })}
                error={errores.hora}
                placeholder="17:00"
                inputMode="numeric"
                maxLength={5}
              />
            </View>
          </View>
          <Contador
            etiqueta="Duración"
            valor={duracion}
            minimo={30}
            maximo={480}
            paso={30}
            mostrar={textoDeDuracion}
            error={errores.duracionMin}
            onCambio={setDuracion}
          />
          <Contador
            etiqueta="Personas, contándote"
            valor={cupo}
            minimo={Math.max(CUPO_MINIMO, ronda?.cupoOcupado ?? 0)}
            maximo={CUPO_MAXIMO}
            error={errores.cupoMaximo}
            onCambio={setCupo}
          />
          {errorGeneral ? (
            <Text accessibilityRole="alert" style={styles.error}>
              {errorGeneral}
            </Text>
          ) : null}
          <Boton texto={textoBoton} onPress={enviar} cargando={enviando} />
        </View>
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

function errorDeInicio(inicio: Date | null): string | undefined {
  if (!inicio) return undefined;
  const dias = (inicio.getTime() - Date.now()) / 86_400_000;
  if (dias <= 0) return 'Tiene que ser más adelante.';
  if (dias > MAX_DIAS_DE_ANTICIPACION) return 'Tiene que ser dentro del próximo año.';
}

/** 90 → "1 h 30" */
function textoDeDuracion(minutos: number): string {
  const horas = Math.floor(minutos / 60);
  const resto = minutos % 60;
  if (!horas) return `${resto} min`;
  return resto ? `${horas} h ${resto}` : `${horas} h`;
}

const styles = StyleSheet.create({
  pantalla: {
    flex: 1,
    backgroundColor: colores.fondo,
  },
  flex: {
    flex: 1,
  },
  contenido: {
    width: '100%',
    maxWidth: 560,
    alignSelf: 'center',
    padding: 16,
    paddingBottom: 32,
  },
  tarjeta: {
    gap: 18,
    padding: 16,
    borderRadius: 14,
    borderWidth: 2,
    borderColor: colores.tinta,
    backgroundColor: colores.papel,
  },
  fila: {
    flexDirection: 'row',
    gap: 12,
  },
  error: {
    color: colores.rojo,
    fontSize: 14,
    fontWeight: '600',
  },
});
