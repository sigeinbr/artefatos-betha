utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  vinculo: Esquema.caracter,
  tipoDoc: Esquema.caracter,
  numeroDoc: Esquema.caracter,
  valorDoc: Esquema.numero,
  valorAnuladoDoc: Esquema.numero,
  dataComprovante: Esquema.caracter,
  dataComprovanteFormatada: Esquema.caracter,
  dataDoc: Esquema.caracter,
  dataDocFormatada: Esquema.caracter,
  dataPgto: Esquema.caracter,
  dataPgtoFormatada: Esquema.caracter,
  numeroEmpenho: Esquema.caracter,
  tipoComprovante: Esquema.caracter,
  numeroComprovante: Esquema.caracter,
  valorComprovante: Esquema.numero,
  valorComprometido: Esquema.numero,
  saldoPendente: Esquema.numero,
  siaficIdentificacao: Esquema.caracter,
  
  retencoesPrevidenciarias: Esquema.objeto([
    codigo: Esquema.caracter,
    valorInss: Esquema.numero,
    baseInss: Esquema.numero,
    valorSubContratados: Esquema.numero,
    valor15Anos: Esquema.numero,
    valor20Anos: Esquema.numero,
    valor25Anos: Esquema.numero,
    inssRural: Esquema.numero,
    ratRural: Esquema.numero,
    senarRural: Esquema.numero,
  ]),
  
  retencoesFontes: Esquema.objeto([
    credor: Esquema.caracter,
    natureza: Esquema.caracter,
    classificacao: Esquema.caracter,
    isentoOuNaoTributavel: Esquema.caracter,
    valorBruto: Esquema.numero,
    valorImpostoRenda: Esquema.numero,
    valorImpostoRendaBaseCalculo: Esquema.numero,
    valorRendimentoIsento: Esquema.numero,
    valorCsll: Esquema.numero,
    valorCsllBaseCalculo: Esquema.numero,
    valorCofins: Esquema.numero,
    valorCofinsBaseCalculo: Esquema.numero,
    valorPisPasep: Esquema.numero,
    valorPisPasepBaseCalculo: Esquema.numero,
    valorAgregado: Esquema.numero,
    valorAgregadoBaseCalculo: Esquema.numero,
  ]),
  
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  totalComprovantes: Esquema.numero,
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteAnulacoesLiquidacoesEmpenhos = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
fontePagamentosVinculosLiquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
fonteComprovantesLiquidacoes = Dados.contabilidade.v1.comprovantesLiquidacoes;
fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;
fonteAnulacoesDespesasExtras = Dados.contabilidade.v1.anulacoes.despesasExtras;
fonteDespesasExtras = Dados.contabilidade.v1.comprovantes.despesasExtras;
fonteComprovantes = Dados.contabilidade.v1.comprovantes;

pEntidade = parametros.pEntidade?.selecionados ?: nulo
pTipoDocumento = parametros.pTipoDocumento.selecionados
pDataIni = parametros.pDataIni.valor
pDataFim = parametros.pDataFim.valor
dataIni = pDataIni.format("yyyy-MM-dd")
dataFim = pDataFim.format("yyyy-MM-dd")
pOrdenar = parametros.pOrdenar.selecionado.valor
pTipoComprovante = parametros.pTipoComprovante.selecionados
pLiquidacao = parametros.pLiquidacao.selecionados
pDespesaExtra = parametros.pDespesaExtra.selecionados
pEmpenho = parametros.pEmpenho.selecionados
pComprovante = parametros.pComprovante.selecionados
pCredor = parametros.pCredor.selecionados
pClassificacao = parametros.pClassificacao.selecionado.valor
pVinculo = parametros.pVinculo.selecionado.valor
pAssinantes = parametros.pAssinantes.valor
p_retencoesEFDReinf = parametros.p_retencoesEFDReinf?.selecionado?.valor

listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(pAssinantes)


criterioComprovantesDespesaExtra = "comprovanteVinculo.comprovante.data >= $dataIni and comprovanteVinculo.comprovante.data <= $dataFim"
criterioComprovantesLiquidacao = "comprovanteVinculo.comprovante.data >= $dataIni and comprovanteVinculo.comprovante.data <= $dataFim"
filtroLiquidacoesEmpenhos = "estadoCadastro.prontoOuEmConversao = true"
criterioComprovantes = "data >= $dataIni and data <= $dataFim"

if(pEntidade){
  criterioComprovantesDespesaExtra += " and comprovanteVinculo.entidade.id in (${pEntidade.join(', ')})"
  criterioComprovantesLiquidacao += " and comprovanteVinculo.entidade.id in (${pEntidade.join(', ')})"
  filtroLiquidacoesEmpenhos += " and entidade.id in (${pEntidade.join(', ')})"
  criterioComprovantes += " and entidade.id in (${pEntidade.join(', ')})"
}

if(pLiquidacao){
  criterioComprovantesLiquidacao += " and liquidacao.numeroCadastro.numero in (${pLiquidacao.join(', ')})"
  filtroLiquidacoesEmpenhos += " and numeroCadastro.numero in (${pLiquidacao.join(', ')})"
}

if(pDespesaExtra){
  criterioComprovantesDespesaExtra += " and despesaExtra.numeroCadastro.numero in (${pDespesaExtra.join(', ')})"
}

if(pEmpenho){
  criterioComprovantesLiquidacao += " and liquidacao.empenho.numeroCadastro.numero in (${pEmpenho.join(', ')})"
  filtroLiquidacoesEmpenhos += " and empenho.numeroCadastro.numero in (${pEmpenho.join(', ')})"
}

if(pComprovante){
  criterioComprovantesDespesaExtra += " and comprovanteVinculo.comprovante.numero in ('${pComprovante.join("','")}')"
  criterioComprovantesLiquidacao += " and comprovanteVinculo.comprovante.numero in ('${pComprovante.join("','")}')"
  criterioComprovantes += " and numero in ('${pComprovante.join("','")}')"
}

if(pTipoComprovante){
  criterioComprovantesDespesaExtra += " and comprovanteVinculo.comprovante.tipo.id in (${pTipoComprovante.join(', ')})"
  criterioComprovantesLiquidacao += " and comprovanteVinculo.comprovante.tipo.id in (${pTipoComprovante.join(', ')})"
  criterioComprovantes += " and tipo.id in (${pTipoComprovante.join(', ')})"
}

if(pCredor){
  criterioComprovantesDespesaExtra += " and despesaExtra.credor.id in (${pCredor.join(', ')})"
  criterioComprovantesLiquidacao += " and (liquidacao.empenho.credor.id in (${pCredor.join(', ')}) or liquidacao.empenho.precatorio.credor.id in (${pCredor.join(', ')}) or liquidacao.empenho.divida.credor.id in (${pCredor.join(', ')}))"
  criterioComprovantes += " and credor.id in (${pCredor.join(', ')})"
  filtroLiquidacoesEmpenhos += " and empenho.credor.id in (${pCredor.join(', ')})"
}

pTipoDocumento = pTipoDocumento.join(',')

listIdsLiq = [0]

if(!(pTipoDocumento.contains('E')) || !(pTipoDocumento.contains('R'))){
  if(pTipoDocumento.contains('R')) {
    filtroLiquidacoesEmpenhos += " and restoPagar = true"
    listIdsLiq = fonteLiquidacoesEmpenhos.busca(criterio: filtroLiquidacoesEmpenhos, campos: "id").collect{it.id}
  } else if (pTipoDocumento.contains('E')) {
    filtroLiquidacoesEmpenhos += " and restoPagar = false"
    listIdsLiq = fonteLiquidacoesEmpenhos.busca(criterio: filtroLiquidacoesEmpenhos, campos: "id").collect{it.id}
  } 
}
if(pClassificacao && pClassificacao != 'T'){
  criterioComprovantes += " and classificacao = '$pClassificacao'"
}

mapPagamentos = [:]
mapLiquidacoesAnu = [:]
mapDespesasExtrasAnu = [:]
mapComprovantes = [:]
mapSaldos = [:]
listIdsComprovantes = []
totalComprovantes = 0

dataNula = Datas.data(1800,1,1)

if((pTipoDocumento.contains('E') || pTipoDocumento.contains('R')) && !pDespesaExtra){
  
  dadosLiquidacoesEmpenhos = fonteAnulacoesLiquidacoesEmpenhos.busca(campos: "liquidacao(id), anulacao(valor)").each{ itemLiquidacoesEmpenhos ->
    if(!mapLiquidacoesAnu[itemLiquidacoesEmpenhos.liquidacao.id]){
      mapLiquidacoesAnu[itemLiquidacoesEmpenhos.liquidacao.id] = [anulacao: itemLiquidacoesEmpenhos.anulacao.valor]
    }else{
      mapLiquidacoesAnu[itemLiquidacoesEmpenhos.liquidacao.id].anulacao += itemLiquidacoesEmpenhos.anulacao.valor
    }
  }
  
  criterioAux = criterioComprovantesLiquidacao
  
  listIdsLiq.collate(200).each{ idsLiq ->
    
    criterioComprovantesLiquidacao = criterioAux
    
    if(!(pTipoDocumento.contains('E')) || !(pTipoDocumento.contains('R'))){
      criterioComprovantesLiquidacao += " and liquidacao.id in (${idsLiq.join(', ')})"
    }
    
    //DADOS COMPROVANTES LIQUIDAÇÕES
    dadosComprovantesLiquidacoes = fonteComprovantesLiquidacoes.busca(criterio: criterioComprovantesLiquidacao, campos: "id, liquidacao(id, valor, numeroCadastro(numero), data, empenho(credor(id), divida(credor(id)), precatorio(credor(id)), numeroCadastro(numero), exercicio(ano)), exercicio(ano)), comprovanteVinculo(comprovante(id, data, valor, valorDesconto, tipo(descricao, id), numero, classificacao, credor(credorReinf(produtorRural)), retencaoPrevidenciariaProdutorRural(valorInss, valorRat, valorSenar)), valor)").each{ itemComprovantesLiquidacoes ->
      
      if(pClassificacao && pClassificacao != 'T'){
        if(itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.classificacao != pClassificacao){
          return
        }
      }
      
      listIdsComprovantes << itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.id
      
      chave = [
        idVinculo: itemComprovantesLiquidacoes.liquidacao.id,
        idComp: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.id
      ]
      
      //chave = itemComprovantesLiquidacoes.id
      idLiq = itemComprovantesLiquidacoes.liquidacao.id
      chaveSaldo = itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.id
      valorAnulado = mapLiquidacoesAnu[idLiq] ? mapLiquidacoesAnu[idLiq].anulacao : 0
      
      if(!mapSaldos[chaveSaldo]){
        totalComprovantes += itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.valor - itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.valorDesconto
        mapSaldos[chaveSaldo] = [saldoPendente: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.valor - itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.valorDesconto - itemComprovantesLiquidacoes.comprovanteVinculo.valor + valorAnulado]
      }else{
        mapSaldos[chaveSaldo]['saldoPendente'] -= itemComprovantesLiquidacoes.comprovanteVinculo.valor
        mapSaldos[chaveSaldo]['saldoPendente'] += valorAnulado
      }
      
      produtorRural = itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.credorReinf.produtorRural.value
      
      if(!mapComprovantes[chave]){
        
        mapComprovantes[chave] = [
          vinculo: '1',
          tipoDoc: 'LI',
          numeroDoc: itemComprovantesLiquidacoes.liquidacao.numeroCadastro.numero + '/' + itemComprovantesLiquidacoes.liquidacao.exercicio.ano,
          numeroDocSorted: itemComprovantesLiquidacoes.liquidacao.numeroCadastro.numero,
          exercicioDocSorted:itemComprovantesLiquidacoes.liquidacao.exercicio.ano,
          valorDoc: itemComprovantesLiquidacoes.liquidacao.valor,
          valorAnuladoDoc: mapLiquidacoesAnu[idLiq] ? mapLiquidacoesAnu[idLiq].anulacao : 0,
          dataComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.data,
          dataComprovanteFormatada: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.data.format("dd/MM/yyyy"),
          dataDoc: itemComprovantesLiquidacoes.liquidacao.data,
          dataDocFormatada: itemComprovantesLiquidacoes.liquidacao.data.format("dd/MM/yyyy"),
          dataPgto: dataNula,
          dataPgtoFormatada: '',
          numeroEmpenho: itemComprovantesLiquidacoes.liquidacao.empenho.numeroCadastro.numero + '/' + itemComprovantesLiquidacoes.liquidacao.empenho.exercicio.ano,
          tipoComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.tipo.descricao,
          numeroComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.numero,
          valorComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.valor - itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.valorDesconto,
          valorComprometido: mapLiquidacoesAnu[idLiq] ? itemComprovantesLiquidacoes.comprovanteVinculo.valor - mapLiquidacoesAnu[idLiq].anulacao : itemComprovantesLiquidacoes.comprovanteVinculo.valor,
          saldoPendente: mapSaldos[chaveSaldo].saldoPendente,
          siaficIdentificacao: siaficIdentificacao,
          listaAssinaturas: listaAssinaturas,
          totalComprovantes: totalComprovantes,
          retencoesPrevidenciarias: produtorRural ? [[
            codigo: '',
            valorInss: 0,
            baseInss: 0,
            valorSubContratados: 0,
            valor15Anos: 0,
            valor20Anos: 0,
            valor25Anos: 0,
            inssRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorInss,
            ratRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorRat,
            senarRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorSenar,
          ]]: [],
          retencoesFontes: []
        ]
      }else{
        mapComprovantes[chave] << [
          vinculo: '1',
          tipoDoc: 'LI',
          numeroDoc: itemComprovantesLiquidacoes.liquidacao.numeroCadastro.numero + '/' + itemComprovantesLiquidacoes.liquidacao.exercicio.ano,
          numeroDocSorted: itemComprovantesLiquidacoes.liquidacao.numeroCadastro.numero,
          exercicioDocSorted:itemComprovantesLiquidacoes.liquidacao.exercicio.ano,
          valorDoc: itemComprovantesLiquidacoes.liquidacao.valor,
          valorAnuladoDoc: mapLiquidacoesAnu[idLiq] ? mapLiquidacoesAnu[idLiq].anulacao : 0,
          dataComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.data,
          dataComprovanteFormatada: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.data.format("dd/MM/yyyy"),
          dataDoc: itemComprovantesLiquidacoes.liquidacao.data,
          dataDocFormatada: itemComprovantesLiquidacoes.liquidacao.data.format("dd/MM/yyyy"),
          dataPgto: dataNula,
          dataPgtoFormatada: '',
          numeroEmpenho: itemComprovantesLiquidacoes.liquidacao.empenho.numeroCadastro.numero + '/' + itemComprovantesLiquidacoes.liquidacao.empenho.exercicio.ano,
          tipoComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.tipo.descricao,
          numeroComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.numero,
          valorComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.valor - itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.valorDesconto,
          valorComprometido: mapLiquidacoesAnu[idLiq] ? itemComprovantesLiquidacoes.comprovanteVinculo.valor - mapLiquidacoesAnu[idLiq].anulacao : itemComprovantesLiquidacoes.comprovanteVinculo.valor,
          saldoPendente: mapSaldos[chaveSaldo].saldoPendente,
          siaficIdentificacao: siaficIdentificacao,
          listaAssinaturas: listaAssinaturas,
          totalComprovantes: totalComprovantes,
          retencoesPrevidenciarias: produtorRural ? [[
            codigo: '',
            valorInss: 0,
            baseInss: 0,
            valorSubContratados: 0,
            valor15Anos: 0,
            valor20Anos: 0,
            valor25Anos: 0,
            inssRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorInss,
            ratRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorRat,
            senarRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorSenar,
          ]]: [],
          retencoesFontes: []
        ]
      }
    }//FIM BUSCA LIQUIDAÇÕES
  }//FIM COLLATE ID RESTOS
}//FIM DOCUMENTOS EMPENHO, RESTOS

//--------------------------------------------------------------------------------

if((pTipoDocumento.contains('D')) && !pLiquidacao && !pEmpenho){
  
  //MAP ANULAÇÕES
  dadosDespesasExtras = fonteAnulacoesDespesasExtras.busca(campos: "anulacao(valor), despesaExtra(id)").each{ itemDespesasExtras ->
    if(!mapDespesasExtrasAnu[itemDespesasExtras.despesaExtra.id]){
      mapDespesasExtrasAnu[itemDespesasExtras.despesaExtra.id] = [anulacao: itemDespesasExtras.anulacao.valor]
    }else{
      mapDespesasExtrasAnu[itemDespesasExtras.despesaExtra.id].anulacao += itemDespesasExtras.anulacao.valor
    }
  }
  
  //DADOS COMPROVANTES DESPESAS EXTRAS
  dadosDespesasExtras = fonteDespesasExtras.busca(criterio: criterioComprovantesDespesaExtra, campos: "id, despesaExtra(id, credor(id), valor, baixa(data), numeroCadastro(numero), data, exercicio(ano)), comprovanteVinculo(valor, comprovante(id, data, valor, valorDesconto, tipo(descricao, id), numero, classificacao, credor(credorReinf(produtorRural)), retencaoPrevidenciariaProdutorRural(valorInss, valorRat, valorSenar)))").each{ itemDespesasExtras ->
    
    if(pClassificacao && pClassificacao != 'T'){
      if(itemDespesasExtras.comprovanteVinculo.comprovante.classificacao != pClassificacao){
        return
      }
    }
    
    listIdsComprovantes << itemDespesasExtras.comprovanteVinculo.comprovante.id
    
    chave = [
      idVinculo: itemDespesasExtras.id,
      idComp: itemDespesasExtras.comprovanteVinculo.comprovante.id
    ]
    //chave = itemDespesasExtras.id
    idDE = itemDespesasExtras.despesaExtra.id
    chaveSaldo = itemDespesasExtras.comprovanteVinculo.comprovante.id
    
    valorAnulado = mapDespesasExtrasAnu[idDE] ? mapDespesasExtrasAnu[idDE].anulacao : 0
    
    if(!mapSaldos[chaveSaldo]){
      totalComprovantes += itemDespesasExtras.comprovanteVinculo.comprovante.valor - itemDespesasExtras.comprovanteVinculo.comprovante.valorDesconto
      mapSaldos[chaveSaldo] = [saldoPendente: itemDespesasExtras.comprovanteVinculo.comprovante.valor - itemDespesasExtras.comprovanteVinculo.comprovante.valorDesconto - itemDespesasExtras.comprovanteVinculo.valor + valorAnulado]
    }else{
      mapSaldos[chaveSaldo]['saldoPendente'] -= itemDespesasExtras.comprovanteVinculo.valor
      mapSaldos[chaveSaldo]['saldoPendente'] += valorAnulado
    }
    
    produtorRural = itemDespesasExtras.comprovanteVinculo.comprovante.credor.credorReinf.produtorRural.value
    
    if(!mapComprovantes[chave]){
      
      mapComprovantes[chave] = [
        vinculo: '1',
        tipoDoc: 'DE',
        numeroDoc: itemDespesasExtras.despesaExtra.numeroCadastro.numero + '/' + itemDespesasExtras.despesaExtra.exercicio.ano,
        numeroDocSorted: itemDespesasExtras.despesaExtra.numeroCadastro.numero,
        exercicioDocSorted: itemDespesasExtras.despesaExtra.exercicio.ano,
        valorDoc: itemDespesasExtras.despesaExtra.valor,
        valorAnuladoDoc: mapDespesasExtrasAnu[idDE] ? mapDespesasExtrasAnu[idDE].anulacao : 0,
        dataComprovante: itemDespesasExtras.comprovanteVinculo.comprovante.data,
        dataComprovanteFormatada: itemDespesasExtras.comprovanteVinculo.comprovante.data.format("dd/MM/yyyy"),
        dataDoc: itemDespesasExtras.despesaExtra.data,
        dataDocFormatada: itemDespesasExtras.despesaExtra.data.format("dd/MM/yyyy"),
        dataPgto: itemDespesasExtras.despesaExtra.baixa.data,
        dataPgtoFormatada: itemDespesasExtras.despesaExtra.baixa.data.ano > 1800 ? itemDespesasExtras.despesaExtra.baixa.data.format("dd/MM/yyyy") : '',
        numeroEmpenho: '',
        tipoComprovante: itemDespesasExtras.comprovanteVinculo.comprovante.tipo.descricao,
        numeroComprovante: itemDespesasExtras.comprovanteVinculo.comprovante.numero,
        valorComprovante: itemDespesasExtras.comprovanteVinculo.comprovante.valor - itemDespesasExtras.comprovanteVinculo.comprovante.valorDesconto,
        valorComprometido: mapDespesasExtrasAnu[idDE] ? itemDespesasExtras.comprovanteVinculo.valor - mapDespesasExtrasAnu[idDE].anulacao : itemDespesasExtras.comprovanteVinculo.valor,
        saldoPendente: mapSaldos[chaveSaldo].saldoPendente,
        siaficIdentificacao: siaficIdentificacao,
        listaAssinaturas: listaAssinaturas,
        totalComprovantes: totalComprovantes,
        retencoesPrevidenciarias: produtorRural ? [[
          codigo: '',
          valorInss: 0,
          baseInss: 0,
          valorSubContratados: 0,
          valor15Anos: 0,
          valor20Anos: 0,
          valor25Anos: 0,
          inssRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorInss,
          ratRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorRat,
          senarRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorSenar,
        ]]: [],
        retencoesFontes: []
      ]
    }else{
      mapComprovantes[chave] << [
        vinculo: '1',
        tipoDoc: 'DE',
        numeroDoc: itemDespesasExtras.despesaExtra.numeroCadastro.numero + '/' + itemDespesasExtras.despesaExtra.exercicio.ano,
        numeroDocSorted: itemDespesasExtras.despesaExtra.numeroCadastro.numero,
        exercicioDocSorted: itemDespesasExtras.despesaExtra.exercicio.ano,
        valorDoc: itemDespesasExtras.despesaExtra.valor,
        valorAnuladoDoc: mapDespesasExtrasAnu[idDE] ? mapDespesasExtrasAnu[idDE].anulacao : 0,
        dataComprovante: itemDespesasExtras.comprovanteVinculo.comprovante.data,
        dataComprovanteFormatada: itemDespesasExtras.comprovanteVinculo.comprovante.data.format("dd/MM/yyyy"),
        dataDoc: itemDespesasExtras.despesaExtra.data,
        dataDocFormatada: itemDespesasExtras.despesaExtra.data.format("dd/MM/yyyy"),
        dataPgto: itemDespesasExtras.despesaExtra.baixa.data,
        dataPgtoFormatada: itemDespesasExtras.despesaExtra.baixa.data.ano > 1800 ? itemDespesasExtras.despesaExtra.baixa.data.format("dd/MM/yyyy") : '',
        numeroEmpenho: '',
        tipoComprovante: itemDespesasExtras.comprovanteVinculo.comprovante.tipo.descricao,
        numeroComprovante: itemDespesasExtras.comprovanteVinculo.comprovante.numero,
        valorComprovante: itemDespesasExtras.comprovanteVinculo.comprovante.valor - itemDespesasExtras.comprovanteVinculo.comprovante.valorDesconto,
        valorComprometido: mapDespesasExtrasAnu[idDE] ? itemDespesasExtras.comprovanteVinculo.valor - mapDespesasExtrasAnu[idDE].anulacao : itemDespesasExtras.comprovanteVinculo.valor,
        saldoPendente: mapSaldos[chaveSaldo].saldoPendente,
        siaficIdentificacao: siaficIdentificacao,
        listaAssinaturas: listaAssinaturas,
        totalComprovantes: totalComprovantes,
        retencoesPrevidenciarias: produtorRural ? [[
          codigo: '',
          valorInss: 0,
          baseInss: 0,
          valorSubContratados: 0,
          valor15Anos: 0,
          valor20Anos: 0,
          valor25Anos: 0,
          inssRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorInss,
          ratRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorRat,
          senarRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorSenar,
        ]]: [],
        retencoesFontes: []
      ]
    }
  }//FIM BUSCA DESPESAS EXTRAS
}//FIM DOCUMENTOS DESPESAS EXTRAS

if(pVinculo == 'NAO'){
  
  if (listIdsComprovantes) {
    criterioComprovantes += " and id not in (${listIdsComprovantes.join(', ')})"
  }
  
  dadosComprovantes = fonteComprovantes.busca(criterio: criterioComprovantes, campos: "id, credor(id, credorReinf(produtorRural)), data, tipo(descricao), numero, valor, retencaoPrevidenciariaProdutorRural(valorInss, valorRat, valorSenar)").each{ itemComprovantes ->
    
    produtorRural = itemComprovantes.credor.credorReinf.produtorRural
    chave = [idComp: itemComprovantes.id]
    
    if(!mapComprovantes[chave]){
      
      totalComprovantes += itemComprovantes.valor
      
      mapComprovantes[chave] = [
        vinculo: '2',
        tipoDoc: '',
        numeroDoc: '',
        numeroDocSorted: '',
        exercicioDocSorted: '',
        valorDoc: 0,
        valorAnuladoDoc: 0,
        dataComprovante: itemComprovantes.data,
        dataComprovanteFormatada: itemComprovantes.data.format("dd/MM/yyyy"),
        dataDoc: '',
        dataDocFormatada: '',
        dataPgto: dataNula,
        dataPgtoFormatada: '',
        numeroEmpenho: '',
        tipoComprovante: itemComprovantes.tipo.descricao,
        numeroComprovante: itemComprovantes.numero,
        valorComprovante: itemComprovantes.valor,
        valorComprometido: 0,
        saldoPendente: itemComprovantes.valor,
        siaficIdentificacao: siaficIdentificacao,
        listaAssinaturas: listaAssinaturas,
        totalComprovantes: totalComprovantes,
        retencoesPrevidenciarias: produtorRural ? [[
          codigo: '',
          valorInss: 0,
          baseInss: 0,
          valorSubContratados: 0,
          valor15Anos: 0,
          valor20Anos: 0,
          valor25Anos: 0,
          inssRural: itemComprovantes.retencaoPrevidenciariaProdutorRural.valorInss,
          ratRural: itemComprovantes.retencaoPrevidenciariaProdutorRural.valorRat,
          senarRural: itemComprovantes.retencaoPrevidenciariaProdutorRural.valorSenar,
        ]]: [],
        retencoesFontes: []
      ]
    }else{
      mapComprovantes[chave] << [
        vinculo: '2',
        tipoDoc: '',
        numeroDoc: '',
        numeroDocSorted: '',
        exercicioDocSorted: '',
        valorDoc: 0,
        valorAnuladoDoc: 0,
        dataComprovante: itemComprovantes.data,
        dataComprovanteFormatada: itemComprovantes.data.format("dd/MM/yyyy"),
        dataDoc: '',
        dataDocFormatada: '',
        dataPgto: dataNula,
        dataPgtoFormatada: '',
        numeroEmpenho: '',
        tipoComprovante: itemComprovantes.tipo.descricao,
        numeroComprovante: itemComprovantes.numero,
        valorComprovante: itemComprovantes.valor,
        valorComprometido: 0,
        saldoPendente: itemComprovantes.valor,
        siaficIdentificacao: siaficIdentificacao,
        listaAssinaturas: listaAssinaturas,
        totalComprovantes: totalComprovantes,
        retencoesPrevidenciarias: produtorRural ? [[
          codigo: '',
          valorInss: 0,
          baseInss: 0,
          valorSubContratados: 0,
          valor15Anos: 0,
          valor20Anos: 0,
          valor25Anos: 0,
          inssRural: itemComprovantes.retencaoPrevidenciariaProdutorRural.valorInss,
          ratRural: itemComprovantes.retencaoPrevidenciariaProdutorRural.valorRat,
          senarRural: itemComprovantes.retencaoPrevidenciariaProdutorRural.valorSenar,
        ]]: [],
        retencoesFontes: []
      ]
    }
  }//FIM BUSCAR COMPROVANTES GERAL
}//FIM COMPROVANTES GERAL VINCULO = NAO



fonteRetencoesPrevidenciarias = Dados.contabilidade.v1.retencoesPrevidenciariasPrestadorServico;
retencoesPrevidenciarias = fonteRetencoesPrevidenciarias.busca(campos: "retencaoPrevidenciariaPrestadorServico(codigoServico, valorInss, baseCalculoInss, valorRetSubContratados, valorServico15Anos, valorServico20Anos, valorServico25Anos), comprovante(id)").groupBy { it.comprovante.id }.collectEntries { chave, valor ->
  
  [
    (chave): valor.collect { [
      codigo: it.retencaoPrevidenciariaPrestadorServico.codigoServico?.value,
      valorInss: it.retencaoPrevidenciariaPrestadorServico.valorInss,
      baseInss: it.retencaoPrevidenciariaPrestadorServico.baseCalculoInss,
      valorSubContratados: it.retencaoPrevidenciariaPrestadorServico.valorRetSubContratados,
      valor15Anos: it.retencaoPrevidenciariaPrestadorServico.valorServico15Anos,
      valor20Anos: it.retencaoPrevidenciariaPrestadorServico.valorServico20Anos,
      valor25Anos: it.retencaoPrevidenciariaPrestadorServico.valorServico25Anos,
      inssRural: 0,
      ratRural: 0,
      senarRural: 0,
    ] }
  ]
}

fonteRetencoesFontes = Dados.contabilidade.v1.retencoesFontesComprovantes;
retencoesFontes = fonteRetencoesFontes.busca(campos: "comprovante(id), retencaoFonte(credor(nome), naturezaRendimento, origemNaturezaRendimento, origemRendimentoIsento, valorBruto, valorImpostoRenda, valorImpostoRendaBaseCalculo, valorRendimentoIsento, valorCsll, valorCsllBaseCalculo, valorCofins, valorCofinsBaseCalculo, valorPisPasep, valorPisPasepBaseCalculo, valorAgregado, valorAgregadoBaseCalculo)").groupBy { it.comprovante.id }.collectEntries { chave, valor ->
  [
    (chave): valor.collect { [
      credor: it.retencaoFonte.credor.nome,
      natureza: getValor(it.retencaoFonte.naturezaRendimento),
      classificacao: getDescricao(it.retencaoFonte.origemNaturezaRendimento),
      isentoOuNaoTributavel: getValor(it.retencaoFonte.origemRendimentoIsento),
      valorBruto: it.retencaoFonte.valorBruto,
      valorImpostoRenda: it.retencaoFonte.valorImpostoRenda,
      valorImpostoRendaBaseCalculo: it.retencaoFonte.valorImpostoRendaBaseCalculo,
      valorRendimentoIsento: it.retencaoFonte.valorRendimentoIsento,
      valorCsll: it.retencaoFonte.valorCsll,
      valorCsllBaseCalculo: it.retencaoFonte.valorCsllBaseCalculo,
      valorCofins: it.retencaoFonte.valorCofins,
      valorCofinsBaseCalculo: it.retencaoFonte.valorCofinsBaseCalculo,
      valorPisPasep: it.retencaoFonte.valorPisPasep,
      valorPisPasepBaseCalculo: it.retencaoFonte.valorPisPasepBaseCalculo,
      valorAgregado: it.retencaoFonte.valorAgregado,
      valorAgregadoBaseCalculo: it.retencaoFonte.valorAgregadoBaseCalculo,
    ] }
  ]
}

mapComprovantes.findAll{it.value.vinculo == '1'}.keySet().idVinculo.collate(200).each{ idVinculos ->
  dadosPagamentos = fontePagamentosVinculosLiquidacoes.busca(criterio: "liquidacao.id in (${idVinculos.join(', ')})", campos: "liquidacao(id), pagamento(data)").each{
    mapPagamentos[it.liquidacao.id] = it.pagamento.data
  }
}

mapComprovantes.each{chave, valor ->
  
  if(mapPagamentos[chave.idVinculo]){
    mapComprovantes[chave]['dataPgto'] = mapPagamentos[chave.idVinculo]
    mapComprovantes[chave]['dataPgtoFormatada'] = mapPagamentos[chave.idVinculo].format("dd/MM/yyyy")
  }
  
  if(retencoesPrevidenciarias[chave.idComp]){
    mapComprovantes[chave]['retencoesPrevidenciarias'] = retencoesPrevidenciarias[chave.idComp]
  }
  
  if(retencoesFontes[chave.idComp]){
    mapComprovantes[chave]['retencoesFontes'] = retencoesFontes[chave.idComp]
  }
  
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

if (p_retencoesEFDReinf == "SIM") {
  mapComprovantes = mapComprovantes.findAll { comprovante ->
    comprovante.value.retencoesPrevidenciarias || comprovante.value.retencoesFontes
  }
}

mapComprovantes = mapComprovantes.sort{a, b -> a.value.get('vinculo') <=> b.value.get('vinculo') ?: a.value.get(pOrdenar) <=> b.value.get(pOrdenar)}

mapComprovantes.each{chave, valor ->
  //imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte