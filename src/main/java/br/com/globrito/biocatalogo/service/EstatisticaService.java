package br.com.globrito.biocatalogo.service;

import br.com.globrito.biocatalogo.dto.EstatisticasResponse;
import br.com.globrito.biocatalogo.repository.EstatisticaRepository;

public class EstatisticaService {

    private final EstatisticaRepository estatisticas;

    public EstatisticaService(EstatisticaRepository estatisticas) {
        this.estatisticas = estatisticas;
    }

    public EstatisticasResponse resumir() {
        return new EstatisticasResponse(
                estatisticas.contarSequenciasPorTipo(),
                estatisticas.contarSequenciasPorOrganismo());
    }
}
