fonteControle = Dados.compras.v1.pncp.controle;
componenteDiversos = importar ("pncp_utilitarios_diversos")

pUrl = parametros.pUrl.valor
pProcesso = parametros.pProcesso.selecionado?.valor
pContrato = parametros.pContrato.selecionado?.valor
pAta = parametros.pAta.selecionado?.valor

if(!pProcesso && !pContrato && !pAta){
  suspender "É necessário preencher o Processo, Contrato ou Ata correspondente a URL informada."
}

codigoUnidade = "123"

iIdEntidade = contextoExecucao.idEntidade
//codigoUnidade = componenteDiversos.fBuscaOrgaoUnidade(iIdEntidade).sCodigoUnidade

lNegocio = []
sequencialCompra = 0
sequencialAta = 0
sequencialRegistro = 0

// Regex com grupos de captura para cada segmento da URL
regex = /https?:\/\/pncp\.gov\.br\/app\/(editais|atas|contratos)\/(\d+)\/(\d+)\/(\d+)(?:\/(\d+))?/

matcher = pUrl =~ regex

if(matcher.matches()){
  tipo = matcher[0][1]
  cnpj = matcher[0][2]
  ano = matcher[0][3]
  
  imprimir "Extraindo de: ${pUrl}"
  imprimir "CNPJ: ${cnpj}"
  imprimir "Ano: ${ano}"
  
  if(tipo == 'atas'){
    sequencialCompra = matcher[0][4]
    sequencialRegistro = matcher[0][5]
    imprimir "Sequencial da Compra: ${sequencialCompra}"
    imprimir "Sequencial do Registro da Ata: ${sequencialAta}"
  }else{
    // Para editais e contratos, há apenas um sequencial
    sequencialRegistro = matcher[0][4]
    imprimir "Sequencial do Registro: ${sequencialRegistro}"
  }
  imprimir "--------------------------------------------------"
}else{
  imprimir "A URL não corresponde ao padrão esperado: ${pUrl}"
}


urlPadroes = [
  'editais': "https://pncp.gov.br/pncp-api/v1/orgaos/${cnpj}/compras/${ano}/${sequencialRegistro}",
  'contratos': "https://pncp.gov.br/pncp-api/v1/orgaos/${cnpj}/contratos/${ano}/${sequencialRegistro}",
  'atas': "https://pncp.gov.br/pncp-api/v1/orgaos/${cnpj}/compras/${ano}/${sequencialCompra}/atas/${sequencialRegistro}"
]


uuid = "${java.util.UUID.randomUUID()}"
urlRegistro = urlPadroes[tipo]


if(tipo.equals("editais")){
  imprimir 'aqui'
  Dados.compras.v1.processosAdministrativos.busca(criterio: "id = ${pProcesso}", campos: "numeroProcesso, parametroExercicio(exercicio), formaContratacao(numeroSequencial, modalidade(descricao))").each{ itProcesso ->

    lNegocio = ["Processo": (itProcesso?.numeroProcesso?:"")+"/"+(itProcesso?.parametroExercicio?.exercicio?:""),
                "Sequencial": (itProcesso?.formaContratacao?.numeroSequencial?:0),
                "Modalidade": (itProcesso.formaContratacao.modalidade.descricao?:"")]
  }

  json = [
    tipoDado: 'Dados.compras.v1.processosAdministrativos.busca()',
    idDado: pProcesso.toLong(),
    operacao: "INCLUIR",
    cnpjOrgao: cnpj.toString(),
    codUnidadeCompradora: codigoUnidade.toString(),
    anoRegistroPncp: ano.toString(),
    sequencialRegistroPncp: sequencialRegistro.toString(),
    urlRegistroPncp: urlRegistro.toString(),
    dadosEnvio: "Criação manual pelo script",
    dadosEnvioHash: "".toString(),
    dadosRetorno: urlRegistro.toString(),
    uuidEnvio: uuid.toString(),
    sistema: "COMPRAS",
    situacao: "SUCESSO",
    descricaoNegocio: JSON.escrever(lNegocio),
    ambiente: "PRODUCAO",
    tipoRegistro: "MANUAL",
  ]
  
}else if(tipo.equals("contratos")){
  
  Dados.contratos.v1.contratacoes.busca(criterio: "id = ${pContrato}", campos: "numeroTermo, ano, sequencial").each{ itContratacoes ->

    sNumeroTermoContrato = itContratacoes.numeroTermo+"/"+itContratacoes.ano
    iSequencialContrato = itContratacoes.sequencial
    
    lNegocio = ["Contrato": sNumeroTermoContrato,
                "Sequencial": iSequencialContrato]
  }

  json = [
    tipoDado: 'Dados.contratos.v1.contratacoes.busca()',
    idDado: pContrato.toLong(),
    operacao: "INCLUIR",
    cnpjOrgao: cnpj.toString(),
    codUnidadeCompradora: codigoUnidade.toString(),
    anoRegistroPncp: ano.toString(),
    sequencialRegistroPncp: sequencialRegistro.toString(),
    urlRegistroPncp: urlRegistro.toString(),
    dadosEnvio: "Criação manual pelo script",
    dadosEnvioHash: "".toString(),
    dadosRetorno: urlRegistro.toString(),
    uuidEnvio: uuid.toString(),
    sistema: "COMPRAS",
    situacao: "SUCESSO",
    descricaoNegocio: JSON.escrever(lNegocio),
    ambiente: "PRODUCAO",
    tipoRegistro: "MANUAL",
  ]
  
}else{
  
  Dados.compras.v1.atasregistropreco.busca(criterio: "id = ${pAta}", campos: "id, numeroAta, parametroExercicio(exercicio)").each{ ataRegistroPreco ->

    sNumeroAnoAta = ataRegistroPreco.numeroAta + "/" + ataRegistroPreco.parametroExercicio.exercicio
    
    lNegocio = ["ataRegistro" : ataRegistroPreco.id,
                "numeroAnoAta": sNumeroAnoAta]
  }

  json = [
    tipoDado: 'Dados.compras.v1.atasregistropreco.busca()',
    idDado: pAta.toLong(),
    operacao: "INCLUIR",
    cnpjOrgao: cnpj.toString(),
    codUnidadeCompradora: codigoUnidade.toString(),
    anoRegistroPncp: ano.toString(),
    sequencialRegistroPncp: sequencialRegistro.toString(),
    urlRegistroPncp: urlRegistro.toString(),
    dadosEnvio: "Criação manual pelo script",
    dadosEnvioHash: "".toString(),
    dadosRetorno: urlRegistro.toString(),
    uuidEnvio: uuid.toString(),
    sistema: "COMPRAS",
    situacao: "SUCESSO",
    descricaoNegocio: JSON.escrever(lNegocio),
    ambiente: "PRODUCAO",
    tipoRegistro: "MANUAL",
  ]
  
}


if(json){
  imprimir "Consultando registro na fonte: ${json}"
  registroFonte = fonteControle.busca(criterio: "idDado = ${json.idDado} and tipoDado = '${json.tipoDado}' and situacao = 'SUCESSO'", campos: "id").collect{it}
  
  if(registroFonte){
    imprimir "Registro já existente na fonte de controle!"
  }else{
    imprimir "Inserindo registro na fonte: ${json}"
  
    fonteControle.cria(conteudo: json)
  }  
}