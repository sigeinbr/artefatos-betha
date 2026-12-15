# Conferência - Histórico de Cargo Comissionado (ajuste)

Artefatos [AGENTE] (Custom/Folha): relatório 3193557 "[AGENTE] Histórico de Cargo Comissionado (ajuste)" (versão 4) e fonte 9394350 "[AGENTE] Fonte - Histórico de Cargo Comissionado (ajuste)".
Originais (cópias do técnico, sem edição): relatório 3193550, fonte 9394332.

## O que mudou
- Fonte: nova coluna `dtRescisaoRetroativa` (função `buscarDataRetroativa`, `rescisao(data, motivoRescisao(id))`, uma busca por matrícula+data de rescisão, com cache).
- Fonte: parâmetro opcional `matriculaSelecao` (lista múltipla, fonte "Listagem de matrículas" v2, valor = id). Quando informado, a consulta ao histórico traz só essas matrículas.
- Relatório: parâmetro `matriculaSelecao` criado, relacionado em "Parâmetros da fonte dinâmica" (o técnico fez o relacionamento e republicou), campo novo e linha "Deslig. retroativo eSocial: dd/mm/aaaa" abaixo de "Data de Resc.", só quando há valor (fonte 8, banda 50 -> 60).
- Histórico Funcional (3193548): verificado, não imprime rescisão/desligamento, sem ajuste.

## Execução (Itaguaí, Situação=Demitido, 01/12/2025 a 30/04/2026, Matrícula 39232)
- Classificador: `so_leitura`.
- Concluído em cerca de 6 s (sem o filtro de matrícula a execução passava de 4 min).
- 1 matrícula, 1 linha de histórico: Data de Resc. 01/04/2026; Deslig. retroativo eSocial 01/12/2025. Confere com o esperado.
- Não testado: linha sem rescisão (campo some pelo printWhen) e execução sem filtro de matrícula até o fim.

Veredito: aprovado para a matrícula 39232.
