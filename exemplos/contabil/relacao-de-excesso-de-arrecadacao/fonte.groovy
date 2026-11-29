def utilitarios = importar "utilitarios_contabil_cloud";
def componenteFormatacao = importar "utilitarios_formata_texto_cloud";
EncerramentoUtil = importar 'bth.contabil.utilitarios.encerramento.inicio'

// =====================================================================================
// CON-141179 - Relação de Excesso de Arrecadação
// Regra 1.1 (Até o mês - parâmetro "mes"):
//  - Exercícios anteriores (-3, -2, -1): sempre os 12 meses (quando Listar últimos 3 anos = Sim)
//  - Previsão: sempre os 12 meses
//  - Exercício de referência (arrecadado, alterações e saldos): apenas até o mês do parâmetro
//  - Listar últimos 3 anos = Não: somente o exercício de referência (colunas anteriores em branco)
// =====================================================================================

// metodo para montar a descrição dos meses
def mesPorExtenso = {
  def descricao = ""
  switch(it.toInteger()){
    case 1: descricao = "  Janeiro"; break;
    case 2: descricao = "  Fevereiro"; break;
    case 3: descricao = "  Março"; break;
    case 4: descricao = "  Abril"; break;
    case 5: descricao = "  Maio"; break;
    case 6: descricao = "  Junho"; break;
    case 7: descricao = "  Julho"; break;
    case 8: descricao = "  Agosto"; break;
    case 9: descricao = "  Setembro"; break;
    case 10: descricao = "  Outubro"; break;
    case 11: descricao = "  Novembro"; break;
    case 12: descricao = "  Dezembro"; break;
  }
  return descricao;
}

// metodo que identifica o ultimo dia do mês
def getUltimoDiaMes = { params ->
  def data = Datas.data(params.ano, params.mes.toInteger(), 1)
  data = (data + 1.mes) - 1.dia
  return data
}

// metodo que identifica o mês da programação financeira
def getMesProgramacaoFinanceira = {
  def mesProgramacao = ""
  if(it.toString().expressao(~/[A-Z]|[a-z]/).encontrouPadrao()){
    switch(it){
      case "JANUARY"  : mesProgramacao = 1; break;
      case "FEBRUARY" : mesProgramacao = 2; break;
      case "MARCH"    : mesProgramacao = 3; break;
      case "APRIL"    : mesProgramacao = 4; break;
      case "MAY"      : mesProgramacao = 5; break;
      case "JUNE"     : mesProgramacao = 6; break;
      case "JULY"     : mesProgramacao = 7; break;
      case "AUGUST"   : mesProgramacao = 8; break;
      case "SEPTEMBER": mesProgramacao = 9; break;
      case "OCTOBER"  : mesProgramacao = 10; break;
      case "NOVEMBER" : mesProgramacao = 11; break;
      case "DECEMBER" : mesProgramacao = 12; break;
    }
  }else{
    mesProgramacao = it.toInteger();
  }
  return mesProgramacao
}

// metodo para montar as linhas referente a cada um dos meses (1 a 12 + 13 = TOTAL)
def geraLinhas = {
  def mapLinhas = [:];
  for(meses in 1..13){
    mapLinhas[meses] = [ mes: meses,
                         descricaoMes: (meses != 13 ? mesPorExtenso(meses) : "TOTAL"),
                         valorExercicioAnt3: 0.0,
                         percentualExercicioAnt3: 0.0,
                         valorExercicioAnt2: 0.0,
                         percentualExercicioAnt2: 0.0,
                         valorExercicioAnt: 0.0,
                         percentualExecicioAnt: 0.0,
                         media: 0.0,
                         valorArrecadadoExercicio: 0.0,
                         percentualExercicio: 0.0,
                         valorPrevistoExercicio: 0.0,
                         saldoExercicio: 0.0,
                         valorSuplementado: 0.0,
                         saldoFinal: 0.0 ]
  }
  return mapLinhas;
}


// Monta o objeto contendo a definição da fonte de dados
esquema = [periodoEmissao: Esquema.caracter,
           exercicio: Esquema.inteiro,
           exercicioAnt: Esquema.inteiro,
           exercicioAnt2: Esquema.inteiro,
           exercicioAnt3: Esquema.inteiro,
           chaveDados: Esquema.caracter,
           listaDados: Esquema.objeto([ mes: Esquema.caracter,
                                        descricaoMes: Esquema.caracter,
                                        valorExercicioAnt3: Esquema.caracter,
                                        percentualExercicioAnt3: Esquema.caracter,
                                        valorExercicioAnt2: Esquema.caracter,
                                        percentualExercicioAnt2: Esquema.caracter,
                                        valorExercicioAnt: Esquema.caracter,
                                        percentualExecicioAnt: Esquema.caracter,
                                        media: Esquema.caracter,
                                        valorArrecadadoExercicio: Esquema.caracter,
                                        percentualExercicio: Esquema.caracter,
                                        valorPrevistoExercicio: Esquema.caracter,
                                        saldoExercicio: Esquema.caracter,
                                        valorSuplementado: Esquema.caracter,
                                        saldoFinal: Esquema.caracter ]),
           listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                              cpf: Esquema.caracter,
                                              funcao: Esquema.caracter,
                                              complemento: Esquema.caracter ]) ];

// Cria a fonte dinâmica propriamente dita
fonte = Dados.dinamico.v2.novo(esquema);


// Organiza os parâmetros inseridos pelo usuário
exercicio = parametros.exercicio?.valor?:null;
consolidado = parametros.consolidado?.selecionado?.valor?:null;
p_entidadeId = parametros.p_entidadeId?.valor?:null;
mes = parametros.mes?.selecionado?.valor?:null;               // "Até o mês"
p_recurso = parametros.p_recurso?.valor?:null;
agrupar = parametros.agrupar?.selecionado?.valor?:null;       // S = quadro único | N = um quadro por recurso
programacao = parametros.programacao?.selecionado?.valor?:null; // "Listar arrecadação dos últimos 3 anos" (S/N)
codigoAssinatura = parametros.codigoAssinatura?.valor?:null;
calcularPrevisao = parametros.calcular_previsao?.selecionado?.valor?:null; // "Calcular previsão pela"

mesLimite = mes.toInteger()
listarAnteriores = (programacao == "S")

// Regra 1.4 - Calcular previsão pela:
//  - "Programação da receita financeira" (padrão): cronograma da programação; sem programação no quadro, orçado inicial / 12
//  - "Arrecadação dos três anos anteriores": média de cada mês dos exercícios -3, -2 e -1
// Valores cadastrados na lista do parâmetro calcular_previsao:
//  PROG  = Programação da receita financeira (padrão)
//  ARREC = Arrecadação dos três anos anteriores
PREVISAO_PROGRAMACAO = "PROG"
PREVISAO_ARRECADACAO = "ARREC"
previsaoPelaMedia = (calcularPrevisao == PREVISAO_ARRECADACAO)

// Os exercícios anteriores são buscados quando forem listados OU quando forem base da previsão
buscarAnteriores = (listarAnteriores || previsaoPelaMedia)

// Declarar variável recursosSQL
def recursosSQL = null

if(p_recurso){
  if(p_recurso instanceof List){
    recursosSQL = p_recurso.collect { "'$it'" }.join(",")
  } else if(p_recurso.contains(",")){
    recursosSQL = p_recurso.split(",").collect { "'$it'" }.join(",")
  } else {
    recursosSQL = "'$p_recurso'"
  }
}

exercicioAnt = (exercicio - 1);
exercicioAnt2 = (exercicio - 2);
exercicioAnt3 = (exercicio - 3);
dataInicial = Datas.data(exercicio,1,1).format("yyyy-MM-dd");
dataFinal = getUltimoDiaMes(ano:exercicio,mes:mes).format("yyyy-MM-dd");
periodoEmissao = (mesPorExtenso(mes).trim() + "/" + exercicio);


// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

def logEstruturado = { api, etapa, payload ->
  if(mostraLog){
    println JSON.escrever([api: api, etapa: etapa, payload: payload])
  }
}

def normalizaRecursoNumero = { valor ->
  (valor ?: "").toString().replaceAll("[. ]", "").trim()
}

def montarVariacoesRecursos = { recursosBase ->
  def variacoes = []

  recursosBase.each { recurso ->
    def recursoLimpo = (recurso ?: "").toString().trim()

    if(recursoLimpo){
      variacoes << "'$recursoLimpo'"

      def recursoSemFormatacao = recursoLimpo.replaceAll("[. ]", "")
      if(recursoSemFormatacao != recursoLimpo){
        variacoes << "'$recursoSemFormatacao'"
      }

      if(!recursoLimpo.contains(".")){
        def recursoFormatado = recursoLimpo.replaceAll("(\\d{1})(\\d{3})(\\d{4})(\\d{4})", '$1.$2.$3.$4')
        if(recursoFormatado != recursoLimpo){
          variacoes << "'$recursoFormatado'"
        }
      }
    }
  }

  variacoes.unique()
}

def getRecursosRelacionadosHistorico = { recursosBase ->
  def recursosRelacionados = []
  def recursosSemRelacionamento = []

  recursosBase.each { recursoAtual ->
    def encontrouRelacionamento = false
    def recursoAtualNormalizado = normalizaRecursoNumero(recursoAtual)

    if(mapRelacRecursos instanceof Map){
      mapRelacRecursos.each { chaveRelacao, valorRelacao ->
        def numeroRelacao = (valorRelacao instanceof Map) ? (valorRelacao.numero ?: valorRelacao.numeroFormatado ?: "") : (valorRelacao ?: "")

        if(normalizaRecursoNumero(numeroRelacao) == recursoAtualNormalizado){
          recursosRelacionados << chaveRelacao.toString()
          encontrouRelacionamento = true
        }
      }
    }

    if(!encontrouRelacionamento){
      recursosSemRelacionamento << recursoAtual
    }
  }

  [relacionados: recursosRelacionados.unique(), semRelacionamento: recursosSemRelacionamento.unique()]
}


// MONTANDO MASCARAS DAS CONFIGURACOES ORCAMENTARIAS
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);

mapRelacRecursos = EncerramentoUtil.getRelacRecursos([exercicio: exercicio]);
mapRelacRecursos.each{
  logEstruturado("relacRecursos", "item", it)
}


// =====================================================================================
// ESTRUTURA DOS DADOS
// mapDados[chaveQuadro][mes] -> linha
// agrupar = S: um único quadro (CHAVE_UNICA)
// agrupar = N: um quadro por recurso
// =====================================================================================
def mapDados = [:];
def quadrosProgramados = []   // quadros (recurso ou quadro único) com programação financeira
def CHAVE_UNICA = [ numeroRecurso: "", descricaoRecurso: "" ]

def getNumeroRecursoCorrente = { numeroRecursoHistorico, exercReferencia ->
  def numeroOrigem = (numeroRecursoHistorico ?: "").toString()

  if(exercReferencia == exercicio || !(mapRelacRecursos instanceof Map) || mapRelacRecursos.size() == 0){
    return numeroOrigem
  }

  def numeroOrigemNormalizado = normalizaRecursoNumero(numeroOrigem)
  def numeroRelacionamento = numeroOrigem

  mapRelacRecursos.each { chaveRelacao, valorRelacao ->
    if(normalizaRecursoNumero(chaveRelacao) == numeroOrigemNormalizado){
      if(valorRelacao instanceof Map){
        def numeroRelacionado = (valorRelacao.numero ?: valorRelacao.numeroFormatado ?: "")
        if(numeroRelacionado){
          numeroRelacionamento = numeroRelacionado.toString()
        }
      } else if(valorRelacao){
        numeroRelacionamento = valorRelacao.toString()
      }
    }
  }

  return numeroRelacionamento
}

def getChaveRecursoMapDados = { numeroRecurso, descricaoRecurso ->
  def numeroFormatado = utilitarios.formatarCampo(mascaraRecurso, numeroRecurso)

  def chaveExistente = mapDados.keySet().find { chave ->
    normalizaRecursoNumero(chave.numeroRecurso) == normalizaRecursoNumero(numeroFormatado)
  }

  if(chaveExistente){
    return chaveExistente
  }

  return [ numeroRecurso: numeroFormatado,
           descricaoRecurso: descricaoRecurso ]
}

// Retorna a chave do quadro conforme o agrupamento
def getChave = { numeroRecurso, descricaoRecurso ->
  (agrupar == "S") ? CHAVE_UNICA : getChaveRecursoMapDados(numeroRecurso, descricaoRecurso)
}

// Soma um valor em um campo da linha do mês, se o quadro existir
def acumula = { chave, mesLinha, campo, valor ->
  def quadro = mapDados[chave]
  if(quadro && quadro[mesLinha]){
    quadro[mesLinha][campo] = quadro[mesLinha][campo] + (valor ?: 0.0)
  }
}


// CRIANDO OS QUADROS
if(agrupar == "S"){

  mapDados[CHAVE_UNICA] = geraLinhas()

}else{

  fonteRecursos = Dados.contabilidade.v1.recursos;
  camposRecursos = "configuracao(id,emUso), numeroFormatado, numero, descricao, tipo, superavitFinanceiro, recursoSuperavitFinanceiro(id,numero,numeroFormatado,superavitFinanceiro)"
  ordenacaoRecursos = "numero"

  criterioRecursos = "configuracao.id = $idRecurso.id"
  if(recursosSQL){
    def recursosBase = recursosSQL.replaceAll("'", "").split(",").collect{ it.trim() }.findAll{ it }
    criterioRecursos += " and numero in (${montarVariacoesRecursos(recursosBase).join(',')})"
  }

  dadosRecursos = fonteRecursos.busca(campos: camposRecursos,
                                      criterio: criterioRecursos,
                                      ordenacao: ordenacaoRecursos);

  for(recurso in dadosRecursos){
    logEstruturado("recursos", "item", recurso)
    def chaveMap = getChaveRecursoMapDados(recurso.numero, recurso.descricao)

    if(!mapDados[chaveMap]){
      mapDados[chaveMap] = geraLinhas()
    }
  }

}


// =====================================================================================
// PREVISÃO PELA PROGRAMAÇÃO FINANCEIRA DA RECEITA (12 meses)
// =====================================================================================
if(!previsaoPelaMedia){

fonteProgramacaoFinanceira = Dados.contabilidade.v1.programacaoFinanceiraReceitaLoa;
camposProgramacaoFinanceira = "id, cronogramaMensal(mes,valorMensal,id), cronogramaMensal.recurso(id,numero,descricao,tipo), cronogramaMensal.deducao(id,descricao,tipo)"
filtroProgramacaoFinanceira = "receita.loa.exercicio.ano = $exercicio"
if(recursosSQL){ filtroProgramacaoFinanceira += " and recurso.numero in ($recursosSQL)" }
if(p_entidadeId){ filtroProgramacaoFinanceira += " and receita.entidade.id in ($p_entidadeId)" }
logEstruturado("programacaoFinanceiraReceitaLoa", "filtro", [criterio: filtroProgramacaoFinanceira])

ordenacaoProgramacaoFinanceira = "receita.entidade.id,receita.natureza.numero,cronogramaMensal.mes,recurso.numero asc"

dadosProgramacaoFinanceira = fonteProgramacaoFinanceira.busca(campos: camposProgramacaoFinanceira,
                                                              criterio: filtroProgramacaoFinanceira,
                                                              ordenacao: ordenacaoProgramacaoFinanceira)

for(itemProgramacaoFinanceira in dadosProgramacaoFinanceira){
  logEstruturado("programacaoFinanceiraReceitaLoa", "item", itemProgramacaoFinanceira)

  def cronograma = itemProgramacaoFinanceira.cronogramaMensal
  def valorProgramacao = (cronograma.deducao?.id ? -cronograma.valorMensal : cronograma.valorMensal)
  def mesProgramacao = getMesProgramacaoFinanceira(cronograma.mes)

  def chaveMap = getChave(cronograma.recurso?.numero, cronograma.recurso?.descricao)
  if(mapDados[chaveMap]){
    if(!quadrosProgramados.contains(chaveMap)){ quadrosProgramados << chaveMap }
    acumula(chaveMap, mesProgramacao, "valorPrevistoExercicio", valorProgramacao)
  }
}

} // Fim da previsão pela programação financeira


// =====================================================================================
// RECEITAS (ARRECADADO DOS EXERCÍCIOS E ORÇADO DO EXERCÍCIO DE REFERÊNCIA)
// =====================================================================================

// Filtro de entidades (montado uma única vez)
def filtroEntidades = p_entidadeId
if(!filtroEntidades){
  filtroEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id").collect{ it.id }.join(",")
}

// Filtro de recursos por exercício (exercícios anteriores usam o relacionamento de recursos)
def getFiltroRecursoReceita = { exerc ->
  if(!recursosSQL){ return "" }

  def recursosBase = recursosSQL.replaceAll("'", "").split(",").collect{ it.trim() }.findAll{ it }
  def recursosFiltro = recursosBase

  if(exerc != exercicio && (mapRelacRecursos instanceof Map) && mapRelacRecursos.size() > 0){
    def relacaoRecursos = getRecursosRelacionadosHistorico(recursosBase)
    if(relacaoRecursos.relacionados.size() > 0){
      recursosFiltro = relacaoRecursos.relacionados
    }
  }

  return " and recurso.numero in (${montarVariacoesRecursos(recursosFiltro).join(',')})"
}

fonteReceitas = Dados.contabilidade.v1.movimentacaoContabilReceitaNatureza
camposReceitas = "id, mes, exercicio(ano), entidade(id), valorOrcado, valorOrcadoAtualizado, valorArrecadado, valorArrecadadoAteMes, naturezaReceita(tipo,numero), receita.numero, recurso(numero,descricao)";
ordenacaoReceitas = "naturezaReceita.numero,recurso.numero asc";

// Orçado anual por quadro: [chaveQuadro: [chaveReceita: valorOrcado]]
// Guardado uma vez por receita para não depender de existir movimentação em todos os meses
def orcadoAnual = [:]

def exercicioInicial = buscarAnteriores ? exercicioAnt3 : exercicio
logEstruturado("movimentacaoContabilReceitaNatureza", "faixaExercicios", [listarAnteriores: listarAnteriores, previsaoPelaMedia: previsaoPelaMedia, exercicioInicial: exercicioInicial, exercicioFinal: exercicio])

for(exerc in exercicioInicial..exercicio){

  def filtroRecurso = getFiltroRecursoReceita(exerc)

  for(meses in 1..12){

    def criteriosReceitas = "naturezaReceita.nivel = 1 and exercicio.ano = $exerc and mes = $meses" + filtroRecurso + " and entidade.id in ($filtroEntidades)"
    logEstruturado("movimentacaoContabilReceitaNatureza", "criterio", [exercicio: exerc, mes: meses, criterio: criteriosReceitas])

    def dadosReceitas = fonteReceitas.busca(campos: camposReceitas,
                                            criterio: criteriosReceitas,
                                            ordenacao: ordenacaoReceitas);

    for(receitas in dadosReceitas){
      logEstruturado("movimentacaoContabilReceitaNatureza", "item", receitas)

      def numeroRecursoCorrente = getNumeroRecursoCorrente(receitas.recurso.numero, exerc)
      def chaveMap = getChave(numeroRecursoCorrente, receitas.recurso.descricao)
      if(!mapDados[chaveMap]){ continue }

      def mesLinha = receitas.mes.toInteger()

      switch(exerc){
        case exercicioAnt3:
          acumula(chaveMap, mesLinha, "valorExercicioAnt3", receitas.valorArrecadado)
          break;
        case exercicioAnt2:
          acumula(chaveMap, mesLinha, "valorExercicioAnt2", receitas.valorArrecadado)
          break;
        case exercicioAnt:
          acumula(chaveMap, mesLinha, "valorExercicioAnt", receitas.valorArrecadado)
          break;
        case exercicio:
          // Regra 1.1: exercício de referência apenas até o mês do parâmetro
          if(mesLinha <= mesLimite){
            acumula(chaveMap, mesLinha, "valorArrecadadoExercicio", receitas.valorArrecadado)
          }
          // Orçado inicial da LOA (usado nos quadros sem programação financeira)
          if(!previsaoPelaMedia){
            if(!orcadoAnual[chaveMap]){ orcadoAnual[chaveMap] = [:] }
            def chaveReceita = "${receitas.entidade?.id}|${receitas.naturezaReceita?.numero}|${receitas.receita?.numero}|${receitas.recurso?.numero}"
            orcadoAnual[chaveMap][chaveReceita] = (receitas.valorOrcado ?: 0.0)
          }
          break;
      }

    } // Fim do for na fonte de dados

  } // Fim do for meses

} // Fim do for exercício


// =====================================================================================
// PREVISÃO - REGRA 1.4
// =====================================================================================
if(previsaoPelaMedia){

  // Arrecadação dos três anos anteriores: média aritmética de cada mês dos exercícios -3, -2 e -1
  // (não é o total arrecadado / 12)
  mapDados.each { chaveMap, linhas ->
    for(m in 1..12){
      def linha = linhas[m]
      linha.valorPrevistoExercicio = Numeros.arredonda((linha.valorExercicioAnt3 + linha.valorExercicioAnt2 + linha.valorExercicioAnt) / 3, 2)
    }
  }

}else{

  // Programação da receita financeira: quadros sem programação usam orçado inicial / 12,
  // truncando centavos e lançando a diferença em dezembro para fechar com o orçado
  orcadoAnual.each { chaveMap, receitasOrcadas ->
    if(quadrosProgramados.contains(chaveMap)){ return }
    def totalAnual = (receitasOrcadas.values().sum() ?: 0.0)
    def valorMensal = ((totalAnual / 12) * 100).toLong() / 100.0

    for(m in 1..11){
      mapDados[chaveMap][m].valorPrevistoExercicio = valorMensal
    }
    mapDados[chaveMap][12].valorPrevistoExercicio = totalAnual - (valorMensal * 11)
  }
}


// =====================================================================================
// ALTERAÇÕES ORÇAMENTÁRIAS POR EXCESSO DE ARRECADAÇÃO (até o mês do parâmetro)
// =====================================================================================
listaIdsAltOrcamentaria = [];

fonteCreditoPropOrcam = Dados.contabilidade.v1.creditoPropostaOrcamentaria;
camposCreditoPropOrcam = "creditoOrcamentario.despesa.entidade(nome, id), creditoOrcamentario(id, valor, finalidade, dataSancao, situacao, via, tipo, motivo), propostaOrcamentaria(id, titulo, subtitulo, situacao, dataEnvioLegislativo, dataSancao, dataConclusao)"

criterioCreditoPropOrcam = "(propostaOrcamentaria.dataSancao >= $dataInicial and propostaOrcamentaria.dataSancao <= $dataFinal)"
if(p_entidadeId){ criterioCreditoPropOrcam += " and creditoOrcamentario.despesa.entidade.id in ($p_entidadeId)" }

ordenacaoCreditoPropOrcam = "creditoOrcamentario.despesa.entidade.id, propostaOrcamentaria.dataSancao"

dadosCreditoPropOrcam = fonteCreditoPropOrcam.busca(campos: camposCreditoPropOrcam,
                                                    criterio: criterioCreditoPropOrcam,
                                                    ordenacao: ordenacaoCreditoPropOrcam)

for(itemCreditoPropOrcam in dadosCreditoPropOrcam){
  logEstruturado("creditoPropostaOrcamentaria", "item", itemCreditoPropOrcam)
  listaIdsAltOrcamentaria << itemCreditoPropOrcam.id
}
listaIdsAltOrcamentaria = listaIdsAltOrcamentaria.unique()

if(listaIdsAltOrcamentaria.size() > 0 ){

  for(ids in listaIdsAltOrcamentaria.collate(500)){

    idsAltOrcamentaria = ids.join(",");

    fonteOrigensCredOrcam = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;
    camposOrigensCredOrcam = "recursoVinculo(valor), recursoVinculo.recurso(id,numero,descricao,tipo), origemCreditoOrcamentarioVinculo.creditoOrcamentario(id,dataSancao),"
    camposOrigensCredOrcam += " origemCreditoOrcamentarioVinculo(id,valor,tipo,motivo), origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario(descricao,enquadramento)"

    criterioOrigensCredOrcam = "origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento = 'EXCESSO_ARRECADACAO' and origemCreditoOrcamentarioVinculo.creditoOrcamentario.id in ($idsAltOrcamentaria)"
    if(recursosSQL){ criterioOrigensCredOrcam += " and recursoVinculo.recurso.numero in ($recursosSQL)" }

    ordenacaoOrigensCredOrcam = "origemCreditoOrcamentarioVinculo.despesa.entidade.id, origemCreditoOrcamentarioVinculo.creditoOrcamentario.id, recursoVinculo.recurso.numero"

    dadosOrigensCredOrcam = fonteOrigensCredOrcam.busca(campos: camposOrigensCredOrcam,
                                                        criterio: criterioOrigensCredOrcam,
                                                        ordenacao: ordenacaoOrigensCredOrcam)

    for(itemOrigensCredOrcam in dadosOrigensCredOrcam){
      logEstruturado("origensCreditosOrcamentarios", "item", itemOrigensCredOrcam)

      def valorCreditoSuplementar = itemOrigensCredOrcam.recursoVinculo.valor
      def mesCreditoSuplementar = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao.format("MM").toInteger()

      // Regra 1.1: exercício de referência apenas até o mês do parâmetro
      if(mesCreditoSuplementar > mesLimite){ continue }

      def chaveMap = getChave(itemOrigensCredOrcam.recursoVinculo.recurso.numero,
                              itemOrigensCredOrcam.recursoVinculo.recurso.descricao)
      acumula(chaveMap, mesCreditoSuplementar, "valorSuplementado", valorCreditoSuplementar)
    }

  }

}


// =====================================================================================
// TOTAIS, PERCENTUAIS, MÉDIA E SALDOS (mesma regra para agrupar S e N)
// =====================================================================================
def percentual = { valor, total -> (valor == 0.0 || total == 0.0) ? 0.0 : ((valor / total) * 100) }
def quadroTemMovimento = [:]

mapDados.each { chaveMap, linhas ->

  def total = linhas[13]

  // Totais: anteriores e previsão somam 12 meses; exercício de referência soma até o mês do parâmetro
  for(m in 1..12){
    def linha = linhas[m]
    total.valorExercicioAnt3 += linha.valorExercicioAnt3
    total.valorExercicioAnt2 += linha.valorExercicioAnt2
    total.valorExercicioAnt  += linha.valorExercicioAnt
    total.valorPrevistoExercicio += linha.valorPrevistoExercicio
    if(m <= mesLimite){
      total.valorArrecadadoExercicio += linha.valorArrecadadoExercicio
      total.valorSuplementado += linha.valorSuplementado
    }
  }

  // Percentuais de cada exercício anterior e média dos percentuais
  for(m in 1..13){
    def linha = linhas[m]
    linha.percentualExercicioAnt3 = percentual(linha.valorExercicioAnt3, total.valorExercicioAnt3)
    linha.percentualExercicioAnt2 = percentual(linha.valorExercicioAnt2, total.valorExercicioAnt2)
    linha.percentualExecicioAnt   = percentual(linha.valorExercicioAnt, total.valorExercicioAnt)
    // % do exercício de referência: mês sobre o total arrecadado até o mês do parâmetro
    linha.percentualExercicio     = percentual(linha.valorArrecadadoExercicio, total.valorArrecadadoExercicio)
    linha.media = Numeros.arredonda((linha.percentualExercicioAnt3 + linha.percentualExercicioAnt2 + linha.percentualExecicioAnt) / 3, 2)
  }

  // Saldos cumulativos, apenas até o mês do parâmetro
  def saldoAcumulado = 0.0
  def saldoFinalAcumulado = 0.0
  for(m in 1..mesLimite){
    def linha = linhas[m]
    saldoAcumulado += (linha.valorArrecadadoExercicio - linha.valorPrevistoExercicio)
    saldoFinalAcumulado += (linha.valorArrecadadoExercicio - linha.valorPrevistoExercicio - linha.valorSuplementado)
    linha.saldoExercicio = saldoAcumulado
    linha.saldoFinal = saldoFinalAcumulado
  }
  total.saldoExercicio = saldoAcumulado
  total.saldoFinal = saldoFinalAcumulado

  quadroTemMovimento[chaveMap] = [ total.valorExercicioAnt3, total.valorExercicioAnt2, total.valorExercicioAnt,
                                   total.valorArrecadadoExercicio, total.valorPrevistoExercicio ].any{ it != 0.0 }
}


// =====================================================================================
// FORMATAÇÃO
// Colunas do exercício de referência ficam em branco após o mês do parâmetro;
// colunas dos exercícios anteriores ficam em branco quando Listar últimos 3 anos = Não.
// =====================================================================================
def formata = { valor, negrito, exibir ->
  exibir ? componenteFormatacao.textReport([desc: Numeros.arredonda(valor, 2), negrito: negrito, numero: true]) : ""
}

def formataQuadro = { linhas ->
  (1..13).collect { m ->
    def linha = linhas[m]
    def negrito = (m == 13)
    def exibeReferencia = (m == 13 || m <= mesLimite)

    [ mes: componenteFormatacao.textReport([desc: linha.mes, negrito: negrito, numero: true]),
      descricaoMes: componenteFormatacao.textReport([desc: linha.descricaoMes, negrito: negrito]),
      valorExercicioAnt3: formata(linha.valorExercicioAnt3, negrito, listarAnteriores),
      percentualExercicioAnt3: formata(linha.percentualExercicioAnt3, negrito, listarAnteriores),
      valorExercicioAnt2: formata(linha.valorExercicioAnt2, negrito, listarAnteriores),
      percentualExercicioAnt2: formata(linha.percentualExercicioAnt2, negrito, listarAnteriores),
      valorExercicioAnt: formata(linha.valorExercicioAnt, negrito, listarAnteriores),
      percentualExecicioAnt: formata(linha.percentualExecicioAnt, negrito, listarAnteriores),
      media: formata(linha.media, negrito, listarAnteriores),
      valorArrecadadoExercicio: formata(linha.valorArrecadadoExercicio, negrito, exibeReferencia),
      percentualExercicio: formata(linha.percentualExercicio, negrito, exibeReferencia),
      valorPrevistoExercicio: formata(linha.valorPrevistoExercicio, negrito, true),
      saldoExercicio: formata(linha.saldoExercicio, negrito, exibeReferencia),
      valorSuplementado: formata(linha.valorSuplementado, negrito, exibeReferencia),
      saldoFinal: formata(linha.saldoFinal, negrito, exibeReferencia) ]
  }
}


/*ASSINATURAS*/
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)


// INSERE LINHA PARA APRESENTACAO NO RELATORIO
// agrupar = N: um registro por recurso (quebra de página pelo grupo chaveDados no .jrxml),
// ocultando recursos sem movimentação nos anos analisados
mapDados.each { chaveMap, linhas ->

  if(agrupar == "S" || quadroTemMovimento[chaveMap]){

    def chaveDados = ""
    if(agrupar != "S"){
      chaveDados = (chaveMap.numeroRecurso ?: "") + (chaveMap.numeroRecurso ? " - " : "") + (chaveMap.descricaoRecurso ?: "")
    }

    def line = [ periodoEmissao: periodoEmissao,
                 exercicio: exercicio,
                 exercicioAnt: exercicioAnt,
                 exercicioAnt2: exercicioAnt2,
                 exercicioAnt3: exercicioAnt3,
                 chaveDados: chaveDados,
                 listaDados: formataQuadro(linhas),
                 listaAssinaturas: listaAssinaturas ]

    logEstruturado("relatorio", "linha", line)
    fonte.inserirLinha(line);
  }

}

retornar fonte;