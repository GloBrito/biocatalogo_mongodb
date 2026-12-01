package br.com.globrito.biocatalogo.exception;

/** A operação conflita com o estado atual dos dados (duplicidade ou vínculo existente). */
public class ConflitoException extends AplicacaoException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }

    @Override
    public int getStatusHttp() {
        return 409;
    }
}
