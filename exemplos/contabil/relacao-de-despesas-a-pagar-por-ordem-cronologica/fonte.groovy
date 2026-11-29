utilitarios = importar "utilitarios_contabil_cloud";
siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  tipo: Esquema.caracter,
  orgao: Esquema.caracter,
  orgaoDescricao: Esquema.caracter,
  dataLiquidacao: Esquema.data,
  liquidacaoNumero: Esquema.caracter,
  empenhoNumero: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  naturezaDespesa: Esquema.caracter,
  especificacaoRecurso: Esquema.caracter,
  recurso: Esquema.caracter,
  recursoFormatado: Esquema.caracter,
  contrato: Esquema.caracter,
  categoria: Esquema.caracter,
  descricaoCategoria: Esquema.caracter,
  organogramaOrdem: Esquema.caracter,
  valorLiquidacao: Esquema.numero,
  valorAnuLiquidacao: Esquema.numero,
  descontos: Esquema.numero,
  valorPago: Esquema.numero,
  valorAPagar: Esquema.numero,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
                nome: Esquema.caracter,
                cpf: Esquema.caracter,
                funcao: Esquema.caracter,
                complemento: Esquema.caracter ])),
  siaficIdentificacao: Esquema.caracter
]

def getCategoriaContrato = { tipoCategoria ->
  categoriaContrato = "";
  switch(tipoCategoria.toUpperCase()) {
    case { it -> it.expressao(~/OBRA.*/).encontrouPadrao() }: categoriaContrato = "OBRAS"; break;
    case { it -> it.expressao(~/LOCA.*/).encontrouPadrao() }: categoriaContrato = "LOCACOES"; break;
    case { it -> it.expressao(~/COMPRA.*/).encontrouPadrao() }: categoriaContrato = "FORNECIMENTO"; break;
    case { it -> it.expressao(~/PREST.*|SERV.*|CONCESS.*/).encontrouPadrao() }: categoriaContrato = "SERVICOS"; break;
    default: categoriaContrato = "FORNECIMENTO"; break;
  }
  return categoriaContrato
}

fonte = Dados.dinamico.v2.novo(esquema)

entidades = parametros.entidades.valor
exercicio = parametros.exercicio.valor
recurso	= parametros.recurso.selecionados?.valor?:nulo;
orgao = parametros.orgao?.selecionados?.valor?:nulo;
credor = parametros.credor?.selecionados?.valor?:nulo;
categoria = parametros.categoria?.selecionado?.valor?:nulo;			
quebra_organograma = parametros.quebra_organograma.selecionado.valor;
agrupar_recurso = parametros.agrupar_recurso.selecionado.valor;
p_assinatura  = parametros.p_assinatura.valor?:nulo;
listarRestos = parametros.listarRestos.selecionado.valor;
dataFim	= parametros.dataFim.valor
dataFim	= dataFim.formatar("yyyy-MM-dd")

mapaLiquidacoes	= [:]
mapaLinha = [:]

iIdsEmpenhos = []
iIdsLiquidacoes = []
mapRecursos = [:]
mapRecursosSuperavit = [:]
mapEmpenhos = [:]

// O cadastro do recurso principal possui a referência para o respectivo
// recurso de superávit financeiro. O mapa inverso permite localizar o
// principal a partir do número do recurso de superávit.
mapRecursoPrincipalPorSuperavit = [:]
mapRecursoSuperavitPorPrincipal = [:]
mapRecursoAgrupamentoPorNumero = [:]

estagioEfetivacaoRetencao = utilitarios.estagioRetencao([exercicio: exercicio])
 
fonteRecursos = Dados.contabilidade.v1.recursos;
dadosRecursos = fonteRecursos.busca(campos: "id, numero, numeroFormatado, descricao, superavitFinanceiro, recursoSuperavitFinanceiro(id,numero, numeroFormatado, descricao) ")

dadosRecursos.each{ itemRecursos ->
  
  numeroSuperavitVinculado = itemRecursos?.recursoSuperavitFinanceiro?.numero
  
  mapRecursos[itemRecursos.id] = [
    id : itemRecursos.id,
    numero: itemRecursos.numero,
    numeroFormatado: itemRecursos.numeroFormatado, 
    descricao: itemRecursos.descricao,
    superavit: itemRecursos.superavitFinanceiro,
    recursoSuperavit: numeroSuperavitVinculado
  ]
  
  if (!itemRecursos.superavitFinanceiro && itemRecursos.recursoSuperavitFinanceiro?.id?:0 != 0){
    
    mapRecursosSuperavit[itemRecursos.recursoSuperavitFinanceiro.id] = [
      id : itemRecursos.recursoSuperavitFinanceiro.id,
      numero: itemRecursos.recursoSuperavitFinanceiro.numero,
      numeroFormatado: itemRecursos.recursoSuperavitFinanceiro.numeroFormatado, 
      descricao: itemRecursos.recursoSuperavitFinanceiro.descricao,
      numeroPrincipal: itemRecursos.numero
    ]
  }
  
  // Todo recurso aponta inicialmente para ele mesmo.
  mapRecursoAgrupamentoPorNumero[itemRecursos.numero] = itemRecursos.numero
  
  // No cadastro utilizado pelo Betha, o recurso principal referencia o
  // respectivo recurso de superávit financeiro. Ambos passam a apontar
  // para a mesma chave canônica: o número do recurso principal.
  if(numeroSuperavitVinculado){
    mapRecursoSuperavitPorPrincipal[itemRecursos.numero] = numeroSuperavitVinculado
    mapRecursoPrincipalPorSuperavit[numeroSuperavitVinculado] = itemRecursos.numero
    mapRecursoAgrupamentoPorNumero[itemRecursos.numero] = itemRecursos.numero
    mapRecursoAgrupamentoPorNumero[numeroSuperavitVinculado] = itemRecursos.numero
  }
}

// O parâmetro normalmente retorna "S"/"N", mas também são aceitos
// "SIM"/"NAO" para manter compatibilidade com outras configurações.
agruparRecursoSuperavit = (agrupar_recurso ?: "").toString().trim().toUpperCase() in ["S", "SIM"]

// Ao filtrar por recurso e solicitar o agrupamento, inclui também o recurso
// vinculado. Assim, selecionar o principal alcança o superávit e selecionar
// o superávit alcança o principal.
recursosFiltroEfetivo = recurso
if(recurso != nulo && agruparRecursoSuperavit){
  recursosFiltroEfetivo = []
  recurso.each{ numeroSelecionado ->
    recursosFiltroEfetivo << numeroSelecionado
    
    numeroSuperavit = mapRecursoSuperavitPorPrincipal[numeroSelecionado]
    if(numeroSuperavit){
      recursosFiltroEfetivo << numeroSuperavit
    }
    
    numeroPrincipal = mapRecursoPrincipalPorSuperavit[numeroSelecionado]
    if(numeroPrincipal){
      recursosFiltroEfetivo << numeroPrincipal
    }
  }
  recursosFiltroEfetivo = recursosFiltroEfetivo.unique()
}

criterioBalanceteDiario = ""
if(credor != nulo){
  credorFiltro = ("" + credor).expressao(~/[\[\]]/).substituirPor("'").replaceAll(",", "','").replaceAll(" ", "").replaceAll("'", "")
  criterioBalanceteDiario += " and empenho.credor.id  in ($credorFiltro)"
}

if(orgao != nulo){
  orgaoFiltro = ("" + orgao).expressao(~/[\[\]]/).substituirPor("'").replaceAll(",", "','").replaceAll(" ", "")
  criterioBalanceteDiario += " and despesa.organograma.numero in ($orgaoFiltro)"
}

if(recursosFiltroEfetivo != nulo){
  recursoFiltro = ("" + recursosFiltroEfetivo).expressao(~/[\[\]]/).substituirPor("'").replaceAll(",", "','").replaceAll(" ", "")
  criterioBalanceteDiario += " and (recurso.numero in ($recursoFiltro) or empenho.recursoVinculo.recurso.numero in ($recursoFiltro))";
}

//Armazena id dos empenhos que tiveram movimentação
fonteBalanceteDiarioEmpenhos = Dados.contabilidade.v1.balanceteDiarioEmpenhos;
filtroBalanceteDiarioEmpenhos = "entidade.id in ($entidades) and exercicio.ano = $exercicio and data <= $dataFim " + criterioBalanceteDiario

dadosBalanceteDiarioEmpenhos = fonteBalanceteDiarioEmpenhos.busca(criterio: filtroBalanceteDiarioEmpenhos,
                                                                  campos: "id, dataMovimentacao, empenho(id)")

dadosBalanceteDiarioEmpenhos.each{ itemBalanceteDiarioEmpenhos ->  
  iIdsEmpenhos << itemBalanceteDiarioEmpenhos.empenho.id  
}

//Armazena id das liquidações para buscar os dados 
for(ids in iIdsEmpenhos.unique().collate(50)) {
  fonteEmpenhos = Dados.contabilidade.v1.empenhos;
  camposEmpenhos = " id, data, tipo, identificador, numeroCadastro(numero), exercicio(ano), natureza(numero), recursoVinculo(recurso(id, numero, descricao, superavitFinanceiro)), ";
  camposEmpenhos += "recursoVinculoDetalhamento(recurso(id, numero, descricao, superavitFinanceiro)), credor(id, nome), despesa(organograma(organogramaPai(numero, descricao))), "
  camposEmpenhos += "contrato(numeroContratacao, anoContratacao), processoAdministrativo(numeroProcesso, anoContratacao, numeroContratacao, modalidade, contrato(numeroContratacao, anoContratacao,descricaoTipoObjeto))"
  
  dadosEmpenhos = fonteEmpenhos.busca(campos: camposEmpenhos, criterio: "entidade.id in ($entidades) and id in (${ids.join(',')})");    
  mapEmpenhos.putAll(dadosEmpenhos.groupBy{it.id});
  
  criterioLiquidacoes = "entidade.id in ($entidades) and data <= $dataFim and empenho.id in (${ids.join(',')})"  
  
  if(listarRestos == 'N'){
  	criterioLiquidacoes += " and exercicio.ano = $exercicio"
  }   
  
  fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;
  dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(campos: "id", criterio: criterioLiquidacoes)
  
  dadosLiquidacoesEmpenhos.each{ item ->
    iIdsLiquidacoes << item.id
  }
}

/*ASSINATURAS*/
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(p_assinatura)
    
/* FIM DAS ASSINATURAS */

//Mapas Auxiliares
for(ids in iIdsLiquidacoes.unique().collate(50)){
  
    camposPagto = "pagamento(id, data, valorTotalPagamento, valorTotalRetencao, baixa(valor)), "
    camposPagto += "entidade.id, liquidacao(exercicio(ano),id, numeroCadastro(numero))"
    criterioPagto = "entidade.id in ($entidades) and liquidacao.id in (${ids.join(',')})" //and pagamento.data <= $dataFim 
    
    dadosPagamentosVinculosLiquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes.busca(campos: camposPagto, criterio: criterioPagto)
    dadosPagamentosVinculosLiquidacoes.each{ itemPLiquidacoes ->
      
      if(!mapaLiquidacoes[itemPLiquidacoes.liquidacao.id]){
        mapaLiquidacoes[itemPLiquidacoes.liquidacao.id] = [valorPagamento: itemPLiquidacoes.pagamento.baixa.valor
                                                           ,valorTotalRetencao: itemPLiquidacoes.pagamento.valorTotalRetencao
                                                           ,valorAnulacao: 0]
      }else{
        mapaLiquidacoes[itemPLiquidacoes.liquidacao.id].valorPagamento += itemPLiquidacoes.pagamento.baixa.valor ;
        mapaLiquidacoes[itemPLiquidacoes.liquidacao.id].valorTotalRetencao += itemPLiquidacoes.pagamento.valorTotalRetencao;
      }      
    }
  
  // retenções das liquidações
  if(estagioEfetivacaoRetencao == "LIQUIDACAO" || estagioEfetivacaoRetencao == "INDIVIDUAL"){
    camposRetencoes = "liquidacao.entidade.id, retencaoVinculo.valor,liquidacao.id"
    criterioRetencoes = "liquidacao.entidade.id in ($entidades) and liquidacao.id in (${ids.join(',')})" //and pagamento.data <= $dataFim 
    
    dadosRetencoesLiquidacoes = Dados.contabilidade.v1.retencoes.liquidacoes.busca(campos: camposRetencoes, criterio: criterioRetencoes)
    dadosRetencoesLiquidacoes.each{ itemRetencoesLiquidacoes ->
    
      if(!mapaLiquidacoes[itemRetencoesLiquidacoes.liquidacao.id]){
        mapaLiquidacoes[itemRetencoesLiquidacoes.liquidacao.id] = [valorPagamento: 0
                                                           		   ,valorTotalRetencao: itemRetencoesLiquidacoes.retencaoVinculo.valor
                                                           		   ,valorAnulacao: 0]
      }else{        
        mapaLiquidacoes[itemRetencoesLiquidacoes.liquidacao.id].valorTotalRetencao += itemRetencoesLiquidacoes.retencaoVinculo.valor;
      }    
    }
    
    camposRetencoesAnulaLiquidacoes = "anulacao.liquidacao.entidade.id, anulacao.anulacao.valor,anulacao.liquidacao.id"
    criterioRetencoesAnulaLiquidacoes = "anulacao.liquidacao.entidade.id in ($entidades) and anulacao.liquidacao.id in (${ids.join(',')})" 
    
    dadosRetencoesAnulaLiquidacoes = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes.busca(campos: camposRetencoesAnulaLiquidacoes, criterio: criterioRetencoesAnulaLiquidacoes)
    dadosRetencoesAnulaLiquidacoes.each{ itemRetencoesAnulaLiquidacoes ->
    
      if(!mapaLiquidacoes[itemRetencoesAnulaLiquidacoes.anulacao.liquidacao.id]){
        mapaLiquidacoes[itemRetencoesAnulaLiquidacoes.anulacao.liquidacao.id] = [valorPagamento: 0
                                                           		   ,valorTotalRetencao: 0
                                                           		   ,valorAnulacao: itemRetencoesAnulaLiquidacoes.anulacao.anulacao.valor]
      }else{
        mapaLiquidacoes[itemRetencoesAnulaLiquidacoes.anulacao.liquidacao.id].valorAnulacao += itemRetencoesAnulaLiquidacoes.anulacao.anulacao.valor;
      }
    }
  }
  
  criterioAnulacoes = "anulacao.entidade.id in ($entidades)  and liquidacao.id in (${ids.join(',')})" //and anulacao.data <= $dataFim
  camposAnulacoes = "liquidacao(id, restoPagar), anulacao(data, valor)"
  
  fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
  
  dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(campos: camposAnulacoes, criterio: criterioAnulacoes)
  
  dadosLiquidacoesEmpenhos.each{ itemAnuLiquidacoes ->
    
    if(!mapaLiquidacoes[itemAnuLiquidacoes.liquidacao.id]){
      mapaLiquidacoes[itemAnuLiquidacoes.liquidacao.id] = [valorPagamento: 0
                                                           ,valorTotalRetencao: 0
                                                           ,valorAnulacao: itemAnuLiquidacoes.anulacao.valor]
    }else{
      mapaLiquidacoes[itemAnuLiquidacoes.liquidacao.id].valorAnulacao += itemAnuLiquidacoes.anulacao.valor ;
    }
  }
  
  //
  criterioLiquidacoes = "entidade.id in ($entidades) and data <= $dataFim and id in (${ids.join(',')})"
  camposLiquidacoes = "id, numeroCadastro(numero), entidade(id), exercicio(ano), restoPagar, especificacao, valor, data, empenho(id), credorDevedor(nome)"
  
  fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;
  
  dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(campos: camposLiquidacoes, criterio: criterioLiquidacoes)
  
  dadosLiquidacoesEmpenhos.each{ itemLiEmpenhos ->
    
    empenho = mapEmpenhos[itemLiEmpenhos.empenho.id][0] ?: [];
      
    idRecurso = empenho?.recursoVinculoDetalhamento?.recurso?.id?:empenho.recursoVinculo.recurso.id
    recurso = empenho?.recursoVinculoDetalhamento?.recurso?.numero?:empenho.recursoVinculo.recurso.numero
    recursoFormatado = mapRecursos[idRecurso].numeroFormatado
    
    especificacaoRecurso = empenho?.recursoVinculoDetalhamento?.recurso?.descricao?:empenho.recursoVinculo.recurso.descricao
    if (agruparRecursoSuperavit){
      dadosRecursoSuperavit = mapRecursosSuperavit[idRecurso]  
      if (dadosRecursoSuperavit) {
        recurso = dadosRecursoSuperavit.numeroPrincipal
        recursoFormatado = dadosRecursoSuperavit.numeroFormatado
        especificacaoRecurso = dadosRecursoSuperavit.descricao
      } 
    }
    
    //TIPO 1
    valorPago = 0
    valorAnu = 0
    descontos = 0
    tipo = 'LI'
    
    if(mapaLiquidacoes[itemLiEmpenhos.id]){
      valorPago = mapaLiquidacoes[itemLiEmpenhos.id].valorPagamento
      descontos = mapaLiquidacoes[itemLiEmpenhos.id].valorTotalRetencao
      valorAnu = mapaLiquidacoes[itemLiEmpenhos.id].valorAnulacao
    }
    valorAPagar = itemLiEmpenhos.valor - (valorPago + descontos + valorAnu)
    
    orgao = empenho.despesa.organograma.organogramaPai.numero.subTexto(0,2)
    
    categoriaContratos = ""
    descricaoCategoria = ""
    if (empenho.identificador == "PROCESSO"){
      categoriaContratos = getCategoriaContrato(empenho?.processoAdministrativo?.contrato?.descricaoTipoObjeto?:'')
      
      if (categoriaContratos == "FORNECIMENTO"){ descricaoCategoria = "Fornecimento de bens"}
      if (categoriaContratos == "LOCACOES"){ descricaoCategoria = "Locações"}
      if (categoriaContratos == "SERVICOS"){ descricaoCategoria = "Prestação de serviços"}
      if (categoriaContratos == "OBRAS"){ descricaoCategoria = "Realização de obras"}        
      if (categoriaContratos == "") {descricaoCategoria = "Despesas a pagar não sujeitas à ordem cronológica"}
    }  else {
      descricaoCategoria = "Despesas a pagar não sujeitas à ordem cronológica"
    }
    
    contrato = ""
    if (empenho?.processoAdministrativo?.contrato?.numeroContratacao?:"" != ""){
      contrato = empenho.processoAdministrativo.contrato.numeroContratacao + "/" + empenho.processoAdministrativo.contrato.anoContratacao
    }
    
    if(categoria != nulo){      
      if (categoria != "TODOS"){
        if (categoriaContratos != categoria) { return }
      } else {
        if (categoriaContratos == "") { return }
      }
    } 
    
    organogramaOrdem = ""
    if (quebra_organograma == "SIM") {
      organogramaOrdem = orgao
    } else {
      organogramaOrdem = ""
    }

    if(valorAPagar > 0 && itemLiEmpenhos.numeroCadastro.numero > 0){
      chave = [id: itemLiEmpenhos.id]      
      mapaLinha[chave] = [tipo: tipo,
                          orgao: orgao,
                          orgaoDescricao: empenho.despesa.organograma.organogramaPai.descricao,
                          dataLiquidacao: itemLiEmpenhos.data,,
                          liquidacaoNumero: itemLiEmpenhos.numeroCadastro.numero,
                          empenhoNumero: empenho.numeroCadastro.numero,
                          nomeCredor: empenho.credor.nome,
                          naturezaDespesa: empenho.natureza.numero,
                          especificacaoRecurso: especificacaoRecurso,
                          recurso: recurso, 
                          recursoFormatado: recursoFormatado,
                          contrato: contrato,
                          categoria: categoriaContratos,
                          descricaoCategoria: descricaoCategoria,
                          organogramaOrdem : organogramaOrdem,
                          valorLiquidacao: itemLiEmpenhos.valor,
                          valorAnuLiquidacao: valorAnu,
                          descontos: descontos,
                          valorPago: valorPago,
                          valorAPagar: valorAPagar,
                          siaficIdentificacao: siaficIdentificacao,
                          listaAssinaturas: listaAssinaturas
                         ]
    }    
  }
}

mapaLinha.each { k, linha ->
  fonte.inserirLinha([linha])
}


retornar fonte
