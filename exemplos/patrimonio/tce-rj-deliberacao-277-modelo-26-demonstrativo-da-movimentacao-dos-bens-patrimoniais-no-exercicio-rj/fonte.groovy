//editado por pedro.correa em 16/04/2026 com base no ticket 64966 - precisei paginar a busca em períodos de 1 mes para melhorar a performance
//editado por pedro.henrique2 em 18/05/2026 com base no ticket 65669 - foi verificado que a aquisição estava pegando o campo vlAquisicao ao invés do vlMovimento e também o estorno estava origem 'reavaliação', trocado pra aquisição e também adicionado o filtro de só trazer transferências que envolvam entidades diferentes ou grupos de tipos diferentes
//editado por pedro.correa em 12/06/2026 - adicionado parâmetro para controlar se quer que venham transferências que impactam em saldo ou não

// ========================
// ESQUEMA
// ========================
esquema = [
  respPatriNome: Esquema.caracter,
  respPatriMatricula: Esquema.caracter,
  respContNome: Esquema.caracter,
  respContMatricula: Esquema.caracter,
  respContCRC: Esquema.caracter,
  dataLimite: Esquema.caracter,
  tipo: Esquema.caracter,
  valorInicial: Esquema.numero,
  valorAquisicoes: Esquema.numero,
  valorReavaliacoes: Esquema.numero,
  valorBaixas: Esquema.numero,
  valorDepreciacoes: Esquema.numero,
  linhas: Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema)

// ========================
// PARÂMETROS
// ========================
dataLimite = parametros.dataLimite.valor ?: Datas.hoje()
entidade = parametros.entidade.selecionado.valor
responsavelPatrimonio = parametros.responsavelPatrimonio.selecionado.valor
responsavelContabilidade = parametros.responsavelContabilidade.selecionado.valor
bens = parametros.bens?.selecionados?.valor ?: nulo
trazerTransferencia = parametros.trazerTransferencia.selecionado.valor

// ========================
// VARIÁVEIS
// ========================
dataInicial = Datas.data(dataLimite.ano,1,1)
//dataParametro = dataLimite.formatar('yyyy-MM-dd 23:59:59')

// ========================
// RESPONSÁVEIS
// ========================
respPatriNome = ""
respPatriMatricula = ""
respContNome = ""
respContMatricula = ""
respContCRC = ""

//Busca dos responsáveis
fonteResponsaveis = Dados.patrimonio.v1.pessoas.responsaveis;
dadosResponsaveis = fonteResponsaveis.busca(criterio: "id in ($responsavelPatrimonio, $responsavelContabilidade)", campos: "id, matricula, complementoFuncao, pessoa(nome)")

percorrer (dadosResponsaveis) { resp ->  
  se("" + resp.id == "" + responsavelPatrimonio){
    respPatriNome = resp.pessoa.nome
    respPatriMatricula = resp.matricula
  }
  se("" + resp.id == "" + responsavelContabilidade){
    respContNome = resp.pessoa.nome
    respContMatricula = resp.matricula
    respContCRC = resp.complementoFuncao
  }
}

//========================================================
// vendo qual a data da aquisição mais antiga da entidade
//========================================================
fonteBens = Dados.patrimonio.v1.bens;
dadosBens = fonteBens.busca(campos: "dataAquisicao", criterio:"entidade.id = $entidade and dataAquisicao <= ${dataLimite.format('yyyy-MM-dd')}")

dataMinima = dadosBens.min{it.dataAquisicao}.dataAquisicao
inicioPeriodo = Datas.data(dataMinima.ano,dataMinima.mes,1)

// ========================
// PROCESSAMENTO
// ========================
mapRelatorio = [:]
linhas = 0

//fazendo buscas quebradas em blocos de até 5 meses cada
percorrer(enquanto:{inicioPeriodo <= dataLimite}){
  fimPeriodo = inicioPeriodo + 1.mes - 1.dia
  fimPeriodo = fimPeriodo > dataLimite ? dataLimite : fimPeriodo
  
  // ========================
  // MOVIMENTOS (ENXUTO)
  // ========================
  camposMov = "id, dhMovimento, vlMovimento, bem.bemValores.vlAquisicao, baixa.dhBaixa, vlLiquidoAnterior, origem, bem(entidade(nomeMunicipio, nomeEstado, cep, cnpj, telefone, nome, endereco, numero, bairro), bemValores(vlLiquidoContabil)), tipoReavaliacao(variacao), estorno(id), grupoBem(id, tipoBem(classificacao), descricao), transferencia(id, tipoTransferencia.classificacao)";
  criterioMov = "bem.entidade.id = $entidade and dhMovimento >= '${inicioPeriodo.format('yyyy-MM-dd')} 00:00:00' and dhMovimento <= '${fimPeriodo.format('yyyy-MM-dd')} 23:59:59'";
  inicioPeriodo += 1.mes
  
  //camposMov = "dhMovimento, vlMovimento, origem, tipoReavaliacao(variacao), grupoBem(tipoBem.classificacao), transferencia(id, tipoTransferencia.classificacao)"
  //criterioMov = Criterio.onde("bem.entidade.id").igual(Numeros.numero(entidade))
  //            .e("dhMovimento").menorOuIgualQue(dataParametro)
  
  if(bens){
    //criterioMov = criterioMov.e("bem.id").contidoEm(bens)
    criterioMov += "bem.id in (${bens.join(',')})"
  }
  
  dadosMovimentos = Dados.patrimonio.v1.bens.movimentos.busca(
    campos: camposMov,
    criterio: criterioMov
  )
  
  // ========================
  // BUSCA EM LOTE TRANSFERÊNCIAS
  // ========================
  idsTransferencias = dadosMovimentos
  .findAll{ it.transferencia?.id }
  .collect{ it.transferencia.id }
  .unique()
  
  mapTransferencias = [:]
  
  idsTransferencias.collate(50).each{ idsTransf_50 ->
    dadosTransfLote = Dados.patrimonio.v1.bens.transferencias.busca(
      criterio: Criterio.onde("transferencia.id").contidoEm(idsTransf_50),
      campos: "transferencia(id, grupoBem(tipoBem.classificacao), tipoTransferencia.classificacao), transferenciaBemOriginal(grupoBem(tipoBem.classificacao))"
    )
    dadosTransfLote.each { t ->
      mapTransferencias[t.transferencia.id] = t
    }
  }
  
  /* ========================
  //      PROCESSAMENTO
  // ======================*/
  dadosMovimentos.each { m ->
    tipoClass = m.grupoBem?.tipoBem?.classificacao
    if(tipoClass in ["INTANGIVEIS","RECURSOS_NATURAIS"]) return
    
    tipoBem = (tipoClass == "IMOVEIS") ? "Bens Imóveis" :
    (tipoClass == "MOVEIS")  ? "Bens Móveis"  : null
    if(!tipoBem) return
    
    origem = m.origem
    transferencia_q_entra = trazerTransferencia == "TODAS" ? true : false
    
    if(origem in ["TRANSFERENCIA_ENTRADA","TRANSFERENCIA_SAIDA"] &&
       m.transferencia?.tipoTransferencia?.classificacao in ["ENTIDADE","GRUPO_BEM"]){
      
      t = mapTransferencias[m.transferencia.id]
      
      if(t?.transferencia?.tipoTransferencia?.classificacao == "GRUPO_BEM"){
        if(t?.transferencia?.grupoBem?.tipoBem?.classificacao !=
           t?.transferenciaBemOriginal?.grupoBem?.tipoBem?.classificacao){
          transferencia_q_entra = true
        }
      }
      if(t?.transferencia?.tipoTransferencia?.classificacao == "ENTIDADE"){
        transferencia_q_entra = true
      }
    }
    
    switch(origem){
      case "TRANSFERENCIA_ENTRADA":
      if(transferencia_q_entra){ origem="AQUISICAO" } else return
      break
      case "TRANSFERENCIA_SAIDA":
      if(transferencia_q_entra){ origem="BAIXA" } else return
      break
      case "ESTORNO":
      origem="AQUISICAO"
      break
      case "REAVALIACAO":
      if(m.tipoReavaliacao?.variacao == "D") origem="DEPRECIACAO"
      break
    }
    
    valorInicial = 0
    valorAquisicoes = 0
    valorReavaliacoes = 0
    valorBaixas = 0
    valorDepreciacoes = 0
    
    if(m.dhMovimento < dataInicial){
      if(origem=="AQUISICAO") valorInicial += m.vlMovimento
      if(origem=="REAVALIACAO") valorInicial += m.vlMovimento
      if(origem=="BAIXA") valorInicial -= m.vlMovimento
      if(origem=="DEPRECIACAO") valorInicial -= m.vlMovimento
    }else{
      if(origem=="AQUISICAO") valorAquisicoes = m.vlMovimento
      if(origem=="REAVALIACAO") valorReavaliacoes = m.vlMovimento
      if(origem=="BAIXA") valorBaixas = m.vlMovimento
      if(origem=="DEPRECIACAO") valorDepreciacoes = m.vlMovimento
    }
    
    chave = tipoBem
    
    if(mapRelatorio[chave]){
      mapRelatorio[chave].valorInicial += valorInicial
      mapRelatorio[chave].valorAquisicoes += valorAquisicoes
      mapRelatorio[chave].valorReavaliacoes += valorReavaliacoes
      mapRelatorio[chave].valorBaixas += valorBaixas
      mapRelatorio[chave].valorDepreciacoes += valorDepreciacoes
    }else{
      mapRelatorio[chave] = [
        valorInicial: valorInicial,
        valorAquisicoes: valorAquisicoes,
        valorReavaliacoes: valorReavaliacoes,
        valorBaixas: valorBaixas,
        valorDepreciacoes: valorDepreciacoes
      ]
    }
    
    linhas++;
  }
}

// ========================
// SAÍDA
// ========================
if(linhas==0){
  fonte.inserirLinha([
    respPatriNome: respPatriNome,
    respPatriMatricula: respPatriMatricula,
    respContNome: respContNome,
    respContMatricula: respContMatricula,
    respContCRC: respContCRC,
    dataLimite: dataLimite.formatar("dd/MM/yyyy"),
    tipo: "",
    valorInicial: nulo,
    valorAquisicoes: nulo,
    valorReavaliacoes: nulo,
    valorBaixas: nulo,
    valorDepreciacoes: nulo,
    linhas: linhas
  ])
}else{
  mapRelatorio.each{ k, v ->
    fonte.inserirLinha([
      respPatriNome: respPatriNome,
      respPatriMatricula: respPatriMatricula,
      respContNome: respContNome,
      respContMatricula: respContMatricula,
      respContCRC: respContCRC,
      dataLimite: dataLimite.formatar("dd/MM/yyyy"),
      tipo: k,
      valorInicial: v.valorInicial,
      valorAquisicoes: v.valorAquisicoes,
      valorReavaliacoes: v.valorReavaliacoes,
      valorBaixas: v.valorBaixas,
      valorDepreciacoes: v.valorDepreciacoes,
      linhas: linhas
    ])
  }
}

retornar fonte