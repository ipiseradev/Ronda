import type { ComponentRef, Ref } from 'react';
import { StyleSheet, Text, TextInput, View, type TextInputProps } from 'react-native';

import { colores } from '@/theme/colores';

export type CampoRef = ComponentRef<typeof TextInput>;

type Props = Omit<TextInputProps, 'ref' | 'style'> & {
  etiqueta: string;
  error?: string;
  ref?: Ref<CampoRef>;
};

export function Campo({ etiqueta, error, ...input }: Props) {
  return (
    <View style={styles.campo}>
      <Text style={styles.etiqueta}>{etiqueta}</Text>
      <TextInput
        accessibilityLabel={etiqueta}
        placeholderTextColor="#6B7068"
        {...input}
        style={[styles.input, input.multiline ? styles.multilinea : null, error ? styles.inputConError : null]}
      />
      {error ? (
        <Text accessibilityLiveRegion="polite" style={styles.error}>
          {error}
        </Text>
      ) : null}
    </View>
  );
}

const styles = StyleSheet.create({
  campo: {
    gap: 6,
  },
  etiqueta: {
    color: colores.tinta,
    fontSize: 14,
    fontWeight: '700',
  },
  input: {
    minHeight: 48,
    paddingHorizontal: 12,
    borderRadius: 10,
    borderWidth: 2,
    borderColor: colores.tinta,
    backgroundColor: '#FFFFFF',
    color: colores.tinta,
    fontSize: 16,
  },
  multilinea: {
    minHeight: 88,
    paddingVertical: 10,
    textAlignVertical: 'top',
  },
  inputConError: {
    borderColor: colores.rojo,
  },
  error: {
    color: colores.rojo,
    fontSize: 13,
    fontWeight: '600',
  },
});
