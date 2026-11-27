//PARA UTILIZAÇÃO DO SCRIPT É NECESSÁRIO CONFIGURAR A VARIAVEL DE AMBIENTE publicKey_pcp e chaveIntegracao

//FONTES
fonteLotes = Dados.compras.v1.processosAdministrativos.lotes;
fonteItens = Dados.compras.v1.processosAdministrativos.lotes.itens;
fonteAnexos = Dados.compras.v1.procAdmTexto.anexos;
fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
fonteConfiguracaoPregao = Dados.compras.v1.configuracaoPregao;
fonteAtasregistropreco = Dados.compras.v1.atasregistropreco;
fonteUnidadesMedidas = Dados.compras.v1.unidadesMedidas;

//PARÂMETROS
param = [
  operacao : parametros.pOperacao.selecionado.valor,
  exercicio : parametros.pExercicio.valor,
  idEntidade : parametros.pEntidade.selecionado.valor,
  servico : parametros.pServico.selecionado.valor,
  idProcesso : parametros.pProcesso.selecionados.valor,
  pTipoDescricao : parametros.pTipoDescricao.selecionado.valor,
  publicKey_pcp : parametros.pToken?.valor ?: Variavel.publicKey_pcp,
  chaveIntegracao : Variavel.CHAVE_INTEGRACAO,
  pLoteInicial : parametros.pLoteInicial?.valor,
  pLoteFinal : parametros.pLoteFinal?.valor,
  pItemInicial : parametros.pItemInicial?.valor,
  pItemFinal : parametros.pItemFinal?.valor,
  pRegionais : parametros.pRegionais?.selecionados?.valor,
  pLocais : Dados.suite.licenciamento.v1.entidades.busca(criterio: "id = ${contextoExecucao.idEntidade}", campos: "municipio(codigoIBGE)").collect{it.municipio.codigoIBGE}[0].toString(),
  pDesconsiderarAnexos : parametros.pDesconsiderarAnexos.selecionado.valor
]

//VALIDA VARIAVEL DE AMBIENTE
if(!param.publicKey_pcp){
  suspender "A variável de ambiente 'publicKey_pcp' não está configurada ou não foi informado o Token nos parâmetros de execução! É necessário sua configuração para realização da importação!"
}

if(!param.chaveIntegracao){
  suspender "A variável de ambiente 'CHAVE_INTEGRACAO' não está configurada! É necessário sua configuração para realização da importação!"
}

if(param.pLoteInicial && !param.pLoteFinal || !param.pLoteInicial && param.pLoteFinal){
  suspender "Ao utilizar o intervalo de envio por lote, é obrigatório informar o Lote Inicial e Final!"
}

if(param.pItemInicial && !param.pItemFinal || !param.pItemInicial && param.pItemFinal){
  suspender "Ao utilizar o intervalo de envio por item, é obrigatório informar o Item Inicial e Final!"
}

//CONFIGURAÇÃO ARQUIVOS GERADOS
registroRetorno = Arquivo.novo('resultados_retorno','txt')
registroEnvio = Arquivo.novo('resultados_envios','txt')
logEnvio = Arquivo.novo('log_envios','txt')

//FUNÇÕES RESERVADAS
def buscaPropostaReadequada(id, nLote, idItem, tipoIntervaloLance){
  valor = 0
  
  lotes.each{ lote ->
    if(lote.NR_LOTE == nLote){
      lote.itens.each{ item ->
        
        item.PropostasReadequadas.each{ readequada ->
          if(readequada.IdItem == idItem && readequada.IdFornecedor == id && readequada.Valido && !(readequada.Cancelado)){
            valor = (tipoIntervaloLance.equals("PERCENTUAL") ? (readequada.ValorDesconto ?: (readequada.ValorUnitario ?: 0)) : (readequada.ValorUnitario))
          }
        }
        
        if(valor == 0){
          item.Propostas.each{ propostas ->
            if(propostas.IdItem == idItem && propostas.IdFornecedor == id && propostas.Valido){
               valor = (tipoIntervaloLance.equals("PERCENTUAL") ? (propostas.ValorDesconto ?: (propostas.ValorUnitario ?: 0)) : (propostas.ValorUnitario))
            }
          }
        }
      }
    }
  }
  
  return valor 
}

def validaInabilitado(id, nLote, idItem){
  inabilitado = false
  desclassificado = false
  lotes.each{ lote ->
    if(lote.NR_LOTE == nLote){
      if(lote.Inabilitados){
        lote.Inabilitados.each{ inab ->
          idLote = lote.idLote
          if(inab.IdFornecedor == id && (inab.IdItem == idItem || inab.idLote == idLote || inab.CodRejeicaoFornecedor == 1 || inab.CodRejeicaoFornecedor == 2 || inab.CodRejeicaoFornecedor == 3)){
            if(lote.Reabilitacoes){
              lote.Reabilitacoes.each{ reab ->
                if(reab.IdItem == idItem && reab.IdFornecedor == id){
                  inabilitado = false
                  desclassificado = false
                }else{
                  if(inab.CodRejeicaoFornecedor == 1){
                    inabilitado = true
                  }else{
                    desclassificado = true
                  }
                }
              }
            }else{
              if(inab.CodRejeicaoFornecedor == 1){
                inabilitado = true
              }else{
                desclassificado = true
              }
            }
          }
        }
      }
    }
  }
  
  objInabilitado = [
    inabilitado: inabilitado,
    desclassificado: desclassificado,
  ]
  
  retornar objInabilitado
}

def buscaMelhorLance(proposta, nLote, idItem, tipoIntervaloLance, tipoJulgamento){
  valorLance = 0

  lotes.each{ lote ->
    if(lote.NR_LOTE == nLote){
      lote.itens.each{ item ->
        if(item.IdItem == idItem){
          item.Lances.each{ lance ->
            
            melhorLance = tipoJulgamento == "Maior Desconto" ? lance.ValorUnitario > valorLance : lance.ValorUnitario < valorLance
            
            if(lance.IdFornecedor == proposta.IdFornecedor && lance.Valido && !(lance.Cancelado) && (valorLance == 0 || melhorLance)){
              valorLance = tipoIntervaloLance.equals("PERCENTUAL") ? (lance.ValorDesconto ?: (lance.ValorUnitario ?: 0)) : (lance.ValorUnitario ?: 0)
            }
          }
        }
      }
    }
  }
  
   if (!valorLance) {
      valorLance = tipoIntervaloLance.equals("PERCENTUAL") ? (proposta.ValorDesconto ?: (proposta.ValorUnitario ?: 0)) : (proposta.ValorUnitario ?: 0)
  }
  retornar valorLance
}

def buscaFornecedor(id, dado){
  info = null
  
  participantes.each{ part ->
    
    if(part.CNPJ == id || part.CPF == id){
      if(dado == "nome"){
        info = part.NomeFantasia.size() > 1 ? part.NomeFantasia : part.RazaoSocial
      }else if(dado == 'cpfCnpj'){
        info = part.CNPJ ?: part.CPF
      }else if(dado == 'cidadeIbge'){
        info = part.CD_MUNICIPIO_IBGE.toString()
      }else{
        info = part.TipoEmpresa.equals("ME") ? "MICROEMPRESA" : part.TipoEmpresa.equals("EPP/SS") ? "EMPRESA_PEQUENO_PORTE" : part.TipoEmpresa.equals("MEI") ? "MICROEMPREENDEDOR_INDIVIDUAL" : "NAO_CLASSIFICADA"
      }
    } 
  }
  retornar info
}

def buscaRanking(id, nLote, idItem, ehPorLote){
  posicao = 0
  
  if(ehPorLote){ 
    lotes.each{ lote ->
      if(lote.NR_LOTE == nLote){
        lote.Ranking.each{ rank ->
          if(rank.IdFornecedor == id){
            posicao = rank.Posicao
          }
        }
      }
    }
    
    
  }else{
    lotes.each{ lote ->
      if(lote.NR_LOTE == nLote){
        lote.itens.each{ item ->
          if(item.IdItem == idItem){
            item.Ranking.each{ rank ->
              if(rank.IdFornecedor == id){
                posicao = rank.Posicao
              }
            }
          }
        }
      }
    }
  }
  
  retornar posicao
}

def formataLei(lei){
  leiFormat = lei.toString()
  tam = leiFormat.length()
  parteInteira = tam % 3
  
  if(parteInteira == 0){
    parteInteira = 3
  }
  
  result = leiFormat.substring(0, parteInteira)
  
  while(parteInteira < tam){
    result += "." + leiFormat.substring(parteInteira, parteInteira + 3)
    parteInteira += 3
  }
  retornar result
}

def getSiglaModalidade = { modalidade, registroPreco ->
  
  complemento = registroPreco ? 'RP' : ""
  
  switch(modalidade){
    case 'PREGAO_PRESENCIAL': sigla = complemento+ "PE";break;
    case 'PREGAO_ELETRONICO': sigla = complemento + "PE";break;
    case 'CONCORRENCIA': sigla = complemento + "CE";break;
    case 'CONCORRENCIA_ELETRONICA': sigla = complemento + "CE";break;
    case 'LEILAO': sigla = complemento + "LE";break;
    case 'LEILAO_ELETRONICO': sigla = complemento + "LE";break;
    case 'DISPENSA_ELETRONICA': sigla = complemento + "DE";break;
    case 'DISPENSA_LICITACAO': sigla = complemento + "DE";break;
    case 'INEXIGIBILIDADE': sigla = complemento + "IN";break;
    case 'REGIME_DIFERENCIADO': sigla = complemento + "RDC";break;
    default: sigla = "";break;
  }
  
  return sigla
}

def retornoFundamentoLegal(fundamentoLegal){ //Para Pregão, válidos 1, 3 ou 8
  lei = [
    '10024': 1,
    '5450': 2,
    '14133': 3,
    '8666': 4, 
    '12462': 5,
    '3555': 6,
    '13303': 8
  ] 
  return lei[fundamentoLegal.toString()] ? lei[fundamentoLegal.toString()] : 0
}

def getEnquadramento(fundamento, pagina = 1){
  
  romanos = [
    40:'XL', 39:'XXXIX', 38:'XXXVIII', 37:'XXXVII', 36:'XXXVI',
    35:'XXXV', 34:'XXXIV', 33:'XXXIII', 32:'XXXII', 31:'XXXI',
    30:'XXX', 29:'XXIX', 28:'XXVIII', 27:'XXVII', 26:'XXVI',
    25:'XXV', 24:'XXIV', 23:'XXIII', 22:'XXII', 21:'XXI',
    20:'XX', 19:'XIX', 18:'XVIII', 17:'XVII', 16:'XVI',
    15:'XV', 14:'XIV', 13:'XIII', 12:'XII', 11:'XI',
    10:'X', 9:'IX', 8:'VIII', 7:'VII', 6:'VI',
    5:'V', 4:'IV', 3:'III', 2:'II', 1:'I'
  ]
  
  lei = retornoFundamentoLegal(fundamento.lei)
  leiNum = formataLei(fundamento.lei)
  ano = fundamento.ano.toString().substring(2)
  artigo = fundamento.artigo
  inciso = fundamento.inciso
  incisoLowerCase = fundamento.inciso.toLowerCase()
  incisoRomano = fundamento.inciso != null && fundamento.inciso ==~ /.*\d.*/ ? romanos[fundamento.inciso.find(/\d+/).toInteger()] : null
  enquadramento = ''
  alinea = ''
  
  if(inciso.contains('.')){
    partes = inciso.split("\\.", 2) //separa antes do ponto e depois do ponto
    inciso = partes[0]
    alinea = partes[1]
  }
  
  serv = Http.servico("https://apipcp.portaldecompraspublicas.com.br/comprador/${param.publicKey_pcp}/enquadramentosLegais?pagina=${pagina}")  // link para envios em produção
  //serv = Http.servico("https://apipcp.wcompras.com.br/comprador/${param.publicKey_pcp}/enquadramentosLegais?pagina=${pagina}") // link para ambiente de teste
  resposta = serv.GET()
  
  if(resposta.codigo() == 502){
    suspender 'A comunicação com o Portal de Compras Públicas está apresentando instabilidades. Tente novamente mais tarde.'
  }
  
  conteudo = resposta.json()
  
  validaRetorno = !conteudo ? false : conteudo.success == false ? false : true
  
  if(!validaRetorno){
    suspender "${conteudo.mensagem}. Verifique a Public Key utilizada na integração." 
  }else{
    
    quantidadeTotal = conteudo.quantidadeTotal
    qteMaxPorPagina = conteudo.qteMaxPorPagina
    
    paginas = Math.ceil(quantidadeTotal / qteMaxPorPagina).toInteger()
    
    conteudo.dadosEnquadramentos.each{ item ->
      if(item.cdLegislacaoAplicavel == lei){

        if((item.descricaoEnquadramentoLegal == "Art. $artigo, Inciso $inciso") || (item.descricaoEnquadramentoLegal == "Lei $leiNum/$ano, Art. $artigo, $inciso, $alinea") || (item.descricaoEnquadramentoLegal == "Art. $artigo, Inciso $incisoRomano") || (item.descricaoEnquadramentoLegal == "Lei $leiNum/$ano, Art. $artigo, $incisoRomano, $alinea") || (item.descricaoEnquadramentoLegal == "Lei $leiNum/$ano, Art. $artigo, $inciso") || (item.descricaoEnquadramentoLegal == "Lei $leiNum/$ano, Art. $artigo, $incisoLowerCase") || (item.descricaoEnquadramentoLegal == "Art. $artigo, Inciso $inciso, alínea \"$alinea\"")){
          enquadramento = item.cdEnquadramentoLegal
        }
      }
    } 
    
    if(enquadramento == '' && pagina < paginas){
      pagina ++
        getEnquadramento(fundamento, pagina)
    }

    retornar enquadramento
  }
}

def retornoTipoRealizacao = { modalidade->  //tipoRealizacao     1 = Eletrônico; 2 = Presencial
  
  switch (modalidade.toString()) {
    case 'CONVITE': retorno = 2;break;
    case 'TOMADA_PRECO': retorno = 2;break;
    case 'CONCORRENCIA': retorno = 2;break;
    case 'CONCURSO': retorno = 2;break;
    case 'LEILAO': retorno = 2;break;
    case 'PREGAO_PRESENCIAL': retorno = 2;break;
    case 'DISPENSA_LICITACAO': retorno = 2;break;
    case 'INEXIGIBILIDADE': retorno = 2;break;
    case 'REGIME_DIFERENCIADO': retorno = 2;break;
    case 'OUTRO': retorno = 2;break;
    case 'DIALOGO_COMPETITIVO': retorno = 2;break;
    case 'MANIFESTACAO_INTERESSE': retorno = 2;break;
    case 'PREGAO_ELETRONICO': retorno = 1;break;
    case 'CONCORRENCIA_ELETRONICA': retorno = 1;break;
    case 'DISPENSA_ELETRONICA': retorno = 1;break;
    default: retorno = null;break;
  }
  
  return retorno
}

def retornoTipoLicitacao = { tipoLicitacao-> 
  retorno = null
  if(tipoLicitacao.toString() == "MENOR_PRECO") retorno = 1
  if(tipoLicitacao.toString() == "MAIOR_DESCONTO_ITEM") retorno = 3
  if(tipoLicitacao.toString() == "MAIOR_DESCONTO_TABELA") retorno = 3
  if(tipoLicitacao.toString() == "TECNICA_PRECO") retorno = 5
  if(tipoLicitacao.toString() == "MELHOR_TECNICA") retorno = 7
  if(tipoLicitacao.toString() == "CRED_QTD_FIXA") retorno = 2
  if(tipoLicitacao.toString() == "CRED_QTD_RATEADA") retorno = 2
  if(tipoLicitacao.toString() == "CRED_QTD_LIVRE") retorno = 2
  if(tipoLicitacao.toString() == "MAIOR_LANCE") retorno = 2
  if(tipoLicitacao.toString() == "MAIOR_LANCE_PREGAO") retorno = 2

  return retorno
}

def retornoSepararPorLotes = { tipoJulgamento->
  //imprimir tipoJulgamento
  formaJulgamento = [
    'LOTE' : 1,
    'GLOBAL': 1,
    'ITEM': 2
  ]
  return formaJulgamento[tipoJulgamento] ? formaJulgamento[tipoJulgamento] : 0
}

def retornoNatureza = { tipoMaterial->
  tipo = [
    'MATERIAL': 1,
    'SERVICO': 2,
    'MEDICAMENTO': 3
  ] 
  return tipo[tipoMaterial.toString()] ? tipo[tipoMaterial.toString()] : 0
}
//FIM FUNÇÕES RESERVADAS

//EXPORTAÇÃO
if(param.operacao == 'E'){ 
  
  if(('PREG') in param.servico){ //EXPORTAÇÃO DE PREGÃO
    
    filtroProcessosAdministrativos = "id in (${param.idProcesso.join(", ")}) and entidade.id = ${param.idEntidade}"
    
    campos = "id, observacao, orcamentoSigiloso, numeroProcesso, objeto, parametroExercicio(exercicio), formaJulgamento(tipoJulgamento, tipoLicitacao, formaEspecial), formaContratacao(anoSequencial, numeroSequencial, registroPreco, modalidade(modalidadeLegal), beneficiaMPELocais, dataInicioRecebimentoEnvelope, dataFinalRecebimentoEnvelope, dataAberturaEnvelope, propostaEmpresaNaoSaoMpe, mpeLocalPrioridadeSobreRegional, fundamentacaoLegal(lei), responsavel(pessoa(cpfCnpj)), membroComissao(responsavel(pessoa(cpfCnpj)), atribuicao)), camposAdicionais(integracao_PCP(tipoIntervaloLance, valorIntervaloLance, casasDecimais, aplicar147, equipeDeApoio, tratamentoFaseLance, dataLimiteImpugnacao, dataLimiteEsclarecimento, exigeGarantia))"
    
    dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos, campos: campos).each{ itemProcessosAdministrativos ->
      
      if(itemProcessosAdministrativos.formaContratacao.registroPreco){
        suspender "Processo caracteriza registro de preço, favor selecionar o serviço correto para o envio de Registro de Preços"
      }
      
      siglaModalidade = getSiglaModalidade(itemProcessosAdministrativos.formaContratacao.modalidade.modalidadeLegal, itemProcessosAdministrativos.formaContratacao.registroPreco)
      
      // Busca arquivos do processo
      arquivos = []
      aplicar147 = itemProcessosAdministrativos?.camposAdicionais?.integracao_PCP?.aplicar147?.valor?.toBoolean()?:false
      beneficioLocal = itemProcessosAdministrativos.formaContratacao.mpeLocalPrioridadeSobreRegional
      exigeGarantia = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.exigeGarantia?.valor?.toBoolean()?:false
      operacaoLote = retornoSepararPorLotes(itemProcessosAdministrativos.formaJulgamento.tipoJulgamento)
      
      tratamentoFaseLance = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.tratamentoFaseLance?.valor?:''
      
      if(tratamentoFaseLance == ''){
        suspender "O campo adicional 'Fase Lance' no cadastro do Processo Administrativo não está preenchido, favor revisar!"
      }
      
      // SÓ É RECEBIDO SE tratamentoFaseLance === 1										 casasDecimais
      tipoIntervaloLance = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.tipoIntervaloLance?.valor?:''
      valorIntervaloLance = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.valorIntervaloLance?:''
      casasDecimais = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.casasDecimais?.valor?:''
      casasDecimaisQuantidade = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.casasDecimais?.valor?:''
      
      if(tipoIntervaloLance == '' || valorIntervaloLance == '' || casasDecimais == ''){
        suspender "Os campos adicionais 'Intervalo de valor do lance', 'Diferença mínima entre lances' e 'Casas decimais' precisam estar preenchidos no cadastro do Processo Administrativo. Favor revisar!"
      }
      
      dadosAnexos = fonteAnexos.busca(criterio: "processoAdministrativo.id = ${itemProcessosAdministrativos.id}", campos: " urlAnexo, processoAdministrativoTexto(tipoTexto(classificacao, descricao), titulo), anexo(extensaoType)").each{ itemAnexos ->
        arquivos << [
          tipo: (itemAnexos.processoAdministrativoTexto.tipoTexto.classificacao.equals("OUTROS") && itemAnexos.processoAdministrativoTexto.tipoTexto.descricao.toUpperCase() =~ /\bCRN\b|\bCRONOGRAMA\b/) ? "CRN" : "EDI",
          extensao: itemAnexos.anexo.extensaoType, 
          nome: itemAnexos.processoAdministrativoTexto.titulo,
          conteudo: BaseCodec.padrao64().codifica(Http.servico(itemAnexos.urlAnexo).GET().arquivo()).texto()
        ]
      }
      
      dataInicioPropostas = itemProcessosAdministrativos.formaContratacao?.dataInicioRecebimentoEnvelope?.formatar("yyyy-MM-dd'T'HH:mm")?:""
      dataFinalPropostas = itemProcessosAdministrativos.formaContratacao?.dataFinalRecebimentoEnvelope?.formatar("yyyy-MM-dd'T'HH:mm")?:""
      dataLimiteImpugnacao =  itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteImpugnacao?:""
      dataAberturaPropostas = itemProcessosAdministrativos.formaContratacao?.dataAberturaEnvelope?:""
      
      if(dataInicioPropostas == '1800-01-01T00:00'){
        suspender "Favor preencha o campo Data inicial na forma de contratação (O campo Data Inicial está dentro das opções de Recebimento dos envelopes)"
      }
      
      if(dataFinalPropostas == '1800-01-01T00:00'){
        suspender "Favor preencha o campo Data final na forma de contratação (O campo Data final está dentro das opções de Recebimento dos envelopes)"
      }
      
      if(dataLimiteImpugnacao == ""){
        suspender "Favor preencha o campo Data limite impugnações nos campos adicionais do processo"
      }else{
        dataLimiteImpugnacao = dataLimiteImpugnacao.formatar("yyyy-MM-dd'T'HH:mm:ss")
      }
      
      if(dataAberturaPropostas == ""){
        suspender "Favor preencha o campo Data na forma de contratação (O campo Data está dentro das opções de Abertura dos envelopes)"
      }else{
        dataAberturaPropostas = dataAberturaPropostas.formatar("yyyy-MM-dd'T'HH:mm")
      }
      
      tipoJulgamento = retornoTipoLicitacao(itemProcessosAdministrativos.formaJulgamento.formaEspecial)
      exclusivoMPE = false
      cotaReservada = false
      tipoRealizacao = retornoTipoRealizacao(itemProcessosAdministrativos.formaContratacao.modalidade.modalidadeLegal)
      
      if(!tipoJulgamento){
        tipoJulgamento = retornoTipoLicitacao(itemProcessosAdministrativos.formaJulgamento.tipoLicitacao)
      }
      
      if(itemProcessosAdministrativos.formaContratacao.propostaEmpresaNaoSaoMpe == 'DESCONSIDERAR_TODAS'){
        exclusivoMPE = true
      }
      
      if((tipoJulgamento == 2) && (tipoRealizacao == 3)){
        suspender "Não há Pregão Presencial por Maior Preço"
      }
      
      if(aplicar147 && exclusivoMPE){
        suspender "Se a LC 147 for aplicável ao processo. O campo exclusivoMPE deve ser false!"
      }
      
      // Busca por itens em lotes
      possuiLote = false
      lotes = []
      dadosLotes = fonteLotes.busca(ordenacao:"numeroLote",criterio: "processoAdministrativo.id = ${itemProcessosAdministrativos.id}",campos: "id, numeroLote, descricao, processoAdministrativo(formaContratacao(propostaEmpresaNaoSaoMpe, indicaPercentCotaReservada),justificativa), tipoParticipacao").each{ itemLotes ->
        
        possuiLote = true
        itensLote = []
        
        if(itemLotes.tipoParticipacao.toString() == "EXCLUSIVA_MPES"){
          exclusivoMPELote = true
        }else{
          exclusivoMPELote = false
        }
        if(itemLotes.tipoParticipacao.toString() == "RESERVADA_MPES"){
          cotaReservada = true
        }else{
          cotaReservada = false
        }
        
        justificativa = itemLotes.processoAdministrativo.justificativa
        
        if(exclusivoMPELote && cotaReservada){
          suspender "Se os itens do lote serão disputados exclusivamente por MPEs. O campo cotaReservada deve ser false!"
        }
        
        if(cotaReservada && exclusivoMPELote){
          suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. O campo exclusivoMPELote deve ser false!"
        }
        
        if(cotaReservada && !aplicar147){
          suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. A LC 147 deve ser aplicável ao processo!"
        }
        
        if(cotaReservada && !justificativa){
          suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote, o campo Justificativa do processo deve estar preenchido!"
        }
        
        filtroItens = "id.processoAdministrativoLote.id = ${itemLotes.id}"
        
        dadosItens = fonteItens.busca(criterio: filtroItens,campos: "id(processoAdministrativoItem(configuracao(id, quantidade, materialEspecificacao(descricaoCompleta)), percentual, numero, id, material(classificacao, tipoMaterial, unidadeMedida(simbolo), descricao, descricaoCompleta), tipoParticipacao, total, quantidade), processoAdministrativoLote(numeroLote))").collect{ it }
        
        itensReservados = dadosItens.findAll{ it.id.processoAdministrativoItem.tipoParticipacao.equals("RESERVADA_MPES") }
        
        if(!itensReservados.isEmpty()){
          dadosItens = dadosItens.findAll{ !(it.id.processoAdministrativoItem.configuracao.id in itensReservados.id.processoAdministrativoItem.configuracao.id) }
          dadosItens.addAll(itensReservados)
        }
        
        dadosItens.each{ itemItens ->
          
          qtdeTotal = 0
          quantidadeCota = 0
          
          if(cotaReservada && itemItens.id.processoAdministrativoItem.percentual < 100){
            qtdeTotal = itemItens.id.processoAdministrativoItem.configuracao.quantidade
            quantidadeCota = itemItens.id.processoAdministrativoItem.quantidade
            //para haver quantidade de cota cotaReservada e aplicar147 deverão ser true
          }else{
            qtdeTotal = itemItens.id.processoAdministrativoItem.quantidade
          }
          
          idItem = itemItens.id.processoAdministrativoItem.id
          natureza = retornoNatureza(itemItens.id.processoAdministrativoItem.material.tipoMaterial)
          
          if(itemItens.id.processoAdministrativoItem.material.classificacao.toString() == "MEDICAMENTO"){
            natureza = 3
          }
          
          if(param.pTipoDescricao == 'ESPEC'){
            descricao = itemItens.id.processoAdministrativoItem.configuracao.materialEspecificacao.descricaoCompleta
          }else{
            descricao = itemItens.id.processoAdministrativoItem.material.descricaoCompleta + ' - ' + itemItens.id.processoAdministrativoItem.configuracao.materialEspecificacao.descricaoCompleta
          }
          
          itensLote << [
            numero: itemItens.id.processoAdministrativoItem.numero,
            numeroInterno: itemItens.id.processoAdministrativoItem.id,
            descricao: descricao,
            natureza: natureza,
            siglaUnidade: itemItens.id.processoAdministrativoItem.material.unidadeMedida.simbolo,
            valorReferencia: Numeros.arredonda((itemItens.id.processoAdministrativoItem.total/itemItens.id.processoAdministrativoItem.quantidade), casasDecimais.toInteger()),
            quantidadeTotal: qtdeTotal,
            quantidadeCota: quantidadeCota
          ]
        }
        
        itensLote = itensLote.sort{a, b -> a.numero <=> b.numero}
        
        lotes << [
          numero: itemLotes.numeroLote,
          descricao: itemLotes.descricao,
          exclusivoMPE: exclusivoMPELote,
          cotaReservada: cotaReservada,
          justificativa: justificativa,
          itens: itensLote
        ]
      }
      
      if(operacaoLote == 1 && !possuiLote){
        suspender "Se o tipo de julgamento for Global, deve existir no mínimo um lote cadastrado e vinculado aos itens!"
      }
      
      // situação quando não possui lote
      if(!possuiLote){
        fonteItens = Dados.compras.v1.processosAdministrativos.itens;
        itensLote = []
        
        filtroItens = "configuracao.processoAdministrativo.id = ${itemProcessosAdministrativos.id} and status != 'CANCELADO'"
        
        dadosItensLoteNull = fonteItens.busca(criterio: filtroItens, campos: "numero, quantidade, total, percentual, tipoParticipacao, configuracao(id, quantidade, materialEspecificacao(descricaoCompleta), processoAdministrativo(justificativa)), material(tipoMaterial, descricao, descricaoCompleta, unidadeMedida(simbolo))").collect{ it }
        
        itensReservados = dadosItensLoteNull.findAll{ it.tipoParticipacao.equals("RESERVADA_MPES") }
        
        if(!itensReservados.isEmpty()){
          dadosItensLoteNull = dadosItensLoteNull.findAll{ !(it.configuracao.id in itensReservados.configuracao.id) }
          dadosItensLoteNull.addAll(itensReservados)
        }
        
        dadosItensLoteNull.each{ itemItensLoteNull ->
          
          qtdeTotal = 0
          quantidadeCota = 0
          
          if(itemItensLoteNull.tipoParticipacao.toString() == "EXCLUSIVA_MPES"){
            exclusivoMPELote = true
          }else{
            exclusivoMPELote = false
          }
          
          if(itemItensLoteNull.tipoParticipacao.toString() == "RESERVADA_MPES"){
            cotaReservada = true
          }else{
            cotaReservada = false
          }
          
          if(cotaReservada && itemItensLoteNull.percentual < 100){
            qtdeTotal = itemItensLoteNull.configuracao.quantidade
            quantidadeCota = itemItensLoteNull.quantidade
            //para haver quantidade de cota cotaReservada e aplicar147 deverão ser true
          }else{
            qtdeTotal = itemItensLoteNull.quantidade
          }
          
          justificativa = itemItensLoteNull.configuracao.processoAdministrativo.justificativa
          
          if(exclusivoMPELote && cotaReservada){
            suspender "Se os itens do lote serão disputados exclusivamente por MPEs. O campo cotaReservada deve ser false!"
          }
          
          if(cotaReservada && exclusivoMPELote){
            suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. O campo exclusivoMPELote deve ser false!"
          }
          
          if(cotaReservada && !aplicar147){
            suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. A LC 147 deve ser aplicável ao processo!"
          }
          
          if(cotaReservada && !justificativa){
            suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote, o campo Justificativa do processo deve estar preenchido!"
          }
          
          natureza = retornoNatureza(itemItensLoteNull.material.tipoMaterial)
          
          if(itemItensLoteNull.material.classificacao.toString() == "MEDICAMENTO"){
            natureza = 3
          }
          
          if(param.pTipoDescricao == 'ESPEC'){
            descricao = itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
          }else{
            descricao = itemItensLoteNull.material.descricaoCompleta + ' - ' + itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
          }
          
          lotes << [
            numero: itemItensLoteNull.numero,
            descricao:"LOTE",
            exclusivoMPE:exclusivoMPELote,
            cotaReservada: cotaReservada,
            justificativa: justificativa,
            itens: [
              [
                numero: itemItensLoteNull.numero,
                numeroInterno: itemItensLoteNull.id,
                descricao: descricao,
                natureza: natureza,
                siglaUnidade: itemItensLoteNull.material.unidadeMedida.simbolo,
                valorReferencia: Numeros.arredonda((itemItensLoteNull.total/itemItensLoteNull.quantidade), casasDecimais.toInteger()),
                quantidadeTotal: qtdeTotal,
                quantidadeCota: quantidadeCota
              ]
            ]
          ]
        }
        lotes = lotes.sort{a, b -> a.numero <=> b.numero}
      }
      
      apoio = [itemProcessosAdministrativos.camposAdicionais.integracao_PCP.equipeDeApoio.toString().replaceAll(/[^0-9]/, '')]
      
      if(apoio[0].size() < 5){
        apoio = []
      }
      
      //imprimir itensLote
      payLoad = [
        "id": itemProcessosAdministrativos.id.toString(),
        "objeto": itemProcessosAdministrativos.objeto,
        "tipoRealizacao": tipoRealizacao,
        "tipoJulgamento": tipoJulgamento,
        "numeroProcessoInterno": itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio,
        "numeroProcesso": siglaModalidade + itemProcessosAdministrativos.formaContratacao.numeroSequencial,
        "anoProcesso": itemProcessosAdministrativos.formaContratacao.anoSequencial,
        "dataInicioPropostas": dataInicioPropostas,
        "dataFinalPropostas": dataFinalPropostas,
        "dataLimiteImpugnacao": itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteImpugnacao?.formatar("yyyy-MM-dd'T'HH:mm:ss")?:"",
        "dataAberturaPropostas": itemProcessosAdministrativos.formaContratacao.dataAberturaEnvelope.formatar("yyyy-MM-dd'T'HH:mm:ss")?:"",
        "dataLimiteEsclarecimento": itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteEsclarecimento?.formatar("yyyy-MM-dd'T'HH:mm:ss")?:"",
        "orcamentoSigiloso": itemProcessosAdministrativos.orcamentoSigiloso,
        "exclusivoMPE": exclusivoMPE,
        "aplicar147": aplicar147.toBoolean(),
        "beneficioLocal": itemProcessosAdministrativos.formaContratacao.mpeLocalPrioridadeSobreRegional,
        "exigeGarantia": exigeGarantia.toBoolean(),
        "casasDecimais": casasDecimais.toInteger(),
        "casasDecimaisQuantidade": casasDecimaisQuantidade.toInteger(),
        "legislacaoAplicavel": retornoFundamentoLegal(itemProcessosAdministrativos.formaContratacao.fundamentacaoLegal.lei),
        "tratamentoFaseLance": tratamentoFaseLance.toInteger(),
        "tipoIntervaloLance": tipoIntervaloLance.toInteger(),
        "valorIntervaloLance": valorIntervaloLance,
        "separarPorLotes": possuiLote,
        "operacaoLote": operacaoLote,
        "lotes": lotes,
        "arquivos": param.pDesconsiderarAnexos.equals("S") ? [] : arquivos,
        "pregoeiro": itemProcessosAdministrativos.formaContratacao.membroComissao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
        "autoridadeCompetente": itemProcessosAdministrativos.formaContratacao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
        "equipeDeApoio": apoio,
      ]
      
      //imprimir JSON.escrever(payLoad)
      
      //ENVIO REGISTRO 
      logEnvio.escrever(JSON.escrever(payLoad))
      serv = Http.servico("https://apipcp.portaldecompraspublicas.com.br/comprador/${param.publicKey_pcp}/processo/pregao")  // link para envios em produção
      //serv = Http.servico("https://apipcp.wcompras.com.br/comprador/${param.publicKey_pcp}/processo/pregao") // link para ambiente de teste
      resposta = serv.POST(payLoad,Http.JSON)
      
      if(resposta.codigo() == 502){
        suspender "A comunicação com o Portal de Compras Públicas está apresentando instabilidades. Tente novamente mais tarde."
      }else if(resposta.codigo() == 413){
        suspender "O tamanho da requisição não foi suportada pelo Portal de Compras Públicas. Realize uma tentativa de envio marcando o parâmetro 'Desconsiderar exportação de anexos = Sim'."
      }
      
      conteudo = resposta.json()
      
      
      //imprimir "Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado motivo:${conteudo.message ?: conteudo.mensagem}"}"
      registroEnvio.escrever("Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado. Motivo: ${conteudo.message ?: conteudo.mensagem}"}")
      registroEnvio.novaLinha()
    }
  }//FIM EXPORTAÇÃO PREGÃO
  
  
  if(('RP') in param.servico){ //EXPORTAÇÃO DE REGISTRO DE PREÇO
    
    filtroProcessosAdministrativos = "id in (${param.idProcesso.join(", ")}) and entidade.id = ${param.idEntidade}"
    
    campos = "id, observacao, orcamentoSigiloso, numeroProcesso, objeto, parametroExercicio(exercicio), formaJulgamento(tipoJulgamento, tipoLicitacao, formaEspecial), formaContratacao(numeroSequencial, anoSequencial, registroPreco, modalidade(modalidadeLegal), beneficiaMPELocais, dataInicioRecebimentoEnvelope, dataFinalRecebimentoEnvelope, dataAberturaEnvelope, propostaEmpresaNaoSaoMpe, mpeLocalPrioridadeSobreRegional, fundamentacaoLegal(lei), responsavel(pessoa(cpfCnpj)), membroComissao(responsavel(pessoa(cpfCnpj)), atribuicao)), camposAdicionais(integracao_PCP(tipoIntervaloLance, valorIntervaloLance, casasDecimais, aplicar147, equipeDeApoio, tratamentoFaseLance, dataLimiteImpugnacao, dataLimiteEsclarecimento, exigeGarantia, prazoValidade, permiteCarona, permiteCadastroReserva))"
    
    dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos, campos: campos).each{ itemProcessosAdministrativos ->
      
      if(!itemProcessosAdministrativos.formaContratacao.registroPreco){
        suspender "Processo não caracteriza registro de preço, favor selecionar o serviço correto de envio nos parâmetros!"
      }
      
      siglaModalidade = getSiglaModalidade(itemProcessosAdministrativos.formaContratacao.modalidade.modalidadeLegal, itemProcessosAdministrativos.formaContratacao.registroPreco)
      
      // Busca arquivos do processo
      arquivos = []
      aplicar147 = itemProcessosAdministrativos?.camposAdicionais?.integracao_PCP?.aplicar147?.valor?.toBoolean()?:false
      beneficioLocal = itemProcessosAdministrativos.formaContratacao.mpeLocalPrioridadeSobreRegional
      exigeGarantia = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.exigeGarantia?.valor?.toBoolean()?:false
      permiteCadastroReserva = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.permiteCadastroReserva?.valor.toBoolean()?:false
      operacaoLote = retornoSepararPorLotes(itemProcessosAdministrativos.formaJulgamento.tipoJulgamento)
      
      tratamentoFaseLance = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.tratamentoFaseLance?.valor?:''
      
      if(tratamentoFaseLance == ''){
        suspender "O campo adicional 'Fase Lance' no cadastro do Processo Administrativo não está preenchido, favor revisar!"
      }
      
      // SÓ É RECEBIDO SE tratamentoFaseLance === 1
      tipoIntervaloLance = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.tipoIntervaloLance?.valor?:''
      valorIntervaloLance = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.valorIntervaloLance?:''
      casasDecimais = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.casasDecimais?.valor?:''
      casasDecimaisQuantidade = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.casasDecimais?.valor?:''
      
      if(tipoIntervaloLance == '' || valorIntervaloLance == '' || casasDecimais == ''){
        suspender "Os campos adicionais 'Intervalo de valor do lance', 'Diferença mínima entre lances' e 'Casas decimais' precisam estar preenchidos no cadastro do Processo Administrativo. Favor revisar!"
      }
      
      dadosAnexos = fonteAnexos.busca(criterio: "processoAdministrativo.id = ${itemProcessosAdministrativos.id}", campos: " urlAnexo, processoAdministrativoTexto(tipoTexto(classificacao, descricao), titulo), anexo(extensaoType)").each{ itemAnexos ->
        arquivos << [
          tipo: (itemAnexos.processoAdministrativoTexto.tipoTexto.classificacao.equals("OUTROS") && itemAnexos.processoAdministrativoTexto.tipoTexto.descricao.toUpperCase() =~ /\bCRN\b|\bCRONOGRAMA\b/) ? "CRN" : "EDI",
          extensao: itemAnexos.anexo.extensaoType, 
          nome: itemAnexos.processoAdministrativoTexto.titulo,
          conteudo: BaseCodec.padrao64().codifica(Http.servico(itemAnexos.urlAnexo).GET().arquivo()).texto()
        ]
      }
      
      dataInicioPropostas = itemProcessosAdministrativos.formaContratacao?.dataInicioRecebimentoEnvelope?.formatar("yyyy-MM-dd'T'HH:mm")?:""
      dataFinalPropostas = itemProcessosAdministrativos.formaContratacao?.dataFinalRecebimentoEnvelope?.formatar("yyyy-MM-dd'T'HH:mm")?:""
      dataLimiteImpugnacao =  itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteImpugnacao?:""
      dataAberturaPropostas = itemProcessosAdministrativos.formaContratacao?.dataAberturaEnvelope?:""
      
      if(dataInicioPropostas == '1800-01-01T00:00'){
        suspender "Favor preencha o campo Data inicial na forma de contratação (O campo Data Inicial está dentro das opções de Recebimento dos envelopes)"
      }
      
      if(dataFinalPropostas == '1800-01-01T00:00'){
        suspender "Favor preencha o campo Data final na forma de contratação (O campo Data final está dentro das opções de Recebimento dos envelopes)"
      }
      
      if(dataLimiteImpugnacao == ""){
        suspender "Favor preencha o campo Data limite impugnações nos campos adicionais do processo"
      }else{
        dataLimiteImpugnacao = dataLimiteImpugnacao.formatar("yyyy-MM-dd'T'HH:mm:ss")
      }
      
      if(dataAberturaPropostas == ""){
        suspender "Favor preencha o campo Data na forma de contratação (O campo Data está dentro das opções de Abertura dos envelopes)"
      }else{
        dataAberturaPropostas = dataAberturaPropostas.formatar("yyyy-MM-dd'T'HH:mm")
      }
      
      permiteCarona = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.permiteCarona?.valor?:false
      
      tipoJulgamento = retornoTipoLicitacao(itemProcessosAdministrativos.formaJulgamento.formaEspecial)
      exclusivoMPE = false
      cotaReservada = false
      tipoRealizacao = retornoTipoRealizacao(itemProcessosAdministrativos.formaContratacao.modalidade.modalidadeLegal)
      
      if(!tipoJulgamento){
        tipoJulgamento = retornoTipoLicitacao(itemProcessosAdministrativos.formaJulgamento.tipoLicitacao)
      }
      
      if(itemProcessosAdministrativos.formaContratacao.propostaEmpresaNaoSaoMpe == 'DESCONSIDERAR_TODAS'){
        exclusivoMPE = true
      }
      
      if((tipoJulgamento == 3) && (tipoRealizacao == 2)){
        suspender "Não há Registro de Preço Presencial por Maior Desconto"
      }
      
      if(aplicar147 && exclusivoMPE){
        suspender "Se a LC 147 for aplicável ao processo. O campo exclusivoMPE deve ser false!"
      }
      
      // Busca por itens em lotes
      possuiLote = false
      lotes = []
      configuracaoAnterior = 0
      dadosLotes = fonteLotes.busca(ordenacao:"numeroLote", criterio: "processoAdministrativo.id = ${itemProcessosAdministrativos.id}",campos: "id, numeroLote, descricao, processoAdministrativo(formaContratacao(propostaEmpresaNaoSaoMpe, indicaPercentCotaReservada), justificativa), tipoParticipacao").each{ itemLotes ->
        possuiLote = true
        itensLote = []
        
        if(itemLotes.tipoParticipacao.toString() == "EXCLUSIVA_MPES"){
          exclusivoMPELote = true
        }else{
          exclusivoMPELote = false
        }
        if(itemLotes.tipoParticipacao.toString() == "RESERVADA_MPES"){
          cotaReservada = true
        }else{
          cotaReservada = false
        }
        
        justificativa = itemLotes.processoAdministrativo.justificativa
        
        if(exclusivoMPELote && cotaReservada){
          suspender "Se os itens do lote serão disputados exclusivamente por MPEs. O campo cotaReservada deve ser false!"
        }
        
        if(cotaReservada && exclusivoMPELote){
          suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. O campo exclusivoMPELote deve ser false!"
        }
        
        if(cotaReservada && !aplicar147){
          suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. A LC 147 deve ser aplicável ao processo!"
        }
        
        if(cotaReservada && !justificativa){
          suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote, o campo Justificativa do processo deve estar preenchido!"
        }
        
        
        filtroItens = "id.processoAdministrativoLote.id = ${itemLotes.id}"
        
        dadosItens = fonteItens.busca(criterio: filtroItens, campos: "id(processoAdministrativoItem(configuracao(id, quantidade, materialEspecificacao(descricaoCompleta)),percentual, numero, id, material(classificacao, tipoMaterial, unidadeMedida(simbolo), descricao, descricaoCompleta), total, quantidade), processoAdministrativoLote(numeroLote))").each{ itemItens ->
          
          qtdeTotal = 0
          quantidadeCota = 0
          
          if(cotaReservada && itemItens.id.processoAdministrativoItem.percentual < 100){
            qtdeTotal = itemItens.id.processoAdministrativoItem.configuracao.quantidade
            quantidadeCota = itemItens.id.processoAdministrativoItem.quantidade
            //para haver quantidade de cota cotaReservada e aplicar147 deverão ser true
          }else{
            qtdeTotal = itemItens.id.processoAdministrativoItem.quantidade
          }
          
          idItem = itemItens.id.processoAdministrativoItem.id
          natureza = retornoNatureza(itemItens.id.processoAdministrativoItem.material.tipoMaterial)
          
          if(itemItens.id.processoAdministrativoItem.material.classificacao.toString() == "MEDICAMENTO"){
            natureza = 3
          }
          
          if(param.pTipoDescricao == 'ESPEC'){
            descricao = itemItens.id.processoAdministrativoItem.configuracao.materialEspecificacao.descricaoCompleta
          }else{
            descricao = itemItens.id.processoAdministrativoItem.material.descricaoCompleta + ' - ' + itemItens.id.processoAdministrativoItem.configuracao.materialEspecificacao.descricaoCompleta
          }
          
          if(configuracaoAnterior == itemItens.id.processoAdministrativoItem.configuracao.id){
            lotes[-1].cotaReservada = cotaReservada
            lotes[-1].itensLote[-1].quantidadeTotal = qtdeTotal
            lotes[-1].itensLote[-1].quantidadeCota = quantidadeCota
            
          }else{
            configuracaoAnterior = itemItens.id.processoAdministrativoItem.configuracao.id
            
            itensLote << [
              numero: itemItens.id.processoAdministrativoItem.numero,
              numeroInterno: itemItens.id.processoAdministrativoItem.id,
              descricao: descricao,
              natureza: natureza,
              siglaUnidade: itemItens.id.processoAdministrativoItem.material.unidadeMedida.simbolo,
              valorReferencia: Numeros.arredonda((itemItens.id.processoAdministrativoItem.total/itemItens.id.processoAdministrativoItem.quantidade), casasDecimais.toInteger()),
              quantidadeTotal: qtdeTotal,
              quantidadeCota: quantidadeCota
            ]
          }
        }
        
        itensLote = itensLote.sort{a, b -> a.numero <=> b.numero}
        
        lotes << [
          numero: itemLotes.numeroLote,
          descricao: itemLotes.descricao,
          exclusivoMPE: exclusivoMPELote,
          cotaReservada: cotaReservada,
          justificativa: justificativa ?: itemLotes.descricao,
          itens: itensLote
        ]
      }
      
      if(operacaoLote == 1 && !possuiLote){
        suspender "Se o tipo de julgamento for Global, deve existir no mínimo um lote cadastrado e vinculado aos itens!"
      }
      
      // situação quando não possui lote
      if(!possuiLote){
        itensLote = []
        configuracaoAnterior = 0
        fonteItens = Dados.compras.v1.processosAdministrativos.itens;
        
        filtroItens = "configuracao.processoAdministrativo.id = ${itemProcessosAdministrativos.id} and status != 'CANCELADO'"
        
        dadosItensLoteNull = fonteItens.busca(ordenacao: "configuracao.id asc, numero asc", criterio: filtroItens, campos: "numero, quantidade, total, percentual, tipoParticipacao, configuracao(id, quantidade, materialEspecificacao(descricaoCompleta), processoAdministrativo(justificativa)), material(tipoMaterial, descricao, descricaoCompleta, unidadeMedida(simbolo))").each{ itemItensLoteNull ->
          qtdeTotal = 0
          quantidadeCota = 0
          
          //imprimir 'itemItensLoteNull: ' + itemItensLoteNull
          
          if(itemItensLoteNull.tipoParticipacao.toString() == "EXCLUSIVA_MPES"){
            exclusivoMPELote = true
          }else{
            exclusivoMPELote = false
          }
          
          if(itemItensLoteNull.tipoParticipacao.toString() == "RESERVADA_MPES"){
            cotaReservada = true
          }else{
            cotaReservada = false
          }
          
          if(cotaReservada && itemItensLoteNull.percentual < 100){
            qtdeTotal = itemItensLoteNull.configuracao.quantidade
            quantidadeCota = itemItensLoteNull.quantidade
            //para haver quantidade de cota cotaReservada e aplicar147 deverão ser true
          }else{
            qtdeTotal = itemItensLoteNull.quantidade
          }
          
          justificativa = itemItensLoteNull.configuracao.processoAdministrativo.justificativa
          
          if(exclusivoMPELote && cotaReservada){
            suspender "Se os itens do lote serão disputados exclusivamente por MPEs. O campo cotaReservada deve ser false!"
          }
          
          if(cotaReservada && exclusivoMPELote){
            suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. O campo exclusivoMPELote deve ser false!"
          }
          
          if(cotaReservada && !aplicar147){
            suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. A LC 147 deve ser aplicável ao processo!"
          }
          
          if(cotaReservada && !justificativa){
            suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote, o campo Justificativa do processo deve estar preenchido!"
          }
          
          permiteCarona = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.permiteCarona?.valor?:false
          
          natureza = retornoNatureza(itemItensLoteNull.material.tipoMaterial)
          
          if(itemItensLoteNull.material.classificacao.toString() == "MEDICAMENTO"){
            natureza = 3
          }
          
          if(param.pTipoDescricao == 'ESPEC'){
            descricao = itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
          }else{
            descricao = itemItensLoteNull.material.descricaoCompleta + ' - ' + itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
          }
          
          if(configuracaoAnterior == itemItensLoteNull.configuracao.id){
            lotes[-1].cotaReservada = cotaReservada
            lotes[-1].itens[-1].quantidadeTotal = qtdeTotal
            lotes[-1].itens[-1].quantidadeCota = quantidadeCota
            
          }else{
            configuracaoAnterior = itemItensLoteNull.configuracao.id
            
            lotes << [
              numero: itemItensLoteNull.numero,
              descricao:"LOTE",
              exclusivoMPE: exclusivoMPELote,
              cotaReservada: cotaReservada,
              justificativa: justificativa,
              itens: [
                [
                  numero: itemItensLoteNull.numero,
                  numeroInterno: itemItensLoteNull.id,
                  descricao: descricao,
                  natureza: natureza,
                  siglaUnidade: itemItensLoteNull.material.unidadeMedida.simbolo,
                  valorReferencia: Numeros.arredonda((itemItensLoteNull.total/itemItensLoteNull.quantidade), casasDecimais.toInteger()),
                  quantidadeTotal: qtdeTotal,
                  quantidadeCota: quantidadeCota
                ]
              ]
            ]
          }
        }
        lotes = lotes.sort{a, b -> a.numero <=> b.numero}
      }
      
      apoio = [itemProcessosAdministrativos.camposAdicionais.integracao_PCP.equipeDeApoio.toString().replaceAll(/[^0-9]/, '')]
      
      if(apoio[0].size() < 5){
        apoio = []
      }
      
      //imprimir itensLote
      payLoad = [
        "id": itemProcessosAdministrativos.id.toString(),
        "objeto": itemProcessosAdministrativos.objeto,
        "tipoRealizacao": tipoRealizacao,
        "tipoJulgamento": tipoJulgamento,
        "numeroProcessoInterno": itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio,
        "numeroProcesso": siglaModalidade + itemProcessosAdministrativos.formaContratacao.numeroSequencial,
        "anoProcesso": itemProcessosAdministrativos.formaContratacao.anoSequencial,
        "dataInicioPropostas": dataInicioPropostas,
        "dataFinalPropostas": dataFinalPropostas,
        "dataLimiteImpugnacao": itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteImpugnacao?.formatar("yyyy-MM-dd'T'HH:mm:ss")?:"",
        "dataAberturaPropostas": itemProcessosAdministrativos.formaContratacao.dataAberturaEnvelope.formatar("yyyy-MM-dd'T'HH:mm:ss")?:"",
        "dataLimiteEsclarecimento": itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteEsclarecimento?.formatar("yyyy-MM-dd'T'HH:mm:ss")?:"",
        "orcamentoSigiloso": itemProcessosAdministrativos.orcamentoSigiloso,
        "prazoValidade": itemProcessosAdministrativos.camposAdicionais.integracao_PCP.prazoValidade,
        "exclusivoMPE": exclusivoMPE,
        "aplicar147": aplicar147.toBoolean(),
        "beneficioLocal": itemProcessosAdministrativos.formaContratacao.mpeLocalPrioridadeSobreRegional,
        "exigeGarantia": exigeGarantia.toBoolean(),
        "permiteCadastroReserva": permiteCadastroReserva.toBoolean(),
        "casasDecimais": casasDecimais.toInteger(),
        "casasDecimaisQuantidade": casasDecimaisQuantidade.toInteger(),
        "legislacaoAplicavel": retornoFundamentoLegal(itemProcessosAdministrativos.formaContratacao.fundamentacaoLegal.lei),
        "tratamentoFaseLance": tratamentoFaseLance.toInteger(),
        "tipoIntervaloLance": tipoIntervaloLance.toInteger(),
        "valorIntervaloLance": valorIntervaloLance,
        "permiteCarona": permiteCarona.toBoolean(),
        "separarPorLotes": possuiLote,
        "operacaoLote": operacaoLote,
        "lotes": lotes,
        "arquivos": param.pDesconsiderarAnexos.equals("S") ? [] : arquivos,
        "pregoeiro": itemProcessosAdministrativos.formaContratacao.membroComissao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
        "autoridadeCompetente": itemProcessosAdministrativos.formaContratacao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
        "equipeDeApoio": apoio,
      ]
      
      //ENVIO REGISTRO 
      logEnvio.escrever(JSON.escrever(payLoad))
      serv = Http.servico("https://apipcp.portaldecompraspublicas.com.br/comprador/${param.publicKey_pcp}/processo/registroDePreco")  // link para envios em produção
      //serv = Http.servico("https://apipcp.wcompras.com.br/comprador/${param.publicKey_pcp}/processo/registroDePreco") // link para ambiente de teste
      resposta = serv.POST(payLoad,Http.JSON)
      
      if(resposta.codigo() == 502){
        suspender "A comunicação com o Portal de Compras Públicas está apresentando instabilidades. Tente novamente mais tarde."
      }else if(resposta.codigo() == 413){
        suspender "O tamanho da requisição não foi suportada pelo Portal de Compras Públicas. Realize uma tentativa de envio marcando o parâmetro 'Desconsiderar exportação de anexos = Sim'."
      }
      
      conteudo = resposta.json()
      //imprimir "Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado motivo:${conteudo.message ?: conteudo.mensagem}"}"
      registroEnvio.escrever("Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado. Motivo: ${conteudo.message ?: conteudo.mensagem}"}")
      registroEnvio.novaLinha()
    }
  }//FIM EXPORTAÇÃO REGISTRO DE PREÇO
  
  
  if(('CONC') in param.servico){ //EXPORTAÇÃO CONCORRÊNCIA
    
    filtroProcessosAdministrativos = "id in (${param.idProcesso.join(", ")}) and entidade.id = ${param.idEntidade}"
    
    campos = "id, observacao, orcamentoSigiloso, numeroProcesso, objeto, parametroExercicio(exercicio), formaJulgamento(tipoJulgamento, tipoLicitacao, formaEspecial), formaContratacao(numeroSequencial, anoSequencial, registroPreco, modalidade(modalidadeLegal), beneficiaMPELocais, dataInicioRecebimentoEnvelope, dataFinalRecebimentoEnvelope, dataAberturaEnvelope, propostaEmpresaNaoSaoMpe, mpeLocalPrioridadeSobreRegional, fundamentacaoLegal(lei), responsavel(pessoa(cpfCnpj)), membroComissao(responsavel(pessoa(cpfCnpj)), atribuicao)), camposAdicionais(integracao_PCP(tipoIntervaloLance, valorIntervaloLance, casasDecimais, aplicar147, equipeDeApoio, tratamentoFaseLance, dataLimiteImpugnacao, dataLimiteEsclarecimento, exigeGarantia))"
    
    dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos, campos: campos).each{ itemProcessosAdministrativos ->
      
      if(itemProcessosAdministrativos.formaContratacao.registroPreco){
        suspender "Processo caracteriza registro de preço, favor selecionar o serviço correto para o envio de Registro de Preços"
      }
      
      siglaModalidade = getSiglaModalidade(itemProcessosAdministrativos.formaContratacao.modalidade.modalidadeLegal, itemProcessosAdministrativos.formaContratacao.registroPreco)
      
      // Busca arquivos do processo
      arquivos = []
      aplicar147 = itemProcessosAdministrativos?.camposAdicionais?.integracao_PCP?.aplicar147?.valor?.toBoolean()?:false
      beneficioLocal = itemProcessosAdministrativos.formaContratacao.mpeLocalPrioridadeSobreRegional
      exigeGarantia = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.exigeGarantia?.valor?.toBoolean()?:false
      operacaoLote = retornoSepararPorLotes(itemProcessosAdministrativos.formaJulgamento.tipoJulgamento)
      
      tratamentoFaseLance = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.tratamentoFaseLance?.valor?:''
      
      if(tratamentoFaseLance == ''){
        suspender "O campo adicional 'Fase Lance' no cadastro do Processo Administrativo não está preenchido, favor revisar!"
      }
      
      // SÓ É RECEBIDO SE tratamentoFaseLance === 1
      tipoIntervaloLance = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.tipoIntervaloLance?.valor?:''
      valorIntervaloLance = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.valorIntervaloLance?:''
      casasDecimais = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.casasDecimais?.valor?:''
      casasDecimaisQuantidade = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.casasDecimais?.valor?:''
      
      if(tipoIntervaloLance == '' || valorIntervaloLance == '' || casasDecimais == ''){
        suspender "Os campos adicionais 'Intervalo de valor do lance', 'Diferença mínima entre lances' e 'Casas decimais' precisam estar preenchidos no cadastro do Processo Administrativo. Favor revisar!"
      }
      
      dadosAnexos = fonteAnexos.busca(criterio: "processoAdministrativo.id = ${itemProcessosAdministrativos.id}", campos: " urlAnexo, processoAdministrativoTexto(tipoTexto(classificacao, descricao), titulo), anexo(extensaoType)").each{ itemAnexos ->
        arquivos << [
          tipo: (itemAnexos.processoAdministrativoTexto.tipoTexto.classificacao.equals("OUTROS") && itemAnexos.processoAdministrativoTexto.tipoTexto.descricao.toUpperCase() =~ /\bCRN\b|\bCRONOGRAMA\b/) ? "CRN" : "EDI",
          extensao: itemAnexos.anexo.extensaoType, 
          nome: itemAnexos.processoAdministrativoTexto.titulo,
          conteudo: BaseCodec.padrao64().codifica(Http.servico(itemAnexos.urlAnexo).GET().arquivo()).texto()
        ]
      }
      
      dataInicioPropostas = itemProcessosAdministrativos.formaContratacao?.dataInicioRecebimentoEnvelope?.formatar("yyyy-MM-dd'T'HH:mm")?:""
      dataFinalPropostas = itemProcessosAdministrativos.formaContratacao?.dataFinalRecebimentoEnvelope?.formatar("yyyy-MM-dd'T'HH:mm")?:""
      dataLimiteImpugnacao =  itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteImpugnacao?:""
      dataAberturaPropostas = itemProcessosAdministrativos.formaContratacao?.dataAberturaEnvelope?:""
      
      if(dataInicioPropostas == '1800-01-01T00:00'){
        suspender "Favor preencha o campo Data inicial na forma de contratação (O campo Data Inicial está dentro das opções de Recebimento dos envelopes)"
      }
      
      if(dataFinalPropostas == '1800-01-01T00:00'){
        suspender "Favor preencha o campo Data final na forma de contratação (O campo Data final está dentro das opções de Recebimento dos envelopes)"
      }
      
      if(dataLimiteImpugnacao == ""){
        suspender "Favor preencha o campo Data limite impugnações nos campos adicionais do processo"
      }else{
        dataLimiteImpugnacao = dataLimiteImpugnacao.formatar("yyyy-MM-dd'T'HH:mm:ss")
      }
      
      if(dataAberturaPropostas == ""){
        suspender "Favor preencha o campo Data na forma de contratação (O campo Data está dentro das opções de Abertura dos envelopes)"
      }else{
        dataAberturaPropostas = dataAberturaPropostas.formatar("yyyy-MM-dd'T'HH:mm")
      }
      
      tipoJulgamento = retornoTipoLicitacao(itemProcessosAdministrativos.formaJulgamento.formaEspecial)
      exclusivoMPE = false
      cotaReservada = false
      tipoRealizacao = retornoTipoRealizacao(itemProcessosAdministrativos.formaContratacao.modalidade.modalidadeLegal)
      
      if(!tipoJulgamento){
        tipoJulgamento = retornoTipoLicitacao(itemProcessosAdministrativos.formaJulgamento.tipoLicitacao)
      }
      
      if(itemProcessosAdministrativos.formaContratacao.propostaEmpresaNaoSaoMpe == 'DESCONSIDERAR_TODAS'){
        exclusivoMPE = true
      }
      
      if((tipoJulgamento == 2) && (tipoRealizacao == 3)){
        suspender "Não há Pregão Presencial por Maior Preço"
      }
      
      if(aplicar147 && exclusivoMPE){
        suspender "Se a LC 147 for aplicável ao processo. O campo exclusivoMPE deve ser false!"
      }
      
      // Busca por itens em lotes
      possuiLote = false
      lotes = []
      dadosLotes = fonteLotes.busca(ordenacao:"numeroLote",criterio: "processoAdministrativo.id = ${itemProcessosAdministrativos.id}",campos: "id, numeroLote, descricao, processoAdministrativo(formaContratacao(propostaEmpresaNaoSaoMpe, indicaPercentCotaReservada),justificativa), tipoParticipacao").each{ itemLotes ->
        
        possuiLote = true
        itensLote = []
        
        if(possuiLote && operacaoLote != 1){
          suspender "Se os itens do processo são separados por lote. Deve-se aplicar a disputa por valor global"
        }
        
        if(itemLotes.tipoParticipacao.toString() == "EXCLUSIVA_MPES"){
          exclusivoMPELote = true
        }else{
          exclusivoMPELote = false
        }
        if(itemLotes.tipoParticipacao.toString() == "RESERVADA_MPES"){
          cotaReservada = true
        }else{
          cotaReservada = false
        }
        
        justificativa = itemLotes.processoAdministrativo.justificativa
        
        if(exclusivoMPELote && cotaReservada){
          suspender "Se os itens do lote serão disputados exclusivamente por MPEs. O campo cotaReservada deve ser false!"
        }
        
        if(cotaReservada && exclusivoMPELote){
          suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. O campo exclusivoMPELote deve ser false!"
        }
        
        if(cotaReservada && !aplicar147){
          suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. A LC 147 deve ser aplicável ao processo!"
        }
        
        if(cotaReservada && !justificativa){
          suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote, o campo Justificativa do processo deve estar preenchido!"
        }
        
        filtroItens = "id.processoAdministrativoLote.id = ${itemLotes.id}"
        
        dadosItens = fonteItens.busca(criterio: filtroItens,campos: "id(processoAdministrativoItem(configuracao(materialEspecificacao(descricaoCompleta)),percentual, numero, id, material(classificacao, tipoMaterial, unidadeMedida(simbolo), descricao, descricaoCompleta), total, quantidade), processoAdministrativoLote(numeroLote))").each{ itemItens ->
          
          qtdeTotal = 0
          quantidadeCota = 0
          
          if(cotaReservada && itemItens.id.processoAdministrativoItem.percentual < 100){
            qtdeTotal = (100 * itemItens.id.processoAdministrativoItem.quantidade)/itemItens.id.processoAdministrativoItem.percentual
            quantidadeCota = itemItens.id.processoAdministrativoItem.quantidade
            //para haver quantidade de cota cotaReservada e aplicar147 deverão ser true
          }else{
            qtdeTotal = itemItens.id.processoAdministrativoItem.quantidade
          }
          
          idItem = itemItens.id.processoAdministrativoItem.id
          natureza = retornoNatureza(itemItens.id.processoAdministrativoItem.material.tipoMaterial)
          
          if(itemItens.id.processoAdministrativoItem.material.classificacao.toString() == "MEDICAMENTO"){
            natureza = 3
          }
          
          if(param.pTipoDescricao == 'ESPEC'){
            descricao = itemItens.id.processoAdministrativoItem.configuracao.materialEspecificacao.descricaoCompleta
          }else{
            descricao = itemItens.id.processoAdministrativoItem.material.descricaoCompleta + ' - ' + itemItens.id.processoAdministrativoItem.configuracao.materialEspecificacao.descricaoCompleta
          }
          
          itensLote << [
            numero: itemItens.id.processoAdministrativoItem.numero,
            numeroInterno: itemItens.id.processoAdministrativoItem.id,
            descricao: descricao,
            natureza: natureza,
            siglaUnidade: itemItens.id.processoAdministrativoItem.material.unidadeMedida.simbolo,
            valorReferencia: Numeros.arredonda((itemItens.id.processoAdministrativoItem.total/itemItens.id.processoAdministrativoItem.quantidade), casasDecimais.toInteger()),
            quantidadeTotal: qtdeTotal,
            quantidadeCota: quantidadeCota
          ]
        }
        
        itensLote = itensLote.sort{a, b -> a.numero <=> b.numero}
        
        lotes << [
          numero: itemLotes.numeroLote,
          descricao: itemLotes.descricao,
          exclusivoMPE: exclusivoMPELote,
          cotaReservada: cotaReservada,
          justificativa: justificativa,
          itens: itensLote
        ]
      }
      
      if(operacaoLote == 1 && !possuiLote){
        suspender "Se o tipo de julgamento for Global, deve existir no mínimo um lote cadastrado e vinculado aos itens!"
      }
      
      // situação quando não possui lote
      if(!possuiLote){
        itensLote = []
        fonteItens = Dados.compras.v1.processosAdministrativos.itens;
        
        filtroItens = "configuracao.processoAdministrativo.id = ${itemProcessosAdministrativos.id} and status != 'CANCELADO'"
        
        dadosItensLoteNull = fonteItens.busca(criterio: filtroItens,campos: "numero, quantidade, total, percentual, tipoParticipacao, configuracao(materialEspecificacao(descricaoCompleta), processoAdministrativo(justificativa)), material(tipoMaterial, descricao, descricaoCompleta, unidadeMedida(simbolo))").each{ itemItensLoteNull ->
          
          qtdeTotal = 0
          quantidadeCota = 0
          
          if(itemItensLoteNull.tipoParticipacao.toString() == "EXCLUSIVA_MPES"){
            exclusivoMPELote = true
          }else{
            exclusivoMPELote = false
          }
          
          if(itemItensLoteNull.tipoParticipacao.toString() == "RESERVADA_MPES"){
            cotaReservada = true
          }else{
            cotaReservada = false
          }
          
          if(cotaReservada && itemItensLoteNull.percentual < 100){
            qtdeTotal = (100 * itemItensLoteNull.quantidade)/itemItensLoteNull.percentual
            quantidadeCota = itemItensLoteNull.quantidade
            //para haver quantidade de cota cotaReservada e aplicar147 deverão ser true
          }else{
            qtdeTotal = itemItensLoteNull.quantidade
          }
          
          justificativa = itemItensLoteNull.configuracao.processoAdministrativo.justificativa
          
          if(exclusivoMPELote && cotaReservada){
            suspender "Se os itens do lote serão disputados exclusivamente por MPEs. O campo cotaReservada deve ser false!"
          }
          
          if(cotaReservada && exclusivoMPELote){
            suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. O campo exclusivoMPELote deve ser false!"
          }
          
          if(cotaReservada && !aplicar147){
            suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. A LC 147 deve ser aplicável ao processo!"
          }
          
          if(cotaReservada && !justificativa){
            suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote, o campo Justificativa do processo deve estar preenchido!"
          }
          
          natureza = retornoNatureza(itemItensLoteNull.material.tipoMaterial)
          
          if(itemItensLoteNull.material.classificacao.toString() == "MEDICAMENTO"){
            natureza = 3
          }
          
          if(param.pTipoDescricao == 'ESPEC'){
            descricao = itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
          }else{
            descricao = itemItensLoteNull.material.descricaoCompleta + ' - ' + itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
          }
          
          lotes << [
            numero: itemItensLoteNull.numero,
            descricao:"LOTE",
            exclusivoMPE:exclusivoMPELote,
            cotaReservada: cotaReservada,
            justificativa: justificativa,
            itens: [
              [
                numero: itemItensLoteNull.numero,
                numeroInterno: itemItensLoteNull.id,
                descricao: descricao,
                natureza: natureza,
                siglaUnidade: itemItensLoteNull.material.unidadeMedida.simbolo,
                valorReferencia: Numeros.arredonda((itemItensLoteNull.total/itemItensLoteNull.quantidade), casasDecimais.toInteger()),
                quantidadeTotal: qtdeTotal,
                quantidadeCota: quantidadeCota
              ]
            ]
          ]
        }
        lotes = lotes.sort{a, b -> a.numero <=> b.numero}
      }
      
      
      apoio = [itemProcessosAdministrativos.camposAdicionais.integracao_PCP.equipeDeApoio.toString().replaceAll(/[^0-9]/, '')]
      
      if(apoio[0].size() < 5){
        apoio = []
      }
      
      //imprimir itensLote
      payLoad = [
        "id": itemProcessosAdministrativos.id.toString(),
        "objeto": itemProcessosAdministrativos.objeto,
        "tipoJulgamento": tipoJulgamento,
        "numeroProcessoInterno": itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio,
        "numeroProcesso": siglaModalidade + itemProcessosAdministrativos.formaContratacao.numeroSequencial,
        "anoProcesso": itemProcessosAdministrativos.formaContratacao.anoSequencial,
        "dataInicioPropostas": dataInicioPropostas,
        "dataFinalPropostas": dataFinalPropostas,
        "dataLimiteImpugnacao": itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteImpugnacao?.formatar("yyyy-MM-dd'T'HH:mm:ss")?:"",
        "dataAberturaPropostas": itemProcessosAdministrativos.formaContratacao.dataAberturaEnvelope.formatar("yyyy-MM-dd'T'HH:mm:ss")?:"",
        "dataLimiteEsclarecimento": itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteEsclarecimento?.formatar("yyyy-MM-dd'T'HH:mm:ss")?:"",
        "orcamentoSigiloso": itemProcessosAdministrativos.orcamentoSigiloso,
        "exclusivoMPE": exclusivoMPE,
        "aplicar147": aplicar147.toBoolean(),
        "beneficioLocal": itemProcessosAdministrativos.formaContratacao.mpeLocalPrioridadeSobreRegional,
        "exigeGarantia": exigeGarantia.toBoolean(),
        "casasDecimais": casasDecimais.toInteger(),
        "casasDecimaisQuantidade": casasDecimaisQuantidade.toInteger(),
        "tratamentoFaseLance": tratamentoFaseLance.toInteger(),
        "tipoIntervaloLance": tipoIntervaloLance.toInteger(),
        "valorIntervaloLance": valorIntervaloLance,
        "separarPorLotes": possuiLote,
        "operacaoLote": operacaoLote,
        "lotes": lotes,
        "arquivos": param.pDesconsiderarAnexos.equals("S") ? [] : arquivos,
        "pregoeiro": itemProcessosAdministrativos.formaContratacao.membroComissao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
        "autoridadeCompetente": itemProcessosAdministrativos.formaContratacao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
        "equipeDeApoio": apoio,
      ]
      
      //imprimir JSON.escrever(payLoad)
      
      //ENVIO REGISTRO 
      logEnvio.escrever(JSON.escrever(payLoad))
      serv = Http.servico("https://apipcp.portaldecompraspublicas.com.br/comprador/${param.publicKey_pcp}/processo/concorrencia")  // link para envios em produção
      //serv = Http.servico("https://apipcp.wcompras.com.br/comprador/${param.publicKey_pcp}/processo/concorrencia") // link para ambiente de teste
      resposta = serv.POST(payLoad,Http.JSON)
      
      if(resposta.codigo() == 502){
        suspender "A comunicação com o Portal de Compras Públicas está apresentando instabilidades. Tente novamente mais tarde."
      }else if(resposta.codigo() == 413){
        suspender "O tamanho da requisição não foi suportada pelo Portal de Compras Públicas. Realize uma tentativa de envio marcando o parâmetro 'Desconsiderar exportação de anexos = Sim'."
      }
      
      conteudo = resposta.json()
      //imprimir "Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado motivo:${conteudo.message ?: conteudo.mensagem}"}"
      registroEnvio.escrever("Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado. Motivo: ${conteudo.message ?: conteudo.mensagem}"}")
      registroEnvio.novaLinha()
    }
    
  }//FIM EXPORTAÇÃO CONCORRÊNCIA
  
  if(('CAD') in param.servico){//EXPORTAÇÃO UNIDADES DE MEDIDA
    
    dadosUnidadesMedidas = fonteUnidadesMedidas.busca(campos: "simbolo, nome").each{ itemUnidadesMedidas ->
      
      payLoad = [
        sigla: itemUnidadesMedidas.simbolo.toString().replace("\"",""),
        descricao: itemUnidadesMedidas.nome.toString().replace("\"","")
      ]
      
      //ENVIO REGISTRO 
      logEnvio.escrever(JSON.escrever(payLoad))
      serv = Http.servico("https://apipcp.portaldecompraspublicas.com.br/comprador/${param.publicKey_pcp}/unidade")
      //serv = Http.servico("https://apipcp.wcompras.com.br/comprador/${param.publicKey_pcp}/unidade")
      
      resposta = serv.POST(payLoad,Http.JSON)
      
      if(resposta.codigo() == 502){
        suspender 'A comunicação com o Portal de Compras Públicas está apresentando instabilidades. Tente novamente mais tarde.'
      }
      
      conteudo = resposta.json()
      registroEnvio.escrever("Unidade de Medida ${itemUnidadesMedidas.simbolo + " - " + itemUnidadesMedidas.nome} ${conteudo.success ? "enviada com sucesso" : " não pode ser enviada. Motivo:${conteudo.message ?: conteudo.mensagem}"}")
      registroEnvio.novaLinha()
    }
    
  }//FIM EXPORTAÇÃO UNIDADES DE MEDIDA
  
  
  if(('DISP') in param.servico){ //EXPORTAÇÃO DISPENSA
    
    filtroProcessosAdministrativos = "id in (${param.idProcesso.join(", ")}) and entidade.id = ${param.idEntidade}"
    
    campos = "id, observacao, orcamentoSigiloso, numeroProcesso, objeto, parametroExercicio(exercicio), formaJulgamento(tipoJulgamento, tipoLicitacao, formaEspecial), formaContratacao(numeroSequencial, anoSequencial, registroPreco, modalidade(modalidadeLegal), beneficiaMPELocais, dataInicioRecebimentoEnvelope, dataFinalRecebimentoEnvelope, dataAberturaEnvelope, propostaEmpresaNaoSaoMpe, mpeLocalPrioridadeSobreRegional, fundamentacaoLegal(lei, ano, artigo, inciso), responsavel(pessoa(cpfCnpj)), membroComissao(responsavel(pessoa(cpfCnpj)), atribuicao)), camposAdicionais(integracao_PCP(tipoIntervaloLance, valorIntervaloLance, casasDecimais, aceitaPropostaSuperior, possuiTempoAleatorio, dataFinalLances, aplicar147, equipeDeApoio, tratamentoFaseLance, dataLimiteImpugnacao, dataLimiteEsclarecimento, exigeGarantia))"
    
    dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos, campos: campos).each{ itemProcessosAdministrativos ->
      
      //if(itemProcessosAdministrativos.formaContratacao.registroPreco){
      //suspender "Processo caracteriza registro de preço, favor selecionar o serviço correto para o envio de Registro de Preços"
      //}
      
      siglaModalidade = getSiglaModalidade(itemProcessosAdministrativos.formaContratacao.modalidade.modalidadeLegal, itemProcessosAdministrativos.formaContratacao.registroPreco)
      
      // Busca arquivos do processo
      arquivos = []
      aplicar147 = itemProcessosAdministrativos?.camposAdicionais?.integracao_PCP?.aplicar147?.valor.toBoolean()?:false
      beneficioLocal = itemProcessosAdministrativos.formaContratacao.mpeLocalPrioridadeSobreRegional
      exigeGarantia = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.exigeGarantia?.valor.toBoolean()?:false
      aceitaPropostaSuperior = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.aceitaPropostaSuperior?.valor.toBoolean()?:false
      possuiTempoAleatorio = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.possuiTempoAleatorio?.valor.toBoolean()?:false
      operacaoLote = retornoSepararPorLotes(itemProcessosAdministrativos.formaJulgamento.tipoJulgamento)
      
      // SÓ É RECEBIDO SE tratamentoFaseLance === 1
      //tipoIntervaloLance = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.tipoIntervaloLance?.valor?:''
      //valorIntervaloLance = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.valorIntervaloLance?:''
      casasDecimais = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.casasDecimais?.valor?:''
      casasDecimaisQuantidade = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.casasDecimais?.valor?:''
      
      //if(tipoIntervaloLance == '' || valorIntervaloLance == '' || casasDecimais == ''){
      if(casasDecimais == ''){
        suspender "O campo adicional 'Casas decimais' precisam estar preenchido no cadastro do Processo Administrativo. Favor revisar!"
      }
      
      dadosAnexos = fonteAnexos.busca(criterio: "processoAdministrativo.id = ${itemProcessosAdministrativos.id}", campos: " urlAnexo, processoAdministrativoTexto(tipoTexto(classificacao, descricao), titulo), anexo(extensaoType)").each{ itemAnexos ->
        arquivos << [
          tipo: (itemAnexos.processoAdministrativoTexto.tipoTexto.classificacao.equals("OUTROS") && itemAnexos.processoAdministrativoTexto.tipoTexto.descricao.toUpperCase() =~ /\bCRN\b|\bCRONOGRAMA\b/) ? "CRN" : "EDI",
          extensao: itemAnexos.anexo.extensaoType, 
          nome: itemAnexos.processoAdministrativoTexto.titulo,
          conteudo: BaseCodec.padrao64().codifica(Http.servico(itemAnexos.urlAnexo).GET().arquivo()).texto()
        ]
      }
      
      codigoEnquadramentoJuridico = itemProcessosAdministrativos.formaContratacao.fundamentacaoLegal.lei != 0 ? getEnquadramento(itemProcessosAdministrativos.formaContratacao.fundamentacaoLegal) : ""
      dataInicioPropostas = itemProcessosAdministrativos.formaContratacao?.dataInicioRecebimentoEnvelope?.formatar("yyyy-MM-dd'T'HH:mm")?:""
      //dataFinalPropostas = itemProcessosAdministrativos.formaContratacao?.dataFinalRecebimentoEnvelope?.formatar("yyyy-MM-dd'T'HH:mm")?:""
      dataLimiteImpugnacao =  itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteImpugnacao?:""
      //dataAberturaPropostas = itemProcessosAdministrativos.formaContratacao?.dataAberturaEnvelope?:""
      dataFinalLances = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataFinalLances?:""
      
      if(codigoEnquadramentoJuridico == ""){
        suspender "Fundamento Legal não preenchido ou incompatível com os Enquadramentos Legais."
      }
      
      if(dataFinalLances == '1800-01-01T00:00'){
        suspender "Favor preencha o campo Data final lances nos campos adicionais do processo"
      }
      
      
      if(dataInicioPropostas == '1800-01-01T00:00'){
        suspender "Favor preencha o campo Data inicial na forma de contratação (O campo Data Inicial está dentro das opções de Recebimento dos envelopes)"
      }
      
      /*if(dataFinalPropostas == '1800-01-01T00:00'){
        suspender "Favor preencha o campo Data final na forma de contratação (O campo Data final está dentro das opções de Recebimento dos envelopes)"
      }

      
      if(dataAberturaPropostas == ""){
        suspender "Favor preencha o campo Data na forma de contratação (O campo Data está dentro das opções de Abertura dos envelopes)"
      }else{
        dataAberturaPropostas = dataAberturaPropostas.formatar("yyyy-MM-dd'T'HH:mm")
      }*/
      
      
      tipoJulgamento = retornoTipoLicitacao(itemProcessosAdministrativos.formaJulgamento.formaEspecial)
      tipoRealizacao = retornoTipoRealizacao(itemProcessosAdministrativos.formaContratacao.modalidade.modalidadeLegal)
      
      if(!tipoJulgamento){
        tipoJulgamento = retornoTipoLicitacao(itemProcessosAdministrativos.formaJulgamento.tipoLicitacao)
      }
      
      if((tipoJulgamento == 2) && (tipoRealizacao == 3)){
        suspender "Não há Pregão Presencial por Maior Preço"
      }
      
      // Busca por itens em lotes
      possuiLote = false
      lotes = []
      dadosLotes = fonteLotes.busca(ordenacao:"numeroLote",criterio: "processoAdministrativo.id = ${itemProcessosAdministrativos.id}",campos: "id, numeroLote, descricao, processoAdministrativo(formaContratacao(propostaEmpresaNaoSaoMpe, indicaPercentCotaReservada),justificativa), tipoParticipacao").each{ itemLotes ->
        
        possuiLote = true
        itensLote = []
        
        if(possuiLote && operacaoLote != 1){
          suspender "Se os itens do processo são separados por lote. Deve-se aplicar a disputa por valor global"
        }
        
        filtroItens = "id.processoAdministrativoLote.id = ${itemLotes.id}"
        
        dadosItens = fonteItens.busca(criterio: filtroItens,campos: "id(processoAdministrativoItem(configuracao(materialEspecificacao(descricaoCompleta)),percentual, numero, id, material(classificacao, tipoMaterial, unidadeMedida(simbolo), descricao, descricaoCompleta), total, quantidade), processoAdministrativoLote(numeroLote))").each{ itemItens ->
          
          qtdeTotal = 0
          
          qtdeTotal = itemItens.id.processoAdministrativoItem.quantidade
          
          idItem = itemItens.id.processoAdministrativoItem.id
          natureza = retornoNatureza(itemItens.id.processoAdministrativoItem.material.tipoMaterial)
          
          if(itemItens.id.processoAdministrativoItem.material.classificacao.toString() == "MEDICAMENTO"){
            natureza = 3
          }
          
          if(param.pTipoDescricao == 'ESPEC'){
            descricao = itemItens.id.processoAdministrativoItem.configuracao.materialEspecificacao.descricaoCompleta
          }else{
            descricao = itemItens.id.processoAdministrativoItem.material.descricaoCompleta + ' - ' + itemItens.id.processoAdministrativoItem.configuracao.materialEspecificacao.descricaoCompleta
          }
          
          itensLote << [
            numero: itemItens.id.processoAdministrativoItem.numero,
            numeroInterno: itemItens.id.processoAdministrativoItem.id,
            descricao: descricao,
            natureza: natureza,
            siglaUnidade: itemItens.id.processoAdministrativoItem.material.unidadeMedida.simbolo,
            valorReferencia: Numeros.arredonda((itemItens.id.processoAdministrativoItem.total/itemItens.id.processoAdministrativoItem.quantidade), casasDecimais.toInteger()),
            quantidadeTotal: qtdeTotal,
          ]
        }
        
        itensLote = itensLote.sort{a, b -> a.numero <=> b.numero}
        
        lotes << [
          numero: itemLotes.numeroLote,
          descricao: itemLotes.descricao,
          itens: itensLote
        ]
      }
      
      if(operacaoLote == 1 && !possuiLote){
        suspender "Se o tipo de julgamento for Global, deve existir no mínimo um lote cadastrado e vinculado aos itens!"
      }
      
      // situação quando não possui lote
      if(!possuiLote){
        itensLote = []
        fonteItens = Dados.compras.v1.processosAdministrativos.itens;
        
        filtroItens = "configuracao.processoAdministrativo.id = ${itemProcessosAdministrativos.id} and status != 'CANCELADO'"
        
        dadosItensLoteNull = fonteItens.busca(criterio: filtroItens,campos: "numero, quantidade, total, percentual, tipoParticipacao, configuracao(materialEspecificacao(descricaoCompleta), processoAdministrativo(justificativa)), material(tipoMaterial, descricao, descricaoCompleta, unidadeMedida(simbolo))").each{ itemItensLoteNull ->
          
          qtdeTotal = 0
          
          qtdeTotal = itemItensLoteNull.quantidade
          
          natureza = retornoNatureza(itemItensLoteNull.material.tipoMaterial)
          
          if(itemItensLoteNull.material.classificacao.toString() == "MEDICAMENTO"){
            natureza = 3
          }
          
          if(param.pTipoDescricao == 'ESPEC'){
            descricao = itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
          }else{
            descricao = itemItensLoteNull.material.descricaoCompleta + ' - ' + itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
          }
          
          lotes << [
            numero: itemItensLoteNull.numero,
            descricao:"LOTE",
            itens: [
              [
                numero: itemItensLoteNull.numero,
                numeroInterno: itemItensLoteNull.id,
                descricao: descricao,
                natureza: natureza,
                siglaUnidade: itemItensLoteNull.material.unidadeMedida.simbolo,
                valorReferencia: Numeros.arredonda((itemItensLoteNull.total/itemItensLoteNull.quantidade), casasDecimais.toInteger()),
                quantidadeTotal: qtdeTotal,
              ]
            ]
          ]
        }
        lotes = lotes.sort{a, b -> a.numero <=> b.numero}
      }
      
      apoio = [itemProcessosAdministrativos.camposAdicionais.integracao_PCP.equipeDeApoio.toString().replaceAll(/[^0-9]/, '')]
      
      if(apoio[0].size() < 5){
        apoio = []
      }
      
      //imprimir itensLote
      payLoad = [
        "id": itemProcessosAdministrativos.id.toString(),
        "objeto": itemProcessosAdministrativos.objeto,
        "tipoJulgamento": tipoJulgamento,
        "numeroProcessoInterno": itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio,
        "numeroProcesso": siglaModalidade + itemProcessosAdministrativos.formaContratacao.numeroSequencial,
        "anoProcesso": itemProcessosAdministrativos.formaContratacao.anoSequencial,
        "dataInicioPropostas": dataInicioPropostas,
        "dataFinalLances": itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataFinalLances?.formatar("yyyy-MM-dd'T'HH:mm:ss")?:"",
        "orcamentoSigiloso": itemProcessosAdministrativos.orcamentoSigiloso,
        "aceitaPropostaSuperior": aceitaPropostaSuperior.toBoolean(),
        "possuiTempoAleatorio": possuiTempoAleatorio.toBoolean(),
        "separarPorLotes": possuiLote,
        "operacaoLote": operacaoLote,
        "codigoEnquadramentoJuridico": codigoEnquadramentoJuridico,
        "casasDecimais": casasDecimais.toInteger(),
        "casasDecimaisQuantidade": casasDecimaisQuantidade.toInteger(),
        "lotes": lotes,
        "arquivos": param.pDesconsiderarAnexos.equals("S") ? [] : arquivos,
        //"operadorCompraDireta": itemProcessosAdministrativos.formaContratacao.membroComissao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
        "autoridadeCompetente": itemProcessosAdministrativos.formaContratacao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
        "equipeDeApoio": apoio,
      ]
      
      //imprimir JSON.escrever(payLoad)
      
      //ENVIO REGISTRO 
      logEnvio.escrever(JSON.escrever(payLoad))
      serv = Http.servico("https://apipcp.portaldecompraspublicas.com.br/comprador/${param.publicKey_pcp}/processo/dispensa")  // link para envios em produção
      //serv = Http.servico("https://apipcp.wcompras.com.br/comprador/${param.publicKey_pcp}/processo/dispensa") // link para ambiente de teste
      resposta = serv.POST(payLoad,Http.JSON)
      
      if(resposta.codigo() == 502){
        suspender "A comunicação com o Portal de Compras Públicas está apresentando instabilidades. Tente novamente mais tarde."
      }else if(resposta.codigo() == 413){
        suspender "O tamanho da requisição não foi suportada pelo Portal de Compras Públicas. Realize uma tentativa de envio marcando o parâmetro 'Desconsiderar exportação de anexos = Sim'."
      }
      
      conteudo = resposta.json()
      //imprimir "Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado motivo:${conteudo.message ?: conteudo.mensagem}"}"
      registroEnvio.escrever("Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado. Motivo: ${conteudo.message ?: conteudo.mensagem}"}")
      registroEnvio.novaLinha()
    }
    
  }//FIM IMPORTAÇÃO DISPENSA
  
  if(('CRED') in param.servico){ //EXPORTAÇÃO CREDENCIAMETNO
    
    filtroProcessosAdministrativos = "id in (${param.idProcesso.join(", ")}) and entidade.id = ${param.idEntidade}"
    
    campos = "id, observacao, orcamentoSigiloso, numeroProcesso, objeto, parametroExercicio(exercicio), formaJulgamento(tipoJulgamento, tipoLicitacao, formaEspecial), formaContratacao(numeroSequencial, anoSequencial, registroPreco, modalidade(modalidadeLegal), beneficiaMPELocais, dataInicioRecebimentoEnvelope, dataFinalRecebimentoEnvelope, dataAberturaEnvelope, propostaEmpresaNaoSaoMpe, mpeLocalPrioridadeSobreRegional, fundamentacaoLegal(lei, ano, artigo, inciso), responsavel(pessoa(cpfCnpj)), membroComissao(responsavel(pessoa(cpfCnpj)), atribuicao)), camposAdicionais(integracao_PCP(tipoIntervaloLance, valorIntervaloLance, casasDecimais, aceitaPropostaSuperior, possuiTempoAleatorio, dataFinalLances, aplicar147, equipeDeApoio, tratamentoFaseLance, dataLimiteImpugnacao, dataLimiteEsclarecimento, exigeGarantia))"
    
    dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos, campos: campos).each{ itemProcessosAdministrativos ->
      
      if(itemProcessosAdministrativos.formaContratacao.registroPreco){
        suspender "Processo caracteriza registro de preço, favor selecionar o serviço correto para o envio de Registro de Preços"
      }
      
      //siglaModalidade = getSiglaModalidade(itemProcessosAdministrativos.formaContratacao.modalidade.modalidadeLegal, itemProcessosAdministrativos.formaContratacao.registroPreco)
      
      casasDecimais = 2//itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.casasDecimais?.valor?:''
      casasDecimaisQuantidade = 2//itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.casasDecimais?.valor?:''
      
      if(casasDecimais == ''){
        suspender "O campo adicional 'Casas decimais' precisam estar preenchido no cadastro do Processo Administrativo. Favor revisar!"
      }
      
      codigoEnquadramentoJuridico = itemProcessosAdministrativos.formaContratacao.fundamentacaoLegal.lei != 0 ? getEnquadramento(itemProcessosAdministrativos.formaContratacao.fundamentacaoLegal) : ""
      dataInicioCredenciamento = itemProcessosAdministrativos.formaContratacao?.dataInicioRecebimentoEnvelope?.formatar("yyyy-MM-dd'T'HH:mm")?:""
      dataFimCredenciamento = itemProcessosAdministrativos.formaContratacao?.dataFinalRecebimentoEnvelope?.formatar("yyyy-MM-dd'T'HH:mm")?:""
      dataLimiteImpugnacao =  itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteImpugnacao?:""
      
      if(codigoEnquadramentoJuridico == ""){
        suspender "Fundamento Legal não preenchido ou incompatível com os Enquadramentos Legais."
      }
      
      if(dataInicioCredenciamento == '1800-01-01T00:00'){
        suspender "Favor preencha o campo Data inicial na forma de contratação (O campo Data Inicial está dentro das opções de Recebimento dos envelopes)"
      }
      
      if(dataFimCredenciamento == '1800-01-01T00:00'){
        suspender "Favor preencha o campo Data final na forma de contratação (O campo Data final está dentro das opções de Recebimento dos envelopes)"
      }
      
      apoio = [itemProcessosAdministrativos.camposAdicionais.integracao_PCP.equipeDeApoio.toString().replaceAll(/[^0-9]/, '')]
      
      if(apoio[0].size() < 5){
        apoio = []
      }
      
      // Busca por itens em lotes
      possuiLote = false
      lotes = []
      dadosLotes = fonteLotes.busca(ordenacao:"numeroLote",criterio: "processoAdministrativo.id = ${itemProcessosAdministrativos.id}",campos: "id, numeroLote, descricao, processoAdministrativo(formaContratacao(propostaEmpresaNaoSaoMpe, indicaPercentCotaReservada),justificativa), tipoParticipacao").each{ itemLotes ->
        
        possuiLote = true
        
        //Validar futuramente: Credenciamento do tipo Permanente não permite o julgamento por lotes.
        
        itensLote = []
        
        filtroItens = "id.processoAdministrativoLote.id = ${itemLotes.id}"
        
        dadosItens = fonteItens.busca(criterio: filtroItens,campos: "id(processoAdministrativoItem(configuracao(materialEspecificacao(descricaoCompleta)),percentual, numero, id, material(classificacao, tipoMaterial, unidadeMedida(simbolo), descricao, descricaoCompleta), total, quantidade), processoAdministrativoLote(numeroLote))").each{ itemItens ->
          
          qtdeTotal = 0
          
          qtdeTotal = itemItens.id.processoAdministrativoItem.quantidade
          
          idItem = itemItens.id.processoAdministrativoItem.id
          natureza = retornoNatureza(itemItens.id.processoAdministrativoItem.material.tipoMaterial)
          
          if(itemItens.id.processoAdministrativoItem.material.classificacao.toString() == "MEDICAMENTO"){
            natureza = 3
          }
          
          if(param.pTipoDescricao == 'ESPEC'){
            descricao = itemItens.id.processoAdministrativoItem.configuracao.materialEspecificacao.descricaoCompleta
          }else{
            descricao = itemItens.id.processoAdministrativoItem.material.descricaoCompleta + ' - ' + itemItens.id.processoAdministrativoItem.configuracao.materialEspecificacao.descricaoCompleta
          }
          
          itensLote << [
            descricao: descricao, 
            numero: itemItens.id.processoAdministrativoItem.numero,
            numeroInterno: itemItens.id.processoAdministrativoItem.id,
            siglaUnidade: itemItens.id.processoAdministrativoItem.material.unidadeMedida.simbolo,
            natureza: natureza,
            valorReferencia: Numeros.arredonda((itemItens.id.processoAdministrativoItem.total/itemItens.id.processoAdministrativoItem.quantidade), casasDecimais.toInteger()),
            quantidadeTotal: qtdeTotal,
          ]
        }
        
        itensLote = itensLote.sort{a, b -> a.numero <=> b.numero}
        
        lotes << [
          numero: itemLotes.numeroLote,
          descricao: itemLotes.descricao,
          itens: itensLote
        ]
        
        
        //Payload com lotes
        payLoad = [
          "id": itemProcessosAdministrativos.id.toString(),
          "objeto": itemProcessosAdministrativos.objeto,
          "tipoCredenciamento": 2,
          "numeroProcessoInterno": itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio,
          "numeroProcesso": itemProcessosAdministrativos.formaContratacao.numeroSequencial,
          "anoProcesso": itemProcessosAdministrativos.formaContratacao.anoSequencial,
          "dataInicioCredenciamento": dataInicioCredenciamento,
          "dataFimCredenciamento": dataFimCredenciamento,
          "casasDecimais": casasDecimais.toInteger(),
          "casasDecimaisQuantidade": casasDecimaisQuantidade.toInteger(),
          "codigoEnquadramentoJuridico": codigoEnquadramentoJuridico,
          "orcamentoSigiloso": itemProcessosAdministrativos.orcamentoSigiloso,
          "separarPorLotes": possuiLote,
          "responsavel": itemProcessosAdministrativos.formaContratacao.membroComissao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
          "autoridadeCompetente": itemProcessosAdministrativos.formaContratacao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
          "lotes": lotes,
          "equipeDeApoio": apoio,
        ]
        
      }
      
      // situação quando não possui lote
      if(!possuiLote){
        itensLote = []
        fonteItens = Dados.compras.v1.processosAdministrativos.itens;
        
        filtroItens = "configuracao.processoAdministrativo.id = ${itemProcessosAdministrativos.id} and status != 'CANCELADO'"
        
        dadosItensLoteNull = fonteItens.busca(criterio: filtroItens,campos: "numero, quantidade, total, percentual, tipoParticipacao, configuracao(materialEspecificacao(descricaoCompleta), processoAdministrativo(justificativa)), material(tipoMaterial, descricao, descricaoCompleta, unidadeMedida(simbolo))").each{ itemItensLoteNull ->
          
          qtdeTotal = 0
          
          qtdeTotal = itemItensLoteNull.quantidade
          
          natureza = retornoNatureza(itemItensLoteNull.material.tipoMaterial)
          
          if(itemItensLoteNull.material.classificacao.toString() == "MEDICAMENTO"){
            natureza = 3
          }
          
          if(param.pTipoDescricao == 'ESPEC'){
            descricao = itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
          }else{
            descricao = itemItensLoteNull.material.descricaoCompleta + ' - ' + itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
          }
          
          itensLote << [
            descricao: descricao,
            numero: itemItensLoteNull.numero,
            numeroInterno: itemItensLoteNull.id,
            siglaUnidade: itemItensLoteNull.material.unidadeMedida.simbolo,
            natureza: natureza,
            valorReferencia: Numeros.arredonda((itemItensLoteNull.total/itemItensLoteNull.quantidade), casasDecimais.toInteger()),
            quantidadeTotal: qtdeTotal,
          ]
        }
        
        itensLote = itensLote.sort{a, b -> a.numero <=> b.numero}

        //Payload sem lotes
        
        payLoad = [
          "id": itemProcessosAdministrativos.id.toString(),
          "objeto": itemProcessosAdministrativos.objeto,
          "tipoCredenciamento": 2,
          "numeroProcessoInterno": itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio,
          "numeroProcesso": itemProcessosAdministrativos.formaContratacao.numeroSequencial,
          "anoProcesso": itemProcessosAdministrativos.formaContratacao.anoSequencial,
          "dataInicioCredenciamento": dataInicioCredenciamento,
          "dataFimCredenciamento": dataFimCredenciamento,
          "casasDecimais": casasDecimais.toInteger(),
          "casasDecimaisQuantidade": casasDecimaisQuantidade.toInteger(),
          "codigoEnquadramentoJuridico": codigoEnquadramentoJuridico,
          "orcamentoSigiloso": itemProcessosAdministrativos.orcamentoSigiloso,
          "separarPorLotes": possuiLote,
          "responsavel": itemProcessosAdministrativos.formaContratacao.membroComissao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
          "autoridadeCompetente": itemProcessosAdministrativos.formaContratacao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
          "itens": itensLote,
          "equipeDeApoio": apoio,
        ]

      }
 
      //imprimir JSON.escrever(payLoad)
      
      //ENVIO REGISTRO 
      logEnvio.escrever(JSON.escrever(payLoad))
      serv = Http.servico("https://apipcp.portaldecompraspublicas.com.br/comprador/${param.publicKey_pcp}/processo/credenciamento")  // link para envios em produção
      //serv = Http.servico("https://apipcp.wcompras.com.br/comprador/${param.publicKey_pcp}/processo/credenciamento") // link para ambiente de teste
      resposta = serv.POST(payLoad,Http.JSON)
      
      if(resposta.codigo() == 502){
        suspender 'A comunicação com o Portal de Compras Públicas está apresentando instabilidades. Tente novamente mais tarde.'
      }
      
      conteudo = resposta.json()
      //imprimir "Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado motivo:${conteudo.message ?: conteudo.mensagem}"}"
      registroEnvio.escrever("Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado. Motivo: ${conteudo.message ?: conteudo.mensagem}"}")
      registroEnvio.novaLinha()
    }
    
  }//FIM IMPORTAÇÃO CREDENCIAMENTO
  
  if(('RDC') in param.servico){ //EXPORTAÇÃO RDC
    
    filtroProcessosAdministrativos = "id in (${param.idProcesso.join(", ")}) and entidade.id = ${param.idEntidade}"
    
    campos = "id, observacao, orcamentoSigiloso, numeroProcesso, objeto, parametroExercicio(exercicio), formaJulgamento(tipoJulgamento, tipoLicitacao, formaEspecial), formaContratacao(numeroSequencial, anoSequencial, registroPreco, modalidade(modalidadeLegal), beneficiaMPELocais, dataInicioRecebimentoEnvelope, dataFinalRecebimentoEnvelope, dataAberturaEnvelope, propostaEmpresaNaoSaoMpe, mpeLocalPrioridadeSobreRegional, fundamentacaoLegal(lei), responsavel(pessoa(cpfCnpj)), membroComissao(responsavel(pessoa(cpfCnpj)), atribuicao)), camposAdicionais(integracao_PCP(tipoIntervaloLance, valorIntervaloLance, casasDecimais, aplicar147, equipeDeApoio, tratamentoFaseLance, dataLimiteImpugnacao, dataLimiteEsclarecimento, exigeGarantia, permiteCadastroReserva))"
    
    dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos, campos: campos).each{ itemProcessosAdministrativos ->
      
      if(itemProcessosAdministrativos.formaContratacao.registroPreco){
        suspender "Processo caracteriza registro de preço, favor selecionar o serviço correto para o envio de Registro de Preços"
      }
      
      siglaModalidade = getSiglaModalidade(itemProcessosAdministrativos.formaContratacao.modalidade.modalidadeLegal, itemProcessosAdministrativos.formaContratacao.registroPreco)
      
      // Busca arquivos do processo
      arquivos = []
      aplicar147 = itemProcessosAdministrativos?.camposAdicionais?.integracao_PCP?.aplicar147?.valor.toBoolean()?:false
      beneficioLocal = itemProcessosAdministrativos.formaContratacao.mpeLocalPrioridadeSobreRegional
      exigeGarantia = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.exigeGarantia?.valor.toBoolean()?:false
      permiteCadastroReserva = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.permiteCadastroReserva?.valor.toBoolean()?:false
      operacaoLote = retornoSepararPorLotes(itemProcessosAdministrativos.formaJulgamento.tipoJulgamento)
      
      tratamentoFaseLance = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.tratamentoFaseLance?.valor?:''
      
      if(tratamentoFaseLance == ''){
        suspender "O campo adicional 'Fase Lance' no cadastro do Processo Administrativo não está preenchido, favor revisar!"
      }
      
      // SÓ É RECEBIDO SE tratamentoFaseLance === 1
      tipoIntervaloLance = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.tipoIntervaloLance?.valor?:''
      valorIntervaloLance = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.valorIntervaloLance?:''
      casasDecimais = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.casasDecimais?.valor?:''
      casasDecimaisQuantidade = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.casasDecimais?.valor?:''
      
      if(tipoIntervaloLance == '' || valorIntervaloLance == '' || casasDecimais == ''){
        suspender "Os campos adicionais 'Intervalo de valor do lance', 'Diferença mínima entre lances' e 'Casas decimais' precisam estar preenchidos no cadastro do Processo Administrativo. Favor revisar!"
      }
      
      dadosAnexos = fonteAnexos.busca(criterio: "processoAdministrativo.id = ${itemProcessosAdministrativos.id}", campos: " urlAnexo, processoAdministrativoTexto(tipoTexto(classificacao, descricao), titulo), anexo(extensaoType)").each{ itemAnexos ->
        arquivos << [
          tipo: (itemAnexos.processoAdministrativoTexto.tipoTexto.classificacao.equals("OUTROS") && itemAnexos.processoAdministrativoTexto.tipoTexto.descricao.toUpperCase() =~ /\bCRN\b|\bCRONOGRAMA\b/) ? "CRN" : "EDI",
          extensao: itemAnexos.anexo.extensaoType, 
          nome: itemAnexos.processoAdministrativoTexto.titulo,
          conteudo: BaseCodec.padrao64().codifica(Http.servico(itemAnexos.urlAnexo).GET().arquivo()).texto()
        ]
      }
      
      dataInicioPropostas = itemProcessosAdministrativos.formaContratacao?.dataInicioRecebimentoEnvelope?.formatar("yyyy-MM-dd'T'HH:mm")?:""
      dataFinalPropostas = itemProcessosAdministrativos.formaContratacao?.dataFinalRecebimentoEnvelope?.formatar("yyyy-MM-dd'T'HH:mm")?:""
      dataLimiteImpugnacao =  itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteImpugnacao?:""
      dataAberturaPropostas = itemProcessosAdministrativos.formaContratacao?.dataAberturaEnvelope?:""
      
      if(dataInicioPropostas == '1800-01-01T00:00'){
        suspender "Favor preencha o campo Data inicial na forma de contratação (O campo Data Inicial está dentro das opções de Recebimento dos envelopes)"
      }
      
      if(dataFinalPropostas == '1800-01-01T00:00'){
        suspender "Favor preencha o campo Data final na forma de contratação (O campo Data final está dentro das opções de Recebimento dos envelopes)"
      }
      
      if(dataLimiteImpugnacao == ""){
        suspender "Favor preencha o campo Data limite impugnações nos campos adicionais do processo"
      }else{
        dataLimiteImpugnacao = dataLimiteImpugnacao.formatar("yyyy-MM-dd'T'HH:mm:ss")
      }
      
      if(dataAberturaPropostas == ""){
        suspender "Favor preencha o campo Data na forma de contratação (O campo Data está dentro das opções de Abertura dos envelopes)"
      }else{
        dataAberturaPropostas = dataAberturaPropostas.formatar("yyyy-MM-dd'T'HH:mm")
      }
      
      tipoJulgamento = retornoTipoLicitacao(itemProcessosAdministrativos.formaJulgamento.formaEspecial)
      exclusivoMPE = false
      cotaReservada = false
      
      if(!tipoJulgamento){
        tipoJulgamento = retornoTipoLicitacao(itemProcessosAdministrativos.formaJulgamento.tipoLicitacao)
      }
      
      if(itemProcessosAdministrativos.formaContratacao.propostaEmpresaNaoSaoMpe == 'DESCONSIDERAR_TODAS'){
        exclusivoMPE = true
      }
      
      if(aplicar147 && exclusivoMPE){
        suspender "Se a LC 147 for aplicável ao processo. O campo exclusivoMPE deve ser false!"
      }
      
      // Busca por itens em lotes
      possuiLote = false
      lotes = []
      dadosLotes = fonteLotes.busca(ordenacao:"numeroLote",criterio: "processoAdministrativo.id = ${itemProcessosAdministrativos.id}",campos: "id, numeroLote, descricao, processoAdministrativo(formaContratacao(propostaEmpresaNaoSaoMpe, indicaPercentCotaReservada),justificativa), tipoParticipacao").each{ itemLotes ->
        
        possuiLote = true
        itensLote = []
        
        if(itemLotes.tipoParticipacao.toString() == "EXCLUSIVA_MPES"){
          exclusivoMPELote = true
        }else{
          exclusivoMPELote = false
        }
        if(itemLotes.tipoParticipacao.toString() == "RESERVADA_MPES"){
          cotaReservada = true
        }else{
          cotaReservada = false
        }
        
        justificativa = itemLotes.processoAdministrativo.justificativa
        
        if(exclusivoMPELote && cotaReservada){
          suspender "Se os itens do lote serão disputados exclusivamente por MPEs. O campo cotaReservada deve ser false!"
        }
        
        if(cotaReservada && exclusivoMPELote){
          suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. O campo exclusivoMPELote deve ser false!"
        }
        
        if(cotaReservada && !aplicar147){
          suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. A LC 147 deve ser aplicável ao processo!"
        }
        
        if(cotaReservada && !justificativa){
          suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote, o campo Justificativa do processo deve estar preenchido!"
        }
        
        filtroItens = "id.processoAdministrativoLote.id = ${itemLotes.id}"
        
        dadosItens = fonteItens.busca(criterio: filtroItens,campos: "id(processoAdministrativoItem(configuracao(materialEspecificacao(descricaoCompleta)),percentual, numero, id, material(classificacao, tipoMaterial, unidadeMedida(simbolo), descricao, descricaoCompleta), total, quantidade), processoAdministrativoLote(numeroLote))").each{ itemItens ->
          
          qtdeTotal = 0
          quantidadeCota = 0
          
          if(cotaReservada && itemItens.id.processoAdministrativoItem.percentual < 100){
            qtdeTotal = (100 * itemItens.id.processoAdministrativoItem.quantidade)/itemItens.id.processoAdministrativoItem.percentual
            quantidadeCota = itemItens.id.processoAdministrativoItem.quantidade
            //para haver quantidade de cota cotaReservada e aplicar147 deverão ser true
          }else{
            qtdeTotal = itemItens.id.processoAdministrativoItem.quantidade
          }
          
          idItem = itemItens.id.processoAdministrativoItem.id
          natureza = retornoNatureza(itemItens.id.processoAdministrativoItem.material.tipoMaterial)
          
          if(itemItens.id.processoAdministrativoItem.material.classificacao.toString() == "MEDICAMENTO"){
            natureza = 3
          }
          
          if(param.pTipoDescricao == 'ESPEC'){
            descricao = itemItens.id.processoAdministrativoItem.configuracao.materialEspecificacao.descricaoCompleta
          }else{
            descricao = itemItens.id.processoAdministrativoItem.material.descricaoCompleta + ' - ' + itemItens.id.processoAdministrativoItem.configuracao.materialEspecificacao.descricaoCompleta
          }
          
          itensLote << [
            numero: itemItens.id.processoAdministrativoItem.numero,
            numeroInterno: itemItens.id.processoAdministrativoItem.id,
            descricao: descricao,
            natureza: natureza,
            siglaUnidade: itemItens.id.processoAdministrativoItem.material.unidadeMedida.simbolo,
            valorReferencia: Numeros.arredonda((itemItens.id.processoAdministrativoItem.total/itemItens.id.processoAdministrativoItem.quantidade), casasDecimais.toInteger()),
            quantidadeTotal: qtdeTotal,
            quantidadeCota: quantidadeCota,
            tipoJulgamento: tipoJulgamento
          ]
        }
        
        itensLote = itensLote.sort{a, b -> a.numero <=> b.numero}
        
        lotes << [
          numero: itemLotes.numeroLote,
          descricao: itemLotes.descricao,
          exclusivoMPE: exclusivoMPELote,
          cotaReservada: cotaReservada,
          justificativa: justificativa,
          itens: itensLote
        ]
      }
      
      if(operacaoLote == 1 && !possuiLote){
        suspender "Se o tipo de julgamento for Global, deve existir no mínimo um lote cadastrado e vinculado aos itens!"
      }
      
      // situação quando não possui lote
      if(!possuiLote){
        itensLote = []
        fonteItens = Dados.compras.v1.processosAdministrativos.itens;
        
        filtroItens = "configuracao.processoAdministrativo.id = ${itemProcessosAdministrativos.id} and status != 'CANCELADO'"
        
        dadosItensLoteNull = fonteItens.busca(criterio: filtroItens,campos: "numero, quantidade, total, percentual, tipoParticipacao, configuracao(materialEspecificacao(descricaoCompleta), processoAdministrativo(justificativa)), material(tipoMaterial, descricao, descricaoCompleta, unidadeMedida(simbolo))").each{ itemItensLoteNull ->
          
          qtdeTotal = 0
          quantidadeCota = 0
          
          if(itemItensLoteNull.tipoParticipacao.toString() == "EXCLUSIVA_MPES"){
            exclusivoMPELote = true
          }else{
            exclusivoMPELote = false
          }
          
          if(itemItensLoteNull.tipoParticipacao.toString() == "RESERVADA_MPES"){
            cotaReservada = true
          }else{
            cotaReservada = false
          }
          
          if(cotaReservada && itemItensLoteNull.percentual < 100){
            qtdeTotal = (100 * itemItensLoteNull.quantidade)/itemItensLoteNull.percentual
            quantidadeCota = itemItensLoteNull.quantidade
            //para haver quantidade de cota cotaReservada e aplicar147 deverão ser true
          }else{
            qtdeTotal = itemItensLoteNull.quantidade
          }
          
          justificativa = itemItensLoteNull.configuracao.processoAdministrativo.justificativa
          
          if(exclusivoMPELote && cotaReservada){
            suspender "Se os itens do lote serão disputados exclusivamente por MPEs. O campo cotaReservada deve ser false!"
          }
          
          if(cotaReservada && exclusivoMPELote){
            suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. O campo exclusivoMPELote deve ser false!"
          }
          
          if(cotaReservada && !aplicar147){
            suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. A LC 147 deve ser aplicável ao processo!"
          }
          
          if(cotaReservada && !justificativa){
            suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote, o campo Justificativa do processo deve estar preenchido!"
          }
          
          natureza = retornoNatureza(itemItensLoteNull.material.tipoMaterial)
          
          if(itemItensLoteNull.material.classificacao.toString() == "MEDICAMENTO"){
            natureza = 3
          }
          
          if(param.pTipoDescricao == 'ESPEC'){
            descricao = itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
          }else{
            descricao = itemItensLoteNull.material.descricaoCompleta + ' - ' + itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
          }
          
          lotes << [
            numero: itemItensLoteNull.numero,
            descricao:"LOTE",
            exclusivoMPE:exclusivoMPELote,
            cotaReservada: cotaReservada,
            justificativa: justificativa,
            itens: [
              [
                numero: itemItensLoteNull.numero,
                numeroInterno: itemItensLoteNull.id,
                descricao: descricao,
                natureza: natureza,
                siglaUnidade: itemItensLoteNull.material.unidadeMedida.simbolo,
                valorReferencia: Numeros.arredonda((itemItensLoteNull.total/itemItensLoteNull.quantidade), casasDecimais.toInteger()),
                quantidadeTotal: qtdeTotal,
                quantidadeCota: quantidadeCota,
                tipoJulgamento: tipoJulgamento
              ]
            ]
          ]
        }
        lotes = lotes.sort{a, b -> a.numero <=> b.numero}
      }
      
      
      apoio = [itemProcessosAdministrativos.camposAdicionais.integracao_PCP.equipeDeApoio.toString().replaceAll(/[^0-9]/, '')]
      
      if(apoio[0].size() < 5){
        apoio = []
      }
      
      
      //imprimir itensLote
      payLoad = [
        "id": itemProcessosAdministrativos.id.toString(),
        "objeto": itemProcessosAdministrativos.objeto,
        "numeroProcessoInterno": itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio,
        "numeroProcesso": siglaModalidade + itemProcessosAdministrativos.formaContratacao.numeroSequencial,
        "anoProcesso": itemProcessosAdministrativos.formaContratacao.anoSequencial,
        "dataInicioPropostas": dataInicioPropostas,
        "dataFinalPropostas": dataFinalPropostas,
        "dataLimiteImpugnacao": itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteImpugnacao?.formatar("yyyy-MM-dd'T'HH:mm:ss")?:"",
        "dataAberturaPropostas": itemProcessosAdministrativos.formaContratacao.dataAberturaEnvelope.formatar("yyyy-MM-dd'T'HH:mm:ss")?:"",
        "dataLimiteEsclarecimento": itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteEsclarecimento?.formatar("yyyy-MM-dd'T'HH:mm:ss")?:"",
        "orcamentoSigiloso": itemProcessosAdministrativos.orcamentoSigiloso,
        "exclusivoMPE": exclusivoMPE,
        "aplicar147": aplicar147.toBoolean(),
        "beneficioLocal": itemProcessosAdministrativos.formaContratacao.mpeLocalPrioridadeSobreRegional,
        "exigeGarantia": exigeGarantia.toBoolean(),
        "permiteCadastroReserva": permiteCadastroReserva.toBoolean(),
        "casasDecimais": casasDecimais.toInteger(),
        "casasDecimaisQuantidade": casasDecimaisQuantidade.toInteger(),
        "tratamentoFaseLance": tratamentoFaseLance.toInteger(),
        "tipoIntervaloLance": tipoIntervaloLance.toInteger(),
        "valorIntervaloLance": valorIntervaloLance,
        "separarPorLotes": possuiLote,
        "operacaoLote": operacaoLote,
        "lotes": lotes,
        "arquivos": param.pDesconsiderarAnexos.equals("S") ? [] : arquivos,
        "pregoeiro": itemProcessosAdministrativos.formaContratacao.membroComissao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
        "autoridadeCompetente": itemProcessosAdministrativos.formaContratacao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
        "equipeDeApoio": apoio,
      ]
      
      //imprimir JSON.escrever(payLoad)
      
      //ENVIO REGISTRO 
      logEnvio.escrever(JSON.escrever(payLoad))
      serv = Http.servico("https://apipcp.portaldecompraspublicas.com.br/comprador/${param.publicKey_pcp}/processo/rdc")  // link para envios em produção
      //serv = Http.servico("https://apipcp.wcompras.com.br/comprador/${param.publicKey_pcp}/processo/rdc") // link para ambiente de teste
      resposta = serv.POST(payLoad,Http.JSON)
      
      if(resposta.codigo() == 502){
        suspender "A comunicação com o Portal de Compras Públicas está apresentando instabilidades. Tente novamente mais tarde."
      }else if(resposta.codigo() == 413){
        suspender "O tamanho da requisição não foi suportada pelo Portal de Compras Públicas. Realize uma tentativa de envio marcando o parâmetro 'Desconsiderar exportação de anexos = Sim'."
      }
      
      conteudo = resposta.json()
      //imprimir "Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado motivo:${conteudo.message ?: conteudo.mensagem}"}"
      registroEnvio.escrever("Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado. Motivo: ${conteudo.message ?: conteudo.mensagem}"}")
      registroEnvio.novaLinha()
    }
  }//FIM EXPORTAÇÃO RDC
  
  
  if(('LEI') in param.servico){ //EXPORTAÇÃO LEILÃO
    
    filtroProcessosAdministrativos = "id in (${param.idProcesso.join(", ")}) and entidade.id = ${param.idEntidade}"
    
    campos = "id, observacao, orcamentoSigiloso, numeroProcesso, objeto, parametroExercicio(exercicio), formaJulgamento(tipoJulgamento, tipoLicitacao, formaEspecial), formaContratacao(numeroSequencial, anoSequencial, registroPreco, modalidade(modalidadeLegal), beneficiaMPELocais, dataInicioRecebimentoEnvelope, dataFinalRecebimentoEnvelope, dataAberturaEnvelope, propostaEmpresaNaoSaoMpe, mpeLocalPrioridadeSobreRegional, fundamentacaoLegal(lei), responsavel(pessoa(cpfCnpj)), membroComissao(responsavel(pessoa(cpfCnpj)), atribuicao)), camposAdicionais(integracao_PCP(tipoIntervaloLance, valorIntervaloLance, casasDecimais, aplicar147, equipeDeApoio, tratamentoFaseLance, dataLimiteImpugnacao, dataLimiteEsclarecimento, exigeGarantia))"
    
    dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos, campos: campos).each{ itemProcessosAdministrativos ->
      
      if(itemProcessosAdministrativos.formaContratacao.registroPreco){
        suspender "Processo caracteriza registro de preço, favor selecionar o serviço correto para o envio de Registro de Preços"
      }
      
      siglaModalidade = getSiglaModalidade(itemProcessosAdministrativos.formaContratacao.modalidade.modalidadeLegal, itemProcessosAdministrativos.formaContratacao.registroPreco)
      
      // Busca arquivos do processo
      arquivos = []
      aplicar147 = itemProcessosAdministrativos?.camposAdicionais?.integracao_PCP?.aplicar147?.valor.toBoolean()?:false
      beneficioLocal = itemProcessosAdministrativos.formaContratacao.mpeLocalPrioridadeSobreRegional
      exigeGarantia = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.exigeGarantia?.valor.toBoolean()?:false
      
      tratamentoFaseLance = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.tratamentoFaseLance?.valor?:''
      
      if(tratamentoFaseLance == ''){
        suspender "O campo adicional 'Fase Lance' no cadastro do Processo Administrativo não está preenchido, favor revisar!"
      }
      
      // SÓ É RECEBIDO SE tratamentoFaseLance === 1
      tipoIntervaloLance = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.tipoIntervaloLance?.valor?:''
      valorIntervaloLance = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.valorIntervaloLance?:''
      casasDecimais = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.casasDecimais?.valor?:''
      casasDecimaisQuantidade = itemProcessosAdministrativos.camposAdicionais.integracao_PCP?.casasDecimais?.valor?:''
      
      if(tipoIntervaloLance == '' || valorIntervaloLance == '' || casasDecimais == ''){
        suspender "Os campos adicionais 'Intervalo de valor do lance', 'Diferença mínima entre lances' e 'Casas decimais' precisam estar preenchidos no cadastro do Processo Administrativo. Favor revisar!"
      }
      
      dadosAnexos = fonteAnexos.busca(criterio: "processoAdministrativo.id = ${itemProcessosAdministrativos.id}", campos: " urlAnexo, processoAdministrativoTexto(tipoTexto(classificacao, descricao), titulo), anexo(extensaoType)").each{ itemAnexos ->
        arquivos << [
          tipo: (itemAnexos.processoAdministrativoTexto.tipoTexto.classificacao.equals("OUTROS") && itemAnexos.processoAdministrativoTexto.tipoTexto.descricao.toUpperCase() =~ /\bCRN\b|\bCRONOGRAMA\b/) ? "CRN" : "EDI",
          extensao: itemAnexos.anexo.extensaoType, 
          nome: itemAnexos.processoAdministrativoTexto.titulo,
          conteudo: BaseCodec.padrao64().codifica(Http.servico(itemAnexos.urlAnexo).GET().arquivo()).texto()
        ]
      }
      
      dataInicioPropostas = itemProcessosAdministrativos.formaContratacao?.dataInicioRecebimentoEnvelope?.formatar("yyyy-MM-dd'T'HH:mm")?:""
      dataFinalPropostas = itemProcessosAdministrativos.formaContratacao?.dataFinalRecebimentoEnvelope?.formatar("yyyy-MM-dd'T'HH:mm")?:""
      dataLimiteImpugnacao =  itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteImpugnacao?:""
      dataAberturaPropostas = itemProcessosAdministrativos.formaContratacao?.dataAberturaEnvelope?:""
      
      if(dataInicioPropostas == '1800-01-01T00:00'){
        suspender "Favor preencha o campo Data inicial na forma de contratação (O campo Data Inicial está dentro das opções de Recebimento dos envelopes)"
      }
      
      if(dataFinalPropostas == '1800-01-01T00:00'){
        suspender "Favor preencha o campo Data final na forma de contratação (O campo Data final está dentro das opções de Recebimento dos envelopes)"
      }
      
      if(dataLimiteImpugnacao == ""){
        suspender "Favor preencha o campo Data limite impugnações nos campos adicionais do processo"
      }else{
        dataLimiteImpugnacao = dataLimiteImpugnacao.formatar("yyyy-MM-dd'T'HH:mm:ss")
      }
      
      if(dataAberturaPropostas == ""){
        suspender "Favor preencha o campo Data na forma de contratação (O campo Data está dentro das opções de Abertura dos envelopes)"
      }else{
        dataAberturaPropostas = dataAberturaPropostas.formatar("yyyy-MM-dd'T'HH:mm")
      }
      
      lotes = []
      itens = []
      
      itensLote = []
      fonteItens = Dados.compras.v1.processosAdministrativos.itens;
      
      filtroItens = "configuracao.processoAdministrativo.id = ${itemProcessosAdministrativos.id} and status != 'CANCELADO'"
      
      dadosItensLoteNull = fonteItens.busca(criterio: filtroItens,campos: "numero, quantidade, total, percentual, tipoParticipacao, configuracao(materialEspecificacao(descricaoCompleta), processoAdministrativo(justificativa)), material(codigoMaterial, tipoMaterial, descricao, descricaoCompleta, unidadeMedida(simbolo))").each{ itemItensLoteNull ->
        
        qtdeTotal = 0
        quantidadeCota = 0
        
        qtdeTotal = itemItensLoteNull.quantidade
        
        if(itemItensLoteNull.tipoParticipacao.toString() == "EXCLUSIVA_MPES"){
          exclusivoMPELote = true
        }else{
          exclusivoMPELote = false
        }
        
        if(itemItensLoteNull.tipoParticipacao.toString() == "RESERVADA_MPES"){
          cotaReservada = true
        }else{
          cotaReservada = false
        }
        
        justificativa = itemItensLoteNull.configuracao.processoAdministrativo.justificativa
        
        if(exclusivoMPELote && cotaReservada){
          suspender "Se os itens do lote serão disputados exclusivamente por MPEs. O campo cotaReservada deve ser false!"
        }
        
        if(cotaReservada && exclusivoMPELote){
          suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. O campo exclusivoMPELote deve ser false!"
        }
        
        if(cotaReservada && !aplicar147){
          suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote. A LC 147 deve ser aplicável ao processo!"
        }
        
        if(cotaReservada && !justificativa){
          suspender "Se haverá cotas reservadas a disputa por MPEs nos itens do lote, o campo Justificativa do processo deve estar preenchido!"
        }
        
        natureza = retornoNatureza(itemItensLoteNull.material.tipoMaterial)
        
        if(itemItensLoteNull.material.classificacao.toString() == "MEDICAMENTO"){
          natureza = 3
        }
        
        if(param.pTipoDescricao == 'ESPEC'){
          descricao = itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
        }else{
          descricao = itemItensLoteNull.material.descricaoCompleta + ' - ' + itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
        }
        
        itens << [
          numero: itemItensLoteNull.numero,
          numeroInterno: itemItensLoteNull.id,
          descricao: descricao,
          natureza: natureza,
          siglaUnidade: itemItensLoteNull.material.unidadeMedida.simbolo,
          valorReferencia: Numeros.arredonda((itemItensLoteNull.total/itemItensLoteNull.quantidade), casasDecimais.toInteger()),
          quantidadeTotal: qtdeTotal,
          patrimonio: itemItensLoteNull.material.codigoMaterial
          //quantidadeCota: quantidadeCota
        ]  
      }
      
      apoio = [itemProcessosAdministrativos.camposAdicionais.integracao_PCP.equipeDeApoio.toString().replaceAll(/[^0-9]/, '')]
      
      if(apoio[0].size() < 5){
        apoio = []
      }
      
      itens = itens.sort{a, b -> a.numero <=> b.numero}
      
      //imprimir itensLote
      payLoad = [
        "id": itemProcessosAdministrativos.id.toString(),
        "objeto": itemProcessosAdministrativos.objeto,
        "numeroProcessoInterno": itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio,
        "numeroProcesso": siglaModalidade + itemProcessosAdministrativos.formaContratacao.numeroSequencial,
        "anoProcesso": itemProcessosAdministrativos.formaContratacao.anoSequencial,
        "dataInicioPropostas": dataInicioPropostas,
        "dataFinalPropostas": dataFinalPropostas,
        "dataLimiteImpugnacao": itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.dataLimiteImpugnacao?.formatar("yyyy-MM-dd'T'HH:mm:ss")?:"",
        "dataAberturaPropostas": itemProcessosAdministrativos.formaContratacao.dataAberturaEnvelope.formatar("yyyy-MM-dd'T'HH:mm:ss")?:"",
        "casasDecimais": casasDecimais.toInteger(),
        "casasDecimaisQuantidade": casasDecimaisQuantidade.toInteger(),
        "tratamentoFaseLance": tratamentoFaseLance.toInteger(),
        "tipoIntervaloLance": tipoIntervaloLance.toInteger(),
        "valorIntervaloLance": valorIntervaloLance,
        "itens": itens,
        "arquivos": param.pDesconsiderarAnexos.equals("S") ? [] : arquivos,
        "leiloeiro": itemProcessosAdministrativos.formaContratacao.membroComissao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
        "autoridadeCompetente": itemProcessosAdministrativos.formaContratacao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
        "equipeDeApoio": apoio,
      ]
      
      //imprimir JSON.escrever(payLoad)
      
      //ENVIO REGISTRO 
      logEnvio.escrever(JSON.escrever(payLoad))
      serv = Http.servico("https://apipcp.portaldecompraspublicas.com.br/comprador/${param.publicKey_pcp}/processo/leilaoEletronico")  // link para envios em produção
      //serv = Http.servico("https://apipcp.wcompras.com.br/comprador/${param.publicKey_pcp}/processo/leilaoEletronico") // link para ambiente de teste
      resposta = serv.POST(payLoad,Http.JSON)
      
      if(resposta.codigo() == 502){
        suspender "A comunicação com o Portal de Compras Públicas está apresentando instabilidades. Tente novamente mais tarde."
      }else if(resposta.codigo() == 413){
        suspender "O tamanho da requisição não foi suportada pelo Portal de Compras Públicas. Realize uma tentativa de envio marcando o parâmetro 'Desconsiderar exportação de anexos = Sim'."
      }
      
      conteudo = resposta.json()
      //imprimir "Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado motivo:${conteudo.message ?: conteudo.mensagem}"}"
      registroEnvio.escrever("Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado. Motivo: ${conteudo.message ?: conteudo.mensagem}"}")
      registroEnvio.novaLinha()
    }
  }//FIM EXPORTAÇÃO LEILÃO
  
  
  if(('INEX') in param.servico){ //EXPORTAÇÃO DE INEXIGIBILIDADE
    
    filtroProcessosAdministrativos = "id in (${param.idProcesso.join(", ")}) and entidade.id = ${param.idEntidade}"
    
    campos = "id, observacao, orcamentoSigiloso, numeroProcesso, objeto, parametroExercicio(exercicio), formaJulgamento(tipoJulgamento, tipoLicitacao, formaEspecial), formaContratacao(numeroSequencial, anoSequencial, registroPreco, modalidade(modalidadeLegal), beneficiaMPELocais, dataInicioRecebimentoEnvelope, dataFinalRecebimentoEnvelope, dataAberturaEnvelope, propostaEmpresaNaoSaoMpe, mpeLocalPrioridadeSobreRegional, fundamentacaoLegal(lei, ano, artigo, inciso), responsavel(pessoa(cpfCnpj)), membroComissao(responsavel(pessoa(cpfCnpj)), atribuicao)), camposAdicionais(integracao_PCP(aplicar147, equipeDeApoio, tratamentoFaseLance, dataLimiteImpugnacao, dataLimiteEsclarecimento, exigeGarantia))"
    
    dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos, campos: campos).each{ itemProcessosAdministrativos ->
      
      if(itemProcessosAdministrativos.formaContratacao.registroPreco){
        suspender "Processo caracteriza registro de preço, favor selecionar o serviço correto para o envio de Registro de Preços"
      }
      
      siglaModalidade = getSiglaModalidade(itemProcessosAdministrativos.formaContratacao.modalidade.modalidadeLegal, itemProcessosAdministrativos.formaContratacao.registroPreco)
      
      // Busca arquivos do processo
      arquivos = []
      
      exigeGarantia = itemProcessosAdministrativos.camposAdicionais?.integracao_PCP?.exigeGarantia?.valor.toBoolean()?:false
      codigoEnquadramentoJuridico = itemProcessosAdministrativos.formaContratacao.fundamentacaoLegal.lei != 0 ? getEnquadramento(itemProcessosAdministrativos.formaContratacao.fundamentacaoLegal) : ""
      operacaoLote = retornoSepararPorLotes(itemProcessosAdministrativos.formaJulgamento.tipoJulgamento)
      
      if(codigoEnquadramentoJuridico == ""){
        suspender "Fundamento Legal não preenchido ou incompatível com os Enquadramentos Legais."
      }
      
      dadosAnexos = fonteAnexos.busca(criterio: "processoAdministrativo.id = ${itemProcessosAdministrativos.id}", campos: " urlAnexo, processoAdministrativoTexto(tipoTexto(classificacao, descricao), titulo), anexo(extensaoType)").each{ itemAnexos ->
        arquivos << [
          tipo: (itemAnexos.processoAdministrativoTexto.tipoTexto.classificacao.equals("OUTROS") && itemAnexos.processoAdministrativoTexto.tipoTexto.descricao.toUpperCase() =~ /\bCRN\b|\bCRONOGRAMA\b/) ? "CRN" : "EDI",
          extensao: itemAnexos.anexo.extensaoType, 
          nome: itemAnexos.processoAdministrativoTexto.titulo,
          conteudo: BaseCodec.padrao64().codifica(Http.servico(itemAnexos.urlAnexo).GET().arquivo()).texto()
        ]
      }
      
      // Busca por itens em lotes
      possuiLote = false
      lotes = []
      dadosLotes = fonteLotes.busca(ordenacao:"numeroLote",criterio: "processoAdministrativo.id = ${itemProcessosAdministrativos.id}",campos: "id, numeroLote, descricao, processoAdministrativo(formaContratacao(propostaEmpresaNaoSaoMpe, indicaPercentCotaReservada),justificativa), tipoParticipacao").each{ itemLotes ->
        
        possuiLote = true
        itensLote = []
        
        if(possuiLote && operacaoLote != 1){
          suspender "Se os itens do processo são separados por lote. Deve-se aplicar a disputa por valor global"
        }
        
        filtroItens = "id.processoAdministrativoLote.id = ${itemLotes.id}"
        
        dadosItens = fonteItens.busca(criterio: filtroItens,campos: "id(processoAdministrativoItem(configuracao(materialEspecificacao(descricaoCompleta)),percentual, numero, id, material(classificacao, tipoMaterial, unidadeMedida(simbolo), descricao, descricaoCompleta), total, quantidade), processoAdministrativoLote(numeroLote))").each{ itemItens ->
          
          qtdeTotal = 0
          
          qtdeTotal = itemItens.id.processoAdministrativoItem.quantidade
          
          idItem = itemItens.id.processoAdministrativoItem.id
          natureza = retornoNatureza(itemItens.id.processoAdministrativoItem.material.tipoMaterial)
          
          if(itemItens.id.processoAdministrativoItem.material.classificacao.toString() == "MEDICAMENTO"){
            natureza = 3
          }
          
          if(param.pTipoDescricao == 'ESPEC'){
            descricao = itemItens.id.processoAdministrativoItem.configuracao.materialEspecificacao.descricaoCompleta
          }else{
            descricao = itemItens.id.processoAdministrativoItem.material.descricaoCompleta + ' - ' + itemItens.id.processoAdministrativoItem.configuracao.materialEspecificacao.descricaoCompleta
          }
          
          itensLote << [
            numero: itemItens.id.processoAdministrativoItem.numero,
            numeroInterno: itemItens.id.processoAdministrativoItem.id,
            descricao: descricao,
            natureza: natureza,
            siglaUnidade: itemItens.id.processoAdministrativoItem.material.unidadeMedida.simbolo,
            valorReferencia: Numeros.arredonda((itemItens.id.processoAdministrativoItem.total/itemItens.id.processoAdministrativoItem.quantidade), 4),
            quantidadeTotal: qtdeTotal,
          ]
        }
        
        itensLote = itensLote.sort{a, b -> a.numero <=> b.numero}
        
        lotes << [
          numero: itemLotes.numeroLote,
          descricao: itemLotes.descricao,
          itens: itensLote
        ]
      }
      
      if(operacaoLote == 1 && !possuiLote){
        suspender "Se o tipo de julgamento for Global, deve existir no mínimo um lote cadastrado e vinculado aos itens!"
      }
      
      // situação quando não possui lote
      if(!possuiLote){
        itensLote = []
        fonteItens = Dados.compras.v1.processosAdministrativos.itens;
        
        filtroItens = "configuracao.processoAdministrativo.id = ${itemProcessosAdministrativos.id} and status != 'CANCELADO'"
        
        dadosItensLoteNull = fonteItens.busca(criterio: filtroItens,campos: "numero, quantidade, total, percentual, tipoParticipacao, configuracao(materialEspecificacao(descricaoCompleta), processoAdministrativo(justificativa)), material(tipoMaterial, descricao, descricaoCompleta, unidadeMedida(simbolo))").each{ itemItensLoteNull ->
          
          qtdeTotal = 0
          
          qtdeTotal = itemItensLoteNull.quantidade
          
          natureza = retornoNatureza(itemItensLoteNull.material.tipoMaterial)
          
          if(itemItensLoteNull.material.classificacao.toString() == "MEDICAMENTO"){
            natureza = 3
          }
          
          if(param.pTipoDescricao == 'ESPEC'){
            descricao = itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
          }else{
            descricao = itemItensLoteNull.material.descricaoCompleta + ' - ' + itemItensLoteNull.configuracao.materialEspecificacao.descricaoCompleta
          }
          
          lotes << [
            numero: itemItensLoteNull.numero,
            descricao:"LOTE",
            itens: [
              [
                numero: itemItensLoteNull.numero,
                numeroInterno: itemItensLoteNull.id,
                descricao: descricao, 
                natureza: natureza,
                siglaUnidade: itemItensLoteNull.material.unidadeMedida.simbolo,
                valorReferencia: Numeros.arredonda((itemItensLoteNull.total/itemItensLoteNull.quantidade), 4),
                quantidadeTotal: qtdeTotal,
              ]
            ]
          ]
        }
        lotes = lotes.sort{a, b -> a.numero <=> b.numero}
      }
      
      apoio = [itemProcessosAdministrativos.camposAdicionais.integracao_PCP.equipeDeApoio.toString().replaceAll(/[^0-9]/, '')]
      
      if(apoio[0].size() < 5){
        apoio = []
      }
      
      //imprimir itensLote
      payLoad = [
        "id": itemProcessosAdministrativos.id.toString(),
        "objeto": itemProcessosAdministrativos.objeto,
        "numeroProcessoInterno": itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio,
        "numeroProcesso": siglaModalidade + itemProcessosAdministrativos.formaContratacao.numeroSequencial,
        "anoProcesso": itemProcessosAdministrativos.formaContratacao.anoSequencial,
        "exigeGarantia": exigeGarantia.toBoolean(),
        "casasDecimais": 4,//casasDecimais,
        "casasDecimaisQuantidade": 4,//casasDecimaisQuantidade,
        "separarPorLotes": possuiLote,
        "operacaoLote": operacaoLote,
        "codigoEnquadramentoJuridico": codigoEnquadramentoJuridico,
        "lotes": lotes,
        "arquivos": param.pDesconsiderarAnexos.equals("S") ? [] : arquivos,
        "responsavel": itemProcessosAdministrativos.formaContratacao.membroComissao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
        "operadorCompraDireta": itemProcessosAdministrativos.formaContratacao.membroComissao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
        "autoridadeCompetente": itemProcessosAdministrativos.formaContratacao.responsavel.pessoa.cpfCnpj.replaceAll(/[^0-9]/, ''),
        "equipeDeApoio": apoio,
      ]
      
      //imprimir JSON.escrever(payLoad)
      
      //ENVIO REGISTRO 
      logEnvio.escrever(JSON.escrever(payLoad))
      serv = Http.servico("https://apipcp.portaldecompraspublicas.com.br/comprador/${param.publicKey_pcp}/processo/inexigibilidade")  // link para envios em produção
      //serv = Http.servico("https://apipcp.wcompras.com.br/comprador/${param.publicKey_pcp}/processo/inexigibilidade") // link para ambiente de teste
      resposta = serv.POST(payLoad,Http.JSON)
      
      if(resposta.codigo() == 502){
        suspender "A comunicação com o Portal de Compras Públicas está apresentando instabilidades. Tente novamente mais tarde."
      }else if(resposta.codigo() == 413){
        suspender "O tamanho da requisição não foi suportada pelo Portal de Compras Públicas. Realize uma tentativa de envio marcando o parâmetro 'Desconsiderar exportação de anexos = Sim'."
      }
      
      conteudo = resposta.json()
      //imprimir "Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado motivo:${conteudo.message ?: conteudo.mensagem}"}"
      registroEnvio.escrever("Processo ${itemProcessosAdministrativos.numeroProcesso+"/"+itemProcessosAdministrativos.parametroExercicio.exercicio} ${conteudo.success ? "enviado com sucesso" : " não pode ser enviado. Motivo: ${conteudo.message ?: conteudo.mensagem}"}")
      registroEnvio.novaLinha()
    }
  }//FIM EXPORTAÇÃO INEXIGIBILIDADE
  
  
  Resultado.arquivo(registroEnvio)
  Resultado.arquivo(logEnvio)

}else{//FIM EXPORTAÇÕES //INICIO IMPORTAÇÕES
  
  classificacaoProposta = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
  classificacaoPropostaItem = Dados.compras.v1.processosAdministrativos.participantes.classificacoes.itens;
  fonteParticipantes = Dados.compras.v1.processosAdministrativos.participantes;
  fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
  fonteSessoesJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento;
  fonteFornecedores = Dados.compras.v1.pessoas.fornecedores;
  fontePropostas = Dados.compras.v1.processosAdministrativos.participantes.itens;
  fonteLotes = Dados.compras.v1.processosAdministrativos.lotes;
  fonteItens = Dados.compras.v1.processosAdministrativos.itens;  
  
  param.idProcesso.each{ idProcesso ->
    tentativas = 0
    
    while(tentativas < 10){ //Cenário criado para realizar 10 tentativas de obter a informação do Portal, caso o portal esteje com lentidão ou fora do ar
      serv = Http.servico("https://apipcp.portaldecompraspublicas.com.br/comprador/${param.publicKey_pcp}/processo/$idProcesso?idExterno=true") // link para envios em produção
      //serv = Http.servico("https://apipcp.wcompras.com.br/comprador/${param.publicKey_pcp}/processo/$idProcesso?idExterno=true") // link para ambiente de teste
      
      resposta = serv.GET()
      
      if(resposta.codigo() != 200){
        esperar(10000) //Caso a resposta seja diferente de 200, irá retentar a cada 10 seg
        tentativas++
          }else{
        break //Finalizar o loop, pois o retorno foi correto (200)
      }
    }
    
    imprimir 'Resposta: ' + resposta.conteudo()
    imprimir 'contemResultado: ' + resposta.contemResultado()
    imprimir 'tipoMidia: ' + resposta.tipoMidia()
    imprimir 'ehJson: ' + resposta.ehJson()
    imprimir 'sucesso: ' + resposta.sucesso()
    
    if(resposta.codigo() == 502 || resposta.codigo() == 504){
      suspender 'A comunicação com o Portal de Compras Públicas está apresentando instabilidades. Tente novamente mais tarde.'
    }
    
    conteudo = resposta.json()
    //validaRetorno = !conteudo ? false : conteudo.success == false ? false : conteudo.lotes.itens.Propostas.flatten().unique() == [null] ? false : true
    
    validaRetorno = !conteudo ? false : 
                     conteudo.success == false ? false : 
                    (conteudo.lotes.itens.flatten().unique() == []) ? false : 
                    (conteudo.lotes.itens.Propostas.flatten().unique() == [null]) ? false : true
    
    registroRetorno.escrever("Id do Processo do Compras Cloud: ${idProcesso}")
    registroRetorno.novaLinha()
    registroRetorno.escrever("${validaRetorno ? "Dados do processo obtidos com sucesso!" : "Dados do processo não podem ser obtidos. Motivo: ${conteudo.message ?: conteudo.mensagem}"}")
    registroRetorno.novaLinha()
    
    if(!validaRetorno){
      registroRetorno.novaLinha()
      registroRetorno.escrever("Erro ao obter dados do processo. Causas possíveis:\n1 - O processo não teve seu procedimento finalizado no Portal, deve possuir o Status finalizado para que seja retornado corretamente as propostas.\n2- Verifique a forma de envio do processo. Caso tenha sido enviado através da função 'Exportar' deste Script, não deve ocorrer erros nesta rotina. Caso tenha sido cadastrado manualmente no portal, não é possível 'Importar' os dados para o sistema, uma vez que ocorre a perda de vínculo entre o processo do sistema e os dados enviados ao Portal. Dúvidas, entre em contato com o suporte.")
      registroRetorno.novaLinha()
    }else{
      
      //Armazenar dados dos itens do processo
      listNumItensCancelados = [].toSet()
      mapConfigItens = [:]
      mapAux = [:]
      itensNaoCotadosFornecedor = [:]
      mapItensGeral = [:]
      listaDados = []
      lotes = conteudo.lotes.sort{it.NR_LOTE}
      participantes = conteudo.Participantes
      ehPorLote = conteudo.CD_BOLEANO_D_LOTES
      operacaoLote = conteudo.operacaoLote
      tipoIntervaloLance = conteudo.tipoIntervaloLance?.toUpperCase() ?: "VALOR"
      
      lancesPorLote = conteudo.lotes.collectEntries{ lote ->
        [(lote.NR_LOTE): lote.Lances ? lote.Lances*.IdFornecedor : []]
      }
      
      docParticipantes = participantes.findAll{it.Licitante == true}.collect{ it.CNPJ != "" ? it.CNPJ : it.CPF}
      
      dadosItens = fonteItens.busca(ordenacao: "tipoParticipacao asc", criterio: "configuracao.processoAdministrativo.id = $idProcesso", campos: "id, materialEspecificacao(descricaoCompleta), configuracao(id, material(id)), numero, tipoParticipacao, loteItem(id(processoAdministrativoLote(numeroLote)))").each{ itemItens ->
        
        if(itemItens.tipoParticipacao.equals("RESERVADA_MPES")){
          chave = [
            idItem: mapAux[itemItens.configuracao.id], 
            tipo: 'RESERVADO'
          ]
        }else{
          chave = [
            idItem: itemItens.id,
            tipo: 'LIVRE'
          ]
          
          mapAux[itemItens.configuracao.id] = itemItens.id
        }
        
        mapConfigItens[chave] = itemItens.numero
        
        chaveGeral = itemItens.id
        
        mapItensGeral[chaveGeral] = [
          lote: itemItens.loteItem?.id?.processoAdministrativoLote?.numeroLote ?: itemItens.numero,
          item: itemItens.numero
        ]
      }
      
      itensList = lotes.collect{it.itens}.flatten().findAll{ it != null }.sort{it.IdItem}
      
      if(param.pLoteInicial || param.pLoteFinal || param.pItemInicial || param.pItemFinal){
        
        if(param.pLoteInicial && param.pLoteFinal && param.pItemInicial && param.pItemFinal){
          itensList = itensList.findAll{ it.NR_LOTE >= param.pLoteInicial && it.NR_LOTE <= param.pLoteFinal && it.NR_ITEM >= param.pItemInicial && it.NR_ITEM <= param.pItemFinal }
          dadosItensGeral = mapItensGeral.findAll{ it.value.lote >= param.pLoteInicial && it.value.lote <= param.pLoteFinal && it.value.item >= param.pItemInicial && it.value.item <= param.pItemFinal }.values()
        } 
        
        if(param.pLoteInicial && param.pLoteFinal){
          itensList = itensList.findAll{ it.NR_LOTE >= param.pLoteInicial && it.NR_LOTE <= param.pLoteFinal }
          dadosItensGeral = mapItensGeral.findAll{ it.value.lote >= param.pLoteInicial && it.value.lote <= param.pLoteFinal }.values()
        } 
        
        if(param.pItemInicial && param.pItemFinal){
          itensList = itensList.findAll{ it.NR_ITEM >= param.pItemInicial && it.NR_ITEM <= param.pItemFinal }
          dadosItensGeral = mapItensGeral.findAll{ it.value.item >= param.pItemInicial && it.value.item <= param.pItemFinal }.values()
        }
      }else{
        dadosItensGeral = mapItensGeral.values()
      }
      
      docParticipantes.each{ documento ->
        itensNaoCotadosFornecedor[documento] = dadosItensGeral.collect{ it.clone() }
      }
      
      itensList.each{ item ->
        
        numItemRetorno = item.NR_ITEM
        idItem = item._id
        tipoItem = item.CD_BOLEANO_D_EXCLUSIVO && item.IdItemCotaPrincipal ? 'RESERVADO' : 'LIVRE'
        tipoJulgamento = item.tipoJulgamento

        if(!idItem){
          suspender 'O processo teve itens alterados no ambiente do Portal de Compras Públicas. Não é possível realizar a importação devido a perda de vínculo ocasionados pela alteração!'
        }
        
        chave = [
          idItem: idItem.toLong(),
          tipo: tipoItem
        ]
        
        numItem = mapConfigItens[chave] ?: numItemRetorno
        
        if(!numItem){
          suspender 'O processo teve itens alterados no ambiente Cloud. Não é possível realizar a importação devido a perda de vínculo ocasionados pela alteração!'
        }
        
        if(['R', 'N'].contains(item.TP_RESULTADO_ITEM)){
          listNumItensCancelados << numItem.toInteger()
        }
        
        propostas = item.Propostas.flatten()
        
        propostas.each{ proposta ->
          
          //COM-53349 - Processos por lote julgado global, é necessário que fornecedor tenha feito o lance inicial, caso contrário não será importado nada do participante
          loteTemLances = conteudo.lotes.find{it.NR_LOTE == item.NR_LOTE}?.Lances ? true : false
          if(ehPorLote && operacaoLote == 1 && loteTemLances && !((lancesPorLote[item.NR_LOTE] ?: []).contains(buscaFornecedor(proposta.IdFornecedor, 'cpfCnpj')))){ 
            return
          }
          
          //if(ehPorLote){
          valorUnitario = item.Lances ? buscaMelhorLance(proposta, item.NR_LOTE, item.IdItem, tipoIntervaloLance, tipoJulgamento) : item.PropostasReadequadas ? buscaPropostaReadequada(proposta.IdFornecedor, item.NR_LOTE, item.IdItem, tipoIntervaloLance) : (tipoIntervaloLance.equals("PERCENTUAL") ? proposta.ValorDesconto : proposta.ValorUnitario)
          /*}else{
valorUnitario = item.Lances ? buscaMelhorLance(proposta, item.NR_LOTE, item.IdItem) : item.PropostasReadequadas ? buscaPropostaReadequada(proposta.IdFornecedor, item.NR_LOTE, item.IdItem) : proposta.ValorUnitario
}*/
          
          situacaoInabilitado = validaInabilitado(proposta.IdFornecedor, item.NR_LOTE, item.IdItem)
          
          listaDados << [
            numeroItem: numItem,
            numeroLote: item.NR_LOTE,
            posicao: (situacaoInabilitado.inabilitado == true || situacaoInabilitado.desclassificado == true) ? 0 : !(proposta.Valido.toBoolean()) ? 0 : buscaRanking(proposta.IdFornecedor, item.NR_LOTE, item.IdItem, ehPorLote),
            nomeFornecedor: buscaFornecedor(proposta.IdFornecedor, 'nome'),
            cpfCnpjFornecedor: buscaFornecedor(proposta.IdFornecedor, 'cpfCnpj'),
            porteFornecedor: buscaFornecedor(proposta.IdFornecedor, 'porteEmpresa'),
            sedeMpeFornecedor: buscaFornecedor(proposta.IdFornecedor, 'cidadeIbge') in param.pLocais ? "LOCAL" : buscaFornecedor(proposta.IdFornecedor, 'cidadeIbge') in param.pRegionais ? "REGIONAL" : "OUTRAS",
            valorUnitario: valorUnitario,
            marca: proposta.Marca,
            inabilitado: situacaoInabilitado.inabilitado,
            desclassificado: situacaoInabilitado.desclassificado,
            valido: proposta.Valido.toBoolean(),
            cotou: true,
            cancelado: listNumItensCancelados.contains(numItem),
          ]
          
          documento = buscaFornecedor(proposta.IdFornecedor, 'cpfCnpj')
          
          if(!itensNaoCotadosFornecedor[documento]){ //CASO FORNECEDOR SEJA DESCLASSIFICADO APÓS PROPOSTAS.
            itensNaoCotadosFornecedor[documento] = dadosItensGeral.collect{ it.clone() }
          }
          
          chaveLoteForn = buscaFornecedor(proposta.IdFornecedor, 'cpfCnpj')
          
          itensNaoCotadosFornecedor[chaveLoteForn].remove([lote:item.NR_LOTE, item:numItem])      
        }
      }
      
      itensNaoCotadosFornecedor.each{ key, value ->
        
        value.each{ dadoItem ->
          situacaoInabilitado = validaInabilitado(key, dadoItem.lote, dadoItem.item)
          
          listaDados << [
            numeroItem: dadoItem.item,
            numeroLote: dadoItem.lote,
            posicao: 0,
            nomeFornecedor: buscaFornecedor(key, 'nome'),
            cpfCnpjFornecedor: buscaFornecedor(key, 'cpfCnpj'),
            porteFornecedor: buscaFornecedor(key, 'porteEmpresa'),
            sedeMpeFornecedor: buscaFornecedor(key, 'cidadeIbge') in param.pLocais ? "LOCAL" : buscaFornecedor(key, 'cidadeIbge') in param.pRegionais ? "REGIONAL" : "OUTRAS",
            valorUnitario: 0.00000001,
            marca: "",
            inabilitado: situacaoInabilitado.inabilitado,
            desclassificado: situacaoInabilitado.desclassificado,
            valido: true,
            cotou: false,
            cancelado: listNumItensCancelados.contains(dadoItem.item),
          ]
        }
      }
      
      listaDados = listaDados.sort{a, b -> a.numeroItem <=> b.numeroItem ?: a.posicao <=> b.posicao}
      
      // Agrupa os itens por numeroItem
      itensAgrupados = listaDados.groupBy { it.numeroItem }
      
      itensAgrupados.each { numeroItem, itens ->
        // Verifica se existe algum item com posicao 1
        posicaoUmExiste = itens.any { it.posicao == 1 }
        
        if(!posicaoUmExiste){ // NÃO TEM POSIÇÃO 1 
          // Seleciona itens com posicao diferente de 0
          itensParaRenumerar = itens.findAll { it.posicao != 0 }
          
          // Renumera as posições iniciando de 1 para os itens selecionados
          itensParaRenumerar.sort{ it.posicao }.eachWithIndex { item, index ->
            item.posicao = index + 1
          }
          
        }else{ // TEM POSIÇÃO 1 
          // Selecionado os itens com posicao 0         
          itensPosicaoZero = itens.findAll { it.posicao == 0 && !it.inabilitado && !it.desclassificado && it.cotou && it.valido}
          
          // Renumera as posições de itens com posição 0 quando existem itens com posição 1
          itensPosicaoZero.eachWithIndex { item, index ->
            item.posicao = itens.size() + index
          }
        }
      }
      
      //Busca dados do processo administrativo
      filtroProcessosAdministrativos = "id = $idProcesso"
      
      dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(campos: "formaContratacao(beneficiaMPELocais, mpeLocalPrioridadeSobreRegional), entidade.id, id, objeto, numeroProcesso, parametroExercicio(exercicio), formaJulgamento(tipoJulgamento)", criterio: filtroProcessosAdministrativos, primeiro: true)
      
      idEntidade = dadosProcessosAdministrativos.entidade.id
      idProcessoAdministrativo = dadosProcessosAdministrativos.id
      tipoJulgamento = dadosProcessosAdministrativos.formaJulgamento.tipoJulgamento
      beneficiaLocalRegional = dadosProcessosAdministrativos.formaContratacao.beneficiaMPELocais
      priorizaLocalSobreRegional = dadosProcessosAdministrativos.formaContratacao.mpeLocalPrioridadeSobreRegional
      
      possuiLote = fonteLotes.busca(criterio: "processoAdministrativo.id = $idProcessoAdministrativo", campos: "id").collect{it.id}
      
      filtroSessoesJulgamento = "processoAdministrativo.id = $idProcessoAdministrativo and processoAdministrativo.situacao in ('AG_FORMALIZACAO','AG_AUTORIZACAO','EM_EDICAO','AG_JULGAMENTO','AG_HOMOLOGACAO','AG_ADJUDICACAO','AG_PARECER_CONTABIL','AG_PARECER_JURIDICO_INICIAL')";
      dadosSessoesJulgamento = fonteSessoesJulgamento.busca(campos: "processoAdministrativo(numeroProcesso)", criterio: filtroSessoesJulgamento, primeiro: true);
      
      mapPropostas = [:]
      
      camposProcAdm = "id, item(materialEspecificacao(descricao), id, numero, loteItem(id(processoAdministrativoLote(id)))), processoAdministrativo(formaJulgamento(tipoJulgamento), id), participante(id, sedeMpe, fornecedor(id)), quantidade, valorUnitarioPercentual, valorTotal, participanteClassificacao(id, participante(id), classificacao, situacao)";

      imprimir 'listaDados: ' + listaDados
      
      listaDados.each{ item->
        
        dadosFornecedores = fonteFornecedores.busca(criterio: "pessoa.cpfCnpj = '${item.cpfCnpjFornecedor}'", primeiro: true);
        
        if(!dadosFornecedores.id){
          dadosFornecedor = [
            pessoa: [
              cpfCnpj: item.cpfCnpjFornecedor,
              nome: item.nomeFornecedor
            ],
            situacao: "A",
            ativo: true,
            dtInclusao: Datas.hoje().formatar('yyyy-MM-dd'),
            emUso: false,
            optanteSimples: false,
            orgaoRegistroEmpresa: "JUNTA_COMERCIAL",
            porteEmpresa: item.porteFornecedor,
            socios:[],
            naturezaJuridica: [
              id: 110692
            ]
          ];
          imprimir '1. Importando fornecedor: ' + dadosFornecedor
          criaFornecedores = fonteFornecedores.cria(conteudo: dadosFornecedor);
        }
        
        //Vincula os participantes no processo
        if(dadosSessoesJulgamento.id){
          
          dadosFornecedores = fonteFornecedores.busca(campos: "id, porteEmpresa", criterio: "pessoa.cpfCnpj = '${item.cpfCnpjFornecedor}'", primeiro: true);
          
          listaParticipantes = fonteParticipantes.busca(criterio: "processoAdministrativo.id = $idProcessoAdministrativo and fornecedor.id = $dadosFornecedores.id", primeiro: true);
          idFornecedor = dadosFornecedores.id;
          
          if(!listaParticipantes.id){
            dadosParticipantes = [
              processoAdministrativo:[
                entidade: [
                  id: idEntidade
                ],
                id: idProcessoAdministrativo
              ],
              fornecedor: [id: dadosFornecedores.id],
              tipoParticipacao: "INDIVIDUAL",
              dhCredenciamento: Datas.hoje().formatar('yyyy-MM-dd')+" 00:00:00",
              representanteLegal: false,
              declaracaoMPE: ['MICROEMPRESA', 'EMPRESA_PEQUENO_PORTE', 'MICROEMPREENDEDOR_INDIVIDUAL'].contains(dadosFornecedores.porteEmpresa) ? true : false,
              sedeMpe: item.sedeMpeFornecedor,
              situacaoDocumentacao: "NAO_ANALISADO",
              renunciouRecurso: true,
              observacao: "Importação Compras Publicas"
            ];    
            imprimir '2. Importando Participante: ' + item.nomeFornecedor;
            
            criaParticipantes = fonteParticipantes.cria(conteudo: dadosParticipantes);
          }
        }else{
          msg = 'Erro ao vincular participantes do Processo. Causas possíveis:\n1 - Necessário que seja cadastrado uma sessão de julgamento antes de se realizar a importação do arquivo\n2 - O processo deve estar com um dos seguintes status: Aguardando Formalização, Aguardando Autorização, Em Edição, Aguardando Julgamento, Aguardando Homologação, Aguardando Adjudicação, Aguardando Parecer Contábil, Aguardando Parecer Jurídico Inicial';
          
          imprimir msg
          
          registroRetorno.escrever(msg)
          registroRetorno.novaLinha()
          
          Notificacao.nova(msg)
          .para(usuario.id)
          .enviar()
          suspender msg
        }
      }//FIM PRIMEIRO listaDados.each{ item->
      
      
      //BUSCAR MAPA DE PROPOSTAS
      if(possuiLote.isEmpty() || (!possuiLote.isEmpty() && tipoJulgamento == 'ITEM') || (!possuiLote.isEmpty() && tipoJulgamento == 'GLOBAL')){
        
        mapDadosGeralPropostas = fontePropostas.busca(criterio: "processoAdministrativo.id = $idProcessoAdministrativo", campos: camposProcAdm).groupBy{
          [
            idFornecedor: it.participante.fornecedor.id,
            idProcessoAdministrativo: it.processoAdministrativo.id,
            numeroItem: it.item.numero
          ]
        }.collectEntries{ chave, valor ->
          [
            (chave): valor.collect{it}
          ]
        }
        
      }else{
        
        mapDadosGeralPropostas = fontePropostas.busca(criterio: "processoAdministrativo.id = $idProcessoAdministrativo", campos: camposProcAdm).groupBy{ 
          [
            idFornecedor: it.participante.fornecedor.id,
            idProcessoAdministrativo: it.processoAdministrativo.id,
            numeroItem: it.item.numero,
            idLote: it.item.loteItem.id.processoAdministrativoLote.id
          ]
        }.collectEntries{ chave, valor ->
          [
            (chave): valor.collect{it}
          ]
        }
      }
      
      //imprimir 'mapDadosGeralPropostas: ' + mapDadosGeralPropostas
      //FIM BUSCAR MAPA DE PROPOSTAS
      
      listaDados.each{ item ->

        situacao = ""
        temVencedorItem = false
        
        dadosFornecedores = fonteFornecedores.busca(campos: "id", criterio: "pessoa.cpfCnpj = '${item.cpfCnpjFornecedor}'", primeiro: true);
        
        imprimir '3. Montando Chave de Importação do Participante: ' + dadosFornecedores
        
        idFornecedor = dadosFornecedores.id;
        
        if(possuiLote.isEmpty() || (!possuiLote.isEmpty() && tipoJulgamento == 'ITEM') || (!possuiLote.isEmpty() && tipoJulgamento == 'GLOBAL')){
          
          chave = [
            idFornecedor: idFornecedor,
            idProcessoAdministrativo: idProcessoAdministrativo,
            numeroItem: item.numeroItem
          ]
          
        }else{
          
          filtroLotes = "processoAdministrativo.id = $idProcessoAdministrativo and numeroLote = ${item.numeroLote}"
          
          idLoteItem = fonteLotes.busca(criterio: filtroLotes, campos: "id", primeiro: true).id
          
          chave = [
            idFornecedor: idFornecedor,
            idProcessoAdministrativo: idProcessoAdministrativo,
            numeroItem: item.numeroItem,
            idLote: idLoteItem
          ]
        }
        
        if(item.cancelado){
          situacao = "CANCELADO"
          item.posicao = 0
        }else if(item.desclassificado || !item.valido){
          situacao = "DESCLASSIFICADO"
        }else if(item.inabilitado || !item.valido){
          situacao = "INABILITADO"
        }else if(item.posicao == 1){
          temVencedorItem = true
          situacao = "VENCEU"
        }else if(!temVencedorItem && item.valorUnitario > 0 && item.cotou){
          situacao = "PERDEU"
        }else if(!item.cotou){
          situacao = "NAO_COTOU"
        }else{
          situacao = "NAO_ANALISADO"
        }
        
        
        imprimir 'Situacao: ' + situacao
        
        mapDadosGeralPropostas[chave].each{ itemProposta ->
          
          imprimir '4. Montando JSON da Proposta: ' + itemProposta.id + ' - Participante: ' + itemProposta.participante.id + ' - Item: ' + itemProposta.item.id
          
          tipoJulgamento = itemProposta.processoAdministrativo.formaJulgamento.tipoJulgamento
          
          valorBase = item?.valorUnitario ?: 0
          valorUnitario = ( situacao in ['DESCLASSIFICADO', 'INABILITADO'] && valorBase == 0) ? 0.00000001 : valorBase.toBigDecimal()
          
          if(itemProposta.valorUnitarioPercentual == valorUnitario){ //SE VALOR FOR IGUAL, JÁ ESTÁ INFORMADO OS DADOS DA PROPOSTA PARA ESTE ITEM E FORNECEDOR
            return
          }

          chave = [
            idProposta: itemProposta.id,
            idItem: itemProposta.item.id,
            numLote: item.numeroLote
          ]
          
          mapPropostas[chave] = [
            id: itemProposta.id,
            processoAdministrativo: [
              id: idProcessoAdministrativo
            ],
            participante: [
              id: itemProposta.participante.id,
              sedeMpe: itemProposta.participante.sedeMpe
            ],
            item: [
              id: itemProposta.item.id
            ],
            quantidade: itemProposta.quantidade,
            valorUnitarioPercentual: valorUnitario,
            marca: item.marca,   
            
            classificacao: [
              id: itemProposta.participanteClassificacao.id,
              processoAdministrativo: [
                id: idProcessoAdministrativo
              ],
              participante: [
                id: itemProposta.participante.id
              ],
              itemPropostaParticipante: [
                id: itemProposta.id
              ],
              colocacao: item.posicao,
              situacao: situacao
            ]
          ];
        }
      }
      
      if (beneficiaLocalRegional) {
        
        def itensAgrupadosRevisao = mapPropostas.values().groupBy { it.item.id }
        
        itensAgrupadosRevisao.each { idItem, propostasRev ->
          
          def propostasValidas = propostasRev.findAll {
            !(it.classificacao.situacao in [
              'CANCELADO',
              'DESCLASSIFICADO',
              'INABILITADO',
              'NAO_COTOU'
            ])
          }
          
          if (!propostasValidas) {
            return
          }
          
          // mantém ordem atual
          def ordenadas = propostasValidas.sort { it.classificacao.colocacao }
          
          def primeiro = ordenadas[0]
          
          // proteção: se o primeiro já for LOCAL ou REGIONAL, não aplica regra
          if (primeiro.participante.sedeMpe in ['LOCAL','REGIONAL']) {
            return
          }
          
          def limite = primeiro.valorUnitarioPercentual * 1.10
          def vencedorPreferencial = null
          
          if (priorizaLocalSobreRegional) {

            vencedorPreferencial = ordenadas.findAll {
              it.participante.sedeMpe == 'LOCAL' &&
                it.valorUnitarioPercentual <= limite
            }.min { it.valorUnitarioPercentual }
            
            if (!vencedorPreferencial) {
              vencedorPreferencial = ordenadas.findAll {
                it.participante.sedeMpe == 'REGIONAL' &&
                  it.valorUnitarioPercentual <= limite
              }.min { it.valorUnitarioPercentual }
            }
            
          } else {
            
            vencedorPreferencial = ordenadas.findAll {
              it.participante.sedeMpe in ['LOCAL','REGIONAL'] &&
                it.valorUnitarioPercentual <= limite
            }.min { it.valorUnitarioPercentual }
          }
          
          if (vencedorPreferencial && vencedorPreferencial != primeiro) {
            ordenadas.remove(vencedorPreferencial)
            ordenadas.add(0, vencedorPreferencial)
          }
          
          ordenadas.eachWithIndex { propostaRev, index ->
            propostaRev.classificacao.colocacao = index + 1
            propostaRev.classificacao.situacao = (index == 0) ? "VENCEU" : "PERDEU"
          }
        }
      }
      
      mapPropostas.each{ chave, valor ->
        
        valor.participante?.remove('sedeMpe')
 
        imprimir('5. Importando Dados das Propostas: '+ JSON.escrever(valor));         
        fontePropostas.atualizarProposta(parametros: [idProposta: valor.id], conteudo: valor);
        imprimir "5.1 Dados da proposta importados!!"
        
        // Agora inicia processo para atualizar a situação do item/lote
        idParticipante = valor.participante.id
        idProposta = valor.id
        
        filtroClassificacoes = "participante.id = $idParticipante and itemPropostaParticipante.id = $idProposta"
        dadosSituacao = [situacao: valor.classificacao.situacao, colocacao: valor.classificacao.colocacao]
        
        imprimir "6. Atualizando ranking de propostas!"
        // Busca o ID Gerado da Classificação da Proposta do item/Lote
        idClassificacaoProposta = null
        dadosClassificacoesItens = classificacaoPropostaItem.busca(criterio: filtroClassificacoes,campos: "id").each{ itemClassificacoes ->
          idClassificacaoProposta = itemClassificacoes.id
          imprimir "ID da Classificação " + idClassificacaoProposta
        }   
        // Atualiza a situação da proposta do item/lote
        imprimir "6.1 Atualizando a situação da proposta do item/lote $idClassificacaoProposta:" + JSON.escrever(dadosSituacao)      
        
        if(idClassificacaoProposta){
          classificacaoProposta.atualizaPatch(parametros: ["id": idClassificacaoProposta], conteudo: dadosSituacao) // Atualiza a situacao (pelo outro método esse campo não é registrado)
        }
        imprimir "7. Ranking atualizado!"

        if(!possuiLote.isEmpty()){
          fonteClassificacoes = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
          nIdLote = chave.numLote.toInteger()
          filtroClassificacoes = "participante.id = $idParticipante and lote.numeroLote = $nIdLote"
          dadosSituacao = [situacao: valor.classificacao.situacao, colocacao: valor.classificacao.colocacao]
          
          imprimir "8. Atualizando situação de lotes!"
          // Busca o ID Gerado da Classificação da Proposta do item/Lote
          idClassificacaoProposta = null
          //dadosClassificacoesItens = classificacaoPropostaItem.busca(criterio: filtroClassificacoes,campos: "id").each{ itemClassificacoes ->
          dadosClassificacoes = fonteClassificacoes.busca(criterio: filtroClassificacoes, campos: "id").each{ itemClassificacoes ->
            idClassificacaoProposta = itemClassificacoes.id
            imprimir "ID da Classificação Lote " + idClassificacaoProposta
          }   
          // Atualiza a situação da proposta do item/lote
          imprimir "8.1 Atualizando a situação do lote $idClassificacaoProposta:" + JSON.escrever(dadosSituacao)      
          
          if(idClassificacaoProposta){
            classificacaoProposta.atualizaPatch(parametros: ["id": idClassificacaoProposta], conteudo: dadosSituacao) // Atualiza a situacao (pelo outro método esse campo não é registrado)
          }
          imprimir "9. Ranking Lote atualizado!"
        } 
      }
      

      imprimir "8. Cancelando itens!" 
      listIdsItensCancelados = mapItensGeral.findAll{listNumItensCancelados.contains(it.value.item)}*.key
      //imprimir 'Itens a serem cancelados: ' + listIdsItensCancelados
      listIdsItensCancelados.each{ idItem ->
        imprimir '8.1 Cancelando item: ' + idItem
        servico = Http.servico("https://services.compras.betha.cloud/compras-services/api/exercicios/${param.exercicio}/processos-administrativo/${idProcessoAdministrativo}/itens/${idItem}/cancelar")
        .chaveIntegracao(param.chaveIntegracao)
        .cabecalho("accept", "application/json")         
        .POST('{}', Http.JSON)
        imprimir "8.2 Situação do cancelamento: " + servico.codigo() + ' - ' + (servico.codigo() == 204 ? "Sucesso" : servico.conteudo())
      }
    } //RETORNO VALIDO
  } //IDPROCESSO
  
  Resultado.arquivo(registroRetorno)
  
}