---
demanda: 2026-12-11-itaguai-remover-rescisao-indevida
veredito: aprovado
conferido_em: 2026-12-11
entidade_contexto: PREFEITURA MUNICIPAL DE ITAGUAI
---

# Conferência: remover rescisão indevida de matrícula

O script grava dados (DELETE no Service Layer). A conferência foi feita **só na simulação** (mesmo código, sem a exclusão). O script real foi publicado e **não foi executado** pelo agente.

## Requisitos × entrega

| # | Requisito | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | Script simples, só GET e DELETE | `script.groovy`: busca da matrícula, busca de afastamentos e um DELETE | sim |
| 2 | Receber a matrícula | `p_matriculas`: lista múltipla indefinida, obrigatória | sim |
| 3 | Achar `rescisao.id` da matrícula | `Dados.pessoal.v2.matriculas`, campo `rescisao(id, data)` | sim (simulação) |
| 4 | Só excluir se TRABALHANDO | `m.situacao != 'TRABALHANDO'` gera `NAO_EXCLUIDA` | sim (código; caso de simulação só com TRABALHANDO) |
| 5 | Informar afastamento de demissão | coluna "Afastamentos de demissão" e aviso no log | sim (nenhum encontrado na matrícula testada) |
| 6 | Nunca excluir se houver folha de rescisão calculada (`remuneracoes`, RESCISAO + INTEGRAL, da matrícula) | bloco `folhaRescisao` antes do DELETE: resultado `NAO_EXCLUIDA` com a mensagem | sim (a busca executou "Concluído" em Itaguaí; o caso com folha calculada não foi visto) |
| 7 | Excluir com o corpo `[{idIntegracao, idGerado, conteudo:{id}}]` | `Http...DELETE(corpo, Http.JSON)` com `Variavel.TOKEN_FOLHA` | sim (executado pelo técnico em 2026-12-11, deu certo) |
| 8 | Reutilizável | parâmetros por matrícula; `p_confirmar` NAO por padrão | sim |

## Simulação em Itaguaí
Matrícula 33778: `TRABALHANDO`, rescisão 7594724 (01/02/2022), sem afastamento de demissão, resultado `SIMULACAO`. O técnico leu o CSV e confirmou os dados.

## Limites
- **Execução real (2026-12-11):** o técnico executou o script real em Itaguaí com `p_confirmar = SIM` e informou que deu certo. Isso confirma a exclusão, o endpoint `/rescisao` e a espera do lote.
- Não foi testada matrícula com situação diferente de TRABALHANDO, com afastamento de demissão nem com folha de rescisão calculada (o resultado da última simulação, com a trava, ficou para o técnico conferir no RESULTADO da execução da versão 9).
