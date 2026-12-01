package br.com.globrito.biocatalogo.http;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/** Servidor HTTP incluído no próprio JDK. */
public class ApiServer {

    private final HttpServer servidor;

    public ApiServer(int porta, HttpHandler tratador) throws IOException {
        // Aceita apenas conexões da própria máquina, pois a API não tem autenticação
        InetSocketAddress endereco = new InetSocketAddress(InetAddress.getLoopbackAddress(), porta);
        this.servidor = HttpServer.create(endereco, 0);
        this.servidor.createContext("/", tratador);
        this.servidor.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
    }

    public void iniciar() {
        servidor.start();
    }

    public void parar() {
        servidor.stop(0);
    }

    public int getPorta() {
        return servidor.getAddress().getPort();
    }
}
