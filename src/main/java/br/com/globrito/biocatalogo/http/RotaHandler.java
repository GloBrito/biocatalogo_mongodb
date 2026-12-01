package br.com.globrito.biocatalogo.http;

/** Ação executada quando uma rota é acionada. */
@FunctionalInterface
public interface RotaHandler {

    Resposta tratar(Requisicao requisicao);
}
