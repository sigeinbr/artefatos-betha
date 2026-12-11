---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: e-Nota (Nota Fiscal Eletrônica, id 122 no Studio)
tipo: script_leitura
recebido_em: 2026-12-10
tecnico: gabriel.maia
---

# Empresas sem emissão de NFS-e no período (CSV)

## Pedido do cliente (texto original)

> monte um script que gere um csv no sistema de nota que traga as empresas com os dados (nome, cnpj, telefone e email) com os filtros (não emitiu nota da data ___ até ___, optante do simples ou não)

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Período de emissão | filtro | parâmetros `dataInicial` e `dataFinal` (Data, obrigatórios); notas de `notaEletronicaParc.notasFiscais` com `dhEmissao >= inicial and dhEmissao < final + 1 dia` |
| 2 | Só empresas que **não** emitiram nota no período | filtro | CNPJ do prestador (`dadosPrestador.inscricao`) sem nenhuma nota no período; não contam rascunho, nota rejeitada pelo ambiente nacional nem nota de homologação |
| 3 | Só empresas ativas no período | filtro | `tributos.economicos` de pessoa jurídica (CNPJ de 14 caracteres), início de atividade até a data final, situação ativa (Ativado, Início, Reinício, Provisório, Regular, Irregular) ou encerrada depois da data final |
| 4 | Optante do Simples | filtro + coluna | parâmetro `optanteSimples` (Todos / Sim / Não); último `tributos.movimentacoesSimples` com efeito até a data final ou, sem movimento, o `optanteSimples` do econômico |
| 5 | Colunas: nome, CNPJ, telefone, e-mail | coluna | do contribuinte do econômico; um CNPJ por linha |
| 6 | Arquivo CSV | arquivo | `EMPRESAS_SEM_NFSE_<AAAAMMDD>_<AAAAMMDD>.csv` (`;`, ISO-8859-1, quebra de linha Windows, com cabeçalho) + `RESUMO.txt`, no zip de mesmo nome |

## Decisões sobre ambiguidades

- Cliente para testar? → Porto Real (PREFEITURA MUNICIPAL DE PORTO REAL). O script fica na Custom, sistema e-Nota.
- "Sistema de nota" → e-Nota (Nota Fiscal Eletrônica).
- "Optante do Simples ou não" → parâmetro Todos/Sim/Não **e** coluna no CSV.
- Quais empresas entram? → as que estavam ativas no período informado e não emitiram nota.
- (do agente) "Ativa" vem do cadastro econômico do Tributos. O cadastro de contribuintes do e-Nota quase não tem situação preenchida (27.062 de 27.070 PJ sem situação), e o Tributos não guarda histórico, então vale a situação atual com a data da situação.
- (do agente) Nota cancelada ou substituída conta como emitida (a empresa emitiu no período).
- (do agente) Optante = situação do Simples na data final do período.

## Pedido complementar (2026-12-11)

"pega esse script aqui e cria no tributos tbm, testa dentro do sistema de tributos se sai com a mesma informação, cria com msm filtro, td igual, usa porto real de exemplo" (script 9393502). Resultado em `conferencia.md`, seção "Versão no Tributos": o Tributos não enxerga as notas do e-Nota.
