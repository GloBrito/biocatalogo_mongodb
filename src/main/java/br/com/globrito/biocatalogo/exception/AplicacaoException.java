package br.com.globrito.biocatalogo.exception;

/**
 * Exceção base da aplicação. Cada subclasse informa o status HTTP que representa,
 * o que permite tratar todos os erros conhecidos de forma polimórfica.
 */
public abstract class AplicacaoException extends RuntimeException {

    protected AplicacaoException(String mensagem) {
        super(mensagem);
    }

    protected AplicacaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    /** Status HTTP que deve ser devolvido ao cliente. */
    public abstract int getStatusHttp();

    /** Texto que pode ser exibido ao cliente. */
    public String getMensagemPublica() {
        return getMessage();
    }
}
