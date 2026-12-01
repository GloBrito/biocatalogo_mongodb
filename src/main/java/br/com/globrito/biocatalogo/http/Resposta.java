package br.com.globrito.biocatalogo.http;

import br.com.globrito.biocatalogo.dto.ErroResponse;

import java.util.HashMap;
import java.util.Map;

/**
 * Resposta HTTP produzida pelos controladores. Um corpo do tipo {@code byte[]}
 * é enviado como está; qualquer outro objeto é convertido para JSON.
 */
public record Resposta(int status, Object corpo, Map<String, String> cabecalhos) {

    public static Resposta ok(Object corpo) {
        return new Resposta(200, corpo, Map.of());
    }

    public static Resposta arquivo(byte[] conteudo, String tipoDeConteudo) {
        return new Resposta(200, conteudo, Map.of("Content-Type", tipoDeConteudo));
    }

    public static Resposta criado(String local, Object corpo) {
        return new Resposta(201, corpo, Map.of("Location", local));
    }

    public static Resposta semConteudo() {
        return new Resposta(204, null, Map.of());
    }

    public static Resposta erro(int status, String mensagem) {
        return new Resposta(status, new ErroResponse(status, mensagem), Map.of());
    }

    /** Devolve uma cópia da resposta com um cabeçalho a mais. */
    public Resposta comCabecalho(String nome, String valor) {
        Map<String, String> novos = new HashMap<>(cabecalhos);
        novos.put(nome, valor);
        return new Resposta(status, corpo, Map.copyOf(novos));
    }
}
