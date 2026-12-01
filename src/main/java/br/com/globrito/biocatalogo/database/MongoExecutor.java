package br.com.globrito.biocatalogo.database;

import br.com.globrito.biocatalogo.exception.ConflitoException;
import br.com.globrito.biocatalogo.exception.PersistenciaException;
import com.mongodb.ErrorCategory;
import com.mongodb.MongoException;
import com.mongodb.MongoWriteException;

import java.util.function.Supplier;

/** Executa operações no MongoDB e converte as falhas do driver em exceções da aplicação. */
public final class MongoExecutor {

    private MongoExecutor() {
    }

    public static <T> T executar(Supplier<T> operacao) {
        try {
            return operacao.get();
        } catch (MongoWriteException erro) {
            // Violação de um índice único
            if (erro.getError().getCategory() == ErrorCategory.DUPLICATE_KEY) {
                throw new ConflitoException("Já existe um registro com esse valor, que deve ser único");
            }
            throw new PersistenciaException("Falha ao gravar no banco de dados", erro);
        } catch (MongoException erro) {
            throw new PersistenciaException("Falha ao acessar o banco de dados", erro);
        }
    }
}
