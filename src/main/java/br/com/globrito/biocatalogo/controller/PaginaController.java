package br.com.globrito.biocatalogo.controller;

import br.com.globrito.biocatalogo.http.Resposta;
import br.com.globrito.biocatalogo.http.Router;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Objects;

/** Entrega os arquivos da interface web, guardados em {@code resources/web}. */
public class PaginaController implements Controller {

    @Override
    public void registrarRotas(Router router) {
        router.get("/", requisicao -> arquivo("index.html", "text/html; charset=utf-8"));
        router.get("/app.js", requisicao -> arquivo("app.js", "text/javascript; charset=utf-8"));
        router.get("/estilos.css", requisicao -> arquivo("estilos.css", "text/css; charset=utf-8"));
    }

    private Resposta arquivo(String nome, String tipoDeConteudo) {
        try (InputStream entrada = Objects.requireNonNull(
                PaginaController.class.getResourceAsStream("/web/" + nome), "Arquivo ausente: " + nome)) {
            return Resposta.arquivo(entrada.readAllBytes(), tipoDeConteudo);
        } catch (IOException erro) {
            throw new UncheckedIOException(erro);
        }
    }
}
