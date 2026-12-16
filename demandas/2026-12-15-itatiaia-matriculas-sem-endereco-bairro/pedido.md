---
cliente: Prefeitura de Itatiaia
entidade: PREFEITURA MUNICIPAL DE ITATIAIA (nome exato a confirmar no seletor do Studio)
sistema: folha
tipo: script_leitura
recebido_em: 2026-12-15
tecnico: neemias.fernandes
---

# Pessoas com matrícula ativa sem endereço ou sem bairro

## Pedido do cliente (texto original)

> Script para buscar matrículas de pessoas ativas (diferentes de demitido) que não têm endereço cadastrado. Só o CPF interessa. O objetivo primeiro é saber quantas pessoas faltam; depois o técnico faz um select na base Sybase do sistema desktop para atualizar o endereço. Suspeita: a pessoa tem endereço, mas `i_bairros` não está preenchido (só o nome do bairro). No sistema anterior funcionava; no atual a migração não levou o endereço por falta do valor em `i_bairros`.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Só matrículas com `situacao != 'DEMITIDO'` | filtro | `Dados.pessoal.v2.matriculas` |
| 2 | Uma linha por pessoa (CPF distinto) | agrupamento | pessoa pode ter várias matrículas |
| 3 | Pessoa sem nenhum endereço na nuvem | filtro | `endereco` vazio |
| 4 | Saída: só o CPF | coluna | arquivo `.csv` |
| 5 | Total de pessoas ativas e total sem endereço | total | `imprimir` no console |
| 6 | Só leitura | restrição | nenhum POST/PUT/DELETE |

## Decisões sobre ambiguidades

- "Ativas" = situação diferente de DEMITIDO (pedido do técnico) → todos os tipos de matrícula.
- "Sem endereço" = sem registro de endereço na nuvem. No desktop o endereço tinha nome do bairro mas `i_bairros` vazio; esses endereços não foram migrados, então na API aparecem como sem endereço (zero resultados). Por isso não há categoria "sem bairro" (decisão do técnico, 2026-12-15).
- Só CPF na saída (decisão do técnico, 2026-12-15).

## Etapa 2: incluir os endereços que faltam (script_grava)

Pedido do técnico (2026-12-15): com a lista de CPFs sem endereço, buscar o endereço na base desktop (Sybase, tabela `pessoas_enderecos`, que tem `nome_rua`, `nome_bairro` e `nome_cidade_conv`) e incluir na nuvem, por lote, pelo Service Layer do Pessoal, seguindo o padrão do script de importação de pessoas do técnico (bairro e logradouro buscam-ou-criam; município só busca; endereço de pessoa existente vai por `historico-pessoa`).

Decisões:
- Os dados do endereço (e os CPFs) não ficam no repositório nem no código: entram por parâmetro de arquivo (CSV `;`, iso-8859-1, com cabeçalho `cpf;logradouro;numero;complemento;cep;bairro;cidade`).
- CPF com zeros à esquerda perdidos (11 dígitos) é completado com zeros.
- Pessoa que já tem endereço na nuvem não é alterada.
- Parâmetro `limite` (padrão 1): testar com 1 pessoa antes do lote inteiro.
- Chave de integração: `Variavel.TOKEN_FOLHA` (nunca no código).
- A execução real é do técnico. O agente roda só `script-simulacao.groovy`.
