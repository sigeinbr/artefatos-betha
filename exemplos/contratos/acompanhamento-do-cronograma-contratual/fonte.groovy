// Relatório de Acompanhamento do Cronograma Contratual
esquema = [
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ]),
  
  nomeEntidade: Esquema.caracter,
  numeroTermo: Esquema.caracter,
  fornecedor: Esquema.caracter,
  numeroParcela: Esquema.caracter,
  dataParcela: Esquema.caracter,
  valorParcela: Esquema.numero,
  valorEmpenhoTotal: Esquema.numero,
  valorLiquidadoTotal: Esquema.numero,
  valorPagoTotal: Esquema.numero,
  valoraPagarTotal: Esquema.numero,	
  listaEmpenhos: Esquema.objeto([
    numeroEmpenho: Esquema.caracter,
    dataEmpenho: Esquema.caracter,
    valorEmpenho: Esquema.numero,
    valorLiquidado: Esquema.numero,
    valorPago: Esquema.numero
  ])
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteEntidades = Dados.contratos.v1.entidades
fonteGruposAssinantes = Dados.contratos.v1.gruposAssinantes
fonteContratacoes = Dados.contratos.v1.contratacoes
fonteCronogramas = Dados.contratos.v1.contratacoes.cronogramas
fonteEmpenhos = Dados.contabilidade.v1.empenhos
fonteBalanceteMensalEmpenhos = Dados.contabilidade.v1.balanceteMensalEmpenhos

def entidadeData = [:]
fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each { item ->
  entidadeData.cnpj = item?.cnpj ?: ""
  entidadeData.endereco = item?.endereco ?: ""
  entidadeData.numero = item?.numero ?: ""
  entidadeData.bairro = item?.bairro ?: ""
  entidadeData.nomeMunicipio = item?.nomeMunicipio ?: ""
  entidadeData.nomeEstado = item?.nomeEstado ?: ""
  entidadeData.cep = item?.cep ?: ""
  entidadeData.telefone = item?.telefone ?: ""
  entidadeData.email = item?.email ?: ""
  entidadeData.site = item?.site ?: ""
}

pEntidade = parametros.p_entidade.selecionado
pContratacao = parametros.p_contratacao.selecionados?.valor ?: null
pAssinantes = parametros.p_assinantes.selecionado?.valor ?: null
pFornecedor = parametros.p_fornecedor.selecionados?.valor ?: null

listaAssinaturas = []
if (pAssinantes) {
  fonteGruposAssinantes.busca( criterio: "id = $pAssinantes", campos: "responsavel(pessoa(nome, cpfCnpj), funcao, complementoFuncao)").each { item ->
    listaAssinaturas << [
      nome: item.responsavel.pessoa.nome,
      cpf: item.responsavel.pessoa.cpfCnpj,
      funcao: item.responsavel.funcao,
      complemento: item.responsavel.complementoFuncao
    ]
  }
}

criterioCronograma = "entidade.id = $pEntidade"
if (pContratacao) {
  criterioCronograma += " and (id in (${pContratacao.join(', ')}) ) "
}
if (pFornecedor) {
  criterioCronograma += " and  fornecedor.id in (${pFornecedor.join(', ')})"
}
def contractData = ""
if (pContratacao) {
  contractData = fonteContratacoes.busca(criterio: criterioCronograma, campos: "id, numeroTermo, ano, numeroProcesso").collect { it }.unique { it.id }
}else{
  contractData = fonteCronogramas.busca(criterio: criterioCronograma, campos: "contratacao(id, numeroTermo, ano, numeroProcesso)").collect { it.contratacao }.unique { it.id }
}
def criterioCronogramas = contractData ? contractData.collect { " (numeroTermo = ${it.numeroTermo} and ano = ${it.ano}) " }.join(" or ") : "1=0"

def filtroEmpenhos = ""
if (contractData) {
  def contratosPares = contractData.collect { "(contrato.numeroContratacao = ${it.numeroTermo} and contrato.anoContratacao = ${it.ano}) "}
  filtroEmpenhos = contratosPares.join(" or ")
} else {
  filtroEmpenhos = "1=0"
}
def empenhoIds = fonteEmpenhos.busca(criterio: filtroEmpenhos, campos: "id").collect { it.id }.unique()
def filtroEmpenhos2 = ""
if (contractData) {
  def contratosPares2 = contractData.collect { "(processoAdministrativo.contrato.numeroContratacao = ${it.numeroTermo} and processoAdministrativo.contrato.anoContratacao = ${it.ano}) "}
  filtroEmpenhos2 = contratosPares2.join(" or ")
} else {
  filtroEmpenhos2 = "1=0"
}

def empenhoIds2 = fonteEmpenhos.busca(criterio: filtroEmpenhos2, campos: "id").collect { it.id }.unique()
def empenhoIdsCombinados = (empenhoIds + empenhoIds2).unique()
def filtroBalancete = empenhoIdsCombinados ? "empenho.id in (${empenhoIdsCombinados.join(', ')})" : "1=0"
def balanceteData = fonteBalanceteMensalEmpenhos.busca(criterio: filtroBalancete, campos: "valorEmpenhado, valorPago, valorLiquidado, mes, id, empenho(processoAdministrativo(contrato(contratacaoId, id, numeroContratacao, anoContratacao)),contrato(id, contratacaoId,numeroContratacao, anoContratacao), numero, data, valor)")
def empenhos = [:]
balanceteData.each { item ->
  
  def numeroContratacao = item.empenho.processoAdministrativo?.contrato?.numeroContratacao ?: item.empenho.contrato?.numeroContratacao
  def anoContratacao = item.empenho.processoAdministrativo?.contrato?.anoContratacao ?: item.empenho.contrato?.anoContratacao
  def contratoChave = "${numeroContratacao}/${anoContratacao}"
  def mes = item.mes
  
  def key = "${contratoChave}/${mes}"
  if (!empenhos[key]) {
    empenhos[key] = [valorEmpenhado: 0.0, valorPago: 0.0, valorLiquidado: 0.0, empenhos: []]
  }
  empenhos[key].valorEmpenhado += item.valorEmpenhado ?: 0.0
  empenhos[key].valorPago += item.valorPago ?: 0.0
  empenhos[key].valorLiquidado += item.valorLiquidado ?: 0.0
  empenhos[key].empenhos << [
    numeroEmpenho: item.empenho.numero ?: "",
    dataEmpenho: item.empenho.data ? item.empenho.data.format("dd/MM/yyyy") : "",
    valorEmpenho: item.empenho.valor ?: 0.0,
    valorLiquidado: item.valorLiquidado ?: 0.0,
    valorPago: item.valorPago ?: 0.0
  ]
}

def cronogramasData = fonteCronogramas.busca(criterio: criterioCronogramas, campos: "numeroParcela, contratacao(id, numeroTermo, ano, entidade(nome), numeroTermo, ano, fornecedor(pessoa(nome))), valorParcela, dataParcela")
def contratos = [:]
cronogramasData.each { item ->
  def termo = item.contratacao.numeroTermo
  if (!contratos[termo]) {
    contratos[termo] = [
      id: item.contratacao.id,
      numeroContratacao: item.contratacao.numeroTermo,
      anoContratacao: item.contratacao.ano,
      nomeEntidade: item.contratacao.entidade?.nome ?: "",
      numeroTermo: termo + "/" + item.contratacao.ano ,
      fornecedor: item.contratacao.fornecedor?.pessoa?.nome ?: "",
      parcelas: []
    ]
  }
  contratos[termo].parcelas << [
    numeroParcela: item.numeroParcela,
    dataParcela: item.dataParcela,
    valorParcela: item.valorParcela
  ]
}

contratos.values().each { contrato ->
  contrato.parcelas.each { parcela ->
    def mes = parcela.dataParcela.format("MM")
    def contratoChave = "${contrato.numeroContratacao}/${contrato.anoContratacao}"
    def key = "${contratoChave}/${mes}"
    def emp = empenhos[key]
    fonte.inserirLinha(
      
      entidade_cnpj: entidadeData.cnpj,
      entidade_bairro: entidadeData.bairro,
      entidade_endereco: entidadeData.endereco,
      entidade_cep: entidadeData.cep,
      entidade_numero: entidadeData.numero,
      entidade_telefone: entidadeData.telefone,
      entidade_email: entidadeData.email,
      entidade_site: entidadeData.site,
      entidade_nomeEstado: entidadeData.nomeEstado,
      entidade_nomeMunicipio: entidadeData.nomeMunicipio,
      listaAssinaturas: listaAssinaturas,
      
      nomeEntidade: contrato.nomeEntidade,
      numeroTermo: contrato.numeroTermo,
      fornecedor: contrato.fornecedor,
      numeroParcela: parcela.numeroParcela,
      dataParcela: parcela.dataParcela.format("dd/MM/yyyy"),
      valorParcela: parcela.valorParcela,
      valorEmpenhoTotal: emp?.valorEmpenhado ?: 0.0,
      valorLiquidadoTotal: emp?.valorLiquidado ?: 0.0,
      valorPagoTotal: emp?.valorPago ?: 0.0,
      valoraPagarTotal: (emp?.valorEmpenhado ?: 0.0) - (emp?.valorPago ?: 0.0),
      listaEmpenhos: emp?.empenhos ?: []
    )
  }
}


retornar fonte
