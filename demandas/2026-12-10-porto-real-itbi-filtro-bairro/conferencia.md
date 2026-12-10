---
demanda: 2026-12-10-porto-real-itbi-filtro-bairro
veredito: aprovado
conferido_em: 2026-12-10
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: Listagem de ITBI com filtro de bairro do imóvel

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Copiar "[Tributos] Listagem de ITBI" para a base Custom | relatório copiado (COPIAR) com o mesmo .jrxml, colunas e parâmetros; fonte copiada como `[AGENTE] Fonte - Listagem de ITBI` | sim |
| 2 | Filtro de bairro do imóvel | parâmetro do relatório "Bairro do imóvel" (lista simples, fonte "Listagem de bairros da entidade", valor `id`) → parâmetro `bairro` da fonte → `funcaoBairro`: imóveis com `bairro.id` escolhido × itens de ITBI do ano → `codigo in (...)` | sim |

## Totais

Rodada 1: ano de cadastro 2025, sem bairro (base).

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| ITBIs no ano | 59 páginas, último ITBI nº 233 | 233 ITBIs distintos nos itens do ano | 0 (coerente) |

Rodada 2: ano de cadastro 2025, bairro 12636 / LOTEAMENTO VILA VITÓRIA (id 6141836).

| Medida | Relatório (v3 e v4) | Consulta independente | Diferença |
|---|---|---|---|
| ITBIs listados | 16 (4 páginas × 4) | 16 ITBIs com imóvel nesse bairro | 0 |

Consulta independente: `[AGENTE] Conferência - tributos` (script 9391555, versão 8), execução de 2026-12-10 no contexto de Porto Real. Rota usada: o caminho inverso ao da fonte. Parte de todos os itens de ITBI do ano, busca o bairro de cada imóvel em lotes (`imoveis` com `id in (...)`) e conta os códigos de ITBI distintos por bairro. Saída: 233 ITBIs, 222 imóveis, 28 bairros. Os maiores são CENTRO (49) e LOTEAMENTO TERRA NOVA (34).

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Ano de Cadastro | 2025 |
| Bairro do imóvel | (vazio) / 12636 / LOTEAMENTO VILA VITÓRIA |

## Execuções

- Fonte `[AGENTE] Fonte - Listagem de ITBI` (script 9393308) versão 2: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9393308, publicada ("Script compilado com sucesso.")
- Relatório `[AGENTE] Listagem de ITBI` (relatório 3193153) versões 2, 3 e 4: https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/relatorio/3193153. Todas Concluído em Porto Real (42,7 s sem bairro; 6,9 s e 5,8 s com bairro).

## Observações para o técnico

- O original já lia `parametros.bairro` e `parametros.logradouro`, mas as funções `funcaoBairro` e `funcaoLogradouro` não existiam e o relatório não tinha esses parâmetros: os filtros nunca funcionaram. A cópia implementa só o bairro. O logradouro continua quebrado, como no original.
- A lista de bairros da entidade em Porto Real traz também bairros de endereços de fora do município (nomes como "*", "0", números) e nomes repetidos com e sem acento (ex.: dois "LOTEAMENTO VILA VITORIA", códigos 19979 e 12636). Isso vem do cadastro do cliente. Para achar o bairro, é melhor digitar parte do nome. O código aparece antes do nome para diferenciar os repetidos.
- ITBI sem imóvel urbano (rural, `imovel.id = 0`) não aparece quando o filtro de bairro é usado.
- Cabeçalho: a linha "Parâmetros" mostrava as listas como JSON (`{"valor":...,"descricao":...}`). Isso já acontecia no original com Imóvel, Vendedor e Comprador. O .jrxml da cópia limpa isso (v4).
