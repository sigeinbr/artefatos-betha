// -------------------------- Parâmetro Período ---------------------------------

competenciaInicio = parametros.competencia1.valor
competenciaInicio = competenciaInicio.formatar("yyyy-MM-dd")
competenciaInicio = competenciaInicio + "T00:00:00.000"
competenciaInicioAno = "2000-01-01T00:00:00.000"


competenciaFim = parametros.competencia2.valor
competenciaFim = competenciaFim.formatar("yyyy-MM-dd")
competenciaFim = competenciaFim.toString() + "T00:00:00.000"

// -------------------------- Parâmetro Seleção Avançada ----------------------
filtroSelecaoAvancada = ''
selecaoAvancada = parametros.selecaoAvancada.selecionados
if (selecaoAvancada.size() > 0) {
  selecaoId = ("" + selecaoAvancada).substituir("[", "").substituir("]", "")
  filtroSelecaoAvancada = "id in ($selecaoId)"
}

// -------------------------- Parâmetro de Matrículas -----------------------
pMatricula = ''
se(parametros.matricula.selecionados?:null) {
  selecaoId = ("" + parametros.matricula.selecionados).substituir("[", "").substituir("]", "")
  pMatricula = "and (id in ($selecaoId) or origem.id in ($selecaoId))"
}

//Esquema

esquema = [
  dataAlteracao   : Esquema.data,
  matriculaNumero  : Esquema.caracter,
  nome             : Esquema.caracter,
  cargo            : Esquema.caracter,
  cargoAnterior    : Esquema.caracter
]

//Fontes e Arrays

fonte = Dados.dinamico.v2.novo(esquema)
dados = []
matriculas = []
def historicosMatricula = []
def historicosMatriculaComAnterior = []  

// ----------------------- Critério ------------------------------------------ //
ordemGeral = "${parametros.ordemGeral.selecionado}"

def criterioFinal = "inicioVigencia >= \"$competenciaInicioAno\" and inicioVigencia <= \"$competenciaFim\" $pMatricula"

imprimir "Criterio Final: " + criterioFinal

//Consulta
histCargos = Dados.pessoal.v2.historicoMatricula.buscaHistoricoMatricula(criterio : criterioFinal, campos: "codigoMatricula(numero), pessoa(nome), inicioVigencia, funcionario(cargoAlterado, cargo(descricao))",ordenacao: "pessoa.nome,inicioVigencia", parametros: ["selecaoAvancada": filtroSelecaoAvancada])

//Pega todos os históricos dentro do período especificado
histCargos.each { historicoMatricula ->  
    historicosMatricula << historicoMatricula
}

//Busca dentro dos históricos as informações necessárias
if (historicosMatricula.size() > 0) {
  for (def i = 1; i < historicosMatricula.size(); i++) {
    if(historicosMatricula[i].inicioVigencia > Date.parse("yyyy-MM-dd", competenciaInicio)){
      historicosMatriculaComAnterior << [
        dataAlteracao                 : historicosMatricula[i].inicioVigencia,
        matriculaNumero               : historicosMatricula[i].codigoMatricula.numero,
        nome                          : historicosMatricula[i].pessoa.nome,
        cargo						  : historicosMatricula[i].funcionario.cargo.descricao,
        
        cargoAnterior				  : historicosMatricula[i-1].funcionario.cargo.descricao ,
        //Sinaliza o histórico que tiver cargo alterado
        nomeAnterior                  : historicosMatricula[i-1].pessoa.nome,
        cargoAlterado                 : historicosMatricula[i].funcionario.cargoAlterado
      ]
    } 
  }  
  
  //Filtra apenas históricos que tiveram alteração salarial
  historicosMatriculaComAnterior = historicosMatriculaComAnterior.findAll{
    it.cargoAlterado || (it.cargo != it.cargoAnterior && it.nome == it.nomeAnterior)
  }
  
  //Agrupa todos históricos de uma matricula para iserção da linha
  if(historicosMatriculaComAnterior){
    matriculas << [
      nome               : historicosMatriculaComAnterior[0].nome,
      matriculaNumero    : historicosMatriculaComAnterior[0].matriculaNumero,
      historicosMatricula: historicosMatriculaComAnterior
    ]
  }
}


//Ordenação da lista
if (ordemGeral == 'nome') {
  sorted = matriculas.sort { o1, o2 -> o1.nome <=> o2.nome ?: o1.matriculaNumero <=> o2.matriculaNumero }
} else {
  sorted = matriculas.sort { o1, o2 -> o1.matriculaNumero <=> o2.matriculaNumero ?: o1.nome <=> o2.nome }
}

sorted.each { item ->
  
  item.historicosMatricula.each { matricula ->
    
    
    fonte.inserirLinha(
      [           	
        dataAlteracao                 : matricula.dataAlteracao,
        matriculaNumero               : matricula.matriculaNumero,
        nome                          : matricula.nome,
        cargo                         : matricula.cargo,
        cargoAnterior                 : matricula.cargoAnterior
      ]
    )
  }
}

retornar fonte