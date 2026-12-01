package br.com.globrito.biocatalogo.controller;

import br.com.globrito.biocatalogo.http.Router;

/** Todo controlador sabe registrar as próprias rotas. */
public interface Controller {

    void registrarRotas(Router router);
}
