// TODO : Descomentar quando colocado na produção

// Organiza os parâmetros inseridos pelo usuário
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

def p_exercicio   = parametros.exercicio.valor
def p_consolidado =   parametros.consolidado.selecionado.valor;
def p_entidade  = parametros?.entidade?.valor?:null;
def p_tipoperiodo = parametros.tipoPeriodo.selecionado.valor
def p_mes = parametros.mes?.valor?:null
def p_dataInicial = parametros?.dataInicial?.valor?:null
def p_dataFinal = parametros?.dataFinal?.valor?:null
def p_tipo_documento = parametros.tipoDocumento?.valor?:null
//def p_eventos = parametros.eventoContabil?.valor?:null
def p_eventos = null
def p_numerocontrole = parametros.p_numerocontrole?.selecionados?.valor?:null
def p_grupo = parametros.grupoConta?.selecionados?.valor?:null
def p_contas = parametros.contaContabil?.valor?:null
def p_lista_cc = parametros.listarContaCorrente.selecionado.valor
def p_assinatura = parametros.assinatura?.valor?:null
def p_lancamentoContabil = parametros.lancamentoContabil.selecionados?.valor.collect{it.toLong()}?:null


//imprimir p_contas

getPlanoContas = { idEntidade,exercicio ->
  
  configuracaoPlanoContasId = 0;
  identificaParametro = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id ="+ idEntidade + " and exercicio.ano = " + exercicio, campos: "configuracao.id");   
  percorrer(identificaParametro){item2 ->
    configuracaoPlanoContasId = item2.configuracao.id
  }   
  retornar configuracaoPlanoContasId
}

// TODO : Levar para um componente essa função
def getTipoDocumento = { param ->
  def tipoLancamento = ""
  switch (param){
    case 'LANCAMENTO_CONTABIL' : tipoLancamento = "Lançamento Contábil" ; break ;
    case 'ESTORNO_LANCAMENTO_CONTABIL' : tipoLancamento = "Estorno do Lançamento Contábil" ; break ;
    case 'LANCAMENTO_ABERTURA' : tipoLancamento = "Lançamento de Abertura" ; break ;
    case 'LANCAMENTO_ENCERRAMENTO' : tipoLancamento = "Lançamento de Encerramento" ; break ;
    case 'SALDO_INICIAL' : tipoLancamento = "Lancamento de Saldos Iniciais" ; break ;
    case 'TRANSFERENCIA_BANCARIA' : tipoLancamento = "Transferencia Bancária" ; break ;
    case 'AJUSTE_BANCARIO' : tipoLancamento = "Ajuste Bancário" ; break ;
    case 'DESPESA_PPA' : tipoLancamento = "Despesas do PPA" ; break ;
    case 'RECEITA_PPA' : tipoLancamento = "Receitas do PPA" ; break ;
    case 'RECEITA_LDO' : tipoLancamento = "Receitas da LDO" ; break ;
    case 'DESPESA_LDO' : tipoLancamento = "Despesas da LDO" ; break ;
    case 'DESPESA_LOA' : tipoLancamento = "Despesa da LOA" ; break ;
    case 'RECEITA_LOA' : tipoLancamento = "Receitas da LOA" ; break ;
    case 'BLOQUEIO' : tipoLancamento = "Bloqueio" ; break ;
    case 'DESBLOQUEIO' : tipoLancamento = "Desbloqueio" ; break ;
    case 'EMPENHO' : tipoLancamento = "Empenho" ; break ;
    case 'ANULACAO_EMPENHO' : tipoLancamento = "Anulação de Empenho" ; break ;
    case 'EM_LIQUIDACAO' : tipoLancamento = "Em Liquidação" ; break ;
    case 'ANULACAO_EM_LIQUIDACAO' : tipoLancamento = "Anulação de Em Liquidação" ; break ;
    case 'LIQUIDACAO' : tipoLancamento = "Liquidação" ; break ;
    case 'ANULACAO_LIQUIDACAO' : tipoLancamento = "Anulação de Liquidação" ; break ;
    case 'PAGAMENTO' : tipoLancamento = "Pagamento" ; break ;
    case 'ANULACAO_PAGAMENTO' : tipoLancamento = "Anulação de Pagamento" ; break ;
    case 'ARRECADACAO_ORCAMENTARIA' : tipoLancamento = "Arrecadação Orçamentária" ; break ;
    case 'ANULACAO_ARRECADACAO_ORCAMENTARIA' : tipoLancamento = "Anulação de Arrecadação Orçamentária" ; break ;
    case 'ARRECADACAO_EXTRA_ORCAMENTARIA' : tipoLancamento = "Arrecadação Extra Orçamentária" ; break ;
    case 'ANULACAO_ARRECADACAO_EXTRA_ORCAMENTARIA' : tipoLancamento = "Anulação de Arrecadação Extra Orçamentária" ; break ;
    case 'DEVOLUCAO_RECEITA' : tipoLancamento = "Devolução da Receita" ; break ;
    case 'LANCAMENTO_RECEITA' : tipoLancamento = "Lançamento da Receita" ; break ;
    case 'ANULACAO_LANCAMENTO_RECEITA' : tipoLancamento = "Anulação de Lançamento da Receita" ; break ;
    case 'PRESTACAO_CONTAS_ADIANTAMENTO' : tipoLancamento = "Prestação de Contas de Adiantamento" ; break ;
    case 'ANULACAO_PRESTACAO_CONTAS_ADIANTAMENTO' : tipoLancamento = "Anulação de Prestação de Contas de Adiantamento" ; break ;
    case 'PROGRAMACAO_FINANCEIRA_RECEITA' : tipoLancamento = "Programação Financeira da Receita" ; break ;
    case 'DIVIDA' : tipoLancamento = "Dívida" ; break ;
    case 'ACRESCIMO_DIVIDA' : tipoLancamento = "Acrescimo da Dívida" ; break ;
    case 'CANCELAMENTO_PRINCIPAL_DIVIDA' : tipoLancamento = "Cancelamento Principal da Dívida" ; break ;
    case 'CANCELAMENTO_JUROS_DIVIDA' : tipoLancamento = "Cancelamento de Juros da Dívida" ; break ;
    case 'CANCELAMENTO_ENCARGOS_DIVIDA' : tipoLancamento = "Cancelamento de Encargos da Dívida" ; break ;
    case 'CREDITO_ORCAMENTARIO' : tipoLancamento = "Crédito Orçamentária" ; break ;
    case 'ALTERACAO_ORCAMENTARIA_RECEITA' : tipoLancamento = "Alteração Orçamentária da Receita" ; break ;
    case 'DESPESA_EXTRA' : tipoLancamento = "Despesa Extra" ; break ;
    case 'ANULACAO_DESPESA_EXTRA' : tipoLancamento = "Anulação da Despesa Extra" ; break ;
    case 'ANULACAO_DOTACAO_ORCAMENTARIA' : tipoLancamento = "Anulação de Dotação Orçamentária" ; break ;
    case 'PROGRAMACAO_FINANCEIRA_DESPESA' : tipoLancamento = "Programação Financeira da Despesa" ; break ;
    case 'PRECATORIO' : tipoLancamento = "Precatório" ; break ;
    case 'ACRESCIMO_PRECATORIO' : tipoLancamento = "Acrescimo do Precatório" ; break ;
    case 'CANCELAMENTO_PRECATORIO' : tipoLancamento = "Cancelamento do Precatório" ; break ;
    case 'INCORPORACAO_JUROS_DIVIDA' : tipoLancamento = "Incorporação de Juros da Dívida" ; break ;
    case 'INCORPORACAO_ENCARGOS_DIVIDA' : tipoLancamento = "Incorporação de Encargos da Dívida" ; break ;
    case 'APLICACAO_BANCARIA' : tipoLancamento = "Aplicação Bancária" ; break ;
    case 'RESGATE_APLICACAO_BANCARIA' : tipoLancamento = "Resgate de Aplicação Bancária" ; break ;
    case 'AJUSTE_BANCARIO' : tipoLancamento = "Ajuste Bancário" ; break ;
    case 'DEPOSITO_BANCARIO' : tipoLancamento = "Deposito Bancário" ; break ;
    case 'SAQUE_BANCARIO' : tipoLancamento = "Saque Bancário" ; break ;
    case 'CONVENIO_RECEBIDO' : tipoLancamento = "Convênio Recebido" ; break ;
    case 'CONVENIO_REPASSADO' : tipoLancamento = "Convênio Repassado" ; break ;
    case 'PRESTACAO_CONTAS_CONVENIO_RECEBIDO' : tipoLancamento = "Prestação de Contas de Convênio Recebido" ; break ;
    case 'PRESTACAO_CONTAS_CONVENIO_REPASSADO' : tipoLancamento = "Prestação de Contas de Convênio Repassado" ; break ;
    case 'ADITIVO_CONVENIO_RECEBIDO' : tipoLancamento = "Aditivo de Convênio Recebido" ; break ;
    case 'ADITIVO_CONVENIO_REPASSADO' : tipoLancamento = "Aditivo de Convênio Repassado" ; break ;
    case 'TRANSFERENCIA' : tipoLancamento = "Transferencia" ; break ;
    case 'DESCONTO_ADIANTAMENTO_FERIAS' : tipoLancamento = "Desconto de Adiantamento de Férias" ; break ;
    case 'DESCONTO_ADIANTAMENTO_13_SALARIO' : tipoLancamento = "Desconto de Adiantamento de 13º Salário" ; break ;
    case 'DESCONTO_ADIANTAMENTO_REMUNERACAO' : tipoLancamento = "Desconto de Adiantamento de Remuneração" ; break ;
    case 'APROPRIACAO_FERIAS' : tipoLancamento = "Apropriação de Férias" ; break ;
    case 'APROPRIACAO_13_SALARIO' : tipoLancamento = "Apropriação do 13º Salário" ; break ;
    case 'APROPRIACOES_DIVERSAS' : tipoLancamento = "Apropriações Diversas" ; break ;
    case 'BAIXA_APROPRIACAO_FERIAS' : tipoLancamento = "Baixa de Apropriação de Férias" ; break ;
    case 'BAIXA_APROPRIACAO_13_SALARIO' : tipoLancamento = "Baixa de Apropriação do 13º Salário" ; break ;
    case 'BAIXA_APROPRIACOES_DIVERSAS' : tipoLancamento = "Baixa de Apropriações Diversas" ; break ;
    case 'INSCRICAO_DIVIDA_ATIVA' : tipoLancamento = "Inscrição da Dívida Ativa" ; break ;
    case 'CANCELAMENTO_DIVIDA_ATIVA' : tipoLancamento = "Cancelamento da Dívida Ativa" ; break ;
    case 'PRESCRICAO_DIVIDA_ATIVA' : tipoLancamento = "Prescrição da Dívida Ativa" ; break ;
    case 'CONTRATACAO' : tipoLancamento = "Contratação" ; break ;
    case 'RESCISAO_CONTRATACAO' : tipoLancamento = "Rescisão da Contratação" ; break ;
    case 'ADITIVO_CONTRATO' : tipoLancamento = "Aditivo de Contrato" ; break ;
    case 'APOSTILAMENTO_CONTRATO' : tipoLancamento = "Apostilamento de Contrato" ; break ;
    default: tipoLancamento = param ;
  }
  return tipoLancamento
}


// ultimo dia do mês
// @mes : informa como parâmetro o mês
// @ano : informa como parâmetro o exercicio
// return : retorna a ultima data de determinado mês
def ultimoDiaMes = { mes,ano ->
  mes = Integer.valueOf(String.valueOf(mes))
  ano = Integer.valueOf(String.valueOf(ano))
  if(mes == 12){
    ultimoDia = Datas.data(ano,mes,31)
  }else{
    ultimoDia = (Datas.data(ano,(mes+1),1) - 1.dia)
  }
  return ultimoDia
}

// convertendo uma data do tipo string em uma data do tipo datetime
// @param : recebe uma data string
// @return : retorna uma data do tipo datetime
def convertStringDateToDate = { data -> // recebe uma string de data no formato 'yyyy-MM-dd'
  data = String.valueOf(data)
  ano = Integer.valueOf(String.valueOf(data.take(4)));
  mes = Integer.valueOf(String.valueOf(data.substring(5,7)));
  dia = Integer.valueOf(String.valueOf(data.reverse().take(2).reverse()));
  return Datas.data(ano,mes,dia)
}

def isContaCorrente = ((p_lista_cc == "S") ? true : false) // define se vamos ou não listar os contas correntes
def listEntid = []
if(p_consolidado == "S"){
  entid = Dados.contabilidade.v1.entidades.busca(campos: "id")
  for(i in entid){ listEntid << i.id}
}else{
  listEntid = p_entidade.split(",")
}

//fazer um switch para o tipo de periodo, para trabalhar com as datas
//quando tipo periodo mensal ou diario for preenchido porem o usuário não preencheu o campo mes ou intervalo de dias, vamos assumir como anual..
if(p_tipoperiodo == "D" && (p_dataInicial == null || p_dataFinal == null)){
  p_tipoperiodo = "A"
}else if(p_tipoperiodo == "M" && p_mes == null){
  p_tipoperiodo = "A"
}

def dataInicial = ""
def dataFinal = ""

switch (p_tipoperiodo){
  case "A" :
  dataInicial = Datas.data(p_exercicio,1,1).formatar('yyyy-MM-dd')
  dataFinal = p_mes?ultimoDiaMes(p_mes,p_exercicio).formatar('yyyy-MM-dd'):ultimoDiaMes(12,p_exercicio).formatar('yyyy-MM-dd')
  break ;
  case "M" :
  dataInicial = p_mes?Datas.data(p_exercicio,Integer.valueOf(p_mes),1).formatar('yyyy-MM-dd'):Datas.data(p_exercicio,1,1).formatar('yyyy-MM-dd')
  dataFinal = p_mes?ultimoDiaMes(p_mes,p_exercicio).formatar('yyyy-MM-dd'):ultimoDiaMes(12,p_exercicio).formatar('yyyy-MM-dd')
  break ;
  case "D" :
  dataInicial = p_dataInicial.formatar('yyyy-MM-dd')
  dataFinal = p_dataFinal.formatar('yyyy-MM-dd');
  break ;
}

/*
manipulação dos parametros
*/
// se o evento e o tipo de documento estiverem preenchidos, tenho que priorizar apenas um, visto que o evento tem um tipo de documento,
// e esse pode ser diferente do tipo de documento que o cara selecionou, com isso o relatório não traria dados
// com isso vamos deixar o evento null, e vamos priorizar o tipo de documento
// TODO : retirar isso daqui quando os parametros condicionais forem implementados no gerenciador de relatórios.
if(p_eventos && p_tipo_documento){
  p_eventos = null
}
// tipo de periodo
filterRegContabil  =  "data >= $dataInicial and data <= $dataFinal"
// tipo de documento
if(p_tipo_documento){
  p_tipo_documento = p_tipo_documento.split(',')
  texto = ""
  for(t in p_tipo_documento){
    if(texto !=""){ texto += ","}
    texto += "'$t'"
  }
  filterRegContabil += " and documento.tipo in ($texto)"
}
// evento contabil
if(p_eventos){
  filterRegContabil += " and eventos.id in ($p_eventos)"
}

// quando tivermos conta e grupo preenchido vamos assumir sempre o grupo, e desconsiderar a conta...
if(p_grupo && p_contas){
  p_contas = null
}

//Numero de controle do registro
if(p_numerocontrole){
  numerocontrole = utilitarios.numeracaoDocumentoNumeroControle(p_numerocontrole);
  filterRegContabil += " and $numerocontrole";
}

// grupo de conta
if(p_grupo){
  filter = ""
  for(t in p_grupo){
    if(filter != ""){ filter += " or "}
    if(filter == ""){ filter += "("}
    //        t.replaceAll(/\?/,"_")
    filter += "conta.mascara like \"$t*\""
  }
  filter += ")"
  filterRegContabil += " and $filter"
}

//contas
if(p_contas){
  listaId = []
  
  filtroContasContabeisExercicios = "entidade.id = ${p_entidade} and exercicio.ano = ${p_exercicio} and mascara in (${p_contas.replace("[","").replace("]","")})"
  
  //imprimir filtroContasContabeisExercicios
  
  dadosContasContabeisExercicios = Dados.contabilidade.v1.contasContabeisExercicios.busca(
    criterio: filtroContasContabeisExercicios, campos: "id, mascara")
  
  for (ft in dadosContasContabeisExercicios) { 
    listaId << ft.id
  }
  //imprimir listaId
  
  filterRegContabil += " and conta.id in (${listaId.join(",")})"    
  
}

//imprimir filterRegContabil
//filterRegContabil = "registroContabilId = 482569"


//filterRegContabil  += " and "
def newMapDocumento = [:]

for(idEntidade in listEntid){
  
  
  paramRegContabil = [
    exercicio : p_exercicio,
    entidadeId : idEntidade,
    configuracaoPlanoContasId : getPlanoContas(idEntidade,p_exercicio)
  ]
  
  //imprimir paramRegContabil.configuracaoPlanoContasId
  //TODO : Verifica o filtro tipo documento escrituração junto com o evento contabil, os dois juntos não podem aparecer juntos  na mesma busca, visto que o evento tem um tipo de documento, isso vai invalidar o filtro de tipo de documento
  fieldsRegContabil = "registroContabilId, historico, identificacao, tipo, data, valor, entidade(id),"
  fieldsRegContabil += "exercicio(ano), configuracao(id, descricao),"
  fieldsRegContabil += "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel),"
  fieldsRegContabil += "documento(id, tipo, documentoOrigemId, tipoSubdocumento, subdocumentoOrigemId, documentoEscrituracaoId, documentoEscrituracaoNumeroControle, estorno),"
  fieldsRegContabil += "contasCorrentes(componentes(posicao, propriedade, valor), lote, descricao, tipo, valor, chaveContaCorrente),"
  fieldsRegContabil += "evento(numeroEvento, descricaoEvento, aplicabilidade)"
  //if(p_tipoperiodo!= "A"){
  fonteRegContabil = Dados.contabilidade.v1.registroContabil.busca(campos : fieldsRegContabil , criterio: filterRegContabil , parametros : paramRegContabil)
  //}else{
  //fonteRegContabil = Dados.contabilidade.v1.registroContabil.busca(campos : fieldsRegContabil , parametros : paramRegContabil)
  //fonteRegContabil = Dados.contabilidade.v1.registroContabil.busca(campos : fieldsRegContabil , criterio: filterRegContabil , parametros : paramRegContabil)
  //}
  
  def isSubDocto = false  // não temos subdocumento por padrão
  for(regContabil in fonteRegContabil){
    def numeroLancamento = 0L
    if(regContabil.documento.tipo == "LANCAMENTO_CONTABIL"){
      
      criterioLancamentos = "id = $regContabil.documento.documentoOrigemId"    
      
      if (p_lancamentoContabil){
        criterioLancamentos += " and numero in (${p_lancamentoContabil.join(',')})"
      }
      
      fonteLancamentosContabeis = Dados.contabilidade.v1.lancamentosContabeis;
      
      dadosLancamentosContabeis = fonteLancamentosContabeis.busca(campos: "id, numero", criterio: criterioLancamentos, parametros:["exercicio":regContabil.exercicio.ano,"entidadeId":regContabil.entidade.id,"configuracaoPlanoContasId":regContabil.configuracao.id]).each{ itemLanc ->
        numeroLancamento = itemLanc.numero
      }
    }
    chave = [ documentoEncrituracaoId : regContabil.documento.documentoEscrituracaoId]
    insertLine = []
    def contaCorrente = [] // caso exista conta corrente para o lancamento será alimentado
    def isRegContaCorrente = false // começa como false, e depois verifica se existe conta corrente
    isSubDocto = (regContabil.documento.tipo != regContabil.documento.tipoSubdocumento) ? true : false
    if(isContaCorrente) {
      isRegContaCorrente = (regContabil.contasCorrentes.size() > 0) ? true : false
      if(isRegContaCorrente) {
        for (cc in regContabil.contasCorrentes) {
          contaCorrente << [
            lote : cc.descricao.concat("(").concat(cc.lote).concat(")"),
            componentes : cc.componentes.sort { it.posicao }.valor.join("  "),
            tipo : cc.tipo,
            valor : BigDecimal.valueOf(cc.valor)
          ]
        }
      }
    }

    if (p_lancamentoContabil && numeroLancamento == 0){
      continue 
    }
    
    // incremento no map
    if(newMapDocumento[chave]){
      insertLine = newMapDocumento[chave].grupoDocumento
      insertLine << [
        numeroLancamento: numeroLancamento,
        orderBy : ((isSubDocto == false) ? 0 : 1),
        documentoTipo : regContabil.documento.tipo,
        documentoTipoSubDocumento: regContabil.documento.tipoSubdocumento,
        idConta : regContabil.conta.id,
        contaContabil: regContabil.conta.mascaraFormatada,
        descricaoConta : regContabil.conta.descricao,
        numeroControle : regContabil.documento.documentoEscrituracaoNumeroControle,
        eventoNumero : regContabil.evento.numeroEvento,
        descricaoEvento : regContabil.evento.descricaoEvento,
        tipoEvento : regContabil.evento.aplicabilidade,
        tipoDocumento : regContabil.documento.tipo,
        //                    data : convertStringDateToDate(regContabil.data),
        data : convertStringDateToDate(regContabil.data.formatar('yyyy-MM-dd')),
        tipo : regContabil.tipo,
        valor : BigDecimal.valueOf(regContabil.valor),
        historico : regContabil.historico,
        identificador : regContabil.identificacao,
        isRegContaCorrente : isRegContaCorrente ,
        contaCorrente : contaCorrente
      ]
      newMapDocumento[chave] << [
        grupoDocumento : insertLine
      ]
    }else{
      insertLine << [
        numeroLancamento: numeroLancamento,
        orderBy : ((isSubDocto == false) ? 0 : 1),
        documentoTipo : regContabil.documento.tipo,
        documentoTipoSubDocumento: regContabil.documento.tipoSubdocumento,
        idConta : regContabil.conta.id,
        contaContabil: regContabil.conta.mascaraFormatada,
        descricaoConta : regContabil.conta.descricao,
        numeroControle : regContabil.documento.documentoEscrituracaoNumeroControle,
        eventoNumero : regContabil.evento.numeroEvento,
        descricaoEvento : regContabil.evento.descricaoEvento,
        tipoEvento : regContabil.evento.aplicabilidade,
        tipoDocumento : regContabil.documento.tipo,
        //                    data : convertStringDateToDate(regContabil.data),
        data : convertStringDateToDate(regContabil.data.formatar('yyyy-MM-dd')),
        tipo : regContabil.tipo,
        valor : BigDecimal.valueOf(regContabil.valor),
        historico : regContabil.historico,
        identificador : regContabil.identificacao,
        isRegContaCorrente : isRegContaCorrente ,
        contaCorrente : contaCorrente
      ]
      newMapDocumento[chave] = [
        data : regContabil.data,
        documentoTipo : regContabil.documento.tipo,
        grupoDocumento : insertLine
      ]
    }
  }
}



esquema = [
  numeroLancamento: Esquema.caracter,
  documentoId : Esquema.inteiro,
  orderBy : Esquema.inteiro,
  documentoTipo : Esquema.caracter,
  documentoTipoSubDocumento : Esquema.caracter,
  idConta : Esquema.inteiro,
  contaContabil : Esquema.caracter,
  descricaoConta : Esquema.caracter,
  numeroControle : Esquema.inteiro,
  eventoNumero : Esquema.caracter,
  descricaoEvento : Esquema.caracter,
  tipoEvento : Esquema.caracter,
  tipoDocumento : Esquema.caracter,
  data : Esquema.data,
  tipo : Esquema.caracter,
  valor : Esquema.numero,
  historico : Esquema.caracter,
  identificador : Esquema.caracter,
  isRegContaCorrente : Esquema.caracter,
  contaCorrente :   Esquema.lista(
    Esquema.objeto([
      lote :  Esquema.caracter,
      componentes : Esquema.caracter,
      tipo : Esquema.caracter,
      valor : Esquema.numero])),
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                    cpf: Esquema.caracter,
                                    funcao: Esquema.caracter,
                                    complemento: Esquema.caracter ]),
  siaficIdentificacao: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

/* INICIO DAS ASSINATURAS*/
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(p_assinatura)
/* FIM DAS ASSINATURAS */

// gerar json conteudo
jsonLiteral = []

newMapDocumento.sort{a,b ->
  a.value.data <=> b.value.data ?:
  a.value.tipoDocumento <=> b.value.tipoDocumento ?:
  a.key.documentoEncrituracaoId <=> b.key.documentoEncrituracaoId
}.each{ a,b ->
  for(group in b.grupoDocumento.sort{it -> it.orderBy}) {
    jsonLiteral << [
      numeroLancamento: group.numeroLancamento,
      documentoId : a.documentoEncrituracaoId,
      orderBy : group.orderBy,
      documentoTipo : getTipoDocumento(group.documentoTipo),
      documentoTipoSubDocumento : getTipoDocumento(group.documentoTipoSubDocumento),
      idConta : group.idConta,
      contaContabil : group.contaContabil,
      descricaoConta : group.descricaoConta,
      numeroControle: group.numeroControle,
      eventoNumero : String.valueOf(group.eventoNumero),
      descricaoEvento : group.descricaoEvento,
      tipoEvento : group.tipoEvento,
      tipoDocumento : group.tipoDocumento,
      data : group.data,
      tipo : group.tipo,
      valor : group.valor,
      historico : group.historico,
      identificador : group.identificador,
      isRegContaCorrente : group.isRegContaCorrente,
      contaCorrente : group.contaCorrente,
      listaAssinaturas : listaAssinaturas
    ]
    fonte.inserirLinha([
      p_lancamentoContabil : p_lancamentoContabil,
      numeroLancamento: group.numeroLancamento,
      documentoId : a.documentoEncrituracaoId,
      orderBy : group.orderBy,
      documentoTipo : getTipoDocumento(group.documentoTipo),
      documentoTipoSubDocumento : getTipoDocumento(group.documentoTipoSubDocumento),
      idConta : group.idConta,
      contaContabil : group.contaContabil,
      descricaoConta : group.descricaoConta,
      numeroControle: group.numeroControle,
      eventoNumero : String.valueOf(group.eventoNumero),
      descricaoEvento : group.descricaoEvento,
      tipoEvento : group.tipoEvento,
      tipoDocumento : group.tipoDocumento,
      data : group.data,
      tipo : group.tipo,
      valor : group.valor,
      historico : group.historico,
      identificador : group.identificador,
      isRegContaCorrente : group.isRegContaCorrente,
      contaCorrente : group.contaCorrente,
      listaAssinaturas : listaAssinaturas, 
      siaficIdentificacao : siaficIdentificacao
    ])
  }
}

//imprimir jsonLiteral

retornar fonte

//import groovy.json.JsonOutput;
//def yes = JsonOutput.prettyPrint(JsonOutput.toJson(jsonLiteral))
//json = Arquivo.novo('json.txt','txt')
//json.escrever(String.valueOf(yes))
//Resultado.arquivo(json)