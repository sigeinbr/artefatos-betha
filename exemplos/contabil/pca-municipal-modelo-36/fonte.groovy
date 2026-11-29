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
    inativosValorDevido: Esquema.numero,
    inativosValorRepassado: Esquema.numero, //CONTABIL
    pensionistasValorDevido: Esquema.numero,
    pensionistasValorRepassado: Esquema.numero //CONTABIL
  ])),
  
  //ANTERIORES
  numeroSeguradosAnterior: Esquema.numero, //CONTABIL
  patronalAnteriorRepassado: Esquema.numero, //CONTABIL
  servidorAnteriorRepassado: Esquema.numero, //CONTABIL
  inativoAnteriorRepassado: Esquema.numero, //CONTABIL
  pensionistaAnteriorRepassado: Esquema.numero //CONTABIL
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

ativos = parametros.ativos.selecionados.valor.collect{it}
if(ativos) {
  ativos = ativos.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")
}

inativos = parametros.inativos?.selecionados?.valor?.collect{it}?:""
if(inativos){
  inativos = inativos.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")
}

pensionistas = parametros.pensionistas?.selecionados?.valor?.collect{it}?:""
if(pensionistas){
  pensionistas = pensionistas.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")
}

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
    patronalValorRepassado: 0,
    ativosValorDevido: 0,
    ativosValorRepassado: 0,
    inativosValorDevido: 0,
    inativosValorRepassado: 0,
    pensionistasValorDevido: 0,
    pensionistasValorRepassado: 0,
  ]
}
imprimir mapaDadosMensal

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

//Aliquota RPPS

dadosManutencaoEstabelecimento = fonteManutencaoEstabelecimento.busca(campos: "encargosFundoPrevidencias(taxaAdministrativaContribuicaoEntidade, fundoContribuicaoEntidade, tipoPrevidencia), inicioVigencia, tetoSalarial",ordenacao: "inicioVigencia desc")

//REMUNERACOES

filtroRemuneracoes = "competencia >= '$competenciaInicial' and competencia <= '$competenciaFinal'"
dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(criterio: filtroRemuneracoes,campos: "id, tipoProcessamento, subTipoProcessamento, competencia, totalBruto, totalDesconto, valorLiquido, eventos(id, tipo, classificacaoEvento, valorReferencia, valorCalculado, codigoEvento, descricaoEvento), matricula(tipo, funcionario(previdenciaFundoPrevidencia, previdenciaFundoAssistencia, previdenciaEstadual, previdenciaFundoFinanceiro), conselheiroTutelar(previdenciaFundoPrevidencia), aposentado(previdenciaFundoPrevidencia), pensionista(previdenciaFundoPrevidencia)),matricula.codigoMatricula.numero")

//imprimir "total registro: " + dadosRemuneracoes.size()
dadosRemuneracoes = dadosRemuneracoes.findAll{s -> s.matricula.funcionario?.previdenciaFundoPrevidencia?:false == true ||
  s.matricula.conselheiroTutelar?.previdenciaFundoPrevidencia?:false == true ||
    s.matricula.aposentado?.previdenciaFundoPrevidencia?:false == true || 
      s.matricula.pensionista?.previdenciaFundoPrevidencia?:false == true
}

//imprimir "total registro após filtro: " + dadosRemuneracoes.size()
dadosSegurados = dadosRemuneracoes.groupBy{[competencia: it.competencia, tipoProcessamento: it.tipoProcessamento, subTipoProcessamento: it.subTipoProcessamento, matricula: it.matricula.codigoMatricula.numero]}
imprimir "dados segurados group by: $dadosSegurados"
percorrer (dadosRemuneracoes) { r ->
  //imprimir "r: $r"
  numeroSegurados = 0
  //Aliquota de RPPS
  aliquota = 0
  estabelecimento = dadosManutencaoEstabelecimento.find{s -> s.inicioVigencia <= r.competencia}
  percorrer(estabelecimento.encargosFundoPrevidencias){ manutencao ->
    se(manutencao.tipoPrevidencia == "PREVIDENCIA_PROPRIA"){
      aliquota = (manutencao.fundoContribuicaoEntidade + manutencao.taxaAdministrativaContribuicaoEntidade) /100;
    }
  }
  mes = Numeros.numero(r.competencia.toString().direita(2))
  
  chave = [mes: mes.toLong()]
  se(r.tipoProcessamento == "DECIMO_TERCEIRO_SALARIO"){
    chave = [mes: "13".toLong()]
    numeroSegurados = dadosSegurados.findAll{it.key.tipoProcessamento == "DECIMO_TERCEIRO_SALARIO" && it.key.subTipoProcessamento == "INTEGRAL"}.size()
  }senao{
    numeroSegurados = dadosSegurados.findAll{it.key.competencia == r.competencia && it.key.tipoProcessamento == "MENSAL" && it.key.subTipoProcessamento == "INTEGRAL"}.size()
  }
  //imprimir "numero segurados: $numeroSegurados; tipoProcessamento: $r.tipoProcessamento; competencia: $r.competencia"
  //imprimir "Competencia: $r.competencia, mes: $mes: aliquota: $aliquota; chave: $chave"
  mapaDadosMensal[chave].numeroSegurados = numeroSegurados; //mapaDadosMensal[chave].numeroSegurados+1;
  
  //BASES
  dadosBases = fonteRemuneracoes.buscaComposicoesBasesFolha(criterio: "base.classificacao in ('FUNDO_PREVIDENCIA', 'FUNDO_PREVIDENCIA_FERIAS', 'FUNDO_PREVIDENCIA_13_SALARIO')",campos: "codigoEvento, classificacaoBaseCalculo, descricaoEvento, valor",parametros:["idFolha":r.id])  
  se(dadosBases.size() > 0){
    mapaDadosMensal[chave].patronalValorDevido += Numeros.arredonda(dadosBases.sum{it.valor} * aliquota,2)
  }
  
  //EVENTOS
  eventos = r.eventos.findAll{s -> s.classificacaoEvento in ['FUNDPREV13SAL','FUNDPREV']}
  percorrer(eventos){ e ->
    valorCalculado = Numeros.arredonda(aliquota * e.valorCalculado,2)
    
    //por tipo
    se(e.classificacaoEvento == "FUNDPREV"){
      //mensal
      mapaDadosMensal[chave].ativosValorDevido += !(r.matricula.tipo in ["APOSENTADO", "PENSIONISTA"])? e.valorCalculado : 0
      mapaDadosMensal[chave].inativosValorDevido += r.matricula.tipo in ["APOSENTADO"]? e.valorCalculado : 0
      mapaDadosMensal[chave].pensionistasValorDevido += r.matricula.tipo in ["PENSIONISTA"]? e.valorCalculado : 0
      
    }
    se(e.classificacaoEvento == "FUNDPREV13SAL"){
      //decimo terceiro
      mapaDadosMensal[chave].ativosValorDevido += !(r.matricula.tipo in ["APOSENTADO", "PENSIONISTA"])? e.valorCalculado : 0
      mapaDadosMensal[chave].inativosValorDevido += r.matricula.tipo in ["APOSENTADO"]? e.valorCalculado : 0
      mapaDadosMensal[chave].pensionistasValorDevido += r.matricula.tipo in ["PENSIONISTA"]? e.valorCalculado : 0
    }
  }
}

/////////////////////// INICIO DA MONTAGEM CONSULTA CONTABIL CLOUD///////////////////

fontePagamentosVinculosLiquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
filtroPagamentosVinculosLiquidacoes = "pagamento.exercicio.ano = $exercicio and liquidacao.entidade.id = $entidadeId and pagamento.empenho.identificador ='FOLHA' and pagamento.empenho.natureza.numero like '319113%'"
dadosPagamentosVinculosLiquidacoes = fontePagamentosVinculosLiquidacoes.busca(criterio: filtroPagamentosVinculosLiquidacoes,campos: "id, valor, liquidacao(entidade(nome), camposAdicionais(padrao(mesFolha, anoFolha)), empenho(identificador)), pagamento(empenho(despesa(natureza(numero))))")

percorrer (dadosPagamentosVinculosLiquidacoes) { itemL ->
  chave = [mes:itemL.liquidacao.camposAdicionais.padrao.mesFolha.toLong()]
  
  mapaDadosMensal[chave].patronalValorRepassado +=  itemL.valor;
  
}

fonteLiquidacoes = Dados.contabilidade.v1.retencoes.liquidacoes;
filtroLiquidacoes = "retencaoVinculo.retencaoExercicio.exercicio.ano = $exercicio and liquidacao.entidade.id = $entidadeId and liquidacao.empenho.natureza.numero like '3190%'"
if(ativos){
  filtroLiquidacoes += " and retencaoVinculo.retencaoExercicio.retencao.id in ($ativos)"
}
dadosLiquidacoes = fonteLiquidacoes.busca(criterio: filtroLiquidacoes,campos: "liquidacao(id, data, valor, camposAdicionais(padrao(mesFolha))), retencaoVinculo(id, valor, vinculoOrigem(id), retencaoExercicio(retencao.id))")

percorrer (dadosLiquidacoes) { itemL ->
  
  fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;
  filtroLiquidacoesEmpenhos = "id = $itemL.liquidacao.id"
  dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(criterio: filtroLiquidacoesEmpenhos,campos: "camposAdicionais(padrao(mesFolha, anoFolha))")
  
  percorrer (dadosLiquidacoesEmpenhos) { ile ->
    
    mesFolha = ile.camposAdicionais?.padrao?.mesFolha
    
    if (!mesFolha) {
      continuar() // ou return, dependendo do contexto do percorrer
    }
    
    //imprimir "Liquidação: ${itemL.liquidacao.id} | Retenção: ${itemL.retencaoVinculo.id} | Valor: ${itemL.retencaoVinculo.valor}"
    
    //imprimir "Mes: ${mesFolha} - Valor: ${itemL.retencaoVinculo.valor}"
    chave = [mes: mesFolha.toLong()]
    
    mapaDadosMensal[chave].ativosValorRepassado += itemL.retencaoVinculo.valor;
    //imprimir "Acumulado: ${mapaDadosMensal[chave].ativosValorRepassado}"
    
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
  inativoAnteriorRepassado: 0,
  pensionistaAnteriorRepassado: 0,
  numeroSeguradosAnterior: 0
]

//imprimir "Registro: $registro"
fonte.inserirLinha(registro)

retornar fonte