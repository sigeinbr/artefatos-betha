utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

pExercicio = parametros.pExercicio.valor
pEntidade = parametros.pEntidade.selecionado.valor
pConfiguracao = parametros.pConfiguracao.selecionado.valor
pExibirInconsistentes = parametros.pExibirInconsistentes.selecionado.valor

def Relatorio = [].toSet()

esquema = [
  // EVENTOS DA FOLHA
  idEventoFolha                            : Esquema.numero,
  numeroEventoFolha				           : Esquema.numero,
  descricaoEventoFolha			           : Esquema.caracter,
  tipoEventoFolha                          : Esquema.caracter,
  pagamentoExtraAntecipado         		   : Esquema.caracter,
  deduzValorBruto                  		   : Esquema.caracter,
  valorDeduzidoEncargos                    : Esquema.caracter,
  descricaoOrganizadorEventoFolha          : Esquema.caracter,  
  // ORGANIZADORES - RELACIONAMENTO DAS DESPESAS
  naturezaValidaOrganizadorDespesa   	   : Esquema.caracter,
  exercicioOrganizadorDespesa              : Esquema.caracter,
  numeroOrganizadorDespesa			       : Esquema.numero,
  anoOrganizadorDespesa					   : Esquema.caracter,
  descricaoOrganizadorDespesa			   : Esquema.caracter,
  numeroOrganizadorNaturezaDespesa		   : Esquema.caracter,
  descricaoOrganizadorNaturezaDespesa	   : Esquema.caracter,
  credorOrganizadorDespesa	   	   	   	   : Esquema.caracter,
  idOrganizadorDespesa	   	   	   	   	   : Esquema.numero,
  descricaoDespesaOrganizador      	   	   : Esquema.caracter,
  idOrganizadorOrganogramaDespesa	   	   : Esquema.numero,
  descricaoOrganizadorOrganogramaDespesa   : Esquema.caracter,
  numeroOrganizadorOrganogramaDespesa      : Esquema.caracter,
  vinculoOrganizadorOrganogramaDespesa     : Esquema.caracter,
  descricaoOrganizadorRecursoDespesa       : Esquema.caracter,
  numeroOrganizadorRecursoDespesa          : Esquema.caracter,
  // ORGANIZADORES - RELACIONAMENTO DAS RETENÇÕES
  idExercicioOrganizadorRetencao	       : Esquema.numero,
  descricaoTipoOrganizadorRetencao         : Esquema.caracter,
  descricaoOrganizadorRetencao	   	       : Esquema.caracter,
  tipoRetencaoOrganizador	   	   	   	   : Esquema.caracter,
  numeroOrganogramaOrganizadorRetencao     : Esquema.caracter,
  descricaoOrganogramaOrganizadorRetencao  : Esquema.caracter,
  idOrganizadorEventoRetencao	   	   	   : Esquema.numero,
  numeroOrganizadorEventoRetencao	   	   : Esquema.numero,
  descricaoOrganizadorEventoRetencao	   : Esquema.caracter,
  credorOrganizadorRetencao	   	   	       : Esquema.caracter,
  // ENCARGOS - RELACIONAMENTO DAS DESPESAS
  naturezaValidaEncargoDespesa			   : Esquema.caracter,
  descricaoDespesaEncargoDespesa	   	   : Esquema.caracter,
  numeroEncargoDespesa	   	   	   	   	   : Esquema.numero,
  anoEncargoDespesa						   : Esquema.caracter,
  descricaoEncargoNaturezaDespesa	   	   : Esquema.caracter,
  numeroEncargoNaturezaDespesa	   	   	   : Esquema.caracter,
  credorEncargoDespesa	   	   	   	   	   : Esquema.caracter,
  descricaoEncargoDespesa	   	   	   	   : Esquema.caracter,
  descricaoEncargoRecursoDespesa	   	   : Esquema.caracter,
  numeroEncargoRecursoDespesa	   	   	   : Esquema.caracter,
  descricaoEncargoOrganogramaDespesa	   : Esquema.caracter,
  numeroEncargoOrganogramaDespesa	   	   : Esquema.caracter,
  vinculoEncargoOrganogramaDespesa	   	 : Esquema.caracter,
  siaficIdentificacao                    : Esquema.caracter,
  registroValido                         : Esquema.caracter
  // ENCARGOS - RELACIONAMENTO DAS RETENÇÕES  
];

fonte = Dados.dinamico.v2.novo(esquema);

// pegando os parametros orçamentários do exercicio
idNaturezaDespesa = utilitarios.configuracoesCloud(pExercicio).find { item -> item.configuracao == "NATUREZA_DESPESA" }.id

fonteNaturezasDespesas = Dados.contabilidade.v1.naturezasDespesas;

// @CON-145547: a validação passa a ser feita pelo ID da natureza (natureza da LOA + desdobramento),
// pois o mesmo número pode existir em outra configuração (ex.: outra portaria) e a integração usa o ID.
idsNaturezasDespesasExercicio = fonteNaturezasDespesas.busca(criterio: "configuracao.id = $idNaturezaDespesa", campos: "id").collect{ it.id }.toSet()

NATUREZA_AUSENTE  = 'Natureza da despesa ausente'
NATUREZA_INVALIDA = 'Natureza de despesa inválida'
NATUREZA_VALIDA   = 'Natureza de despesa válida'

// 1.1.1 sem natureza -> ausente | 1.1.2 natureza fora da configuração em uso do exercício -> inválida | 1.1.3 -> válida
classificarNatureza = { natureza ->
  resultadoNatureza = [descricao: NATUREZA_VALIDA, valida: true]
  if (!natureza?.id) {
    resultadoNatureza = [descricao: NATUREZA_AUSENTE, valida: false]
  } else if (!idsNaturezasDespesasExercicio.contains(natureza.id)) {
    resultadoNatureza = [descricao: NATUREZA_INVALIDA, valida: false]
  }
  retornar resultadoNatureza
}

criterio = "exercicio.ano = ${pExercicio} and configuracao.entidade.id= ${pEntidade}"

//-------------------------------------INÍCIO EVENTOS DA FOLHA-------------------------------------//
if (pConfiguracao == "EVENTOS-FOLHA"){
  formatacaoBoolean  = { campo ->
    campoFormatado = "";
    if (campo == false){
      campoFormatado =  "Não";
    } else {
      campoFormatado =  "Sim";
    }
    retornar campoFormatado
  }
  
  //fonteEventoFolha = Dados.contabilidade.v1.eventoFolha;
  // @CON-138306: Foi alterada a fonte dinâmica para trazer corretamente a informação do campo descricaoOrganizadorEventoFolha
  filtroEventoFolhaOrganizadores = "eventoFolha.configuracao.entidade.id = ${pEntidade}"
  fonteEventoFolhaOrganizadores = Dados.contabilidade.v1.eventoFolhaOrganizadores;

  dadosEventoFolhaOrganizadores = fonteEventoFolhaOrganizadores.busca(criterio: filtroEventoFolhaOrganizadores, campos: "eventoFolha.descricao, eventoFolha.numero, eventoFolha.tipo, eventoFolha.pagamentoExtraAntecipado, eventoFolha.deduzValorBruto, eventoFolha.valorDeduzidoEncargos, eventoFolha.id, organizador(descricao,id)")
  percorrer (dadosEventoFolhaOrganizadores) { itemEventoFolhaOrganizadores ->
     //println "Dados evento : ${JSON.escrever(itemEventoFolhaOrganizadores)}"
    linha = [
      idEventoFolha: itemEventoFolhaOrganizadores.eventoFolha.id,
      numeroEventoFolha: itemEventoFolhaOrganizadores.eventoFolha.numero.toInteger(),
      descricaoEventoFolha: itemEventoFolhaOrganizadores.eventoFolha.descricao,
      tipoEventoFolha: itemEventoFolhaOrganizadores.eventoFolha.tipo.description,
      pagamentoExtraAntecipado: formatacaoBoolean(itemEventoFolhaOrganizadores.eventoFolha.pagamentoExtraAntecipado),
      deduzValorBruto: formatacaoBoolean(itemEventoFolhaOrganizadores.eventoFolha.deduzValorBruto),
      valorDeduzidoEncargos: formatacaoBoolean(itemEventoFolhaOrganizadores.eventoFolha.valorDeduzidoEncargos),
      descricaoOrganizadorEventoFolha: itemEventoFolhaOrganizadores.organizador.descricao,   
      siaficIdentificacao: siaficIdentificacao,
      registroValido : true
    ]  
    
    Relatorio.add(linha)    
  }
  
  /*def eventoFolhaIds = Relatorio.idEventoFolha.toSet()
  def eventosValidos = Dados.contabilidade.v1.eventoFolhaOrganizadores.busca(
    criterio: "eventoFolha.id in (${eventoFolhaIds.join(',')})",
    campos: "eventoFolha(id)"
  ).collect { it.eventoFolha.id }
  Relatorio.each { linha ->
    linha.registroValido = linha.idEventoFolha in eventosValidos  
  }*/
}
//-------------------------------------FINALIZA EVENTOS DA FOLHA-------------------------------------//

//-------------------------------------INÍCIO ORGANIZADORES - RELACIONAMENTO DAS DESPESAS-------------------------------------//
if (pConfiguracao == "ORG-RELAC-DESPESA"){
  fonteVinculoOrganogramaRelacionamentoDespesaEventoFolha = Dados.contabilidade.v1.vinculoOrganogramaRelacionamentoDespesaEventoFolha;
  dadosVinculoOrganogramaRelacionamentoDespesaEventoFolha = fonteVinculoOrganogramaRelacionamentoDespesaEventoFolha.busca(criterio: criterio, campos: "relacionamento(despesa(loa(exercicio(ano)), id, numero, acao(descricao)), natureza(id, numero, descricao),recurso(numero, descricao), credor(nome)), exercicio(ano), organizador(id, descricao), organograma(numero, descricao, id),vinculo(id, descricao),id")
  for(itemVinculoOrganogramaRelacionamentoDespesaEventoFolha in dadosVinculoOrganogramaRelacionamentoDespesaEventoFolha) { 
    
    // @CON-145547: classificação da natureza (natureza da LOA + desdobramento) do relacionamento
    naturezaRelacionamento = itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento?.natureza
    validacaoNatureza = classificarNatureza(naturezaRelacionamento)

    linha = [
      naturezaValidaOrganizadorDespesa: validacaoNatureza.descricao,
      exercicioOrganizadorDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.exercicio.ano,
      idOrganizadorDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento.despesa.id,
      numeroOrganizadorDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento.despesa.numero,
      descricaoOrganizadorDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento.despesa.acao.descricao,
      anoOrganizadorDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento.despesa.loa.exercicio.ano,
      numeroOrganizadorNaturezaDespesa: naturezaRelacionamento?.numero ?: '',
      descricaoOrganizadorNaturezaDespesa: naturezaRelacionamento?.descricao ?: '',
      credorOrganizadorDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento.credor.nome,
      idOrganizadorDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.organizador.id,
      descricaoDespesaOrganizador: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.organizador.descricao,
      idOrganizadorOrganogramaDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.organograma.id,
      descricaoOrganizadorOrganogramaDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.organograma.descricao,
      numeroOrganizadorOrganogramaDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.organograma.numero,
      vinculoOrganizadorOrganogramaDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.vinculo.descricao,
      descricaoOrganizadorRecursoDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento.recurso.descricao,
      numeroOrganizadorRecursoDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento.recurso.numero,
      siaficIdentificacao: siaficIdentificacao,
      registroValido : validacaoNatureza.valida

    ]
    Relatorio.add(linha)
    // fonte.inserirLinha(linha);
  } 
}
//-------------------------------------FINALIZA ORGANIZADORES - RELACIONAMENTO DAS DESPESAS-------------------------------------//

//-------------------------------------INÍCIO ORGANIZADORES - RELACIONAMENTO DAS RETENÇÕES-------------------------------------//
if (pConfiguracao == "ORG-RELAC-RETENÇÃO"){
  fonteEventoOrganogramaRelacionamentoRetencaoEventoFolha = Dados.contabilidade.v1.eventoOrganogramaRelacionamentoRetencaoEventoFolha;
  fonteCredorRetencao = Dados.contabilidade.v1.credorRetencao;
  
  dadosEventoOrganogramaRelacionamentoRetencaoEventoFolha = fonteEventoOrganogramaRelacionamentoRetencaoEventoFolha.busca(criterio: criterio, campos: "relacionamento(retencaoExercicio(retencao(id, descricao, tipo))), exercicio(ano), organizador(id, descricao), organograma(id, numero, descricao), evento(id, numero, descricao), id")
  
  percorrer (dadosEventoOrganogramaRelacionamentoRetencaoEventoFolha) { itemEventoOrganogramaRelacionamentoRetencaoEventoFolha ->
    idRetencao = itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.relacionamento.retencaoExercicio.retencao.id;
    filtroCredorRetencao = "retencao.id = $idRetencao"
    dadosCredorRetencao = fonteCredorRetencao.busca(criterio: filtroCredorRetencao,campos: "retencao(id), credor(nome)", primeiro:true)
    
    linha =[
      idExercicioOrganizadorRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.relacionamento.retencaoExercicio.retencao.id,
      descricaoTipoOrganizadorRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.organizador.descricao,
      descricaoOrganizadorRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.relacionamento.retencaoExercicio.retencao.descricao,
      tipoRetencaoOrganizador: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.relacionamento.retencaoExercicio.retencao.tipo,
      numeroOrganogramaOrganizadorRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.organograma.numero,
      descricaoOrganogramaOrganizadorRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.organograma.descricao,
      idOrganizadorEventoRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.evento.id,
      numeroOrganizadorEventoRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.evento.numero.toInteger(),
      descricaoOrganizadorEventoRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.evento.descricao,
      credorOrganizadorRetencao: dadosCredorRetencao.credor.nome,
      siaficIdentificacao: siaficIdentificacao,
      registroValido : true
    ]
    Relatorio.add(linha)
    // fonte.inserirLinha(linha);
  }
}

//-------------------------------------FIM ORGANIZADORES - RELACIONAMENTO DAS RETENÇÕES-------------------------------------//

//-------------------------------------INÍCIO ENCARGOS - RELACIONAMENTO DAS DESPESAS-------------------------------------//
if (pConfiguracao == "ENC-RELAC-DESPESA"){
  fonteVinculoOrganogramaRelacionamentoEncargoFolha = Dados.contabilidade.v1.vinculoOrganogramaRelacionamentoEncargoFolha;
  dadosVinculoOrganogramaRelacionamentoEncargoFolha = fonteVinculoOrganogramaRelacionamentoEncargoFolha.busca(criterio: criterio, campos: "relacionamento(despesa(loa(exercicio(ano)), acao(descricao), numero), natureza(id, numero, descricao), credor(nome), encargo(descricao), recurso(descricao, numero)), organograma(numero, descricao), vinculo(descricao)") 
  for(itemVinculoOrganogramaRelacionamentoEncargoFolha in dadosVinculoOrganogramaRelacionamentoEncargoFolha) { 
    
    // @CON-145547: classificação da natureza (natureza da LOA + desdobramento) do relacionamento
    naturezaRelacionamento = itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento?.natureza
    validacaoNatureza = classificarNatureza(naturezaRelacionamento)

    linha =[
      naturezaValidaEncargoDespesa: validacaoNatureza.descricao,
      descricaoDespesaEncargoDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento.despesa.acao.descricao,
      numeroEncargoDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento.despesa.numero,
      anoEncargoDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento.despesa.loa.exercicio.ano,
      descricaoEncargoNaturezaDespesa: naturezaRelacionamento?.descricao ?: '',
      numeroEncargoNaturezaDespesa: naturezaRelacionamento?.numero ?: '',
      credorEncargoDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento.credor.nome,
      descricaoEncargoDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento.encargo.descricao,
      descricaoEncargoRecursoDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento.recurso.descricao,
      numeroEncargoRecursoDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento.recurso.numero,
      descricaoEncargoOrganogramaDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.organograma.descricao,
      numeroEncargoOrganogramaDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.organograma.numero,
      vinculoEncargoOrganogramaDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.vinculo.descricao,
      siaficIdentificacao: siaficIdentificacao,
      registroValido : validacaoNatureza.valida
    ]
    Relatorio.add(linha)
  }
}
//-------------------------------------FINALIZA ENCARGOS - RELACIONAMENTO DAS DESPESAS-------------------------------------//

// @CON-145547 (item 1.2): "S" lista apenas naturezas ausentes/inválidas; "N" lista todas
if(pExibirInconsistentes == "S"){
  Relatorio = Relatorio.findAll{ !it.registroValido }
}

Relatorio.each{ linha -> 
  println JSON.escrever(linha)
  fonte.inserirLinha(linha); 
}

retornar fonte