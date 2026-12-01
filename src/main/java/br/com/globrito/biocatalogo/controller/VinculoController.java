package br.com.globrito.biocatalogo.controller;

import br.com.globrito.biocatalogo.dto.EstudoResponse;
import br.com.globrito.biocatalogo.dto.SequenciaResponse;
import br.com.globrito.biocatalogo.http.Requisicao;
import br.com.globrito.biocatalogo.http.Resposta;
import br.com.globrito.biocatalogo.http.Router;
import br.com.globrito.biocatalogo.service.VinculoService;

/** Rotas do relacionamento N..N entre estudos e sequências. */
public class VinculoController implements Controller {

    private final VinculoService vinculoService;

    public VinculoController(VinculoService vinculoService) {
        this.vinculoService = vinculoService;
    }

    @Override
    public void registrarRotas(Router router) {
        router.get("/estudos/{id}/sequencias", this::listarSequencias);
        router.get("/sequencias/{id}/estudos", this::listarEstudos);
        router.put("/estudos/{id}/sequencias/{sequenciaId}", this::vincular);
        router.delete("/estudos/{id}/sequencias/{sequenciaId}", this::desvincular);
    }

    private Resposta listarSequencias(Requisicao requisicao) {
        return Resposta.ok(vinculoService.listarSequenciasDoEstudo(requisicao.parametroId("id")).stream()
                .map(SequenciaResponse::de)
                .toList());
    }

    private Resposta listarEstudos(Requisicao requisicao) {
        return Resposta.ok(vinculoService.listarEstudosDaSequencia(requisicao.parametroId("id")).stream()
                .map(EstudoResponse::de)
                .toList());
    }

    private Resposta vincular(Requisicao requisicao) {
        vinculoService.vincular(requisicao.parametroId("id"), requisicao.parametroId("sequenciaId"));
        return Resposta.semConteudo();
    }

    private Resposta desvincular(Requisicao requisicao) {
        vinculoService.desvincular(requisicao.parametroId("id"), requisicao.parametroId("sequenciaId"));
        return Resposta.semConteudo();
    }
}
