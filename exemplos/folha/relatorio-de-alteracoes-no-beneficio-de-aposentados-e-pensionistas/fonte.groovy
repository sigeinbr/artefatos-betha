esquema = [
  dataAlteracao                 : Esquema.data,
  dataAlteracaoAnterior         : Esquema.data,
  alteracaoSalarial             : Esquema.caracter,
  matriculaNumero               : Esquema.inteiro,
  matriculaId					: Esquema.inteiro,
  matriculaContrato             : Esquema.caracter,
  nome                          : Esquema.caracter,
  nivel                         : Esquema.caracter,
  classeReferencia              : Esquema.caracter,
  cargaHoraria                  : Esquema.numero,
  salario                       : Esquema.numero,
  motivoAlteracaoSalario        : Esquema.caracter,
  nivelAnterior                 : Esquema.caracter,
  classeReferenciaAnterior      : Esquema.caracter,
  cargaHorariaAnterior          : Esquema.numero,
  salarioAnterior               : Esquema.numero,
  motivoAlteracaoSalarioAnterior: Esquema.caracter,
  diferencaSalarial			    : Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula
fonteMatriculas = Dados.pessoal.v2.matriculas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica


pDataInicio = parametros.dataInicio.valor
pDataFim = parametros.dataFim.valor
pSelecaoAvancada = parametros.selecaoAvancada.selecionados
pOrdemGeral = parametros.ordemGeral.selecionado?.valor

pMotivoAlteracao = parametros.pMotivoAlteracao.selecionados?.valor.collect { it.toLong() }
pNivelSalarial = parametros.pNivelSalarial.selecionados?.valor.collect { it.toLong() }
pSalarioInicial = parametros.pSalarioInicial.valor
pSalarioFinal = parametros.pSalarioFinal.valor
pPercentualInicial = parametros.pPercentualInicial.valor
pPercentualFinal = parametros.pPercentualFinal.valor


listaCondicoes = []
if (pMotivoAlteracao) {
  listaCondicoes << { it.motivoAlteracaoSalarioId in pMotivoAlteracao }
}

if (pNivelSalarial) {
  listaCondicoes << { it.nivelId in pNivelSalarial }
}

if (pSalarioInicial) {
  listaCondicoes << { it.salario >= pSalarioInicial }
}

if (pSalarioFinal) {
  listaCondicoes << { it.salario <= pSalarioFinal }
}

if (pPercentualInicial) {
  listaCondicoes << { it.diferencaSalarial >= pPercentualInicial }
}

if (pPercentualFinal) {
  listaCondicoes << { it.diferencaSalarial <= pPercentualFinal }
}


if (listaCondicoes) {
  condicao = { valor ->
    listaCondicoes.every { condicao -> condicao(valor) }
  }
}


dataFim = pDataFim.formatar("yyyy-MM-dd") + "T23:59:59.000"

idsMatriculas = parametros.matriculaSelecao.selecionados ?: []
 
filtroSelecaoAvancada = null
if (pSelecaoAvancada) {
  filtroSelecaoAvancada = "id in (${pSelecaoAvancada.join(',')})"
}


if ((!filtroSelecaoAvancada) && (!idsMatriculas)) {
  fonteMatriculas.busca(campos: "id").each { matricula ->
    idsMatriculas << matricula.id
  }
}

if (filtroSelecaoAvancada) {
  fonteMatriculas.busca(campos: "id", parametros: [selecaoAvancada: filtroSelecaoAvancada]).each { matricula ->
    idsMatriculas << matricula.id
  }
}

matriculas = []

mapHistoricoMatricula = [:]
mapAdicionouAnterior = [:]


campos = "id, pensionista(salarioAlterado), pensionista(nivelSalarial(id)), pensionista(nivelSalarial(descricao)), pensionista(classeReferencia(referencia)), origem(id), inicioVigencia,aposentado(salarioAlterado), aposentado(classeReferencia(referencia)), aposentado(nivelSalarial(id)), aposentado(nivelSalarial(descricao)), funcionario(salarioAlterado, nivelSalarial(id, descricao), classeReferencia(classe, referencia), quantidadeHorasMes), codigoMatricula(numero, contrato), pessoa(id, nome), rendimentoMensal, motivoAlteracaoSalario(id, descricao)"
idsMatriculas.collate(50).each { listIds ->

  def criterio = "tipo in ('APOSENTADO', 'PENSIONISTA') and (origem.id in (${listIds.join(', ')}) or id in (${listIds.join(', ')})) and inicioVigencia <= \"$dataFim\""
  
  fonteHistoricoMatricula.buscaHistoricoMatricula(campos: campos, criterio: criterio, ordenacao: "inicioVigencia desc").each { historicoMatricula -> 
    imprimir "108: " + historicoMatricula
    chave = historicoMatricula.origem.id ?: historicoMatricula.id
    
    if (historicoMatricula.inicioVigencia >= pDataInicio) {
      
      if (!mapHistoricoMatricula[chave]) {
        mapHistoricoMatricula[chave] = [historicoMatricula]
      } else {
        mapHistoricoMatricula[chave] << historicoMatricula
      }
      
    } else {
      if (mapHistoricoMatricula[chave] && !mapAdicionouAnterior[chave]) {
        mapHistoricoMatricula[chave] << historicoMatricula
        mapAdicionouAnterior[chave] = true
      }
    }
  }
}
  
  imprimir "128: " + mapHistoricoMatricula
mapHistoricoMatricula.each { chave, valor -> 
  
  historicosMatricula = valor.sort { it.inicioVigencia }
  
  historicosMatriculaComAnterior = []
  
  for (def i = 1; i < historicosMatricula.size(); i++) {
    
    salario = historicosMatricula[i].rendimentoMensal
    //imprimir historicosMatricula[i]
    historicosMatriculaComAnterior << [
      matriculaId                   : historicosMatricula[i].origem.id,
      dataAlteracao                 : historicosMatricula[i].inicioVigencia, 
      alteracaoSalarial             : historicosMatricula[i]?.aposentado ? historicosMatricula[i]?.aposentado.salarioAlterado : historicosMatricula[i]?.pensionista ? historicosMatricula[i]?.pensionista.salarioAlterado : historicosMatricula[i]?.funcionario.salarioAlterado,

      matriculaNumero               : historicosMatricula[i].codigoMatricula.numero,
      matriculaContrato             : historicosMatricula[i].codigoMatricula.contrato,
      nomeSocial                    : getNomeSocial(historicosMatricula[i].pessoa.id),
      nome                          : nomeSocial ?: historicosMatricula[i].pessoa.nome,
      nivel                         : historicosMatricula[i]?.aposentado ? historicosMatricula[i]?.aposentado?.nivelSalarial?.descricao : historicosMatricula[i]?.pensionista ? historicosMatricula[i]?.pensionista?.nivelSalarial?.descricao : historicosMatricula[i]?.funcionario?.nivelSalarial?.descricao,
      nivelId                       : historicosMatricula[i]?.aposentado ? historicosMatricula[i]?.aposentado.nivelSalarial?.id : historicosMatricula[i]?.pensionista ? historicosMatricula[i]?.pensionista.nivelSalarial?.id : historicosMatricula[i]?.funcionario.nivelSalarial?.id,
      classeReferencia              : historicosMatricula[i]?.aposentado ? historicosMatricula[i]?.aposentado.classeReferencia.classe + ' / ' + historicosMatricula[i]?.aposentado.classeReferencia.referencia : historicosMatricula[i]?.pensionista ? historicosMatricula[i]?.pensionista.classeReferencia.classe + ' / ' + historicosMatricula[i]?.pensionista.classeReferencia.referencia : historicosMatricula[i]?.funcionario.classeReferencia.classe + ' / ' + historicosMatricula[i]?.funcionario.classeReferencia.referencia,

      salario                       : historicosMatricula[i].rendimentoMensal,
      
      dataAlteracaoAnterior         : historicosMatricula[i - 1].inicioVigencia,
      nivelAnterior                 : historicosMatricula[i - 1]?.aposentado ? historicosMatricula[i - 1]?.aposentado?.nivelSalarial?.descricao : historicosMatricula[i - 1]?.pensionista ? historicosMatricula[i - 1]?.pensionista?.nivelSalarial?.descricao : historicosMatricula[i - 1]?.funcionario?.nivelSalarial?.descricao,
      classeReferenciaAnterior      : historicosMatricula[i - 1]?.aposentado ? historicosMatricula[i - 1]?.aposentado.classeReferencia.classe + ' / ' + historicosMatricula[i - 1]?.aposentado.classeReferencia.referencia : historicosMatricula[i - 1]?.pensionista ? historicosMatricula[i - 1]?.pensionista.classeReferencia.classe + ' / ' + historicosMatricula[i - 1]?.pensionista.classeReferencia.referencia : historicosMatricula[i - 1]?.funcionario.classeReferencia.classe + ' / ' + historicosMatricula[i - 1]?.funcionario.classeReferencia.referencia,

      salarioAnterior               : historicosMatricula[i - 1].rendimentoMensal,
      

      diferencaSalarial: Numeros.arredonda(((historicosMatricula[i].rendimentoMensal / historicosMatricula[i - 1].rendimentoMensal) - 1) * 100, 2)
    ]
  }
  
  
  historicosMatriculaComAnterior = historicosMatriculaComAnterior.findAll { it.alteracaoSalarial }
  if (listaCondicoes) {
    historicosMatriculaComAnterior = historicosMatriculaComAnterior.findAll ( condicao )
  }
  imprimir "171: " + historicosMatriculaComAnterior
  if(historicosMatriculaComAnterior){
    matriculas << [
      nome               : nomeSocial ?: historicosMatriculaComAnterior[0].nome,
      matriculaNumero    : historicosMatriculaComAnterior[0].matriculaNumero,
      historicosMatricula: historicosMatriculaComAnterior
    ]
  }
}  
imprimir "180: " + matriculas

//Ordenação da lista
if (pOrdemGeral == 'nome') {
  sorted = matriculas.sort { o1, o2 -> o1.nome <=> o2.nome ?: o1.matriculaNumero <=> o2.matriculaNumero }
} else {
  sorted = matriculas.sort { o1, o2 -> o1.matriculaNumero <=> o2.matriculaNumero ?: o1.nome <=> o2.nome }
}

sorted.each { item ->
  //imprimir item
  item.historicosMatricula.each { matricula ->
      imprimir "191: " +  matricula  
        
    fonte.inserirLinha(
      [           
        matriculaId					  : matricula.matriculaId,	
        dataAlteracao                 : matricula.dataAlteracao,
        alteracaoSalarial             : matricula.alteracaoSalarial,
        matriculaNumero               : matricula.matriculaNumero,
        matriculaContrato             : matricula.matriculaContrato,
        nome                          : nomeSocial ?: matricula.nome,
        nivel                         : matricula.nivel,
        classeReferencia              : matricula.classeReferencia,
       
        salario                       : matricula.salario,
        
        nivelAnterior                 : matricula.nivelAnterior,
        dataAlteracaoAnterior         : matricula.dataAlteracaoAnterior,
        classeReferenciaAnterior      : matricula.classeReferenciaAnterior,
       
        salarioAnterior               : matricula.salarioAnterior,
        
        diferencaSalarial			  : Numeros.arredonda(matricula.diferencaSalarial, 2)
      ]
    )
  }
}

def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

retornar fonte