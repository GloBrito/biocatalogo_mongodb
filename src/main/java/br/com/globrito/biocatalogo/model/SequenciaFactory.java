package br.com.globrito.biocatalogo.model;

/** Concentra em um só lugar a escolha da subclasse de {@link Sequencia}. */
public final class SequenciaFactory {

    private SequenciaFactory() {
    }

    public static Sequencia criar(TipoSequencia tipo, DadosSequencia dados) {
        return switch (Validador.obrigatorio(tipo, "tipo")) {
            case DNA -> new SequenciaDna(dados);
            case RNA -> new SequenciaRna(dados);
            case PROTEINA -> new SequenciaProteina(dados);
        };
    }
}
