utilitarios = Scripts.utilitarios_contabil_cloud.importar()

esquema = [
  entidade: Esquema.caracter,
  contaBancariaEntidadeId: Esquema.inteiro,
  contaBancariaEntidadeDescricao: Esquema.caracter,
  contaNumero: Esquema.caracter,
  contaBanco: Esquema.caracter,
  valorSaida: Esquema.numero,
  valorEntrada: Esquema.numero,
  historico: Esquema.caracter,
  historicoRecurso: Esquema.caracter,
  boletim: Esquema.caracter,
  receitaId: Esquema.inteiro,
  receitaNumero: Esquema.caracter,
  dataMovimentacao: Esquema.data,
  dataSaldoAnterior: Esquema.caracter,
  saldoAnterior: Esquema.numero,
  saldoAnteriorC: Esquema.numero,
  saldoAnteriorA: Esquema.numero,
  tipoEntradaSaida: Esquema.caracter,
  transacaoTipo: Esquema.caracter,
  numeroCheque: Esquema.caracter,
  credor: Esquema.caracter,
  credorId: Esquema.inteiro,
  numBancaria: Esquema.caracter,
  especificacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ])),
  qtdContas: Esquema.inteiro,
  tipoConta: Esquema.caracter,
  tipoAplic: Esquema.caracter,
  tipoAplicDesc: Esquema.caracter,
  numeroPacote: Esquema.inteiro,
  idRegistro: Esquema.inteiro,
  tipoRegistro: Esquema.caracter
];

fonteDinamica = Dados.dinamico.v2.novo(esquema)

entidade         = parametros.entidade.selecionado.valor;
data_ini         = parametros.data.valor;
data_fin         = parametros.data_fin.valor.format("yyyy-MM-dd");
ano_ini			 = parametros.data.valor.ano
ano_fin 		 = parametros.data_fin.valor.ano
p_quebra         = parametros.p_quebra.selecionado.valor;
p_documentoPagamento = parametros.p_documentoPagamento.selecionado.valor;
p_ordemBancaria  = parametros.p_ordemBancaria.selecionado.valor;
p_cheques        = parametros.p_cheques.selecionado.valor;
p_agrupaCredores = parametros.p_agrupaCredores.selecionado.valor;
p_recursos       = parametros.p_recursos.selecionado.valor;
p_numRecurso     = parametros.p_numRecurso?.selecionados?.valor?:nulo;
pTipoConta       = parametros.pTipoConta?.valor?:nulo;
pContasSemMov    = parametros.pContasSemMov?.valor?:nulo;
p_categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:null;
pSituacaoConta = parametros.pSituacaoConta?.selecionado?.valor?:null;
p_especificacao = parametros.pDemonstrarEspecificacao.selecionado.valor ?: "NAO"

pAgrupaTipoConta = parametros.pAgrupaTipoConta?.valor?:nulo;
pAgrupaTipoAplic = parametros.pAgrupaTipoAplic?.valor?:nulo;

pAgruparPacotePagamento = parametros.pAgruparPacotePagamento.selecionado.valor
pAgruparLoteArrecadacao = parametros.pAgruparLoteArrecadacao.selecionado.valor

pTipoAplic = parametros.pTipoAplic?.valor?:nulo;
p_considerar_ajustes_recursos = parametros.p_considerar_ajustes_recursos.selecionado.valor

if(ano_ini != ano_fin){
  suspender 'Data Inicial e Data Final devem pertencer ao mesmo exercício!'
}

tipoConta          = ""
tipoAplic          = ""
tipoAplicDesc      = ""
tipoContaDescricao = ""

codigoAssinatura = parametros.codigoAssinatura.valor?:null;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema

conta = parametros.conta?.selecionados?.valor?:nulo;
if (conta){
  conta = (""+conta).substituir("[","").substituir("]","");
}

contasValidas = []

if(pSituacaoConta && !pSituacaoConta.equals("TODAS")){
  fonteVigencias = Dados.contabilidade.v1.contasBancarias.vigencias;

  if(pSituacaoConta.equals("ENCERRADA")){
    criterioContas = "dataFinal >= ${data_ini.format("yyyy-MM-dd")} and dataFinal <= $data_fin"
  }else{
    criterioContas = "dataFinal > $data_fin or dataFinal is null"
  }
  contasValidas = fonteVigencias.busca(criterio: criterioContas, campos: "contaBancariaEntidade(id)").collect{ it.contaBancariaEntidade.id }
} else if(conta == nulo){
  // FIX TES-20951 (performance) - ESTE ERA O MOTIVO REAL DO TIMEOUT: quando "Situação da conta"
  // fica em TODAS/branco e o filtro de conta também fica em branco, contasValidas nunca era
  // preenchida aqui em cima e caía direto no sentinel [-1] logo abaixo. Com contasValidas = [-1],
  // todo "if(idContasValidas != [-1])" espalhado pelo script dá falso, e NENHUMA restrição de
  // conta por lote era adicionada à consulta - ou seja, o "tamanhoLoteContas" (100, depois 20,
  // depois 5, depois 1) nunca esteve de fato ativo, e a consulta principal sempre buscava TODAS
  // as contas da entidade em uma única chamada, não importa o valor do lote. É por isso que
  // reduzir o lote nunca mudou o erro. Agora, quando não há filtro de conta explícito, buscamos
  // a lista real de contas bancárias da entidade para que o agrupamento em lotes passe a valer.
  fonteContasEntidade = Dados.contabilidade.v1.contasBancariasEntidades
  contasValidas = fonteContasEntidade.busca(criterio: "entidade.id = $entidade", campos: "id").collect{ it.id }
}

if(contasValidas.isEmpty()){
  contasValidas = [-1]
}

/*if (p_numRecurso){
p_numRecurso = (""+p_numRecurso).substituir("[","").substituir("]","");
}*/

dia = Numeros.numero(data_ini.formatar('dd'));
mesAux = Numeros.numero(data_ini.formatar('MM'));
exercicio = Numeros.numero(data_ini.formatar('yyyy'));
dataSaldoAnterior = (Datas.data(exercicio, mesAux, dia) - 1.dia).format("yyyy-MM-dd");
data_ini = parametros.data.valor.format("yyyy-MM-dd");

/*LISTA ASSINATURAS*/
listaAssinaturas = [];
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

mapaAnterior            = [:];
saldoAnterior           = 0.0;
saldoAnteriorC          = 0.0;
saldoAnteriorA          = 0.0;
valorSaldoAnterior      = 0;
valorSaldoAnteriorC     = 0;
valorSaldoAnteriorA     = 0;
countContas             = []
valorSaldoAnteriorSoma  = 0
valorSaldoAnteriorCSoma = 0
valorSaldoAnteriorASoma = 0

/*SALDO ANTERIOR
Busca o saldo anterior agrupado por tipo de conta conforme filtros na tela.
Os saldos estão dispostos em quatro fontes distintas, necessitando um controle maior para a busca dos valores:

-> Se informado recurso para filtro mas não estiver filtrando por tipo de aplicação: saldoBancario.recurso
-> Se não informado recurso mas estiver filtrando por tipo de aplicação: saldoBancario.tipoAplicacao (se estiver filtrando por conta corrente, nem entra nesta condição)
-> Se informado recurso e também tipo de aplicação: saldoBancario.tipoAplicacao.recurso
-> Se não informado recurso nem tipo de aplicação: saldoBancario

*/

mapaLinhas  = [:]
contaLinhas = 0

// FIX TES-20951 (performance): tamanho do lote de contas por chamada às fontes de dados.
// Antes fixo em 100. Testamos 20 e 5 e o timeout continuou idêntico nos dois casos - ou seja,
// já com só 5 contas juntas na mesma chamada o volume estourava o tempo limite. Filtrando uma
// única conta o relatório roda sem erro. Por isso o lote foi reduzido para 1: processa as
// contas uma de cada vez, replicando exatamente o cenário que já confirmamos que funciona.
// Contrapartida: com muitas contas ativas, o relatório fica com bem mais chamadas (uma por
// conta) e deve demorar mais no total, mesmo sem estourar o tempo limite de cada chamada.
tamanhoLoteContas = 1

contasValidas.collate(tamanhoLoteContas).each{ idContasValidas ->

  if ((p_numRecurso != null) && (pTipoAplic == null)){
    fonteRecurso  = Dados.contabilidade.v1.saldoBancario.recurso;
    filtroRecurso = "entidadeId = $entidade and recurso.numero in ('${p_numRecurso.join("', '")}')"

    if(conta == nulo){
      filtroRecurso += " and contaBancariaEntidade.id > 0"
    }else{
      filtroRecurso += " and contaBancariaEntidade.id in ($conta)"
    }

    if(idContasValidas != [-1]){
      filtroRecurso += " and contaBancariaEntidade.id in (${idContasValidas.join(', ')})"
    }

    if(p_categoriaRecurso == "PRINCIPAL"){
      filtroRecurso += " and recurso.superavitFinanceiro = false";
    }else if(p_categoriaRecurso == "SUPERAVIT"){
      filtroRecurso += " and recurso.superavitFinanceiro = true";
    }

    dadosRecurso  = fonteRecurso.busca(criterio: filtroRecurso,campos: "entidade(id), saldoAnteriorCorrente,saldoAnteriorAplicacao, contaBancariaEntidade(id), data(month, year, day)", parametros:[dataInicial:data_ini,dataFinal:data_fin])

    percorrer (dadosRecurso) { itemRecurso ->
      valorSaldoAnterior = 0

      if(pTipoConta!="A"){valorSaldoAnteriorC = itemRecurso.saldoAnteriorCorrente }else{valorSaldoAnteriorC = 0}
      if(pTipoConta!="C"){valorSaldoAnteriorA = itemRecurso.saldoAnteriorAplicacao}else{valorSaldoAnteriorA = 0}

      if(pTipoConta!="C"){valorSaldoAnterior += valorSaldoAnteriorA}
      if(pTipoConta!="A"){valorSaldoAnterior += valorSaldoAnteriorC}

      contaAnterior      = itemRecurso.contaBancariaEntidade.id;

      chave = [
        contaAnterior: contaAnterior
      ];
      se(!mapaAnterior[chave]){
        mapaAnterior[chave] = [
          contaAnterior      : contaAnterior,
          valorSaldoAnterior : valorSaldoAnterior,
          valorSaldoAnteriorC: valorSaldoAnteriorC,
          valorSaldoAnteriorA: valorSaldoAnteriorA,
          movimentado        : "N"
        ]
      }senao{
        mapaAnterior[chave] << [
          contaAnterior      : contaAnterior,
          valorSaldoAnterior : mapaAnterior[chave].valorSaldoAnterior + valorSaldoAnterior,
          valorSaldoAnteriorC: mapaAnterior[chave].valorSaldoAnteriorC + valorSaldoAnteriorC,
          valorSaldoAnteriorA: mapaAnterior[chave].valorSaldoAnteriorA + valorSaldoAnteriorA,
          movimentado        : "N"
        ]
      }
    }
  }

  if ((p_numRecurso == null) && (pTipoAplic != null) && (pTipoConta != "C")){

    fonteRecurso   = Dados.contabilidade.v1.saldoBancario.tipoAplicacao;
    filtroTipoAplic = "entidadeId = $entidade and tipoAplicacaoId in ($pTipoAplic)"

    if(conta == nulo){
      filtroTipoAplic += " and contaBancariaEntidade.id > 0"
    }else{
      filtroTipoAplic += " and contaBancariaEntidade.id in ($conta)"
    }

    if(idContasValidas != [-1]){
      filtroTipoAplic += " and contaBancariaEntidade.id in (${idContasValidas.join(', ')})"
    }

    dadosTipoAplic  = fonteRecurso.busca(criterio: filtroTipoAplic,campos: "entidade(id), saldoAnterior, contaBancariaEntidade(id), data(month, year, day)", parametros:[dataInicial:data_ini,dataFinal:data_fin])

    percorrer (dadosTipoAplic) { itemTipoAplic ->

      valorSaldoAnterior  = 0
      valorSaldoAnteriorA = itemTipoAplic.saldoAnterior
      valorSaldoAnterior  = valorSaldoAnteriorA

      contaAnterior       = itemTipoAplic.contaBancariaEntidade.id;

      chave = [
        contaAnterior: contaAnterior
      ];

      if(!mapaAnterior[chave]){
        mapaAnterior[chave] = [
          contaAnterior      : contaAnterior,
          valorSaldoAnterior : valorSaldoAnterior ,
          valorSaldoAnteriorC: 0,
          valorSaldoAnteriorA: valorSaldoAnteriorA,
          movimentado        : "N"
        ]
      }
    }
  }

  if ((p_numRecurso != null) && (pTipoAplic != null) && (pTipoConta != "C")){

    fonteRecurso  = Dados.contabilidade.v1.saldoBancario.tipoAplicacao.recurso;

    filtroRecurso = "entidadeId = $entidade and recurso.numero in ('${p_numRecurso.join("', '")}') and tipoAplicacaoId in ($pTipoAplic)"

    if(conta == nulo){
      filtroRecurso += " and contaBancariaEntidade.id > 0"
    }else{
      filtroRecurso += " and contaBancariaEntidade.id in ($conta)"
    }

    if(idContasValidas != [-1]){
      filtroRecurso += " and contaBancariaEntidade.id in (${idContasValidas.join(', ')})"
    }

    if(p_categoriaRecurso == "PRINCIPAL"){
      filtroRecurso += " and recurso.superavitFinanceiro = false";
    }else if(p_categoriaRecurso == "SUPERAVIT"){
      filtroRecurso += " and recurso.superavitFinanceiro = true";
    }

    dadosRecurso  = fonteRecurso.busca(criterio: filtroRecurso,campos: "entidade(id), saldoAnterior, contaBancariaEntidade(id), data(month, year, day)", parametros:[dataInicial:data_ini,dataFinal:data_fin])

    percorrer (dadosRecurso) { itemRecurso ->

      valorSaldoAnterior  = 0
      valorSaldoAnteriorA = itemRecurso.saldoAnterior
      valorSaldoAnterior  = valorSaldoAnteriorA

      contaAnterior      = itemRecurso.contaBancariaEntidade.id;

      chave = [
        contaAnterior: contaAnterior
      ];


      if(!mapaAnterior[chave]){
        mapaAnterior[chave] = [
          contaAnterior      : contaAnterior,
          valorSaldoAnterior : valorSaldoAnterior,
          valorSaldoAnteriorC: 0,
          valorSaldoAnteriorA: valorSaldoAnteriorA,
          movimentado        : "N"
        ]
      }else{
        mapaAnterior[chave] << [
          contaAnterior      : contaAnterior,
          valorSaldoAnterior : mapaAnterior[chave].valorSaldoAnterior + valorSaldoAnterior,
          valorSaldoAnteriorC: 0,
          valorSaldoAnteriorA: mapaAnterior[chave].valorSaldoAnteriorA + valorSaldoAnteriorA,
          movimentado        : "N"
        ]
      }
    }

  }

  if ((p_numRecurso == null) && (pTipoAplic == null)){

    camposAnterior   = "entidade.id,saldoAnterior,saldoAnteriorCorrente,saldoAnteriorAplicacao,contaBancariaEntidade.id,data(day,month,year)"

    if(conta == nulo){
      criterioAnterior = "entidadeId = $entidade and contaBancariaEntidade.id > 0"
    }else{
      criterioAnterior = "entidadeId = $entidade and contaBancariaEntidade.id in ($conta)"
    }

    if(idContasValidas != [-1]){
      criterioAnterior += " and contaBancariaEntidade.id in (${idContasValidas.join(', ')})"
    }

    ordenacaoSaldo   = "data asc";

    SaldoAnterior    = Dados.contabilidade.v1.saldoBancario.busca(criterio: criterioAnterior, campos:camposAnterior,ordenacao: ordenacaoSaldo, parametros:[dataInicial:data_ini,dataFinal:data_fin]);

    percorrer(SaldoAnterior){ ant ->
      valorSaldoAnterior = 0

      if(pTipoConta!="A"){valorSaldoAnteriorC = ant.saldoAnteriorCorrente }else{valorSaldoAnteriorC = 0}
      if(pTipoConta!="C"){valorSaldoAnteriorA = ant.saldoAnteriorAplicacao}else{valorSaldoAnteriorA = 0}

      if(pTipoConta!="C"){valorSaldoAnterior += valorSaldoAnteriorA}
      if(pTipoConta!="A"){valorSaldoAnterior += valorSaldoAnteriorC}

      contaAnterior      = ant.contaBancariaEntidade.id;
      chave = [
        contaAnterior: contaAnterior
      ];

      se(!mapaAnterior[chave]){
        mapaAnterior[chave] = [
          contaAnterior      : ant.contaBancariaEntidade.id,
          valorSaldoAnterior : valorSaldoAnterior,
          valorSaldoAnteriorC: valorSaldoAnteriorC,
          valorSaldoAnteriorA: valorSaldoAnteriorA,
          movimentado        : "N"
        ]
      }
    }
  }

  fonteFinanceiras  = Dados.tesouraria.v1.movimentacoes.financeiras;
  filtroFinanceiras = "entidade.id = $entidade and data >= $data_ini and data <= $data_fin and contaBancariaEntidade.id > 0"

  if (p_considerar_ajustes_recursos == "S") {
     filtroFinanceiras+= " and tipoRegistroDetalhado != 'DEPOSITO_DINHEIRO' and tipoRegistroDetalhado != 'SAQUE_DINHEIRO'"
  }else{
     filtroFinanceiras+= " and tipoRegistroDetalhado != 'AJUSTE_RECURSO_ORIGEM' and tipoRegistroDetalhado != 'AJUSTE_RECURSO_DESTINO'"
  }
  //filtroFinanceiras+= " and tipoRegistroDetalhado != 'DEPOSITO_DINHEIRO' and tipoRegistroDetalhado != 'SAQUE_DINHEIRO'" //? tipoRegistroDetalhado != 'AJUSTE_RECURSO_ORIGEM' and tipoRegistroDetalhado != 'AJUSTE_RECURSO_DESTINO' and // @TES-20279: Alterada regra para que os ajustes de recurso sejam cnsiderados no calculo
  filtroFinanceiras+= " and tipoRegistroDetalhado != 'LIQUIDACAO_RETENCAO' and tipoRegistroDetalhado != 'ANULACAO_LIQUIDACAO_RETENCAO' and tipoRegistroDetalhado != 'PAGAMENTO_RETENCAO' and tipoRegistroDetalhado != 'ANULACAO_PAGAMENTO_RETENCAO'"
  filtroFinanceiras+= " and tipoRegistroDetalhado != 'DESPESA_EXTRA_RETENCAO' and tipoRegistroDetalhado != 'ANULACAO_DESPESA_EXTRA_RETENCAO'"
  if (conta){
    filtroFinanceiras += " and contaBancariaEntidade.id in ($conta)"
  }

  if(idContasValidas != [-1]){
    filtroFinanceiras += " and contaBancariaEntidade.id in (${idContasValidas.join(', ')})"
  }

  if (p_numRecurso){
    filtroFinanceiras += " and recurso.numero in ('${p_numRecurso.join("', '")}')"
  }

  camposMov         = "contaBancariaEntidade(conta(banco(nome, numeroBanco), numero, digito, id), id, descricao), tipoAplicacaoExercicio(tipoAplicacao(id, descricao)),"
  camposMov        += "tipoRegistro, idRegistro, transacaoFinanceiraExercicio(transacaoFinanceira(id, tipo, descricao)), recurso(id, numero, descricao, superavitFinanceiro), credor(id, nome), tipoConta, historico, numeroPacote, fator, valor,"
  camposMov        += "tipoConta,data, entidade.id,numeroDocumento"

  // FIX TES-20951 (performance): a ordenação "numeroPacote asc, data asc, contaBancariaEntidade.id asc"
  // saiu daqui. Ordenar o volume bruto de movimentações direto na consulta (antes de qualquer
  // filtro/agrupamento) é normalmente o passo mais caro de uma consulta desse tamanho, e é a
  // suspeita mais forte para o timeout, já que reduzir o lote de contas (100 -> 20 -> 5) não
  // mudou nada no erro. A ordenação foi movida pra mais adiante, aplicada só sobre o resultado
  // já agrupado em mapaLinhas (bem menor que o total de movimentações brutas), antes de montar
  // as linhas definitivas do relatório - ver bloco "linhasOrdenadas" mais abaixo.
  dadosFinanceiras  = fonteFinanceiras.busca(criterio: filtroFinanceiras,campos: camposMov)

  // ===== FIX TES-20951 (performance): pré-busca em lote dos dados complementares =====
  // Antes, cada movimentação ARR_ORC/ANL_ARR_ORC/DEV_REC/PAG disparava uma consulta
  // individual (N+1) às fontes de contabilidade. Com muitas contas (filtro de conta em
  // branco) isso gera milhares de consultas sequenciais e estoura o tempo limite da fonte
  // "tesouraria.v1.movimentacoes.financeiras.busca". Agora os ids são agrupados por tipo
  // e buscados em lotes de até 100, igual ao padrão já usado em "contasValidas.collate(100)".
  mapaArrOrc     = [:]
  mapaAnlArrOrc  = [:]
  mapaDevRec     = [:]
  mapaPagEmpenho = [:]

  if(pAgruparLoteArrecadacao.equals("SR") || p_especificacao.equals("SIM")){

    idsArrOrc    = dadosFinanceiras.findAll{ it.tipoRegistro.value == "ARR_ORC" }.collect{ it.idRegistro }.unique()
    idsAnlArrOrc = dadosFinanceiras.findAll{ it.tipoRegistro.value == "ANL_ARR_ORC" }.collect{ it.idRegistro }.unique()
    idsDevRec    = dadosFinanceiras.findAll{ it.tipoRegistro.value == "DEV_REC" }.collect{ it.idRegistro }.unique()
    idsPag       = dadosFinanceiras.findAll{ it.tipoRegistro.value == "PAG" }.collect{ it.idRegistro }.unique()

    idsArrOrc.collate(100).each{ loteIds ->
      filtroArrecadacoesOrcamentarias = "id in (${loteIds.join(', ')}) and entidade.id = $entidade"
      Dados.contabilidade.v1.arrecadacoesOrcamentarias.busca(criterio: filtroArrecadacoesOrcamentarias,campos: "id, numeroDocumento, especificacao").each{ itemArrecadacao ->
        mapaArrOrc[itemArrecadacao.id] = itemArrecadacao
      }
    }

    idsAnlArrOrc.collate(100).each{ loteIds ->
      filtroArrecadacoesOrcamentarias = "id in (${loteIds.join(', ')}) and anulacao.entidade.id = $entidade"
      Dados.contabilidade.v1.anulacoes.arrecadacoesOrcamentarias.busca(campos:"id, arrecadacao.especificacao, anulacao.motivo, arrecadacao.numeroDocumento, anulacao.valor", criterio: filtroArrecadacoesOrcamentarias).each{ itemAnulacaoArrecadacao ->
        mapaAnlArrOrc[itemAnulacaoArrecadacao.id] = itemAnulacaoArrecadacao
      }
    }

    idsDevRec.collate(100).each{ loteIds ->
      filtroDevolucoesReceitas = "entidade.id = $entidade and id in (${loteIds.join(', ')})"
      Dados.contabilidade.v1.devolucoesReceitas.busca(criterio: filtroDevolucoesReceitas,campos: "id, valor, finalidade").each{ itemDevolucaoReceita ->
        mapaDevRec[itemDevolucaoReceita.id] = itemDevolucaoReceita
      }
    }

    idsPag.collate(100).each{ loteIds ->
      Dados.contabilidade.v1.pagamentosEmpenhos.busca(criterio:"empenho.entidade.id = $entidade and id in (${loteIds.join(', ')})", campos: "id, empenho.especificacao, baixa(numeroDocumento)").each{ itemPagamentos ->
        mapaPagEmpenho[itemPagamentos.id] = itemPagamentos
      }
    }
  }
  // ===== FIM FIX TES-20951 (performance) =====

  percorrer (dadosFinanceiras) { mov ->

    if(p_categoriaRecurso == "PRINCIPAL" && mov.recurso.superavitFinanceiro == true){
      return
    }else if(p_categoriaRecurso == "SUPERAVIT" && mov.recurso.superavitFinanceiro == false){
      return
    }

    tipoRegistro = null
    numeroPacote = null

    if (mov.numeroPacote) {
      //imprimir mov
      numeroPacote = mov.numeroPacote;
      tipoRegistro = "PAGAMENTO"
    } else if (mov.tipoRegistro.key in ['ARRECADACAO_ORCAMENTARIA', 'ANULACAO_ARRECADACAO_ORCAMENTARIA', 'ARRECADACAO_EXTRA', 'ANULACAO_ARRECADACAO_EXTRA']) {

      tipoRegistro = "ARRECADACAO"
    }

    idRegistro = mov.idRegistro;

    tipoConta          = mov.tipoConta;
    if(tipoConta == "CORRENTE"){tipoConta = "C"}else{tipoConta = "A"}

    if ((pTipoConta=="A" && tipoConta != "A")||(pTipoConta=="C" && tipoConta != "C")) {
      continuar();
    }

    contaLinhas++
    // FIX TES-20951 (correção do erro "função next() não existe"): contaLinhas precisa
    // continuar sendo sempre numérico, pois "contaLinhas++" acima depende disso a cada
    // movimentação. A chave usada no mapaLinhas fica em variável própria (chaveLinha),
    // que por padrão é o próprio contador e só vira a chave composta quando necessário.
    chaveLinha = contaLinhas
      contaBancariaEntidadeId = mov.contaBancariaEntidade.id;

    dataMovimentacao = mov.data

    entidade                       = mov.entidade.id;
    receitaId                      = 0
    receitaNumero                  = 0
    contaBanco                     = mov.contaBancariaEntidade.conta.banco.nome.maiusculo;
    contaBancariaEntidadeDescricao = mov.contaBancariaEntidade.descricao;
    contaNumero                    = mov.contaBancariaEntidade.conta.numero + "-" + mov.contaBancariaEntidade.conta.digito;
    valorMov                       = mov.valor;
    valorSaida                     = 0.0;
    valorEntrada                   = 0.0;

    tipoEntradaSaida               = mov.fator;
    if (tipoEntradaSaida == 'NEGATIVO'){
      valorSaida = valorMov;
    }else{
      valorEntrada = valorMov;
    }

    especificacao				   = "";
    historico                      = '';
    historicoRecurso               = '';
    numeroCheque                   = "";
    numBancaria                    = "";
    credor                         = mov.credor.nome;
    credorId                       = mov.credor.id;
    historicoRecurso               = mov.recurso.numero + ' - ' + mov.recurso.descricao;
    transacaoTipo                  = mov.transacaoFinanceiraExercicio.transacaoFinanceira.tipo;

    if (transacaoTipo == "CHEQUE"){numeroCheque = mov.numeroDocumento?:""}

    if (transacaoTipo == "ORDEM_BANCARIA"){numBancaria = mov.numeroPacote}

    tipoAplic     = 0
    tipoAplicDesc = ""
    historico     = mov.historico
    tipoAplic     = mov.tipoAplicacaoExercicio.tipoAplicacao.id
    tipoAplicDesc = mov.tipoAplicacaoExercicio.tipoAplicacao.descricao

    se((pTipoAplic!=null)&&(pTipoAplic!=tipoAplic)){
      imprimir "pTipoAplic: $pTipoAplic tipoAplic: $tipoAplic mov: $mov"
      continuar();
    }

    //Identifica valor do saldo anterior
    chave = [
      contaAnterior: contaBancariaEntidadeId
    ];
    if (mapaAnterior[chave]) {
      saldoAnterior  = mapaAnterior[chave].valorSaldoAnterior
      saldoAnteriorC = mapaAnterior[chave].valorSaldoAnteriorC
      saldoAnteriorA = mapaAnterior[chave].valorSaldoAnteriorA

      mapaAnterior[chave] << [
        movimentado: "S"
      ]

    }else{
      saldoAnterior  = 0
      saldoAnteriorC = 0
      saldoAnteriorA = 0
    }

    if(pAgruparLoteArrecadacao.equals("SR") || p_especificacao.equals("SIM")){
      // FIX TES-20951 (correção): a chave de agrupamento precisa incluir a conta bancária
      // e o tipo de origem do registro (mov.tipoRegistro.value), e não apenas o idRegistro.
      // idRegistro NÃO é único entre contas nem entre as tabelas de origem (pagamentosEmpenhos,
      // arrecadacoesOrcamentarias, devolucoesReceitas, anulacoes possuem sequências de id
      // independentes). Usar só o idRegistro como chave fazia movimentações de contas/origens
      // diferentes, mas com o mesmo id numérico, caírem na mesma linha do relatório quando o
      // filtro de conta ficava em branco (várias contas processadas juntas), somando valores
      // de uma conta na totalização de outra.
      chaveLinha = [contaBancariaEntidadeId, mov.tipoRegistro.value, idRegistro]

      if(mov.tipoRegistro.value == "ARR_ORC"){
        itemArrecadacao = mapaArrOrc[mov.idRegistro]
        if(itemArrecadacao){
          especificacao = itemArrecadacao.especificacao
          if(pAgruparLoteArrecadacao.equals("SR")){
            historico = "Arrecadação N° $itemArrecadacao.numeroDocumento - $itemArrecadacao.especificacao"
            historicoRecurso = ""
          }
        }
      }


      if(mov.tipoRegistro.value == "ANL_ARR_ORC"){
        itemAnulacaoArrecadacao = mapaAnlArrOrc[mov.idRegistro]
        if(itemAnulacaoArrecadacao){
          especificacao = itemAnulacaoArrecadacao.arrecadacao.especificacao
          if(pAgruparLoteArrecadacao.equals("SR")){
            historico = "Anulação de Arrecadação $itemAnulacaoArrecadacao.anulacao.motivo - N° $itemAnulacaoArrecadacao.arrecadacao.numeroDocumento"
            historicoRecurso = ""
          }
        }
      }

      if(mov.tipoRegistro.value == "DEV_REC"){
        itemDevolucaoReceita = mapaDevRec[mov.idRegistro]
        if(itemDevolucaoReceita){
          if(pAgruparLoteArrecadacao.equals("SR")){
            historico = "Devolução de Arrecadação - $itemDevolucaoReceita.finalidade"
            historicoRecurso = ""
          }
        }
      }

      if(mov.tipoRegistro.value == "PAG"){
        itemPagamentos = mapaPagEmpenho[mov.idRegistro]
        if(itemPagamentos){
          especificacao = itemPagamentos.empenho.especificacao
          if(pAgruparLoteArrecadacao.equals("SR")){
            numeroCheque = itemPagamentos.baixa.numeroDocumento
            historicoRecurso = ""
          }
        }
      }
    }

    if(tipoConta=="C"){
      tipoContaDescricao = " (Corrente)"
      tipoAplic          = ""
      tipoAplicDesc      = "Movimentação em conta corrente - Não vinculada a tipo de aplicação"
      historico += tipoContaDescricao
    }else{
      tipoContaDescricao = " (Aplicação)"
      historico += tipoContaDescricao
      //historico += tipoContaDescricao + " Tipo aplicação: " + tipoAplicDesc
    }

    historico += mov.numeroDocumento != ""? transacaoTipo == "CHEQUE" ? " (Nº Cheque: $mov.numeroDocumento)" : " (Doc: $mov.numeroDocumento)":""
    countContas << contaBancariaEntidadeId;
    countContas = countContas.unique()

    if(!credor){
      credor = "Sem credor"
    }

    if(!mapaLinhas[chaveLinha]){
      mapaLinhas[chaveLinha] = [
        entidade: entidade,
        contaBancariaEntidadeId: contaBancariaEntidadeId,
        contaBancariaEntidadeDescricao: contaBancariaEntidadeDescricao,
        contaNumero: contaNumero,
        contaBanco: contaBanco,
        valorSaida: valorSaida,
        valorEntrada: valorEntrada,
        historico: historico,
        historicoRecurso: historicoRecurso,
        receitaId: receitaId,
        receitaNumero: receitaNumero,
        dataMovimentacao: dataMovimentacao,
        dataSaldoAnterior: dataSaldoAnterior,
        saldoAnterior: saldoAnterior,
        saldoAnteriorC: saldoAnteriorC,
        saldoAnteriorA: saldoAnteriorA,
        tipoEntradaSaida: tipoEntradaSaida,
        transacaoTipo: transacaoTipo,
        numeroCheque: numeroCheque,
        credorId: credorId,
        credor:credor,
        numBancaria: numBancaria,
        listaAssinaturas: listaAssinaturas,
        tipoConta: tipoConta,
        tipoAplic: tipoAplic,
        tipoAplicDesc: tipoAplicDesc,
        numeroPacote: numeroPacote,
        idRegistro: idRegistro,
        tipoRegistro: tipoRegistro,
        especificacao: especificacao
      ]
    }else{
      mapaLinhas[chaveLinha]['valorEntrada'] += valorEntrada
      mapaLinhas[chaveLinha]['valorSaida'] += valorSaida
    }
  }
}

countContas = countContas.size() // qtd de contas

qtdSemMov = mapaAnterior.count{ chave, valor -> valor['movimentado'] == 'N'}

countContas = countContas + qtdSemMov //qtd Contas Total = Movimentadas + Não Movimentadas

imprimir 'mapaLinhas: ' + mapaLinhas

// FIX TES-20951 (performance): ordenação equivalente à antiga "numeroPacote asc, data asc,
// contaBancariaEntidade.id asc", só que aplicada aqui sobre o resultado já agrupado
// (mapaLinhas), que é bem menor que o total de movimentações brutas - em vez de dentro da
// consulta principal à fonte tesouraria.v1.movimentacoes.financeiras.
linhasOrdenadas = mapaLinhas.values().sort{ a, b ->
  ((a.numeroPacote?:0) <=> (b.numeroPacote?:0)) ?:
  (a.dataMovimentacao <=> b.dataMovimentacao) ?:
  (a.contaBancariaEntidadeId <=> b.contaBancariaEntidadeId)
}

for(linha in linhasOrdenadas){
  imprimir 'linha: ' + linha
  if(pAgrupaTipoConta  == "N"){
    tipoContaMapa = ""
  }else{
    tipoContaMapa = linha.tipoConta
  }


  if(pAgrupaTipoAplic == "N"){
    tipoAplicMapa = ""
  }else{
    tipoAplicMapa = linha.tipoAplic
  }

  if(pAgruparPacotePagamento == "N"){
    numeroPacoteMapa = 0
  }else{
    numeroPacoteMapa = linha.numeroPacote
  }

  registro = [
    entidade: linha.entidade,
    contaBancariaEntidadeId: linha.contaBancariaEntidadeId,
    contaBancariaEntidadeDescricao: linha.contaBancariaEntidadeDescricao,
    contaNumero: linha.contaNumero,
    contaBanco: linha.contaBanco,
    valorSaida: linha.valorSaida,
    valorEntrada: linha.valorEntrada,
    historico: linha.historico,
    historicoRecurso: linha.historicoRecurso,
    receitaId: linha.receitaId,
    receitaNumero: linha.receitaNumero,
    dataMovimentacao: linha.dataMovimentacao,
    dataSaldoAnterior: linha.dataSaldoAnterior,
    saldoAnterior: linha.saldoAnterior,
    saldoAnteriorC: linha.saldoAnteriorC,
    saldoAnteriorA: linha.saldoAnteriorA,
    tipoEntradaSaida: linha.tipoEntradaSaida,
    transacaoTipo: linha.transacaoTipo,
    numeroCheque: linha.numeroCheque,
    credorId: linha.credorId,
    credor: linha.credor,
    numBancaria: linha.numBancaria,
    listaAssinaturas: linha.listaAssinaturas,
    qtdContas: countContas,
    tipoConta: tipoContaMapa,
    tipoAplic: tipoAplicMapa,
    tipoAplicDesc: linha.tipoAplicDesc,
    numeroPacote: numeroPacoteMapa,
    idRegistro: linha.idRegistro,
    tipoRegistro: linha.tipoRegistro,
    especificacao: linha.especificacao,

  ]

  fonteDinamica.inserirLinha(registro);
}

//Inclui saldos de contas não movimentadas no período

if (pContasSemMov == "N"){

  //listaAssinaturas = [];
  //listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: entidade)

  for(map in mapaAnterior){
    if(map.value.movimentado == 'N'){

      contaBancariaEntidadeId        = map.value.contaAnterior
      fonteContasBancariasEntidades  = Dados.contabilidade.v1.contasBancariasEntidades;
      filtroContasBancariasEntidades = "id = $contaBancariaEntidadeId and entidade.id = $entidade"
      dadosContasBancariasEntidades  = fonteContasBancariasEntidades.busca(criterio: filtroContasBancariasEntidades,campos: "descricao, conta(numero, digito, banco(nome))")

      percorrer (dadosContasBancariasEntidades) { itemContasBancariasEntidades ->
        contaBancariaEntidadeDescricao = itemContasBancariasEntidades.descricao
        contaBanco                     = itemContasBancariasEntidades.conta.banco.nome
        contaNumero                    = itemContasBancariasEntidades.conta.numero  + "-"+itemContasBancariasEntidades.conta.digito
      }

      fonteDinamica.inserirLinha([
        entidade : entidade,
        contaBancariaEntidadeId       : contaBancariaEntidadeId,
        contaBancariaEntidadeDescricao: contaBancariaEntidadeDescricao,
        contaNumero                   : contaNumero,
        contaBanco                    : contaBanco,
        valorSaida                    : 0,
        valorEntrada                  : 0,
        dataSaldoAnterior             : dataSaldoAnterior,
        saldoAnterior                 : map.value.valorSaldoAnterior,
        saldoAnteriorC                : map.value.valorSaldoAnteriorC,
        saldoAnteriorA                : map.value.valorSaldoAnteriorA,
        listaAssinaturas              : listaAssinaturas,
        qtdContas                     : countContas,
        numeroPacote				  : null,
        idRegistro					  : null,
        tipoRegistro				  : null,
        numeroDocumento			  : null
      ]);
    }
  }
}

retornar fonteDinamica;