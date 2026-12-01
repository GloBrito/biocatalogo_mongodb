package br.com.globrito.biocatalogo.repository.mongo;

import br.com.globrito.biocatalogo.database.BancoDeDados;
import br.com.globrito.biocatalogo.model.GrupoTaxonomico;
import br.com.globrito.biocatalogo.model.Organismo;
import br.com.globrito.biocatalogo.repository.OrganismoRepository;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.util.Optional;

public class MongoOrganismoRepository extends MongoCrudRepository<Organismo> implements OrganismoRepository {

    public MongoOrganismoRepository(BancoDeDados banco) {
        super(banco.colecao(BancoDeDados.ORGANISMOS));
    }

    @Override
    public Optional<Organismo> buscarPorNomeCientifico(String nomeCientifico) {
        return buscarUm(Filters.eq("nomeCientificoChave", chaveDeBusca(nomeCientifico)));
    }

    @Override
    protected Document paraDocumento(Organismo organismo) {
        return new Document("nomeCientifico", organismo.getNomeCientifico())
                .append("nomeCientificoChave", chaveDeBusca(organismo.getNomeCientifico()))
                .append("nomeComum", organismo.getNomeComum())
                .append("grupo", organismo.getGrupo().name());
    }

    @Override
    protected Organismo paraEntidade(Document documento) {
        return new Organismo(
                documento.getString("nomeCientifico"),
                documento.getString("nomeComum"),
                GrupoTaxonomico.valueOf(documento.getString("grupo")));
    }
}
