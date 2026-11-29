utilitarios = Scripts.utilitarios_contabil_cloud.importar();

esquema = [
  identificadorDespesa: Esquema.caracter,
  dataBloqueio: Esquema.caracter,
  tipoBloqueio: Esquema.caracter,
  valorBloqueado: Esquema.numero,
  valorDesbloqueado: Esquema.numero,
  finalidadeBloqueio: Esquema.caracter
]

fonteBloq = Dados.dinamico.v2.novo(esquema)

p_situacaoBloqueio = parametros.p_situacaoBloqueio.selecionado.valor
p_entidade = parametros.p_entidade.selecionado.valor
p_exercicio = parametros.p_exercicio.valor
p_ordenacao = parametros.p_ordenacao.selecionado.valor
p_naturezaDespesa = parametros.p_naturezaDespesa?.selecionados?.valor?:[]
p_despesa = parametros.p_despesa?.selecionados?.valor?:[]
p_recurso = parametros.p_recurso?.selecionados?.valor?:[]

situacaoBloqueio_filtro = []
switch(p_situacaoBloqueio){
  case "TOTALMENTE_BLOQUEADO" : situacaoBloqueio_filtro = ["TOTALMENTE_BLOQUEADO"]; break;
  case "PARCIALMENTE_BLOQUEADO" : situacaoBloqueio_filtro = ["PARCIALMENTE_BLOQUEADO"]; break;
  case "AMBOS" : situacaoBloqueio_filtro = ["TOTALMENTE_BLOQUEADO","PARCIALMENTE_BLOQUEADO"]
}

//buscando bloqueio
fonteBR = Dados.contabilidade.v1.recursos.bloqueios;
camposBR = "bloqueio(finalidade, despesa(id, numero, organograma.numero, funcao.numero, subfuncao.numero, programa.numero, acao.numero, natureza.numero), situacao, valor, data, tipo.tipoBloqueio.descricao), recursoVinculo.recurso(numero,id)"
criterioBR = "bloqueio.entidade.id = $p_entidade and bloqueio.exercicio.ano = $p_exercicio"
criterioBR += (p_naturezaDespesa ? " and despesa.natureza.id in (${p_naturezaDespesa.join(',')})" : "")
criterioBR += (p_despesa ? " and bloqueio.despesa.numero in (${p_despesa.join(',')})" : "")

criterioBR += (p_recurso ? " and recursoVinculo.recurso.numero in (${p_recurso.join(',')})" : "")

ordenacaoBR = "$p_ordenacao, recursoVinculo.recurso.numero"
dadosBR = fonteBR.busca(campos:camposBR, criterio:criterioBR, ordenacao:ordenacaoBR)
dadosBR = dadosBR.findAll{it.bloqueio.situacao in situacaoBloqueio_filtro}

//alimentando fonte
percorrer(dadosBR){ibr ->
  //buscando desbloqueios
  fonteDR = Dados.contabilidade.v1.recursos.desbloqueios
  criterioDR = "desbloqueio.bloqueio.id = $ibr.bloqueio.id and recursoVinculo.recurso.id = $ibr.recursoVinculo.recurso.id"
  
  imprimir "a"
  valorDesbloqueado = fonteDR.busca(campos: "recursoVinculo.valor", criterio:criterioDR).sum{it.recursoVinculo.valor}?:0
  imprimir "b"
  numeroDespesa = ibr.bloqueio.despesa.numero
  orgao = ibr.bloqueio.despesa.organograma.numero.take(2)
  unidade = ibr.bloqueio.despesa.organograma.numero.take(5).drop(2)
  funcao = ibr.bloqueio.despesa.funcao.numero
  subfuncao = ibr.bloqueio.despesa.subfuncao.numero
  programa = ibr.bloqueio.despesa.programa.numero
  acao = ibr.bloqueio.despesa.acao.numero
  configuracoesOrcamentarias = utilitarios.configuracoesCloud(ibr.bloqueio.data.ano)
  
  idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"}
  mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa)
  natureza = ibr.bloqueio.despesa.natureza.numero ? utilitarios.formatarCampo(mascaraNaturezaDespesa, ibr.bloqueio.despesa.natureza.numero) : ""
  
  idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}
  mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);
  recurso = ibr.recursoVinculo.recurso.numero ? utilitarios.formatarCampo(mascaraRecurso, ibr.recursoVinculo.recurso.numero) : ""
  
  fonteBloq.inserirLinha(
    identificadorDespesa: "($numeroDespesa)-${orgao}.${unidade}-${funcao}.${subfuncao}-${programa}-${acao}-${natureza}-${recurso}",
    dataBloqueio: ibr.bloqueio.data.formatar('dd/MM/yyyy'),
    tipoBloqueio: ibr.bloqueio.tipo.tipoBloqueio.descricao,
    valorBloqueado: ibr.bloqueio.valor,
    valorDesbloqueado: valorDesbloqueado,
    finalidadeBloqueio: ibr.bloqueio.finalidade
  )
}

//mostrar por recurso, cada linha será um recurso

retornar fonteBloq