// imports
enumerador = importar "enumerador"

// fontes
fonteTrib = Dados.tributos.v2
fonteProc = Dados.procuradoria.v2;

// FUNÇÃO PARA FORMATAR CPF, CNPJ OU DEIXAR VAZIO
formatarCpfCnpj = { cpfCnpj -> 
  campoFormatado = "";
  if (cpfCnpj.tamanho() == 14) {
    campoFormatado = cpfCnpj.subTexto(0,2) + ".";
    campoFormatado += cpfCnpj.subTexto(2,3) + ".";
    campoFormatado += cpfCnpj.subTexto(5,3) + "/";
    campoFormatado += cpfCnpj.subTexto(8,4) + "-";
    campoFormatado += cpfCnpj.subTexto(12,2);
  } else {
    if (cpfCnpj.tamanho() == 11) {
      campoFormatado = cpfCnpj.subTexto(0,3) + ".";
      campoFormatado += cpfCnpj.subTexto(3,3) + ".";
      campoFormatado += cpfCnpj.subTexto(6,3) + "-";
      campoFormatado += cpfCnpj.subTexto(9,2);
    }
  }
  retornar campoFormatado
}

// RECEBE O REGISTRO DA FONTE imoveis.busca() E RETORNA A INSCRIÇÃO IMOBILIARIA FORMATADA	
montarInscricaoImobiliaria = { imovel ->
  retorno = ""
  
  se(imovel?:false){
    retorno = "${imovel.inscricaoImobiliaria.campo1}.${imovel.inscricaoImobiliaria.campo2}.${imovel.inscricaoImobiliaria.campo3}.${imovel.inscricaoImobiliaria.campo4}.${imovel.inscricaoImobiliaria.campo5}.${Caracteres.direita('000'+imovel.unidade,3)}"
  }
  
  retornar retorno
}

// FUNÇÃO PARA FORMATAR NÚMERO DO PROCESSO JUDICIAL
formatarProcessoJudicial = { processo -> 
  processoFormatado = processo
  if (processo.tamanho() == 20) {
    processoFormatado = processo.substring(0,7) + "-" +
      processo.substring(7,9) + "." +
      processo.substring(9,13) + "." +
      processo.substring(13,14) + "." +
      processo.substring(14,16) + "." +
      processo.substring(16)
  }
  retornar processoFormatado
}

// FUNÇÃO PARA CALCULAR CUSTAS E HONORÁRIOS
calculaCustasEHonoraios = { valor -> 
  mapaCustasEHonorarios = []
  
  se (valor > 0) {
    Datahoje = Datas.hoje();
    primeiroDiaDoAno = Datas.data(Datahoje.ano,1 ,1 );
    dataSelecao = Datas.formatar(primeiroDiaDoAno, "yyyy-MM-dd");
    
    citacaoCorreio = fonteTrib.indexadores.movimentacoes.busca(criterio: "indexador.id = 36568 and dtMovimentacao = '$dataSelecao'", primeiro: true );
    atoEscrivao = fonteTrib.indexadores.movimentacoes.busca(criterio: "indexador.id = 36569 and dtMovimentacao = '$dataSelecao'", primeiro: true );
    caarj = fonteTrib.indexadores.movimentacoes.busca(criterio: "indexador.id = 36570 and dtMovimentacao = '$dataSelecao'", primeiro: true );
    atpExtra = fonteTrib.indexadores.movimentacoes.busca(criterio: "indexador.id = 36571 and dtMovimentacao = '$dataSelecao'", primeiro: true );
    acre20 = fonteTrib.indexadores.movimentacoes.busca(criterio: "indexador.id = 36572 and dtMovimentacao = '$dataSelecao'", primeiro: true );
    fundperj = fonteTrib.indexadores.movimentacoes.busca(criterio: "indexador.id = 36574 and dtMovimentacao = '$dataSelecao'", primeiro: true );
    funperj = fonteTrib.indexadores.movimentacoes.busca(criterio: "indexador.id = 36575 and dtMovimentacao = '$dataSelecao'", primeiro: true );
    distri2 = fonteTrib.indexadores.movimentacoes.busca(criterio: "indexador.id = 36576 and dtMovimentacao = '$dataSelecao'", primeiro: true );
    taxaJudicMin = fonteTrib.indexadores.movimentacoes.busca(criterio: "indexador.id = 36573 and dtMovimentacao = '$dataSelecao'", primeiro: true );
    
    ultimoDiaDoAno = Datas.data(Datahoje.ano,12 ,31 )
    dataSelecao = Datas.formatar(ultimoDiaDoAno, "yyyy-MM-dd")
    taxaJudicMax = fonteTrib.indexadores.movimentacoes.busca(criterio: "indexador.id = 36573 and dtMovimentacao = '$dataSelecao'", primeiro: true )
    
    valorDasTaxas = citacaoCorreio.vlMovimentacao
    valorDasTaxas += atoEscrivao.vlMovimentacao
    valorDasTaxas += caarj.vlMovimentacao
    valorDasTaxas += atpExtra.vlMovimentacao
    valorDasTaxas += acre20.vlMovimentacao
    valorDasTaxas += fundperj.vlMovimentacao
    valorDasTaxas += funperj.vlMovimentacao
    valorDasTaxas += distri2.vlMovimentacao
    
    valorJudiciario = 0;
    se (((valor) * 0.04) < taxaJudicMin.vlMovimentacao) {
      valorJudiciario = taxaJudicMin.vlMovimentacao
    }senao{
      se (((valor) * 0.04) > taxaJudicMax.vlMovimentacao) {
        valorJudiciario = taxaJudicMax.vlMovimentacao
      } senao {
        valorJudiciario = ((valor) * 0.04)
      }
    }
    valorDasTaxas += valorJudiciario;
    
    mapaCustasEHonorarios = [
      valorCustas: valorDasTaxas,
      valorHonorarios: valor * 0.10
    ]
  } senao {
    mapaCustasEHonorarios = [
      valorCustas: 0,
      valorHonorarios: 0
    ]
  }
  
  retornar mapaCustasEHonorarios
}

retornaPessoaTrib = { idPessoaProc ->
  mapaContribTrib = []
  
  se(idPessoaProc?:false){
    dividaProc = fonteProc.dividas.buscar(criterio: "idPessoa = ${idPessoaProc}",campos: "idUnico",primeiro: true)
    dividaTrib = fonteTrib.dividas.busca(criterio: "codigoLong = ${dividaProc.idUnico}",primeiro: true)
    
    mapaContribTrib = [
      id: dividaTrib.contribuinte.id,
      codigo: dividaTrib.contribuinte.codigo
    ]
  }
  
  retornar mapaContribTrib
}

ultimaMovimentacaoTipo = {execucaoId ->
  tipo = []
  
  se(execucaoId?:false){
    dadosMov = fonteProc.execucoesFiscaisMov.buscar(campos: "tipo", criterio: "idExecucaoFiscal = $execucaoId", ordenacao: "dataMovimentacao desc", primeiro: true)
    tipoMov = dadosMov ? fonteProc.tiposMovimentacoes.buscar(criterio:"id = $dadosMov.idTipoMovimento", primeiro:true) : []
    
    tipo = [
      id: tipoMov?.id?:"",
      descricao: tipoMov?.descricao?:"",
      alteraSituacao: tipoMov?.alteraSituacao?:"",
      situacao: tipoMov?.situacao?:"",
      padrao: tipoMov?.padrao?:""
    ]
  }
  
  retornar tipo
}

// UNIFICA LISTA SEGUINDO O MODELO *,*,* e *
joinWithE = { list ->
  ret = list.unique().sort()
  se (list.size() > 2) {
    last = list.last()
    list.remove(list.size() - 1)
    ret = list.join(", ") + " e " + last
  } senao {
    ret = list.join(" e ")
  }
  
  retornar ret
}

//AUMENTA EM 1 O NÚMERO DO DOCUMENTO
atualizaNumeroDocumento = { documentoId, numeroAtual ->
  Dados.tributos.v2.tabelaAuxiliar.registros.atualiza(
    parametros: [codigoTabelaAuxiliar: 7, idRegistro: documentoId],
    conteudo: [
      campo3: numeroAtual + 1
    ]
  )
}

//VERIFICA SE JÁ EXISTE UM NÚMERO PARA AQUELE DOCUMENTO NO ANO ATUAL, SE NÃO EXISTIR ELE CRIA UM REGISTRO NOVO PARA O ANO ATUAL COM O NÚMERO 1
pegarNumeroDocumento = { nomeRegistro ->
  retorno = ""
  documento = Dados.tributos.v2.tabelaAuxiliar.registros.busca(criterio: "campo1 = '$nomeRegistro' and campo2 = '${Datas.hoje().ano()}'", parametros:["codigoTabelaAuxiliar":7], primeiro:true)

  se(documento?:false){
    atualizaNumeroDocumento(documento.id, Numeros.numero(documento.campo3))
    
	retorno = (Numeros.numero(documento.campo3) + 1)
  }senao{
    Dados.tributos.v2.tabelaAuxiliar.registros.cria(
      parametros: [codigoTabelaAuxiliar: 7],
      conteudo: [
        campo1: nomeRegistro,
        campo2: Datas.hoje().ano,
        campo3: 1
      ]
    )
    
    retorno = 1
  }
  
  retornar retorno
}

//FUNÇÃO PARA FORMATAR TELEFONE
formatarTelefone = { numero ->
  retorno = ""
  
  if(numero?:false){
    if(numero.size() == 10){
      retorno = "(${numero.esquerda(2)}) ${Caracteres.direita(numero.esquerda(6),4)}-${numero.direita(4)}"
    }else if(numero.size() == 11){
      retorno = "(${numero.esquerda(2)}) ${Caracteres.direita(numero.esquerda(7),5)}-${numero.direita(4)}"
    }else{
      retorno = numero
    }
  }else{
    retorno = ""
  }
  
  retornar retorno
}

// PEGA OS ACRÉSCIMOS DE UM LANÇAMENTO COM BASE NA DATA-BASE, DIFERENCIANDO PELO TIPO DO LANÇAMENTO
pegarAcrescimos = { lancamento, ids, database, nroParcela, receita ->
  retorno = []
  idLancs = ids.join(",")
  
  se(lancamento == "DEBITO"){
    acparametros = [debitos:idLancs, database: database]    
    acDebitos = Dados.tributos.v2.acrescimos.debitos.calcula(parametros:acparametros).collect{it}.findAll{it.abreviatura == receita}
    
    retorno = [
      total: acDebitos.sum{(it?.valor?:0) + (it?.juro?:0) + (it?.multa?:0) - (it?.desconto?:0)}?:0,
      multa: acDebitos.sum{(it?.multa?:0)}?:0,
      juros: acDebitos.sum{(it?.juro?:0)}?:0
    ]
  }
  se(lancamento == "DIVIDA_ATIVA"){
    acparametros = [dividas:idLancs, database: database]
    acDividas = Dados.tributos.v2.acrescimos.dividas.calcula(parametros:acparametros).collect{it}.findAll{it.abreviatura == receita}
    
    retorno = [
      total: acDividas.sum{(it?.valor?:0) + (it?.juro?:0) + (it?.multa?:0)}?:0,
      multa: acDividas.sum{(it?.multa?:0)}?:0,
      juros: acDividas.sum{(it?.juro?:0)}?:0
    ]
  }
  se(lancamento == "PARCELAMENTO"){
  	acparametros = [parcelamentos: idLancs, database:"$database"]
    acParcelam = Dados.tributos.v2.acrescimos.parcelamentos.calcula(parametros:acparametros).collect{it} //TALVEZ NÃO PRECISE, NEM DESSE NEM DE FILTRAR POR RECEITA
    acParcela = acParcelam.findAll{it.numeroParcela == nroParcela}
    
    retorno = [
      total: acParcela.sum{(it?.valor?:0) + (it?.juro?:0) + (it?.multa?:0) - (it?.desconto?:0)}?:0,
      multa: acParcela.sum{(it?.multa?:0)}?:0,
      juros: acParcela.sum{(it?.juro?:0)}?:0
    ] 
  }
  
  retornar retorno
}

buscaCamposAdicionaisImoveis = { infoAgrupamento, criterio, idImovel, ano ->
  valorCamposAdicionais = [];
  
  camposAdicionais = fonteTrib.imovel.camposAdicionais.busca(criterio: criterio, parametros: ["idImovel": idImovel, "ano": ano]);
  
  percorrer(camposAdicionais) { bci ->
    se(bci.agrupamento.descricao == infoAgrupamento) {
      se(enumerador.converter(bci.campoAdicional.tipo).valor != 'TEXTO'
         && enumerador.converter(bci.campoAdicional.tipo).valor != 'LISTA_SELECAO'
         && enumerador.converter(bci.campoAdicional.tipo).valor != 'MULTIPLA_SELECAO'
         && bci.vlCampo
         && bci.vlCampo > 0) {
        valorCamposAdicionais << [titulo: bci.campoAdicional.titulo, valor: Caracteres.substituir(Numeros.arredonda((bci.vlCampo + 0.00), 2).toString(), '.', ',')]
      } senao {
        se((enumerador.converter(bci.campoAdicional.tipo).valor == 'LISTA_SELECAO'
            || enumerador.converter(bci.campoAdicional.tipo).valor == 'MULTIPLA_SELECAO')
           && bci.opcoes?.trim()) {
          valorCamposAdicionais << [titulo: bci.campoAdicional.titulo, valor: bci.opcoes];
        }
        se(enumerador.converter(bci.campoAdicional.tipo).valor == 'TEXTO' && bci.texto?.trim()) {
          valorCamposAdicionais << [titulo: bci.campoAdicional.titulo, valor: bci.texto];
        }
      }
      se(bci.dhCampo != null && Datas.diferencaDias(bci.dhCampo, Datas.data(1800, 1, 1)) != 0) {
        valorCamposAdicionais << [titulo: bci.campoAdicional.titulo, valor: bci.dhCampo];
      }
    }
  }
  return valorCamposAdicionais;
}

Scripts.exportar(
  formatarCpfCnpj: formatarCpfCnpj,
  montarInscricaoImobiliaria: montarInscricaoImobiliaria,
  formatarProcessoJudicial: formatarProcessoJudicial,
  calculaCustasEHonoraios: calculaCustasEHonoraios,
  retornaPessoaTrib: retornaPessoaTrib,
  ultimaMovimentacaoTipo: ultimaMovimentacaoTipo,
  joinWithE: joinWithE,
  atualizaNumeroDocumento:atualizaNumeroDocumento,
  pegarNumeroDocumento: pegarNumeroDocumento,
  formatarTelefone: formatarTelefone,
  pegarAcrescimos: pegarAcrescimos,
  buscaCamposAdicionaisImoveis: buscaCamposAdicionaisImoveis
);