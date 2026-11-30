competencia = parametros.competencia.valor
dataPagamento = parametros.dataPagamento.valor
tipoProcessamentoParam = parametros.tipoProcessamento.selecionados
subTipoProcessamentoParam = parametros.subTipoProcessamento.selecionados
selecaoAvancadaParam = parametros.selecaoAvancada.selecionado
matriculasParam = parametros.filtroMatriculas?.selecionados?:[]

matriculasIds = []
tipoProcessamento = []
subTipoProcessamento = []

se(selecaoAvancadaParam != null){
  selecaoAvancadaParam = "id in (${(""+selecaoAvancadaParam).substituir("[","").substituir("]","")})"
}senao{
  selecaoAvancadaParam = ""
}


se(matriculasParam.size() > 0){
  percorrer(matriculasParam){ m ->
    matriculasIds << Numeros.numero(""+m)
  }
}senao{
  matriculasIds = nulo
}


percorrer(tipoProcessamentoParam){ p ->
  tipoProcessamento << p.valor
}

percorrer(subTipoProcessamentoParam){ p ->
  subTipoProcessamento << p.valor
}

getValorDecimal = { num ->
  imprimir "getValorDecimal: $num"
  num = Numeros.arredonda(num,2)
  num = (""+num)//.substituir(".",",")
  retornar num
}

//DATA INICIAL
ano = Numeros.numero((""+competencia).esquerda(4))
mes = Numeros.numero((""+competencia).direita(2))
dataInicialDate = Datas.data(ano, mes,1)

//ULTIMO DIA
ultimoDia = dataInicialDate + 1.mes - 1.dia
vigenciaHistorico = ultimoDia.formatar("yyy-MM-dd") + 'T00:00:00.000'

//PERCENTUAL FUNDO
fonteManutencaoEstabelecimento = Dados.folha.v2.manutencaoEstabelecimento;
filtroManutencaoEstabelecimento = "inicioVigencia <= '$competencia'"
percentualFundo = fonteManutencaoEstabelecimento.busca(ordenacao:"inicioVigencia desc",criterio: filtroManutencaoEstabelecimento,campos: "encargosFundoPrevidencias(tipoPrevidencia, fundoContribuicaoEntidade), inicioVigencia", primeiro: true).encargosFundoPrevidencias.find{s -> s.tipoPrevidencia == 'PREVIDENCIA_PROPRIA'}?.fundoContribuicaoEntidade?:0

imprimir "Percentual fundo: $percentualFundo"


//REMUNERACOES
fonteRemuneracoes = Dados.folha.v2.remuneracoes;

filtroRemuneracoes = Criterio.onde("matricula.id").contidoEm(matriculasIds).
  e("competencia").igual(competencia.toString()).
  e("tipoProcessamento").contidoEm(tipoProcessamento).
  e("subTipoProcessamento").contidoEm(subTipoProcessamento).
  e("dataPagamento").igual(dataPagamento?.formatar("yyyy-MM-dd"),[delimitador: "'"])

imprimir "Filtro remuneracoes: $filtroRemuneracoes"
imprimir "selecao Avançada: $selecaoAvancadaParam; vigencia: $vigenciaHistorico"

dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(criterio: filtroRemuneracoes,campos: "codigoMatricula(numero, contrato), matricula(pessoa(nome, cpf, id), id, tipo, situacao, organograma(id, numero, descricao), rendimentoMensal), id, tipoProcessamento, subTipoProcessamento, competencia, dataPagamento, eventos(id, tipo, configuracaoEventoId, valorReferencia, valorCalculado, codigoEvento, descricaoEvento, classificacaoEvento), totalBruto, totalDesconto, valorLiquido, totalBaseCalculoFundoPrev, totalBaseCalculoFundoPrev13Salario",parametros:["selecaoAvancada":selecaoAvancadaParam, "vigenciaHistoricaSelecao": vigenciaHistorico])
dadosRemuneracoes = dadosRemuneracoes.findAll{q -> q.eventos.findAll{s -> s.classificacaoEvento in ['FUNDPREV13SAL', 'FUNDPREV']}}


mapa =[:]

percorrer (dadosRemuneracoes) { r ->
  imprimir r
  ano = r.competencia.toString().esquerda(4)
  mes = r.competencia.toString().direita(2)
  
  
  
  //BUSCA CONTRIBUICAO
  valorContribuicao = r.eventos?.findAll{s -> s.classificacaoEvento in ['FUNDPREV13SAL', 'FUNDPREV']}?.sum(0,{it.valorCalculado})?:0
  
  valorOrgao = Numeros.arredonda(valorContribuicao * percentualFundo /100,2)
  //BUSCA BASE
  dadosBases = fonteRemuneracoes.buscaComposicoesBasesFolha(criterio: "base.classificacao in ('FUNDO_PREVIDENCIA','FUNDO_PREVIDENCIA_13_SALARIO', 'FUNDO_PREVIDENCIA_FERIAS')",campos: "codigoEvento, valor, descricaoEvento",parametros:["idFolha":r.id])
  
  valorBase = dadosBases?.sum(0, {it.valor})?:0
  
  imprimir "ValorContribuicao: $valorContribuicao; valorBase: $valorBase"
  
  chave = [matriculaId: r.matricula.id, competencia: r.competencia]
  se(mapa[chave]){
    //mapa[chave].valorBase += valorBase
    mapa[chave].valorContribuicao += valorContribuicao
    mapa[chave].valorOrgao += valorOrgao
  }senao{
    mapa[chave] = [
      matricula: r.codigoMatricula.numero,
      nome: r.matricula.pessoa.nome,
      ano: ano,
      mes: mes,
      remuneracao: r.matricula.rendimentoMensal,
      valorContribuicao: valorContribuicao, //valor do movimento da classificacao do evento de fundo previdencia
      valorOrgao: valorOrgao,
      valorCusto: 0.00,
      fontePagadora: parametros.fontePagadora.valor
    ]
  }
}

arquivo = Arquivo.novo("siprev${competencia.toString().replace("-","")}.txt",'csv',[delimitador:";"])

se(parametros.header.selecionado.valor == "SIM"){
  arquivo.escrever("matricula; nome; ano; mes; remuneracao; vlr contribuicao; vlr orgao; vlr custo; fonte pag")
  arquivo.novaLinha()
}

mapa.each{ k,v ->
  arquivo.escrever(v.matricula)
  arquivo.escrever(v.nome)
  arquivo.escrever(v.ano)
  arquivo.escrever(v.mes)
  arquivo.escrever(getValorDecimal(v.remuneracao))
  arquivo.escrever(getValorDecimal(v.valorContribuicao))
  arquivo.escrever(getValorDecimal(v.valorOrgao))
  arquivo.escrever(getValorDecimal(v.valorCusto))
  arquivo.escrever(v.fontePagadora)
  arquivo.novaLinha()
}

se(mapa.size() > 0){
  Resultado.arquivo(arquivo, "sisprev${competencia.toString().replace("-","")}.txt")
}
