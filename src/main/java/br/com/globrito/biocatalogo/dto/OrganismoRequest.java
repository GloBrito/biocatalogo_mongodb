package br.com.globrito.biocatalogo.dto;

/** Corpo recebido para criar ou atualizar um organismo. */
public record OrganismoRequest(String nomeCientifico, String nomeComum, String grupo) {
}
