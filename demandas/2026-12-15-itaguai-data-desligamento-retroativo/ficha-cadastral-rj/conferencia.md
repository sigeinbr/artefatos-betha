# Conferência: Ficha Cadastral de Funcionário - RJ (ticket 67984)

Veredito: **aprovado para a matrícula 39232** (um caso). Falta provar o caso sem data retroativa.

## Artefatos [AGENTE] na Custom/Folha
- Relatório `[AGENTE] Ficha Cadastral de Funcionário - RJ (ajuste)` (id 3193510, versão 2), cópia do relatório 3179405.
- Fonte `[AGENTE] Fonte - Ficha Cadastral de Funcionário RJ (ajuste)` (script 9394252, versão 2), cópia do script 9360270.
- O código da fonte original é igual ao da 1.8, então valem as mesmas cinco mudanças (ver `../ficha-1-8/`). O .jrxml original também é idêntico ao da 1.8 (comparado byte a byte), então o `relatorio.jrxml` é o mesmo.
- Nada flexibilizado; "Permite acesso externo" continua em Não.

## Evidência
Execução em PREFEITURA MUNICIPAL DE ITAGUAI, matrícula 39232: PDF de 1 página com "Data Demissão: 01/04/2026" e "Deslig. Retroativo eSocial: 01/12/2025" (igual à tela do Folha). Resto da ficha sem mudança visível.

## Limites
Os mesmos da 1.8: caso sem retroativa não testado; grupo funcional reduzido para 250 de largura.
