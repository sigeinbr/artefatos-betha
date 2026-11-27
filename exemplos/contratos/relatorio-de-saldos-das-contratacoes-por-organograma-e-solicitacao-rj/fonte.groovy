esquema = [
  entidade_id: Esquema.inteiro,
  entidade_nome: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_complemento: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  
  organograma: Esquema.caracter,
  idProcesso: Esquema.inteiro,
  processo: Esquema.caracter,
  anoProcesso: Esquema.caracter,
  numTermo: Esquema.inteiro,
  anoTermo: Esquema.inteiro,
  idContrato: Esquema.inteiro,
  seqContratoSolic: Esquema.inteiro,
  seqContratoContrat: Esquema.inteiro,
  seqAditivo: Esquema.inteiro,
  fornecedor: Esquema.caracter,
  qtdeTotal: Esquema.numero,
  vlrTotal: Esquema.numero,
  idMaterial: Esquema.inteiro,
  descMaterial: Esquema.caracter,
  uniMedida: Esquema.caracter,
  idEspecificacao: Esquema.inteiro,
  numSolicitacao: Esquema.caracter,
  dtSolicitacao: Esquema.caracter,
  qtdeSolicitada: Esquema.numero,
  vlrSolicitada: Esquema.numero,
  vlrSolicitadaAnulado: Esquema.numero,
  
  qtdeParticipante: Esquema.numero,
  vlrParticipante: Esquema.numero,
  qtdePartSolicitada: Esquema.numero,
  
  somaQtdeParticipante: Esquema.numero,
  somaVlrdeParticipante: Esquema.numero,
  
  qtdeAditivada: Esquema.numero,
  vlrAditivada: Esquema.numero,
  
  qtdeRecebida: Esquema.numero,
  vlrRecebida: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema);

p_entidade = parametros.entidade?.selecionados?.valor?:null
se(p_entidade){
  p_entidade = parametros.entidade.selecionados.valor.collect{it}
  p_entidade = p_entidade.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")
}
//imprimir p_entidade
p_Numprocesso = parametros.processo?.valor?:null
p_Anoprocesso = parametros.ano?.valor?:null
p_contrato = parametros.contrato?.selecionado?.valor?:null
p_organograma = parametros.organograma?.selecionado?.valor?:null
p_item = parametros.item?.selecionado?.valor?:null
p_fornecedor = parametros.fornecedor?.selecionado?.valor?:null

fonteItens = Dados.contratos.v1.solicitacoesFornecimento.itens;
filtroItens = ""

se(p_entidade){
  se(filtroItens == ""){
    filtroItens = "entidade.id in ($p_entidade)" 
  }senao{
    filtroItens += " and entidade.id in ($p_entidade)" 
  }
}
se(p_Numprocesso && p_Anoprocesso){
  se(filtroItens == ""){
    filtroItens = "solicitacaoFornecimento.contratacao.numeroProcesso = $p_Numprocesso and solicitacaoFornecimento.contratacao.anoProcesso = $p_Anoprocesso" 
  }senao{
    filtroItens += " and solicitacaoFornecimento.contratacao.numeroProcesso = $p_Numprocesso and solicitacaoFornecimento.contratacao.anoProcesso = $p_Anoprocesso"
  }
}
se(p_contrato){
  se(filtroItens == ""){
    filtroItens = "solicitacaoFornecimento.contratacao.id = $p_contrato" 
  }senao{
    filtroItens += " and solicitacaoFornecimento.contratacao.id = $p_contrato"
  }
}
se(p_organograma){
  se(filtroItens == ""){
    filtroItens = "solicitacaoFornecimento.organograma.id = $p_organograma" 
  }senao{
    filtroItens += " and solicitacaoFornecimento.organograma.id = $p_organograma"
  }
}
se(p_item){
  se(filtroItens == ""){
    filtroItens = "material.id = $p_item" 
  }senao{
    filtroItens += " and material.id = $p_item" 
  }
}
se(p_fornecedor){
  se(filtroItens == ""){
    filtroItens = "solicitacaoFornecimento.contratacao.fornecedor.id = $p_fornecedor"
  }senao{
    filtroItens += " and solicitacaoFornecimento.contratacao.fornecedor.id = $p_fornecedor" 
  }
}
imprimir filtroItens

dadosEntidade = fonteItens.busca(criterio: filtroItens, campos: "entidade(nome)", primeiro:true)

filtroParticipanteitem = ""

se(p_Numprocesso && p_Anoprocesso){
  filtroParticipanteitem += "contratacaoitem.contratacao.numeroProcesso = $p_Numprocesso and contratacaoitem.contratacao.anoProcesso = $p_Anoprocesso"
}
se(p_contrato){
  filtroParticipanteitem += "contratacaoitem.contratacao.id = $p_contrato"
}
imprimir filtroParticipanteitem

fonteContratacaoentidadeparticipanteitem = Dados.contratos.v1.contratacaoentidadeparticipanteitem;
dadosContratacaoentidadeparticipanteitem = fonteContratacaoentidadeparticipanteitem.busca(
  criterio: filtroParticipanteitem,
  campos: "qtdTotal, valorTotal, qtdSolFornec, quantidadeAditivada, valorAditivado, entidadeParticipante(id, entidadeParticipante(nome)), contratacaoItem(numero, contratacao(numeroProcesso, anoProcesso))"
)

mapaQuantidadeParticipante = [:]

percorrer (dadosContratacaoentidadeparticipanteitem) { itemEntidadePartic ->
  
  nomeEntidadeParticipante = itemEntidadePartic.entidadeParticipante?.entidadeParticipante?.nome
  numeroItemParticipante = itemEntidadePartic.contratacaoItem?.numero
  
  se(nomeEntidadeParticipante == dadosEntidade.entidade.nome && numeroItemParticipante != null){
    
    chave = "$p_Numprocesso-$p_Anoprocesso-$numeroItemParticipante"
    
    mapaQuantidadeParticipante[chave] = [
      quantidade: itemEntidadePartic.qtdTotal,
      valor: itemEntidadePartic.valorTotal,
      qtdSolFornec: itemEntidadePartic.qtdSolFornec,
      quantidadeAditivada: itemEntidadePartic.quantidadeAditivada,
      valorAditivado: itemEntidadePartic.valorAditivado
    ]
  }
}

somaQtdeParticipante = 0
somaVlrdeParticipante = 0

qtdeAditivada = 0
vlrAditivada = 0

dadosItens = fonteItens.busca(criterio: filtroItens, campos: "entidade(id, nome, cnpj, bairro, endereco, cep, numero, complemento, telefone, email, site, nomeEstado, nomeMunicipio), solicitacaoFornecimento(id, numero, dataSolicitacao, vlTotalSolFornec, contratacao(id, numeroProcesso, sequencial, anoProcesso, numeroTermo, ano, fornecedor(pessoa(nome)), processoAdministrativo(descricaoModalidade, tipoContratacao)), organograma(id, descricao), aditivo(sequencial, valorAditivo, valorParcela), aditivo(sequencial)), contratacaoItem(id, numero, contratacao(processoAdministrativo(id), id, numeroProcesso, sequencial, anoProcesso, numeroTermo, ano, dataAssinatura)), material(id, descricao, unidadeMedida(simbolo)), especificacao(id), quantidade, valorTotal, valorTotalAnulado, quantidadeTotalRecebimento, valorTotalRecebimento")

percorrer (dadosItens) { itemItens ->
  
  numeroItem = itemItens.contratacaoItem?.numero
  
  chave = "$p_Numprocesso-$p_Anoprocesso-$numeroItem"
  
  dadosParticipante = mapaQuantidadeParticipante[chave]
  
  qtdeParticipante = dadosParticipante?.quantidade ?: 0
  vlrParticipante = dadosParticipante?.valor ?: 0
  qtdePartSolicitada = dadosParticipante?.qtdSolFornec ?: 0
  
  somaQtdeParticipante += qtdeParticipante
  somaVlrdeParticipante += vlrParticipante
  
  qtdeAditivada += dadosParticipante?.quantidadeAditivada ?: 0
  vlrAditivada += dadosParticipante?.valorAditivado ?: 0
  
  registro = [
    entidade_id: itemItens.entidade?.id?:null,
    entidade_nome: itemItens.entidade?.nome?:null,
    entidade_cnpj: itemItens.entidade?.cnpj?:null,
    entidade_bairro: itemItens.entidade?.bairro?:null,
    entidade_endereco: itemItens.entidade?.endereco?:null,
    entidade_cep: itemItens.entidade?.cep?:null,
    entidade_numero: itemItens.entidade?.numero?:null,
    entidade_complemento: itemItens.entidade?.complemento?:null,
    entidade_telefone: itemItens.entidade?.telefone?:null,
    entidade_email: itemItens.entidade?.email?:null,
    entidade_site: itemItens.entidade?.site?:null,
    entidade_nomeEstado: itemItens.entidade?.nomeEstado?:null,
    entidade_nomeMunicipio: itemItens.entidade?.nomeMunicipio?:null,
    
    organograma: itemItens.solicitacaoFornecimento.organograma.descricao,
    idProcesso: itemItens.contratacaoItem?.contratacao?.processoAdministrativo?.id?:null,
    processo: itemItens.solicitacaoFornecimento?.contratacao?.numeroProcesso?:null,
    anoProcesso: itemItens.solicitacaoFornecimento?.contratacao?.anoProcesso?:null,
    numeroTermo: itemItens.solicitacaoFornecimento?.contratacao?.numeroTermo?:null,
    anoTermo: itemItens.solicitacaoFornecimento?.contratacao?.ano?:null,
    idContrato: itemItens.contratacaoItem?.contratacao?.id?:null,
    seqContratoSolic: itemItens.solicitacaoFornecimento?.contratacao?.sequencial?:null,
    seqContratoContrat: itemItens.contratacaoItem?.contratacao?.sequencial?:null,
    seqAditivo: itemItens.solicitacaoFornecimento?.aditivo?.sequencial?:null,
    fornecedor: itemItens.solicitacaoFornecimento.contratacao.fornecedor.pessoa.nome,
    idMaterial: itemItens.material.id,
    descMaterial: itemItens.material.descricao,
    uniMedida: itemItens.material.unidadeMedida.simbolo,
    idEspecificacao: itemItens.especificacao.id,
    numSolicitacao: itemItens.solicitacaoFornecimento.numero,
    dtSolicitacao: itemItens.solicitacaoFornecimento.dataSolicitacao.formatar("dd/MM/yyyy"),
    qtdeSolicitada: itemItens.quantidade,
    vlrSolicitada: itemItens.valorTotal,
    vlrSolicitadaAnulado: itemItens.valorTotalAnulado?:0,
    
    qtdeParticipante: qtdeParticipante,
    vlrParticipante: vlrParticipante,
    qtdePartSolicitada: qtdePartSolicitada,
    
    somaQtdeParticipante: somaQtdeParticipante,
    somaVlrdeParticipante: somaVlrdeParticipante,
    
    qtdeAditivada: qtdeAditivada,
    vlrAditivada: vlrAditivada,
    
    qtdeRecebida: itemItens.quantidadeTotalRecebimento,
    vlrRecebida: itemItens.valorTotalRecebimento
  ]
  //imprimir registro
  fonte.inserirLinha(registro)
}

retornar fonte