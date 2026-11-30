/*  Criado script por Gabriel Teixeira - SIGEIN - DEV-127 - 24/02/2022  */
/* Atualizado pelo Pedro Souza - Custom - 13/03/2025, ticket 48642 */

UtilParam = importar('utilitario_parametro')
//Montagem do Esquema da Fonte Dinâmica de Dados

esquema = [
  entidade         							: Esquema.caracter,
  processamento    							: Esquema.caracter,
  rua              							: Esquema.caracter,
  numero           							: Esquema.caracter,
  cep              							: Esquema.caracter,
  bairro           							: Esquema.caracter,
  cidade           							: Esquema.caracter,
  complemento      							: Esquema.caracter,
  tipoLogradouro   							: Esquema.caracter,
  estado           							: Esquema.caracter,
  dataVencimento							: Esquema.caracter,
  agenciaBanco								: Esquema.caracter,
  contaCorrente 							: Esquema.caracter,
  competencia								: Esquema.caracter,
  cnpj             							: Esquema.caracter,
  valorComposicaoBase                       : Esquema.numero,
  valorSegurados      						: Esquema.numero,
  percentualTaxaFundo 						: Esquema.numero,
  percentualtaxaAdministrativa 				: Esquema.numero,
  percentualAporte 							: Esquema.numero,
  valorFundoPrevidencia     				: Esquema.numero,
  valorTaxaAdministrativa 					: Esquema.numero,
  valorAporte 								: Esquema.numero,
  deducoes 									: Esquema.numero,
  valorDaMulta 								: Esquema.numero,
  juros        								: Esquema.numero,
  valorTotal       							: Esquema.numero,
]

fonte = Dados.dinamico.v2.novo(esquema)

// -------------------------- Parâmetro Competência --------------------------
competenciaParam = parametros.competencia.valor
competenciaFiltro = UtilParam.retornaInicioFimMes(competenciaParam).inicio
competenciaYM = competenciaFiltro.formatar("yyyy-MM")
arredonda = parametros.arredonda.selecionado.valor

// -------------------------- Parâmetro de Processamentos ---------------------
criterioProcessamentosSelecao = []
parametros.processamentos.selecionados.each() { item ->
  criterioProcessamentosSelecao << item.valor
  
}


processamentosSelecao = []
parametros.processamentos.selecionados.each() { item ->
  processamentosSelecao << item.valor
}
processamento = parametros.processamentos.selecionados.descricao.toString().substituir("[", "").substituir("]", "")

// -------------------------- Parâmetro de Sub-Processamentos -----------------
criterioSubTipoProcessamentoSelecao = []
parametros.subTipoProcessamento.selecionados.each() { item ->
  criterioSubTipoProcessamentoSelecao << item.valor
}

subTipoProcessamentoSelecao = []
parametros.subTipoProcessamento.selecionados.each() { item ->
  subTipoProcessamentoSelecao << item.valor
}

// -------------------------- Parâmetro Seleção Avançada ----------------------
filtroSelecaoAvancada = ''
if (parametros.selecaoAvancada.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
}


// ----------------- Parâmetro Agência e Conta corrente ------------------------
agenciaBanco = parametros.agenciaBanco?.valor?:nulo
contaCorrente = parametros.contaCorrente?.valor?:nulo


// -------------------------- Parâmetro Data de vencimento ----------------------
dataVencimento = parametros.dataVencimento?.valor?:nulo
dataVencimento = dataVencimento != nulo ? dataVencimento.formatar("dd/MM/yyyy") : ''

// --------------------------- Critério remuneracoes -----------------------------

criterioRemuneracoes = Criterio.onde('competencia').igual(competenciaFiltro.formatar('yyyy-MM'))
.e('tipoProcessamento').contidoEm(criterioProcessamentosSelecao)
.e('subTipoProcessamento').contidoEm(criterioSubTipoProcessamentoSelecao)
.e("matricula.id").contidoEm(parametros.matriculas.selecionados.valor, [delimitador: ""])

imprimir "criterioRemuneracoes -- $criterioRemuneracoes"

// Lista para inserir na fonte de linha
listaFonte = []
listFundoPrevidencia = []
listTaxaAdministrativa = []
listValorAporte = []

entidade = ''
rua = ''
numero = ''
cep = ''
bairro = ''
cidade = ''
complemento = ''
tipoLogradouro = ''
estado = ''
percentualtaxaAdministrativa = 0
percentualAporte = 0
taxaAdministrativa = 0
aporte = 0
deducoes = 0
competencia = competenciaFiltro.formatar("MM/yyyy")
valorDaMulta = 0 
juros = 0
valorSegurados = 0
valorFundoPrevidencia = 0
valorTotal = 0

valorTaxaAdministrativa = 0
valorAporte = 0



// -------------------------- Fonte Entidade endereço ----------------------
fonteEntidade = Dados.pessoal.v2.entidade;

dadosEntidade = fonteEntidade.buscaEntidade(campos: "id, nome, cnpj, telefone(telefonePrincipal), endereco(logradouro(cep, descricao, tipoLogradouro(descricao)), cep, numero, complemento, descricao, bairro(nome, municipio(nome, estado(sigla, nome))))")

percorrer (dadosEntidade) { itemEntidade ->
  //  imprimir itemEntidade
  entidade		= itemEntidade.nome
  rua				= itemEntidade.endereco.logradouro.descricao
  numero			= itemEntidade.endereco.numero
  cep				= itemEntidade.endereco.cep
  bairro			= itemEntidade.endereco.bairro.nome
  cidade			= itemEntidade.endereco.bairro.municipio.nome
  complemento		= itemEntidade.endereco.complemento
  tipoLogradouro	= itemEntidade.endereco.logradouro.tipoLogradouro.descricao
  estado			= itemEntidade.endereco.bairro.municipio.estado.nome
  cnpj			= itemEntidade.cnpj
}

// -------------------------- Fonte Remunerações Composicoes das Bases da Folha ----------------------

maximoFundoPrevidencia = 0
fonteManutencaoEstabelecimento = Dados.folha.v2.manutencaoEstabelecimento;
filtroManutencaoEstabelecimento = "inicioVigencia <= '$competenciaYM'"
dadosManutencaoEstabelecimento = fonteManutencaoEstabelecimento.busca(criterio: filtroManutencaoEstabelecimento,campos: "id, inicioVigencia, encargosFundoPrevidencias(fundoContribuicaoEntidade, taxaAdministrativaContribuicaoEntidade, indiceAporteContribuicaoEntidade, tipoPrevidencia, tabelaContribuicaoSegurado(aliquota, valorInicial))", ordenacao: "inicioVigencia desc", primeiro:true)

percorrer(dadosManutencaoEstabelecimento.encargosFundoPrevidencias) { itemManutencaoEstabelecimento ->
  
  se(itemManutencaoEstabelecimento.tipoPrevidencia == "PREVIDENCIA_PROPRIA"){
    
    percentualTaxaFundo = itemManutencaoEstabelecimento.fundoContribuicaoEntidade
    percentualtaxaAdministrativa =  itemManutencaoEstabelecimento.taxaAdministrativaContribuicaoEntidade
    percentualAporte = itemManutencaoEstabelecimento.indiceAporteContribuicaoEntidade
    percorrer(itemManutencaoEstabelecimento.tabelaContribuicaoSegurado){ tabela ->
      se(maximoFundoPrevidencia < tabela.valorInicial){
        maximoFundoPrevidencia = tabela.valorInicial?:0
      }
    }
  }
}

// -------------------------- Fonte Remunerações eventos da folha ----------------------


camposRemuneracoes = "id,competencia, tipoProcessamento, matricula(funcionario(previdenciaFundoPrevidencia), contaBancariaPagamento(agencia(banco(numeroBanco, nome)), numero, digito, tipo))"
dadosRemuneracoes = Dados.folha.v1.remuneracoes;
dadosRemuneracoes.busca(criterio: criterioRemuneracoes,campos: camposRemuneracoes,parametros:["selecaoAvancada":filtroSelecaoAvancada]).
  findAll{it.matricula.funcionario.previdenciaFundoPrevidencia == true}.each{ iRemuneracoes ->
    
    
    valorEventos = 0
    valorComposicaoBase = 0
    
    // ------------------- Fonte Remunerações Eventos da Folha / Calculo do eventos (SEGURADOS) ------------
    valorEventos = dadosRemuneracoes.buscaEventosDaFolha(criterio: "classificacaoEvento in ('FUNDPREV', 'FUNDPREV13SAL')",campos: "id, tipo, valorCalculado, valorReferencia, descricaoEvento, configuracaoEventoId, classificacaoEvento",parametros:["idFolha":iRemuneracoes.id]).sum(0, {it.valorCalculado})?:0.00
    
    /*PARA BUSCAR O EVENTO 157 que nao abateu do fundo previdencia*/
    valorDeducao = dadosRemuneracoes.buscaEventosDaFolha(campos: "valorCalculado", criterio: "classificacaoEvento = 'ABATFUNDOPREVIDENCIAFER'", parametros:[idFolha: iRemuneracoes.id]).sum(0,{it.valorCalculado})?:0.00
    
    valorComposicaoBase = dadosRemuneracoes.buscaComposicoesBasesFolha(campos: "valor,codigoEvento", criterio: "base.classificacao in ('FUNDO_PREVIDENCIA_13_SALARIO', 'FUNDO_PREVIDENCIA_FERIAS', 'FUNDO_PREVIDENCIA')", parametros: [idFolha: iRemuneracoes.id]).sum(0,{it.valor})?:0.00
    
    valorComposicaoBase -= valorDeducao
    
    imprimir "valor composicao base: $valorComposicaoBase"
    
    if(arredonda.equals('ARREDONDA')) {
      valorComposicaoBase = Numeros.arredonda(valorComposicaoBase,2)
    } else{
      valorComposicaoBase = Numeros.trunca(valorComposicaoBase,2)
    }
    
    //teto contribuicao da manutencao de estabelecimento
    se(maximoFundoPrevidencia != 0 && valorComposicaoBase > maximoFundoPrevidencia){
      valorComposicaoBase = maximoFundoPrevidencia
    }
    
    // ------------------------------- Pegar valores sobre a composicao base --------------------------------
    
    valorFundoPrevidencia = Numeros.arredonda(valorComposicaoBase * percentualTaxaFundo / 100,2)
    imprimir "valorComposicao: $valorComposicaoBase -- valorFundoPrevidencia -- $valorFundoPrevidencia * $percentualTaxaFundo"
    
    valorTaxaAdministrativa = Numeros.arredonda(valorComposicaoBase * percentualtaxaAdministrativa / 100,2)
    imprimir "valorTaxaAdministrativa -- $valorTaxaAdministrativa * $percentualtaxaAdministrativa"
    
    valorAporte = Numeros.arredonda(valorComposicaoBase * percentualAporte / 100,2)
    imprimir "valorTaxaAdministrativa -- $valorAporte * $valorAporte"
    
    
    imprimir "-----FIM------"
    
    // ------------------- Lista para inserir os valores dos eventos e Composicao da Base -------------------
    
    se(listaFonte.size() == 0){
      listaFonte << [
        dataVencimento: dataVencimento,
        entidade: entidade,
        rua: rua,
        numero: numero,
        cep: cep,
        bairro: bairro,
        cidade: cidade,
        complemento: complemento,
        tipoLogradouro: tipoLogradouro,
        estado: estado,
        agenciaBanco: agenciaBanco != null ? agenciaBanco : '',
        contaCorrente: contaCorrente != null ? contaCorrente : '',
        competencia: competencia,
        cnpj: cnpj,
        valorComposicaoBase: valorComposicaoBase,
        valorSegurados: valorEventos,
        valorFundoPrevidencia: valorFundoPrevidencia,
        percentualTaxaFundo: Numeros.arredonda(percentualTaxaFundo, 0),
        percentualtaxaAdministrativa: percentualtaxaAdministrativa,
        percentualAporte: percentualAporte,
        valorTaxaAdministrativa: valorTaxaAdministrativa,
        valorAporte: valorAporte,
        deducoes: deducoes,
        processamento: processamento,
        valorDaMulta: valorDaMulta,
        juros: juros,
        valorTotal: valorEventos + valorFundoPrevidencia + valorAporte,
      ]
      imprimir "lista: $listaFonte"
    }senao{
      listaFonte.first().valorComposicaoBase += valorComposicaoBase
      listaFonte.first().valorSegurados += valorEventos
      listaFonte.first().valorFundoPrevidencia += valorFundoPrevidencia
      listaFonte.first().valorTaxaAdministrativa += valorTaxaAdministrativa
      listaFonte.first().valorAporte += valorAporte
      listaFonte.first().deducoes += deducoes
      listaFonte.first().valorDaMulta += valorDaMulta
      listaFonte.first().juros += juros
      listaFonte.first().valorTotal += valorEventos + valorFundoPrevidencia + valorAporte
    }
  }

percorrer (listaFonte) { item ->
  
  imprimir "item: $item"
  
  fonte.inserirLinha(
    dataVencimento: item.dataVencimento,
    entidade: item.entidade,
    processamento: item.processamento,
    rua: item.rua,
    numero: item.numero,
    cep: item.cep,
    bairro: item.bairro,
    cidade: item.cidade,
    complemento: item.complemento,
    tipoLogradouro: item.tipoLogradouro,
    estado: item.estado,
    agenciaBanco: item.agenciaBanco,
    contaCorrente: item.contaCorrente,
    competencia: item.competencia,
    cnpj: item.cnpj,
    valorComposicaoBase: item.valorComposicaoBase,
    valorSegurados: item.valorSegurados,
    valorFundoPrevidencia: item.valorFundoPrevidencia,
    percentualTaxaFundo: item.percentualTaxaFundo,
    percentualtaxaAdministrativa: item.percentualtaxaAdministrativa,
    percentualAporte: item.percentualAporte,
    valorTaxaAdministrativa: item.valorTaxaAdministrativa,
    valorAporte: item.valorAporte,
    deducoes: item.deducoes,
    valorDaMulta: item.valorDaMulta,
    juros: item.juros,
    valorTotal: item.valorTotal,
  )
}

retornar fonte 