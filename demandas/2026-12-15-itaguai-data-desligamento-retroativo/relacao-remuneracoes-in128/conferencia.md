# Conferência: Relação das remunerações de contribuições - Anexo XXIII da IN 128/2022 (ticket 67984)

Veredito: **aprovado para a matrícula 39232** (rescisão em 01/04/2026, competência 04/2026). Falta provar o caso sem data retroativa.

## Artefatos [AGENTE] na Custom/Folha
- Relatório `[AGENTE] Relação das remunerações de contribuições - Anexo XXIII da IN 128/2022 (ajuste)` (id 3193518, versão 3), cópia do relatório Betha 786133.
- Fonte `[AGENTE] Fonte - Relação das remunerações de contribuições IN 128/2022 (ajuste)` (script 9394261), cópia do script Betha 813432. Classificada `so_leitura`.
- Nada flexibilizado; "Permite acesso externo" continua em Não.

## O que mudou
- Fonte: função `buscarDataRetroativa`; a matrícula passou a trazer `rescisao(data, motivoRescisao(id))`; campo novo `dataDesligamentoRetroativo` calculado uma vez por matrícula (só para DEMITIDO/APOSENTADO com rescisão) e repetido em cada registro.
- Layout: na caixa "DATA DA EXONERAÇÃO" entra uma terceira linha "RETROATIVA: dd/mm/aaaa", só quando há valor. A fonte da caixa foi de 9 para 8. A 1ª tentativa (caixa separada) sobrepôs o cabeçalho "ANO:" e foi descartada.

## Evidência
Execução em PREFEITURA MUNICIPAL DE ITAGUAI, matrícula 39232: o PDF mostra "EXONERAÇÃO: 01/04/2026" e "RETROATIVA: 01/12/2025" na mesma caixa; restante do relatório sem mudança visível.

## Limites
- Caso sem retroativa não testado (a caixa deve ficar com as 2 linhas de antes).
- A execução em Itaguaí leva ~20 s por matrícula.
