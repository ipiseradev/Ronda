import { useFocusEffect } from 'expo-router';
import { useCallback, useEffect, useRef } from 'react';

/**
 * Carga al montar la pantalla y de nuevo cada vez que se vuelve a ella.
 * No alcanza con useFocusEffect: al entrar después de cerrar sesión, el primer
 * foco no se dispara y la pantalla quedaría cargando para siempre.
 * `cargar` tiene que ser estable (useCallback).
 */
export function useCargarAlEnfocar(cargar: () => void) {
  const primerFoco = useRef(true);

  useEffect(() => {
    cargar();
  }, [cargar]);

  useFocusEffect(
    useCallback(() => {
      if (primerFoco.current) {
        primerFoco.current = false; // Ya cargó al montar.
      } else {
        cargar();
      }
    }, [cargar]),
  );
}
