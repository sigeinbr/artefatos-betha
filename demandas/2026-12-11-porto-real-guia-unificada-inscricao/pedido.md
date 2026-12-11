---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: tributos
tipo: relatorio
recebido_em: 2026-12-11
tecnico: gabriel.maia
---

# Guia Unificada com inscrição imobiliária na composição

## Pedido do cliente (texto original)

> Na prefeitura de Porto Real existe o Guia Unificada [PMPR]: pegue, copie pra Custom e faça uma versão que tenha a inscrição imobiliária junto do código do imóvel quando for imóvel (como na imagem anexada), realoque as colunas pra que caiba tudo certinho, e use o parâmetro Identificador de guia unificada 78436666.

## Requisitos

| # | Requisito | Tipo (coluna/filtro/grupo/total/ordenação) | Observação |
|---|---|---|---|
| 1 | Manter a "Guia Unificada [PMPR]" (relatório 3173689 de Porto Real, fonte "Fonte Guia Unificada [PMPR]" 9344097): mesmo cabeçalho, composição, totais, ficha de compensação e parâmetro `idGuiaUnificada` | layout | |
| 2 | Inscrição imobiliária junto do código do imóvel na coluna "Referente" quando o referente da linha é um imóvel | coluna | `Dados.tributos.v2.imoveis.inscricaoImobiliariaFormatada` |
| 3 | Realocar as colunas da composição para caber o texto novo | layout | |
| 4 | Testar com Identificador de guia unificada = 78436666 | teste | |

## Decisões sobre ambiguidades

- "Copiar para a Custom" → o artefato de Porto Real não pode ser editado nem baixado pelo editor (cria rascunho na entidade do cliente). A fonte PMPR é a "Fonte Guia Unificada [RJ]" da Custom (script 9343505) com duas mudanças (código do contribuinte em vez do id; bloqueio de dívida ajuizada). A cópia parte dos artefatos [RJ] da Custom e aplica essas duas mudanças (agente).
- Formato do texto → `<código do imóvel> - <inscrição imobiliária formatada>` na mesma célula do Referente; linhas que não são de imóvel ficam só com o código (agente).
