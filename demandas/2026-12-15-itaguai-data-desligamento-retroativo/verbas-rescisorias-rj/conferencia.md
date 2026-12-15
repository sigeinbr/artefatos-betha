# Conferência: Relatório de Verbas Rescisórias - RJ (ticket 67984)

Veredito: **aprovado para a matrícula 39232** (um caso, 01/04/2026 a 30/04/2026, processamento Integral). Falta provar o caso sem data retroativa.

## Artefatos [AGENTE] na Custom/Folha
- Relatório `[AGENTE] Relatório de Verbas Rescisórias - RJ (ajuste)` (id 3193515, versão 2), cópia do relatório 3180295.
- Fonte `[AGENTE] Fonte - Relatório de Verbas Rescisórias RJ (ajuste)` (script 9394259, versão 2), cópia do script 9362644.
- Nada flexibilizado; "Permite acesso externo" continua em Não.

## O que mudou
- Fonte: função `buscarDataRetroativa` (a mesma da 1.8), campo novo `dataDesligamentoRetroativoContrato` no esquema, no mapa de contrato e no mapa da linha. A matrícula já trazia `rescisao(motivoRescisao(id), data)`, então a busca não mudou.
- Layout (formulário TRCT): o campo "24 Causa do Afastamento" foi de 555 para 390 de largura; ao lado (x=390, 165 de largura) entrou uma caixa "Data Deslig. Retroativo eSocial". A caixa é sempre desenhada, mesmo vazia, para manter a grade do formulário.

## Evidência
Execução em PREFEITURA MUNICIPAL DE ITAGUAI, matrícula 39232: PDF de 1 página com "Data Deslig. Retroativo eSocial: 01/12/2025" e "28 Data de Afastamento: 01/04/2026" (igual à tela do Folha). Restante do formulário sem mudança visível.

## Limites
- Caso sem retroativa não testado (a caixa deve ficar vazia).
- A causa do afastamento saiu em branco para esta matrícula, tanto na cópia quanto (pela fonte) no original; não foi mexido.
- Causas muito longas cabem em 390 de largura, mas não foram testadas.
