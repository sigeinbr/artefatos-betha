# Padrões que funcionam: Compras

Cada padrão cita onde foi visto (`exemplos/compras/<slug>`). Estes padrões vêm dos exemplos válidos; só os marcados como "validado" ou "confirmado" já foram testados numa demanda do agente.

## Esqueleto da fonte dinâmica

Os 112 relatórios seguem o mesmo esqueleto: `esquema`, `Dados.dinamico.v2.novo(esquema)`, buscas, `fonte.inserirLinha([...])` e `retornar fonte`. Listas dentro da linha (assinantes, itens) vão como `Esquema.objeto([...])` (72 fontes).

```groovy
esquema = [
  nomeFornecedor: Esquema.caracter,
  itemTotal: Esquema.numero,
  listaAssinaturas: Esquema.objeto([
    nome: Esquema.caracter,
    funcao: Esquema.caracter
  ]),
]
fonte = Dados.dinamico.v2.novo(esquema)
// ... buscas ...
fonte.inserirLinha(nomeFornecedor: ..., itemTotal: ..., listaAssinaturas: listaAssinaturas)
retornar fonte
```

Visto em: `relacao-de-vencedores`, `autorizacao-de-abertura-de-processo-rj`, `nota-de-solicitacao-de-compra-novo`.

## Ler os parâmetros

- Lista de seleção simples: `parametros.p_entidade.selecionado.valor`. Opcional: `parametros.p_processo?.selecionado?.valor ?: nulo`.
- Lista múltipla: `parametros.pEntidade.selecionados.valor`, usada com `in (${pEntidade.join(', ')})`. Lista de texto: `in ('${pModalidade.join("', '")}')`.
- Texto, número e data: `parametros.p_numeroProcesso.valor ?: nulo`.
- A descrição do item escolhido também vem: `parametros.p_processoAno.selecionado.descricao` (`controle-de-saldos-do-registro-de-preco`).

Alguns exemplos transformam a lista em texto tirando os colchetes, em vez de `join`:

```groovy
p_entidadeId = parametros.p_entidadeId.selecionados.valor?:nulo;
se(p_entidadeId) {
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("");
}
```

Visto em: `relacao-de-processos-administrativos-por-modalidade`, `atos-juridicos-3-1-5-participantes`, `nota-de-solicitacao-de-compra-novo`, `itens-desertos-rj`.

Nomes mais comuns: entidade (`p_entidade` 35, `pEntidade` 26, `p_entidadeId` 18), processo por lista (`p_processoAno` 18, `pProcesso` 9, `p_processo` 6), número/ano digitados (`p_anoProcesso` 11, `p_numeroProcesso` 4), assinantes (`pAssinantes` 15), responsável (`p_responsavel` 10), período (`pDataInicial`/`pDataFinal`, `p_dataInicial`/`p_dataFinal`).

## Filtrar o processo: pelo id da lista ou por número/ano

Dois jeitos aparecem.

**1. Parâmetro de lista de processos** (o valor é o `id` do processo). Filtro direto por id:

```groovy
p_processoAno = parametros.p_processoAno.selecionado.valor?:nulo;
criteriosProcesso   = "entidade.id = $p_entidadeId and id = $p_processoAno"      // em processosAdministrativos
filtroParticipantes = "processoAdministrativo.id = $p_processoAno"               // nos sub-recursos
```

Visto em: `ata-de-recebimento-e-abertura-de-documentacao-rj`, `autorizacao-de-abertura-de-processo-rj`, `itens-desertos-rj`, `ata-de-sessao-publica-licitacao-fracassada`, `atos-juridicos-3-1-5-participantes`.

**2. Número e ano digitados.** Sempre os dois juntos (o número repete a cada exercício), mais a entidade:

```groovy
filtroItens = "processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso and processoAdministrativo.numeroProcesso = $p_numeroProcesso and situacao in ('VENCEU','CREDENCIADO')"
criterioProcesso = "entidade.id = $p_entidadeId and parametroExercicio.exercicio = $p_anoProcesso and numeroProcesso = $p_numeroProcesso"
```

Visto em: `listagem-de-itens-vencedores-do-processo-administrativo`, `ata-de-reuniao-de-julgamento-de-propostas-com-assinante`, `ata-de-credenciamento-modelo-ii`, `atos-juridicos-3-1-4-importacao-itens-lotes`.

Nos itens do processo o caminho é outro: `configuracao.processoAdministrativo.id` (`relacao-dos-itens-dos-processos-rj`). Nas despesas do processo: `processoAdm.id` (`autorizacao-de-abertura-de-processo`).

## Vencedor: depende do tipo de julgamento

`formaJulgamento.tipoJulgamento` decide onde buscar:

- **ITEM**: `participantes.classificacoes` com `situacao in ('VENCEU','CREDENCIADO')`; a proposta vem em `itemPropostaParticipante(...)`.
- **LOTE**: a classificação traz o lote e o fornecedor; os itens saem de `participantes.itens` filtrando processo e fornecedor e comparando o número do lote.
- **GLOBAL**: o vencedor vem de `processosAdministrativoGlobal.participantes.itens`; os valores por item saem de `participantes.itens` com `participante.id`.

```groovy
for(def itemTipoJulgamento in idsProcessoAdmin){
  switch(itemTipoJulgamento.tipoJulgamento) {
    case 'ITEM': idsProcessoAdminItem << itemTipoJulgamento.id; break;
    case 'LOTE': idsProcessoAdminLote << itemTipoJulgamento.id; break;
    case 'GLOBAL': idsProcessoAdminGlobal << itemTipoJulgamento.id;
  }
}
filtroItens = "processoAdministrativo.id in (${idsProcessoAdminItem.join(', ')}) and participanteClassificacao.situacao in ('VENCEU','CREDENCIADO')";
```

Visto em: `demonstrativo-de-economicidade`, `listagem-de-itens-vencedores-do-processo-administrativo`, `controle-de-itens-licitados`, `relacao-de-processos-administrativos-por-modalidade`.

`CREDENCIADO` conta como vencedor (credenciamento/chamada pública). `relacao-de-vencedores` usa só `situacao = 'VENCEU'`.

**Confirmado na demanda 2026-11-27-itatiaia-economicidade-licitacoes** (lição `conhecimento/compras/licoes/2026-11-27-vencedor-por-forma-de-julgamento.md`):
- o filtro `participanteClassificacao.situacao` em `participantes.itens` só serve para ITEM;
- no LOTE ele não traz nada;
- no GLOBAL marca só uma linha do vencedor.

Use os três caminhos acima.

## Valor ou percentual (`formaEspecial`)

`valorUnitarioPercentual` guarda o valor unitário ou o percentual. Quando `formaJulgamento.formaEspecial` é de desconto/taxa, o relatório mostra o percentual (`percentualPropostoDecimal`) e usa `item.total` (estimado) como valor:

```groovy
if(tipoJulgamentoEspecial == "MAIOR_DESCONTO_ITEM" || tipoJulgamentoEspecial == "MAIOR_DESCONTO_TABELA" || tipoJulgamentoEspecial == "MENOR_ADICIONAL_TABELA" || tipoJulgamentoEspecial == "MENOR_TAXA_ADMINISTRATIVA"){
  tipoJulgamentoEspecial = "PERCENTUAL"
}else{
  tipoJulgamentoEspecial = "VALOR"
}
valorTotal: tipoJulgamentoEspecial == "VALOR" ? (itemItens.itemPropostaParticipante.valorTotal?:0.0) : (itemItens.itemPropostaParticipante.item.total?:0.0)
```

Visto em: `listagem-de-itens-vencedores-do-processo-administrativo`.

## Economicidade = estimado − proposta vencedora

O valor estimado do item é `item.total` (do processo); o contratado é o `valorTotal` da proposta vencedora em `participantes.itens`. Visto em: `demonstrativo-de-economicidade`.

**Economicidade por processo homologado (validado):** `demandas/2026-11-27-itatiaia-economicidade-licitacoes/fonte.groovy`.
- Parte de `atosFinais` (`HOMOLOGACAO_E_ADJUDICACAO`/`HOMOLOGACAO_RATIFICACAO`, `dhAto` entre aspas). Fica uma linha por processo, com a data do último ato no período.
- Separa os processos por `tipoJulgamento` e soma as propostas vencedoras pelos três caminhos.
- O estimado de cada item conta uma vez (lição `2026-11-27-estimado-do-item-uma-vez-so.md`).
- O previsto pode ser o dos itens homologados ou `valorTotalItens` do processo (parâmetro).
- O % do subtotal e do total geral é calculado no .jrxml sobre as somas.
- O agrupamento opcional usa um campo `grupo`, vazio quando não agrupa, e `printWhenExpression` no cabeçalho e no rodapé do grupo.

## Cotação: média, mediana e melhor preço já vêm prontos

`cotacoes.itens` traz `valorMedio`, `valorMediano`, `valorMelhor`, `mediaConfigurada` por item. O valor de cada fornecedor está em `cotacoes.participantes.itens` (`valorCotado` = unitário, `valorTotal`). Para listar só quem cotou: `valorCotado > 0`.

```groovy
criterioItens = "entidade.id = $p_entidadeId and id.cotacaoItem.cotacao.dataCotacao >= $p_DataInicial and id.cotacaoItem.cotacao.dataCotacao <= $p_DataFinal"
se (p_comCotacao == "sim") { criterioItens = criterioItens + " and valorCotado > 0"; }
se(p_numeroCotacao){ criterioItens += " and id.cotacaoItem.cotacao.numero = $p_numeroCotacao" }
```

Visto em: `relacao-de-coletas-de-precos-novo`, `quadro-comparativo-cotacao-de-preco-por-material`, `orcamento-estimado`.

A **média saneada** (descarta valores fora de média ± desvio padrão amostral e tira a média do resto) é calculada na fonte em `pmr-quadro-comparativo-cotacao-de-preco-por-material-rj` e `pos-cotacao-quadro-comparativo-cotacao-de-preco-por-material-rj`. O script `daniel-media-saneada` mostra que `cotacoes.itens` também tem `mediaSaneada`, `desvioPadrao`, `coeficienteVariacao`, `limiteInferior`, `limiteSuperior`.

## Saldo da ata = quantidade da ata − quantidade contratada

Os itens da ata vêm de `atasregistropreco.atasregistroprecoitem`; o consumo, de `Dados.contratos.v1.contratacoes.itens` (ou `solicitacoesFornecimento.itens`). Os dois se casam por uma chave processo/ano/fornecedor/item, e só contam contratações da entidade do processo (`entidadePA.id`):

```groovy
criteriosAtasItens = Criterio.onde("entidade.id").igual(pEntidadeId).
  e("numeroAta").contidoEm(listaAta).
  e("ataRegistroPreco.parametroExercicio.exercicio").igual(pAnoAta).
  e("fornecedor.id").contidoEm(listaFornecedor);
// ...
chaveContratacao = [numeroProcesso: ..., anoProcesso: ..., idFornecedor: itensContratacao.contratacao.fornecedor.id, numeroItem: itensContratacao.numero]
se(mapaItens[chaveContratacao]){
  mapaItens[chaveContratacao].qtdContratado += itensContratacao.quantidade;
  mapaItens[chaveContratacao].qtdSaldoAta -= itensContratacao.quantidade;
}
```

Ata vigente: `ataRegistroPreco.dataVencimento > Datas.hoje()`; se houver `dataNovoVencimento` com ano diferente de 1800, ela vale no lugar do vencimento.

Visto em: `saldo-da-ata-de-registro-de-preco-rj`, `controle-de-saldos-do-registro-de-preco`, `ata-de-registro-de-precos-periodo-de-vigencia`, `saldo-de-contratacoes-por-processo-administrativo` (este soma também aditivos, solicitações de fornecimento e recebimentos).

Cuidado: em `controle-de-saldos-do-registro-de-preco` o filtro `solicitacaoFornecimento.contratacao.id = $p_processoAno` está comentado como "filtro incorreto" (o id do processo não é o id da contratação). O exemplo filtra por `contratacao.numeroProcesso` e compara `contratacao.processoAdministrativo.idProcessoAdministrativo` no laço.

## Processos homologados no período: partir de `atosFinais`

```groovy
filtro = "entidade.id = $entidade and (tipoAto = 'HOMOLOGACAO_E_ADJUDICACAO' or tipoAto = 'HOMOLOGACAO_RATIFICACAO') and dhAto >= '$dataInicialFormat' and dhAto <= '$dataFinalFormat' "
```

com `dataInicialFormat = dataInicial.format("yyyy-MM-dd") + ' 00:00:00'`. Visto em: `processos-homologados-por-periodo-rj`, `relacao-das-compras-efetuadas-no-mes` (por mês, `tipoAto in (...)`), `relacao-dos-itens-dos-processos-rj` (busca os ids dos processos nos atos e depois os itens com `configuracao.processoAdministrativo.id in (...)`).

## Datas no critério

Campos só de data (`dataProcesso`, `dataCotacao`, `dataAta`, `dataVencimento`, `dataAssinatura`): `yyyy-MM-dd` **sem aspas**, como diz a lição `conhecimento/_geral/licoes/2026-11-26-data-sem-aspas-no-criterio-texto.md`.

```groovy
pDataInicial = parametros.pDataInicial.valor.format('yyyy-MM-dd')
criterioProcessos = "entidade.id in (${pEntidade.join(', ')}) and dataProcesso >= $pDataInicial and dataProcesso <= $pDataFinal"
```

Visto em: `relacao-de-processos-administrativos-por-modalidade`, `demonstrativo-de-economicidade`, `quadro-comparativo-cotacao-de-preco-por-material`, `relacao-de-atas-vigentes-rj`, `ata-de-registro-de-precos-periodo-de-vigencia`.

Campos de data **e hora** (`formaContratacao.dataAberturaEnvelope`, `dhAto`, `dataCriacao`, `dataHoraCriacao`): os exemplos usam dois formatos, e os dois estão em artefatos válidos:

- com espaço e **entre aspas**: `"formaContratacao.dataAberturaEnvelope >= '$p_dataInicio 00:00:00'"` (`agenda-de-licitacoes`, `processos-homologados-por-periodo-rj`, `relacao-dos-itens-dos-processos-rj`);
- com `T` e **sem aspas**: `pDataInicial.format("yyyy-MM-dd'T'00:00:00")` e `"formaContratacao.dataAberturaEnvelope >= ${dataInicial}"` (`relacao-dos-processos-administrativos`, `relatorio-de-logs-da-integracao-com-o-pncp`).

`relacao-dos-materiais-servicos-por-periodo` (`dataCriacao >= '${pDataInicial}'`) e `relacao-das-compras-efetuadas-no-mes` (`dhAto >= '$dataCriterioInicial'`, com `"$pExercicio-$pMesInicial-01T00:00:00"`) usam o formato com `T` **entre aspas**. Na dúvida, copie o formato do exemplo que usa o mesmo campo.

## Data vazia vem com ano 1800

Datas não preenchidas (`dataAberturaEnvelope`, `dhAto`, `dataNovoVencimento`, `dataContratacao` do DFD) vêm como 01/01/1800. Teste antes de formatar:

```groovy
dataAbertura: itemItens.processoAdministrativo.formaContratacao.dataAberturaEnvelope.ano != 1800 ? itemItens.processoAdministrativo.formaContratacao.dataAberturaEnvelope.format("dd/MM/yyyy") : "",
```

Visto em: `relacao-de-vencedores`, `ata-de-registro-de-precos-periodo-de-vigencia`, `relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd`.

## Critério base que traz tudo, e filtros opcionais com `+=`

Para montar filtros todos opcionais, os exemplos começam com uma condição sempre verdadeira e somam `" and ..."`:

```groovy
criteriosItens = "solicitacao.parametroExercicio.exercicio > 1800";
se(p_entidadeId) { criteriosItens += " and solicitacao.entidade.id in ($p_entidadeId)"; }
se(p_nrSolicitacao) { criteriosItens += " and solicitacao.codSolicitacao = $p_nrSolicitacao"; }
se(p_anoSolicitacao) { criteriosItens += " and solicitacao.parametroExercicio.exercicio = $p_anoSolicitacao"; }
```

Visto em 15 fontes, entre elas as 8 notas de solicitação (`nota-de-solicitacao-de-compra-novo` e variantes) e `orcamento-estimado` (`id.cotacao.parametroExercicio.exercicio > 1800`); `controle-de-itens-licitados` usa `id > 0`.

## Cabeçalho da entidade

```groovy
fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",
  campos: "nome, endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each { itemEntidades ->
  entidadeNome = itemEntidades?.nome ?: ""
  // ...
}
```

Visto em: `quadro-comparativo-cotacao-de-preco-por-material`, `relacao-de-vencedores`, `saldo-de-contratacoes-por-processo-administrativo`, `controle-de-itens-licitados`. Quando a busca já é no processo, os exemplos tiram o cabeçalho de `processoAdministrativo.entidade(...)` ou de `entidade(...)` do item.

## Assinantes

O padrão mais comum usa a fonte do **Contratos** e um parâmetro de lista com o grupo de assinatura. Sem parâmetro, fica uma linha "Assinatura do Responsável":

```groovy
pAssinantes = parametros.pAssinantes.selecionado ?: nulo;
assinantes = [[nome: "Assinatura do Responsável", cpfCnpj: "", funcao: ""]]
if(pAssinantes){
  assinantes.clear()
  fonteGruposAssinantes.busca(criterio:"grupoAssinatura.id = $pAssinantes", ordenacao:"ordem asc",
      campos: "ordem, grupoAssinatura(nome), responsavel(pessoa(nome), funcao)").each{ itemAssinantes ->
    assinantes << [nome: itemAssinantes.responsavel.pessoa.nome.toUpperCase(),
                   cpfCnpj: itemAssinantes.responsavel.pessoa.cpfCnpj, funcao: itemAssinantes.responsavel.funcao]
  }
}
```

`fonteGruposAssinantes = Dados.contratos.v1.gruposAssinantes` em 13 fontes. Visto em: `autorizacao-de-abertura-de-processo`, `autorizacao-de-abertura-de-processo-rj`, `nota-de-solicitacao-de-compra-novo`, `relacao-de-vencedores` (este usa `.selecionado?.valor`), `edital-dos-processos-administrativos`.

A variante das atas de registro de preço usa `Dados.compras.v1.gruposAssinantes` filtrando pelo **nome** do grupo (`grupoAssinatura.nome in ('Ata de registro de Preço', ...) and entidades.id = $entidade`) e para com `suspender` se não achar exatamente um. Visto em: `ata-de-registro-de-precos`, `custom-ata-de-registro-de-precos`, `ata-de-registro-de-precos-pmr`.

O prefeito, quando não há lista de assinantes, vem de `Dados.compras.v1.pessoas.responsaveis` com `cargo.nome in ('PREFEITO', 'PREFEITO MUNICIPAL')`.

## Parâmetro obrigatório e resultado vazio: `suspender`

```groovy
suspender('O parâmetro Processo / Ano é obrigatório');
suspender "Os filtros informados não retornaram nenhuma informação! Favor rever os filtros! "
```

17 fontes usam `suspender`. Visto em: `ata-de-reuniao-de-julgamento-de-propostas-unificado` (obrigatório), `ata-de-registro-de-precos` e `ata-de-registro-de-preco-v2` (sem resultado).

## Componentes importados

Algumas fontes dependem de componentes do Studio: `importar('utilidades.gerais')` (5 fontes de ata de registro de preço), `importar("custom_utilitarios_formatacoes_compras")`, `importar("util.convercao.htmltexto")` (texto da ata da sessão, que vem em HTML). Ao copiar uma fonte dessas, o componente precisa existir na entidade. Visto em: `ata-de-registro-de-precos`, `ata-de-recebimento-e-abertura-de-documentacao`.

## Relatórios com efeito colateral

`classificar.py` marca 8 fontes de relatório. Duas são falso alarme (`.put(` de mapa Groovy: `ata-da-sessao-publica-do-pregao-presencial-unificado`, `relatorio-para-publicacao-na-imprensa-oficial-processos-homologados`). As outras têm efeito real:
- `importacao-de-dados-de-dfd-layout-plano-de-compras-rj`: **a fonte faz POST e cria DFD** no Compras. Não executar no cliente.
- `ata-de-registro-de-precos`, `custom-ata-de-registro-de-precos`, `ata-de-registro-de-precos-pmr`, `ata-de-registro-de-preco-v2`, `ata-oficial-de-registro-de-precos-pm-resende`: `Notificacao.nova(...).para(usuario.id).enviar()` avisa o usuário quando falta a lista de assinantes ou os filtros não trazem nada, e depois chama `suspender`. Não copie a notificação para fontes `[AGENTE]`: o `suspender` sozinho basta.

## Scripts que gravam (não executar no cliente)

`ferramentas/classificar.py` em cada `script.groovy`: **40 gravam, 27 só leitura** (67 scripts). Os que gravam, por tipo:
- Importação de propostas e lances de pregão eletrônico (atualizam propostas, criam participantes e fornecedores): `bbmnet-importacao` (e `-rj`, `-mudanca-de-parametros`), `integracao-pregao-eletronico-*` (BLL, BNC, CompraBR, Licitanet), `integracao-licitar-digital`, `integracao-portal-de-compras-publicas`.
- Importação de autocotação: `importacao-autocotacao-cot`, `importacao-autocotacao-2-0-27-ou-superior-cot`.
- Envio à Transparência e ao Portal do Gestor: `envio-de-dados-ao-portal-da-transparencia`, `transparencia-cloud-envio-de-dados` (e `-pmr`, `-protocolo`), `portal-do-gestor-licitacoes`.
- PNCP: `envio-do-pca-ao-pncp`, `inserir-manualmente-dados-do-pncp-na-fonte`, `pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra`.
- Catálogo de materiais: `custom-ativar-itens-do-catalogo-de-materiais-e-servicos` (e `-saldo-no-almoxarifado`), `inativar-itens-do-catalogo-de-materiais-e-servicos`, `custom-importar-materiais-por-csv`, `migracao-de-grupos-e-classes` (DELETE), `custom-popular-dados-do-pca-no-cadastro-de-materiais`, `original-popular-dados-do-pca-no-cadastro-de-materiais`.
- Ajustes em processo, ata e contrato: `alterar-exige-registro-da-anvisa`, `alterar-tipo-da-cota-dos-itens-em-lote-rj`, `importar-lista-de-objetos-de-licitacao`, `custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura`, `reestimula-processo-adm`, `reestimula-contratos` (PUT).
- DFD, solicitações e permissões: `geracao-de-dfds-por-historico-de-contratacao`, `notificar-ausencia-de-vinculo-em-materiais-dfd` (`Email.novo`), `pedro-c-aprovador-de-solicitacoes-em-massa-para-migracao`, `custom-criar-grupos-de-permissoes-compras`.

Os "só leitura" são quase todos exportações que geram arquivo (`Arquivo.novo` + `Resultado.arquivo`): `bbmnet-exportacao-*`, `exportar-itens-do-processo-excel`, `gerar-itens-para-ata-de-*`, `tce-rj-sigfis-gerar-informes-mensais`, `cidades-gerar-arquivos-mensais`.

**O classificador não pega tudo.** Trate como "grava" mesmo marcados "só leitura":
- `classificacao-automatica-classificado-para-lance`: o código inteiro está entre `/*` e `*/`, por isso sai "só leitura". Descomentado, chama `Dados.compras.v1.processosAdministrativos.participantes.itens.atualizarProposta(...)` e muda a situação das propostas. O classificador pega esse método quando ele não está comentado: qualquer método de `Dados.*` que não seja `busca*` conta como "grava".
- `integracao-com-o-pncp`: exclui dados no PNCP por um componente importado (`importar("pncp_excluir")` → `util_exclusao.excluir(...)`).
- `deletar-dfd-em-massa`, `custom-lancar-materiais-em-solicitacao`, `importacao-de-csv-em-dfd`, `custom-adicionar-numero-do-processo-no-objeto`, `rotina-para-insercao-de-itens-nao-cotados`: o DELETE/POST/PATCH está **comentado**. Só leem como estão; descomentar faz gravar.

Use todos esses só como referência de código.
