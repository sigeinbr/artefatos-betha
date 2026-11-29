esquema = [
  agrupador: Esquema.caracter,
  agrupadorDesc: Esquema.caracter,
  idDespesaExtra: Esquema.caracter,
  dtPagtoDespesaExtra: Esquema.caracter,
  numeroDespesaExtra: Esquema.caracter,
  valorDespesaExtra: Esquema.numero,
  valorPagoDespesaExtra: Esquema.numero,
  dataDespesaExtra: Esquema.caracter,
  credorDespesaExtra: Esquema.caracter,
  cpfCnpjCredorDespesaExtra: Esquema.caracter,
  especificacaoDespesaExtra: Esquema.caracter,
  
  
  nomeCredorOrigem: Esquema.caracter,
  numeroLiquidacaoOrigem: Esquema.caracter,
  cpfCnpjCredorOrigem: Esquema.caracter,
  valorLiquidacaoOrigem: Esquema.numero,
  valorRetencaoOrigem: Esquema.numero,
  numeroComprovanteOrigem: Esquema.caracter,
  naturezaRendimentoCredorOrigem: Esquema.caracter,
  
  tabelaNaturezas:   	Esquema.objeto([
    natureza:		 	Esquema.caracter,
    receita:			Esquema.caracter,
    valor:		     	Esquema.numero,
  ]),
  
  resumoValorTotal: Esquema.numero,
]

//Fontes
fonte = Dados.dinamico.v2.novo(esquema)
fonteDespesasExtras = Dados.contabilidade.v1.despesasExtras;
fonteComprovantesDespesasExtras = Dados.contabilidade.v1.comprovantes.despesasExtras;
fonteOrigensClassificacoesDespesasExtras = Dados.contabilidade.v1.origensClassificacoesDespesasExtras;
fonteParametrosOrcamentarios = Dados.contabilidade.v1.parametrosOrcamentarios;
fonteComprovantesLiquidacoes = Dados.contabilidade.v1.comprovantesLiquidacoes;

//Parâmetros
pEntidade = parametros.pEntidade.selecionados.valor
pDataInicial = parametros.pDataInicial?.valor?.format("yyyy-MM-dd")
pDataFinal = parametros.pDataFinal?.valor?.format("yyyy-MM-dd")
pDataFinalAno = parametros.pDataFinal?.valor?.ano
pDataPagamentoInicial = parametros.pDataPagamentoInicial?.valor?.format("yyyy-MM-dd")
pDataPagamentoFinal = parametros.pDataPagamentoFinal?.valor?.format("yyyy-MM-dd")
pCredorDespesa = parametros.pCredorDespesa.selecionados?.valor
pCredor = parametros.pCredor.selecionados?.valor?.collect{ it.toLong() }
pRetencao = parametros.pRetencao.selecionados
pAgrupar = parametros.pAgrupar.selecionado?.valor
pNatureza = parametros.pNatureza.selecionados?.valor.collect{it.toString()}

if(pDataFinalAno){
  criterioParametros = "exercicio.ano = $pDataFinalAno"
}else{
  criterioParametros = "exercicio.ano = ${Datas.hoje().ano}"
}

estagioEfetivacaoRetencao = fonteParametrosOrcamentarios.busca(campos: "estagioEfetivacaoRetencao", criterio: criterioParametros).collect{ it.estagioEfetivacaoRetencao }[0]

camposOrigensClassificacoesDespesasExtras = "pagamentoOrigem(empenho(credor(id, nome, credorJuridica(id, pessoaJuridica(cnpj)), credorFisica(id, pessoaFisica(cpf)), credorReinf(naturezaRendimento, origemNaturezaRendimento))),id, valorTotalPagamento, numeroCadastro(numero)), recursoVinculo(valor), classificacaoDespesaExtra(retencao(id, descricao), despesaExtra(id, numeroCadastro(numero), credor(tipo, id,nome, credorJuridica(pessoaJuridica(cnpj)), credorFisica(pessoaFisica(cpf))))), id, liquidacaoOrigem(empenho(credor(id, nome, credorJuridica(id, pessoaJuridica(cnpj)), credorFisica(id, pessoaFisica(cpf)), credorReinf(naturezaRendimento, origemNaturezaRendimento))),id, valor, numeroCadastro(numero))"

//Critérios
criterioDespesasExtras = "entidade.id in (${pEntidade.join(', ')})"

if(pDataInicial){
  criterioDespesasExtras += " and data >= $pDataInicial"
}

if(pDataFinal){
  criterioDespesasExtras += " and data <= $pDataFinal"
}

if(pDataPagamentoInicial){
  criterioDespesasExtras += " and baixa.data >= $pDataPagamentoInicial"
}

if(pDataPagamentoFinal){
  criterioDespesasExtras += " and baixa.data <= $pDataPagamentoFinal"
}

if(pCredorDespesa){
  criterioDespesasExtras += " and credor.id in (${pCredorDespesa.join(',')})"
}

mapDespesas = [:]
mapNaturezas = [:]
mapGeralDE = [:]

idsDespesasExtrasComOrigem = []

camposDespesasExtras = "especificacao, entidade(id), data, id, valor, paga, baixa(data), numeroCadastro(numero), credor(id, nome, tipo, credorReinf(naturezaRendimento), credorFisica(pessoaFisica(cpf), credor(nome)), credorJuridica(pessoaJuridica(cnpj), credor(nome)))"

dadosDespesasExtras = fonteDespesasExtras.busca(campos: camposDespesasExtras, criterio: criterioDespesasExtras)

idsDespesasExtras = dadosDespesasExtras.collect{ it.id }

//mapGeralDE = dadosDespesasExtras.groupBy{ it.id }.collectEntries{chave, valor -> [(chave): valor]}

fonteDE = dadosDespesasExtras.groupBy{ it.id }.collect{chave, valor -> 
  
  for(it in valor){
    mapGeralDE[chave] = [
      id: it.id,
      numeroDespesa: it.numeroCadastro.numero,
      credor: it.credor.nome,
      cpfCnpjCredor: it.credor.tipo == 'JURIDICA' ? formataCpfCnpj(it.credor.credorJuridica.pessoaJuridica.cnpj) : formataCpfCnpj(it.credor.credorFisica.pessoaFisica.cpf),
      data: it.data.format("dd/MM/yyyy"),
      dtPagto: it.baixa.data.ano == 1800 ? "Em aberto" : it.baixa.data.format("dd/MM/yyyy"),
      dtPagtoSort: it.baixa.data,
      valorPago: it.paga ? it.valor : 0,
      valor: it.valor,
      especificacao: it.especificacao ?: ""
      //naturezaRendimentoCredor: it.credor.credorReinf.naturezaRendimento ? getValor(it.credor.credorReinf.naturezaRendimento) :  '-',
    ]
  }
}

dadosOrigensClassificacoesDespesasExtras = []

idsDespesasExtras.collate(100).each{ idDespesas ->
  
  criterioOrigensClassificacoesDespesasExtras = "classificacaoDespesaExtra.despesaExtra.id in (${idDespesas.join(',')})"  
  
  if(pRetencao){
    criterioOrigensClassificacoesDespesasExtras += " and classificacaoDespesaExtra.retencao.id in (${pRetencao.join(',')})"
  }
  
  dadosOrigensClassificacoesDespesasExtras += fonteOrigensClassificacoesDespesasExtras.busca(campos: camposOrigensClassificacoesDespesasExtras, criterio: criterioOrigensClassificacoesDespesasExtras)  
}


idsLiquidacoesOrigem = dadosOrigensClassificacoesDespesasExtras.collect{it.liquidacaoOrigem.id}.unique()
idsPagamentosOrigem = dadosOrigensClassificacoesDespesasExtras.collect{it.pagamentoOrigem.id}.unique()

    numeroComprovanteOrigem = []
    mapComprovantes = [:]

    if(!idsLiquidacoesOrigem.isEmpty()){
      
        idsLiquidacoesOrigem.collate(100).each{ idLiq ->
        
        dadosComprovantesLiquidacoes = fonteComprovantesLiquidacoes.busca(criterio: "liquidacao.id in (${idLiq.join(', ')})", campos: "liquidacao(id), comprovanteVinculo(comprovante(numero))").each{ itemComprovantesLiquidacoes ->
          
          chave = itemComprovantesLiquidacoes.liquidacao.id
          
          if(!mapComprovantes[chave]){
            mapComprovantes[chave] = [itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.numero]
          }else{
            mapComprovantes[chave] << itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.numero
          }
        }     
      }
    }
    
    if(!idsPagamentosOrigem.isEmpty()){
      fontePagamentosVinculosLiquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
      
      mapPagXLiq = fontePagamentosVinculosLiquidacoes.busca(criterio: "pagamento.id in (${idsPagamentosOrigem.join(', ')})", campos: "pagamento(id), liquidacao(id)").collectEntries{
        [
          (it.liquidacao.id): it.pagamento.id
        ]
      }
 
      mapPagXLiq.keySet().collate(100).each{ idLiq ->
        
        dadosComprovantesLiquidacoes = fonteComprovantesLiquidacoes.busca(criterio: "liquidacao.id in (${idLiq.join(', ')})", campos: "liquidacao(id), comprovanteVinculo(comprovante(numero))").each{ itemComprovantesLiquidacoes ->
          
          chave = mapPagXLiq[itemComprovantesLiquidacoes.liquidacao.id]
          
          if(!mapComprovantes[chave]){
            mapComprovantes[chave] = [itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.numero]
          }else{
            mapComprovantes[chave] << itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.numero
          }
        }     
      } 
    }

  dadosOrigensClassificacoesDespesasExtras.each{ itemOrigensExtras ->

    if(pNatureza){ 
      if(!(itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorReinf.naturezaRendimento.value in (pNatureza)) && !(itemOrigensExtras.pagamentoOrigem.empenho.credor.credorReinf.naturezaRendimento.value in (pNatureza))){
        return
      } 
    }
    
    idFisicaCredorOrigem = null
    idDocumentoLiquidacao = 0
    idDocumentoPagamento = 0
    
    if(estagioEfetivacaoRetencao == "LIQUIDACAO"){
      
      if(pCredor && !(pCredor.contains(itemOrigensExtras.liquidacaoOrigem.empenho.credor.id))){
        return
      }
      
      idDocumento = itemOrigensExtras.liquidacaoOrigem.id
      
      //DADOS CREDOR
      nomeCredor = itemOrigensExtras.liquidacaoOrigem.empenho.credor.nome
      numeroLiquidacao = itemOrigensExtras.liquidacaoOrigem.numeroCadastro.numero + ' (L)'
      valorLiquidacao = itemOrigensExtras.liquidacaoOrigem.valor
      
      cpfCnpjCredor = itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorJuridica.id ? itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorJuridica.pessoaJuridica.cnpj : itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorFisica.pessoaFisica.cpf
      
      idFisicaCredorOrigem = itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorFisica.id
      
      naturezaRendimentoCredorOrigem = itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorReinf.naturezaRendimento ? itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorReinf.naturezaRendimento.value : ''
      origemNaturezaRendimentoCredorOrigem = itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorReinf.origemNaturezaRendimento ? itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorReinf.origemNaturezaRendimento.value : ''
      
    }else if(estagioEfetivacaoRetencao == "PAGAMENTO" ){
      
      if(pCredor && !(pCredor.contains(itemOrigensExtras.pagamentoOrigem.empenho.credor.id))){
        return
      }
      
      idDocumento = itemOrigensExtras.pagamentoOrigem.id
      
      //DADOS CREDOR
      nomeCredor = itemOrigensExtras.pagamentoOrigem.empenho.credor.nome
      numeroLiquidacao = itemOrigensExtras.pagamentoOrigem.numeroCadastro.numero + ' (P)'
      valorLiquidacao = itemOrigensExtras.pagamentoOrigem.valorTotalPagamento
      
      cpfCnpjCredor = itemOrigensExtras.pagamentoOrigem.empenho.credor.credorJuridica.id ? itemOrigensExtras.pagamentoOrigem.empenho.credor.credorJuridica.pessoaJuridica.cnpj : itemOrigensExtras.pagamentoOrigem.empenho.credor.credorFisica.pessoaFisica.cpf
      
      idFisicaCredorOrigem = itemOrigensExtras.pagamentoOrigem.empenho.credor.credorFisica.id
      
      naturezaRendimentoCredorOrigem = itemOrigensExtras.pagamentoOrigem.empenho.credor.credorReinf.naturezaRendimento ? itemOrigensExtras.pagamentoOrigem.empenho.credor.credorReinf.naturezaRendimento.value : ''
      origemNaturezaRendimentoCredorOrigem = itemOrigensExtras.pagamentoOrigem.empenho.credor.credorReinf.origemNaturezaRendimento ? itemOrigensExtras.pagamentoOrigem.empenho.credor.credorReinf.origemNaturezaRendimento.value : ''
      
    }else{
      
      if(pCredor && !(pCredor.contains(itemOrigensExtras.pagamentoOrigem.empenho.credor.id)) && !(pCredor.contains(itemOrigensExtras.liquidacaoOrigem.empenho.credor.id))){
        return
      }
      
      idDocumento = itemOrigensExtras.liquidacaoOrigem.id ?: itemOrigensExtras.pagamentoOrigem.id
      
      //DADOS CREDOR
      nomeCredor = itemOrigensExtras.pagamentoOrigem.empenho.credor.nome ?: itemOrigensExtras.liquidacaoOrigem.empenho.credor.nome
      numeroLiquidacao = itemOrigensExtras.pagamentoOrigem.numeroCadastro.numero ? (itemOrigensExtras.pagamentoOrigem.numeroCadastro.numero + ' (P)') : itemOrigensExtras.liquidacaoOrigem.numeroCadastro.numero + ' (L)'
      valorLiquidacao = itemOrigensExtras.pagamentoOrigem.valorTotalPagamento ?: itemOrigensExtras.liquidacaoOrigem.valor
      naturezaRendimentoCredorOrigem = itemOrigensExtras.pagamentoOrigem.empenho.credor.credorReinf.naturezaRendimento ? itemOrigensExtras.pagamentoOrigem.empenho.credor.credorReinf.naturezaRendimento.value : itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorReinf.naturezaRendimento ? itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorReinf.naturezaRendimento.value : ''
      origemNaturezaRendimentoCredorOrigem = itemOrigensExtras.pagamentoOrigem.empenho.credor.credorReinf.origemNaturezaRendimento ? itemOrigensExtras.pagamentoOrigem.empenho.credor.credorReinf.origemNaturezaRendimento.value : itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorReinf.origemNaturezaRendimento ? itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorReinf.origemNaturezaRendimento.value : ''
      
      if(itemOrigensExtras.pagamentoOrigem.empenho.credor.credorJuridica.id || itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorJuridica.id){
        cpfCnpjCredor = itemOrigensExtras.pagamentoOrigem.empenho.credor.credorJuridica.pessoaJuridica.cnpj ?: itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorJuridica.pessoaJuridica.cnpj
      }else{
        cpfCnpjCredor = itemOrigensExtras.pagamentoOrigem.empenho.credor.credorFisica.pessoaFisica.cpf ?: itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorFisica.pessoaFisica.cpf
      }
      
      idFisicaCredorOrigem = itemOrigensExtras.liquidacaoOrigem.empenho.credor.credorFisica.id ?: itemOrigensExtras.pagamentoOrigem.empenho.credor.credorFisica.id
      
    }
    
    idsDespesasExtrasComOrigem << itemOrigensExtras.classificacaoDespesaExtra.despesaExtra.id
    
    chaveOrigem = itemOrigensExtras.id
    idDespesaExtra = itemOrigensExtras.classificacaoDespesaExtra.despesaExtra.id
    
    if(pAgrupar.equals('C')){
      agrupador = mapGeralDE[idDespesaExtra].credor
      agrupadorSort = mapGeralDE[idDespesaExtra].credor
      agrupadorDesc = 'Credor da Despesa Extra'
    }else if (pAgrupar.equals('D')){
      agrupador = mapGeralDE[idDespesaExtra].dtPagto
      agrupadorSort = mapGeralDE[idDespesaExtra].dtPagtoSort
      agrupadorDesc = 'Data de Pagamento'
    }else if (pAgrupar.equals('CO')){
      agrupador = nomeCredor
      agrupadorSort = nomeCredor
      agrupadorDesc = 'Credor da Origem'
    }else{
      agrupador = ''
      agrupadorDesc = ''
      agrupadorSort = ''
    }

    mapDespesas[chaveOrigem] = [
      agrupador: agrupador,
      agrupadorSort: agrupadorSort,
      agrupadorDesc: agrupadorDesc,
      origem: 's',
      nomeCredorOrigem: nomeCredor,
      idFisicaCredorOrigem: idFisicaCredorOrigem,
      cpfCnpjCredorOrigem: formataCpfCnpj(cpfCnpjCredor),
      numeroLiquidacaoOrigem: numeroLiquidacao,
      valorLiquidacaoOrigem: valorLiquidacao,
      valorRetencaoOrigem: itemOrigensExtras.recursoVinculo.valor,
      idDespesaExtra: mapGeralDE[idDespesaExtra].id,
      numeroDespesaExtra: mapGeralDE[idDespesaExtra].numeroDespesa,
      credorDespesaExtra: mapGeralDE[idDespesaExtra].credor,
      cpfCnpjCredorDespesaExtra: mapGeralDE[idDespesaExtra].cpfCnpjCredor,
      dataDespesaExtra: mapGeralDE[idDespesaExtra].data,
      dtPagtoDespesaExtra: mapGeralDE[idDespesaExtra].dtPagto,
      valorPagoDespesaExtra: mapGeralDE[idDespesaExtra].valorPago,
      valorDespesaExtra: mapGeralDE[idDespesaExtra].valor,
      naturezaRendimentoCredorOrigem: naturezaRendimentoCredorOrigem, 
      origemNaturezaRendimentoCredorOrigem: origemNaturezaRendimentoCredorOrigem,
      numeroComprovanteOrigem: mapComprovantes[idDocumento]?.join(', '),
      resumoValorTotal: 0,
      especificacaoDespesaExtra: mapGeralDE[idDespesaExtra].especificacao
    ]
  }


if(!pRetencao && !pNatureza && !pCredor){ //Só irá buscar despesas sem origens caso o parâmetro Retenção, Credor e Natureza não estejam preenchidos
  dadosDespesasExtrasSemOrigem = dadosDespesasExtras.findAll{!(it.id in (idsDespesasExtrasComOrigem))}
  
  dadosDespesasExtrasSemOrigem.each{ itemDespesasExtras -> 
    
    chaveDespesa = itemDespesasExtras.id
    
    if(pAgrupar.equals('C')){
      agrupador = mapGeralDE[chaveDespesa].credor
      agrupadorSort = mapGeralDE[chaveDespesa].credor
      agrupadorDesc = 'Credor da Despesa Extra'
    }else if (pAgrupar.equals('D')){
      agrupador = mapGeralDE[chaveDespesa].dtPagto
      agrupadorSort = mapGeralDE[chaveDespesa].dtPagtoSort
      agrupadorDesc = 'Data de Pagamento'
    }else if (pAgrupar.equals('CO')){
      agrupador = ''//mapGeralDE[chaveDespesa].dtPagto
      agrupadorSort = ''
      agrupadorDesc = ''//'Credor da Origem'
    }else{
      agrupador = ''
      agrupadorDesc = ''
      agrupadorSort = ''
    }
    
    mapDespesas[chaveDespesa] = [
      agrupador: agrupador,
      agrupadorSort: agrupadorSort,
      agrupadorDesc: agrupadorDesc,
      origem: 'n',
      nomeCredorOrigem: '',
      idFisicaCredorOrigem: '',
      cpfCnpjCredorOrigem: '',
      numeroLiquidacaoOrigem: '',
      valorLiquidacaoOrigem: 0.0,
      valorRetencaoOrigem: 0.0,
      idDespesaExtra: itemDespesasExtras.id,
      numeroDespesaExtra: itemDespesasExtras.numeroCadastro.numero,
      credorDespesaExtra: itemDespesasExtras.credor.nome,
      cpfCnpjCredorDespesaExtra: mapGeralDE[chaveDespesa].cpfCnpjCredor,
      dataDespesaExtra: itemDespesasExtras.data.format("dd/MM/yyyy"),
      dtPagtoDespesaExtra: itemDespesasExtras.baixa.data.ano == 1800 ? "Em aberto" : itemDespesasExtras.baixa.data.format("dd/MM/yyyy"),
      valorPagoDespesaExtra: itemDespesasExtras.paga ? itemDespesasExtras.valor : 0,
      valorDespesaExtra: itemDespesasExtras.valor,
      naturezaRendimentoCredorOrigem: '',
      origemNaturezaRendimentoCredorOrigem: '',
      numeroComprovanteOrigem: '',
      resumoValorTotal: 0,
      especificacaoDespesaExtra: mapGeralDE[itemDespesasExtras.id]?.especificacao?:""

    ]
  }
}

//Agrupamentos
if(pAgrupar){
  mapDespesas = mapDespesas.sort{a, b -> a.value.get('agrupadorSort') <=> b.value.get('agrupadorSort') ?: a.value.get('numeroDespesaExtra') <=> b.value.get('numeroDespesaExtra') ?: a.value.get('numeroLiquidacaoOrigem') <=> b.value.get('numeroLiquidacaoOrigem')}
}else{
  mapDespesas = mapDespesas.sort{a, b -> a.value.get('numeroDespesaExtra') <=> b.value.get('numeroDespesaExtra') ?: a.value.get('numeroLiquidacaoOrigem') <=> b.value.get('numeroLiquidacaoOrigem')}
}

mapNaturezas = mapDespesas.values().groupBy{it.naturezaRendimentoCredorOrigem}.collectEntries{chave, valor -> 
  [
    (chave): [
      natureza: chave, 
      receita: getReceita(chave, valor.idFisicaCredorOrigem, valor.origemNaturezaRendimentoCredorOrigem),
      valor: valor.sum{it.valorPagoDespesaExtra}]
  ]
}

resumoValorTotal = mapNaturezas.findAll{it.value.valor > 0}.values().valor.sum()

mapNaturezas = mapNaturezas.sort{a, b -> a.value.get('natureza') <=> b.value.get('natureza')}

mapDespesas.each{k, v ->
  
  v.tabelaNaturezas = mapNaturezas.findAll{it.value.valor > 0}.values()
  v.resumoValorTotal = resumoValorTotal
  
  fonte.inserirLinha(v)
}

retornar fonte


//Funções
def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj) {
    if (pCpfCnpj.length() == 11) {
      return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return ""
}

def getValor(param) {
  if (param) {
    return param.value
  }
  return "-"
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