package br.com.globrito.biocatalogo.repository.mongo;

import br.com.globrito.biocatalogo.database.BancoDeDados;
import br.com.globrito.biocatalogo.database.MongoExecutor;
import br.com.globrito.biocatalogo.repository.VinculoRepository;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.List;

/** O relacionamento N..N é uma lista de referências dentro de cada estudo. */
public class MongoVinculoRepository implements VinculoRepository {

    private static final String CAMPO = "sequenciaIds";

    private final MongoCollection<Document> estudos;

    public MongoVinculoRepository(BancoDeDados banco) {
        this.estudos = banco.colecao(BancoDeDados.ESTUDOS);
    }

    @Override
    public void vincular(String estudoId, String sequenciaId) {
        // $addToSet só acrescenta o valor se ele ainda não estiver na lista
        MongoExecutor.executar(() -> estudos.updateOne(
                Filters.eq("_id", new ObjectId(estudoId)),
                Updates.addToSet(CAMPO, new ObjectId(sequenciaId))));
    }

    @Override
    public boolean desvincular(String estudoId, String sequenciaId) {
        ObjectId sequencia = new ObjectId(sequenciaId);
        // O filtro só encontra o estudo se o vínculo existir
        return MongoExecutor.executar(() -> estudos.updateOne(
                Filters.and(Filters.eq("_id", new ObjectId(estudoId)), Filters.eq(CAMPO, sequencia)),
                Updates.pull(CAMPO, sequencia))).getMatchedCount() > 0;
    }

    @Override
    public List<String> listarSequenciaIds(String estudoId) {
        Document estudo = MongoExecutor.executar(() -> estudos
                .find(Filters.eq("_id", new ObjectId(estudoId)))
                .projection(Projections.include(CAMPO))
                .first());
        if (estudo == null) {
            return List.of();
        }
        return estudo.getList(CAMPO, ObjectId.class, List.of()).stream()
                .map(ObjectId::toHexString)
                .toList();
    }

    @Override
    public void removerSequenciaDeTodos(String sequenciaId) {
        ObjectId sequencia = new ObjectId(sequenciaId);
        MongoExecutor.executar(() -> estudos.updateMany(
                Filters.eq(CAMPO, sequencia),
                Updates.pull(CAMPO, sequencia)));
    }
}
