package br.com.globrito.biocatalogo.exception;

/** Os dados enviados pelo cliente são inválidos. */
public class ValidacaoException extends AplicacaoException {

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }

    @Override
    public int getStatusHttp() {
        return 400;
    }
}
