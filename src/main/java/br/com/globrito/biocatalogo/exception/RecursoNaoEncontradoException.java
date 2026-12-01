package br.com.globrito.biocatalogo.exception;

/** O recurso solicitado não existe. */
public class RecursoNaoEncontradoException extends AplicacaoException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    @Override
    public int getStatusHttp() {
        return 404;
    }
}
