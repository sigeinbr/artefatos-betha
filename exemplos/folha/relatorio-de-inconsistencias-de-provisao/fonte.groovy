// Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  competencia       : Esquema.caracter,  
  codigoMatricula   : Esquema.caracter,
  nomePessoa        : Esquema.caracter,
  entidadeContabil	: Esquema.caracter,
  cnpjEntidadeContab: Esquema.caracter,
  gerouProvisao     : Esquema.caracter   
]


// -------------------------- Parâmetro de Matrículas -----------------------
def matriculaSelecao = parametros.matriculaSelecao.selecionados?.join(", ") ?: null

// -------------------------- Parâmetro seleção avançada de Matrículas -----------------------
def filtroSelecaoAvancada = parametros.selecaoAvancadaMatricula.selecionados ? 
  "id in (${parametros.selecaoAvancadaMatricula.selecionados.join(", ")})" : ''

// -------------------------- Parâmetro de provisão -----------------------
def tipoProv = parametros.tipoProv.selecionados.collect { it.valor }

// -------------------------- Parâmetro de verificação -----------------------
def parametroVerificacao = parametros.tipoVerificacao.selecionado.valor

// -------------------------- Parâmetro Competência --------------------------
competenciaYM = parametros.competenciaFiltro.valor.toString()

// -------------------------- Fontes de Dados Utilizadas ----------------------
fonte = Dados.dinamico.v2.novo(esquema)
FontesIntegracao = Dados.'folha-integracao'.v1
fonteProvisao = Dados.folha.v2.provisao 
fonteMatricula = Dados.pessoal.v2.matriculas
fonteRemuneracoes = Dados.folha.v2.remuneracoes;


// -------------------------- Parâmetro de entidade contábil ----------------------
def IntegracaoService = importar('integracao_contabil_service').inicializar(FontesIntegracao)
configuracaoIntegracaoId = parametros.entidadeContab.selecionado.toString()

classificacao = 'ESCRITURACAO'
filtroIntegracaoContabil = "id = ${configuracaoIntegracaoId} and tipoDespesa = '${classificacao}'"

configuracaoIntegracaoContabil = Dados.folha.v2.configuracaoIntegracaoContabil.busca(campos: "id, nomeEntidade, cnpjEntidade, exercicio, organogramasId, eventosId", criterio: filtroIntegracaoContabil, primeiro: true)

//imprimir "configuracaoIntegracaoId: " + configuracaoIntegracaoId
//imprimir "configuracaoIntegracaoContabil.organogramasId: " + configuracaoIntegracaoContabil.organogramasId

entidadeContabil = configuracaoIntegracaoContabil.nomeEntidade
cnpjEntidadeContab = configuracaoIntegracaoContabil.cnpjEntidade

// --------------------------- Critério provisão --------------------------------
criterioProvisao = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('competencia').igual(competenciaYM)
.e("matricula.organograma.id").contidoEm(configuracaoIntegracaoContabil.organogramasId)


camposRemuneracao = "id, tipoProcessamento, subTipoProcessamento, competencia, dataPagamento, dataFechamento, matricula(pessoa(nome, cpf), organograma(id), id), codigoMatricula(numero, contrato, digitoVerificador)"
camposProvisao = "id, matricula(id, codigoMatricula(numero, contrato, digitoVerificador), pessoa(nome, id, cpf)), competencia, tipoProvisao"

//Percorrer fontes
dadosProvisao = fonteProvisao.busca(
    campos: camposProvisao,
    criterio: criterioProvisao,
    parametros: [selecaoAvancada: filtroSelecaoAvancada],
    ordenacao: "id,tipoProvisao asc"
).collect { it }.groupBy { it.matricula.id }.collectEntries { id, grupo ->
    [id, grupo.unique { it.matricula.id }]
}

dadosRemuneracoes = fonteRemuneracoes.busca(
    campos: camposRemuneracao, 
    criterio: criterioProvisao, 
    ordenacao: "dataPagamento,matricula.pessoa.nome asc",
    parametros: ["selecaoAvancada": filtroSelecaoAvancada]
).collect { it }.groupBy { it.matricula.id }.collectEntries { id, grupo ->
    [id, grupo.unique { it.matricula.id }]
}

// Obter as chaves das duas fontes de dados
idsProvisao = dadosProvisao.keySet()
idsRemuneracoes = dadosRemuneracoes.keySet()

resultado = localizarIDs(idsProvisao, idsRemuneracoes, parametroVerificacao)
resultado.each { item ->
  imprimir "item: " + item
    fonte.inserirLinha(
        competencia: (item.provisao?.competencia ?: item.remuneracao?.competencia)?.join(',') ?: "",
        codigoMatricula: "${(item.provisao?.matricula?.codigoMatricula?.numero ?: item.remuneracao?.codigoMatricula?.numero)?.join(',') ?: ""} / ${(item.provisao?.matricula?.codigoMatricula?.contrato ?: item.remuneracao?.codigoMatricula?.contrato)?.join(',') ?: "0"}",
        nomePessoa: (item.provisao?.matricula?.pessoa?.nome ?: item.remuneracao?.matricula?.pessoa?.nome)?.join(',') ?: "",
        gerouProvisao: item.provisao ? 'Sim' : 'Não',
        entidadeContabil: entidadeContabil,
        cnpjEntidadeContab: cnpjEntidadeContab
    )
}




//Retorno dos dados
retornar fonte

// FUNÇÕES ESPECIFICAS //
// Localizar IDs conforme parâmetro
def localizarIDs(idsProvisao, idsRemuneracoes, tipoVerificacao) {
  switch (tipoVerificacao) {
    case 'EM_AMBOS':
    imprimir "IDs em ambas as listas."
    return idsProvisao.intersect(idsRemuneracoes).collect { id ->
      [id: id, provisao: dadosProvisao[id], remuneracao: dadosRemuneracoes[id]]
    }
    
    case 'SOMENTE_PROVISAO':
    imprimir "IDs somente na provisão."
    return idsProvisao.minus(idsRemuneracoes).collect { id ->
      [id: id, provisao: dadosProvisao[id], remuneracao: null]
    }
    
    case 'SOMENTE_REMUNERACOES':
    imprimir "IDs somente na remuneração."
    return idsRemuneracoes.minus(idsProvisao).collect { id ->
      [id: id, provisao: null, remuneracao: dadosRemuneracoes[id]]
    }
    
    default:
      imprimir "Parâmetro inválido ou não definido."
    return []
  }
}



