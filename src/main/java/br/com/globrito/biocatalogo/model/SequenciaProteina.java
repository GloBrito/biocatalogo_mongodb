package br.com.globrito.biocatalogo.model;

import java.util.Map;

public class SequenciaProteina extends Sequencia {

    private static final double MASSA_DA_AGUA = 18.01524;

    /** Massa média (em Daltons) de cada resíduo de aminoácido. */
    private static final Map<Character, Double> MASSA_DOS_RESIDUOS = Map.ofEntries(
            Map.entry('A', 71.0788), Map.entry('R', 156.1875), Map.entry('N', 114.1038),
            Map.entry('D', 115.0886), Map.entry('C', 103.1388), Map.entry('E', 129.1155),
            Map.entry('Q', 128.1307), Map.entry('G', 57.0519), Map.entry('H', 137.1411),
            Map.entry('I', 113.1594), Map.entry('L', 113.1594), Map.entry('K', 128.1741),
            Map.entry('M', 131.1926), Map.entry('F', 147.1766), Map.entry('P', 97.1167),
            Map.entry('S', 87.0782), Map.entry('T', 101.1051), Map.entry('W', 186.2132),
            Map.entry('Y', 163.1760), Map.entry('V', 99.1326));

    public SequenciaProteina(DadosSequencia dados) {
        super(TipoSequencia.PROTEINA, dados);
    }

    /** Soma das massas dos resíduos mais uma molécula de água. */
    public double estimarMassaMolecular() {
        double massaDosResiduos = getResiduos().chars()
                .mapToDouble(aminoacido -> MASSA_DOS_RESIDUOS.get((char) aminoacido))
                .sum();
        return arredondar(massaDosResiduos + MASSA_DA_AGUA);
    }

    @Override
    public Map<String, Object> calcularMetricas() {
        Map<String, Object> metricas = super.calcularMetricas();
        metricas.put("massaMolecularDaltons", estimarMassaMolecular());
        return metricas;
    }
}
