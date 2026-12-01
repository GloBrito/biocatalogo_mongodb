package br.com.globrito.biocatalogo.exception;

/** Falha inesperada no acesso ao banco de dados. */
public class PersistenciaException extends AplicacaoException {

    public PersistenciaException(String mensagem) {
        super(mensagem);
    }

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    @Override
    public int getStatusHttp() {
        return 500;
    }

    /** Detalhes internos ficam apenas no log do servidor. */
    @Override
    public String getMensagemPublica() {
        return "Erro interno do servidor";
    }
}
