package br.com.globrito.biocatalogo.dto;

/** Formato único das respostas de erro. */
public record ErroResponse(int status, String mensagem) {
}
