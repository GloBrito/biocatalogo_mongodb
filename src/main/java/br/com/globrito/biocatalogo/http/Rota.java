package br.com.globrito.biocatalogo.http;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Rota registrada: método HTTP, caminho (ex.: /organismos/{id}) e a ação correspondente. */
record Rota(String metodo, List<String> segmentos, RotaHandler tratador) {

    static Rota de(String metodo, String caminho, RotaHandler tratador) {
        return new Rota(metodo, dividir(caminho), tratador);
    }

    /** Se o caminho corresponder à rota, devolve os parâmetros extraídos dele. */
    Optional<Map<String, String>> casar(String caminho) {
        List<String> recebidos = dividir(caminho);
        if (recebidos.size() != segmentos.size()) {
            return Optional.empty();
        }
        Map<String, String> parametros = new HashMap<>();
        for (int indice = 0; indice < segmentos.size(); indice++) {
            String esperado = segmentos.get(indice);
            String recebido = recebidos.get(indice);
            if (esperado.startsWith("{") && esperado.endsWith("}")) {
                parametros.put(esperado.substring(1, esperado.length() - 1), recebido);
            } else if (!esperado.equals(recebido)) {
                return Optional.empty();
            }
        }
        return Optional.of(parametros);
    }

    private static List<String> dividir(String caminho) {
        return Arrays.stream(caminho.split("/"))
                .filter(segmento -> !segmento.isEmpty())
                .toList();
    }
}
