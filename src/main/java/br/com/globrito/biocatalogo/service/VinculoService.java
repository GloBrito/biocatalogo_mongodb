package br.com.globrito.biocatalogo.service;

import br.com.globrito.biocatalogo.exception.RecursoNaoEncontradoException;
import br.com.globrito.biocatalogo.model.Estudo;
import br.com.globrito.biocatalogo.model.Sequencia;
import br.com.globrito.biocatalogo.repository.EstudoRepository;
import br.com.globrito.biocatalogo.repository.SequenciaRepository;
import br.com.globrito.biocatalogo.repository.VinculoRepository;

import java.util.List;

/** Regras do relacionamento N..N entre estudos e sequências. */
public class VinculoService {

    private final EstudoService estudoService;
    private final SequenciaService sequenciaService;
    private final EstudoRepository estudos;
    private final SequenciaRepository sequencias;
    private final VinculoRepository vinculos;

    public VinculoService(EstudoService estudoService, SequenciaService sequenciaService,
                          EstudoRepository estudos, SequenciaRepository sequencias,
                          VinculoRepository vinculos) {
        this.estudoService = estudoService;
        this.sequenciaService = sequenciaService;
        this.estudos = estudos;
        this.sequencias = sequencias;
        this.vinculos = vinculos;
    }

    public void vincular(String estudoId, String sequenciaId) {
        estudoService.buscarPorId(estudoId);
        sequenciaService.buscarPorId(sequenciaId);
        vinculos.vincular(estudoId, sequenciaId);
    }

    public void desvincular(String estudoId, String sequenciaId) {
        if (!vinculos.desvincular(estudoId, sequenciaId)) {
            throw new RecursoNaoEncontradoException("A sequência " + sequenciaId
                    + " não está vinculada ao estudo " + estudoId);
        }
    }

    public List<Sequencia> listarSequenciasDoEstudo(String estudoId) {
        estudoService.buscarPorId(estudoId);
        return sequencias.listarPorIds(vinculos.listarSequenciaIds(estudoId));
    }

    public List<Estudo> listarEstudosDaSequencia(String sequenciaId) {
        sequenciaService.buscarPorId(sequenciaId);
        return estudos.listarPorSequencia(sequenciaId);
    }
}
