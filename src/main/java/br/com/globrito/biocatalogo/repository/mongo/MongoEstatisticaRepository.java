package br.com.globrito.biocatalogo.repository.mongo;

import br.com.globrito.biocatalogo.database.BancoDeDados;
import br.com.globrito.biocatalogo.database.MongoExecutor;
import br.com.globrito.biocatalogo.model.Contagem;
import br.com.globrito.biocatalogo.repository.EstatisticaRepository;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Resumos calculados com o pipeline de agregação do MongoDB. */
public class MongoEstatisticaRepository implements EstatisticaRepository {

    private final MongoCollection<Document> sequencias;

    public MongoEstatisticaRepository(BancoDeDados banco) {
        this.sequencias = banco.colecao(BancoDeDados.SEQUENCIAS);
    }

    @Override
    public List<Contagem> contarSequenciasPorTipo() {
        List<Bson> etapas = List.of(
                Aggregates.group("$tipo", Accumulators.sum("total", 1)),
                Aggregates.sort(Sorts.ascending("_id")));
        return agregar(etapas, documento -> documento.getString("_id"));
    }

    @Override
    public List<Contagem> contarSequenciasPorOrganismo() {
        List<Bson> etapas = List.of(
                Aggregates.group("$organismoId", Accumulators.sum("total", 1)),
                // $lookup é a junção do MongoDB: busca o organismo referenciado
                Aggregates.lookup(BancoDeDados.ORGANISMOS, "_id", "_id", "organismo"),
                Aggregates.unwind("$organismo"),
                Aggregates.sort(Sorts.orderBy(Sorts.descending("total"), Sorts.ascending("_id"))));
        return agregar(etapas,
                documento -> documento.get("organismo", Document.class).getString("nomeCientifico"));
    }

    private List<Contagem> agregar(List<Bson> etapas, Function<Document, String> nome) {
        List<Document> resultados = MongoExecutor.executar(
                () -> sequencias.aggregate(etapas).into(new ArrayList<>()));
        return resultados.stream()
                .map(documento -> new Contagem(
                        nome.apply(documento),
                        documento.get("total", Number.class).longValue()))
                .toList();
    }
}
