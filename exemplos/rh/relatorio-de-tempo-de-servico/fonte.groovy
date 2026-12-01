/**
* Componentes
*/
getValorPorExtenso = importar("valor_por_extenso").getValorPorExtenso


/**
* Modelo de dado do relatório
*/
esquema = [
  nomePessoa           : Esquema.caracter,
  cpfPessoaFisica	   : Esquema.caracter,
  rgPessoaFisica	   : Esquema.caracter,
  periodo              : Esquema.caracter,
  resumoDiasRelatorio  : Esquema.caracter,
  totalLiquido         : Esquema.inteiro,
  totalDiasAverbado    : Esquema.inteiro,
   cnpjEntidade         : Esquema.caracter,

  dataEmissaoPorExtenso: Esquema.caracter,
  valorPorExtenso      : Esquema.caracter,
  
  assinatura1          : Esquema.caracter,
  assinatura2          : Esquema.caracter,
  assinatura3          : Esquema.caracter,
  
  frequenciaDias       : Esquema.lista(Esquema.objeto([
    ano         : Esquema.caracter,
    bruto       : Esquema.inteiro,
    faltas      : Esquema.inteiro,
    licencas    : Esquema.inteiro,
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


/*/
* Criando esquema
*/
fonte = Dados.dinamico.v2.novo(esquema)


/**
* Fonte de dados
*/
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteTempoServico = Dados.rh.v1.tempoServico
fonteEntidades = Dados.suite.licenciamento.v1.entidades;

exibirExperienciaAnterior = parametros.exibirExperienciaAnterior.selecionado.toString().toBoolean()
dataEmissao = parametros.dataEmissao.valor
assinatura1 = parametros.assinatura1.valor
assinatura2 = parametros.assinatura2.valor
assinatura3 = parametros.assinatura3.valor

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

def criarListaFrequenciaDias(items) {
  return items.stream()
  .map { item -> criarFrequenciaDias(item) }
  .collect()
}

def criarFrequenciaDias(item) {
  return [
    ano         : item.find { it.key == "ano" }?.value,
    bruto       : item.bruto,
    faltas      : item.faltas,
    licencas    : item.licencas,
    tempoLiquido: item.tempoLiquido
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


//def idPessoaFisica = getIdPessoaFisica(parametros.pessoaFisica.selecionado.valor)
def pessoaFisica = getPessoaFisica(parametros.pessoaFisica.selecionado.valor)

def idPessoaFisica = pessoaFisica.id
def cpfPessoaFisica = pessoaFisica.cpf
def rgPessoaFisica = pessoaFisica.rg

def param = ["idPessoaFisica": idPessoaFisica, "exibirExperienciaAnterior": exibirExperienciaAnterior ]
List listaFuncionarios = parametros.funcionarios.selecionados
if ( listaFuncionarios ) param['idFuncionarios'] = listaFuncionarios.collect{ Long.parseLong(it.toString()) }.join(',').toString()

if (dataEmissao) {
  param["dataEmissao"] = dataEmissao.formatar('yyyy-MM-dd')
}

imprimir param

fonteTempoServico.busca(campos:"pessoaFisica(nome,id),dataInicio,dataFinal,totalLiquido,totalDiasAverbado,cargoOcupados,frequenciaDias,totalDias,totalMeses,totalAnos",parametros: param).each { item ->
  
  def valorPorExtenso = getValorPorExtenso(item.totalLiquido)
  def mes = getMesPortugues(hoje)
  
  dadosRelatorio << [
    nomePessoa           : getNomeSocial(item.pessoaFisica.id)?:item.pessoaFisica.nome,
    cpfPessoaFisica		 : formataCpfCnpj(cpfPessoaFisica),
    rgPessoaFisica		 : rgPessoaFisica,
    cnpjEntidade         : formataCpfCnpj(cnpjEntidade),
    periodo              : "De ${item.dataInicio.formatar('dd/MM/yyyy')} a ${item.dataFinal.formatar('dd/MM/yyyy')}",
    dataEmissaoPorExtenso: "${cidadeEntidade}, ${hoje.formatar("dd")} de ${mes} de ${hoje.formatar("y")}",
    valorPorExtenso      : valorPorExtenso.substring(0, 1).toUpperCase() + valorPorExtenso.substring(1).toLowerCase(),
    resumoDiasRelatorio  : resumoDiasRelatorio(item.totalLiquido, item.totalAnos, item.totalMeses, item.totalDias),
    totalLiquido         : item.totalLiquido,
    totalDiasAverbado    : item.totalDiasAverbado,
    frequenciaDias       : criarListaFrequenciaDias(item.frequenciaDias),
    cargosOcupados       : criarCargosOcupados(item.cargoOcupados)
  ]
}
dadosRelatorio.each { item ->
  imprimir item
  fonte.inserirLinha(
    nomePessoa: item.nomePessoa,
    cpfPessoaFisica: item.cpfPessoaFisica,
    rgPessoaFisica: item.rgPessoaFisica,
    periodo: item.periodo,
    cnpjEntidade: formataCpfCnpj(cnpjEntidade),

    resumoDiasRelatorio: item.resumoDiasRelatorio,
    totalLiquido: item.totalLiquido,
    totalDiasAverbado: item.totalDiasAverbado,
    
    assinatura1: assinatura1 ? assinatura1 : "",
    assinatura2: assinatura2 ? assinatura2 : "",
    assinatura3: assinatura3 ? assinatura3 : "",
    
    dataEmissaoPorExtenso: item.dataEmissaoPorExtenso,
    valorPorExtenso: item.valorPorExtenso,
    frequenciaDias: item.frequenciaDias,
    cargosOcupados: item.cargosOcupados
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
  resumo += totalLiquido + " dia(s)"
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

retornar fonte

def getNomeSocial(idPessoa){
    nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}