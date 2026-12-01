esquema = [
  nomeTitular: Esquema.caracter,
  tipoMatriculaTitular: Esquema.caracter,
  cargoTitular: Esquema.caracter,
  competencia: Esquema.caracter,
  totalGeral: Esquema.numero,
  operadoraId: Esquema.caracter,
  operadora: Esquema.caracter,
  despesas: Esquema.lista(
    Esquema.objeto(
      [
        tipoDespesa: Esquema.caracter,
        nomeBeneficiario: Esquema.caracter,
        descricaoPlanoSaude: Esquema.caracter,
        subtotal: Esquema.numero,
        numeroContrato: Esquema.caracter,
        carteiraIdentificacao: Esquema.caracter
      ]
    )
  ) 
];


fonte = Dados.dinamico.v2.novo(esquema);


fonteDespesasPlanoSaude = Dados.rh.v1.despesasPlanoSaude;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;

pOperadoras = parametros.pOperadoras?.selecionados?.valor?.collect{ it.toLong() }

filtroDespesasPlanoSaude = montarFiltro();
imprimir filtroDespesasPlanoSaude


dadosDespesasPlanoSaude = fonteDespesasPlanoSaude.busca(criterio: filtroDespesasPlanoSaude, ordenacao:"competencia asc",campos: "matricula(pessoa(id)), matricula(id)")
dadosDespesasPlanoSaude.each { itemDespesa ->

  despesas = itemDespesa.despesas
  tamanho = 1
  
  if (pOperadoras) {
    despesas = itemDespesa.despesas
    	.findAll { it.planoSaude.configuracao.empresa.id in pOperadoras }
    	.groupBy { it.planoSaude.configuracao.empresa.id }
   		.values()
   
    if (despesas.isEmpty()) {
      return
    }
    tamanho = despesas.size()
  }
  
  for (i = 0; i < tamanho; i++) {
    if (pOperadoras) { 
      despesa = despesas[i]
    } else {
      despesa = despesas
    }
    fonte.inserirLinha(montarRegistro(itemDespesa, despesa));
  }
}


def montarRegistro(linha, despesa) {
  
  Object registro = [
    nomeTitular: getNomeSocial(linha.matricula.pessoa.id)?:linha.matricula.pessoa.nome,
    cargoTitular: linha.matricula.funcionario.cargo.descricao,
    competencia: formatCompetencia(linha.competencia),
    tipoMatriculaTitular: linha.matricula.$tipo? linha.matricula.$tipo.get("descricao"): "",
    operadoraId: pOperadoras ? despesa.planoSaude.configuracao.empresa.id[0] : null,
    operadora: pOperadoras ? despesa.planoSaude.configuracao.empresa.razaoSocial[0] : null,
    despesas: montarDespesas(linha, despesa),
    totalGeral: getTotalGeral(despesa)
  ];
  
  imprimir JSON.escrever(registro);
  return registro;
}

def getTotalGeral(despesas) {
  return despesas.stream().collect{despesa -> despesa.valor}.sum();
}

def montarDespesas(linha, despesas) {  
  return despesas.collect {it -> resolveDespesa(it,linha.matricula.id)};  
}

def resolveDespesa(Object despesa, long idMatricula) {
  return [  
    nomeBeneficiario: getNomeSocial(despesa.beneficiario.id)?:despesa.beneficiario.nome,
    tipoDespesa: despesa.$tipo.get("descricao"),
    descricaoPlanoSaude: despesa.planoSaude.configuracao.descricao,
    subtotal: despesa.valor,
    numeroContrato: despesa.planoSaude.numeroContrato,
    carteiraIdentificacao:despesa.planoSaude.carteiraIdentificacao
  ]
}

def formatCompetencia(competencia) {
  return competencia.toString().split("-").reverse().join("/");
}


def montarFiltro() {
  def filter = []
  def matriculaParam = parametros.funcionario.selecionado? parametros.funcionario.selecionado.toString() : null;
  def competenciaInicialParam = parametros.competenciaInicial.valor?  parametros.competenciaInicial.valor.toString() : null; 
  def competenciaFinalParam = parametros.competenciaFinal.valor?  parametros.competenciaFinal.valor.toString(): null; 
  
  if(!!matriculaParam) filter.add(Criterio.onde("matricula.id").igual(matriculaParam.toInteger()));
  if(!!competenciaInicialParam) filter.add(Criterio.onde("competencia").maiorOuIgualQue(competenciaInicialParam));
  if(!!competenciaFinalParam) filter.add(Criterio.onde("competencia").menorOuIgualQue(competenciaFinalParam));
  
  
  return filter.join(" and ");
  
}

retornar fonte;

def getNomeSocial(idPessoa){
    nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}