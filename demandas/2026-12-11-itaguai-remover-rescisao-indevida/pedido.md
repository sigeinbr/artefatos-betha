---
cliente: Prefeitura de Itaguaí
entidade: PREFEITURA MUNICIPAL DE ITAGUAI
sistema: folha
tipo: script_grava
recebido_em: 2026-12-11
tecnico: neemias
---

# Remover rescisão indevida de matrícula que já está TRABALHANDO

## Pedido do cliente (texto original)

> Ticket 71228 (Movidesk), "erro em reintegração": a matrícula foi demitida em fevereiro de 2022 e a
> portaria de demissão foi tornada sem efeito. Depois da reintegração a matrícula voltou a "Trabalhando",
> mas continua com data de saída e, ao calcular, o sistema acusa que existe folha de rescisão que não
> aparece. Chamado Betha: CI-99860 (aguardando aprovação da revenda).

Pedido do técnico: script padrão, "bem simples, só com GET e DELETE", reutilizável em qualquer entidade,
que apague o registro de rescisão pendurado na matrícula.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Receber o(s) número(s) de matrícula | filtro | parâmetro `p_matriculas`: lista múltipla indefinida, obrigatória |
| 2 | Achar `rescisao.id` da matrícula | leitura | `Dados.pessoal.v2.matriculas` (equivale ao GET `/matricula/{id}`) |
| 3 | Só excluir se a situação for TRABALHANDO | regra | outra situação: não exclui, avisa que a situação precisa ser ajustada antes |
| 4 | Informar afastamento de demissão (rescisão) com a mesma data | informação | só informa, não exclui |
| 5 | Excluir a rescisão | DELETE | `DELETE .../service-layer/v1/api/rescisao`, corpo `[{idIntegracao, idGerado, conteudo:{id}}]` |
| 6 | Confirmação antes de excluir | segurança | parâmetro `p_confirmar` (lista NAO/SIM, padrão NAO = só simula) |
| 7 | Nunca excluir se houver folha de rescisão calculada (`remuneracoes`, RESCISAO + INTEGRAL) | trava | pedido do técnico em 2026-12-11 |
| 8 | Arquivo de retorno | saída | CSV com matrícula, situação, rescisão, afastamentos e resultado |

## Decisões sobre ambiguidades

- Ajustar a situação (DEMITIDO → TRABALHANDO) está **fora** do script: o pedido é só GET e DELETE. O script apenas avisa. → decisão do agente, confirmar com o técnico.
- O endpoint de exclusão (`/rescisao`) vem do padrão dos exemplos e do corpo informado pelo técnico; não foi testado com exclusão real.
- Token: `Variavel.TOKEN_FOLHA` (nome que o técnico usa em todas as entidades).
