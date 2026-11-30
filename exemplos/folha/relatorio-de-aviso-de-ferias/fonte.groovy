def fontePeriodoAquisitivo = Dados.folha.v2.periodoAquisitivo;
def fonteMatriculas = Dados.pessoal.v2.matriculas;

esquema = [
  dataDoAviso            : Esquema.caracter,
  codigoMatricula        : Esquema.caracter,
  nomePessoa             : Esquema.caracter,
  ctps				   : Esquema.caracter,
  serieCtps			   : Esquema.caracter,
  aquisicaoInicial       : Esquema.caracter,
  aquisicaoFinal         : Esquema.caracter,
  diasGozo               : Esquema.caracter,
  gozoInicial            : Esquema.caracter,
  gozoFinal              : Esquema.caracter,
  dataPagamento          : Esquema.caracter,
  dataRetorno            : Esquema.caracter,
  dataReferencia		   : Esquema.caracter,
  dataRecebimento		   : Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

//String filter = "id = 207390"
//def periodo = fontePeriodoAquisitivo.buscaPeriodoAquisitivo(primeiro:true, criterio : filter, campos: "dataInicial, dataFinal, situacao, saldo", parametros: ["matriculaId": 767709])

String filtroMatriculas = "id = ${parametros.funcionario.selecionado}"

def dadosMatriculas = fonteMatriculas.busca(primeiro: true, criterio: filtroMatriculas, campos: "codigoMatricula(numero), pessoa(nome, ctps, serieCtps)")

fonte.inserirLinha(
  dataDoAviso            : parametros.dataAviso.valor.formatar('dd/MM/yyyy'),
  codigoMatricula        : dadosMatriculas.codigoMatricula.numero,
  nomePessoa             : dadosMatriculas.pessoa.nome,
  ctps				   : dadosMatriculas.pessoa.ctps,
  serieCtps			   : dadosMatriculas.pessoa.serieCtps,
  aquisicaoInicial       : parametros.aquisicaoInicial.valor.formatar('dd/MM/yyyy'),
  aquisicaoFinal         : parametros.aquisicaoFinal.valor.formatar('dd/MM/yyyy'),
  diasGozo               : Datas.diferencaDias(parametros.aquisicaoInicial.valor,parametros.aquisicaoFinal.valor) + 1 ,
  gozoInicial            : parametros.gozoInicial.valor.formatar('dd/MM/yyyy'),
  gozoFinal              : parametros.gozoFinal.valor.formatar('dd/MM/yyyy'),
  dataPagamento          : parametros.dataRecebimento.valor.formatar('dd/MM/yyyy'),
  dataRetorno            : parametros.dataRetorno.valor.formatar('dd/MM/yyyy'),
  //dataReferencia		   : Datas.hoje().extenso,
  dataReferencia		   : "${getNomeDiaSemana(parametros.dataAviso.valor.formatar("EEEE"))}, ${parametros.dataAviso.valor.formatar("d")} de ${getNomeMes(Datas.mes(parametros.dataAviso.valor).toInteger())} de ${parametros.dataAviso.valor.formatar("y")}",
  dataRecebimento		   : parametros.dataRecebimento.valor.formatar('dd/MM/yyyy')
)

static def getNomeDiaSemana(String diaSemana) {
  LinkedHashMap diasSemana = [
    'Monday' : 'Segunda-feira',
    'Tuesday' : 'Terça-feira',
    'Wednesday' : 'Quarta-feira',
    'Thursday' : 'Quinta-feira',
    'Friday' : 'Sexta-feira',
    'Saturday' : 'Sábado',
    'Sunday' : 'Domingo'   
  ]
  return diasSemana[diaSemana] ?: diaSemana
}

static def getNomeMes(int mes) {
  LinkedHashMap meses = [
    1 : 'Janeiro',
    2 : 'Fevereiro',
    3 : 'Marco',
    4 : 'Abril',
    5 : 'Maio',
    6 : 'Junho',
    7 : 'Julho',
    8 : 'Agosto',
    9 : 'Setembro',
    10: 'Outubro',
    11: 'Novembro',
    12: 'Dezembro'
  ]
  return meses[mes]
}

retornar fonte