package br.com.globrito.biocatalogo.http;

import br.com.globrito.biocatalogo.exception.ValidacaoException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Único ponto da aplicação que depende da biblioteca de JSON. */
public class JsonMapper {

    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter().nullSafe())
            .disableHtmlEscaping()
            .serializeNulls()
            .setPrettyPrinting()
            .create();

    public String paraJson(Object objeto) {
        return gson.toJson(objeto);
    }

    public <T> T deJson(String json, Class<T> tipo) {
        try {
            T objeto = gson.fromJson(json, tipo);
            if (objeto == null) {
                throw new ValidacaoException("O corpo da requisição é obrigatório");
            }
            return objeto;
        } catch (JsonParseException erro) {
            throw new ValidacaoException(
                    "JSON inválido. Confira a sintaxe, os tipos dos campos e as datas (AAAA-MM-DD)");
        }
    }

    /** Ensina o Gson a ler e escrever datas no formato AAAA-MM-DD. */
    private static final class LocalDateAdapter extends TypeAdapter<LocalDate> {

        @Override
        public void write(JsonWriter saida, LocalDate data) throws IOException {
            saida.value(data.toString());
        }

        @Override
        public LocalDate read(JsonReader entrada) throws IOException {
            String texto = entrada.nextString();
            try {
                return LocalDate.parse(texto);
            } catch (DateTimeParseException erro) {
                throw new JsonParseException("Data inválida: " + texto, erro);
            }
        }
    }
}
