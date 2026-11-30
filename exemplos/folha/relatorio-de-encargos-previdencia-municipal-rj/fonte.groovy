/*  Atualizado por Gabriel Teixeira - SIGEIN - DEV-422 - 05/08/2022 */

utilitarios = importar ("utilitarios_folha_theorema")

esquema = [
  competencia: Esquema.data,
  processamento: Esquema.caracter,
  matriculaNumero: Esquema.inteiro,
  matriculaContrato: Esquema.inteiro,
  valorBasePrevidencia: Esquema.numero,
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
  matriculaCategoria: Esquema.caracter,
  grupoFuncional: Esquema.caracter,
  matriculaVinculoDescricao: Esquema.caracter,
  baseTotal: Esquema.numero
]

// --------------------------- Parâmetros --------------------------
anoMes = parametros.competencia.valor
int ano = Numeros.numero((""+anoMes).esquerda(4))
int mes = Numeros.numero((""+anoMes).direita(2))
competenciaParam = Datas.data(ano, mes, 1)
//competencia = parametros.competencia.valor
//imprimir "anoMes: $anoMes, ano: $ano, mes: $mes, competenciaParam: $competenciaParam"

arredonda = parametros.arredonda.selecionado.valor

procs = utilitarios.getProcessamentos(parametros.processamentos.selecionados)
processamentos = procs.processamentos
subTipoProcessamentos = procs.subTipoProcessamentos
descricaoProcessamentos = (""+procs.descricao).substituir("[","").substituir("]","")

if(parametros.matriculaSelecao.selecionados) {
  matriculaSelecao = (""+parametros.matriculaSelecao.selecionados).substituir("[","").substituir("]","")
} else {
  matriculaSelecao = nulo
}

if(parametros.selecaoAvancada.selecionados) {
  selecaoAvancada = "id in (${parametros.selecaoAvancada.selecionados.toString().substituir("[","").substituir("]","")})"
} else {
  selecaoAvancada = ''
}

ordenacaoQuebra = utilitarios.getOrdemQuebra(parametros.quebra?.selecionado?.valor?:"", parametros.ordemQuebra?.selecionado?.valor?:"")
ordemGeral = utilitarios.getOrdemGeral(ordenacaoQuebra, parametros.ordemGeral?.selecionado?.valor?:"")

// --------------------------- Fonte de dados --------------------------

fonte = Dados.dinamico.v2.novo(esquema)
dadosRemuneracoes = Dados.folha.v2.remuneracoes

// --------------------------- Busca Tabelas de encargos e percentuais --------------------------

encargos = utilitarios.getEncargosPrevidencia(competenciaParam)
encargos.each{ dados ->
  if(dados.tipo.equals('PREVIDENCIA_PROPRIA')) {
    percentualDescontadoFundoPrevidencia = dados.fundoContribuicaoEntidade
    percentualTaxaFundoPrevidencia = dados.taxaAdministrativaContribuicaoEntidade
    percentualAporteFundoPrevidencia = dados.indiceAporteContribuicaoEntidade
  }
}
//imprimir "percentualDescontadoFundoPrevidencia: $percentualDescontadoFundoPrevidencia, percentualTaxaFundoPrevidencia: $percentualTaxaFundoPrevidencia, percentualAporteFundoPrevidencia: $percentualAporteFundoPrevidencia"
// --------------------------- Pecorrer Remunerações --------------------------
linha = []

criteriosRemuneracoes = Criterio.onde('competencia').igual(""+anoMes).
  e('tipoProcessamento').contidoEm(processamentos).
  e('subTipoProcessamento').contidoEm(subTipoProcessamentos).
  e('matricula.id').contidoEm(matriculaSelecao, [delimitador: '']).
  e("dataPagamento").igual(parametros.dataPagamento.valor, [formatacao: 'yyyy-MM-dd'])

//criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecaoAvancada, [delimitador: ''])

dadosRemuneracoes.busca(criterio: criteriosRemuneracoes, ordenacao: ordemGeral, parametros:[selecaoAvancada: selecaoAvancada]).
  findAll{it.matricula.funcionario.previdenciaFundoPrevidencia == true ||
    it.matricula.aposentado.previdenciaFundoPrevidencia == true ||
    it.matricula.pensionista.previdenciaFundoPrevidencia == true}.
    each{ remuneracoes ->
  valorEventoPrevidencia = 0.0
  criteriosEventosDaFolha = "configuracao.classificacao in ('FUNDPREV13SAL','FUNDPREV')"
  dadosRemuneracoes.buscaEventosDaFolha(criterio: criteriosEventosDaFolha, parametros:[idFolha: remuneracoes.id]).each{ eventos ->
    valorEventoPrevidencia += eventos.valorCalculado?:0.0
  }
  
  criteriosComposicoesBasesFolha = Criterio.onde('base.classificacao').contidoEm(['FUNDO_PREVIDENCIA_13_SALARIO','FUNDO_PREVIDENCIA_FERIAS','FUNDO_PREVIDENCIA'])
  valorBasePrevidencia = 0.0
  dadosRemuneracoes.buscaComposicoesBasesFolha(criterio: criteriosComposicoesBasesFolha,parametros: [idFolha: remuneracoes.id]).each{ bases ->
    valorBasePrevidencia += bases.valor?:0.0
  }
  
  if(arredonda.equals('ARREDONDA')) {
    valorEventoPrevidencia = Numeros.arredonda(valorEventoPrevidencia, 2)
    valorBasePrevidencia = Numeros.arredonda(valorBasePrevidencia, 2)
    valorTaxaFundoPrevidencia = Numeros.arredonda(valorBasePrevidencia * (percentualTaxaFundoPrevidencia / 100), 2)
    valorAporteFundoPrevidencia = Numeros.arredonda(valorBasePrevidencia * (percentualAporteFundoPrevidencia / 100), 2)
    valorDeducaoFundoPrevidencia = 0.00
  }else{
    valorEventoPrevidencia = Numeros.trunca(valorEventoPrevidencia, 2)
    valorBasePrevidencia = Numeros.trunca(valorBasePrevidencia, 2)
    valorTaxaFundoPrevidencia = Numeros.trunca(valorBasePrevidencia * (percentualTaxaFundoPrevidencia / 100), 2)
    valorAporteFundoPrevidencia = Numeros.trunca(valorBasePrevidencia * (percentualAporteFundoPrevidencia / 100), 2)
    valorDeducaoFundoPrevidencia = 0.00
  }
  
  valorDescontadoBasePrevidencia = valorBasePrevidencia * (percentualDescontadoFundoPrevidencia / 100)
  
  if(arredonda.equals('TRUNCA')) {
    valorDescontadoFundoPrevidencia = Numeros.trunca(valorDescontadoBasePrevidencia, 2)
  }else {
    valorDescontadoFundoPrevidencia = Numeros.arredonda(valorDescontadoBasePrevidencia, 2)
  }
  
  linha = [
    competencia: competenciaParam,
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
    matriculaCargoNome: remuneracoes.matricula.funcionario?.cargo?.descricao?: remuneracoes.matricula.tipo,
    matriculaOrganogramaNumero: remuneracoes.matricula.organograma.numero,
    matriculaOrganogramaNome: remuneracoes.matricula.organograma.descricao,
    matriculaCategoria: remuneracoes.matricula.tipo,
    grupoFuncional: remuneracoes.matricula.grupoFuncional.descricao,
    matriculaVinculoDescricao: remuneracoes.matricula.funcionario?.vinculoEmpregaticio?.descricao?: remuneracoes.matricula.tipo,
    baseTotal: remuneracoes.totalBruto
  ]
  
  if(valorBasePrevidencia > 0) {
    fonte.inserirLinha(linha)
  }
}

retornar fonte