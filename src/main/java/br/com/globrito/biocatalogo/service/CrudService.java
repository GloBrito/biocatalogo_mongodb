package br.com.globrito.biocatalogo.service;

import br.com.globrito.biocatalogo.exception.RecursoNaoEncontradoException;
import br.com.globrito.biocatalogo.model.EntidadeBase;
import br.com.globrito.biocatalogo.repository.CrudRepository;

import java.util.List;

/**
 * Fluxo de negócio comum do CRUD. As subclasses definem como montar a entidade
 * e, quando necessário, acrescentam regras antes de gravar ou remover.
 *
 * @param <T> entidade manipulada
 * @param <R> dados recebidos para criação e atualização
 */
public abstract class CrudService<T extends EntidadeBase, R> {

    private final CrudRepository<T> repositorio;
    private final String nomeDoRecurso;

    protected CrudService(CrudRepository<T> repositorio, String nomeDoRecurso) {
        this.repositorio = repositorio;
        this.nomeDoRecurso = nomeDoRecurso;
    }

    public List<T> listar() {
        return repositorio.listar();
    }

    public T buscarPorId(String id) {
        return repositorio.buscarPorId(id).orElseThrow(() -> new RecursoNaoEncontradoException(
                "Não existe " + nomeDoRecurso + " com id " + id));
    }

    public T criar(R dados) {
        T entidade = montar(dados);
        validarGravacao(entidade);
        return repositorio.salvar(entidade);
    }

    /** Substitui todos os campos editáveis do registro existente. */
    public T atualizar(String id, R dados) {
        buscarPorId(id);
        T entidade = montar(dados);
        entidade.setId(id);
        validarGravacao(entidade);
        repositorio.atualizar(entidade);
        return entidade;
    }

    public void remover(String id) {
        buscarPorId(id);
        validarRemocao(id);
        removerDependencias(id);
        repositorio.remover(id);
    }

    protected abstract T montar(R dados);

    /** Por padrão não há regras adicionais. */
    protected void validarGravacao(T entidade) {
    }

    /** Por padrão não há regras adicionais. */
    protected void validarRemocao(String id) {
    }

    /**
     * O MongoDB não tem exclusão em cascata: quem tiver referências para o
     * registro deve removê-las aqui.
     */
    protected void removerDependencias(String id) {
    }
}
