---
demanda: 2026-12-11-porto-real-relatorio-empresas-sem-nfse
veredito: aprovado
conferido_em: 2026-12-11
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: Empresas sem emissão de NFS-e no período (relatório)

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | Modelo na tela de relatórios de notas do e-Nota | relatório `[AGENTE] Empresas sem emissão de NFS-e no período` (3193318) com natureza **Relatório de notas fiscais** | sim (natureza gravada; a tela só mostra depois de flexibilizado, ver observações) |
| 2 | Filtro de período de emissão da tela | parâmetros `dtEmissaoInicial` / `dtEmissaoFinal` (mesmos nomes e formato `'AAAA-MM-DD'` do "Listagem de notas fiscais (v2)") | sim |
| 3 | Empresas que NÃO emitiram nota no período | fonte `[AGENTE] Fonte - Empresas sem emissão de NFS-e no período` (9393676), mesma regra do script 9393502 | sim |
| 4 | Optante do Simples | parâmetro `optanteSimples` (`'SIM'`/`'NAO'`, vazio = todas) e coluna "Simples" | sim |
| 5 | Uma empresa por linha, bem tabelado | colunas Nome / razão social, CNPJ (formatado), Telefone, E-mail, Simples; ordem por nome | sim |
| 6 | Exportar em XLS direitinho | XLSX: linha 1 = cabeçalho das colunas; demais = uma empresa por linha; 5 colunas (A–E); 0 células mescladas; sem brasão, cabeçalho de página, rodapé nem total | sim (v3) |

## Totais

Período 01/11/2026 a 30/11/2026, em Porto Real. A referência é a conferência da demanda `2026-12-10-porto-real-empresas-sem-nfse` (script 9393502 × consulta independente 9393513: 6.052 = 6.052; 25 com Simples = SIM).

| Medida | Relatório | Referência | Diferença |
|---|---|---|---|
| Empresas (Simples vazio = todas), PDF v2 | 6.052 ("Total de empresas", 176 páginas) | 6.052 | 0 |
| Empresas com Simples = Sim, XLSX v3 | 25 linhas, todas "Sim" | 25 | 0 |

Planilha lida em memória na página do Studio (nada baixado; só contagens anotadas):

| XLSX v3 (Simples = Sim) | Valor |
|---|---|
| Linhas | 26 (1 cabeçalho + 25) |
| Colunas | 5 (A–E) |
| Células mescladas | 0 |
| CNPJ no formato 00.000.000/0000-00 | 25 de 25 |
| Aba | "Empresas sem NFS-e" |

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| dtEmissaoInicial | `'2026-11-01'` |
| dtEmissaoFinal | `'2026-11-30'` |
| optanteSimples | (vazio) / Sim |

## Execuções

- Fonte `[AGENTE] Fonte - Empresas sem emissão de NFS-e no período` (script 9393676) v2: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/122/script/9393676. v1 deu erro "A propriedade valor não existe. (Linha: 22)"; v2 Concluído (44 s).
- Relatório `[AGENTE] Empresas sem emissão de NFS-e no período` (3193318): https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/122/relatorio/3193318
  - v2, PDF, Simples vazio: Concluído (32 s), 6.052.
  - v2, XLSX, Simples = Sim: Concluído (20 s), filtro certo, mas a planilha veio com o cabeçalho da prefeitura e as colunas espalhadas (17 colunas, 91 células mescladas): as propriedades `export.xls.exclude.origin.*` não valem para XLSX.
  - v3 (com `export.xlsx.exclude.origin.*`), XLSX, Simples = Sim: Concluído, planilha limpa (tabela acima).

## Observações para o técnico

- A natureza é a mesma do "Listagem de notas fiscais (v2)", então o modelo aparece no "Selecionar modelo" da tela depois que você renomear e flexibilizar para o cliente. Teste a tela do e-Nota nessa hora: eu não posso publicar para o cliente.
- Na tela, use só o período de emissão (e, se quiser, o optante do Simples). Os outros filtros da tela (prestador, tomador, situação...) não têm efeito neste modelo.
- Para a planilha, escolha XLS ou XLSX na tela. O PDF tem o cabeçalho e o total; a planilha sai só com a tabela.
- A execução leva cerca de 30–45 s em Porto Real (lê todas as notas do período e o cadastro econômico).
