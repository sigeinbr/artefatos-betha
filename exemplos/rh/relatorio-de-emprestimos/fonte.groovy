def esquema = [
  funcionario  			 : Esquema.caracter,
  nome         			 : Esquema.caracter,
  numeroContrato		 : Esquema.caracter,
  situacaoEmprestimo	 : Esquema.caracter,
  valorTotal    		 : Esquema.numero,
  saldoAtual    		 : Esquema.numero,
  financiador   		 : Esquema.caracter,
  verba         		 : Esquema.caracter,
  numeroParcelas 		 : Esquema.inteiro,
  numeroParcelasQuitadas : Esquema.inteiro,
  numeroParcelasAbertas  : Esquema.inteiro,
  dataInicioDesconto 	 : Esquema.caracter,
  parcelas      		 : Esquema.lista(
    Esquema.objeto([
      valorParcela  : Esquema.numero,
      situacao      : Esquema.caracter,
      numero        : Esquema.caracter,
      dataParcela   : Esquema.caracter,
      dataPagamento : Esquema.caracter
    ])
  )
]

fonte = Dados.dinamico.v2.novo(esquema)



fonteEmprestimo = Dados.rh.v1.emprestimos;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;

String ordenacao = parametros.ordem.selecionado.toString()
List selecoesNumeroContrato = parametros.numeroContrato.selecionados.collect{ "'${it.toString()}'" }
boolean emitirParcelas = parametros.emitirParcelas.selecionado.toString().toBoolean()
String periodoInicial = parametros.periodoInicial.valor ? Datas.formatar(parametros.periodoInicial.valor, 'yyyy-MM-dd') : null
String periodoFinal = parametros.periodoFinal.valor ? Datas.formatar(parametros.periodoFinal.valor, 'yyyy-MM-dd') : null
List situacaoEmprestimo = parametros.situacaoEmprestimo.selecionados
List selecoesAvancadas = parametros.selecoesAvancadas.selecionados
List matriculas = parametros.matriculas.selecionados
List selecaoFinanciadores = parametros.selecaoFinanciadores.selecionados.collect { Long.parseLong(it.toString()) }

String filter = "matricula.id is not null"
if (matriculas.size() > 0 ){
  filter = "matricula.id in (${matriculas.join(',')}) " 
}

if (periodoInicial) filter += " and dataInicial >= $periodoInicial"
if (periodoFinal) filter += " and dataInicial <= $periodoFinal"
if (situacaoEmprestimo) filter += " and situacao in (${situacaoEmprestimo.collect { s -> "'$s'" }.join(',')})"


List listaMatriculasSelecao = []
if (selecoesAvancadas) {
  //imprimir("Possui seleção avançada")
  listaMatriculasSelecao = retornaMatriculasPelaSelacaoAvancada(selecoesAvancadas)
  if (!listaMatriculasSelecao) {
    //imprimir("Sem dados para emitir para as seleções avançadas seleciondas")
    return;
  };
    }

if (listaMatriculasSelecao.size() <= 50 && listaMatriculasSelecao) {
  filter += " and matricula.id in (${listaMatriculasSelecao.join(',')})"
}

if ( selecoesNumeroContrato ){
  filter += " and numeroContrato in (${selecoesNumeroContrato.join(',')})"
} 

//imprimir(filter)
def camposEmprestimo = "matricula(id, tipo, codigoMatriculaFormatado), pessoaJuridica(id, cnpj, razaoSocial, nomeFantasia, tipo), verba(banco(id, nome), configuracoesEvento(id, codigo), id, descricao), parcelas(id, numero, dataParcela, dataPagamento, valorParcela, situacao), id, tipo, dataInicial, dataFinal, dataInicioDesconto, numeroContrato, valorTotal, numeroParcelas, residuo, situacao, econsignado"
def dadosEmprestimo = fonteEmprestimo.busca(criterio: filter, ordenacao: "matricula.pessoa.nome asc", campos:camposEmprestimo)

List emprestimos = []
for (emprestimo in dadosEmprestimo) {
  
  if (listaMatriculasSelecao.size() > 50) {
    if (!listaMatriculasSelecao.contains(emprestimo.matricula.id)) continue;
  }
  
  //imprimir("Financiador : $emprestimo.pessoaJuridica.id")
  if (selecaoFinanciadores) {
    //imprimir("Possui filtro pelos financiadores : $selecaoFinanciadores")
    if (!selecaoFinanciadores.contains(Long.parseLong(emprestimo.pessoaJuridica.id.toString()))) continue;
  }
  
  //imprimir emprestimo
  Object registro = [
    funcionario   		   : getNomeSocial(emprestimo.matricula.id)?:emprestimo.matricula.codigoMatriculaFormatado,
    nome          		   : getNomePessoa(emprestimo.matricula.id),
    numeroContrato		   : emprestimo.numeroContrato,
    situacaoEmprestimo     : getSituacaoParcela(emprestimo.situacao),
    valorTotal    		   : emprestimo.valorTotal,
    saldoAtual    		   : getValorPago(emprestimo.valorTotal, emprestimo.parcelas),
    numeroParcelas		   : emprestimo.numeroParcelas,
    numeroParcelasQuitadas : emprestimo.parcelas.findAll{ parcelaPaga(it.situacao) }.size(),
    numeroParcelasAbertas  : emprestimo.parcelas.findAll{ !parcelaPaga(it.situacao) }.size(),
    parcelas      		   : emitirParcelas ? getParcelas(emprestimo.parcelas) : [],
    verba         		   : emprestimo.verba.descricao,
    dataInicioDesconto     : formataCompetencia(emprestimo.dataInicioDesconto.toString()),
    financiador   		   : "$emprestimo.pessoaJuridica.razaoSocial (C.N.P.J.: ${formataCnpj(emprestimo.pessoaJuridica.cnpj)})"
    
  ]
  
  if (ordenacao == "MATRICULA") {
    fonte.inserirLinha(registro)
  } else {
    emprestimos.add(registro)
  }
  
  
}

if (ordenacao == "FINANCIADOR") {
  emprestimos.sort { it.financiador }.each { fonte.inserirLinha(it) }
}

def getNomePessoa(matriculaId) {
  def matricula = fonteMatriculas.busca(primeiro: true, criterio: "id = $matriculaId", campos: "pessoa(nome ,id ,cpf)")
  return getNomeSocial(matricula.pessoa.id)?:matricula.pessoa.nome
}

def getParcelas(List parcelas) {
  return parcelas.findAll().collect { p ->
    [
      valorParcela  : p.valorParcela,
      situacao      : getSituacaoParcela(p.situacao),
      dataPagamento : p.dataPagamento ? Datas.formatar(p.dataPagamento, 'dd/MM/yyyy') : '',
      numero        : p.numero.toString(),
      dataParcela   : formataCompetencia(p.dataParcela.toString()),
    ]
  }.sort { Long.parseLong(it.numero) }
}

def formataCompetencia(String competencia) {
  try {
    return "${competencia[5..6]}/${competencia[0..3]}"
  } catch (ignore) {
    return competencia
  }
} 

def getValorPago(valorTotal, List parcelas) {
  return valorTotal - parcelas.sum(0, { p -> parcelaPaga(p.situacao) ? p.valorParcela : 0 })
}

def parcelaPaga(situacaoEmprestimoParcela) {
  switch (situacaoEmprestimoParcela) {
    case "PENDENTE":
    return false;
    case "BAIXA_MANUAL":
    return true;
    case "BAIXA_AUTOMATICA":
    return true
  }
}

def getSituacaoParcela(situacaoEmprestimoParcela) {
  switch (situacaoEmprestimoParcela) {
    case "EM_ANDAMENTO":
    return "Em andamento";
    case "QUITADO":
    return "Quitado";
    case "PROCESSANDO":
    return "Processando";
    case "PENDENTE":
    return "Pendente";
    case "BAIXA_MANUAL":
    return "Baixa manual";
    case "BAIXA_AUTOMATICA":
    return "Baixa automática"
  }
}

def paraData(valor) {
  if (valor instanceof java.util.Date) return valor;
  def dataString = valor.toString();
  def data;
  dataString = dataString.replaceAll(/\W/, '').trim()
  if (dataString.length() == 6) dataString += '01'
  dataString = dataString.take(6)
  try {
    dataString.replaceAll(/(\d{4}).*(\d{2}).*(\d{2})/) { tudo, ano, mes, dia -> data = Datas.data(ano.toInteger(), mes.toInteger(), dia.toInteger()) }
    return data
  } catch (e) {
    suspender "O valor ${valor} não pode ser convertido para uma data válida ${e}"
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

def retornaMatriculasPelaSelacaoAvancada(List selecoes) {
  //imprimir("id in (${selecoes.join(',')})")
  return fonteMatriculas.busca(campos: "id", parametros: [selecaoAvancada: "id in (${selecoes.join(',')})"]).collect { it.id }
}

retornar fonte

def getNomeSocial(idPessoa){
    nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}