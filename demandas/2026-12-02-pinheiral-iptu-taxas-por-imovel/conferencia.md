---
demanda: 2026-12-02-pinheiral-iptu-taxas-por-imovel
veredito: aprovado
conferido_em: 2026-12-02
entidade_contexto: PREFEITURA MUNICIPAL DE PINHEIRAL
---

# Conferência: IPTU e taxas por imóvel, com alíquota

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Inscrição imobiliária | coluna `inscricaoImobiliaria` (`imovel.inscricaoImobiliariaFormatada`) e `codigoImovel` | sim |
| 2 | IPTU praticado (valor lançado, sem desconto) | coluna `iptu`, em negrito: soma de `lancamentos.receitas.valorLancado` da receita de abreviatura IPTU | sim |
| 3 | Alíquota usada no cálculo do ano | coluna `aliquota`: campo adicional do imóvel "ALIQUOTA APLICADA" do exercício, gravado pelo cálculo | sim |
| 4 | Taxas em separado, uma coluna por receita | colunas `taxaExpediente` (EXP), `taxaColeta` (TSC), `taxaLimpeza` (TSL), `contribuicaoIluminacao` (CIP) e `outrasReceitas` (qualquer receita nova) | sim |
| 5 | Total lançado do imóvel | coluna `total` (soma de todas as receitas do lançamento) | sim |
| 6 | Exercício, padrão o ano corrente | parâmetro `p_ano` opcional; em branco, a fonte usa `Datas.ano(Datas.hoje())` | sim |
| 7 | Só imóveis com IPTU lançado no ano, sem cancelados | critério `ano = p_ano and simulado = 'NAO' and idCreditoTributario = <IPTU> and dhCancelamento is null` | sim |
| 8 | Uma linha por imóvel, sem quebras, exportável em XLSX | uma linha por imóvel, `isIgnorePagination`, propriedades de exportação XLS (tipo de célula, sem espaços vazios, cabeçalho congelado) | sim |
| 9 | Ordenação por inscrição imobiliária | `sort` pela inscrição na fonte | sim |

## Totais

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| Número de imóveis | 11.587 | 11.587 (11.587 lançamentos ativos) | 0 |
| IPTU | 3.697.742,56 | 3.697.742,56 | 0 |
| Taxa de expediente (EXP) | 62.569,80 | 62.569,80 | 0 |
| Taxa de coleta (TSC) | 259.728,74 | 259.728,74 | 0 |
| Taxa de limpeza (TSL) | 363.988,80 | 363.988,80 | 0 |
| Contribuição de iluminação pública (CIP) | 369.864,48 | 369.864,48 | 0 |
| Outras receitas | 0,00 | nenhuma outra receita encontrada | 0 |
| Total lançado | 4.753.894,38 | 4.753.894,38 | 0 |
| Imóveis com alíquota | todos | 11.587 com "ALIQUOTA APLICADA" em 2026 | 0 |

Consulta independente: `[AGENTE] Conferência - tributos` (script 9391555, versão 2), executado em PREFEITURA MUNICIPAL DE PINHEIRAL: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9391555. Rota usada: soma direta por receita (abreviatura + id + descrição) sobre todos os lançamentos do filtro, sem o mapa por imóvel da fonte. Essa rota listou as receitas existentes e assim revelou a CIP, que na primeira versão caía em "outras receitas". O número de imóveis foi contado à parte (imóveis distintos).

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Exercício | 2026 (execução da versão 3) |
| Exercício | em branco, que vira o ano corrente, 2026 (execução da versão 4); mesmos totais |

## Execuções

- Fonte `[AGENTE] Fonte - IPTU e taxas por imóvel` versão 8: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9391552, Concluído (pela execução do relatório)
- Relatório `[AGENTE] IPTU e taxas por imóvel` versão 4: https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/relatorio/3192607, Concluído (as versões 3 e 4 rodaram em Pinheiral)

## Observações para o técnico

- **CIP em coluna própria.** O pedido falava em "taxas"; a Contribuição de Iluminação Pública é lançada junto com o IPTU, por isso também ganhou coluna, e o total lançado a inclui. Se o cliente quiser o total só de IPTU + taxas, basta tirar a CIP do `total` na fonte.
- **"Outras receitas"** fica zerada em 2026. Existe para que uma receita nova, em outro exercício, não suma do total sem aviso.
- **Alíquota.** Vem do campo adicional "ALIQUOTA APLICADA" do imóvel no ano (0,50% ou 1,00% em 2026), que o cálculo do IPTU de Pinheiral grava. Na memória do cálculo (`calculosTributarios.camposAdicionais`) não havia valor.
- **Campos "VALOR IPTU" e "VALOR TOTAL LANCADO" do imóvel não batem com o lançado.** Somam 3.636.749,39 e 4.987.926,97, contra 3.697.742,56 e 4.753.894,38 lançados. Provavelmente o campo é regravado por cálculos posteriores, como simulações ou revisões. O relatório usa o valor **lançado**, como foi decidido. Se o cliente comparar com esses campos, a diferença vem daí.
- **Exercício em branco.** A linha "Filtros" do cabeçalho não mostra o ano usado; o parâmetro tem a dica "Deixe em branco para usar o ano corrente".
- **Execução.** O cliente executa em XLSX pelo botão OPÇÕES do diálogo de execução (formato de saída). O layout tem uma página só, sem quebras, para virar planilha limpa.
