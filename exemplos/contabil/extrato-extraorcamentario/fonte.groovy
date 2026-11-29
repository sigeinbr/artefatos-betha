utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();

p_exercicio = parametros.p_exercicio?.valor?: null;
p_entidade = parametros.p_entidade?.selecionado?.valor?.toLong()?: null;
p_dataInicial = parametros.p_data_inicial.valor;
p_data_inicial = parametros.p_data_inicial?.valor?.format('yyyy-MM-dd')?: null;
p_dataFinal = parametros.p_data_final?.valor
p_data_final = parametros.p_data_final?.valor?.format('yyyy-MM-dd')?: null;
p_visao = parametros.p_visao?.selecionado?.valor?: null;
p_agrupar_por = parametros.p_agrupar_por?.selecionados?.valor?: [];
p_movimento = parametros.p_movimento?.selecionados?.valor?: ['retencao','anulacao_retencao','ajuste_recurso','arrecadacao_orcamentaria','anulacao_arrecadacao_orcamentaria','arrecadacao_extraorcamentaria','anulacao_arrecadacao_extraorcamentaria','despesa_extra','anulacao_despesa_extra','descarte_origem','ajuste_extra'];
p_organograma = parametros.p_organograma?.selecionados?.valor?: null;
p_retencao = parametros.p_retencao?.selecionados?.valor?: null;
p_credor = parametros.p_credor?.selecionados?.valor?: null;
p_receita_extraorcamentaria = parametros.p_receita_extraorcamentaria?.selecionados?.valor?: null;
p_tipo_receita_extraorcamentaria = parametros.p_tipo_receita_extraorcamentaria?.selecionados?.valor?: null;
p_nro_empenho = parametros.p_nro_empenho?.selecionados?.valor?: null;
p_despesa_extra = parametros.p_despesa_extra?.selecionados?.valor?: null;
p_tipo_recurso = parametros.p_tipo_recurso?.selecionado?.valor?: "TODOS";
p_categoria_recurso = parametros.p_categoria_recurso?.selecionado?.valor?: "TODOS";
p_nivel_recurso = parametros.p_nivel_recurso?.selecionado?.valor?.toInteger()?: null;
p_conteudo_nivel_recurso = parametros.p_conteudo_nivel_recurso?.selecionados?.valor?: null;
p_recurso = parametros.p_recurso?.selecionados?.valor?: null;
codigoAssinatura  = parametros.codigoAssinatura?.selecionado?.valor?:null;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def p_assinatura_fonte = null 

// Validação removida: permitir buscar todas as receitas/retenções quando movimento de arrecadação extraorçamentária for selecionado
// if(p_retencao == null && p_receita_extraorcamentaria == null && p_tipo_receita_extraorcamentaria == null){
//   suspender("\n[ERRO] - Para emissão do relatório é necessário informar \nao menos uma retenção ou uma receita extraorçamentaria!")
// }
if(p_conteudo_nivel_recurso != null && p_nivel_recurso == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!")
}
if(p_recurso != null && p_conteudo_nivel_recurso != null){
  suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_nivel_recurso != null && p_conteudo_nivel_recurso == null){
  suspender("\n[ERRO] - É necessário informar um conteúdo válido para o nível do recurso escolhido!")
}

listaIdsRecursos = []
if(p_recurso || p_tipo_recurso != "TODOS" || p_categoria_recurso != "TODOS" || p_conteudo_nivel_recurso){
  
  idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)",criterio : "exercicio.ano = $p_exercicio", primeiro : true)?.configRecurso?.id?:null
  filtroList = []
  niveisRecurso = []
  if(idConfigRecurso == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso válida!")
  }
  
  //Monta a lista de recursos de acordo com os parâmetros selecionados
  listaIdsRecursos = [];
  fonteRecursos = Dados.contabilidade.v1.recursos;
  
  filtroRecursos = "configuracao.id = $idConfigRecurso"
  
  if(p_recurso){
    filtroRecursos += " and id in (${p_recurso.join(',')})"; 
  }
  
  if(p_tipo_recurso == "ORDINARIO"){
    filtroRecursos += " and tipo = 'ORDINARIO'";
  }else if(p_tipo_recurso == "VINCULADO"){
    filtroRecursos += " and tipo = 'VINCULADO'";
  }
  
  if(p_categoria_recurso == 'PRINCIPAL'){
    filtroRecursos += " and superavitFinanceiro = false"
  }else if(p_categoria_recurso == 'SUPERAVIT'){
    filtroRecursos += " and superavitFinanceiro = true"
  }
  
  if(p_conteudo_nivel_recurso != null){
    
    for(it in p_conteudo_nivel_recurso){
      if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
        suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
      }
    }
    
    niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(
      campos: "nivel, descricao, digitos",
      criterio : "configuracao.id = $idConfigRecurso"
    ).collect{it}.sort{it.nivel}
    def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivel_recurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivel_recurso}.digitos.sum() : 0
    def nvRecurso = niveisRecurso.find{it.nivel == p_nivel_recurso}
    for(it in p_conteudo_nivel_recurso){
      def aux = nvRecurso.digitos - "$it".tamanho()
      if(aux < 0){
        suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
      }
      filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
    filtroRecursos += " and (${filtroList.collect{"${it}"}.join(' or ')})"
  }
  
  dadosRecursos = fonteRecursos.busca(criterio: filtroRecursos,campos: "id, numero, tipo, superavitFinanceiro")
  
  percorrer (dadosRecursos) { itemRecursos ->
    listaIdsRecursos << itemRecursos.id
  }
  
  listaIdsRecursos = (listaIdsRecursos.size() > 0) ? listaIdsRecursos.unique() : [0];
}


idsRetencaoParam = [];
if(p_retencao && idsRetencaoParam == []){
  Dados.contabilidade.v1.retencoesExercicios.busca(criterio: "id in (${p_retencao.join(',')})",campos: "retencao(id)").each{ 
    idsRetencaoParam += it.retencao.id
  }
}

idsReceitaExtraParam = [];
if(p_receita_extraorcamentaria && idsReceitaExtraParam == []){
  Dados.contabilidade.v1.receitasExtrasExercicio.busca(criterio: "id in (${p_receita_extraorcamentaria.join(',')})",campos: "receitaExtra(id)").each{ 
    idsReceitaExtraParam += it.receitaExtra.id
  }	
}

if(p_nro_empenho){
  p_nro_empenho = utilitarios.numeracaoDocumentosLotesEmp(p_nro_empenho)
}

if(p_despesa_extra){
  p_despesa_extra = utilitarios.numeracaoDocumentosLotesEmp(p_despesa_extra)
}

idsEmpenhosParam = [:];
idsEmpenhosParam[0] = true;
if(p_nro_empenho && idsEmpenhosParam[0]){
  idsEmpenhosParam.remove(0)
  Dados.contabilidade.v1.empenhos.busca(criterio: "entidade.id = ${p_entidade} and ${p_nro_empenho.replace('empenho.','')}", campos: "id").each{
    idsEmpenhosParam[it.id] = true
  }
}

idsDespesasExtrasParam = [:];
if(p_despesa_extra && idsDespesasExtrasParam == [:]){
  Dados.contabilidade.v1.despesasExtras.busca(criterio: "entidade.id = ${p_entidade} and ${p_despesa_extra.replace('empenho.','numeroCadastro.')}", campos: "id").each{
    idsDespesasExtrasParam[it.id] = true
  }
}

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

configuracoesOrcamentarias = utilitarios.configuracoesCloudV2(p_exercicio);
mascaraRecurso = utilitarios.formatacaoMascara([configuracao: "RECURSO", id: configuracoesOrcamentarias.recurso]);

esquema = [
  valorAnterior: Esquema.numero,
  id: Esquema.caracter,
  descricao: Esquema.caracter,
  data: Esquema.data,
  movimento: Esquema.caracter,
  recurso: Esquema.caracter,
  credor: Esquema.caracter,
  organograma: Esquema.caracter,
  historico: Esquema.caracter,
  vlEntrada: Esquema.numero,
  vlSaida: Esquema.numero,
  entidadeNome: Esquema.caracter,
  agrupaRecurso: Esquema.caracter,
  agrupaData: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                    cpf: Esquema.caracter,
                                    funcao: Esquema.caracter,
                                    complemento: Esquema.caracter ]),
];

fonte = Dados.dinamico.v2.novo(esquema);

descricao = "";
data = "";
movimento = "";
recurso = "";
motivo = "";
credor = "";
organograma = "";
numero = "";
empenho = "";
historico = "";
idRecursoVinculo = "";
origemExtra = false;
tipo = "";
vlEntrada = 0.0;
vlSaida = 0.0;

// listas
listaRetencaoLiquidacao = [];
listaAnlRetencaoLiquidacao = [];
listaDespesaExtraLiquidacao = [];
listaAnlDespesaExtraLiquidacao = [];
listaDescarteOrigemLiquidacao = [];
listaRetencaoPagamento = [];
listaAnlRetencaoPagamentos = [];
listaDespesaExtraPagamento = [];
listaAnlDespesaExtraPagamento = [];
listaDescarteOrigemPagamento = [];
listaRetencaoDespesaExtra = [];
listaAnlRetencaoDespesaExtra = [];
listaDespesaExtraDespesaExtra = [];
listaAnlDespesaExtraDespesaExtra = [];
listaDescarteOrigemDespesaExtra = [];
listaRetExtratoRecurso = [];
listaDespesaExtraPassivo  = [];
listaAnlDespesaExtraPassivo = [];
listaDespesaExtraAtivo = [];
listaAnlDespesaExtraAtivo = [];
listaAnlDespesaExtraAtivosTransf = [];
listaExtratoRecurso = [];
listaArrecadacaoOrcamentaria = [];
listaAnlArrecadacaoOrcamentaria = [];
listaDescarteOrigem = [];
listaDespExtPassivosSemOrigens  = [];
listaRetExtratoRecursos = [];

// mapas
mapaRetencaoLiquidacao = [:];
mapaAnlRetencaoLiquidacao = [:];
mapaDespesaExtraLiquidacao = [:];
mapaAnlDespesaExtraLiquidacao = [:];
mapaDescarteOrigemLiquidacao = [:];
mapaDescarteOrigem = [:];
mapaDespExtPassivosSemOrigens = [:];
mapaRetencaoPagamentos = [:];
mapaAnlRetencaoPagamentos = [:];
mapaDespesaExtraPagamento = [:];
mapaAnlDespesaExtraPagamento = [:];
mapaDescarteOrigemPagamento = [:];
mapaRetencaoDespesaExtra = [:];
mapaAnlRetencaoDespesaExtra = [:];
mapaDespesaExtraDespesaExtra = [:];
mapaAnlDespesaExtraDespesaExtra = [:];
mapaDescarteOrigemDespesaExtra = [:];
mapaDespesaExtraAtivo = [:];
mapaAnlDespesaExtraAtivo = [:];
mapaDespesaExtraPassivo  = [:];
mapaAnlDespesaExtraPassivo  = [:];
mapaArrecadacaoOrcamentaria = [:];
mapaAnlArrecadacaoOrcamentaria = [:];

mapaAnulacaoExtra = [:];
mapaExtra = [:];

dados = [];

entidadeNome = ""
entidadeNome = Dados.contabilidade.v1.entidades.busca(criterio: "id = ${p_entidade}", campos: "nome", primeiro: true).nome

def pegarOrigensExtra = { mapaOrigemParam ->
  if(p_visao == 'entradas_saidas'){
    return mapaOrigemParam
  }
  listaNova = mapaOrigemParam.keySet()
  listaNova.removeAll("")
  listaNova.collate(100).each{ i ->
    Dados.contabilidade.v1.origemExtra.busca(criterio: "recursoVinculo.id in (${i.join(',')}) and valor != 0",campos: "recursoVinculo.id").each{ itemOrigemExtra ->
      mapaOrigemParam[itemOrigemExtra.recursoVinculo.id]["origemExtra"] = true
    }
  }
  return mapaOrigemParam
}

p_tipo_receita_extraorcamentariaNulo = p_tipo_receita_extraorcamentaria?:['ARO', 'DEPOSITO', 'TRANSFERENCIA_FINANCEIRA', 'TRANSFERENCIA_DUODECIMO', 'PAGAMENTO_ANTECIPADO', 'OUTROS']

/* RETEN??O NA LIQUIDA??O (CICLO) - IN?CIO */
// Retenção (Liquidação)
def retencaoLiquidacao = {
  imprimir "retencaoLiquidacao"
  mapaOrigens = [:];
  mapaRetencaoLiquidacao = [:];
  
  filtroLiquidacoes = "liquidacao.data <= ${p_data_final} and retencaoVinculo.retencaoExercicio.retencao.tipo = 'EXTRAORCAMENTARIA' and liquidacao.estadoCadastro.prontoOuEmConversao = true"
  
  if(p_visao == 'entradas_saidas'){
    filtroLiquidacoes += " and liquidacao.data >= ${p_data_inicial} and liquidacao.exercicio.ano = ${p_exercicio}"
  }else if(p_visao == 'origens_pagar'){
    filtroLiquidacoes += " and liquidacao.data >= 1900-01-01"
  }
  
  if(p_despesa_extra){
    return
  }
  
  if(p_retencao){
    filtroLiquidacoes += " and retencaoVinculo.retencaoExercicio.id in (${p_retencao.join(',')})"
  }else{
    return
  }
  
  if(p_organograma){
    filtroLiquidacoes += " and liquidacao.empenho.despesa.organograma.id in (${p_organograma.join(',')})"
  }
  
  if(p_credor){
    filtroLiquidacoes += " and retencaoVinculo.credor.id in (${p_credor.join(',')})"
  }
  
  if(p_nro_empenho){
    filtroLiquidacoes += " and " + p_nro_empenho.replace('empenho.numero', 'liquidacao.empenho.numeroCadastro.numero')    
  }
  
  if(listaIdsRecursos != []){
    filtroLiquidacoes += " and liquidacao.empenho.recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
  }

  Dados.contabilidade.v1.retencoes.liquidacoes.busca(criterio: filtroLiquidacoes,campos: "liquidacao(data, empenho(despesa(organograma(numero, descricao)), numero, exercicio(ano)), numeroCadastro(numero)), retencaoVinculo(id)").each{ itemLiquidacoes ->

    listaRetencaoLiquidacao = [
      id : "",
      descricao : "",
      data : itemLiquidacoes.liquidacao.data,
      movimento : 'Retenção (Liquidação)',
      recurso : "",
      credor : "",
      organograma : itemLiquidacoes.liquidacao.empenho.despesa.organograma.numero + " - " + itemLiquidacoes.liquidacao.empenho.despesa.organograma.descricao,
      historico : 'Retenção na liquidação de nº ' + itemLiquidacoes.liquidacao.numeroCadastro.numero + ' (empenho nº ' + itemLiquidacoes.liquidacao.empenho.numero + "/" + itemLiquidacoes.liquidacao.empenho.exercicio.ano + ').',
      idRecurso : "",
      idRecursoVinculo : "",
      origemExtra : false,
      pagamentoAntecipado : "",
      entidade : 0,
      vlEntrada : 0.0,
      vlSaida : 0.0
    ]
    
    chave = itemLiquidacoes.retencaoVinculo.id
    mapaRetencaoLiquidacao[chave] = listaRetencaoLiquidacao
  }
  
  for(item in mapaRetencaoLiquidacao.keySet().collate(100)){
    
    filtroRetencoesVinculos = "retencaoVinculo.id in (${item.join(',')}) and recursoVinculo.entidade.id = ${p_entidade}"
    
    Dados.contabilidade.v1.recursos.retencoesVinculos.busca(criterio: filtroRetencoesVinculos, campos: "retencaoVinculo(credor(nome, credorJuridica(pessoaJuridica(cnpj)), credorFisica(pessoaFisica(cpf))), retencaoExercicio(retencao(id, descricao, pagamentoAntecipado)), id), recursoVinculo(entidade(id), valor, id, recurso(id, numero, descricao, superavitFinanceiro))").each{ itemRetencoesVinculos ->
      
      chave = itemRetencoesVinculos.retencaoVinculo.id
      
      if(mapaRetencaoLiquidacao[chave]){
        mapaRetencaoLiquidacao[chave]["id"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.id
        mapaRetencaoLiquidacao[chave]["descricao"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.descricao
        mapaRetencaoLiquidacao[chave]["idRecurso"] = itemRetencoesVinculos.recursoVinculo.recurso.id
        mapaRetencaoLiquidacao[chave]["pagamentoAntecipado"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado
        mapaRetencaoLiquidacao[chave]["entidade"] = itemRetencoesVinculos.recursoVinculo.entidade.id
        mapaRetencaoLiquidacao[chave]["idRecursoVinculo"] = itemRetencoesVinculos.recursoVinculo.id
        mapaRetencaoLiquidacao[chave].vlEntrada += (itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)? itemRetencoesVinculos.recursoVinculo.valor: 0.0)
        mapaRetencaoLiquidacao[chave].vlSaida += (itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado.equals(true)? itemRetencoesVinculos.recursoVinculo.valor: 0.0) 
        mapaRetencaoLiquidacao[chave]["recurso"] = itemRetencoesVinculos.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemRetencoesVinculos.recursoVinculo.recurso.numero) + " - (SF) - " + itemRetencoesVinculos.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemRetencoesVinculos.recursoVinculo.recurso.numero) + " - " + itemRetencoesVinculos.recursoVinculo.recurso.descricao
        mapaRetencaoLiquidacao[chave]["credor"] = itemRetencoesVinculos.retencaoVinculo.credor.nome + " (" + (itemRetencoesVinculos.retencaoVinculo.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemRetencoesVinculos.retencaoVinculo.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/, '$1.$2.$3/$4-$5')) + ")"
      }
      
      chaveOrigem = itemRetencoesVinculos.recursoVinculo.id
      mapaOrigens[chaveOrigem] = [ origemExtra: false ]
      
    }
    
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaRetencaoLiquidacao){
    if(map.value.idRecursoVinculo != ""){
      map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    }
    
    if((p_visao == 'origens_pagar' && map.value.origemExtra == true && map.value.pagamentoAntecipado == false) || (p_visao == 'entradas_saidas' || map.value.pagamentoAntecipado == true) && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && map.value.entidade == p_entidade){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value?.historico?:"",
        vlEntrada: map.value?.vlEntrada?:0.00,
        vlSaida: map.value?.vlSaida?:0.00
      ]
    }
    
  }
}
// FIM - Retenção (Liquidação)

// Retenção (Anulação de liquidação)
def retencaoAnulacaoLiquidacao = {
  imprimir "retencaoAnulacaoLiquidacao"
  mapaOrigens = [:];
  filtroLiquidacoes = "anulacao.data <= ${p_data_final} and anulacao.entidade.id = ${p_entidade} and retencaoVinculo.retencaoExercicio.retencao.tipo = 'EXTRAORCAMENTARIA' and anulacao.estadoCadastro.prontoOuEmConversao = true"
  
  if(p_visao == 'entradas_saidas'){
    filtroLiquidacoes += " and anulacao.data >= ${p_data_inicial} and anulacao.exercicio.ano = ${p_exercicio}"
  }else if(p_visao == 'origens_pagar'){
    filtroLiquidacoes += " and anulacao.data >= 1900-01-01"
  }
    
  if(p_despesa_extra){
    return
  }
  
  if(p_retencao){
    filtroLiquidacoes += " and retencaoVinculo.retencaoExercicio.id in (${p_retencao.join(',')})"
  }else{
    return
  }
  
  if(p_organograma){
    filtroLiquidacoes += " and anulacao.liquidacao.empenho.despesa.organograma.id in (${p_organograma.join(',')})"
  }
  
  if(p_nro_empenho){
    filtroLiquidacoes += " and " + p_nro_empenho.replace('empenho.numero', 'anulacao.liquidacao.empenho.numeroCadastro.numero')    
  }
  
  if(listaIdsRecursos != []){
    filtroLiquidacoes += " and anulacao.liquidacao.empenho.recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
  }
  
  dadosLiquidacoes = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes.busca(criterio: filtroLiquidacoes, campos: "retencaoVinculo(id, retencaoExercicio(retencao(descricao, id))), anulacao(numeroCadastro(numero), anulacao(data, motivo), liquidacao(data, empenho(numero, despesa(organograma(numero, descricao)), exercicio(ano)), numeroCadastro(numero)))")
  
  for(itemLiquidacoes in dadosLiquidacoes){
    
    listaAnlRetencaoLiquidacao = [
      id : itemLiquidacoes.retencaoVinculo.retencaoExercicio.retencao.id,
      descricao : itemLiquidacoes.retencaoVinculo.retencaoExercicio.retencao.descricao,
      data : itemLiquidacoes.anulacao.anulacao.data,
      movimento : 'Retenção (Anul. de liquidação)',
      recurso : "",
      idRecurso : "",
      credor : "",
      organograma : itemLiquidacoes.anulacao.liquidacao.empenho.despesa.organograma.numero + " - " + itemLiquidacoes.anulacao.liquidacao.empenho.despesa.organograma.descricao,
      historico : 'Retenção na anulação de liquidação de nº ' + itemLiquidacoes.anulacao.numeroCadastro.numero + ' (empenho nº ' + itemLiquidacoes.anulacao.liquidacao.empenho.numero + "/" + itemLiquidacoes.anulacao.liquidacao.empenho.exercicio.ano + '). ' + itemLiquidacoes.anulacao.anulacao.motivo,
      idRecursoVinculo : "",
      origemExtra : false,
      pagamentoAntecipado : false,
      tipo : "",
      vlEntrada : 0.0,
      vlSaida : 0.0
    ]
    
    chave = itemLiquidacoes.retencaoVinculo.id
    
    mapaAnlRetencaoLiquidacao[chave] = listaAnlRetencaoLiquidacao
  }
  
  for(item in mapaAnlRetencaoLiquidacao.keySet().collate(100)){
    
    filtroRetencoesVinculos = "retencaoVinculo.id in (${item.join(',')}) and recursoVinculo.entidade.id = ${p_entidade}"
    
    Dados.contabilidade.v1.recursos.retencoesVinculos.busca(criterio: filtroRetencoesVinculos,campos: "retencaoVinculo(vinculoOrigem(credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)))), retencaoExercicio(retencao(pagamentoAntecipado)), id), recursoVinculo(recursoVinculoOrigem(id, valor), valor, id, recurso(id, numero, descricao, superavitFinanceiro))").each{ itemRetencoesVinculos ->
      
      if(p_credor && !(itemRetencoesVinculos.retencaoVinculo.vinculoOrigem.credor.id.toInteger() in p_credor)){ // criar filtro
        return
      }
      
      chave = itemRetencoesVinculos.retencaoVinculo.id
      
      if(mapaAnlRetencaoLiquidacao[chave]){
        mapaAnlRetencaoLiquidacao[chave]["idRecursoVinculo"] = itemRetencoesVinculos.recursoVinculo.recursoVinculoOrigem.id 
        mapaAnlRetencaoLiquidacao[chave]["vlEntrada"] += (itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado.equals(true)? itemRetencoesVinculos.recursoVinculo.valor: 0.0)
        mapaAnlRetencaoLiquidacao[chave]["vlSaida"] += (itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)? itemRetencoesVinculos.recursoVinculo.valor: 0.0) 
        mapaAnlRetencaoLiquidacao[chave]["recurso"] = itemRetencoesVinculos.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemRetencoesVinculos.recursoVinculo.recurso.numero) + " - (SF) - " + itemRetencoesVinculos.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemRetencoesVinculos.recursoVinculo.recurso.numero) + " - " + itemRetencoesVinculos.recursoVinculo.recurso.descricao
        mapaAnlRetencaoLiquidacao[chave]["pagamentoAntecipado"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado
        mapaAnlRetencaoLiquidacao[chave]["idRecurso"] = itemRetencoesVinculos.recursoVinculo.recurso.id
        mapaAnlRetencaoLiquidacao[chave]["credor"] = itemRetencoesVinculos.retencaoVinculo.vinculoOrigem.credor.nome + " (" + (itemRetencoesVinculos.retencaoVinculo.vinculoOrigem.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemRetencoesVinculos.retencaoVinculo.vinculoOrigem.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/, '$1.$2.$3/$4-$5')) + ")"
      }
      
      chaveOrigem = itemRetencoesVinculos.recursoVinculo.recursoVinculoOrigem.id 
      mapaOrigens[chaveOrigem] = [ origemExtra: false ]
      
    }
    
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaAnlRetencaoLiquidacao){
    if(map.value.idRecursoVinculo != ""){
      map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    }
    if(((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true) || ((p_visao == 'entradas_saidas' || map.value.pagamentoAntecipado == true) && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0))){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value?.historico?:"",
        vlEntrada: map.value?.vlEntrada?:0.00,
        vlSaida: map.value?.vlSaida?:0.00
      ]
    }
    
  }
}
// FIM - Retenção (Anulação de liquidação)

// Despesa extra liquidacao
def despesaExtraLiquidacao = {
  imprimir "despesaExtraLiquidacao"
  mapaOrigens = [:];
  
  if(p_visao == "entradas_saidas"){
    filtroDespesasExtras = "entidade.id = ${p_entidade} and ((baixa.data is not null and baixa.data >= $p_data_inicial and baixa.data <= $p_data_final) or (baixa.data is null and data >= $p_data_inicial and data <= $p_data_final)) and paga = true"
  }else if(p_visao == "origens_pagar"){
    filtroDespesasExtras = "entidade.id = ${p_entidade} and ((baixa.data is not null and baixa.data >= 1900-01-01 and baixa.data <= $p_data_final) or (baixa.data is null and data >= 1900-01-01 and data <= $p_data_final)) and paga = true"
  }
  
  if(p_despesa_extra){
    filtroDespesasExtras += " and ${p_despesa_extra.replaceAll("empenho", "numeroCadastro")}"
  }

  listaIdsDespesasExtras = Dados.contabilidade.v1.despesasExtras.busca(criterio: filtroDespesasExtras,campos: "id").collect{it.id}
  
  for(i in listaIdsDespesasExtras.collate(200)){
    
    filtroOrigensDespesaExtra = "classificacaoDespesaExtra.despesaExtra.id in (${i.join(',')}) and classificacaoDespesaExtra.retencao.pagamentoAntecipado = false and classificacaoDespesaExtra.retencao.tipo = 'EXTRAORCAMENTARIA' and liquidacaoOrigem.id is not null"
    
    if(idsRetencaoParam != []){
      filtroOrigensDespesaExtra += " and classificacaoDespesaExtra.retencao.id in (${idsRetencaoParam.join(',')})"
    }else{
      return
    }
    
    if(p_organograma){
      filtroOrigensDespesaExtra += " and liquidacaoOrigem.empenho.despesa.organograma.id in (${p_organograma.join(',')})"
    }
    
    if(listaIdsRecursos != []){
      filtroOrigensDespesaExtra += " and recursoVinculoOrigem.recurso.id in (${listaIdsRecursos.join(',')})"
    }    

    Dados.contabilidade.v1.origensClassificacoesDespesasExtras.busca(criterio: filtroOrigensDespesaExtra, campos: "liquidacaoOrigem.estadoCadastro.prontoOuEmConversao, classificacaoDespesaExtra(despesaExtra(baixa(data), data, credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))), numeroCadastro(numero), especificacao), retencao(id, descricao, tipo, pagamentoAntecipado)), recursoVinculo(recurso(numero, descricao, id, superavitFinanceiro), valor, id), recursoVinculoOrigem(id), liquidacaoOrigem(empenho(id, despesa(organograma(numero, descricao)), numeroCadastro(numero), exercicio(ano)))").each{ itemClassificacoesDespesasExtras ->
      
      if(itemClassificacoesDespesasExtras.liquidacaoOrigem.estadoCadastro.prontoOuEmConversao != true){
        return
      }
      
      if(p_credor && !(itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.id.toInteger() in p_credor)){ // criar filtro
        return
      }
      
      if(p_nro_empenho && !(idsEmpenhosParam[itemClassificacoesDespesasExtras.liquidacaoOrigem.empenho.id])){// criar filtro
        return
      }
      
      listaDespesaExtraLiquidacao = [
        id : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.id,
        descricao : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.descricao,
        data : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.baixa.data?: itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.data,
        movimento : 'Despesa Extra',
        recurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - (SF) - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao,
        idRecurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.id,
        credor : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.nome + " (" + (itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
        organograma : itemClassificacoesDespesasExtras.liquidacaoOrigem.empenho.despesa.organograma.numero + ' ' +itemClassificacoesDespesasExtras.liquidacaoOrigem.empenho.despesa.organograma.descricao,
        historico : 'Despesa extra de nº ' + itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero + ' (retenção do empenho nº ' +  itemClassificacoesDespesasExtras.liquidacaoOrigem.empenho.numeroCadastro.numero + '/'+ itemClassificacoesDespesasExtras.liquidacaoOrigem.empenho.exercicio.ano + ")." + itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.especificacao,
        origemExtra : false,
        tipo : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.tipo,
        pagamentoAntecipado : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.pagamentoAntecipado,
        vlEntrada : 0.0,
        idRecursoVinculo : itemClassificacoesDespesasExtras.recursoVinculoOrigem?.id?:"",
        vlSaida : itemClassificacoesDespesasExtras.recursoVinculo.valor?:0.0
      ]
      
      chaveOrigem = itemClassificacoesDespesasExtras.recursoVinculoOrigem.id
      mapaOrigens[chaveOrigem] = [ origemExtra: false ]
      
      chave = itemClassificacoesDespesasExtras.recursoVinculo.id 
      mapaDespesaExtraLiquidacao[chave] = listaDespesaExtraLiquidacao

    }
    
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaDespesaExtraLiquidacao){
    if(map.value.idRecursoVinculo != ""){
      map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    }
    if(((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true && map.value.tipo == 'EXTRAORCAMENTARIA' && map.value.pagamentoAntecipado == false) || (p_visao == 'entradas_saidas' && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0))){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value?.historico?:"",
        vlEntrada: map.value?.vlEntrada?:0.00,
        vlSaida: map.value?.vlSaida?:0.00
      ]
    }
    
  }
}
// FIM - Despesa extra liquidacao

// Anulação despesa extra liquidacao
def anulacaoDespesaExtraLiquidacao = {
  imprimir "anulacaoDespesaExtraLiquidacao"
  mapaOrigens = [:];
  mapaRetencao = [:];
  filtroDespesasExtras = "anulacao.exercicio.ano = ${p_exercicio} and anulacao.entidade.id = ${p_entidade} and anulacao.data >= $p_data_inicial and anulacao.data <= $p_data_final"
  
  if(p_despesa_extra){
    filtroDespesasExtras += " and ${p_despesa_extra.replaceAll("empenho", "despesaExtra.numeroCadastro")}"
  }
  
  if(p_visao == 'entradas_saidas'){
    filtroDespesasExtras += " and anulacao.data >= ${p_data_inicial} and anulacao.exercicio.ano = ${p_exercicio} and despesaExtra.baixa.data <= $p_data_final"
  }else if(p_visao == 'origens_pagar'){
    filtroDespesasExtras += " and anulacao.data >= 1900-01-01"
  }
  
  listaIdsDespesasExtras = Dados.contabilidade.v1.anulacoes.despesasExtras.busca(ordenacao: "despesaExtra.id",criterio: filtroDespesasExtras,campos: "anulacao.id").collect{it.anulacao.id}?:[0]
  
  for(i in listaIdsDespesasExtras.collate(200)){
    
    filtroOrigensAnlDespesaExtra = "classificacaoAnulacaoDespesaExtra.anulacao.id in (${i.join(',')}) and classificacaoAnulacaoDespesaExtra.retencao.pagamentoAntecipado = false and classificacaoAnulacaoDespesaExtra.retencao.tipo = 'EXTRAORCAMENTARIA'"
    
    if(idsRetencaoParam != []){
      filtroOrigensAnlDespesaExtra += " and classificacaoAnulacaoDespesaExtra.retencao.id in (${idsRetencaoParam.join(',')})"
    }else{
      return
    }
    
    if(listaIdsRecursos != []){
      filtroOrigensAnlDespesaExtra += " and recursoVinculoOrigem.recurso.id in (${listaIdsRecursos.join(',')})"
    }

    Dados.contabilidade.v1.origemClassificacaoAnulacaoDespesaExtra.busca(criterio: filtroOrigensAnlDespesaExtra, campos: "classificacaoAnulacaoDespesaExtra(vinculoOrigem(id, retencao(id, descricao, tipo, pagamentoAntecipado)), anulacaoDespesaExtra(anulacao(data, motivo), numeroCadastro(numero), despesaExtra(estadoCadastro(prontoOuEmConversao), credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)))))), recursoVinculo(recurso(numero, descricao, id, superavitFinanceiro), valor, id,  recursoVinculoOrigem(id))" ).each{ itemClassificacoesDespesasExtras ->
      
      if(itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.estadoCadastro.prontoOuEmConversao != true){
        return
      }
      
      if(p_credor && !(itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.id.toInteger() in p_credor)){ // criar filtro
        return
      }
      
      listaAnlDespesaExtraLiquidacao = [
        id : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.id,
        descricao : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.descricao,
        data : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.data,
        movimento : 'Anulação de Despesa Extra',
        recurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - (SF) - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao,
        idRecurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.id,
        credor : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.nome + " (" + (itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
        organograma :  "",
        empenho : "",
        historico : 'Anulação de despesa Extra de nº ' + itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.numeroCadastro.numero + ' (retenção do empenho nº ' + "). " + itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.motivo,
        origemExtra : false,
        liquidacaoOrigem : false,
        tipo : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.tipo,
        pagamentoAntecipado : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.pagamentoAntecipado,
        vlEntrada : itemClassificacoesDespesasExtras.recursoVinculo.valor?:0.0,
        idRecursoVinculo : itemClassificacoesDespesasExtras.recursoVinculo.recursoVinculoOrigem.id,
        vlSaida : 0.0,
        idsRetencao : 0
      ]
      
      chaveOrigem = itemClassificacoesDespesasExtras.recursoVinculo.recursoVinculoOrigem.id
      mapaOrigens[chaveOrigem] = [ origemExtra: false, idsRetencao: 0 ]
      
      chave = itemClassificacoesDespesasExtras.recursoVinculo.id
      mapaAnlDespesaExtraLiquidacao[chave] = listaAnlDespesaExtraLiquidacao

    }
    
  }
  
  
  listaIdsEmpenhos = mapaAnlDespesaExtraLiquidacao.values().idRecursoVinculo
  listaIdsEmpenhos.removeAll("")
  listaIdsEmpenhos.each{ itemIds ->
    
    Dados.contabilidade.v1.recursos.retencoesVinculos.busca(criterio: "recursoVinculo.id in (${itemIds})", campos: "retencaoVinculo.retencaoExercicio.retencao.id, retencaoVinculo.id, recursoVinculo.id").each{ itemRetencaoVinculo ->
      mapaOrigens[itemRetencaoVinculo.recursoVinculo.id]["idsRetencao"] = itemRetencaoVinculo.retencaoVinculo.id
      
      chaveRetencao = itemRetencaoVinculo.retencaoVinculo.id
      mapaRetencao[chaveRetencao] = [ empenho: "", organograma: "", liquidacaoOrigem: false ]
    }
    
  }
  
  idsRetencao = mapaOrigens.values().idsRetencao
  idsRetencao = idsRetencao.unique()
  idsRetencao.removeAll("")
  idsRetencao.collate(100).each{ i ->
    
    criterioRetencaoLiquidacao = "retencaoVinculo.id in (${i.join(',')})"
    
    if(p_nro_empenho){
      criterioRetencaoLiquidacao += " and " + p_nro_empenho.replace('empenho.numero', 'liquidacao.empenho.numeroCadastro.numero')    
    }
    
    if(p_organograma){
      criterioRetencaoLiquidacao += "and liquidacao.empenho.despesa.organograma.id in (${p_organograma.join(',')})"
    }
    
    Dados.contabilidade.v1.retencoes.liquidacoes.busca(criterio: criterioRetencaoLiquidacao, campos: "liquidacao.empenho.id, liquidacao.empenho.numero, liquidacao.empenho.exercicio.ano, retencaoVinculo.id, retencaoVinculo.vinculoOrigem.id, liquidacao.empenho.recursoVinculo.id, liquidacao.empenho.despesa.organograma.numero, liquidacao.empenho.despesa.organograma.descricao").each{ itemLiquidacoes ->
      mapaRetencao[itemLiquidacoes.retencaoVinculo.id]["empenho"] = itemLiquidacoes.liquidacao.empenho.numero + "/" + itemLiquidacoes.liquidacao.empenho.exercicio.ano
      mapaRetencao[itemLiquidacoes.retencaoVinculo.id]["organograma"] = itemLiquidacoes.liquidacao.empenho.despesa.organograma.numero + ' - ' +itemLiquidacoes.liquidacao.empenho.despesa.organograma.descricao
      mapaRetencao[itemLiquidacoes.retencaoVinculo.id]["liquidacaoOrigem"] = true
    }
    
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaAnlDespesaExtraLiquidacao.sort{ a, b -> b.value.data <=> a.value.data }){
    if(map.value.idRecursoVinculo != ""){
      map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
      map['value']['idsRetencao'] = mapaOrigens[map.value.idRecursoVinculo].idsRetencao
      map['value']['empenho'] = mapaRetencao[map.value.idsRetencao].empenho
      map['value']['organograma'] = mapaRetencao[map.value.idsRetencao].organograma
      map['value']['liquidacaoOrigem'] = mapaRetencao[map.value.idsRetencao].liquidacaoOrigem
    }
    
    if((((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true && map.value.tipo == 'EXTRAORCAMENTARIA' && map.value.pagamentoAntecipado == false) || (p_visao == 'entradas_saidas' && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0))) && map.value.liquidacaoOrigem == true){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value.historico.replaceAll("empenho nº ", "empenho nº "+map.value.empenho),
        vlEntrada: map.value.vlEntrada,
        vlSaida: map.value.vlSaida?:0.0
      ]
    }
    
  }
}
// FIM - Anulação Despesa extra liquidacao

// Descarte de origem (liquidacao)
def descarteOrigemLiquidacao = {
  mapaOrigens = [:];
  imprimir "descarteOrigemLiquidacao"
  
  if(p_despesa_extra){
    return
  }
  
  idsEmpenhosParam.keySet().collate(200).each{
    
    criterioDescarteOrigemExtra = "data >= ${p_data_inicial} and data <= ${p_data_final} and entidade.id = ${p_entidade} and liquidacao.id is not null"
    
    if(p_visao == 'entradas_saidas'){
      filtroLiquidacoes = "data >= ${p_data_inicial} and data <= ${p_data_final} and entidade.id = ${p_entidade} and liquidacao.id is not null and exercicio.ano = ${p_exercicio}"
    }
    
    if(it != [0]){
      criterioDescarteOrigemExtra += " and liquidacao.empenho.id in (${it.join(',')})"
    }    
    
    if(listaIdsRecursos != []){
      criterioDescarteOrigemExtra += " and recursoVinculoOrigem.recurso.id in (${listaIdsRecursos.join(',')})"
    }
    
    Dados.contabilidade.v1.descarteOrigemExtra.busca(campos: "data, recursoVinculoOrigem(recurso(numero, descricao, id, superavitFinanceiro), id, valor), liquidacaoOrigem(estadoCadastro(prontoOuEmConversao), empenho(despesa(organograma(id, numero, descricao)), numero, exercicio(ano))), recursoVinculo(id)", criterio: criterioDescarteOrigemExtra).each{ itemDescarteOrigem ->
      
      if(itemDescarteOrigem.liquidacaoOrigem.estadoCadastro.prontoOuEmConversao != true){
        return
      }
      
      if(p_organograma && !(itemDescarteOrigem.liquidacaoOrigem.empenho.despesa.organograma.id.toInteger() in p_organograma)){//criar filtro
        return
      }
      
      listaDescarteOrigemLiquidacao = [
        id : "",
        descricao : "",
        data : itemDescarteOrigem.data,
        movimento : 'Descarte origem',
        recurso : itemDescarteOrigem.recursoVinculoOrigem.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemDescarteOrigem.recursoVinculoOrigem.recurso.numero) + " - " + itemDescarteOrigem.recursoVinculoOrigem.recurso.descricao:utilitarios.formatarCampo(mascaraRecurso, itemDescarteOrigem.recursoVinculoOrigem.recurso.numero) + " - (SF) - " + itemDescarteOrigem.recursoVinculoOrigem.recurso.descricao,
        idRecurso : itemDescarteOrigem.recursoVinculoOrigem.recurso.id,
        credor : "",
        organograma : itemDescarteOrigem.liquidacaoOrigem.empenho.despesa.organograma.numero + " - " + itemDescarteOrigem.liquidacaoOrigem.empenho.despesa.organograma.descricao,
        historico : 'Descarte de origem (retenção do empenho nº ' + itemDescarteOrigem.liquidacaoOrigem.empenho.numero + '/' + itemDescarteOrigem.liquidacaoOrigem.empenho.exercicio.ano + ').',
        idRecursoVinculo : itemDescarteOrigem.recursoVinculoOrigem.id,
        origemExtra : false,
        tipo : "",
        pagamentoAntecipado : "",
        vlEntrada : 0.0,
        vlSaida : itemDescarteOrigem.recursoVinculoOrigem.valor  
      ]
      
      chaveOrigem = itemDescarteOrigem.recursoVinculoOrigem.id
      mapaOrigens[chaveOrigem] = [ id: "", descricao: "", credor: "", tipo: "", pagamentoAntecipado: "", origemExtra: false ]
      
      chave = itemDescarteOrigem.recursoVinculo.id
      mapaDescarteOrigemLiquidacao[chave] = listaDescarteOrigemLiquidacao   
    }
  }
  
  for(i in mapaDescarteOrigemLiquidacao.values().idRecursoVinculo.unique().collate(200)){
    
    filtroRecursosRetencoesVinculos = "recursoVinculo.id in (${i.join(',')}) and retencaoVinculo.retencaoExercicio.retencao.tipo = 'EXTRAORCAMENTARIA'"
    
    if(idsRetencaoParam != []){
      filtroRecursosRetencoesVinculos += " and retencaoVinculo.retencaoExercicio.retencao.id in (${idsRetencaoParam.join(',')})"
    }else{
      return
    }
    
    Dados.contabilidade.v1.recursos.retencoesVinculos.busca(criterio: filtroRecursosRetencoesVinculos, campos: "recursoVinculo(id), retencaoVinculo(retencaoExercicio(id, retencao(id, descricao, tipo, pagamentoAntecipado)), credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))))").each{ itemRetencoesVinculos ->
      
      if(p_credor && !(itemRetencoesVinculos.retencaoVinculo.credor.id.toInteger() in p_credor)){ // criar filtro
        return
      }
      
      mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["descricao"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.descricao
      mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["id"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.id
      mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["credor"] = itemRetencoesVinculos.retencaoVinculo.credor.nome + " (" + (itemRetencoesVinculos.retencaoVinculo.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemRetencoesVinculos.retencaoVinculo.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")"
      mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["tipo"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.tipo
      mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["pagamentoAntecipado"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado
    }
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaDescarteOrigemLiquidacao){
    map['value']['id'] = mapaOrigens[map.value.idRecursoVinculo].id
    map['value']['descricao'] = mapaOrigens[map.value.idRecursoVinculo].descricao
    map['value']['tipo'] = mapaOrigens[map.value.idRecursoVinculo].tipo
    map['value']['pagamentoAntecipado'] = mapaOrigens[map.value.idRecursoVinculo].pagamentoAntecipado
    map['value']['credor'] = mapaOrigens[map.value.idRecursoVinculo].credor
    map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    if(((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && (p_visao == 'origens_pagar' && map.value.origemExtra == true) && map.value.tipo == 'EXTRAORCAMENTARIA' && map.value.pagamentoAntecipado == false) || ((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'entradas_saidas' && map.value.tipo == 'EXTRAORCAMENTARIA' && map.value.pagamentoAntecipado == false)){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value?.historico?:"",
        vlEntrada: map.value?.vlEntrada?:0.00,
        vlSaida: map.value?.vlSaida?:0.00
      ]
    }
  }
}
// FIM - Descarte de origem (liquidacao)
/* RETEN??O NA LIQUIDA??O (CICLO) - FIM */

/* RETEN??O NO PAGAMENTO (CICLO) - IN?CIO */
// Retenção (Pagamento)
def retencaoPagamento = {
  imprimir "retencaoPagamento"
  mapaOrigens = [:];
  filtroPagamentos = "pagamento.data <= ${p_data_final} and retencaoVinculo.retencaoExercicio.retencao.tipo = 'EXTRAORCAMENTARIA'"
  
  if(p_visao == 'entradas_saidas'){
    filtroPagamentos += " and pagamento.exercicio.ano = ${p_exercicio} and pagamento.data >= ${p_data_inicial}"
  }else if(p_visao == 'origens_pagar'){
    filtroPagamentos += " and pagamento.data >= 1900-01-01"
  }
  
  if(p_despesa_extra){
    return
  }
  
  if(p_retencao){
    filtroPagamentos += " and retencaoVinculo.retencaoExercicio.id in (${p_retencao.join(',')})"
  }else{
    return
  }
  
  if(p_organograma){
    filtroPagamentos += " and pagamento.empenho.despesa.organograma.id in (${p_organograma.join(',')})"
  }
  
  if(p_nro_empenho){
    filtroPagamentos += " and " + p_nro_empenho.replace('empenho.numero', 'pagamento.empenho.numero')    
  }
  
  if(listaIdsRecursos != []){
    filtroPagamentos += " and pagamento.empenho.recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
  }
  
  Dados.contabilidade.v1.retencoes.pagamentos.busca(criterio: filtroPagamentos,campos: "pagamento(estadoCadastro(prontoOuEmConversao), id, numeroCadastro(numero), exercicio(ano), data, empenho(id, numeroCadastro(numero), despesa(organograma(numero, descricao)), numero, exercicio(ano), recursoVinculo(recursoVinculoOrigem(id), id, recurso(id, numero, descricao, superavitFinanceiro), valor),credor(nome,credorFisica.pessoaFisica.cpf,credorJuridica.pessoaJuridica.cnpj))), retencaoVinculo(id, retencaoExercicio(retencao(id, tipo, descricao, pagamentoAntecipado)), credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))))").each{ itemPagamentos ->
    
    if(itemPagamentos.pagamento.estadoCadastro.prontoOuEmConversao != true){
      return
    }
    
    if(p_credor && !(itemPagamentos.retencaoVinculo.credor.id.toInteger() in p_credor)){//criar filtro
      return      
    }
    
    credor = ""
    credor = itemPagamentos.retencaoVinculo.credor.nome + " (" + (itemPagamentos.retencaoVinculo.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemPagamentos.retencaoVinculo.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")"
    if(credor == " ()"){
    	credor = itemPagamentos.pagamento.empenho.credor.nome + " (" + (itemPagamentos.pagamento.empenho.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemPagamentos.pagamento.empenho.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")"
    }
    
    listaRetencaoPagamento = [
      id : itemPagamentos.retencaoVinculo.retencaoExercicio.retencao.id,
      descricao : itemPagamentos.retencaoVinculo.retencaoExercicio.retencao.descricao,
      data : itemPagamentos.pagamento.data,
      movimento : 'Retenção (Pagamento)',
      recurso : itemPagamentos.pagamento.empenho.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemPagamentos.pagamento.empenho.recursoVinculo.recurso.numero) + " - (SF) - " + itemPagamentos.pagamento.empenho.recursoVinculo.recurso.descricao:utilitarios.formatarCampo(mascaraRecurso, itemPagamentos.pagamento.empenho.recursoVinculo.recurso.numero) + " - " + itemPagamentos.pagamento.empenho.recursoVinculo.recurso.descricao,
      idRecurso : itemPagamentos.pagamento.empenho.recursoVinculo.recurso.id,
      credor : credor,
      organograma : itemPagamentos.pagamento.empenho.despesa.organograma.numero + " - " + itemPagamentos.pagamento.empenho.despesa.organograma.descricao,
      historico : 'Retenção no pagamento de nº ' + itemPagamentos.pagamento.numeroCadastro.numero + ' (' + itemPagamentos.pagamento.empenho.numero + '/' + itemPagamentos.pagamento.empenho.exercicio.ano + ').',
      idRecursoVinculo : "",
      origemExtra : false,
      tipo : itemPagamentos.retencaoVinculo.retencaoExercicio.retencao.tipo,
      pagamentoAntecipado : itemPagamentos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado,
      vlEntrada : 0.0,
      vlSaida : 0.0,
      entidade : 0
    ]
    
    chave = itemPagamentos.retencaoVinculo.id
    mapaRetencaoPagamentos[chave] = listaRetencaoPagamento
  }  
  
  mapaRetencaoPagamentos.keySet().collate(200).each{ i ->
    
    Dados.contabilidade.v1.recursos.retencoesVinculos.busca(criterio: "retencaoVinculo.id in (${i.join(',')}) and recursoVinculo.entidade.id = ${p_entidade}",campos: "recursoVinculo(id, valor, entidade(id)), retencaoVinculo(id, retencaoExercicio(retencao(pagamentoAntecipado)))").each{ itemPagamentos ->
      chave = itemPagamentos.retencaoVinculo.id
      
      if(mapaRetencaoPagamentos[chave]){
        mapaRetencaoPagamentos[chave]["idRecursoVinculo"] = itemPagamentos.recursoVinculo.id
        mapaRetencaoPagamentos[chave]["vlEntrada"] = (itemPagamentos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)? itemPagamentos.recursoVinculo.valor: 0.0)
        mapaRetencaoPagamentos[chave]["vlSaida"] = (itemPagamentos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado.equals(true)? itemPagamentos.recursoVinculo.valor: 0.0)
        mapaRetencaoPagamentos[chave]["entidade"] = itemPagamentos.recursoVinculo.entidade.id
      }
      
      chaveOrigem = itemPagamentos.recursoVinculo.id
      mapaOrigens[chaveOrigem] = [ origemExtra: false ]
      
    }
    
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaRetencaoPagamentos){
    if(map.value.idRecursoVinculo != ""){
      map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    }
    if((((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true && map.value.pagamentoAntecipado == false) || (p_visao == 'entradas_saidas' || map.value.pagamentoAntecipado == true) && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0)) && map.value.entidade == p_entidade){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value?.historico?:"",
        vlEntrada: map.value?.vlEntrada?:0.00,
        vlSaida: map.value?.vlSaida?:0.00
      ]
    }
  }
}
// FIM - Retenção (Pagamento)

// Retenção (Anul. de pagamento)
def retencaoAnulacaoPagamento = {
  imprimir "retencaoAnulacaoPagamento"
  filtroAnulacaoPagamentos = "anulacao.data <= ${p_data_final} and retencaoVinculo.retencaoExercicio.retencao.tipo = 'EXTRAORCAMENTARIA' and anulacao.entidade.id = ${p_entidade}"
  
  if(p_visao == 'entradas_saidas'){
    filtroAnulacaoPagamentos += " and anulacao.exercicio.ano = ${p_exercicio} and anulacao.data >= ${p_data_inicial}"
  }else if(p_visao == 'origens_pagar'){
    filtroAnulacaoPagamentos += " and anulacao.data >= 1900-01-01"
  }
    
  if(p_despesa_extra){
    return
  }
  
  if(p_retencao){
    filtroAnulacaoPagamentos += " and retencaoVinculo.retencaoExercicio.id in (${p_retencao.join(',')})"
  }else{
    return
  }
  
  if(p_organograma){
    filtroAnulacaoPagamentos += " and anulacao.pagamento.empenho.despesa.organograma.id in (${p_organograma.join(',')})"
  }
  
  if(p_nro_empenho){
    filtroAnulacaoPagamentos += " and " + p_nro_empenho.replace('empenho.numero', 'anulacao.pagamento.empenho.numeroCadastro.numero')    
  }
  
  Dados.contabilidade.v1.retencoes.anulacoes.pagamentos.busca(criterio: filtroAnulacaoPagamentos,campos: "anulacao(anulacao(data, motivo, valor), pagamento(estadoCadastro(prontoOuEmConversao), empenho(despesa(organograma(numero, descricao)), recursoVinculo(recurso(id, numero, descricao)), numero, exercicio(ano))), numeroCadastro(numero)), retencaoVinculo(id, retencaoExercicio(retencao(id, descricao, tipo, pagamentoAntecipado)), credor(nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))))").each{ itemPagamentos ->
    
    if(itemPagamentos.anulacao.pagamento.estadoCadastro.prontoOuEmConversao != true){
      return
    }
    
    if(listaIdsRecursos != [] && !(itemPagamentos.anulacao.pagamento.empenho.recursoVinculo.recurso.id in listaIdsRecursos)){//criar filtro
      return
    }
    
    listaAnlRetencaoPagamentos = [
      id : itemPagamentos.retencaoVinculo.retencaoExercicio.retencao.id,
      descricao : itemPagamentos.retencaoVinculo.retencaoExercicio.retencao.descricao,
      data : itemPagamentos.anulacao.anulacao.data,
      movimento : 'Retenção (Anul. de pagamento)',
      recurso : "",
      credor : "",
      organograma : itemPagamentos.anulacao.pagamento.empenho.despesa.organograma.numero + " - " + itemPagamentos.anulacao.pagamento.empenho.despesa.organograma.descricao,
      historico : 'Retenção na anulação de pagamento de nº ' + itemPagamentos.anulacao.numeroCadastro.numero + ' (empenho nº ' + itemPagamentos.anulacao.pagamento.empenho.numero + '/' + itemPagamentos.anulacao.pagamento.empenho.exercicio.ano + '). ' + itemPagamentos.anulacao.anulacao.motivo,
      idRecursoVinculo : "",
      idRecurso : "",
      origemExtra : false,
      tipo : itemPagamentos.retencaoVinculo.retencaoExercicio.retencao.tipo,
      pagamentoAntecipado : itemPagamentos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado,
      vlEntrada : 0.0,
      vlSaida : 0.0
    ]
    
    chave = itemPagamentos.retencaoVinculo.id
    mapaAnlRetencaoPagamentos[chave] = listaAnlRetencaoPagamentos
  }
  
  mapaAnlRetencaoPagamentos.keySet().collate(200).each{ i ->
    
    Dados.contabilidade.v1.recursos.retencoesVinculos.busca(criterio: "retencaoVinculo.id in (${i.join(',')})", campos: "retencaoVinculo.id, recursoVinculo.recursoVinculoOrigem.id, recursoVinculo.id, retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado, recursoVinculo.valor, recursoVinculo.recurso.numero, recursoVinculo.recurso.descricao, retencaoVinculo.vinculoOrigem.credor.nome, retencaoVinculo.vinculoOrigem.credor.credorFisica.pessoaFisica.cpf, retencaoVinculo.vinculoOrigem.credor.credorJuridica.pessoaJuridica.cnpj,recursoVinculo.recurso.id, retencaoVinculo.vinculoOrigem.credor.id, recursoVinculo.recurso.superavitFinanceiro").each{ itemPagamentos ->
      
      if(p_credor && !(itemPagamentos.retencaoVinculo.vinculoOrigem.credor.id.toInteger() in p_credor)){ // criar filtro
        return
      }
      
      chave = itemPagamentos.retencaoVinculo.id
      
      if(mapaAnlRetencaoPagamentos[chave]){
        mapaAnlRetencaoPagamentos[chave]["recurso"] = itemPagamentos.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemPagamentos.recursoVinculo.recurso.numero) + " - (SF) - " + itemPagamentos.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemPagamentos.recursoVinculo.recurso.numero) + " - " + itemPagamentos.recursoVinculo.recurso.descricao
        mapaAnlRetencaoPagamentos[chave]["idRecurso"] = itemPagamentos.recursoVinculo.recurso.id
        mapaAnlRetencaoPagamentos[chave]["credor"] = itemPagamentos.retencaoVinculo.vinculoOrigem.credor.nome + " (" + (itemPagamentos.retencaoVinculo.vinculoOrigem.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemPagamentos.retencaoVinculo.vinculoOrigem.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")"
        mapaAnlRetencaoPagamentos[chave]["idRecursoVinculo"] = itemPagamentos.recursoVinculo.recursoVinculoOrigem.id
        mapaAnlRetencaoPagamentos[chave]["vlEntrada"] = (itemPagamentos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado.equals(true)? itemPagamentos.recursoVinculo.valor: 0.0)
        mapaAnlRetencaoPagamentos[chave]["vlSaida"] = (itemPagamentos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)? itemPagamentos.recursoVinculo.valor: 0.0)
      }
      
      chaveOrigem = itemPagamentos.recursoVinculo.recursoVinculoOrigem.id
      mapaOrigens[chaveOrigem] = [ origemExtra: false ]
      
    }
    
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaAnlRetencaoPagamentos){
    if(map.value.idRecursoVinculo != ""){
      map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    }
    if(((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true && map.value.tipo == 'EXTRAORCAMENTARIA') || (p_visao == 'entradas_saidas' && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0))){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value?.historico?:"",
        vlEntrada: map.value?.vlEntrada?:0.00,
        vlSaida: map.value?.vlSaida?:0.00
      ]
    }
  }
}
// Retenção (Anul. de pagamento) -  FIM

// Despesa extra pagamento
def despesaExtraPagamento = {
  imprimir "despesaExtraPagamento"
  mapaOrigens = [:];

  if(p_visao == "entradas_saidas"){
    filtroDespesasExtras = "entidade.id = ${p_entidade} and ((baixa.data is not null and baixa.data >= $p_data_inicial and baixa.data <= $p_data_final) or (baixa.data is null and data >= $p_data_inicial and data <= $p_data_final)) and paga = true"
  }else if(p_visao == "origens_pagar"){
    filtroDespesasExtras = "entidade.id = ${p_entidade} and ((baixa.data is not null and baixa.data >= 1900-01-01 and baixa.data <= $p_data_final) or (baixa.data is null and data >= 1900-01-01 and data <= $p_data_final)) and paga = true"
  }
  
  if(p_despesa_extra){
    filtroDespesasExtras += " and ${p_despesa_extra.replaceAll("empenho", "numeroCadastro")}"
  }
  
  listaIdsDespesasExtras = Dados.contabilidade.v1.despesasExtras.busca(criterio: filtroDespesasExtras,campos: "id").collect{it.id}
  
  for(i in listaIdsDespesasExtras.collate(200)){
    
    filtroOrigensDespesaExtra = "classificacaoDespesaExtra.despesaExtra.id in (${i.join(',')}) and classificacaoDespesaExtra.retencao.pagamentoAntecipado = false and classificacaoDespesaExtra.retencao.tipo = 'EXTRAORCAMENTARIA' and pagamentoOrigem.id is not null"
    
    if(idsRetencaoParam != []){
      filtroOrigensDespesaExtra += " and classificacaoDespesaExtra.retencao.id in (${idsRetencaoParam.join(',')})"
    }else{
      return
    }
    
    if(p_organograma){
      filtroOrigensDespesaExtra += " and pagamentoOrigem.empenho.despesa.organograma.id in (${p_organograma.join(',')})"
    }
    
    if(listaIdsRecursos != []){
      filtroOrigensDespesaExtra += " and recursoVinculoOrigem.recurso.id in (${listaIdsRecursos.join(',')})"
    }
    
    Dados.contabilidade.v1.origensClassificacoesDespesasExtras.busca(criterio: filtroOrigensDespesaExtra, campos: "classificacaoDespesaExtra(despesaExtra(baixa(data), data, credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))), numeroCadastro(numero), especificacao), retencao(id, descricao, tipo, pagamentoAntecipado)), recursoVinculo(recurso(id, numero, descricao, superavitFinanceiro), valor, id), recursoVinculoOrigem(id), pagamentoOrigem(estadoCadastro(prontoOuEmConversao), empenho(id, despesa(organograma(numero, descricao)), numeroCadastro(numero), exercicio(ano)))" ).each{ itemClassificacoesDespesasExtras ->
      
      if(itemClassificacoesDespesasExtras.pagamentoOrigem.estadoCadastro.prontoOuEmConversao != true){
        return
      }
      
      if(p_credor && !(itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.id.toInteger() in p_credor)){ // criar filtro
        return
      }
      
      if(p_nro_empenho && !(idsEmpenhosParam[itemClassificacoesDespesasExtras.pagamentoOrigem.empenho.id])){// criar filtro
        return
      }
      
      listaDespesaExtraPagamento = [
        id : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.id,
        descricao : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.descricao,
        data : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.baixa.data?: itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.data,
        movimento : 'Despesa Extra', 
        recurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - (SF) - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao,
        idRecurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.id,
        credor : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.nome + " (" + (itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
        organograma : itemClassificacoesDespesasExtras.pagamentoOrigem.empenho.despesa.organograma.numero + ' - ' +itemClassificacoesDespesasExtras.pagamentoOrigem.empenho.despesa.organograma.descricao,
        historico : 'Despesa extra de nº ' + itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero + ' (retenção do empenho nº ' +  itemClassificacoesDespesasExtras.pagamentoOrigem.empenho.numeroCadastro.numero + '/'+ itemClassificacoesDespesasExtras.pagamentoOrigem.empenho.exercicio.ano + ")." + itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.especificacao,
        origemExtra : false,
        tipo : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.tipo,
        pagamentoAntecipado : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.pagamentoAntecipado,
        vlEntrada : 0.0,
        idRecursoVinculo : itemClassificacoesDespesasExtras.recursoVinculoOrigem.id,
        vlSaida : itemClassificacoesDespesasExtras.recursoVinculo.valor?:0.0
      ]
      
      chaveOrigem = itemClassificacoesDespesasExtras.recursoVinculoOrigem.id
      mapaOrigens[chaveOrigem] = [ origemExtra: false ]
      
      chave = itemClassificacoesDespesasExtras.recursoVinculo.id 
      mapaDespesaExtraPagamento[chave] = listaDespesaExtraPagamento

    }
    
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaDespesaExtraPagamento){
    if(map.value.idRecursoVinculo != ""){
      map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    }
    if(((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true && map.value.tipo == 'EXTRAORCAMENTARIA' && map.value.pagamentoAntecipado == false) || (p_visao == 'entradas_saidas' && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0))){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value?.historico?:"",
        vlEntrada: map.value?.vlEntrada?:0.00,
        vlSaida: map.value?.vlSaida?:0.00
      ]
    }
    
  }
}
// FIM - Despesa extra pagamento

// Anulação despesa extra pagamento
def anulacaoDespesaExtraPagamento = {
  imprimir "anulacaoDespesaExtraPagamento"
  mapaOrigens = [:];
  mapaRetencao = [:];
  filtroDespesasExtras = "anulacao.entidade.id = ${p_entidade} and anulacao.data <= ${p_data_final}"
  
  if(p_visao == 'entradas_saidas'){
    filtroDespesasExtras += " and anulacao.data >= ${p_data_inicial} and anulacao.exercicio.ano = ${p_exercicio} and despesaExtra.baixa.data <= $p_data_final"
  }else if(p_visao == 'origens_pagar'){
    filtroDespesasExtras += " and anulacao.data >= 1900-01-01"
  }
  
  if(p_despesa_extra){
    filtroDespesasExtras += " and ${p_despesa_extra.replaceAll("empenho", "despesaExtra.numeroCadastro")}"
  }
  
  listaIdsDespesasExtras = Dados.contabilidade.v1.anulacoes.despesasExtras.busca(ordenacao: "despesaExtra.id",criterio: filtroDespesasExtras,campos: "anulacao.id").collect{it.anulacao.id}?:[0]
  
  for(i in listaIdsDespesasExtras.collate(200)){
    
    filtroOrigensAnlDespesaExtra = "classificacaoAnulacaoDespesaExtra.anulacao.id in (${i.join(',')}) and classificacaoAnulacaoDespesaExtra.retencao.pagamentoAntecipado = false and classificacaoAnulacaoDespesaExtra.retencao.tipo = 'EXTRAORCAMENTARIA'"
    
    if(idsRetencaoParam != []){
      filtroOrigensAnlDespesaExtra += " and classificacaoAnulacaoDespesaExtra.retencao.id in (${idsRetencaoParam.join(',')})"
    }else{
      return
    }
    
    if(listaIdsRecursos != []){
      filtroOrigensAnlDespesaExtra += " and recursoVinculoOrigem.recurso.id in (${listaIdsRecursos.join(',')})"
    }

    Dados.contabilidade.v1.origemClassificacaoAnulacaoDespesaExtra.busca(criterio: filtroOrigensAnlDespesaExtra, campos: "classificacaoAnulacaoDespesaExtra(vinculoOrigem(id, retencao(id, descricao, tipo, pagamentoAntecipado)), anulacaoDespesaExtra(anulacao(data, motivo), numeroCadastro(numero),despesaExtra(estadoCadastro(prontoOuEmConversao), credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)))))), recursoVinculo(recurso(id, numero, descricao, superavitFinanceiro), valor, id,  recursoVinculoOrigem(id))" ).each{ itemClassificacoesDespesasExtras ->
      
      if(itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.estadoCadastro.prontoOuEmConversao != true){
        return
      }
      
      if(p_credor && !(itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.id.toInteger() in p_credor)){ // criar filtro
        return
      }
      
      listaAnlDespesaExtraPagamento = [
        id : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.id,
        descricao : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.descricao,
        data : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.data,
        movimento : 'Anulação de despesa extra', 
        recurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - (SF) - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao,
        idRecurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.id,
        credor : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.nome + " (" + (itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
        organograma : "",
        empenho : "",
        pagamentoOrigem : false,
        historico : 'Anulação de despesa extra de nº ' + itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.numeroCadastro.numero + ' (retenção do empenho nº ' + "). " + itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.motivo,
        origemExtra : false,
        tipo : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.tipo,
        pagamentoAntecipado : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.pagamentoAntecipado,
        vlEntrada : itemClassificacoesDespesasExtras.recursoVinculo.valor?:0.0,
        idRecursoVinculo : itemClassificacoesDespesasExtras.recursoVinculo.recursoVinculoOrigem.id,
        vlSaida : 0.0,
        idsRetencao : 0
      ]
      
      chaveOrigem = itemClassificacoesDespesasExtras.recursoVinculo.recursoVinculoOrigem.id
      mapaOrigens[chaveOrigem] = [ origemExtra: false ]
      
      chave = itemClassificacoesDespesasExtras.recursoVinculo.id
      mapaAnlDespesaExtraPagamento[chave] = listaAnlDespesaExtraPagamento
      
    }
    
  }
  
  
  listaIdsEmpenhos = mapaAnlDespesaExtraPagamento.values().idRecursoVinculo
  listaIdsEmpenhos.removeAll("")
  listaIdsEmpenhos.each{ itemIds ->
    Dados.contabilidade.v1.recursos.retencoesVinculos.busca(criterio: "recursoVinculo.id in (${itemIds})", campos: "retencaoVinculo.retencaoExercicio.retencao.id, retencaoVinculo.id, recursoVinculo.id").each{ itemRetencaoVinculo ->
      mapaOrigens[itemRetencaoVinculo.recursoVinculo.id]["idsRetencao"] = itemRetencaoVinculo.retencaoVinculo.id
      
      chaveRetencao = itemRetencaoVinculo.retencaoVinculo.id
      mapaRetencao[chaveRetencao] = [ empenho: "", organograma: "", liquidacaoOrigem: false ]
    }
    
  }
  
  idsRetencao = mapaOrigens.values().idsRetencao
  idsRetencao = idsRetencao.unique()
  idsRetencao.removeAll("")
  idsRetencao.collate(100).each{ i ->
    
    criterioRetencaoPagamento = "retencaoVinculo.id in (${i.join(',')})"
    
    if(p_nro_empenho){
      criterioRetencaoPagamento += " and " + p_nro_empenho.replace('empenho.numero', 'pagamento.empenho.numero')    
    }
    
    if(p_organograma){
      criterioRetencaoLiquidacao += "and pagamento.empenho.despesa.organograma.id in (${p_organograma.join(',')})"
    }
    
    Dados.contabilidade.v1.retencoes.pagamentos.busca(criterio: criterioRetencaoPagamento, campos: "pagamento.empenho.id, pagamento.empenho.numero, pagamento.empenho.exercicio.ano, retencaoVinculo.id, retencaoVinculo.vinculoOrigem.id, pagamento.empenho.recursoVinculo.id, pagamento.empenho.despesa.organograma.numero, pagamento.empenho.despesa.organograma.descricao").each{ itemPagamentos ->
      mapaRetencao[itemPagamentos.retencaoVinculo.id]["empenho"] = itemPagamentos.pagamento.empenho.numero + "/" + itemPagamentos.pagamento.empenho.exercicio.ano
      mapaRetencao[itemPagamentos.retencaoVinculo.id]["organograma"] = itemPagamentos.pagamento.empenho.despesa.organograma.numero + ' - ' +itemPagamentos.pagamento.empenho.despesa.organograma.descricao
      mapaRetencao[itemPagamentos.retencaoVinculo.id]["pagamentoOrigem"] = true
    }
    
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaAnlDespesaExtraPagamento){
    if(map.value.idRecursoVinculo != ""){
      map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
      map['value']['idsRetencao'] = mapaOrigens[map.value.idRecursoVinculo].idsRetencao
      map['value']['empenho'] = mapaRetencao[map.value.idsRetencao].empenho
      map['value']['organograma'] = mapaRetencao[map.value.idsRetencao].organograma
      map['value']['pagamentoOrigem'] = mapaRetencao[map.value.idsRetencao].pagamentoOrigem
    }
    if((((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true && map.value.tipo == 'EXTRAORCAMENTARIA' && map.value.pagamentoAntecipado == false) || (p_visao == 'entradas_saidas' && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0))) && map.value.pagamentoOrigem == true){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value.historico.replaceAll("empenho nº ", "empenho nº "+map.value.empenho),
        vlEntrada: map.value.vlEntrada,
        vlSaida: map.value.vlSaida?:0.0
      ]
    }
    
  }
}
// FIM - Anulação despesa extra pagamento

// Descarte de origem (pagamento)
def descarteOrigemPagamento = {
  mapaOrigens = [:];
  imprimir "descarteOrigemPagamento"
    
  if(p_despesa_extra){
    return
  }
  
  idsEmpenhosParam.keySet().collate(200).each{
    
    criterioDescarteOrigemExtra = "data >= ${p_data_inicial} and data <= ${p_data_final} and entidade.id = ${p_entidade} and pagamento.id is not null"
    
    if(p_visao == 'entradas_saidas'){
      criterioDescarteOrigemExtra += " and exercicio.ano = ${p_exercicio}"
    }
    
    if(it != [0]){
      criterioDescarteOrigemExtra += " and pagamento.empenho.id in (${it.join(',')})"
    }   
    
    if(listaIdsRecursos != []){
      criterioDescarteOrigemExtra += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
    }    
        
    Dados.contabilidade.v1.descarteOrigemExtra.busca(campos: "data, recursoVinculoOrigem(recurso(id, numero, descricao, superavitFinanceiro), id, valor), pagamentoOrigem(estadoCadastro(prontoOuEmConversao), empenho(despesa(organograma(id, numero, descricao)), numero, exercicio(ano))), recursoVinculo(id)", criterio: criterioDescarteOrigemExtra).each{ itemDescarteOrigem ->
      
      if(itemDescarteOrigem.liquidacaoOrigem.estadoCadastro.prontoOuEmConversao != true){
        return
      }
      
      if(p_organograma && !(itemDescarteOrigem.pagamentoOrigem.empenho.despesa.organograma.id.toInteger() in p_organograma)){// criar filtro
        return
      }
      
      listaDescarteOrigemPagamento = [
        id : "",
        descricao : "",
        data : itemDescarteOrigem.data,
        movimento : 'Descarte origem',
        recurso : itemDescarteOrigem.recursoVinculoOrigem.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemDescarteOrigem.recursoVinculoOrigem.recurso.numero) + " - SF - " + itemDescarteOrigem.recursoVinculoOrigem.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemDescarteOrigem.recursoVinculoOrigem.recurso.numero) + " - " + itemDescarteOrigem.recursoVinculoOrigem.recurso.descricao,
        idRecurso : itemDescarteOrigem.recursoVinculoOrigem.recurso.id,
        credor : "",
        organograma : itemDescarteOrigem.pagamentoOrigem.empenho.despesa.organograma.numero + " - " + itemDescarteOrigem.pagamentoOrigem.empenho.despesa.organograma.descricao,
        historico : 'Descarte de origem (retenção do empenho nº ' + itemDescarteOrigem.pagamentoOrigem.empenho.numero + '/' + itemDescarteOrigem.pagamentoOrigem.empenho.exercicio.ano + ').',
        idRecursoVinculo : itemDescarteOrigem.recursoVinculoOrigem.id,
        origemExtra : false,
        tipo : "",
        pagamentoAntecipado : "",
        vlEntrada : 0.0,
        vlSaida : itemDescarteOrigem.recursoVinculoOrigem.valor  
      ]
      
      chaveOrigem = itemDescarteOrigem.recursoVinculoOrigem.id
      mapaOrigens[chaveOrigem] = [ id: "", descricao: "", credor: "", tipo: "", pagamentoAntecipado: "" ]
      
      chave = itemDescarteOrigem.recursoVinculo.id
      mapaDescarteOrigemPagamento[chave] = listaDescarteOrigemPagamento 
    }
  }
  
  for(i in mapaDescarteOrigemPagamento.values().idRecursoVinculo.unique().collate(200)){
    
    filtroRecursosRetencoesVinculos = "recursoVinculo.id in (${i.join(',')}) and retencaoVinculo.retencaoExercicio.retencao.tipo = 'EXTRAORCAMENTARIA'"
    
    if(idsRetencaoParam != []){
      filtroRecursosRetencoesVinculos += " and retencaoVinculo.retencaoExercicio.retencao.id in (${idsRetencaoParam.join(',')})"
    }else{
      return
    }
    
    Dados.contabilidade.v1.recursos.retencoesVinculos.busca(criterio: filtroRecursosRetencoesVinculos, campos: "recursoVinculo(id), retencaoVinculo(retencaoExercicio(retencao(id, descricao, tipo, pagamentoAntecipado)), credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))))").each{ itemRetencoesVinculos ->
      
      if(p_credor && !(itemRetencoesVinculos.retencaoVinculo.credor.id.toInteger() in p_credor)){ // criar filtro
        return
      }
      
      mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["id"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.id
      mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["descricao"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.descricao
      mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["credor"] = itemRetencoesVinculos.retencaoVinculo.credor.nome + " (" + (itemRetencoesVinculos.retencaoVinculo.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemRetencoesVinculos.retencaoVinculo.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")"
      mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["tipo"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.tipo
      mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["pagamentoAntecipado"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado
    }
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaDescarteOrigemPagamento){
    map['value']['id'] = mapaOrigens[map.value.idRecursoVinculo].id
    map['value']['descricao'] = mapaOrigens[map.value.idRecursoVinculo].descricao
    map['value']['tipo'] = mapaOrigens[map.value.idRecursoVinculo].tipo
    map['value']['pagamentoAntecipado'] = mapaOrigens[map.value.idRecursoVinculo].pagamentoAntecipado
    map['value']['credor'] = mapaOrigens[map.value.idRecursoVinculo].credor
    map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    if(((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && (p_visao == 'origens_pagar' && map.value.origemExtra == true) && map.value.tipo == 'EXTRAORCAMENTARIA' && map.value.pagamentoAntecipado == false) || ((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'entradas_saidas' && map.value.tipo == 'EXTRAORCAMENTARIA' && map.value.pagamentoAntecipado == false)){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value?.historico?:"",
        vlEntrada: map.value?.vlEntrada?:0.00,
        vlSaida: map.value?.vlSaida?:0.00
      ]
    }
  }
}

// FIM - Descarte de origem (pagamento)
/* RETEN??O NA LIQUIDA??O (CICLO) - FIM */

/* RETEN??O NA DESPESA EXTRA (CICLO) - IN?CIO */
// Retenção (despesa extra)
def retencaoDespesaExtra = {
  imprimir "retencaoDespesaExtra"
  mapaOrigens = [:];

  if(p_visao == 'entradas_saidas'){
    filtroDespesasExtras = "((despesaExtra.baixa.data is not null and despesaExtra.baixa.data >= $p_data_inicial and despesaExtra.baixa.data <= $p_data_final) or (despesaExtra.baixa.data is null and despesaExtra.data >= $p_data_inicial and despesaExtra.data <= $p_data_final)) and retencaoVinculo.retencaoExercicio.retencao.tipo = 'EXTRAORCAMENTARIA'"
  }else if(p_visao == 'origens_pagar'){
    filtroDespesasExtras = "((despesaExtra.baixa.data is not null and despesaExtra.baixa.data >= 1900-01-01 and despesaExtra.baixa.data <= $p_data_final) or (despesaExtra.baixa.data is null and despesaExtra.data >= 1900-01-01 and despesaExtra.data <= $p_data_final)) and retencaoVinculo.retencaoExercicio.retencao.tipo = 'EXTRAORCAMENTARIA'"
  }
  
  if(p_retencao){
    filtroDespesasExtras += " and retencaoVinculo.retencaoExercicio.id in (${p_retencao.join(',')})"
  }else{
    return
  }
  
  if(p_credor){
    filtroDespesasExtras += " and despesaExtra.credor.id in (${p_credor.join(',')})"
  }
  
  if(p_despesa_extra){
    filtroDespesasExtras += " and ${p_despesa_extra.replaceAll("empenho", "despesaExtra.numeroCadastro")}"
  }
  
  if(p_organograma){
    return
  }
  
  Dados.contabilidade.v1.retencoes.despesasExtras.busca(criterio: filtroDespesasExtras, campos: "retencaoVinculo(id, retencaoExercicio(retencao(id, descricao, tipo, pagamentoAntecipado))), despesaExtra(id, exercicio(ano), baixa(data), data, credor(nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))), numeroCadastro(numero), especificacao)").each{ itemRetencoesDespesasExtras ->
    listaRetencaoDespesaExtra = [
      id : itemRetencoesDespesasExtras.retencaoVinculo.retencaoExercicio.retencao.id,
      descricao : itemRetencoesDespesasExtras.retencaoVinculo.retencaoExercicio.retencao.descricao,
      data : (itemRetencoesDespesasExtras.despesaExtra.baixa.data.format('yyyy-MM-dd') != "1800-01-01" ? itemRetencoesDespesasExtras.despesaExtra.baixa.data : itemRetencoesDespesasExtras.despesaExtra.data),
      movimento : 'Retenção (Despesa extra)',
      recurso : "",
      idRecurso : "",
      credor : itemRetencoesDespesasExtras.despesaExtra.credor.nome + " (" + (itemRetencoesDespesasExtras.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemRetencoesDespesasExtras.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
      organograma : "",
      historico : 'Retenção na despesa extra de nº ' + itemRetencoesDespesasExtras.despesaExtra.numeroCadastro.numero + '/' + itemRetencoesDespesasExtras.despesaExtra.exercicio.ano + '. ' + itemRetencoesDespesasExtras.despesaExtra.especificacao,
      origemExtra : false,
      tipo : itemRetencoesDespesasExtras.retencaoVinculo.retencaoExercicio.retencao.tipo,
      pagamentoAntecipado : itemRetencoesDespesasExtras.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado,
      idRecursoVinculo : "",
      vlSaida : 0.0,
      vlEntrada : 0.0,
      entidade : 0
    ]

    chave = itemRetencoesDespesasExtras.retencaoVinculo.id
    mapaRetencaoDespesaExtra[chave] = listaRetencaoDespesaExtra
    
  }  
  
  for(i in mapaRetencaoDespesaExtra.keySet().collate(200)){
    filtroRetencoesVinculos = "retencaoVinculo.id in (${i.join(',')}) and recursoVinculo.entidade.id = ${p_entidade}"
    
    if(listaIdsRecursos != []){
      filtroRetencoesVinculos += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
    }
    
    Dados.contabilidade.v1.recursos.retencoesVinculos.busca(criterio: filtroRetencoesVinculos,campos: "retencaoVinculo(retencaoExercicio(retencao(pagamentoAntecipado)), id), recursoVinculo(id, entidade(id), valor, recurso(id, numero, descricao, superavitFinanceiro))").each{ itemRetencoesVinculos ->
      chave = itemRetencoesVinculos.retencaoVinculo.id
      
      if(mapaRetencaoDespesaExtra[chave]){
        mapaRetencaoDespesaExtra[chave]["idRecurso"] = itemRetencoesVinculos.recursoVinculo.recurso.id
        mapaRetencaoDespesaExtra[chave]["recurso"] = itemRetencoesVinculos.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemRetencoesVinculos.recursoVinculo.recurso.numero) + " - SF - " + itemRetencoesVinculos.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemRetencoesVinculos.recursoVinculo.recurso.numero) + " - " + itemRetencoesVinculos.recursoVinculo.recurso.descricao
        mapaRetencaoDespesaExtra[chave]["vlSaida"] = (itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado.equals(true)?itemRetencoesVinculos.recursoVinculo.valor: 0.0)
        mapaRetencaoDespesaExtra[chave]["vlEntrada"] = (itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)?itemRetencoesVinculos.recursoVinculo.valor: 0.0)
        mapaRetencaoDespesaExtra[chave]["idRecursoVinculo"] = itemRetencoesVinculos.recursoVinculo.id
        mapaRetencaoDespesaExtra[chave]["entidade"] = itemRetencoesVinculos.recursoVinculo.entidade.id
      }
      
      chaveOrigem = itemRetencoesVinculos.recursoVinculo.id
      mapaOrigens[chaveOrigem] = [ origemExtra: false ]
      
    }
    
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaRetencaoDespesaExtra){
    if(map.value.idRecursoVinculo != ""){
      map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    }
    if((((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true && map.value.pagamentoAntecipado == false) || (p_visao == 'entradas_saidas' || map.value.pagamentoAntecipado == true) && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0)) && map.value.entidade == p_entidade && map.value.tipo == 'EXTRAORCAMENTARIA'){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value.historico,
        vlEntrada: map.value.vlEntrada,
        vlSaida: map.value.vlSaida?:0.0
      ]
    }
    
  }
}
// FIM - Retenção (despesa extra)

// Retenção (Anulação de despesa extra)
def retencaoAnulacaoDespesaExtra = {
  imprimir "retencaoAnulacaoDespesaExtra"
  mapaOrigens = [:];
  filtroDespesasExtras = "anulacao.data <= ${p_data_final} and retencaoVinculo.retencaoExercicio.retencao.tipo = 'EXTRAORCAMENTARIA' and anulacao.entidade.id = ${p_entidade}"
  
  if(p_visao == 'entradas_saidas'){
    filtroDespesasExtras += " and anulacao.data >= ${p_data_inicial} and anulacao.exercicio.ano = ${p_exercicio}"
  }else if(p_visao == 'origens_pagar'){
    filtroDespesasExtras += " and anulacao.data >= 1900-01-01"
  }
  
  if(p_retencao){
    filtroDespesasExtras += " and retencaoVinculo.retencaoExercicio.id in (${p_retencao.join(',')})"
  }else{
    return
  }
  
  if(p_organograma){
    return
  }
  
  Dados.contabilidade.v1.retencaoAnulacaoDespesaExtra.busca(criterio: filtroDespesasExtras,campos: "retencaoVinculo(vinculoOrigem(credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)))), retencaoExercicio(retencao(id, pagamentoAntecipado, tipo, descricao)), id), anulacao(numeroCadastro(numero), despesaExtra(especificacao, exercicio(ano), numeroCadastro(numero), credor(credorJuridica(pessoaJuridica(cnpj)), credorFisica(pessoaFisica(cpf)), nome)), anulacao(motivo, data))").each{ itemRetencoesDespesasExtras ->
    
    if(p_credor && !(itemRetencoesDespesasExtras.retencaoVinculo.vinculoOrigem.credor.id.toInteger() in p_credor)){ // criar filtro
      return
    }
    
    if(p_despesa_extra && !(idsDespesasExtrasParam[itemRetencoesDespesasExtras.anulacao.despesaExtra.numeroCadastro.numero])){// criar filtro
      return
    }
    
    listaAnlRetencaoDespesaExtra = [
      id : itemRetencoesDespesasExtras.retencaoVinculo.retencaoExercicio.retencao.id,
      idRecurso : "",
      descricao : itemRetencoesDespesasExtras.retencaoVinculo.retencaoExercicio.retencao.descricao,
      data : itemRetencoesDespesasExtras.anulacao.anulacao.data,
      movimento : 'Retenção (Anulação de despesa extra)',
      recurso : "",
      credor : itemRetencoesDespesasExtras.retencaoVinculo.vinculoOrigem.credor.nome + " (" + (itemRetencoesDespesasExtras.retencaoVinculo.vinculoOrigem.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemRetencoesDespesasExtras.retencaoVinculo.vinculoOrigem.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
      organograma : "",
      historico : 'Retenção na anulação de despesa extra de nº ' + itemRetencoesDespesasExtras.anulacao.numeroCadastro.numero + ' (despesa extra nº ' + itemRetencoesDespesasExtras.anulacao.despesaExtra.numeroCadastro.numero + '/' + itemRetencoesDespesasExtras.anulacao.despesaExtra.exercicio.ano + '). ' + itemRetencoesDespesasExtras.anulacao.anulacao.motivo,
      origemExtra : false,
      tipo : itemRetencoesDespesasExtras.retencaoVinculo.retencaoExercicio.retencao.tipo,
      pagamentoAntecipado : itemRetencoesDespesasExtras.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado,
      idRecursoVinculo : "",
      vlSaida : 0.0,
      vlEntrada : 0.0
    ]
    
    chave = itemRetencoesDespesasExtras.retencaoVinculo.id
    mapaAnlRetencaoDespesaExtra[chave] = listaAnlRetencaoDespesaExtra
    
  }  
  
  for(i in mapaAnlRetencaoDespesaExtra.keySet().collate(200)){
    filtroRetencoesVinculos = "retencaoVinculo.id in (${i.join(',')})"
    
    if(listaIdsRecursos != []){
      filtroRetencoesVinculos += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
    }
    
    Dados.contabilidade.v1.recursos.retencoesVinculos.busca(criterio: filtroRetencoesVinculos,campos: "retencaoVinculo(retencaoExercicio(retencao(pagamentoAntecipado)), id), recursoVinculo(recursoVinculoOrigem(id), id, entidade(id), valor, recurso(id, numero, descricao, superavitFinanceiro))").each{ itemRetencoesVinculos ->
      chave = itemRetencoesVinculos.retencaoVinculo.id
      
      if(mapaAnlRetencaoDespesaExtra[chave]){
        mapaAnlRetencaoDespesaExtra[chave]["idRecurso"] = itemRetencoesVinculos.recursoVinculo.recurso.id
        mapaAnlRetencaoDespesaExtra[chave]["recurso"] = itemRetencoesVinculos.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemRetencoesVinculos.recursoVinculo.recurso.numero) + " - (SF) - " + itemRetencoesVinculos.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemRetencoesVinculos.recursoVinculo.recurso.numero) + " - " + itemRetencoesVinculos.recursoVinculo.recurso.descricao
        mapaAnlRetencaoDespesaExtra[chave]["vlSaida"] = (itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)?itemRetencoesVinculos.recursoVinculo.valor: 0.0)
        mapaAnlRetencaoDespesaExtra[chave]["vlEntrada"] = (itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado.equals(true)?itemRetencoesVinculos.recursoVinculo.valor: 0.0)
        mapaAnlRetencaoDespesaExtra[chave]["idRecursoVinculo"] = itemRetencoesVinculos.recursoVinculo.recursoVinculoOrigem.id
      }
      
      chaveOrigem = itemRetencoesVinculos.recursoVinculo.recursoVinculoOrigem.id
      mapaOrigens[chaveOrigem] = [ origemExtra: false ]
      
    }
    
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaAnlRetencaoDespesaExtra){
    if(map.value.idRecursoVinculo != ""){
      map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    }
    if(((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true && map.value.pagamentoAntecipado == false) || (p_visao == 'entradas_saidas' || map.value.pagamentoAntecipado == true) && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0)){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value.historico,
        vlEntrada: map.value.vlEntrada,
        vlSaida: map.value.vlSaida?:0.0
      ]
    }
    
  }
}
// FIM - Retenção (Anulação de despesa extra)

// Despesa extra (despesa extra)
def despesaExtraDespesaExtra = {
  imprimir "despesaExtraDespesaExtra"
  mapaOrigens = [:];
  
  if(p_visao == 'entradas_saidas'){
    filtroDespesasExtras = "entidade.id = ${p_entidade} and ((baixa.data is not null and baixa.data >= $p_data_inicial and baixa.data <= $p_data_final) or (baixa.data is null and data >= $p_data_inicial and data <= $p_data_final)) and paga = true"
  }else if(p_visao == 'origens_pagar'){
    filtroDespesasExtras = "entidade.id = ${p_entidade} and ((baixa.data is not null and baixa.data >= 1900-01-01 and baixa.data <= $p_data_final) or (baixa.data is null and data >= 1900-01-01 and data <= $p_data_final)) and paga = true"
  }
  
  if(p_despesa_extra){
    filtroDespesasExtras += " and ${p_despesa_extra.replaceAll("empenho", "numeroCadastro")}"
  }
  
  if(p_organograma){
    return
  }
  
  listaIdsDespesasExtras = Dados.contabilidade.v1.despesasExtras.busca(criterio: filtroDespesasExtras,campos: "id").collect{it.id}
  
  for(i in listaIdsDespesasExtras.collate(200)){
    
    filtroOrigensDespesaExtra = "classificacaoDespesaExtra.despesaExtra.id in (${i.join(',')}) and classificacaoDespesaExtra.retencao.tipo = 'EXTRAORCAMENTARIA' and despesaExtraOrigem.id is not null"
    
    if(idsRetencaoParam != []){
      filtroOrigensDespesaExtra += " and classificacaoDespesaExtra.retencao.id in (${idsRetencaoParam.join(',')})"
    }else{
      return
    }
    
    if(listaIdsRecursos != []){
      filtroOrigensDespesaExtra += " and recursoVinculoOrigem.recurso.id in (${listaIdsRecursos.join(',')})"
    }    
   
    Dados.contabilidade.v1.origensClassificacoesDespesasExtras.busca(criterio: filtroOrigensDespesaExtra, campos: "classificacaoDespesaExtra(retencao(pagamentoAntecipado, id, descricao, tipo), despesaExtra(baixa(data), data, credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))), numeroCadastro(numero), especificacao)), despesaExtraOrigem(numeroCadastro(numero), exercicio(ano)), recursoVinculo(recurso(id, numero, descricao, superavitFinanceiro), id, valor), recursoVinculoOrigem(id)").each{ itemClassificacoesDespesasExtras ->
      
      if(p_credor && !(itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.id.toInteger() in p_credor)){ // criar filtro
        return
      }
      
      if(itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.tipo == 'PAGAMENTO_ANTECIPADO'){
        vlEntrada = itemClassificacoesDespesasExtras.recursoVinculo.valor?:0.0
        vlSaida = 0.0
      }else{
        vlEntrada = 0.0
        vlSaida = itemClassificacoesDespesasExtras.recursoVinculo.valor?:0.0
      }
      
      listaDespesaExtraDespesaExtra = [
        id : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.id,
        descricao : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.descricao,
        data : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.baixa.data?: itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.data,
        movimento : 'Despesa Extra',
        idRecurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.id,
        recurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - (SF) - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao,
        credor : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.nome + " (" + (itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
        organograma : "",
        historico : 'Despesa extra de nº ' + itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero + ' (retenção da despesa extra nº ' +  itemClassificacoesDespesasExtras.despesaExtraOrigem.numeroCadastro.numero + '/'+ itemClassificacoesDespesasExtras.despesaExtraOrigem.exercicio.ano + ")." + itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.especificacao,
        origemExtra : false,
        tipo : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.tipo,
        pagamentoAntecipado : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.pagamentoAntecipado,
        vlEntrada : vlEntrada,
        idRecursoVinculo : itemClassificacoesDespesasExtras.recursoVinculoOrigem.id,
        vlSaida : vlSaida
      ]
      
      chaveOrigem = itemClassificacoesDespesasExtras.recursoVinculoOrigem.id
      mapaOrigens[chaveOrigem] = [ origemExtra: false ]
      
      chave = itemClassificacoesDespesasExtras.recursoVinculo.id 
      mapaDespesaExtraDespesaExtra[chave] = listaDespesaExtraDespesaExtra
      
    }
    
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaDespesaExtraDespesaExtra){
    if(map.value.idRecursoVinculo != ""){
      map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    }
    if((((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true) || (p_visao == 'entradas_saidas') && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0)) && map.value.tipo == 'EXTRAORCAMENTARIA' && map.value.pagamentoAntecipado == false){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value.historico,
        vlEntrada: map.value.vlEntrada,
        vlSaida: map.value.vlSaida?:0.0
      ]
    }
    
  }
}
// FIM - Despesa extra (despesa extra)

// Anulacao despesa extra (despesa extra)
def anulacaoDespesaExtraDespesaExtra = {
  imprimir "anulacaoDespesaExtraDespesaExtra"
  mapaOrigens = [:];
  mapaRetencao = [:];
  if(p_organograma){
    return
  }
  
  filtroDespesasExtras = "anulacao.entidade.id = ${p_entidade} and anulacao.data <= $p_data_final"
  
  if(p_visao == 'entradas_saidas'){
    filtroDespesasExtras += " and anulacao.data >= ${p_data_inicial} and anulacao.exercicio.ano = ${p_exercicio} and despesaExtra.baixa.data <= $p_data_final"
  }else if(p_visao == 'origens_pagar'){
    filtroDespesasExtras += " and anulacao.data >= 1900-01-01"
  }
  
  if(p_despesa_extra){
    filtroDespesasExtras += " and ${p_despesa_extra.replaceAll("empenho", "despesaExtra.numeroCadastro")}"
  }
  
  listaIdsDespesasExtras = Dados.contabilidade.v1.anulacoes.despesasExtras.busca(ordenacao: "despesaExtra.id",criterio: filtroDespesasExtras,campos: "anulacao.id").collect{it.anulacao.id}?:[0]
  
  for(i in listaIdsDespesasExtras.collate(200)){
    
    criterioOrigemClassificacaoAnlDespesaExtra = "classificacaoAnulacaoDespesaExtra.anulacao.id in (${i.join(',')}) and classificacaoAnulacaoDespesaExtra.retencao.pagamentoAntecipado = false and classificacaoAnulacaoDespesaExtra.retencao.tipo = 'EXTRAORCAMENTARIA'"
    
    if(idsRetencaoParam != []){
      criterioOrigemClassificacaoAnlDespesaExtra += " and classificacaoAnulacaoDespesaExtra.retencao.id in (${idsRetencaoParam.join(',')})"
    }else{
      return
    }
    
    if(listaIdsRecursos != []){
      criterioOrigemClassificacaoAnlDespesaExtra += " and recursoVinculoOrigem.recurso.id in (${listaIdsRecursos.join(',')})"
    }

    Dados.contabilidade.v1.origemClassificacaoAnulacaoDespesaExtra.busca(criterio: criterioOrigemClassificacaoAnlDespesaExtra, campos: "classificacaoAnulacaoDespesaExtra(vinculoOrigem(id, despesaExtra(numeroCadastro(numero), exercicio(ano)), retencao(id, descricao, tipo, pagamentoAntecipado)), anulacaoDespesaExtra(anulacao(data, motivo), numeroCadastro(numero), despesaExtra(exercicio(ano), numeroCadastro(numero), credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)))))), recursoVinculo(recurso(id, numero, descricao, superavitFinanceiro), valor, id,  recursoVinculoOrigem(id))" ).each{ itemClassificacoesDespesasExtras ->
      if(p_credor && !(itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.id.toInteger() in p_credor)){ // criar filtro
        return
      }
      
      if(itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.tipo == 'PAGAMENTO_ANTECIPADO'){
        vlEntrada = 0.0
        vlSaida = itemClassificacoesDespesasExtras.recursoVinculo.valor?:0.0
      }else{
        vlEntrada = itemClassificacoesDespesasExtras.recursoVinculo.valor?:0.0
        vlSaida = 0.0
      }
      
      listaAnlDespesaExtraDespesaExtra = [
        id : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.id,
        descricao : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.descricao,
        data : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.data,
        movimento : 'Anulação de despesa extra',
        recurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - (SF) - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao,
        idRecurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.id,
        credor : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.nome + " (" + (itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
        organograma : "",
        despesaExtraOrigem : false,
        historico : 'Anulacao de despesa extra de nº ' + itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.numeroCadastro.numero + ' (retenção da despesa extra nº ). ' + itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.motivo,
        origemExtra : false,
        tipo : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.tipo,
        pagamentoAntecipado : itemClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.pagamentoAntecipado,
        vlEntrada : vlEntrada,
        idRecursoVinculo : itemClassificacoesDespesasExtras.recursoVinculo.recursoVinculoOrigem.id,
        vlSaida : vlSaida,
        idsRetencao : 0,
        numero : ""
      ]
      
      chaveOrigem = itemClassificacoesDespesasExtras.recursoVinculo.recursoVinculoOrigem.id
      mapaOrigens[chaveOrigem] = [ origemExtra: false, idsRetencao: 0  ]
      
      chave = itemClassificacoesDespesasExtras.recursoVinculo.id
      mapaAnlDespesaExtraDespesaExtra[chave] = listaAnlDespesaExtraDespesaExtra
      
    }
    
  }
  
  
  listaIdsEmpenhos = mapaAnlDespesaExtraDespesaExtra.values().idRecursoVinculo
  listaIdsEmpenhos.removeAll("")
  listaIdsEmpenhos.each{ itemIds ->
    Dados.contabilidade.v1.recursos.retencoesVinculos.busca(criterio: "recursoVinculo.id in (${itemIds})", campos: "retencaoVinculo(id), recursoVinculo(id)").each{ itemRetencaoVinculo ->
      mapaOrigens[itemRetencaoVinculo.recursoVinculo.id]["idsRetencao"] = itemRetencaoVinculo.retencaoVinculo.id
      
      chaveRetencao = itemRetencaoVinculo.retencaoVinculo.id
      mapaRetencao[chaveRetencao] = [ numero: "", despesaExtraOrigem: false ]
    }
    
  }
  
  idsRetencao = mapaOrigens.values().idsRetencao
  idsRetencao = idsRetencao.unique()
  idsRetencao.removeAll("")
  idsRetencao.collate(100).each{ i ->
    
    Dados.contabilidade.v1.retencoes.despesasExtras.busca(criterio: "retencaoVinculo.id in (${i.join(',')})", campos: "retencaoVinculo.id, despesaExtra.numeroCadastro.numero, despesaExtra.exercicio.ano").each{ itemDespesasExtras ->
      mapaRetencao[itemDespesasExtras.retencaoVinculo.id]["numero"] = itemDespesasExtras.despesaExtra.numeroCadastro.numero + "/" + itemDespesasExtras.despesaExtra.exercicio.ano
      mapaRetencao[itemDespesasExtras.retencaoVinculo.id]["despesaExtraOrigem"] = true
    }
    
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaAnlDespesaExtraDespesaExtra){
    if(map.value.idRecursoVinculo != ""){
      map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
      map['value']['idsRetencao'] = mapaOrigens[map.value.idRecursoVinculo].idsRetencao
      map['value']['numero'] = mapaRetencao[map.value.idsRetencao].numero
      map['value']['despesaExtraOrigem'] = mapaRetencao[map.value.idsRetencao].despesaExtraOrigem
    }
    if((((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true) || (p_visao == 'entradas_saidas' && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0))) && map.value.despesaExtraOrigem == true){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value.historico.replaceAll('extra nº ', 'extra nº '+map.value.numero),
        vlEntrada: map.value.vlEntrada,
        vlSaida: map.value.vlSaida?:0.0
      ]
    }
    
  }
}
// FIM - Anulacao despesa extra (despesa extra)

// Descarte origem (despesa extra)
def descarteOrigemDespesaExtra = {
  mapaOrigens = [:];
  imprimir "descarteOrigemDespesaExtra"
  
  if(p_organograma){
    return
  }
  
  criterioDescarteOrigemExtra = "data >= ${p_data_inicial} and data <= ${p_data_final} and entidade.id = ${p_entidade} and despesaExtra.id is not null"
  
  if(p_visao == 'entradas_saidas'){
    criterioDescarteOrigemExtra += " and exercicio.ano = ${p_exercicio}"
  }  
   
  if(listaIdsRecursos != []){
    criterioDescarteOrigemExtra += " and recursoVinculoOrigem.recurso.id in (${listaIdsRecursos.join(',')})"
  }
  
  if(p_despesa_extra){
    criterioDescarteOrigemExtra += " and ${p_despesa_extra.replaceAll("empenho", "despesaExtra.numeroCadastro")}"
  }  
    
  Dados.contabilidade.v1.descarteOrigemExtra.busca(campos: "data, recursoVinculoOrigem(recurso(id, numero, descricao, superavitFinanceiro), id, valor), despesaExtraOrigem(exercicio(ano), numeroCadastro(numero)), recursoVinculo(valor, id)", criterio: criterioDescarteOrigemExtra).each{ itemDescarteOrigem ->
    
    listaDescarteOrigemDespesaExtra = [
      id : "",
      descricao : "",
      data : itemDescarteOrigem.data,
      movimento : 'Descarte origem',
      recurso : itemDescarteOrigem.recursoVinculoOrigem.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemDescarteOrigem.recursoVinculoOrigem.recurso.numero) + " - (SF) - " + itemDescarteOrigem.recursoVinculoOrigem.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemDescarteOrigem.recursoVinculoOrigem.recurso.numero) + " - " + itemDescarteOrigem.recursoVinculoOrigem.recurso.descricao,
      idRecurso : itemDescarteOrigem.recursoVinculoOrigem.recurso.id,
      credor : "",
      organograma : "",
      historico : 'Descarte de origem (retenção da despesa extra nº ' + itemDescarteOrigem.despesaExtraOrigem.numeroCadastro.numero + '/' + itemDescarteOrigem.despesaExtraOrigem.exercicio.ano + ').',
      idRecursoVinculo : itemDescarteOrigem.recursoVinculoOrigem.id,
      origemExtra : false,
      tipo : "",
      pagamentoAntecipado : true,
      vlEntrada : 0.0,
      vlSaida : itemDescarteOrigem.recursoVinculo.valor  
    ]
    
    chaveOrigem = itemDescarteOrigem.recursoVinculoOrigem.id
    mapaOrigens[chaveOrigem] = [ id: "", descricao: "", credor: "", tipo: "", pagamentoAntecipado: "" ]
    
    chave = itemDescarteOrigem.recursoVinculo.id
    mapaDescarteOrigemDespesaExtra[chave] = listaDescarteOrigemDespesaExtra
  }
  
  for(i in mapaDescarteOrigemDespesaExtra.values().idRecursoVinculo.unique().collate(200)){
    
    criterioRecursoRetencao = "recursoVinculo.id in (${i.join(',')}) and retencaoVinculo.retencaoExercicio.retencao.tipo = 'EXTRAORCAMENTARIA'"
    
    if(idsRetencaoParam != []){
      criterioRecursoRetencao += " and retencaoVinculo.retencaoExercicio.retencao.id in (${idsRetencaoParam.join(',')})"
    }else{
      return
    }
    
    Dados.contabilidade.v1.recursos.retencoesVinculos.busca(criterio: criterioRecursoRetencao, campos: "recursoVinculo(id), retencaoVinculo(retencaoExercicio(retencao(id, descricao, tipo, pagamentoAntecipado)), credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))))").each{ itemRetencoesVinculos ->
      
      if(p_credor && !(itemRetencoesVinculos.retencaoVinculo.credor.id.toInteger() in p_credor)){ // criar filtro
        return
      }
      
      mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["id"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.id
      mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["descricao"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.descricao
      mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["credor"] = itemRetencoesVinculos.retencaoVinculo.credor.nome + " (" + (itemRetencoesVinculos.retencaoVinculo.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemRetencoesVinculos.retencaoVinculo.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")"
      mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["tipo"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.tipo
      mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["pagamentoAntecipado"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado
    }
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaDescarteOrigemDespesaExtra){
    map['value']['id'] = mapaOrigens[map.value.idRecursoVinculo].id
    map['value']['descricao'] = mapaOrigens[map.value.idRecursoVinculo].descricao
    map['value']['tipo'] = mapaOrigens[map.value.idRecursoVinculo].tipo
    map['value']['pagamentoAntecipado'] = mapaOrigens[map.value.idRecursoVinculo].pagamentoAntecipado
    map['value']['credor'] = mapaOrigens[map.value.idRecursoVinculo].credor
    map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    if(((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && (p_visao == 'origens_pagar' && map.value.origemExtra == true) && map.value.tipo == 'EXTRAORCAMENTARIA' && map.value.pagamentoAntecipado == false) || ((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'entradas_saidas' && map.value.tipo == 'EXTRAORCAMENTARIA' && map.value.pagamentoAntecipado == false)){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value?.historico?:"",
        vlEntrada: map.value?.vlEntrada?:0.00,
        vlSaida: map.value?.vlSaida?:0.00
      ]
    }
  }
}
// FIM - Descarte origem (despesa extra)
/* RETEN??O NA DESPESA EXTRA (CICLO) - FIM */

/* MOVIMENTA??ES (OUTRAS) DE RETEN??ES (EXTRATO RECURSOS) - IN?CIO */
if(p_visao == 'entradas_saidas' && (p_movimento.contains('ajuste_recurso') || p_movimento.contains('ajuste_extra') || p_movimento.contains('arrecadacao_orcamentaria') || p_movimento.contains('anulacao_arrecadacao_orcamentaria') || p_movimento.contains('arrecadacao_extraorcamentaria') || p_movimento.contains('anulacao_arrecadacao_extraorcamentaria')) && !p_despesa_extra){
  listaFiltro = []
  
  filtroExtratoRecursos = "exercicio.ano = ${p_exercicio} and entidade.id = ${p_entidade} and retencaoExercicio.retencao.tipo = 'EXTRAORCAMENTARIA'"
    
  if(idsRetencaoParam != []){
    filtroExtratoRecursos += " and retencaoExercicio.retencao.id in (${idsRetencaoParam.join(',')})"
  }else if(p_receita_extraorcamentaria && !p_retencao){
    // Se filtrado apenas por Receita extraorcamentaria, bloqueia registros de retencao
    filtroExtratoRecursos += " and retencaoExercicio.retencao.id in (0)"
  }

  if(idsReceitaExtraParam != [] && (p_movimento.contains('ajuste_recurso') || p_movimento.contains('ajuste_extra'))){
      filtroExtratoRecursos += " and receitaExtraExercicio.receitaExtra.id in (${idsReceitaExtraParam.join(',')})"
  }
  
  if(listaIdsRecursos != []){
    filtroExtratoRecursos += " and recurso.id in (${listaIdsRecursos.join(',')})"
  }
  
  if(p_movimento.contains('ajuste_recurso')){
    listaFiltro << "'AJUSTE_RECURSO_DESTINO'"
    listaFiltro << "'AJUSTE_RECURSO_ORIGEM'"
  }
  
  if(p_movimento.contains('ajuste_extra')){
	listaFiltro << "'AJUSTE_EXTRA_CLASSIFICACAO'"    
  }  
    
  if(p_movimento.contains('arrecadacao_orcamentaria')){
    listaFiltro << "'ARRECADACAO_ORCAMENTARIA_RECEITA'"
    listaFiltro << "'ARRECADACAO_ORCAMENTARIA_DEDUCAO'"
  }
  if(p_movimento.contains('anulacao_arrecadacao_orcamentaria')){
    listaFiltro << "'ANULACAO_ARRECADACAO_ORCAMENTARIA_RECEITA'"
    listaFiltro << "'ANULACAO_ARRECADACAO_ORCAMENTARIA_DEDUCAO'"
  }
  if(p_movimento.contains('arrecadacao_extraorcamentaria')){
    listaFiltro << "'ARRECADACAO_EXTRA_RECEITA'"
  }
  if(p_movimento.contains('anulacao_arrecadacao_extraorcamentaria')){
    listaFiltro << "'ANULACAO_ARRECADACAO_EXTRA_RECEITA'"
  }
  
  if(listaFiltro != []){
    filtroExtratoRecursos += " and tipoRegistroDetalhamento in (${listaFiltro.join(',')})"
  }

  rangeDatas = utilitarios.rangeDate(p_dataInicial, p_dataFinal, 30);

  for(periodo in rangeDatas){

    filtroExtratoRecursosData = filtroExtratoRecursos.concat(" and data >= ${periodo[0]} and data <= ${periodo[1]} ")
    
    Dados.contabilidade.v1.extratoRecursos.busca(criterio: filtroExtratoRecursosData, campos: "idRegistro, retencaoExercicio(retencao(id, descricao, pagamentoAntecipado)), valor, tipoRegistroDetalhamento, data, recurso(numero, descricao, id, superavitFinanceiro)").each{ itemExtratoRecursos ->

      switch(itemExtratoRecursos.tipoRegistroDetalhamento.key){
        case 'AJUSTE_RECURSO_DESTINO':
          movimento = 'Ajuste de recurso'
          historico = Dados.contabilidade.v1.ajustesRecursos.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "finalidade,credor(nome,tipo),credor.credorFisica.pessoaFisica.cpf,credor.credorJuridica.pessoaJuridica.cnpj").collect{ [finalidade: it.finalidade, nome: it.credor.nome, tipo: it.credor.tipo, cpf: it.credor.credorFisica.pessoaFisica.cpf, cnpj: it.credor.credorJuridica.pessoaJuridica.cnpj] }
          vlEntrada = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)? itemExtratoRecursos.valor: 0.0)
          vlSaida = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(true)? itemExtratoRecursos.valor: 0.0)
        break;
        case 'AJUSTE_RECURSO_ORIGEM':
          movimento = 'Ajuste de recurso'
          historico = Dados.contabilidade.v1.ajustesRecursos.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "finalidade,credor(nome,tipo),credor.credorFisica.pessoaFisica.cpf,credor.credorJuridica.pessoaJuridica.cnpj").collect{ [finalidade: it.finalidade, nome: it.credor.nome, tipo: it.credor.tipo, cpf: it.credor.credorFisica.pessoaFisica.cpf, cnpj: it.credor.credorJuridica.pessoaJuridica.cnpj] }
          vlEntrada = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(true)? itemExtratoRecursos.valor: 0.0)
          vlSaida = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)? itemExtratoRecursos.valor: 0.0)
        break;
        case 'AJUSTE_EXTRA_CLASSIFICACAO':
          movimento = 'Ajuste extra'          
          historico = Dados.contabilidade.v1.ajusteExtra.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "finalidade,tipoAjusteExtra" ).collect{[finalidade: it.finalidade, tipo: it.tipoAjusteExtra]}
          vlEntrada = itemExtratoRecursos.valor /*(itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)? itemExtratoRecursos.valor: 0.0)*/
          vlSaida = itemExtratoRecursos.valor /*(itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)? itemExtratoRecursos.valor: 0.0)*/
  
        break;
        case 'ARRECADACAO_ORCAMENTARIA_RECEITA':
          movimento = 'Arrecadação oçamentária'
          historico = Dados.contabilidade.v1.arrecadacoesOrcamentarias.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "especificacao").collect{ it.especificacao }
          vlEntrada = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(true)? itemExtratoRecursos.valor: 0.0)
          vlSaida = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)? itemExtratoRecursos.valor: 0.0)
        break;
        case 'ANULACAO_ARRECADACAO_ORCAMENTARIA_RECEITA':
          movimento = 'Anulação de arrecadação orçamentária'
          historico = Dados.contabilidade.v1.anulacoes.arrecadacoesOrcamentarias.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "anulacao(motivo)").collect{ it.anulacao.motivo }
          vlEntrada = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)? itemExtratoRecursos.valor: 0.0)
          vlSaida = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(true)? itemExtratoRecursos.valor: 0.0)
        break;
        case 'ARRECADACAO_ORCAMENTARIA_DEDUCAO':
          movimento = 'Arrecadação orçamentária (Dedução)'
          historico = Dados.contabilidade.v1.arrecadacoesOrcamentarias.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "especificacao").collect{ it.especificacao }
          vlEntrada = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)? itemExtratoRecursos.valor: 0.0)
          vlSaida = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(true)? itemExtratoRecursos.valor: 0.0)
        break;
        case 'ANULACAO_ARRECADACAO_ORCAMENTARIA_DEDUCAO':
          movimento = 'Anulação de arrecadação orçamentária (Dedução)'
          historico = Dados.contabilidade.v1.anulacoes.arrecadacoesOrcamentarias.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "anulacao(motivo)").collect{ it.anulacao.motivo }
          vlEntrada = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(true)? itemExtratoRecursos.valor: 0.0)
          vlSaida = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)? itemExtratoRecursos.valor: 0.0)
        break;
        case 'ARRECADACAO_EXTRA_RECEITA':
          movimento = 'Arrecadação extraorçamentária'
          historico = Dados.contabilidade.v1.arrecadacoesExtraorcamentarias.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "especificacao").collect{ it.especificacao }
          vlEntrada = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(true)? itemExtratoRecursos.valor: 0.0)
          vlSaida = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)? itemExtratoRecursos.valor: 0.0)
        break;
        case 'ANULACAO_ARRECADACAO_EXTRA_RECEITA':
          movimento = 'Anulação de arrecadação extraorçamentária'
          historico = Dados.contabilidade.v1.anulacoes.arrecadacoesExtraorcamentarias.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})", campos: "anulacao(motivo)").collect{ it.anulacao.motivo }
          vlEntrada = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(false)? itemExtratoRecursos.valor: 0.0)
          vlSaida = (itemExtratoRecursos.retencaoExercicio.retencao.pagamentoAntecipado.equals(true)? itemExtratoRecursos.valor: 0.0)
        break;
        default:
          movimento = '-x-'
          vlEntrada = 0.0
          vlSaida = 0.0
      }      
      
      listaRetExtratoRecursos << [        
        idRegistro : itemExtratoRecursos.idRegistro,
        tipo : itemExtratoRecursos.tipoRegistroDetalhamento.key,
        id : itemExtratoRecursos.retencaoExercicio.retencao.id,
        idRecurso : itemExtratoRecursos.recurso.id,
        descricao : itemExtratoRecursos.retencaoExercicio.retencao.descricao,
        data : itemExtratoRecursos.data,
        movimento : movimento,
        recurso : itemExtratoRecursos.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemExtratoRecursos.recurso.numero) + " - (SF) - " + itemExtratoRecursos.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemExtratoRecursos.recurso.numero) + " - " + itemExtratoRecursos.recurso.descricao,
        credor : "",
        organograma : "",
        historico : historico.finalidade?:historico,        			
        vlEntrada : vlEntrada,
        vlSaida : vlSaida,   
      ]
	  
      if(itemExtratoRecursos.tipoRegistroDetalhamento.key in ['AJUSTE_RECURSO_ORIGEM','AJUSTE_RECURSO_DESTINO']){
        dados << [
          id: itemExtratoRecursos.retencaoExercicio.retencao.id/*itemExtratoRecursos.idRegistro*/,
          idRecurso: itemExtratoRecursos.recurso.id,
          descricao: itemExtratoRecursos.retencaoExercicio.retencao.descricao,
          data: itemExtratoRecursos.data,
          movimento: movimento,
          recurso: itemExtratoRecursos.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemExtratoRecursos.recurso.numero) + " - (SF) - " + itemExtratoRecursos.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemExtratoRecursos.recurso.numero) + " - " + itemExtratoRecursos.recurso.descricao,
          credor : (historico[0].nome + " (" + (historico[0].cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: historico[0].cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")") ,
          organograma: "",
          historico: historico[0].finalidade,
          vlEntrada: vlEntrada,
          vlSaida:   vlSaida,
        ]
      }
      
      if(itemExtratoRecursos.tipoRegistroDetalhamento.key in ['AJUSTE_EXTRA_CLASSIFICACAO']){
        dados << [
          id: itemExtratoRecursos.retencaoExercicio.retencao.id/*itemExtratoRecursos.idRegistro*/,
          idRecurso: itemExtratoRecursos.recurso.id,
          descricao: itemExtratoRecursos.retencaoExercicio.retencao.descricao,
          data: itemExtratoRecursos.data,
          movimento: movimento,
          recurso: itemExtratoRecursos.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemExtratoRecursos.recurso.numero) + " - (SF) - " + itemExtratoRecursos.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemExtratoRecursos.recurso.numero) + " - " + itemExtratoRecursos.recurso.descricao,
          credor : "",
          organograma: "",
          historico: historico[0].finalidade,
          vlEntrada: historico[0].tipo.key in ['ENTRADA'] ? vlEntrada : 0.0,
          vlSaida:   historico[0].tipo.key in ['SAIDA'] ? vlSaida : 0.0,
        ]       
      }
    }
  }
  
  for(list in listaRetExtratoRecurso){
    
    if(list.tipo == 'AJUSTE_RECURSO_DESTINO' || list.tipo == 'AJUSTE_RECURSO_DESTINO'){
      historico = Dados.contabilidade.v1.ajustesRecursos.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "finalidade").collect{ it.finalidade }
    } 
    if(list.tipo == 'AJUSTE_EXTRA_CLASSIFICACAO' || list.tipo == 'AJUSTE_EXTRA_CLASSIFICACAO'){
      historico = Dados.contabilidade.v1.ajustesRecursos.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "finalidade").collect{ it.finalidade }
    } 
    if(list.tipo == 'ARRECADACAO_ORCAMENTARIA_RECEITA' || list.tipo == 'ARRECADACAO_ORCAMENTARIA_DEDUCAO'){
      historico = Dados.contabilidade.v1.arrecadacoesOrcamentarias.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "especificacao").collect{ it.especificacao }
    }
    if(list.tipo == 'ANULACAO_ARRECADACAO_ORCAMENTARIA_RECEITA' || list.tipo == 'ANULACAO_ARRECADACAO_ORCAMENTARIA_DEDUCAO'){
      historico = Dados.contabilidade.v1.anulacoes.arrecadacoesOrcamentarias.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "anulacao(motivo)").collect{ it.anulacao.motivo }
    }
    if(list.tipo == 'ARRECADACAO_EXTRA_RECEITA'){
      historico = Dados.contabilidade.v1.arrecadacoesExtraorcamentarias.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "especificacao").collect{ it.especificacao }
    }
    if(list.tipo == 'ANULACAO_ARRECADACAO_EXTRA_RECEITA'){
      historico = Dados.contabilidade.v1.anulacoes.arrecadacoesExtraorcamentarias.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})", campos: "anulacao(motivo)").collect{ it.anulacao.motivo }
    }
    
    if(list.vlEntrada != 0.0 || list.vlSaida != 0.0){
      dados << [
        id: list.id?:"",
        idRecurso: list.idRecurso?:"",
        descricao: list.descricao?:"",
        data: list.data?:"",
        movimento: list.movimento?:"",
        recurso: list.recurso?:"",
        credor: list.credor?:"",
        organograma: list.organograma?:"",
        historico: list.historico.join(""),
        vlEntrada: list.vlEntrada?:0.00,
        vlSaida: list.vlSaida?:0.00
      ]    
    }
  }
}
/* MOVIMENTA??ES (OUTRAS) DE RETEN??ES (EXTRATO RECURSOS) - FIM */

/* DESPESAS EXTRAS (E ANULA??ES) SEM ORIGENS (PASSIVO) - IN?CIO */
// Despesa extra sem origens (passivo)
def despesaExtraPassivo = {
  imprimir "despesaExtraPassivo"
  if(p_visao == 'entradas_saidas'){
    filtroOrigensDespesaExtra = "classificacaoDespesaExtra.despesaExtra.entidade.id = ${p_entidade} and ((classificacaoDespesaExtra.despesaExtra.baixa.data is not null and classificacaoDespesaExtra.despesaExtra.baixa.data >= $p_data_inicial and classificacaoDespesaExtra.despesaExtra.baixa.data <= $p_data_final) or (classificacaoDespesaExtra.despesaExtra.baixa.data is null and classificacaoDespesaExtra.despesaExtra.data >= $p_data_inicial and classificacaoDespesaExtra.despesaExtra.data <= $p_data_final)) and classificacaoDespesaExtra.despesaExtra.paga = true and classificacaoDespesaExtra.retencao.tipo = 'EXTRAORCAMENTARIA' and classificacaoDespesaExtra.retencao.pagamentoAntecipado = false"
    
    if(p_despesa_extra){
      filtroOrigensDespesaExtra += " and ${p_despesa_extra.replaceAll("empenho", "classificacaoDespesaExtra.despesaExtra.numeroCadastro")}"
    }
    
    if(idsRetencaoParam != []){
      filtroOrigensDespesaExtra += " and classificacaoDespesaExtra.retencao.id in (${idsRetencaoParam.join(',')})"
    }else{
      return
    }
    
    if(listaIdsRecursos != []){
      filtroOrigensDespesaExtra += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
    }
    
    if(p_credor != null){ 
      filtroOrigensDespesaExtra += " and classificacaoDespesaExtra.despesaExtra.credor.id in (${p_credor.join("','")})"
    }
   
    Dados.contabilidade.v1.recursos.classificacoesDespesasExtras.busca(criterio: filtroOrigensDespesaExtra, campos: "id, classificacaoDespesaExtra(retencao(id, descricao), id, despesaExtra(baixa(data), data, credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))), numeroCadastro(numero), especificacao)), recursoVinculo(recurso(id, numero, descricao, superavitFinanceiro), valor, id)").each{ itemClassificacoesDespesasExtras ->

      listaDespesaExtraPassivo = [
        id : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.id,
        descricao : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.descricao,
        data : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.baixa.data?: itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.data,
        movimento : 'Despesa Extra',
        idRecurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.id,
        recurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.superavitFinanceiro?utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - (SF) - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao,
        credor : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.nome + " (" + (itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
        organograma : "",
        historico : 'Despesa extra de nº ' + itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero + ". " + itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.especificacao,
        vlEntrada : 0.0,
        vlSaida : itemClassificacoesDespesasExtras.recursoVinculo.valor?:0.0,
        existe : false
      ]
      
      chave = itemClassificacoesDespesasExtras.classificacaoDespesaExtra.id
      mapaDespesaExtraPassivo[chave] = listaDespesaExtraPassivo
    }
    
    listaNova = mapaDespesaExtraPassivo.keySet()
    listaNova.removeAll("")
    listaNova.collate(100).each{ i ->
      Dados.contabilidade.v1.origensClassificacoesDespesasExtras.busca(criterio: "classificacaoDespesaExtra.id in (${i.join(',')})",campos: "classificacaoDespesaExtra(id)").each{ itemOrigensClassificacoesDespesasExtras ->
        chave = itemOrigensClassificacoesDespesasExtras.classificacaoDespesaExtra.id
        if(mapaDespesaExtraPassivo[chave]){
          mapaDespesaExtraPassivo[chave]["existe"] = true
        }
      }    
    }
    cont = 0
    for(map in mapaDespesaExtraPassivo){
      if((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'entradas_saidas' && map.value.existe == false){
        dados << [
          id: map.value?.id?:"",
          idRecurso: map.value?.idRecurso?:"",
          descricao: map.value?.descricao?:"",
          data: map.value?.data?:"",
          movimento: map.value?.movimento?:"",
          recurso: map.value?.recurso?:"",
          credor: map.value?.credor?:"",
          organograma: map.value?.organograma?:"",
          historico: map.value.historico,
          vlEntrada: map.value.vlEntrada,
          vlSaida: map.value.vlSaida?:0.0
        ]
      }
      
    }
  }
}
// FIM - despesa extra sem origens (passivo)

// anulacao despesa extra sem origens (passivo)
def anulacaoDespesaExtraPassivo = {
  imprimir "anulacaoDespesaExtraPassivo"
  if(p_visao == 'entradas_saidas'){
    
    if(p_organograma){
      return
    }
    
    filtroDespesasExtras = "anulacao.exercicio.ano = ${p_exercicio} and anulacao.data >= ${p_data_inicial} and anulacao.data <= ${p_data_final} and anulacao.entidade.id = ${p_entidade} and despesaExtra.baixa.data <= ${p_data_final}"
    
    if(p_despesa_extra){
      filtroDespesasExtras += " and ${p_despesa_extra.replaceAll("empenho", "despesaExtra.numeroCadastro")}"
    }
    
    listaIdsDespesasExtras = Dados.contabilidade.v1.anulacoes.despesasExtras.busca(criterio: filtroDespesasExtras,campos: "anulacao(id)").collect{it.anulacao.id}?:[0]
    
    filtroRecursosClassificacaoAnulacaoDespesaExtra = "classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.id in (${listaIdsDespesasExtras.join(',')}) and classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.tipo = 'EXTRAORCAMENTARIA' and classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.pagamentoAntecipado = false"
    
    if(idsRetencaoParam != []){
      filtroRecursosClassificacaoAnulacaoDespesaExtra += " and classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.id in (${idsRetencaoParam.join(',')})"
    }else{
      return
    }
    
    if(listaIdsRecursos != []){
      filtroRecursosClassificacaoAnulacaoDespesaExtra += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
    }
    
    Dados.contabilidade.v1.recursosClassificacaoAnulacaoDespesaExtra.busca(criterio: filtroRecursosClassificacaoAnulacaoDespesaExtra, campos: "classificacaoAnulacaoDespesaExtra(anulacaoDespesaExtra(anulacao(data, motivo), despesaExtra(numeroCadastro(numero), exercicio(ano), credor(nome, credorJuridica(pessoaJuridica(cnpj)), credorFisica(pessoaFisica(cpf)))), numeroCadastro(numero)), vinculoOrigem(retencao(id, descricao)), id), recursoVinculo(recurso(numero, descricao, id, superavitFinanceiro), valor)").each{ itemRecursosClassificacaoAnulacaoDespesaExtra ->
      
      if(p_credor && !(itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.id.toInteger() in p_credor)){ // criar filtro
        return
      }
      
      listaAnlDespesaExtraPassivo = [
        id : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.id,
        descricao : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.descricao,
        data : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.data,
        movimento : 'Despesa Extra',
        idRecurso : itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.id,
        recurso : itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.numero) + " - " + itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.numero) + " - " + itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.descricao,
        credor : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.nome + " (" + (itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
        organograma : "",
        historico : 'Anulação de despesa extra de nº ' + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.numeroCadastro.numero + " (Despesa extra nº " + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.numeroCadastro.numero + "/" + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.exercicio.ano + "). " + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.motivo,
        vlEntrada : itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.valor?:0.0,
        vlSaida : 0.0,
        existe : false
      ]
      
      chave = itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.id
      mapaAnlDespesaExtraPassivo[chave] = listaAnlDespesaExtraPassivo
    }
    
    listaNova = mapaAnlDespesaExtraPassivo.keySet()
    listaNova.removeAll("")
    listaNova.collate(100).each{ i ->
      Dados.contabilidade.v1.origemClassificacaoAnulacaoDespesaExtra.busca(criterio: "classificacaoAnulacaoDespesaExtra.id in (${i.join(',')})",campos: "classificacaoAnulacaoDespesaExtra(id)").each{ itemOrigensClassificacoesDespesasExtras ->
        chave = itemOrigensClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.id
        if(mapaAnlDespesaExtraPassivo[chave]){
          mapaAnlDespesaExtraPassivo[chave]["existe"] = true
        }
      }    
    }
    
    for(map in mapaAnlDespesaExtraPassivo){
      if((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'entradas_saidas' && map.value.existe == false){
        dados << [
          id: map.value?.id?:"",
          idRecurso: map.value?.idRecurso?:"",
          descricao: map.value?.descricao?:"",
          data: map.value?.data?:"",
          movimento: map.value?.movimento?:"",
          recurso: map.value?.recurso?:"",
          credor: map.value?.credor?:"",
          organograma: map.value?.organograma?:"",
          historico: map.value.historico,
          vlEntrada: map.value.vlEntrada,
          vlSaida: map.value.vlSaida?:0.0
        ]
      }
      
    }
  }
}
// FIM - anulacao despesa extra sem origens (passivo)
/* DESPESAS EXTRAS (E ANULA??ES) SEM ORIGENS (PASSIVO) - FIM */

/* DESPESAS EXTRAS (E ANULA??ES) ATIVO - IN?CIO */
// Despesa extra ativo
def despesaExtraAtivo = {
  imprimir "despesaExtraAtivo"
  if(p_visao == 'entradas_saidas'){
    
    if(p_organograma){
      return
    }
    
    filtroOrigensDespesaExtra = "classificacaoDespesaExtra.despesaExtra.entidade.id = ${p_entidade} and ((classificacaoDespesaExtra.despesaExtra.baixa.data is not null and classificacaoDespesaExtra.despesaExtra.baixa.data >= $p_data_inicial and classificacaoDespesaExtra.despesaExtra.baixa.data <= $p_data_final) or (classificacaoDespesaExtra.despesaExtra.baixa.data is null and classificacaoDespesaExtra.despesaExtra.data >= $p_data_inicial and classificacaoDespesaExtra.despesaExtra.data <= $p_data_final)) and classificacaoDespesaExtra.despesaExtra.paga = true and classificacaoDespesaExtra.retencao.tipo = 'EXTRAORCAMENTARIA' and classificacaoDespesaExtra.retencao.pagamentoAntecipado = true"
    
    if(idsRetencaoParam != []){
      filtroOrigensDespesaExtra += " and classificacaoDespesaExtra.retencao.id in (${idsRetencaoParam.join(',')})"
    }else{
      return
    }
    
    if(listaIdsRecursos != []){
      filtroOrigensDespesaExtra += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
    }
    
    if(p_credor != null){ 
      filtroOrigensDespesaExtra += " and classificacaoDespesaExtra.despesaExtra.credor.id in (${p_credor.join("','")})"
    }
    
    if(p_despesa_extra){
      filtroOrigensDespesaExtra += " and ${p_despesa_extra.replaceAll("empenho", "classificacaoDespesaExtra.despesaExtra.numeroCadastro")}"
    }
    
    Dados.contabilidade.v1.recursos.classificacoesDespesasExtras.busca(criterio: filtroOrigensDespesaExtra, campos: "id, classificacaoDespesaExtra(retencao(id, descricao), id, despesaExtra(baixa(data), data, credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))), numeroCadastro(numero), especificacao)), recursoVinculo(recurso(id, numero, descricao, superavitFinanceiro), valor, id)").each{ itemClassificacoesDespesasExtras ->
            
      listaDespesaExtraAtivo = [
        id : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.id,
        descricao : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.retencao.descricao,
        data : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.baixa.data?: itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.data,
        movimento : 'Despesa Extra',
        idRecurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.id,
        recurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - (SF) - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao,
        credor : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.nome + " (" + (itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
        organograma : "",
        historico : 'Despesa extra de nº ' + itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero + ". " + itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.especificacao,
        vlEntrada : itemClassificacoesDespesasExtras.recursoVinculo.valor?:0.0,
        vlSaida : 0.0
      ]
      
      chave = itemClassificacoesDespesasExtras.classificacaoDespesaExtra.id
      mapaDespesaExtraAtivo[chave] = listaDespesaExtraAtivo
    }
    
    
    for(map in mapaDespesaExtraAtivo){
      if((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'entradas_saidas'){
        dados << [
          id: map.value?.id?:"",
          idRecurso: map.value?.idRecurso?:"",
          descricao: map.value?.descricao?:"",
          data: map.value?.data?:"",
          movimento: map.value?.movimento?:"",
          recurso: map.value?.recurso?:"",
          credor: map.value?.credor?:"",
          organograma: map.value?.organograma?:"",
          historico: map.value.historico,
          vlEntrada: map.value.vlEntrada,
          vlSaida: map.value.vlSaida?:0.0
        ]
      }
      
    }
  }
}
// FIM - Despesa extra ativo

// Anulacao despesa extra ativo
def anulacaoDespesaExtraAtivo = {
  imprimir "anulacaoDespesaExtraAtivo"
  if(p_visao == 'entradas_saidas'){
    
    if(p_organograma){
      return
    }
    
    filtroDespesasExtras = "anulacao.exercicio.ano = ${p_exercicio} and anulacao.data >= ${p_data_inicial} and anulacao.data <= ${p_data_final} and anulacao.entidade.id = ${p_entidade}"
    
    if(p_despesa_extra){
      filtroDespesasExtras += " and ${p_despesa_extra.replaceAll("empenho", "despesaExtra.numeroCadastro")}"
    }
    
    listaIdsDespesasExtras = Dados.contabilidade.v1.anulacoes.despesasExtras.busca(criterio: filtroDespesasExtras,campos: "anulacao(id)").collect{it.anulacao.id}?:[0]
    
    filtroRecursosClassificacaoAnulacaoDespesaExtra = "classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.id in (${listaIdsDespesasExtras.join(',')}) and classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.tipo = 'EXTRAORCAMENTARIA' and classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.pagamentoAntecipado = true"
    
    if(idsRetencaoParam != []){
      filtroRecursosClassificacaoAnulacaoDespesaExtra += " and classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.id in (${idsRetencaoParam.join(',')})"
    }else{
      return
    }
    
    if(listaIdsRecursos != []){
      filtroRecursosClassificacaoAnulacaoDespesaExtra += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
    }
    
    Dados.contabilidade.v1.recursosClassificacaoAnulacaoDespesaExtra.busca(criterio: filtroRecursosClassificacaoAnulacaoDespesaExtra, campos: "classificacaoAnulacaoDespesaExtra(anulacaoDespesaExtra(anulacao(data, motivo), despesaExtra(numeroCadastro(numero), exercicio(ano), credor(nome, credorJuridica(pessoaJuridica(cnpj)), credorFisica(pessoaFisica(cpf)))), numeroCadastro(numero)), vinculoOrigem(retencao(id, descricao)), id), recursoVinculo(recurso(numero, descricao, id, superavitFinanceiro), valor)").each{ itemRecursosClassificacaoAnulacaoDespesaExtra ->
      
      if(p_credor && !(itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.id.toInteger() in p_credor)){ // criar filtro
        return
      }
      
      listaAnlDespesaExtraAtivo << [
        id : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.id,
        descricao : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.descricao,
        data : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.data,
        movimento : 'Despesa Extra',
        idRecurso : itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.id,
        recurso : itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.numero) + " - (SF) - " + itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.numero) + " - " + itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.descricao,
        credor : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.nome + " (" + (itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
        organograma : "",
        historico : 'Anulação de despesa extra de nº ' + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.numeroCadastro.numero + " (Despesa extra nº " + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.numeroCadastro.numero + "/" + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.exercicio.ano + "). " + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.motivo,
        vlEntrada : 0.0,
        vlSaida : itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.valor?:0.0
      ]
    }
    
    for(list in listaAnlDespesaExtraAtivo){
      if((list.vlEntrada != 0.0 || list.vlSaida != 0.0) && p_visao == 'entradas_saidas'){
        dados << [
          id: list.id?:"",
          idRecurso: list.idRecurso?:"",
          descricao: list.descricao?:"",
          data: list.data?:"",
          movimento: list.movimento?:"",
          recurso: list.recurso?:"",
          credor: list.credor?:"",
          organograma: list.organograma?:"",
          historico: list.historico,
          vlEntrada: list.vlEntrada,
          vlSaida: list.vlSaida?:0.0
        ]
      }
      
    }
  }
}
// FIM - Anulacao despesa extra ativo

// Descarte ativo
def descarteOrigemAtivo = {
  mapaOrigens = [:];
  imprimir "descarteOrigemAtivo"
  if(p_visao == 'entradas_saidas'){
    
    if(p_organograma || p_credor){
      return
    }
    
    if(p_despesa_extra){
      return
    }
    
    filtroOrigensDespesaExtra = "data >= ${p_data_inicial} and data <= ${p_data_final} and entidade.id = ${p_entidade} and exercicio.ano = ${p_exercicio}"
    
    if(listaIdsRecursos != []){
      filtroOrigensDespesaExtra += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
    }
    
    if(p_despesa_extra){
      filtroOrigensDespesaExtra += " and ${p_despesa_extra.replaceAll("empenho", "despesaExtra.numeroCadastro")}"
    }
    
    Dados.contabilidade.v1.descarteOrigemExtra.busca(campos: "data, recursoVinculoOrigem(recurso(id, numero, descricao, superavitFinanceiro), id, valor), despesaExtraOrigem(exercicio(ano), numeroCadastro(numero)), recursoVinculo(valor, id)", criterio: filtroOrigensDespesaExtra).each{ itemDescarteOrigem ->
      
      listaDescarteOrigemDespesaExtra = [
        id : "",
        descricao : "",
        data : itemDescarteOrigem.data,
        movimento : 'Descarte origem',
        recurso : itemDescarteOrigem.recursoVinculoOrigem.recurso.superavitFinanceiro.equals(true)? utilitarios.formatarCampo(mascaraRecurso, itemDescarteOrigem.recursoVinculoOrigem.recurso.numero) + " - (SF) - " + itemDescarteOrigem.recursoVinculoOrigem.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemDescarteOrigem.recursoVinculoOrigem.recurso.numero) + " - " + itemDescarteOrigem.recursoVinculoOrigem.recurso.descricao,
        idRecurso : itemDescarteOrigem.recursoVinculoOrigem.recurso.id,
        credor : "",
        organograma : "",
        historico : 'Descarte de origem.',
        idRecursoVinculo : itemDescarteOrigem.recursoVinculoOrigem.id,
        tipo : "",
        pagamentoAntecipado : true,
        vlEntrada : 0.0,
        vlSaida : itemDescarteOrigem.recursoVinculo.valor  
      ]
      
      chaveOrigem = itemDescarteOrigem.recursoVinculoOrigem.id
      mapaOrigens[chaveOrigem] = [ id: "", descricao: "", credor: "", tipo: "", pagamentoAntecipado: "" ]
      
      chave = itemDescarteOrigem.recursoVinculo.id
      mapaDescarteOrigemDespesaExtra[chave] = listaDescarteOrigemDespesaExtra
    }
    
    for(i in mapaDescarteOrigemDespesaExtra.values().idRecursoVinculo.unique().collate(200)){
      
      criterioRecurso = "recursoVinculo.id in (${i.join(',')}) and retencaoVinculo.retencaoExercicio.retencao.tipo = 'EXTRAORCAMENTARIA'"
      
      if(p_retencao){
        criterioRecurso += " and retencaoVinculo.retencaoExercicio.id in (${p_retencao.join(',')})"
      }else{
        return
      }
      
      Dados.contabilidade.v1.recursos.retencoesVinculos.busca(criterio: criterioRecurso, campos: "recursoVinculo(id), retencaoVinculo(retencaoExercicio(retencao(id, descricao, tipo, pagamentoAntecipado)), credor(nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))))").each{ itemRetencoesVinculos ->
        mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["id"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.id
        mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["descricao"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.descricao
        mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["tipo"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.tipo
        mapaOrigens[itemRetencoesVinculos.recursoVinculo.id]["pagamentoAntecipado"] = itemRetencoesVinculos.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado
      }
    }
    
    for(map in mapaDescarteOrigemDespesaExtra){
      map['value']['id'] = mapaOrigens[map.value.idRecursoVinculo].id
      map['value']['descricao'] = mapaOrigens[map.value.idRecursoVinculo].descricao
      map['value']['tipo'] = mapaOrigens[map.value.idRecursoVinculo].tipo
      map['value']['pagamentoAntecipado'] = mapaOrigens[map.value.idRecursoVinculo].pagamentoAntecipado
      map['value']['credor'] = mapaOrigens[map.value.idRecursoVinculo].credor
      if(((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && map.value.tipo == 'EXTRAORCAMENTARIA' && map.value.pagamentoAntecipado == true) && p_visao == 'entradas_saidas'){
        dados << [
          id: map.value?.id?:"",
          idRecurso: map.value?.idRecurso?:"",
          descricao: map.value?.descricao?:"",
          data: map.value?.data?:"",
          movimento: map.value?.movimento?:"",
          recurso: map.value?.recurso?:"",
          credor: map.value?.credor?:"",
          organograma: map.value?.organograma?:"",
          historico: map.value?.historico?:"",
          vlEntrada: map.value?.vlEntrada?:0.00,
          vlSaida: map.value?.vlSaida?:0.00
        ]
      }
    }
  }
}
// FIM - Descarte ativo
/* DESPESAS EXTRAS (E ANULA??ES) ATIVO - FIM */


/* MOVIMENTA??ES DE ATIVOS E PASSIVOS (EXTRATO RECURSOS) - IN?CIO */
if(!p_retencao && p_visao == 'entradas_saidas' && (p_movimento.contains('ajuste_recurso') || p_movimento.contains('ajuste_extra') || p_movimento.contains('arrecadacao_orcamentaria') || p_movimento.contains('anulacao_arrecadacao_orcamentaria') || p_movimento.contains('arrecadacao_extraorcamentaria') || p_movimento.contains('anulacao_arrecadacao_extraorcamentaria')) && !p_despesa_extra){
  
  listaFiltro = [];
  listaFiltroRe = [];
    
  filtroExtratoRecursos = "entidade.id = ${p_entidade} and exercicio.ano = ${p_exercicio}"
  
  if(idsReceitaExtraParam != []){
    filtroExtratoRecursos += " and receitaExtraExercicio.receitaExtra.id in (${idsReceitaExtraParam.join(',')})"
  }
  
  if(listaIdsRecursos != []){
    filtroExtratoRecursos += " and recurso.id in (${listaIdsRecursos.join(',')})"
  }
  
  if(p_tipo_receita_extraorcamentariaNulo.contains('ARO')){
    listaFiltroRe << "'ARO'"
  }
  if(p_tipo_receita_extraorcamentariaNulo.contains('DEPOSITO')){
    listaFiltroRe << "'DEPOSITO'"
  }
  if(p_tipo_receita_extraorcamentariaNulo.contains('CONSIGNACAO')){
    listaFiltroRe << "'CONSIGNACAO'"
  }
  if(p_tipo_receita_extraorcamentariaNulo.contains('OUTROS')){
    listaFiltroRe << "'OUTROS'"
  }
  if(p_tipo_receita_extraorcamentariaNulo.contains('PAGAMENTO_ANTECIPADO')){
    listaFiltroRe << "'PAGAMENTO_ANTECIPADO'"
  }
  if(p_tipo_receita_extraorcamentariaNulo.contains('TRANSFERENCIA_FINANCEIRA')){
    listaFiltroRe << "'TRANSFERENCIA_FINANCEIRA'"
  }
  if(p_tipo_receita_extraorcamentariaNulo.contains('TRANSFERENCIA_DUODECIMO')){
    listaFiltroRe << "'TRANSFERENCIA_DUODECIMO'"
  }

  if(listaFiltroRe != []){
    filtroExtratoRecursos += " and receitaExtraExercicio.receitaExtra.tipo in (${listaFiltroRe.join(",")})"
  }
  
  if(p_movimento.contains('ajuste_recurso')){
    listaFiltro << "'AJUSTE_RECURSO_DESTINO'"
    listaFiltro << "'AJUSTE_RECURSO_ORIGEM'"
  }
  if(p_movimento.contains('ajuste_extra')){
    listaFiltro << "'AJUSTE_EXTRA_CLASSIFICACAO'"    				 
  }
  if(p_movimento.contains('arrecadacao_orcamentaria')){
    listaFiltro << "'ARRECADACAO_ORCAMENTARIA_RECEITA'"
    listaFiltro << "'ARRECADACAO_ORCAMENTARIA_DEDUCAO'"
  }
  if(p_movimento.contains('anulacao_arrecadacao_orcamentaria')){
    listaFiltro << "'ANULACAO_ARRECADACAO_ORCAMENTARIA_RECEITA'"
    listaFiltro << "'ANULACAO_ARRECADACAO_ORCAMENTARIA_DEDUCAO'"
  }

  if(listaFiltro != []){
    filtroExtratoRecursos += " and tipoRegistroDetalhamento in (${listaFiltro.join(',')})"
  }

  rangeDatas = utilitarios.rangeDate(p_dataInicial, p_dataFinal, 30);

  for(periodo in rangeDatas){

    filtroExtratoRecursosDatas = filtroExtratoRecursos.concat(" and data >= ${periodo[0]} and data <= ${periodo[1]}")
    
    Dados.contabilidade.v1.extratoRecursos.busca(criterio: filtroExtratoRecursosDatas, campos: "idRegistro, data, tipoRegistroDetalhamento, recurso(id, numero, descricao, superavitFinanceiro), receitaExtraExercicio(id, receitaExtra(id, descricao)), valor").each{ itemExtratoRecursos ->
  
      switch(itemExtratoRecursos.tipoRegistroDetalhamento.key){        
        case 'AJUSTE_RECURSO_DESTINO':
          movimento = 'Ajuste de recurso'
          historico = Dados.contabilidade.v1.ajustesRecursos.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "finalidade").collect{ it.finalidade }
          vlSaida = 0.0
          vlEntrada = itemExtratoRecursos.valor?:0.0
        break;
        case 'AJUSTE_RECURSO_ORIGEM':
          movimento = 'Ajuste de recurso'
          historico = Dados.contabilidade.v1.ajustesRecursos.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "finalidade").collect{ it.finalidade }
          vlSaida = itemExtratoRecursos.valor?:0.0
          vlEntrada = 0.0
        break;
        case 'AJUSTE_EXTRA_CLASSIFICACAO':
          movimento = 'Ajuste extra'
          historico = Dados.contabilidade.v1.ajusteExtra.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "finalidade").collect{ it.finalidade }
          vlSaida = 0.0
          vlEntrada = itemExtratoRecursos.valor?:0.0
        break;                
        case 'ARRECADACAO_ORCAMENTARIA_RECEITA':
          movimento = 'Arrecadação oçamentária'
          historico = Dados.contabilidade.v1.arrecadacoesOrcamentarias.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "especificacao").collect{ it.especificacao }
          vlSaida = 0.0
          vlEntrada = itemExtratoRecursos.valor?:0.0
        break;
        case 'ANULACAO_ARRECADACAO_ORCAMENTARIA_RECEITA':
          movimento = 'Anulação de arrecadação orçamentária'
          historico = Dados.contabilidade.v1.anulacoes.arrecadacoesOrcamentarias.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "anulacao(motivo)").collect{ it.anulacao.motivo }
          vlSaida = itemExtratoRecursos.valor?:0.0
          vlEntrada = 0.0
        break;
        case 'ARRECADACAO_ORCAMENTARIA_DEDUCAO':
          movimento = 'Arrecadação orçamentária (Dedução)'
          historico = Dados.contabilidade.v1.arrecadacoesOrcamentarias.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "especificacao").collect{ it.especificacao }
          vlSaida = itemExtratoRecursos.valor?:0.0
          vlEntrada = 0.0
        break;
        case 'ANULACAO_ARRECADACAO_ORCAMENTARIA_DEDUCAO':
          movimento = 'Anulação de arrecadação orçamentária (Dedução)'
          historico = Dados.contabilidade.v1.anulacoes.arrecadacoesOrcamentarias.busca(criterio: "id in (${itemExtratoRecursos.idRegistro})",campos: "anulacao(motivo)").collect{ it.anulacao.motivo }
          vlSaida = 0.0
          vlEntrada = itemExtratoRecursos.valor?:0.0
        break;
        default:
          movimento = '-x-'
      }
      
      listaExtratoRecurso << [
        id : itemExtratoRecursos.receitaExtraExercicio.receitaExtra.id,
        idRecurso : itemExtratoRecursos.recurso.id,
        descricao : itemExtratoRecursos.receitaExtraExercicio.receitaExtra.descricao,
        data : itemExtratoRecursos.data,
        movimento : movimento,
        recurso : itemExtratoRecursos.recurso.superavitFinanceiro.equals(true)? utilitarios.formatarCampo(mascaraRecurso, itemExtratoRecursos.recurso.numero) + " - (SF) - " + itemExtratoRecursos.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemExtratoRecursos.recurso.numero) + " - " + itemExtratoRecursos.recurso.descricao,
        credor : "",
        organograma : "",
        historico : historico,
        vlEntrada : vlEntrada,
        vlSaida : vlSaida  
      ]
      
    }

  }
  
  for(list in listaExtratoRecurso){
    if(list.vlEntrada != 0.0 || list.vlSaida != 0.0){
      dados << [
        id: list.id?:"",
        idRecurso: list.idRecurso?:"",
        descricao: list.descricao?:"",
        data: list.data?:"",
        movimento: list.movimento?:"",
        recurso: list.recurso?:"",
        credor: list.credor?:"",
        organograma: list.organograma?:"",
        historico: list.historico.join(""),
        vlEntrada: list.vlEntrada?:0.00,
        vlSaida: list.vlSaida?:0.00
      ]
    }
  }
}
/* MOVIMENTA??ES DE ATIVOS E PASSIVOS (EXTRATO RECURSOS) - FIM */

/* ARRECADA??ES EXTRAOR?AMENT?RIAS (E ANULA??ES) - IN?CIO */
// arrecadacao orcamentaria
arrecadacaoOrcamentaria = {
  imprimir "arrecadacaoOrcamentaria"
  mapaOrigens = [:];
  
  if(p_despesa_extra || p_nro_empenho || p_organograma){
    return
  }
  
  // Se filtrado apenas por Retenção (sem Receita extraorçamentária), não busca arrecadações
  if(p_retencao && !p_receita_extraorcamentaria){
    return
  }
  
  filtroArrecadacoesExtraorcamentarias = "receitaArrecadacao.arrecadacao.entidade.id = ${p_entidade} and receitaArrecadacao.arrecadacao.data <= ${p_data_final}"
  
  if(p_visao == 'entradas_saidas'){
    filtroArrecadacoesExtraorcamentarias +=  " and receitaArrecadacao.arrecadacao.exercicio.ano = ${p_exercicio} and receitaArrecadacao.arrecadacao.data >= ${p_data_inicial}"
  }else if(p_visao == 'origens_pagar'){
    filtroArrecadacoesExtraorcamentarias += " and receitaArrecadacao.arrecadacao.data >= 1990-01-01"
  }
  
  if(idsReceitaExtraParam != []){
    filtroArrecadacoesExtraorcamentarias += " and receitaArrecadacao.receitaExtraExercicio.receitaExtra.id in (${idsReceitaExtraParam.join(',')})"
  }
  
  if(p_tipo_receita_extraorcamentaria != null){
    filtroArrecadacoesExtraorcamentarias += " and receitaArrecadacao.receitaExtraExercicio.receitaExtra.tipo in ('${p_tipo_receita_extraorcamentariaNulo.join("','")}')"
  }
  
  if(listaIdsRecursos != []){
    filtroArrecadacoesExtraorcamentarias += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
  }
  
  Dados.contabilidade.v1.recursos.receitas.arrecadacoesExtrasOrcamentarias.busca(criterio: filtroArrecadacoesExtraorcamentarias,campos: "receitaArrecadacao(id, receitaExtraExercicio(receitaExtra(id, descricao, tipo)), arrecadacao(id, data, especificacao), credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)))), recursoVinculo(id, valor, recurso(id, numero, descricao, superavitFinanceiro))").each{ itemArrecadacoesExtraorcamentarias ->
    
    if(itemArrecadacoesExtraorcamentarias.receitaArrecadacao.receitaExtraExercicio.receitaExtra.tipo == 'ARO' || itemArrecadacoesExtraorcamentarias.receitaArrecadacao.receitaExtraExercicio.receitaExtra.tipo == 'DEPOSITO' || itemArrecadacoesExtraorcamentarias.receitaArrecadacao.receitaExtraExercicio.receitaExtra.tipo == 'CONSIGNACAO' || itemArrecadacoesExtraorcamentarias.receitaArrecadacao.receitaExtraExercicio.receitaExtra.tipo == 'TRANSFERENCIA_FINANCEIRA' || itemArrecadacoesExtraorcamentarias.receitaArrecadacao.receitaExtraExercicio.receitaExtra.tipo == 'TRANSFERENCIA_DUODECIMO' || itemArrecadacoesExtraorcamentarias.receitaArrecadacao.receitaExtraExercicio.receitaExtra.tipo == 'OUTROS'){
      vlEntrada = itemArrecadacoesExtraorcamentarias.recursoVinculo.valor
      vlSaida = 0.0
    } else if(itemArrecadacoesExtraorcamentarias.receitaArrecadacao.receitaExtraExercicio.receitaExtra.tipo == 'PAGAMENTO_ANTECIPADO'){
      vlSaida = itemArrecadacoesExtraorcamentarias.recursoVinculo.valor 
      vlEntrada = 0.0
    }
    
    if(p_credor && !(itemArrecadacaosExtrasOrcamentarias.receitaArrecadacao.credor.id.toInteger() in p_credor)){ // criar filtro
      return
    }
    
    listaArrecadacaoOrcamentaria = [
      id : itemArrecadacoesExtraorcamentarias.receitaArrecadacao.receitaExtraExercicio.receitaExtra.id,
      idRecurso : itemArrecadacoesExtraorcamentarias.recursoVinculo.recurso.id,
      descricao : itemArrecadacoesExtraorcamentarias.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao,
      data : itemArrecadacoesExtraorcamentarias.receitaArrecadacao.arrecadacao.data,
      movimento : "Arrecadação extraorçamentária",
      recurso : itemArrecadacoesExtraorcamentarias.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemArrecadacoesExtraorcamentarias.recursoVinculo.recurso.numero) + " - (SF) - " + itemArrecadacoesExtraorcamentarias.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemArrecadacoesExtraorcamentarias.recursoVinculo.recurso.numero) + " - " + itemArrecadacoesExtraorcamentarias.recursoVinculo.recurso.descricao,
      idRecursoVinculo : itemArrecadacoesExtraorcamentarias.recursoVinculo.id,
      credor : itemArrecadacoesExtraorcamentarias.receitaArrecadacao.credor.nome + " (" + (itemArrecadacoesExtraorcamentarias.receitaArrecadacao.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemArrecadacoesExtraorcamentarias.receitaArrecadacao.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
      organograma : "",
      historico : itemArrecadacoesExtraorcamentarias.receitaArrecadacao.arrecadacao.especificacao,
      origemExtra : false,
      tipo : itemArrecadacoesExtraorcamentarias.receitaArrecadacao.receitaExtraExercicio.receitaExtra.tipo,
      vlEntrada : vlEntrada,
      vlSaida : vlSaida
    ]
    
    chaveOrigem = itemArrecadacoesExtraorcamentarias.recursoVinculo.id
    mapaOrigens[chaveOrigem] = [ origemExtra: false ]
    
    chave = itemArrecadacoesExtraorcamentarias.receitaArrecadacao.id
    mapaArrecadacaoOrcamentaria[chave] = listaArrecadacaoOrcamentaria
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaArrecadacaoOrcamentaria){
    if(map.value.idRecursoVinculo != ""){
      map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    }
    if(((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true && (map.value.tipo == 'CONSIGNACAO' || map.value.tipo == 'DEPOSITO' || map.value.tipo == 'ARO' || map.value.tipo == 'OUTROS')) || (p_visao == 'entradas_saidas' && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0))){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value?.historico?:"",
        vlEntrada: map.value?.vlEntrada?:0.00,
        vlSaida: map.value?.vlSaida?:0.00
      ]
    }
  }
}
// FIM - arrecadacao orcamentaria

// anulacao arrecadacao orcamentaria
anulacaoArrecadacaoOrcamentaria = {
  imprimir 'anulacaoArrecadacaoOrcamentaria'
  
  mapaOrigens = [:];
  
  if(p_despesa_extra || p_nro_empenho || p_organograma){
    return
  }
  
  // Se filtrado apenas por Retenção (sem Receita extraorçamentária), não busca anulações de arrecadações
  if(p_retencao && !p_receita_extraorcamentaria){
    return
  }
  
  filtroArrecadacaosExtrasOrcamentarias = "receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.entidade.id = ${p_entidade} and receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data <= ${p_data_final}"
  
  if(p_visao == 'entradas_saidas'){
    filtroArrecadacaosExtrasOrcamentarias += " and receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.exercicio.ano = ${p_exercicio} and receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data >= ${p_data_inicial}"
  }else if(p_visao == 'origens_pagar'){
    filtroArrecadacaosExtrasOrcamentarias += " and receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data >= 1990-01-01"
  }
  
  
  if(idsReceitaExtraParam != []){
    filtroArrecadacaosExtrasOrcamentarias += " and receitaAnulacaoArrecadacao.receitaExtraExercicio.receitaExtra.id in (${idsReceitaExtraParam.join(',')})"
  }
  
  if(p_tipo_receita_extraorcamentaria != null){
    filtroArrecadacaosExtrasOrcamentarias += " and receitaAnulacaoArrecadacao.receitaExtraExercicio.receitaExtra.tipo in ('${p_tipo_receita_extraorcamentariaNulo.join("','")}')"
  }
  
  if(listaIdsRecursos != []){
    filtroArrecadacaosExtrasOrcamentarias += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
  }

  Dados.contabilidade.v1.recursos.receitas.anulacoes.arrecadacaosExtrasOrcamentarias.busca(criterio: filtroArrecadacaosExtrasOrcamentarias,campos: "receitaAnulacaoArrecadacao(receitaExtraExercicio(receitaExtra(id, tipo, descricao)), anulacaoArrecadacao(anulacao(exercicio(ano), data, entidade(id), motivo), arrecadacao(receitaExtra(tipo, id, descricao), data)), receitaArrecadacao(credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))))), recursoVinculo(recursoVinculoOrigem(id), id, valor, recurso(id, numero, descricao, superavitFinanceiro))").each{ itemArrecadacaosExtrasOrcamentarias ->
    if(itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.receitaExtraExercicio.receitaExtra.tipo == 'ARO' || itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.receitaExtraExercicio.receitaExtra.tipo == 'DEPOSITO' || itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.receitaExtraExercicio.receitaExtra.tipo == 'CONSIGNACAO' || itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.receitaExtraExercicio.receitaExtra.tipo == 'TRANSFERENCIA_FINANCEIRA' || itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.receitaExtraExercicio.receitaExtra.tipo == 'TRANSFERENCIA_DUODECIMO' || itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.receitaExtraExercicio.receitaExtra.tipo == 'OUTROS'){
      vlSaida = itemArrecadacaosExtrasOrcamentarias.recursoVinculo?.valor?:0.00
      vlEntrada = 0.0
    } else if(itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.receitaExtraExercicio.receitaExtra.tipo == 'PAGAMENTO_ANTECIPADO'){
      vlEntrada = itemArrecadacaosExtrasOrcamentarias.recursoVinculo?.valor?:0.00
      vlSaida = 0.0
    }
    
    if(p_credor && !(itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.receitaArrecadacao.credor.id.toInteger() in p_credor)){ // criar filtro
      return
    }
    
    listaAnlArrecadacaoOrcamentaria = [
      id : itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.receitaExtraExercicio.receitaExtra.id,
      idRecurso : itemArrecadacaosExtrasOrcamentarias.recursoVinculo.recurso.id,
      descricao : itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.receitaExtraExercicio.receitaExtra.descricao,
      data : itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data,
      movimento : "Anulação de arrecadação extraorçamentária",
      recurso : itemArrecadacaosExtrasOrcamentarias.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemArrecadacaosExtrasOrcamentarias.recursoVinculo.recurso.numero) + " - (SF) - " + itemArrecadacaosExtrasOrcamentarias.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemArrecadacaosExtrasOrcamentarias.recursoVinculo.recurso.numero) + " - " + itemArrecadacaosExtrasOrcamentarias.recursoVinculo.recurso.descricao,
      idRecursoVinculo : itemArrecadacaosExtrasOrcamentarias.recursoVinculo?.recursoVinculoOrigem?.id?:"",
      credor : itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.receitaArrecadacao.credor.nome + " (" + (itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.receitaArrecadacao.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.receitaArrecadacao.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
      organograma : "",
      historico : itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.motivo,
      origemExtra : false,
      tipo : itemArrecadacaosExtrasOrcamentarias.receitaAnulacaoArrecadacao.receitaExtraExercicio.receitaExtra.tipo,
      vlEntrada : vlEntrada,
      vlSaida : vlSaida
    ]
    
    chaveOrigem = itemArrecadacaosExtrasOrcamentarias.recursoVinculo.recursoVinculoOrigem.id
    mapaOrigens[chaveOrigem] = [ origemExtra: false ]
    
    chave = itemArrecadacaosExtrasOrcamentarias.id
    mapaAnlArrecadacaoOrcamentaria[chave] = listaAnlArrecadacaoOrcamentaria
    
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaAnlArrecadacaoOrcamentaria){
    if(map.value.idRecursoVinculo != ""){
      map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    }
    if(((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true && (map.value.tipo == 'CONSIGNACAO' || map.value.tipo == 'DEPOSITO' || map.value.tipo == 'ARO' || map.value.tipo == 'OUTROS')) || (p_visao == 'entradas_saidas' && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0))){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value?.historico?:"",
        vlEntrada: map.value?.vlEntrada?:0.00,
        vlSaida: map.value?.vlSaida?:0.00
      ]
    }
  }
}
// FIM - anulacao arrecadacao orcamentaria
/* ARRECADA??ES EXTRAOR?AMENT?RIAS (E ANULA??ES) - FIM */

/* DESCARTES - IN?CIO */
descarteOrigemExtra = {
  imprimir 'descarteOrigemExtra'
  
  if(p_organograma){
    return
  }
  
  mapaOrigens = [:];
  filtroDescarteOrigemExtra = "entidade.id = ${p_entidade} and data >= ${p_data_inicial} and data <= ${p_data_final} and receitaArrecadacaoExtra.receitaExtraExercicio.id is not null"
  
  if(p_visao == 'entradas_saidas'){
    filtroDescarteOrigemExtra +=  " and exercicio.ano = ${p_exercicio}"
  }
  
  
  if(p_receita_extraorcamentaria){
    filtroDescarteOrigemExtra += " and receitaArrecadacaoExtra.receitaExtraExercicio.id in (${p_receita_extraorcamentaria.join(',')})"
  }else if(p_tipo_receita_extraorcamentaria == null){
    filtroDescarteOrigemExtra += " and receitaArrecadacaoExtra.receitaExtraExercicio.id in (0)"
  }
  
  if(listaIdsRecursos != []){
    filtroDescarteOrigemExtra += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
  }
  
  if(p_despesa_extra){
    filtroDespesasExtras += " and ${p_despesa_extra.replaceAll("empenho", "despesaExtra.numeroCadastro")}"
  } 
    
  Dados.contabilidade.v1.descarteOrigemExtra.busca(criterio: filtroDescarteOrigemExtra,campos: "receitaArrecadacaoExtraOrigem(receitaExtraExercicio(id, receitaExtra(descricao, tipo, id)), credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)))), data, recursoVinculoOrigem(id), recursoVinculo(valor, recurso(id, numero, descricao, superavitFinanceiro))").each{ itemDescarteOrigemExtra ->
    
    if(p_credor && !(itemDescarteOrigemExtra.receitaArrecadacaoExtraOrigem.credor.id.toInteger() in p_credor)){ // criar filtro
      return
    }
    
    if(p_tipo_receita_extraorcamentaria != null && !(itemDescarteOrigemExtra.receitaArrecadacaoExtraOrigem.receitaExtraExercicio.receitaExtra.tipo in p_tipo_receita_extraorcamentariaNulo)){ // criar filtro
      return
    }
    
    listaDescarteOrigem = [
      id : itemDescarteOrigemExtra.receitaArrecadacaoExtraOrigem.receitaExtraExercicio.receitaExtra.id, 
      descricao : itemDescarteOrigemExtra.receitaArrecadacaoExtraOrigem.receitaExtraExercicio.receitaExtra.descricao, 
      data :  itemDescarteOrigemExtra.data,
      movimento : 'Descarte origem',
      recurso : itemDescarteOrigemExtra.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemDescarteOrigemExtra.recursoVinculo.recurso.numero) + " - (SF) - " + itemDescarteOrigemExtra.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemDescarteOrigemExtra.recursoVinculo.recurso.numero) + " - " + itemDescarteOrigemExtra.recursoVinculo.recurso.descricao,
      idRecurso :  itemDescarteOrigemExtra.recursoVinculo.recurso.id,
      credor : itemDescarteOrigemExtra.receitaArrecadacaoExtraOrigem.credor.nome + " (" + (itemDescarteOrigemExtra.receitaArrecadacaoExtraOrigem.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemDescarteOrigemExtra.receitaArrecadacaoExtraOrigem.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
      organograma : "",
      historico : 'Descarte de origem.',
      origemExtra : false,
      idRecursoVinculo : itemDescarteOrigemExtra.recursoVinculoOrigem?.id?:"",
      tipo : itemDescarteOrigemExtra.receitaArrecadacaoExtraOrigem.receitaExtraExercicio.receitaExtra.tipo,
      vlEntrada :  0.0,
      vlSaida : itemDescarteOrigemExtra.recursoVinculo?.valor?:0.0
    ]
    
    chaveOrigem = itemDescarteOrigemExtra.recursoVinculoOrigem.id
    mapaOrigens[chaveOrigem] = [ origemExtra: false ]
    
    chave = itemDescarteOrigemExtra.recursoVinculoOrigem.id
    mapaDescarteOrigem[chave] = listaDescarteOrigem
    
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaDescarteOrigem){
    if(map.value.idRecursoVinculo != ""){
      map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    }
    
    if(((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true || (map.value.tipo == 'CONSIGNACAO' || map.value.tipo == 'DEPOSITO' || map.value.tipo == 'ARO' || map.value.tipo == 'OUTROS')) || (p_visao == 'entradas_saidas' && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0))){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value?.historico?:"",
        vlEntrada: map.value?.vlEntrada?:0.00,
        vlSaida: map.value?.vlSaida?:0.00
      ]
    }
  }
}
/* DESCARTES - FIM */

/* DESPESAS EXTRAS (E ANULA??ES) DE ATIVOS E TRANSFER?NCIAS FINANCEIRAS - IN?CIO */
// despesa extra ativos transferencias
despesaExtraAtivosTransf = {
  if(p_visao == 'entradas_saidas'){
    imprimir 'despesaExtraAtivosTransf'
    listaDespesaExtraAtivosTransf = [];
    
    if(p_organograma){
      return
    }

    if(p_visao == 'entradas_saidas'){
      filtroClassificacoesDespesasExtras = "classificacaoDespesaExtra.receitaExtra.id is not null and ((classificacaoDespesaExtra.despesaExtra.baixa.data is not null and classificacaoDespesaExtra.despesaExtra.baixa.data >= $p_data_inicial and classificacaoDespesaExtra.despesaExtra.baixa.data <= $p_data_final) or (classificacaoDespesaExtra.despesaExtra.baixa.data is null and classificacaoDespesaExtra.despesaExtra.data >= $p_data_inicial and classificacaoDespesaExtra.despesaExtra.data <= $p_data_final)) and classificacaoDespesaExtra.despesaExtra.entidade.id = ${p_entidade} and classificacaoDespesaExtra.despesaExtra.paga = true and classificacaoDespesaExtra.receitaExtra.tipo in ('PAGAMENTO_ANTECIPADO', 'TRANSFERENCIA_FINANCEIRA', 'TRANSFERENCIA_DUODECIMO')"
    }else if(p_visao == 'origens_pagar'){
      filtroClassificacoesDespesasExtras = "classificacaoDespesaExtra.receitaExtra.id is not null and ((classificacaoDespesaExtra.despesaExtra.baixa.data is not null and classificacaoDespesaExtra.despesaExtra.baixa.data >= 1900-01-01 and classificacaoDespesaExtra.despesaExtra.baixa.data <= $p_data_final) or (classificacaoDespesaExtra.despesaExtra.baixa.data is null and classificacaoDespesaExtra.despesaExtra.data >= 1900-01-01 and classificacaoDespesaExtra.despesaExtra.data <= $p_data_final)) and classificacaoDespesaExtra.despesaExtra.entidade.id = ${p_entidade} and classificacaoDespesaExtra.despesaExtra.paga = true and classificacaoDespesaExtra.receitaExtra.tipo in ('PAGAMENTO_ANTECIPADO', 'TRANSFERENCIA_FINANCEIRA', 'TRANSFERENCIA_DUODECIMO')"
    }
    
    if(idsReceitaExtraParam != []){
      filtroClassificacoesDespesasExtras += " and classificacaoDespesaExtra.receitaExtra.id in (${idsReceitaExtraParam.join(',')})"
    }else if(p_tipo_receita_extraorcamentaria == null){
      filtroClassificacoesDespesasExtras += " and classificacaoDespesaExtra.receitaExtra.id in (0)"
    }
    
    if(p_tipo_receita_extraorcamentaria != null){
      filtroClassificacoesDespesasExtras += " and classificacaoDespesaExtra.receitaExtra.tipo in ('${p_tipo_receita_extraorcamentariaNulo.join("','")}')"
    }
    
    if(p_credor != null){ 
      filtroClassificacoesDespesasExtras += " and classificacaoDespesaExtra.despesaExtra.credor.id in (${p_credor.join("','")})"
    }
    
    if(listaIdsRecursos != []){
      filtroClassificacoesDespesasExtras += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
    }
    
    if(p_despesa_extra){
      filtroClassificacoesDespesasExtras += " and ${p_despesa_extra.replaceAll("empenho", "classificacaoDespesaExtra.despesaExtra.numeroCadastro")}"
    }

    Dados.contabilidade.v1.recursos.classificacoesDespesasExtras.busca(criterio: filtroClassificacoesDespesasExtras,campos: "classificacaoDespesaExtra(receitaExtra(id, descricao,tipo), despesaExtra(data, baixa(data), credor(id, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)), nome), numeroCadastro(numero), especificacao)), recursoVinculo(id, recurso(id, numero, descricao, superavitFinanceiro), valor)").each{ itemClassificacoesDespesasExtras ->
      
      if(itemClassificacoesDespesasExtras.classificacaoDespesaExtra.receitaExtra.tipo == 'PAGAMENTO_ANTECIPADO'){
        vlEntrada = itemClassificacoesDespesasExtras.recursoVinculo?.valor?:0.0
        vlSaida = 0.0
      }else{
        vlEntrada = 0.0
        vlSaida = itemClassificacoesDespesasExtras.recursoVinculo?.valor?:0.0
      }
      
      listaDespesaExtraAtivosTransf << [
        id : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.receitaExtra.id, 
        descricao : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.receitaExtra.descricao, 
        data :  itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.data,
        movimento : 'Despesa extra',
        recurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - (SF) - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao,
        idRecurso :  itemClassificacoesDespesasExtras.recursoVinculo.recurso.id,
        credor : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.nome + " (" + (itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
        organograma : "",
        historico : 'Despesa extra nº ' + itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero + '. ' + itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.especificacao,
        vlEntrada :  vlEntrada,
        vlSaida : vlSaida
      ]
      
    }
    
    for(list in listaDespesaExtraAtivosTransf){
      if(list.vlEntrada != 0.0 || list.vlSaida != 0.0){
        dados << [
          id: list.id?:"",
          idRecurso: list.idRecurso?:"",
          descricao: list.descricao?:"",
          data: list.data?:"",
          movimento: list.movimento?:"",
          recurso: list.recurso?:"",
          credor: list.credor?:"",
          organograma: list.organograma?:"",
          historico: list.historico?:"",
          vlEntrada: list.vlEntrada?:0.00,
          vlSaida: list.vlSaida?:0.00
        ]
      }
    }
  }
}
// FIM - despesa extra ativos transferencias

// anulacao despesa extra ativos transferencias
anulacaoDespesaExtraAtivosTransf = {
  imprimir 'anulacaoDespesaExtraAtivosTransf'
  if(p_visao == 'entradas_saidas'){
    
    if(p_organograma){
      return
    }
    
    listaFiltroRe = [];
    
    filtroDespesasExtras = "anulacao.data <= ${p_data_final} and anulacao.entidade.id = ${p_entidade}"
    
    if(p_visao == "entradas_saidas"){
      filtroDespesasExtras += " and anulacao.exercicio.ano = ${p_exercicio} and anulacao.data >= ${p_data_inicial} and despesaExtra.baixa.data <= ${p_data_final}"
    }else if(p_visao == "origens_pagar"){
      filtroDespesasExtras += " and anulacao.data >= 1900-01-01"
    }
    
    if(p_despesa_extra){
      filtroDespesasExtras += " and ${p_despesa_extra.replaceAll("empenho", "despesaExtra.numeroCadastro")}"
    }
    
    if(p_credor != null){
      filtroDespesasExtras += " and despesaExtra.credor.id in (${p_credor.join("','")})"
    }
    
    listaIdsDespesasExtras = Dados.contabilidade.v1.anulacoes.despesasExtras.busca(criterio: filtroDespesasExtras,campos: "anulacao(id)").collect{it.anulacao.id}?:[0]
    
    filtroRecursosClassificacaoAnulacaoDespesaExtra = "classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.id in (${listaIdsDespesasExtras.join(',')}) and classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.id is not null"
    
    if(idsReceitaExtraParam != []){
      filtroRecursosClassificacaoAnulacaoDespesaExtra += " and classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.id in (${idsReceitaExtraParam.join(',')})"
    }else if(p_tipo_receita_extraorcamentaria == null){
      filtroRecursosClassificacaoAnulacaoDespesaExtra += " and classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.id in (0)"
    }
    
    if(listaIdsRecursos != []){
      filtroRecursosClassificacaoAnulacaoDespesaExtra += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
    }
    
    Dados.contabilidade.v1.recursosClassificacaoAnulacaoDespesaExtra.busca(criterio: filtroRecursosClassificacaoAnulacaoDespesaExtra, campos: "classificacaoAnulacaoDespesaExtra(anulacaoDespesaExtra(anulacao(data, motivo), despesaExtra(exercicio(ano), numeroCadastro(numero), credor(id, nome, credorJuridica(pessoaJuridica(cnpj)), credorFisica(pessoaFisica(cpf)))), numeroCadastro(numero)), vinculoOrigem(receitaExtra(tipo, id, descricao)), id), recursoVinculo(recurso(numero, descricao, id, superavitFinanceiro), valor)").each{ itemRecursosClassificacaoAnulacaoDespesaExtra ->
      if(p_tipo_receita_extraorcamentaria != null && !(itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.tipo in p_tipo_receita_extraorcamentariaNulo)){ // criar filtro
        return
      }
      if(itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.tipo == 'PAGAMENTO_ANTECIPADO'){
        vlEntrada = 0.0
        vlSaida = itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.valor?:0.0
      }else{
        vlEntrada = itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.valor?:0.0
        vlSaida = 0.0
      }
      listaAnlDespesaExtraAtivosTransf << [
        id : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.id,
        descricao : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.descricao,
        data : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.data,
        movimento : 'Despesa Extra',
        idRecurso : itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.id,
        recurso : itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.numero) + " - (SF) - " + itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.numero) + " - " + itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.descricao,
        credor : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.nome + " (" + (itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
        organograma : "",
        historico : 'Anulação de despesa extra de nª ' + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.numeroCadastro.numero + " (Despesa extra nº " + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.numeroCadastro.numero + "/" + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.exercicio.ano + "). " + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.motivo,
        tipo : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.tipo,
        vlEntrada : vlEntrada,
        vlSaida : vlSaida
      ]

    }
    
    for(list in listaAnlDespesaExtraAtivosTransf){
      if((list.vlEntrada != 0.0 || list.vlSaida != 0.0) && (list.tipo == 'TRANSFERENCIA_FINANCEIRA' || list.tipo == 'TRANSFERENCIA_DUODECIMO' || list.tipo == 'PAGAMENTO_ANTECIPADO')){
        dados << [
          id: list.id?:"",
          idRecurso: list.idRecurso?:"",
          descricao: list.descricao?:"",
          data: list.data?:"",
          movimento: list.movimento?:"",
          recurso: list.recurso?:"",
          credor: list.credor?:"",
          organograma: list.organograma?:"",
          historico: list.historico,
          vlEntrada: list.vlEntrada,
          vlSaida: list.vlSaida?:0.0
        ]
      }
    }
  }
}
// FIM - anulacao despesa extra ativos transferencias
/* DESPESAS EXTRAS (E ANULA??ES) DE ATIVOS E TRANSFER?NCIAS FINANCEIRAS - FIM */

/* DESPESAS EXTRAS (E ANULA??ES) DE PASSIVOS (SEM ORIGENS) - IN?CIO */
// despesas extras de passivos (sem origens)
def despesasExtrasPassivosSemOrigens = {
  imprimir 'despesasExtrasPassivosSemOrigens'
  if(p_visao == 'entradas_saidas'){
    
    if(p_organograma){
      return
    }

    if(p_visao == 'entradas_saidas'){
      filtroArrecadacoesExtraorcamentarias =  "classificacaoDespesaExtra.despesaExtra.entidade.id = ${p_entidade} and ((classificacaoDespesaExtra.despesaExtra.baixa.data is not null and classificacaoDespesaExtra.despesaExtra.baixa.data >= $p_data_inicial and classificacaoDespesaExtra.despesaExtra.baixa.data <= $p_data_final) or (classificacaoDespesaExtra.despesaExtra.baixa.data is null and classificacaoDespesaExtra.despesaExtra.data >= $p_data_inicial and classificacaoDespesaExtra.despesaExtra.data <= $p_data_final)) and classificacaoDespesaExtra.despesaExtra.paga = true and classificacaoDespesaExtra.receitaExtra.id is not null and classificacaoDespesaExtra.receitaExtra.tipo in ('CONSIGNACAO', 'OUTROS', 'DEPOSITO', 'ARO')"
    }else if(p_visao == 'origens_pagar'){
      filtroArrecadacoesExtraorcamentarias = "classificacaoDespesaExtra.despesaExtra.entidade.id = ${p_entidade} and ((classificacaoDespesaExtra.despesaExtra.baixa.data is not null and classificacaoDespesaExtra.despesaExtra.baixa.data >= 1900-01-01 and classificacaoDespesaExtra.despesaExtra.baixa.data <= $p_data_final) or (classificacaoDespesaExtra.despesaExtra.baixa.data is null and classificacaoDespesaExtra.despesaExtra.data >= 1900-01-01 and classificacaoDespesaExtra.despesaExtra.data <= $p_data_final)) and classificacaoDespesaExtra.despesaExtra.paga = true and classificacaoDespesaExtra.receitaExtra.id is not null and classificacaoDespesaExtra.receitaExtra.tipo in ('CONSIGNACAO', 'OUTROS', 'DEPOSITO', 'ARO')"
    }
    
    if(p_tipo_receita_extraorcamentaria){
      filtroOrigensDespesaExtra += " and classificacaoDespesaExtra.receitaExtra.tipo in ('${p_tipo_receita_extraorcamentariaNulo.join("','")}')"
    }
    
    if(idsReceitaExtraParam != []){
      filtroOrigensDespesaExtra += " and classificacaoDespesaExtra.receitaExtra.id in (${idsReceitaExtraParam.join(',')})"
    }else if(p_tipo_receita_extraorcamentaria == null){
      filtroOrigensDespesaExtra += " and classificacaoDespesaExtra.receitaExtra.id in (0)"
    }
    
    if(p_credor != null){
      filtroOrigensDespesaExtra += " and classificacaoDespesaExtra.despesaExtra.credor.id in (${p_credor.join(',')})"
    }
    
    if(listaIdsRecursos != []){
      filtroOrigensDespesaExtra += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
    }
    
    if(p_despesa_extra){
      filtroOrigensDespesaExtra += " and ${p_despesa_extra.replaceAll("empenho", "classificacaoDespesaExtra.despesaExtra.numeroCadastro")}"
    }

    Dados.contabilidade.v1.recursos.classificacoesDespesasExtras.busca(criterio: filtroOrigensDespesaExtra, campos: "id, classificacaoDespesaExtra(receitaExtra(id, descricao), id, despesaExtra(baixa(data), data, credor(id, nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))), numeroCadastro(numero), especificacao)), recursoVinculo(recurso(id, numero, descricao, superavitFinanceiro), valor, id)").each{ itemClassificacoesDespesasExtras ->
      
      listaDespExtPassivosSemOrigens = [
        id : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.receitaExtra.id,
        descricao : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.receitaExtra.descricao,
        data : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.baixa.data?: itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.data,
        movimento : 'Despesa Extra',
        idRecurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.id,
        recurso : itemClassificacoesDespesasExtras.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - (SF) - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemClassificacoesDespesasExtras.recursoVinculo.recurso.numero) + " - " + itemClassificacoesDespesasExtras.recursoVinculo.recurso.descricao,
        credor : itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.nome + " (" + (itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
        organograma : "",
        historico : 'Despesa extra de nº ' + itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero + ". " + itemClassificacoesDespesasExtras.classificacaoDespesaExtra.despesaExtra.especificacao,
        vlEntrada : 0.0,
        vlSaida : itemClassificacoesDespesasExtras.recursoVinculo.valor?:0.0,
        existe : false
      ]
      
      chave = itemClassificacoesDespesasExtras.classificacaoDespesaExtra.id
      mapaDespExtPassivosSemOrigens[chave] = listaDespExtPassivosSemOrigens
    }
    
    listaNova = mapaDespExtPassivosSemOrigens.keySet()
    listaNova.removeAll("")
    listaNova.collate(100).each{ i ->
      Dados.contabilidade.v1.origensClassificacoesDespesasExtras.busca(criterio: "classificacaoDespesaExtra.id in (${i.join(',')})",campos: "classificacaoDespesaExtra(id)").each{ itemOrigensClassificacoesDespesasExtras ->
        chave = itemOrigensClassificacoesDespesasExtras.classificacaoDespesaExtra.id
        if(mapaDespExtPassivosSemOrigens[chave]){
          mapaDespExtPassivosSemOrigens[chave]["existe"] = true
        }
      }
    }
    
    for(map in mapaDespExtPassivosSemOrigens){
      if((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && map.value.existe == false){
        dados << [
          id: map.value?.id?:"",
          idRecurso: map.value?.idRecurso?:"",
          descricao: map.value?.descricao?:"",
          data: map.value?.data?:"",
          movimento: map.value?.movimento?:"",
          recurso: map.value?.recurso?:"",
          credor: map.value?.credor?:"",
          organograma: map.value?.organograma?:"",
          historico: map.value.historico,
          vlEntrada: map.value.vlEntrada,
          vlSaida: map.value.vlSaida?:0.0
        ]
      }
    }
  }
}
// FIM - despesas extras de passivos (sem origens)

// anulacao despesas extras de passivos (sem origens)
def anulacaoDespExtPassivosSemOrigens = {
  imprimir "anulacaoDespExtPassivosSemOrigens"
  if(p_visao == 'entradas_saidas'){
    
    if(p_organograma){
      return
    }
    
    filtroDespesasExtras = "anulacao.data <= ${p_data_final} and anulacao.entidade.id = ${p_entidade}"
    
    if(p_visao == 'entradas_saidas'){
      filtroDespesasExtras +=  " and anulacao.exercicio.ano = ${p_exercicio} and anulacao.data >= ${p_data_inicial} and despesaExtra.baixa.data <= ${p_data_final}"
    }else if(p_visao == 'origens_pagar'){
      filtroDespesasExtras += " and anulacao.data >= 1990-01-01"
    }
    
    if(p_despesa_extra){
      filtroDespesasExtras += " and ${p_despesa_extra.replaceAll("empenho", "despesaExtra.numeroCadastro")}"
    }
    
    listaIdsDespesasExtras = Dados.contabilidade.v1.anulacoes.despesasExtras.busca(criterio: filtroDespesasExtras,campos: "anulacao(id)").collect{it.anulacao.id}?:[0]
    
    filtroRecursosClassificacaoAnulacaoDespesaExtra = "classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.id in (${listaIdsDespesasExtras.join(',')}) and classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.id is not null"
    
    if(idsReceitaExtraParam != []){
      filtroRecursosClassificacaoAnulacaoDespesaExtra += " and classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.id in (${idsReceitaExtraParam.join(',')})"
    }else if(p_tipo_receita_extraorcamentaria == null){
      filtroRecursosClassificacaoAnulacaoDespesaExtra += " and classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.id in (0)"
    }
    
    if(listaIdsRecursos != []){
      filtroRecursosClassificacaoAnulacaoDespesaExtra += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
    }
    
    Dados.contabilidade.v1.recursosClassificacaoAnulacaoDespesaExtra.busca(criterio: filtroRecursosClassificacaoAnulacaoDespesaExtra, campos: "classificacaoAnulacaoDespesaExtra(anulacaoDespesaExtra(anulacao(data, motivo), despesaExtra(numeroCadastro(numero), exercicio(ano), credor(nome, credorJuridica(pessoaJuridica(cnpj)), credorFisica(pessoaFisica(cpf)))), numeroCadastro(numero)), vinculoOrigem(receitaExtra(id, descricao, tipo)), id), recursoVinculo(recurso(numero, descricao, id, superavitFinanceiro), valor)").each{ itemRecursosClassificacaoAnulacaoDespesaExtra ->
      
      if(p_credor && !(itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.id.toInteger() in p_credor)){ // criar filtro
        return
      }
      
      if(!(itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.tipo in p_tipo_receita_extraorcamentariaNulo)){ // criar filtro
        return
      }
      
      listaAnlDespesaExtraPassivo = [
        id : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.id,
        descricao : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.descricao,
        data : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.data,
        movimento : 'Despesa Extra',
        idRecurso : itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.id,
        recurso : itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.numero) + " - (SF) - " + itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.numero) + " - " + itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.recurso.descricao,
        credor : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.nome + " (" + (itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
        organograma : "",
        historico : 'Anulação de despesa extra de nº ' + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.numeroCadastro.numero + " (Despesa extra nº " + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.numeroCadastro.numero + "/" + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.exercicio.ano + "). " + itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.motivo,
        tipo : itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.tipo,
        vlEntrada : itemRecursosClassificacaoAnulacaoDespesaExtra.recursoVinculo.valor?:0.0,
        vlSaida : 0.0,
        existe : false
      ]
      
      chave = itemRecursosClassificacaoAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.id
      mapaAnlDespesaExtraPassivo[chave] = listaAnlDespesaExtraPassivo
    }
    
    listaNova = mapaAnlDespesaExtraPassivo.keySet()
    listaNova.removeAll("")
    listaNova.collate(100).each{ i ->
      Dados.contabilidade.v1.origemClassificacaoAnulacaoDespesaExtra.busca(criterio: "classificacaoAnulacaoDespesaExtra.id in (${i.join(',')})",campos: "classificacaoAnulacaoDespesaExtra(id)").each{ itemOrigensClassificacoesDespesasExtras ->
        chave = itemOrigensClassificacoesDespesasExtras.classificacaoAnulacaoDespesaExtra.id
        if(mapaAnlDespesaExtraPassivo[chave]){
          mapaAnlDespesaExtraPassivo[chave]["existe"] = true
        }
      }
    }
    
    for(map in mapaAnlDespesaExtraPassivo){
      if((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'entradas_saidas' && map.value.existe == false && (map.value.tipo == "CONSIGNACAO" || map.value.tipo == "OUTROS" || map.value.tipo == "DEPOSITO" || map.value.tipo == "ARO")){
        dados << [
          id: map.value?.id?:"",
          idRecurso: map.value?.idRecurso?:"",
          descricao: map.value?.descricao?:"",
          data: map.value?.data?:"",
          movimento: map.value?.movimento?:"",
          recurso: map.value?.recurso?:"",
          credor: map.value?.credor?:"",
          organograma: map.value?.organograma?:"",
          historico: map.value.historico,
          vlEntrada: map.value.vlEntrada,
          vlSaida: map.value.vlSaida?:0.0
        ]
      }
    }
  }
}
// FIM - anulacao despesas extras de passivos (sem origens)
/* DESPESAS EXTRAS (E ANULA??ES) DE PASSIVOS (SEM ORIGENS) - FIM */

// DESPESAS EXTRAS (E ANULAÇÕES) DE PASSIVOS (COM ORIGENS) - INÍCIO
def despesasExtrasDePassivosComOrigens = {//arrumar
  imprimir "despesasExtrasDePassivosComOrigens"
  mapaOrigens = [:];
  
  if(p_organograma){
    return
  }

  if(p_visao == 'entradas_saidas'){
    filtroClassificacaoDespesaExtra = "classificacaoDespesaExtra.despesaExtra.entidade.id = ${p_entidade} and ((classificacaoDespesaExtra.despesaExtra.baixa.data is not null and classificacaoDespesaExtra.despesaExtra.baixa.data >= $p_data_inicial and classificacaoDespesaExtra.despesaExtra.baixa.data <= $p_data_final) or (classificacaoDespesaExtra.despesaExtra.baixa.data is null and classificacaoDespesaExtra.despesaExtra.data >= $p_data_inicial and classificacaoDespesaExtra.despesaExtra.data <= $p_data_final)) and classificacaoDespesaExtra.receitaExtra.tipo in ('CONSIGNACAO', 'OUTROS', 'DEPOSITO', 'ARO')"
  }else if(p_visao == 'origens_pagar'){
    filtroClassificacaoDespesaExtra = "classificacaoDespesaExtra.despesaExtra.entidade.id = ${p_entidade} and ((classificacaoDespesaExtra.despesaExtra.baixa.data is not null and classificacaoDespesaExtra.despesaExtra.baixa.data >= 1900-01-01 and classificacaoDespesaExtra.despesaExtra.baixa.data <= $p_data_final) or (classificacaoDespesaExtra.despesaExtra.baixa.data is null and classificacaoDespesaExtra.despesaExtra.data >= 1900-01-01 and classificacaoDespesaExtra.despesaExtra.data <= $p_data_final)) and classificacaoDespesaExtra.receitaExtra.tipo in ('CONSIGNACAO', 'OUTROS', 'DEPOSITO', 'ARO')"
  }
  
  if(idsReceitaExtraParam != []){
    filtroClassificacaoDespesaExtra += " and classificacaoDespesaExtra.receitaExtra.id in (${idsReceitaExtraParam.join(',')})"
  }else if(p_tipo_receita_extraorcamentaria == null){
    filtroClassificacaoDespesaExtra += " and classificacaoDespesaExtra.receitaExtra.id in (0)"
  }
  
  if(p_tipo_receita_extraorcamentaria != null){
    filtroClassificacaoDespesaExtra += " and classificacaoDespesaExtra.receitaExtra.tipo in ('${p_tipo_receita_extraorcamentariaNulo.join("','")}')"
  }
  
  if(listaIdsRecursos != []){
    filtroClassificacaoDespesaExtra += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
  }
  
  if(p_credor != null){ 
    filtroClassificacaoDespesaExtra += " and classificacaoDespesaExtra.despesaExtra.credor.id in (${p_credor.join("','")})"
  }
  
  if(p_despesa_extra){
    filtroClassificacaoDespesaExtra += " and ${p_despesa_extra.replaceAll("empenho", "classificacaoDespesaExtra.despesaExtra.numeroCadastro")}"
  }
  
  camposClassificacaoDespesaExtra = "classificacaoDespesaExtra(receitaExtra(id, descricao), despesaExtra(baixa(data), data, credor(nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))), numeroCadastro(numero), especificacao)), recursoVinculo(recurso(numero, descricao, id, superavitFinanceiro), recursoVinculoOrigem(id), valor, id)" 

  Dados.contabilidade.v1.recursos.classificacoesDespesasExtras.busca(criterio: filtroClassificacaoDespesaExtra, campos: camposClassificacaoDespesaExtra).each{itemDespesaExtra ->
    
    lista = [
      id : itemDespesaExtra.classificacaoDespesaExtra.receitaExtra.id , 
      descricao : itemDespesaExtra.classificacaoDespesaExtra.receitaExtra.descricao, 
      data : itemDespesaExtra.classificacaoDespesaExtra.despesaExtra.baixa.data?: itemDespesaExtra.classificacaoDespesaExtra.despesaExtra.data,
      movimento : "Despesa Extra",
      recurso : itemDespesaExtra.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemDespesaExtra.recursoVinculo.recurso.numero) + " - " + itemDespesaExtra.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemDespesaExtra.recursoVinculo.recurso.numero) + " - " + itemDespesaExtra.recursoVinculo.recurso.descricao,
      idRecurso :  itemDespesaExtra.recursoVinculo.recurso.id,
      credor : itemDespesaExtra.classificacaoDespesaExtra.despesaExtra.credor.nome + " (" + (itemDespesaExtra.classificacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})', '$1.$2.$3-$4')?: itemDespesaExtra.classificacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj.replaceAll(/^([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([0-9]{2})$/,'$1.$2.$3/$4-$5')) + ")",
      organograma : "",
      historico : 'Despesa extra de nº ' + itemDespesaExtra.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero + ". " + itemDespesaExtra.classificacaoDespesaExtra.despesaExtra.especificacao,
      origemExtra : false,
      idRecursoVinculo : itemDespesaExtra.recursoVinculo.recursoVinculoOrigem.id,
      vlEntrada :  0.0,
      vlSaida : itemDespesaExtra.recursoVinculo.valor
    ]
    
    chave = itemDespesaExtra.recursoVinculo.id 
    mapaExtra[chave] = lista
    
    chaveOrigem = itemDespesaExtra.recursoVinculo.recursoVinculoOrigem.id
    mapaOrigens[chaveOrigem] = [ origemExtra: "" ]

  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)  
  
  for(map in mapaExtra){
    map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    if(((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true) || (p_visao == 'entradas_saidas' && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0))){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value?.historico?:"",
        vlEntrada: map.value?.vlEntrada?:0.00,
        vlSaida: map.value?.vlSaida?:0.00
      ]
    }
  }
}

def anulacaoDespesasExtrasDePassivosComOrigens = {
  imprimir "anulacaoDespesasExtrasDePassivosComOrigens"
  mapaOrigens = [:];
  
  if(p_organograma){
    return
  }
  
  filtroOrigemClassificacaoAnulacaoDespesaExtra = "classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.entidade.id = ${p_entidade} and classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.data >= ${p_data_inicial} and classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.data <= ${p_data_final} and classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.exercicio.ano = ${p_exercicio} and classificacaoAnulacaoDespesaExtra.receitaExtra.tipo in ('CONSIGNACAO', 'OUTROS', 'DEPOSITO', 'ARO')"
  
  if(idsReceitaExtraParam != []){
    filtroOrigemClassificacaoAnulacaoDespesaExtra += " and classificacaoAnulacaoDespesaExtra.receitaExtra.id in (${idsReceitaExtraParam.join(',')})"
  }else if(p_tipo_receita_extraorcamentaria == null){
    filtroOrigemClassificacaoAnulacaoDespesaExtra += " and classificacaoAnulacaoDespesaExtra.receitaExtra.id in (0)"
  }
  
  if(p_tipo_receita_extraorcamentaria){
    filtroOrigemClassificacaoAnulacaoDespesaExtra += " and classificacaoAnulacaoDespesaExtra.receitaExtra.tipo in ('${p_tipo_receita_extraorcamentariaNulo.join("','")}')"
  }
  
  if(listaIdsRecursos != []){
    filtroOrigemClassificacaoAnulacaoDespesaExtra += " and recursoVinculoOrigem.recurso.id in (${listaIdsRecursos.join(',')})"
  }

  camposOrigemClassificacaoAnulacaoDespesaExtra = "classificacaoAnulacaoDespesaExtra(vinculoOrigem(receitaExtra(id, descricao)), anulacaoDespesaExtra(anulacao(data, exercicio(ano), motivo), despesaExtra(id, credor(id, nome), numeroCadastro(numero)), numeroCadastro(numero))), recursoVinculo(recursoVinculoOrigem(id), recurso(id, numero, descricao, superavitFinanceiro), valor, id)" 
  Dados.contabilidade.v1.origemClassificacaoAnulacaoDespesaExtra.busca(criterio: filtroOrigemClassificacaoAnulacaoDespesaExtra, campos: camposOrigemClassificacaoAnulacaoDespesaExtra).each{itemAnulacaoDespesaExtra ->
    
    if(p_despesa_extra && !(idsDespesasExtrasParam[itemAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.id])){// criar filtro
      return
    }
    
    if(p_credor && !(itemAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.id.toInteger() in p_credor)){ // criar filtro
      return
    }
    
    lista = [
      id : itemAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.id, 
      descricao : itemAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.descricao, 
      data :  itemAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.data,
      movimento : "Anul. de despesa extra",
      recurso : itemAnulacaoDespesaExtra.recursoVinculo.recurso.superavitFinanceiro.equals(true)?utilitarios.formatarCampo(mascaraRecurso, itemAnulacaoDespesaExtra.recursoVinculo.recurso.numero) + " - (SF) - " + itemAnulacaoDespesaExtra.recursoVinculo.recurso.descricao : utilitarios.formatarCampo(mascaraRecurso, itemAnulacaoDespesaExtra.recursoVinculo.recurso.numero) + " - " + itemAnulacaoDespesaExtra.recursoVinculo.recurso.descricao,
      idRecurso :  itemAnulacaoDespesaExtra.recursoVinculo.recurso.id,
      credor : itemAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.nome ,
      organograma : "",
      historico : 'Anulação de despesa extra de nº ' + itemAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.numeroCadastro.numero + ' (Despesa extra nº ' + itemAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.numeroCadastro.numero + "/" + itemAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.exercicio.ano + '). '+itemAnulacaoDespesaExtra.classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.motivo,
      origemExtra : false,
      idRecursoVinculo : itemAnulacaoDespesaExtra.recursoVinculo.recursoVinculoOrigem.id,
      vlEntrada :  itemAnulacaoDespesaExtra.recursoVinculo.valor,
      vlSaida : 0.0
    ]
    
    chave = itemAnulacaoDespesaExtra.recursoVinculo.id 
    mapaAnulacaoExtra[chave] = lista
    
    chaveOrigem = itemAnulacaoDespesaExtra.recursoVinculo.recursoVinculoOrigem.id
    mapaOrigens[chaveOrigem] = [ origemExtra: "" ]
    
  }
  
  mapaOrigens = pegarOrigensExtra(mapaOrigens)
  
  for(map in mapaAnulacaoExtra){
    map['value']['origemExtra'] = mapaOrigens[map.value.idRecursoVinculo].origemExtra
    if(((map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0) && p_visao == 'origens_pagar' && map.value.origemExtra == true) || (p_visao == 'entradas_saidas' && (map.value.vlEntrada != 0.0 || map.value.vlSaida != 0.0))){
      dados << [
        id: map.value?.id?:"",
        idRecurso: map.value?.idRecurso?:"",
        descricao: map.value?.descricao?:"",
        data: map.value?.data?:"",
        movimento: map.value?.movimento?:"",
        recurso: map.value?.recurso?:"",
        credor: map.value?.credor?:"",
        organograma: map.value?.organograma?:"",
        historico: map.value?.historico?:"",
        vlEntrada: map.value?.vlEntrada?:0.00,
        vlSaida: map.value?.vlSaida?:0.00
      ]
    }
  }
}
// DESPESAS EXTRAS (E ANULAÇÕES) DE PASSIVOS (COM ORIGENS) - FIM

// Flags para evitar execução duplicada de funções quando múltiplos movimentos são selecionados
flagArrecadacaoExecutada = false
flagAnulacaoArrecadacaoExecutada = false

p_movimento.each{
  switch(it) {
    case "retencao":
      retencaoPagamento() 						//retencao| organograma    | credor    | empenho    | recursos
      retencaoLiquidacao() 						//retencao| organograma    | credor    | empenho    | recursos
      retencaoDespesaExtra() 						//retencao| sem organograma| credor    | desp. extra| recursos
    break;
    case "anulacao_retencao":
      retencaoAnulacaoLiquidacao()				//retencao| organograma    | credor    | empenho    | recursos
      retencaoAnulacaoPagamento() 				//retencao| organograma    | credor    | empenho    | recursos
      retencaoAnulacaoDespesaExtra()				//retencao| sem organograma| credor    | desp. extra| recursos
    break;
    case "arrecadacao_orcamentaria":
    case "arrecadacao_extraorcamentaria":
      if(!flagArrecadacaoExecutada){
        arrecadacaoOrcamentaria()				//receita | sem organograma| credor    | -----------| recursos
        flagArrecadacaoExecutada = true
      }
    break;
    case "anulacao_arrecadacao_orcamentaria":
    case "anulacao_arrecadacao_extraorcamentaria":
      if(!flagAnulacaoArrecadacaoExecutada){
        anulacaoArrecadacaoOrcamentaria() 		//receita | sem organograma| credor    | -----------| recursos
        flagAnulacaoArrecadacaoExecutada = true
      }
    break;
    case "despesa_extra":
      despesaExtraLiquidacao()  					//retencao| organograma    | credor    | empenho    | recursos
      despesaExtraPagamento()    					//retencao| organograma    | credor    | empenho    | recursos
      despesaExtraDespesaExtra()  				//retencao| sem organograma| credor    | desp. extra| recursos
      despesaExtraPassivo()                       //retencao| sem organograma| credor    | desp. extra| recursos
      despesaExtraAtivo()  						//retencao| sem organograma| credor    | desp. extra| recursos
      despesaExtraAtivosTransf() 					//receita | sem organograma| credor    | desp. extra| recursos
      despesasExtrasPassivosSemOrigens()  		//receita | sem organograma| credor    | desp. extra| recursos      
      despesasExtrasDePassivosComOrigens()      	//receita | sem organograma| credor    | desp. extra| recursos
    break;
    case "anulacao_despesa_extra":
      anulacaoDespesaExtraLiquidacao()  			//retencao| organograma    | credor    | empenho    | recursos
      anulacaoDespesaExtraPagamento()  			//retencao| organograma    | credor    | empenho    | recursos
      anulacaoDespesaExtraDespesaExtra()			//retencao| sem organograma| credor    | desp. extra| recursos
      anulacaoDespesaExtraPassivo()  				//retencao| sem organograma| credor    | desp. extra| recursos
      anulacaoDespesaExtraAtivo()  				//retencao| sem organograma| credor    | desp. extra| recursos
      anulacaoDespesaExtraAtivosTransf() 		    //receita | sem organograma| credor    | desp. extra| recursos
      anulacaoDespExtPassivosSemOrigens()         //receita | sem organograma| credor    | desp. extra| recursos
      anulacaoDespesasExtrasDePassivosComOrigens()//receita | sem organograma| credor    | desp. extra| recursos
    break;
    case "descarte_origem":
      descarteOrigemLiquidacao()  				//retencao| organograma    | credor    | empenho    | recursos
      descarteOrigemPagamento()  					//retencao| organograma    | credor    | empenho    | recursos
      descarteOrigemDespesaExtra()  				//retencao| sem organograma| credor    | desp. extra| recursos
      descarteOrigemAtivo()  						//retencao| sem organograma| sem credor| desp. extra| recursos
      descarteOrigemExtra()						//receita | sem organograma| credor    | desp. extra| recursos
    break;
  }
}

mapa = [:];
mapaSaldo = [:];

if(p_visao == 'entradas_saidas'){

  mapa = dados.groupBy{ it.id }

  mapa.keySet().collate(100).each{
    
    filtroSaldos = "entidade.id = ${p_entidade} and (retencaoExercicio.retencao.id in (${it.join(',')}) or receitaExtraExercicio.receitaExtra.id in (${it.join(',')}))"

    Dados.contabilidade.v1.saldosDisponibilidadeRecursos.busca(criterio: filtroSaldos, campos: "recurso(id), retencaoExercicio(retencao(id)), receitaExtraExercicio(receitaExtra(id)), saldoAnterior", parametros: ["dataInicial": p_data_inicial, "dataFinal": p_data_inicial]).each{ itemSaldos -> 
      
      chave = itemSaldos.retencaoExercicio?.retencao?.id?:itemSaldos.receitaExtraExercicio.receitaExtra.id
      
      if(mapaSaldo[chave]){
        mapaSaldo[chave] += itemSaldos.saldoAnterior?:0.0
      }else{
        mapaSaldo[chave] = itemSaldos.saldoAnterior?:0.0
      }
      
    }
    
  }
  
}

dados.each { i ->
  chaveSaldo = ""
  chaveSaldo = i.id
  
  aux = [
    id: i?.id?:"",
    entidadeNome: entidadeNome,
    valorAnterior: (p_nro_empenho || p_despesa_extra)?0.0:(mapaSaldo[chaveSaldo]?:0.0),
    descricao: i?.descricao?:"",
    data: i?.data?:"",
    movimento: i?.movimento?:"",
    recurso: i.recurso,
    credor: i?.credor?:"",
    organograma: i?.organograma?:"",
    historico: i?.historico?:"",
    vlEntrada: i?.vlEntrada?:0.00,
    vlSaida: i?.vlSaida?:0.00,
    agrupaRecurso: 'recurso' in p_agrupar_por?(i?.recurso?:""):null,
    agrupaData: 'data' in p_agrupar_por?(i?.data?:""):null,
    siaficIdentificacao: siaficIdentificacao,
    listaAssinaturas: listaAssinaturas
  ]
  
  imprimir JSON.escrever(aux)
  fonte.inserirLinha(aux)
}

imprimir dados.size()

return fonte;