package br.com.globrito.biocatalogo.model;

import br.com.globrito.biocatalogo.exception.ValidacaoException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Sequência biológica genérica. As subclasses representam cada tipo de molécula. */
public abstract class Sequencia extends EntidadeBase {

    private static final int TAMANHO_MAXIMO = 100_000;
    private static final int MAXIMO_DE_ATRIBUTOS = 20;
    private static final int MAXIMO_DE_ANOTACOES = 100;
    /** Sem "." e "$", que têm significado especial nos nomes de campos do MongoDB. */
    private static final Pattern NOME_DE_ATRIBUTO = Pattern.compile("[\\p{L}\\p{N} _-]{1,50}");

    private final TipoSequencia tipo;
    private final String codigoAcesso;
    private final String descricao;
    private final String residuos;
    private final String organismoId;
    private final Map<String, String> atributos;
    private final List<Anotacao> anotacoes;

    protected Sequencia(TipoSequencia tipo, DadosSequencia dados) {
        this.tipo = tipo;
        this.codigoAcesso = Validador.textoObrigatorio(dados.codigoAcesso(), "codigoAcesso", 50);
        this.descricao = Validador.textoOpcional(dados.descricao(), "descricao", 500);
        this.residuos = normalizar(dados.residuos(), tipo);
        this.organismoId = Validador.textoObrigatorio(dados.organismoId(), "organismoId", 24)
                .toLowerCase(Locale.ROOT);
        this.atributos = validarAtributos(dados.atributos());
        this.anotacoes = validarAnotacoes(dados.anotacoes(), residuos.length());
    }

    /**
     * Métricas calculadas a partir dos resíduos. Cada subclasse acrescenta
     * as que fazem sentido para a sua molécula.
     */
    public Map<String, Object> calcularMetricas() {
        Map<String, Object> metricas = new LinkedHashMap<>();
        metricas.put("comprimento", residuos.length());
        return metricas;
    }

    protected static double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    /** Remove espaços e quebras de linha, converte para maiúsculas e confere o alfabeto. */
    private static String normalizar(String residuos, TipoSequencia tipo) {
        String semEspacos = residuos == null ? null : residuos.replaceAll("\\s", "");
        String texto = Validador.textoObrigatorio(semEspacos, "residuos", TAMANHO_MAXIMO)
                .toUpperCase(Locale.ROOT);
        for (int posicao = 0; posicao < texto.length(); posicao++) {
            char simbolo = texto.charAt(posicao);
            if (!tipo.aceita(simbolo)) {
                throw new ValidacaoException("Símbolo '" + simbolo + "' inválido na posição "
                        + (posicao + 1) + " para " + tipo + ". Símbolos aceitos: " + tipo.getAlfabeto());
            }
        }
        return texto;
    }

    /** Atributos livres: cada sequência pode ter os seus, sem alterar nenhum esquema. */
    private static Map<String, String> validarAtributos(Map<String, String> informados) {
        if (informados == null) {
            return Map.of();
        }
        if (informados.size() > MAXIMO_DE_ATRIBUTOS) {
            throw new ValidacaoException("Uma sequência aceita no máximo " + MAXIMO_DE_ATRIBUTOS + " atributos");
        }
        Map<String, String> validados = new LinkedHashMap<>();
        informados.forEach((nome, valor) -> {
            String chave = nome.strip();
            if (!NOME_DE_ATRIBUTO.matcher(chave).matches()) {
                throw new ValidacaoException("Nome de atributo inválido: '" + nome
                        + "'. Use até 50 letras, números, espaços, hífens ou sublinhados");
            }
            validados.put(chave, Validador.textoObrigatorio(valor, "atributos." + chave, 200));
        });
        return Collections.unmodifiableMap(validados);
    }

    private static List<Anotacao> validarAnotacoes(List<Anotacao> informadas, int comprimento) {
        if (informadas == null) {
            return List.of();
        }
        if (informadas.size() > MAXIMO_DE_ANOTACOES) {
            throw new ValidacaoException("Uma sequência aceita no máximo " + MAXIMO_DE_ANOTACOES + " anotações");
        }
        for (Anotacao anotacao : informadas) {
            Validador.obrigatorio(anotacao, "anotacoes");
            if (anotacao.fim() > comprimento) {
                throw new ValidacaoException("Anotação '" + anotacao.nome() + "' termina na posição "
                        + anotacao.fim() + ", mas a sequência tem " + comprimento + " símbolos");
            }
        }
        return List.copyOf(informadas);
    }

    public TipoSequencia getTipo() {
        return tipo;
    }

    public String getCodigoAcesso() {
        return codigoAcesso;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getResiduos() {
        return residuos;
    }

    public String getOrganismoId() {
        return organismoId;
    }

    public Map<String, String> getAtributos() {
        return atributos;
    }

    public List<Anotacao> getAnotacoes() {
        return anotacoes;
    }
}
