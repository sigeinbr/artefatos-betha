//data vai ser do fato gerador do arquivo (data liquidação ou data pagamento dependendo do evento)

utilitarios = importar "utilitarios_contabil_cloud";
siaficIdentificacao = utilitarios.siaficIdentificacao();

// @mostraLog: Passar true para mostrar os logs para debug.
mostraLog = false
logEstruturado = { api, etapa, payload ->
  if(mostraLog){
    println JSON.escrever([api: api, etapa: etapa, payload: payload])
  }
}

// Contrato do preview do relatório (lido por tools/simulacao-relatorio/rodar.sh): uma linha por fonte.inserirLinha
logEstruturadoRelatorio = { linha ->
  if(mostraLog){
    println JSON.escrever([api: 'logEstruturadoRelatorio', etapa: 'linha', payload: linha])
  }
}

// @mostraLogDetalhado: Passar true para mostrar logs detalhados de busca de comprovantes/liquidações
mostraLogDetalhado = false
logDetalhado = { etapa, dados ->
  if(mostraLogDetalhado){
    println JSON.escrever([etapa: etapa, timestamp: Datas.hoje().hora + ':' + Datas.hoje().minuto + ':' + Datas.hoje().segundo, dados: dados])
  }
}

//ESQUEMA
esquema = [
  entidadeLayout:       Esquema.caracter,
  agrupador:            Esquema.caracter,
  idEntidade:           Esquema.caracter,
  nomeEntidade:         Esquema.caracter,
  numeroEmpenho:        Esquema.caracter,
  numeroLiquidacao:     Esquema.caracter,
  numeroPagamento:      Esquema.caracter,
  documentoCredor:      Esquema.caracter,
  cnpjNomeCredor:       Esquema.caracter,
  nomeCredor:           Esquema.caracter,
  numComprovante:       Esquema.caracter,
  dataComprovante:      Esquema.caracter,
  dataLiquidacao:       Esquema.caracter,
  dataLiquidacaoSorted: Esquema.caracter,
  dataPagamento:        Esquema.caracter,
  dataPagamentoSorted:  Esquema.caracter,
  numeroCNO:            Esquema.caracter,
  resumoValorTotal:     Esquema.numero,
  baseInssTotal:        Esquema.numero,
  inssTotal:            Esquema.numero,
  subcontratadaTotal:   Esquema.numero,
  anos15Total:          Esquema.numero,
  anos20Total:          Esquema.numero,
  anos25Total:          Esquema.numero,
  inssAdicTotal:        Esquema.numero,
  inssRuralTotal:       Esquema.numero,
  ratRuralTotal:        Esquema.numero,
  senarRuralTotal:      Esquema.numero,
  baseIrTotal:          Esquema.numero,
  irTotal:              Esquema.numero,
  isentoTotal:          Esquema.numero,
  csllTotal:            Esquema.numero,
  cofinsTotal:          Esquema.numero,
  pisPasepTotal:        Esquema.numero,
  agregadoTotal:        Esquema.numero,
  
  //eventoReinf:         Esquema.caracter,
  indicativoServico:    Esquema.caracter,
  indicativoAquisicao:  Esquema.caracter,
  prestadorServico:     Esquema.caracter,
  produtorRural:        Esquema.caracter,
  status:               Esquema.caracter,
  
  tabelaNaturezas:      Esquema.objeto([
    natureza:           Esquema.caracter,
    receita:            Esquema.caracter,
    valor:              Esquema.numero,
    credores:           Esquema.caracter
    // credores:           Esquema.objeto([
    //   nome:             Esquema.caracter,
    // ]),
  ]),
  
  retencoesPrevidenciarias: Esquema.objeto([
    eventoReinf:            Esquema.caracter,
    codigo:                 Esquema.caracter,
    dataComprovante:        Esquema.caracter,
    valorInss:              Esquema.numero,
    baseInss:               Esquema.numero,
    valorSubContratados:    Esquema.numero,
    valor15Anos:            Esquema.numero,
    valor20Anos:            Esquema.numero,
    valor25Anos:            Esquema.numero,
    inssAdicional:          Esquema.numero,
    inssRural:              Esquema.numero,
    ratRural:               Esquema.numero,
    senarRural:             Esquema.numero,
  ]),
  
  retencoesFontes: Esquema.objeto([
    eventoReinf:                  Esquema.caracter,
    cnpjCredor:                   Esquema.caracter,
    credor:                       Esquema.caracter,
    natureza:                     Esquema.caracter,
    classificacao:                Esquema.caracter,
    isentoOuNaoTributavel:        Esquema.caracter,
    valorBruto:                   Esquema.numero,
    valorImpostoRenda:            Esquema.numero,
    valorImpostoRendaBaseCalculo: Esquema.numero,
    valorRendimentoIsento:        Esquema.numero,
    valorCsll:                    Esquema.numero,
    valorCsllBaseCalculo:         Esquema.numero,
    valorCofins:                  Esquema.numero,
    valorCofinsBaseCalculo:       Esquema.numero,
    valorPisPasep:                Esquema.numero,
    valorPisPasepBaseCalculo:     Esquema.numero,
    valorAgregado:                Esquema.numero,
    valorAgregadoBaseCalculo:     Esquema.numero,
    valorTotalReembolsos:         Esquema.numero,
    valorTotalDeducoes:           Esquema.numero,
    reembolsosFontes: Esquema.objeto([
      descricao:      Esquema.caracter,
      valor:          Esquema.numero,
    ]),
    deducoesFontes:   Esquema.objeto([
      descricao:      Esquema.caracter,
      valor:          Esquema.numero,
    ]),
  ]),
  R4010: Esquema.objeto([
    natureza: Esquema.caracter,
    classificacao: Esquema.caracter,
    cnpjCredor: Esquema.caracter,
    credor: Esquema.caracter,
    valor: Esquema.numero,
    valorIrBase: Esquema.numero,
  ]),
  R4020: Esquema.objeto([
    natureza: Esquema.caracter,
    classificacao: Esquema.caracter,
    cnpjCredor: Esquema.caracter,
    credor: Esquema.caracter,
    valor: Esquema.numero,
    valorIrBase: Esquema.numero
  ]),
  R2010 : Esquema.objeto([
    cnpjCredor: Esquema.caracter,
    credor: Esquema.caracter,
    baseInss: Esquema.numero,
    valorInss: Esquema.numero,
    valorSubContratados: Esquema.numero,
    inssAdicional: Esquema.numero
  ]),
  R2055 : Esquema.objeto([
    cnpjCredor: Esquema.caracter,
    credor: Esquema.caracter,
    inssAdicional: Esquema.numero,
    inssRural: Esquema.numero,
    ratRural: Esquema.numero,
    senarRural: Esquema.numero
  ]),
  gerar4010 : Esquema.caracter,
  gerar4020 : Esquema.caracter,
  gerar2010 : Esquema.caracter,
  gerar2055 : Esquema.caracter
]


//FONTE DE DADOS
fonte = Dados.dinamico.v2.novo(esquema);

fontePagamentosVinculosLiquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
fonteComprovantesLiquidacoes = Dados.contabilidade.v1.comprovantesLiquidacoes;
fonteRetencoesPrevidenciarias = Dados.contabilidade.v1.retencoesPrevidenciariasPrestadorServico;
fonteRetencoesFontesComprovantes = Dados.contabilidade.v1.retencoesFontesComprovantes;
fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
fonteMatriculas = Dados.obras.v1.obras.matriculas;
fonteAnulacaoLiquidacoes = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
fonteDeducoesRetencoesFontes = Dados.contabilidade.v1.deducoesRetencoesFontes;
fonteReembolsosRetencoesFontes = Dados.contabilidade.v1.reembolsosRetencoesFontes;
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
fonteAnulacoesPagamentosEmpenhos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
fonteRetencoes = Dados.contabilidade.v1.retencoes;

//PARÂMETROS
pEntidade           = parametros.pEntidade.valor
pDataIni            = parametros.pDataIni.valor.format('yyyy-MM-dd')
pDataIniNotFormat   = parametros.pDataIni.valor
pDataFim            = parametros.pDataFim.valor.format('yyyy-MM-dd')
pDataFimNotFormat   = parametros.pDataFim.valor
pCredor             = parametros.pCredor.selecionados?.valor
// pAgrupar            = parametros.pAgrupar.selecionado?.valor //? removendo o agrupamento!
pAgrupar = ""
pListarDeducoesReembolso = parametros.pListarDeducoesReembolso.selecionado.valor
pOrdenar            = parametros.pOrdenar.selecionado?.valor
demonstrarResumoEvento = ((parametros.pDemonstrarCredor?.selecionado?.valor == "S") ? true : false)
lNaturezaRendimento = parametros.naturezaRendimentoParams?.valor?.trim() ? parametros.naturezaRendimentoParams.valor.split(/,/).collect{it.trim()}.findAll{it}.toSet() : [].toSet()
resumoPorNatureza = parametros.resumoPorNatureza?.valor

// println parametros.naturezaRendimentoParams.valor.split(/,/).collect{it.trim()}.findAll{it}.toSet()
// println lNaturezaRendimento
// return fonte 
// println "resumoPorNatureza: ${resumoPorNatureza}"
// logEstruturado('dados', 'parametros', [
//   "pEntidade": pEntidade,
//   "pDataIni": pDataIni,
//   "pDataFim": pDataFim,
//   "pDataFimNotFormat": pDataFimNotFormat,
//   "pDataIni": pDataIni,
//   "pDataIniNotFormat": pDataIniNotFormat,
//   "pCredor": pCredor,
//   "pAgrupar": pAgrupar,
//   "pListarDeducoesReembolso": pListarDeducoesReembolso,
//   "pOrdenar": pOrdenar,
//   "demonstrarResumoEvento": demonstrarResumoEvento
// ])


//CAMPOS - definido antes da nova etapa para uso em geraComprovantes
camposComprovantesLiquidacoes = "liquidacao(id, data, entidade(id, nome), numeroCadastro(numero), empenho(numero, credor(id), numeroCadastro(numero), credorReinfEmpenho(indicacaoServico, indicacaoAquisicao), processoAdministrativo(contrato(idObra)))), comprovanteVinculo(comprovante(id, credor(nome, credorReinf(beneficiarioPagamento, produtorRural, prestadorServico), credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))), numero, retencaoPrevidenciariaProdutorRural(valorInss, valorRat, valorSenar), data, classificacao))"
mapAnuladas = [:]

//? nova etapa
EventoEfd = parametros.pEventoEfd.valor.split(",").collect{it.trim()}
EFD = [
  "R2010": "R2010",
  "R2055": "R2055",
  "R2040": "R2040",
  "R4010": "R4010",
  "R4020": "R4020"
]

gerar4010 = EventoEfd.contains(EFD.R4010)
gerar4020 = EventoEfd.contains(EFD.R4020)
gerar2010 = EventoEfd.contains(EFD.R2010)
gerar2055 = EventoEfd.contains(EFD.R2055)
gerar2040 = EventoEfd.contains(EFD.R2040)
gerar4000 = gerar4010 || gerar4020
gerar2000 = gerar2010 || gerar2055 || gerar2040
fatoGeradorR2000 = [].toSet()
fatoGeradorR4000 = [].toSet()

//? R-2010: a partir de 01/09/2026 a data de referência do evento passa a ser a data da liquidação (antes era a data do comprovante).
//? Liquidação anterior ao corte continua usando a data do comprovante. R-2055 e R-2040 não são afetados.
DATA_CORTE_R2010_STR = '2026-09-01'
DATA_CORTE_R2010 = Datas.data(2026, 9, 1)
fatoGeradorR2010 = [].toSet()
chavesFatoR2010 = [].toSet()    // chaves liquidação-comprovante selecionadas pela regra do R-2010
chavesFatoComprovante = [].toSet() // chaves selecionadas pela data do comprovante (regra original)
idsComprovantesR2010 = [].toSet()  //? @CON-145459 - comprovantes efetivamente aceitos no R-2010 (preenchido em getDadosR2010)
chaveLiqComp = { it -> "${it.liquidacao.id}-${it.comprovanteVinculo.comprovante.id}".toString() }

def geraPagamentos = { 
  if(!gerar4000){ return [] } 
  def pagamentoFiltro = "data >= $pDataIni and data <= $pDataFim"
  pagamentoFiltro += (pEntidade ? " and entidade.id = ${pEntidade}" : "")
  pagamentoFiltro += (pCredor ? " and empenho.credor.id in (${pCredor.join(',')})" : "")
  fatoGeradorR4000 += Dados.contabilidade.v1.pagamentosEmpenhos.busca(
    criterio: pagamentoFiltro, 
    campos: "id, data, valorTotalPagamento, numeroCadastro(numero), entidade(id, nome), empenho(id, numeroCadastro(numero), credor(id, nome))")
  .collect{it}
}

INTERVALO_DATAS = Variavel.intervaloDatas ? Variavel.intervaloDatas.toInteger() : (contextoExecucao.idEntidade.toString() in ["32","239"] ? 1 : 10)


def geraComprovantes = {
  if(!gerar2000){ return [] }
  def lComprovantes = []
  def interval = utilitarios.rangeDate(pDataIniNotFormat, pDataFimNotFormat, INTERVALO_DATAS)

  logDetalhado('geraComprovantes_inicio', [
    pDataIni: pDataIni,
    pDataFim: pDataFim,
    pEntidade: pEntidade,
    pCredor: pCredor,
    intervalosDatas: interval.size()
  ])

  for(dt in interval){
    def (dtIni,dtFim) = dt
    def comprovanteFiltro = "data >= $dtIni and data <= $dtFim"
    comprovanteFiltro += (pEntidade ? " and entidade.id = ${pEntidade}" : "")
    comprovanteFiltro += (pCredor ? " and credor.id in (${pCredor.join(',')})" : "")

    def comprovantesEncontrados = Dados.contabilidade.v1.comprovantes.busca(
      criterio: comprovanteFiltro,
      campos: "id"
    ).collect{it.id}

    logDetalhado('geraComprovantes_intervalo', [
      dataInicio: dtIni,
      dataFim: dtFim,
      comprovantesEncontrados: comprovantesEncontrados.size(),
      ids: comprovantesEncontrados
    ])

    lComprovantes += comprovantesEncontrados
  }
  
  lComprovantes.collate(100).each{ ids ->
    def compLiquidacoesBuscadas = Dados.contabilidade.v1.comprovantesLiquidacoes.busca(
      criterio: "comprovanteVinculo.comprovante.id in (${ids.join(',')})",
      campos: camposComprovantesLiquidacoes
    )

    def compLiquidacoesValidas = compLiquidacoesBuscadas.findAll{ !it.comprovanteVinculo.comprovante.classificacao.equals("COMPROVANTE_PRESTACOES") }

    logDetalhado('comprovantesLiquidacoes_lote', [
      idsComprovantes: ids,
      totalEncontrados: compLiquidacoesBuscadas.size(),
      totalValidosAposClassificacao: compLiquidacoesValidas.size(),
      detalhes: compLiquidacoesValidas.collect{
        [
          idComprovante: it.comprovanteVinculo.comprovante.id,
          numeroComprovante: it.comprovanteVinculo.comprovante.numero,
          dataComprovante: it.comprovanteVinculo.comprovante.data.formatar('dd/MM/yyyy'),
          idLiquidacao: it.liquidacao.id,
          numeroLiquidacao: it.liquidacao.numeroCadastro.numero,
          dataLiquidacao: it.liquidacao.data.formatar('dd/MM/yyyy'),
          empenho: it.liquidacao.empenho.numero
        ]
      }
    ])

    fatoGeradorR2000 += compLiquidacoesValidas
  }

  chavesFatoComprovante = fatoGeradorR2000.collect{ chaveLiqComp(it) }.toSet()

  logDetalhado('fatoGeradorR2000_total', [
    totalItens: fatoGeradorR2000.size(),
    totalChaves: chavesFatoComprovante.size()
  ])

  if(gerar2010){
    //? regra antiga (data do comprovante) vale somente para liquidações anteriores ao corte
    fatoGeradorR2010 = fatoGeradorR2000.findAll{ it.liquidacao.data.format('yyyy-MM-dd') < DATA_CORTE_R2010_STR }.toSet()

    logDetalhado('R2010_regra_antiga', [
      dataCorte: DATA_CORTE_R2010_STR,
      descricao: 'Liquidações anteriores ao corte (data do comprovante)',
      totalEncontrados: fatoGeradorR2010.size(),
      detalhes: fatoGeradorR2010.collect{
        [
          idComprovante: it.comprovanteVinculo.comprovante.id,
          dataLiquidacao: it.liquidacao.data.formatar('dd/MM/yyyy')
        ]
      }
    ])

    //? regra nova (data da liquidação) para liquidações a partir do corte, dentro do período informado
    if(pDataFim >= DATA_CORTE_R2010_STR){
      def iniNova = (pDataIni < DATA_CORTE_R2010_STR) ? DATA_CORTE_R2010 : pDataIniNotFormat
      def intervalNova = utilitarios.rangeDate(iniNova, pDataFimNotFormat, INTERVALO_DATAS)

      logDetalhado('R2010_regra_nova_inicio', [
        dataCorte: DATA_CORTE_R2010_STR,
        descricao: 'Liquidações a partir do corte (data da liquidação)',
        periodoInicio: iniNova.formatar('dd/MM/yyyy'),
        periodoFim: pDataFimNotFormat.formatar('dd/MM/yyyy'),
        intervalosDatas: intervalNova.size()
      ])

      for(dtNova in intervalNova){
        def (dtIniNova, dtFimNova) = dtNova
        def liquidacaoFiltro = "liquidacao.data >= $dtIniNova and liquidacao.data <= $dtFimNova"
        liquidacaoFiltro += (pEntidade ? " and liquidacao.entidade.id = ${pEntidade}" : "")
        liquidacaoFiltro += (pCredor ? " and comprovanteVinculo.comprovante.credor.id in (${pCredor.join(',')})" : "")

        def liquidacoesBuscadas = Dados.contabilidade.v1.comprovantesLiquidacoes.busca(
          criterio: liquidacaoFiltro,
          campos: camposComprovantesLiquidacoes
        )

        def liquidacoesValidas = liquidacoesBuscadas.findAll{ !it.comprovanteVinculo.comprovante.classificacao.equals("COMPROVANTE_PRESTACOES") }

        logDetalhado('R2010_regra_nova_intervalo', [
          totalEncontrados: liquidacoesBuscadas.size(),
          totalValidosAposClassificacao: liquidacoesValidas.size()
        ])

        fatoGeradorR2010 += liquidacoesValidas
      }
    }
    chavesFatoR2010 = fatoGeradorR2010.collect{ chaveLiqComp(it) }.toSet()

    logDetalhado('R2010_resultado_final', [
      totalRegaAntiga: fatoGeradorR2010.findAll{ it.liquidacao.data.format('yyyy-MM-dd') < DATA_CORTE_R2010_STR }.size(),
      totalRegaNova: fatoGeradorR2010.findAll{ it.liquidacao.data.format('yyyy-MM-dd') >= DATA_CORTE_R2010_STR }.size(),
      totalGeral: fatoGeradorR2010.size(),
      chavesFatoR2010: chavesFatoR2010.size()
    ])
  }

  //? itens que existem somente por causa do R-2010 só ficam na base se o R-2055/R-2040 também precisarem deles
  if(!gerar2055 && !gerar2040){
    fatoGeradorR2000 = fatoGeradorR2010.toSet()
  }else{
    fatoGeradorR2000 = (fatoGeradorR2000 + fatoGeradorR2010).toSet()
  }

  def idsLiqFat2000 = fatoGeradorR2000.collect{it.liquidacao.id}.unique()
  def idsAnuladas = validaAnulacoesLiquidacoes(idsLiqFat2000, false)
  fatoGeradorR2000 = fatoGeradorR2000.findAll{ !(it.liquidacao.id in idsAnuladas) }.toSet()
}

geraPagamentos()
geraComprovantes()

// Conecta fatoGeradorR4000: pagamentos → liquidações → comprovantesLiquidacoes
listIdsLiquidacoesDeFat4000 = []
if(gerar4000){
  fatoGeradorR4000.collect{it.id}.collate(300).each{ idsPag ->
    listIdsLiquidacoesDeFat4000 += fontePagamentosVinculosLiquidacoes.busca(
      criterio: "pagamento.id in (${idsPag.join(',')})",
      campos: "liquidacao(id)"
    ).collect{it.liquidacao.id}
  }
  listIdsLiquidacoesDeFat4000 = listIdsLiquidacoesDeFat4000.unique()
}
//? fim nova etapa

//pCredor = [3148828]
dataIniForm = parametros.pDataIni.valor
dataFimForm = parametros.pDataFim.valor
exercicio = parametros.pDataFim.valor.ano

//Entidades Divinópolis (DE-13825)
idsEntidadesDivinopolis = [10321, 2310, 10065]

//LISTS
retencoesFontes = []
retencoesPrevidenciarias = []
dadosComprovantesLiquidacoes = []
listIdsPagAnteriores = []

//MAPS
mapAuxPag = [:]
mapDadosPagamentos = [:]
mapPagamentosAnteriores = [:]
mapComprovantesLiquidacao = [:]
mapCompXLiq = [:]
mapAnuladas = [:]
mapRendimentos = [:]

//VARIÁVEIS
listComprovantesEnviadosAnteriormente = []
listIdsComprovantesValidos = [-1]
listIdsLiquidacoesValidas = [-1]
listIdsLiquidacoesAnuladas = [-1]
listIdsComprovantesCredorRetFonte = [-1]
listPagamentosAnulados = []
mapPagamentosAnulados = [:]
mapPagamentosAnuladosAnterior = [:]
resumoValorTotal = 0

lPagamentosAnuladosDescarte = [].toSet()

def pagamentosTotalmenteAnulados = { lPagamentos -> 
  // println "Validando pagamentos totalmente anulados - Pagamentos a validar: ${lPagamentos.size()}"
  // def mPagtoAnula = [:]
  lPagamentos.collate(300).each{ lPagto ->
    fonteAnulacoesPagamentosEmpenhos.busca(
      criterio: "pagamento.id in (${lPagto.join(',')})", 
      campos: "anulacao(data, valor), pagamento(data, valorTotalPagamento, id)"
    ).each{ itAnl ->        
      //? não estamos validando se o pagamento foi totalmente anulado, caso isso seja necessário, essa validação tem que estar aqui!
      lPagamentosAnuladosDescarte << itAnl.pagamento.id
    }
  } 
}

//CRITÉRIOS
filtroComprovantes = "liquidacao.estadoCadastro.estado in ('PRONTO','EM_CONVERSAO')"

filtroPagamentos = "data >= $pDataIni and data <= $pDataFim"
//criterioLiquidacoesPagas = "pagamento.data >= $pDataIni and pagamento.data <= $pDataFim"
criterioLiquidacoesPagas = "pagamento.data <= $pDataFim and pagamento.exercicio.ano = $exercicio"
criterioLiqPagSemData = "pagamento.exercicio.ano = $exercicio"

filtroAnulacoesPagamentosEmpenhos = "anulacao.data <= $pDataFim"

if(pEntidade){
  // filtroComprovantes += " and liquidacao.entidade.id in ($pEntidade)"
  filtroPagamentos += " and entidade.id in ($pEntidade)"
  criterioLiquidacoesPagas += " and entidade.id in ($pEntidade)"
  criterioLiqPagSemData += " and entidade.id in ($pEntidade)"
  filtroAnulacoesPagamentosEmpenhos += " and pagamento.entidade.id in ($pEntidade)"
  entidadeLayout = fonteEntidades.busca(criterio: "id = $pEntidade", campos: "nome").collect{ it.nome }[0]
}else{
  // @ATENCAO: sem pEntidade informado, os filtros não restringem entidade — risco alto de timeout em bases grandes
  entidadeLayout = fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "nome").collect{ it.nome }[0]
}

if(pCredor){
  filtroPagamentos += " and empenho.credor.id in (${pCredor.join(', ')})"
  listIdsComprovantesCredorRetFonte = fonteRetencoesFontesComprovantes.busca(criterio: "retencaoFonte.credor.id in (${pCredor.join(', ')})", campos: "comprovante(id)").collect{it.comprovante.id} ?: [0]
} 

//ORDENAÇÃO
ordenarLiq = "liquidacao.empenho.credor.id asc, liquidacao.empenho.numeroCadastro.numero asc, liquidacao.numeroCadastro.numero asc"
ordenarPag = "empenho.credor.nome asc, numeroCadastro.numero asc"

//CAMPOS
camposComprovantesLiquidacoes = "liquidacao(id, data, entidade(id, nome), numeroCadastro(numero), empenho(numero, credor(id), numeroCadastro(numero), credorReinfEmpenho(indicacaoServico, indicacaoAquisicao), processoAdministrativo(contrato(idObra)))), comprovanteVinculo(comprovante(id, credor(nome, credorReinf(beneficiarioPagamento, produtorRural, prestadorServico), credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))), numero, retencaoPrevidenciariaProdutorRural(valorInss, valorRat, valorSenar), data, classificacao))"

// Alimenta dadosComprovantesLiquidacoes a partir dos fatos geradores (nova etapa)
dadosComprovantesLiquidacoes = fatoGeradorR2000.toList()

listIdsLiquidacoesDeFat4000.collate(300).each{ idsLiq ->
  dadosComprovantesLiquidacoes += fonteComprovantesLiquidacoes.busca(
    criterio: "liquidacao.id in (${idsLiq.join(',')})",
    campos: camposComprovantesLiquidacoes
  ).findAll{ !it.comprovanteVinculo.comprovante.classificacao.equals("COMPROVANTE_PRESTACOES") }
  .collect{it}
}

//? liquidações presentes tanto no fatoGeradorR2000 quanto vinculadas a pagamentos do fatoGeradorR4000 entram duplicadas na lista acima - remove as repetidas antes de processar
dadosComprovantesLiquidacoes = dadosComprovantesLiquidacoes.unique{ [it.liquidacao.id, it.comprovanteVinculo.comprovante.id] }

//? diagnóstico: liquidações com mais de um comprovante nas linhas processadas
comprovantesPorLiquidacao = dadosComprovantesLiquidacoes.groupBy{ it.liquidacao.id }.collectEntries{ idLiq, itens ->
  [(idLiq): itens.comprovanteVinculo.comprovante.id.unique()]
}
logEstruturado('teste', 'liquidacaoComMaisDeUmComprovante', comprovantesPorLiquidacao.findAll{ it.value.size() > 1 })

// Ordenação em memória para otimizar Apdex
dadosComprovantesLiquidacoes = dadosComprovantesLiquidacoes.sort { a, b ->
  (a.liquidacao?.empenho?.credor?.id <=> b.liquidacao?.empenho?.credor?.id) ?:
  (a.liquidacao?.empenho?.numeroCadastro?.numero <=> b.liquidacao?.empenho?.numeroCadastro?.numero) ?:
  (a.liquidacao?.numeroCadastro?.numero <=> b.liquidacao?.numeroCadastro?.numero)
}

//Montagem do Mapa Auxiliar com De X Para do Comprovante x Liquidação
mapCompXLiq = dadosComprovantesLiquidacoes.groupBy{it.liquidacao.id}.collectEntries{chave, valor ->
  [
    (chave): valor.comprovanteVinculo.comprovante.id
  ]
}

listIdsLiquidacoes = dadosComprovantesLiquidacoes.collect{ it.liquidacao.id }.unique().flatten()

// --------------------------------------------------- CHAMADAS FUNÇÕES --------------------------------------------------- //


mapMatriculasPorObra = [:]
idsObras = dadosComprovantesLiquidacoes.collect{it.liquidacao.empenho.processoAdministrativo.contrato.idObra}.findAll{it}.unique()
if(idsObras){
  idsObras.collate(300).each{ idsO ->
    fonteMatriculas.busca(criterio: "obra.id in (${idsO.join(', ')})", campos: "obra(id), matriculaCei(numeroMatricula)").each{ itemMat ->
      mapMatriculasPorObra[itemMat.obra.id] = itemMat.matriculaCei.numeroMatricula?.toString() ?: ''
    }
  }
}

getDadosPagamentos(listIdsLiquidacoes) //Rotina de alimentação dos dados dos pagamentos em mapa auxiliar

listIdsLiquidacoesPagasAnteriores = listIdsLiquidacoesPagasAnteriores.findAll{it.key in listIdsPagAnteriores}

//! listIdsComprovantesPagamentos: restringe apenas o evento R-4010/R-4020 (fato gerador = pagamento).
//! Não deve filtrar dadosComprovantesLiquidacoes (base compartilhada com R2010/R2055, cujo fato gerador é a liquidação/comprovante).
listIdsComprovantesPagamentos = []
if(gerar4000){
  listIdsComprovantesPagamentos = mapDadosPagamentos.collect{it.key.idComprovante}
}

//imprimir '//-------- Iniciou consulta de dados - Alimenta R2010, R2055, R4010 e R4020 --------//'
getMapDados(dadosComprovantesLiquidacoes) //Rotina de alimentação dos dados no mapa principal

//imprimir '//-------- Alimenta dados evento R-2040 --------//'
if(gerar2040){
  getDadosR2040() //Função isolada do evento R-2040, uma vez que a obtenção de dados é isolada diretamente no pagamento, sem envolver comprovantes
}

listIdsComprovantesGeral = mapComprovantesLiquidacao.keySet().idComprovante

//imprimir '//-------- Alimenta Retenções Previdenciárias --------//'
if(gerar2010){
  //! @CON-145459 - as retenções previdenciárias (R-2010) só podem ser buscadas para os comprovantes aceitos pela regra
  //! do R-2010. Antes era usado listIdsComprovantesGeral (todo o mapa), e comprovantes que entraram apenas pelo
  //! R-4010/R-4020 (fato gerador = pagamento no período) recebiam o INSS como R-2010, inflando o totalizador quando
  //! mais de um evento era selecionado. Ex.: comprovante 513 (emissão 05/05/2026), liquidação 2604, credor INPAV.
  getRetencoesPrevidenciarias(idsComprovantesR2010.toList()) //Rotina de alimentação dos dados de Retenções Previdenciárias
}

//imprimir '//-------- Alimenta Retenções na Fonte --------//'
//! @CON-142151 - getRetencoesFonte só é relevante para os eventos R-4010/R-4020 (retencoesFontes só é
//! consumido quando gerar4000 = true, ver getTotalizarEventos e o descarte em mapComprovantesLiquidacaoRelatorio).
//! Sem esse guard, a função rodava sempre, incluindo as buscas de deduções/reembolsos (pListarDeducoesReembolso
//! = "S"), mesmo quando só R-2010/R-2055/R-2040 estavam selecionados - causando timeout desnecessário nessa fonte.
if(gerar4000){
  getRetencoesFonte(listIdsComprovantesGeral) //Rotina de alimentação dos dados de Retenções na Fonte
}

// -------------------------------------------------- FUNÇÕES PRINCIPAIS -------------------------------------------------- //

def getMapDados(dadosComprovantesLiquidacoes){

  dadosComprovantesLiquidacoes.each{ itemComprovantesLiquidacoes ->

    switch(itemComprovantesLiquidacoes?.liquidacao?.empenho?.credorReinfEmpenho?.indicacaoServico?.value?:'NA'){
      case 'NOC': indicativoServico = 0;break;
      case 'OCT': indicativoServico = 1;break;
      case 'OCP': indicativoServico = 2;break;
      default: indicativoServico = 3;break;
    }
    
    switch(itemComprovantesLiquidacoes?.liquidacao?.empenho?.credorReinfEmpenho?.indicacaoAquisicao?:"NA"){
      case 'PF_SE': indicativoAquisicao = 1;break;
      case 'PF_SE_PAA': indicativoAquisicao = 2;break;
      case 'PJ_PAA': indicativoAquisicao = 3;break;
      case 'PF_SE_PI': indicativoAquisicao = 4;break;
      case 'PF_SE_PAA_PI': indicativoAquisicao = 5;break;
      case 'PJ_PAA_PI': indicativoAquisicao = 6;break;
      case 'PF_SE_EX': indicativoAquisicao = 7;break;
      default: indicativoAquisicao = 0;break;
    }
    chave = [idComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.id]
    
    objDados = [
      entidadeLayout: entidadeLayout,
      agrupador: pAgrupar,
      numeroEmpenho: itemComprovantesLiquidacoes.liquidacao.empenho.numero,
      numeroLiquidacao: itemComprovantesLiquidacoes.liquidacao.numeroCadastro.numero.toString(),
      idLiquidacao: itemComprovantesLiquidacoes.liquidacao.id,
      idComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.id,
      numComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.numero,
      dataComprovante: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.data.formatar('dd/MM/yyyy'),
      dataLiquidacao: itemComprovantesLiquidacoes.liquidacao.data.formatar('dd/MM/yyyy'),
      idEntidade: itemComprovantesLiquidacoes.liquidacao.entidade.id.toString(),
      nomeEntidade: itemComprovantesLiquidacoes.liquidacao.entidade.nome,
      prestadorServico: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.credorReinf.prestadorServico,
      produtorRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.credorReinf.produtorRural,
      beneficiarioPagamento: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.credorReinf.beneficiarioPagamento,
      cnpjNomeCredor: formataCpfCnpj(itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.credorJuridica.pessoaJuridica.cnpj ?: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.credorFisica.pessoaFisica.cpf),
      nomeCredor: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.nome,
      nomeCredorSorted: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.nome.minusculo,
      documentoCredor: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.credorJuridica.pessoaJuridica.cnpj ?: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.credor.credorFisica.pessoaFisica.cpf,
      idObra: itemComprovantesLiquidacoes.liquidacao.empenho.processoAdministrativo.contrato.idObra,
      numeroPagamento: mapDadosPagamentos[chave]?.numeroPagamento?.toString() ?: '',
      dataPagamento: mapDadosPagamentos[chave]?.dataPagamento ?: '',
      dataPagamentoSorted: mapDadosPagamentos[chave]?.dataPagamentoSorted,
      inssRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorInss,
      ratRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorRat,
      senarRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorSenar,
      codServico: '',
      baseinssServico: 0, 
      inssServico: 0, 
      numeroCNO: '',
      inssAdicional: 0,
      indicativoServico: indicativoServico,
      indicativoAquisicao: indicativoAquisicao,
      retencoesFontes: [],
      retencoesPrevidenciarias: [].toSet(),
      tabelaNaturezas: [],
      resumoValorTotal: 0,
    ]

    chaveItem = chaveLiqComp(itemComprovantesLiquidacoes)

    //? R-2010 só recebe itens selecionados pela regra própria (data da liquidação a partir de 01/09/2026)
    if(gerar2010 && objDados.indicativoServico < 3 && chaveItem in chavesFatoR2010){
      // logEstruturado('registros', 'gerar2010', objDados)
      getDadosR2010(objDados)
    }
    
    //? itens trazidos apenas pela regra do R-2010 não devem alimentar o R-2055
    itemSomenteR2010 = (chaveItem in chavesFatoR2010) && !(chaveItem in chavesFatoComprovante) && !(objDados.idLiquidacao in listIdsLiquidacoesDeFat4000)
    if(gerar2055 && objDados.indicativoAquisicao > 0 && !itemSomenteR2010){
      getDadosR2055(objDados)
    }
    
    if(gerar4000){
      if(objDados.beneficiarioPagamento){ 
        getDadosR4010R4020(objDados)
      }
    }
  }
}

//GET DADOS EVENTOS
def getDadosR4010R4020(objDados){ //R-4010 R-4020

  if(gerar4000 && !(objDados.idComprovante in listIdsComprovantesPagamentos)){
    // Comprovante sem pagamento localizado dentro do período pDataIni-pDataFim - não deve compor R-4010/R-4020
    return
  }

  //imprimir "listIdsPagAnteriores: " + listIdsPagAnteriores
  if(objDados.idLiquidacao in listIdsLiquidacoesPagasAnteriores.values()){
    // println "Descartando comprovante ${objDados.idComprovante} - Liquidação ${objDados.idLiquidacao} vinculada a pagamento já enviado anteriormente"
    listComprovantesEnviadosAnteriormente << objDados.idComprovante
    return
  }
  
  if(objDados.idComprovante in listComprovantesEnviadosAnteriormente){
    // println "Comprovante ${objDados.idComprovante} já enviado anteriormente - Evento R-4010/R-4020"
    return
  }
  
  
  chave = [idComprovante: objDados.idComprovante]
  
  if(!mapComprovantesLiquidacao[chave]){
    // println "Comprovante ${objDados.idComprovante} adicionado ao mapa de comprovantes de liquidação - Evento R-4010/R-4020"
    mapComprovantesLiquidacao[chave] = [
      entidadeLayout: objDados.entidadeLayout,
      agrupador: objDados.agrupador,
      idEntidade: objDados.idEntidade,
      nomeEntidade: objDados.nomeEntidade, 
      numeroEmpenho: objDados.numeroEmpenho, 
      numeroLiquidacao: objDados.numeroLiquidacao.toString(), 
      numeroPagamento: objDados.numeroPagamento, 
      documentoCredor: objDados.documentoCredor,
      cnpjNomeCredor: formataCpfCnpj(objDados.cnpjNomeCredor),
      nomeCredor: objDados.nomeCredor, 
      nomeCredorSorted: objDados.nomeCredorSorted,
      numComprovante: objDados.numComprovante, 
      dataComprovante: objDados.dataComprovante,
      dataLiquidacao: objDados.dataLiquidacao,
      dataPagamento: objDados.dataPagamento,
      dataPagamentoSorted: objDados.dataPagamentoSorted,
      numeroCNO: objDados.numeroCNO,
      indicativoServico: objDados.indicativoServico, 
      indicativoAquisicao: objDados.indicativoAquisicao,
      prestadorServico: objDados.prestadorServico, 
      produtorRural: objDados.produtorRural, 
      idObra: objDados.idObra,  
      resumoValorTotal: objDados.resumoValorTotal,
      tabelaNaturezas: objDados.tabelaNaturezas,
      retencoesFontes: objDados.retencoesFontes,
      retencoesPrevidenciarias: objDados.retencoesPrevidenciarias.toSet(),
    ]
  }else{
    if(mapComprovantesLiquidacao[chave].numeroEmpenho != objDados.numeroEmpenho && mapComprovantesLiquidacao[chave].numeroLiquidacao.toString() != objDados.numeroLiquidacao.toString()){
      
      mapComprovantesLiquidacao[chave]['numeroEmpenho'] += ', ' + objDados.numeroEmpenho
      mapComprovantesLiquidacao[chave]['numeroLiquidacao'] += ', ' + objDados.numeroLiquidacao.toString()
      mapComprovantesLiquidacao[chave]['indicativoServico'] += ', ' + objDados.indicativoServico
      mapComprovantesLiquidacao[chave]['indicativoAquisicao'] += ', ' + objDados.indicativoAquisicao
    }
    // println "Comprovante ${objDados.idComprovante} já existente no mapa de comprovantes de liquidação - Não houve alteração dos campos número empenho, número liquidação, indicativo serviço e indicativo aquisição - Evento R-4010/R-4020"
  }
} //FIM R-4010 R-4020


def getDadosR2055(objDados){ //R-2055

  if(objDados.idLiquidacao in listIdsLiquidacoesPagasAnteriores.values()){
    // println "Descartando comprovante ${objDados.idComprovante} - Liquidação ${objDados.idLiquidacao} vinculada a pagamento já enviado anteriormente"
    listComprovantesEnviadosAnteriormente << objDados.idComprovante
    return
  }
  
  if(objDados.idComprovante in listComprovantesEnviadosAnteriormente){
    // println "Comprovante ${objDados.idComprovante} já enviado anteriormente - Evento R-2055"
    return
  }
  
  chave = [idComprovante: objDados.idComprovante]
  
  if(!mapComprovantesLiquidacao[chave]){
    // println "Comprovante ${objDados.idComprovante} adicionado ao mapa de comprovantes de liquidação - Evento R-2055"
    mapComprovantesLiquidacao[chave] = [
      entidadeLayout: objDados.entidadeLayout,
      agrupador: objDados.agrupador,
      idEntidade: objDados.idEntidade, 
      nomeEntidade: objDados.nomeEntidade, 
      numeroEmpenho: objDados.numeroEmpenho, 
      numeroLiquidacao: objDados.numeroLiquidacao.toString(), 
      numeroPagamento: objDados.numeroPagamento, 
      documentoCredor: objDados.documentoCredor,
      cnpjNomeCredor: formataCpfCnpj(objDados.cnpjNomeCredor),
      nomeCredor: objDados.nomeCredor, 
      nomeCredorSorted: objDados.nomeCredorSorted,
      numComprovante: objDados.numComprovante, 
      dataComprovante: objDados.dataComprovante,
      dataLiquidacao: objDados.dataLiquidacao,
      dataPagamento: objDados.dataPagamento,
      dataPagamentoSorted: objDados.dataPagamentoSorted,
      numeroCNO: objDados.numeroCNO,
      indicativoServico: objDados.indicativoServico, 
      indicativoAquisicao: objDados.indicativoAquisicao,
      prestadorServico: objDados.prestadorServico, 
      produtorRural: objDados.produtorRural, 
      idObra: objDados.idObra,
      resumoValorTotal: objDados.resumoValorTotal,
      tabelaNaturezas: objDados.tabelaNaturezas,
      retencoesFontes: objDados.retencoesFontes,
      retencoesPrevidenciarias: [],
    ]
  }else{
    if(mapComprovantesLiquidacao[chave].numeroEmpenho != objDados.numeroEmpenho && mapComprovantesLiquidacao[chave].numeroLiquidacao.toString() != objDados.numeroLiquidacao.toString()){

      mapComprovantesLiquidacao[chave]['numeroEmpenho'] += ', ' + objDados.numeroEmpenho
      mapComprovantesLiquidacao[chave]['numeroLiquidacao'] += ', ' + objDados.numeroLiquidacao.toString()
      mapComprovantesLiquidacao[chave]['indicativoServico'] += ', ' + objDados.indicativoServico
      mapComprovantesLiquidacao[chave]['indicativoAquisicao'] += ', ' + objDados.indicativoAquisicao
    }
  }

  //? a mesma liquidação/empenho do comprovante gera uma linha por item, mas a retenção R-2055 é do comprovante: adiciona uma única vez
  if(!mapComprovantesLiquidacao[chave]['retencoesPrevidenciarias'].any{ it.eventoReinf == 'R-2055' }){
    mapComprovantesLiquidacao[chave]['retencoesPrevidenciarias'] << [
      eventoReinf: 'R-2055',
      codigo: '',
      dataComprovante: objDados.dataComprovante,
      valorInss: 0,
      baseInss: 0,
      valorSubContratados: 0,
      valor15Anos: 0,
      valor20Anos: 0,
      valor25Anos: 0,
      inssAdicional: 0,
      inssRural: objDados.inssRural,
      ratRural: objDados.ratRural,
      senarRural: objDados.senarRural,
    ]
  }
} //FIM R-2055


def getDadosR2010(objDados){ //R-2010

  if(objDados.idLiquidacao in listIdsLiquidacoesPagasAnteriores.values()){
    listComprovantesEnviadosAnteriormente << objDados.idComprovante
    return
  }
  
  if(objDados.idComprovante in listComprovantesEnviadosAnteriormente){
    return
  }
    
  chave = [idComprovante: objDados.idComprovante]
  numeroCNO = ''
    
  if(objDados.idObra){
    numeroCNO = mapMatriculasPorObra[objDados.idObra] ?: ''
  }
  
  if(!mapComprovantesLiquidacao[chave]){
    //? Para R-2010: se dataLiquidacao >= 01/09/2026, usar dataLiquidacao como dataComprovante (fato gerador)
    dataComprovanteR2010 = objDados.dataComprovante
    if(objDados.dataLiquidacao >= '01/09/2026'){
      dataComprovanteR2010 = objDados.dataLiquidacao
    }

    mapComprovantesLiquidacao[chave] = [
      entidadeLayout: objDados.entidadeLayout,
      agrupador: objDados.agrupador,
      idEntidade: objDados.idEntidade,
      nomeEntidade: objDados.nomeEntidade,
      numeroEmpenho: objDados.numeroEmpenho,
      numeroLiquidacao: objDados.numeroLiquidacao.toString(),
      numeroPagamento: objDados.numeroPagamento,
      documentoCredor: objDados.documentoCredor,
      cnpjNomeCredor: formataCpfCnpj(objDados.cnpjNomeCredor),
      nomeCredor: objDados.nomeCredor,
      nomeCredorSorted: objDados.nomeCredorSorted,
      numComprovante: objDados.numComprovante,
      dataComprovante: dataComprovanteR2010,
      dataLiquidacao: objDados.dataLiquidacao,
      dataPagamento: objDados.dataPagamento,
      dataPagamentoSorted: objDados.dataPagamentoSorted,
      numeroCNO: numeroCNO,
      indicativoServico: objDados.indicativoServico,
      indicativoAquisicao: objDados.indicativoAquisicao,
      prestadorServico: objDados.prestadorServico,
      produtorRural: objDados.produtorRural,
      idObra: objDados.idObra,
      retencoesFontes: objDados.retencoesFontes,
      retencoesPrevidenciarias: objDados.retencoesPrevidenciarias,
      tabelaNaturezas: objDados.tabelaNaturezas,
      resumoValorTotal: objDados.resumoValorTotal
    ]
  }else{
    if(mapComprovantesLiquidacao[chave].numeroEmpenho != objDados.numeroEmpenho && mapComprovantesLiquidacao[chave].numeroLiquidacao.toString() != objDados.numeroLiquidacao.toString()){
      mapComprovantesLiquidacao[chave]['numeroEmpenho'] += ', ' + objDados.numeroEmpenho
      mapComprovantesLiquidacao[chave]['numeroLiquidacao'] += ', ' + objDados.numeroLiquidacao.toString()
      mapComprovantesLiquidacao[chave]['indicativoServico'] += ', ' + objDados.indicativoServico
      mapComprovantesLiquidacao[chave]['indicativoAquisicao'] += ', ' + objDados.indicativoAquisicao
    }
  }

  //? @CON-145459 - registra o comprovante como aceito pela regra do R-2010 (fato gerador = liquidação/comprovante)
  idsComprovantesR2010 << objDados.idComprovante
} //FIM R-2010

def getDadosR2040(){ //R-2040 - TRANSFERENCIAS ENTIDADES DESPORTIVAS 
  
  dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(criterio: filtroPagamentos, campos: "id, baixa(numeroDocumento), empenho(entidade(id, nome), credor(nome, credorFisica(pessoaFisica(cpf)),credorJuridica(pessoaJuridica(cnpj))), marcadores, numero), data, numeroCadastro(numero)").each{ itemPagamentosEmpenhos ->
    if(itemPagamentosEmpenhos.empenho.marcadores.expressao(~/Repasse Associação Desportiva – Patrocínio|Repasse Associação Desportiva – Licenciamento de marcas e símbolos|Repasse Associação Desportiva – Publicidade|Repasse Associação Desportiva – Propaganda|Repasse Associação Desportiva – Transmissão de espetáculos/).encontrouPadrao()){
      if(itemPagamentosEmpenhos.empenho.credor.credorFisica.pessoaFisica.cpf){
        documentoCredor = itemPagamentosEmpenhos.empenho.credor.credorFisica.pessoaFisica.cpf
      }else{
        documentoCredor = itemPagamentosEmpenhos.empenho.credor.credorJuridica.pessoaJuridica.cnpj
      }
      chave = itemPagamentosEmpenhos.id 
      mapComprovantesLiquidacao[chave] = [
        entidadeLayout: entidadeLayout,
        agrupador: pAgrupar,
        idEntidade: itemPagamentosEmpenhos.empenho.entidade.id.toString(),
        nomeEntidade: itemPagamentosEmpenhos.empenho.entidade.nome,
        numeroEmpenho: itemPagamentosEmpenhos.empenho.numero,
        numeroLiquidacao: ('').toString(),
        numeroPagamento: itemPagamentosEmpenhos.numeroCadastro.numero.toString(),
        documentoCredor: documentoCredor, 
        cnpjNomeCredor: formataCpfCnpj(itemPagamentosEmpenhos.empenho.credor.credorJuridica.pessoaJuridica.cnpj ?: itemPagamentosEmpenhos.empenho.credor.credorFisica.pessoaFisica.cpf),
        nomeCredor: itemPagamentosEmpenhos.empenho.credor.nome, 
        nomeCredorSorted: itemPagamentosEmpenhos.empenho.credor.nome.minusculo,
        numComprovante: itemPagamentosEmpenhos.baixa.numeroDocumento, 
        dataComprovante: '',
        dataLiquidacao: '',
        dataLiquidacaoSorted: '',
        dataPagamento: itemPagamentosEmpenhos.data.formatar('dd/MM/yyyy'),
        dataPagamentoSorted: itemPagamentosEmpenhos.data,
        eventoReinf: 'R-2040', 
        numeroCNO: '',
        indicativoServico: '', 
        indicativoAquisicao: '', 
        prestadorServico: false, 
        produtorRural: false, 
        idObra: idObra,  
        retencoesFontes: [],
        retencoesPrevidenciarias: [],
      ]
    }
  }
} //FIM R-2040

def getRetencoesPrevidenciarias(idComp){
  if(!gerar2010){
    return
  }
  
  idComp.collate(300).each{ idComprovante ->
    
    retencoesPrevidenciarias = fonteRetencoesPrevidenciarias.busca(criterio: "comprovante.id in (${idComprovante.join(', ')})", campos: "retencaoPrevidenciariaPrestadorServico(codigoServico, valorInss, baseCalculoInss, valorRetSubContratados, valorServico15Anos, valorServico20Anos, valorServico25Anos), comprovante(id,data)").each { itemRetencoesPrevidenciarias ->
      numeroCNO = '' 
      inssAdic = 0
      idComp = itemRetencoesPrevidenciarias.comprovante.id
      chave = [idComprovante: idComp]
      inssAdic = (((itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorServico15Anos * 4) /100) + ((itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorServico20Anos * 3) /100) + ((itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorServico25Anos * 2) /100))
      inssAdicFormat = Math.round(inssAdic * 100) / 100
      mapComprovantesLiquidacao[chave]['retencoesPrevidenciarias'] << [
        eventoReinf: 'R-2010', 
        codigo: itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.codigoServico?.description.esquerda(9),
        dataComprovante: itemRetencoesPrevidenciarias.comprovante.data.formatar('dd/MM/yyyy'),
        valorInss: itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorInss,
        baseInss: itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.baseCalculoInss,
        valorSubContratados: itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorRetSubContratados,
        valor15Anos: itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorServico15Anos,
        valor20Anos: itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorServico20Anos,
        valor25Anos: itemRetencoesPrevidenciarias.retencaoPrevidenciariaPrestadorServico.valorServico25Anos,
        inssAdicional: inssAdicFormat,
        inssRural: 0,
        ratRural: 0,
        senarRural: 0,
      ]
    } 
  }
}//FIM FUNÇÃO RETENCOES PREVIDENCIARIAS


def getRetencoesFonte(idComp){
  
  
  todosItensRetFonte = []
  idComp.collate(300).each{ idComprovante ->
    
    criterioRetencoesFonte = "comprovante.id in (${idComprovante.join(', ')})"
    
    if(pCredor){
      criterioRetencoesFonte += " and retencaoFonte.credor.id in (${pCredor.join(', ')})"
    }
    
    todosItensRetFonte += fonteRetencoesFontesComprovantes.busca(
      criterio: criterioRetencoesFonte, 
      campos: "comprovante(numero, id), retencaoFonte(credor(credorFisica(id, pessoaFisica(cpf)), credorReinf(id), credorJuridica(pessoaJuridica(cnpj)), nome), naturezaRendimento, origemNaturezaRendimento, origemRendimentoIsento, valorBruto, valorImpostoRenda, valorImpostoRendaBaseCalculo, valorRendimentoIsento, valorCsll, valorCsllBaseCalculo, valorCofins, valorCofinsBaseCalculo, valorPisPasep, valorPisPasepBaseCalculo, valorAgregado, valorAgregadoBaseCalculo)")
    .collect{it}
  }
  
  qtdRetFonteLidas = todosItensRetFonte.size()
  qtdRetFonteProcessadas = 0
  qtdRetFonteDescartadasEvento = 0
  qtdRetFonteDescartadasSemComprovante = 0
  qtdRetFontePorEventoLido = [R4010: 0, R4020: 0]
  qtdRetFontePorEventoDescartado = [R4010: 0, R4020: 0]
  
  mapDeducoesPorCompCredor = [:]
  mapReembolsosPorCompCredor = [:]
  
  if(pListarDeducoesReembolso.equals("S")){
    idsCompPF = todosItensRetFonte.findAll{it.retencaoFonte.credor.credorFisica.id}.collect{it.comprovante.id}.unique()
    
    if(idsCompPF){
      idsCompPF.collate(300).each{ idsC ->
        
        fonteDeducoesRetencoesFontes.busca(
          criterio: "retencaoFonteComprovante.comprovante.id in (${idsC.join(', ')})",
          campos: "retencaoFonteComprovante(comprovante(id)), deducao(credorReinf(id), valor, deducaoReinf(descricao, tipoDeducao, relacaoDependencia, nomePlano))"
        ).each{ itemDed ->
          chaveDD = [idComp: itemDed.retencaoFonteComprovante.comprovante.id, idCredor: itemDed.deducao.credorReinf.id]
          if(!mapDeducoesPorCompCredor[chaveDD]){ mapDeducoesPorCompCredor[chaveDD] = [] }
          mapDeducoesPorCompCredor[chaveDD] << itemDed
        }
        
        fonteReembolsosRetencoesFontes.busca(
          criterio: "retencaoFonteComprovante.comprovante.id in (${idsC.join(', ')})",
          campos: "retencaoFonteComprovante(comprovante(id)), reembolso(credorReinf(id), valor, deducaoReinf(descricao, tipoDeducao, relacaoDependencia, nomePlano))"
        ).each{ itemReem ->
          chaveRR = [idComp: itemReem.retencaoFonteComprovante.comprovante.id, idCredor: itemReem.reembolso.credorReinf.id]
          if(!mapReembolsosPorCompCredor[chaveRR]){ mapReembolsosPorCompCredor[chaveRR] = [] }
          mapReembolsosPorCompCredor[chaveRR] << itemReem
        }
      }
    }
  }
  
  // Fase 3: processar cada item de retenção na fonte usando os mapas pré-carregados
  for(itemRetencoesFontesComprovantes in todosItensRetFonte){
    def envtEFD = itemRetencoesFontesComprovantes.retencaoFonte.credor.credorFisica.id ? 'R4010' : 'R4020';
    deveConsiderarEvento = EventoEfd.contains(envtEFD)
    qtdRetFontePorEventoLido[envtEFD] = (qtdRetFontePorEventoLido[envtEFD] ?: 0) + 1

    if(!deveConsiderarEvento){ //? somente considera o evento se ele foi realmente selecionado em pEventoEfd
      qtdRetFonteDescartadasEvento += 1
      qtdRetFontePorEventoDescartado[envtEFD] = (qtdRetFontePorEventoDescartado[envtEFD] ?: 0) + 1
      continue
    }
    
    //   println "Registro Retenção na Fonte: ${JSON.escrever(itemRetencoesFontesComprovantes)}"
    deducoesFontes = []
    reembolsosFontes = []
    valorTotalDeducoes = 0
    valorTotalReembolsos = 0
    idComp = itemRetencoesFontesComprovantes.comprovante.id

    //! CON-142882: retenção R-4010/R-4020 só é válida se o comprovante tiver pagamento no período pDataIni-pDataFim.
    //! O comprovante pode já existir no mapa via R-2010/R-2055 (fato gerador = liquidação, não o pagamento) - isso
    //! não autoriza anexar a retenção na fonte aqui. Mesma regra usada em getDadosR4010R4020 (linha ~531).
    if(!(idComp in listIdsComprovantesPagamentos)){
      qtdRetFonteDescartadasEvento += 1
      qtdRetFontePorEventoDescartado[envtEFD] = (qtdRetFontePorEventoDescartado[envtEFD] ?: 0) + 1
      continue
    }

    idCredor = itemRetencoesFontesComprovantes.retencaoFonte.credor.credorReinf.id

    chave = [
      idComprovante: idComp,
    ]

    if(!mapComprovantesLiquidacao[chave]){
      qtdRetFonteDescartadasSemComprovante += 1
      continue
    }

    qtdRetFonteProcessadas += 1
    
    if(pListarDeducoesReembolso.equals("S") && itemRetencoesFontesComprovantes.retencaoFonte.credor.credorFisica.id){
      chaveDD = [idComp: idComp, idCredor: idCredor]
      
      mapDeducoesPorCompCredor[chaveDD]?.each{ itemDed ->
        valorTotalDeducoes += itemDed.deducao.valor
        deducoesFontes << [
          descricao: itemDed.deducao.deducaoReinf.descricao + " (" + getInfoDeducao(itemDed.deducao.deducaoReinf.tipoDeducao, itemDed.deducao.deducaoReinf.relacaoDependencia, itemDed.deducao.deducaoReinf.nomePlano) + ")",
          valor: itemDed.deducao.valor,
        ]
      }
      
      mapReembolsosPorCompCredor[chaveDD]?.each{ itemReem ->
        valorTotalReembolsos += itemReem.reembolso.valor
        reembolsosFontes << [
          descricao: itemReem.reembolso.deducaoReinf.descricao + " (" + getInfoDeducao(itemReem.reembolso.deducaoReinf.tipoDeducao, itemReem.reembolso.deducaoReinf.relacaoDependencia, itemReem.reembolso.deducaoReinf.nomePlano) + ")",
          valor: itemReem.reembolso.valor,
        ]
      }
    }
    // api, etapa, payload
    // logEstruturado('fonte', 'retencaoFonte', [envtEFD: envtEFD, idComprovante: idComp, natureza: getValor(itemRetencoesFontesComprovantes?.retencaoFonte?.naturezaRendimento?:null)])
    mapComprovantesLiquidacao[chave]['retencoesFontes'] << [
      eventoReinf: itemRetencoesFontesComprovantes.retencaoFonte.credor.credorFisica.id ? 'R-4010' : 'R-4020',
      cnpjCredor: formataCpfCnpj(itemRetencoesFontesComprovantes.retencaoFonte.credor.credorJuridica.pessoaJuridica.cnpj ?: itemRetencoesFontesComprovantes.retencaoFonte.credor.credorFisica.pessoaFisica.cpf),
      credor: itemRetencoesFontesComprovantes.retencaoFonte.credor.nome,
      natureza: getValor(itemRetencoesFontesComprovantes?.retencaoFonte?.naturezaRendimento?:null),
      classificacao: getDescricao(itemRetencoesFontesComprovantes?.retencaoFonte?.origemNaturezaRendimento?:"",'origemNaturezaRendimento'),
      isentoOuNaoTributavel: getValor(itemRetencoesFontesComprovantes.retencaoFonte.origemRendimentoIsento),
      valorBruto: itemRetencoesFontesComprovantes.retencaoFonte.valorBruto,
      valorImpostoRenda: itemRetencoesFontesComprovantes.retencaoFonte.valorImpostoRenda,
      valorImpostoRendaBaseCalculo: itemRetencoesFontesComprovantes.retencaoFonte.valorImpostoRendaBaseCalculo,
      valorRendimentoIsento: itemRetencoesFontesComprovantes.retencaoFonte.valorRendimentoIsento,
      valorCsll: itemRetencoesFontesComprovantes.retencaoFonte.valorCsll,
      valorCsllBaseCalculo: itemRetencoesFontesComprovantes.retencaoFonte.valorCsllBaseCalculo,
      valorCofins: itemRetencoesFontesComprovantes.retencaoFonte.valorCofins,
      valorCofinsBaseCalculo: itemRetencoesFontesComprovantes.retencaoFonte.valorCofinsBaseCalculo,
      valorPisPasep: itemRetencoesFontesComprovantes.retencaoFonte.valorPisPasep,
      valorPisPasepBaseCalculo: itemRetencoesFontesComprovantes.retencaoFonte.valorPisPasepBaseCalculo,
      valorAgregado: itemRetencoesFontesComprovantes.retencaoFonte.valorAgregado,
      valorAgregadoBaseCalculo: itemRetencoesFontesComprovantes.retencaoFonte.valorAgregadoBaseCalculo,
      valorTotalReembolsos: valorTotalReembolsos,
      valorTotalDeducoes: valorTotalDeducoes,
      reembolsosFontes: reembolsosFontes,
      deducoesFontes: deducoesFontes
    ]
    
    //MAP TABELA NATUREZAS DE RENDIMENTO
    
    chaveNatureza = [
      idComprovante: idComp
    ]
    
    if(!mapRendimentos[chaveNatureza]){
      mapRendimentos[chaveNatureza] = [[
        natureza: getValor(itemRetencoesFontesComprovantes.retencaoFonte.naturezaRendimento),
        tipo: itemRetencoesFontesComprovantes.retencaoFonte.credor.credorFisica.id ? 'PF' : 'PJ',
        receita: getReceita(getValor(itemRetencoesFontesComprovantes.retencaoFonte.naturezaRendimento), itemRetencoesFontesComprovantes.retencaoFonte.credor.credorFisica.id, getValor(itemRetencoesFontesComprovantes.retencaoFonte.origemNaturezaRendimento)),
        valor: itemRetencoesFontesComprovantes.retencaoFonte.valorImpostoRenda
      ]]
    }else{
      mapRendimentos[chaveNatureza] << [
        natureza: getValor(itemRetencoesFontesComprovantes.retencaoFonte.naturezaRendimento),
        tipo: itemRetencoesFontesComprovantes.retencaoFonte.credor.credorFisica.id ? 'PF' : 'PJ',
        receita: getReceita(getValor(itemRetencoesFontesComprovantes.retencaoFonte.naturezaRendimento), itemRetencoesFontesComprovantes.retencaoFonte.credor.credorFisica.id, getValor(itemRetencoesFontesComprovantes.retencaoFonte.origemNaturezaRendimento)),
        valor: itemRetencoesFontesComprovantes.retencaoFonte.valorImpostoRenda
      ]
    }
  }
  
  totalItensMapRendimentos = mapRendimentos.values().collect{ it.size() }.sum() ?: 0
  totalItensMapRendimentosComValorPositivo = mapRendimentos.values().flatten().findAll{ (it.valor ?: 0) > 0 }.size()
} //FIM FUNÇÃO RETENCOES FONTE

// ------------------------------------------------ FIM FUNÇÕES PRINCIPAIS ------------------------------------------------ //


// -------------------------------------------------- FUNÇÕES AUXILIARES -------------------------------------------------- //
def getDadosPagamentos(listIdsLiquidacoes){
  
  if(idsEntidadesDivinopolis.contains(contextoExecucao.idEntidade.toInteger())){ //Exclusivo para entidades de Divinópolis
    
    //Necessário monitorar o cenário para Divinópolis
    listIdsPagAnteriores = []
    listIdsLiquidacoesPagasAnteriores = [:]
    
    listLiqSemPagComIRRF = listIdsLiquidacoes.unique()
    
    listIdsLiquidacoes.collate(100).each{ idLiq ->  
      
      criterioPagamentos = "liquidacao.id in (${idLiq.join(', ')})"
      
      if(gerar4000){
        criterioPagamentos += " and pagamento.data >= $pDataIni and pagamento.data <= $pDataFim"
      }
      
      dadosPagamentosVinculosLiquidacoes = fontePagamentosVinculosLiquidacoes.busca(criterio: criterioPagamentos, campos: "pagamento(id, data, numeroCadastro(numero)), liquidacao(id, numeroCadastro(numero)), valor")
      
      idsPagamentosSemAnulacao = validaAnulacoesPagamentos(dadosPagamentosVinculosLiquidacoes.collect{it.pagamento.id})
      
      dadosPagamentosVinculosLiquidacoes = dadosPagamentosVinculosLiquidacoes.findAll{it.pagamento.id in (idsPagamentosSemAnulacao)}.sort{a, b -> a.pagamento.data <=> b.pagamento.data}
      
      dadosPagamentosVinculosLiquidacoes.each{ itemPagamentosVinculosLiquidacoes ->
        
        idPag = itemPagamentosVinculosLiquidacoes.pagamento.id
        
        mapAuxPag[idPag] = [
          idLiq: itemPagamentosVinculosLiquidacoes.liquidacao.id,
          dataPag: itemPagamentosVinculosLiquidacoes.pagamento.data.formatar('dd/MM/yyyy'),
          dataPagSorted: itemPagamentosVinculosLiquidacoes.pagamento.data,
          numeroPag: itemPagamentosVinculosLiquidacoes.pagamento.numeroCadastro.numero,
        ] 
      }
    }
    
    //IDs das Retenções de IRRF (Divinópolis)
    retencoesValidas = fonteRetencoes.busca(criterio: "descricao like '%RENDA%' or descricao like '%I.R.R.F%' or descricao like '%I.R.F%' or descricao like '%IRRF%' or descricao like '%Irrf%' or descricao like '%irrf%' or descricao like '%IRPJ%' or descricao like '%Irpj%' or descricao like '%irpj%' or descricao like '%IRPF%' or descricao like '%Irpf%' or descricao like '%irpf%' or descricao like '%irf%' or descricao like '%IRF%' or descricao like '%Renda%' or descricao like '%renda'", campos: "id").collect{it.id}
    
    if(retencoesValidas.isEmpty()){
      retencoesValidas = [-1]
    }
    
    //Mapeia os pagamentos de acordo com a condição da retenção (Apenas registra o pagamento se envolver retenção de IRRF)
    fontePagamentosRetencoes = Dados.contabilidade.v1.retencoes.pagamentos;
    
    mapAuxPag.keySet().collate(100).each{ idPag ->
      
      retencoesValidas.collate(50).each{ idRetencao ->
        
        filtroPagamentosRetencao = "pagamento.id in (${idPag.join(', ')}) and retencaoVinculo.retencaoExercicio.retencao.id in (${idRetencao.join(', ')})"
        
        dadosPagamentos = fontePagamentosRetencoes.busca(criterio: filtroPagamentosRetencao, campos: "retencaoVinculo(retencaoExercicio(retencao(descricao))), pagamento(id)").each{ itemPagamentos ->
          
          chavePag = itemPagamentos.pagamento.id
          idLiq = mapAuxPag[chavePag].idLiq
          //   println "Removendo liquidação ${idLiq} da lista de liquidações sem pagamento com IRRF - Foi identificado pagamento ${chavePag}!"
          listLiqSemPagComIRRF.remove(idLiq)
          
          if(mapCompXLiq[idLiq]){
            mapCompXLiq[idLiq].each{ item ->
              chaveAux = [
                idComprovante: item, 
              ]
              
              if(!mapDadosPagamentos[chaveAux]){
                mapDadosPagamentos[chaveAux] = [
                  dataPagamento: mapAuxPag[chavePag].dataPag,
                  dataPagamentoSorted: mapAuxPag[chavePag].dataPagSorted,
                  numeroPagamento: mapAuxPag[chavePag].numeroPag,
                ]
              }
            }
          }
        }
      }
    }
    
    listLiqSemPagComIRRF.collate(100).each{ idLiq ->
      
      criterioPagamentos = "liquidacao.id in (${idLiq.join(', ')})"
      
      if(gerar4000){
        criterioPagamentos += " and pagamento.data >= $pDataIni and pagamento.data <= $pDataFim"
      }
      
      dadosPagamentosVinculosLiquidacoes = fontePagamentosVinculosLiquidacoes.busca(ordenacao: "pagamento.data desc", criterio: criterioPagamentos, campos: "pagamento(data, numeroCadastro(numero)), liquidacao(id)").each{ itemPagamentosVinculosLiquidacoes ->
        
        chave = ''
        idLiq = itemPagamentosVinculosLiquidacoes.liquidacao.id
        
        if(mapCompXLiq[idLiq]){
          
          mapCompXLiq[idLiq].each{ item ->
            
            chaveAux = [
              idComprovante: item, 
            ]
            
            if(!mapDadosPagamentos[chaveAux]){
              mapDadosPagamentos[chaveAux] = [
                dataPagamento: itemPagamentosVinculosLiquidacoes.pagamento.data.formatar('dd/MM/yyyy'),
                dataPagamentoSorted: itemPagamentosVinculosLiquidacoes.pagamento.data,
                numeroPagamento: itemPagamentosVinculosLiquidacoes.pagamento.numeroCadastro.numero,
              ]
            }
          }
        }
      }
    }
  }else{ //Demais Entidades entram nesta condição
    // println "Obtendo dados de pagamentos vinculados às liquidações:  ${listIdsLiquidacoes}"
    listIdsPagAnteriores = []
    listIdsLiquidacoesPagasAnteriores = [:]
    
    
    listIdsLiquidacoes.collate(300).each{ idLiq ->  
      
      if (gerar4000) {
        criterioPagamentosAnteriores = "liquidacao.id in (${idLiq.join(', ')})"
        
        criterioPagamentosAnteriores += " and pagamento.data < $pDataIni"
        
        
        dadosPagamentosAnteriores = fontePagamentosVinculosLiquidacoes.busca(criterio: criterioPagamentosAnteriores, campos: "pagamento(id, data), liquidacao(id)")
        //? @CON-136271 - relatório corrigido, na hora de descatar um pagamento porque já houve outro pagamento para o mesmo comprovante anterior a este, 
        //? o script não estava verificando antes de o pagamento foi totalmente anulado, se ele foi, não deveria funciinar o descarte
        idsPagamentosAnterioresValidos = validaAnulacoesPagamentos(dadosPagamentosAnteriores.collect{it.pagamento.id}.unique())
        dadosPagamentosAnterioresValidos = dadosPagamentosAnteriores.findAll{it.pagamento.id in idsPagamentosAnterioresValidos}
        listIdsLiquidacoesPagasAnteriores << dadosPagamentosAnterioresValidos.collectEntries{[(it.pagamento.id): it.liquidacao.id]} 
        listIdsPagAnteriores.addAll(idsPagamentosAnterioresValidos)
      }
      
      
      criterioPagamentos = "liquidacao.id in (${idLiq.join(', ')})"
      if(gerar4000){
        criterioPagamentos += " and pagamento.data >= $pDataIni and pagamento.data <= $pDataFim"
      }
      
      
      dadosPagamentosVinculosLiquidacoes = fontePagamentosVinculosLiquidacoes.busca(criterio: criterioPagamentos, campos: "pagamento(id, data, numeroCadastro(numero)), liquidacao(id)")
      
      idsPagamentosSemAnulacao = validaAnulacoesPagamentos(dadosPagamentosVinculosLiquidacoes.collect{it.pagamento.id})
      dadosPagamentosVinculosLiquidacoes = dadosPagamentosVinculosLiquidacoes.findAll{it.pagamento.id in (idsPagamentosSemAnulacao)}.sort{a, b -> a.pagamento.data <=> b.pagamento.data}
      
      dadosPagamentosVinculosLiquidacoes.each{ itemPagamentosVinculosLiquidacoes ->
        idLiq = itemPagamentosVinculosLiquidacoes.liquidacao.id
        // println "Mapeando pagamento ${itemPagamentosVinculosLiquidacoes.pagamento.id} vinculado à liquidação ${idLiq}"
        if(mapCompXLiq[idLiq]){
          mapCompXLiq[idLiq].each{ item ->
            chaveAux = [
              idComprovante: item, 
            ]
            
            //? @CON-143273 - o mesmo comprovante pode estar vinculado a liquidações de empenhos distintos, cada uma
            //? com seu próprio pagamento dentro do período de emissão. O código anterior gravava apenas o primeiro
            //? pagamento encontrado (if(!mapDadosPagamentos[chaveAux])), fazendo o relatório exibir só um número de
            //? pagamento. Conforme CON-137691 > RF 3.4.2, devem ser demonstrados todos os pagamentos elegíveis,
            //? portanto acumulamos os pagamentos distintos e consolidamos ao final da rotina.
            if(!mapDadosPagamentos[chaveAux]){
              mapDadosPagamentos[chaveAux] = [
                dataPagamento: '',
                dataPagamentoSorted: null,
                numeroPagamento: '',
                pagamentos: [],
              ]
            }
            
            if(!mapDadosPagamentos[chaveAux].pagamentos.any{ it.idPagamento == itemPagamentosVinculosLiquidacoes.pagamento.id }){
              mapDadosPagamentos[chaveAux].pagamentos << [
                idPagamento: itemPagamentosVinculosLiquidacoes.pagamento.id,
                numeroPagamento: itemPagamentosVinculosLiquidacoes.pagamento.numeroCadastro.numero,
                dataPagamento: itemPagamentosVinculosLiquidacoes.pagamento.data.formatar('dd/MM/yyyy'),
                dataPagamentoSorted: itemPagamentosVinculosLiquidacoes.pagamento.data,
              ]
            }
          }
        }
      }
    } 
    
    //? @CON-143273 - consolida em uma única linha do relatório todos os pagamentos elegíveis do comprovante.
    //? dataPagamentoSorted continua sendo um valor único (o pagamento mais antigo) porque é usado na ordenação.
    mapDadosPagamentos.each{ chaveComprovante, dadosComprovante ->
      
      listPagamentosComprovante = (dadosComprovante.pagamentos ?: []).sort{a, b -> 
        (a.dataPagamentoSorted <=> b.dataPagamentoSorted) ?: (a.numeroPagamento <=> b.numeroPagamento)
      }
      
      if(listPagamentosComprovante){
        dadosComprovante.numeroPagamento = listPagamentosComprovante.collect{it.numeroPagamento.toString()}.unique().join(', ')
        dadosComprovante.dataPagamento = listPagamentosComprovante.collect{it.dataPagamento}.unique().join(', ')
        dadosComprovante.dataPagamentoSorted = listPagamentosComprovante[0].dataPagamentoSorted
      }
    }
    
    listIdsLiquidacoesPagasAnteriores = listIdsLiquidacoesPagasAnteriores.findAll{!(it.key in lPagamentosAnuladosDescarte)}
    // println "Liquidações pagas anteriores: ${listIdsLiquidacoesPagasAnteriores}"
    
  }
}

//Mapeamento das Anulações de Liquidação
def validaAnulacoesLiquidacoes(listIdsLiquidacoes, pagos){
  
  //imprimir 'listAnul: ' + listIdsLiquidacoes
  
  
  listIdsLiquidacoes.collate(300).each{ idLiquidacoes ->
    //imprimir "LIQ: " + idLiquidacoes
    dadosAnulacaoLiquidacoes = fonteAnulacaoLiquidacoes.busca(criterio: "liquidacao.id in (${idLiquidacoes.join(', ')})", campos: "liquidacao(id, valor), anulacao(valor)").each { itemAnulacoesLiquidacoes ->
      //imprimir "ANUL: " + itemAnulacoesLiquidacoes
      chaveAnul = itemAnulacoesLiquidacoes.liquidacao.id
      if(!mapAnuladas[chaveAnul]){
        mapAnuladas[chaveAnul] = [
          valorLiq: itemAnulacoesLiquidacoes.liquidacao.valor, 
          valorAnulado: itemAnulacoesLiquidacoes.anulacao.valor
        ]
      }else{
        mapAnuladas[chaveAnul]["valorAnulado"] += itemAnulacoesLiquidacoes.anulacao.valor
      }
    }
  }
  
  if(pagos){
    listIdsLiquidacoes.removeAll(mapAnuladas.findAll{it.value.valorLiq == it.value.valorAnulado}.collect{it.key})
    // println "Liquidações após validação de anulações, ficaram apenas os ids: ${listIdsLiquidacoes}"
    return listIdsLiquidacoes
  }else{
    return mapAnuladas.findAll{it.value.valorLiq == it.value.valorAnulado}.collect{it.key}
  }
}

//Mapeamento das Anulações de Pagamento
def validaAnulacoesPagamentos(idsPagamentos){
  //? visto que é chamada muitas vezes essa função, vamos deixar somente consultar os ids de pagamentos que não foram consultados anteriormente, para evitar consultas desnecessárias;
  idsNaoConsultados = idsPagamentos.findAll{ !mapPagamentosAnulados.containsKey(it) } 

  idsNaoConsultados.collate(300).each{ idsPags ->
    
    dadosAnulacoesPagamentos = fonteAnulacoesPagamentosEmpenhos.busca(criterio: "pagamento.id in (${idsPags.join(', ')})", campos: "anulacao(data, valor), pagamento(data, valorTotalPagamento, id)").each{ itemAnulacoesPagamentos ->
      
      chave = itemAnulacoesPagamentos.pagamento.id
      
      if(!mapPagamentosAnulados[chave]){
        mapPagamentosAnulados[chave] = [
          idPagamento: itemAnulacoesPagamentos.pagamento.id,
          dataAnulacao: itemAnulacoesPagamentos.anulacao.data,
          valorPagamento: itemAnulacoesPagamentos.pagamento.valorTotalPagamento,
          valorAnulado: itemAnulacoesPagamentos.anulacao.valor,
        ]
      }else{
        mapPagamentosAnulados[chave]['valorAnulado'] += itemAnulacoesPagamentos.anulacao.valor
      }
    }
  }
  idsPagamentos.removeAll(mapPagamentosAnulados.findAll{it.value.valorPagamento == it.value.valorAnulado}.collect{it.key})
  return idsPagamentos
}

mPorCredor2055 = [:]
mPorCredor2010 = [:]
mPorCredor4010 = [:]
mInssTotalEventoCredor = [:]

def getTotalizarEventos(mapaBase){
  baseInssTotal = [0]
  inssTotal = [0]
  subcontratadaTotal = [0]
  anos15Total = [0]
  anos20Total = [0]
  anos25Total = [0]
  inssAdicTotal = [0]
  inssRuralTotal = [0]
  ratRuralTotal = [0]
  senarRuralTotal = [0]
  irTotal = [0]
  baseIrTotal = [0]
  isentoTotal = [0]
  csllTotal = [0]
  cofinsTotal = [0]
  pisPasepTotal = [0]
  agregadoTotal = [0]
  mInssTotalEventoCredor = [:]
  
  if(gerar2010 || gerar2055){
    registrosInssTotal = mapaBase.collectMany{ chaveComp, dadosComp ->
      (dadosComp.retencoesPrevidenciarias ?: []).collect{ ret ->
        [
          eventoReinf: ret.eventoReinf ?: '',
          cnpjCredor: dadosComp.cnpjNomeCredor ?: '',
          nomeCredor: dadosComp.nomeCredor ?: '',
          valorInss: ret.valorInss ?: 0,
        ]
      }
    }

    mInssTotalEventoCredor = registrosInssTotal.groupBy{ reg ->
      [
        eventoReinf: reg.eventoReinf,
        cnpjCredor: reg.cnpjCredor,
        nomeCredor: reg.nomeCredor,
      ]
    }.collectEntries{ chaveAgrupamento, regs ->
      [
        (chaveAgrupamento): [
          eventoReinf: chaveAgrupamento.eventoReinf,
          cnpjCredor: chaveAgrupamento.cnpjCredor,
          nomeCredor: chaveAgrupamento.nomeCredor,
          qtdRegistros: regs.size(),
          valorInss: (regs?.valorInss ?: [0]).sum(),
        ]
      ]
    }
    
    baseInssTotal = mapaBase.collect{it.value.retencoesPrevidenciarias['baseInss']}.sum()
    inssTotal = mapaBase.collect{it.value.retencoesPrevidenciarias['valorInss']}.sum()
    subcontratadaTotal = mapaBase.collect{it.value.retencoesPrevidenciarias['valorSubContratados']}.sum()
    anos15Total = mapaBase.collect{it.value.retencoesPrevidenciarias['valor15Anos']}.sum()
    anos20Total = mapaBase.collect{it.value.retencoesPrevidenciarias['valor20Anos']}.sum()
    anos25Total = mapaBase.collect{it.value.retencoesPrevidenciarias['valor25Anos']}.sum()
    inssAdicTotal = mapaBase.collect{it.value.retencoesPrevidenciarias['inssAdicional']}.sum()
    inssRuralTotal = mapaBase.collect{it.value.retencoesPrevidenciarias['inssRural']}.sum()
    ratRuralTotal = mapaBase.collect{it.value.retencoesPrevidenciarias['ratRural']}.sum()
    senarRuralTotal = mapaBase.collect{it.value.retencoesPrevidenciarias['senarRural']}.sum()
  }
  
  if(gerar4000){
    baseIrTotal = mapaBase.collect{it.value.retencoesFontes['valorImpostoRendaBaseCalculo']}.sum()
    irTotal = mapaBase.collect{it.value.retencoesFontes['valorImpostoRenda']}.sum()
    isentoTotal = mapaBase.collect{it.value.retencoesFontes['valorRendimentoIsento']}.sum()
    csllTotal = mapaBase.collect{it.value.retencoesFontes['valorCsll']}.sum()
    cofinsTotal = mapaBase.collect{it.value.retencoesFontes['valorCofins']}.sum()
    pisPasepTotal = mapaBase.collect{it.value.retencoesFontes['valorPisPasep']}.sum()
    agregadoTotal = mapaBase.collect{it.value.retencoesFontes['valorAgregado']}.sum()
  }
  
}

def getReceita(natureza, pessoaFisica, classificacao){
  
  if(pessoaFisica){ //PESSOA FISICA
    
    if(classificacao != 'NA' && classificacao != '-'){
      valor = '188902'
    }else{
      switch(natureza){
        case '10001': valor = '56114'; break;
        case '10002': valor = '58807'; break;
        case '10003': valor = '58807'; break;
        case '10004': valor = '356202'; break;
        case '10005': valor = '353302'; break;
        case '10006': valor = '353302'; break;
        case '10007': valor = '061002'; break;
        case '10008': valor = '520001'; break;
        case '10009': valor = '056114'; break;
        case '10010': valor = '056114'; break;
        case '10011': valor = '058809'; break;    
        case '11001': valor = '593606'; break;
        case '11002': valor = '592806'; break;
        case '11003': valor = '189501'; break;
        case '11004': valor = '520406'; break;
        case '11005': valor = '690406'; break;
        case '11007': valor = '189599'; break;
        case '11008': valor = '593699'; break;
		case '12001': valor = '322306'; break;        
        case '12002': valor = '322306'; break;
        case '12003': valor = '322306'; break;
        case '12004': valor = '355601'; break;
        case '12005': valor = '357901'; break;
        case '12006': valor = '357901'; break;
        case '12007': valor = '357901'; break;
        case '12008': valor = '689106'; break;
        case '12009': valor = '354001'; break;
        case '12010': valor = '354001'; break;
        case '12011': valor = '354001'; break;
        case '12012': valor = '556506'; break;
        case '12013': valor = '556506'; break;
        case '12014': valor = '556506'; break;
        case '12015': valor = '689106'; break;
        case '12016': valor = '570602'; break;
        case '12017': valor = '805302'; break;
        case '12018': valor = '805302'; break;
        case '12019': valor = '805302'; break;
        case '12020': valor = '805302'; break;
        case '12021': valor = '805302'; break;
        case '12022': valor = '805302'; break;
        case '12023': valor = '805302'; break;
        case '12024': valor = '805302'; break;
        case '12026': valor = '805302'; break;
        case '12027': valor = '805302'; break;
        case '12029': valor = '680002'; break;
        case '12030': valor = '680002'; break;
        case '12031': valor = '681302'; break;
        case '12032': valor = '681302'; break;
        case '12033': valor = '681302'; break;
        case '12034': valor = '523204'; break;
        case '12035': valor = '523204'; break;
        case '12036': valor = '523204'; break;
        case '12037': valor = '523202'; break;
        case '12038': valor = '523202'; break;
        case '12039': valor = '523202'; break;
        case '12040': valor = '92403'; break;
        case '12041': valor = '92403'; break;
        case '12043': valor = '502901'; break;
        case '12044': valor = '503501'; break;
        case '12045': valor = '327706'; break;
        case '12046': valor = '527302'; break;
        case '12047': valor = '846802'; break;
        case '12048': valor = '555702'; break;
        case '12049': valor = '555702'; break;
        case '12050': valor = '555702'; break;
        case '12052': valor = '999999*'; break;
        case '12099': valor = '92403'; break;
        case '13001': valor = '320806'; break;
        case '13002': valor = '320806'; break;
        case '13003': valor = '320806'; break;
        case '13004': valor = '320806'; break;
        case '13005': valor = '320806'; break;
        case '13006': valor = '320806'; break;
        case '13007': valor = '320806'; break;
        case '13008': valor = '320806'; break;
        case '13009': valor = '320806'; break;
        case '13010': valor = '58807'; break;
        case '13011': valor = '320806'; break;
        case '13012': valor = '320806'; break;
        case '13013': valor = '320806'; break;
        case '13014': valor = '320806'; break;
        case '13015': valor = '320806'; break;
        case '13016': valor = '320806'; break;
        case '13017': valor = '320806'; break;
        case '13018': valor = '320806'; break;
        case '13019': valor = '320806'; break;
        case '13020': valor = '320806'; break;
        case '13021': valor = '320806'; break;
        case '13022': valor = '320806'; break;
        case '13023': valor = '320806'; break;
        case '13025': valor = '320806'; break;
        case '13026': valor = '529904'; break;
        case '13098': valor = '320806'; break;
        case '13099': valor = '320806'; break;
        case '14001': valor = '91602'; break;
        case '14002': valor = '91602'; break;
        case '14003': valor = '91602'; break;
        case '14004': valor = '91602'; break;
        case '14005': valor = '91602'; break;
        case '14006': valor = '867302'; break;
        case '14007': valor = '867302'; break;
        case '14008': valor = '938501'; break;
        case '14099': valor = '91602'; break;
        case '16001': valor = '042201'; break;
        case '16002': valor = '048101'; break;
        case '16004': valor = '942701'; break;
        case '16005': valor = '047304'; break;
        case '16006': valor = '042205'; break;
        default: valor = '999999*';
      }
    }
  }else{ //PESSOA JURIDICA
    switch (natureza) {
      case '11001': valor = '593606'; break;
      case '11002': valor = '592806'; break;
      case '11003': valor = '189501'; break;
      case '11004': valor = '520406'; break;
      case '11005': valor = '690406'; break;
      case '11007': valor = '189599'; break;
      case '11008': valor = '593699'; break;   
      case '12016': valor = '570602'; break;
      case '12017': valor = '342602'; break;
      case '12018': valor = '342602'; break;
      case '12019': valor = '342602'; break;
      case '12020': valor = '342602'; break;
      case '12021': valor = '342602'; break;
      case '12022': valor = '342602'; break;
      case '12023': valor = '342602'; break;
      case '12024': valor = '342602'; break;
      case '12025': valor = '342602'; break;
      case '12026': valor = '342602'; break;
      case '12027': valor = '342602'; break;
      case '12028': valor = '342602'; break;
      case '12029': valor = '680002'; break;
      case '12030': valor = '680002'; break;
      case '12031': valor = '681302'; break;
      case '12032': valor = '681302'; break;
      case '12033': valor = '681302'; break;
      case '12034': valor = '523204'; break;
      case '12035': valor = '523204'; break;
      case '12036': valor = '523204'; break;
      case '12037': valor = '523202'; break;
      case '12038': valor = '523202'; break;
      case '12039': valor = '523202'; break;
      case '12040': valor = '092403'; break;
      case '12041': valor = '092403'; break;
      case '12043': valor = '502901'; break;
      case '12044': valor = '503501'; break;
      case '12045': valor = '327706'; break;
      case '12046': valor = '527302'; break;
      case '12047': valor = '846802'; break;
      case '12048': valor = '555702'; break;
      case '12049': valor = '555702'; break;
      case '12050': valor = '555702'; break;
      case '12051': valor = '369901'; break;
      case '12052': valor = '999999*'; break;
      case '12099': valor = '092403'; break;
      case '13002': valor = '947801'; break;
      case '13003': valor = '947801'; break;
      case '13004': valor = '048101'; break;
      case '13005': valor = '947801'; break;
      case '13006': valor = '947801'; break;
      case '13007': valor = '048101'; break;
      case '13008': valor = '942701'; break;
      case '13009': valor = '042201'; break;
      case '13010': valor = '042202'; break;
      case '13011': valor = '042203'; break;
      case '13012': valor = '942701'; break;
      case '13013': valor = '519201'; break;
      case '13014': valor = '942701'; break;
      case '13015': valor = '042201'; break;
      case '13016': valor = '042201'; break;
      case '13017': valor = '048101'; break;
      case '13018': valor = '942701'; break;
      case '13019': valor = '942701'; break;
      case '13020': valor = '048101'; break;
      case '13021': valor = '048101'; break;
      case '13022': valor = '048101'; break;
      case '13023': valor = '048101'; break;
      case '13024': valor = '047303'; break;
      case '13025': valor = '942701'; break;
      case '13026': valor = '529904'; break;
      case '13098': valor = '042201'; break;
      case '13099': valor = '942701'; break;
      case '14001': valor = '091602'; break;
      case '14002': valor = '091602'; break;
      case '14003': valor = '091602'; break;
      case '14004': valor = '091602'; break;
      case '14005': valor = '091602'; break;
      case '14006': valor = '867302'; break;
      case '14007': valor = '867302'; break;
      case '14008': valor = '938502'; break;
      case '14099': valor = '091602'; break;
      case '15001': valor = '328006'; break;
      case '15002': valor = '170806'; break;
      case '15003': valor = '170806'; break;
      case '15004': valor = '170806'; break;
      case '15005': valor = '170806'; break;
      case '15006': valor = '170806'; break;
      case '15007': valor = '170806'; break;
      case '15008': valor = '170806'; break;
      case '15009': valor = '170806'; break;
      case '15010': valor = '170806'; break;
      case '15011': valor = '170806'; break;
      case '15012': valor = '170806'; break;
      case '15013': valor = '170806'; break;
      case '15014': valor = '170806'; break;
      case '15015': valor = '170806'; break;
      case '15016': valor = '170806'; break;
      case '15017': valor = '170806'; break;
      case '15018': valor = '170806'; break;
      case '15019': valor = '170806'; break;
      case '15020': valor = '170806'; break;
      case '15021': valor = '170806'; break;
      case '15022': valor = '170806'; break;
      case '15023': valor = '170806'; break;
      case '15024': valor = '170806'; break;
      case '15025': valor = '170806'; break;
      case '15026': valor = '170806'; break;
      case '15027': valor = '170806'; break;
      case '15028': valor = '170806'; break;
      case '15029': valor = '170806'; break;
      case '15030': valor = '170806'; break;
      case '15031': valor = '170806'; break;
      case '15032': valor = '170806'; break;
      case '15033': valor = '170806'; break;
      case '15034': valor = '170806'; break;
      case '15035': valor = '170806'; break;
      case '15036': valor = '170806'; break;
      case '15037': valor = '170806'; break;
      case '15038': valor = '170806'; break;
      case '15039': valor = '170806'; break;
      case '15040': valor = '170806'; break;
      case '15041': valor = '170806'; break;
      case '15042': valor = '170806'; break;
      case '15043': valor = '170806'; break;
      case '15044': valor = '170806'; break;
      case '15045': valor = '170806'; break;
      case '15046': valor = '170806'; break;
      case '15047': valor = '594406'; break;
      case '15048': valor = '999999*'; break;
      case '15050': valor = '170806'; break;
      case '15051': valor = '170806'; break;
      case '15052': valor = '804506'; break;
      case '15099': valor = '170806'; break;
      case '17001': valor = '625606'; break;
      case '17002': valor = '625606'; break;
      case '17003': valor = '625606'; break;
      case '17004': valor = '625606'; break;
      case '17005': valor = '625606'; break;
      case '17006': valor = '625606'; break;
      case '17007': valor = '625606'; break;
      case '17008': valor = '625606'; break;
      case '17009': valor = '625606'; break;
      case '17010': valor = '625606'; break;
      case '17011': valor = '625606'; break;
      case '17012': valor = '625606'; break;
      case '17013': valor = '625606'; break;
      case '17014': valor = '625606'; break;
      case '17015': valor = '625606'; break;
      case '17016': valor = '625606'; break;
      case '17017': valor = '625606'; break;
      case '17018': valor = '625606'; break;
      case '17019': valor = '625606'; break;
      case '17020': valor = '625606'; break;
      case '17021': valor = '625606'; break;
      case '17022': valor = '625606'; break;
      case '17023': valor = '625606'; break;
      case '17024': valor = '625606'; break;
      case '17025': valor = '328006'; break;
      case '17026': valor = '625606'; break;
      case '17027': valor = '625606'; break;
      case '17028': valor = '625606'; break;
      case '17029': valor = '625606'; break;
      case '17030': valor = '625606'; break;
      case '17031': valor = '625606'; break;
      case '17032': valor = '625606'; break;
      case '17033': valor = '625606'; break;
      case '17034': valor = '625606'; break;
      case '17035': valor = '625606'; break;
      case '17036': valor = '625606'; break;
      case '17037': valor = '625606'; break;
      case '17038': valor = '999999*'; break;
      case '17039': valor = '999999*'; break;
      case '17040': valor = '625606'; break;
      case '17041': valor = '625606'; break;
      case '17042': valor = '625606'; break;
      case '17043': valor = '625606'; break;
      case '17044': valor = '999999*'; break;
      case '17045': valor = '328006'; break;
      case '17046': valor = '625606'; break;
      case '17047': valor = '625606'; break;
      case '17048': valor = '999999*'; break;
      case '17049': valor = '625606'; break;
      case '17050': valor = '999999*'; break;
      case '17099': valor = '625606'; break;
      case '18001': valor = '999999*'; break;
      case '18002': valor = '999999*'; break;
      case '18003': valor = '999999*'; break;
      case '18004': valor = '999999*'; break;
      case '18005': valor = '999999*'; break;
      case '18006': valor = '999999*'; break;
      case '18008': valor = '999999*'; break;
      case '20001': valor = '999999*'; break;
      case '20002': valor = '999999*'; break;
      case '20003': valor = '999999*'; break;
      case '20004': valor = '999999*'; break;
      case '20005': valor = '999999*'; break;
      case '20006': valor = '999999*'; break;
      case '20007': valor = '999999*'; break;
      case '20008': valor = '999999*'; break;
      case '20009': valor = '999999*'; break;
      default: valor = '999999*';
    }
  }  
  return valor
}

def getInfoDeducao(tipoDeducao, relacaoDependencia, nomePlano){
  
  descricao = ''
  
  switch(tipoDeducao.key){
    case 'PREVIDENCIA_OFICIAL': descricao = "Previdência oficial";break;
    case 'PREVIDENCIA_PRIVADA': descricao = "Previdência privada";break;
    case 'FAPI': descricao = "Fundo de aposentadoria programada individual - Fapi";break;
    case 'FUNPRESP': descricao = "Fundação de previdência complementar do servidor público - Funpresp";break;
    case 'PENSAO_ALIMENTICIA': descricao = "Pensão alimentícia - ${getRelacaoDependencia(relacaoDependencia)}";break;
    case 'DEPENDENTES': descricao = "Dependentes - ${getRelacaoDependencia(relacaoDependencia)}";break;
    case 'DESCONTO_SIMPLIFICADO_MENSAL': descricao = "Desconto simplificado mensal";break;
    case 'PLANO_SAUDE': descricao = "Plano de Saúde - $nomePlano";break;
  }
  
  return descricao
}

def getRelacaoDependencia(relacaoDependencia){
  
  descricao = ''
  
  switch(relacaoDependencia.key){
    case 'CONJUGE': descricao = "Cônjuge";break;
    case 'COMPANHEIRO': descricao = "Companheiro(a) com o(a) qual tenha filho ou viva há mais de 5 (cinco) anos ou possua declaração de união estável";break;
    case 'FILHO_ENTEADO': descricao = "Filho(a) ou enteado(a)";break;
    case 'IRMAO_NETO_BISNETO': descricao = "Irmão(ã), neto(a) ou bisneto(a) sem arrimo dos pais, do(a) qual detenha a guarda judicial do(a) qual detenha a guarda judicial";break;
    case 'PAIS_AVOS_BISAVOS': descricao = "Pais, avós e bisavós";break;
    case 'MENOR_POBRE': descricao = "Menor pobre do qual detenha a guarda judicial";break;
    case 'INCAPAZ': descricao = "A pessoa absolutamente incapaz, da qual seja tutor ou curador";break;
    case 'EX_CONJUGE': descricao = "Ex-cônjuge";break;
    case 'AGREGADO': descricao = "Agregado/Outros";break;
  }
  
  return descricao
}

def getDescricao(param, campo = "") {
  if (param) {
    return param.description
  }else if(campo == "origemNaturezaRendimento"){
    return "Não se aplica"
  }else{
    return "-"  
  }
  return "-"
}

def getValor(param) {
  if (param) {
    return param.value
  }
  return "-"
}

//* @CON-119445: Condição do descarte dos comprovantes já utilizados, demosntrando o primeiro pagamento do comprovante
if(gerar4000) {
  
  mapRelacionamentoLC = [:]
  
  mapComprovantesLiquidacao.collect{ it.key.idComprovante }.collate(300).each{ idCompRetFonte ->
    
    filtroComprovantesAnt = filtroComprovantes + " and comprovanteVinculo.comprovante.id in (${idCompRetFonte.join(', ')})"
    
    
    dadosComprovantesLiquidacoesAux = fonteComprovantesLiquidacoes.busca(criterio: filtroComprovantesAnt, campos: "liquidacao(id, empenho(credor(id), numeroCadastro(numero)), numeroCadastro(numero)), comprovanteVinculo(comprovante(id, classificacao))").findAll{!it.comprovanteVinculo.comprovante.classificacao.equals("COMPROVANTE_PRESTACOES")}
    
    dadosComprovantesLiquidacoesAux = dadosComprovantesLiquidacoesAux.sort { a, b ->
      (a.liquidacao?.empenho?.credor?.id <=> b.liquidacao?.empenho?.credor?.id) ?:
      (a.liquidacao?.empenho?.numeroCadastro?.numero <=> b.liquidacao?.empenho?.numeroCadastro?.numero) ?:
      (a.liquidacao?.numeroCadastro?.numero <=> b.liquidacao?.numeroCadastro?.numero)
    }
    
    for(itCLA in dadosComprovantesLiquidacoesAux){
      
      key = [ idLiquidacao: itCLA.liquidacao.id,
             idComprovante: itCLA.comprovanteVinculo.comprovante.id ]
      
      mapRelacionamentoLC[key] = [ isComprovanteAnterior: false ]
      
    }
    
  }
  
  
  mapRelLCPorLiq = mapRelacionamentoLC.groupBy{ it.key.idLiquidacao }
  idsComprovantesParaRemover = [].toSet()
  
  mapRelacionamentoLC.collect{ it.key.idLiquidacao }.unique().collate(300).each{ idLiq ->
    
    criterioPagamentosAnt = "pagamento.data < $pDataIni and liquidacao.id in (${idLiq.join(', ')})"
    dadosPagamentosVinculosLiquidacoesAnt = fontePagamentosVinculosLiquidacoes.busca(criterio: criterioPagamentosAnt, campos: "pagamento(id), liquidacao(id)") // .collect{ it.liquidacao.id }
    idsPagamentosAnterioresValidos = validaAnulacoesPagamentos(dadosPagamentosVinculosLiquidacoesAnt.collect{it.pagamento.id}.unique())
    dadosPagamentosVinculosLiquidacoesAnt = dadosPagamentosVinculosLiquidacoesAnt.findAll{it.pagamento.id in idsPagamentosAnterioresValidos}
    
    dadosPagamentosVinculosLiquidacoesAnt.each{ itREG ->
      mapRelLCPorLiq[itREG.liquidacao.id]?.each{ itMap ->
        idsComprovantesParaRemover << itMap.key.idComprovante
      }
    }
  }
  
  idsComprovantesParaRemover.each{ idCompRemover ->
    mapComprovantesLiquidacao.remove([idComprovante: idCompRemover])
    mapRendimentos.remove([idComprovante: idCompRemover])
  }
}

// ------------------------------------------------ FIM FUNÇÕES AUXILIARES ------------------------------------------------ //

//ROTINAS AUXIALIRES DE ORDENAÇÃO E AGRUPAMENTOS
//agrupamentoMapRendimentos = mapRendimentos.values().groupBy { [natureza: it.natureza, tipo: it.tipo] }

// if(pAgrupar){
//   mapComprovantesLiquidacao = mapComprovantesLiquidacao.sort{a, b -> a.value.get(pAgrupar) <=> b.value.get(pAgrupar)?:a.value.get(pOrdenar) <=> b.value.get(pOrdenar)?:a.value.get('numComprov') <=> b.value.get('numComprov')}
// }else{
//   mapComprovantesLiquidacao = mapComprovantesLiquidacao.sort{a, b -> a.value.get(pOrdenar) <=> b.value.get(pOrdenar) ?: a.value.get('numComprov') <=> b.value.get('numComprov')}
// }
//? removendo o pAgrupador, para que agora será somente ordenações e não mais agrupamentos
mapComprovantesLiquidacao = mapComprovantesLiquidacao.sort{a, b -> a.value.get(pOrdenar) <=> b.value.get(pOrdenar) ?: a.value.get('numComprov') <=> b.value.get('numComprov')}

aplicarFiltroNaturezaRendimento = (gerar4010 || gerar4020) && !lNaturezaRendimento.isEmpty()
mapComprovantesLiquidacaoRelatorio = mapComprovantesLiquidacao
mapRendimentosRelatorio = mapRendimentos

if(aplicarFiltroNaturezaRendimento){
  mapComprovantesLiquidacaoRelatorio = mapComprovantesLiquidacao.collectEntries { chave, valor ->
    def linhaRelatorio = [:] + valor
    linhaRelatorio.retencoesFontes = (valor.retencoesFontes ?: []).findAll{ ret -> ret.natureza in lNaturezaRendimento }
    [(chave): linhaRelatorio]
  }.findAll { chave, valor ->
    (valor.retencoesFontes ?: []) || (valor.retencoesPrevidenciarias ?: [])
  }
  
  mapRendimentosRelatorio = mapRendimentos.collectEntries { chave, lista ->
    [(chave): (lista ?: []).findAll{ item -> item.natureza in lNaturezaRendimento }]
  }.findAll { chave, lista ->
    lista
  }
}

agrupamentoMapRendimentosAux = mapRendimentosRelatorio.collectMany { idCompMap, itens ->
  itens.collect { item ->
    chave = [
      natureza: item.natureza, 
      receita: item.receita
    ]
    
    return [(chave): item]
  }
}.groupBy { it.keySet().first() }

agrupamentoMapRendimentos = agrupamentoMapRendimentosAux.collectEntries { chave, lista ->
  def valores = lista*.values().flatten()
  [(chave): valores]
}

rendimentosFinal  = agrupamentoMapRendimentos.collectEntries { chave, lista ->
  somaValor = lista*.valor.sum()
  
  [ (chave): [
    natureza: chave.natureza,
    receita: chave.receita,
    valor: somaValor,
    credores: ''
  ]]
}

resumoValorTotal = rendimentosFinal.values().valor.sum()

rendimentosFinal = rendimentosFinal.sort{a, b -> a.value.get('natureza') <=> b.value.get('natureza')}

// -------------------------------------------------- INSERIR DADOS FONTE ------------------------------------------------- //


//! @CON-123992 -- essa função estava mais para cima no código, podem depois de passar por ela, o script ainda fazia algumas manipulações no 'mapComprovantesLiquidacao'
//! sendo assim, o valor do que ia para o relatório não batia com os totalizadores calculados dentro da função getTotalizarEventos, com essa alteração este problema foi resolvido
getTotalizarEventos(mapComprovantesLiquidacaoRelatorio) //Totalização de valores na tabela final

qtdLinhasMapComprovantes = mapComprovantesLiquidacaoRelatorio.size()
qtdLinhasDescartadasSemRetencoes = 0
qtdLinhasComTabelaNaturezasVazia = 0
qtdLinhasInseridasFonte = 0

def listaRelatorio = []
def listaRegistrosTabelas = []

def juntarEntrada(entry,list) {
  return ([:] + entry) + ([:] + list)
}

mapComprovantesLiquidacaoRelatorio.each{chave, valor ->
  
  if((pCredor && !valor.retencoesFontes && !valor.retencoesPrevidenciarias) || (!valor.retencoesFontes && !valor.retencoesPrevidenciarias) || ((gerar2010 || gerar2055) && !gerar4000 && !valor.retencoesPrevidenciarias) || (gerar4000 && !gerar2000 && !valor.retencoesFontes)){
    qtdLinhasDescartadasSemRetencoes += 1
    return
  }
  
  sorted = valor.retencoesFontes.sort{a, b -> a.eventoReinf <=> b.eventoReinf}
  valor.retencoesFontes = sorted
  valor.tabelaNaturezas = rendimentosFinal.findAll{it.value.valor > 0}.values()
  
  if(!valor.tabelaNaturezas){
    qtdLinhasComTabelaNaturezasVazia += 1
  }
  
  valor.resumoValorTotal = resumoValorTotal
  valor << [
    baseInssTotal: baseInssTotal ? baseInssTotal.sum() : 0,
    inssTotal: inssTotal ? inssTotal.sum() : 0,
    subcontratadaTotal: subcontratadaTotal ? subcontratadaTotal.sum() : 0,
    anos15Total: anos15Total ? anos15Total.sum() : 0,
    anos20Total: anos20Total ? anos20Total.sum() : 0,
    anos25Total: anos25Total ? anos25Total.sum() : 0,
    inssAdicTotal: inssAdicTotal ? inssAdicTotal.sum() : 0,
    inssRuralTotal: inssRuralTotal ? inssRuralTotal.sum() : 0,
    ratRuralTotal: ratRuralTotal ? ratRuralTotal.sum() : 0,
    senarRuralTotal: senarRuralTotal ? senarRuralTotal.sum() : 0,
    irTotal: irTotal ? irTotal.sum() : 0,
    baseIrTotal: baseIrTotal ? baseIrTotal.sum() : 0,
    isentoTotal: isentoTotal ? isentoTotal.sum() : 0,
    csllTotal: csllTotal ? csllTotal.sum() : 0,
    cofinsTotal: cofinsTotal ? cofinsTotal.sum() : 0,
    pisPasepTotal: pisPasepTotal ? pisPasepTotal.sum() : 0,
    agregadoTotal: agregadoTotal ? agregadoTotal.sum() : 0,
  ]
  
  // ! ajustes finais antes de inserir a linha, isso para não fazermos ajustes nos dados no momento do mapeamento
  // ! existe muita coisa feita dentro deste relatório para mudarmos lá dentro.
  valor.cnpjNomeCredor = formataCpfCnpj(valor.documentoCredor)
  listaRelatorio.add(valor)
}

def agruparEvento = { registros, evento, campoRetencao ->
  def listExport = []
  for(reg in registros){
    def retencoes = []
    if(campoRetencao == 'retencoesPrevidenciarias'){
      retencoes =  reg[campoRetencao].collect{ it << [cnpjNomeCredor: reg.cnpjNomeCredor, nomeCredor: reg.nomeCredor, nomeCredorSorted: reg.nomeCredorSorted] }
    }else{ 
      retencoes = reg[campoRetencao]
    }
    if(retencoes){
      for(ret in retencoes){
        if(ret.eventoReinf == evento){
          listExport.add(ret)
        }
      }
    }
  }
  return listExport
}

chaveCredor = ['cnpjNomeCredor', 'nomeCredor', 'nomeCredorSorted']

eventosConfig = [
  R4010: [evento: 'R-4010', campoRetencao: 'retencoesFontes'],
  R4020: [evento: 'R-4020', campoRetencao: 'retencoesFontes'],
  R2010: [evento: 'R-2010', campoRetencao: 'retencoesPrevidenciarias'],
  R2055: [evento: 'R-2055', campoRetencao: 'retencoesPrevidenciarias']
]

resultadoEventos = eventosConfig.collectEntries { nome, cfg ->
  [(nome): agruparEvento(listaRelatorio, cfg.evento, cfg.campoRetencao)]
}
// @ocultaCredoresSemIr: true oculta do totalizador R-4010/R-4020 os credores com IR (valorImpostoRenda) zerado.
ocultaCredoresSemIr = false
//? estrutura de logs
def montarLinhasTabelaEvento = { registrosEvento, nomeEvento ->
  if(!registrosEvento){
    return []
  }
  def linhasEvento = []
  if(nomeEvento == 'R2055'){
    linhasEvento = (registrosEvento ?: []).groupBy { registro ->
      [
        registro.cnpjNomeCredor,
        registro.nomeCredor,
        registro.nomeCredorSorted
      ] 
    }.collect { chave, registros ->
    //   logEstruturado('map', 'R2055', registros)
      def dado = [
        cnpjCredor: chave[0],
        credor: chave[1],
        inssAdicional: (registros?.inssAdicional?:[0]).sum(),
        inssRural: (registros?.inssRural?:[0]).sum(),
        ratRural: (registros?.ratRural?:[0]).sum(),
        senarRural: (registros?.senarRural?:[0]).sum(),
      ]
      return dado
    }
    if(linhasEvento.isEmpty()){
      return []
    }
    linhasEvento = linhasEvento.flatten()
    linhasEvento = linhasEvento
    .sort { a, b ->
      ((a.credor ?: '') <=> (b.credor ?: ''))
    }
    linhasEvento.add([
      cnpjCredor: "<b>Total</b>",
      credor: "",
      inssAdicional: (linhasEvento?.inssAdicional?:[0]).sum(),
      inssRural: (linhasEvento?.inssRural?:[0]).sum(),
      ratRural:  (linhasEvento?.ratRural?:[0]).sum(),
      senarRural: (linhasEvento?.senarRural?:[0]).sum()
    ])       
  }else if(nomeEvento == "R2010"){
    linhasEvento = (registrosEvento ?: []).groupBy { registro ->
      [
        registro.cnpjNomeCredor,
        registro.nomeCredor,
        registro.nomeCredorSorted
      ]
    }.collect { chave, registros ->
      def dado = [
        cnpjCredor: chave[0],
        credor: chave[1],
        baseInss: (registros?.baseInss?:[0]).sum(),
        valorInss: (registros?.valorInss?:[0]).sum(),
        valorSubContratados: (registros?.valorSubContratados?:[0]).sum(),
        inssAdicional: (registros?.inssAdicional?:[0]).sum()
      ]
      return dado
    }
    if(linhasEvento.isEmpty()){
      return []
    }
    linhasEvento = linhasEvento.flatten()
    linhasEvento = linhasEvento
    .sort { a, b ->
      ((a.credor ?: '') <=> (b.credor ?: ''))
    }
    linhasEvento.add([
      cnpjCredor: "<b>Total</b>",
      credor: "",
      baseInss: (linhasEvento?.baseInss?:[0]).sum(),
      valorInss: (linhasEvento?.valorInss?:[0]).sum(),
      valorSubContratados: (linhasEvento?.valorSubContratados?:[0]).sum(),
      inssAdicional: (linhasEvento?.inssAdicional?:[0]).sum()
    ])
    
  }else{
    //? aplicar o filtro por natureza de rendimento
    if(!lNaturezaRendimento.isEmpty()){
      registrosEvento = registrosEvento.findAll{el -> el.natureza in lNaturezaRendimento}
    }
    // logEstruturado('montarLinhasTabelaEvento', "${nomeEvento}", registrosEvento)
    linhasEvento = (registrosEvento ?: []).groupBy { registro ->
      [
        registro.natureza,
        // registro.classificacao
        getReceita(registro.natureza,registro.eventoReinf.equals("R-4010") ? true : false,"-")
      ]
    }.collect { chave, registros ->
      def dados = []
      registros.groupBy { itt ->
        [
          itt.cnpjCredor,
          itt.credor
        ]
      }.each { chaveCredor, registrosCredor ->
        // logEstruturado('registroMap', nomeEvento, registrosCredor)
        def dado = [
          natureza: chave[0],
          classificacao: chave[1],
          cnpjCredor: chaveCredor[0],
          credor: chaveCredor[1],
          valor: registrosCredor.valorImpostoRenda.sum(),
          valorIrBase: registrosCredor.valorImpostoRendaBaseCalculo.sum(),
        ]
        dados << dado
      }
      return dados
    }
    linhasEvento = linhasEvento.flatten()
    //TODO: regra de ocultar credores com IR zerado removida a pedido (o totalizador mostra todos os credores).
    //TODO: para voltar a ocultá-los, trocar ocultaCredoresSemIr para true (ver definição acima de montarLinhasTabelaEvento).
    if(ocultaCredoresSemIr){
      linhasEvento = linhasEvento.findAll { (it.valor ?: 0) != 0 }
    }
    linhasEvento = linhasEvento
    .sort { a, b ->
      ((a.natureza ?: '') <=> (b.natureza ?: '')) ?:
      ((a.credor ?: '') <=> (b.credor ?: ''))
    }
    if(linhasEvento.isEmpty()){
      return []
    }
    linhasEvento.add([
      natureza: "<b>Total</b>",
      classificacao: "",
      cnpjCredor: "",
      credor: "",
      valor: linhasEvento.valor.sum() ?: 0 ,
      valorIrBase:  linhasEvento.valorIrBase.sum() ?: 0
    ])
  }
  
  return linhasEvento
}

linhasR4010 = (gerar4010 && demonstrarResumoEvento) ? montarLinhasTabelaEvento(resultadoEventos.R4010, 'R4010') : []
linhasR4020 = (gerar4020 && demonstrarResumoEvento) ? montarLinhasTabelaEvento(resultadoEventos.R4020, 'R4020') : []
linhasR2055 = (gerar2055 && demonstrarResumoEvento) ? montarLinhasTabelaEvento(resultadoEventos.R2055, 'R2055') : []
linhasR2010 = (gerar2010 && demonstrarResumoEvento) ? montarLinhasTabelaEvento(resultadoEventos.R2010, 'R2010') : []

normalizarEvento = { it.replaceAll(/\-/,'') }
eventoValido = { eventoReinf -> normalizarEvento(eventoReinf) in EventoEfd }

for(linha in listaRelatorio){
  def evento = linha?.retencoesPrevidenciarias?.eventoReinf?:[]
  evento += linha?.retencoesFontes?.eventoReinf?:[]
  //? elimita os eventos que não então validos para geração
  if(!evento.any(eventoValido)){
    continue
  }
  if(!linha.retencoesFontes.isEmpty()){
    linha.retencoesFontes = linha
      .retencoesFontes
      .findAll{efd -> eventoValido(efd.eventoReinf) }
  }
  if(!linha.retencoesPrevidenciarias.isEmpty()){
    linha.retencoesPrevidenciarias = linha
      .retencoesPrevidenciarias
      .findAll{efd -> eventoValido(efd.eventoReinf) }
  }
  if(resumoPorNatureza == "N" || linha.tabelaNaturezas.isEmpty()){
    linha.tabelaNaturezas = []
  }else{
    linha.tabelaNaturezas = linha.tabelaNaturezas + [[
      natureza:           "<b>Total</b>",
      receita:            "",
      valor:              linha.tabelaNaturezas.valor.sum(),
      credores:           ""
    ]]
  }

  linha.R4010 = (gerar4010 && demonstrarResumoEvento) ? (linhasR4010 ?: []).collect{ item -> [:] + item } : []
  linha.R4020 = (gerar4020 && demonstrarResumoEvento) ? (linhasR4020 ?: []).collect{ item -> [:] + item } : []
  linha.R2055 = (gerar2055 && demonstrarResumoEvento) ? (linhasR2055 ?: []).collect{ item -> [:] + item } : []
  linha.R2010 = (gerar2010 && demonstrarResumoEvento) ? (linhasR2010 ?: []).collect{ item -> [:] + item } : []

  linha.gerar4010 = (gerar4010) ? "S" : "N"
  linha.gerar4020 = (gerar4020) ? "S" : "N"
  linha.gerar2055 = (gerar2055) ? "S" : "N"
  linha.gerar2010 = (gerar2010) ? "S" : "N"

  logEstruturadoRelatorio(linha)

  logDetalhado('inserirLinha_resumo', [
    numComprovante: linha.numComprovante,
    numeroEmpenho: linha.numeroEmpenho,
    numeroLiquidacao: linha.numeroLiquidacao,
    dataLiquidacao: linha.dataLiquidacao,
    dataPagamento: linha.dataPagamento,
    nomeCredor: linha.nomeCredor,
    retencoesPrevidenciariasQtd: linha.retencoesPrevidenciarias?.size() ?: 0,
    retencoesFontesQtd: linha.retencoesFontes?.size() ?: 0,
    gerar2010: linha.gerar2010,
    gerar2055: linha.gerar2055,
    gerar4010: linha.gerar4010,
    gerar4020: linha.gerar4020
  ])

  fonte.inserirLinha(linha)
}


// imprimirTabelaLogDinamica('R4010', linhasR4010)

def formataCpfCnpj(pCpfCnpj){
  if(pCpfCnpj != ""){
    if (pCpfCnpj.length() == 11) {
      return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}"
    } else if (pCpfCnpj.length() == 14) {
      return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}"
    }
  }
  return ""
} 

retornar fonte