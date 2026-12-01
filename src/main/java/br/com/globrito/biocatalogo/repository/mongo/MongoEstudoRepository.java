package br.com.globrito.biocatalogo.repository.mongo;

import br.com.globrito.biocatalogo.database.BancoDeDados;
import br.com.globrito.biocatalogo.model.Estudo;
import br.com.globrito.biocatalogo.repository.EstudoRepository;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

public class MongoEstudoRepository extends MongoCrudRepository<Estudo> implements EstudoRepository {

    public MongoEstudoRepository(BancoDeDados banco) {
        super(banco.colecao(BancoDeDados.ESTUDOS));
    }

    /** Filtrar um campo de lista encontra os documentos cuja lista contém o valor. */
    @Override
    public List<Estudo> listarPorSequencia(String sequenciaId) {
        return buscarTodos(Filters.eq("sequenciaIds", new ObjectId(sequenciaId)));
    }

    @Override
    protected Document paraDocumento(Estudo estudo) {
        return new Document("titulo", estudo.getTitulo())
                .append("descricao", estudo.getDescricao())
                .append("pesquisadorResponsavel", estudo.getPesquisadorResponsavel())
                // Gravada como data do BSON, à meia-noite no fuso UTC
                .append("dataInicio", estudo.getDataInicio());
    }

    @Override
    protected Estudo paraEntidade(Document documento) {
        LocalDate dataInicio = documento.getDate("dataInicio").toInstant()
                .atOffset(ZoneOffset.UTC)
                .toLocalDate();
        return new Estudo(
                documento.getString("titulo"),
                documento.getString("descricao"),
                documento.getString("pesquisadorResponsavel"),
                dataInicio);
    }

    /** Todo estudo começa sem sequências vinculadas. */
    @Override
    protected Document camposIniciais() {
        return new Document("sequenciaIds", List.of());
    }
}
