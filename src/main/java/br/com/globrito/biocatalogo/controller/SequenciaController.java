package br.com.globrito.biocatalogo.controller;

import br.com.globrito.biocatalogo.dto.SequenciaRequest;
import br.com.globrito.biocatalogo.dto.SequenciaResponse;
import br.com.globrito.biocatalogo.model.Sequencia;
import br.com.globrito.biocatalogo.service.SequenciaService;

public class SequenciaController extends CrudController<Sequencia, SequenciaRequest> {

    public SequenciaController(SequenciaService sequenciaService) {
        super("/sequencias", sequenciaService, SequenciaRequest.class);
    }

    @Override
    protected Object paraResposta(Sequencia sequencia) {
        return SequenciaResponse.de(sequencia);
    }
}
