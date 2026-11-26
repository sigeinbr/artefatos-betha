esquema = [
  // Entidade
  entidadeNome: Esquema.caracter,
  entidadeCnpj: Esquema.caracter,
  entidadeBairro: Esquema.caracter,
  entidadeEndereco: Esquema.caracter,
  entidadeCep: Esquema.caracter,
  entidadeNumero: Esquema.caracter,
  entidadeTelefone: Esquema.caracter,
  entidadeNomeEstado: Esquema.caracter,
  entidadeNomeMunicipio: Esquema.caracter,
  // Dados dos bens baixados
  numRegistro: Esquema.inteiro,
  numBem: Esquema.inteiro,
  descBem: Esquema.caracter,
  codGrupoBem: Esquema.caracter,
  descGrupoBem: Esquema.caracter,
  dhTombamento: Esquema.caracter,
  vlAquisicao: Esquema.numero,
  vlDepreciado: Esquema.numero,
  dtUltimaReavaliacao: Esquema.caracter,
  vlUltimaReavaliacao: Esquema.numero,
  vlLiquidoContabil: Esquema.numero,
  vlDeprecReavaliacao: Esquema.numero,
  vlReversao: Esquema.numero,
  vlDiferenca: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema);

p_entidade = parametros.entidade.selecionado.valor
//p_dataIni = parametros.dataIni.valor.formatar("yyyy-MM-dd")
//p_dataFin = parametros.dataFin.valor.formatar("yyyy-MM-dd")
p_dataIni = parametros.dataIni.valor.formatar("yyyy-MM-dd 00:00:00")
p_dataFin = parametros.dataFin.valor.formatar("yyyy-MM-dd 23:59:59")
p_tipoBaixa = parametros.tipoBaixa?.selecionado?.valor?.toInteger()?:nulo
p_numLote = parametros.numLote?.selecionado?.valor?:nulo
p_placa = parametros.placa?.selecionado?.valor?:nulo
p_grupo = parametros.grupo?.selecionado?.valor?:nulo
p_organograma = parametros.organograma?.selecionado?.valor?:nulo
p_localizacaoFis = parametros.localizacaoFis?.selecionado?.valor?:nulo
p_especieBem = parametros.especieBem?.selecionado?.valor?:nulo
p_tipoDocumento = parametros.tipoDocumento?.selecionado?.valor?:nulo

mapaBens = [:]
vlDeprecReavaliacao = 0
vlReversao = 0

// Fontes
fonteEntidades = Dados.patrimonio.v1.entidades;
fonteBaixaBens = Dados.patrimonio.v1.baixaBens;
fonteMovimentos = Dados.patrimonio.v1.bens.movimentos;

// Dados Entidade
filtroEntidades = "id = $p_entidade"
dadosEntidades = fonteEntidades.busca(criterio: filtroEntidades,campos: "nome, cnpj, bairro, endereco, cep, numero, telefone, nomeEstado, nomeMunicipio", primeiro: true)

// Dados dos bens baixados
filtroBaixaBens = "bem.entidade.id = $p_entidade and baixa.dhBaixa >= '$p_dataIni' and baixa.dhBaixa <= '$p_dataFin' and baixa.situacao = 'FINALIZADA'"
if(p_numLote){
  filtroBaixaBens += " and baixa.numeroLote = $p_numLote"
}
if(p_placa){
  filtroBaixaBens += " and bem.numeroPlaca = $p_placa"
}
if(p_grupo){
  filtroBaixaBens += " and bem.grupoBem.id = $p_grupo"
}
if(p_organograma){
  filtroBaixaBens += " and bem.organograma.id = $p_organograma"
}
if(p_localizacaoFis){
  filtroBaixaBens += " and bem.localizacaoFisica.id = $p_localizacaoFis"
}
if(p_especieBem){
  filtroBaixaBens += " and bem.especieBem.id = $p_especieBem"
}
//imprimir filtroBaixaBens

if(p_tipoBaixa){
  camposBaixaBens = "bem(numeroRegistro,descricao,dhTombamento,grupoBem(id, descricao), bemValores(vlAquisicao, vlDepreciado, vlUltimaReavaliacao, vlLiquidoContabil, dtUltimaReavaliacao), id, dataAquisicao, situacaoBem), baixa(numeroLote,tipoBaixa(id, classificacao)), numeroBem, valorVenda, valorDiferenca"
  dadosBaixaBens = fonteBaixaBens.busca(criterio: filtroBaixaBens, campos: camposBaixaBens).findAll{it.baixa.tipoBaixa.id == p_tipoBaixa}
} else {
  camposBaixaBens = "bem(numeroRegistro,descricao,dhTombamento,grupoBem(id, descricao), bemValores(vlAquisicao, vlDepreciado, vlUltimaReavaliacao, vlLiquidoContabil, dtUltimaReavaliacao), id, dataAquisicao, situacaoBem), baixa(numeroLote,tipoBaixa(id, classificacao)), numeroBem, valorVenda, valorDiferenca"
  dadosBaixaBens = fonteBaixaBens.busca(criterio: filtroBaixaBens, campos: camposBaixaBens)
}

if(p_tipoDocumento == "ANALITICO"){
  imprimir "ANALITICO"
  
  percorrer (dadosBaixaBens) { itemBaixas ->
    //imprimir "itemBaixas --> $itemBaixas"
    vlDeprecReavaliacao = 0
    vlDepreciado = 0
    soma = 0
    
    // Valor depreciado total
    filtroMovimentos = "bem.entidade.id = $p_entidade and bem.id = $itemBaixas.bem.id and bem.situacaoBem = 'BAIXADO' and origem = 'DEPRECIACAO'"
    //filtroMovimentos = "bem.entidade.id = $p_entidade and dhMovimento >= '$p_dataIni' and dhMovimento <= '$p_dataFin' and origem = 'DEPRECIACAO'"
    camposMovimentos = "grupoBem(descricao), bem(id,numeroRegistro,bemValores(vlAquisicao, vlDepreciado, vlUltimaReavaliacao, vlLiquidoContabil)), depreciacao(dhDepreciacao, vlTotalDepreciacao), depreciacao(vlTotalDepreciacao), dhMovimento, vlMovimento"
    vlDepreciado = fonteMovimentos.busca(criterio: filtroMovimentos, campos: camposMovimentos).sum{it.vlMovimento}
    
    // Valores para pós reavaliações
    if(itemBaixas.bem.bemValores.vlUltimaReavaliacao > 0){
      vlDeprecReavaliacao = 0
      vlReversao = 0
      
      filtroMovimentos = "bem.entidade.id = $p_entidade and bem.id = $itemBaixas.bem.id and origem = 'DEPRECIACAO'"
      camposMovimentos = "grupoBem(descricao), bem(id,numeroRegistro,bemValores(vlAquisicao, vlDepreciado, vlUltimaReavaliacao, vlLiquidoContabil)), depreciacao(dhDepreciacao, vlTotalDepreciacao), vlMovimento"
      dadosMovimentos = fonteMovimentos.busca(criterio: filtroMovimentos, campos: camposMovimentos).findAll{it.depreciacao.dhDepreciacao > itemBaixas.bem.bemValores.dtUltimaReavaliacao}
      
      percorrer (dadosMovimentos) { itemMovimentos ->
        vlDeprecReavaliacao = itemMovimentos.bem.bemValores.vlDepreciado.collect{it}.sum()
      }
      filtroMovimentos = "bem.entidade.id = $p_entidade and bem.id = $itemBaixas.bem.id and origem = 'DEPRECIACAO'"
      camposMovimentos = "grupoBem(descricao), bem(id,numeroRegistro,bemValores(vlAquisicao, vlDepreciado, vlUltimaReavaliacao, vlLiquidoContabil)), depreciacao(dhDepreciacao, vlTotalDepreciacao), dhMovimento, vlMovimento"
      dadosMovimentos = fonteMovimentos.busca(criterio: filtroMovimentos, campos: camposMovimentos).findAll{it.dhMovimento == itemBaixas.bem.bemValores.dtUltimaReavaliacao}
      
      percorrer(dadosMovimentos) { dadosReversao ->
        vlReversao = dadosReversao.vlMovimento.collect{it}.sum()
      }
    }
    //imprimir "valorVenda --> $itemBaixas.valorVenda"
    registro = [
      // Entidade
      entidadeNome: dadosEntidades.nome?:"",
      entidadeCnpj: dadosEntidades.cnpj?:"",
      entidadeBairro: dadosEntidades.bairro?:"",
      entidadeEndereco: dadosEntidades.endereco?:"",
      entidadeCep: dadosEntidades.cep?:"",
      entidadeNumero: dadosEntidades.numero?:"",
      entidadeTelefone: dadosEntidades.telefone?:"",
      entidadeNomeEstado: dadosEntidades.nomeEstado?:"",
      entidadeNomeMunicipio: dadosEntidades.nomeMunicipio?:"",
      // Dados dos bens baixados
      numRegistro: itemBaixas.baixa.numeroLote,
      numBem: itemBaixas.numeroBem,
      descBem: itemBaixas.bem.descricao,
      codGrupoBem: itemBaixas.bem.grupoBem.id,
      descGrupoBem: itemBaixas.bem.grupoBem.descricao,
      dhTombamento: itemBaixas.bem.dhTombamento.formatar("dd/MM/yyyy"),
      vlAquisicao: itemBaixas.bem.bemValores.vlAquisicao,
      vlDepreciado: vlDepreciado?:0.0,
      dtUltimaReavaliacao: itemBaixas.bem?.bemValores?.dtUltimaReavaliacao.formatar("dd/MM/yyyy")?:"",
      vlUltimaReavaliacao: itemBaixas.bem?.bemValores?.vlUltimaReavaliacao?:0.0,
      vlLiquidoContabil: itemBaixas.bem.bemValores.vlLiquidoContabil,
      vlDeprecReavaliacao: vlDeprecReavaliacao?:0.0,
      vlReversao: vlReversao?:0.0,
      vlDiferenca: itemBaixas.valorVenda > 0 ? itemBaixas.valorDiferenca : itemBaixas.bem?.bemValores?.vlUltimaReavaliacao != 0 ? itemBaixas.bem.bemValores.vlUltimaReavaliacao - itemBaixas.bem.bemValores.vlLiquidoContabil : itemBaixas.bem.bemValores.vlAquisicao - itemBaixas.bem.bemValores.vlLiquidoContabil
    ]
    //imprimir "registro -- > $registro"
    fonte.inserirLinha(registro)
  }
  retornar fonte
}else{
  imprimir "SINTÉTICO"
  
  percorrer (dadosBaixaBens) { itemBaixas ->
    //imprimir itemBaixas
    vlDeprecReavaliacao = 0
    vlDepreciado = 0
    vlReversao = 0
    
    // Valor depreciado total
    filtroMovimentos = "bem.entidade.id = $p_entidade and bem.id = $itemBaixas.bem.id and origem = 'DEPRECIACAO'"
    camposMovimentos = "grupoBem(descricao), bem(id,numeroRegistro,bemValores(vlAquisicao, vlDepreciado, vlUltimaReavaliacao, vlLiquidoContabil)), depreciacao(dhDepreciacao, vlTotalDepreciacao), depreciacao(vlTotalDepreciacao), vlMovimento"
    vlDepreciado = fonteMovimentos.busca(criterio: filtroMovimentos, campos: camposMovimentos).sum{it.vlMovimento}
    
    if(itemBaixas.bem.bemValores.vlUltimaReavaliacao > 0){
      vlDeprecReavaliacao = 0
      vlReversao = 0
      
      filtroMovimentos = "bem.entidade.id = $p_entidade and bem.id = $itemBaixas.bem.id and origem = 'DEPRECIACAO'"
      camposMovimentos = "grupoBem(descricao), bem(id,numeroRegistro,bemValores(vlAquisicao, vlDepreciado, vlUltimaReavaliacao, vlLiquidoContabil)), depreciacao(dhDepreciacao, vlTotalDepreciacao)"
      dadosMovimentos = fonteMovimentos.busca(criterio: filtroMovimentos, campos: camposMovimentos).collect{it}.findAll{it.depreciacao.dhDepreciacao > itemBaixas.bem.bemValores.dtUltimaReavaliacao}
      
      percorrer (dadosMovimentos) { itemMovimentos ->
        vlDeprecReavaliacao = itemMovimentos.bem.bemValores.vlDepreciado.collect{it}.sum()
      }
      
      filtroMovimentos = "bem.entidade.id = $p_entidade and bem.id = $itemBaixas.bem.id and origem = 'DEPRECIACAO'"
      camposMovimentos = "grupoBem(descricao), bem(id,numeroRegistro,bemValores(vlAquisicao, vlDepreciado, vlUltimaReavaliacao, vlLiquidoContabil)), depreciacao(dhDepreciacao, vlTotalDepreciacao), dhMovimento, vlMovimento"
      dadosMovimentos = fonteMovimentos.busca(criterio: filtroMovimentos, campos: camposMovimentos).collect{it}.findAll{it.dhMovimento == itemBaixas.bem.bemValores.dtUltimaReavaliacao}
      
      percorrer(dadosMovimentos) { dadosReversao ->
        vlReversao = dadosReversao.vlMovimento.collect{it}.sum()
      }
    }
    
    chave = [grupoBem: itemBaixas.bem.grupoBem.descricao]
    if(mapaBens[chave]) {
      mapaBens[chave].vlAquisicao += itemBaixas.bem.bemValores.vlAquisicao
      //mapaBens[chave].vlDepreciado += itemBaixas.bem.bemValores.vlDepreciado
      mapaBens[chave].vlDepreciado += vlDepreciado?:0.0
      mapaBens[chave].vlUltimaReavaliacao += itemBaixas.bem?.bemValores?.vlUltimaReavaliacao?:0.0
      mapaBens[chave].vlLiquidoContabil += itemBaixas.bem.bemValores.vlLiquidoContabil
      mapaBens[chave].vlDeprecReavaliacao += vlDeprecReavaliacao
      mapaBens[chave].vlDiferenca += itemBaixas.valorVenda > 0 ? itemBaixas.valorDiferenca : itemBaixas.bem?.bemValores?.vlUltimaReavaliacao != 0 ? itemBaixas.bem.bemValores.vlUltimaReavaliacao - itemBaixas.bem.bemValores.vlLiquidoContabil : itemBaixas.bem.bemValores.vlAquisicao - itemBaixas.bem.bemValores.vlLiquidoContabil
    } else {
      mapaBens[chave] = [
        // Entidade
        entidadeNome: dadosEntidades.nome?:"",
        entidadeCnpj: dadosEntidades.cnpj?:"",
        entidadeBairro: dadosEntidades.bairro?:"",
        entidadeEndereco: dadosEntidades.endereco?:"",
        entidadeCep: dadosEntidades.cep?:"",
        entidadeNumero: dadosEntidades.numero?:"",
        entidadeTelefone: dadosEntidades.telefone?:"",
        entidadeNomeEstado: dadosEntidades.nomeEstado?:"",
        entidadeNomeMunicipio: dadosEntidades.nomeMunicipio?:"",
        // Dados dos bens baixados
        codGrupoBem: itemBaixas.bem.grupoBem.id,
        descGrupoBem: itemBaixas.bem.grupoBem.descricao,
        vlAquisicao: itemBaixas.bem.bemValores.vlAquisicao,
        vlDepreciado: vlDepreciado?:0.0,
        vlUltimaReavaliacao: itemBaixas.bem?.bemValores?.vlUltimaReavaliacao?:0.0,
        vlLiquidoContabil: itemBaixas.bem.bemValores.vlLiquidoContabil,
        vlDeprecReavaliacao: vlDeprecReavaliacao,
        vlReversao: vlReversao,
        vlDiferenca: itemBaixas.valorVenda > 0 ? itemBaixas.valorDiferenca : itemBaixas.bem?.bemValores?.vlUltimaReavaliacao != 0 ? itemBaixas.bem.bemValores.vlUltimaReavaliacao - itemBaixas.bem.bemValores.vlLiquidoContabil : itemBaixas.bem.bemValores.vlAquisicao - itemBaixas.bem.bemValores.vlLiquidoContabil
      ]
    }
    //imprimir mapaBens[chave]
  }
  mapaBens.each{ k,v ->
    grupoBem = "";
    
    registro = [
      // Entidade
      entidadeNome: v.entidadeNome,
      entidadeCnpj: v.entidadeCnpj,
      entidadeBairro: v.entidadeBairro,
      entidadeEndereco: v.entidadeEndereco,
      entidadeCep: v.entidadeCep,
      entidadeNumero: v.entidadeNumero,
      entidadeTelefone: v.entidadeTelefone,
      entidadeNomeEstado: v.entidadeNomeEstado,
      entidadeNomeMunicipio: v.entidadeNomeMunicipio,
      // Dados dos bens baixados
      codGrupoBem: v.codGrupoBem,
      descGrupoBem: v.descGrupoBem,
      vlAquisicao: v.vlAquisicao,
      vlDepreciado: v.vlDepreciado?:0.0,
      vlUltimaReavaliacao: v.vlUltimaReavaliacao?:0.0,
      vlLiquidoContabil: v.vlLiquidoContabil,
      vlDeprecReavaliacao: v.vlDeprecReavaliacao?:0.0,
      vlReversao: v.vlReversao,
      vlDiferenca: v.vlDiferenca
    ]
    //imprimir registro
    fonte.inserirLinha(registro)
  }
  retornar fonte
}