package br.com.globrito.biocatalogo.model;

import br.com.globrito.biocatalogo.exception.ValidacaoException;

import java.util.Arrays;
import java.util.Locale;

/** Regras de validação reutilizadas pelas entidades e pelos serviços. */
public final class Validador {

    private Validador() {
    }

    public static String textoObrigatorio(String valor, String campo, int tamanhoMaximo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacaoException("O campo '" + campo + "' é obrigatório");
        }
        return limitarTamanho(valor.strip(), campo, tamanhoMaximo);
    }

    public static String textoOpcional(String valor, String campo, int tamanhoMaximo) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return limitarTamanho(valor.strip(), campo, tamanhoMaximo);
    }

    public static <T> T obrigatorio(T valor, String campo) {
        if (valor == null) {
            throw new ValidacaoException("O campo '" + campo + "' é obrigatório");
        }
        return valor;
    }

    /** Converte um texto em uma constante de enum, ignorando maiúsculas e minúsculas. */
    public static <E extends Enum<E>> E valorDeEnum(Class<E> tipo, String valor, String campo) {
        String texto = textoObrigatorio(valor, campo, 30).toUpperCase(Locale.ROOT);
        return Arrays.stream(tipo.getEnumConstants())
                .filter(constante -> constante.name().equals(texto))
                .findFirst()
                .orElseThrow(() -> new ValidacaoException("Valor inválido para '" + campo
                        + "'. Valores aceitos: " + Arrays.toString(tipo.getEnumConstants())));
    }

    private static String limitarTamanho(String texto, String campo, int tamanhoMaximo) {
        if (texto.length() > tamanhoMaximo) {
            throw new ValidacaoException("O campo '" + campo + "' aceita no máximo "
                    + tamanhoMaximo + " caracteres");
        }
        return texto;
    }
}
