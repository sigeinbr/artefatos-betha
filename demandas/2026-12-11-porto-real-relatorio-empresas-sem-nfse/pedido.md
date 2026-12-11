---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: e-Nota (Nota Fiscal Eletrônica, id 122 no Studio)
tipo: relatorio
recebido_em: 2026-12-11
tecnico: gabriel.maia
---

# Empresas sem emissão de NFS-e no período (relatório na tela de notas do e-Nota)

## Pedido do cliente (texto original)

> tem essa tela aqui, no nota eletronica, que gera relatórios, porque no nota n da pro cliente gerar o script, executar, enfim, pega essa tela, crias um modelo de relatório lá no gerenciador de relatório, com a natureza do listagem de notas fiscais pra aparecer ali, só que vc vai fazer o seguinte, tem um filtro na tela de periodo de emissão, você vai trazer todas empresas cadastradas que NÃO emitiram nota no periodo informado no filtro, assim como o script q vc fez pra mim ontem, só q em relatório, traz bem tabelado, uma empresa por linha, pro cliente conseguir exportar em xls direitinho

(Veio com um print da tela "Gerando relatório de notas fiscais" do e-Nota, com o modelo "Listagem de notas fiscais (v2)" selecionado.)

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Aparecer na tela "Gerando relatório de notas fiscais" do e-Nota | natureza | natureza **Relatório de notas fiscais**, a mesma do "Listagem de notas fiscais (v2)" (3193176) |
| 2 | Período de emissão da tela | filtro | parâmetros do relatório com os nomes da tela: `dtEmissaoInicial` e `dtEmissaoFinal` (Caracter, `'AAAA-MM-DD'` com aspas simples) → `p_dtEmissaoInicial`/`p_dtEmissaoFinal` da fonte |
| 3 | Só empresas que **não** emitiram nota no período | filtro | mesma regra do script 9393502 (demanda 2026-12-10-porto-real-empresas-sem-nfse) |
| 4 | Optante do Simples (o script tinha) | filtro + coluna | parâmetro `optanteSimples` da tela (lista `'SIM'`/`'NAO'`; vazio = todas) e coluna "Simples" |
| 5 | Uma empresa por linha, bem tabelado | layout | colunas Nome / razão social, CNPJ, Telefone, E-mail, Simples; ordem por nome |
| 6 | Exportar em XLS direitinho | layout | XLS/XLSX sem cabeçalho de página, rodapé nem total; só o cabeçalho das colunas na 1ª linha e uma empresa por linha, 5 colunas, sem células mescladas |

## Decisões sobre ambiguidades

- (do agente) Mesmas regras do script do dia anterior (empresas PJ ativas no período, CNPJ distinto, nota cancelada/substituída conta como emitida, Simples na data final). Por isso a fonte repete a lógica do script 9393502.
- (do agente) Os outros filtros da tela (prestador, tomador, situação etc.) não se aplicam a "empresas que não emitiram"; o relatório não declara esses parâmetros.
- (do agente) O PDF leva o cabeçalho padrão Custom (brasão, entidade, filtros) e o total de empresas; no XLS/XLSX esses blocos saem, para a planilha abrir limpa.
