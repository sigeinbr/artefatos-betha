getValorPorExtenso = importar("valor_por_extenso").getValorPorExtenso

esquema = [
  nomePessoa           : Esquema.caracter,
  cpfPessoa			   : Esquema.caracter,
  rgPessoa 			   : Esquema.caracter,
  periodo              : Esquema.caracter,
  resumoDiasRelatorio  : Esquema.caracter,
  totalLiquido         : Esquema.inteiro,
  totalDiasAverbado    : Esquema.inteiro,
  
  dataEmissaoPorExtenso: Esquema.caracter,
  valorPorExtenso      : Esquema.caracter,
  
  assinatura1          : Esquema.caracter,
  assinatura2          : Esquema.caracter,
  assinatura3          : Esquema.caracter,
  
  frequenciaDias       : Esquema.lista(Esquema.objeto([
    ano         : Esquema.caracter,
    bruto       : Esquema.inteiro,
    afastamento : Esquema.inteiro,
    tempoLiquido: Esquema.inteiro
  ])),
  
  cargosOcupados       : Esquema.lista(Esquema.objeto([
    numeroMatricula: Esquema.caracter,
    dataInicio     : Esquema.caracter,
    dataFinal      : Esquema.caracter,
    cargo          : Esquema.caracter,
    cbo            : Esquema.caracter
  ]))
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteAfastamentos = Dados.pessoal.v2.afastamentos;
fonteTipoAfastamento = Dados.pessoal.v2.tipoAfastamento;
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;


cidadeEntidade = null

fonteEntidades.busca(campos: "municipio(nome)").each { entidade ->
  cidadeEntidade = entidade.municipio.nome
}


pDataEmissao = parametros.dataEmissao.valor
pFuncionarios = parametros.funcionarios.selecionados
pessoaFisica = parametros.pessoaFisica.selecionado
assinatura1 = parametros.assinatura1.valor
assinatura2 = parametros.assinatura2.valor
assinatura3 = parametros.assinatura3.valor


hoje = Datas.hoje()

if(!pDataEmissao){
  pDataEmissao = hoje
}

criterioMatricula = "tipo = 'ESTAGIARIO'"

if(pessoaFisica){
  criterioMatricula += " and pessoa.cpf = '$pessoaFisica'"
}

if(pFuncionarios){
  criterioMatricula += " and id in (${pFuncionarios.join(', ')})"
}

cargosOcupados = []
mapAfastamentos = [:]
mapFrequencia = [:]
bissextos = [1940, 1944, 1948, 1952, 1956, 1960, 1964, 1968, 1972, 1976, 1980, 1984, 1988, 1992, 1996, 2000, 2004, 2008, 2012, 2016, 2020, 2024, 2028, 2032, 2036, 2040, 2044, 2048, 2052, 2056, 2060, 2064, 2068, 2072, 2076, 2080, 2084, 2088, 2092, 2096]

dataInicioContrato = Date.parse("yyyy-MM-dd", '3000-01-01')
dataFimContrato = Date.parse("yyyy-MM-dd", '1800-12-31')

valida = false

dadosMatriculas = fonteMatriculas.busca(campos: "id, pessoa(id, nome, cpf), dataInicioContrato, codigoMatricula(numero, contrato), estagiario(cargo(cbo(codigoClassificacao), descricao), dataFinal)", criterio: criterioMatricula).each{ itemMatriculas ->
  
  imprimir itemMatriculas
  
  idPessoa = itemMatriculas.pessoa.id
  idMatricula = itemMatriculas.id
  valida = true
  rg = fontePessoaFisica.busca(criterio: "id = $idPessoa", campos: "numeroRgIdentidade").collect{it.numeroRgIdentidade}[0]
  
  dataRescisao = getRescisaoAntecipada(idMatricula)
  dataFinalContrato = itemMatriculas.estagiario.dataFinal
  
  if(dataRescisao && (dataRescisao < dataFinalContrato)){
    //imprimir 'entrou1'
    dataFinalContrato = dataRescisao
  }
  
  if(dataInicioContrato == Date.parse("yyyy-MM-dd", '3000-01-01')){
    //imprimir 'entrou2'
    primeiraData = itemMatriculas.dataInicioContrato.format("dd/MM/yyyy")
  }
  
  if(itemMatriculas.dataInicioContrato > dataFimContrato){
    //imprimir 'entrou3'
    dataInicioContrato = itemMatriculas.dataInicioContrato
    dataFimContrato = dataFinalContrato
  }
  
  if(itemMatriculas.dataInicioContrato < dataInicioContrato){
    //imprimir 'entrou4'
    dataInicioContrato = itemMatriculas.dataInicioContrato
  }
  
  if(dataFinalContrato < dataFimContrato){
    //imprimir 'entrou5'
    dataFimContrato = dataFinalContrato
  }
  
  if(dataFimContrato > pDataEmissao){
    //imprimir 'entrou6'
    dataFimContrato = pDataEmissao
  }
  
  dataInicioContratoFormat = dataInicioContrato.format("yyyy-MM-dd")
  dataFimContratoFormat = dataFimContrato.format("yyyy-MM-dd")
  
  //dataInicioContrato = Date.parse("yyyy-MM-dd", '2020-06-01')
  //dataFimContrato = Date.parse("yyyy-MM-dd", '2025-10-10')
  
  
  //SE DATA DE INICIO E FIM DO CONTRATO É NO MESMO ANO
  if(dataInicioContrato.ano == dataFimContrato.ano){
    chave = dataInicioContrato.ano
    
    if(mapFrequencia[chave]){
      mapFrequencia[chave].bruto += dataInicioContrato.diferencaDias(dataFimContrato)
        } else {
      mapFrequencia[chave] = [
        ano: chave,
        bruto: dataInicioContrato.diferencaDias(dataFimContrato),
        afastamento: 0,
        tempoLiquido: 0,
      ]
    }
    
    
  }else{ //SE DATA DE INICIO E FIM DO CONTRATO SÃO EM ANOS DIFERENTES
    for(i = dataInicioContrato.ano; i <= dataFimContrato.ano; i++){
      chave = i
      if(dataInicioContrato.ano == i){
        dataInicio = dataInicioContrato
        dataFim = Date.parse("yyyy-MM-dd", "${i+1}-01-01") //PARA FECHAR OS 365 DIAS, PEGA O DIA SEGUINTE AO FINAL DO PERÍODO
        if(mapFrequencia[chave]){
          mapFrequencia[chave].bruto += dataInicio.diferencaDias(dataFim)
            } else {
          mapFrequencia[chave] = [
            ano: chave,
            bruto: dataInicio.diferencaDias(dataFim),
            afastamento: 0,
            tempoLiquido: 0,
          ]
        }
        
        
      }else if(dataFimContrato.ano == i){
        dataInicio = Date.parse("yyyy-MM-dd", "${i-1}-12-31")//PARA FECHAR OS 365 DIAS, PEGA O DIA ANTERIOR AO INICIO DO PERÍODO
        dataFim = dataFimContrato
        
        if(mapFrequencia[chave]){
          mapFrequencia[chave].bruto += dataInicio.diferencaDias(dataFim)
            } else {
          mapFrequencia[chave] = [
            ano: chave,
            bruto: dataInicio.diferencaDias(dataFim),
            afastamento: 0,
            tempoLiquido: 0,
          ]
        }
        
      }else{
        
        if(mapFrequencia[chave]){
          mapFrequencia[chave].bruto += bissextos.contains(i) ? 366 : 365
            } else {
          mapFrequencia[chave] = [
            ano: chave,
            bruto: bissextos.contains(i) ? 366 : 365,
            afastamento: 0,
            tempoLiquido: 0,
          ]
        }             
      }
      imprimir mapFrequencia
    }
  }
  
  cargosOcupados << [
    numeroMatricula : itemMatriculas.codigoMatricula.numero + ' - ' + itemMatriculas.codigoMatricula.contrato,
    dataInicio      : itemMatriculas.dataInicioContrato.format("dd/MM/yyyy"),
    dataFinal       : dataFinalContrato.format("dd/MM/yyyy"),
    cargo           : itemMatriculas.estagiario.cargo.descricao,
    cbo             : itemMatriculas.estagiario.cargo.cbo.codigoClassificacao
  ]
  
  //imprimir mapFrequencia
  
  dadosAfastamentos = fonteAfastamentos.busca(criterio: "matricula.id = $idMatricula and inicioAfastamento >= $dataInicioContratoFormat and fimAfastamento <= $dataFimContratoFormat", campos: "matricula(id), tipoAfastamento(id), quantidade, unidade, fimAfastamento, inicioAfastamento").each{ itemAfastamentos ->
    
    //imprimir itemAfastamentos
    
    idTipoAfastamento = itemAfastamentos.tipoAfastamento.id
    
    descontaTempo = fonteTipoAfastamento.busca(criterio: "id = $idTipoAfastamento").collect{it.perdeTempoServico}[0]
    
    if(descontaTempo){
      quantidade = itemAfastamentos.quantidade
      unidade = itemAfastamentos.unidade
      dataInicio = itemAfastamentos.inicioAfastamento
      dataFim = itemAfastamentos.fimAfastamento
      
      if(unidade == 'HORAS'){
        if(!mapAfastamentos[dataFim.ano]){
          mapAfastamentos[dataFim.ano] = [
            totalHoras: itemAfastamentos.quantidade,
            totalDias: 0
          ]
        }else{
          mapAfastamentos[dataFim.ano]['totalHoras'] += itemAfastamentos.quantidade
        }
      }else{
        if(!mapAfastamentos[dataFim.ano]){
          mapAfastamentos[dataFim.ano] = [
            totalDias: itemAfastamentos.quantidade,
            totalHoras: 0
          ]
        }else{
          mapAfastamentos[dataFim.ano]['totalDias'] += itemAfastamentos.quantidade
        }
      }
    }
    
  }
  
  //imprimir mapAfastamentos
  totalLiquido = 0
  mapFrequencia.each{chave, valor ->
    
    if(mapAfastamentos[chave]){
      mapFrequencia[chave]['afastamento'] = (mapAfastamentos[chave].totalDias + Math.floor((mapAfastamentos[chave].totalHoras) / 24)).toInteger()
      mapFrequencia[chave]['tempoLiquido'] = mapFrequencia[chave].bruto - mapFrequencia[chave].afastamento
    }else{
      mapFrequencia[chave]['tempoLiquido'] = mapFrequencia[chave].bruto
    }   
    
    
    totalLiquido += mapFrequencia[chave].tempoLiquido
    
  }
  
  valorPorExtenso = getValorPorExtenso(totalLiquido)
  
  mes = getMesPortugues(hoje)
  dataInicio = dataInicioContrato.format("dd/MM/yyyy")
  dataFim = dataFimContrato.format("dd/MM/yyyy")
  periodo = "De $primeiraData a $dataFim"
  nomePessoa = getNomeSocial(itemMatriculas.pessoa.id) ?: itemMatriculas.pessoa.nome
  cpfPessoa = formataCpfCnpj(itemMatriculas.pessoa.cpf)
  rgPessoa = rg  
}

//imprimir mapFrequencia
if(valida){
  //INSERIR LINHA
  fonte.inserirLinha(
    nomePessoa: nomePessoa,
    cpfPessoa: cpfPessoa,
    rgPessoa: rgPessoa,
    periodo: periodo,
    resumoDiasRelatorio: getResumoDias(totalLiquido.toInteger()),
    totalLiquido: totalLiquido.toInteger(),
    
    assinatura1: assinatura1 ? assinatura1 : "",
    assinatura2: assinatura2 ? assinatura2 : "",
    assinatura3: assinatura3 ? assinatura3 : "",
    
    dataEmissaoPorExtenso: "${cidadeEntidade}, ${hoje.formatar("dd")} de ${mes} de ${hoje.formatar("y")}",
    valorPorExtenso: valorPorExtenso,
    frequenciaDias: mapFrequencia.values(),
    cargosOcupados: cargosOcupados
  )
}


//FUNÇÕES RESERVADAS
def getRescisaoAntecipada(idMatricula){
  
  dataRescisao = fonteAfastamentos.busca(criterio: "matricula.id = $idMatricula and decorrente = 'RESCISAO'", campos: "matricula(id), decorrente, inicioAfastamento").collect{it.inicioAfastamento}[0]
  
  return dataRescisao
}

def formataCpfCnpj(pCpfCnpj){
  if(pCpfCnpj){
    if (pCpfCnpj.length() == 11) {
      return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return ""
}

def getResumoDias(totalDias){
  
  anos = Math.floor(totalDias / 365).toInteger()
  meses = Math.floor((totalDias % 365) / 30).toInteger()
  dias = Math.floor((totalDias % 365) % 30).toInteger()
  
  return "$totalDias dia(s), $anos ano(s), $meses mes(es) e $dias dia(s)"
}

def getMesPortugues(hoje){
  switch (hoje.formatar('MMMM')){
    case "January":
    return "Janeiro";
    case "February":
    return "Fevereiro";
    case "March":
    return "Março";
    case "April":
    return "Abril";
    case "May":
    return "Maio";
    case "June":
    return "Junho";
    case "July":
    return "Julho";
    case "August":
    return "Agosto";
    case "September":
    return "Setembro";
    case "October":
    return "Outubro";
    case "November":
    return "Novembro";
    case "December":
    return "Dezembro";
    default :
    return hoje.formatar('MMMM');
  }
}

retornar fonte

def getNomeSocial(idPessoa){
    nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}