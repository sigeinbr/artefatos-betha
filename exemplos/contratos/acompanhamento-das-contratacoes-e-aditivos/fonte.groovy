esquema = [
  tipoLinha              : Esquema.caracter,
  entidadeNome           : Esquema.caracter,
  tipoInstrumento        : Esquema.caracter,
  tipoObjeto             : Esquema.caracter,
  tiposResumo            : Esquema.caracter,
  termo                  : Esquema.caracter,
  fundamentoLegal        : Esquema.caracter,
  fornecedor             : Esquema.caracter,
  dataVencimento         : Esquema.data,
  processoAdministrativo : Esquema.caracter,
  possuiAditivo          : Esquema.caracter,
  objeto                 : Esquema.caracter,
  responsaveis           : Esquema.caracter,
  aditivosQtde           : Esquema.caracter,
  aditivosResumo         : Esquema.caracter,
  aditivoTermo           : Esquema.caracter,
  aditivoDataAssinatura  : Esquema.data,
  aditivoDataAditivo     : Esquema.data,
  aditivoDataFinalNova   : Esquema.data,
  grupo1                 : Esquema.caracter,
  grupo1Rotulo           : Esquema.caracter,
  grupo2                 : Esquema.caracter,
  grupo2Rotulo           : Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

pEntidade                = parametros.pEntidade?.selecionados?.valor 
pDataInicialVencimento   = parametros.pDataInicialVencimento?.valor?.format("yyyy-MM-dd")
pDataFinalVencimento     = parametros.pDataFinalVencimento?.valor?.format("yyyy-MM-dd")

pTipoInstrumento         = parametros.pTipoInstrumento?.selecionados?.valor
pFundamentoLegal         = parametros.fundamentoLegal?.selecionados?.valor
pProcessoAdministrativo  = parametros.pProcesso?.selecionados?.valor
pTipoObjeto              = parametros.pTipoObjeto?.selecionados?.valor
pResponsavel             = parametros.pResponsavel?.selecionados?.valor
pTipoResponsavel         = parametros.pTipoResponsavel?.selecionado?.valor
pSituacao                = parametros.pSituacao?.selecionados?.valor
pQuebra1                 = parametros.pQuebra1?.selecionado?.valor
pQuebra2                 = parametros.pQuebra2?.selecionado?.valor
pExibir                  = parametros.pExibir?.selecionados?.valor ?: []


exibirObjeto      = pExibir.contains("OBJETO")
exibirAditivos    = pExibir.contains("ADITIVOS")
exibirFundamento  = pExibir.contains("FUNDAMENTO")
exibirResponsavel = pExibir.contains("RESPONSAVEL")
exibirInstrumento = pExibir.contains("INSTRUMENTO")
exibirTipoObjeto  = pExibir.contains("TIPO_OBJETO")

rotulos = [
  INSTRUMENTO: "Tipo de Instrumento", 
  OBJETO: "Tipo de Objeto", 
  FUNDAMENTO: "Fundamento Legal"
]

tiposObjeto = [
  COMPRAS_SERVICOS              : "Compras e Serviços",
  OBRAS_SERVICOS                : "Obras e Serviços de Engenharia",
  LOCACAO                       : "Locação (Obrigações)",
  ALIENACAO                     : "Alienação de bens",
  CONCESSAO                     : "Concessão",
  PERMISSAO                     : "Permissão",
  CESSAO_DIREITOS               : "Cessão de Direitos",
  CONCURSO                      : "Concurso",
  LOCACAO_DIREITOS              : "Locação (Direitos)",
  SEGUROS_OBRIGACOES            : "Seguros (Obrigações)",
  SEGUROS_DIREITOS              : "Seguros (Direitos)",
  CONTRATO_RATEIO               : "Contrato de rateio (Consórcios públicos)",
  OUTROS_DIREITOS               : "Outros Direitos",
  OUTRAS_OBRIGACOES             : "Outras Obrigações",
  AQUISICAO_BENS                : "Aquisição de bens",
  PRESTACAO_SERVICOS            : "Prestação de serviços",
  CONTRATO_TECNOLOGIA_INFORMACAO: "Contratação de Tecnologia da Informação e de Comunicação",
  TECNICO_CIENTIFICO_ARTISTICO  : "Trabalho técnico, científico ou artístico"
]

filtroBase = "entidade.id in (${pEntidade.join(", ")})"

if(pTipoInstrumento){
  filtroBase += " and tipoInstrumento.id in (${pTipoInstrumento.join(",")})"
}

if(pFundamentoLegal){
  filtroBase += " and fundamentacaoLegal.id in (${pFundamentoLegal.join(",")})"
}

if(pProcessoAdministrativo){
  filtroBase += " and processoAdministrativo.idProcessoAdministrativo in (${pProcessoAdministrativo.join(",")})"
}

if(pTipoObjeto){
  filtroBase += " and tipoObjeto.id in (${pTipoObjeto.join(",")})"
}

if(pSituacao){
  filtroBase += " and situacao in ('${pSituacao.join("','")}')"
}

filtroPeriodo = filtroBase

if(pDataInicialVencimento){
  filtroPeriodo += " and dataFimVigencia >= ${pDataInicialVencimento}"
}

if(pDataFinalVencimento){
  filtroPeriodo += " and dataFimVigencia <= ${pDataFinalVencimento}"
}

mapContratos = [:]

camposContratacao = "processoAdministrativo.idProcessoAdministrativo, id, numeroTermo, ano, sequencial, entidade(nome), tipoInstrumento(descricao), fundamentoLegal(lei, ano, artigo, inciso), fornecedor(pessoa(nome)), dataFimVigencia, processoAdministrativo(id, numeroProcesso), tipoObjeto.tipoObjeto, processoAdministrativo.parametroExercicio.exercicio, objetoContratacao, ataRegistroPreco(numeroAta, parametroExercicio(exercicio))"


Dados.contratos.v1.contratacoes.busca(campos: camposContratacao, criterio: filtroPeriodo).each { itemContrato ->
  mapContratos[itemContrato.id] = itemContrato
}

filtroAditivoPeriodo = "entidade.id in (${pEntidade.join(",")}) and dataFinalNova is not null"

if(pDataInicialVencimento){
  filtroAditivoPeriodo += " and dataFinalNova >= ${pDataInicialVencimento}"
}

if(pDataFinalVencimento){
  filtroAditivoPeriodo += " and dataFinalNova <= ${pDataFinalVencimento}"
}


idsPorAditivo = []

Dados.contratos.v1.contratacoes.aditivos.busca(campos: "contratacao(id)", criterio: filtroAditivoPeriodo).each { itemAditivos ->
  if(!mapContratos.containsKey(itemAditivos.contratacao.id)){
    idsPorAditivo << itemAditivos.contratacao.id
  }
}

if(idsPorAditivo){
  Dados.contratos.v1.contratacoes.busca(campos: camposContratacao, criterio: "${filtroBase} and id in (${idsPorAditivo.unique().join(",")})").each { itemContratos ->
    mapContratos[itemContratos.id] = itemContratos
  }
}

if(!mapContratos){
  return fonte
}

mapResponsaveisPorContrato = [:]

if(pResponsavel || pTipoResponsavel || exibirResponsavel){
  mapContratos.keySet().toList().collate(200).each{ lote ->
    Dados.contratos.v1.contratacoes.responsaveis.busca(campos: "contratacao(id), responsavel(id, pessoa(nome)), tipoResponsavelContrato(id, classificacao, descricao)", criterio: "contratacao.id in (${lote.join(",")})").each { itemResponsaveis ->
      chave = itemResponsaveis.contratacao.id
      
      if(!mapResponsaveisPorContrato[chave]){
        mapResponsaveisPorContrato[chave] = []
      }
      
      mapResponsaveisPorContrato[chave] << itemResponsaveis
    }
  }
}

if (pResponsavel || pTipoResponsavel) {
  // Renomeado a variável interna para 'contrato' para maior clareza
  mapContratos = mapContratos.findAll { id, contrato ->
    (mapResponsaveisPorContrato[id] ?: []).any { r -> 
      (!pResponsavel || pResponsavel.contains(r.responsavel?.id.toString())) && 
      (!pTipoResponsavel || pTipoResponsavel == r.tipoResponsavelContrato?.classificacao?.toString())
    }
  }
  
  if(!mapContratos){
    return fonte
  }
}

mapAditivosPorContrato = [:]

mapContratos.keySet().toList().collate(200).each{ lote ->
  Dados.contratos.v1.contratacoes.aditivos.busca(campos: "id, sequencial, contratacao(id), dataAditivo, dataAssinatura, dataFinalNova", criterio: "contratacao.id in (${lote.join(",")})").each { itemAditivos ->
    chave = itemAditivos.contratacao.id
    if(!mapAditivosPorContrato[chave]){
      mapAditivosPorContrato[chave] = []
    }
    mapAditivosPorContrato[chave] << itemAditivos
  }
}

linhas = []

mapContratos.each{ chave, valor ->
  aditivos = (mapAditivosPorContrato[chave] ?: []).sort { it.dataAditivo }
  prazos   = aditivos.findAll { validaData(it.dataFinalNova) != null }
  
  vencimento = prazos ? prazos.collect { it.dataFinalNova }.max() : validaData(valor.dataFimVigencia)
  
  if(vencimento == null){
    return
  }
  
  vencimentoFormatado = vencimento.format("yyyy-MM-dd")
  
  if(pDataInicialVencimento && vencimentoFormatado < pDataInicialVencimento){
    return
  }
  
  if(pDataFinalVencimento   && vencimentoFormatado > pDataFinalVencimento){
    return
  }

  fundamentoLegal = ""
  if(valor.fundamentoLegal?.lei){
    fundamentoLegal = "${valor.fundamentoLegal.lei}"
    
    if(valor.fundamentoLegal.ano){
      fundamentoLegal += "/${valor.fundamentoLegal.ano}"
    }
    
    if(valor.fundamentoLegal.artigo){
      fundamentoLegal += ", Art. ${valor.fundamentoLegal.artigo}"
    }
    
    if(valor.fundamentoLegal.inciso){
      fundamentoLegal += ", ${valor.fundamentoLegal.inciso}"
    }
  }
  
  descObjeto = tiposObjeto[valor.tipoObjeto?.tipoObjeto] ?: "Não informado"
  valores = [INSTRUMENTO: valor.tipoInstrumento?.descricao, OBJETO: descObjeto, FUNDAMENTO: fundamentoLegal]
  segundaQuebra = (pQuebra2 && pQuebra2 != pQuebra1) ? pQuebra2 : null
  
  ata = valor.ataRegistroPreco
  descTermo = ""
  
  if(valor.numeroTermo){
    descTermo = valor.ano ? "${valor.numeroTermo}/${valor.ano}" : "${valor.numeroTermo}"
  }else if(ata?.numeroAta){
    anoAta = ata.parametroExercicio?.exercicio ?: valor.ano
    descTermo = anoAta ? "${ata.numeroAta}/${anoAta}" : "${ata.numeroAta}"
  }else{
    descTermo = valor.sequencial ? "${valor.sequencial}" : ""
  }
  
  descResponsaveis = exibirResponsavel ? (mapResponsaveisPorContrato[chave] ?: []).collect { responsavelContrato ->
    nome = formatoTexto(responsavelContrato.responsavel?.pessoa?.nome)
    tipo = responsavelContrato.tipoResponsavelContrato?.descricao
    nome ? (tipo ? "${tipo}: ${nome}" : nome) : null
  }.findAll { it }.join("     ") : null
  
  partesTipos = []
  if(exibirInstrumento && valor.tipoInstrumento?.descricao){
    partesTipos << "Tipo de Instrumento: ${valor.tipoInstrumento.descricao}"
  }
  
  if(exibirTipoObjeto){
    partesTipos << "Tipo de Objeto: ${descObjeto}"
  }
  
  tiposResumo = partesTipos.join("     ")
  
  resumoAditivos = aditivos.collect { aditivo ->
    
    partes = ["Aditivo ${aditivo.sequencial ?: ''}".trim()]
    if(validaData(aditivo.dataAssinatura)){
      partes << "assinatura ${aditivo.dataAssinatura.format("dd/MM/yyyy")}"
    }
    
    if(validaData(aditivo.dataAditivo)){
      partes << "dt. aditivo ${aditivo.dataAditivo.format("dd/MM/yyyy")}"
    }
    
    if(validaData(aditivo.dataFinalNova)){
      partes << "novo venc. ${aditivo.dataFinalNova.format("dd/MM/yyyy")}"
    }
    
    partes.join(", ")
    
  }.join(" | ")
  
  linhas << [
    aditivos  : aditivos,
    vencimento: vencimento,
    ordem     : vencimentoFormatado,
    linha: [
      tipoLinha             : "C",
      entidadeNome          : valor.entidade?.nome,
      termo                 : descTermo,
      fundamentoLegal       : exibirFundamento ? fundamentoLegal : null,
      fornecedor            : formatoTexto(valor.fornecedor?.pessoa?.nome)?.toUpperCase(),
      dataVencimento        : vencimento,
      processoAdministrativo: valor.processoAdministrativo?.numeroProcesso?.toString() + "/" + valor?.processoAdministrativo?.parametroExercicio?.exercicio?.toString(),
      possuiAditivo         : aditivos ? "Sim" : "Não",
      objeto                : exibirObjeto ? formatoTexto(valor.objetoContratacao) : null,
      responsaveis          : descResponsaveis ?: null,
      aditivosQtde          : "${aditivos.size()}",
      aditivosResumo        : resumoAditivos ?: null,
      grupo1                : pQuebra1 ? (valores[pQuebra1] ?: "Não informado") : "",
      grupo1Rotulo          : pQuebra1 ? rotulos[pQuebra1] : "",
      grupo2                : segundaQuebra ? (valores[segundaQuebra] ?: "Não informado") : "",
      grupo2Rotulo          : segundaQuebra ? rotulos[segundaQuebra] : "",
      tipoInstrumento       : exibirInstrumento ? valor.tipoInstrumento?.descricao : null,
      tipoObjeto            : exibirTipoObjeto ? descObjeto : null,
      tiposResumo           : tiposResumo ?: null,
    ]
  ]
}

linhas = linhas.sort { a, b ->
  (a.linha.entidadeNome <=> b.linha.entidadeNome) ?:
  (a.linha.grupo1 <=> b.linha.grupo1) ?:
  (a.linha.grupo2 <=> b.linha.grupo2) ?:
  (a.ordem <=> b.ordem)
}

linhas.each { item ->
  fonte.inserirLinha(item.linha)
  
  if(exibirAditivos){
    item.aditivos.each{ aditivoObj ->
      fonte.inserirLinha([
        tipoLinha            : "A",
        entidadeNome         : item.linha.entidadeNome,
        tipoInstrumento      : item.linha.tipoInstrumento,
        tipoObjeto           : item.linha.tipoObjeto,
        termo                : item.linha.termo,
        dataVencimento       : item.vencimento,
        aditivoTermo         : aditivoObj.sequencial != null ? "${aditivoObj.sequencial}" : "",
        aditivoDataAssinatura: validaData(aditivoObj.dataAssinatura),
        aditivoDataAditivo   : validaData(aditivoObj.dataAditivo),
        aditivoDataFinalNova : validaData(aditivoObj.dataFinalNova),
        grupo1               : item.linha.grupo1,
        grupo1Rotulo         : item.linha.grupo1Rotulo,
        grupo2               : item.linha.grupo2,
        grupo2Rotulo         : item.linha.grupo2Rotulo
      ])
    }
  }
}

// FUNÇÕES AUXILIARES
def validaData(data){
  return (data == null || data.format("yyyy-MM-dd") < "1900-01-01") ? null : data 
}

def formatoTexto(texto){
  return texto == null ? null : texto.toString().replaceAll("[\r\n]+", " ").replaceAll(" {2,}", " ").trim()
}

return fonte