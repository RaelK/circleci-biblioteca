package br.com.bibliotech.acceptance;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;

/**
 * Teste de ACEITAÇÃO (caixa-preta): roda contra a aplicação JÁ EM EXECUÇÃO,
 * no endereço informado em -Dapp.baseUrl (padrão http://localhost:8080).
 *
 * História de usuário: "Como leitor, quero pegar um livro emprestado e devolvê-lo,
 * para que outro leitor possa pegá-lo em seguida."
 */
@DisplayName("Teste de aceitação - empréstimo e devolução de livro")
class EmprestimoAT {

    @BeforeAll
    static void configurar() {
        RestAssured.baseURI = System.getProperty("app.baseUrl", "http://localhost:8080");
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    @DisplayName("A aplicação está no ar (health check UP)")
    void aplicacaoNoAr() {
        given()
        .when()
            .get("/actuator/health")
        .then()
            .statusCode(200)
            .body("status", equalTo("UP"));
    }

    @Test
    @DisplayName("Leitor pega um livro emprestado, devolve e outro leitor consegue pegá-lo")
    void fluxoCompletoDeEmprestimo() {
        String sufixo = String.valueOf(System.currentTimeMillis());

        // Dado um livro com 1 exemplar e dois leitores cadastrados
        Integer livroId = given()
                .contentType(ContentType.JSON)
                .body("""
                      {"titulo":"A Hora da Estrela","autor":"Clarice Lispector","isbn":"AT-%s","totalExemplares":1}
                      """.formatted(sufixo))
            .when()
                .post("/api/livros")
            .then()
                .statusCode(201)
                .body("exemplaresDisponiveis", equalTo(1))
                .extract().path("id");

        Integer ana = criarUsuario("Ana", "ana." + sufixo + "@at.com");
        Integer bruno = criarUsuario("Bruno", "bruno." + sufixo + "@at.com");

        // Quando Ana pega o livro emprestado
        Integer emprestimoId = emprestar(ana, livroId)
                .statusCode(201)
                .body("ativo", equalTo(true))
                .body("livro.exemplaresDisponiveis", equalTo(0))
                .extract().path("id");

        // Então Bruno não consegue pegar o mesmo livro (sem exemplar)
        emprestar(bruno, livroId).statusCode(422);

        // Quando Ana devolve no prazo, não há multa
        given()
            .when()
                .post("/api/emprestimos/{id}/devolucao", emprestimoId)
            .then()
                .statusCode(200)
                .body("ativo", equalTo(false))
                .body("multa", equalTo(0))
                .body("livro.exemplaresDisponiveis", equalTo(1));

        // Então Bruno consegue pegar o livro
        emprestar(bruno, livroId).statusCode(201);
    }

    @Test
    @DisplayName("Requisito não funcional: a listagem de livros responde em menos de 2 segundos")
    void listagemRapida() {
        given()
        .when()
            .get("/api/livros")
        .then()
            .statusCode(200)
            .time(lessThan(2000L));
    }

    private Integer criarUsuario(String nome, String email) {
        return given()
                .contentType(ContentType.JSON)
                .body("""
                      {"nome":"%s","email":"%s"}
                      """.formatted(nome, email))
            .when()
                .post("/api/usuarios")
            .then()
                .statusCode(201)
                .extract().path("id");
    }

    private io.restassured.response.ValidatableResponse emprestar(Integer usuarioId, Integer livroId) {
        return given()
                .contentType(ContentType.JSON)
                .body("""
                      {"usuarioId":%d,"livroId":%d}
                      """.formatted(usuarioId, livroId))
            .when()
                .post("/api/emprestimos")
            .then();
    }
}
