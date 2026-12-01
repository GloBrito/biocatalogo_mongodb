package br.com.globrito.biocatalogo.dto;

import br.com.globrito.biocatalogo.model.Contagem;

import java.util.List;

/** Resumo do catálogo. */
public record EstatisticasResponse(List<Contagem> porTipo, List<Contagem> porOrganismo) {
}
