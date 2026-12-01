package br.com.globrito.biocatalogo.repository;

import br.com.globrito.biocatalogo.model.EntidadeBase;

import java.util.List;
import java.util.Optional;

/** Contrato de persistência comum a todas as entidades. */
public interface CrudRepository<T extends EntidadeBase> {

    T salvar(T entidade);

    Optional<T> buscarPorId(String id);

    List<T> listar();

    void atualizar(T entidade);

    void remover(String id);
}
