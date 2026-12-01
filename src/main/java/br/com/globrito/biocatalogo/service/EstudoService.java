package br.com.globrito.biocatalogo.service;

import br.com.globrito.biocatalogo.dto.EstudoRequest;
import br.com.globrito.biocatalogo.model.Estudo;
import br.com.globrito.biocatalogo.repository.EstudoRepository;

public class EstudoService extends CrudService<Estudo, EstudoRequest> {

    public EstudoService(EstudoRepository estudos) {
        super(estudos, "estudo");
    }

    @Override
    protected Estudo montar(EstudoRequest dados) {
        return new Estudo(
                dados.titulo(),
                dados.descricao(),
                dados.pesquisadorResponsavel(),
                dados.dataInicio());
    }
}
