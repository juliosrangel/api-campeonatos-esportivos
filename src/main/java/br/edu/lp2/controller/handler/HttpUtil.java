package br.edu.lp2.controller.handler;

import com.sun.net.httpserver.HttpExchange;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Map;

// Centraliza a leitura e o envio de JSON.
public class HttpUtil {

    private static final ObjectMapper json =
        new ObjectMapper();

    private HttpUtil() {
    }

    // Converte o JSON recebido em um Map.
    public static Map<String, Object> corpo(
        HttpExchange exchange
    ) throws IOException {

        byte[] bytes =
            exchange.getRequestBody().readAllBytes();

        if (bytes.length == 0) {
            throw new IllegalArgumentException(
                "JSON obrigatório"
            );
        }

        try {
            Map<String, Object> dados = json.readValue(
                bytes,
                new TypeReference<Map<String, Object>>() {}
            );

            if (dados == null) {
                throw new IllegalArgumentException(
                    "JSON inválido"
                );
            }

            return dados;

        } catch (Exception e) {
            throw new IllegalArgumentException(
                "JSON inválido"
            );
        }
    }

    // Envia uma resposta HTTP no formato JSON.
    public static void responder(
        HttpExchange exchange,
        int status,
        Object dados
    ) throws IOException {

        byte[] bytes = json.writeValueAsBytes(dados);

        exchange.getResponseHeaders().set(
            "Content-Type",
            "application/json; charset=UTF-8"
        );

        exchange.sendResponseHeaders(
            status,
            bytes.length
        );

        try (OutputStream os =
                 exchange.getResponseBody()) {

            os.write(bytes);
        }
    }

    // Resposta para métodos HTTP não permitidos.
    public static void metodoNaoPermitido(
        HttpExchange exchange
    ) throws IOException {

        responder(
            exchange,
            405,
            Map.of(
                "erro",
                "Método não permitido nesta rota"
            )
        );
    }
}