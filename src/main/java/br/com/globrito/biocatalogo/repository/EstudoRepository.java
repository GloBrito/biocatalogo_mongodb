package br.com.globrito.biocatalogo.repository;

import br.com.globrito.biocatalogo.model.Estudo;

import java.util.List;

public interface EstudoRepository extends CrudRepository<Estudo> {

    List<Estudo> listarPorSequencia(String sequenciaId);
}
