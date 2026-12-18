// criação do esquema
esquema = [
  contribCodigo: Esquema.caracter,
  contribNome: Esquema.caracter,
  contribCpfCnpj: Esquema.caracter,
  contribEspolio: Esquema.caracter,
  respEspolioTipo: Esquema.caracter,
  respEspolioNome: Esquema.caracter,
  respEspolioCpfCnpj: Esquema.caracter,
  
  processoCod: Esquema.inteiro,
  processoNum: Esquema.caracter,
  processoSituacao: Esquema.caracter,
  processoValorCausa: Esquema.numero,
  processoData: Esquema.caracter,
  processoAndamento: Esquema.caracter,
  processoIsenCustas: Esquema.caracter,
  processoIsenHono: Esquema.caracter,
  processoIsenProcesso: Esquema.caracter,
  processoValorHono: Esquema.numero,
  processoValorCustas: Esquema.numero,
  
  referCodigo: Esquema.inteiro,
  referTipo: Esquema.caracter,
  referEndereco: Esquema.caracter,
  referEnderecoCorresp: Esquema.caracter,
  referInscricao: Esquema.caracter,
  referValorVenal: Esquema.numero,
  referAreaTerreno: Esquema.numero,
  referAreaConstruida: Esquema.numero,
  referZona: Esquema.inteiro,
  referIsenCustas: Esquema.caracter,
  referIsenHono: Esquema.caracter,
  referIsenProcesso: Esquema.caracter,
  
  divAj: Esquema.caracter,
  divOrigem: Esquema.caracter,
  divSituacao: Esquema.caracter,
  
  parcNumero: Esquema.inteiro,
  parcSituacao: Esquema.caracter,
  parcParcelNums: Esquema.inteiro,
  parcParcelPagas: Esquema.inteiro,
  parcParcelVencidas: Esquema.inteiro,
  parcParcelAVencer: Esquema.inteiro,
  
  divValorPrincipal: Esquema.numero,
  divValorCorrecao: Esquema.numero,
  divValorJuros: Esquema.numero,
  divValorMulta: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)


// imports
enumerador = importar "enumerador"
enderecoUtils = importar "endereco_utils"
acrescimos = importar "acrescimos"
ajuizamentoSituacao = importar "ajuizamento_situacao"
FONTE_TRIBUTOS = Dados.tributos.v2;
// functions
camposAdicionaisImovel = {pImovel, pAno ->
  params = [idImovel: pImovel, ano: pAno]
  retornoCamposAdicionais = Dados.tributos.v2.imovel.camposAdicionais.busca(parametros: params)
  
  mapCamposAdicionais = [:]
  retornoCamposAdicionais.each{ camposAdicionais ->
    chave = camposAdicionais.campoAdicional.titulo
    mapCamposAdicionais[chave] = camposAdicionais
  }
  retornar mapCamposAdicionais
}

// fontes
fonteProcV1 = Dados.procuradoria.v1
fonteProc = Dados.procuradoria.v2
fonteTrib = Dados.tributos.v2

// entrada de dados
dataAtual = Datas.hoje()

pIdDocumento = parametros.idDocumento.valor
pTipoDocumento = parametros.tipoDocumento.valor
pAnoDocumento = parametros.anoDocumento.valor

peticaoInter = fonteProcV1.documentosDivida.buscar(parametros:["idDocumento":pIdDocumento,"tipoDocumento":pTipoDocumento,"anoDocumento":pAnoDocumento], primeiro: true)

// -----------------------------------------------------
// verificação de tabela auxiliar conforme ticket 56021
// -----------------------------------------------------
//+" aqui1"
pegaCodigo = fonteProc.execucoesFiscais.buscar(criterio: "codigoExecucao = $peticaoInter.codigoExecucaoFiscal and situacao != 'CANCELADO'", primeiro: true)?:nulo;
se(pegaCodigo==nulo){
  pegaCodigo = fonteProc.execucoesFiscais.buscar(criterio: "codigoExecucao = $peticaoInter.codigoExecucaoFiscal and", primeiro: true)?:nulo;
}
//"' and situacao != 'CANCELADO'", primeiro: true) -- ticket 45295
se (pegaCodigo.size() == 0){
  suspender 'Não existe execução fiscal para o processo ' + numeroDoProcesso + '!'
}
lista = []
lista << pegaCodigo.codigoExecucao
tabAuxiliar = Dados.tributos.v2.tabelaAuxiliar.registros.busca(parametros:["codigoTabelaAuxiliar":21]).find{it.campo1 == "$pegaCodigo.codigoExecucao"}?:nulo
se(tabAuxiliar?:false){ 
  agrupadas = tabAuxiliar?.campo2?.split(',')?:nulo
  percorrer(agrupadas){p ->
    lista << p
  }
  
}
// -----------------------------------------------------
// verificação de tabela auxiliar conforme ticket 56021 (fim)
// -----------------------------------------------------

percorrer(lista){k->
  
  dadosProcesso = fonteProc.execucoesFiscais.buscar(criterio: "codigoExecucao = $k", primeiro: true)
  // Substituir os dados do demonstrativo para a nova função ajuizamento_situacao
  ajuizamento = ajuizamentoSituacao.getAjuizamentoSituacao(k)
  
  numeroDoProcesso = fonteProc.execucoesFiscais.buscar(criterio: "codigoExecucao = $k", primeiro: true)?.processo?:nulo;
  
  // busca dos dados da pessoa executada
  dadosPessoa = fonteProc.pessoas.buscar(criterio: "id = $dadosProcesso.idExecutado", campos: "nome", primeiro: true)
  contribNome = dadosPessoa.nome
  contribCpfCnpj = dadosPessoa.cpfCnpj
  //dadosPessoaTrib = fonteTrib.contribuintes.busca(criterio: "cpfCnpj = '${dadosPessoa.cpfCnpj}'", campos: "codigo", primeiro: true)
  contribCodigo = ajuizamento.contribCodigo
  
  // [Custom 2026-12-18] responsável pelo espólio (representante legal do contribuinte no Tributos)
  contribEspolio = 'N'
  respEspolioTipo = ''
  respEspolioNome = ''
  respEspolioCpfCnpj = ''
  // a busca com primeiro: true devolve um registro que vale falso em "se (!x)"; e pedir
  // pessoaFisica(representanteLegal(...)) nos campos descarta quem não tem representante.
  // Por isso: duas buscas, lidas com each.
  contribTrib = nulo
  contribIdTrib = ajuizamento.contribIdTrib
  se (contribIdTrib) {
    fonteTrib.contribuintes.busca(criterio: "id = ${contribIdTrib}", campos: "id, nome, nomeSemEspolio").each { contribTrib = it }
  }
  nomeEspolio = (contribTrib?.nome ?: contribNome ?: '').toString()
  ehEspolio = nomeEspolio.toUpperCase().contains('ESPÓLIO') || nomeEspolio.toUpperCase().contains('ESPOLIO') || (contribTrib?.nome && contribTrib.nomeSemEspolio && contribTrib.nomeSemEspolio.toString() != contribTrib.nome.toString())
  se (ehEspolio) {
    contribEspolio = 'S'
    contribRep = nulo
    se (contribTrib?.id) {
      fonteTrib.contribuintes.busca(criterio: "id = ${contribTrib.id}", campos: "id, pessoaFisica(tipoRepresentanteLegal, representanteLegal(nome, cpfCnpj))").each { contribRep = it }
    }
    representante = contribRep?.pessoaFisica?.representanteLegal
    se (representante?.nome) {
      respEspolioTipo = contribRep?.pessoaFisica?.tipoRepresentanteLegal?.descricao ?: ''
      respEspolioNome = representante.nome
      doc = (representante.cpfCnpj ?: '').toString().replaceAll('[^0-9A-Za-z]', '')
      se (doc.length() == 11) {
        doc = doc.substring(0,3) + '.' + doc.substring(3,6) + '.' + doc.substring(6,9) + '-' + doc.substring(9)
      } senao {
        se (doc.length() == 14) {
          doc = doc.substring(0,2) + '.' + doc.substring(2,5) + '.' + doc.substring(5,8) + '/' + doc.substring(8,12) + '-' + doc.substring(12)
        }
      }
      respEspolioCpfCnpj = doc
    }
  }
  
  // busca dos dados do processo
  processoCod = dadosProcesso.codigoExecucao
  processoNum = ajuizamento.processoNumero
  processoSituacao = dadosProcesso.$situacao.descricao
  processoValorCausa = dadosProcesso.valorCausa
  processoData = dadosProcesso.dataCadastro.formatar('dd/MM/yyyy')
  
  // busca dos dados do andamento do processo
  dadosMov = fonteProc.execucoesFiscaisMov.buscar(campos: "comentario", criterio: "idExecucaoFiscal = $dadosProcesso.id", ordenacao: "dataMovimentacao desc", primeiro: true)
  dadosTpMov = fonteProc.tiposMovimentacoes.buscar(campos: "descricao", criterio: "id = $dadosMov.idTipoMovimento", primeiro: true)
  processoAndamento = dadosTpMov.descricao + ' - ' + dadosMov.comentario
  
  // busca dos dados da isenção por processo
  dadosIsencoesProc = fonteTrib.tabelaAuxiliar.registros.busca(criterio: "campo1 = '${numeroDoProcesso}' and campo3 is null", parametros:["codigoTabelaAuxiliar":4], primeiro: true)
  dadosIsencoesRefer = fonteTrib.tabelaAuxiliar.registros.busca(criterio: "campo1 = '${numeroDoProcesso}' and campo3 is not null", parametros:["codigoTabelaAuxiliar":4], primeiro: true)
  se (dadosIsencoesProc.size() > 0) {
    processoIsenCustas = dadosIsencoesProc.campo4
    processoIsenHono = dadosIsencoesProc.campo5
    processoIsenProcesso = dadosIsencoesProc.campo2
  } senao {
    se (dadosIsencoesRefer.size() > 0) {
      processoIsenCustas = 'Por inscrição'
      processoIsenHono = 'Por inscrição'
      processoIsenProcesso = 'Por inscrição'
    } senao {
      processoIsenCustas = 'não'
      processoIsenHono = 'não'
      processoIsenProcesso = ''
    }
  }
  
  processoValorHono = 0
  processoValorCustas = 0
  processoValorTotal = 0
  dividasTribParcIds = [0]
  dividasTribNaoParcIds = [0]
  referente = 0
  numsReferentes = 0
  numsReferentesIsentos = 0
  // buscando dividas para buscas futuras
  dividasExecucao = fonteProc.execucoesFiscaisDividas.buscar(criterio: "idExecucaoFiscal = " + dadosProcesso.id);
  percorrer(dividasExecucao){ dividaExec ->
    dividaProc = fonteProc.dividas.buscar(criterio: "id = " + dividaExec.idDivida, primeiro: true);
    dividaTrib = fonteTrib.dividas.busca(criterio: "ano = " + dividaProc.ano + " and codigo = '" + dividaProc.idUnico + "'", primeiro: true);
    
    se (referente != dividaTrib.referente.codigo) {
      numsReferentes += 1
      referente = dividaTrib.referente.codigo
      dadosIsencoesRefer = fonteTrib.tabelaAuxiliar.registros.busca(criterio: "campo1 = '${numeroDoProcesso}' and campo3 = '${referente}'", parametros:["codigoTabelaAuxiliar":4], primeiro: true)
      se (dadosIsencoesRefer.size() > 0) {
        numsReferentesIsentos += 1
      }
    }
    
    se (dividaTrib.situacaoDivida.valor != 'PARCELADA') {
      dividasTribNaoParcIds << dividaTrib.id
      se (dividaTrib.situacaoDivida.valor == 'ABERTO' || dividaTrib.situacaoDivida.valor == 'SUSPENSA') {
        acrescimosDivida = acrescimos.calcular('dividas', [dividaTrib.id]);
        processoValorTotal += acrescimosDivida.sum { it.valor }
        processoValorTotal += acrescimosDivida.sum { it.correcao }
        processoValorTotal += acrescimosDivida.sum { it.juro }
        processoValorTotal += acrescimosDivida.sum { it.multa }
        //imprimir 'processoValorTotal -> ' + dividaTrib.codigo + ' -> ' + processoValorTotal + ' -> ' + dividaTrib.situacaoDivida
      }
    } senao {
      dividasTribParcIds << dividaTrib.id
    }
  }
  
  fonteTrib.parcelamentos.composicoes.busca(criterio: "parcelamento.divida.id in (${dividasTribNaoParcIds.join(",")}) and parcelamento.situacao = 'ABERTO'").collect{it.divida.id}.each{ it -> dividasTribParcIds << it }
  dividasTribParcIds = dividasTribParcIds.unique()
  
  se (dividasTribParcIds.size() > 0) { dividasTribNaoParcIds.removeAll(dividasTribParcIds) }
  
  se (dividasTribParcIds.size() == 0) { dividasTribParcIds = [0] }
  se (dividasTribNaoParcIds.size() == 0) { dividasTribNaoParcIds = [0] }
  
  //imprimir 'processoValorTotal Final -> ' + processoValorTotal
  
  // calculando custas
  atoEscrivao = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36569", ordenacao: "dtMovimentacao desc" , primeiro: true );
  imprimir "atoEscrivao "+atoEscrivao
  caarj = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36570", ordenacao: "dtMovimentacao desc" , primeiro: true );
  imprimir "caarj "+caarj
  atpExtra = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36571", ordenacao: "dtMovimentacao desc" , primeiro: true );
  imprimir "atpExtra "+atpExtra
  acre20 = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36572", ordenacao: "dtMovimentacao desc" , primeiro: true );
  imprimir "acre20 "+acre20
  fundperj = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36574", ordenacao: "dtMovimentacao desc" , primeiro: true );
  imprimir "fundperj "+fundperj
  funarpen = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 37418", ordenacao: "dtMovimentacao desc" , primeiro: true );
  imprimir "funarpen "+funarpen
  funperj = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36575", ordenacao: "dtMovimentacao desc" , primeiro: true );
  imprimir "funperj "+funperj
  distri2 = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36576 ", ordenacao: "dtMovimentacao desc" , primeiro: true );
  imprimir "distri2 "+distri2
  funpgt = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 55058 ", ordenacao: "dtMovimentacao desc" , primeiro: true );
  imprimir "funpgt "+funpgt
  funpga = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 55038 ", ordenacao: "dtMovimentacao desc" , primeiro: true );
  imprimir "funpga "+funpga
  fundac = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 55018 ", ordenacao: "dtMovimentacao desc" , primeiro: true );
  imprimir "fundac "+fundac
  atpost = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 55218 ", ordenacao: "dtMovimentacao desc" , primeiro: true );
  imprimir "atpost "+atpost
  
  //Taxa Judiciaria
  Datahoje = Datas.hoje();
  primeiroDiaDoAno = Datas.data(Datahoje.ano,1 ,1 );
  dataSelecao = Datas.formatar(primeiroDiaDoAno, "yyyy-MM-dd");
  taxaJudicMin = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36573 and dtMovimentacao = '$dataSelecao'", primeiro: true );
  imprimir "taxaJudicMin "+taxaJudicMin
  
  ultimoDiaDoAno = Datas.data(Datahoje.ano,12 ,31 );
  dataSelecao = Datas.formatar(ultimoDiaDoAno, "yyyy-MM-dd");
  taxaJudicMax = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36573 and dtMovimentacao = '$dataSelecao'", primeiro: true );
  //Taxa Judiciaria (fim)
  
  //valorDasTaxas = citacaoCorreio.vlMovimentacao;
  valorDasTaxas = atoEscrivao.vlMovimentacao;
  valorDasTaxas += caarj.vlMovimentacao;
  valorDasTaxas += atpExtra.vlMovimentacao;
  valorDasTaxas += acre20.vlMovimentacao;
  valorDasTaxas += fundperj.vlMovimentacao;
  valorDasTaxas += funperj.vlMovimentacao;
  valorDasTaxas += distri2.vlMovimentacao;
  valorDasTaxas += funarpen.vlMovimentacao;
  valorDasTaxas += funpgt.vlMovimentacao;
  valorDasTaxas += funpga.vlMovimentacao;
  valorDasTaxas += fundac.vlMovimentacao;
  valorDasTaxas += atpost.vlMovimentacao;
  
  valorJudiciario = 0;
  se(((processoValorTotal) * 0.04) < taxaJudicMin.vlMovimentacao){
    valorJudiciario = taxaJudicMin.vlMovimentacao;
  }senao{
    se(((processoValorTotal) * 0.04) > taxaJudicMax.vlMovimentacao){
      valorJudiciario = taxaJudicMax.vlMovimentacao;
    }senao{
      valorJudiciario = ((processoValorTotal) * 0.04);
    }
  }
  //imprimir 'valorJudiciario -> ' + valorJudiciario
  valorDasTaxas += valorJudiciario;
  
  se (dividasTribNaoParcIds.size() > 0 && processoValorTotal > 0){
    processoValorCustas = valorDasTaxas;
    processoValorHono = processoValorTotal * 0.10
  }
  se (processoIsenCustas == 'sim') {
    processoValorCustas = 0
  }
  se (processoIsenHono == 'sim') {
    processoValorHono = 0
  }
  //imprimir processoValorCustas
  //imprimir processoValorHono
  
  // buscando dividas em aberto não parceladas
  dividasTrib = fonteTrib.dividas.busca(criterio: "id in (${dividasTribNaoParcIds.join(',')})", ordenacao: "idImovel,ano asc");
  percorrer(dividasTrib){ dividaTrib ->
    // busca dados do referente
    referCodigo = dividaTrib.referente.codigo ?: 0;
    referTipo = dividaTrib.referente.tipo.descricao
    referInscricao = ''
    referAreaTerreno = 0
    referValorVenal = 0
    referAreaConstruida = 0
    referZona = 0
    se (referTipo == 'Imóveis'){
      imovel = fonteTrib.imoveis.busca(criterio: "codigo = " + referCodigo, primeiro: true);
      
      contribEndereco = fonteTrib.enderecoCorrespondencia.busca(criterio: "id = ${imovel.idPessoasEnderecos} and classificacao = 'CONTRIBUINTE'", primeiro: true);
      
      referEndereco = enderecoUtils.imoveis(imovel, referCodigo)
      referEnderecoCorresp = enderecoUtils.enderecoCorrespondencia(contribEndereco, imovel.idPessoasEnderecos)
      referInscricao = imovel.inscricaoImobiliariaFormatada
      
      buscaCampo = camposAdicionaisImovel(imovel.id, Datas.ano(dataAtual))
      referAreaTerreno = buscaCampo['Área Terreno']?.vlCampo;
      referValorVenal = buscaCampo['Valor Venal do Imóvel']?.vlCampo;
      referAreaConstruida = buscaCampo['Área Construída']?.vlCampo;
      referZona = buscaCampo['Zona Fiscal']?.vlCampo;
    } senao {
      se (referTipo == 'Econômicos'){                  
        economico = fonteTrib.economicos.busca(criterio: "codigo = " + referCodigo, primeiro: true);
        
        referEndereco = enderecoUtils.economicos(economico, referCodigo)
        referEnderecoCorresp = ''
      } senao {
        enderecoPessoa = fonteProc.pessoasEnderecos.buscar(criterio: "idPessoa = ${dadosPessoa.id}", primeiro: true);
        referEndereco = ''//enderecoUtils.procPessoasEnderecos(enderecoPessoa,dadosPessoa.id)
        referEnderecoCorresp = ''
      }
    }
    
    // busca dos dados da isenção por referente
    dadosIsencoesProc = fonteTrib.tabelaAuxiliar.registros.busca(criterio: "campo1 = '${numeroDoProcesso}' and campo3 is null", parametros:["codigoTabelaAuxiliar":4], primeiro: true)
    dadosIsencoesRefer = fonteTrib.tabelaAuxiliar.registros.busca(criterio: "campo1 = '${numeroDoProcesso}' and campo3 = '${referCodigo}'", parametros:["codigoTabelaAuxiliar":4], primeiro: true)
    se (dadosIsencoesRefer.size() > 0) {
      referIsenCustas = dadosIsencoesRefer.campo4
      referIsenHono = dadosIsencoesRefer.campo5
      referIsenProcesso = dadosIsencoesRefer.campo2
    } senao {
      se (dadosIsencoesProc.size() > 0) {
        referIsenCustas = 'Por processo'
        referIsenHono = 'Por processo'
        referIsenProcesso = 'Por processo'
      } senao {
        referIsenCustas = 'não'
        referIsenHono = 'não'
        referIsenProcesso = ''
      }
    }
    // imprimir 'numsReferentes -> ' + numsReferentes
    // imprimir 'numsReferentesIsentos -> ' + numsReferentesIsentos
    se (referIsenCustas == 'sim' && (numsReferentes == numsReferentesIsentos)) {
      processoValorCustas = 0
    }
    se (referIsenHono == 'sim' && (numsReferentes == numsReferentesIsentos)) {
      processoValorHono = 0
    }
    
    // definindo o flag de AJ
    divAj = ''
    
    dividaProc = fonteProc.dividas.buscar(criterio: "idUnico = " + dividaTrib.codigo, primeiro: true)
    execFiscalDivida = fonteProc.execucoesFiscaisDividas.buscar(criterio: "idDivida = ${dividaProc.id} and idExecucaoFiscal = ${dadosProcesso.id}", primeiro: true)
    se ((execFiscalDivida?.desativado?.valor?: "SIM") == "NAO") { divAj = 'AJ-' }
    
    // calculando acréscimos
    se (dividaTrib.situacaoDivida.valor == 'ABERTO' || dividaTrib.situacaoDivida.valor == 'SUSPENSA') {
      acrescimosDivida = acrescimos.calcular('dividas', [dividaTrib.id]);
      divValorPrincipal = acrescimosDivida.sum { it.valor }
      divValorCorrecao = acrescimosDivida.sum { it.correcao }
      divValorJuros = acrescimosDivida.sum { it.juro }
      divValorMulta = acrescimosDivida.sum { it.multa }
    } senao {
      divValorPrincipal = 0
      divValorCorrecao = 0
      divValorJuros = 0
      divValorMulta = 0
    }
    
    linha = [
      contribCodigo: contribCodigo,
      contribNome: contribNome,
      contribCpfCnpj: contribCpfCnpj,
      contribEspolio: contribEspolio,
      respEspolioTipo: respEspolioTipo,
      respEspolioNome: respEspolioNome,
      respEspolioCpfCnpj: respEspolioCpfCnpj,
      
      processoCod: processoCod,
      processoNum: processoNum,
      processoSituacao: processoSituacao,
      processoValorCausa: processoValorCausa,
      processoData: processoData,
      processoAndamento: processoAndamento,
      processoIsenCustas: processoIsenCustas,
      processoIsenHono: processoIsenHono,
      processoIsenProcesso: processoIsenProcesso,
      processoValorHono: processoValorHono,
      processoValorCustas: processoValorCustas,
      
      referCodigo: referCodigo,
      referTipo: referTipo,
      referEndereco: referEndereco,
      referEnderecoCorresp: referEnderecoCorresp,
      referInscricao: referInscricao,
      referValorVenal: referValorVenal,
      referAreaTerreno: referAreaTerreno,
      referAreaConstruida: referAreaConstruida,
      referZona: referZona,
      referIsenCustas: referIsenCustas,
      referIsenHono: referIsenHono,
      referIsenProcesso: referIsenProcesso,
      
      divAj: divAj,
      divOrigem: dividaTrib.codigo + '/' + divAj + dividaTrib.creditoTributario.abreviatura + ' ' + dividaTrib.ano,
      divSituacao: dividaTrib.situacaoResumidaDivida,
      
      parcNumero: null,
      parcSituacao: null,
      parcParcelNums: null,
      parcParcelPagas: null,
      parcParcelVencidas: null,
      parcParcelAVencer: null,
      
      divValorPrincipal: divValorPrincipal,
      divValorCorrecao: divValorCorrecao,
      divValorJuros: divValorJuros,
      divValorMulta: divValorMulta
    ]
    
    imprimir JSON.escrever(linha)
    fonte.inserirLinha(linha)
  }
  
  custas = [
    '2% dos Distribuidores',                                         
    'Acréscimo de 20%',                                              
    'Atos dos Escrivães da Dívida Ativa',                            
    'Atos Extrajudiciais dos Distribuidores',                        
    'ATOS POSTAIS',                                                  
    'FUNARPEN',                                                      
    'FUNDAC-PGUERJ',                                                 
    'FUNDPERJ',                                                   
    'FUNPERJ',
    'FUNPGALERJ',
    'FUNPGT',
    'Honorários Ajuizados',                                         
    'Taxa Judiciária',
    'CAARJ', 
    'Citação pelo Correio'
  ];
  
  
  // buscando e inserindo parcelamentos
  dadosParcelamentos = fonteTrib.parcelamentos.busca(campos: "nroParcelamento", criterio: "divida.id in (${dividasTribParcIds.join(',')}) and situacao = 'ABERTO'")
  percorrer (dadosParcelamentos) { dp ->
    parcNumero = dp.nroParcelamento
    parcSituacao = dp.situacao.descricao
    
    // buscando valores das custas e honorários
    dadosParcelas = fonteTrib.parcelamentos.parcelas.busca(criterio: "parcelamento.id = ${dp.id}")
    processoValorHono = 0
    processoValorCustas = 0
    jurosFinanciamento = 0
    percorrer (dadosParcelas) { dpp ->
      dadosTaxas = fonteTrib.parcelamentos.taxas.busca(campos: "abreviatura, descricao", criterio: "parcela.id = ${dpp.id}")
      percorrer (dadosTaxas) { dta ->
        se (dta.descricao in custas) {
          processoValorCustas += dta.valorTaxa
        } senao {
          se (dta.abreviatura in ['HoARef','VHn','HnAJ']) {
            processoValorHono += dta.valorTaxa
          } senao {
            se (dta.abreviatura in ['ICPref','ICP']) {
              jurosFinanciamento += dta.valorTaxa
            }
          }
        }
      }
    }
    
    // verificando situação das parcelas do acordo
    parcParcelNums = 0
    parcParcelPagas = 0
    parcParcelVencidas = 0
    parcParcelAVencer = 0
    dadosParcelas = fonteTrib.parcelamentos.parcelas.busca(criterio:"parcelamento.id = ${dp.id}")
    percorrer (dadosParcelas) { dpp ->
      parcParcelNums = parcParcelNums + 1;
      se (dpp.situacao.valor == "PAGA" ){
        parcParcelPagas = parcParcelPagas + 1;
      } senao {
        se (Datas.hoje() > dpp.dtVencimento){
          parcParcelVencidas = parcParcelVencidas + 1;
        } senao {
          parcParcelAVencer = parcParcelAVencer + 1;
        }
      }
    }
    
    // buscando composições do acordo
    dadosComposicoesAno = fonteTrib.parcelamentos.composicoes.busca(criterio: "parcelamento.id = ${dp.id}", ordenacao: "idDividaParcelada asc").collect{it -> it.divida.ano}.join('/')
    dadosComposicao = fonteTrib.parcelamentos.composicoes.busca(criterio: "parcelamento.id = ${dp.id}", primeiro: true)
    
    // busca dados do referente
    referCodigo = dadosComposicao.divida.referente.codigo;
    referTipo = dadosComposicao.divida.referente.tipo.descricao
    referInscricao = ''
    referAreaTerreno = 0
    referValorVenal = 0
    referAreaConstruida = 0
    referZona = 0
    se (referTipo == 'Imóveis'){
      imovel = fonteTrib.imoveis.busca(criterio: "codigo = " + referCodigo, primeiro: true);
      
      contribEndereco = fonteTrib.enderecoCorrespondencia.busca(criterio: "id = ${imovel.idPessoasEnderecos} and classificacao = 'CONTRIBUINTE'", primeiro: true);
      
      referEndereco = enderecoUtils.imoveis(imovel, referCodigo)
      referEnderecoCorresp = enderecoUtils.enderecoCorrespondencia(contribEndereco, imovel.idPessoasEnderecos)
      referInscricao = imovel.inscricaoImobiliariaFormatada
      
      buscaCampo = camposAdicionaisImovel(imovel.id, Datas.ano(dataAtual))
      referAreaTerreno = buscaCampo['Área Terreno']?.vlCampo;
      referValorVenal = buscaCampo['Valor Venal do Imóvel']?.vlCampo;
      referAreaConstruida = buscaCampo['Área Construída']?.vlCampo;
      referZona = buscaCampo['Zona Fiscal']?.vlCampo;
    } senao {
      se (referTipo == 'Econômicos'){                  
        economico = fonteTrib.economicos.busca(criterio: "codigo = " + referCodigo, primeiro: true);
        
        referEndereco = enderecoUtils.economicos(economico, referCodigo)
        referEnderecoCorresp = ''
      } senao {
        enderecoPessoa = fonteProc.pessoasEnderecos.buscar(criterio: "idPessoa = ${dadosPessoa.id}", primeiro: true);
        referEndereco = ''//enderecoUtils.procPessoasEnderecos(enderecoPessoa,dadosPessoa.id)
        referEnderecoCorresp = ''
      }
    }
    
    // busca dos dados da isenção por referente
    dadosIsencoesProc = fonteTrib.tabelaAuxiliar.registros.busca(criterio: "campo1 = '${numeroDoProcesso}' and campo3 is null", parametros:["codigoTabelaAuxiliar":4], primeiro: true)
    dadosIsencoesRefer = fonteTrib.tabelaAuxiliar.registros.busca(criterio: "campo1 = '${numeroDoProcesso}' and campo3 = '${referCodigo}'", parametros:["codigoTabelaAuxiliar":4], primeiro: true)
    se (dadosIsencoesRefer.size() > 0) {
      referIsenCustas = dadosIsencoesRefer.campo4
      referIsenHono = dadosIsencoesRefer.campo5
      referIsenProcesso = dadosIsencoesRefer.campo2
    } senao {
      se (dadosIsencoesProc.size() > 0) {
        referIsenCustas = 'Por processo'
        referIsenHono = 'Por processo'
        referIsenProcesso = 'Por processo'
      } senao {
        referIsenCustas = 'não'
        referIsenHono = 'não'
        referIsenProcesso = ''
      }
    }
    
    // Buscando acréscimos
    acrescimosParcelamento = acrescimos.calcular('parcelamentos', [dp.id]);
    divValorPrincipal = acrescimosParcelamento.sum { it.valor }
    divValorCorrecao = acrescimosParcelamento.sum { it.correcao }
    divValorJuros = acrescimosParcelamento.sum { it.juro }
    divValorMulta = acrescimosParcelamento.sum { it.multa }
    
    linha = [
      contribCodigo: contribCodigo,
      contribNome: contribNome,
      contribCpfCnpj: contribCpfCnpj,
      contribEspolio: contribEspolio,
      respEspolioTipo: respEspolioTipo,
      respEspolioNome: respEspolioNome,
      respEspolioCpfCnpj: respEspolioCpfCnpj,
      
      processoCod: processoCod,
      processoNum: processoNum,
      processoSituacao: processoSituacao,
      processoValorCausa: processoValorCausa,
      processoData: processoData,
      processoAndamento: processoAndamento,
      processoIsenCustas: processoIsenCustas,
      processoIsenHono: processoIsenHono,
      processoIsenProcesso: processoIsenProcesso,
      processoValorHono: processoValorHono,
      processoValorCustas: processoValorCustas,
      
      referCodigo: referCodigo,
      referTipo: referTipo,
      referEndereco: referEndereco,
      referEnderecoCorresp: referEnderecoCorresp,
      referInscricao: referInscricao,
      referValorVenal: referValorVenal,
      referAreaTerreno: referAreaTerreno,
      referAreaConstruida: referAreaConstruida,
      referZona: referZona,
      referIsenCustas: referIsenCustas,
      referIsenHono: referIsenHono,
      referIsenProcesso: referIsenProcesso,
      
      divAj: 'AJ-',
      divOrigem: dadosComposicao.receitas.abreviatura + ' ' + dadosComposicoesAno,
      divSituacao: 'Parcelada',
      
      parcNumero: parcNumero,
      parcSituacao: parcSituacao,
      parcParcelNums: parcParcelNums,
      parcParcelPagas: parcParcelPagas,
      parcParcelVencidas: parcParcelVencidas,
      parcParcelAVencer: parcParcelAVencer,
      
      divValorPrincipal: divValorPrincipal + jurosFinanciamento,
      divValorCorrecao: divValorCorrecao,
      divValorJuros: divValorJuros,
      divValorMulta: divValorMulta
    ]
    
    imprimir JSON.escrever(linha)
    fonte.inserirLinha(linha)
  }
}

retornar fonte
// 2026-12-18