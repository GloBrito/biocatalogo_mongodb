package br.com.globrito.biocatalogo.controller;

import br.com.globrito.biocatalogo.dto.OrganismoRequest;
import br.com.globrito.biocatalogo.dto.OrganismoResponse;
import br.com.globrito.biocatalogo.dto.SequenciaResponse;
import br.com.globrito.biocatalogo.http.Requisicao;
import br.com.globrito.biocatalogo.http.Resposta;
import br.com.globrito.biocatalogo.http.Router;
import br.com.globrito.biocatalogo.model.Organismo;
import br.com.globrito.biocatalogo.service.OrganismoService;
import br.com.globrito.biocatalogo.service.SequenciaService;

public class OrganismoController extends CrudController<Organismo, OrganismoRequest> {

    private final SequenciaService sequenciaService;

    public OrganismoController(OrganismoService organismoService, SequenciaService sequenciaService) {
        super("/organismos", organismoService, OrganismoRequest.class);
        this.sequenciaService = sequenciaService;
    }

    /** Além do CRUD, navega pelo relacionamento 1..N. */
    @Override
    public void registrarRotas(Router router) {
        super.registrarRotas(router);
        router.get("/organismos/{id}/sequencias", this::listarSequencias);
    }

    @Override
    protected Object paraResposta(Organismo organismo) {
        return OrganismoResponse.de(organismo);
    }

    private Resposta listarSequencias(Requisicao requisicao) {
        return Resposta.ok(sequenciaService.listarPorOrganismo(requisicao.parametroId("id")).stream()
                .map(SequenciaResponse::de)
                .toList());
    }
}
