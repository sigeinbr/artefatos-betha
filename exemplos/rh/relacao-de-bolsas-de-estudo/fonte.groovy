def esquema = [
  nome           	   : Esquema.caracter,
  instituicao	       : Esquema.caracter,
  vigencia             : Esquema.caracter,
  serieInicial         : Esquema.caracter,
  matricula            : Esquema.caracter,
  dataInicial          : Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

def fonteBolsaEstudos = Dados.rh.v1.bolsaEstudos;

def selecaoIndividual = parametros.selecaoIndividual.selecionados
def selecaoInstituicoes = parametros.selecaoInstituicoes.selecionados.collect{ Long.parseLong(it.toString()) }
def dataInicial = parametros.dataInicial.valor

String filter = "pessoaFisica.id is not null"

if ( selecaoIndividual.size() > 0 ) filter += " and pessoaFisica.id in (${selecaoIndividual.join(',')})"
if ( dataInicial ) filter += " and dataInicial >= ${dataInicial.formatar('yyyy-MM-dd')}"

imprimir "Filtro : $filter"

def dadosBolsaEstudos = fonteBolsaEstudos.busca(criterio : filter, campos: "matricula, dataInicial, instituicaoEnsino(id, razaoSocial, cnpj), pessoaFisica(id), id, bolsaAcompanhamento(serie, aprovado, periodoLetivo, observacao), duracao, periodoBolsa")

List bolsas = []

for ( bolsa in dadosBolsaEstudos ){
  
  if ( selecaoInstituicoes.size() > 0 ){
    if ( ! selecaoInstituicoes.contains(bolsa.instituicaoEnsino.id)) continue;
  }
  
  
  def pessoa = getDadosPessoa(bolsa.pessoaFisica.id)
  
  bolsas.add([
    nome           	   	: pessoa.nome,
    instituicao	       	: "$bolsa.instituicaoEnsino.razaoSocial - ${formataCnpj(bolsa.instituicaoEnsino.cnpj)}",
    vigencia           	: getSituacaoPeriodo(bolsa.duracao, bolsa.periodoBolsa),
    serieInicial        : bolsa.serieInicial.toString(),
    matricula           : bolsa.matricula,
    dataInicial         : Datas.formatar(bolsa.dataInicial, 'dd/MM/yyyy')
  ])  
}

String ordenacao = parametros.ordem.selecionado.toString()

bolsas.sort{ ordenacao == "BOLSISTA" ? it.nome : it.instituicao } 


bolsas.each{ fonte.inserirLinha(it) }


def getDadosPessoa(long pessoaId){
  def fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
  def dadosPessoaFisica = fontePessoaFisica.busca(primeiro : true, criterio: "id = $pessoaId", campos: "nome, cpf, dataNascimento, sexo")
  
  return dadosPessoaFisica
  
}

def getSituacaoPeriodo(duracao, situacao){
  switch (situacao){
    case "SEMANAL" :
    return "$duracao semanas";
    case "MENSAL" :
    return "$duracao meses";
    case "BIMESTRAL" :
    return "$duracao bimestres";
    case "TRIMESTRAL" :
    return "$duracao trimestres";
    case "QUADRIMESTRAL" :
    return "$duracao quadrimestres";
    case "SEMESTRAL" :
    return "$duracao semestres";
    case "ANUAL" :
    return "$duracao anos";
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

retornar fonte