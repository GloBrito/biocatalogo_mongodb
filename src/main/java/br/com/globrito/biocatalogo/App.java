package br.com.globrito.biocatalogo;

import br.com.globrito.biocatalogo.config.ConfiguracaoApp;
import br.com.globrito.biocatalogo.controller.Controller;
import br.com.globrito.biocatalogo.controller.EstatisticaController;
import br.com.globrito.biocatalogo.controller.EstudoController;
import br.com.globrito.biocatalogo.controller.OrganismoController;
import br.com.globrito.biocatalogo.controller.PaginaController;
import br.com.globrito.biocatalogo.controller.SequenciaController;
import br.com.globrito.biocatalogo.controller.VinculoController;
import br.com.globrito.biocatalogo.database.BancoDeDados;
import br.com.globrito.biocatalogo.exception.PersistenciaException;
import br.com.globrito.biocatalogo.http.ApiServer;
import br.com.globrito.biocatalogo.http.JsonMapper;
import br.com.globrito.biocatalogo.http.Router;
import br.com.globrito.biocatalogo.repository.EstatisticaRepository;
import br.com.globrito.biocatalogo.repository.EstudoRepository;
import br.com.globrito.biocatalogo.repository.OrganismoRepository;
import br.com.globrito.biocatalogo.repository.SequenciaRepository;
import br.com.globrito.biocatalogo.repository.VinculoRepository;
import br.com.globrito.biocatalogo.repository.mongo.MongoEstatisticaRepository;
import br.com.globrito.biocatalogo.repository.mongo.MongoEstudoRepository;
import br.com.globrito.biocatalogo.repository.mongo.MongoOrganismoRepository;
import br.com.globrito.biocatalogo.repository.mongo.MongoSequenciaRepository;
import br.com.globrito.biocatalogo.repository.mongo.MongoVinculoRepository;
import br.com.globrito.biocatalogo.service.EstatisticaService;
import br.com.globrito.biocatalogo.service.EstudoService;
import br.com.globrito.biocatalogo.service.OrganismoService;
import br.com.globrito.biocatalogo.service.SequenciaService;
import br.com.globrito.biocatalogo.service.VinculoService;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Ponto de entrada: cria os objetos, injeta as dependências e inicia o servidor. */
public final class App {

    private static final Logger LOG = Logger.getLogger(App.class.getName());

    private App() {
    }

    public static void main(String[] args) throws IOException {
        ConfiguracaoApp configuracao = ConfiguracaoApp.doAmbiente();
        BancoDeDados banco;
        try {
            banco = BancoDeDados.conectar(configuracao.uriMongo(), configuracao.nomeBanco());
        } catch (PersistenciaException erro) {
            LOG.log(Level.SEVERE, erro.getMessage(), erro);
            System.exit(1);
            return;
        }

        OrganismoRepository organismos = new MongoOrganismoRepository(banco);
        SequenciaRepository sequencias = new MongoSequenciaRepository(banco);
        EstudoRepository estudos = new MongoEstudoRepository(banco);
        VinculoRepository vinculos = new MongoVinculoRepository(banco);
        EstatisticaRepository estatisticas = new MongoEstatisticaRepository(banco);

        OrganismoService organismoService = new OrganismoService(organismos, sequencias);
        SequenciaService sequenciaService = new SequenciaService(sequencias, organismos, vinculos);
        EstudoService estudoService = new EstudoService(estudos);
        VinculoService vinculoService =
                new VinculoService(estudoService, sequenciaService, estudos, sequencias, vinculos);

        Router router = new Router(new JsonMapper());
        List<Controller> controladores = List.of(
                new PaginaController(),
                new OrganismoController(organismoService, sequenciaService),
                new SequenciaController(sequenciaService),
                new EstudoController(estudoService),
                new VinculoController(vinculoService),
                new EstatisticaController(new EstatisticaService(estatisticas)));
        controladores.forEach(controlador -> controlador.registrarRotas(router));

        ApiServer servidor = new ApiServer(configuracao.porta(), router);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            servidor.parar();
            banco.close();
        }));
        servidor.iniciar();

        // A URI de conexão não é registrada, pois pode conter senha
        LOG.info(() -> "Aplicação disponível em http://localhost:" + servidor.getPorta());
        LOG.info(() -> "Banco de dados MongoDB: " + configuracao.nomeBanco());
    }
}
