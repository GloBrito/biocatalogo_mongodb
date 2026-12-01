package br.com.globrito.biocatalogo.database;

import br.com.globrito.biocatalogo.exception.PersistenciaException;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import org.bson.Document;

import java.util.concurrent.TimeUnit;

/** Conexão com o MongoDB. Um único cliente é compartilhado por toda a aplicação. */
public final class BancoDeDados implements AutoCloseable {

    public static final String ORGANISMOS = "organismos";
    public static final String SEQUENCIAS = "sequencias";
    public static final String ESTUDOS = "estudos";

    private final MongoClient cliente;
    private final MongoDatabase banco;

    private BancoDeDados(MongoClient cliente, String nomeDoBanco) {
        this.cliente = cliente;
        this.banco = cliente.getDatabase(nomeDoBanco);
    }

    /** Conecta ao servidor e garante que os índices existam. */
    public static BancoDeDados conectar(String uri, String nomeDoBanco) {
        BancoDeDados bancoDeDados = new BancoDeDados(criarCliente(uri), nomeDoBanco);
        try {
            bancoDeDados.criarIndices();
        } catch (MongoException erro) {
            bancoDeDados.close();
            throw new PersistenciaException("Não foi possível preparar o MongoDB. Verifique se o servidor "
                    + "está em execução e se a variável MONGODB_URI está correta", erro);
        }
        return bancoDeDados;
    }

    private static MongoClient criarCliente(String uri) {
        try {
            MongoClientSettings configuracao = MongoClientSettings.builder()
                    // Falha em 5 segundos se não houver servidor (a URI pode definir outro tempo)
                    .applyToClusterSettings(cluster -> cluster.serverSelectionTimeout(5, TimeUnit.SECONDS))
                    .applyConnectionString(new ConnectionString(uri))
                    .build();
            return MongoClients.create(configuracao);
        } catch (IllegalArgumentException | MongoException erro) {
            // A causa não é repassada, pois a mensagem pode repetir trechos da URI, que contém a senha
            throw new PersistenciaException("A variável MONGODB_URI é inválida ou o endereço não foi "
                    + "encontrado. Confira o formato e codifique os caracteres especiais da senha");
        }
    }

    public MongoCollection<Document> colecao(String nome) {
        return banco.getCollection(nome);
    }

    /** As coleções são criadas automaticamente; criar um índice que já existe não tem efeito. */
    private void criarIndices() {
        IndexOptions unico = new IndexOptions().unique(true);
        colecao(ORGANISMOS).createIndex(Indexes.ascending("nomeCientificoChave"), unico);
        colecao(SEQUENCIAS).createIndex(Indexes.ascending("codigoAcessoChave"), unico);
        colecao(SEQUENCIAS).createIndex(Indexes.ascending("organismoId"));
        colecao(ESTUDOS).createIndex(Indexes.ascending("sequenciaIds"));
    }

    @Override
    public void close() {
        cliente.close();
    }
}
