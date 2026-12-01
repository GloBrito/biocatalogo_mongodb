package br.com.globrito.biocatalogo.model;

import java.util.List;
import java.util.Map;

/**
 * Dados necessários para criar qualquer tipo de sequência. A validação
 * acontece no construtor de {@link Sequencia}.
 */
public record DadosSequencia(String codigoAcesso, String descricao, String residuos, String organismoId,
                             Map<String, String> atributos, List<Anotacao> anotacoes) {
}
