esquema = [
  processo: Esquema.caracter,
  licitacao: Esquema.caracter,
  objeto: Esquema.caracter,
  formaJulgamento: Esquema.caracter,
  tipoProcesso: Esquema.caracter,
  modalidade:  Esquema.caracter,
  fundamentoLegal: Esquema.caracter,
  dataRegistro: Esquema.caracter,
  dataAbertura: Esquema.caracter,
  dataHomologacao: Esquema.caracter,
  valorTotal: Esquema.numero,
  despesas: Esquema.objeto([
    exercicio: Esquema.caracter,
    despesa: Esquema.caracter,
    valorEstimado: Esquema.numero,
    saldoDespesa: Esquema.numero,
    diferenca: Esquema.numero
  ]),
  itens: Esquema.objeto([
    numero: Esquema.inteiro,
    descricao: Esquema.caracter,
    tipoMaterial: Esquema.caracter,
    quantidade: Esquema.numero,
    vlrUnit: Esquema.numero,
    vlrTotal: Esquema.numero,
  ]),
  participantes: Esquema.objeto([
    cnpjEntidadePart: Esquema.caracter,
    nomeEntidadePart: Esquema.caracter
  ]),
  assinantes: Esquema.objeto([
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    funcao: Esquema.caracter
  ]),
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteItens = Dados.compras.v1.processosAdministrativos.itens;
fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
fonteDespesas = Dados.compras.v1.processosAdministrativos.despesas;
fonteGruposAssinantes = Dados.contratos.v1.gruposAssinantes;
fonteDotacao = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
fonteMovEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho
fonteRegistros = Dados.contabilidade.v1.registrosExtratoDespesas;
fonteEncerramentoPeriodo = Dados.contabilidade.v1.encerramentoPeriodo;

pEntidade = parametros.pEntidade.selecionado
pTipoPeriodo = parametros.pTipoPeriodo.selecionado?.valor
pDataInicial = parametros.pDataInicial.valor
pDataFinal = parametros.pDataFinal.valor
pModalidade = parametros.pModalidade.selecionados
pTipo = parametros.pTipo.selecionados?.valor
pStatus = parametros.pStatus.selecionados?.valor
pListarDespesas = parametros.pListarDespesas.selecionado.valor
pListarItens = parametros.pListarItens.selecionado.valor
pListarParticipantes = parametros.pListarParticipantes.selecionado.valor
pSituacaoDespesa = parametros.pSituacaoDespesa.selecionado?.valor
pRegistroDePreco = parametros.pRegistroDePreco.selecionado?.valor
pAssinatura = parametros.pAssinatura.selecionado

if(pSituacaoDespesa == "COM_DESPESAS_SEM_SALDO_ATUALIZADO"){
  if (pDataInicial.ano != pDataFinal.ano) {
    suspender "Para filtrar os Proc. Adm. c/ Despesas sem Saldo Suficiente Atualizado é necessario que o os parâmetros Data Inicial e Data Final sejam do mesmo exericio"
  } else {
    encerramento = fonteEncerramentoPeriodo.busca(criterio: "exercicio.ano = $pDataFinal.ano and entidade.id = $contextoExecucao.idEntidade", ordenacao: "data desc",campos: "entidade(nome), status, exercicio(ano), data", primeiro: true)
    if (encerramento) {
      if ((encerramento.status != "PERIODO_ABERTO") && (encerramento.data.format("dd/MM") == "31/12")) {
        suspender "Para filtrar os Proc. Adm. c/ Despesas sem Saldo Suficiente Atualizado é necessario que exercício dos parâmetros Data Inicial e Data Final esteja aberto"
      }
    }   
  }
}

assinantes = []

if(pAssinatura){
  fonteGruposAssinantes.busca(criterio:"grupoAssinatura.id = $pAssinatura", ordenacao:"ordem asc", campos: "ordem, grupoAssinatura(nome), responsavel(pessoa(nome), funcao)").each{ itemAssinantes ->
    assinantes << [
      nome: itemAssinantes.responsavel.pessoa.nome.toUpperCase(),
      cpfCnpj: itemAssinantes.responsavel.pessoa.cpfCnpj,
      funcao: itemAssinantes.responsavel.funcao
    ]
  }
}

criterio = "entidade.id = $pEntidade"

if(pTipoPeriodo.equals("DATA_REGISTRO")){
  criterio += " and dataProcesso >= ${pDataInicial.format('yyyy-MM-dd')} and dataProcesso <= ${pDataFinal.format('yyyy-MM-dd')}"
} else if (pTipoPeriodo.equals("DATA_ABERTURA")) {
  dataInicial = pDataInicial.format("yyyy-MM-dd'T'00:00:00")
  dataFinal = pDataFinal.format("yyyy-MM-dd'T'23:59:59")
  criterio += " and formaContratacao.dataAberturaEnvelope >= ${dataInicial} and formaContratacao.dataAberturaEnvelope <= ${dataFinal}"
}

if(pModalidade){
  criterio += " and formaContratacao.modalidade.sigla in ('${pModalidade.join("','")}')"
}

if(pTipo){
  if (!pTipo.contains("NAO_DEFINIDA")) {
    criterio += " and formaContratacao.tipoContratacao in ('${pTipo.join("','")}')"
  } else if (pTipo.size() > 1) {
    criterio += " and (formaContratacao.tipoContratacao in ('${pTipo.minus("NAO_DEFINIDA").join("','")}') or formaContratacao.tipoContratacao is null)"
  } else {
    criterio += " and formaContratacao.tipoContratacao is null"
  }
}

status = ["EM_EDICAO", "AG_PARECER_CONTABIL", "AG_AUTORIZACAO", "AG_FORMALIZACAO", "AG_PARECER_JURIDICO_INICIAL", "AG_PUBLICACAO_EDITAL", "AG_JULGAMENTO", "AG_PARECER_JURIDICO_FINAL", "AG_ADJUDICACAO", "AG_HOMOLOGACAO", "HOMOLOGADO"]
if (pStatus) {
  status = status.intersect(pStatus)
}
criterio += " and situacao in ('${status.join("','")}')"
if (pRegistroDePreco == "NAO") {
  criterio += " and formaContratacao.registroPreco = false"
}

Dados.compras.v1.entidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = formataCpfCnpj(itemEntidades.cnpj);
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = formataCep(itemEntidades.cep);
  entidade_telefone = formataTelefone(itemEntidades.telefone);
  entidade_email = itemEntidades?.email ?: null;
  entidade_site = itemEntidades?.site ?: null;
}

mapaProcessos = [:]
fonteProcessosAdministrativos.busca(criterio: criterio, campos: "situacao, numeroProcesso, formaContratacao(registroPreco, dataAberturaEnvelope, numeroSequencial, anoSequencial, modalidade(sigla, descricao), tipoContratacao, fundamentacaoLegal(ano, lei, artigo, inciso)), objeto, formaJulgamento(descricao), dataProcesso, valorTotalItens, parametroExercicio(exercicio)").each { itemProcessos ->
  
  dataHomologacao = getHomologacao(itemProcessos.id)
  
  if (pTipoPeriodo.equals("DATA_HOMOLOGACAO")) {
    if (!verificaData(dataHomologacao)) {
      return
    }
  }
  
  //imprimir itemProcessos
  chave = itemProcessos.id
  
  mapaProcessos[chave] = [
    processo: itemProcessos.numeroProcesso + "/" + itemProcessos.parametroExercicio.exercicio,
    licitacao: formataLicitacao(itemProcessos.formaContratacao),
    objeto: itemProcessos.objeto,
    formaJulgamento: Caracteres.capitaliza(itemProcessos.formaJulgamento.descricao),
    tipoProcesso: getTipoContratacao(itemProcessos.formaContratacao.tipoContratacao),
    modalidade: (itemProcessos.formaContratacao?.modalidade?.sigla && itemProcessos.formaContratacao?.modalidade?.descricao ? "${itemProcessos.formaContratacao.modalidade.sigla} - ${itemProcessos.formaContratacao.modalidade.descricao}" : "Não definido"),
    fundamentoLegal: formataFundamentoLegal(itemProcessos.formaContratacao.fundamentacaoLegal),
    dataRegistro: itemProcessos.dataProcesso.format("dd/MM/yyyy"),
    dataAbertura: itemProcessos.formaContratacao.dataAberturaEnvelope.format("dd/MM/yyyy"),
    dataHomologacao: dataHomologacao?.format("dd/MM/yyyy"),
    valorTotal: itemProcessos.valorTotalItens,
    assinantes: assinantes,
    entidade_cnpj: entidade_cnpj,
    entidade_bairro: entidade_bairro,
    entidade_endereco: entidade_endereco,
    entidade_cep: entidade_cep,
    entidade_numero: entidade_numero,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_nomeMunicipio: entidade_nomeMunicipio,  
    despesas: [],
    itens: [],
    participantes: []
    
  ]
}

mapaDespesa = [:];

if((pListarDespesas == "SIM") || (pSituacaoDespesa in ["SEM_DESPESAS", "COM_DESPESAS_SEM_SALDO_ATUALIZADO", "COM_DESPESAS_SEM_SALDO"])){
  
  mapaProcessos.keySet().collate(200).each { listId ->
    fonteDespesas.busca(criterio: "processoAdm.id in (${listId.join(',')})", campos: "id, valorEstimado, saldoDespesa, despesa(idDespesaCtb, entidade(id), id, numeroDespesa, mascara, recursoContabil(id, numeroFormatado, numero, descricao), parametroExercicio(exercicio)), processoAdm(id)").each { itemDespesas ->
      
      chave = itemDespesas.processoAdm.id
      
      saldoDespesa = itemDespesas.saldoDespesa
      valorEstimado = itemDespesas.valorEstimado
      
      
      if (pSituacaoDespesa == "COM_DESPESAS_SEM_SALDO_ATUALIZADO") {
        chaveSaldo = [id: itemDespesas.despesa.idDespesaCtb, recurso: itemDespesas.despesa.recursoContabil.numero];
        if (!mapaDespesa[chaveSaldo] && chaveSaldo.id != 0) {
          getSaldoAtualizado(itemDespesas.despesa)
        }
        saldoAtualizado = mapaDespesa[chaveSaldo]?.valorAtualizado
        saldoDespesa = saldoAtualizado ? saldoAtualizado : saldoDespesa
      }
      
      diferenca = valorEstimado - saldoDespesa
      
      if (pSituacaoDespesa in ["COM_DESPESAS_SEM_SALDO_ATUALIZADO", "COM_DESPESAS_SEM_SALDO"]) { 
        if (diferenca < 0) {
          return
        }
      }
      
      
      mapaProcessos[chave]["despesas"] << [
        exercicio: itemDespesas.despesa.parametroExercicio.exercicio,
        despesa: getDespesa(itemDespesas.despesa),
        valorEstimado: valorEstimado,
        saldoDespesa: saldoDespesa,
        diferenca: diferenca,
      ]
    }
  }
}

if(pListarDespesas == "SIM"){
  if (pSituacaoDespesa in ["COM_DESPESAS_SEM_SALDO_ATUALIZADO", "COM_DESPESAS_SEM_SALDO"]) {
    mapaProcessos = mapaProcessos.findAll { !it.value.despesas.isEmpty() }
  } else if (pSituacaoDespesa == "SEM_DESPESAS") {
    mapaProcessos = mapaProcessos.findAll { it.value.despesas.isEmpty() }
  }
}

if(pListarItens == "SIM"){
  mapaProcessos.keySet().collate(200).each { listId ->
    
    Dados.compras.v1.processoAdministrativoEntidadeParticipante.busca(criterio: "processoAdministrativo.id in (${listId.join(',')})",campos: "id, tipoinsercao, entidade(id, nome, sigla, cnpj), processoAdministrativo(id, numeroProcesso)").each { itemProcessoAdministrativoEntidadeParticipante ->
      chave = itemProcessoAdministrativoEntidadeParticipante.processoAdministrativo.id
      mapaProcessos[chave]["participantes"] << [
        nomeEntidadePart: itemProcessoAdministrativoEntidadeParticipante.entidade.nome,
        cnpjEntidadePart: formataCpfCnpj(itemProcessoAdministrativoEntidadeParticipante.entidade.cnpj)
      ]
      
    }
  }
}

if(pListarParticipantes == "SIM"){
  mapaProcessos.keySet().collate(200).each { listId ->
    fonteItens.busca(criterio: "configuracao.processoAdministrativo.id in (${listId.join(',')})", campos: "id, numero, quantidade, total, percentual, material(descricao, descricaoCompleta, classificacao, tipoMaterial, codigoMaterial, unidadeMedida(simbolo)), materialEspecificacao(descricao, descricaoCompleta, codigoEspecificacao), configuracao(valorUnitario, valorTotal, quantidade, situacao, tipoBeneficio, situacaoDivisao, processoAdministrativo(id))").each { itemItens ->
      chave = itemItens.configuracao.processoAdministrativo.id
      
      mapaProcessos[chave]["itens"] << [
        numero: itemItens.numero,
        descricao: itemItens.material.descricao,
        tipoMaterial: Caracteres.capitaliza(itemItens.material.tipoMaterial),
        quantidade: itemItens.quantidade,
        vlrUnit: itemItens.configuracao.valorUnitario,
        vlrTotal: itemItens.configuracao.valorTotal,
      ]
      
    }
  }
}


imprimir mapaProcessos
mapaProcessos.each { chave, valor ->
  fonte.inserirLinha(valor)
}

retornar fonte

def getSaldoAtualizado(pDespesa) {
  
  chaveSaldo = [id: pDespesa.idDespesaCtb, recurso: pDespesa.recursoContabil.numero];
  
  criterioSaldo = "exercicio.ano = $pDespesa.parametroExercicio.exercicio and despesa.id = $pDespesa.idDespesaCtb and entidade.id = $pDespesa.entidade.id and recurso.numero = '$pDespesa.recursoContabil.numero'"
  
  camposDotacao = "valorPrevisto, valorAlteracao, despesa(id), recurso(id, numero)";
  dadosDotacao = fonteDotacao.busca(campos: camposDotacao, criterio: criterioSaldo + " and tipoRegistro = 'ORCAMENTO'").each{ dotacao -> 
    
    chaveSaldo = [id: dotacao.despesa.id, recurso: dotacao.recurso.numero];
    
    if (mapaDespesa[chaveSaldo]) {
      mapaDespesa[chaveSaldo] << [
        valorAtualizado: mapaDespesa[chaveSaldo].valorAtualizado + (dotacao.valorPrevisto + dotacao.valorAlteracao)
      ]
    } else {
      mapaDespesa[chaveSaldo] = [
        valorAtualizado: (dotacao.valorPrevisto + dotacao.valorAlteracao)
      ]
    }
  }
  
  camposMovEmpenho = "empenho(id, data, despesa(id), recursoVinculo(recurso(numero))), valorEmpenhadoBruto, valorEmpenhadoAnulado"
  
  fonteMovEmpenho.busca(campos: camposMovEmpenho, criterio: criterioSaldo + " and tipoRegistro = 'EMPENHO'").each { mov -> 
    chaveSaldo = [id: mov.empenho.despesa.id, recurso: mov.empenho.recursoVinculo.recurso.numero];
    if (mapaDespesa[chaveSaldo]) {
      mapaDespesa[chaveSaldo] << [
        valorAtualizado: mapaDespesa[chaveSaldo].valorAtualizado - (mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado)
      ]
    } 
  }
  
  bloqueio = 0
  fonteRegistros.busca(campos: "valor, tipoRegistro", criterio: criterioSaldo + " and tipoRegistro in ('DESBLOQUEIO', 'BLOQUEIO')").each{ itemRegistros ->
    
    if (itemRegistros.tipoRegistro.key == "BLOQUEIO") {
      bloqueio -= itemRegistros.valor
    } else {
      bloqueio += itemRegistros.valor
    }
  }
  if (mapaDespesa[chaveSaldo]) {
    mapaDespesa[chaveSaldo] << [
      valorAtualizado: mapaDespesa[chaveSaldo].valorAtualizado + bloqueio
    ]
  }
}



def formataLicitacao(pLicitacao) {
  licitacao = ""
  
  if (pLicitacao.numeroSequencial) {
    licitacao = pLicitacao.numeroSequencial
    if (pLicitacao.anoSequencial) {
      licitacao += "/$pLicitacao.anoSequencial"
    }
    if (pLicitacao.modalidade.sigla) {
      licitacao += " $pLicitacao.modalidade.sigla"
    } 
  }
  return licitacao
}

def getTipoContratacao(pTipo){
  
  switch(pTipo) {
    case "LICITACAO": return "Licitação";
    break;
    case "CONTRATACAO_DIRETA": return "Contratação Direta";
    break
    case "ADESAO_REGISTRO_PRECO": return "Adesão à ata de registro de preços";
    break
    case "CHAMADA_PUBLICA_CREDENCIAMENTO": return "Chamada pública / credenciamento";
    break
    default: return "Não Definida"
    break;
  }
}

def formataFundamentoLegal(pFundamento) {
  
  fundamentoFormat = ""
  if (pFundamento.lei) {
    fundamentoFormat += "Lei $pFundamento.lei"
    if (pFundamento.ano) {
      fundamentoFormat += "/$pFundamento.ano"
    }
    if (pFundamento.artigo) {
      fundamentoFormat += ", Art.$pFundamento.artigo"
    }
    if (pFundamento.inciso) {
      fundamentoFormat += ", $pFundamento.inciso"
    }
  }
  return fundamentoFormat
}

def getHomologacao(pProcesso) {
  fonteAtosFinais = Dados.compras.v1.processosAdministrativos.atosFinais;
  dhAto = fonteAtosFinais.busca(criterio: "processoAdministrativo.id = $pProcesso and tipoAto in ('HOMOLOGACAO_RATIFICACAO', 'HOMOLOGACAO_E_ADJUDICACAO')", ordenacao: "dhAto desc", campos: "dhAto", primeiro: true)?.dhAto
  if (dhAto.ano == 1800) {
    return null
  }
  return dhAto
}

def formataMascara(pMascara) {
  return "${pMascara[0..1]}.${pMascara[2..4]}.${pMascara[5..6]}.${pMascara[7..9]}.${pMascara[10..13]}.${pMascara[14..17]}.${pMascara[18..18]}.${pMascara[19..19]}.${pMascara[20..21]}.${pMascara[22..23]}.${pMascara[24..25]}"
}

def getDespesa(pDespesa) {
  despesa = ""
  mascara = formataMascara(pDespesa.mascara)
  numeroDespesa = pDespesa.numeroDespesa
  numeroRecruso = pDespesa.recursoContabil.numeroFormatado
  descricaoRecurso = pDespesa.recursoContabil.descricao
  
  recurso = ""
  if (numeroRecruso) {
    recurso = "${numeroRecruso} - ${descricaoRecurso}"
  }
  
  if (numeroDespesa && numeroDespesa != 0) {
    despesa = "${pDespesa.numeroDespesa} - "
  }
  if (mascara) {
    despesa += "${mascara}"
  }
  if (mascara && recurso) {
    despesa += "."
  }
  if (recurso) {
    despesa += recurso
  }
  return despesa
}

def verificaData(pData) {
  if (!pData || pData.ano() == 1800) {
    return false
  }
  
  return (pData >= pDataInicial) && (pData < pDataFinal + 1.dia)
  
}



def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj) {
    if (pCpfCnpj.length() == 11) {
      return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return ""
}

def formataCep(pCep) {
  if (pCep) {
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}

def formataTelefone(pTelefone) {
  if (pTelefone) {
    if (pTelefone.length() == 10) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    } else if (pTelefone.length() == 11) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
}