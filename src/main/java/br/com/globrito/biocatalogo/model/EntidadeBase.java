package br.com.globrito.biocatalogo.model;

/**
 * Característica comum a tudo que é persistido: um identificador gerado na gravação.
 * É guardado como texto para que o domínio não dependa das classes do banco.
 */
public abstract class EntidadeBase {

    private String id;

    public String getId() {
        return id;
    }

    /** O identificador só pode ser definido uma vez. */
    public void setId(String id) {
        if (this.id != null) {
            throw new IllegalStateException("O id de uma entidade não pode ser alterado");
        }
        this.id = id;
    }
}
