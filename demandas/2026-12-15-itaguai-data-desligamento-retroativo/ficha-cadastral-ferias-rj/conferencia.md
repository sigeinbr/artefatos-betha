# Conferência: Ficha Cadastral de Funcionário com Informações de Férias - RJ (ticket 67984)

Veredito: **aprovado para a matrícula 39232** (um caso, competência 30/04/2026). Falta provar o caso sem data retroativa.

## Artefatos [AGENTE] na Custom/Folha
- Relatório `[AGENTE] Ficha Cadastral de Funcionário com Informações de Férias - RJ (ajuste)` (id 3193512, versão 2), cópia do relatório 3179406.
- Fonte `[AGENTE] Fonte - Ficha Cadastral de Funcionário com Informações de Férias RJ (ajuste)` (script 9394254, versão 2), cópia do script 9360271. A fonte importa o script `dados_historico_matricula`, que continua o mesmo.
- Nada flexibilizado; "Permite acesso externo" continua em Não.

## O que mudou
- Fonte: as mesmas cinco mudanças da 1.8 (função `buscarDataRetroativa`, campo no esquema, `motivoRescisao(id)` na busca da matrícula, cálculo após a rescisão, campo no mapa da linha). Aqui o campo vai só na linha de dados pessoais, não nas linhas de períodos aquisitivos.
- Layout: campo novo; Grupo Funcional de 464 para 250 de largura (y=173); rótulo "Deslig. Retroativo eSocial:" (x=340) e valor (x=475), fonte 9, só aparecem com valor.

## Evidência
Execução em PREFEITURA MUNICIPAL DE ITAGUAI, matrícula 39232, competência 30/04/2026, quebra vazia, sem dados históricos: PDF de 1 página com "Data Demissão: 01/04/2026" e "Deslig. Retroativo eSocial: 01/12/2025" (igual à tela do Folha). A seção de Férias aparece abaixo, sem mudança.

## Limites
Caso sem retroativa não testado; Grupo Funcional com 250 de largura; histórico (pHistorico = SIM) e quebras não testados.
