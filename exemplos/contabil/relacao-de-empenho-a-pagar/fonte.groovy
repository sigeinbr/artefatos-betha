// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();
utilitarioCadastral = importar "bth.contabil.utilitarios.auxiliar.cadastral";

// FUNÇÔES INTERNAS DO SCRIPT
def ultimoDiaMes = { mes, ano ->
  mes = mes.toInteger();
  ano = ano.toInteger();
  return ultimoDia = (mes == 12 ? (Datas.data(ano,mes,31)) : (Datas.data(ano,(mes+1),1) - 1.dia) )
}

//DEFININDO A ESTRUTURA DA FONTE DINAMICA, ESSES CAMPOS IRÃO COMPOR AS FIELDS DO JRXML
esquema = [
  empenhoID: Esquema.caracter,
  entidadeId: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  tipoEmp: Esquema.caracter,
  numeroEmpenho: Esquema.inteiro,
  dataEmissao: Esquema.data,
  dataLiq: Esquema.data,
  tipoRecursoEmpenho: Esquema.caracter,
  recursoEmpenho: Esquema.caracter,
  nomeRecursoEmpenho: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  contaCredor: Esquema.caracter,
  valorTotalEmpenho: Esquema.numero,
  valorTotalRetido: Esquema.numero,
  valorTotalPagoEmpenho: Esquema.numero,
  saldoTotalEmpenho: Esquema.numero,
  anoResto: Esquema.caracter,
  anoEmpenho: Esquema.caracter,
  saldoTotalNaoProcessado: Esquema.numero,
  saldoTotalProcessado: Esquema.numero,
  totalLiquidadoEmpenho: Esquema.numero,
  totalLiquidadoProcessado: Esquema.numero,
  totalLiquidadoNaoProcessado: Esquema.numero,
  listaVencimentos: Esquema.objeto([ dataVencimento: Esquema.caracter,
                                    valorVencimento: Esquema.numero ]),
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter ])),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

consolidado        = parametros.consolidado?.selecionado?.valor;
entidade = parametros.entidades.valor?:nulo;
tipoData = parametros.tipoData.selecionado?.valor?:nulo;
dataInicial = parametros.dataInicial?.valor?:nulo; 
mesInicio = Integer.valueOf(dataInicial.format("MM"));
dataInicial = dataInicial.format("yyyy-MM-dd");
dataFinal = parametros.dataFinal?.valor?:nulo;
mesFinal = Integer.valueOf(dataFinal.format("MM"));
exercicioFinal = Datas.ano(dataFinal);
dataFinal = dataFinal.format("yyyy-MM-dd");
p_tipoRecurso      = parametros.p_tipoRecurso?.selecionado?.valor?:nulo;
p_categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:nulo;
p_nivelRecurso     = (parametros.p_nivelRecurso.valor != null) ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null
p_conteudoNivel    = parametros.p_conteudoNivel?.selecionados?.valor?:nulo
recurso = parametros.recurso.valor?:nulo;
credor = parametros.credor.valor?:nulo;
saldorecurso  = parametros.saldorecurso.selecionado.valor?:nulo;
exibirContaCredor  = parametros.exibirContaCredor.selecionado.valor?:"N";
colunas  = parametros.colunas.selecionado.valor?:nulo;
natureza = parametros.natureza?.selecionados.valor?:nulo;
p_agruparPor = parametros.p_agruparPor?.selecionado?.valor?:nulo;
ordenarPor = parametros.ordenarPor?.selecionado?.valor?:nulo;
p_numeroDespesa = parametros.p_numeroDespesa?.valor?:nulo;
// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;

// Suspender
if(p_conteudoNivel != null && p_nivelRecurso == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!")
}
if(recurso != null && p_conteudoNivel != null){ // quando tiver filtro por recurso e por nível deve 
  suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_nivelRecurso != null && p_conteudoNivel == null){
  suspender("\n[ERRO] - É necessário informar um conteúdo válido para o nível do recurso escolhido!")
}

if(ordenarPor == 'dt_liq' && colunas == 'EMPENHADO'){
  suspender("\n[ERRO] - Para ordenar por data de liquidação, o valor a ser exibido deve ser 'Liquidado'")
}


// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)


// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioFinal);
configuracoesOrcamentariasAux = utilitarios.configuracoesCloud(exercicioFinal - 1);

hasTrocaConfiguracao = false;
if(configuracoesOrcamentarias.find{ item -> item.configuracao == "RECURSO" }.id != configuracoesOrcamentariasAux.find{ item -> item.configuracao == "RECURSO" }.id) { hasTrocaConfiguracao = true }

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idRecurso = hasTrocaConfiguracao ? configuracoesOrcamentarias.find{ item -> item.configuracao == "RECURSO" } : configuracoesOrcamentariasAux.find{ item -> item.configuracao == "RECURSO" };
  
  // pegando as formatações das mascaras de configurações do sistema
  mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);

//? @CON-131395: Criada buscas cadastrais, a fim de otimizar a consulta nas fontes de consolidação
def mapRecursos = utilitarioCadastral.getRecursos();


//? @CON-131395: Realizando tratamento da lista entidade para uso no acesso a fonte de movimentação dos empenhos
def mapEntidades = [:];
def listaEntidade = [];

fonteEntidades = Dados.suite.licenciamento.v1.entidades
criterioEntidades = "";
if(consolidado == "N" && entidade != nulo){
  criterioEntidades = "id in ($entidade)"
}else{
  criterioEntidades = "id > 0 ";
}

percorrer(fonteEntidades.busca(campos: "id, nome", criterio: criterioEntidades)){ e ->
  listaEntidade << e.id
  mapEntidades[e.id] = [ nome: e.nome ]
}

if(listaEntidade != nulo) {
  if(String.valueOf(listaEntidade.getClass()) == "class java.util.ArrayList"){
    entidade = listaEntidade.join(",");
  }else{
    entidade = listaEntidade;
    listaEntidade = listaEntidade.dividir(~/,/);
  }
}


//FONTE CONTAS CREDORES
fonteContasBancariasCredores = Dados.contabilidade.v1.contasBancariasCredores;
filtroContaCredor = "padrao = true"
camposContaCredor = "credor(id), conta(numero, digito, agencia(numeroAgencia, digitoAgencia), banco(nome))"
dadosContaCredor = fonteContasBancariasCredores.busca(criterio: filtroContaCredor, campos: camposContaCredor)
mapaContasCredor = [:];

for(it in dadosContaCredor) {
  mapaContasCredor[it.credor.id] = [
    "digAgencia" : it?.conta?.agencia?.digitoAgencia?:"",
    "nroAgencia" : it?.conta?.agencia?.numeroAgencia?:"",
    "digConta" : it?.conta?.digito?:"",
    "nroConta" : it?.conta?.numero?:"",
    "banco" : it?.conta?.banco?.nome?:""
  ]
}

listaRecursos = [];

if(recurso){
  recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("'").replaceAll(",","','");
  
  fonteRecursos = Dados.contabilidade.v1.recursos;
  filtroRecursos = "numero in ('$recurso')"
  
  dadosRecursos = fonteRecursos.busca(criterio: filtroRecursos,campos: "id")
  
  percorrer(dadosRecursos) { itemRecursos ->
    listaRecursos << itemRecursos.id
  }
}


mapaMovEmp = [:];
listaIdsEmpenho = [];

//? FONTE PAGAMENTOS VINCULOS LIQUIDACOES
fonteMovEmpenhos = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
camposMovEmpenhos = "tipoRegistro, dataMovimentacao, exercicio.ano, entidade.id, anoOrigemRestosPagar, "
camposMovEmpenhos += "empenho(id,data,identificador), empenho.exercicio.ano, empenho.numeroCadastro.numero, empenho.credor(id,nome), empenho.divida.credor(id,nome), empenho.diaria.credor(id,nome), "
camposMovEmpenhos += "empenho.recursoVinculoDetalhamento.recurso.id, empenho.recursoVinculo.recurso.id, recursoEmpenho.id, "
camposMovEmpenhos += "empenho(contaBancariaCredor(id(contaId), conta(banco(nome), numero, digito, agencia(numeroAgencia,digitoAgencia)))), "
camposMovEmpenhos += "valorEmpenhadoBruto,valorEmpenhadoAnulado,valorLiquidadoBruto,valorLiquidadoAnulado,valorBaixadoBruto,valorBaixadoAnulado,valorRetidoBruto,valorRetidoAnulado,valorInscritoRestosPagarNaoProcessados,valorInscritoRestosPagarProcessados,valorInscritoRestosPagarNaoProcessadosEmLiquidacao,valorCanceladoRestosPagarNaoProcessados,valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,valorCanceladoRestosPagarProcessados,valorPagoRestosPagarNaoProcessados,valorPagoAnuladoRestosPagarNaoProcessados,valorPagoRestosPagarProcessados,valorPagoAnuladoRestosPagarProcessados,valorSubempenhadoAnulado"

criterioMovEmpenhos = "exercicio.ano = $exercicioFinal";

if(natureza) {
  criterioMovEmpenhos += " and (";
  index = 0
  for(item in natureza) {
    nat = item.replace("?", "_")
    if(index == 0){
      criterioMovEmpenhos += "empenho.naturezaDespesa.numero like '$nat%'";
    } else {
      criterioMovEmpenhos +=" or empenho.naturezaDespesa.numero like '$nat%'";
    }
    index++
      }
  criterioMovEmpenhos += ")";
}

// ADICIONA FILTRO PELO TIPO DO RECURSO
if(p_tipoRecurso == "ORDINARIO"){
  criterioMovEmpenhos += " and recurso.tipo = 'ORDINARIO'";
  if(hasTrocaConfiguracao) { criterioMovEmpenhos = criterioMovEmpenhos.replaceAll("recurso.tipo = 'ORDINARIO'","(recurso.tipo = 'ORDINARIO' or recursoEmpenho.tipo = 'ORDINARIO')") }
}else if(p_tipoRecurso == "VINCULADO"){
  criterioMovEmpenhos += " and recurso.tipo = 'VINCULADO'";
  if(hasTrocaConfiguracao) { criterioMovEmpenhos = criterioMovEmpenhos.replaceAll("recurso.tipo = 'VINCULADO'","(recurso.tipo = 'VINCULADO' or recursoEmpenho.tipo = 'VINCULADO')") }
}

// Adiciona filtro pela categoria do recurso
if(p_categoriaRecurso == 'PRINCIPAL'){
  criterioMovEmpenhos += " and recurso.superavitFinanceiro = false"
  if(hasTrocaConfiguracao) { criterioMovEmpenhos = criterioMovEmpenhos.replaceAll("recurso.superavitFinanceiro = false","(recurso.superavitFinanceiro = false or recursoEmpenho.superavitFinanceiro = false)") }
}else if(p_categoriaRecurso == 'SUPERAVIT'){
  criterioMovEmpenhos += " and recurso.superavitFinanceiro = true"
  if(hasTrocaConfiguracao) { criterioMovEmpenhos = criterioMovEmpenhos.replaceAll("recurso.superavitFinanceiro = true","(recurso.superavitFinanceiro = true or recursoEmpenho.superavitFinanceiro = true)") }
}

// Adiciona filtro pelo conteúdo do nível do recurso
def filtroList = []
def idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)",criterio : "exercicio.ano = $exercicioFinal", primeiro : true)?.configRecurso?.id?:null
def niveisRecurso = []
if(p_conteudoNivel != null){
  if(idConfigRecurso == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso válida!")
  }
  niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracao.id = $idConfigRecurso"
  ).collect{it}.sort{it.nivel}
  for(it in p_conteudoNivel){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  
  def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivelRecurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivelRecurso}.digitos.sum() : 0
  
  def nvRecurso = niveisRecurso.find{it.nivel == p_nivelRecurso}
  for(it in p_conteudoNivel){
    def aux = nvRecurso.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    
    filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
  criterioMovEmpenhos += " and ((${filtroList.collect{"recurso.${it}"}.join(' or ')}) or (${filtroList.collect{"empenho.recursoDetalhamento.${it}"}.join(' or ')}))"
  
  if(hasTrocaConfiguracao) { criterioMovEmpenhos = criterioMovEmpenhos.replaceAll(" and ((${filtroList.collect{"recurso.${it}"}.join(' or ')}) or (${filtroList.collect{"empenho.recursoDetalhamento.${it}"}.join(' or ')}))"," and  (${filtroList.collect{"recurso.${it}"}.join(' or ')} or ${filtroList.collect{"recursoEmpenho.${it}"}.join(' or ')} or ${filtroList.collect{"empenho.recursoDetalhamento.${it}"}.join(' or ')})") }
}

if(recurso){
  if(hasTrocaConfiguracao) {
    criterioMovEmpenhos += " and (recurso.id in (${listaRecursos.join(',')}) or empenho.recursoDetalhamento.id in (${listaRecursos.join(',')}) or recursoEmpenho.id in (${listaRecursos.join(',')}))" 
  }else {
    criterioMovEmpenhos += " and (recurso.id in (${listaRecursos.join(',')}) or empenho.recursoDetalhamento.id in (${listaRecursos.join(',')}))"
  }
}

def listCredor = []
if(credor){
  for(i in credor.dividir(~/,/)) listCredor << Integer.valueOf(i) ;
  criterioMovEmpenhos += " and credor.id in (${listCredor.join(',')})"
}

if(p_numeroDespesa){
  criterioMovEmpenhos += " and despesa.numero = $p_numeroDespesa"
}


//@CON-139335: dtFinalStr é usado para filtrar pagamentos após o período (modo EMISSAO retorna todos os movimentos do empenho).
def dtFinalStr = dataFinal.toString()

for(ent in listaEntidade) {
  
  for(mes in mesInicio..mesFinal) {
    
    dtInicial = (mes == mesInicio) ? "$dataInicial" : "$exercicioFinal-${String.format("%02d",mes)}-01"
    dtFinal = (mes == mesFinal) ? "$dataFinal" : ultimoDiaMes(mes,exercicioFinal).format('yyyy-MM-dd')
    
    criterioMovEmpenhosEntidadePeriodo = criterioMovEmpenhos.concat(" and entidade.id = ${ent}")
    
    if(tipoData == "MOVIMENTACAO") {
      criterioMovEmpenhosEntidadePeriodo += " and (dataMovimentacao >= $dtInicial and dataMovimentacao <= $dtFinal)";
    }else{
      criterioMovEmpenhosEntidadePeriodo += " and (empenho.data >= $dtInicial and empenho.data <= $dtFinal)";
    }
    
    dadosMovEmpenhos = fonteMovEmpenhos.busca(campos: camposMovEmpenhos,
                                              criterio: criterioMovEmpenhosEntidadePeriodo)
    
    for(empenhosMov in dadosMovEmpenhos.sort{ it.dataMovimentacao }) {
      
      empenhoID = empenhosMov.empenho.id;
      entidadeId = empenhosMov.entidade.id;
      entidadeNome = mapEntidades[empenhosMov.entidade.id].nome;
      tipoEmp = empenhosMov.tipoRegistro;
      anoEmpenho = empenhosMov.empenho.exercicio.ano;
      anoResto = empenhosMov.anoOrigemRestosPagar;
      numeroEmpenho = empenhosMov.empenho.numeroCadastro.numero;
      dataEmissao = empenhosMov.empenho.data;
      dataMov = empenhosMov.dataMovimentacao;
      dataLiq = empenhosMov.valorLiquidadoBruto > 0 ? empenhosMov.dataMovimentacao : null
      nomeRecursoEmpenho = (mapRecursos[empenhosMov.empenho.recursoVinculoDetalhamento.recurso.id]?.descricao?: (mapRecursos[empenhosMov.empenho.recursoVinculo.recurso.id]?.descricao?:""));
      tipoRecursoEmpenho = getTipoRecurso(mapRecursos[empenhosMov.empenho.recursoVinculoDetalhamento.recurso.id]?.tipo?: (mapRecursos[empenhosMov.empenho.recursoVinculo.recurso.id]?.tipo?:""));
      recursoEmpenho = ((hasTrocaConfiguracao && mapRecursos[empenhosMov.recursoEmpenho.id]) ? utilitarios.formatarCampo(mascaraRecurso, mapRecursos[empenhosMov.empenho.recursoVinculoDetalhamento.recurso.id]?.numero ?: mapRecursos[empenhosMov.recursoEmpenho.id]?.numero?:"") : utilitarios.formatarCampo(mascaraRecurso, mapRecursos[empenhosMov.empenho.recursoVinculoDetalhamento.recurso.id]?.numero ?: mapRecursos[empenhosMov.empenho.recursoVinculo.recurso.id]?.numero?:""));
      if(recursoEmpenho == ""){recursoEmpenho = "Recurso Não Vinculado"}
      vlAnlSubEmpenhoCancResto = (empenhosMov.tipoRegistro == "RESTO") ? empenhosMov.valorSubempenhadoAnulado : 0.00 
      //@CON-56322: Ajustado o cálculo do valor retido, para que não seja considerado em duplicidade
      vlRetidoBruto = (empenhosMov.tipoRegistro != "RESTO") ? empenhosMov.valorRetidoBruto : 0.00
      //@DE-11610: Ajustado o cálculo do valor de anulação de retenção para que não some o valor quando for anulada
      vlRetidoAnulado = (empenhosMov.tipoRegistro != "RESTO") ? empenhosMov.valorRetidoAnulado : 0.00
      
      //IDENTIFICA NOME DO CREDOR
      if(empenhosMov.empenho.identificador in ["CREDOR","PRECATORIO","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
        idCredor = empenhosMov.empenho.credor.id;
        nomeCredor = empenhosMov.empenho.credor.nome;
      }else{
        if(empenhosMov.empenho.identificador in ["DIARIA"]){
          idCredor = empenhosMov.empenho.diaria.credor.id;
          nomeCredor = empenhosMov.empenho.diaria.credor.nome;
        }else{
          if(empenhosMov.empenho.identificador in ["DIVIDA"]){
            idCredor = empenhosMov.empenho.divida.credor.id;
            nomeCredor = empenhosMov.empenho.divida.credor.nome;
          }
        }
      }
      
      if(!idCredor) {
        idCredor = empenhosMov.empenho.credor.id;
        nomeCredor = empenhosMov.empenho.credor.nome;
      }
      
      idCredor = Long.valueOf(idCredor.toString())
      
      listaIdsEmpenho << empenhoID;
      //IDENTIFICA CONTA BANCARIA DO CREDOR
      contaCredor = ""
      if(exibirContaCredor == "S"){
        idConta = empenhosMov.empenho.contaBancariaCredor?.id?.contaId?:nulo;
        digAgencia = empenhosMov.empenho.contaBancariaCredor?.conta?.agencia?.digitoAgencia?:"";
        nroAgencia = empenhosMov.empenho.contaBancariaCredor?.conta?.agencia?.numeroAgencia?:"";
        digConta = empenhosMov.empenho.contaBancariaCredor?.conta?.digito?:"";
        nroConta = empenhosMov.empenho.contaBancariaCredor?.conta?.numero?:"";
        banco = empenhosMov.empenho.contaBancariaCredor?.conta?.banco?.nome?:"";
        
        if(!idConta){
          //buscar conta padrao do credor caso não encontre no empenho 
          digAgencia = mapaContasCredor[idCredor]?.digAgencia?:"";
          nroAgencia = mapaContasCredor[idCredor]?.nroAgencia?:"";
          digConta = mapaContasCredor[idCredor]?.digConta?:"";
          nroConta = mapaContasCredor[idCredor]?.nroConta?:"";
          banco = mapaContasCredor[idCredor]?.banco?:"";
        }
        contaCredor = banco +" "+ nroAgencia + (digAgencia?("-"+ digAgencia):"") +" "+ nroConta + (digConta?("-"+ digConta):"")
      }
      
      chaveMapaMovEmp = [empenhoID: empenhoID];
      
      //@CON-139335: baixadoBrutoAteData conta apenas pagamentos com dataMovimentacao <= dataFinal (período do relatório).
      // Necessário para o modo EMISSAO, onde a query retorna todos os movimentos do empenho (incluindo pagamentos futuros).
      def movDateStr = empenhosMov.dataMovimentacao?.format("yyyy-MM-dd") ?: "9999-99-99"
      def vlBaixadoBrutoAteData   = movDateStr <= dtFinalStr ? empenhosMov.valorBaixadoBruto   : 0.00
      def vlBaixadoAnuladoAteData = movDateStr <= dtFinalStr ? empenhosMov.valorBaixadoAnulado : 0.00
      
      if(mapaMovEmp[chaveMapaMovEmp]){
        mapaMovEmp[chaveMapaMovEmp] << [
          empenhadoBruto: mapaMovEmp[chaveMapaMovEmp].empenhadoBruto + empenhosMov.valorEmpenhadoBruto,
          empenhadoAnulado: mapaMovEmp[chaveMapaMovEmp].empenhadoAnulado + empenhosMov.valorEmpenhadoAnulado,
          retidoBruto: mapaMovEmp[chaveMapaMovEmp].retidoBruto + vlRetidoBruto,
          retidoAnulado: mapaMovEmp[chaveMapaMovEmp].retidoAnulado + vlRetidoAnulado,
          liquidadoBruto: mapaMovEmp[chaveMapaMovEmp].liquidadoBruto + empenhosMov.valorLiquidadoBruto,
          liquidadoAnulado: mapaMovEmp[chaveMapaMovEmp].liquidadoAnulado + empenhosMov.valorLiquidadoAnulado,
          baixadoBruto: mapaMovEmp[chaveMapaMovEmp].baixadoBruto + empenhosMov.valorBaixadoBruto,
          baixadoAnulado: mapaMovEmp[chaveMapaMovEmp].baixadoAnulado + empenhosMov.valorBaixadoAnulado,
          baixadoBrutoAteData: mapaMovEmp[chaveMapaMovEmp].baixadoBrutoAteData + vlBaixadoBrutoAteData,
          baixadoAnuladoAteData: mapaMovEmp[chaveMapaMovEmp].baixadoAnuladoAteData + vlBaixadoAnuladoAteData,
          inscritoRestosPagarNaoProcessados: mapaMovEmp[chaveMapaMovEmp].inscritoRestosPagarNaoProcessados + empenhosMov.valorInscritoRestosPagarNaoProcessados, 
          inscritoRestosPagarNaoProcessadosEmLiquidacao: mapaMovEmp[chaveMapaMovEmp].inscritoRestosPagarNaoProcessadosEmLiquidacao + empenhosMov.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,
          canceladoRestosPagarNaoProcessados: mapaMovEmp[chaveMapaMovEmp].canceladoRestosPagarNaoProcessados + empenhosMov.valorCanceladoRestosPagarNaoProcessados + vlAnlSubEmpenhoCancResto,
          canceladoRestosPagarNaoProcessadosEmLiquidacao: mapaMovEmp[chaveMapaMovEmp].canceladoRestosPagarNaoProcessadosEmLiquidacao + empenhosMov.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,
          pagoRestosPagarNaoProcessados: mapaMovEmp[chaveMapaMovEmp].pagoRestosPagarNaoProcessados + empenhosMov.valorPagoRestosPagarNaoProcessados,
          pagoAnuladoRestosPagarNaoProcessados: mapaMovEmp[chaveMapaMovEmp].pagoAnuladoRestosPagarNaoProcessados + empenhosMov.valorPagoAnuladoRestosPagarNaoProcessados,
          inscritoRestosPagarProcessados: mapaMovEmp[chaveMapaMovEmp].inscritoRestosPagarProcessados + empenhosMov.valorInscritoRestosPagarProcessados,
          canceladoRestosPagarProcessados: mapaMovEmp[chaveMapaMovEmp].canceladoRestosPagarProcessados + empenhosMov.valorCanceladoRestosPagarProcessados,
          pagoRestosPagarProcessados: mapaMovEmp[chaveMapaMovEmp].pagoRestosPagarProcessados + empenhosMov.valorPagoRestosPagarProcessados,
          pagoAnuladoRestosPagarProcessados: mapaMovEmp[chaveMapaMovEmp].pagoAnuladoRestosPagarProcessados + empenhosMov.valorPagoAnuladoRestosPagarProcessados,
        ];
        
        if(dataLiq){
          mapaMovEmp[chaveMapaMovEmp].dataLiq = dataLiq
        }
      }else{
        mapaMovEmp[chaveMapaMovEmp] = [
          empenhoID: empenhoID,
          entidadeId: entidadeId,
          entidadeNome: entidadeNome,
          tipoEmp: tipoEmp,
          numeroEmpenho: numeroEmpenho,
          anoResto: anoResto,
          anoEmpenho: anoEmpenho,
          dataEmissao: dataEmissao,
          dataLiq: dataLiq,
          recursoEmpenho: recursoEmpenho,
          nomeRecursoEmpenho: nomeRecursoEmpenho,
          tipoRecursoEmpenho: tipoRecursoEmpenho,
          nomeCredor:nomeCredor,
          contaCredor: contaCredor,
          idCredor: idCredor,
          empenhadoBruto: empenhosMov.valorEmpenhadoBruto,
          empenhadoAnulado: empenhosMov.valorEmpenhadoAnulado,
          retidoBruto: vlRetidoBruto,
          retidoAnulado: vlRetidoAnulado,
          liquidadoBruto: empenhosMov.valorLiquidadoBruto,
          liquidadoAnulado: empenhosMov.valorLiquidadoAnulado,
          baixadoBruto: empenhosMov.valorBaixadoBruto,
          baixadoAnulado: empenhosMov.valorBaixadoAnulado,
          baixadoBrutoAteData: vlBaixadoBrutoAteData,
          baixadoAnuladoAteData: vlBaixadoAnuladoAteData,
          //Restos
          inscritoRestosPagarNaoProcessados: empenhosMov.valorInscritoRestosPagarNaoProcessados,
          inscritoRestosPagarNaoProcessadosEmLiquidacao: empenhosMov.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,
          canceladoRestosPagarNaoProcessados: (empenhosMov.valorCanceladoRestosPagarNaoProcessados + vlAnlSubEmpenhoCancResto),
          canceladoRestosPagarNaoProcessadosEmLiquidacao: empenhosMov.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,
          pagoRestosPagarNaoProcessados: empenhosMov.valorPagoRestosPagarNaoProcessados,
          pagoAnuladoRestosPagarNaoProcessados: empenhosMov.valorPagoAnuladoRestosPagarNaoProcessados,
          inscritoRestosPagarProcessados: empenhosMov.valorInscritoRestosPagarProcessados,
          canceladoRestosPagarProcessados: empenhosMov.valorCanceladoRestosPagarProcessados,
          pagoRestosPagarProcessados: empenhosMov.valorPagoRestosPagarProcessados,
          pagoAnuladoRestosPagarProcessados: empenhosMov.valorPagoAnuladoRestosPagarProcessados,
          listaVencimentos : []
        ]
      }
      
    } //fim percorrer fonte Mov Empenhos
    
  }
  
}


def getTipoRecurso(tipoRecurso){
  tipo = ''
  if(tipoRecurso.equals('VINCULADO')){
    tipo = 'Vinculado'
  }else{
    tipo = 'Ordinário'
  }
  retornar tipo
}


/* BUSCANDO VENCIMENTOS */

if(!listaIdsEmpenho.isEmpty()) {
  
  listaIdsEmpenho = listaIdsEmpenho.unique();
  
  for(ids in listaIdsEmpenho.collate(500)){
    idsEmpenhos = ids.join(",") // ids dos empenhos que serão utilizados em nosso relatório;
    fonteVencimentos = Dados.contabilidade.v1.vencimentos;
    camposVencimentos = "valor, vencimento.data, vencimento.valor, empenho.id, vinculoOrigem.empenho.id, vinculoOrigem.empenho.numeroCadastro.numero";
    criteriosVencimentos = "empenho.id in ($idsEmpenhos)";
    
    dadosVencimentos = fonteVencimentos.busca(campos:camposVencimentos,
                                              criterio:criteriosVencimentos);
    
    for(vencimentos in dadosVencimentos){
      
      def empenhoID = vencimentos.empenho.id
      def chave = [ empenhoID: empenhoID ];
      
      if(mapaMovEmp[chave]){
        
        def dtVencimento = Datas.formatar(vencimentos.vencimento.data, 'dd/MM/yyyy');
        def vlVencimento = Numeros.arredonda(vencimentos.vencimento.valor, 2);
        
        def listVencimentos = mapaMovEmp[chave].listaVencimentos;
        listVencimentos << [ dataVencimento: dtVencimento,
                            valorVencimento: vlVencimento]
        mapaMovEmp[chave] << [ listaVencimentos: listVencimentos ]
        
      }
      
    }
  }
}
/* FIM DA BUSCA DOS VENCIMENTOS */


// lista auxiliar para verificar os ids de credores do parametro
parametrosCredores = [];
se(credor){
  credor = credor.dividir(~/,/)
  percorrer(credor){
    parametrosCredores << Integer.valueOf(item)
  }
}

def criterioOrdenacao = { o1, o2 ->
  
  // Comparação inicial pela entidade
  def comparacaoEntidade = o1.entidadeId <=> o2.entidadeId
  
  // Comparação com base no critério de ordenação
  def comparacaoOrdenar = 
    (ordenarPor == 'credor' ? o1.nomeCredor <=> o2.nomeCredor :
     ordenarPor == 'dt_emissao' ? o1.dataEmissao <=> o2.dataEmissao :
     ordenarPor == 'dt_liq' ? o1.dataLiq <=> o2.dataLiq : 0)
  
  // Comparação com base no agrupamento
  def comparacaoAgrupar = (p_agruparPor != null) ? (
    p_agruparPor == 'CREDOR' ? o1.nomeCredor <=> o2.nomeCredor :
    p_agruparPor == 'RECURSO' ? o1.recursoEmpenho <=> o2.recursoEmpenho :
    p_agruparPor == 'TIPORECURSO' ? o1.tipoRecursoEmpenho <=> o2.tipoRecursoEmpenho : 0
  ) : 0
  
  // Aplica as comparações e retorna o primeiro que não for zero
  comparacaoEntidade ?: 
  comparacaoAgrupar ?: 
  comparacaoOrdenar ?: 
  (o1.recursoEmpenho <=> o2.recursoEmpenho ?: o1.numeroEmpenho <=> o2.numeroEmpenho)
}

// Aplicando a ordenação
sorted = mapaMovEmp.values().sort(criterioOrdenacao)



// Iterando sobre os resultados
sorted.each{ resultado ->
  saldoTotalEmpenho = 0;
  saldoTotalNaoProcessado = 0;
  saldoTotalProcessado = 0;
  totalLiquidadoNaoProcessado = 0;
  totalLiquidadoProcessado = 0;
  totalLiquidadoEmpenho = 0;
  
  empenhoID = resultado.empenhoID;
  entidadeId = resultado.entidadeId;
  entidadeNome = resultado.entidadeNome;
  tipoEmp = resultado.tipoEmp;
  numeroEmpenho = resultado.numeroEmpenho;
  anoResto = resultado.anoResto;
  anoEmpenho =  resultado.anoEmpenho;
  dataEmissao = resultado.dataEmissao;
  dataLiq = resultado.dataLiq;
  recursoEmpenho = resultado.recursoEmpenho;
  nomeRecursoEmpenho = resultado.nomeRecursoEmpenho;
  tipoRecursoEmpenho = resultado.tipoRecursoEmpenho;
  nomeCredor = resultado.nomeCredor;
  contaCredor = resultado.contaCredor;
  idCredor = resultado.idCredor;
  valorTotalEmpenho = resultado.empenhadoBruto - resultado.empenhadoAnulado;
  valorTotalRetido = resultado.retidoBruto - resultado.retidoAnulado;
  valorTotalLiquidadoEmpenho = resultado.liquidadoBruto - resultado.liquidadoAnulado;
  //@CON-139335: usa baixadoBrutoAteData para não descontar pagamentos após o período do relatório (modo EMISSAO).
  valorTotalPagoEmpenho = resultado.baixadoBrutoAteData - resultado.baixadoAnuladoAteData;
  saldoTotalEmpenho =  (valorTotalEmpenho - valorTotalRetido) - valorTotalPagoEmpenho;
  valorTotalIncritoNaoProcassado = (resultado.inscritoRestosPagarNaoProcessados + resultado.inscritoRestosPagarNaoProcessadosEmLiquidacao) - (resultado.canceladoRestosPagarNaoProcessados + resultado.canceladoRestosPagarNaoProcessadosEmLiquidacao);
  valorTotalPagoNaoProcessado = resultado.pagoRestosPagarNaoProcessados - resultado.pagoAnuladoRestosPagarNaoProcessados;
  valorTotalIncritoProcassado = resultado.inscritoRestosPagarProcessados - resultado.canceladoRestosPagarProcessados;
  valorTotalPagoProcessado = resultado.pagoRestosPagarProcessados - resultado.pagoAnuladoRestosPagarProcessados;
  saldoTotalNaoProcessado = valorTotalIncritoNaoProcassado - valorTotalPagoNaoProcessado;
  saldoTotalProcessado = valorTotalIncritoProcassado - valorTotalPagoProcessado;
  totalLiquidadoProcessado = valorTotalIncritoProcassado - valorTotalPagoProcessado;
  //@CON-140080: a consulta de movimentação já é filtrada por dataMovimentacao dentro do período
  // (modo MOVIMENTACAO), então valorTotalPagoEmpenho já reflete exatamente o que foi pago dentro
  // do período — não há necessidade (e não é correto) subtrair um valor de "pré-período", pois
  // valorBaixadoBruto é o valor daquele evento específico, não um acumulado. Fazer essa subtração
  // comparava pagamentos de NFs/meses diferentes e zerava indevidamente pagamentos feitos no
  // mesmo dia da liquidação (empenhos apareciam como "a pagar" já quitados).
  totalLiquidadoEmpenho = valorTotalLiquidadoEmpenho - valorTotalRetido - valorTotalPagoEmpenho - valorTotalPagoNaoProcessado;
  
  def lineReport = [
    empenhoID: empenhoID,
    entidadeId: entidadeId,
    entidadeNome: entidadeNome,
    tipoEmp: tipoEmp,
    numeroEmpenho: numeroEmpenho,
    anoResto: anoResto,
    anoEmpenho: anoEmpenho,
    dataEmissao: dataEmissao,
    dataLiq: dataLiq,
    recursoEmpenho: recursoEmpenho,
    tipoRecursoEmpenho: tipoRecursoEmpenho,
    nomeRecursoEmpenho: nomeRecursoEmpenho,
    nomeCredor: nomeCredor,
    contaCredor: contaCredor,
    valorTotalEmpenho: valorTotalEmpenho,
    valorTotalRetido: valorTotalRetido,
    valorTotalPagoEmpenho: valorTotalPagoEmpenho,
    saldoTotalEmpenho: saldoTotalEmpenho,
    saldoTotalNaoProcessado: saldoTotalNaoProcessado,
    saldoTotalProcessado: saldoTotalProcessado,
    totalLiquidadoEmpenho: totalLiquidadoEmpenho,
    totalLiquidadoProcessado: totalLiquidadoProcessado,
    totalLiquidadoNaoProcessado: totalLiquidadoNaoProcessado,
    listaVencimentos: resultado.listaVencimentos,
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
  ]
  
  se(((colunas == "EMPENHADO") && (saldoTotalNaoProcessado > 0 || saldoTotalProcessado > 0 || saldoTotalEmpenho > 0)) ||
     ((colunas == "LIQUIDADO") && (totalLiquidadoNaoProcessado > 0 || totalLiquidadoProcessado > 0 || totalLiquidadoEmpenho > 0))){
    se(credor != nulo){
      se(Integer.valueOf(idCredor+ "") in parametrosCredores ){
        fonte.inserirLinha(lineReport);
      }
    }senao{
      fonte.inserirLinha(lineReport);
    }
  }
}

retornar fonte;