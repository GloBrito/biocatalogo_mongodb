package br.com.globrito.biocatalogo.http;

import br.com.globrito.biocatalogo.exception.ValidacaoException;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Dados de uma requisição HTTP que interessam aos controladores. */
public record Requisicao(Map<String, String> parametros, String corpo, JsonMapper json) {

    private static final Pattern ID = Pattern.compile("[0-9a-fA-F]{24}");

    /** Lê um identificador do caminho, como o {id}. */
    public String parametroId(String nome) {
        String valor = parametros.get(nome);
        if (valor == null || !ID.matcher(valor).matches()) {
            throw new ValidacaoException("O parâmetro '" + nome
                    + "' deve ser um id com 24 caracteres hexadecimais: " + valor);
        }
        return valor.toLowerCase(Locale.ROOT);
    }

    /** Converte o corpo JSON no tipo informado. */
    public <T> T corpoComo(Class<T> tipo) {
        return json.deJson(corpo, tipo);
    }
}
