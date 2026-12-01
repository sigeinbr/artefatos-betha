---
demanda: 2026-12-01-pirai-siope-campos-adicionais
veredito: aprovado
conferido_em: '2026-12-01'
entidade_contexto: PREFEITURA MUNICIPAL DE PIRAI
---

# Conferência: SIOPE 2023 - OFICIAL - Por parametros com os campos adicionais de Piraí

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Categoria profissional do campo "Categoria Profissional SIOPE" | colunas 12–13 (`codigo/descricao categoria profissional`), de `camposAdicionais.padrao.categoria_profissional_si` (constante `CAMPO_CATEGORIA`) | sim |
| 2 | Local de exercício do campo "Código do Local do Exercício" | colunas 7–8 (`codigo/descricao local exercicio`), de `padrao.codigo_do_local_do_exerci` (constante `CAMPO_LOCAL_EXERCICIO`). O original lia `local_de_exercicio_siope`, que não existe em Piraí | sim |
| 3 | Segmento do campo "Segmento de Atuação" | colunas 16–17 (`codigo/descricao segmento`), de `padrao.segmento_de_atuacao` (constante `CAMPO_SEGMENTO`) | sim |
| 4 | Manter layout, filtros e parâmetros do original | só mudaram as linhas que leem os 3 campos, a lista `camposMatriculas` (+ `codigo_do_local_do_exerci`) e a função nova `parteCampo` (código antes do 1º "-", descrição depois; não corta descrições com "-") | sim |

## Totais

| Medida | Script ajustado (v2) | Consulta independente | Diferença |
|---|---|---|---|
| Matrículas pagas nos organogramas Fundeb | 1.166 (176 no CSV + 990 com inconsistência) | 1.166 | 0 |
| Linhas do `dados.csv` (3 campos preenchidos) | 176 | 176 | 0 |
| Sem "Código do Local do Exercício" | 860 | 860 | 0 |
| Sem "Categoria Profissional SIOPE" | 634 | 634 | 0 |
| Sem "Segmento de Atuação" | 764 | 764 | 0 |

No CSV: 176 linhas, 31 colunas em todas, colunas de local/categoria/segmento sem nenhum vazio; 19 locais distintos, 6 categorias, 4 segmentos.

Consulta independente: `[AGENTE] Conferência - folha` (script 9390990, versão 4), executada no contexto de Piraí. Rota diferente do script: pega as matrículas de `Dados.folha.v2.remuneracoes` (10/2026, MENSAL/INTEGRAL), filtra pelo organograma **atual** da matrícula nas duas seleções Fundeb e lê os campos adicionais em `Dados.pessoal.v2.matriculas` (o script usa `historicoMatricula` na vigência da competência).

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Entidade de contexto | PREFEITURA MUNICIPAL DE PIRAI |
| Competência inicial / final | 10/2026 / 10/2026 |
| Tipo / Subtipo de processamento | Mensal / Integral |
| Fundeb 30% | FOLHA - Educ s/ Fund |
| Fundeb 70% | FOLHA - Fundeb |
| Cargos magistério, Eventos a excluir, Seleção avançada | vazios |

São os mesmos parâmetros da última execução do técnico no script original.

## Execuções

- `[AGENTE] SIOPE 2023 - OFICIAL - Por parametros (ajuste)` versão 2: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/33/script/9391113, Concluído (4 min 05 s)
- `[AGENTE] Conferência - folha` versão 4: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/33/script/9390990
- Diagnóstico das chaves: `[AGENTE] Debug campos adicionais SIOPE` (script 9391114)

## Observações para o técnico

- As 990 matrículas do arquivo `inconsistenciaSIOPE.txt` estão nos organogramas Fundeb mas não têm um ou mais dos 3 campos preenchidos no cadastro do funcionário em Piraí. Isso é cadastro, não erro do script; o comportamento (não gerar a linha e listar a inconsistência) é o do original.
- Como o original, quando há inconsistências o script devolve os dois arquivos (`inconsistenciaSIOPE.txt` e `dados.csv`).
- As chaves ficaram como constantes no topo do script (`CAMPO_LOCAL_EXERCICIO`, `CAMPO_CATEGORIA`, `CAMPO_SEGMENTO`). Para outra entidade, basta trocar ali.
- Os parâmetros antigos que guardavam chaves (`categoria_profissional`, `segmento_atuacao`, `codigo_do_local_de_exerci`...) continuam no script mas não são mais usados para esses 3 campos.
