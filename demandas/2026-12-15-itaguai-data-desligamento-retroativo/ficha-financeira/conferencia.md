# Conferência: Ficha Financeira (ticket 67984)

Veredito: **aprovado para a matrícula 39232** (anos 2025 a 2026, folhas fechadas, listar demitidos = Sim). Falta provar o caso sem desligamento.

## Artefatos [AGENTE] na Custom/Folha
- Relatório `[AGENTE] Ficha Financeira (ajuste)` (id 3193531, versão 2), cópia do relatório Betha 508194.
- Fonte `[AGENTE] Fonte - Ficha Financeira (ajuste)` (script 9394285), cópia do script Betha 808152. Classificada `so_leitura`.
- Nada flexibilizado; "Permite acesso externo" continua em Não.

## O que mudou
- O relatório original não imprime a data de desligamento. Decisão do agente (a confirmar com o técnico): imprimir, sob Nome/CPF/Cargo, uma linha "Desligamento: dd/mm/aaaa   Deslig. retroativo eSocial: dd/mm/aaaa". A linha só aparece se a matrícula tem rescisão; a parte retroativa só se houver valor.
- Fonte: função `buscarDataRetroativa`; matrícula passou a trazer `rescisao(data, motivoRescisao(id))`; campos `dataDesligamento` e `dataDesligamentoRetroativo` no esquema e no mapa; `getRemuneracoes` recebeu 2 parâmetros novos.

## Evidência
Execução em PREFEITURA MUNICIPAL DE ITAGUAI, matrícula 39232: PDF de 2 páginas com "Desligamento: 01/04/2026" e "Deslig. retroativo eSocial: 01/12/2025" sob o nome, sem sobrepor outros campos. Tabela de eventos inalterada na aparência.

## Limites
- Caso sem desligamento não testado (a linha não deve aparecer).
- Existe também "Ficha Financeira Totalizador" (e a versão RJ); não foram alteradas.
