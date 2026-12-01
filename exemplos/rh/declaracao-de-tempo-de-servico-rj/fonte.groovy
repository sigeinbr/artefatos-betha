/**
* Componentes
*/
getValorPorExtenso = importar("valor_por_extenso").getValorPorExtenso

/**
* Modelo de dado do relatório
*/
esquema = [
  nomePessoa           : Esquema.caracter,
  sexoPessoa           : Esquema.caracter,
  dataNascimentoPessoa : Esquema.caracter,
  pisPessoa            : Esquema.caracter,
  filiacaoPessoa       : Esquema.caracter,
  codigoMatricula      : Esquema.caracter,
  dataAdmissao         : Esquema.caracter,
  dataDemissao         : Esquema.caracter,
  dataFinal            : Esquema.caracter,
  cargo                : Esquema.caracter,
  descLotFisica        : Esquema.caracter,
  numLotFisica         : Esquema.caracter,
  cpfPessoaFisica	   : Esquema.caracter,
  rgPessoaFisica	   : Esquema.caracter,
  periodo              : Esquema.caracter,
  resumoDiasRelatorio  : Esquema.caracter,
  cnpjEntidade         : Esquema.caracter,
  
  dataEmissaoPorExtenso: Esquema.caracter,
  valorPorExtenso      : Esquema.caracter,
  
  assinatura1          : Esquema.caracter,
  assinatura2          : Esquema.caracter,
  //assinatura3          : Esquema.caracter,
  
  frequenciaDias             : Esquema.lista(Esquema.objeto([
    ano                      : Esquema.caracter,
    bruto                    : Esquema.inteiro,
    faltas                   : Esquema.inteiro,
    licencas                 : Esquema.inteiro,
    licenca_sem_contribuicao : Esquema.inteiro,
    suspensoes               : Esquema.inteiro,
    disponibilidade          : Esquema.inteiro,
    outras                   : Esquema.inteiro,
    tempoLiquido             : Esquema.inteiro
  ])),
  
  listaAverbacao       : Esquema.lista(Esquema.objeto([
    periodoInicial     : Esquema.data,
    periodoFinal       : Esquema.data,
    razaoSocial	       : Esquema.caracter,
    periodoDias        : Esquema.inteiro
  ]))
]
periodoDiasTotais = 0

/*/
* Criando esquema
*/
fonte = Dados.dinamico.v2.novo(esquema)


/**
* Fonte de dados
*/
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
fonteMatriculas = Dados.pessoal.v2.matriculas;

exibirExperienciaAnterior = parametros.exibirExperienciaAnterior.selecionado.toString().toBoolean()
dataEmissao = parametros.dataEmissao.valor
assinatura1 = parametros.assinatura1.valor
assinatura2 = parametros.assinatura2.valor
//assinatura3 = parametros.assinatura3.valor

/**
* Variáveis
*/
dadosRelatorio = []
hoje = Datas.hoje()
cidadeEntidade = null
cnpjEntidade = null
fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "cnpj, municipio(nome)").each { entidade ->
  cidadeEntidade = entidade.municipio.nome
  cnpjEntidade = entidade.cnpj
}

/**
* Métodos e closures
*/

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

//def idPessoaFisica = getIdPessoaFisica(parametros.pessoaFisica.selecionado.valor)
def pessoaFisica = getPessoaFisica(parametros.pessoaFisica.selecionado.valor)
imprimir "param" + pessoaFisica
def idPessoaFisica = pessoaFisica.id
def cpfPessoaFisica = pessoaFisica.cpf
def rgPessoaFisica = pessoaFisica.rg

def param = ["idPessoaFisica": idPessoaFisica, "exibirExperienciaAnterior": exibirExperienciaAnterior ]
listFuncionarios = parametros.funcionarios?.selecionados?.valor
imprimir "" + listFuncionarios
/*List listaFuncionarios = parametros.funcionarios.selecionados
if ( listaFuncionarios ) param['idFuncionarios'] = listaFuncionarios.collect{ Long.parseLong(it.toString()) }.join(',').toString()*/

if (dataEmissao) {
  param["dataEmissao"] = dataEmissao.formatar('yyyy-MM-dd')
}

listaAverbacao = []

//PEGAR AS EXPERIÊNCIAS ANTERIORES (AVERBAÇÕES)
/*fonteExperienciaAnterior = Dados.rh.v1.experienciaAnterior;
filtroExperienciaAnterior = "pessoafisica.id = ${idPessoaFisica}"*/
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;

filtroPessoaFisica = "id = ${idPessoaFisica}"

dadosPessoaFisica = fontePessoaFisica.busca(criterio: filtroPessoaFisica,campos: "nome")

percorrer (dadosPessoaFisica) { itemPessoaFisica ->
  nomePessoaFisica = itemPessoaFisica.nome
}
fonteAverbacaoDetalhada = Dados.rh.v1.averbacaoDetalhada;
filtroAverbacaoDetalhada = "nomePessoaFisica = '${nomePessoaFisica}'"
dadosExperienciaAnterior = fonteAverbacaoDetalhada.busca(criterio: filtroAverbacaoDetalhada,campos: "contagemTempo, tipoAverbacao, periodoInicial, periodoFinal, experienciaAnterior(pessoaJuridica(razaoSocial)), matricula.pessoa.id")

fonteEntidade = Dados.pessoal.v2.entidade;
dadosEntidade = fonteEntidade.buscaEntidade(campos: "nome")
percorrer (dadosEntidade) { itemEntidade ->
	nomeEntidade = itemEntidade.nome
}
percorrer (dadosExperienciaAnterior) { iea ->
  verificaId = iea.idPessoaFisica
  se(verificaId in idPessoaFisica){
  } senao {
  	continuar()
  }
  verificaTipo = iea.contagemTempo
  if(verificaTipo == 'TEMPO_DE_SERVICO'){
    periodoInicial = iea.periodoInicial
    periodoFinal = iea.periodoFinal
    razaoSocial = iea.experienciaAnterior.pessoaJuridica.razaoSocial ?:nomeEntidade
    periodoDias = Datas.diferencaDias(periodoInicial, periodoFinal) +1
    
    if (periodoFinal.ano != 1800) {
      
      existe = listaAverbacao.any { item ->
        item.periodoInicial == periodoInicial &&
          item.periodoFinal == periodoFinal &&
          item.razaoSocial == razaoSocial
      }
      
      if (!existe) {
        periodoDiasTotais += periodoDias
        imprimir "Dias totais = " + periodoDiasTotais  
        listaAverbacao << [
          periodoInicial: periodoInicial,
          periodoFinal: periodoFinal,
          razaoSocial: razaoSocial,
          periodoDias: periodoDias
        ]
      }
    }
  }
}

imprimir "teste 0"
if(listFuncionarios){
  filtroMatriculas = Criterio.onde("pessoa.cpf").igual(cpfPessoaFisica).e("id").contidoEm(listFuncionarios,[delimitador:""])
}else{
  filtroMatriculas = "pessoa.cpf = '$cpfPessoaFisica'"
}
itemMatriculas = fonteMatriculas.busca(criterio: filtroMatriculas,campos: "pessoa(nome, sexo, dataNascimento, pis, filiacao(nome, tipoFiliacao)), funcionario(recebido(descricaoLotacaoFisicaOrigem), cargo(descricao)), codigoMatricula(numero), rescisao(id, data), id, dataInicioContrato", ordenacao: "dataInicioContrato desc", primeiro:true)
imprimir "teste 01"
//Lotação Física
lotacaoFisica = Dados.pessoal.v2.matriculas.buscaMatriculaLotacaoFisica(campos: "lotacaoFisica(descricao, numero)", parametros: ["matriculaId": itemMatriculas.id], primeiro: true)

//COMEÇO DA NOVA LÓGICA
imprimir "teste 02"
fonteAfastamentos = Dados.pessoal.v2.afastamentos

dadosAfastamentos = fonteAfastamentos.busca(
  criterio: "matricula.id = $itemMatriculas.id",
  campos: "tipoAfastamento(classificacao, id), inicioAfastamento, fimAfastamento, unidade, id, abonar"
)
imprimir "idMatricula: $itemMatriculas.id ; dadosAfastamentos: ${dadosAfastamentos.size()}"
imprimir "dadosAfastamentos tipo: ${dadosAfastamentos.collect{it.tipoAfastamento.classificacao}.unique().join(",")}"
imprimir "teste 03"
fonteMatriculas = Dados.pessoal.v2.matriculas
criterioMat = Criterio.onde("pessoa.cpf").igual(cpfPessoaFisica).e("id").contidoEm(listFuncionarios,[delimitador:""])
imprimir "criterioMat: $criterioMat"
matriculas = fonteMatriculas.busca(
  criterio: criterioMat,
  campos: "id, dataInicioContrato, rescisao(id, data)",
  ordenacao: "dataInicioContrato asc"
)
imprimir "teste 04" + matriculas[0].dataInicioContrato
dataInicioContrato = matriculas[0].dataInicioContrato

ultimaMatricula = matriculas[matriculas.size() - 1]
imprimir "ultima matricula = " + ultimaMatricula
hoje = Datas.hoje()

se (ultimaMatricula.rescisao?.data.ano > 1800) {
  
  dataFinalCalculo = ultimaMatricula.rescisao.data
  
} senao {
  
  dataFinalCalculo = Datas.data(
    hoje.ano,
    hoje.mes,
    hoje.dia
  )
}

listaRelatorio = []
imprimir "teste 05"
// Monta a lista de anos
percorrer((dataInicioContrato.ano..dataFinalCalculo.ano)) { ano ->
  
  inicioPeriodo = Datas.data(ano, 1, 1)
  fimPeriodo = Datas.data(ano, 12, 31)
  
  se (ano == dataInicioContrato.ano) {
    inicioPeriodo = dataInicioContrato
  }
  
  se (ano == dataFinalCalculo.ano) {
    fimPeriodo = dataFinalCalculo
  }
  
  bruto = Datas.diferencaDias(inicioPeriodo, fimPeriodo) + 1
  
  listaRelatorio << [
    ano: ano,
    bruto: bruto,
    faltas: 0,
    licencas: 0,
    licenca_sem_contribuicao: 0,
    suspensoes: 0,
    disponibilidade: 0,
    outras: 0,
    tempoLiquido: bruto
  ]
}
imprimir "teste 1"
fonteTipoAfastamento = Dados.pessoal.v1.tipoAfastamento;
filtroTipoAfastamento = "perdeTempoServico is true"
dadosTipoAfastamento = fonteTipoAfastamento.busca(criterio: filtroTipoAfastamento,campos: "perdeTempoServico, id")
idAfastamento = []
percorrer (dadosTipoAfastamento) { itemTipoAfastamento ->
  	idAfastamento << itemTipoAfastamento.id
}

// Distribui os afastamentos por exercício
percorrer(dadosAfastamentos) { afastamento ->
  imprimir "afastamento: $afastamento"
  se (afastamento.unidade != "DIAS") {
    imprimir "cancelado"
    continuar()
  }
  listAfastamento = [98938G, 98940G]
  /* COMENTADO PORQUE ESTAVA PEGANDO ESPECIFICAMENTE 
if(!(afastamento.tipoAfastamento.id in listAfastamento)) {
    imprimir "cancelado afast especifico"
    continuar()
  }
*/
  
  percorrer(listaRelatorio) { linha ->
    imprimir "linha lista relatorio: $linha"
    
    inicioAno = Datas.data(linha.ano, 1, 1)
    fimAno = Datas.data(linha.ano, 12, 31)
    
    // Para o último ano, respeita a data final do cálculo
    se (linha.ano == dataFinalCalculo.ano) {
      fimAno = dataFinalCalculo
    }
    
    inicio = afastamento.inicioAfastamento
    fim = afastamento.fimAfastamento
    imprimir "inicio: $inicio; fim: $fim"
    
    
    se (inicio < inicioAno) {
      inicio = inicioAno
    }
    
    se (fim > fimAno) {
      fim = fimAno
    }
    
    imprimir "inicio modificado: $inicio; fim: $fim"
    
    se (inicio <= fim) {
      imprimir "inicio antes do fim"
      
      dias = Datas.diferencaDias(inicio, fim) + 1
      
      tipo = afastamento.tipoAfastamento.classificacao
      
      imprimir "tipo: $tipo, dias: $dias"
      se (tipo == "FALTA" && !afastamento.abonar) {
        imprimir "somou dias falta"
        linha.faltas += dias
      }
      
      se (
        tipo == "LICENCA_COM_VENCIMENTOS" ||
        tipo == "ACOMPANHAR_MEMBRO_DA_FAMILIA_ENFERMO" ||
        tipo == "SERVICO_MILITAR"
      ){
        se(afastamento.tipoAfastamento.id in idAfastamento){
      	  linha.licencas += dias
          imprimir "" + dias
        }
      }
      
      se (tipo == "LICENCA_SEM_VENCIMENTOS") {
        linha.licenca_sem_contribuicao += dias
      }
      
      se (tipo == "SUSPENSAO") {
        linha.suspensoes += dias
      }
      
      se (tipo == "SERVIDOR_PUBLICO_EM_DISPONIBILIDADE") {
        linha.disponibilidade += dias
      }
      
      se (
        tipo != "FALTA" &&
        tipo != "LICENCA_COM_VENCIMENTOS" &&
        tipo != "SERVICO_MILITAR" &&
        tipo != "ACOMPANHAR_MEMBRO_DA_FAMILIA_ENFERMO" &&
        tipo != "LICENCA_SEM_VENCIMENTOS" &&
        tipo != "SUSPENSAO" &&
        tipo != "SERVIDOR_PUBLICO_EM_DISPONIBILIDADE"
      ) {
        se(afastamento.tipoAfastamento.id in idAfastamento){
        	linha.outras += dias
        }
      }
      
      linha.tempoLiquido =
        linha.bruto -
        linha.faltas -
        linha.licencas -
        linha.licenca_sem_contribuicao -
        linha.suspensoes -
        linha.disponibilidade -
        linha.outras
    }
  }
}

//FIM DA NOVA LÓGICA

def mes = getMesPortugues(hoje)

filiacaoPessoa = itemMatriculas.pessoa?.filiacao?.nome?.collect{it}?:""
filiacaoPessoa = filiacaoPessoa.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")

//CÁLCULO DO resumoDiasRelatorio
// Se houver rescisão, usa a data da rescisão.
// Caso contrário, usa a data de hoje.
primeiraMatricula = matriculas[0]
ultimaMatricula = matriculas[matriculas.size() - 1]

hoje = Datas.hoje()

se (ultimaMatricula.rescisao?.data.ano > 1800) {
  
  dataFinalCalculo = ultimaMatricula.rescisao.data
  
} senao {
  
  dataFinalCalculo = Datas.data(
    hoje.ano,
    hoje.mes,
    hoje.dia
  )
}
imprimir "periodoDiasTotais = $periodoDiasTotais"

diasPerdidos = listaRelatorio.sum {
  it.faltas + it.licencas + it.licenca_sem_contribuicao + it.suspensoes + it.disponibilidade + it.outras
} ?: 0


inicio = Datas.removeDias(primeiraMatricula.dataInicioContrato, periodoDiasTotais)
inicio = Datas.adicionaDias(inicio, diasPerdidos)
imprimir "Testedias" + inicio
fim = dataFinalCalculo

anos = Datas.diferencaAnos(inicio, fim, true)

dataAux = Datas.adicionaMeses(inicio, anos * 12)

meses = Datas.diferencaMeses(dataAux, fim)

dataTeste = Datas.adicionaMeses(dataAux, meses)

se (dataTeste > fim) {
  meses = meses - 1
  dataTeste = Datas.adicionaMeses(dataAux, meses)
}

dias = Datas.diferencaDias(dataTeste, fim)
//

//atoDesligamento = !getAtoRescisao(itemMatriculas.id).isEmpty() ? getAtos(atoRescisao) : ''

periodo = "De ${itemMatriculas.dataInicioContrato.formatar("dd/MM/yyyy")} a ${dataFinalCalculo.formatar("dd/MM/yyyy")}"

dadosRelatorio << [
  nomePessoa           : itemMatriculas.pessoa.nome,
  sexoPessoa           : itemMatriculas.pessoa.sexo,
  dataNascimentoPessoa : itemMatriculas.pessoa.dataNascimento.formatar("dd/MM/yyyy"),
  pisPessoa            : itemMatriculas.pessoa.pis,
  filiacaoPessoa       : filiacaoPessoa,
  codigoMatricula      : itemMatriculas.codigoMatricula.numero,
  dataAdmissao         : itemMatriculas.dataInicioContrato.formatar("dd/MM/yyyy"),
  dataDemissao         : itemMatriculas.rescisao.id ? itemMatriculas.rescisao.data.format("dd/MM/yyyy") : "",
  //dataDemissao         : dadosMatriculas.rescisao.id ? dadosMatriculas.rescisao.data.format("dd/MM/yyyy") : !atoDesligamento.isEmpty() ? dataDesligamento : '',
  cargo                : itemMatriculas.funcionario.cargo.descricao,
  descLotFisica        : lotacaoFisica.lotacaoFisica.descricao,
  numLotFisica         : lotacaoFisica.lotacaoFisica.numero,
  cpfPessoaFisica	     : formataCpfCnpj(cpfPessoaFisica),
  rgPessoaFisica	     : rgPessoaFisica,
  cnpjEntidade         : formataCpfCnpj(cnpjEntidade),
  //periodo              : "De ${item.dataInicio.formatar('dd/MM/yyyy')} a ${item.dataFinal.formatar('dd/MM/yyyy')}",
  periodo              : periodo,
  dataEmissaoPorExtenso: "${cidadeEntidade}, ${hoje.formatar("dd")} de ${mes} de ${hoje.formatar("y")}",
  resumoDiasRelatorio  : "${anos} ano(s), ${meses} mes(es) e ${dias} dia(s)",
  //frequenciaDias       : criarListaFrequenciaDias(item.frequenciaDias),
  frequenciaDias       : listaRelatorio,
  listaAverbacao       : listaAverbacao
]

//imprimir dadosRelatorio

dadosRelatorio.each { item ->
  fonte.inserirLinha(
    nomePessoa: item.nomePessoa,
    sexoPessoa: item.sexoPessoa,
    dataNascimentoPessoa: item.dataNascimentoPessoa,
    pisPessoa: item.pisPessoa,
    filiacaoPessoa: item.filiacaoPessoa,
    codigoMatricula: item.codigoMatricula,
    dataAdmissao: item.dataAdmissao,
    dataDemissao: item.dataDemissao,
    cargo: item.cargo,
    descLotFisica: item.descLotFisica,
    numLotFisica: item.numLotFisica,
    cpfPessoaFisica: item.cpfPessoaFisica,
    rgPessoaFisica: item.rgPessoaFisica,
    periodo: item.periodo,
    cnpjEntidade: formataCpfCnpj(cnpjEntidade),
    
    resumoDiasRelatorio: item.resumoDiasRelatorio,
    
    assinatura1: assinatura1 ? assinatura1 : "",
    assinatura2: assinatura2 ? assinatura2 : "",
    //assinatura3: assinatura3 ? assinatura3 : "",
    
    dataEmissaoPorExtenso: item.dataEmissaoPorExtenso,
    frequenciaDias: item.frequenciaDias,
    listaAverbacao: item.listaAverbacao
  )
}

/**
* Funções Auxliares
*/
def getPessoaFisica(String cpf){
  pessoaFisica = fontePessoaFisica.busca(criterio: "cpf = '$cpf'", campos: "id, cpf, numeroRgIdentidade", primeiro : true)//?.id
  return [
    id: pessoaFisica.id,
    cpf: pessoaFisica.cpf,
    rg: pessoaFisica.numeroRgIdentidade
  ]
}

def resumoDiasRelatorio(totalLiquido, ano, mes, dia) {
  String resumo = ""
  resumo += totalLiquido + " dia(s), correspondendo a"
  if (ano > 0) resumo += " " + ano + " anos";
  if (mes > 0) resumo += ", " + mes + " meses";
  if (dia > 0) resumo += " e " + dia + " dias";
  resumo += ".";
  return resumo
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

def getAtoRescisao(idMatricula){
  dadosResc = []
  fonteCadastroRescisao = Dados.'folha-minhafolha'.v2.cadastroRescisao;
  dadosRescisao = fonteCadastroRescisao.busca(criterio: "matricula.id = $idMatricula", campos: "atoId, dataPagamento").each{ itemRescisao ->
    //imprimir itemRescisao
    dadosResc = [
      idAto: itemRescisao.atoId,
      dataPagamento: itemRescisao.dataPagamento.format("dd/MM/yyyy")
    ]
  }
  
  return dadosResc
}

retornar fonte

def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}