//Editado por pedro.correa em 27/03/2026 com base no ticket 64466 - é necessário levar em consideração a remuneração de autonomo no cálculo do valor patronal devido, mas apenas o valor de INSS do autonomo, considerando INSS + FAT apenas para os demais

/*PARA O SISTEMA CONTABIL É NECESSARIO FAZER O VALOR REPASSADO.*/
esquema = [
  unidadeGestora: Esquema.caracter,
  municipio: Esquema.caracter,
  anoExercicio: Esquema.caracter,
  nomeResponsavelElaboracao: Esquema.caracter,
  matriculaResponsavelElaboracao: Esquema.caracter,
  nomeResponsavelContabil: Esquema.caracter,
  matriculaResponsavelContabil: Esquema.caracter,
  crcContabil: Esquema.caracter,
  guardaParidade: Esquema.caracter,
  demonstrativoMensal: Esquema.lista(Esquema.objeto([
    mes: Esquema.numero,
    descricaoMes: Esquema.caracter,
    numeroSegurados: Esquema.numero,
    patronalValorDevido: Esquema.numero,
    patronalValorRepassado: Esquema.numero, //CONTABIL
    ativosValorDevido: Esquema.numero,
    ativosValorRepassado: Esquema.numero, //CONTABIL
    //inativosValorDevido: Esquema.numero,
    //inativosValorRepassado: Esquema.numero, //CONTABIL
    //pensionistasValorDevido: Esquema.numero,
    //pensionistasValorRepassado: Esquema.numero //CONTABIL
  ])),
  
  //ANTERIORES
  numeroSeguradosAnterior: Esquema.numero, //CONTABIL
  patronalAnteriorRepassado: Esquema.numero, //CONTABIL
  servidorAnteriorRepassado: Esquema.numero, //CONTABIL
  //inativoAnteriorRepassado: Esquema.numero, //CONTABIL
  //pensionistaAnteriorRepassado: Esquema.numero //CONTABIL
];

//FONTES
fonte = Dados.dinamico.v2.novo(esquema);
fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
fonteEntidade = Dados.pessoal.v2.entidade;
fonteEntidadesContabil = Dados.contabilidade.v1.entidades;
fonteManutencaoEstabelecimento = Dados.folha.v1.manutencaoEstabelecimento;
fonteRemuneracoes = Dados.folha.v1.remuneracoes;

//PARAMETROS
exercicio = parametros.exercicio.valor
entidadeId = parametros.entidade.selecionado.valor.toLong()
idResponsavelElaboracao = parametros.responsavelElaboracao?.selecionado?.valor?:0
idResponsavelContabil = parametros.responsavelContabil?.selecionado?.valor?:0
guardaParidade = parametros.guardaParidade.selecionado.valor.toBoolean()

if(guardaParidade){
  guardaParidade = "Declaro que os valores acima descritos guardam paridade com o constante nos registros contábeis."
}else{
  guardaParidade = "Não guardam paridade com o constante nos registros contábeis, conforme apontado em Notas Explicativas." 
}

competenciaInicial = Datas.data(exercicio,1,1).formatar("yyyy-MM")
competenciaFinal = Datas.data(exercicio,12,1).formatar("yyyy-MM")

//RESPONSAVEL ELABORACAO
responsavelElaboracao = fonteResponsaveis.busca(criterio: "id = $idResponsavelElaboracao",campos: "id, nome, registro, camposAdicionais.padrao.matricula", primeiro:true)

//RESPONSAVEL CONTABIL
responsavelContabil = fonteResponsaveis.busca(criterio: "id = $idResponsavelContabil",campos: "id, nome, registro, camposAdicionais.padrao.matricula", primeiro:true)

//CRIACAO DA LISTAGEM MES A MES (folha e contabil)
mapaDadosMensal = [:]
percorrer(1..13){
  se(item != 13){
    descricaoMes = Datas.data(exercicio, item, 1).nomeMes
  }senao{
    descricaoMes = "13° Salário"
  }
  mapaDadosMensal[[mes: item.toLong()]] =[
    mes: item,
    descricaoMes: descricaoMes,
    numeroSegurados: 0,
    patronalValorDevido: 0,
    patronalValorDevidoAutonomo: 0,
    patronalValorRepassado: 0,
    ativosValorDevido: 0,
    ativosValorRepassado: 0
    //inativosValorDevido: 0,
    //inativosValorRepassado: 0,
    //pensionistasValorDevido: 0,
    //pensionistasValorRepassado: 0,
  ]
}

//VALIDACAO ENTIDADE
municipio = ""
dadosEntidade = fonteEntidade.buscaEntidade(campos: "id, entityId, nome, cnpj, endereco.bairro.municipio.nome")
percorrer (dadosEntidade) { e ->
  imprimir "Dados Entidade folha: $e"
  imprimir "Id entidade selecionada: $entidadeId"
  se(e.entityId != entidadeId){
    suspender "A entidade selecionada não é igual a entidade da folha."
  }
  municipio = e.endereco?.bairro?.municipio?.nome?:""
}

//DADO ADICIONAL ENTIDADE
unidadeGestora = fonteEntidadesContabil.busca(criterio: "id = $entidadeId",campos: "id, camposAdicionais(padrao(unidade_tce))", primeiro:true)?.camposAdicionais?.padrao?.unidade_tce?:""

//Aliquota RGPS
dadosManutencaoEstabelecimento = fonteManutencaoEstabelecimento.busca(campos: "encargosGeral(percentualInssEmpregador, percentualInssEmpregadorAutonomo, percentualGilRat, fap), inicioVigencia",ordenacao: "inicioVigencia desc")

//REMUNERACOES
filtroRemuneracoes = "competencia >= '$competenciaInicial' and competencia <= '$competenciaFinal' and tipoProcessamento !='FERIAS'"
dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(criterio: filtroRemuneracoes,campos: "id, tipoProcessamento, subTipoProcessamento, competencia, totalBruto, totalDesconto, valorLiquido, eventos(id, tipo, classificacaoEvento, valorReferencia, valorCalculado, codigoEvento, descricaoEvento), matricula(tipo, funcionario(previdenciaFundoPrevidencia, previdenciaFederal, previdenciaFundoAssistencia, previdenciaEstadual, previdenciaFundoFinanceiro), conselheiroTutelar(previdenciaFederal, previdenciaFundoPrevidencia), aposentado(previdenciaFundoPrevidencia), pensionista(previdenciaFundoPrevidencia), codigoMatricula.numero)")

imprimir "total registro: " + dadosRemuneracoes.size()
dadosRemuneracoes = dadosRemuneracoes.findAll{s -> (s.matricula.funcionario?.previdenciaFederal?:false) == true ||
  (s.matricula.conselheiroTutelar?.previdenciaFederal?:false) == true || s.matricula.tipo == "AUTONOMO"
}

imprimir "total registro após filtro: " + dadosRemuneracoes.size()
dadosSegurados = dadosRemuneracoes.groupBy{[competencia: it.competencia, tipoProcessamento: it.tipoProcessamento, subTipoProcessamento: it.subTipoProcessamento, matricula: it.matricula.codigoMatricula.numero]}
imprimir "dados segurados group by: $dadosSegurados"
percorrer (dadosRemuneracoes) { r ->
  numeroSegurados = 0
  //Aliquota de RPPS
  aliquota = 0
  estabelecimento = dadosManutencaoEstabelecimento.find{s -> s.inicioVigencia <= r.competencia}
  
  mes = Numeros.numero(r.competencia.toString().direita(2))
  
  chave = [mes: mes.toLong()]
  se(r.tipoProcessamento == "DECIMO_TERCEIRO_SALARIO"){
    chave = [mes: "13".toLong()]
    numeroSegurados = dadosSegurados.findAll{it.key.tipoProcessamento == "DECIMO_TERCEIRO_SALARIO" && it.key.subTipoProcessamento == "INTEGRAL"}.size()
  }senao{
    numeroSegurados = dadosSegurados.findAll{it.key.competencia == r.competencia && it.key.tipoProcessamento == "MENSAL" && it.key.subTipoProcessamento == "INTEGRAL"}.size()
  }
  //imprimir "Competencia: $r.competencia, mes: $mes: aliquota: $aliquota; chave: $chave"
  mapaDadosMensal[chave].numeroSegurados = numeroSegurados; //mapaDadosMensal[chave].numeroSegurados+1;
  
  //BASES
  //'INSS_FERIAS'
  dadosBases = fonteRemuneracoes.buscaComposicoesBasesFolha(criterio: "base.classificacao in ('INSS','INSS_FERIAS', 'INSS_13_SALARIO')",campos: "codigoEvento, classificacaoBaseCalculo, descricaoEvento, valor",parametros:["idFolha":r.id])
  se(dadosBases.size() > 0){
    se(r.matricula.tipo != "AUTONOMO"){
      mapaDadosMensal[chave].patronalValorDevido += dadosBases.sum{it.valor}
    }senao{
      mapaDadosMensal[chave].patronalValorDevidoAutonomo += dadosBases.sum{it.valor}
    }
  }
  
  //EVENTOS
  eventos = r.eventos.findAll{s -> s.classificacaoEvento in ['INSS','INSS13SAL']}
  percorrer(eventos){ e ->
    valorCalculado = Numeros.trunca(aliquota * e.valorCalculado,2)
    
    //por tipo
    se(e.classificacaoEvento == "INSS"){
      //mensal
      mapaDadosMensal[chave].ativosValorDevido += !(r.matricula.tipo in ["APOSENTADO", "PENSIONISTA"])? e.valorCalculado : 0
      //mapaDadosMensal[chave].inativosValorDevido += r.matricula.tipo in ["APOSENTADO"]? e.valorCalculado : 0
      //mapaDadosMensal[chave].pensionistasValorDevido += r.matricula.tipo in ["PENSIONISTA"]? e.valorCalculado : 0
      
    }
    se(e.classificacaoEvento == "INSS13SAL"){
      //decimo terceiro
      mapaDadosMensal[chave].ativosValorDevido += !(r.matricula.tipo in ["APOSENTADO", "PENSIONISTA"])? e.valorCalculado : 0
      //mapaDadosMensal[chave].inativosValorDevido += r.matricula.tipo in ["APOSENTADO"]? e.valorCalculado : 0
      //mapaDadosMensal[chave].pensionistasValorDevido += r.matricula.tipo in ["PENSIONISTA"]? e.valorCalculado : 0
    }
  }
}

aliquota = (estabelecimento.encargosGeral.percentualInssEmpregador + Numeros.trunca( (estabelecimento.encargosGeral.fap * estabelecimento.encargosGeral.percentualGilRat),2)) /100
percentualINSS = estabelecimento.encargosGeral.percentualInssEmpregador 
fapRat = Numeros.trunca( (estabelecimento.encargosGeral.fap * estabelecimento.encargosGeral.percentualGilRat),2)
percorrer(1..13){
  se(item != 13){
    descricaoMes = Datas.data(exercicio, item, 1).nomeMes
  }senao{
    descricaoMes = "13° Salário"
  }
  
  baseINSS = mapaDadosMensal[[mes: item.toLong()]].patronalValorDevido + mapaDadosMensal[[mes: item.toLong()]].patronalValorDevidoAutonomo
  valorINSS = Numeros.trunca(baseINSS * percentualINSS/100,2)
  valorFAT = Numeros.trunca(mapaDadosMensal[[mes: item.toLong()]].patronalValorDevido * fapRat/100,2)
  mapaDadosMensal[[mes: item.toLong()]].patronalValorDevido = (valorINSS + valorFAT)
}

/////////////////////// INICIO DA MONTAGEM CONSULTA CONTABIL CLOUD///////////////////

//Buscando pagamentos do RGPS//
fontePagamentosVinculosLiquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
filtroPagamentosVinculosLiquidacoes = "pagamento.exercicio.ano = $exercicio and liquidacao.entidade.id = $entidadeId and pagamento.empenho.identificador ='FOLHA' and pagamento.empenho.natureza.numero like '319013%'"
dadosPagamentosVinculosLiquidacoes = fontePagamentosVinculosLiquidacoes.busca(criterio: filtroPagamentosVinculosLiquidacoes,campos: "pagamento.valorTotalPagamento,pagamento.numeroCadastro.numero,pagamento.baixa.valor,pagamento.baixa.transacaoFinanceiraExercicio.situacao,id, valor, liquidacao(entidade(nome,id), camposAdicionais(padrao(mesFolha, anoFolha)), empenho(identificador)), pagamento(id,empenho(despesa(natureza(numero))))")

percorrer (dadosPagamentosVinculosLiquidacoes) { itemL ->
  
  //Buscando anulação de pagamentos
  fonteVinculosPagamentosLiquidacoes = Dados.contabilidade.v1.anulacoes.vinculosPagamentosLiquidacoes;
  
  filtroVinculosPagamentosLiquidacoes = "pagamentoLiquidacao.pagamento.id = $itemL.pagamento.id"
  
  //and pagamentoLiquidacao.entidade.id = $entidadeId  and pagamentoLiquidacao.pagamento.empenho.natureza.numero like '319013%"
  //anulacaoPagamento.pagamento.exercicio.ano = $exercicio and  '"
  
  dadosVinculosPagamentosLiquidacoes = fonteVinculosPagamentosLiquidacoes.busca(criterio: filtroVinculosPagamentosLiquidacoes,campos: "pagamentoLiquidacao.pagamento.numeroCadastro.numero,anulacaoPagamento(valorAnulacaoBaixa, numeroCadastro(numero)), pagamentoLiquidacao(liquidacao(id, empenho(numero), numeroCadastro(numero), camposAdicionais(padrao(mesFolha))))")
  totalAnulacao = dadosVinculosPagamentosLiquidacoes.collect{it}.sum{it.anulacaoPagamento.valorAnulacaoBaixa}?:0
  
  chave = [mes:itemL.liquidacao.camposAdicionais.padrao.mesFolha.toLong()]
  mapaDadosMensal[chave].patronalValorRepassado +=  (itemL.pagamento.baixa.valor - totalAnulacao);
  //}
}

//Buscando para compor parte de pagamento de Segurado//
mapaLiq = [:]
fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;

filtroLiquidacoesEmpenhos = "entidade.id = $entidadeId and exercicio.ano = $exercicio"
// and empenho.identificador = 'FOLHA'
dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(criterio: filtroLiquidacoesEmpenhos,campos: "entidade(id, nome), exercicio(ano), numeroCadastro(numero), camposAdicionais(padrao(mesFolha, anoFolha)), empenho(empenhoPrincipal(identificador))")

percorrer (dadosLiquidacoesEmpenhos) { itemLE ->
  chave = [liq:itemLE.numeroCadastro.numero,
           entidade:itemLE.entidade.id]
  
  se(!mapaLiq[chave]){
    mapaLiq[chave] = [
      mes:  itemLE.camposAdicionais?.padrao?.mesFolha
    ]
  }
}

mapaExtra = [:]

fonteOrigensClassificacoesDespesasExtras = Dados.contabilidade.v1.origensClassificacoesDespesasExtras;
dadosOrigensClassificacoesDespesasExtras = fonteOrigensClassificacoesDespesasExtras.busca(campos: "classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero,classificacaoDespesaExtra.valor, liquidacaoOrigem(numeroCadastro(numero)), classificacaoDespesaExtra(retencao(descricao), despesaExtra(paga, baixa(data), numeroCadastro(numero)), entidade(nome, id))")

dadosOrigensClassificacoesDespesasExtras = dadosOrigensClassificacoesDespesasExtras.findAll{s -> s.classificacaoDespesaExtra.despesaExtra.baixa.data.ano == exercicio && s.classificacaoDespesaExtra.despesaExtra.paga == true }.unique{it.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero} 

percorrer (dadosOrigensClassificacoesDespesasExtras) { itemR ->
  chave = [liq:itemR.liquidacaoOrigem.numeroCadastro.numero,
           entidade:itemR.classificacaoDespesaExtra.entidade.id]
  //chave = [numero:itemR.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero]
  se(itemR.classificacaoDespesaExtra.despesaExtra.paga == true && itemR.classificacaoDespesaExtra.retencao.descricao.minusculo.expressao(~/inss/).encontrouPadrao()){
    //   imprimir "itemR: $itemR.liquidacaoOrigem.numeroCadastro.numero"
    se(!mapaExtra[chave]){
      mapaExtra[chave] = [
        numero: itemR.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero,
        retencao:  itemR.classificacaoDespesaExtra.retencao.descricao,
        valorPago: itemR.classificacaoDespesaExtra.valor,
        //mes:  mapaLiq[chave].mes //DEU ERRO AQUI
        mes: mapaLiq[chave]?.mes
      ]
    }senao{
      mapaExtra[chave].valorPago += itemR.classificacaoDespesaExtra.valor
    }
  }
}

mapaExtra.each{k,v ->
  /*chave = [mes:v.mes.toLong()]
mapaDadosMensal[chave].ativosValorRepassado +=  v.valorPago;*/
  se (v.mes != null) {
    chave = [mes: v.mes.toLong()]
    mapaDadosMensal[chave].ativosValorRepassado += v.valorPago
  }
}

//INSERIR DADOS NA FONTE COM OS VALORES DE TOTAL
demonstrativoMensal = []
mapaDadosMensal.each{ k, v ->
  demonstrativoMensal << v
}

registro = [
  unidadeGestora: unidadeGestora,
  municipio: municipio,
  anoExercicio: exercicio.toString(),
  matriculaResponsavelElaboracao: responsavelElaboracao?.camposAdicionais?.padrao?.matricula?:"",
  nomeResponsavelElaboracao: responsavelElaboracao?.nome?:"",
  nomeResponsavelContabil:responsavelContabil?.nome?:"",
  matriculaResponsavelContabil: responsavelContabil?.camposAdicionais?.padrao?.matricula?:"",
  crcContabil: responsavelContabil?.registro?:"",
  guardaParidade: guardaParidade,
  demonstrativoMensal: demonstrativoMensal,
  patronalAnteriorRepassado: 0,
  servidorAnteriorRepassado: 0,
  //inativoAnteriorRepassado: 0,
  //pensionistaAnteriorRepassado: 0,
  numeroSeguradosAnterior: 0
]

fonte.inserirLinha(registro)

retornar fonte