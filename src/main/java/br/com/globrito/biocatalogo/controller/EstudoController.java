package br.com.globrito.biocatalogo.controller;

import br.com.globrito.biocatalogo.dto.EstudoRequest;
import br.com.globrito.biocatalogo.dto.EstudoResponse;
import br.com.globrito.biocatalogo.model.Estudo;
import br.com.globrito.biocatalogo.service.EstudoService;

public class EstudoController extends CrudController<Estudo, EstudoRequest> {

    public EstudoController(EstudoService estudoService) {
        super("/estudos", estudoService, EstudoRequest.class);
    }

    @Override
    protected Object paraResposta(Estudo estudo) {
        return EstudoResponse.de(estudo);
    }
}
