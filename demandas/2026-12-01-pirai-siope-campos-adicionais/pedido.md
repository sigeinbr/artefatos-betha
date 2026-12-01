---
cliente: Prefeitura de Piraí
entidade: PREFEITURA MUNICIPAL DE PIRAI
sistema: folha
tipo: script_leitura
recebido_em: 2026-12-01
tecnico: Eliel Ferreira
---

# SIOPE 2023 - OFICIAL - Por parametros: campos adicionais de Piraí

## Pedido do cliente (texto original)

> No cadastro de funcionários do Folha da prefeitura de Piraí tem os campos adicionais do SIOPE (Categoria Profissional SIOPE, Código do Local do Exercício, Segmento de Atuação). Na base da Folha da Custom existe o script "SIOPE 2023 - OFICIAL - Por parametros" que gera o arquivo do SIOPE com os campos adicionais vindos de outra fonte; preciso que altere para buscar dos campos adicionais que existem em Piraí.

Print do cadastro (sem dados pessoais): valores no formato `<código>-<descrição>`, ex.: "3-Docente habilitado em curso de licenciatura plena", "33142114-ESC MUN ...", "4-Fundamental 2".

## Requisitos

| # | Requisito | Tipo (coluna/filtro/grupo/total/ordenação) | Observação |
|---|---|---|---|
| 1 | Código e descrição da categoria profissional vindos de "Categoria Profissional SIOPE" do funcionário | coluna | colunas 12–13 do CSV |
| 2 | Código e descrição do local de exercício vindos de "Código do Local do Exercício" | coluna | colunas 7–8; o original lia `local_de_exercicio_siope`, que não existe em Piraí |
| 3 | Código e descrição do segmento vindos de "Segmento de Atuação" | coluna | colunas 16–17 |
| 4 | Manter o resto do layout, filtros e parâmetros do original | — | |

## Decisões sobre ambiguidades

- Alterar direto o script da Custom? → Não. Cópia `[AGENTE] SIOPE 2023 - OFICIAL - Por parametros (ajuste)` na Custom, testada no contexto de Piraí; o técnico aplica.
