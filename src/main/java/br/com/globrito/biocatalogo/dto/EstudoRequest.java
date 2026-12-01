package br.com.globrito.biocatalogo.dto;

import java.time.LocalDate;

/** Corpo recebido para criar ou atualizar um estudo. */
public record EstudoRequest(String titulo, String descricao, String pesquisadorResponsavel,
                            LocalDate dataInicio) {
}
