package br.com.globrito.biocatalogo.repository.mongo;

import br.com.globrito.biocatalogo.database.BancoDeDados;
import br.com.globrito.biocatalogo.database.MongoExecutor;
import br.com.globrito.biocatalogo.model.Anotacao;
import br.com.globrito.biocatalogo.model.DadosSequencia;
import br.com.globrito.biocatalogo.model.Sequencia;
import br.com.globrito.biocatalogo.model.SequenciaFactory;
import br.com.globrito.biocatalogo.model.TipoSequencia;
import br.com.globrito.biocatalogo.repository.SequenciaRepository;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MongoSequenciaRepository extends MongoCrudRepository<Sequencia> implements SequenciaRepository {

    public MongoSequenciaRepository(BancoDeDados banco) {
        super(banco.colecao(BancoDeDados.SEQUENCIAS));
    }

    @Override
    public Optional<Sequencia> buscarPorCodigoAcesso(String codigoAcesso) {
        return buscarUm(Filters.eq("codigoAcessoChave", chaveDeBusca(codigoAcesso)));
    }

    @Override
    public List<Sequencia> listarPorOrganismo(String organismoId) {
        return buscarTodos(Filters.eq("organismoId", new ObjectId(organismoId)));
    }

    @Override
    public List<Sequencia> listarPorIds(List<String> ids) {
        return buscarTodos(Filters.in("_id", ids.stream().map(ObjectId::new).toList()));
    }

    @Override
    public boolean existeDoOrganismo(String organismoId) {
        return MongoExecutor.executar(() -> colecao
                .find(Filters.eq("organismoId", new ObjectId(organismoId)))
                .limit(1)
                .first() != null);
    }

    @Override
    protected Document paraDocumento(Sequencia sequencia) {
        Document atributos = new Document();
        atributos.putAll(sequencia.getAtributos());

        return new Document("tipo", sequencia.getTipo().name())
                .append("codigoAcesso", sequencia.getCodigoAcesso())
                .append("codigoAcessoChave", chaveDeBusca(sequencia.getCodigoAcesso()))
                .append("descricao", sequencia.getDescricao())
                .append("residuos", sequencia.getResiduos())
                // Referência ao documento do organismo (relacionamento 1..N)
                .append("organismoId", new ObjectId(sequencia.getOrganismoId()))
                // Subdocumento cujos campos variam de uma sequência para outra
                .append("atributos", atributos)
                // Lista de documentos embutidos
                .append("anotacoes", sequencia.getAnotacoes().stream()
                        .map(MongoSequenciaRepository::paraSubdocumento)
                        .toList());
    }

    @Override
    protected Sequencia paraEntidade(Document documento) {
        Map<String, String> atributos = new LinkedHashMap<>();
        documento.get("atributos", new Document())
                .forEach((nome, valor) -> atributos.put(nome, String.valueOf(valor)));

        List<Anotacao> anotacoes = documento.getList("anotacoes", Document.class, List.of()).stream()
                .map(MongoSequenciaRepository::paraAnotacao)
                .toList();

        return SequenciaFactory.criar(
                TipoSequencia.valueOf(documento.getString("tipo")),
                new DadosSequencia(
                        documento.getString("codigoAcesso"),
                        documento.getString("descricao"),
                        documento.getString("residuos"),
                        documento.getObjectId("organismoId").toHexString(),
                        atributos,
                        anotacoes));
    }

    private static Document paraSubdocumento(Anotacao anotacao) {
        return new Document("nome", anotacao.nome())
                .append("inicio", anotacao.inicio())
                .append("fim", anotacao.fim())
                .append("descricao", anotacao.descricao());
    }

    private static Anotacao paraAnotacao(Document documento) {
        return new Anotacao(
                documento.getString("nome"),
                documento.get("inicio", Number.class).intValue(),
                documento.get("fim", Number.class).intValue(),
                documento.getString("descricao"));
    }
}
