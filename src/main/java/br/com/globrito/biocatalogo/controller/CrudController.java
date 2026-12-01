package br.com.globrito.biocatalogo.controller;

import br.com.globrito.biocatalogo.http.Requisicao;
import br.com.globrito.biocatalogo.http.Resposta;
import br.com.globrito.biocatalogo.http.Router;
import br.com.globrito.biocatalogo.model.EntidadeBase;
import br.com.globrito.biocatalogo.service.CrudService;

/** Expõe as cinco rotas de um CRUD para qualquer entidade. */
public abstract class CrudController<T extends EntidadeBase, R> implements Controller {

    private final String caminhoBase;
    private final CrudService<T, R> servico;
    private final Class<R> tipoDoCorpo;

    protected CrudController(String caminhoBase, CrudService<T, R> servico, Class<R> tipoDoCorpo) {
        this.caminhoBase = caminhoBase;
        this.servico = servico;
        this.tipoDoCorpo = tipoDoCorpo;
    }

    @Override
    public void registrarRotas(Router router) {
        String caminhoDoItem = caminhoBase + "/{id}";
        router.get(caminhoBase, this::listar);
        router.get(caminhoDoItem, this::buscar);
        router.post(caminhoBase, this::criar);
        router.put(caminhoDoItem, this::atualizar);
        router.delete(caminhoDoItem, this::remover);
    }

    /** Converte a entidade na representação devolvida ao cliente. */
    protected abstract Object paraResposta(T entidade);

    private Resposta listar(Requisicao requisicao) {
        return Resposta.ok(servico.listar().stream().map(this::paraResposta).toList());
    }

    private Resposta buscar(Requisicao requisicao) {
        T entidade = servico.buscarPorId(requisicao.parametroId("id"));
        return Resposta.ok(paraResposta(entidade));
    }

    private Resposta criar(Requisicao requisicao) {
        T criada = servico.criar(requisicao.corpoComo(tipoDoCorpo));
        return Resposta.criado(caminhoBase + "/" + criada.getId(), paraResposta(criada));
    }

    private Resposta atualizar(Requisicao requisicao) {
        String id = requisicao.parametroId("id");
        T atualizada = servico.atualizar(id, requisicao.corpoComo(tipoDoCorpo));
        return Resposta.ok(paraResposta(atualizada));
    }

    private Resposta remover(Requisicao requisicao) {
        servico.remover(requisicao.parametroId("id"));
        return Resposta.semConteudo();
    }
}
