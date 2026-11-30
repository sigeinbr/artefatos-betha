UtilParam = importar('utilitario_parametro')

//Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  competenciaInicial      : Esquema.caracter,
  competenciaFinal        : Esquema.caracter,
  quantidadeFuncionario   : Esquema.numero,
  tipoProcessamento       : Esquema.caracter,
  subTipoProcessamento    : Esquema.caracter,
  codigoMatricula         : Esquema.caracter,
  contratoMatricula       : Esquema.caracter,
  pessoaNome              : Esquema.caracter,
  dataAdmissao            : Esquema.caracter,
  dataAvisoPrevio         : Esquema.caracter,
  dataRescisao            : Esquema.caracter,
  dataDesligamentoRetroativo: Esquema.caracter,
  motivo                  : Esquema.caracter,
  saldoFgts               : Esquema.numero,
  salarioMensal           : Esquema.numero,
  totalBruto              : Esquema.numero,
  totalDesconto           : Esquema.numero,
  valorLiquido            : Esquema.numero,
  matriculaOrganogramaNome: Esquema.caracter,
  idFolha                 : Esquema.numero,
  grupoFuncional          : Esquema.caracter,
  secretaria              : Esquema.caracter,
  quebraCampo			  : Esquema.caracter,
  descricaoQuebra		  : Esquema.caracter
]

// Parâmetro consolidarMensal
consolidarMensal = "${parametros.consolidarMensal.selecionado}"

// Parâmetro competencia inicial e final
competenciaInicialParam = parametros.competenciaInicial.valor
competenciaFinalParam = parametros.competenciaFinal.valor

competenciaInicial = UtilParam.retornaInicioFimMes(competenciaInicialParam).inicio
competenciaFinal = UtilParam.retornaInicioFimMes(competenciaFinalParam).fim

// Parâmetro motivo de rescisão
organogramaSelecao = []
se(parametros.motivoRescisao.selecionados) {
  parametros.motivoRescisao.selecionados.each() { item ->
    organogramaSelecao << item.valor
  }
}

//Parâmetro de matricula
contador = 0
matriculaSelecao = []
percorrer(parametros.matriculaSelecao.selecionados) {
  matriculaSelecao << item.valor
  contador++
    }

se(contador == 0) {
  matriculaSelecao = nulo
}

// Parâmetro de Processamentos
processamentosSelecao = 'RESCISAO'

// Parâmetro de Sub Tipo de Processamentos
subProcessamentosSelecao = 'INTEGRAL'

// Parâmetro Seleção Avançada
contador = 0
selecoesSelecao = []
percorrer(parametros.selecaoAvancada.selecionados) {
  selecoesSelecao << item.valor
  contador++
    }

se(contador == 0) {
  selecoesSelecao = nulo
}

//Parâmetro de Ordenação
ordenar = "${parametros.ordem.selecionado}"
se(ordenar == 'codigo') {
  ordenacaoParametro = "matricula.codigoMatricula.numero"
}senao {
  ordenacaoParametro = "matricula.pessoa.nome"
}

// -------------------------- Ordenações e Quebras --------------------------
quebra = "${parametros.quebra.selecionado}"
if (quebra == 'grupoFuncional') {
  ordem = "matricula.grupoFuncional.descricao"
  if (!ordem.vazio) {
    ordem = ordem + "," + ordenacaoParametro
  }
} else if (quebra == 'organogramaNivel3') {
  ordem = "matricula.organograma.descricao"
  if (!ordem.vazio) {
    ordem = ordem + "," + ordenacaoParametro
  }
} else if (quebra == 'secretaria') {
  ordem = "matricula.organograma.descricao"
  if (!ordem.vazio) {
    ordem = ordem + "," + ordenacaoParametro
  }
} else {
  ordem = ordenacaoParametro
}

matriculaLotacaoFisica = ''
quantidadeFuncionario = 0
registro = []

// Fontes de Dados
fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes
dadosMatricula = Dados.pessoal.v2.matriculas
CalculoFolha = Dados.folha.v2.calculoFolha
fonteOrganogramas = Dados.pessoal.v2.organogramas

//CRITERIO FONTE CALCULO DE FOLHA/RESCISAO

criterioFolha = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('tipoProcessamento').contidoEm(processamentosSelecao)
.e('subTipoProcessamento').contidoEm(subProcessamentosSelecao)
.e('competencia').maiorOuIgualQue(competenciaInicial.formatar("yyyy-MM"))
.e('competencia').menorOuIgualQue(competenciaFinal.formatar("yyyy-MM"));

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

// Percorrer de Folhas
listDadosFolhas = []
dadosFolha.busca(campos: "id, matricula(funcionario(cargo(descricao), vinculoEmpregaticio(descricao)), rescisao(motivoRescisao(id)), organograma(id, numero, descricao, configuracao(id, descricao, emUso, niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador))), id, pessoa(nome), rendimentoMensal, dataInicioContrato, grupoFuncional(descricao)), competencia, tipoProcessamento, subTipoProcessamento, totalBruto, totalDesconto, valorLiquido, codigoMatricula(numero, contrato), parametrosCalculoRescisao(dataDesligamento, motivoRescisao, classificacaoSefip), saldoFgts", ordenacao: ordem, criterio: criterioFolha, parametros: [selecaoAvancada: criterioSelecaoAvancada]).each { folhas ->
  listDadosFolhas << folhas
}

// ------------- Desligamento retroativo eSocial (parâmetros de cálculo da rescisão) -------------
// calculoFolha.buscaCalculoRescisao não traz matrícula/folha: o vínculo é pelo filtro calculoId das remunerações
mapDesligamentoRetroativo = [:]
idsFolhasRelatorio = [:]
datasDesligamentoRelatorio = [:]
motivosRelatorio = []
possuiFolhaSemMotivo = false
listDadosFolhas.each { folhaRelatorio ->
  idsFolhasRelatorio[folhaRelatorio.id.toString()] = true
  if (folhaRelatorio.parametrosCalculoRescisao.dataDesligamento) {
    datasDesligamentoRelatorio[folhaRelatorio.parametrosCalculoRescisao.dataDesligamento.formatar("yyyy-MM-dd")] = true
  }
  motivoFolha = folhaRelatorio.parametrosCalculoRescisao.motivoRescisao
  if (!motivoFolha) {
    possuiFolhaSemMotivo = true
  } else if (!motivosRelatorio.contains(motivoFolha)) {
    motivosRelatorio << motivoFolha
  }
}

// 1) Cálculos de rescisão com a data retroativa, restritos aos motivos presentes no relatório
calculosPorDataRetroativa = [:]
if (idsFolhasRelatorio) {
  criterioCalculo = possuiFolhaSemMotivo ? null : Criterio.onde('motivoRescisao.descricao').contidoEm(motivosRelatorio)
  CalculoFolha.buscaCalculoRescisao(campos: "id, dataRescisao, dataDesligamentoRetroativo", criterio: criterioCalculo).each { calculo ->
    if (calculo.dataDesligamentoRetroativo && calculo.dataDesligamentoRetroativo.formatar("yyyy").toInteger() > 1900
        && calculo.dataRescisao && datasDesligamentoRelatorio[calculo.dataRescisao.formatar("yyyy-MM-dd")]) {
      dataRetroativa = calculo.dataDesligamentoRetroativo.formatar("dd/MM/yyyy")
      if (!calculosPorDataRetroativa[dataRetroativa]) {
        calculosPorDataRetroativa[dataRetroativa] = []
      }
      calculosPorDataRetroativa[dataRetroativa] << calculo.id
    }
  }
}

// 2) Uma busca por data retroativa distinta (em lotes de 200): todas as folhas retornadas recebem aquela data
calculosPorDataRetroativa.each { dataRetroativa, idsCalculos ->
  loteCalculos = []
  idsCalculos.eachWithIndex { idCalculo, indice ->
    loteCalculos << idCalculo
    if (loteCalculos.size() == 200 || indice == idsCalculos.size() - 1) {
      criterioFolhaCalculo = Criterio.onde('calculoId').contidoEm(loteCalculos, [delimitador: ''])
      .e('tipoProcessamento').igual('RESCISAO')
      dadosFolha.busca(campos: "id", criterio: criterioFolhaCalculo).each { folhaCalculo ->
        if (idsFolhasRelatorio[folhaCalculo.id.toString()]) {
          mapDesligamentoRetroativo[folhaCalculo.id.toString()] = dataRetroativa
        }
      }
      loteCalculos = []
    }
  }
}

for (folhas in listDadosFolhas) {
  if(parametros.motivoRescisao.selecionados){
    if(!organogramaSelecao.contains(folhas.matricula.rescisao.motivoRescisao.id.toString())){ 
      continue
    }
  }
    
  secretaria = ''
  compenteciaFolha = folhas.competencia.toString()
  idMatricula = folhas.matricula.id
  tipoProcessamento = folhas.$tipoProcessamento.get("descricao")
  subTipoProcessamento = folhas.$subTipoProcessamento.get("descricao")
  totalBruto = folhas.totalBruto
  totalDesconto = folhas.totalDesconto
  valorLiquido = folhas.valorLiquido
  idFolha = folhas.id
  codigoMatricula = folhas.codigoMatricula.numero
  contratoMatricula = folhas.codigoMatricula.contrato
  pessoaNome = folhas.matricula.pessoa.nome
  dataAvisoPrevio = folhas.parametrosCalculoRescisao.dataDesligamento.formatar("dd/MM/yyyy")
  dataRescisao = folhas.parametrosCalculoRescisao.dataDesligamento.formatar("dd/MM/yyyy")
  dataDesligamentoRetroativo = mapDesligamentoRetroativo[folhas.id.toString()] ?: ""
  motivo = folhas.parametrosCalculoRescisao.motivoRescisao
  saldoFgts = folhas.saldoFgts
  salarioMensal = folhas.matricula.rendimentoMensal
  dataAdmissao = folhas.matricula.dataInicioContrato.formatar("dd/MM/yyyy")
  grupoFuncional = folhas.matricula.grupoFuncional.descricao
  matriculaOrganogramaNome = folhas.matricula.organograma.descricao
  classificacaoSefip = folhas.parametrosCalculoRescisao.classificacaoSefip
  vinculoEmpregaticio = folhas.matricula.funcionario.vinculoEmpregaticio.descricao  
  cargo = folhas.matricula.funcionario.cargo.descricao
  
    //--------------------------- Definindo Quebras --------------------------------
  
  descricaoQuebra = ""
  quebraCampo	  = ""
  if(quebra == 'grupoFuncional') {   
    quebraCampo = grupoFuncional
    descricaoQuebra = "Grupo funcional"
  
  } else if(quebra == 'organogramaNivel3') {
    quebraCampo = matriculaOrganogramaNome
    descricaoQuebra = "Estrutura organizacional"
 
  } else if (quebra == 'vinculoEmpregaticio') {
      	
    	quebraCampo = vinculoEmpregaticio
    	descricaoQuebra = "Vinculo Empregatício"    
    
  } else if (quebra == 'lotacaoFisica') {
    	dadosMatricula.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros:["matriculaId":idMatricula]).each{ itemLotacao ->      	
		  quebraCampo = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao		  
		} 
    	descricaoQuebra = "Lotação Física Principal"    
 
  } else if (quebra == 'cargo') {
    	quebraCampo = cargo
    	descricaoQuebra = "Cargo"  
  } else if (quebra == 'secretaria') {
    secretaria = UtilParam.retornaDescricaoQuebraSecretaria(folhas.matricula.organograma)
    quebraCampo = secretaria
    
    descricaoQuebra = "Secretaria"
    if (!secretaria) {
      continue
    }
  }
  imprimir "QUEBRA CAMPO: " + quebraCampo
    
  // ------------------ Busca lotação fisica da matrícula --------------------
  criterioLotacaoFisica = Criterio.onde('dataInicio').menorQue(Datas.hoje(), [formatacao: 'yyyy-MM-dd']).e(Criterio.grupo(Criterio.onde('dataFim').maiorQue(Datas.hoje(), [formatacao: 'yyyy-MM-dd']).ou('dataFim').ehNulo()))
  
  percorrer(dadosMatricula.buscaMatriculaLotacaoFisica(campos: "lotacaoFisica.descricao", parametros: [matriculaId: folhas.matricula.id], criterio: criterioLotacaoFisica)) { lotacao ->
    matriculaLotacaoFisica = lotacao.lotacaoFisica.descricao
  }
  
  // ------------------ Consolidar Mensal --------------------
  imprimir consolidarMensal
  se(consolidarMensal == 'sim') {
    criterioTemMensal = Criterio.onde('matricula.id').igual(idMatricula)
    .e('competencia').igual(compenteciaFolha)
    .e('tipoProcessamento').igual('MENSAL')
    .e('subTipoProcessamento').igual('INTEGRAL');
    
    percorrer(dadosFolha.busca(campos: "id, totalBruto, totalDesconto, valorLiquido", criterio: criterioTemMensal)) { tem_mensal ->
      totalBruto += tem_mensal.totalBruto
      totalDesconto += tem_mensal.totalDesconto
      valorLiquido += tem_mensal.valorLiquido
    }
  }
  
  registro << [
    competenciaInicial: competenciaInicial.formatar("MM/yyyy"),
    competenciaFinal: competenciaFinal.formatar("MM/yyyy"),
    tipoProcessamento: tipoProcessamento,
    subTipoProcessamento: subTipoProcessamento,
    totalBruto: totalBruto,
    totalDesconto: totalDesconto,
    valorLiquido: valorLiquido,
    idFolha: idFolha,
    codigoMatricula: codigoMatricula,
    contratoMatricula: contratoMatricula,
    pessoaNome: pessoaNome,
    dataAdmissao: dataAdmissao,
    dataAvisoPrevio: dataAvisoPrevio,
    dataRescisao: dataRescisao,
    dataDesligamentoRetroativo: dataDesligamentoRetroativo,
    motivo: motivo,
    saldoFgts: saldoFgts,
    salarioMensal: salarioMensal,
    quantidadeFuncionario: quantidadeFuncionario,
    grupoFuncional: grupoFuncional,
    matriculaOrganogramaNome: matriculaOrganogramaNome,
    secretaria: secretaria,
    quebraCampo: quebraCampo,
    descricaoQuebra: descricaoQuebra
  ]
  
}
//----- Ordenação lista ----
if (ordenar == 'codigo') {
  sorted = registro.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.codigoMatricula <=> o2.codigoMatricula }
} else {
  sorted = registro.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.pessoaNome <=> o2.pessoaNome }
}

sorted.each{ item ->
fonte.inserirLinha(item)
}

//Retorno dos dados
retornar fonte