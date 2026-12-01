package br.com.globrito.biocatalogo.model;

import java.util.Map;

public class SequenciaDna extends SequenciaNucleotidica {

    public SequenciaDna(DadosSequencia dados) {
        super(TipoSequencia.DNA, dados);
    }

    /** RNA correspondente, considerando que a sequência é a fita codificante. */
    public String transcrever() {
        return getResiduos().replace('T', 'U');
    }

    /** Fita complementar lida no sentido 5' para 3'. */
    public String calcularComplementoReverso() {
        StringBuilder complemento = new StringBuilder(getResiduos().length());
        for (int posicao = getResiduos().length() - 1; posicao >= 0; posicao--) {
            complemento.append(parear(getResiduos().charAt(posicao)));
        }
        return complemento.toString();
    }

    @Override
    public Map<String, Object> calcularMetricas() {
        Map<String, Object> metricas = super.calcularMetricas();
        metricas.put("complementoReverso", calcularComplementoReverso());
        metricas.put("rnaTranscrito", transcrever());
        return metricas;
    }

    private static char parear(char base) {
        return switch (base) {
            case 'A' -> 'T';
            case 'T' -> 'A';
            case 'C' -> 'G';
            case 'G' -> 'C';
            default -> throw new IllegalStateException("Base de DNA desconhecida: " + base);
        };
    }
}
