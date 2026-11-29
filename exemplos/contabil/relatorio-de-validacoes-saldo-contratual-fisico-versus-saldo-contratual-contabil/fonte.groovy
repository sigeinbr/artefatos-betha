utilitarios = importar "utilitarios_contabil_cloud" 

esquema = [
  fornecedor: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  
  saldoContabil: Esquema.numero,
  saldoContratos: Esquema.numero,
  
  dadosContabil: Esquema.objeto([
    contaContabil: Esquema.caracter,
    saldoAnterior: Esquema.numero,
    vlDebito: Esquema.numero,
    vlCredito: Esquema.numero,
  ]),
  
  dadosContratos: Esquema.objeto([
    contrato: Esquema.caracter,
    valorTotal: Esquema.numero,
    dataAssinatura: Esquema.caracter,
    valorAditivos: Esquema.numero,
    valorApostilamentos: Esquema.numero,
    valorRecebimentos: Esquema.numero,
    
    listAditivos: Esquema.objeto([
      sequencial: Esquema.caracter,
      data: Esquema.caracter,
      valor: Esquema.numero,
    ]),
    
    listApostilamentos: Esquema.objeto([
      sequencial: Esquema.caracter,
      data: Esquema.caracter,
      valor: Esquema.numero,
    ]),
    
    listRecebimentos: Esquema.objeto([
      numero: Esquema.caracter,
      data: Esquema.caracter,
      valor: Esquema.numero,
    ]),
    
    listSolicitacoes: Esquema.objeto([
      numero: Esquema.caracter,
      data: Esquema.caracter,
      valorSolicitado: Esquema.numero,
      valorRecebido: Esquema.numero,
      situacao: Esquema.caracter,
    ]),
  ]),
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteBalanceteDinamicoContaCorrente = Dados.contabilidade.v1.balanceteDinamicoContaCorrente;
fonteAditivos = Dados.contratos.v1.contratacoes.aditivos;
fonteItensApostilamentos = Dados.contratos.v1.contratacoes.apostilamentos.itens;
fonteRecebimentos = Dados.contratos.v1.solicitacoesFornecimento.recebimentos;
fonteItens = Dados.contratos.v1.contratacoes.itens;


mapBalanceteContabil = [:]
newMapContratos = [:]
inconsistencias = []


pEntidade = parametros.pEntidade.selecionado.valor
pDataFinal = parametros.pData.valor
pExercicio = pDataFinal.ano
pDataInicial = "$pExercicio-01-01"
pDemontrarSf = parametros.pDemontrarSf.selecionado?.valor
pCredor = parametros.pCredor.selecionados?.valor
pListarContrato = parametros.pListarContrato.selecionado?.valor

if(pCredor){
  fonteCredores = Dados.contabilidade.v1.credores;
  listDocsCredores = fonteCredores.busca(criterio: "id in (${pCredor.join(', ')})", campos: "credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))").collect{ it.credorFisica.pessoaFisica.cpf ?: it.credorJuridica.pessoaJuridica.cnpj }
}

planoContasId = utilitarios.getPlanoContas(pEntidade, pExercicio)

params = [
  exercicio: pExercicio,
  entidadeId: pEntidade,
  configuracaoPlanoContasId: planoContasId,
  dataInicial: pDataInicial,
  dataFinal: pDataFinal.format("yyyy-MM-dd"),
]

//imprimir 'params: ' + params

//DADOS DO CONTÁBIL
//filtroBalancete = "conta.mascara like '81231??01*' and conta.tipo = 'A' and lote = 'Gerencial' and componentes.valor = '02416044940'"
filtroBalancete = "conta.mascara like '81231??01*' and conta.tipo = 'A' and lote = 'Gerencial'"

if(pCredor){
  filtroBalancete += " and componentes.valor in ('${listDocsCredores.join("', '")}')"
}

//imprimir 'filtroBalancete: ' + filtroBalancete

//Alimentar saldos de Débito e Crédito por Conta Corrente Credor
dadosBalanceteDinamicoCC = fonteBalanceteDinamicoContaCorrente.busca(campos: "contasCorrentes(contaCorrente(componentes(valor), lote, descricao), saldoAnterior, totalDebito, totalCredito, saldoAtual), conta(mascaraReduzidaFormatada, descricao)", criterio: filtroBalancete, parametros: params)

dadosBalanceteDinamicoCC.each{ itemBalanceteDinamico ->
  
  if(ATIVOS_EXECUTADOS(itemBalanceteDinamico.conta.descricao)){
    return
  }
  
  for(contasCorrentes in itemBalanceteDinamico.contasCorrentes.findAll{it.contaCorrente.descricao == "Credor"}){
    
    chave = RETIRA_CARACTERES(contasCorrentes.contaCorrente.componentes[0].valor)
    
    if(!mapBalanceteContabil[chave]){
      mapBalanceteContabil[chave] = [
        dadosContabil: [[
          contaContabil: itemBalanceteDinamico.conta.mascaraReduzidaFormatada,
          saldoAnterior: contasCorrentes.saldoAnterior,
          vlDebito: contasCorrentes.totalDebito,
          vlCredito: contasCorrentes.totalCredito,
        ]],
        saldoContabil: contasCorrentes.saldoAtual,
        saldoContratos: 0.0,
      ]
    }else{
      mapBalanceteContabil[chave]['dadosContabil'] << [
        contaContabil: itemBalanceteDinamico.conta.mascaraReduzidaFormatada,
        saldoAnterior: contasCorrentes.saldoAnterior,
        vlDebito: contasCorrentes.totalDebito,
        vlCredito: contasCorrentes.totalCredito,
      ]
      mapBalanceteContabil[chave]['saldoContabil'] += contasCorrentes.saldoAtual
    }
  }
}

// Alimentar nome do credor, visto que no CC não possui tal informação
def listCPF = mapBalanceteContabil.findAll{it.key.length() == 11}.keySet()
def listCNPJ = mapBalanceteContabil.findAll{it.key.length() == 14}.keySet()

def mapCredores = [:]

listCPF.collate(300).each{ pessoaFisica ->
  dadosCredores = Dados.contabilidade.v1.credores.busca(campos: "credorFisica.pessoaFisica.cpf,nome", criterio: "credorFisica.pessoaFisica.cpf in ('${pessoaFisica.join("', '")}')").each{ credor ->
    def chave = RETIRA_CARACTERES(credor.credorFisica.pessoaFisica.cpf)
    mapCredores[chave] = [
      nome: credor.nome,
      cpfCnpj: credor.credorFisica.pessoaFisica.cpf,
    ]
  }
}

listCNPJ.collate(300).each{ pessoaJuridica ->
  dadosCredores = Dados.contabilidade.v1.credores.busca(campos: "credorJuridica.pessoaJuridica.cnpj,nome", criterio: "credorJuridica.pessoaJuridica.cnpj in ('${pessoaJuridica.join("', '")}')").each{ credor ->
    def chave = RETIRA_CARACTERES(credor.credorJuridica.pessoaJuridica.cnpj)
    mapCredores[chave] = [
      nome: credor.nome,
      cpfCnpj: credor.credorJuridica.pessoaJuridica.cnpj,
    ]
  }
}

mapBalanceteContabil.each{ chave, valor ->
  valor.fornecedor = mapCredores[chave]?.nome ?: ''
  valor.cpfCnpj = mapCredores[chave]?.cpfCnpj ?: ''
}

//DADOS DO CONTRATOS
listContratacoes = []
listRescisoes = []
mapRecebimentos = [:]
mapAuxiliarRecebimentos = [:]
mapCessao = [:]
mapAditivos = [:]
mapApostilamentos = [:]
mapSolicitacoes = [:]

//criterioContratacoes = "entidade.id = $params.entidadeId and (ano > 1800 or ano is null) and fornecedor.pessoa.cpfCnpj = '03803853923'"
criterioContratacoes = "entidade.id = $params.entidadeId and (ano > 1800 or ano is null)"
criterioContratacoesItens = "contratacao.entidade.id = $params.entidadeId and (contratacao.ano > 1800 or contratacao.ano is null)"

if(pCredor){
  criterioContratacoes += " and fornecedor.pessoa.cpfCnpj in ('${listDocsCredores.join("', '")}')"
  criterioContratacoesItens += " and contratacao.fornecedor.pessoa.cpfCnpj in ('${listDocsCredores.join("', '")}')"
}

listContratacoes = fonteItens.busca(criterio: criterioContratacoesItens, campos: "contratacao(id, situacao, dataEncerramento, dataSuspensao)").findAll{it.contratacao.situacao != "CANCELADO" && (it.contratacao.dataEncerramento.ano == 1800 || it.contratacao.dataEncerramento > pDataFinal) && (it.contratacao.dataSuspensao.ano == 1800 || it.contratacao.dataSuspensao >= pDataFinal)}.collect{it.contratacao.id}.unique()

listRescisoes = Dados.contratos.v1.contratacoes.rescisoes.busca(campos: "contratacao(id)").collect{it.contratacao.id}

listContratacoes.removeAll(listRescisoes)

listContratacoes.collate(100).each{ idsContratacoes ->
  
  //BUSCA ISOLADA DE ADITIVOS DE CESSÃO PARA USO POSTERIOR
  dadosAditivos = fonteAditivos.busca(criterio: "entidade.id in ($params.entidadeId) and dataAditivo <= ${pDataFinal.format('yyyy-MM-dd')} and valorAditivo > 0 and tipoAditivo.classificacao in ('CESSAO_CONTRATUAL') and contratacao.id in (${idsContratacoes.join(',')})", campos: "id, sequencial, dataAditivo, contratacao(id, numeroTermo, ano), valorAditivo, contratacao.fornecedor.pessoa.cpfCnpj, tipoAditivo.classificacao").each{ itemAditivos ->
    
    valorAditivo = (itemAditivos.tipoAditivo.classificacao in ['SUPRESSAO','PRAZO_SUPRESSAO'] ? (itemAditivos.valorAditivo * -1) : itemAditivos.valorAditivo)
    
    if(itemAditivos.tipoAditivo.classificacao.equals("CESSAO_CONTRATUAL")){
      mapCessao[itemAditivos.contratacao.id] = [
        data: itemAditivos.dataAditivo,
        valorTotal: valorAditivo
      ] 
    }
  }

  //BUSCA ADITIVOS
  //* @CON-117307: Alterado para que o cômputo dos aditivos seja efetuado com base nos itens, conforme é feito na validação correspondente.
  fonteAditivoItens = Dados.contratos.v1.contratacoes.aditivos.itens;
  camposAditivoItens = "id, quantidade, valorItem, valorTotal, aditivo(id,dataAditivo,sequencial), aditivo.contratacao.id, contratacaoItem.contratacao.id, aditivo.tipoAditivo.classificacao, aditivo.contratacao(situacao,dataEncerramento,fornecedor.pessoa(cpfCnpj,nome)), aditivo.contratacao.novoFornecedor.pessoa(cpfCnpj,nome)"
  filtroAditivoItens = "entidade.id = $params.entidadeId and aditivo.dataAditivo <= ${pDataFinal.format('yyyy-MM-dd')} and aditivo.contratacao.id in (${idsContratacoes.join(',')})"

  dadosAditivoItens = fonteAditivoItens.busca(campos: camposAditivoItens,
                                                criterio: filtroAditivoItens)

  for(itemAditivo in dadosAditivoItens) {

    if(itemAditivo.valorTotal == 0) { continue; }

    if(itemAditivo.aditivo.contratacao.situacao in ["RESCINDIDO","CANCELADO"] || (itemAditivo.aditivo.contratacao.situacao in ["ENCERRADO"] && pDataFinal > itemAditivo.aditivo.contratacao.dataEncerramento)){
      continue;
    }

    if(mapCessao[itemAditivo.contratacaoItem.contratacao.id] && itemAditivo.aditivo.dataAditivo <= mapCessao[itemAditivo.contratacaoItem.contratacao.id].data){
      fornecedor = RETIRA_CARACTERES(itemAditivo.aditivo.contratacao.novoFornecedor.pessoa.cpfCnpj ?: itemAditivo.aditivo.contratacao.fornecedor.pessoa.cpfCnpj)
    }else{
      fornecedor = RETIRA_CARACTERES(itemAditivo.aditivo.contratacao.fornecedor.pessoa.cpfCnpj)
    }

    chave = [
      fornecedor: fornecedor,
      idContrato: itemAditivo.contratacaoItem.contratacao.id?:itemAditivo.aditivo.contratacao.id
    ]

    valorTotal = (itemAditivo.aditivo.tipoAditivo.classificacao in ['SUPRESSAO','PRAZO_SUPRESSAO'] ? (itemAditivo.valorTotal * -1) : itemAditivo.valorTotal)

    if(!mapAditivos[chave]){
      mapAditivos[chave] = [[
        sequencial: itemAditivo.aditivo.sequencial,
        data: itemAditivo.aditivo.dataAditivo.format("dd/MM/yyyy"),
        dataSort: itemAditivo.aditivo.dataAditivo,
        valor: valorTotal,
      ]]
    }else{
      mapAditivos[chave] << [
        sequencial: itemAditivo.aditivo.sequencial,
        data: itemAditivo.aditivo.dataAditivo.format("dd/MM/yyyy"),
        dataSort: itemAditivo.aditivo.dataAditivo,
        valor: valorTotal,
      ]
    }

  }

  //BUSCA APOSTILAMENTOS
  dadosItens = fonteItensApostilamentos.busca(criterio: "entidade.id in ($params.entidadeId) and apostilamento.dataApostilamento <= ${pDataFinal.format('yyyy-MM-dd')} and apostilamento.tipoApostilamento.classificacao = 'REAJUSTE_PRECO' and apostilamento.contratacao.id in (${idsContratacoes.join(',')})", campos: "apostilamento.tipoAlteracaoApostilamento, valorDiferencaItem, valorItem, valorAtual, contratacaoItem.quantidade, contratacaoItem.qtdAditivo, contratacaoItem.qtdSolFornec, apostilamento.sequencial,apostilamento.dataApostilamento,apostilamento.contratacao.fornecedor.pessoa.cpfCnpj, apostilamento.contratacao.ano, apostilamento.contratacao.novoFornecedor.pessoa.cpfCnpj, apostilamento.contratacao.id, apostilamento.contratacao.numeroTermo, apostilamento.dataApostilamento").each{ itemItens ->

    if(mapCessao[itemItens.apostilamento.contratacao.id] && itemItens.apostilamento.dataApostilamento <= mapCessao[itemItens.apostilamento.contratacao.id].data){
      fornecedor = RETIRA_CARACTERES(itemItens.apostilamento.contratacao.novoFornecedor.pessoa.cpfCnpj ?: itemItens.apostilamento.contratacao.fornecedor.pessoa.cpfCnpj)
    }else{
      fornecedor = RETIRA_CARACTERES(itemItens.apostilamento.contratacao.fornecedor.pessoa.cpfCnpj)
    }

    chave = [
      idContrato: itemItens.apostilamento.contratacao.id,
      fornecedor: fornecedor
    ]

    //* CORREÇÃO CON-140775: valorDiferencaItem (e o qtdeItensPendente usado para
    //* calculá-lo) fica congelado com o saldo pendente no momento da criação do
    //* apostilamento. Quando esse saldo era 0 na criação, o valor gravado fica
    //* zerado, mesmo que hoje exista saldo pendente. Nesse caso, recalcula-se a
    //* diferença usando o saldo pendente "vivo" do item da contratação
    //* (quantidade + qtdAditivo - qtdSolFornec).
    valorDiferencaEfetiva = itemItens.valorDiferencaItem
    if(valorDiferencaEfetiva == 0){
      quantidadePendenteViva = itemItens.contratacaoItem.quantidade + itemItens.contratacaoItem.qtdAditivo - itemItens.contratacaoItem.qtdSolFornec
      valorDiferencaEfetiva = ((itemItens.valorItem - itemItens.valorAtual) * quantidadePendenteViva).setScale(2, BigDecimal.ROUND_HALF_UP)
    }

    if(!mapApostilamentos[chave]){
      mapApostilamentos[chave] = [[
        sequencial: itemItens.apostilamento.sequencial,
        data: itemItens.apostilamento.dataApostilamento.format("dd/MM/yyyy"),
        dataSort: itemItens.apostilamento.dataApostilamento,
        valor: valorDiferencaEfetiva,
        tipo: itemItens.apostilamento.tipoAlteracaoApostilamento
      ]]
    }else{
      mapApostilamentos[chave] << [
        sequencial: itemItens.apostilamento.sequencial,
        data: itemItens.apostilamento.dataApostilamento.format("dd/MM/yyyy"),
        dataSort: itemItens.apostilamento.dataApostilamento,
        valor: valorDiferencaEfetiva,
        tipo: itemItens.apostilamento.tipoAlteracaoApostilamento
      ]
    }
  }
  
  //BUSCA RECEBIMENTOS
  dadosRecebimentos = fonteRecebimentos.busca(criterio: "solicitacaoFornecimento.contratacao.id in (${idsContratacoes.join(',')}) and entidade.id in ($params.entidadeId)", campos: "id, numero, valorTotal, solicitacaoFornecimento(id, contratacao(id), dataSolicitacao, fornecedor(pessoa(cpfCnpj))), dataProvisoria, dataDefinitiva").each{ itemRecebimentos ->
    
    dataProvisoria = itemRecebimentos.dataProvisoria ?: null
    dataDefinitiva = itemRecebimentos.dataDefinitiva ?: null
    
    isDefinitiva = (dataDefinitiva == Datas.data(1800,1,1)) ? false : (funcDate(dataDefinitiva) >= Datas.data(1800,1,1) && funcDate(dataDefinitiva) <= pDataFinal)
    isProvisoria = (dataProvisoria == Datas.data(1800,1,1)) ? false : (funcDate(dataProvisoria) >= Datas.data(1800,1,1) && funcDate(dataProvisoria) <= pDataFinal)
    
    if(!isDefinitiva && !isProvisoria){
      return
    }
    
    chaveAux = itemRecebimentos.solicitacaoFornecimento.id
    
    if(!mapAuxiliarRecebimentos[chaveAux]){
      mapAuxiliarRecebimentos[chaveAux] = [
        valorTotal: itemRecebimentos.valorTotal
      ]
    }else{
      mapAuxiliarRecebimentos[chaveAux]['valorTotal'] += itemRecebimentos.valorTotal
    }
    
    chave = [
      idContrato: itemRecebimentos.solicitacaoFornecimento.contratacao.id,
      fornecedor: itemRecebimentos.solicitacaoFornecimento.fornecedor.pessoa.cpfCnpj
    ]
    
    if(!mapRecebimentos[chave]){
      mapRecebimentos[chave] = [[
        numero: itemRecebimentos.numero,
        data: itemRecebimentos.dataDefinitiva.ano != 1800 ? itemRecebimentos.dataDefinitiva.format("dd/MM/yyyy") : itemRecebimentos.dataProvisoria.format("dd/MM/yyyy"),
        dataSort: itemRecebimentos.dataDefinitiva.ano != 1800 ? itemRecebimentos.dataDefinitiva : itemRecebimentos.dataProvisoria,
        valor: itemRecebimentos.valorTotal,
      ]]
    }else{
      mapRecebimentos[chave] << [
        numero: itemRecebimentos.numero,
        data: itemRecebimentos.dataDefinitiva.ano != 1800 ? itemRecebimentos.dataDefinitiva.format("dd/MM/yyyy") : itemRecebimentos.dataProvisoria.format("dd/MM/yyyy"),
        dataSort: itemRecebimentos.dataDefinitiva.ano != 1800 ? itemRecebimentos.dataDefinitiva : itemRecebimentos.dataProvisoria,
        valor: itemRecebimentos.valorTotal,
      ]
    } 
  }
  
  if(pDemontrarSf.equals("S")){
    
    //BUSCA SOLICITAÇÕES DE FORNECIMENTO
    fonteSolicitacoesFornecimento = Dados.contratos.v1.solicitacoesFornecimento;
    
    dadosSolicitacoesFornecimento = fonteSolicitacoesFornecimento.busca(criterio: "contratacao.id in (${idsContratacoes.join(',')}) and entidade.id in ($params.entidadeId)", campos: "id, numero, contratacao(id, fornecedor(pessoa(cpfCnpj)), novoFornecedor(pessoa(cpfCnpj))), dataSolicitacao, situacao, vlTotalSolFornec").each{ itemSolicitacoesFornecimento ->
      
      if(mapCessao[itemSolicitacoesFornecimento.contratacao.id] && itemSolicitacoesFornecimento.dataSolicitacao <= mapCessao[itemSolicitacoesFornecimento.contratacao.id].data){
        fornecedor = RETIRA_CARACTERES(itemSolicitacoesFornecimento.contratacao.novoFornecedor.pessoa.cpfCnpj ?: itemSolicitacoesFornecimento.contratacao.fornecedor.pessoa.cpfCnpj)
      }else{
        fornecedor = RETIRA_CARACTERES(itemSolicitacoesFornecimento.contratacao.fornecedor.pessoa.cpfCnpj)
      }
      
      chave = [
        idContrato: itemSolicitacoesFornecimento.contratacao.id,
        fornecedor: fornecedor
      ]
      
      if(!mapSolicitacoes[chave]){
        mapSolicitacoes[chave] = [[
          numero: itemSolicitacoesFornecimento.numero,
          data: itemSolicitacoesFornecimento.dataSolicitacao.format("dd/MM/yyyy"),
          dataSort: itemSolicitacoesFornecimento.dataSolicitacao,
          valorSolicitado: itemSolicitacoesFornecimento.vlTotalSolFornec,
          valorRecebido: mapAuxiliarRecebimentos[itemSolicitacoesFornecimento.id]?.valorTotal ?: 0.00,
          situacao: getSituacaoSf(itemSolicitacoesFornecimento.situacao),
        ]]
      }else{
        mapSolicitacoes[chave] << [
          numero: itemSolicitacoesFornecimento.numero,
          data: itemSolicitacoesFornecimento.dataSolicitacao.format("dd/MM/yyyy"),
          dataSort: itemSolicitacoesFornecimento.dataSolicitacao,
          valorSolicitado: itemSolicitacoesFornecimento.vlTotalSolFornec,
          valorRecebido: mapAuxiliarRecebimentos[itemSolicitacoesFornecimento.id]?.valorTotal ?: 0.00,
          situacao: getSituacaoSf(itemSolicitacoesFornecimento.situacao),
        ]
      }
    }
  }


  //BUSCA PRINCIPAL DA CONTRATAÇÃO
  mapContratacoesAuxiliar = [:]
  dadosContratacoesItens = Dados.contratos.v1.contratacoes.itens;
  criteriosItens = "contratacao.entidade.id in ($params.entidadeId) and contratacao.id in (${idsContratacoes.join(',')})"
  
  camposItens = "aditivoItem(id), contratacao(ano, sequencial, id, dataAssinatura, numeroTermo, valorOriginal, tipoInstrumento(classificacao, exigeTermo), fornecedor(id, pessoa(nome, cpfCnpj)), novoFornecedor.pessoa(nome, cpfCnpj)), valorTotal"

  dadosContratacoesItens.busca(criterio: criteriosItens, campos: camposItens).each{ bItensContratacao ->           
    
    listApostilamentos = []
    listAditivos = []
    listRecebimentos = []
    listSolicitacoes = []
    
    // Não considera contratos assinados após a data do intervalo
    if(bItensContratacao.contratacao.dataAssinatura > pDataFinal){ 
      return
    }        
    
    // @CON-64584: Criada regra para descarte de contratações sem termo formal (Relatório: Contratações formais com saldo)
    if(bItensContratacao.contratacao.tipoInstrumento.classificacao == "ATA" || bItensContratacao.contratacao.tipoInstrumento.exigeTermo == false){
      return
    }

    chaveAux = [
      idContrato: bItensContratacao.contratacao.id,
      fornecedor: bItensContratacao.contratacao.fornecedor.pessoa.cpfCnpj
    ]
    
    if(mapSolicitacoes[chaveAux]){
      listSolicitacoes = mapSolicitacoes[chaveAux]
    }
    
    if(mapRecebimentos[chaveAux]){
      listRecebimentos = mapRecebimentos[chaveAux]
    }
    
    if(mapApostilamentos[chaveAux]){
      listApostilamentos = mapApostilamentos[chaveAux]
    }
    
    if(mapAditivos[chaveAux]){
      listAditivos = mapAditivos[chaveAux]
    }

    if(!mapContratacoesAuxiliar[chaveAux]){
      mapContratacoesAuxiliar[chaveAux] = [
        fornecedorCpfCnpj: bItensContratacao.contratacao.fornecedor.pessoa.cpfCnpj,
        fornecedorNome: bItensContratacao.contratacao.fornecedor.pessoa.nome,
        numeroTermo: bItensContratacao.contratacao.numeroTermo,
        ano: bItensContratacao.contratacao.ano,
        dataAssinatura: bItensContratacao.contratacao.dataAssinatura.format("dd/MM/yyyy"),
        listSolicitacoes: listSolicitacoes,
        listRecebimentos: listRecebimentos,
        listApostilamentos: listApostilamentos,
        listAditivos: listAditivos,
        valorTotal: bItensContratacao.valorTotal,
      ]
    }else{     
      if(bItensContratacao.aditivoItem.id == 0){
        mapContratacoesAuxiliar[chaveAux]['valorTotal'] += bItensContratacao.valorTotal
      }
    }
  }//Fim percorrer contratacoes itens   
  
  mapContratacoesAuxiliar.keySet().each{ chaveMapAux ->
    idContratacao = chaveMapAux.idContrato
    fornecedorCpfCnpj = mapContratacoesAuxiliar[chaveMapAux].fornecedorCpfCnpj
    fornecedorNome = mapContratacoesAuxiliar[chaveMapAux].fornecedorNome
    numeroTermo = mapContratacoesAuxiliar[chaveMapAux].numeroTermo
    ano = mapContratacoesAuxiliar[chaveMapAux].ano
    dataAssinatura = mapContratacoesAuxiliar[chaveMapAux].dataAssinatura
    valorTotal = mapContratacoesAuxiliar[chaveMapAux].valorTotal
    listSolicitacoes = mapContratacoesAuxiliar[chaveMapAux].listSolicitacoes
    listRecebimentos = mapContratacoesAuxiliar[chaveMapAux].listRecebimentos
    listApostilamentos = mapContratacoesAuxiliar[chaveMapAux].listApostilamentos
    listAditivos = mapContratacoesAuxiliar[chaveMapAux].listAditivos

    chave = RETIRA_CARACTERES(fornecedorCpfCnpj)       
    
    //* @CON-109418: Criada regra para novos fornecedores, a partir do aditivo de cessão
    if(mapCessao[idContratacao] && mapCessao[idContratacao]?.data < pDataFinal){
      valorTotal -= mapCessao[idContratacao]?.valorTotal
    }

    if(!mapBalanceteContabil[chave]){
      mapBalanceteContabil[chave] = [
        dadosContabil: [],
        saldoContabil: 0.0,
        fornecedor: fornecedorNome, 
        cpfCnpj: CPF_CNPJ(fornecedorCpfCnpj),
        dadosContratos: [[
          contrato: numeroTermo + '/' + ano,
          dataAssinatura: dataAssinatura,
          valorTotal: valorTotal,
          listAditivos: listAditivos.sort{it.dataSort},
          valorAditivos: (!listAditivos.isEmpty() ? listAditivos.valor.sum() : 0.0),
          listApostilamentos: listApostilamentos.sort{it.dataSort},
          valorApostilamentos: (!listApostilamentos.isEmpty() ? listApostilamentos.valor.sum() : 0.0),
          listRecebimentos: listRecebimentos.sort{it.dataSort},
          valorRecebimentos: (!listRecebimentos.isEmpty() ? listRecebimentos.valor.sum() : 0.0),
          listSolicitacoes: listSolicitacoes.sort{it.dataSort}
        ]],
        saldoContratos: valorTotal + (!listAditivos.isEmpty() ? listAditivos.valor.sum() ?: 0.0 : 0.0) + (!listApostilamentos.isEmpty() ? listApostilamentos.findAll { it.tipo == 'ACRESCIMO' }*.valor.sum() ?: 0.0 : 0.0) - (!listRecebimentos.isEmpty() ? listRecebimentos.valor.sum() ?: 0.0 : 0.0) - (!listApostilamentos.isEmpty() ? listApostilamentos.findAll { it.tipo == 'DECRESCIMO' }*.valor.sum() ?: 0.0 : 0.0)
      ]
    }else if(!mapBalanceteContabil[chave].dadosContratos){  
      mapBalanceteContabil[chave] << [
        fornecedor: fornecedorNome, 
        cpfCnpj: CPF_CNPJ(fornecedorCpfCnpj),
        dadosContratos: [[
          contrato: numeroTermo + '/' + ano,
          dataAssinatura: dataAssinatura,
          valorTotal: valorTotal,
          listAditivos: listAditivos.sort{it.dataSort},
          valorAditivos: (!listAditivos.isEmpty() ? listAditivos.valor.sum() : 0.0),
          listApostilamentos: listApostilamentos.sort{it.dataSort},
          valorApostilamentos: (!listApostilamentos.isEmpty() ? listApostilamentos.valor.sum() : 0.0),
          listRecebimentos: listRecebimentos.sort{it.dataSort},
          valorRecebimentos: (!listRecebimentos.isEmpty() ? listRecebimentos.valor.sum() : 0.0),
          listSolicitacoes: listSolicitacoes.sort{it.dataSort}
        ]],
        saldoContratos: valorTotal + (!listAditivos.isEmpty() ? listAditivos.valor.sum() ?: 0.0 : 0.0) + (!listApostilamentos.isEmpty() ? listApostilamentos.findAll { it.tipo == 'ACRESCIMO' }*.valor.sum() ?: 0.0 : 0.0) - (!listRecebimentos.isEmpty() ? listRecebimentos.valor.sum() ?: 0.0 : 0.0) - (!listApostilamentos.isEmpty() ? listApostilamentos.findAll { it.tipo == 'DECRESCIMO' }*.valor.sum() ?: 0.0 : 0.0)
      ]
    }else{
      mapBalanceteContabil[chave]['dadosContratos'] << [
        contrato: numeroTermo + '/' + ano,
        dataAssinatura: dataAssinatura,
        valorTotal: valorTotal,
        listAditivos: listAditivos.sort{it.dataSort},
        valorAditivos: (!listAditivos.isEmpty() ? listAditivos.valor.sum() : 0.0),
        listApostilamentos: listApostilamentos.sort{it.dataSort},
        valorApostilamentos: (!listApostilamentos.isEmpty() ? listApostilamentos.valor.sum() : 0.0),
        listRecebimentos: listRecebimentos.sort{it.dataSort},
        valorRecebimentos: (!listRecebimentos.isEmpty() ? listRecebimentos.valor.sum() : 0.0),
        listSolicitacoes: listSolicitacoes.sort{it.dataSort}
      ]
      mapBalanceteContabil[chave]['saldoContratos'] += valorTotal + (!listAditivos.isEmpty() ? listAditivos.valor.sum() ?: 0.0 : 0.0) + (!listApostilamentos.isEmpty() ? listApostilamentos.findAll { it.tipo == 'ACRESCIMO' }*.valor.sum() ?: 0.0 : 0.0) - (!listRecebimentos.isEmpty() ? listRecebimentos.valor.sum() ?: 0.0 : 0.0) - (!listApostilamentos.isEmpty() ? listApostilamentos.findAll { it.tipo == 'DECRESCIMO' }*.valor.sum() ?: 0.0 : 0.0)
    }
    
    if(mapCessao[idContratacao] && mapCessao[idContratacao].data < pDataFinal){

      novaChaveAux = [
        idContrato: idContratacao,
        fornecedor: fornecedorCpfCnpj
      ]
      
      if(mapSolicitacoes[novaChaveAux]){
        listSolicitacoes = mapSolicitacoes[novaChaveAux]
      }
      
      if(mapRecebimentos[novaChaveAux]){
        listRecebimentos = mapRecebimentos[novaChaveAux]
      }
      
      if(mapApostilamentos[novaChaveAux]){
        listApostilamentos = mapApostilamentos[novaChaveAux]
      }
      
      if(mapAditivos[novaChaveAux]){
        listAditivos = mapAditivos[novaChaveAux]
      }
      
      novaChave = RETIRA_CARACTERES(fornecedorCpfCnpj)
      
      //imprimir 'mapBalanceteContabil: ' + mapBalanceteContabil[novaChave]
      
      if(!mapBalanceteContabil[novaChave]){
        mapBalanceteContabil[novaChave] = [
          dadosContabil: [],
          saldoContabil: 0.0,
          fornecedor: fornecedorNome,
          cpfCnpj: CPF_CNPJ(fornecedorCpfCnpj),
          dadosContratos: [[
            contrato: numeroTermo + '/' + ano,
            dataAssinatura: dataAssinatura,
            valorTotal: valorTotal,
            listAditivos: listAditivos.sort{it.dataSort},
            valorAditivos: (!listAditivos.isEmpty() ? listAditivos.valor.sum() : 0.0),
            listApostilamentos: listApostilamentos.sort{it.dataSort},
            valorApostilamentos: (!listApostilamentos.isEmpty() ? listApostilamentos.valor.sum() : 0.0),
            listRecebimentos: listRecebimentos.sort{it.dataSort},
            valorRecebimentos: (!listRecebimentos.isEmpty() ? listRecebimentos.valor.sum() : 0.0),
            listSolicitacoes: listSolicitacoes.sort{it.dataSort}
          ]],
          saldoContratos: valorTotal 
          + (!listAditivos.isEmpty() ? listAditivos.valor.sum() ?: 0.0 : 0.0) 
          - (!listRecebimentos.isEmpty() ? listRecebimentos.valor.sum() ?: 0.0 : 0.0)
          + (!listApostilamentos.isEmpty() ? listApostilamentos.findAll { it.tipo == 'ACRESCIMO' }*.valor.sum() ?: 0.0 : 0.0)
          - (!listApostilamentos.isEmpty() ? listApostilamentos.findAll { it.tipo == 'DECRESCIMO' }*.valor.sum() ?: 0.0 : 0.0)
        ]
      }else if(!mapBalanceteContabil[novaChave].dadosContratos){
        mapBalanceteContabil[novaChave] << [
          fornecedor: fornecedorNome,
          cpfCnpj: CPF_CNPJ(fornecedorCpfCnpj),
          dadosContratos: [[
            contrato: numeroTermo + '/' + ano,
            dataAssinatura: dataAssinatura,
            valorTotal: mapCessao[idContratacao].valorTotal,
            listAditivos: listAditivos.sort{it.dataSort},
            valorAditivos: (!listAditivos.isEmpty() ? listAditivos.valor.sum() : 0.0),
            listApostilamentos: listApostilamentos.sort{it.dataSort},
            valorApostilamentos: (!listApostilamentos.isEmpty() ? listApostilamentos.valor.sum() : 0.0),
            listRecebimentos: listRecebimentos.sort{it.dataSort},
            valorRecebimentos: (!listRecebimentos.isEmpty() ? listRecebimentos.valor.sum() : 0.0),
            listSolicitacoes: listSolicitacoes.sort{it.dataSort}
          ]],
          saldoContratos: mapCessao[idContratacao].valorTotal 
          + (!listAditivos.isEmpty() ? listAditivos.valor.sum() ?: 0.0 : 0.0)
          - (!listRecebimentos.isEmpty() ? listRecebimentos.valor.sum() ?: 0.0 : 0.0)
          + (!listApostilamentos.isEmpty() ? listApostilamentos.findAll { it.tipo == 'ACRESCIMO' }*.valor.sum() ?: 0.0 : 0.0)
          - (!listApostilamentos.isEmpty() ? listApostilamentos.findAll { it.tipo == 'DECRESCIMO' }*.valor.sum() ?: 0.0 : 0.0)
        ]
      }else{        
        mapBalanceteContabil[novaChave]['dadosContratos'] << [
          contrato: numeroTermo + '/' + ano,
          dataAssinatura: dataAssinatura,
          valorTotal: mapCessao[idContratacao].valorTotal,
          listAditivos: listAditivos.sort{it.dataSort},
          valorAditivos: (!listAditivos.isEmpty() ? listAditivos.valor.sum() : 0.0),
          listApostilamentos: listApostilamentos.sort{it.dataSort},
          valorApostilamentos: (!listApostilamentos.isEmpty() ? listApostilamentos.valor.sum() : 0.0),
          listRecebimentos: listRecebimentos.sort{it.dataSort},
          valorRecebimentos: (!listRecebimentos.isEmpty() ? listRecebimentos.valor.sum() : 0.0),
          listSolicitacoes: listSolicitacoes.sort{it.dataSort}
        ]
        mapBalanceteContabil[novaChave]['saldoContratos'] += mapCessao[idContratacao].valorTotal
        + (!listAditivos.isEmpty() ? listAditivos.valor.sum() ?: 0.0 : 0.0)
        - (!listRecebimentos.isEmpty() ? listRecebimentos.valor.sum() ?: 0.0 : 0.0)
        + (!listApostilamentos.isEmpty() ? listApostilamentos.findAll { it.tipo == 'ACRESCIMO' }*.valor.sum() ?: 0.0 : 0.0)
        - (!listApostilamentos.isEmpty() ? listApostilamentos.findAll { it.tipo == 'DECRESCIMO' }*.valor.sum() ?: 0.0 : 0.0)
      }
    }
  }
} //FIM COLLATE LIST CONTRATACOES


mapBalanceteContabil = mapBalanceteContabil.sort{ a, b -> a.value.get('fornecedor') <=> b.value.get('fornecedor') }

mapBalanceteContabil.each{ chave, valor ->

  isContabil = true
  isContratos = true
  
  if(!valor.dadosContabil){
    isContabil = false
  }
  
  if(!valor.dadosContratos){
    isContratos = false
  }
  
  if(pListarContrato.equals("S")){
  	if(isContabil && isContratos && valor.saldoContabil.abs() == valor.saldoContratos){    
      return
    }
  }
  
  if(isContabil && !isContratos && valor.saldoContabil == 0.0){    
    return
  }
  
  if(!isContabil && isContratos && valor.saldoContratos == 0.0){    
    return
  }
  
  fonte.inserirLinha(valor)
}


//FUNÇÕES RESERVADAS
def funcDate(param){
  return (param.getClass().getSimpleName() != "String") ? param : Datas.data(
    Integer.valueOf(param.esquerda(4)),
    Integer.valueOf(param.subTexto(3,2)),
    Integer.valueOf(param.direita(2))
  )
}

def CPF_CNPJ(cpfCnpj){
  campoFormatado = ""
  if(cpfCnpj.length() == 14){
    campoFormatado = cpfCnpj.subTexto(0,2) + ".";
    campoFormatado += cpfCnpj.subTexto(2,3) + ".";
    campoFormatado += cpfCnpj.subTexto(5,3) + "/";
    campoFormatado += cpfCnpj.subTexto(8,4) + "-";
    campoFormatado += cpfCnpj.subTexto(12,2);
  }else{
    campoFormatado = cpfCnpj.subTexto(0,3) + ".";
    campoFormatado += cpfCnpj.subTexto(3,3) + ".";
    campoFormatado += cpfCnpj.subTexto(6,3) + "-";
    campoFormatado += cpfCnpj.subTexto(9,2);
  }
  return campoFormatado
}

def RETIRA_CARACTERES(str){
  str = str.replaceAll("[ÀÁÂÃÄÅÆ]","A")
           .replaceAll("[àáâãäåæ]","a")
           .replaceAll("[Ç]","C")
           .replaceAll("[ç]","c")
           .replaceAll("[ÈÉÊË]","E")
           .replaceAll("[èéêë]","e")
           .replaceAll("[ÌÍÎÏ]","I")
           .replaceAll("[ìíîï]","i")
           .replaceAll("[Ñ]","N")
           .replaceAll("[ñ]","n")
           .replaceAll("[ÒÓÔÕÖØ]","O")
           .replaceAll("[òóôõöø]","o")
           .replaceAll("[ÙÚÛÜ]","U")
           .replaceAll("[ùúûü]","u")
           .replaceAll("[-.]","")
           .replaceAll("\\s","")
           .replaceAll("/", "")
  return str
}

def getSituacaoSf(sit){
  switch(sit){
    case 'PENDENTE': situacao = 'Pendente';break;
    case 'CONCLUIDO': situacao = 'Concluído';break;
    case 'ANULADA': situacao = 'Anulado';break;
    case 'AGUARDANDO_AUTORIZACAO': situacao = 'Aguardando Autorização';break;
    case 'AUTORIZADA': situacao = 'Autorizada';break;
    case 'REJEITADA': situacao = 'Rejeitada';break;
    default: situacao = '';
  }
  return situacao
}

def ATIVOS_EXECUTADOS(param){ 
  is = false
  switch(param.toUpperCase()) {
    case {it.expressao(~/[eE]xecutad|EXECUTAD/).encontrouPadrao()} : is = true; break;
    case {it.expressao(~/[cC]ancelad|CANCELAD/).encontrouPadrao()} : is = true; break;
    case {it.expressao(~/[iI]mpugnad|IMPUGNAD/).encontrouPadrao()} : is = true; break;
    case {it.expressao(~/[cC]onclu[ií]d|CONCLU[IÍ]D/).encontrouPadrao()} : is = true; break;
    case {it.expressao(~/[aA]rquivad|ARQUIVAD/).encontrouPadrao()} : is = true; break;
    case {it.expressao(~/[aA]provad|APROVAD/).encontrouPadrao()} : is = true; break;
    case {it.expressao(~/[hH]omologad|HOMOLOGAD/).encontrouPadrao()} : is = true; break;
    case {it.expressao(~/[nN][ãa]o [rR]ecebid|N[ÃA]O RECEBID/).encontrouPadrao()} : is = true; break;
    case {it.expressao(~/[nN][ãa]o [lL]iberad|N[ÃA]O LIBERAD/).encontrouPadrao()} : is = true; break;
    case {it.expressao(~/[lL]iquidad|LIQUIDAD/).encontrouPadrao()} : is = true; break;
  }
  return is
}

retornar fonte