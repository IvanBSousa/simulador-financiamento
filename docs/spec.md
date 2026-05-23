# Especificacao da API de simulacao de financiamento

Este documento descreve o contrato esperado da API. Ele deve ser usado como referencia para implementacao, testes e validacao manual.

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

## Endpoints

### Criar simulacao

```http
POST /simulacao/simula-financiamento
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
      "saldoInicial": 1000.00,
      "juroMes": 10.00,
      "saldoFinal": 1010.00
    },
    {
      "mes": 2,
      "saldoInicial": 1010.00,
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
  "codigo": "VALIDATION_ERROR",
  "detalhes": "simulaFinanciamento.entradaDTO.valorInicial: O valor inicial deve ter no maximo duas casas decimais.",
  "path": "/simulacao/simula-financiamento"
}
```

### Consultar simulacao

```http
GET /simulacao/simulacao-consulta/{id}
Accept: application/json
```

Resposta de sucesso:

```json
{
  "id": 1,
  "valorInicial": 1000.00,
  "taxaJuros": 1.00,
  "prazo": 2,
  "valorTotalFinal": 1020.10,
  "valorTotalJuros": 20.10,
  "memoriaCalculo": [
    {
      "mes": 1,
      "saldoInicial": 1000.00,
      "juroMes": 10.00,
      "saldoFinal": 1010.00
    },
    {
      "mes": 2,
      "saldoInicial": 1010.00,
      "juroMes": 10.10,
      "saldoFinal": 1020.10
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
  "codigo": "NOT_FOUND",
  "detalhes": "Simulacao com ID 999 nao encontrada!",
  "path": "/simulacao/simulacao-consulta/999"
}
```
