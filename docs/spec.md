# Especificacao da API de simulacao de financiamento

Este documento descreve o contrato esperado da API. Ele deve ser usado como referencia para implementacao, testes, validacao manual e execução da aplicação.

### Desenvolvido por Ivan de Bastos Sousa


## Stacks Tecnológicas Utilizadas

* **Linguagem:** Java 25
* **Framework:** Quarkus
* **Base de Dados:** H2 Database — Executado de forma 100% nativa, sem necessidade de Docker ou scripts SQL manuais.
* **Precisão Matemática:** Uso sistemático de BigDecimal para evitar erros de arredondamento em cálculos de juros compostos.
* **Testes & Cobertura:** JUnit 5, Mockito, REST Assured e Jacoco para relatórios de cobertura.
* **Documentação & Spec-Driven:** OpenAPI / SmallRye OpenAPI (Swagger UI).

---

## Regras de entrada

O payload de entrada representa uma simulacao de financiamento com juros compostos mensais.

| Campo | Tipo | Obrigatorio | Regra |
| --- | --- | --- | --- |
| `valorInicial` | decimal | sim | Deve ser maior que zero e ter no maximo duas casas decimais. |
| `taxaJurosMensal` | decimal | sim | Deve ser maior que zero e ter no maximo duas casas decimais. O valor e percentual mensal. |
| `prazoMeses` | inteiro | sim | Deve ser maior que zero. |

`taxaJurosMensal` deve ser enviado em formato percentual. Exemplo: `1.50` significa `1,50%` ao mes. Como o payload e JSON, o separador decimal esperado e ponto.

Payload valido:

```json
{
  "valorInicial": 1000.00,
  "taxaJurosMensal": 1.50,
  "prazoMeses": 12
}
```
---

## Calculo

A API calcula juros compostos mensalmente.

Para cada mes:

```text
taxaDecimal = taxaJurosMensal / 100
juroMes = saldoInicial * taxaDecimal
saldoFinal = saldoInicial + juroMes
```

Valores monetarios calculados sao arredondados para duas casas decimais com `HALF_UP`.

Exemplo para `valorInicial = 1000.00`, `taxaJurosMensal = 1.00`, `prazoMeses = 2`:

| Mes | Saldo inicial | Juro do mes | Saldo final |
| --- | ---: | ---: | ---: |
| 1 | 1000.00 | 10.00 | 1010.00 |
| 2 | 1010.00 | 10.10 | 1020.10 |

---

## Endpoints

### Criar simulacao

```http
POST /simulacoes
Content-Type: application/json
```

Payload:

```json
{
  "valorInicial": 1000.00,
  "taxaJurosMensal": 1.00,
  "prazoMeses": 2
}
```

Resposta de sucesso:

```http
201 Created
```

```json
{
  "id": 1,
  "valorTotalFinal": 1020.10,
  "valorTotalJuros": 20.10,
  "memoriaCalculo": [
    {
      "mes": 1,
      "saldoInicial": 1000,
      "juroMes": 10,
      "saldoFinal": 1010
    },
    {
      "mes": 2,
      "saldoInicial": 1010,
      "juroMes": 10.10,
      "saldoFinal": 1020.10
    }
  ]
}
```

O corpo da resposta de criacao deve conter somente `id`, `valorTotalFinal`, `valorTotalJuros` e `memoriaCalculo`.

Resposta para payload invalido:

```http
400 Bad Request
```

```json
{
  "status": 400,
  "erro": "SIMULACAO_INVALIDA",
  "detalhes": "O valor deve ser maior que zero.",
  "path": "/simulacoes"
}
```
---

### Consultar simulacao

```http
GET /simulacoes/{id}
Accept: application/json
```

Resposta de sucesso:

```http
200 OK
```

```json
{
  "id": 1,
  "valorInicial": 1000.5,
  "taxaJuros": 1.5,
  "prazo": 2,
  "valorTotalFinal": 1030.74,
  "valorTotalJuros": 30.24,
  "memoriaCalculo": [
    {
      "mes": 1,
      "saldoInicial": 1000.5,
      "juroMes": 15.01,
      "saldoFinal": 1015.51
    },
    {
      "mes": 2,
      "saldoInicial": 1015.51,
      "juroMes": 15.23,
      "saldoFinal": 1030.74
    }
  ]
}
```

Resposta para simulacao inexistente:

```http
404 Not Found
```

```json
{
  "status": 404,
  "erro": "NOT_FOUND",
  "detalhes": "Simulacao com ID 55 nao encontrada!",
  "path": "/simulacoes/55"
}
```
---

## Executando a aplicacao

### Executar o Quarkus em modo desenvolvimento

Para iniciar a aplicacao em modo desenvolvimento com hot reload:

```bash
./mvnw quarkus:dev
```

Ou utilizando Maven instalado globalmente:

```bash
mvn quarkus:dev
```

>Link para a interface de desenvolvimento: <http://localhost:8080/q/dev/>.

>Link para a documentação SmallRye OpenAPI: <http://localhost:8080/swagger-ui/>.

---

## Executando os testes

Para executar todos os testes automatizados:

```bash
./mvnw test
```

Ou:

```bash
mvn test
```

---

## Gerando relatorio de cobertura com JaCoCo

Para executar os testes e gerar o relatorio de cobertura JaCoCo utilizando a fase `verify`:

```bash
./mvnw verify
```

Ou:

```bash
mvn verify
```

Apos a execucao, o relatorio HTML do JaCoCo estara disponivel em:

```text
target/site/jacoco/index.html
```
