---
demanda: 2026-12-14-porto-real-empresas-sem-nfse-municipio
veredito: aprovado
conferido_em: 2026-12-14
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: coluna de município no "Empresas sem emissão de NFS-e no período (CSV)"

## Requisitos × entrega

| # | Requisito | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | Coluna com o município da empresa | coluna `MUNICIPIO` (3ª), `NOME - UF` do endereço do cadastro econômico | sim |
| 2 | Resto igual ao script entregue | comparação linha a linha com o resultado do script original, mesmo período (abaixo) | sim |

## Código

- `original.groovy` = versão 9 do script 9393502 (SHA-256 do código lido pelo VISUALIZAR igual ao `script.groovy` da demanda de 2026-12-10).
- `script.groovy` = original + coluna. O código publicado na cópia (versão 2) foi conferido por SHA-256 contra este arquivo. `ferramentas/classificar.py` → `so_leitura`.

## Totais

Execuções da cópia `[AGENTE] ... (ajuste)` (9393910, versão 2) em PREFEITURA MUNICIPAL DE PORTO REAL, Optante = Todos. Arquivos lidos em memória pela página do Studio, nada baixado.

**01/12/2026 a 14/12/2026, contra a execução do script original (9393502, versão 9) com os mesmos parâmetros feita pelo técnico minutos antes:**

| Medida | Original | Cópia com município | Diferença |
|---|---|---|---|
| Linhas do CSV (com cabeçalho) | 6.236 | 6.236 | 0 |
| Linhas iguais, tirando a coluna `MUNICIPIO` | — | 6.236 de 6.236, na mesma ordem | 0 |
| Empresas no arquivo | 6.235 | 6.235 | 0 |
| CNPJs que emitiram nota | 1.857 | 1.857 | 0 |
| Notas consideradas | 16.895 | 16.901 | +6 (notas emitidas entre as duas execuções, de CNPJs que já tinham nota; não mudou a lista) |
| Linhas sem município | — | 0 | — |

**01/11/2026 a 30/11/2026:** 6.053 empresas (6.052 na conferência de 2026-12-10; os dados mudaram desde então: 9.184 econômicos lidos contra 9.181), todas as linhas com 6 colunas, 0 sem município, 348 municípios distintos. Os mais frequentes: Porto Real - RJ 2.336, São Paulo - SP 452, Rio de Janeiro - RJ 444, Resende - RJ 361, Volta Redonda - RJ 241, Barra Mansa - RJ 224.

## Observações para o técnico

- O município é o do **endereço do cadastro econômico** no Tributos. Muitas empresas da lista têm endereço fora de Porto Real (prestadores de outras cidades com inscrição no município). Se a prefeitura queria o município do endereço do contribuinte (pessoa), avise: é outra fonte.
- O ajuste está na cópia `[AGENTE] Empresas sem emissão de NFS-e no período (CSV) (ajuste)`: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/122/script/9393910. Para aplicar no script do cliente (9393502), copie o código da cópia para ele; os parâmetros são os mesmos.
