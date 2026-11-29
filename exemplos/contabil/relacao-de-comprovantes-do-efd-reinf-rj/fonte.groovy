utilitarios = importar "utilitarios_contabil_cloud";
siaficIdentificacao = utilitarios.siaficIdentificacao();

//ESQUEMA
esquema = [
  entidadeLayout:	Esquema.caracter,
  agrupador:		Esquema.caracter,
  idEntidade: 		Esquema.caracter,
  nomeEntidade: 	Esquema.caracter,
  numeroProc:       Esquema.caracter,
  numeroEmpenho: 	Esquema.caracter,
  numeroLiquidacao: Esquema.caracter,
  numeroPagamento: 	Esquema.caracter,
  documentoCredor: 	Esquema.caracter,
  valorComprovante: Esquema.numero,
  nomeCredor: 		Esquema.caracter,
  numComprovante: 		Esquema.caracter,
  dataComprovante: 		Esquema.caracter,
  dataLiquidacao:		Esquema.caracter,
  dataLiquidacaoSorted:	Esquema.caracter,
  dataPagamento:		Esquema.caracter,
  dataPagamentoSorted:	Esquema.caracter,
  numeroCNO: 	 	 	Esquema.caracter,
  resumoValorTotal: 	Esquema.numero,
  inssTotal: 			Esquema.numero,
  subcontratadaTotal: 	Esquema.numero,
  anos15Total: 		Esquema.numero,
  anos20Total: 		Esquema.numero,
  anos25Total: 		Esquema.numero,
  inssAdicTotal: 	Esquema.numero,
  inssRuralTotal: 	Esquema.numero,
  ratRuralTotal: 	Esquema.numero,
  senarRuralTotal: 	Esquema.numero,
  irTotal: 			Esquema.numero,
  isentoTotal: 		Esquema.numero,
  csllTotal: 		Esquema.numero,
  cofinsTotal: 		Esquema.numero,
  pisPasepTotal: 	Esquema.numero,
  agregadoTotal: 	Esquema.numero,
  
  //eventoReinf: 		 Esquema.caracter,
  indicativoServico: 	Esquema.caracter,
  indicativoAquisicao: 	Esquema.caracter,
  prestadorServico:  	Esquema.caracter,
  produtorRural: 	 	Esquema.caracter,
  status: 			 	Esquema.caracter,
  
  tabelaNaturezas:   	Esquema.objeto([
    natureza:		 	Esquema.caracter,
    receita:		 	Esquema.caracter,
    valor:		     	Esquema.numero,
    credor:   			Esquema.objeto([
      nome:		 		Esquema.caracter,
    ]),
  ]),
  
  retencoesPrevidenciarias: Esquema.objeto([
    eventoReinf: 		 	Esquema.caracter,
    codigo: 			 	Esquema.caracter,
    valorInss: 			 	Esquema.numero,
    baseInss: 			 	Esquema.numero,
    valorSubContratados: 	Esquema.numero,
    valor15Anos: 		 	Esquema.numero,
    valor20Anos: 		 	Esquema.numero,
    valor25Anos: 		 	Esquema.numero,
    inssAdicional:		 	Esquema.numero,
    inssRural: 			 	Esquema.numero,
    ratRural: 			 	Esquema.numero,
    senarRural: 		 	Esquema.numero,
  ]),
  
  retencoesFontes: Esquema.objeto([
    eventoReinf: 				  Esquema.caracter,
    credor: 					  Esquema.caracter,
    natureza: 					  Esquema.caracter,
    descricaoNatureza:            Esquema.caracter,
    classificacao: 				  Esquema.caracter,
    isentoOuNaoTributavel: 		  Esquema.caracter,
    valorBruto: 				  Esquema.numero,
    valorImpostoRenda: 			  Esquema.numero,
    valorImpostoRendaBaseCalculo: Esquema.numero,
    valorRendimentoIsento: 		  Esquema.numero,
    valorCsll: 					  Esquema.numero,
    valorCsllBaseCalculo: 		  Esquema.numero,
    valorCofins: 				  Esquema.numero,
    valorCofinsBaseCalculo: 	  Esquema.numero,
    valorPisPasep: 				  Esquema.numero,
    valorPisPasepBaseCalculo: 	  Esquema.numero,
    valorAgregado: 				  Esquema.numero,
    valorAgregadoBaseCalculo: 	  Esquema.numero,
    valorTotalReembolsos:		  Esquema.numero,
    valorTotalDeducoes:			  Esquema.numero,
    reembolsosFontes: Esquema.objeto([
      descricao: 	  Esquema.caracter,
      valor: 		  Esquema.numero,
    ]),
    deducoesFontes:   Esquema.objeto([
      descricao: 	  Esquema.caracter,
      valor: 		  Esquema.numero,
    ]),
  ]),
]

//FONTE DE DADOS
fonte = Dados.dinamico.v2.novo(esquema);

fontePagamentosVinculosLiquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
fonteComprovantesLiquidacoes = Dados.contabilidade.v1.comprovantesLiquidacoes;
fonteRetencoesPrevidenciarias = Dados.contabilidade.v1.retencoesPrevidenciariasPrestadorServico;
fonteRetencoesFontesComprovantes = Dados.contabilidade.v1.retencoesFontesComprovantes;
fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
fonteMatriculas = Dados.obras.v1.obras.matriculas;
fonteAnulacaoLiquidacoes = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
fonteDeducoesRetencoesFontes = Dados.contabilidade.v1.deducoesRetencoesFontes;
fonteReembolsosRetencoesFontes = Dados.contabilidade.v1.reembolsosRetencoesFontes;
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
fonteAnulacoesPagamentosEmpenhos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
fonteRetencoes = Dados.contabilidade.v1.retencoes;

//PARÂMETROS
pEntidade 			= parametros.pEntidade.valor
pDataIni 			= parametros.pDataIni.valor.format('yyyy-MM-dd')
pDataFim 			= parametros.pDataFim.valor.format('yyyy-MM-dd')
pCredor 			= parametros.pCredor.selecionados?.valor
pEvento				= parametros.pEvento.selecionado?.valor
pNatureza           = parametros.pNatureza.selecionado?.valor
pPrevidenciaria     = parametros.pPrevidenciaria.selecionado?.valor
pPagos				= parametros.pPagos.selecionado?.valor
pAgrupar			= parametros.pAgrupar.selecionado?.valor
pListarDeducoesReembolso = parametros.pListarDeducoesReembolso.selecionado.valor
pOrdenar			= parametros.pOrdenar.selecionado?.valor
//pCredor = [3148828]
dataIniForm = parametros.pDataIni.valor
dataFimForm = parametros.pDataFim.valor

//Entidades Divinópolis (DE-13825)
idsEntidadesDivinopolis = [10321, 2310, 10065]

//LISTS
retencoesFontes = []
retencoesPrevidenciarias = []
dadosComprovantesLiquidacoes = []
listIdsPagAnteriores = []

//MAPS
mapAuxPag = [:]
mapDadosPagamentos = [:]
mapPagamentosAnteriores = [:]
mapComprovantesLiquidacao = [:]
mapCompXLiq = [:]
mapAnuladas = [:]
mapRendimentos = [:]

//VARIÁVEIS
listComprovantesEnviadosAnteriormente = []
listIdsComprovantesValidos = [-1]
listIdsLiquidacoesValidas = [-1]
listIdsLiquidacoesAnuladas = [-1]
listIdsComprovantesCredorRetFonte = [-1]
listPagamentosAnulados = []
mapPagamentosAnulados = [:]
resumoValorTotal = 0

//CRITÉRIOS
filtroComprovantes = "liquidacao.estadoCadastro.estado = 'PRONTO'"

if(pPagos.equals('N')){
  filtroComprovantes = "comprovanteVinculo.comprovante.data >= $pDataIni and comprovanteVinculo.comprovante.data <= $pDataFim"
}

filtroPagamentos = "data >= $pDataIni and data <= $pDataFim"
criterioLiquidacoesPagas = "pagamento.data >= $pDataIni and pagamento.data <= $pDataFim"
//criterioLiquidacoesPagas = "pagamento.data <= $pDataFim"

filtroAnulacoesPagamentosEmpenhos = "anulacao.data <= $pDataFim"

if(pEntidade){
  filtroComprovantes += " and liquidacao.entidade.id in ($pEntidade)"
  filtroPagamentos += " and entidade.id in ($pEntidade)"
  criterioLiquidacoesPagas += " and entidade.id in ($pEntidade)"
  filtroAnulacoesPagamentosEmpenhos += " and pagamento.entidade.id in ($pEntidade)"
  entidadeLayout = fonteEntidades.busca(criterio: "id = $pEntidade", campos: "nome").collect{ it.nome }[0]
}else{
  entidadeLayout = fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "nome").collect{ it.nome }[0]
}

if(pCredor){
  filtroPagamentos += " and empenho.credor.id in (${pCredor.join(', ')})"
  listIdsComprovantesCredorRetFonte = fonteRetencoesFontesComprovantes.busca(criterio: "retencaoFonte.credor.id in (${pCredor.join(', ')})", campos: "comprovante(id)").collect{it.comprovante.id} ?: [0]
} 

//ORDENAÇÃO
ordenarLiq = "liquidacao.empenho.credor.id asc, liquidacao.empenho.numeroCadastro.numero asc, liquidacao.numeroCadastro.numero asc"
ordenarPag = "empenho.credor.nome asc, numeroCadastro.numero asc"

//CAMPOS
camposComprovantesLiquidacoes =  "liquidacao(id, data, entidade(id, nome), camposAdicionais(padrao(processo_desp, ano_processo_desp)), numeroCadastro(numero), empenho(camposAdicionais(padrao(ano_processo_desp, processo_desp)), id, numero, identificador, credorReinfEmpenho(prestadorServico, produtorRural, indicacaoServico, indicacaoAquisicao, credor(nome, id, credorFisica(pessoaFisica(cpf)),credorJuridica(pessoaJuridica(cnpj)))), processoAdministrativo(numeroProcesso,contrato(idObra, codigoObra)), numeroCadastro(numero))), comprovanteVinculo(comprovante(id, credor(nome, credorReinf(beneficiarioPagamento, produtorRural, prestadorServico), credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))), id, numero, retencaoPrevidenciariaProdutorRural(valorInss, valorRat, valorSenar), data, valor, classificacao))"

if(pPagos.equals('S')){ //Busca Liquidações Pagas - Quando parâmetro Apenas Comprovantes Pagos = Sim
  
  idsLiq = fontePagamentosVinculosLiquidacoes.busca(criterio: criterioLiquidacoesPagas, campos: "liquidacao(id)").collect{it.liquidacao.id}.unique()
  
  listIdsLiquidacoesValidas = validaAnulacoesLiquidacoes(idsLiq, true)?.flatten()
  
  listIdsLiquidacoesValidas.collate(200).each{ idLiq ->
    
    filtroComprovantesAux = filtroComprovantes + " and liquidacao.id in (${idLiq.join(', ')})"
    
    listIdsComprovantesCredorRetFonte.collate(200).each{ idCompRetFonte ->
      if(pCredor){
        filtroComprovantesAux2 = filtroComprovantesAux + " and (comprovanteVinculo.comprovante.credor.id in (${pCredor.join(', ')}) or comprovanteVinculo.comprovante.id in (${idCompRetFonte.join(', ')}))"
      }else{
        filtroComprovantesAux2 = filtroComprovantesAux     
      }
      
      dadosComprovantesLiquidacoes += fonteComprovantesLiquidacoes.busca(criterio: filtroComprovantesAux2, campos: camposComprovantesLiquidacoes, ordenacao: ordenarLiq).findAll{!it.comprovanteVinculo.comprovante.classificacao.equals("COMPROVANTE_PRESTACOES")}.collect{ it }
      
    }
  }
}else{
  listIdsComprovantesCredorRetFonte.collate(200).each{ idCompRetFonte ->
    if(pCredor){
      filtroComprovantesAux = filtroComprovantes + " and (comprovanteVinculo.comprovante.credor.id in (${pCredor.join(', ')}) or comprovanteVinculo.comprovante.id in (${idCompRetFonte.join(', ')}))"
    }else{
      filtroComprovantesAux = filtroComprovantes
    }
    
    dadosComprovantesLiquidacoes = fonteComprovantesLiquidacoes.busca(criterio: filtroComprovantesAux, campos: camposComprovantesLiquidacoes, ordenacao: ordenarLiq).findAll{!it.comprovanteVinculo.comprovante.classificacao.equals("COMPROVANTE_PRESTACOES")}.collect{ it }
  }
  
  listIdsLiquidacoesAnuladas = validaAnulacoesLiquidacoes(dadosComprovantesLiquidacoes.collect{it.liquidacao.id}.unique(), false)
  
  dadosComprovantesLiquidacoes = dadosComprovantesLiquidacoes.findAll{!(it.liquidacao.id in (listIdsLiquidacoesAnuladas))}
}

//Montagem do Mapa Auxiliar com De X Para do Comprovante x Liquidação
mapCompXLiq = dadosComprovantesLiquidacoes.groupBy{it.liquidacao.id}.collectEntries{chave, valor ->
  [
    (chave): valor.comprovanteVinculo.comprovante.id
  ]
}

listIdsLiquidacoes = dadosComprovantesLiquidacoes.collect{ it.liquidacao.id }.unique().flatten()

// --------------------------------------------------- CHAMADAS FUNÇÕES --------------------------------------------------- //

getDadosPagamentos(listIdsLiquidacoes) //Rotina de alimentação dos dados dos pagamentos em mapa auxiliar

listIdsLiquidacoesPagasAnteriores = listIdsLiquidacoesPagasAnteriores.findAll{it.key in listIdsPagAnteriores}

if(pPagos.equals('S')){
  listIdsComprovantesPagamentos = mapDadosPagamentos.collect{it.key.idComprovante}
  
  dadosComprovantesLiquidacoes = dadosComprovantesLiquidacoes.findAll{it.comprovanteVinculo.comprovante.id in (listIdsComprovantesPagamentos)}
}

//imprimir '//-------- Iniciou consulta de dados - Alimenta R2010, R2055, R4010 e R4020 --------//'
getMapDados(dadosComprovantesLiquidacoes) //Rotina de alimentação dos dados no mapa principal

//imprimir '//-------- Alimenta dados evento R-2040 --------//'
getDadosR2040() //Função isolada do evento R-2040, uma vez que a obtenção de dados é isolada diretamente no pagamento, sem envolver comprovantes

listIdsComprovantesGeral = mapComprovantesLiquidacao.keySet().idComprovante

//imprimir '//-------- Alimenta Retenções Previdenciárias --------//'
getRetencoesPrevidenciarias(listIdsComprovantesGeral) //Rotina de alimentação dos dados de Retenções Previdenciárias

//imprimir '//-------- Alimenta Retenções na Fonte --------//'
getRetencoesFonte(listIdsComprovantesGeral) //Rotina de alimentação dos dados de Retenções na Fonte

//imprimir '//-------- Alimenta Totalizadores --------//'
getTotalizarEventos(pEvento) //Totalização de valores na tabela final

// -------------------------------------------------- FUNÇÕES PRINCIPAIS -------------------------------------------------- //

def getMapDados(dadosComprovantesLiquidacoes){
  
  dadosComprovantesLiquidacoes.each{ itemComprovantesLiquidacoes ->
    
    //imprimir 'item: ' + itemComprovantesLiquidacoes
    
    switch(itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.indicacaoServico.value){
      case 'NOC': indicativoServico = 0;break;
      case 'OCT': indicativoServico = 1;break;
      case 'OCP': indicativoServico = 2;break;
      default: indicativoServico = 3;break;
    }
    
    switch(itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.indicacaoAquisicao){
      case 'PF_SE': indicativoAquisicao = 1;break;
      case 'PF_SE_PAA': indicativoAquisicao = 2;break;
      case 'PJ_PAA': indicativoAquisicao = 3;break;
      case 'PF_SE_PI': indicativoAquisicao = 4;break;
      case 'PF_SE_PAA_PI': indicativoAquisicao = 5;break;
      case 'PJ_PAA_PI': indicativoAquisicao = 6;break;
      case 'PF_SE_EX': indicativoAquisicao = 7;break;
      default: indicativoAquisicao = 0;break;
    }
    
    chave = [idComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.id]
    
    objDados = [
      entidadeLayout: entidadeLayout,
      agrupador: pAgrupar,
      numeroProc: "$itemComprovantesLiquidacoes.liquidacao.camposAdicionais.padrao.processo_desp/$itemComprovantesLiquidacoes.liquidacao.camposAdicionais.padrao.ano_processo_desp",
      idEmpenho: itemComprovantesLiquidacoes.liquidacao.empenho.id,
      numeroEmpenho: itemComprovantesLiquidacoes.liquidacao.empenho.numero,
      numeroLiquidacao: itemComprovantesLiquidacoes.liquidacao.numeroCadastro.numero,
      idLiquidacao: itemComprovantesLiquidacoes.liquidacao.id,
      idComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.id,
      numComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.numero,
      dataComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.data.formatar('dd/MM/yyyy'),
      dataLiquidacao: itemComprovantesLiquidacoes.liquidacao.data.formatar('dd/MM/yyyy'),
      idEntidade: itemComprovantesLiquidacoes.liquidacao.entidade.id,
      nomeEntidade: itemComprovantesLiquidacoes.liquidacao.entidade.nome,
      valorComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.valor,
      prestadorServico: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.credorReinf.prestadorServico,
      produtorRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.credorReinf.produtorRural,
      beneficiarioPagamento: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.credorReinf.beneficiarioPagamento,
      nomeCredor: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.nome,
      nomeCredorSorted: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.nome.minusculo,
      documentoCredor: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.credorJuridica.pessoaJuridica.cnpj ?: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.credorFisica.pessoaFisica.cpf,
      idObra: itemComprovantesLiquidacoes.liquidacao.empenho.processoAdministrativo.contrato.idObra,
      numeroPagamento: mapDadosPagamentos[chave]?.numeroPagamento ?: '',
      dataPagamento: mapDadosPagamentos[chave]?.dataPagamento ?: '',
      dataPagamentoSorted: mapDadosPagamentos[chave]?.dataPagamentoSorted,
      inssRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorInss,
      ratRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorRat,
      senarRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorSenar,
      codServico: '',
      baseinssServico: 0, 
      inssServico: 0, 
      numeroCNO: '',
      inssAdicional: 0,
      indicativoServico: indicativoServico,
      indicativoAquisicao: indicativoAquisicao,
      retencoesFontes: [],
      retencoesPrevidenciarias: [],
      tabelaNaturezas: [],
      resumoValorTotal: 0,
    ]
    //imprimir objDados
    
    if(pEvento.equals('RP') || pEvento.equals('A')){
      if(objDados.prestadorServico){
        getDadosR2010(objDados)
      }
      if(objDados.produtorRural){
        getDadosR2055(objDados)
      }
    }
    
    if(pEvento.equals('RF') || pEvento.equals('A')){
      if(objDados.beneficiarioPagamento){ 
        getDadosR4010R4020(objDados)
      }
    }
  }
}

//GET DADOS EVENTOS
def getDadosR4010R4020(objDados){ //R-4010 R-4020
  
  //imprimir "listIdsPagAnteriores: " + listIdsPagAnteriores
  if(objDados.idLiquidacao in listIdsLiquidacoesPagasAnteriores.values()){
    listComprovantesEnviadosAnteriormente << objDados.idComprovante
    return
  }
  
  if(objDados.idComprovante in listComprovantesEnviadosAnteriormente){
    return
  }
  
  
  chave = [idComprovante: objDados.idComprovante]
  
  if(!mapComprovantesLiquidacao[chave]){
    
    mapComprovantesLiquidacao[chave] = [
      entidadeLayout: objDados.entidadeLayout,
      agrupador: objDados.agrupador,
      idEntidade: objDados.idEntidade,
      nomeEntidade: objDados.nomeEntidade,
      numeroProc: objDados.numeroProc,
      numeroEmpenho: objDados.numeroEmpenho, 
      numeroLiquidacao: objDados.numeroLiquidacao, 
      numeroPagamento: objDados.numeroPagamento, 
      documentoCredor: objDados.documentoCredor, 
      valorComprovante: objDados.valorComprovante,
      nomeCredor: objDados.nomeCredor, 
      nomeCredorSorted: objDados.nomeCredorSorted,
      numComprovante: objDados.numComprovante, 
      dataComprovante: objDados.dataComprovante,
      dataLiquidacao: objDados.dataLiquidacao,
      dataPagamento: objDados.dataPagamento,
      dataPagamentoSorted: objDados.dataPagamentoSorted,
      numeroCNO: objDados.numeroCNO,
      indicativoServico: objDados.indicativoServico, 
      indicativoAquisicao: objDados.indicativoAquisicao,
      prestadorServico: objDados.prestadorServico, 
      produtorRural: objDados.produtorRural, 
      idObra: objDados.idObra,  
      resumoValorTotal: objDados.resumoValorTotal,
      tabelaNaturezas: objDados.tabelaNaturezas,
      retencoesFontes: objDados.retencoesFontes,
      retencoesPrevidenciarias: objDados.retencoesPrevidenciarias,
    ]
  }else{
    if(mapComprovantesLiquidacao[chave].numeroEmpenho != objDados.numeroEmpenho && mapComprovantesLiquidacao[chave].numeroLiquidacao != objDados.numeroLiquidacao){
      
      mapComprovantesLiquidacao[chave]['numeroEmpenho'] += ', ' + objDados.numeroEmpenho
      mapComprovantesLiquidacao[chave]['numeroLiquidacao'] += ', ' + objDados.numeroLiquidacao
      mapComprovantesLiquidacao[chave]['indicativoServico'] += ', ' + objDados.indicativoServico
      mapComprovantesLiquidacao[chave]['indicativoAquisicao'] += ', ' + objDados.indicativoAquisicao
    }
  }
} //FIM R-4010 R-4020


def getDadosR2055(objDados){ //R-2055
  
  if(objDados.idLiquidacao in listIdsLiquidacoesPagasAnteriores.values()){
    listComprovantesEnviadosAnteriormente << objDados.idComprovante
    return
  }
  
  if(objDados.idComprovante in listComprovantesEnviadosAnteriormente){
    return
  }
  
  chave = [idComprovante: objDados.idComprovante]
  
  if(!mapComprovantesLiquidacao[chave]){
    
    mapComprovantesLiquidacao[chave] = [
      entidadeLayout: objDados.entidadeLayout,        
      agrupador: objDados.agrupador,
      idEntidade: objDados.idEntidade, 
      nomeEntidade: objDados.nomeEntidade, 
      numeroProc: objDados.numeroProc,
      numeroEmpenho: objDados.numeroEmpenho, 
      numeroLiquidacao: objDados.numeroLiquidacao, 
      numeroPagamento: objDados.numeroPagamento, 
      documentoCredor: objDados.documentoCredor,
      valorComprovante: objDados.valorComprovante,
      nomeCredor: objDados.nomeCredor, 
      nomeCredorSorted: objDados.nomeCredorSorted,
      numComprovante: objDados.numComprovante, 
      dataComprovante: objDados.dataComprovante,
      dataLiquidacao: objDados.dataLiquidacao,
      dataPagamento: objDados.dataPagamento,
      dataPagamentoSorted: objDados.dataPagamentoSorted,
      numeroCNO: objDados.numeroCNO,
      indicativoServico: objDados.indicativoServico, 
      indicativoAquisicao: objDados.indicativoAquisicao,
      prestadorServico: objDados.prestadorServico, 
      produtorRural: objDados.produtorRural, 
      idObra: objDados.idObra,
      resumoValorTotal: objDados.resumoValorTotal,
      tabelaNaturezas: objDados.tabelaNaturezas,
      retencoesFontes: objDados.retencoesFontes,
      retencoesPrevidenciarias: [[
        eventoReinf: 'R-2055',
        codigo: '',
        valorInss: 0,
        baseInss: 0,
        valorSubContratados: 0,
        valor15Anos: 0,
        valor20Anos: 0,
        valor25Anos: 0,
        inssAdicional: 0,
        inssRural: objDados.inssRural,
        ratRural: objDados.ratRural,
        senarRural: objDados.senarRural,
      ]]
    ]
  }else{
    if(mapComprovantesLiquidacao[chave].numeroEmpenho != objDados.numeroEmpenho && mapComprovantesLiquidacao[chave].numeroLiquidacao != objDados.numeroLiquidacao){
      
      mapComprovantesLiquidacao[chave]['numeroEmpenho'] += ', ' + objDados.numeroEmpenho
      mapComprovantesLiquidacao[chave]['numeroLiquidacao'] += ', ' + objDados.numeroLiquidacao
      mapComprovantesLiquidacao[chave]['indicativoServico'] += ', ' + objDados.indicativoServico
      mapComprovantesLiquidacao[chave]['indicativoAquisicao'] += ', ' + objDados.indicativoAquisicao
    }
  }
} //FIM R-2055


def getDadosR2010(objDados){ //R-2010
  
  if(objDados.idLiquidacao in listIdsLiquidacoesPagasAnteriores.values()){
    listComprovantesEnviadosAnteriormente << objDados.idComprovante
    return
  }
  
  if(objDados.idComprovante in listComprovantesEnviadosAnteriormente){
    return
  }
  
  chave = [idComprovante: objDados.idComprovante]
  numeroCNO = ''
  
  if(objDados.idObra){
    dadosMatriculas = fonteMatriculas.busca(criterio: "obra.id = $objDados.idObra", campos: "obra(id), matriculaCei(numeroMatricula)").each { itemMatriculas ->
      numeroCNO = itemMatriculas.matriculaCei.numeroMatricula.toString()
    }
  }
  
  if(!mapComprovantesLiquidacao[chave]){
    mapComprovantesLiquidacao[chave] = [
      entidadeLayout: objDados.entidadeLayout,
      agrupador: objDados.agrupador,
      idEntidade: objDados.idEntidade,
      nomeEntidade: objDados.nomeEntidade, 
      numeroProc: objDados.numeroProc,
      numeroEmpenho: objDados.numeroEmpenho, 
      numeroLiquidacao: objDados.numeroLiquidacao, 
      numeroPagamento: objDados.numeroPagamento, 
      documentoCredor: objDados.documentoCredor, 
      nomeCredor: objDados.nomeCredor, 
      valorComprovante: objDados.valorComprovante,
      nomeCredorSorted: objDados.nomeCredorSorted,
      numComprovante: objDados.numComprovante, 
      dataComprovante: objDados.dataComprovante,
      dataLiquidacao: objDados.dataLiquidacao,
      dataPagamento: objDados.dataPagamento,
      dataPagamentoSorted: objDados.dataPagamentoSorted,
      numeroCNO: numeroCNO,
      indicativoServico: objDados.indicativoServico,
      indicativoAquisicao: objDados.indicativoAquisicao,
      prestadorServico: objDados.prestadorServico, 
      produtorRural: objDados.produtorRural, 
      idObra: objDados.idObra,  
      retencoesFontes: objDados.retencoesFontes,
      retencoesPrevidenciarias: objDados.retencoesPrevidenciarias,
      tabelaNaturezas: objDados.tabelaNaturezas,
      resumoValorTotal: objDados.resumoValorTotal
    ]
  }else{
    if(mapComprovantesLiquidacao[chave].numeroEmpenho != objDados.numeroEmpenho && mapComprovantesLiquidacao[chave].numeroLiquidacao != objDados.numeroLiquidacao){
      
      mapComprovantesLiquidacao[chave]['numeroEmpenho'] += ', ' + objDados.numeroEmpenho
      mapComprovantesLiquidacao[chave]['numeroLiquidacao'] += ', ' + objDados.numeroLiquidacao
      mapComprovantesLiquidacao[chave]['indicativoServico'] += ', ' + objDados.indicativoServico
      mapComprovantesLiquidacao[chave]['indicativoAquisicao'] += ', ' + objDados.indicativoAquisicao
    }
  }
} //FIM R-2010

def getDadosR2040(){ //R-2040 - TRANSFERENCIAS ENTIDADES DESPORTIVAS 
  
  dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(criterio: filtroPagamentos, campos: "id, baixa(numeroDocumento), empenho(entidade(id, nome), credor(nome, credorFisica(pessoaFisica(cpf)),credorJuridica(pessoaJuridica(cnpj))), marcadores, numero), data, numeroCadastro(numero)").each{ itemPagamentosEmpenhos ->
    
    if(itemPagamentosEmpenhos.empenho.marcadores.expressao(~/Repasse Associação Desportiva – Patrocínio|Repasse Associação Desportiva – Licenciamento de marcas e símbolos|Repasse Associação Desportiva – Publicidade|Repasse Associação Desportiva – Propaganda|Repasse Associação Desportiva – Transmissão de espetáculos/).encontrouPadrao()){
      
      if(itemPagamentosEmpenhos.empenho.credor.credorFisica.pessoaFisica.cpf){
        documentoCredor = itemPagamentosEmpenhos.empenho.credor.credorFisica.pessoaFisica.cpf
      }else{
        documentoCredor = itemPagamentosEmpenhos.empenho.credor.credorJuridica.pessoaJuridica.cnpj
      }
      
      chave = itemPagamentosEmpenhos.id 
      
      mapComprovantesLiquidacao[chave] = [
        entidadeLayout: entidadeLayout,
        agrupador: pAgrupar,
        idEntidade: itemPagamentosEmpenhos.empenho.entidade.id,
        nomeEntidade: itemPagamentosEmpenhos.empenho.entidade.nome, 
        numeroProc: itemPagamentosEmpenhos.empenho.processoAdministrativo.numeroProcesso,
        numeroEmpenho: itemPagamentosEmpenhos.empenho.numero, 
        numeroLiquidacao: '', 
        numeroPagamento: itemPagamentosEmpenhos.numeroCadastro.numero, 
        documentoCredor: documentoCredor, 
        nomeCredor: itemPagamentosEmpenhos.empenho.credor.nome, 
        nomeCredorSorted: itemPagamentosEmpenhos.empenho.credor.nome.minusculo,
        numComprovante: itemPagamentosEmpenhos.baixa.numeroDocumento, 
        dataComprovante: '',
        dataLiquidacao: '',
        dataLiquidacaoSorted: '',
        dataPagamento: itemPagamentosEmpenhos.data.formatar('dd/MM/yyyy'),
        dataPagamentoSorted: itemPagamentosEmpenhos.data,
        eventoReinf: 'R-2040', 
        numeroCNO: '',
        indicativoServico: '', 
        indicativoAquisicao: '', 
        prestadorServico: false, 
        produtorRural: false, 
        idObra: idObra,  
        retencoesFontes: [],
        retencoesPrevidenciarias: [],
      ]
    }
  }
} //FIM R-2040

def getRetencoesPrevidenciarias(idComp){
  idComp.collate(100).each{ idComprovante ->
    
    retencoesPrevidenciarias = ""
    
    switch(pPrevidenciaria) {
      case "INSS":
      imprimir "INSS"
      retencoesPrevidenciarias = fonteRetencoesPrevidenciarias.busca(criterio: "comprovante.id in (${idComprovante.join(', ')})", campos: "retencaoPrevidenciariaPrestadorServico(codigoServico, valorInss, baseCalculoInss, valorRetSubContratados, valorServico15Anos, valorServico20Anos, valorServico25Anos), comprovante(id)").collect{it}.findAll{it.retencaoPrevidenciariaPrestadorServico.valorInss > 0}
      break;
      case "CALCULOINSS":
      imprimir "CALCULOINSS"
      retencoesPrevidenciarias = fonteRetencoesPrevidenciarias.busca(criterio: "comprovante.id in (${idComprovante.join(', ')})", campos: "retencaoPrevidenciariaPrestadorServico(codigoServico, valorInss, baseCalculoInss, valorRetSubContratados, valorServico15Anos, valorServico20Anos, valorServico25Anos), comprovante(id)").collect{it}.findAll{it.retencaoPrevidenciariaPrestadorServico.baseCalculoInss > 0}
      break;
      case "CONTRATADOS":
      imprimir "CONTRATADOS"
      retencoesPrevidenciarias = fonteRetencoesPrevidenciarias.busca(criterio: "comprovante.id in (${idComprovante.join(', ')})", campos: "retencaoPrevidenciariaPrestadorServico(codigoServico, valorInss, baseCalculoInss, valorRetSubContratados, valorServico15Anos, valorServico20Anos, valorServico25Anos), comprovante(id)").collect{it}.findAll{it.retencaoPrevidenciariaPrestadorServico.valorRetSubContratados > 0}
      break;
      case "15":
      imprimir "15"
      retencoesPrevidenciarias = fonteRetencoesPrevidenciarias.busca(criterio: "comprovante.id in (${idComprovante.join(', ')})", campos: "retencaoPrevidenciariaPrestadorServico(codigoServico, valorInss, baseCalculoInss, valorRetSubContratados, valorServico15Anos, valorServico20Anos, valorServico25Anos), comprovante(id)").collect{it}.findAll{it.retencaoPrevidenciariaPrestadorServico.valorServico15Anos > 0}
      break;
      case "20":
      imprimir "20"
      retencoesPrevidenciarias = fonteRetencoesPrevidenciarias.busca(criterio: "comprovante.id in (${idComprovante.join(', ')})", campos: "retencaoPrevidenciariaPrestadorServico(codigoServico, valorInss, baseCalculoInss, valorRetSubContratados, valorServico15Anos, valorServico20Anos, valorServico25Anos), comprovante(id)").collect{it}.findAll{it.retencaoPrevidenciariaPrestadorServico.valorServico20Anos > 0}
      break;
      case "25":
      imprimir "25"
      retencoesPrevidenciarias = fonteRetencoesPrevidenciarias.busca(criterio: "comprovante.id in (${idComprovante.join(', ')})", campos: "retencaoPrevidenciariaPrestadorServico(codigoServico, valorInss, baseCalculoInss, valorRetSubContratados, valorServico15Anos, valorServico20Anos, valorServico25Anos), comprovante(id)").collect{it}.findAll{it.retencaoPrevidenciariaPrestadorServico.valorServico25Anos > 0}
      break;
      default :
      retencoesPrevidenciarias = fonteRetencoesPrevidenciarias.busca(criterio: "comprovante.id in (${idComprovante.join(', ')})", campos: "retencaoPrevidenciariaPrestadorServico(codigoServico, valorInss, baseCalculoInss, valorRetSubContratados, valorServico15Anos, valorServico20Anos, valorServico25Anos), comprovante(id)")
    }
    
    percorrer (retencoesPrevidenciarias) { itemRetencoesPrevidenciarias ->
      
      numeroCNO = ''
      inssAdic = 0
      idComp = itemRetencoesPrevidenciarias.comprovante.id
      
      chave = [idComprovante: idComp]
      
      inssAdic = (((itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorServico15Anos * 4) /100) + ((itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorServico20Anos * 3) /100) + ((itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorServico25Anos * 2) /100))
      inssAdicFormat = Math.round(inssAdic * 100) / 100
      
      mapComprovantesLiquidacao[chave]['retencoesPrevidenciarias'] << [
        eventoReinf: 'R-2010',
        //codigo: itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.codigoServico?.description.esquerda(9),
        codigo: itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.codigoServico?.description,
        valorInss: itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorInss,
        baseInss: itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.baseCalculoInss,
        valorSubContratados: itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorRetSubContratados,
        valor15Anos: itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorServico15Anos,
        valor20Anos: itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorServico20Anos,
        valor25Anos: itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorServico25Anos,
        inssAdicional: inssAdicFormat,
        inssRural: 0,
        ratRural: 0,
        senarRural: 0,
      ]
      imprimir mapComprovantesLiquidacao[chave]['retencoesPrevidenciarias']
    }
  }
}//FIM FUNÇÃO RETENCOES PREVIDENCIARIAS


def getRetencoesFonte(idComp){
  
  idComp.collate(100).each{ idComprovante ->
    
    criterioRetencoesFonte = "comprovante.id in (${idComprovante.join(', ')})"
    
    if(pCredor){
      criterioRetencoesFonte += " and retencaoFonte.credor.id in (${pCredor.join(', ')})"
    }
    
    switch(pNatureza) {
      case "IR":
      criterioRetencoesFonte += " and retencaoFonte.valorImpostoRenda > 0"
      break;
      case "ISENTO":
      criterioRetencoesFonte += " and retencaoFonte.valorBruto > 0"
      break;
      case "CSLL":
      criterioRetencoesFonte += " and retencaoFonte.valorCsll > 0"
      break;
      case "COFINS":
      criterioRetencoesFonte += " and retencaoFonte.valorCofins > 0"
      break;
      case "PISPASEP":
      criterioRetencoesFonte += " and retencaoFonte.valorPisPasep > 0"
      break;
      case "AGREGADO":
      criterioRetencoesFonte += " and retencaoFonte.valorAgregado > 0"
      break;
    }
    
    dadosRetencoesFontesComprovantes = fonteRetencoesFontesComprovantes.busca(criterio: criterioRetencoesFonte, campos: "comprovante(numero, id), retencaoFonte(credor(credorFisica(id), credorReinf(id), nome), naturezaRendimento, origemNaturezaRendimento, origemRendimentoIsento, valorBruto, valorImpostoRenda, valorImpostoRendaBaseCalculo, valorRendimentoIsento, valorCsll, valorCsllBaseCalculo, valorCofins, valorCofinsBaseCalculo, valorPisPasep, valorPisPasepBaseCalculo, valorAgregado, valorAgregadoBaseCalculo)").each{ itemRetencoesFontesComprovantes ->   
      
      deducoesFontes = []
      reembolsosFontes = []
      valorTotalDeducoes = 0
      valorTotalReembolsos = 0
      idComp = itemRetencoesFontesComprovantes.comprovante.id
      idCredor = itemRetencoesFontesComprovantes.retencaoFonte.credor.credorReinf.id
      
      chave = [
        idComprovante: idComp, 
      ]
      
      if(pListarDeducoesReembolso.equals("S") && itemRetencoesFontesComprovantes.retencaoFonte.credor.credorFisica.id){
        
        dadosDeducoesRetencoesFontes = fonteDeducoesRetencoesFontes.busca(criterio: "retencaoFonteComprovante.comprovante.id = $idComp and deducao.credorReinf.id = $idCredor", campos: "deducao(valor, deducaoReinf(descricao, tipoDeducao, relacaoDependencia, nomePlano))").each{ itemDeducoes ->
          
          valorTotalDeducoes += itemDeducoes.deducao.valor
          
          deducoesFontes << [
            descricao: itemDeducoes.deducao.deducaoReinf.descricao + " (" + getInfoDeducao(itemDeducoes.deducao.deducaoReinf.tipoDeducao, itemDeducoes.deducao.deducaoReinf.relacaoDependencia, itemDeducoes.deducao.deducaoReinf.nomePlano) + ")",
            valor: itemDeducoes.deducao.valor,
          ]
        }
        
        dadosReembolsosRetencoesFontes = fonteReembolsosRetencoesFontes.busca(criterio: "retencaoFonteComprovante.comprovante.id = $idComp and reembolso.credorReinf.id = $idCredor", campos: "reembolso(valor, deducaoReinf(descricao, tipoDeducao, relacaoDependencia, nomePlano))").each{ itemReembolsos ->
          
          valorTotalReembolsos += itemReembolsos.reembolso.valor
          
          reembolsosFontes << [
            descricao: itemReembolsos.reembolso.deducaoReinf.descricao + " (" + getInfoDeducao(itemReembolsos.reembolso.deducaoReinf.tipoDeducao, itemReembolsos.reembolso.deducaoReinf.relacaoDependencia, itemReembolsos.reembolso.deducaoReinf.nomePlano) + ")",
            valor: itemReembolsos.reembolso.valor,
          ]
        }
      }
      
      mapComprovantesLiquidacao[chave]['retencoesFontes'] << [
        eventoReinf: itemRetencoesFontesComprovantes.retencaoFonte.credor.credorFisica.id ? 'R-4010' : 'R-4020',
        credor: itemRetencoesFontesComprovantes.retencaoFonte.credor.nome,
        natureza: getValor(itemRetencoesFontesComprovantes.retencaoFonte.naturezaRendimento),
        descricaoNatureza: getDescricao(itemRetencoesFontesComprovantes.retencaoFonte.naturezaRendimento),
        classificacao: getDescricao(itemRetencoesFontesComprovantes.retencaoFonte.origemNaturezaRendimento),
        isentoOuNaoTributavel: getValor(itemRetencoesFontesComprovantes.retencaoFonte.origemRendimentoIsento),
        valorBruto: itemRetencoesFontesComprovantes.retencaoFonte.valorBruto,
        valorImpostoRenda: itemRetencoesFontesComprovantes.retencaoFonte.valorImpostoRenda,
        valorImpostoRendaBaseCalculo: itemRetencoesFontesComprovantes.retencaoFonte.valorImpostoRendaBaseCalculo,
        valorRendimentoIsento: itemRetencoesFontesComprovantes.retencaoFonte.valorRendimentoIsento,
        valorCsll: itemRetencoesFontesComprovantes.retencaoFonte.valorCsll,
        valorCsllBaseCalculo: itemRetencoesFontesComprovantes.retencaoFonte.valorCsllBaseCalculo,
        valorCofins: itemRetencoesFontesComprovantes.retencaoFonte.valorCofins,
        valorCofinsBaseCalculo: itemRetencoesFontesComprovantes.retencaoFonte.valorCofinsBaseCalculo,
        valorPisPasep: itemRetencoesFontesComprovantes.retencaoFonte.valorPisPasep,
        valorPisPasepBaseCalculo: itemRetencoesFontesComprovantes.retencaoFonte.valorPisPasepBaseCalculo,
        valorAgregado: itemRetencoesFontesComprovantes.retencaoFonte.valorAgregado,
        valorAgregadoBaseCalculo: itemRetencoesFontesComprovantes.retencaoFonte.valorAgregadoBaseCalculo,
        valorTotalReembolsos: valorTotalReembolsos,
        valorTotalDeducoes: valorTotalDeducoes,
        reembolsosFontes: reembolsosFontes,
        deducoesFontes: deducoesFontes,
      ]
      
      //MAP TABELA NATUREZAS DE RENDIMENTO
      
      chaveNatureza = [
        natureza: getValor(itemRetencoesFontesComprovantes.retencaoFonte.naturezaRendimento),
        tipo: itemRetencoesFontesComprovantes.retencaoFonte.credor.credorFisica.id ? 'PF' : 'PJ'
      ]
      
      if(!mapRendimentos[chaveNatureza]){
        mapRendimentos[chaveNatureza] = [
          natureza: getValor(itemRetencoesFontesComprovantes.retencaoFonte.naturezaRendimento),
          receita: getReceita(getValor(itemRetencoesFontesComprovantes.retencaoFonte.naturezaRendimento), itemRetencoesFontesComprovantes.retencaoFonte.credor.credorFisica.id, getValor(itemRetencoesFontesComprovantes.retencaoFonte.origemNaturezaRendimento)),
          valor: itemRetencoesFontesComprovantes.retencaoFonte.valorImpostoRenda,
          credor: [[nome: itemRetencoesFontesComprovantes.retencaoFonte.credor.nome]].toSet()
        ]
      }else{
        mapRendimentos[chaveNatureza]['valor'] += itemRetencoesFontesComprovantes.retencaoFonte.valorImpostoRenda
        mapRendimentos[chaveNatureza]['credor'] << [nome: itemRetencoesFontesComprovantes.retencaoFonte.credor.nome]
      }
      
      //Somatório total do resumo
      resumoValorTotal += itemRetencoesFontesComprovantes.retencaoFonte.valorImpostoRenda
    } 
  }
} //FIM FUNÇÃO RETENCOES FONTE

// ------------------------------------------------ FIM FUNÇÕES PRINCIPAIS ------------------------------------------------ //


// -------------------------------------------------- FUNÇÕES AUXILIARES -------------------------------------------------- //
def getDadosPagamentos(listIdsLiquidacoes){
  
  if(idsEntidadesDivinopolis.contains(contextoExecucao.idEntidade.toInteger())){ //Exclusivo para entidades de Divinópolis
    
    listLiqSemPagComIRRF = listIdsLiquidacoes.unique()
    
    listIdsLiquidacoes.collate(100).each{ idLiq ->  
      
      criterioPagamentos = "liquidacao.id in (${idLiq.join(', ')})"
      
      if(pPagos.equals("S")){
        criterioPagamentos += " and pagamento.data >= $pDataIni and pagamento.data <= $pDataFim"
      }
      
      dadosPagamentosVinculosLiquidacoes = fontePagamentosVinculosLiquidacoes.busca(criterio: criterioPagamentos, campos: "pagamento(id, data, numeroCadastro(numero)), liquidacao(id, numeroCadastro(numero)), valor")
      
      idsPagamentosSemAnulacao = validaAnulacoesPagamentos(dadosPagamentosVinculosLiquidacoes.collect{it.pagamento.id})
      
      dadosPagamentosVinculosLiquidacoes = dadosPagamentosVinculosLiquidacoes.findAll{it.pagamento.id in (idsPagamentosSemAnulacao)}.sort{a, b -> a.pagamento.data <=> b.pagamento.data}
      
      dadosPagamentosVinculosLiquidacoes.each{ itemPagamentosVinculosLiquidacoes ->
        
        idPag = itemPagamentosVinculosLiquidacoes.pagamento.id
        
        mapAuxPag[idPag] = [
          idLiq: itemPagamentosVinculosLiquidacoes.liquidacao.id,
          dataPag: itemPagamentosVinculosLiquidacoes.pagamento.data.formatar('dd/MM/yyyy'),
          dataPagSorted: itemPagamentosVinculosLiquidacoes.pagamento.data,
          numeroPag: itemPagamentosVinculosLiquidacoes.pagamento.numeroCadastro.numero,
        ] 
      }
    }
    
    //IDs das Retenções de IRRF (Divinópolis)
    retencoesValidas = fonteRetencoes.busca(criterio: "descricao like '%RENDA%' or descricao like '%I.R.R.F%' or descricao like '%I.R.F%' or descricao like '%IRRF%' or descricao like '%Irrf%' or descricao like '%irrf%' or descricao like '%IRPJ%' or descricao like '%Irpj%' or descricao like '%irpj%' or descricao like '%IRPF%' or descricao like '%Irpf%' or descricao like '%irpf%' or descricao like '%irf%' or descricao like '%IRF%' or descricao like '%Renda%' or descricao like '%renda'", campos: "id").collect{it.id}
    
    if(retencoesValidas.isEmpty()){
      retencoesValidas = [-1]
    }
    
    //Mapeia os pagamentos de acordo com a condição da retenção (Apenas registra o pagamento se envolver retenção de IRRF)
    fontePagamentosRetencoes = Dados.contabilidade.v1.retencoes.pagamentos;
    
    mapAuxPag.keySet().collate(100).each{ idPag ->
      
      retencoesValidas.collate(50).each{ idRetencao ->
        
        filtroPagamentosRetencao = "pagamento.id in (${idPag.join(', ')}) and retencaoVinculo.retencaoExercicio.retencao.id in (${idRetencao.join(', ')})"
        
        dadosPagamentos = fontePagamentosRetencoes.busca(criterio: filtroPagamentosRetencao, campos: "retencaoVinculo(retencaoExercicio(retencao(descricao))), pagamento(id)").each{ itemPagamentos ->
          
          chavePag = itemPagamentos.pagamento.id
          idLiq = mapAuxPag[chavePag].idLiq
          
          listLiqSemPagComIRRF.remove(idLiq)
          
          if(mapCompXLiq[idLiq]){
            mapCompXLiq[idLiq].each{ item ->
              chaveAux = [
                idComprovante: item, 
              ]
              
              if(!mapDadosPagamentos[chaveAux]){
                mapDadosPagamentos[chaveAux] = [
                  dataPagamento: mapAuxPag[chavePag].dataPag,
                  dataPagamentoSorted: mapAuxPag[chavePag].dataPagSorted,
                  numeroPagamento: mapAuxPag[chavePag].numeroPag,
                ]
              }
            }
          }
        }
      }
    }
    
    listLiqSemPagComIRRF.collate(100).each{ idLiq ->
      
      criterioPagamentos = "liquidacao.id in (${idLiq.join(', ')})"
      
      if(pPagos.equals("S")){
        criterioPagamentos += " and pagamento.data >= $pDataIni and pagamento.data <= $pDataFim"
      }
      
      dadosPagamentosVinculosLiquidacoes = fontePagamentosVinculosLiquidacoes.busca(ordenacao: "pagamento.data desc", criterio: criterioPagamentos, campos: "pagamento(data, numeroCadastro(numero)), liquidacao(id, numeroCadastro(numero))").each{ itemPagamentosVinculosLiquidacoes ->
        
        chave = ''
        idLiq = itemPagamentosVinculosLiquidacoes.liquidacao.id
        
        if(mapCompXLiq[idLiq]){
          
          mapCompXLiq[idLiq].each{ item ->
            
            chaveAux = [
              idComprovante: item, 
            ]
            
            if(!mapDadosPagamentos[chaveAux]){
              mapDadosPagamentos[chaveAux] = [
                dataPagamento: itemPagamentosVinculosLiquidacoes.pagamento.data.formatar('dd/MM/yyyy'),
                dataPagamentoSorted: itemPagamentosVinculosLiquidacoes.pagamento.data,
                numeroPagamento: itemPagamentosVinculosLiquidacoes.pagamento.numeroCadastro.numero,
              ]
            }
          }
        }
      }
    }
  }else{ //Demais Entidades entram nesta condição
    
    
    
    listIdsPagAnteriores = []
    listIdsLiquidacoesPagasAnteriores = [:]
    
    listIdsLiquidacoes.collate(100).each{ idLiq ->  
      
      
      if (pPagos.equals("S")) {
        criterioPagamentosAnteriores = "liquidacao.id in (${idLiq.join(', ')})"
        
        criterioPagamentosAnteriores += " and pagamento.data < $pDataIni"
        
        dadosPagamentosAnteriores = fontePagamentosVinculosLiquidacoes.busca(criterio: criterioPagamentosAnteriores, campos: "id, pagamento(id, data, numeroCadastro(numero)), liquidacao(id, numeroCadastro(numero))")
        
        listIdsLiquidacoesPagasAnteriores << dadosPagamentosAnteriores.collectEntries{[(it.pagamento.id): it.liquidacao.id]}
        
        listIdsPagAnteriores.addAll(validaAnulacoesPagamentos(dadosPagamentosAnteriores.collect{it.pagamento.id}))
        
      }
      
      
      criterioPagamentos = "liquidacao.id in (${idLiq.join(', ')})"
      if(pPagos.equals("S")){
        criterioPagamentos += " and pagamento.data >= $pDataIni and pagamento.data <= $pDataFim"
      }
      
      dadosPagamentosVinculosLiquidacoes = fontePagamentosVinculosLiquidacoes.busca(criterio: criterioPagamentos, campos: "pagamento(id, data, numeroCadastro(numero)), liquidacao(id, numeroCadastro(numero))")
      
      idsPagamentosSemAnulacao = validaAnulacoesPagamentos(dadosPagamentosVinculosLiquidacoes.collect{it.pagamento.id})
      dadosPagamentosVinculosLiquidacoes = dadosPagamentosVinculosLiquidacoes.findAll{it.pagamento.id in (idsPagamentosSemAnulacao)}.sort{a, b -> a.pagamento.data <=> b.pagamento.data}
      
      dadosPagamentosVinculosLiquidacoes.each{ itemPagamentosVinculosLiquidacoes ->
        idLiq = itemPagamentosVinculosLiquidacoes.liquidacao.id
        
        if(mapCompXLiq[idLiq]){
          mapCompXLiq[idLiq].each{ item ->
            chaveAux = [
              idComprovante: item, 
            ]
            
            if(!mapDadosPagamentos[chaveAux]){
              mapDadosPagamentos[chaveAux] = [
                dataPagamento: itemPagamentosVinculosLiquidacoes.pagamento.data.formatar('dd/MM/yyyy'),
                dataPagamentoSorted: itemPagamentosVinculosLiquidacoes.pagamento.data,
                numeroPagamento: itemPagamentosVinculosLiquidacoes.pagamento.numeroCadastro.numero,
              ]
            }
          }
        }
      }
    } 
  }
}

//Mapeamento das Anulações de Liquidação
def validaAnulacoesLiquidacoes(listIdsLiquidacoes, pagos){
  
  //imprimir 'listAnul: ' + listIdsLiquidacoes
  
  listIdsLiquidacoes.collate(100).each{ idLiquidacoes ->
    //imprimir "LIQ: " + idLiquidacoes
    dadosAnulacaoLiquidacoes = fonteAnulacaoLiquidacoes.busca(criterio: "liquidacao.id in (${idLiquidacoes.join(', ')})", campos: "liquidacao(id, valor), anulacao(valor)").each { itemAnulacoesLiquidacoes ->
      //imprimir "ANUL: " + itemAnulacoesLiquidacoes
      chaveAnul = itemAnulacoesLiquidacoes.liquidacao.id
      if(!mapAnuladas[chaveAnul]){
        mapAnuladas[chaveAnul] = [
          valorLiq: itemAnulacoesLiquidacoes.liquidacao.valor, 
          valorAnulado: itemAnulacoesLiquidacoes.anulacao.valor
        ]
      }else{
        mapAnuladas[chaveAnul]["valorAnulado"] += itemAnulacoesLiquidacoes.anulacao.valor
      }
    }
  }
  
  if(pagos){
    listIdsLiquidacoes.removeAll(mapAnuladas.findAll{it.value.valorLiq == it.value.valorAnulado}.collect{it.key})
    return listIdsLiquidacoes
  }else{
    return mapAnuladas.findAll{it.value.valorLiq == it.value.valorAnulado}.collect{it.key}
  }
}

//Mapeamento das Anulações de Pagamento
def validaAnulacoesPagamentos(idsPagamentos){
  mapPagamentosAnulados = [:]
  idsPagamentos.collate(100).each{ idsPags ->
    
    dadosAnulacoesPagamentos = fonteAnulacoesPagamentosEmpenhos.busca(criterio: "pagamento.id in (${idsPags.join(', ')})", campos: "anulacao(data, valor), pagamento(data, valorTotalPagamento, id)").each{ itemAnulacoesPagamentos ->
      
      chave = itemAnulacoesPagamentos.pagamento.id
      
      if(!mapPagamentosAnulados[chave]){
        mapPagamentosAnulados[chave] = [
          idPagamento: itemAnulacoesPagamentos.pagamento.id,
          dataAnulacao: itemAnulacoesPagamentos.anulacao.data,
          valorPagamento: itemAnulacoesPagamentos.pagamento.valorTotalPagamento,
          valorAnulado: itemAnulacoesPagamentos.anulacao.valor,
        ]
      }else{
        mapPagamentosAnulados[chave]['valorAnulado'] += itemAnulacoesPagamentos.anulacao.valor
      }
    }
  }
  
  idsPagamentos.removeAll(mapPagamentosAnulados.findAll{it.value.valorPagamento == it.value.valorAnulado}.collect{it.key})
  
  return idsPagamentos
}

def getTotalizarEventos(pEvento){
  
  inssTotal = [0]
  subcontratadaTotal = [0]
  anos15Total = [0]
  anos20Total = [0]
  anos25Total = [0]
  inssAdicTotal = [0]
  inssRuralTotal = [0]
  ratRuralTotal = [0]
  senarRuralTotal = [0]
  irTotal = [0]
  isentoTotal = [0]
  csllTotal = [0]
  cofinsTotal = [0]
  pisPasepTotal = [0]
  agregadoTotal = [0]
  
  if(pEvento.equals('RP') || pEvento.equals('A')){
    inssTotal = mapComprovantesLiquidacao.collect{it.value.retencoesPrevidenciarias['valorInss']}.sum()
    subcontratadaTotal = mapComprovantesLiquidacao.collect{it.value.retencoesPrevidenciarias['valorSubContratados']}.sum()
    anos15Total = mapComprovantesLiquidacao.collect{it.value.retencoesPrevidenciarias['valor15Anos']}.sum()
    anos20Total = mapComprovantesLiquidacao.collect{it.value.retencoesPrevidenciarias['valor20Anos']}.sum()
    anos25Total = mapComprovantesLiquidacao.collect{it.value.retencoesPrevidenciarias['valor25Anos']}.sum()
    inssAdicTotal = mapComprovantesLiquidacao.collect{it.value.retencoesPrevidenciarias['inssAdicional']}.sum()
    inssRuralTotal = mapComprovantesLiquidacao.collect{it.value.retencoesPrevidenciarias['inssRural']}.sum()
    ratRuralTotal = mapComprovantesLiquidacao.collect{it.value.retencoesPrevidenciarias['ratRural']}.sum()
    senarRuralTotal = mapComprovantesLiquidacao.collect{it.value.retencoesPrevidenciarias['senarRural']}.sum()
  }
  
  if(pEvento.equals('RF') || pEvento.equals('A')){
    irTotal = mapComprovantesLiquidacao.collect{it.value.retencoesFontes['valorImpostoRenda']}.sum()
    isentoTotal = mapComprovantesLiquidacao.collect{it.value.retencoesFontes['valorRendimentoIsento']}.sum()
    csllTotal = mapComprovantesLiquidacao.collect{it.value.retencoesFontes['valorCsll']}.sum()
    cofinsTotal = mapComprovantesLiquidacao.collect{it.value.retencoesFontes['valorCofins']}.sum()
    pisPasepTotal = mapComprovantesLiquidacao.collect{it.value.retencoesFontes['valorPisPasep']}.sum()
    agregadoTotal = mapComprovantesLiquidacao.collect{it.value.retencoesFontes['valorAgregado']}.sum()
  }
  
}

def getReceita(natureza, pessoaFisica, classificacao){
  
  if(pessoaFisica){ //PESSOA FISICA
    
    if(classificacao != 'NA' && classificacao != '-'){
      valor = '188902'
    }else{
      
      switch(natureza){
        case '10001': valor = '56114'; break;
        case '10002': valor = '58807'; break;
        case '10003': valor = '58807'; break;
        case '10004': valor = '356202'; break;
        case '10005': valor = '353302'; break;
        case '10006': valor = '353302'; break;
        case '10008': valor = '520001'; break;
        case '11001': valor = '593606'; break;
        case '11002': valor = '592806'; break;
        case '11003': valor = '189501'; break;
        case '11004': valor = '520406'; break;
        case '11005': valor = '690406'; break;
        case '12002': valor = '322306'; break;
        case '12003': valor = '322306'; break;
        case '12004': valor = '355601'; break;
        case '12005': valor = '357901'; break;
        case '12006': valor = '357901'; break;
        case '12007': valor = '357901'; break;
        case '12008': valor = '689106'; break;
        case '12009': valor = '354001'; break;
        case '12010': valor = '354001'; break;
        case '12011': valor = '354001'; break;
        case '12012': valor = '556506'; break;
        case '12013': valor = '556506'; break;
        case '12014': valor = '556506'; break;
        case '12015': valor = '689106'; break;
        case '12016': valor = '570602'; break;
        case '12017': valor = '805302'; break;
        case '12018': valor = '805302'; break;
        case '12019': valor = '805302'; break;
        case '12020': valor = '805302'; break;
        case '12021': valor = '805302'; break;
        case '12022': valor = '805302'; break;
        case '12023': valor = '805302'; break;
        case '12024': valor = '805302'; break;
        case '12026': valor = '805302'; break;
        case '12027': valor = '805302'; break;
        case '12029': valor = '680002'; break;
        case '12030': valor = '680002'; break;
        case '12031': valor = '681302'; break;
        case '12032': valor = '681302'; break;
        case '12033': valor = '681302'; break;
        case '12034': valor = '523204'; break;
        case '12035': valor = '523204'; break;
        case '12036': valor = '523204'; break;
        case '12037': valor = '523202'; break;
        case '12038': valor = '523202'; break;
        case '12039': valor = '523202'; break;
        case '12040': valor = '92403'; break;
        case '12041': valor = '92403'; break;
        case '12043': valor = '502901'; break;
        case '12044': valor = '503501'; break;
        case '12045': valor = '327706'; break;
        case '12046': valor = '527302'; break;
        case '12047': valor = '846802'; break;
        case '12048': valor = '555702'; break;
        case '12049': valor = '555702'; break;
        case '12050': valor = '555702'; break;
        case '12052': valor = '999999*'; break;
        case '12099': valor = '92403'; break;
        case '13001': valor = '320806'; break;
        case '13002': valor = '320806'; break;
        case '13003': valor = '320806'; break;
        case '13004': valor = '320806'; break;
        case '13005': valor = '320806'; break;
        case '13006': valor = '320806'; break;
        case '13007': valor = '320806'; break;
        case '13008': valor = '320806'; break;
        case '13009': valor = '320806'; break;
        case '13010': valor = '58807'; break;
        case '13011': valor = '320806'; break;
        case '13012': valor = '320806'; break;
        case '13013': valor = '320806'; break;
        case '13014': valor = '320806'; break;
        case '13015': valor = '320806'; break;
        case '13016': valor = '320806'; break;
        case '13017': valor = '320806'; break;
        case '13018': valor = '320806'; break;
        case '13019': valor = '320806'; break;
        case '13020': valor = '320806'; break;
        case '13021': valor = '320806'; break;
        case '13022': valor = '320806'; break;
        case '13023': valor = '320806'; break;
        case '13025': valor = '320806'; break;
        case '13026': valor = '529904'; break;
        case '13098': valor = '320806'; break;
        case '13099': valor = '320806'; break;
        case '14001': valor = '91602'; break;
        case '14002': valor = '91602'; break;
        case '14003': valor = '91602'; break;
        case '14004': valor = '91602'; break;
        case '14005': valor = '91602'; break;
        case '14006': valor = '867302'; break;
        case '14007': valor = '867302'; break;
        case '14008': valor = '938501'; break;
        case '14099': valor = '91602'; break;
        case '16001': valor = '042201'; break;
        case '16002': valor = '048101'; break;
        case '16004': valor = '942701'; break;
        case '16005': valor = '047304'; break;
        case '16006': valor = '042205'; break;
        default: valor = '999999*';
      }
    }
  }else{ //PESSOA JURIDICA
    switch (natureza) {
      case '11001': valor = '593606'; break;
      case '11002': valor = '592806'; break;
      case '11003': valor = '189501'; break;
      case '11004': valor = '520406'; break;
      case '12016': valor = '570602'; break;
      case '12017': valor = '342602'; break;
      case '12018': valor = '342602'; break;
      case '12019': valor = '342602'; break;
      case '12020': valor = '342602'; break;
      case '12021': valor = '342602'; break;
      case '12022': valor = '342602'; break;
      case '12023': valor = '342602'; break;
      case '12024': valor = '342602'; break;
      case '12025': valor = '342602'; break;
      case '12026': valor = '342602'; break;
      case '12027': valor = '342602'; break;
      case '12028': valor = '342602'; break;
      case '12029': valor = '680002'; break;
      case '12030': valor = '680002'; break;
      case '12031': valor = '681302'; break;
      case '12032': valor = '681302'; break;
      case '12033': valor = '681302'; break;
      case '12034': valor = '523204'; break;
      case '12035': valor = '523204'; break;
      case '12036': valor = '523204'; break;
      case '12037': valor = '523202'; break;
      case '12038': valor = '523202'; break;
      case '12039': valor = '523202'; break;
      case '12040': valor = '092403'; break;
      case '12041': valor = '092403'; break;
      case '12043': valor = '502901'; break;
      case '12044': valor = '503501'; break;
      case '12045': valor = '327706'; break;
      case '12046': valor = '527302'; break;
      case '12047': valor = '846802'; break;
      case '12048': valor = '555702'; break;
      case '12049': valor = '555702'; break;
      case '12050': valor = '555702'; break;
      case '12051': valor = '369901'; break;
      case '12052': valor = '999999*'; break;
      case '12099': valor = '092403'; break;
      case '13002': valor = '947801'; break;
      case '13003': valor = '947801'; break;
      case '13004': valor = '048101'; break;
      case '13005': valor = '947801'; break;
      case '13006': valor = '947801'; break;
      case '13007': valor = '048101'; break;
      case '13008': valor = '942701'; break;
      case '13009': valor = '042201'; break;
      case '13010': valor = '042202'; break;
      case '13011': valor = '042203'; break;
      case '13012': valor = '942701'; break;
      case '13013': valor = '519201'; break;
      case '13014': valor = '942701'; break;
      case '13015': valor = '042201'; break;
      case '13016': valor = '042201'; break;
      case '13017': valor = '048101'; break;
      case '13018': valor = '942701'; break;
      case '13019': valor = '942701'; break;
      case '13020': valor = '048101'; break;
      case '13021': valor = '048101'; break;
      case '13022': valor = '048101'; break;
      case '13023': valor = '048101'; break;
      case '13024': valor = '047303'; break;
      case '13025': valor = '942701'; break;
      case '13026': valor = '529904'; break;
      case '13098': valor = '042201'; break;
      case '13099': valor = '942701'; break;
      case '14001': valor = '091602'; break;
      case '14002': valor = '091602'; break;
      case '14003': valor = '091602'; break;
      case '14004': valor = '091602'; break;
      case '14005': valor = '091602'; break;
      case '14006': valor = '867302'; break;
      case '14007': valor = '867302'; break;
      case '14008': valor = '938502'; break;
      case '14099': valor = '091602'; break;
      case '15001': valor = '328006'; break;
      case '15002': valor = '170806'; break;
      case '15003': valor = '170806'; break;
      case '15004': valor = '170806'; break;
      case '15005': valor = '170806'; break;
      case '15006': valor = '170806'; break;
      case '15007': valor = '170806'; break;
      case '15008': valor = '170806'; break;
      case '15009': valor = '170806'; break;
      case '15010': valor = '170806'; break;
      case '15011': valor = '170806'; break;
      case '15012': valor = '170806'; break;
      case '15013': valor = '170806'; break;
      case '15014': valor = '170806'; break;
      case '15015': valor = '170806'; break;
      case '15016': valor = '170806'; break;
      case '15017': valor = '170806'; break;
      case '15018': valor = '170806'; break;
      case '15019': valor = '170806'; break;
      case '15020': valor = '170806'; break;
      case '15021': valor = '170806'; break;
      case '15022': valor = '170806'; break;
      case '15023': valor = '170806'; break;
      case '15024': valor = '170806'; break;
      case '15025': valor = '170806'; break;
      case '15026': valor = '170806'; break;
      case '15027': valor = '170806'; break;
      case '15028': valor = '170806'; break;
      case '15029': valor = '170806'; break;
      case '15030': valor = '170806'; break;
      case '15031': valor = '170806'; break;
      case '15032': valor = '170806'; break;
      case '15033': valor = '170806'; break;
      case '15034': valor = '170806'; break;
      case '15035': valor = '170806'; break;
      case '15036': valor = '170806'; break;
      case '15037': valor = '170806'; break;
      case '15038': valor = '170806'; break;
      case '15039': valor = '170806'; break;
      case '15040': valor = '170806'; break;
      case '15041': valor = '170806'; break;
      case '15042': valor = '170806'; break;
      case '15043': valor = '170806'; break;
      case '15044': valor = '170806'; break;
      case '15045': valor = '170806'; break;
      case '15046': valor = '170806'; break;
      case '15047': valor = '594406'; break;
      case '15048': valor = '999999*'; break;
      case '15050': valor = '170806'; break;
      case '15051': valor = '170806'; break;
      case '15052': valor = '804506'; break;
      case '15099': valor = '170806'; break;
      case '17001': valor = '625605'; break;
      case '17002': valor = '625605'; break;
      case '17003': valor = '625605'; break;
      case '17004': valor = '625605'; break;
      case '17005': valor = '625605'; break;
      case '17006': valor = '625605'; break;
      case '17007': valor = '625605'; break;
      case '17008': valor = '625605'; break;
      case '17009': valor = '625605'; break;
      case '17010': valor = '625605'; break;
      case '17011': valor = '625605'; break;
      case '17012': valor = '625605'; break;
      case '17013': valor = '625605'; break;
      case '17014': valor = '625605'; break;
      case '17015': valor = '625605'; break;
      case '17016': valor = '625605'; break;
      case '17017': valor = '625605'; break;
      case '17018': valor = '625605'; break;
      case '17019': valor = '625605'; break;
      case '17020': valor = '625605'; break;
      case '17021': valor = '625605'; break;
      case '17022': valor = '625605'; break;
      case '17023': valor = '625605'; break;
      case '17024': valor = '625605'; break;
      case '17025': valor = '328006'; break;
      case '17026': valor = '625605'; break;
      case '17027': valor = '625605'; break;
      case '17028': valor = '625605'; break;
      case '17029': valor = '625605'; break;
      case '17030': valor = '625605'; break;
      case '17031': valor = '625605'; break;
      case '17032': valor = '625605'; break;
      case '17033': valor = '625605'; break;
      case '17034': valor = '625605'; break;
      case '17035': valor = '625605'; break;
      case '17036': valor = '625605'; break;
      case '17037': valor = '625605'; break;
      case '17038': valor = '999999*'; break;
      case '17039': valor = '999999*'; break;
      case '17040': valor = '625605'; break;
      case '17041': valor = '625605'; break;
      case '17042': valor = '625605'; break;
      case '17043': valor = '625605'; break;
      case '17044': valor = '999999*'; break;
      case '17045': valor = '328006'; break;
      case '17046': valor = '625605'; break;
      case '17047': valor = '625605'; break;
      case '17048': valor = '999999*'; break;
      case '17049': valor = '625605'; break;
      case '17050': valor = '999999*'; break;
      case '17099': valor = '625605'; break;
      case '18001': valor = '999999*'; break;
      case '18002': valor = '999999*'; break;
      case '18003': valor = '999999*'; break;
      case '18004': valor = '999999*'; break;
      case '18005': valor = '999999*'; break;
      case '18006': valor = '999999*'; break;
      case '18008': valor = '999999*'; break;
      case '20001': valor = '999999*'; break;
      case '20002': valor = '999999*'; break;
      case '20003': valor = '999999*'; break;
      case '20004': valor = '999999*'; break;
      case '20005': valor = '999999*'; break;
      case '20006': valor = '999999*'; break;
      case '20007': valor = '999999*'; break;
      case '20008': valor = '999999*'; break;
      case '20009': valor = '999999*'; break;
      default: valor = '999999*';
    }
  }  
  return valor
}

def getInfoDeducao(tipoDeducao, relacaoDependencia, nomePlano){
  
  descricao = ''
  
  switch(tipoDeducao.key){
    case 'PREVIDENCIA_OFICIAL': descricao = "Previdência oficial";break;
    case 'PREVIDENCIA_PRIVADA': descricao = "Previdência privada";break;
    case 'FAPI': descricao = "Fundo de aposentadoria programada individual - Fapi";break;
    case 'FUNPRESP': descricao = "Fundação de previdência complementar do servidor público - Funpresp";break;
    case 'PENSAO_ALIMENTICIA': descricao = "Pensão alimentícia - ${getRelacaoDependencia(relacaoDependencia)}";break;
    case 'DEPENDENTES': descricao = "Dependentes - ${getRelacaoDependencia(relacaoDependencia)}";break;
    case 'DESCONTO_SIMPLIFICADO_MENSAL': descricao = "Desconto simplificado mensal";break;
    case 'PLANO_SAUDE': descricao = "Plano de Saúde - $nomePlano";break;
  }
  
  return descricao
}

def getRelacaoDependencia(relacaoDependencia){
  
  descricao = ''
  
  switch(relacaoDependencia.key){
    case 'CONJUGE': descricao = "Cônjuge";break;
    case 'COMPANHEIRO': descricao = "Companheiro(a) com o(a) qual tenha filho ou viva há mais de 5 (cinco) anos ou possua declaração de união estável";break;
    case 'FILHO_ENTEADO': descricao = "Filho(a) ou enteado(a)";break;
    case 'IRMAO_NETO_BISNETO': descricao = "Irmão(ã), neto(a) ou bisneto(a) sem arrimo dos pais, do(a) qual detenha a guarda judicial do(a) qual detenha a guarda judicial";break;
    case 'PAIS_AVOS_BISAVOS': descricao = "Pais, avós e bisavós";break;
    case 'MENOR_POBRE': descricao = "Menor pobre do qual detenha a guarda judicial";break;
    case 'INCAPAZ': descricao = "A pessoa absolutamente incapaz, da qual seja tutor ou curador";break;
    case 'EX_CONJUGE': descricao = "Ex-cônjuge";break;
    case 'AGREGADO': descricao = "Agregado/Outros";break;
  }
  
  return descricao
}

def getDescricao(param) {
  if (param) {
    return param.description
  }
  return "-"
}

def getValor(param) {
  if (param) {
    return param.value
  }
  return "-"
}

// ------------------------------------------------ FIM FUNÇÕES AUXILIARES ------------------------------------------------ //

//ROTINAS AUXIALIRES DE ORDENAÇÃO E AGRUPAMENTOS
mapRendimentos = mapRendimentos.sort{a, b -> a.value.get('natureza') <=> b.value.get('natureza')}

if(pAgrupar){
  mapComprovantesLiquidacao = mapComprovantesLiquidacao.sort{a, b -> a.value.get(pAgrupar) <=> b.value.get(pAgrupar)?:a.value.get(pOrdenar) <=> b.value.get(pOrdenar)?:a.value.get('numComprov') <=> b.value.get('numComprov')}
}else{
  mapComprovantesLiquidacao = mapComprovantesLiquidacao.sort{a, b -> a.value.get(pOrdenar) <=> b.value.get(pOrdenar) ?: a.value.get('numComprov') <=> b.value.get('numComprov')}
}

// -------------------------------------------------- INSERIR DADOS FONTE ------------------------------------------------- //

mapComprovantesLiquidacao.each{chave, valor ->
  
  if((pCredor && !valor.retencoesFontes && !valor.retencoesPrevidenciarias) || (!valor.retencoesFontes && !valor.retencoesPrevidenciarias) || (pEvento.equals('RP') && !valor.retencoesPrevidenciarias) || (pEvento.equals('RF') && !valor.retencoesFontes)){
    return
  }
  
  sorted = valor.retencoesFontes.sort{a, b -> a.eventoReinf <=> b.eventoReinf}
  
  valor.retencoesFontes = sorted
  valor.tabelaNaturezas = mapRendimentos.findAll{it.value.valor > 0}.values()
  valor.resumoValorTotal = resumoValorTotal
  valor << [
    inssTotal: inssTotal ? inssTotal.sum() : 0,
    subcontratadaTotal: subcontratadaTotal ? subcontratadaTotal.sum() : 0,
    anos15Total: anos15Total ? anos15Total.sum() : 0,
    anos20Total: anos20Total ? anos20Total.sum() : 0,
    anos25Total: anos25Total ? anos25Total.sum() : 0,
    inssAdicTotal: inssAdicTotal ? inssAdicTotal.sum() : 0,
    inssRuralTotal: inssRuralTotal ? inssRuralTotal.sum() : 0,
    ratRuralTotal: ratRuralTotal ? ratRuralTotal.sum() : 0,
    senarRuralTotal: senarRuralTotal ? senarRuralTotal.sum() : 0,
    irTotal: irTotal ? irTotal.sum() : 0,
    isentoTotal: isentoTotal ? isentoTotal.sum() : 0,
    csllTotal: csllTotal ? csllTotal.sum() : 0,
    cofinsTotal: cofinsTotal ? cofinsTotal.sum() : 0,
    pisPasepTotal: pisPasepTotal ? pisPasepTotal.sum() : 0,
    agregadoTotal: agregadoTotal ? agregadoTotal.sum() : 0,
  ]
  
  //imprimir 'linha: ' + valor
  fonte.inserirLinha(valor)  
}

retornar fonte