package br.com.globrito.biocatalogo.dto;

import java.util.List;
import java.util.Map;

/** Corpo recebido para criar ou atualizar uma sequência. */
public record SequenciaRequest(String tipo, String codigoAcesso, String descricao, String residuos,
                               String organismoId, Map<String, String> atributos,
                               List<AnotacaoRequest> anotacoes) {
}
