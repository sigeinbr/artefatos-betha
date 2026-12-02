utilitarios = Scripts.utilitarios_contabil_cloud.importar();

esquema = [
  idCredito: Esquema.inteiro,
  abreviaturaCredito: Esquema.caracter,
  descricaoCredito: Esquema.caracter,
  abreviaturaReceita: Esquema.caracter,
  descricaoReceita: Esquema.caracter,
  codigoTCE: Esquema.caracter,
  valorTotal: Esquema.numero,
  valorTributo: Esquema.numero,
  valorCorrecao: Esquema.numero,
  valorJuros: Esquema.numero,
  valorMulta: Esquema.numero,
  natureza: Esquema.caracter,
  tipoDivida: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteReceitasTributacaoExercicio = Dados.contabilidade.v1.receitasTributacaoExercicio;
fonteComposicoes = Dados.tributos.v2.parcelamentos.composicoes;
fonteDetalhes = Dados.tributos.v2.pagamentos.detalhes.valores;
fonteParcelamentos = Dados.tributos.v2.parcelamentos;
fonteReceitas = Dados.tributos.v2.parcelamentos.receitas;

pCreditoTributario = parametros.pCreditoTributario.selecionados?.valor
pReceita = parametros.pReceita.selecionados?.valor
pAno = parametros.pAno.selecionados?.valor
pContribuinte = parametros.pContribuinte.selecionados?.valor
pDataVencimento = parametros.pDataVencimento?.valor?.format("yyyy-MM-dd")
pCodigoTCE = parametros.pCodigoTCE.selecionados?.valor
pDataBase = parametros.pDataBase?.valor

if (pAno != null && !pAno.isEmpty()) {
  configuracoesOrcamentarias = utilitarios.configuracoesCloud(pAno[pAno.size()-1]);
  
  idNaturezaReceita = configuracoesOrcamentarias.find { item -> item.configuracao == "NATUREZA_RECEITA" };
    
    mascaraNaturezaReceita = "";
  
  if (idNaturezaReceita?.id) {
    mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);
  }
} else {
  configuracoesOrcamentarias = [];
  idNaturezaReceita = null;
  mascaraNaturezaReceita = "";
}


criterioDivida = "situacao not in ('PAGA', 'CANCELADA', 'SUSPENSA', 'INSCRITA_ENGLOBADA', 'INSCRITA', 'ISENTA', 'ENGLOBADA','PAGA_ENGLOBADA', 'SIMULADA', 'ELIMINADA', 'PAGA_PARCELAMENTO', 'PRESCRITA', 'REMIDA', 'ABAIXO_LIMITE')"

if(pCreditoTributario){
  criterioDivida += " and creditoTributario.id in (${pCreditoTributario.join(', ')})"
}

if(pReceita){
  criterioDivida += " and receita.id in (${pReceita.join(', ')})"
}

if(pAno){
  criterioDivida += " and ano in (${pAno.join(', ')})"
}

if(pContribuinte){
  criterioDivida += " and contribuinte.id in (${pContribuinte.join(', ')})"
}

if(pDataVencimento){
  criterioDivida += " and dataVencimento = $pDataVencimento"
}

if(pDataBase){
  parmDataBase = parametros.pDataBase?.valor?.formatar("yyyy-MM-dd")
}else{
  parmDataBase = Datas.hoje().formatar("yyyy-MM-dd")
}

dadosDividas = Dados.tributos.v2.dividas.busca(criterio: criterioDivida)

listaReceitas = []
listaReceitas = Dados.tributos.v2.creditosTributarios.receitas.busca().collect{ it }

dividasRec = []
mapDividas = [:]
mapTributo = [:]

exercicio = Datas.hoje().ano

filtroReceitasTributacaoExercicio = "exercicio.ano = $exercicio"

dadosReceitasTributacaoExercicio = fonteReceitasTributacaoExercicio.busca(criterio: filtroReceitasTributacaoExercicio,campos: "receitaOrcamentaria(natureza(numero, id, descricao)), receitaTributacao(id, descricao, tipo)").findAll{it.receitaOrcamentaria.natureza.numero}

for(itemReceitasTributacaoExercicio in dadosReceitasTributacaoExercicio) {
  chave = [
    receita: itemReceitasTributacaoExercicio.receitaTributacao.descricao,
    tipo: itemReceitasTributacaoExercicio.receitaTributacao.tipo
  ]
  mapTributo[chave] = [
    natureza: mascaraNaturezaReceita != "" ? utilitarios.formatarCampo(mascaraNaturezaReceita, itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.numero) : itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.numero,
    descricao: itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.descricao,
  ]
}

percorrer(dadosDividas){ itemDividas ->  
  
  dadosAcrescimos = []
  
  def composicao = fonteComposicoes.busca(criterio: "idDividaParcelada = $itemDividas.id", max: 1)?.getAt(0)
  def precisaCalcularAcrescimos = true;
  
  if (composicao) {
    def idParcelamento = composicao.parcelamento.id
    def parcelamento = fonteParcelamentos.busca(criterio: "id = $idParcelamento")?.getAt(0)
    if (parcelamento) {
      def situacoesAtivasOuPagas = ['ABERTO', 'QUITADO']
      def situacaoAtual = parcelamento.situacao?.valor
      
      if (situacaoAtual in situacoesAtivasOuPagas) {
        precisaCalcularAcrescimos = false;
        def composicoesMapa = fonteComposicoes.busca(criterio: "idDividaParcelada = $itemDividas.id").collectEntries{
          [
            (it.receitas.id) : [
              abreviaturaReceita: it.receitas.abreviatura,
              idCredito: it.divida.creditoTributario.id
            ]
          ]
        }
        
        def filtroReceitas = "divida.id = $itemDividas.id"
        
        if(pReceita){
          filtroReceitas += " and receita.id in (${pReceita.join(', ')})"
        }
        
        fonteReceitas.busca(criterio: filtroReceitas).each{ itemReceitas ->
          dadosAcrescimos << [
            id: itemReceitas.id,
            abreviatura: composicoesMapa[itemReceitas.idReceita]?.abreviaturaReceita ?: itemReceitas.receita.abreviatura,
            valor: itemReceitas.valorSaldoTributo - itemReceitas.valorSaldoDescontoTributo,
            total: (itemReceitas.valorSaldoTributo + itemReceitas.valorSaldoJuro + itemReceitas.valorSaldoMulta + itemReceitas.valorSaldoCorrecao) - (itemReceitas.valorSaldoDescontoTributo + itemReceitas.valorSaldoDescontoJuro + itemReceitas.valorSaldoDescontoMulta + itemReceitas.valorSaldoDescontoCorrecao),
            valorRemissao: 0.00,
            juro: itemReceitas.valorSaldoJuro - itemReceitas.valorSaldoDescontoJuro,
            multa: itemReceitas.valorSaldoMulta - itemReceitas.valorSaldoDescontoMulta,
            correcao: itemReceitas.valorSaldoCorrecao - itemReceitas.valorSaldoDescontoCorrecao,
            creditoTributario: [
              id: composicoesMapa[itemReceitas.idReceita]?.idCredito ?: itemDividas.creditoTributario.id
            ]
          ]
        }
      }
    }
  }
  
  if (precisaCalcularAcrescimos) {
    dadosAcrescimos = Dados.tributos.v2.acrescimos.dividas.calcula(parametros:["dividas": itemDividas.id, "dataBase": parmDataBase])
  }
  
  percorrer(dadosAcrescimos){ acrescimos -> 
    
    abreviatura = acrescimos.abreviatura      
    descricao = listaReceitas.findAll{it -> it.receita.abreviatura == "$abreviatura" && it.creditoTributario.id == acrescimos.creditoTributario.id}.receita.descricao.join("")
    codigoTCE = listaReceitas.findAll{it -> it.receita.abreviatura == "$abreviatura" && it.creditoTributario.id == acrescimos.creditoTributario.id}.receita.codigoTCE.join("")
    
    if(acrescimos.valor > 0){ //TRIBUTO
      valorTributo = acrescimos.valor
      chaveNatureza = [ receita: descricao, tipo: 'DIVIDA_ATIVA_TRIBUTARIA' ]
      
      if(mapTributo[chaveNatureza]){
        chave = [ receita: acrescimos.id, natureza: mapTributo[chaveNatureza]?.natureza ?: "Não vinculado" ]
      }else{
        chaveNatureza.tipo = 'DIVIDA_ATIVA_NAO_TRIBUTARIA'
        chave = [ receita: acrescimos.id, natureza: mapTributo[chaveNatureza]?.natureza ?: "Não vinculado" ]      
      }
      
      insereDadosMap(acrescimos, chave, chaveNatureza, itemDividas)
    }
    
    if(acrescimos.juro > 0){ //JUROS
      valorTributo = acrescimos.juro
      chaveNatureza = [ receita: descricao, tipo: 'JUROS_DIVIDA_ATIVA_TRIBUTARIA' ]
      
      if(mapTributo[chaveNatureza]){
        chave = [ receita: acrescimos.id, natureza: mapTributo[chaveNatureza]?.natureza ?: "Não vinculado" ]      
      }else{
        chaveNatureza.tipo = 'JUROS_DIVIDA_ATIVA_NAO_TRIBUTARIA'
        chave = [ receita: acrescimos.id, natureza: mapTributo[chaveNatureza]?.natureza ?: "Não vinculado" ]      
      }
      
      insereDadosMap(acrescimos, chave, chaveNatureza, itemDividas)
    }
    
    if(acrescimos.multa > 0){ //MULTA
      valorTributo = acrescimos.multa
      chaveNatureza = [ receita: descricao, tipo: 'MULTA_DIVIDA_ATIVA_TRIBUTARIA' ]
      
      if(mapTributo[chaveNatureza]){
        chave = [ receita: acrescimos.id, natureza: mapTributo[chaveNatureza]?.natureza ?: "Não vinculado" ]      
      }else{
        chaveNatureza.tipo = 'MULTA_DIVIDA_ATIVA_NAO_TRIBUTARIA'
        chave = [ receita: acrescimos.id, natureza: mapTributo[chaveNatureza]?.natureza ?: "Não vinculado" ]      
      }
      
      insereDadosMap(acrescimos, chave, chaveNatureza, itemDividas)
    }
    
    if(acrescimos.correcao > 0){ //CORREÇÃO
      valorTributo = acrescimos.correcao
      chaveNatureza = [ receita: descricao, tipo: 'CORRECAO_DIVIDA_ATIVA_TRIBUTARIA' ]
      
      if(mapTributo[chaveNatureza]){
        chave = [ receita: acrescimos.id, natureza: mapTributo[chaveNatureza]?.natureza ?: "Não vinculado" ]      
      }else{
        chaveNatureza.tipo = 'CORRECAO_DIVIDA_ATIVA_NAO_TRIBUTARIA'
        chave = [ receita: acrescimos.id, natureza: mapTributo[chaveNatureza]?.natureza ?: "Não vinculado" ]      
      }
      
      insereDadosMap(acrescimos, chave, chaveNatureza, itemDividas)
    }
  }  
}

def insereDadosMap(acrescimos, chave, chaveNatureza, itemDividas){
  
  chave = [
    abreviaturaReceita: acrescimos.abreviatura,  
    idCredito: itemDividas.creditoTributario.id,
    natureza: chaveNatureza
  ]
  
  if(!mapDividas[chave]){
    mapDividas[chave] = [
      idCredito: itemDividas.creditoTributario.id,
      abreviaturaCredito: itemDividas.creditoTributario.abreviatura,
      descricaoCredito: itemDividas.creditoTributario.descricao,
      abreviaturaReceita: acrescimos.abreviatura,
      descricaoReceita:  mapTributo[chaveNatureza]?.descricao ?:descricao,
      codigoTCE: codigoTCE,
      valorTotal: acrescimos.total - acrescimos.valorRemissao,
      valorTributo: valorTributo,
      natureza: mapTributo[chaveNatureza]?.natureza ?: "Não vinculado",
      tipoDivida: getTipoDivida(chaveNatureza.tipo)
    ]
  }else{
    mapDividas[chave]['valorTotal'] += acrescimos.total - acrescimos.valorRemissao
    mapDividas[chave]['valorTributo'] += valorTributo
  }
  
}

def getTipoDivida(tipo){
  
  switch(tipo){
    case 'DIVIDA_ATIVA_TRIBUTARIA': retorno = 'Dívida ativa tributária';break;
    case 'DIVIDA_ATIVA_NAO_TRIBUTARIA': retorno = 'Dívida ativa não tributária';break;
    case 'JUROS_DIVIDA_ATIVA_TRIBUTARIA': retorno = 'Juros de dívida ativa tributária';break;
    case 'JUROS_DIVIDA_ATIVA_NAO_TRIBUTARIA': retorno = 'Juros de dívida ativa não tributária';break;
    case 'MULTA_DIVIDA_ATIVA_TRIBUTARIA': retorno = 'Multa de dívida ativa tributária';break;
    case 'MULTA_DIVIDA_ATIVA_NAO_TRIBUTARIA': retorno = 'Multa de dívida ativa não tributária';break;
    case 'CORRECAO_DIVIDA_ATIVA_TRIBUTARIA': retorno = 'Correção de dívida ativa tributária';break;
    case 'CORRECAO_DIVIDA_ATIVA_NAO_TRIBUTARIA': retorno = 'Correção de dívida ativa não tributária';break;
    default: retorno = "";break;
  }
  
  return retorno
}

mapDividas = mapDividas.sort{a, b -> a.value.get('natureza') <=> b.value.get('natureza') ?: a.value.get('abreviaturaCredito') <=> b.value.get('abreviaturaCredito')}

mapDividas.each{ chave, valor ->
  
  if(pCodigoTCE && !(valor.codigoTCE in pCodigoTCE)){
    return
  }
  //imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte
