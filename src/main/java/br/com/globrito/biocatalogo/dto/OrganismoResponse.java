package br.com.globrito.biocatalogo.dto;

import br.com.globrito.biocatalogo.model.GrupoTaxonomico;
import br.com.globrito.biocatalogo.model.Organismo;

/** Representação de um organismo devolvida pela API. */
public record OrganismoResponse(String id, String nomeCientifico, String nomeComum, GrupoTaxonomico grupo) {

    public static OrganismoResponse de(Organismo organismo) {
        return new OrganismoResponse(
                organismo.getId(),
                organismo.getNomeCientifico(),
                organismo.getNomeComum(),
                organismo.getGrupo());
    }
}
