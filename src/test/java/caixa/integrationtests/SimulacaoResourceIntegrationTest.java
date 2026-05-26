package caixa.integrationtests;

import caixa.model.Simulacao;
import caixa.repository.SimulacaoRepository;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
class SimulacaoResourceIntegrationTest {

    @Inject
    SimulacaoRepository simulacaoRepository;

    @BeforeEach
    @Transactional
    void limparBanco() {
        simulacaoRepository.deleteAll();
    }

    @Test
    void deveCriarSimulacaoViaHttp() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "valorInicial": 1000.00,
                          "taxaJurosMensal": 1.50,
                          "prazoMeses": 2
                        }
                        """)
                .when()
                .post("/simulacoes")
                .then()
                .statusCode(201)
                .contentType(ContentType.JSON)
                .body("id", notNullValue())
                .body("valorTotalFinal", comparesEqualTo(1030.23f))
                .body("valorTotalJuros", comparesEqualTo(30.23f))
                .body("memoriaCalculo", hasSize(2))
                .body("memoriaCalculo[0].mes", equalTo(1))
                .body("memoriaCalculo[0].saldoInicial", comparesEqualTo(1000.00f))
                .body("memoriaCalculo[0].juroMes", comparesEqualTo(15.00f))
                .body("memoriaCalculo[0].saldoFinal", comparesEqualTo(1015.00f))
                .body("memoriaCalculo[1].mes", equalTo(2))
                .body("memoriaCalculo[1].saldoInicial", comparesEqualTo(1015.00f))
                .body("memoriaCalculo[1].juroMes", comparesEqualTo(15.23f))
                .body("memoriaCalculo[1].saldoFinal", comparesEqualTo(1030.23f))
                .body("$", not(hasKey("valorInicial")))
                .body("$", not(hasKey("taxaJuros")))
                .body("$", not(hasKey("prazo")));

        assertEquals(1, simulacaoRepository.count());
    }

    @Test
    void deveConsultarSimulacaoCriadaViaHttp() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "valorInicial": 1000.00,
                          "taxaJurosMensal": 1.00,
                          "prazoMeses": 2
                        }
                        """)
                .when()
                .post("/simulacoes")
                .then()
                .statusCode(201);

        Long id = buscarPrimeiraSimulacao().getId();

        given()
                .accept(ContentType.JSON)
                .when()
                .get("/simulacoes/{id}", id)
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(id.intValue()))
                .body("valorInicial", comparesEqualTo(1000.00f))
                .body("taxaJuros", comparesEqualTo(1.00f))
                .body("prazo", equalTo(2))
                .body("valorTotalFinal", comparesEqualTo(1020.10f))
                .body("valorTotalJuros", comparesEqualTo(20.10f))
                .body("memoriaCalculo", hasSize(2))
                .body("memoriaCalculo[0].mes", equalTo(1))
                .body("memoriaCalculo[0].saldoInicial", comparesEqualTo(1000.00f))
                .body("memoriaCalculo[0].juroMes", comparesEqualTo(10.00f))
                .body("memoriaCalculo[0].saldoFinal", comparesEqualTo(1010.00f))
                .body("memoriaCalculo[1].mes", equalTo(2))
                .body("memoriaCalculo[1].saldoInicial", comparesEqualTo(1010.00f))
                .body("memoriaCalculo[1].juroMes", comparesEqualTo(10.10f))
                .body("memoriaCalculo[1].saldoFinal", comparesEqualTo(1020.10f));
    }

    @Test
    void deveRetornarBadRequestQuandoPayloadViolarAValidacao() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "valorInicial": 1000.001,
                          "taxaJurosMensal": 1.00,
                          "prazoMeses": 12
                        }
                        """)
                .when()
                .post("/simulacoes")
                .then()
                .statusCode(400)
                .body(containsString("duas casas decimais"));

        assertEquals(0, simulacaoRepository.count());
    }

    @Test
    void deveRetornarBadRequestQuandoHouverValorNulo() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "valorInicial": null,
                          "taxaJurosMensal": 1.00,
                          "prazoMeses": 12
                        }
                        """)
                .when()
                .post("/simulacoes")
                .then()
                .statusCode(400)
                .body(containsString("valor inicial deve ser informado"));

        assertEquals(0, simulacaoRepository.count());
    }

    @Test
    void deveRetornarNotFoundQuandoSimulacaoNaoExistir() {
        given()
                .accept(ContentType.JSON)
                .when()
                .get("/simulacoes/{id}", 999)
                .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("status", equalTo(404))
                .body("erro", equalTo("NOT_FOUND"))
                .body("detalhes", containsString("Simulacao com ID 999 nao encontrada"))
                .body("path", equalTo("/simulacoes/999"));
    }

    @Transactional
    Simulacao buscarPrimeiraSimulacao() {
        return simulacaoRepository.listAll().getFirst();
    }
}
