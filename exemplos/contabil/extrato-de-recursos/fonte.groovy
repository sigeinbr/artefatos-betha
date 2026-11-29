utilitarios = importar "utilitarios_contabil_cloud";
siaficIdentificacao = utilitarios.siaficIdentificacao();

def setAgrupamentos = { grupo, dados ->
  aux = [
    grupo1: null,
    descGrupo1: null,
    grupo2: null,
    descGrupo2: null,
    grupo3: null,
    descGrupo3: null
  ]

  getValor = { a, b ->
    log = []
    switch(a){
      case "RECURSO": log = [ numero: b.recursoNumero, descricao: (" - " + b.recursoDescricao) ]; break; 
      case "DATA": log = [ numero: b.data, descricao: b.data.format('dd/MM/yyyy') ]; break; 
      case "MOVIMENTO": log = [ numero: b.movimento, descricao: "" ]; break; 
    }
    return log
  }

  listaAgrupadores = ["RECURSO","DATA","MOVIMENTO"]
  i = 1

  if(grupo){
    for(l in listaAgrupadores){
      if(grupo.contains(l)){
        valores = getValor(l,dados)
        posicao = i;
        aux["grupo$posicao"] = valores.numero
        aux["descGrupo$posicao"] = valores.descricao
        i++
      }
    }
  }

  return aux
}

def setColunas = { p_agrupar, p_colunas, dados ->  

  aux = [
    coluna1: null,
    valorColuna1: null,
    coluna2: null,
    valorColuna2: null,
    coluna3: null,
    valorColuna3: null,
    coluna4: null,
    valorColuna4: null
  ]

  i = 1
  listaColunas = ["MOVIMENTO","RECURSO"]
  
  for(l in listaColunas){
    if(!p_agrupar || !p_agrupar.contains(l)){
      aux["coluna$i"] = l
      aux["valorColuna$i"] = (l == "MOVIMENTO" ? (dados?.movimento?:"") : (dados.recursoNumero + " - " + dados.recursoDescricao))
      i++
    }
  }

  if(!p_colunas){
    return aux
  }else{
    for(p in p_colunas){
      aux["coluna$i"] = (p == "CONTA" ? "CONTA BANCÁRIA" : "RETENÇÃO / RECEITA EXTRA")
      aux["valorColuna$i"] = (p == "CONTA" ? dados.contaBancaria : dados.retencaoReceitaExtra)
      i++
    }
  }

  return aux
}

def getMovimento = { tipoMov, registro ->
  movimento = "";
  
  switch(tipoMov){
    case ["ARRECADACAO_ORCAMENTARIA_RECEITA","ARRECADACAO_ORCAMENTARIA_DEDUCAO"]: 
        movimento = "Arrecadação orçamentária"; 
        ordenacao = 1;
        listaIdsArrecadacaoOrcamentaria << registro;
        break;
    case ["ANULACAO_ARRECADACAO_ORCAMENTARIA_DEDUCAO","ANULACAO_ARRECADACAO_ORCAMENTARIA_RECEITA"]: 
        movimento = "Anulação de arrecadação orçamentária"; 
        ordenacao = 2;
        listaIdsAnlArrecadacaoOrcamentaria << registro;
        break;
    case "ARRECADACAO_EXTRA_RECEITA": 
        movimento = "Arrecadação extraorçamentária"; 
        ordenacao = 3;
        listaIdsArrecadacaoExtra << registro;
        break;
    case "ANULACAO_ARRECADACAO_EXTRA_RECEITA":
        movimento = "Anulação de arrecadação extraorçamentária"; 
        ordenacao = 4;
        listaIdsAnlArrecadacaoExtra << registro;
        break;
    case ["APLICACAO_BANCARIA_CONTA_APLICACAO","APLICACAO_BANCARIA_CONTA_CORRENTE"]: 
        movimento = "Aplicação bancária"; 
        ordenacao = 5;
        listaIdsAplicacoes << registro;
        break;
    case ["RESGATE_CONTA_APLICACAO","RESGATE_CONTA_CORRENTE"]: 
        movimento = "Resgate de aplicação bancária"; 
        ordenacao = 6; 
        listaIdsResgates << registro;
        break;
    case "EMPENHO_SALDO_LIQUIDAR": 
        movimento = "Empenho"; 
        ordenacao = 7;
        listaIdsEmpenho << registro;
        break;
    case "ANULACAO_EMPENHO_SALDO_LIQUIDAR": 
        movimento = "Anulação de empenho"; 
        ordenacao = 8;
        listaIdsAnlEmpenho << registro;
        break;
    case "COMPLEMENTO_EMPENHO": 
        movimento = "Complemento de empenho"; 
        ordenacao = 9;
        listaIdsComplEmpenho << registro;
        break;
    case ["LIQUIDACAO_SALDO_LIQUIDAR","LIQUIDACAO_SALDO_PAGAR","LIQUIDACAO_RETENCAO_SALDO_PAGAR"]: 
        movimento = "Liquidação"; 
        ordenacao = 10;
        listaIdsLiquidacao << registro;
        break;
    case ["ANULACAO_LIQUIDACAO_RETENCAO_SALDO_PAGAR","ANULACAO_LIQUIDACAO_SALDO_LIQUIDAR","ANULACAO_LIQUIDACAO_SALDO_PAGAR"]: 
        movimento = "Anulação de liquidação"; 
        ordenacao = 11;
        listaIdsAnlLiquidacao << registro;
        break;
    case "LIQUIDACAO_RETENCAO": 
        movimento = "Retenção (Liquidação)"
        ordenacao = 12;
        listaIdsLiquidacao << registro;
        break;
    case "ANULACAO_LIQUIDACAO_RETENCAO": 
        movimento = "Anulação de retenção (Liquidação)"; 
        ordenacao = 13;
        listaIdsAnlLiquidacao << registro;
        break;
    case ["PAGAMENTO_PAGAR","PAGAMENTO_BAIXA"]: 
        movimento = "Pagamento"; 
        ordenacao = 14;
        listaIdsPagamento << registro;
        break;
    case ["ANULACAO_PAGAMENTO_BAIXA","ANULACAO_PAGAMENTO_PAGAR"]: 
        movimento = "Anulação de pagamento"; 
        ordenacao = 15;
        listaIdsAnlPagamento << registro;
        break;
    case "PAGAMENTO_RETENCAO": 
        movimento = "Retenção (Pagamento)"; 
        ordenacao = 16;
        listaIdsPagamento << registro;
        break;
    case "ANULACAO_PAGAMENTO_RETENCAO": 
        movimento = "Anulação de retenção (Pagamento)"; 
        ordenacao = 17;
        listaIdsAnlPagamento << registro; 
        break;
    case ["DESPESA_EXTRA_CLASSIFICACAO","DESPESA_EXTRA_BAIXA"]: 
        movimento = "Despesa extra"; 
        ordenacao = 18;
        listaIdsDespesaExtra << registro; 
        break;
    case ["ANULACAO_DESPESA_EXTRA_BAIXA","ANULACAO_DESPESA_EXTRA_CLASSIFICACAO"]: 
        movimento = "Anulação de despesa extra"; 
        ordenacao = 19;
        listaIdsAnlDespesaExtra << registro; 
        break;
    case "DESPESA_EXTRA_RETENCAO": 
        movimento = "Retenção (Despesa extra)";
        ordenacao = 20;
        listaIdsDespesaExtra << registro;
        break;
    case "ANULACAO_DESPESA_EXTRA_RETENCAO": 
        movimento = "Anulação de retenção (Despesa extra)";
        ordenacao = 21;
        listaIdsAnlDespesaExtra << registro;
        break;
    case "DEVOLUCAO_RECEITA_RECEITA": 
        movimento = "Devolução de receita"; 
        ordenacao = 22;
        listaIdsDevolucaoReceita << registro;
        break;
    case ["TRANSFERENCIA_DESTINO","TRANSFERENCIA_ORIGEM"]: 
        movimento = "Transferência bancária"; 
        ordenacao = 23;
        listaIdsTransferencias << registro;
        break;
    case ["DEPOSITO_BANCARIO","DEPOSITO_DINHEIRO"]: 
        movimento = "Depósito"; 
        ordenacao = 24;
        listaIdsDepositos << registro; 
        break;
    case ["SAQUE_BANCARIO","SAQUE_DINHEIRO"]: 
        movimento = "Saque"; 
        ordenacao = 25;
        listaIdsSaques << registro;
        break;
    case ["AJUSTE_BANCARIO_ENTRADA","AJUSTE_BANCARIO_SAIDA"]: 
        movimento = "Ajuste bancário"; 
        ordenacao = 26;
        listaIdsAjustesBancarios << registro;
        break;
    case ["AJUSTE_RECURSO_DESTINO","AJUSTE_RECURSO_ORIGEM"]:
        movimento = "Ajuste de recurso"; 
        ordenacao = 27;
        listaIdsAjustesRecursos << registro;
        break;
    case ["AJUSTE_EXTRA_CLASSIFICACAO"]:    	
        movimento = "Ajuste extraorçamentário"; 
        ordenacao = 28;
        listaIdsAjustesExtras << registro;
        break;
  }

  return [movimento: movimento, ordenacao: ordenacao];
}

esquema = [
    grupo1: Esquema.caracter,
    descGrupo1: Esquema.caracter,
    grupo2: Esquema.caracter,
    descGrupo2: Esquema.caracter,
    grupo3: Esquema.caracter,
    descGrupo3: Esquema.caracter,
    coluna1: Esquema.caracter,
    valorColuna1: Esquema.caracter,
    coluna2: Esquema.caracter,
    valorColuna2: Esquema.caracter,
    coluna3: Esquema.caracter,
    valorColuna3: Esquema.caracter,
    coluna4: Esquema.caracter,
    valorColuna4: Esquema.caracter,
    data: Esquema.data,
    movimento: Esquema.caracter,
    contaBancaria: Esquema.caracter,
    retencaoReceitaExtra: Esquema.caracter,
    recursoNumero: Esquema.caracter,
    idRegistro: Esquema.caracter,
    historico: Esquema.caracter,
    tipo: Esquema.caracter,
    entrada: Esquema.numero,
    saida: Esquema.numero,
    saldoAnterior: Esquema.numero,
    saldoAnteriorTotal: Esquema.numero,
    ordenacaoMovimento: Esquema.numero,
    siaficIdentificacao: Esquema.caracter,
    listaAssinaturas: Esquema.lista(Esquema.objeto([nome: Esquema.caracter,
                                                    cpf: Esquema.caracter,
                                                    funcao: Esquema.caracter,
                                                    complemento: Esquema.caracter]))
] 

fonte = Dados.dinamico.v2.novo(esquema);

p_exercicio        = parametros.p_exercicio?.valor?:null;
p_entidade         = parametros.p_entidade?.valor?:null;
p_dataInicial      = parametros.p_dataInicial?.valor?:null;
p_dataFinal        = parametros.p_dataFinal?.valor?:null;
p_visao            = parametros.p_visao?.selecionado?.valor?:null;
p_colunas          = parametros.p_colunas?.selecionados?.valor?:null;
p_agrupar          = parametros.p_agrupar?.selecionados?.valor?:null;
p_movimento        = parametros.p_movimento?.selecionados?.valor?:null;
p_retencao         = parametros.p_retencao?.valor?:nulo;
p_receitaExtra     = parametros.p_receitaExtra?.valor?:nulo;
p_tipoReceitaExtra = parametros.p_tipoReceitaExtra?.selecionados?.valor?:null;
p_empenho          = parametros.p_empenho?.selecionados?.valor?:null;
p_categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:null;
p_tipoRecurso      = parametros.p_tipoRecurso?.selecionado?.valor?:null;
p_nivelRecurso     = parametros.p_nivelRecurso.valor != null ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null;
p_conteudoNivel    = parametros.p_conteudoNivel?.selecionados?.valor?:null;
p_recurso          = parametros.p_recurso.valor?:nulo;
p_marcador         = parametros.p_marcador?.selecionados?.valor?:null;
p_loteMarcador     = parametros.p_loteMarcador?.selecionados?.valor?:null;
p_contaBancaria    = parametros.p_contaBancaria?.selecionados?.valor?:null;
p_numEmpenho       = parametros.p_numEmpenho?.selecionados?.valor?:null;
p_assinatura       = parametros.p_assinatura?.valor?:null;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 


if(p_dataInicial > p_dataFinal) { 
  suspender("[ERRO] - A data inicial deve ser menor que a data final.") 
}

if(p_conteudoNivel != null && p_nivelRecurso == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do \nrecurso, é necessário selecionar um nível!")
}

if(p_nivelRecurso != null && p_conteudoNivel == null){
  suspender("\n[ERRO] - É necessário informar um conteúdo válido \npara o nível do recurso escolhido!")
}

if(p_recurso != null && p_conteudoNivel != null){ 
  suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}

if(!p_recurso && !p_conteudoNivel && !p_contaBancaria && !p_retencao && !p_receitaExtra && !p_numEmpenho) { 
  suspender("\n[ERRO] - É necessário selecionar no mínimo um dos \nfiltros: Recurso / Conteúdo nível do recurso / Conta \nbancária / Retenção / Receita extraorçamentária /\nNúmero do empenho")
}

// Formatações 
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);

//-----------------------

mapDados = [:];
listaIdsArrecadacaoOrcamentaria = [];
listaIdsAnlArrecadacaoOrcamentaria = [];
listaIdsDevolucaoReceita = [];
listaIdsEmpenho = [];
listaIdsLiquidacao = [];
listaIdsPagamento = [];
listaIdsDespesaExtra = [];
listaIdsAnlEmpenho = [];
listaIdsAnlLiquidacao = [];
listaIdsAnlPagamento = [];
listaIdsAnlDespesaExtra = [];
listaIdsTransferencias = [];
listaIdsAplicacoes = [];
listaIdsResgates = [];
listaIdsDepositos = [];
listaIdsSaques = [];
listaIdsAjustesBancarios = [];
listaIdsAjustesRecursos = [];
listaIdsAjustesExtras= [];
listaIdsArrecadacaoExtra = [];
listaIdsAnlArrecadacaoExtra = [];
listaIdsComplEmpenho = [];
listaRecursos = [];

if(p_recurso){
  recurso = ("" + p_recurso).expressao(~/[\[\]]/).substituirPor("'").replaceAll(",","','").replaceAll(" ","");
  dadosRecursos = Dados.contabilidade.v1.recursos.busca(criterio: "numero in ('$recurso')", campos: "id");
  for(rec in dadosRecursos) {
    listaRecursos << rec.id;
  }
}else{
  //* @CON-106990: Alterado para que busque todos os recursos do exercício, quando não aplicado no filtro
  dadosRecursos = Dados.contabilidade.v1.recursos.busca(criterio: "configuracao.exercicios = $p_exercicio", campos: "id");
  for(rec in dadosRecursos) { 
    listaRecursos << rec.id;
  }
}

fonteMovimentacoesRecursos = Dados.contabilidade.v1.movimentacoesRecursos;

filtroMovRecursos = "entidade.id = $p_entidade and exercicio.ano = $p_exercicio and data >= ${p_dataInicial.format('yyyy-MM-dd')} and data <= ${p_dataFinal.format('yyyy-MM-dd')}"
filtroMovRecursos += " and tipoMovimentacao not in ('SALDO_INICIAL_BANCARIO','SALDO_INICIAL_DINHEIRO','SALDO_INICIAL_EXTRA')"

if(p_visao == "D"){
  filtroMovRecursos += " and enquadramento = 'DISPONIVEL'"
}else if(p_visao == "C"){
  filtroMovRecursos += " and enquadramento = 'COMPROMETIDO'"
}

if(p_movimento){

  listMovimentos = [];
  for(mov in p_movimento){
    switch(mov){
      case "EMPENHO": listMovimentos << "'EMPENHO_SALDO_LIQUIDAR'"; break;
      case "COMP_EMPENHO": listMovimentos << "'COMPLEMENTO_EMPENHO'"; break;
      case "LIQUIDACAO": listMovimentos << "'LIQUIDACAO_SALDO_LIQUIDAR','LIQUIDACAO_SALDO_PAGAR','LIQUIDACAO_RETENCAO_SALDO_PAGAR','LIQUIDACAO_RETENCAO'"; break;
      case "PAGAMENTO": listMovimentos << "'PAGAMENTO_PAGAR','PAGAMENTO_BAIXA','PAGAMENTO_RETENCAO'"; break;
      case "DESPESA_EXTRA": listMovimentos << "'DESPESA_EXTRA_CLASSIFICACAO','DESPESA_EXTRA_BAIXA','DESPESA_EXTRA_RETENCAO'"; break;
      case "RETENCAO": listMovimentos << "'LIQUIDACAO_RETENCAO','PAGAMENTO_RETENCAO','DESPESA_EXTRA_RETENCAO'"; break;
      case "ARR_ORC": listMovimentos << "'ARRECADACAO_ORCAMENTARIA_RECEITA','ARRECADACAO_ORCAMENTARIA_DEDUCAO'"; break;
      case "ARR_EXT": listMovimentos << "'ARRECADACAO_EXTRA_RECEITA'"; break;
      case "DEVOLUCAO": listMovimentos << "'DEVOLUCAO_RECEITA_RECEITA'"; break;
      case "TRANSFERENCIA": listMovimentos << "'TRANSFERENCIA_DESTINO','TRANSFERENCIA_ORIGEM'"; break;
      case "APLICACAO": listMovimentos << "'APLICACAO_BANCARIA_CONTA_APLICACAO','APLICACAO_BANCARIA_CONTA_CORRENTE'"; break;
      case "RESGATE": listMovimentos << "'RESGATE_CONTA_APLICACAO','RESGATE_CONTA_CORRENTE'"; break;
      case "DEPOSITO": listMovimentos << "'DEPOSITO_BANCARIO','DEPOSITO_DINHEIRO'"; break;
      case "SAQUE": listMovimentos << "'SAQUE_BANCARIO','SAQUE_DINHEIRO'"; break;
      case "AJUSTE_BANCARIO": listMovimentos << "'AJUSTE_BANCARIO_ENTRADA','AJUSTE_BANCARIO_SAIDA'"; break;
      case "AJUSTE_RECURSO": listMovimentos << "'AJUSTE_RECURSO_DESTINO','AJUSTE_RECURSO_ORIGEM'"; break;
      case "ANL_EMPENHO": listMovimentos << "'ANULACAO_EMPENHO_SALDO_LIQUIDAR'"; break;
      case "ANL_LIQUIDACAO": listMovimentos << "'ANULACAO_LIQUIDACAO_RETENCAO','ANULACAO_LIQUIDACAO_RETENCAO_SALDO_PAGAR','ANULACAO_LIQUIDACAO_SALDO_LIQUIDAR','ANULACAO_LIQUIDACAO_SALDO_PAGAR'"; break;
      case "ANL_PAGAMENTO": listMovimentos << "'ANULACAO_PAGAMENTO_BAIXA','ANULACAO_PAGAMENTO_RETENCAO','ANULACAO_PAGAMENTO_PAGAR'"; break;
      case "ANL_DESPESA_EXTRA": listMovimentos << "'ANULACAO_DESPESA_EXTRA_BAIXA','ANULACAO_DESPESA_EXTRA_CLASSIFICACAO','ANULACAO_DESPESA_EXTRA_RETENCAO'"; break;
      case "ANL_RETENCAO": listMovimentos << "'ANULACAO_LIQUIDACAO_RETENCAO','ANULACAO_PAGAMENTO_RETENCAO','ANULACAO_DESPESA_EXTRA_RETENCAO'"; break;
      case "ANL_ARR_ORC": listMovimentos << "'ANULACAO_ARRECADACAO_ORCAMENTARIA_DEDUCAO','ANULACAO_ARRECADACAO_ORCAMENTARIA_RECEITA'"; break;
      case "ANL_ARR_EXT": listMovimentos << "'ANULACAO_ARRECADACAO_EXTRA_RECEITA'"; break;
      case "AJUSTE_EXTRA": listMovimentos << "'AJUSTE_EXTRA_CLASSIFICACAO'"; break;
    }
  }
  filtroMovRecursos += " and tipoMovimentacao in (${listMovimentos.join(',')})"
}

if(p_retencao){ 
  filtroMovRecursos += " and retencaoExercicio.id in ($p_retencao)"
}

if(p_receitaExtra){ 
  filtroMovRecursos += " and receitaExtraExercicio.id in ($p_receitaExtra)"
}

if(p_tipoReceitaExtra){
  filtroMovRecursos += " and receitaExtraExercicio.receitaExtra.tipo in (${p_tipoReceitaExtra.join(',')})"
}

if(p_tipoRecurso == "ORDINARIO"){
  filtroMovRecursos += " and recurso.tipo = 'ORDINARIO'";
}else if(p_tipoRecurso == "VINCULADO"){
  filtroMovRecursos += " and recurso.tipo = 'VINCULADO'";
}

if(p_categoriaRecurso == 'PRINCIPAL'){
  filtroMovRecursos += " and recurso.superavitFinanceiro = false"
}else if(p_categoriaRecurso == 'SUPERAVIT'){
  filtroMovRecursos += " and recurso.superavitFinanceiro = true"
}

if(p_conteudoNivel != null){

  def idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)",criterio : "exercicio.ano = $p_exercicio", primeiro : true)?.configRecurso?.id?:null
  if(idConfigRecurso == null){ suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso valida!") }

  def filtroList = [];
  def niveisRecurso = [];
  niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(campos: "nivel, descricao, digitos",criterio : "configuracao.id = $idConfigRecurso").collect{it}.sort{it.nivel}

  for(it in p_conteudoNivel){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){ suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo inválido : ${it}") }
  }

  def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivelRecurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivelRecurso}.digitos.sum() : 0
  def nvRecurso = niveisRecurso.find{it.nivel == p_nivelRecurso}

  for(it in p_conteudoNivel){
    def aux = nvRecurso.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do recurso informado \né maior que a quantidade do nível selecionado. \nO nível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres \n(Conteúdo informado ${it})")
    }else if(aux > 0){
      filtroList.add("numero like '${"_".multiply(qtdAnt)}${"0".multiply(aux)}${it}%'")
    }else{
      filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
  }

  filtroMovRecursos += " and (${filtroList.collect{"recurso.${it}"}.join(' or ')})"
}

//* @CON-141036 (v2): O motor de consulta trata "recurso.marcador.descricao IN (lista)" como
//* uma condicao que falha quando o recurso possui MAIS DE UM marcador coincidente com a lista
//* selecionada (confirmado: 1 marcador isolado funciona; 2+ marcadores do mesmo recurso fazem
//* o recurso sumir do resultado). A v1 desta correcao moveu o mesmo "IN" para uma sub-consulta
//* em "recursos", mas o defeito persistiu, pois a mesma navegacao 1:N + IN esta presente ali
//* tambem - nao era um problema so da combinacao com movimentacoesRecursos.
//* Contorno v2: consultar CADA marcador/lote selecionado individualmente com igualdade "="
//* (caso comprovadamente funcional) e unir os ids de recurso resultantes em Groovy,
//* implementando a semantica de "OU" (RF-001) sem depender de IN sobre a associacao de
//* marcadores em nenhum ponto da consulta.
if(p_marcador){
  listaMarcadoresSelecionados = p_marcador.collect{ ("" + it) };
  listaIdsRecursosMarcador = [];
  for(marc in listaMarcadoresSelecionados){
    marcEscapado = marc.replaceAll("'","''");
    dadosRecursosMarcador = Dados.contabilidade.v1.recursos.busca(criterio: "marcador.descricao = '${marcEscapado}'", campos: "id");
    for(rec in dadosRecursosMarcador){
      listaIdsRecursosMarcador << rec.id;
    }
  }
  listaIdsRecursosMarcador = listaIdsRecursosMarcador.unique();
  filtroMovRecursos += (listaIdsRecursosMarcador.size() > 0 ? " and recurso.id in (${listaIdsRecursosMarcador.join(',')})" : " and recurso.id in (-1)")
}

if(p_loteMarcador){
  listaLotesSelecionados = p_loteMarcador.collect{ ("" + it) };
  listaIdsRecursosLoteMarcador = [];
  for(lote in listaLotesSelecionados){
    loteEscapado = lote.replaceAll("'","''");
    dadosRecursosLoteMarcador = Dados.contabilidade.v1.recursos.busca(criterio: "marcador.lote = '${loteEscapado}'", campos: "id");
    for(rec in dadosRecursosLoteMarcador){
      listaIdsRecursosLoteMarcador << rec.id;
    }
  }
  listaIdsRecursosLoteMarcador = listaIdsRecursosLoteMarcador.unique();
  filtroMovRecursos += (listaIdsRecursosLoteMarcador.size() > 0 ? " and recurso.id in (${listaIdsRecursosLoteMarcador.join(',')})" : " and recurso.id in (-1)")
}

if(p_numEmpenho){
  empenhosLote = utilitarios.numeracaoDocumentosLotesEmp(p_numEmpenho);
  empenhosLote = Caracteres.substituir(empenhosLote,"numero", "numeroCadastro.numero");
  filtroMovRecursos += " and $empenhosLote"
}

camposMovimentacoesRecursos = "idRegistro, valor, data, enquadramento, tipoConta, recurso(id, numero, descricao), retencaoExercicio(retencao(descricao)), receitaExtraExercicio(receitaExtra(descricao)), exercicio(ano), tipoRegistro,"
camposMovimentacoesRecursos += "fator, tipoMovimentacao, dinheiro, saldoInicial, contaBancariaEntidade(id,conta(numero, digito, id),descricao)"

for(rec in listaRecursos.collate(100)){

  newfiltroMovRecursos = filtroMovRecursos.concat(" and recurso.id in (${rec.join(',')})");

  dadosMovimentacoesRecursos = fonteMovimentacoesRecursos.busca(criterio: newfiltroMovRecursos, campos: camposMovimentacoesRecursos)

  for(itemMovRecursos in dadosMovimentacoesRecursos) {

    if(p_contaBancaria && String.valueOf(itemMovRecursos.contaBancariaEntidade.id) in p_contaBancaria == false) { continue }

    enquadramento = itemMovRecursos.enquadramento == 'DISPONIVEL' ? "Disponível" : "Comprometido";
    retencaoReceitaExtra = itemMovRecursos?.retencaoExercicio?.retencao?.descricao?:(itemMovRecursos?.receitaExtraExercicio?.receitaExtra?.descricao?:""); 
    valorEntrada = (itemMovRecursos.fator == "POSITIVO" ? itemMovRecursos.valor : 0.0);
    valorSaida = (itemMovRecursos.fator == "NEGATIVO" ? itemMovRecursos.valor : 0.0);
    mov = getMovimento(itemMovRecursos.tipoMovimentacao.key, itemMovRecursos.idRegistro);
    contaBancaria = itemMovRecursos.contaBancariaEntidade.conta.numero ? ("" + itemMovRecursos.contaBancariaEntidade.conta.numero + (itemMovRecursos.contaBancariaEntidade.conta.digito != null ? " - " + itemMovRecursos.contaBancariaEntidade.conta.digito : "") + " - " + itemMovRecursos.contaBancariaEntidade.descricao) : "";

    chave = [ id: itemMovRecursos.id,
              recursoId: itemMovRecursos.recurso.id,
              idRegistro: itemMovRecursos.idRegistro ] 
    
    mapDados[chave] = [ data: itemMovRecursos.data,
                        movimento: mov.movimento,
                        ordenacao: mov.ordenacao,
                        recursoNumero: utilitarios.formatarCampo(mascaraRecurso,itemMovRecursos.recurso.numero),
                        recursoDescricao: itemMovRecursos.recurso.descricao,
                        contaBancaria: contaBancaria, 
                        retencaoReceitaExtra: retencaoReceitaExtra,
                        tipo: enquadramento,
                        entrada: valorEntrada,
                        saida: valorSaida,
                        historico: "" ]
  }

}

// EMPENHOS
if(listaIdsEmpenho.size() > 0){
  
  for(ids in listaIdsEmpenho.collate(500)){
        
    criterioEmpenhos = "entidade.id in ($p_entidade) and id in (${ids.join(',')})"
    
    dadosEmpenhos = Dados.contabilidade.v1.empenhos.busca(campos: "id, numeroCadastro.numero",
                                                          criterio: criterioEmpenhos)
    
    for(itemEmpenho in dadosEmpenhos){
      
      idRegistro = itemEmpenho.id;
      numeroEmpenho = itemEmpenho.numeroCadastro.numero;
      
      historico = "Emissão do empenho de nº $numeroEmpenho";
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){
        
        mapDados[map.key] << [ 
          historico: historico 
        ]
        
      }
    }
  }
}

// LIQUIDACOES
if(listaIdsLiquidacao.size() > 0){
  
  for(ids in listaIdsLiquidacao.collate(500)){
            
    criterioLiquidacoes = "entidade.id in ($p_entidade) and id in (${ids.join(',')})"
    
    dadosLiquidacoes = Dados.contabilidade.v1.liquidacoesEmpenhos.busca(campos: "id, numeroCadastro.numero, empenho.id, empenho.numeroCadastro.numero",
                                                                        criterio: criterioLiquidacoes)
    
    for(itemLiquidacoes in dadosLiquidacoes){
      
      idRegistro = itemLiquidacoes.id;
      numeroLiquidacao = itemLiquidacoes.numeroCadastro.numero;
      numeroEmpenho = itemLiquidacoes.empenho.numeroCadastro.numero;
      
      historicoL = "Liquidação nº $numeroLiquidacao do empenho de nº $numeroEmpenho";
      historicoR = "Retenção da liquidação nº $numeroLiquidacao do empenho de nº $numeroEmpenho";
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){
            
        historico = (map.value.movimento == "Liquidação" ? historicoL : historicoR);
        
        mapDados[map.key] << [
          historico: historico
        ]
        
      }
    }
  }
}

// PAGAMENTOS
if(listaIdsPagamento.size() > 0){
  
  for(ids in listaIdsPagamento.collate(500)){
        
    criterioPagamentos = "entidade.id in ($p_entidade) and id in (${ids.join(',')})"
    
    dadosPagamentos = Dados.contabilidade.v1.pagamentosEmpenhos.busca(campos: "id, numeroCadastro.numero, empenho.id, empenho.numeroCadastro.numero",
                                                                      criterio: criterioPagamentos)
    
    for(itemPagamentos in dadosPagamentos){
      
      idRegistro = itemPagamentos.id;
      numeroPagamento = itemPagamentos.numeroCadastro.numero;
      numeroEmpenho = itemPagamentos.empenho.numeroCadastro.numero;
      
      historicoP = "Baixa do pagamento nº $numeroPagamento do empenho de nº $numeroEmpenho";
      historicoR = "Retenção do pagamento nº $numeroPagamento do empenho de nº $numeroEmpenho";
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){
                
        historico = (map.value.movimento == "Pagamento" ? historicoP : historicoR);
        
        mapDados[map.key] << [
          historico: historico
        ]
        
      }
    }
  }
}

// ANULAÇÕES DE EMPENHO
if(listaIdsAnlEmpenho.size() > 0){
  
  for(ids in listaIdsAnlEmpenho.collate(500)){
        
    criterioAnlEmpenhos = "anulacao.entidade.id in ($p_entidade) and id in (${ids.join(',')})"
    
    dadosAnlEmpenhos = Dados.contabilidade.v1.anulacoes.empenhos.busca(campos: "id, numeroCadastro.numero, empenho.id, empenho.numeroCadastro.numero",
                                                                       criterio: criterioAnlEmpenhos)
    
    for(itemAnlEmpenho in dadosAnlEmpenhos){
      
      idRegistro = itemAnlEmpenho.id;
      numeroAnulacao = itemAnlEmpenho.numeroCadastro.numero;
      numeroEmpenho = itemAnlEmpenho.empenho.numeroCadastro.numero;
      
      historico = "Anulação nº $numeroAnulacao do empenho de nº $numeroEmpenho";
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){
    
        mapDados[map.key] << [
          historico: historico
        ]
        
      }
    }
  }
}

// ANULAÇÕES DE LIQUIDACAO
if(listaIdsAnlLiquidacao.size() > 0){
  
  for(ids in listaIdsAnlLiquidacao.collate(500)){
        
    criterioAnlLiquidacoes = "anulacao.entidade.id in ($p_entidade) and id in (${ids.join(',')})"
    
    dadosAnlLiquidacoes = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos.busca(campos: "id, numeroCadastro.numero, liquidacao.empenho.id, liquidacao.empenho.numeroCadastro.numero",
                                                                                     criterio: criterioAnlLiquidacoes)
    
    for(itemAnlLiquidacoes in dadosAnlLiquidacoes){
      
      idRegistro = itemAnlLiquidacoes.id;
      numeroAnulacao = itemAnlLiquidacoes.numeroCadastro.numero;
      numeroEmpenho = itemAnlLiquidacoes.liquidacao.empenho.numeroCadastro.numero;
      
      historicoAL = "Anulação de liquidação nº $numeroAnulacao do empenho de nº $numeroEmpenho";
      historicoAR = "Retenção da anulação de liquidação nº $numeroAnulacao do empenho de nº $numeroEmpenho";
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){
            
        historico = (map.value.movimento == "Anulação de liquidação" ? historicoAL : historicoAR);
        
        mapDados[map.key] << [
          historico: historico
        ]
        
      }
    }
  }
}

// ANULAÇÕES DE PAGAMENTO
if(listaIdsAnlPagamento.size() > 0 ){
  
  for(ids in listaIdsAnlPagamento.collate(500)){
        
    criterioAnlPagamentos = "anulacao.entidade.id in ($p_entidade) and anulacao.id in (${ids.join(',')})"
    
    dadosAnlPagamentos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos.busca(campos: "id, numeroCadastro.numero, pagamento.empenho.id, pagamento.empenho.numeroCadastro.numero",
                                                                                   criterio: criterioAnlPagamentos)
    
    for(itemAnlPagamentos in dadosAnlPagamentos){
      
      idRegistro = itemAnlPagamentos.id;
      numeroAnulacao = itemAnlPagamentos.numeroCadastro.numero;
      numeroEmpenho = itemAnlPagamentos.pagamento.empenho.numeroCadastro.numero;
      
      historicoAP = "Anulação de pagamento nº $numeroAnulacao do empenho de nº $numeroEmpenho";
      historicoAR = "Retenção da anulação de pagamento nº $numeroAnulacao do empenho de nº $numeroEmpenho";
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){
                
        historico = (map.value.movimento == "Anulação de pagamento" ? historicoAP : historicoAR);
        
        mapDados[map.key] << [
          historico: historico
        ]
        
      }
    }
  }
}

// COMPLEMENTOS DE EMPENHOS
if(listaIdsComplEmpenho.size() > 0){
  
  for(ids in listaIdsComplEmpenho.collate(500)){
        
    criterioComplEmpenhos = "entidade.id in ($p_entidade) and id in (${ids.join(',')})"
    
    dadosComplEmpenhos = Dados.contabilidade.v1.complementosEmpenhos.busca(campos: "id, numeroCadastro.numero, empenho.numeroCadastro.numero",
                                                                           criterio: criterioComplEmpenhos)
    
    for(itemComplEmpenho in dadosComplEmpenhos){
      
      idRegistro = itemComplEmpenho.id;
      numeroComplemento = itemComplEmpenho.numeroCadastro.numero;
      numeroEmpenho = itemComplEmpenho.empenho.numeroCadastro.numero;
      
      historico = "Complemento nº $numeroComplemento do empenho de nº $numeroEmpenho.";
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){
                
        mapDados[map.key] << [
          historico: historico
        ]
        
      }
    }
  }
}

// ARRECADACOES ORCAMENTARIAS
if(listaIdsArrecadacaoOrcamentaria.size() > 0){

  for(ids in listaIdsArrecadacaoOrcamentaria.collate(500)){

    criterioArrecadacao = "entidade.id in ($p_entidade) and id in (${ids.join(',')})";

    dadosArrecadacao = Dados.contabilidade.v1.arrecadacoesOrcamentarias.busca(campos: "id, especificacao",
                                                                              criterio: criterioArrecadacao)
    
    for(itemArrecadacao in dadosArrecadacao){

      idRegistro = itemArrecadacao.id;

      historico = itemArrecadacao.especificacao.expressao(~/\s/).substituirPor(" ");

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        mapDados[map.key] << [
          historico: historico
        ]

      }
    }
  }
}

// ANULACOES DE ARRECADACOES ORCAMENTARIAS
if(listaIdsAnlArrecadacaoOrcamentaria.size() > 0){

  for(ids in listaIdsAnlArrecadacaoOrcamentaria.collate(500)){

    criterioAnlArrecadacao = "anulacao.entidade.id in ($p_entidade) and id in (${ids.join(',')})";

    dadosAnlArrecadacao = Dados.contabilidade.v1.anulacoes.arrecadacoesOrcamentarias.busca(campos: "id, anulacao.motivo",
                                                                                           criterio: criterioAnlArrecadacao)
    
    for(itemAnlArrecadacao in dadosAnlArrecadacao){

      idRegistro = itemAnlArrecadacao.id;
      historico = itemAnlArrecadacao.anulacao.motivo.expressao(~/\s/).substituirPor(" ");

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        mapDados[map.key] << [
          historico: historico
        ]

      }
    }
  }
}

// ARRECADACOES EXTRAORCAMENTARIAS
if(listaIdsArrecadacaoExtra.size() > 0){

  for(ids in listaIdsArrecadacaoExtra.collate(500)){

    criterioArrecadacaoExtra = "entidade.id in ($p_entidade) and id in (${ids.join(',')})";

    dadosArrecadacaoExtra = Dados.contabilidade.v1.arrecadacoesExtraorcamentarias.busca(campos: "id, especificacao",
                                                                                   criterio: criterioArrecadacaoExtra)
    
    for(itemArrecadacaoExtra in dadosArrecadacaoExtra){

      idRegistro = itemArrecadacaoExtra.id;
      historico = itemArrecadacaoExtra.especificacao.expressao(~/\s/).substituirPor(" ");

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        mapDados[map.key] << [
          historico: historico
        ]

      }
    }
  }
}

// ANULACOES DE ARRECADACOES EXTRAORCAMENTARIAS
if(listaIdsAnlArrecadacaoExtra.size() > 0){

  for(ids in listaIdsAnlArrecadacaoExtra.collate(500)){

    criterioAnlArrecadacaoExtra = "anulacao.entidade.id in ($p_entidade) and id in (${ids.join(',')})";

    dadosAnlArrecadacaoExtra = Dados.contabilidade.v1.anulacoes.arrecadacoesExtraorcamentarias.busca(campos: "id, anulacao.motivo",
                                                                                                     criterio: criterioAnlArrecadacaoExtra)
    
    for(itemAnlArrecadacaoExtra in dadosAnlArrecadacaoExtra){

      idRegistro = itemAnlArrecadacaoExtra.id;
      historico = itemAnlArrecadacaoExtra.anulacao.motivo.expressao(~/\s/).substituirPor(" ");

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        mapDados[map.key] << [
          historico: historico
        ]

      }
    }
  }
}

// DEVOLUCOES
if(listaIdsDevolucaoReceita.size() > 0 ){

  for(ids in listaIdsDevolucaoReceita.collate(500)){

    criterioDevolucao = "entidade.id in ($p_entidade) and id in (${ids.join(',')})";

    dadosDevolucao = Dados.contabilidade.v1.devolucoesReceitas.busca(campos: "id, numeroCadastro.numero, finalidade",
                                                                     criterio: criterioDevolucao)

    for(itemDevolucao in dadosDevolucao){

      idRegistro = itemDevolucao.id;
      numeroDevolucao = itemDevolucao.numeroCadastro.numero;
      finalidade = itemDevolucao.finalidade.expressao(~/\s/).substituirPor(" ");

      historico = "Devolução de receita de nº $numeroDevolucao, $finalidade";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        mapDados[map.key] << [
          historico: historico
        ]

      }
    }
  }
}

// DESPESAS EXTRA
if(listaIdsDespesaExtra.size() > 0){

  for(ids in listaIdsDespesaExtra.collate(500)){

    criterioDespesaExtra = "entidade.id in ($p_entidade) and id in (${ids.join(',')})";

    dadosDespesaExtra = Dados.contabilidade.v1.despesasExtras.busca(campos: "id, numeroCadastro.numero",
                                                                    criterio: criterioDespesaExtra)

    for (itemDespesaExtra in dadosDespesaExtra){

      idRegistro = itemDespesaExtra.id;
      numeroDespesaExtra = itemDespesaExtra.numeroCadastro.numero;

      historicoD = "Despesa extra nº $numeroDespesaExtra";
      historicoR = "Retenção orçamentária na despesa extra nº $numeroDespesaExtra";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        historico = (map.value.movimento == "Despesa extra" ? historicoD : historicoR);

        mapDados[map.key] << [
          historico: historico
        ]

      }
    }
  }
}

// ANULAÇÕES DE DESPESA EXTRA
if(listaIdsAnlDespesaExtra.size() > 0){

  for(ids in listaIdsAnlDespesaExtra.collate(500)){

    criterioAnlDespesaExtra = "anulacao.entidade.id in ($p_entidade) and id in (${ids.join(',')})";

    dadosAnlDespesaExtra = Dados.contabilidade.v1.anulacoes.despesasExtras.busca(campos: "id, numeroCadastro.numero, despesaExtra.numeroCadastro.numero",
                                                                                 criterio: criterioAnlDespesaExtra)

    for(itemAnlDespesaExtra in dadosAnlDespesaExtra){

      idRegistro = itemAnlDespesaExtra.id;
      numeroDespesa = itemAnlDespesaExtra.despesaExtra.numeroCadastro.numero;
      numeroAnulacao = itemAnlDespesaExtra.numeroCadastro.numero;

      historicoD = "Anulação de despesa extra nº $numeroAnulacao da despesa extra de nº $numeroDespesa"
      historicoR = "Retenção da anulação de despesa extra nº $numeroAnulacao da despesa extra de nº $numeroDespesa";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        historico = (map.value.movimento == "Anulação de despesa extra" ? historicoD : historicoR);

        mapDados[map.key] << [
          historico: historico
        ]

      }
    }
  }
}

// SAQUES
if(listaIdsSaques.size() > 0){

  for(ids in listaIdsSaques.collate(500)){

    criterioSaques = "operacaoBancaria.entidade.id in ($p_entidade) and operacaoBancaria.id in (${ids.join(',')})"

    dadosSaques = Dados.contabilidade.v1.operacoesBancarias.saques.busca(campos: "operacaoBancaria(id, finalidade, tipo)",
                                                                         criterio: criterioSaques)

    for(itemSaques in dadosSaques){

      idRegistro = itemSaques.operacaoBancaria.id;
      historico = itemSaques.operacaoBancaria.finalidade?:"";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        mapDados[map.key] << [
          historico: historico
        ]

      }
    }
  }
}

// DEPOSITOS
if(listaIdsDepositos.size() > 0){

  for(ids in listaIdsDepositos.collate(500)){

    criterioDepositos = "operacaoBancaria.entidade.id in ($p_entidade) and operacaoBancaria.id in (${ids.join(',')})"

    dadosDepositos = Dados.contabilidade.v1.operacoesBancarias.depositos.busca(campos: "operacaoBancaria(id, finalidade, tipo)",
                                                                            criterio: criterioDepositos)

    for(itemDepositos in dadosDepositos){

      idRegistro = itemDepositos.operacaoBancaria.id;
      historico = itemDepositos.operacaoBancaria.finalidade?:"";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        mapDados[map.key] << [
          historico: historico
        ]

      }
    }
  }
}

// APLICAÇÕES
if(listaIdsAplicacoes.size() > 0){

  for(ids in listaIdsAplicacoes.collate(500)){

    criterioAplicacoes = "operacaoBancaria.entidade.id in ($p_entidade) and operacaoBancaria.id in (${ids.join(',')})"

    dadosAplicacoes = Dados.contabilidade.v1.operacoesBancarias.aplicacoes.busca(campos: "operacaoBancaria(id, finalidade, tipo)",
                                                                                 criterio: criterioAplicacoes)

    for(itemAplicacoes in dadosAplicacoes){

      idRegistro = itemAplicacoes.operacaoBancaria.id;
      historico = itemAplicacoes.operacaoBancaria.finalidade?:"";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        mapDados[map.key] << [
          historico: historico
        ]

      }
    }
  }
}

// RESGATES
if(listaIdsResgates.size() > 0){

  for(ids in listaIdsResgates.collate(500)){

    criterioResgates = "operacaoBancaria.entidade.id in ($p_entidade) and operacaoBancaria.id in (${ids.join(',')})"

    dadosResgates = Dados.contabilidade.v1.operacoesBancarias.resgates.busca(campos: "operacaoBancaria(id, finalidade, tipo)",
                                                                             criterio: criterioResgates)

    for(itemResgastes in dadosResgates){

      idRegistro = itemResgastes.operacaoBancaria.id;
      historico = itemResgastes.operacaoBancaria.finalidade?:"";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        mapDados[map.key] << [
          historico: historico
        ]

      }
    }
  }
}

// AJUSTE BANCÁRIO
if(listaIdsAjustesBancarios.size() > 0){

  for(ids in listaIdsAjustesBancarios.collate(500)){

    criterioAjustes = "operacaoBancaria.entidade.id in ($p_entidade) and operacaoBancaria.id in (${ids.join(',')})"

    dadosAjustes = Dados.contabilidade.v1.operacoesBancarias.ajustesBancarios.busca(campos: "operacaoBancaria(id, finalidade, tipo)",
                                                                                    criterio: criterioAjustes)

    for(itemAjustes in dadosAjustes){

      idRegistro = itemAjustes.operacaoBancaria.id;
      historico = itemAjustes.operacaoBancaria.finalidade?:"";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        mapDados[map.key] << [
          historico: historico
        ]

      }
    }
  }
}

// AJUSTES DE RECURSO
if(listaIdsAjustesRecursos.size() > 0){

  for(ids in listaIdsAjustesRecursos.collate(500)){

    criterioAjustesRecursos = "entidade.id in ($p_entidade) and id in (${ids.join(',')})"
    
    dadosAjustesRecursos = Dados.contabilidade.v1.ajustesRecursos.busca(campos: "id, finalidade",
                                                                        criterio: criterioAjustesRecursos)

    for(itemAjustesRecursos in dadosAjustesRecursos){

      idRegistro = itemAjustesRecursos.id;
      historico = itemAjustesRecursos.finalidade?:"";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        mapDados[map.key] << [
          historico: historico
        ]

      }
    }
  }
}

// AJUSTES EXTRAORÇAMENTÁRIO
if(listaIdsAjustesExtras.size() > 0){  
  
  for(ids in listaIdsAjustesExtras.collate(500)){

    criterioAjustesExtras = "entidade.id in ($p_entidade) and id in (${ids.join(',')})"
    
    dadosAjustesExtras = Dados.contabilidade.v1.ajusteExtra.busca(campos: "id, finalidade",
                                                                        criterio: criterioAjustesExtras)

    for(itemAjustesExtras in dadosAjustesExtras){
      
      idRegistro = itemAjustesExtras.id;
      historico = itemAjustesExtras.finalidade?:"";
      
      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){
        mapDados[map.key] << [
          historico: historico
        ]

      }
    }
  }
}

mapSaldos = [:];
if(listaRecursos == []){
  listaRecursos = mapDados.collect{it.key.recursoId};
  listaRecursos = listaRecursos.unique();
}

if(!p_movimento && !p_numEmpenho){

  for(rec in listaRecursos.collate(100)){
  
    filtroSaldos = "entidade.id in (${p_entidade}) and recurso.id in (${rec.join(',')})"
  
    if(p_visao == "D"){
      filtroSaldos += " and enquadramento = 'DISPONIVEL'"
    }else if(p_visao == "C"){
      filtroSaldos += " and enquadramento = 'COMPROMETIDO'"
    }
  
    if(p_retencao){ 
      filtroSaldos += " and retencaoExercicio.id in ($p_retencao)"
    }
    
    if(p_receitaExtra){ 
      filtroSaldos += " and receitaExtraExercicio.id in ($p_receitaExtra)"
    }
    
    if(p_tipoReceitaExtra){
      filtroSaldos += " and receitaExtraExercicio.receitaExtra.tipo in (${p_tipoReceitaExtra.join(',')})"
    }
    
    param = [ dataInicial: p_dataInicial.format('yyyy-MM-dd'), 
              dataFinal: p_dataInicial.format('yyyy-MM-dd') ]
  
    fonteSaldosDispRecursos = Dados.contabilidade.v1.saldosDisponibilidadeRecursos.busca(criterio: filtroSaldos, 
                                                                                         campos: "recurso(id,numero,descricao), saldoAnterior, enquadramento, contaBancariaEntidade.id", 
                                                                                         parametros: param);
  
    for (itemSaldos in fonteSaldosDispRecursos){ 
  
      if(p_contaBancaria && String.valueOf(itemSaldos.contaBancariaEntidade.id) in p_contaBancaria == false) { continue }
  
      saldoAnterior = (p_visao == "DC" && itemSaldos.enquadramento == "COMPROMETIDO" ? itemSaldos.saldoAnterior * -1 : itemSaldos.saldoAnterior);
      
      chave = [recurso: utilitarios.formatarCampo(mascaraRecurso,itemSaldos.recurso.numero)]
  
      if(mapSaldos[chave]){
        mapSaldos[chave] << [saldoAnterior: mapSaldos[chave].saldoAnterior + saldoAnterior]
      }else{
        mapSaldos[chave] = [saldoAnterior: saldoAnterior,
                            movimento: "",
                            recursoNumero: utilitarios.formatarCampo(mascaraRecurso,itemSaldos.recurso.numero),
                            recursoDescricao: itemSaldos.recurso.descricao]
      }
      
    }
  }
}
  
//-------------------------------------

def newListDatabase = []
for(ln in mapDados.values()){
  linha = setAgrupamentos(p_agrupar,ln)
  linha += setColunas(p_agrupar,p_colunas,ln);
  linha += ln
  newListDatabase << linha
}

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinatura,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)			

if(newListDatabase.size() > 0){

  for(item in newListDatabase){
    chave = [recurso: item.recursoNumero]
    saldoAnterior = mapSaldos[chave]?.saldoAnterior?:0.0;
    fonte.inserirLinha([ 
      grupo1: item.grupo1,
      descGrupo1: item.descGrupo1,
      grupo2: item.grupo2,
      descGrupo2: item.descGrupo2,
      grupo3: item.grupo3,
      descGrupo3: item.descGrupo3,
      data: item.data,
      coluna1: item.coluna1,
      valorColuna1: item.valorColuna1,
      coluna2: item.coluna2,
      valorColuna2: item.valorColuna2,
      coluna3: item.coluna3,
      valorColuna3: item.valorColuna3,
      coluna4: item.coluna4,
      valorColuna4: item.valorColuna4,
      movimento: item.movimento,
      contaBancaria: item.contaBancaria,
      retencaoReceitaExtra: item.retencaoReceitaExtra,
      recursoNumero: item.recursoNumero,
      idRegistro: item.idRegistro,
      historico: item.historico,
      tipo: item.tipo,
      entrada: item.entrada,
      saida: item.saida,
      saldoAnterior: saldoAnterior,
      saldoAnteriorTotal: mapSaldos?.collect{it.value.saldoAnterior}?.sum()?:0.0,
      ordenacaoMovimento: item.ordenacao,
      siaficIdentificacao: siaficIdentificacao,
      listaAssinaturas: listaAssinaturas 
    ])
  }

}else{
    
  for(ln in mapSaldos.values()){
    linha = setAgrupamentos(p_agrupar,ln)
    linha += setColunas(p_agrupar,p_colunas,ln);
    linha += ln
    newListDatabase << linha
  }

  for(item in newListDatabase){
    fonte.inserirLinha([ 
      grupo1: item.grupo1,
      descGrupo1: item.descGrupo1,
      grupo2: item.grupo2,
      descGrupo2: item.descGrupo2,
      grupo3: item.grupo3,
      descGrupo3: item.descGrupo3,
      data: item.data,
      coluna1: item.coluna1,
      valorColuna1: item.valorColuna1,
      coluna2: item.coluna2,
      valorColuna2: item.valorColuna2,
      coluna3: item.coluna3,
      valorColuna3: item.valorColuna3,
      coluna4: item.coluna4,
      valorColuna4: item.valorColuna4,
      movimento: "",
      contaBancaria: "",
      retencaoReceitaExtra: "",
      recursoNumero: item.recursoNumero,
      idRegistro: "",
      historico: "",
      tipo: "",
      entrada: 0.0,
      saida: 0.0,
      saldoAnterior: item.saldoAnterior,
      saldoAnteriorTotal: mapSaldos?.collect{it.value.saldoAnterior}?.sum()?:0.0,
      ordenacaoMovimento: 0,
      siaficIdentificacao: siaficIdentificacao,
      listaAssinaturas: listaAssinaturas 
    ])
  }
}

retornar fonte;