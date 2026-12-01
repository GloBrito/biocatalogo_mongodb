package br.com.globrito.biocatalogo.service;

import br.com.globrito.biocatalogo.dto.OrganismoRequest;
import br.com.globrito.biocatalogo.exception.ConflitoException;
import br.com.globrito.biocatalogo.model.GrupoTaxonomico;
import br.com.globrito.biocatalogo.model.Organismo;
import br.com.globrito.biocatalogo.model.Validador;
import br.com.globrito.biocatalogo.repository.OrganismoRepository;
import br.com.globrito.biocatalogo.repository.SequenciaRepository;

public class OrganismoService extends CrudService<Organismo, OrganismoRequest> {

    private final OrganismoRepository organismos;
    private final SequenciaRepository sequencias;

    public OrganismoService(OrganismoRepository organismos, SequenciaRepository sequencias) {
        super(organismos, "organismo");
        this.organismos = organismos;
        this.sequencias = sequencias;
    }

    @Override
    protected Organismo montar(OrganismoRequest dados) {
        return new Organismo(
                dados.nomeCientifico(),
                dados.nomeComum(),
                Validador.valorDeEnum(GrupoTaxonomico.class, dados.grupo(), "grupo"));
    }

    /** O nome científico não pode se repetir. */
    @Override
    protected void validarGravacao(Organismo organismo) {
        organismos.buscarPorNomeCientifico(organismo.getNomeCientifico())
                .filter(existente -> !existente.getId().equals(organismo.getId()))
                .ifPresent(existente -> {
                    throw new ConflitoException("Já existe um organismo com o nome científico '"
                            + existente.getNomeCientifico() + "'");
                });
    }

    /** Um organismo com sequências não pode ser removido. */
    @Override
    protected void validarRemocao(String id) {
        if (sequencias.existeDoOrganismo(id)) {
            throw new ConflitoException("O organismo possui sequências cadastradas e não pode ser removido");
        }
    }
}
