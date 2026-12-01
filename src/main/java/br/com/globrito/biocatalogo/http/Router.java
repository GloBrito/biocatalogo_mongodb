package br.com.globrito.biocatalogo.http;

import br.com.globrito.biocatalogo.exception.AplicacaoException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Encaminha cada requisição à rota correspondente e converte erros em respostas JSON. */
public class Router implements HttpHandler {

    private static final Logger LOG = Logger.getLogger(Router.class.getName());

    private final List<Rota> rotas = new ArrayList<>();
    private final JsonMapper json;

    public Router(JsonMapper json) {
        this.json = json;
    }

    public void get(String caminho, RotaHandler tratador) {
        rotas.add(Rota.de("GET", caminho, tratador));
    }

    public void post(String caminho, RotaHandler tratador) {
        rotas.add(Rota.de("POST", caminho, tratador));
    }

    public void put(String caminho, RotaHandler tratador) {
        rotas.add(Rota.de("PUT", caminho, tratador));
    }

    public void delete(String caminho, RotaHandler tratador) {
        rotas.add(Rota.de("DELETE", caminho, tratador));
    }

    @Override
    public void handle(HttpExchange troca) throws IOException {
        try {
            enviar(troca, processar(troca));
        } finally {
            troca.close();
        }
    }

    private Resposta processar(HttpExchange troca) {
        try {
            return despachar(troca);
        } catch (AplicacaoException erro) {
            if (erro.getStatusHttp() >= 500) {
                LOG.log(Level.SEVERE, erro.getMessage(), erro);
            }
            return Resposta.erro(erro.getStatusHttp(), erro.getMensagemPublica());
        } catch (IOException | RuntimeException erro) {
            LOG.log(Level.SEVERE, "Erro inesperado", erro);
            return Resposta.erro(500, "Erro interno do servidor");
        }
    }

    private Resposta despachar(HttpExchange troca) throws IOException {
        String metodo = troca.getRequestMethod();
        String caminho = troca.getRequestURI().getPath();
        Set<String> metodosPermitidos = new TreeSet<>();

        for (Rota rota : rotas) {
            Optional<Map<String, String>> parametros = rota.casar(caminho);
            if (parametros.isEmpty()) {
                continue;
            }
            if (rota.metodo().equals(metodo)) {
                String corpo = new String(troca.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                return rota.tratador().tratar(new Requisicao(parametros.get(), corpo, json));
            }
            metodosPermitidos.add(rota.metodo());
        }

        if (metodosPermitidos.isEmpty()) {
            return Resposta.erro(404, "Rota não encontrada: " + caminho);
        }
        return Resposta.erro(405, "Método " + metodo + " não permitido nesta rota")
                .comCabecalho("Allow", String.join(", ", metodosPermitidos));
    }

    private void enviar(HttpExchange troca, Resposta resposta) throws IOException {
        resposta.cabecalhos().forEach(troca.getResponseHeaders()::set);
        if (resposta.corpo() == null || "HEAD".equals(troca.getRequestMethod())) {
            troca.sendResponseHeaders(resposta.status(), -1);
            return;
        }
        byte[] conteudo;
        if (resposta.corpo() instanceof byte[] arquivo) {
            conteudo = arquivo;
        } else {
            conteudo = json.paraJson(resposta.corpo()).getBytes(StandardCharsets.UTF_8);
            troca.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        }
        troca.sendResponseHeaders(resposta.status(), conteudo.length);
        troca.getResponseBody().write(conteudo);
    }
}
