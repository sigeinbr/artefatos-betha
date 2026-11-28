# Padrões que funcionam: Contratos

Cada padrão cita onde foi visto (`exemplos/contratos/<slug>`). Estes padrões vêm dos exemplos válidos; só os marcados como "validado" ou "confirmado" já foram testados numa demanda do agente.

## Esqueleto da fonte dinâmica

Os 53 relatórios seguem o mesmo esqueleto: `esquema`, `Dados.dinamico.v2.novo(esquema)`, buscas, `fonte.inserirLinha(...)` e `retornar fonte`. Listas dentro da linha (itens, assinantes, empenhos) vão como `Esquema.objeto([...])` (18 fontes).

```groovy
esquema = [
  entidade_cnpj: Esquema.caracter,
  itens: Esquema.objeto([
    itemNumero: Esquema.caracter,
    itemQtd: Esquema.numero,
  ]),
]
fonte = Dados.dinamico.v2.novo(esquema)
// ... buscas ...
fonte.inserirLinha(valor)
retornar fonte
```

Visto em: `nota-de-recebimento`, `contratacoes-formais-com-saldo`, `acompanhamento-do-cronograma-contratual`.

## Ler os parâmetros

- Lista simples: `parametros.p_entidade.selecionado.valor`. Opcional: `parametros.pAssinantes.selecionado?.valor`.
- Lista múltipla: `parametros.p_contratacoes?.selecionados?.valor?:nulo`, usada com `in (${p_contratacoes.join(', ')})`. Lista de texto: `situacao in ('${pSituacao.join("','")}')` (`acompanhamento-das-contratacoes-e-aditivos`).
- Data: `parametros.pDataInicial?.valor?.format('yyyy-MM-dd')` (já formatada para o critério).
- Alguns exemplos tiram os colchetes da lista em vez de `join`: `("" + p_fornecedor).expressao(~/[\[\]]/).substituirPor("")` (`relatorio-de-saldos-das-contratacoes`).

Nomes mais comuns: entidade (`p_entidade` 18, `pEntidade` 14, `pEntidadeId` 7), fornecedor (`p_fornecedor` 9, `pFornecedor` 6), tipo de instrumento (`p_tipoInstrumento` 7), processo/ano digitados (`p_processo` 6, `p_ano` 7), contratação (`p_contratacoes` 5, `pNrContratacao` 3), organograma (`p_organograma` 6), período (`pDataInicial`/`pDataFinal`, `p_dataInicio`/`p_dataFim`, `p_dataInicial`/`p_dataFinal`), vigente (`p_vigente` 4), assinantes (`pAssinantes` 4).

**O valor da lista de contratações muda de relatório para relatório.** Em `contratacoes-formais-com-saldo` é o `id` (`id in (...)`); em `relacao-de-aditivos-rj` é o `sequencial` (`sequencial in ($contratacoes)`); em `solicitacao-de-empenho-antes-do-contrato` o parâmetro se chama `pContratoSequencial` mas entra como `contratacao.id`. Ao montar o parâmetro, confira a coluna "Valor" da fonte da lista.

## Filtrar a contratação, o processo e o fornecedor

**Por contratação** (o mais comum): pelo `id` da lista, ou pelo `sequencial` com a entidade.

```groovy
critCont = "entidade.id in ($p_entidade) and tipoInstrumento.exigeTermo = true"
se(p_contratacoes){ critCont += " and id in (${p_contratacoes.join(', ')})" }
```

```groovy
Dados.contratos.v1.contratacoes.busca(criterio:"entidade.id = $entidade and sequencial = $numContrato", ...)
```

Visto em: `contratacoes-formais-com-saldo`, `comprovante-de-contrato`, `interacoes-do-contrato`, `relacao-das-compras-diretas`. `saldo-de-contratacoes-modelo-ii` limita também `dataAssinatura` ao exercício quando filtra por `sequencial`.

**Por processo**: número e ano gravados na contratação, ou o id do processo do Compras.

```groovy
se(p_ano)      { criteriosItens += " and contratacao.anoProcesso = $p_ano"; }
se(p_processo) { criteriosItens += " and contratacao.numeroProcesso = $p_processo"; }
// ou, com a lista de processos do Compras:
filtroBase += " and processoAdministrativo.idProcessoAdministrativo in (${pProcessoAdministrativo.join(",")})"
```

Visto em: `relatorio-de-saldos-das-contratacoes`, `controle-de-saldo-por-organograma`, `acompanhamento-das-contratacoes-e-aditivos`, `relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma`.

**Por fornecedor**: `fornecedor.id in (...)` na contratação; `contratacao.fornecedor.id in (...)` nos itens. Visto em: `relacao-das-contratacoes`, `relatorio-de-saldos-das-contratacoes`, `relacao-de-contratos-rj`.

Nos sub-recursos o caminho muda: `contratacao.id` (itens, aditivos, despesas, responsáveis), `aditivo.contratacao.id` (itens do aditivo), `apostilamento.contratacao.id` (itens do apostilamento), `solicitacaoFornecimento.contratacao.id` (itens da SF e recebimentos), `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.sequencial` (itens do recebimento).

## Tipo de contratação: formal, ata, compra direta

- **Formal** (contrato com termo): `tipoInstrumento.exigeTermo = true`, com ou sem `tipoInstrumento.classificacao != 'ATA'` (`contratacoes-formais-com-saldo`, `relacao-das-contratacoes`). `conferencia-contratado-x-financeiro` lista as classificações: `in ('CONTRATO', 'CONTRATO_TERMO_INICIAL', 'CARTA_CONTRATO', 'COLABORACAO')`.
- **Compra direta**: `tipoInstrumento.classificacao != 'ATA' and tipoInstrumento.exigeTermo = false and origem = 'SEM_PROCESSO'` (`relacao-das-compras-diretas`). `relatorio-de-risco-de-fracionamento-de-despesas` usa `tipoInstrumento.classificacao = 'SEM_TERMO'`.
- Sem termo, `numeroTermo/ano` vem `0/0` (confirmado: atas e adesões também vêm 0/0 em Itatiaia; a demanda 2026-11-27-itatiaia-saldo-por-contrato mostra o número da ata ou "Seq. <sequencial>"). Atas têm `tipoInstrumento.exigeTermo = false`: para "formais e atas" use `(tipoInstrumento.exigeTermo = true or tipoInstrumento.classificacao = 'ATA')`. `relacao-de-vencimentos-de-contratos` mostra "Sem Termo"; `conferencia-contratado-x-financeiro` só procura empenho por contrato quando `numeroContratacao != 0`.

## Vigência e situação

**Vencimento efetivo** = `dataNovaVigenciaFinal` (prorrogação) quando preenchida; senão `dataFimVigencia`. No código, a data vazia vem com ano 1800:

```groovy
vencimentoContrato : ((Datas.ano(itemContratacoes.dataNovaVigenciaFinal) == 1800) ? itemContratacoes.dataFimVigencia : itemContratacoes.dataNovaVigenciaFinal)
```

No critério, os exemplos testam `is null`:

```groovy
dataPadrao = Datas.hoje().formatar('yyyy-MM-dd')
// a vencer
criterioContratacoes += " and ((dataNovaVigenciaFinal is null and dataFimVigencia > $dataPadrao) or (dataNovaVigenciaFinal > $dataPadrao))"
// vencidos
criterioContratacoes += " and ((dataNovaVigenciaFinal is null and dataFimVigencia < $dataPadrao) or (dataNovaVigenciaFinal < $dataPadrao))"
```

Visto em: `controle-de-vencimento-de-contratacoes`, `listagem-de-contratos-contendo-os-fiscais-de-contrato`, `listagem-de-contratos-contendo-os-fiscais-de-contrato-rj`, `relacao-das-contratacoes`, `acompanhamento-das-contratacoes`.

**Situação**:
- "Vigente" nos relatórios de saldo = `situacao = 'EXECUCAO'` (`contratacoes-formais-com-saldo`, `conferencia-contratado-x-financeiro`). Em `contratacoes-formais-com-saldo` o filtro por data está comentado e foi trocado pela situação.
- Contratos ainda não assinados ficam de fora com `situacao not in ('AGUARDANDO_ASSINATURA', 'AGUARDANDO_EXECUCAO', 'AGUARDANDO_TERMO')` (`conferencia-contratado-x-financeiro`, `contratacoes-formais-com-saldo-rj`).
- Cancelados: `situacao = 'CANCELADO'`; rescindidos: `situacao != 'RESCINDIDO'` (`acompanhamento-das-contratacoes`).
- `relacao-das-contratacoes` junta as duas coisas no "a vencer": `situacao = 'EXECUCAO' and (dataFimVigencia >= $dataAtual or (dataNovaVigenciaFinal is not null and dataNovaVigenciaFinal >= $dataAtual))`.

Cuidado: `saldo-da-contratacao-rj` considera vigente só por `contratacao.dataFimVigencia > Datas.hoje()` e ignora a prorrogação. Não copie esse teste.

## Vencimentos no período: contratações e aditivos de prazo

Um contrato prorrogado vence pela data do aditivo. Os exemplos buscam as duas coisas e juntam:

```groovy
dadosContratacoes = Dados.contratos.v1.contratacoes.busca(criterio: "entidade.id in ($p_entidades) and dataFimVigencia >= $dataAtual and dataFimVigencia <= ${dataLimite.format("yyyy-MM-dd")}", ...)
// para cada contratação, o último aditivo de prazo:
aditivos = Dados.contratos.v1.contratacoes.aditivos.busca(criterio: "contratacao.id = $idContratacao and tipoAditivo.classificacao in ('PRAZO', 'PRAZO_ACRESCIMO')", ...)
dadosAditivo = aditivos.max {it.dataFinalNova}
// e os aditivos cuja nova data cai no período:
Dados.contratos.v1.contratacoes.aditivos.busca(criterio: "entidade.id in ($p_entidades) and dataFinalNova >= $dataAtual and dataFinalNova <= ...", ...)
```

Visto em: `relacao-de-vencimentos-de-contratos`, `acompanhamento-das-contratacoes-e-aditivos` (este filtra `dataFinalNova is not null` e busca as contratações dos aditivos por `id in (...)`).

## Saldo do contrato

**Validado** em 2026-11-27-itatiaia-saldo-por-contrato (saldo por contrato na data final): não use `valorOriginal`/`valorAditivos`/`valorSolFornec` da contratação; some itens e movimentos. Ver `licoes/2026-11-27-totais-da-contratacao-nao-servem-para-saldo.md` e a fonte da demanda.

Dois jeitos aparecem.

**1. Campos já somados no item** (`contratacoes.itens`): `qtdAditivo`, `vlAditivo`, `qtdSolFornec`, `vlSolFornec`. O saldo sai direto. `tipoControleSaldo` diz se o item é controlado por quantidade (`Q`) ou valor (`V`):

```groovy
saldo    = (valorUnitario * quantidade + (vlAditivo - vlSolForcen));
saldoQtd = quantidade + (qtdAditivo - qtdSolFornec)
sTipoControleSaldo = contratacao.tipoControleSaldo?:""
if((sTipoControleSaldo == 'Q' && saldoQtd == 0.00) || (sTipoControleSaldo == 'V' && saldo == 0.00)){ continue; }
```

Visto em: `contratacoes-formais-com-saldo`, `contratacoes-formais-com-saldo-rj`, `conferencia-contratado-x-financeiro`. No nível da contratação há `valorOriginal`, `valorAditivos`, `valorSolFornec` (`relacao-das-contratacoes-contratos`, `relacao-das-contratacoes-por-organograma`).

**2. Somando cada movimento.** `relatorio-de-saldos-das-contratacoes` (e `-por-organograma-pms`) parte de `contratacoes.itens` e, por item:
- desconta as SF de repactuação (`solicitacaoFornecimento.repactuacao`), com o anulado já tirado (`quantidade - quantidadeTotalAnulada`);
- soma o recebido em `solicitacoesFornecimento.recebimentos.itens`, com período por `dataDefinitiva` ou `dataProvisoria`;
- trata os itens de aditivo `REAJUSTE` (novo valor unitário em `valorItem`) e `SUPRESSAO` (subtrai de `vlAditivo` e `qtdAditivo`);
- trata o apostilamento `REAJUSTE_PRECO` (novo `valorItem`, se for posterior ao último reajuste por aditivo) e soma `valorDiferencaItem`.

```groovy
criterioAditivo = "aditivo.contratacao.id = $idContratacao and contratacaoItem.numero = $numeroItem and aditivo.tipoAditivo.classificacao in ('REAJUSTE', 'SUPRESSAO')"
fonteItens.busca(ordenacao: "aditivo.dataAditivo asc", criterio: criterioAditivo, campos: "valorTotal, valorItem, quantidade, aditivo(dataAditivo, tipoAditivo(classificacao))").each{ itemAditivo ->
  if(!itemAditivo.aditivo.tipoAditivo.classificacao.equals("SUPRESSAO")){
    valorUnitarioPercentual = itemAditivo.valorItem
  }else{
    vlAditivo -= itemAditivo.valorTotal
    qtdAditivo -= itemAditivo.quantidade
  }
}
```

`saldo-da-contratacao-rj` monta um mapa por `[numeroContratacao: sequencial, numeroItem]` e soma separadamente contratado (itens + itens de aditivo), solicitado (itens da SF), anulado (`anulacao.itens`) e recebido (itens do recebimento).

**Supressão e demais tipos de aditivo (confirmado em 2026-11-27-itatiaia-saldo-por-contrato):** `vlAditivo` do item é líquido da supressão (11 de 12 contratos batem com acréscimo − supressão), não conta reequilíbrio/reajuste, cessão nem prazo com supressão. A regra por tipo está em `licoes/2026-11-27-alteracoes-por-tipo-de-aditivo.md`.

**Julgamento por desconto** (`contratacao.processoAdministrativo.formaEspecial`):
- `MAIOR_DESCONTO_TABELA`: usa `valorUnitarioOriginal` e recalcula o solicitado somando os itens da SF da contratação (`contratacoes-formais-com-saldo`, `relatorio-de-saldos-das-contratacoes`).
- `MAIOR_DESCONTO_ITEM`: busca o valor unitário em `Dados.compras.v1.processosAdministrativos.itens` (`configuracao.valorUnitario`). O filtro dos exemplos usa só `configuracao.processoAdministrativo.numeroProcesso`, sem ano nem entidade: acrescente os dois se for copiar.

**Por organograma**: `Dados.contratos.v1.saldoitemcontratoorganograma` traz a quantidade de cada organograma no item (`quantidade`, `quantidadeSolicitada`, `quantidadeAditivada`, `qtdAditivoSupressao`). Visto em: `controle-de-saldo-por-organograma`, `relatorio-de-saldos-das-contratacoes`.

## Aditivos: somar acréscimo, subtrair supressão

```groovy
se(adt.tipoAditivo.classificacao=='ACRESCIMO'||adt.tipoAditivo.classificacao=='PRAZO_ACRESCIMO'){
  mapaContratacoes[chaveAditivo].acrescimos += adt.valorAditivo;
}senao{
  se(adt.tipoAditivo.classificacao=='SUPRESSAO'||adt.tipoAditivo.classificacao=='PRAZO_SUPRESSAO'){
    mapaContratacoes[chaveAditivo].supressoes += adt.valorAditivo;
  }
}
```

Visto em: `relacao-de-contratos-rj`, `conferencia-contratado-x-financeiro`, `consumo-medio-de-materiais-contratados` (o mesmo com `quantidade` dos itens do aditivo).

## Datas no critério

Todos os relatórios do Contratos usam `yyyy-MM-dd` **sem aspas** nos campos de data (`dataAssinatura`, `dataFimVigencia`, `dataNovaVigenciaFinal`, `dataAditivo`, `dataFinalNova`, `dataApostilamento`, `dataSolicitacao`, `dataAnulacao`, `dataDefinitiva`, `dataProvisoria`), como diz a lição `conhecimento/_geral/licoes/2026-11-26-data-sem-aspas-no-criterio-texto.md`. Nenhuma fonte de relatório põe data entre aspas.

```groovy
critCont += " and dataAssinatura >= ${p_dataInicio.format('yyyy-MM-dd')}"
criterioRecebimentos += " and ((dataDefinitiva >= $parametroDtIni and dataDefinitiva <= $parametroDtFim) or (dataProvisoria >= $parametroDtIni and dataProvisoria <= $parametroDtFim))"
```

Visto em mais de 20 fontes, entre elas `conferencia-contratado-x-financeiro`, `relacao-de-aditivos-rj`, `relatorio-de-saldos-das-contratacoes`, `listagem-das-sfs-nao-enviadas-para-interacao-contabil`, `sancoes-administrativas`.

Variações que também estão em exemplos válidos:
- Data vazia vira 1800-01-01: `parametroDtIni = Datas.data(1800,01,01).formatar('yyyy-MM-dd')` (`relatorio-de-saldos-das-contratacoes`, `relacao-das-compras-diretas`).
- Mês/exercício montado como texto: `dataCriterioInicial = "$p_exercicio-$p_mes-01"` e o último dia calculado (`contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu`, `compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu`); ou direto `dataAssinatura >= $p_exercicio-01-01` (`saldo-de-contratacoes-modelo-ii`).
- Data **e hora** com aspas aparece só nos scripts do Monitor DF-e (`dataHoraEmissao >= '$dataformatada'`), que gravam.

`listagem-das-sfs-nao-enviadas-para-interacao-contabil` exige que as duas datas sejam do mesmo exercício e para com `suspender` se não forem.

## Critério base e filtros opcionais

```groovy
criteriosItens = "(contratacao.ano > 1800 or contratacao.ano is null)";
se(p_ano) { criteriosItens += " and contratacao.anoProcesso = $p_ano"; }
```

Visto em: `relatorio-de-saldos-das-contratacoes`; `relacao-de-aditivos-rj` usa `"1=1"`. Quando a lista de ids fica vazia, `acompanhamento-do-cronograma-contratual` usa `"1=0"` para a busca não trazer tudo. `relacao-das-contratacoes` testa `criterio.equals('')` antes de cada `" and "` (mais longo; prefira a condição sempre verdadeira).

## Listas grandes no `in (...)`: `collate`

```groovy
mapContratos.keySet().toList().collate(200).each{ lote ->
  Dados.contratos.v1.contratacoes.aditivos.busca(criterio: "contratacao.id in (${lote.join(",")})", ...)
}
```

Lotes de 50 a 200 ids. Visto em: `acompanhamento-das-contratacoes-e-aditivos`, `relacao-das-contratacoes`, `consumo-medio-de-materiais-contratados`, `relacao-das-solicitacoes-de-fornecimento-e-empenhos` (50).

## Vínculo com empenhos da Contabilidade

Dois caminhos, muitas vezes usados juntos.

**1. Pelo Contratos** (empenhos gerados pela integração): `interacoesContabilidade.desdobramentos` já contabilizados.

```groovy
filtroDesdobramentos = "empenhoContabil.integracaoContabil.contratacao.id = $k and situacao in ('CONTABILIZADO_MANUALMENTE','CONTABILIZADO_AUTOMATICAMENTE')"
fonteDesdobramentos.busca(criterio: filtroDesdobramentos, campos: "empenhoContabilidade(entidade(id), numeroEmpenho, id, anoEmpenho, valorEmpenho), ...")
```

**2. Pela Contabilidade** (pega também empenhos lançados direto lá): `Dados.contabilidade.v1.empenhos` pelo par termo/ano do contrato, que pode estar em `contrato` ou em `processoAdministrativo.contrato`, mais o credor:

```groovy
criterioEmpenho = "((contrato.anoContratacao = $iContratacoes.ano and contrato.numeroContratacao = $iContratacoes.numeroTermo) or (processoAdministrativo.contrato.anoContratacao = $iContratacoes.ano and processoAdministrativo.contrato.numeroContratacao = $iContratacoes.numeroTermo)) and entidade.id in ($pEntidadeId) and ((credor.credorJuridica.pessoaJuridica.cnpj = '$iContratacoes.fornecedor.pessoa.cpfCnpj') or (credor.credorFisica.pessoaFisica.cpf = '$iContratacoes.fornecedor.pessoa.cpfCnpj')) and numeroCadastro.numero is not null"
```

`numeroContratacao` da Contabilidade = `numeroTermo` do Contratos; `anoContratacao` = `ano`. Visto em: `relacao-das-contratacoes-com-empenhos-contratos-x-contabil`, `contratacoes-formais-com-saldo` (junta os dois caminhos e tira os repetidos pelo id do empenho), `conferencia-contratado-x-financeiro` (busca também por `processoAdministrativo.id`, e faz `contrato` e `processoAdministrativo.contrato` em duas buscas), `acompanhamento-do-cronograma-contratual` (monta um `or` com todos os pares termo/ano). O CPF/CNPJ vai entre aspas em `relacao-das-contratacoes-com-empenhos-contratos-x-contabil` e sem aspas em `contratacoes-formais-com-saldo`; entre aspas é o seguro para texto.

**Valores do empenho**, depois de ter os ids:
- `movimentacaoBalanceteMensalDespesa` com `empenho.id in (...)` → `valorEmpenhado`, `valorLiquidado`, `valorPago`, e `empenho.data` para cortar na data de referência (`conferencia-contratado-x-financeiro`, `relatorio-de-verificacao-de-inconsistencias`).
- `balanceteAnualEmpenhos` por `entidade.id`, `empenho.numeroCadastro.numero` e `exercicio.ano` (`contratacoes-formais-com-saldo`).
- `balanceteMensalEmpenhos` com `mes`, para acompanhar mês a mês (`acompanhamento-do-cronograma-contratual`).
- Liquidado = `liquidacoesEmpenhos.valor` − `anulacoes.liquidacoesEmpenhos.anulacao.valor` (`relacao-das-contratacoes-com-empenhos-contratos-x-contabil`).

"Saldo a contratar" nos exemplos = valor contratado (itens + aditivos) − valor empenhado (`mapaContratacoes[k].put("saldoContratar", v.valorContratacao - valorEmpenhado)`).

**SF sem empenho**: busca as SF do período, busca os desdobramentos do mesmo período e mostra as SF que não aparecem neles (`listagem-das-sfs-nao-enviadas-para-interacao-contabil`). SF empenhadas partem dos empenhos da Contabilidade no período e casam com `desdobramentos` por `numeroEmpenho in (...)` (`relacao-de-solicitacoes-de-fornecimento-empenhadas`).

## Cabeçalho da entidade

```groovy
fonteEntidades = Dados.contratos.v1.entidades;
fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades.cnpj ? ("CNPJ: " + formataCpfCnpj(itemEntidades.cnpj)) : "";
}
```

Visto em: `nota-de-recebimento`, `relacao-das-contratacoes`, `acompanhamento-do-cronograma-contratual`, `atestado-de-capacidade-tecnica`. Quando a busca principal já é na contratação ou no item, os exemplos tiram o cabeçalho de `contratacao.entidade(...)` (`relatorio-de-saldos-das-contratacoes`, `relacao-das-contratacoes-rj`). 7 fontes têm uma função `formataCpfCnpj` local (11 ou 14 dígitos).

## Assinantes

```groovy
pAssinantes = parametros.pAssinantes.selecionado?.valor
fonteGruposAssinantes.busca(criterio: "grupoAssinatura.id = $pAssinantes", campos: "responsavel(pessoa(nome, cpfCnpj), funcao, complementoFuncao)").each{ itemGruposAssinantes ->
  listaAssinaturas << [
    nome: itemGruposAssinantes.responsavel.pessoa.nome,
    funcao: itemGruposAssinantes.responsavel.funcao,
    complemento: itemGruposAssinantes.responsavel.complementoFuncao
  ]
}
```

`fonteGruposAssinantes = Dados.contratos.v1.gruposAssinantes`. Visto em: `nota-de-recebimento`, `solicitacao-de-fornecimento-novo`, `solicitacao-de-empenho-antes-do-contrato`, `sancoes-administrativas`. `solicitacao-de-anulacao-rj` filtra também `entidades.id = $p_entidade`. `acompanhamento-do-cronograma-contratual` usa `id = $pAssinantes`: confira o parâmetro antes de copiar. É o mesmo padrão usado pelo Compras (`conhecimento/compras/padroes.md`, "Assinantes").

## Fiscais e responsáveis do contrato

```groovy
criterioResponsaveis = "entidade.id = $r_entidade and contratacao.ano = $r_ano and contratacao.numeroTermo = $r_termo and contratacao.numeroProcesso = $r_processo and tipoResponsavelContrato.classificacao = '$r_tipo'"   // r_tipo = "FISCAL"
```

Visto em: `listagem-de-contratos-contendo-os-fiscais-de-contrato`, `-rj`. Com vários contratos, `relacao-das-contratacoes` e `acompanhamento-das-contratacoes-e-aditivos` buscam `contratacoes.responsaveis` com `contratacao.id in (...)` em lotes. Sem fiscal, `contratacoes-formais-com-saldo-rj` mostra "SEM FISCAL".

## Parâmetro obrigatório e resultado vazio: `suspender`

```groovy
suspender("É obrigatório preencher o numero do processo OU os sequenciais das contratações");
suspender "As datas inicial e final devem pertencer ao mesmo exercício. Favor revisar os parâmetros!"
```

Só 4 fontes usam `suspender`: `saldo-de-contratacoes-modelo-ii`, `listagem-das-sfs-nao-enviadas-para-interacao-contabil`, `solicitacao-de-fornecimento-rj-v2` (bloqueia a nota se o saldo bloqueado não bate com a SF), `lista-de-publicacoes-dom-sc`.

## Componentes importados

`importar "utilitarios_custom"` (`contratacoes-formais-com-saldo-rj`), `importar("utilitarios.extenso").valorPorExtenso` (`relatorio-para-publicacao-na-imprensa-oficial-contratos`). Os scripts de integração contábil usam `Scripts.utilitario_integracao_contabilidade.importar()`. Ao copiar, o componente precisa existir na entidade.

## Erros nos exemplos (não copie)

- `comprovante-de-contrato`: `Dados.compras.v1.processosAdministrativos.busca(criterios:"id = c.processoAdministrativo.id", ..., primeiro:true)`. A chave é `criterios` (com "s") e o valor não tem `$`, então o filtro não vale: a busca devolve o primeiro processo que vier. O certo seria `criterio: "id = ${c.processoAdministrativo.idProcessoAdministrativo}"`.
- `nota-de-recebimento` e `solicitacao-de-fornecimento-novo`: `tipoAto in ('HOMOLOGACAO_E_ADJUDICACAO', 'HOMOLOGACAO_E_ADJUDICACAO')` repete o mesmo valor e perde `HOMOLOGACAO_RATIFICACAO` (dispensa/inexigibilidade). `solicitacao-de-empenho-antes-do-contrato` e `saldo-de-contratacoes-modelo-ii` usam os dois tipos.
- `saldo-da-contratacao-rj`: vigente só por `dataFimVigencia` (ver "Vigência e situação").
- `contratacoes-formais-com-saldo` e variantes: o valor unitário de `MAIOR_DESCONTO_ITEM` vem de uma busca só por número do processo (ver "Saldo do contrato").

## Relatórios com efeito colateral

`python ferramentas/classificar.py` marca 6 fontes de relatório. Cinco são falso alarme; só uma tem efeito real:
- `conferencia-contratado-x-financeiro` (linhas 411–414), `contratacoes-formais-com-saldo` (381–384), `contratacoes-formais-com-saldo-rj` (480–483), `relatorio-de-verificacao-de-inconsistencias` (314–317): **falso alarme**. São `mapaContratacoes[k].put("valorEmpenhado", ...)` num mapa Groovy criado com `mapaContratacoes = [:]`. Nenhuma chamada externa.
- `contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu` (linhas 154 e 180): **falso alarme**. A variável `bsolicitFornec` recebe `Dados.contratos.v1.contratacoes` na linha 80 e depois é reaproveitada como nome do item do `percorrer`; o classificador lê `bsolicitFornec.dataAssinatura.format(...)` como operação de tema. É só formatação de data.
- `lista-de-publicacoes-dom-sc`: **efeito real**. A fonte chama a API do Diário Oficial dos Municípios de SC (`Http.servico(...).GET()`) com usuário e senha do cliente lidos de variáveis de ambiente (`Variavel.usuario_DOM`, `Variavel.senha_DOM`) e, se a API não responder, envia `Notificacao.nova(...).para(usuario.id).enviar()` antes do `suspender`. O GET em si só lê, mas usa credencial do cliente num serviço externo e dispara notificação. Não executar no cliente; não copie a notificação para fontes `[AGENTE]`.

Nenhuma outra fonte de relatório do Contratos usa `Http`, `Email`, `Notificacao` ou `Scripts.*.executar`.

## Scripts que gravam (não executar no cliente)

`ferramentas/classificar.py` em cada `script.groovy`: **21 gravam, 1 só leitura** (22 scripts). Os que gravam, por tipo:
- Integração com a Contabilidade (criam dados de integração com `Dados.contratos.v1.integracoesContabeisDados.cria(...)`): `integracao-contabil-rj`, `interacao-contabil-empenho`, `interacao-contabil-empenho-compras-diretas`, `interacao-contabil-empenho-sem-enviar-id-bloqueio` (estes três também enviam `Notificacao`), `interacao-contabil-anulacao-de-empenho`, `interacao-contabil-anulacao-de-empenho-rj`, `interacao-contabil-liquidacao`, `interacao-contabil-liquidacao-com-comprovantes`, `interacao-contabil-em-liquidacao`, `interacao-contabil-em-liquidacao-com-comprovantes`.
- Integração com Almoxarifado e Patrimônio (`integracoesAlmoxarifadoDados.cria`, `integracoesPatrimonioDados.cria`): `interacao-com-o-almoxarifado-cloud`, `interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis`, `interacao-com-o-patrimonio-cloud`.
- Gravação pela API do Contratos (`Http.servico(...).chaveIntegracao(...).POST(...)`): `alimentar-recebimento-de-solicitacoes-de-fornecimento-conforme-saldo` (cria recebimentos e itens nas SF), `rotina-para-fazer-a-copia-de-despesa-dos-contratos` (cria despesas na contratação do exercício de destino).
- Notas fiscais do Monitor DF-e (criam comprovantes e tipo de comprovante, mandam `Email` e `Notificacao`): `inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades`, `inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades`.
- Diário Oficial dos Municípios de SC (POST com credencial do cliente): `comunica-dom-sc` (publica atos no DOM), `cancelar-publicacao-agendada-dom-sc`.
- E-mail: `contratos-a-vencer` (`Email.novo` aos responsáveis dos contratos que vencem em 30 dias).
- Permissões: `custom-criar-grupos-de-permissoes-contratos` (POST na plataforma de autorizações, cria grupos de permissões).

O "só leitura" é `relacao-de-materiais-e-servicos-excel`: lê `Dados.compras.v1.materiais` e gera um CSV (`Arquivo.novo` + `Resultado.arquivo`).

Use todos esses só como referência de código.
