package br.com.globrito.biocatalogo.repository;

import br.com.globrito.biocatalogo.model.Contagem;

import java.util.List;

/** Consultas de resumo, calculadas pelo próprio banco. */
public interface EstatisticaRepository {

    List<Contagem> contarSequenciasPorTipo();

    List<Contagem> contarSequenciasPorOrganismo();
}
