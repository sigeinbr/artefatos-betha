//Consulta baseada em buscaComEventos, seguindo referência do 'Relatório de Resumo Mensal da Folha - ITAGUAI'

_ = importar("utilitarios_folha")
UtilParam = importar('utilitario_parametro')

// Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  tipoRegistro                  : Esquema.caracter,
  ordemTipoRegistro 			: Esquema.inteiro,
  grupoResumo 					: Esquema.caracter,

  pessoaNome                    : Esquema.caracter,
  pessoaCpf                     : Esquema.caracter,
  valorBruto                    : Esquema.numero,
  valorDesconto                 : Esquema.numero,
  valorLiquido                  : Esquema.numero,
  numeroConta                   : Esquema.caracter,
  digitoConta                   : Esquema.caracter,
  competencia                   : Esquema.caracter,
  formaPagamento                : Esquema.caracter,
  numMatricula                  : Esquema.inteiro,
  contratoMatricula             : Esquema.inteiro,
  tipoConta                     : Esquema.caracter,
  banco                         : Esquema.caracter,
  agencia                       : Esquema.caracter,
  tipoProcessamento             : Esquema.caracter,
  grupoFuncional                : Esquema.caracter,
  matriculaOrganogramaNome      : Esquema.caracter,
  matriculaOrganogramaNumero    : Esquema.caracter,
  matriculaOrganogramaOrdem     : Esquema.inteiro,
  matriculaOrganogramaGrupo     : Esquema.caracter,
  secretaria                    : Esquema.caracter,
  tituloQuebra                  : Esquema.caracter,
  descricaoQuebra               : Esquema.caracter,
  organogramaSecretaria         : Esquema.caracter,
  organogramaSecretariaNumero   : Esquema.caracter,
  organogramaSecretariaQuebra   : Esquema.caracter,
  organogramaSecretariaOrdem    : Esquema.inteiro,
  contadorServidor              : Esquema.inteiro,

  // Campos exclusivos para demonstrativos finais
  resumoDescricao               : Esquema.caracter,
  resumoServidores              : Esquema.inteiro,
  resumoValorBruto              : Esquema.numero,
  resumoValorDesconto           : Esquema.numero,
  resumoValorLiquido            : Esquema.numero,
]

// Parâmetros de Data de pagamento
pDataPagamentoInicial = parametros.pDataPagamentoInicial.valor?.formatar("yyyy-MM-dd")
pDataPagamentoFinal = parametros.pDataPagamentoFinal.valor?.formatar("yyyy-MM-dd")

exibeEventoFerias = "SIM"
try {
  exibeEventoFerias = parametros.exibeEventoFerias.selecionado?.valor ?: "SIM"
} catch (e) {
  exibeEventoFerias = "SIM"
}

pInformativo = "SIM"
try {
  pInformativo = parametros.pInformativo.selecionado?.valor ?: "SIM"
} catch (e) {
  pInformativo = "SIM"
}

// Parâmetro competência
competenciaParam = parametros.competencia.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam).fim

// Parâmetro de Tipo de Processamentos
tipoProcessamentoSelecao = []
parametros.tipoProcessamento.selecionados.each() { item ->
  tipoProcessamentoSelecao << item.valor
}

// Parâmetro de Sub Tipo de Processamentos
subTipoProcessamentoSelecao = []
parametros.subTipoProcessamento.selecionados.each() { item ->
  subTipoProcessamentoSelecao << item.valor
}

// Parâmetro de Organograma
organogramaLista = []
parametros.organograma.selecionados.each(){ item ->
  organogramaLista << Numeros.numero(item.valor)
}

// Parâmetros de valor líquido - alinhado ao relatório referência
liquidoInicial = parametros.liquidoInicial.valor > 0 ? parametros.liquidoInicial.valor : -9999999.99
liquidoFinal = parametros.liquidoFinal.valor > 0 ? parametros.liquidoFinal.valor : 9999999.99

// Seleção avançada, se existir na fonte
selecoesSelecao = []
try {
  parametros.selecaoAvancada.selecionados.each() { item ->
    selecoesSelecao << item.valor
  }
} catch (e) {
  selecoesSelecao = []
}

if (selecoesSelecao.size() == 0) {
  selecoesSelecao = nulo
}

// String para exibir os tipos de processamento
tiposProcessamento = [
  MENSAL                  : 'Mensal',
  DECIMO_TERCEIRO_SALARIO : '13° Salário',
  RESCISAO                : 'Rescisão',
  FERIAS                  : 'Férias'
]

ListTipoProcessamento = []
tipoProcessamentoString = ""
tipoProcessamentoSelecao.each() { item ->
  ListTipoProcessamento << tiposProcessamento[item]
}
tipoProcessamentoString = ListTipoProcessamento.join(", ")

// Fontes
fonte = Dados.dinamico.v2.novo(esquema)
DadosRemuneracoes = Dados.folha.v2.remuneracoes
fonteRemuneracoes = Dados.folha.v2.remuneracoes
fonteMatricula = Dados.pessoal.v2.matriculas
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula
fonteOrganogramas = Dados.pessoal.v2.organogramas

// Critério principal, mantido conforme relatório original
criterioFolha = Criterio.onde('valorLiquido').maiorOuIgualQue(liquidoInicial)
.e('valorLiquido').menorOuIgualQue(liquidoFinal)
.e('competencia').igual(competencia.formatar("yyyy-MM"))
.e('tipoProcessamento').contidoEm(tipoProcessamentoSelecao)
.e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao)

if (parametros.organograma.selecionados.size() > 0) {
  criterioFolha.e('matricula.organograma.id').contidoEm(organogramaLista)
}

if (pDataPagamentoInicial) {
  criterioFolha.e('dataPagamento').maiorOuIgualQue(pDataPagamentoInicial, [delimitador: ''])
}

if (pDataPagamentoFinal) {
  criterioFolha.e('dataPagamento').menorOuIgualQue(pDataPagamentoFinal, [delimitador: ''])
}

imprimir "criterioFolha: " + criterioFolha

// Parâmetros adicionais, seguindo modelo do relatório referência
param = [:]

if (selecoesSelecao) {
  criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])
  param << [selecaoAvancada: criterioSelecaoAvancada]
}

// Ordenação mínima segura
ordem = "matricula.pessoa.nome, id asc"

// Campos: mantém todos os campos usados pelo relatório original,
// acrescentando eventos diretamente na consulta principal.
camposRemuneracao = ""
camposRemuneracao += "competencia, "
camposRemuneracao += "id, "
camposRemuneracao += "valorLiquido, "
camposRemuneracao += "tipoProcessamento, "
camposRemuneracao += "subTipoProcessamento, "
camposRemuneracao += "matricula("
camposRemuneracao += "id, "
camposRemuneracao += "pessoa(nome, cpf), "
camposRemuneracao += "grupoFuncional(descricao), "
camposRemuneracao += "organograma(id, numero, descricao, configuracao(id, niveis)), "
camposRemuneracao += "contaBancariaPagamento(numero, digito, tipo, agencia(banco(nome), nome)), "
camposRemuneracao += "formaPagamento, "
camposRemuneracao += "codigoMatricula(numero, contrato), "
camposRemuneracao += "funcionario(vinculoEmpregaticio(descricao), recebido(descricaoLotacaoFisicaOrigem), cargo(descricao))"
camposRemuneracao += "), "
camposRemuneracao += "eventos(replicado, classificacaoEvento, codigoEvento, descricaoEvento, tipo, valorReferencia, valorCalculado)"

// Nova consulta principal baseada no relatório referência
if (param && param.size() > 0) {
  listaFolhas = fonteRemuneracoes.buscaComEventos(campos: camposRemuneracao, criterio: criterioFolha, ordenacao: ordem, parametros: param).collect { it }
} else {
  listaFolhas = fonteRemuneracoes.buscaComEventos(campos: camposRemuneracao, criterio: criterioFolha, ordenacao: ordem).collect { it }
}

MapOrganogramaCache = [:]
MapOrganogramaSecretariaCache = [:]
matriculasContadasPorQuebra = [:]

mapResumoVinculos = [:]
mapResumoSecretarias = [:]

listaFolhas.each { remu ->

  def matricula = remu.matricula

  if (!matricula) {
    return
  }

  matriculaOrganogramaId = matricula?.organograma?.id
  matriculaOrganogramaNumero = matricula?.organograma?.numero
  matriculaOrganogramaNome = matricula?.organograma?.descricao

  if (matriculaOrganogramaId && !MapOrganogramaCache[matriculaOrganogramaId]) {
    dadosOrganograma = (fonteOrganogramas.busca(criterio: "id = $matriculaOrganogramaId", campos: "camposAdicionais.padrao(seq, sec), numero, descricao").collect {
      [
        descricao: it.descricao,
        numero   : it.numero,
        ordem    : it.camposAdicionais.padrao.seq,
        grupo    : it.camposAdicionais.padrao.sec
      ]
    }[0]) ?: "-"

    if (dadosOrganograma) {
      MapOrganogramaCache[matriculaOrganogramaId] = [
        ordem: dadosOrganograma?.ordem ?: 999999999,
        grupo: dadosOrganograma?.grupo?.descricao ?: "-"
      ]
    }
  }

  vinculoEmpregaticio = matricula?.funcionario?.vinculoEmpregaticio?.descricao
  cargo = matricula?.funcionario?.cargo?.descricao
  grupoFuncionalDescricao = matricula?.grupoFuncional?.descricao

  matriculaOrganogramaOrdem = MapOrganogramaCache[matriculaOrganogramaId]?.ordem ?: 999999999
  matriculaOrganogramaGrupo = MapOrganogramaCache[matriculaOrganogramaId]?.grupo ?: "-"

  pessoaNome = matricula?.pessoa?.nome
  pessoaCpf = matricula?.pessoa?.cpf

  numeroConta = matricula?.contaBancariaPagamento?.numero
  digitoConta = matricula?.contaBancariaPagamento?.digito
  formaPagamento = matricula?.formaPagamento
  tipoConta = matricula?.contaBancariaPagamento?.tipo
  banco = matricula?.contaBancariaPagamento?.agencia?.banco?.nome
  agencia = matricula?.contaBancariaPagamento?.agencia?.nome

  numMatricula = matricula?.codigoMatricula?.numero
  contratoMatricula = matricula?.codigoMatricula?.contrato

  if (formaPagamento == "CREDITO_EM_CONTA") {
    formaPagamento = "CRÉDITO EM CONTA"
  }

  def proventos = 0.0
  def descontos = 0.0
  def valorLiquido = 0.0
  def temEventoContabil = false

  if (remu.eventos && !remu.eventos.isEmpty()) {
    remu.eventos.sort { it.codigoEvento }.each { evento ->

      if (exibeEventoFerias == "NAO" && evento?.replicado == true) {
        return
      }

      if (pInformativo == "NAO" && evento?.tipo in ["INFORMATIVO_MENOS", "INFORMATIVO_MAIS"]) {
        return
      }

      temEventoContabil = true

      def valorEvento = evento?.valorCalculado != null ? evento.valorCalculado : 0.0

      if (evento?.tipo == "VENCIMENTO") {
        proventos += valorEvento
      }

      if (evento?.tipo == "DESCONTO") {
        descontos += valorEvento
      }
    }
  }

  valorLiquido = proventos - descontos

  def orgaSecDescricao = ""
  def orgaSecNumero = ""
  def orgaSecOrdem = 999999999

  def chaveOrgSec = setNuloParaVazio(matriculaOrganogramaNumero)

  if (chaveOrgSec && !MapOrganogramaSecretariaCache[chaveOrgSec]) {
    MapOrganogramaSecretariaCache[chaveOrgSec] = buscaOrganogramaPrincipal(chaveOrgSec)
  }

  objOrgSec = MapOrganogramaSecretariaCache[chaveOrgSec]

  orgaSecDescricao = objOrgSec?.descricao ?: ""
  orgaSecNumero = objOrgSec?.numero ?: ""
  orgaSecOrdem = objOrgSec?.ordem ?: 999999999

  chaveQuebraServidor = "${matricula.id}"

  contadorServidor = 0
  if (temEventoContabil && !matriculasContadasPorQuebra[chaveQuebraServidor]) {
    contadorServidor = 1
    matriculasContadasPorQuebra[chaveQuebraServidor] = true
  }

  acumularResumo(
    mapResumoVinculos,
    vinculoEmpregaticio,
    contadorServidor,
    proventos,
    descontos,
    valorLiquido
  )

  acumularResumo(
    mapResumoSecretarias,
    matriculaOrganogramaGrupo,
    contadorServidor,
    proventos,
    descontos,
    valorLiquido
  )

  imprimir "DEBUG_CONTADOR -> folhaId=${remu.id} | cpf=${pessoaCpf} | bruto=${proventos} | desconto=${descontos} | liquido=${valorLiquido} | temEventoContabil=${temEventoContabil} | chave=${chaveQuebraServidor} | contadorServidor=${contadorServidor} | totalChaves=${matriculasContadasPorQuebra.size()}"

  Object registro = [
    tipoRegistro                 : "DETALHE",
    ordemTipoRegistro 			 : 1,
    grupoResumo					 : "DETALHE",
    numMatricula                 : numMatricula,
    contratoMatricula            : contratoMatricula,
    tipoProcessamento            : setNuloParaVazio(tipoProcessamentoString),
    competencia                  : competencia.formatar("MM/yyyy"),
    pessoaNome                   : pessoaNome,
    pessoaCpf                    : setNuloParaVazio(pessoaCpf),
    valorBruto                   : proventos,
    valorDesconto                : descontos,
    valorLiquido                 : valorLiquido,
    numeroConta                  : setNuloParaVazio(numeroConta),
    digitoConta                  : setNuloParaVazio(digitoConta),
    formaPagamento               : setNuloParaVazio(formaPagamento),
    tipoConta                    : setNuloParaVazio(tipoConta),
    banco                        : setNuloParaVazio(banco),
    agencia                      : setNuloParaVazio(agencia),
    grupoFuncional               : setNuloParaVazio(grupoFuncionalDescricao),
    matriculaOrganogramaNumero   : setNuloParaVazio(matriculaOrganogramaNumero),
    matriculaOrganogramaNome     : setNuloParaVazio(matriculaOrganogramaNome),
    matriculaOrganogramaOrdem    : matriculaOrganogramaOrdem,
    matriculaOrganogramaGrupo    : matriculaOrganogramaGrupo,
    organogramaSecretaria        : orgaSecDescricao,
    organogramaSecretariaNumero  : orgaSecNumero,
    organogramaSecretariaQuebra  : matriculaOrganogramaGrupo,
    organogramaSecretariaOrdem   : orgaSecOrdem,
    contadorServidor             : contadorServidor,

    resumoDescricao              : "",
    resumoServidores             : 0,
    resumoValorBruto             : 0.0,
    resumoValorDesconto          : 0.0,
    resumoValorLiquido           : 0.0,
  ]

  imprimir "registro -> $registro"
  fonte.inserirLinha(registro)
}

// Linhas reais para o Demonstrativo de Vínculos
mapResumoVinculos.sort { a, b -> a.key <=> b.key }.each { k, v ->
  fonte.inserirLinha([
    tipoRegistro                 : "RESUMO_VINCULO",
    ordemTipoRegistro 			 : 2,
    grupoResumo					 : "RESUMOS",

    pessoaNome                   : "ZZZZZZ",
    pessoaCpf                    : "",
    valorBruto                   : 0.0,
    valorDesconto                : 0.0,
    valorLiquido                 : 0.0,
    numeroConta                  : "",
    digitoConta                  : "",
    competencia                  : competencia.formatar("MM/yyyy"),
    formaPagamento               : "",
    numMatricula                 : 0,
    contratoMatricula            : 0,
    tipoConta                    : "",
    banco                        : "",
    agencia                      : "",
    tipoProcessamento            : setNuloParaVazio(tipoProcessamentoString),
    grupoFuncional               : "",
    matriculaOrganogramaNome     : "ZZZZZZ",
    matriculaOrganogramaNumero   : "ZZZZZZ",
    matriculaOrganogramaOrdem    : 999999999,
    matriculaOrganogramaGrupo    : "ZZZZZZ",
    secretaria                   : "",
    tituloQuebra                 : "",
    descricaoQuebra              : "",
    organogramaSecretaria        : "",
    organogramaSecretariaNumero  : "",
    organogramaSecretariaQuebra  : "ZZZZZZ",
    organogramaSecretariaOrdem   : 999999999,
    contadorServidor             : 0,

    resumoDescricao              : v.descricaoResumo,
    resumoServidores             : v.servidores ?: 0,
    resumoValorBruto             : v.valorBruto ?: 0.0,
    resumoValorDesconto          : v.valorDesconto ?: 0.0,
    resumoValorLiquido           : v.valorLiquido ?: 0.0,
  ])
}

// Linhas reais para o Demonstrativo de Secretarias
mapResumoSecretarias.sort { a, b -> a.key <=> b.key }.each { k, v ->
  fonte.inserirLinha([
    tipoRegistro                 : "RESUMO_SECRETARIA",
    ordemTipoRegistro 			 : 3,
    grupoResumo					 : "RESUMOS",

    pessoaNome                   : "ZZZZZZ",
    pessoaCpf                    : "",
    valorBruto                   : 0.0,
    valorDesconto                : 0.0,
    valorLiquido                 : 0.0,
    numeroConta                  : "",
    digitoConta                  : "",
    competencia                  : competencia.formatar("MM/yyyy"),
    formaPagamento               : "",
    numMatricula                 : 0,
    contratoMatricula            : 0,
    tipoConta                    : "",
    banco                        : "",
    agencia                      : "",
    tipoProcessamento            : setNuloParaVazio(tipoProcessamentoString),
    grupoFuncional               : "",
    matriculaOrganogramaNome     : "ZZZZZZ",
    matriculaOrganogramaNumero   : "ZZZZZZ",
    matriculaOrganogramaOrdem    : 999999999,
    matriculaOrganogramaGrupo    : "ZZZZZZ",
    secretaria                   : "",
    tituloQuebra                 : "",
    descricaoQuebra              : "",
    organogramaSecretaria        : "",
    organogramaSecretariaNumero  : "",
    organogramaSecretariaQuebra  : "ZZZZZZ",
    organogramaSecretariaOrdem   : 999999999,
    contadorServidor             : 0,

    resumoDescricao              : v.descricaoResumo,
    resumoServidores             : v.servidores ?: 0,
    resumoValorBruto             : v.valorBruto ?: 0.0,
    resumoValorDesconto          : v.valorDesconto ?: 0.0,
    resumoValorLiquido           : v.valorLiquido ?: 0.0,
  ])
}

imprimir "DEBUG_TOTAL_CONTADOR_SERVIDOR_GERAL -> ${matriculasContadasPorQuebra.size()}"
imprimir "DEBUG_TOTAL_LINHAS_LISTAFOLHAS -> ${listaFolhas.size()}"
imprimir "DEBUG_RESUMO_VINCULOS -> ${mapResumoVinculos}"
imprimir "DEBUG_RESUMO_SECRETARIAS -> ${mapResumoSecretarias}"

def acumularResumo(mapa, chave, contadorServidor, valorBruto, valorDesconto, valorLiquido) {
  chave = setNuloParaVazio(chave)
  if (!chave) {
    chave = "-"
  }

  if (!mapa[chave]) {
    mapa[chave] = [
      descricaoResumo : chave,
      servidores      : 0,
      valorBruto      : 0.0,
      valorDesconto   : 0.0,
      valorLiquido    : 0.0
    ]
  }

  mapa[chave].servidores += contadorServidor ?: 0
  mapa[chave].valorBruto += valorBruto ?: 0.0
  mapa[chave].valorDesconto += valorDesconto ?: 0.0
  mapa[chave].valorLiquido += valorLiquido ?: 0.0
}

def buscaOrganogramaPrincipal(value) {
  if (value == null) return ''

  def unidade_orga = ""

  fonteOrganogramas = Dados.pessoal.v2.organogramas
  filtroOrganogramas = "numero = '" + value + "'"

  dadosOrganogramas = fonteOrganogramas.busca(criterio: filtroOrganogramas, campos: "responsavel(nome, idPessoa), nivel, descricao, id, configuracao(id, niveis(id, descricao, nivel, quantidadeDigitos)), numero")

  orgaDigitosNivel1 = 0
  orgaDigitosNivel2 = 0

  percorrer(dadosOrganogramas) { itemOrganogramas ->

    fonteConfiguracoesOrganogramas = Dados.pessoal.v2.configuracoesOrganogramas
    filtroConfiguracoesOrganogramas = "id = $itemOrganogramas.configuracao.id"

    dadosConfiguracoesOrganogramas = fonteConfiguracoesOrganogramas.busca(criterio: filtroConfiguracoesOrganogramas, campos: "id, descricao, niveis(descricao, nivel, quantidadeDigitos)")

    percorrer(dadosConfiguracoesOrganogramas) { itemConfiguracoesOrganogramas ->
      niveis = itemConfiguracoesOrganogramas.niveis

      percorrer(niveis) { n ->
        se(n.nivel == 1) {
          orgaDigitosNivel1 = n.quantidadeDigitos
        }

        se(n.nivel == 2) {
          orgaDigitosNivel2 = n.quantidadeDigitos
        }
      }
    }
  }

  organogramaPrincipal = value.esquerda(orgaDigitosNivel1)
  organogramaPrincipal = organogramaPrincipal + '' + '0'.repetir(orgaDigitosNivel2)

  fonteOrganogramas = Dados.pessoal.v2.organogramas
  filtroOrganogramas = "numero = '" + organogramaPrincipal + "'"

  unidade_orga = (fonteOrganogramas.busca(criterio: filtroOrganogramas, campos: "camposAdicionais.padrao(seq), numero, descricao").collect {
    [
      descricao: it.descricao,
      numero   : it.numero,
      ordem    : it.camposAdicionais.padrao.seq
    ]
  }[0]) ?: "-"

  return unidade_orga
}

def setNuloParaVazio(value) {
  if (value == null) return ''
  return value
}

retornar fonte
