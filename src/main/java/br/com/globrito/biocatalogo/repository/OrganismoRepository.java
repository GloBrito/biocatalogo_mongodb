package br.com.globrito.biocatalogo.repository;

import br.com.globrito.biocatalogo.model.Organismo;

import java.util.Optional;

public interface OrganismoRepository extends CrudRepository<Organismo> {

    Optional<Organismo> buscarPorNomeCientifico(String nomeCientifico);
}
