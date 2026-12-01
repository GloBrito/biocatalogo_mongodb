package br.com.globrito.biocatalogo.controller;

import br.com.globrito.biocatalogo.http.Resposta;
import br.com.globrito.biocatalogo.http.Router;
import br.com.globrito.biocatalogo.service.EstatisticaService;

public class EstatisticaController implements Controller {

    private final EstatisticaService estatisticaService;

    public EstatisticaController(EstatisticaService estatisticaService) {
        this.estatisticaService = estatisticaService;
    }

    @Override
    public void registrarRotas(Router router) {
        router.get("/estatisticas", requisicao -> Resposta.ok(estatisticaService.resumir()));
    }
}
