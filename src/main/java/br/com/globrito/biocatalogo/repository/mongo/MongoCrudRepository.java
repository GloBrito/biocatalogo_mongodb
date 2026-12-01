package br.com.globrito.biocatalogo.repository.mongo;

import br.com.globrito.biocatalogo.database.MongoExecutor;
import br.com.globrito.biocatalogo.model.EntidadeBase;
import br.com.globrito.biocatalogo.repository.CrudRepository;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Implementa o CRUD uma única vez. As subclasses informam apenas como converter
 * a entidade em documento e o documento em entidade.
 */
public abstract class MongoCrudRepository<T extends EntidadeBase> implements CrudRepository<T> {

    protected final MongoCollection<Document> colecao;

    protected MongoCrudRepository(MongoCollection<Document> colecao) {
        this.colecao = colecao;
    }

    @Override
    public T salvar(T entidade) {
        ObjectId id = new ObjectId();
        Document documento = new Document("_id", id);
        documento.putAll(paraDocumento(entidade));
        documento.putAll(camposIniciais());
        MongoExecutor.executar(() -> colecao.insertOne(documento));
        entidade.setId(id.toHexString());
        return entidade;
    }

    @Override
    public Optional<T> buscarPorId(String id) {
        return ObjectId.isValid(id) ? buscarUm(porId(id)) : Optional.empty();
    }

    @Override
    public List<T> listar() {
        return buscarTodos(Filters.empty());
    }

    /** O operador $set altera só os campos informados e preserva os demais. */
    @Override
    public void atualizar(T entidade) {
        Document alteracao = new Document("$set", paraDocumento(entidade));
        MongoExecutor.executar(() -> colecao.updateOne(porId(entidade.getId()), alteracao));
    }

    @Override
    public void remover(String id) {
        MongoExecutor.executar(() -> colecao.deleteOne(porId(id)));
    }

    protected Optional<T> buscarUm(Bson filtro) {
        return buscarTodos(filtro).stream().findFirst();
    }

    protected List<T> buscarTodos(Bson filtro) {
        return MongoExecutor.executar(() -> colecao.find(filtro)
                .sort(Sorts.ascending("_id"))
                .map(this::converter)
                .into(new ArrayList<>()));
    }

    protected static Bson porId(String id) {
        return Filters.eq("_id", new ObjectId(id));
    }

    /** Versão em minúsculas usada para impedir valores que diferem apenas na caixa. */
    protected static String chaveDeBusca(String texto) {
        return texto.toLowerCase(Locale.ROOT);
    }

    protected abstract Document paraDocumento(T entidade);

    protected abstract T paraEntidade(Document documento);

    /** Campos gravados apenas na criação. Por padrão não há nenhum. */
    protected Document camposIniciais() {
        return new Document();
    }

    private T converter(Document documento) {
        T entidade = paraEntidade(documento);
        entidade.setId(documento.getObjectId("_id").toHexString());
        return entidade;
    }
}
