// Componentes
getValorPorExtenso = importar("valor_por_extenso").getValorPorExtenso

// Esquema
esquema = [
  nomePessoa           				: Esquema.caracter,
  orgaoExpedidor       				: Esquema.caracter,
  rpps								: Esquema.caracter,
  rg                   				: Esquema.caracter,
  filiacao             				: Esquema.caracter,
  cargo                				: Esquema.caracter,
  dataAdmissao         				: Esquema.caracter,
  sexo                 				: Esquema.caracter,
  cpf                  				: Esquema.caracter,
  dataSaida            				: Esquema.caracter,
  lotacao              				: Esquema.caracter,
  pis 				   				: Esquema.caracter,
  dataNascimento 	   				: Esquema.caracter,
  codigoMatricula	   				: Esquema.caracter,
  cnpj				   				: Esquema.caracter,
  periodo              				: Esquema.caracter,
  resumoDiasRelatorio  				: Esquema.caracter,
  totalLiquido         				: Esquema.inteiro,
  totalDiasAverbado    				: Esquema.inteiro,
  dataEmissaoPorExtenso				: Esquema.caracter,
  valorPorExtenso      				: Esquema.caracter,
  assinatura1          				: Esquema.caracter,
  assinatura2          				: Esquema.caracter,
  assinatura3          				: Esquema.caracter,
  leiAposentadoria     				: Esquema.caracter,
  dataLeiAposentadoria 				: Esquema.caracter,
  campoPrimeiroPeriodoDestinacao	: Esquema.caracter,
  campoSegundoPeriodoDestinacao		: Esquema.caracter,
  enderecoEletronico 				: Esquema.caracter,
  observacoes						: Esquema.caracter,
  frequenciaDias       				: Esquema.lista(Esquema.objeto([
    ano         		  : Esquema.caracter,
    bruto       		  : Esquema.inteiro,
    faltas      		  : Esquema.inteiro,
    licencas    		  : Esquema.inteiro,
    licencasSemVencimento : Esquema.inteiro,
    suspensoes 			  : Esquema.inteiro,
    disponibilidade 	  : Esquema.inteiro,
    tempoLiquido		  : Esquema.inteiro
  ])),  
  listaPeriodosDeficienciaParcial : Esquema.lista(Esquema.objeto([
    inicio: Esquema.caracter,
    fim: Esquema.caracter,
    quantidadeDias: Esquema.caracter
  ])),
  listaPeriodosDeficienciaTotal : Esquema.lista(Esquema.objeto([
    inicio: Esquema.caracter,
    fim: Esquema.caracter,
    quantidadeDias: Esquema.caracter
  ])),
  listaPeriodosDeficienciaNaoInvalido : Esquema.lista(Esquema.objeto([
    inicio: Esquema.caracter,
    fim: Esquema.caracter,
    quantidadeDias: Esquema.caracter
  ])),
  descriminacaoFrequencia : Esquema.lista(Esquema.objeto([
    periodo 	  : Esquema.caracter,
    dias    	  : Esquema.inteiro,
    identificacao : Esquema.caracter
  ])),  
  cargosOcupados : Esquema.lista(Esquema.objeto([
    numeroMatricula: Esquema.caracter,
    dataInicio     : Esquema.caracter,
    dataFinal      : Esquema.caracter,
    cargo          : Esquema.caracter,
    cbo            : Esquema.caracter
  ])),
  listaAtividadesRisco : Esquema.lista(Esquema.objeto([
    cbo: Esquema.caracter,
    inicio: Esquema.caracter,
    fim: Esquema.caracter,
    quantidadeDias: Esquema.caracter
  ])),
  listaAtividadesEspeciais : Esquema.lista(Esquema.objeto([
    inicio: Esquema.caracter,
    fim: Esquema.caracter,
    quantidadeDias: Esquema.caracter
  ]))
]

// Fonte de Dados
fonte = Dados.dinamico.v2.novo(esquema)

fonteTempoServico = Dados.rh.v1.tempoServico
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteMatriculas = Dados.pessoal.v2.matriculas
fonteEntidades = Dados.suite.licenciamento.v1.entidades
fonteEntidade = Dados.pessoal.v2.entidade
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula
fonteExperienciaAnterior = Dados.rh.v1.experienciaAnterior;

// Parâmetros
listaIdFuncionario = []
listaDeficiencias = []
listaPeriodosParcial = []
listaPeriodosNaoInvalido = []
listaPeriodosTotal = []
listaAtividadesRisco = []
listaAtividadesEspeciais = []
listaAtividadesEspeciaisAux = []
listaIdFuncionario = parametros.funcionario.selecionados.valor.collect{ it.toLong() }


observacoes = parametros.pObservacoes.valor?:""
exibirExperienciaAnterior = parametros.exibirExperienciaAnterior.selecionado.toString().toBoolean()
dataEmissao = parametros.dataEmissao.valor
assinatura1 = parametros.assinatura1.valor
assinatura2 = parametros.assinatura2.valor
assinatura3 = parametros.assinatura3.valor
leiAposentadoria = parametros.leiAposentadoria.valor
dataLeiAposentadoria = parametros.dataLeiAposentadoria.valor != null ? Datas.formatar(parametros.dataLeiAposentadoria.valor, 'dd/MM/yyyy') : ""
inicioPrimeiroPeriodoDestinacao = parametros.inicioPrimeiroPeriodoDestinacao.valor != null ? Datas.formatar(parametros.inicioPrimeiroPeriodoDestinacao.valor, 'dd/MM/yyyy') : ""
fimPrimeiroPeriodoDestinacao = parametros.fimPrimeiroPeriodoDestinacao.valor != null ? Datas.formatar(parametros.fimPrimeiroPeriodoDestinacao.valor, 'dd/MM/yyyy') : ""
orgaoPrimeiroPeriodoDestinacao = parametros.orgaoPrimeiroPeriodoDestinacao.valor
inicioSegundoPeriodoDestinacao = parametros.inicioSegundoPeriodoDestinacao.valor != null ? Datas.formatar(parametros.inicioSegundoPeriodoDestinacao.valor, 'dd/MM/yyyy') : ""
fimSegundoPeriodoDestinacao = parametros.fimSegundoPeriodoDestinacao.valor != null ? Datas.formatar(parametros.fimSegundoPeriodoDestinacao.valor, 'dd/MM/yyyy') : ""
orgaoSegundoPeriodoDestinacao = parametros.orgaoSegundoPeriodoDestinacao.valor
enderecoEletronico = parametros.enderecoEletronico.valor
periodoDestinacao1 = "PERÍODO DE ${inicioPrimeiroPeriodoDestinacao} A ${fimPrimeiroPeriodoDestinacao} PARA APROVEITAMENTO NA ${orgaoPrimeiroPeriodoDestinacao}."
periodoDestinacao2 = "PERÍODO DE ${inicioSegundoPeriodoDestinacao} A ${fimSegundoPeriodoDestinacao} PARA APROVEITAMENTO NA ${orgaoSegundoPeriodoDestinacao}."


mapaPrevidencia = [:]
dataFiltroPrevidencia = dataEmissao + 1.dia()
matriculasPrevidenciaFederal = getPrevidenciaFederal(listaIdFuncionario.join(','), dataFiltroPrevidencia)

//return fonte

if (matriculasPrevidenciaFederal) {
  suspender("É necessário que tenha pelo menos um histórico para o Fundo de Previdência para que o relatório seja emitido para a(s) matrícula(s): " + matriculasPrevidenciaFederal.join(', '))
}

// Variáveis
dadosRelatorio = [:]
hoje = Datas.hoje()
cidadeEntidade = null
dadosEntidade = fonteEntidade.buscaEntidade(campos: "telefone(id, telefonePrincipal), email(id, emailPrincipal), cnpj, nome, id, rpps").find()
fonteEntidades.busca(campos: "municipio(nome)").each { entidade ->
  cidadeEntidade = entidade.municipio.nome
}

// Métodos e Closures
if(dadosEntidade.rpps){
  rpps = "UNIDADE GESTORA DO RPPS"
}else{
  rpps = ""
}

def criarListaFrequenciaDias(items) {
  return items.stream()
  .map { item -> criarFrequenciaDias(item) }
  .collect()
}

def criarFrequenciaDias(item) {
  return [
    ano         		  : item.find { it.key == "ano" }?.value.toInteger(),
    bruto       		  : item.bruto,
    faltas      		  : 0,//item.faltas,
    licencas    		  : 0,//item.licencas,
    licencasSemVencimento : 0,
    suspensoes 			  : 0,
    disponibilidade 	  : 0,
    tempoLiquido		  : item.tempoLiquido
  ]
}

def criarCargosOcupados(items) {
  return items.stream()
  .map { item -> criarCargoOcupado(item) }
  .collect()
}

def criarCargoOcupado(item) {
  def dataFinal = item.dataFinal.formatar('dd/MM/yyyy')
  return [
    numeroMatricula: item.numeroMatricula,
    dataInicio     : item.dataInicio.formatar('dd/MM/yyyy'),
    dataFinal      : dataFinal != "01/01/1800" ? dataFinal : "",
    cargo          : item.cargo,
    cbo            : item.cbo
  ]
}

def resumoDiasRelatorio(totalLiquido, ano, mes, dia) {
  
  def resumo = ""  
  //resumo += totalLiquido + " dia(s)"  
  if (ano > 0) { resumo += "" + ano + " anos" }
  if (mes > 0) { resumo += ", " + mes + " meses" }
  if (dia > 0) { resumo += " e " + dia + " dias" }  
  resumo += "."
  return resumo
}
indice = 0
// Buscando os Dados do Relatório
def buscarDadosRelatório = { idPessoaFisica, idFuncionario, vigenciaObj -> 
  
  def fparametros = [ "idPessoaFisica": idPessoaFisica, "idFuncionarios": idFuncionario, "exibirExperienciaAnterior": exibirExperienciaAnterior ]
  
  if (dataEmissao) {
    //fparametros << [ "dataEmissao": vigenciaObj.vigencia.formatar('yyyy-MM-dd') ]
    fparametros << [ "dataEmissao": dataEmissao.formatar('yyyy-MM-dd') ]
  }
  
  def pessoa = getPessoa(idPessoaFisica)  
  
  def matricula = getMatricula(pessoa.cpf, idFuncionario) 
  camposTempoServ = "totalLiquido, pessoaFisica(nome), dataInicio, dataFinal, totalAnos, totalMeses, totalDias, totalDiasAverbado, frequenciaDias(ano, bruto, faltas, licencas, tempoLiquido), cargoOcupados(numeroMatricula, dataInicio, dataFinal, cargo, cbo)"
  tempoServico = fonteTempoServico.busca(campos: camposTempoServ, parametros: fparametros, primeiro: true)
  
  cargosOcupados = fonteTempoServico.busca(campos: camposTempoServ, parametros: fparametros).collect{ it.cargoOcupados }
  
  cargosOcupados.each{itemCargosOcupados ->
    while(indice <= (itemCargosOcupados.size() - 1)){        
      
      dataFinalAux = itemCargosOcupados[indice].dataFinal.format("yyyy-MM-dd") == '1800-01-01'?Datas.hoje():itemCargosOcupados[indice].dataFinal 
      quantidadeDias = Datas.diferencaDias(itemCargosOcupados[indice].dataInicio, dataFinalAux)       
      
      if(itemCargosOcupados[indice].cbo == "517205" || itemCargosOcupados[indice].cbo == "517210" || itemCargosOcupados[indice].cbo.startsWith("0")){ 
        
        listaAtividadesRisco << [
          cbo: itemCargosOcupados[indice].cbo,
          inicio: itemCargosOcupados[indice].dataInicio.format("dd/MM/yyyy"),
          fim: itemCargosOcupados[indice].dataFinal.format("yyyy-MM-dd") == '1800-01-01'?"":itemCargosOcupados[indice].dataFinal.format("dd/MM/yyyy"),
          quantidadeDias: quantidadeDias
        ]
      }            
      indice ++
        }    
  }
  
  cboAnterior = null
  dataFimAnterior = null
  
  if (tempoServico.size() == 0) {
    suspender "O cliente não possuí uma lincença do sistema Recursos Humanos onde contém os dados de Tempo de Serviço ou a fonte de dados do RH não está retornando dados."
  }    
  
  def valorPorExtenso = getValorPorExtenso(tempoServico.totalLiquido)
  def pai = getFiliacao(pessoa.id, "pai")
  def mae = getFiliacao(pessoa.id, "mae")
  def paiMae = ""
  
  if ( pai && !mae ) { paiMae = pai }
  if ( !pai && mae ) { paiMae = mae }
  if ( pai && mae ) { paiMae = pai + " e " + mae }
  def funcionarioCargo = matricula.funcionario?.cargo?.descricao
  
  frequenciaDias = criarListaFrequenciaDias(tempoServico.frequenciaDias)
  
  registro = [
    nomePessoa           : tempoServico.pessoaFisica.nome,
    orgaoExpedidor       : dadosEntidade.nome,
    rpps				 : rpps,
    rg                   : pessoa.numeroRgIdentidade,
    filiacao             : paiMae,
    cargo                : funcionarioCargo,
    dataAdmissao         : Datas.formatar(matricula.dataInicioContrato, 'dd/MM/yyyy'),
    sexo                 : pessoa.sexo ? pessoa.sexo.take(1) : '',
    cpf                  : formataCpf(pessoa.cpf),
    dataSaida            : getDataDesligamento(matricula.situacao, matricula?.rescisao?.data),
    lotacao              : matricula.organograma.descricao,
    pis 				 : pessoa.numeroPisPasep,
    dataNascimento 	     : Datas.formatar(pessoa.dataNascimento, 'dd/MM/yyyy'),
    codigoMatricula	     : formataCodigoMatricula(matricula.codigoMatricula),
    cnpj				 : formataCnpj(dadosEntidade.cnpj),
    periodo              : "DE " + tempoServico.dataInicio.formatar('dd/MM/yyyy') + " A " + tempoServico.dataFinal.formatar('dd/MM/yyyy'),
    dataEmissaoPorExtenso: "${cidadeEntidade}, ${hoje.formatar("dd 'de' MMMM 'de' y")}",
    valorPorExtenso      : valorPorExtenso.substring(0, 1).toUpperCase() + valorPorExtenso.substring(1).toLowerCase(),
    resumoDiasRelatorio  : resumoDiasRelatorio(tempoServico.totalLiquido, tempoServico.totalAnos, tempoServico.totalMeses, tempoServico.totalDias),
    totalLiquido         : tempoServico.totalLiquido,
    totalDiasAverbado    : tempoServico.totalDiasAverbado,
    frequenciaDias       : frequenciaDias,
    cargosOcupados       : criarCargosOcupados(tempoServico.cargoOcupados),
    descriminacaoFrequencia : [],
    listaPeriodosDeficienciaParcial : [],
    listaPeriodosDeficienciaTotal : [],
    listaPeriodosDeficienciaNaoInvalido : [],
    listaAtividadesEspeciais : [],
    listaAtividadesRisco : listaAtividadesRisco
  ]
  //imprimir registro
  anoVigencia = vigenciaObj.vigencia.ano
  
  if (!dadosRelatorio[idFuncionario] && vigenciaObj.valido) { 
    dadosRelatorio[idFuncionario] = registro
  } else if (dadosRelatorio[idFuncionario]) {
    
    frequenciaAno = frequenciaDias.findAll { it.ano == anoVigencia }
    
    if (vigenciaObj.valido) {
      dadosRelatorio[idFuncionario].totalLiquido += tempoServico.totalLiquido
      
      dadosRelatorio[idFuncionario].frequenciaDias.findAll { it.ano == anoVigencia }.each { 
        it.bruto += frequenciaAno.bruto 
        //it.faltas += frequenciaAno.faltas 
        //it.licencas += frequenciaAno.licencas 
        it.tempoLiquido += frequenciaAno.tempoLiquido
      }
      dadosRelatorio[idFuncionario].frequenciaDias.addAll(0, frequenciaDias.findAll { it.ano < anoVigencia })
      
    } else {
      dadosRelatorio[idFuncionario].totalLiquido -= tempoServico.totalLiquido
      
      dadosRelatorio[idFuncionario].frequenciaDias.findAll { it.ano == anoVigencia }.each { 
        it.bruto -= frequenciaAno.bruto 
        //it.faltas -= frequenciaAno.faltas 
        //it.licencas -= frequenciaAno.licencas 
        it.tempoLiquido -= frequenciaAno.tempoLiquido
      }
      dadosRelatorio[idFuncionario].frequenciaDias = dadosRelatorio[idFuncionario].frequenciaDias.findAll { it.ano >= anoVigencia }
    } 
  } 
}



// Buscando os Dados por Funcionários
listaIdFuncionario.each { idFuncionario ->  
  
  def idPessoaFisica
  def cpfPessoaFisica
  fonteMatriculas.busca(campos: "pessoa(id, cpf)", criterio: "id = " + idFuncionario).each { matricula ->
    idPessoaFisica = matricula.pessoa.id
    cpfPessoaFisica = matricula.pessoa.cpf
  }
  
  mapaPrevidencia[idFuncionario]?.listaVigencias.each {
    buscarDadosRelatório(idPessoaFisica, idFuncionario, it)
  }
  if (exibirExperienciaAnterior && idPessoaFisica && dadosRelatorio) {
    //getExperienciaAnterior(idPessoaFisica, idFuncionario)
    dadosRelatorio[idFuncionario]?dadosRelatorio[idFuncionario].frequenciaDias = dadosRelatorio[idFuncionario].frequenciaDias.sort { it.ano }:""
  }
  
  //Buscando histórico de aposentadoria
  mapaAtividadesEspeciais = [:]
  fonteHistoricoMatricula.buscaHistoricoMatricula(criterio: "pessoa.cpf = '$cpfPessoaFisica'", campos: "codigoMatricula(numero), inicioVigencia, id, aposentado(tipoDeBeneficio), pessoa(id), funcionario(ocorrenciaSefip)", ordenacao: "inicioVigencia asc").each{ itemHistMat ->
    
    chaveAtivEsp = [
      idPessoa: itemHistMat.pessoa.id,
      idHist: itemHistMat.id
    ]
    
    if(itemHistMat.funcionario.ocorrenciaSefip.startsWith("EXPOSTO_APOSENTADORIA")){
      if(!mapaAtividadesEspeciais[chaveAtivEsp]){
        mapaAtividadesEspeciais[chaveAtivEsp] =  [[
          idPessoa: itemHistMat.pessoa.id,
          inicio: itemHistMat.inicioVigencia,
          tipo: itemHistMat.funcionario.ocorrenciaSefip
        ]]
      } else {
        mapaAtividadesEspeciais[chaveAtivEsp] <<  [
          idPessoa: itemHistMat.pessoa.id,
          inicio: itemHistMat.inicioVigencia,
          tipo: itemHistMat.funcionario.ocorrenciaSefip
        ]
      }
    }
  }
  
  idAnterior =  null
  dataFimAtividadeAnterior = null
  
  mapaAtividadesEspeciais.each{ chave, valor ->
    
    if(idAnterior != valor.idPessoa){
      dataInicioAtividade = valor.inicio[0]
      dataFimAtividadeAnterior = idAnterior?valor.inicio[0]:null 
    }
    
    idAnterior = chave.idPessoa
    
    listaAtividadesEspeciaisAux << [tipo: valor.tipo[0], inicio: dataInicioAtividade, fim: null]   
    listaAtividadesEspeciaisAux[listaAtividadesEspeciaisAux.size() - 2].fim = dataFimAtividadeAnterior
  }
  
  listaAtividadesEspeciaisAux.each{ itemListaAtividadesEspeciais -> 
    dataFimAux = itemListaAtividadesEspeciais.fim?:Datas.hoje()
    quantidadeDias = Datas.diferencaDias(itemListaAtividadesEspeciais.inicio, dataFimAux)
    
    
    listaAtividadesEspeciais << [
      inicio: itemListaAtividadesEspeciais.inicio.format("dd/MM/yyyy"),
      fim: itemListaAtividadesEspeciais.fim?itemListaAtividadesEspeciais.fim.format("dd/MM/yyyy"):null,     
      quantidadeDias: quantidadeDias
    ]
  }
  
  if(dadosRelatorio[idFuncionario]){dadosRelatorio[idFuncionario].listaAtividadesEspeciais << listaAtividadesEspeciais}
  //imprimir dadosRelatorio[idFuncionario].listaAtividadesEspeciais[0]
  // Buscando histórico de deficiências
  mapaDeficiencias = [:]
  fontePessoaFisica.buscaHistorico(campos: "id, deficiencias(id, tipo, grau), nome, cpf, inicioVigencia, historico", criterio: "cpf = '$cpfPessoaFisica'", ordenacao: "inicioVigencia asc").each{ item ->
    
    if(item.deficiencias.size() > 0 ){
      item.deficiencias.each{ itemDeficiencias ->
        chave = item.deficiencias.id
        if(!mapaDeficiencias[chave]){
          mapaDeficiencias[chave] = [
            nome: item.nome,
            tipo: item.deficiencias.tipo[0],
            grau: item.deficiencias.grau[0],
            inicioVigencia: item.inicioVigencia
          ]
        } else {
          mapaDeficiencias[chave] << [
            nome: item.nome,
            tipo: item.deficiencias.tipo[0],
            grau: item.deficiencias.grau[0],
            inicioVigencia: item.inicioVigencia
          ]
        }
      }
    }
  }
  valorAnterior =  null
  dataFimDeficienciaAnterior = null
  mapaDeficiencias.each{ chave, valor -> 
    if(valorAnterior != valor.grau){
      dataInicioDeficiencia = valor.inicioVigencia
      dataFimDeficienciaAnterior = valorAnterior?valor.inicioVigencia:null     
    }
    valorAnterior = chave  
    
    listaDeficiencias << [grau: valor.grau, dataInicio: dataInicioDeficiencia, dataFim: null]
    listaDeficiencias[listaDeficiencias.size() - 2].dataFim = dataFimDeficienciaAnterior
  }
  listaDeficiencias.each{ itemLista ->
    dataFimAux = itemLista.dataFim?:Datas.hoje()
    quantidadeDias = Datas.diferencaDias(itemLista.dataInicio, dataFimAux)
    
    if(itemLista.grau == 'PARCIAL'){
      listaPeriodosParcial << [
        inicio: itemLista.dataInicio.format("dd/MM/yyyy"),
        fim: itemLista.dataFim?itemLista.dataFim.format("dd/MM/yyyy"):null,     
        quantidadeDias: quantidadeDias
      ]
    } else if(itemLista.grau == 'NAOINVALIDO'){
      listaPeriodosNaoInvalido << [
        inicio: itemLista.dataInicio.format("dd/MM/yyyy"),
        fim: itemLista.dataFim?itemLista.dataFim.format("dd/MM/yyyy"):null,      
        quantidadeDias: quantidadeDias
      ]
    } else {
      listaPeriodosTotal << [
        inicio: itemLista.dataInicio.format("dd/MM/yyyy"),
        fim: itemLista.dataFim?itemLista.dataFim.format("dd/MM/yyyy"):null,   
        quantidadeDias: quantidadeDias
      ]
    }
  }
  
  
  
  if(dadosRelatorio[idFuncionario]){
    dadosRelatorio[idFuncionario].listaPeriodosDeficienciaParcial << listaPeriodosParcial
    dadosRelatorio[idFuncionario].listaPeriodosDeficienciaTotal << listaPeriodosTotal
    dadosRelatorio[idFuncionario].listaPeriodosDeficienciaNaoInvalido << listaPeriodosNaoInvalido
  }
}

mapaPeriodos = [:]
mapaPrevidencia.each { chave, valor ->
  
  if (!mapaPeriodos[chave]) {
    mapaPeriodos[chave] = []
  }
  
  listaVigencias = valor.listaVigencias
  
  if (!listaVigencias[0]?.valido) {
    listaVigencias.remove(0)
  }
  
  for (int i = 0; i < listaVigencias.size(); i += 2) {
    periodo = []
    adicionaUltimo = true
    
    dataFim = listaVigencias[i].vigencia.format("yyyy-MM-dd")
    dataInicio = listaVigencias[i + 1]?.vigencia?listaVigencias[i + 1]?.vigencia.format("yyyy-MM-dd"):dataFim
    
    anoFim = listaVigencias[i].vigencia.ano
    anoInicio = listaVigencias[i + 1]?.vigencia?.ano?:anoFim
    
    periodo = [dataFim: dataFim]
    
    while(anoFim >= anoInicio) {
      
      if (periodo.size() == 0) { 
        periodo = [dataFim: "$anoFim-12-31"]
      } else if (periodo.size() == 1) { 
        if (anoFim == anoInicio) {
          periodo << [dataInicio: dataInicio]
          adicionaUltimo = false
        } else {
          periodo << [dataInicio: "$anoFim-01-01"]
          
        }
        anoFim -= 1
        
        mapaPeriodos[chave] << periodo
        periodo = []
      }
      
    }
    
    if (adicionaUltimo) {
      if (i + 1 < listaVigencias.size()) {
        periodo << [dataInicio: dataInicio]
      }
      mapaPeriodos[chave] << periodo
    }
  }
}


/*
Deduções: é título
Licenças: todas, exceto com a classificação licença sem vencimentos r licença não remunerada
Licença sem vencimentos: considerar afastamentos com a classificação licença sem vencimentos e licença não remunerada
Suspensões: considerar afastamentos com a classificação suspensão conforme imagem
Disponibilidade: considerar afastamentos com a classificação servidor público em disponibilidade
*/

mapaPeriodos.each { chave, valor ->
  
  valor.each {
    
    fonteAfastamentos = Dados.pessoal.v2.afastamentos;
    filtroAfastamentos = "inicioAfastamento >= 1900-01-01 and fimAfastamento <= 2050-12-31 and matricula.id = $chave"
    
    
    dadosAfastamentos = fonteAfastamentos.busca(criterio: filtroAfastamentos).each { itemAfastamentos ->
      
      perdeTempoServico = getTipoAfastamento(itemAfastamentos.tipoAfastamento.id)
      if(!perdeTempoServico) { return }
      if(itemAfastamentos.unidade != 'DIAS') { return }
      
      faltas = 0
      licencas = 0
      licencasSemVencimento = 0
      suspensoes = 0
      disponibilidade = 0
      identificacao = ""
      
      anoInicioAfastamento = itemAfastamentos.inicioAfastamento.ano
      classificacao = itemAfastamentos.tipoAfastamento.classificacao
      qtdDias = Datas.diferencaDias(itemAfastamentos.inicioAfastamento, itemAfastamentos.fimAfastamento)
      
      periodo = "DE " + itemAfastamentos.inicioAfastamento.formatar('dd/MM/yyyy') + " A " + itemAfastamentos.fimAfastamento.formatar('dd/MM/yyyy')
      
      if (classificacao in ["LICENCA_SEM_VENCIMENTOS", "LICENCA_NAO_REMUNERADA"] ) {
        licencasSemVencimento += qtdDias
        
      } else if (classificacao in ["SUSPENSAO_DE_PAGAMENTO_DE_SERVIDOR_PUBLICO_POR_NAO_RECADASTRAMENTO", "SUSPENSAO_DO_CONTRATO_LEI_14_020_2020_CORONAVIRUS", "SUSPENSAO_DO_CONTRATO_ART476_CLT", "SUSPENSAO_DISCIPLINAR_ART474_CLT"]) {
        suspensoes += qtdDias
        identificacao = "Licença sem Vencimentos"
      } else if (classificacao == "SERVIDOR_PUBLICO_EM_DISPONIBILIDADE" ) {
        disponibilidade += qtdDias
        identificacao = "Disponibilidade"
      } else if (classificacao == "FALTA") {
        faltas += qtdDias
        identificacao = "Faltas"
      } else {
        if (!classificacao.startsWith("LICENCA")){
          licencas += qtdDias
          identificacao = "Licenças"
        }
      }
      
      
      
      listDescriminacao = [
        periodo: periodo,
        dias: qtdDias,
        identificacao: identificacao,
        dataSorted: itemAfastamentos.inicioAfastamento
      ]
      
      dadosRelatorio[chave].frequenciaDias.findAll { it.ano == anoInicioAfastamento }.each { 
        it.faltas += faltas 
        it.licencas += licencas 
        it.licencasSemVencimento += licencasSemVencimento
        it.suspensoes += suspensoes
        it.disponibilidade += disponibilidade
      }
      dadosRelatorio[chave].descriminacaoFrequencia << listDescriminacao
    }
  }
}

def getExperienciaAnterior(idPessoaFisica, idFuncionario) {
  
  fonteExperienciaAnterior.busca(criterio: "pessoafisica.id = $idPessoaFisica", campos: "experienciaAnteriorPrevidencia(tipoPrevidencia, inicioPrevidencia, finalPrevidencia)").each{ itemExperienciaAnterior ->
    
    anterior = itemExperienciaAnterior.experienciaAnteriorPrevidencia.findAll { it.tipoPrevidencia.equals("ESTADUAL") && it.inicioPrevidencia <= dataEmissao }
    
    anosFrequenciaDias = dadosRelatorio[idFuncionario]?.frequenciaDias?.ano?:[]
    
    anterior.each { itemAnterior ->
      
      inicioPrevidencia = itemAnterior.inicioPrevidencia
      finalPrevidencia = itemAnterior.finalPrevidencia 
      
      if (finalPrevidencia > dataEmissao) {
        finalPrevidencia = dataEmissao
      }
      
      anoInicio = inicioPrevidencia.ano()
      anoFinal = finalPrevidencia.ano()
      
      datasSeparadasAno = []
      
      while (anoInicio <= anoFinal) {
        
        if (anoInicio != anoFinal) {
          dataFinalAno = Datas.data(anoInicio, 12, 31)
        } else {
          dataFinalAno = finalPrevidencia
        }
        
        datasAno = [
          inicioPrevidencia: inicioPrevidencia,
          finalPrevidencia: dataFinalAno
        ]
        
        datasSeparadasAno.add(datasAno)
        
        anoInicio += 1
        inicioPrevidencia = Datas.data(anoInicio, 1, 1)
      }
      
      //Adicionando no Mapa
      datasSeparadasAno.each {
        diasTrabalhados = Datas.diferencaDias(it.inicioPrevidencia, it.finalPrevidencia.adicionaDias(1))
        
        dadosRelatorio[idFuncionario].totalLiquido += diasTrabalhados
        anoVigencia = it.inicioPrevidencia.ano()
        
        if (anosFrequenciaDias.contains(anoVigencia)) {
          
          dadosRelatorio[idFuncionario].frequenciaDias.findAll { freq -> freq.ano == anoVigencia }.each { 
            it.tempoLiquido += diasTrabalhados
            it.bruto += diasTrabalhados
          }
          
        } else {
          
          anosFrequenciaDias << anoVigencia
          
          listaAux = [
            ano: anoVigencia,
            bruto: diasTrabalhados,
            faltas: 0,
            licencas: 0,
            licencasSemVencimento: 0,
            suspensoes: 0,
            disponibilidade: 0,
            tempoLiquido: diasTrabalhados,
          ]
          dadosRelatorio[idFuncionario].frequenciaDias.addAll(0, listaAux)
        }
      }
    }
  }
}

// Ordenando
dadosRelatorio = dadosRelatorio.values().sort { a, b -> a.nomePessoa <=> b.nomePessoa }

def getPessoa(pessoaId) {
  return fontePessoaFisica.busca(criterio: "id in ($pessoaId)", campos: "id, nome, cpf, dataNascimento, numeroRgIdentidade, sexo, numeroPisPasep").find()
}

def getMatricula(String cpfPessoa, funcionarioId = null) {
  camposMatricula = "funcionario(cargo(descricao)), dataInicioContrato, situacao, rescisao(data), organograma(descricao), codigoMatricula(numero, contrato, digitoVerificador), pessoa(id)"
  if (funcionarioId != null) {
    return fonteMatriculas.busca(campos: camposMatricula,valorPadrao: false, criterio: "id = $funcionarioId").find()
  }
  return fonteMatriculas.busca(campos: camposMatricula,criterio: "pessoa.cpf = '$cpfPessoa'").find()
}


// Extraindo os Dados para a Parte Visual
dadosRelatorio.each { item ->
  //imprimir item
  linha = [
    nomePessoa						    : item.nomePessoa,
    rpps				 		    	: item.rpps,
    orgaoExpedidor			    		: item.orgaoExpedidor,
    rg					    			: item.rg,
    filiacao					    	: item.filiacao,
    cargo						    	: item.cargo,
    dataAdmissao				    	: item.dataAdmissao,
    sexo						    	: item.sexo,
    cpf							    	: item.cpf,
    dataSaida					    	: item.dataSaida,
    lotacao						    	: item.lotacao,
    pis							    	: item.pis,
    dataNascimento				    	: item.dataNascimento,
    codigoMatricula				    	: item.codigoMatricula,
    cnpj							    : item.cnpj,
    periodo						    	: item.periodo,
    resumoDiasRelatorio			    	: item.resumoDiasRelatorio,
    totalLiquido				    	: item.totalLiquido,
    totalDiasAverbado			    	: item.totalDiasAverbado,   
    assinatura1					    	: assinatura1 ? assinatura1 : "",
    assinatura2					    	: assinatura2 ? assinatura2 : "",
    assinatura3					    	: assinatura3 ? assinatura3 : "",
    leiAposentadoria			    	: leiAposentadoria ? leiAposentadoria : "",
    dataLeiAposentadoria		    	: dataLeiAposentadoria ? dataLeiAposentadoria : "",
    campoPrimeiroPeriodoDestinacao	    : (inicioPrimeiroPeriodoDestinacao && fimPrimeiroPeriodoDestinacao) ? periodoDestinacao1 : "",
    campoSegundoPeriodoDestinacao    	: (inicioSegundoPeriodoDestinacao && fimSegundoPeriodoDestinacao) ? periodoDestinacao2 : "",
    enderecoEletronico		    		: parametros.enderecoEletronico.valor ? parametros.enderecoEletronico.valor : "", 
    dataEmissaoPorExtenso			    : item.dataEmissaoPorExtenso,
    valorPorExtenso				    	: item.valorPorExtenso,
    frequenciaDias				    	: item.frequenciaDias,
    cargosOcupados					    : item.cargosOcupados,
    descriminacaoFrequencia			    : item.descriminacaoFrequencia?item.descriminacaoFrequencia.sort { it.dataSorted }:[],
    listaPeriodosDeficienciaParcial	    : item.listaPeriodosDeficienciaParcial?item.listaPeriodosDeficienciaParcial[0]:[],
    listaPeriodosDeficienciaTotal	    : item.listaPeriodosDeficienciaTotal?item.listaPeriodosDeficienciaTotal[0]:[],
    listaPeriodosDeficienciaNaoInvalido	: item.listaPeriodosDeficienciaNaoInvalido?item.listaPeriodosDeficienciaNaoInvalido[0]:[],
    listaAtividadesRisco				: item.listaAtividadesRisco?:[],
    listaAtividadesEspeciais			: item.listaAtividadesEspeciais?item.listaAtividadesEspeciais[0]:[],
    observacoes							: observacoes
  ]
  imprimir linha
  fonte.inserirLinha(linha)
}

def getDataDesligamento(s, d) {
  if ( ! ['DEMITIDO','APOSENTADO'].contains(s) ) return ''
  try {
    return Datas.formatar(d, 'dd/MM/yyyy')
  } catch(ignore) {
    return ""
  }
}

def getFiliacao(idPessoa, tipo) {
  def filiacoes = fontePessoaFisica.buscaFiliacao(campos: "tipoFiliacao, nome", parametros:["pessoaFisicaId": idPessoa]).findAll()
  def filiacaoMae
  def filiacaoPai
  if ( filiacoes.size() > 0 && tipo.toString() == "pai" ) {
    filiacaoPai = filiacoes.find{ it.tipoFiliacao.equals('PAI') }?.nome
    if ( filiacaoPai == null ) return ''
    return filiacaoPai
  }
  if ( filiacoes.size() > 0 && tipo.toString() == "mae" ) {
    filiacaoMae = filiacoes.find{ it.tipoFiliacao.equals('MAE') }?.nome
    if ( filiacaoMae == null ) return ''
    return filiacaoMae
  }
  return ''
}


def formataCpf(value) {
  try {
    return value.replaceAll(/(\d{3}).*(\d{3}).*(\d{3}).*(\d{2})/) { tudo, grupo1, grupo2, grupo3, grupo4 -> "$grupo1.$grupo2.$grupo3-$grupo4" }
  } catch(ignore) {
    return value
  }
}

def formataCnpj(value) {
  try {
    return value.replaceAll(
      /([A-Za-z0-9]{2}).*([A-Za-z0-9]{3}).*([A-Za-z0-9]{3}).*([A-Za-z0-9]{4}).*(\d{2})/
    ) { tudo, grupo1, grupo2, grupo3, grupo4, grupo5 ->
      "$grupo1.$grupo2.$grupo3/$grupo4-$grupo5"
    }
  } catch(ignore) {
    return value
  }
}

def formataCodigoMatricula(Object o) {
  String codigoFormatado = o.numero.toString()
  if (o.contrato != null) codigoFormatado = codigoFormatado + ( o.contrato ? "/" + o.contrato.toString() : '' ) 
  return codigoFormatado
}



def getPrevidenciaFederal(matriculaId, dataCorte) { 
  
  setPrevidenciaFederal = [].toSet()
  setValidas = [].toSet()
  
  camposHist = "id, origem(id), codigoMatricula(numero, contrato), pessoa(nome), funcionario(previdenciaFederal, previdencias(tipo)), inicioVigencia, aposentado(previdencias(tipo)), pensionista(previdencias(tipo))" 
  
  def criterioHistorico = "(origem.id in ($matriculaId) or id in ($matriculaId))"
  
  //imprimir criterioHistorico
  
  validoAnterior = null
  dataAnterior = Datas.hoje()
  fonteHistoricoMatricula.buscaHistoricoMatricula(campos: camposHist, criterio: criterioHistorico, ordenacao: "inicioVigencia desc").each {
    //imprimir it
    if (dataAnterior < dataCorte) {
      
      def chave = it.origem?.id?:it.id
      def previdencias = it.funcionario.previdencias?it.funcionario.previdencias.tipo:it.aposentado.previdencias?it.aposentado.previdencias.tipo:it.pensionista.previdencias?it.pensionista.previdencias.tipo:""
      
      if(previdencias != ""){
        if (previdencias.intersect(["ESTADUAL", "FUNDO_PREVIDENCIA", "FUNDO_FINANCEIRO"])) {
          setValidas << it.codigoMatricula.numero
          valido = true
          
          if (valido != validoAnterior) {
            
            validoAnterior = valido
            def listMapa = [
              vigencia: dataAnterior,
              valido: true
            ]
            
            if (!mapaPrevidencia[chave]) {            
              mapaPrevidencia[chave] = [     
                listaVigencias: [listMapa]
              ]
            } else {           
              mapaPrevidencia[chave].listaVigencias << listMapa
            }
          }
        }
      }
      
      if (it.funcionario.previdenciaFederal) {
        setPrevidenciaFederal << it.codigoMatricula.numero
        
        valido = false
        
        if (valido != validoAnterior) {
          validoAnterior = valido
          def listMapa = [
            vigencia: dataAnterior,
            valido: false
          ]
          
          if (!mapaPrevidencia[chave]) {
            mapaPrevidencia[chave] = [     
              listaVigencias: [listMapa]
            ]
          } else {
            mapaPrevidencia[chave].listaVigencias << listMapa
          }
        }
      }
    }
    dataAnterior = it.inicioVigencia - 1.dia
  }
  
  return setPrevidenciaFederal.minus(setValidas)
}

def getTipoAfastamento(idTipoAfastamento){
  
  perdeTempoServico = Dados.pessoal.v2.tipoAfastamento.busca(criterio: "id = ${idTipoAfastamento}",campos: "id, perdeTempoServico", primeiro: true)?.perdeTempoServico ?: false
  
  return perdeTempoServico
}

retornar fonte