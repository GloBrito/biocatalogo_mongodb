package br.com.globrito.biocatalogo.dto;

import br.com.globrito.biocatalogo.model.Estudo;

import java.time.LocalDate;

/** Representação de um estudo devolvida pela API. */
public record EstudoResponse(String id, String titulo, String descricao, String pesquisadorResponsavel,
                             LocalDate dataInicio) {

    public static EstudoResponse de(Estudo estudo) {
        return new EstudoResponse(
                estudo.getId(),
                estudo.getTitulo(),
                estudo.getDescricao(),
                estudo.getPesquisadorResponsavel(),
                estudo.getDataInicio());
    }
}
