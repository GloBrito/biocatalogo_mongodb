package br.com.globrito.biocatalogo.config;

/** Configurações lidas das variáveis de ambiente, com valores padrão. */
public record ConfiguracaoApp(int porta, String uriMongo, String nomeBanco) {

    private static final String PORTA_PADRAO = "8080";
    private static final String URI_PADRAO = "mongodb://localhost:27017";
    private static final String BANCO_PADRAO = "biocatalogo";

    public static ConfiguracaoApp doAmbiente() {
        String porta = ler("APP_PORT", PORTA_PADRAO);
        try {
            return new ConfiguracaoApp(
                    Integer.parseInt(porta),
                    ler("MONGODB_URI", URI_PADRAO),
                    ler("MONGODB_DATABASE", BANCO_PADRAO));
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("APP_PORT deve ser um número inteiro: " + porta, erro);
        }
    }

    private static String ler(String variavel, String padrao) {
        return System.getenv().getOrDefault(variavel, padrao);
    }
}
