package br.com.globrito.biocatalogo.service;

import br.com.globrito.biocatalogo.dto.AnotacaoRequest;
import br.com.globrito.biocatalogo.dto.SequenciaRequest;
import br.com.globrito.biocatalogo.exception.ConflitoException;
import br.com.globrito.biocatalogo.exception.RecursoNaoEncontradoException;
import br.com.globrito.biocatalogo.exception.ValidacaoException;
import br.com.globrito.biocatalogo.model.Anotacao;
import br.com.globrito.biocatalogo.model.DadosSequencia;
import br.com.globrito.biocatalogo.model.Sequencia;
import br.com.globrito.biocatalogo.model.SequenciaFactory;
import br.com.globrito.biocatalogo.model.TipoSequencia;
import br.com.globrito.biocatalogo.model.Validador;
import br.com.globrito.biocatalogo.repository.OrganismoRepository;
import br.com.globrito.biocatalogo.repository.SequenciaRepository;
import br.com.globrito.biocatalogo.repository.VinculoRepository;

import java.util.List;

public class SequenciaService extends CrudService<Sequencia, SequenciaRequest> {

    private final SequenciaRepository sequencias;
    private final OrganismoRepository organismos;
    private final VinculoRepository vinculos;

    public SequenciaService(SequenciaRepository sequencias, OrganismoRepository organismos,
                            VinculoRepository vinculos) {
        super(sequencias, "sequência");
        this.sequencias = sequencias;
        this.organismos = organismos;
        this.vinculos = vinculos;
    }

    public List<Sequencia> listarPorOrganismo(String organismoId) {
        if (organismos.buscarPorId(organismoId).isEmpty()) {
            throw new RecursoNaoEncontradoException("Não existe organismo com id " + organismoId);
        }
        return sequencias.listarPorOrganismo(organismoId);
    }

    @Override
    protected Sequencia montar(SequenciaRequest dados) {
        return SequenciaFactory.criar(
                Validador.valorDeEnum(TipoSequencia.class, dados.tipo(), "tipo"),
                new DadosSequencia(
                        dados.codigoAcesso(),
                        dados.descricao(),
                        dados.residuos(),
                        dados.organismoId(),
                        dados.atributos(),
                        converter(dados.anotacoes())));
    }

    /** A sequência precisa de um organismo existente e de um código de acesso único. */
    @Override
    protected void validarGravacao(Sequencia sequencia) {
        if (organismos.buscarPorId(sequencia.getOrganismoId()).isEmpty()) {
            throw new ValidacaoException("Não existe organismo com id " + sequencia.getOrganismoId());
        }
        sequencias.buscarPorCodigoAcesso(sequencia.getCodigoAcesso())
                .filter(existente -> !existente.getId().equals(sequencia.getId()))
                .ifPresent(existente -> {
                    throw new ConflitoException("Já existe uma sequência com o código de acesso '"
                            + existente.getCodigoAcesso() + "'");
                });
    }

    /** Retira a sequência das listas dos estudos antes de excluí-la. */
    @Override
    protected void removerDependencias(String id) {
        vinculos.removerSequenciaDeTodos(id);
    }

    private static List<Anotacao> converter(List<AnotacaoRequest> anotacoes) {
        if (anotacoes == null) {
            return List.of();
        }
        return anotacoes.stream()
                .map(SequenciaService::converter)
                .toList();
    }

    private static Anotacao converter(AnotacaoRequest dados) {
        Validador.obrigatorio(dados, "anotacoes");
        return new Anotacao(
                dados.nome(),
                Validador.obrigatorio(dados.inicio(), "anotacoes.inicio"),
                Validador.obrigatorio(dados.fim(), "anotacoes.fim"),
                dados.descricao());
    }
}
