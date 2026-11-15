package br.edu.infnet.clinica.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/** Encapsula as chamadas HTTP a API REST do back-end. */
public class ApiClient {

    /** Erro devolvido pela API (status + mensagem do GlobalExceptionHandler). */
    public static class ApiException extends RuntimeException {
        public ApiException(String mensagem) {
            super(mensagem);
        }
    }

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();
    private final String baseUrl;
    private Integer usuarioId;
    private String perfil;

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public void definirSessao(Integer usuarioId, String perfil) {
        this.usuarioId = usuarioId;
        this.perfil = perfil;
    }

    public void encerrarSessao() {
        definirSessao(null, null);
    }

    public JsonNode get(String caminho) {
        return enviar("GET", caminho, null);
    }

    public JsonNode post(String caminho, Object corpo) {
        return enviar("POST", caminho, corpo);
    }

    public JsonNode patch(String caminho, Object corpo) {
        return enviar("PATCH", caminho, corpo);
    }

    private JsonNode enviar(String metodo, String caminho, Object corpo) {
        try {
            HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(baseUrl + caminho))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json");
            if (usuarioId != null) {
                req.header("X-Usuario-Id", usuarioId.toString()).header("X-Perfil", perfil);
            }
            HttpRequest.BodyPublisher body = corpo == null
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(corpo));
            HttpResponse<String> resp = http.send(req.method(metodo, body).build(), HttpResponse.BodyHandlers.ofString());
            JsonNode node = resp.body() == null || resp.body().isBlank() ? json.nullNode() : json.readTree(resp.body());
            if (resp.statusCode() >= 400) {
                String msg = node.hasNonNull("mensagem") ? node.get("mensagem").asText() : resp.body();
                throw new ApiException("Erro " + resp.statusCode() + ": " + msg);
            }
            return node;
        } catch (ConnectException e) {
            throw new ApiException("Nao foi possivel conectar ao back-end em " + baseUrl + ". Ele esta rodando?");
        } catch (IOException e) {
            throw new ApiException("Falha de comunicacao: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Operacao interrompida.");
        }
    }
}
