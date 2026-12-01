package br.com.globrito.biocatalogo.model;

/** Organismo de origem das sequências (lado "1" do relacionamento 1..N). */
public class Organismo extends EntidadeBase {

    private final String nomeCientifico;
    private final String nomeComum;
    private final GrupoTaxonomico grupo;

    public Organismo(String nomeCientifico, String nomeComum, GrupoTaxonomico grupo) {
        this.nomeCientifico = Validador.textoObrigatorio(nomeCientifico, "nomeCientifico", 150);
        this.nomeComum = Validador.textoOpcional(nomeComum, "nomeComum", 150);
        this.grupo = Validador.obrigatorio(grupo, "grupo");
    }

    public String getNomeCientifico() {
        return nomeCientifico;
    }

    public String getNomeComum() {
        return nomeComum;
    }

    public GrupoTaxonomico getGrupo() {
        return grupo;
    }
}
