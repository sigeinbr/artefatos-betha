esquema = [
  tipo: Esquema.caracter,
  solicitante: Esquema.caracter,
  instituidor: Esquema.caracter,
  ato: Esquema.caracter,
  motivo: Esquema.caracter,
  tipoCalculo: Esquema.caracter,
  percentualProporcional: Esquema.caracter
]

instituidor = ""
solicitante = ""
tipo = ""
tipoCalculo = ""
registro = []

//Fontes
fonte = Dados.dinamico.v2.novo(esquema)
fonteProcessoAposentadoriaPensao = Dados.rh.v1.processoAposentadoriaPensao;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;

//Parâmetros
pInstituidor = parametros.pInstituidor.selecionado
pSelecaoAvancada = parametros.pSelecaoAvancada?.selecionados?.valor

//Campos
camposProcessoAposentadoriaPensao = "id, tipo, instituidor(id), ato(id, numeroOficial), motivo(id, descricao), tipoCalculo, percentualProporcional, matriculaSolicitante(id), servidorSolicitante(id, nome)"

//Critérios
criterioProcessoAposentadoriaPensao = ""

if(pInstituidor){
	criterioProcessoAposentadoriaPensao = "instituidor.id = $pInstituidor"
}

filtroSelecaoAvancada = ''
if (pSelecaoAvancada) {
  filtroSelecaoAvancada = "id in (${pSelecaoAvancada.join(',')})"
}

param = [selecaoAvancada: filtroSelecaoAvancada]

dadosProcessoAposentadoriaPensao = fonteProcessoAposentadoriaPensao.busca(campos: camposProcessoAposentadoriaPensao, criterio: criterioProcessoAposentadoriaPensao, parametros: param)


dadosProcessoAposentadoriaPensao.each{ item ->
    
    idsMatricula = []
    idsMatricula << item.instituidor.id
    idsMatricula << item.matriculaSolicitante.id
    
    mapMatriculas = fonteMatriculas.busca(campos: "id, pessoa(nome, id)", criterio: "id in (${idsMatricula.join(',')})").groupBy { it.id }

    
    if(item.servidorSolicitante){
      solicitante = getNomeSocial(item.servidorSolicitante.id)?:item.servidorSolicitante.nome
      imprimir "servidor 1"
    } else {
      solicitante = getNomeSocial(mapMatriculas[item.matriculaSolicitante.id]?.pessoa?.id[0])?:mapMatriculas[item.matriculaSolicitante.id]?.pessoa?.nome[0]?:""
      imprimir "servidor 2"
    }
    instituidor = ""
    if(mapMatriculas[item.instituidor.id]){
    	instituidor = mapMatriculas[item.instituidor.id]?.pessoa?.nome[0]?:""
    }
   
  
dadosPessoaFisica = fontePessoaFisica.busca(campos: "nomeSocial, id, nome", criterio: "id = $item.matriculaSolicitante.id")
    
    dadosPessoaFisica.each{ itemPessoaFisica ->
      if(item.servidorSolicitante.id != 0){
      	solicitante = itemPessoaFisica.nomeSocial ?: itemPessoaFisica.nome
        imprimir "servidor 3"
      }
    }

 
   
    switch(item.tipo){
      case 'PENSAO' : tipo = 'Pensão'; break; 
      case 'MORTE' : tipo = 'Por morte'; break; 
      case 'APOSENTADORIA' : tipo = 'Aposentadoria'; break; 
      case 'COMPULSORIA' : tipo = 'Compulsória'; break; 
      case 'ESPECIAL' : tipo = 'Especial'; break; 
      case 'IDADE' : tipo = 'Por idade'; break; 
      case 'INVALIDEZ' : tipo = 'Invalidez'; break; 
      case 'TEMPO_SERVICO' : tipo = 'Por tempo de serviço'; break; 
    }
    
    switch(item.tipoCalculo){
      case 'ULTIMA_REMUNERACAO' : tipoCalculo = 'Última remuneração'; break;
      case 'MEDIA_MAIORES_SALARIOS' : tipoCalculo = 'Média de 80% dos maiores salários'; break;
    }
    registro << [
      tipo: tipo,
      solicitante: solicitante?:"-",
      instituidor: instituidor?: "-",
      ato: item.ato.numeroOficial?:"-",
      motivo: item.motivo.descricao?:"-",
      tipoCalculo: tipoCalculo,
      percentualProporcional: item.percentualProporcional
    ]
}
 registro.each{ item ->
  	fonte.inserirLinha(item)
  }

retornar fonte
def getNomeSocial(idPessoa){
    nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}