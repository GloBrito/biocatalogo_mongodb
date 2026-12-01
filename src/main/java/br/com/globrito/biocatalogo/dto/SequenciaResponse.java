package br.com.globrito.biocatalogo.dto;

import br.com.globrito.biocatalogo.model.Anotacao;
import br.com.globrito.biocatalogo.model.Sequencia;
import br.com.globrito.biocatalogo.model.TipoSequencia;

import java.util.List;
import java.util.Map;

/** Representação de uma sequência devolvida pela API, incluindo as métricas calculadas. */
public record SequenciaResponse(String id, TipoSequencia tipo, String codigoAcesso, String descricao,
                                String residuos, String organismoId, Map<String, String> atributos,
                                List<Anotacao> anotacoes, Map<String, Object> metricas) {

    public static SequenciaResponse de(Sequencia sequencia) {
        return new SequenciaResponse(
                sequencia.getId(),
                sequencia.getTipo(),
                sequencia.getCodigoAcesso(),
                sequencia.getDescricao(),
                sequencia.getResiduos(),
                sequencia.getOrganismoId(),
                sequencia.getAtributos(),
                sequencia.getAnotacoes(),
                sequencia.calcularMetricas());
    }
}
