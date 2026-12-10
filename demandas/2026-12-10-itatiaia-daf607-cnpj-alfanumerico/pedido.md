---
cliente: Prefeitura de Itatiaia
entidade: PREFEITURA MUNICIPAL DE ITATIAIA (nome exato a confirmar no seletor do Studio)
sistema: tributos
tipo: script_grava
recebido_em: 2026-12-10
tecnico: gabriel.maia
---

# Baixa do Simples Nacional: CPF/CNPJ alfanumérico no DAF607

## Pedido do cliente (texto original)

> Pegue na base Custom o script [Tributos] Baixa do Simples Nacional e faça as seguintes alterações:
>
> Arquivos DAF607, seja do Simples Nacional e/ou do ISS Substituto Tributário:
> Em razão da alteração promovida pela Receita Federal no formato do campo CNPJ, o formato dos campos de CPF/CNPJ no layout desses arquivos deve ser alterado de numérico para alfanumérico, de forma a permitir a sua correta leitura.
> Nos arquivos DAF607, devem ser alterados para o formato alfanumérico os campos correspondentes às posições 55-68 e 75-88.
> Os municípios que não promoverem tal alteração poderão ter seus arquivos de retorno recusados, caso os campos sejam preenchidos com CNPJ que contenha letras em sua composição.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Partir do script "[Tributos] Baixa do Simples Nacional" (script 63680, versão 34, flexibilizado pela Betha) | base | cópia `[AGENTE]` na Custom |
| 2 | Ler as posições 55-68 (`subTexto(54,14)`) como texto alfanumérico | leitura do layout | aceitar letras, maiúsculas; campo vazio pode vir com zeros ou espaços |
| 3 | Ler as posições 75-88 (`subTexto(74,14)`) como texto alfanumérico | leitura do layout | CNPJ alfanumérico, ou CPF com zeros ou espaços à esquerda |
| 4 | Validar o CNPJ alfanumérico sem depender do serviço numérico | regra | dígitos verificadores pelo cálculo novo da Receita (valor do caractere = código ASCII − 48) |
| 5 | Manter o restante do script (valores, datas, competência, crédito e receita, gravação da baixa) | regra | sem outras mudanças |

## Decisões sobre ambiguidades

- Cliente/entidade? → Prefeitura de Itatiaia.
- Arquivo para teste? → linhas fictícias montadas pelo agente (CNPJ numérico, CNPJ alfanumérico, CPF).
- O script grava dados (`baixaAutomaticaPagamentos.cria`) e o componente `busca_receitas_simples` também (cria tabela auxiliar e envia notificação). Por isso: a versão real é publicada e não é executada; só a simulação, sem o componente, roda no contexto do cliente.
