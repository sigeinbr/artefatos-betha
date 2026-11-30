utilitarios = importar "utilitario_previdencia_propria"

esquema = [
  competencia: Esquema.data,
  processamento: Esquema.caracter,
  matriculaNumero: Esquema.inteiro,
  matriculaContrato: Esquema.inteiro,
  valorBasePrevidencia: Esquema.numero,
  remuneracao: Esquema.numero,
  valorEventoPrevidencia: Esquema.numero,
  valorDescontadoFundoPrevidencia: Esquema.numero,
  valorTaxaFundoPrevidencia: Esquema.numero,
  valorAporteFundoPrevidencia: Esquema.numero,
  valorDeducaoFundoPrevidencia: Esquema.numero,
  percentualDescontadoFundoPrevidencia: Esquema.numero,
  percentualTaxaFundoPrevidencia: Esquema.numero,
  percentualAporteFundoPrevidencia: Esquema.numero,
  pessoaNome: Esquema.caracter,
  matriculaCargoNome: Esquema.caracter,
  matriculaOrganogramaNumero: Esquema.caracter,
  matriculaOrganogramaNome: Esquema.caracter,
  matriculaLotacaoFisicaID: Esquema.caracter,
  matriculaLotacaoFisicaNome: Esquema.caracter,
  matriculaCategoria: Esquema.caracter,
  grupoFuncional: Esquema.caracter,
  secretaria: Esquema.caracter,
  secretariaNumero: Esquema.caracter,
  matriculaVinculoDescricao: Esquema.caracter,
  quebra: Esquema.caracter
]

// --------------------------- Parâmetros --------------------------
anoMes = parametros.competencia.valor
							 

int ano = anoMes.toString().substring(0, 4).toInteger()
int mes = anoMes.toString().substring(5, 7).toInteger()
competencia = Datas.data(ano, mes, 1)
									   

arredonda = parametros.arredonda.selecionado.valor

procs = utilitarios.getProcessamentos(parametros.processamentos.selecionados)
processamentos = procs.processamentos
subTipoProcessamentos = procs.subTipoProcessamentos
descricaoProcessamentos = (""+procs.descricao).substituir("[","").substituir("]","")

contadorMatricula = 0
matriculaSelecao = ''
percorrer(parametros.matriculaSelecao.selecionados) {
    contadorMatricula++
}
se(contadorMatricula > 0) {
    matriculaSelecao = ("" + parametros.matriculaSelecao.selecionados).substituir("[", "").substituir("]", "")
} senao {
    matriculaSelecao = ''
}


contador = 0
filtroSelecaoAvancada = ''
percorrer(parametros.selecaoAvancada.selecionados) {
    contador++
}
se(contador > 0) {  	
    selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
    filtroSelecaoAvancada = "id in ($selecaoId)"
} senao {
    filtroSelecaoAvancada = ''
}

ordenar = "${parametros.ordemQuebra.selecionado}"
quebra = "${parametros.quebra.selecionado}"
ordemGeral = "${parametros.ordemGeral.selecionado}"
ordenacao = ""

if (quebra == 'grupoFuncional') {
  if (ordenar == 'codigo') {
    ordenacao = "matricula.grupoFuncional.id"
  } else {
    ordenacao = "matricula.grupoFuncional.descricao"
  }
} else if (quebra == 'organograma') {
  if (ordenar == 'codigo') {
    ordenacao = "matricula.organograma.id"
  } else {
    ordenacao = "matricula.organograma.descricao"
  }
} else if (quebra == 'localTrabalho') {
  if (ordenar == 'codigo') {
    ordenacao = "matricula.lotacoesFisicas.id"
  } else {
    ordenacao = "matricula.lotacoesFisicas.descricao"
  }
} else if (quebra == 'secretaria') {
  if (ordenar == 'codigo') {
    ordenacao = "matricula.organograma.numero"
  } else {
    ordenacao = "matricula.organograma.descricao"
  }
}

if (quebra != "null" && ordemGeral != "null") {
  ordenacao = ordenacao + ","
}

if (ordemGeral == 'codigo') {
  ordenacao = ordenacao + "matricula.codigoMatricula.numero"
} else if (ordemGeral == 'nome') {
    ordenacao = ordenacao + "matricula.pessoa.nome"
}

imprimir ordemGeral



// --------------------------- Fonte de dados --------------------------

fonte = Dados.dinamico.v2.novo(esquema)
dadosRemuneracoes = Dados.folha.v1.remuneracoes
fonteOrganogramas = Dados.pessoal.v1.organogramas

//Lista os organogramas
List configuracoesOrganogramas = fonteOrganogramas.busca(campos : "configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso), id, descricao, numero, sigla, nivel" ).findAll()

// --------------------------- Busca Tabelas de encargos e percentuais --------------------------
/*
encargos = utilitarios.getEncargosPrevidencia(competencia)
encargos.each{ dados ->
  if (dados.tipo.equals('PREVIDENCIA_PROPRIA')) {
    percentualDescontadoFundoPrevidencia = dados.fundoContribuicaoEntidade
    percentualTaxaFundoPrevidencia = dados.taxaAdministrativaContribuicaoEntidade
    percentualAporteFundoPrevidencia = dados.indiceAporteContribuicaoEntidade
  }
}
*/

maximoFundoPrevidencia = 0
fonteManutencaoEstabelecimento = Dados.folha.v2.manutencaoEstabelecimento;
dadosManutencaoEstabelecimento = fonteManutencaoEstabelecimento.busca(ordenacao: "inicioVigencia desc", campos: "encargosFundoPrevidencias(maximo, fundoContribuicaoEntidade, taxaAdministrativaContribuicaoEntidade, indiceAporteContribuicaoEntidade, tipoPrevidencia, minimo, tabelaContribuicaoSegurado(aliquota, valorInicial))",criterio: "inicioVigencia <= '$parametros.competencia.valor'", primeiro: true)
percorrer(dadosManutencaoEstabelecimento.encargosFundoPrevidencias){ dados ->
  if (dados.tipoPrevidencia.equals('PREVIDENCIA_PROPRIA')) {
    percentualDescontadoFundoPrevidencia = dados.fundoContribuicaoEntidade
    percentualTaxaFundoPrevidencia = dados.taxaAdministrativaContribuicaoEntidade
    percentualAporteFundoPrevidencia = dados.indiceAporteContribuicaoEntidade
    percorrer(dados.tabelaContribuicaoSegurado){ tabela ->
      se(maximoFundoPrevidencia < tabela.valorInicial){
        maximoFundoPrevidencia = tabela.valorInicial?:0
      }
    }
  }
}

imprimir "fundo: $percentualDescontadoFundoPrevidencia, taxa: $percentualTaxaFundoPrevidencia; aporte: $percentualAporteFundoPrevidencia; maximo: $maximoFundoPrevidencia"

// --------------------------- Pecorrer Remunerações --------------------------
linha = []
listEncargos = []

criteriosRemuneracoes = Criterio.onde('competencia').igual(competencia.formatar("yyyy-MM"))
.e('tipoProcessamento').contidoEm(processamentos)
.e('subTipoProcessamento').contidoEm(subTipoProcessamentos)
if(contadorMatricula > 0){
criteriosRemuneracoes.e('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
}

imprimir "criteriosRemuneracoes: " + criteriosRemuneracoes



dadosRemuneracoes.busca(criterio: criteriosRemuneracoes, ordenacao: ordenacao, parametros:["selecaoAvancada": filtroSelecaoAvancada], campos: "id, valorLiquido, totalBruto, totalDesconto, matricula(id, formaPagamento, pessoa(nome, id, cpf), contaBancariaPagamento(numero, digito, tipo, agencia(numero, digito, nome, banco(id, nome))), codigoMatricula(numero, contrato), grupoFuncional(id, descricao), funcionario(vinculoEmpregaticio(descricao), previdenciaFundoPrevidencia), organograma(descricao, numero, nivel, configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador))), pensionista(previdenciaFundoPrevidencia, previdencias(tipo)), aposentado(previdencias(tipo), previdenciaFundoPrevidencia))").
  findAll{it.matricula.funcionario.previdenciaFundoPrevidencia == true ||
    it.matricula.aposentado.previdenciaFundoPrevidencia == true || 
    it.matricula.pensionista.previdenciaFundoPrevidencia == true}.
    each{ remuneracoes ->
imprimir "ENTREI: "  
  def descricaoSecretaria = ""
    def numeroSecretaria = ""
    if (quebra == 'secretaria') {
        organogramaDescricaoSecretaria = getDescricaoOrganograma(remuneracoes.matricula.organograma.id)
      	imprimir "organogramaDescricaoSecretaria: " + organogramaDescricaoSecretaria
        descricaoSecretaria = Caracteres.maiusculo(organogramaDescricaoSecretaria.descricao)
        numeroSecretaria = organogramaDescricaoSecretaria.numero
        imprimir "QUEBRA $organogramaDescricaoSecretaria" 
    }

  valorEventoPrevidencia = []
  criteriosEventosDaFolha = "configuracao.classificacao in ('FUNDPREV13SAL', 'FUNDPREV')"//, 'ABATFUNDOPREVIDENCIAFER' 
  camposEventosFolhas = "valorCalculado"
  dadosRemuneracoes.buscaEventosDaFolha(campos: camposEventosFolhas, criterio: criteriosEventosDaFolha, parametros:[idFolha: remuneracoes.id]).each{ eventos ->
    //valorEventoPrevidencia = eventos.valorCalculado > 0 ? eventos.valorCalculado : 0.00 ESTA DESCONSIDERANDO FALTA
    valorEventoPrevidencia << eventos.valorCalculado
  }
  valorEventoPrevidencia = valorEventoPrevidencia.sum()?:0.00
  imprimir valorEventoPrevidencia
  
  criteriosComposicoesBasesFolha = "base.classificacao in ('FUNDO_PREVIDENCIA_13_SALARIO', 'FUNDO_PREVIDENCIA_FERIAS', 'FUNDO_PREVIDENCIA')"
  
  valorBasePrevidencia = 0.00
  camposBases = "valor,codigoEvento"
  dadosRemuneracoes.buscaComposicoesBasesFolha(campos: camposBases, criterio: criteriosComposicoesBasesFolha, parametros: [idFolha: remuneracoes.id]).each{ bases ->
   imprimir "codigoEvento: $bases.codigoEvento"
    
    // valorBasePrevidencia += bases.valor > 0 ? bases.valor : 0.00 ESTA DESCONSIDERANDO FALTA
    se(arredonda.equals('ARREDONDA')){
      imprimir "base previdencia arredonda"
      valorBasePrevidencia += bases.valor
    }senao{
      imprimir "base previdencia trunca"
      valorBasePrevidencia += bases.valor
    }
  }
  
  if(arredonda.equals('ARREDONDA')) {
	imprimir "arredondando, porém se for erro no  somatorio verificar no jasper"
    valorBasePrevidencia = Numeros.arredonda(valorBasePrevidencia,2)
    valorEventoPrevidencia = Numeros.arredonda(valorEventoPrevidencia,2)
    
    //teto contribuicao da manutencao de estabelecimento
    se(maximoFundoPrevidencia != 0 && valorBasePrevidencia > maximoFundoPrevidencia){
      valorBasePrevidencia = maximoFundoPrevidencia
    }
    
    valorDescontadoFundoPrevidencia = Numeros.arredonda(valorBasePrevidencia * percentualDescontadoFundoPrevidencia / 100,2)
    valorTaxaFundoPrevidencia = Numeros.arredonda(valorBasePrevidencia * percentualTaxaFundoPrevidencia / 100,2)
    valorAporteFundoPrevidencia = Numeros.arredonda(valorBasePrevidencia * percentualAporteFundoPrevidencia / 100,2)
    valorDeducaoFundoPrevidencia = 0.00
    
    valorDescontadoFundoPrevidencia = Numeros.arredonda(valorDescontadoFundoPrevidencia, 2)
    imprimir "valorBasePrevidencia: $valorBasePrevidencia"
    imprimir "valorEventoPrevidencia: $valorEventoPrevidencia"
    imprimir "valorDescontadoFundoPrevidencia depois: $valorDescontadoFundoPrevidencia"
    imprimir "valorTaxaFundoPrevidencia: $valorTaxaFundoPrevidencia"
    imprimir "valorAporteFundoPrevidencia: $valorAporteFundoPrevidencia"
	
  } else{
	
    valorBasePrevidencia = Numeros.trunca(valorBasePrevidencia,2)
    valorEventoPrevidencia = Numeros.trunca(valorEventoPrevidencia,2)
    
    //teto contribuicao da manutencao de estabelecimento
    se(maximoFundoPrevidencia != 0 && valorBasePrevidencia > maximoFundoPrevidencia ){
      valorBasePrevidencia = maximoFundoPrevidencia
    }
	
    valorDescontadoFundoPrevidencia = Numeros.trunca(valorBasePrevidencia * percentualDescontadoFundoPrevidencia / 100,2)
    valorTaxaFundoPrevidencia = Numeros.trunca(valorBasePrevidencia * percentualTaxaFundoPrevidencia / 100,2)
    valorAporteFundoPrevidencia = Numeros.trunca(valorBasePrevidencia * percentualAporteFundoPrevidencia / 100,2)
    valorDeducaoFundoPrevidencia = 0.00
	
  } 
  
  linha = [
    remuneracao: remuneracoes.totalBruto,
    competencia: competencia,
    processamento: descricaoProcessamentos,
    matriculaNumero: remuneracoes.codigoMatricula.numero,
    matriculaContrato: remuneracoes.codigoMatricula.contrato,
    valorBasePrevidencia: valorBasePrevidencia,
    valorEventoPrevidencia: valorEventoPrevidencia,
    valorDescontadoFundoPrevidencia: valorDescontadoFundoPrevidencia,
    valorTaxaFundoPrevidencia: valorTaxaFundoPrevidencia,
    valorAporteFundoPrevidencia: valorAporteFundoPrevidencia,
    valorDeducaoFundoPrevidencia: valorDeducaoFundoPrevidencia,
    percentualDescontadoFundoPrevidencia: percentualDescontadoFundoPrevidencia,
    percentualTaxaFundoPrevidencia: percentualTaxaFundoPrevidencia,
    percentualAporteFundoPrevidencia: percentualAporteFundoPrevidencia,
    pessoaNome: remuneracoes.matricula.pessoa.nome,
    matriculaCargoNome: remuneracoes.matricula.funcionario?.cargo?.descricao?:remuneracoes.matricula.tipo,
    matriculaOrganogramaNumero: remuneracoes.matricula.organograma.numero,
    matriculaOrganogramaNome: remuneracoes.matricula.organograma.descricao,
    matriculaCategoria: remuneracoes.matricula.tipo,
    grupoFuncional: remuneracoes.matricula.grupoFuncional.descricao,
	secretaria: descricaoSecretaria,
    secretariaNumero: numeroSecretaria,
    matriculaVinculoDescricao: remuneracoes.matricula.funcionario?.vinculoEmpregaticio?.descricao?:remuneracoes.matricula.tipo,
	quebra: quebra,
  ]
  
														   
  if(valorBasePrevidencia > 0) {
    listEncargos << linha
  }
}

sorted = []
imprimir listEncargos

if (quebra == 'organograma') {
  if (ordenar == 'codigo') {
    sorted = listEncargos.sort { o1, o2 -> o1.matriculaOrganogramaNumero <=> o2.matriculaOrganogramaNumero }
  } else {
    sorted = listEncargos.sort { o1, o2 -> o1.matriculaOrganogramaNome <=> o2.matriculaOrganogramaNome }
  } 
} else if (quebra == 'secretaria') {
  if (ordenar == 'codigo') {
      sorted = listEncargos.sort { o1, o2 -> o1.secretariaNumero <=> o2.secretariaNumero }
    } else {
      sorted = listEncargos.sort { o1, o2 -> o1.secretaria <=> o2.secretaria }
    }
  } else if (quebra == 'grupoFuncional') {
    sorted = listEncargos.sort { o1, o2 -> o1.grupoFuncional <=> o2.grupoFuncional }
} else {
  sorted = listEncargos
}

imprimir sorted
sorted.each { encargos ->
  imprimir "encargos " + encargos
  fonte.inserirLinha(encargos)
}

def getDescricaoOrganograma(long id, boolean nivelSecretaria = true) {
  Object organograma = fonteOrganogramas.busca(criterio: "id = $id").find()

  int quantidadeDigitos = 6

  try {
    List niveisConfiguracao = organograma.configuracao.niveis
    percorrer(niveisConfiguracao) { nivel ->
      if (nivel.nivelSecretaria == true) {
        nivelBusca = nivel.nivel
      }
    }

    int tamanhoOrganograma = organograma.numero.toString().length()

    String mascara = niveisConfiguracao.findAll().sort {
      it.nivel
    }.collect { o -> "(\\w{${o.quantidadeDigitos}})" }.toString().replaceAll(/\[|\]|\,|\s*/, '')

    String numeroOrganogramaBusca = organograma.numero.take(quantidadeDigitos).toString().padRight(tamanhoOrganograma, '0')

    camposOrganogramas = 'descricao, numero, configuracao(id, niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador))'
    Object organogramaBusca = fonteOrganogramas.busca(campos: camposOrganogramas, criterio: "numero = '$numeroOrganogramaBusca'").find { o -> o.configuracao.id.equals(organograma.configuracao.id) }

    String formatado = ''
    organogramaBusca.numero.toString().replaceAll(mascara) { matcher ->
      matcher.eachWithIndex { entry, int i ->
        i > 0 ? formatado = formatado + (entry + getSeparador(niveisConfiguracao.find {
          it.nivel == 1
        }.separador, i == niveisConfiguracao.size())) : ''
      }
    }

    return [
      numero: formatado.take(7),
      descricao: organogramaBusca.descricao
    ]
  } catch (e) {
    return "Não foi possível formatar o organograma. Erro : $e"
    }
  }

def getSeparador(sep, ultimoNivel = false) {
  if (ultimoNivel) return ''
  switch (sep) {
    case 'PONTO':
      return '.'
      break
    case 'HIFEN':
      return '-'
      break
    case 'BARRA':
      return '/'
      break
  }
}

retornar fonte