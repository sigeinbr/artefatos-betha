// Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  nome 			          	: Esquema.caracter,
  sexo 			          	: Esquema.caracter,
  grauEscolaridade 		  	: Esquema.caracter,
  situacaoGrauEscolaridade  : Esquema.caracter,
  dataNascimento 			: Esquema.data,
  cpf 			          	: Esquema.caracter,
  numeroRgIdentidade 		: Esquema.caracter,
  orgaoEmissorRg 			: Esquema.caracter,
  numeroPisPasep 			: Esquema.caracter,
  dependentes				: Esquema.lista(Esquema.objeto([
    nomeDependente        : Esquema.caracter,
    dataNascDep 	      : Esquema.data,
    grauDependente  	  : Esquema.caracter,
    dataInicioDependente  : Esquema.data,
    dependenteIrrf        : Esquema.caracter,
    dependenteSalFamilia  : Esquema.caracter,
    dependentePensao      : Esquema.caracter
  ]))
]

// -------------------------- Fontes de Dados Utilizadas ----------------------
fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteMatriculas = Dados.pessoal.v2.matriculas

// -------------------------- Parâmetro de Pessoas ----------------------------
if(parametros.pessoaSelecao.selecionados.size() > 0) {
  pessoaSelecao = parametros.pessoaSelecao.selecionados
} else {
  pessoaSelecao = []
}

// -------------------------- Parâmetro Seleção Avançada ----------------------
if (parametros.selecaoAvancada.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
} else {
  filtroSelecaoAvancada = ''
}

// -------------------------- Parâmetros gerais -------------------------------
paramDep = parametros.paramDep.selecionado
dependentes = []

// --------------------------- Adiciona ID pessoas das matriculas à lista de pessoas do parâmetro  --------------------------------
listaPessoasMatriculas = []
if (filtroSelecaoAvancada != '') {
  fonteMatriculas.busca(campos: "pessoa(id)", parametros: [selecaoAvancada: filtroSelecaoAvancada]).each { listMat ->
    listaPessoasMatriculas << listMat.pessoa.id
  }
}

// Distinct da lista
listaPessoasMatriculas = listaPessoasMatriculas.unique()

// Tratamento da lista para o critério
filtroPessoasCriterio = []
if (pessoaSelecao.size() > 0) {
  filtroPessoasCriterio = pessoaSelecao
} else if (listaPessoasMatriculas.size() > 0) {
  filtroPessoasCriterio = listaPessoasMatriculas
}

// --------------------------- Percorrer de pessoas ------------------------------------------
listaPessoas = []
camposPessoaFisica = "id, nome, sexo, grauEscolaridade, situacaoGrauEscolaridade, dataNascimento, cpf, numeroRgIdentidade, orgaoEmissorRg, numeroPisPasep"
for (dados in filtroPessoasCriterio) {
  criterioPessoas = "id = ${dados}".toString()
  fontePessoaFisica.busca(campos: camposPessoaFisica, criterio: criterioPessoas).each { listPess ->
    listaPessoas << listPess
  }
}
if (filtroPessoasCriterio.isEmpty()) {
  fontePessoaFisica.busca(campos: camposPessoaFisica).each { listPess ->
    listaPessoas << listPess
  }
}

// --------------------------- Percorrer depentes de pessoas - Apenas Parâmetro de dependentes ativo  --------------------------------
if (paramDep.toString() == "SIM" || paramDep.toString() == "apenasPessoasComDependentes") {
  for (mat in listaPessoas) {
    dependentes = []
    camposDependentesPessoasFisicas = "pessoaDependente(nome, dataNascimento), grau, dataInicio, irrf, salarioFamilia, pensao"
    for (depen in fontePessoaFisica.buscaDependente(campos: camposDependentesPessoasFisicas, parametros: [pessoaFisicaId: mat.id])) {
      dependentes <<[
        nomeDependente		 : depen.pessoaDependente.nome,
        dataNascDep 		 : depen.pessoaDependente.dataNascimento,
        grauDependente		 : depen.grau,
        dataInicioDependente : depen.dataInicio,
        dependenteIrrf 		 : depen.irrf,
        dependenteSalFamilia : depen.salarioFamilia,
        dependentePensao 	 : depen.pensao
      ]
      dependentes = dependentes.sort { a, b -> a.nomeDependente <=> b.nomeDependente ?: a.grauDependente <=> b.grauDependente }
    }
    
    if (dependentes.isEmpty() && paramDep.toString() == "apenasPessoasComDependentes") {
      continue
    }
    
    fonte.inserirLinha(
      pessoaId                 : mat.id,
      nome                     : mat.nome,
      sexo                     : mat.sexo,
      grauEscolaridade         : mat.$grauEscolaridade != "" ? mat.$grauEscolaridade.get("descricao") : '',
      situacaoGrauEscolaridade : mat.situacaoGrauEscolaridade,
      dataNascimento           : mat.dataNascimento,
      cpf                      : mat.cpf,
      numeroRgIdentidade       : mat.numeroRgIdentidade,
      orgaoEmissorRg           : mat.orgaoEmissorRg,
      numeroPisPasep           : mat.numeroPisPasep,
      dependentes              : dependentes
    )
  }
  //Fim do if do Parâmetro de dependentes
} else {
  // Inserir linha caso parâmetro de dependentes sejá "Não"
  listaPessoas.each { item ->
    fonte.inserirLinha(
      pessoaId                 : item.id,
      nome                     : item.nome,
      sexo                     : item.sexo,
      grauEscolaridade         : item.$grauEscolaridade != "" ? item.$grauEscolaridade.get("descricao") : '',
      situacaoGrauEscolaridade : item.situacaoGrauEscolaridade,
      dataNascimento           : item.dataNascimento,
      cpf                      : item.cpf,
      numeroRgIdentidade       : item.numeroRgIdentidade,
      orgaoEmissorRg           : item.orgaoEmissorRg,
      numeroPisPasep           : item.numeroPisPasep,
      dependentes              : dependentes
    )
  }
}

retornar fonte