package br.com.globrito.biocatalogo.model;

import br.com.globrito.biocatalogo.exception.ValidacaoException;

/**
 * Trecho de interesse de uma sequência, como um gene ou um domínio.
 * É gravado dentro do documento da própria sequência (documento embutido).
 *
 * @param inicio primeira posição do trecho, começando em 1
 * @param fim    última posição do trecho, incluída
 */
public record Anotacao(String nome, int inicio, int fim, String descricao) {

    public Anotacao {
        nome = Validador.textoObrigatorio(nome, "anotacoes.nome", 100);
        descricao = Validador.textoOpcional(descricao, "anotacoes.descricao", 300);
        if (inicio < 1 || fim < inicio) {
            throw new ValidacaoException("Anotação '" + nome + "': 'inicio' deve ser no mínimo 1 "
                    + "e 'fim' não pode ser menor que 'inicio'");
        }
    }
}
