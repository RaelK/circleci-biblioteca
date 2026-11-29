package br.com.bibliotech.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste de integração: sobe a aplicação completa numa porta aleatória e chama a API por HTTP
 * (controller + validação + tratamento de erros + service + banco).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("Teste de integração - API de livros via HTTP")
class LivroApiIT {

    @Value("${local.server.port}")
    private int porta;

    private RestClient client;

    @BeforeEach
    void setUp() {
        client = RestClient.builder().baseUrl("http://localhost:" + porta).build();
    }

    @Test
    @DisplayName("POST cria o livro (201) e GET o encontra (200)")
    void criaEBuscaLivro() {
        String isbn = "API-" + System.nanoTime();
        ResponseEntity<String> criado = post("/api/livros",
                "{\"titulo\":\"Grande Sertão\",\"autor\":\"Guimarães Rosa\",\"isbn\":\"" + isbn + "\",\"totalExemplares\":1}");

        assertThat(criado.getStatusCode().value()).isEqualTo(201);
        String id = extrairId(criado.getBody());

        ResponseEntity<String> buscado = get("/api/livros/" + id);
        assertThat(buscado.getStatusCode().value()).isEqualTo(200);
        assertThat(buscado.getBody()).contains("Grande Sertão");
    }

    @Test
    @DisplayName("Dados inválidos retornam 400")
    void dadosInvalidos() {
        ResponseEntity<String> resposta = post("/api/livros",
                "{\"titulo\":\"\",\"autor\":\"X\",\"isbn\":\"Y\",\"totalExemplares\":0}");

        assertThat(resposta.getStatusCode().value()).isEqualTo(400);
    }

    @Test
    @DisplayName("Livro inexistente retorna 404")
    void livroInexistente() {
        assertThat(get("/api/livros/999999").getStatusCode().value()).isEqualTo(404);
    }

    @Test
    @DisplayName("ISBN repetido retorna 422")
    void isbnRepetido() {
        String corpo = "{\"titulo\":\"Macunaíma\",\"autor\":\"Mário de Andrade\",\"isbn\":\"DUP-"
                + System.nanoTime() + "\",\"totalExemplares\":1}";
        post("/api/livros", corpo);

        assertThat(post("/api/livros", corpo).getStatusCode().value()).isEqualTo(422);
    }

    private ResponseEntity<String> post(String uri, String json) {
        return client.post().uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .body(json)
                .retrieve()
                .onStatus(status -> true, (request, response) -> { })
                .toEntity(String.class);
    }

    private ResponseEntity<String> get(String uri) {
        return client.get().uri(uri)
                .retrieve()
                .onStatus(status -> true, (request, response) -> { })
                .toEntity(String.class);
    }

    private static String extrairId(String json) {
        Matcher m = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(json);
        assertThat(m.find()).as("resposta deve conter o id: %s", json).isTrue();
        return m.group(1);
    }
}
