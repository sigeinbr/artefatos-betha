---
cliente: Prefeitura de Itaguaí (RPPS / ITAPREVI)
entidade: CUSTOM INFORMATICA LTDA
sistema: folha
tipo: script_leitura
recebido_em: 2026-12-11
tecnico: neemias
---

# Conferir e ajustar o layout dos arquivos atuariais (Base Gov) ao leiaute do gov.br

## Pedido do cliente (texto original)

> Ticket 69557: o cliente não achou o cálculo atuarial no sistema. O leiaute da base de dados para a avaliação atuarial está em https://www.gov.br/previdencia/pt-br/assuntos/rpps/demonstrativos/atuaria-leiautes-demonstrativos (modelo `leiaute03112020`). Conferir se o script "ARQUIVOS ATUARIAIS - 2020 - BASE GOV" (e os componentes `arquivos_atuariais_basegov_dados_2020` e `arquivos_atuariais_basegov_estrutura_2020`) gera o mesmo layout. Se não, fazer cópia dos 3 artefatos, trocar as referências e ajustar os campos que faltam na ordem certa.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Comparar o layout gerado pelo script com os 7 CSV modelo do zip | conferência | ver `conferencia.md` |
| 2 | Copiar o script principal e os 2 componentes como `[AGENTE]` | construção | identificadores novos `..._leiaute03112020` |
| 3 | Arquivos 1 e 5: mesma quantidade de colunas, na ordem do modelo | ajuste | |
| 4 | Arquivos 2, 3, 6 e 7: refazer no leiaute do modelo (colunas e códigos do dicionário) | ajuste | exige campos novos no componente de dados |

## Decisões sobre ambiguidades

- Qual é o modelo-alvo? → leiaute gov.br 2020/2021 (`leiaute03112020`), o único publicado na página (agente, a confirmar com o técnico).
- Nome das cópias → `[AGENTE] ARQUIVOS ATUARIAIS - BASE GOV - LEIAUTE 03.11.2020` (o nome "BASE GOV 2020" já existe).
- Os arquivos do cliente (planilha de 2025) têm 42 colunas e outra ordem; não são a referência (técnico).
