package br.com.globrito.biocatalogo.model;

import java.util.Map;

public class SequenciaRna extends SequenciaNucleotidica {

    public SequenciaRna(DadosSequencia dados) {
        super(TipoSequencia.RNA, dados);
    }

    /** Quantidade de trincas completas, contadas a partir da primeira base. */
    public int contarCodonsCompletos() {
        return getResiduos().length() / 3;
    }

    /** Sequência de DNA equivalente (troca de uracila por timina). */
    public String converterParaDna() {
        return getResiduos().replace('U', 'T');
    }

    @Override
    public Map<String, Object> calcularMetricas() {
        Map<String, Object> metricas = super.calcularMetricas();
        metricas.put("codonsCompletos", contarCodonsCompletos());
        metricas.put("dnaEquivalente", converterParaDna());
        return metricas;
    }
}
