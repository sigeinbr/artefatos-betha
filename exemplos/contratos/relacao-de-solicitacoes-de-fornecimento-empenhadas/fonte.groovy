// Monta o objeto contendo a definição da fonte de dados
esquema=[
  contratoNumero: Esquema.caracter,
  contratoSequencial: Esquema.caracter,
  numeroProcesso: Esquema.caracter,
  fornecedorNome: Esquema.caracter,
  solicitacaoNumero: Esquema.caracter,
  solicitacaoData: Esquema.data,
  valorSolicitacao: Esquema.numero,
  empenho: Esquema.caracter,
  empenhoData: Esquema.data,
  entidade: Esquema.caracter
]

Fonte = Dados.dinamico.v2.novo(esquema)
fonteEmpenhos = Dados.contabilidade.v1.empenhos;
fonteDesdobramentos = Dados.contratos.v1.interacoesContabilidade.desdobramentos;


//Retorno dos parametros informados
p_dataInicial = parametros.p_dataInicial?.valor?.format('yyyy-MM-dd')
p_dataFinal = parametros.p_dataFinal?.valor?.format('yyyy-MM-dd')
pEntidade = parametros.pEntidade.selecionados?.valor.collect{it.toLong()}

listaEmpenho = [].toSet();
empenhoNumero = nulo;
entidadeID = nulo;
empenhoData = nulo;
empenhoAno = nulo;
mapaEmpenho = [:];

pEntidade.each{ idEntidade ->
  
  criterioEmpenhos = "entidade.id = $idEntidade"
  
  if(p_dataInicial){
    criterioEmpenhos += " and data >= $p_dataInicial"
  }
  
  if(p_dataFinal){
    criterioEmpenhos += " and data <= $p_dataFinal"
  }
  
  dadosEmpenhos = fonteEmpenhos.busca(campos: "entidade(id), exercicio(ano), numeroCadastro(numero), data", criterio: criterioEmpenhos).each{ itemEmpenhos ->
  
    chave = [
      empenhoNumero : itemEmpenhos.numeroCadastro.numero,
      entidadeID    : itemEmpenhos.entidade.id,
      empenhoData   : itemEmpenhos.data,
      empenhoAno    : itemEmpenhos.exercicio.ano
    ]
    
    if(!mapaEmpenho[chave]){
      mapaEmpenho[chave] = [
        empenhoNumero : itemEmpenhos.numeroCadastro.numero,
        entidadeID    : itemEmpenhos.entidade.id,
        empenhoData   : itemEmpenhos.data,
        empenhoAno    : itemEmpenhos.exercicio.ano
      ]
    }else{
      mapaEmpenho[chave] << [
        empenhoNumero : itemEmpenhos.numeroCadastro.numero,
        entidadeID    : itemEmpenhos.entidade.id,
        empenhoData   : itemEmpenhos.data,
        empenhoAno    : itemEmpenhos.exercicio.ano
      ]
    }
  }
}

mapaEmpenho.each{ a,b ->
  listaEmpenho << a.empenhoNumero
}

listaEmpenho = listaEmpenho.sort{ it }
  
contratoNumero = nulo;
contratoSequencial = nulo;
numeroProcesso = nulo;
fornecedorNome = nulo;
solicitacaoNumero = nulo;
solicitacaoData = nulo;
valorSolicitacao = 0;
empenho = nulo;
entidade = nulo;

mapaSolicitacoes = [:];

//Desdobramentos das solicitações
listaEmpenho.collate(100).each{ item ->
  
  criterioDesdobramentos = "situacao in ('CONTABILIZADO_AUTOMATICAMENTE','CONTABILIZADO_MANUALMENTE') and numeroEmpenho in (${item.join(",")})"
  
  dadosDesdobramentos = fonteDesdobramentos.busca(campos: "empenhoContabilidade.anoEmpenho, interacaoContabilidade.fornecedor.pessoa.nome, entidade.id, id, situacao, valorIntegrar, numeroEmpenho, entidade(id,nome),interacaoContabilidade(dataReferencia, solicitacaoFornecimento(numero, nomeSolicitante, dataSolicitacao), contratacao(numeroProcesso, anoProcesso, sequencial, numeroTermo, ano))", criterio: criterioDesdobramentos).each{ itemDesdobramentos ->

    if(!(itemDesdobramentos.entidade.id in pEntidade)){
      return
    }
    
    chave = [
      contratoNumero : itemDesdobramentos.interacaoContabilidade.contratacao.numeroTermo +"/"+itemDesdobramentos.interacaoContabilidade.contratacao.ano,
      contratoSequencial : itemDesdobramentos.interacaoContabilidade.contratacao.sequencial,
      numeroProcesso : itemDesdobramentos.interacaoContabilidade.contratacao.numeroProcesso +"/"+itemDesdobramentos.interacaoContabilidade.contratacao.anoProcesso,
      fornecedorNome : itemDesdobramentos.interacaoContabilidade.fornecedor.pessoa.nome,
      solicitacaoNumero : itemDesdobramentos.interacaoContabilidade.solicitacaoFornecimento.numero,
      solicitacaoData : itemDesdobramentos.interacaoContabilidade.dataReferencia,
      valorSolicitacao : itemDesdobramentos.valorIntegrar,
      empenho : itemDesdobramentos.numeroEmpenho,
      empenhoAno : itemDesdobramentos.empenhoContabilidade.anoEmpenho,
      entidade : itemDesdobramentos.entidade.nome,
      entidadeID : itemDesdobramentos.entidade.id
    ]
    
    if(!mapaSolicitacoes[chave]){
      
      mapaSolicitacoes[chave] = [
        contratoNumero : itemDesdobramentos.interacaoContabilidade.contratacao.numeroTermo +"/"+itemDesdobramentos.interacaoContabilidade.contratacao.ano,
        contratoSequencial : itemDesdobramentos.interacaoContabilidade.contratacao.sequencial,
        numeroProcesso : itemDesdobramentos.interacaoContabilidade.contratacao.numeroProcesso +"/"+itemDesdobramentos.interacaoContabilidade.contratacao.anoProcesso,
        fornecedorNome : itemDesdobramentos.interacaoContabilidade.fornecedor.pessoa.nome,
        solicitacaoNumero : itemDesdobramentos.interacaoContabilidade.solicitacaoFornecimento.numero,
        solicitacaoData : itemDesdobramentos.interacaoContabilidade.dataReferencia,
        valorSolicitacao : itemDesdobramentos.valorIntegrar,
        empenho : itemDesdobramentos.numeroEmpenho,
        empenhoAno : itemDesdobramentos.empenhoContabilidade.anoEmpenho,
        entidade : itemDesdobramentos.entidade.nome,
        entidadeID : itemDesdobramentos.entidade.id
      ]
      
    }else{
      
      mapaSolicitacoes[chave] << [
        contratoNumero : itemDesdobramentos.interacaoContabilidade.contratacao.numeroTermo +"/"+itemDesdobramentos.interacaoContabilidade.contratacao.ano,
        contratoSequencial : itemDesdobramentos.interacaoContabilidade.contratacao.sequencial,
        numeroProcesso : itemDesdobramentos.interacaoContabilidade.contratacao.numeroProcesso +"/"+itemDesdobramentos.interacaoContabilidade.contratacao.anoProcesso,
        fornecedorNome : itemDesdobramentos.interacaoContabilidade.fornecedor.pessoa.nome,
        solicitacaoNumero : itemDesdobramentos.interacaoContabilidade.solicitacaoFornecimento.numero,
        solicitacaoData : itemDesdobramentos.interacaoContabilidade.dataReferencia,
        valorSolicitacao : itemDesdobramentos.valorIntegrar,
        empenho : itemDesdobramentos.numeroEmpenho,
        empenhoAno : itemDesdobramentos.empenhoContabilidade.anoEmpenho,
        entidade : itemDesdobramentos.entidade.nome,
        entidadeID : itemDesdobramentos.entidade.id
      ]
    }
    
  }
}

listaSolicit = [];

mapaSolicitacoes.each{ c,d ->
  
  mapaEmpenho.each{ a,b -> 
    if(a.empenhoNumero == c.empenho && a.entidadeID == c.entidadeID && a.empenhoAno == c.empenhoAno){
      empenhoData = a.empenhoData
    }
  }
  
  listaSolicit << [
    contratoNumero: c.contratoNumero,
    contratoSequencial: c.contratoSequencial,
    numeroProcesso: c.numeroProcesso,
    fornecedorNome: c.fornecedorNome,
    solicitacaoNumero: c.solicitacaoNumero,
    solicitacaoData: c.solicitacaoData,
    valorSolicitacao: c.valorSolicitacao,
    empenho: c.empenho,
    entidade: c.entidade,
    empenhoData: empenhoData
  ]
}

listaSolicit = listaSolicit.sort{a, b -> a.entidade <=> b.entidade ?: a.empenhoData <=> b.empenhoData ?: a.solicitacaoData <=> b.solicitacaoData ?: a.solicitacaoNumero <=> b.solicitacaoNumero}

listaSolicit.each{ a ->
  
  se(a.empenhoData != null){
    Fonte.inserirLinha([
      contratoNumero: a.contratoNumero,
      contratoSequencial: a.contratoSequencial,
      numeroProcesso: a.numeroProcesso,
      fornecedorNome: a.fornecedorNome,
      solicitacaoNumero: a.solicitacaoNumero,
      solicitacaoData: a.solicitacaoData,
      valorSolicitacao: a.valorSolicitacao,
      empenho: a.empenho,
      empenhoData: a.empenhoData,
      entidade: a.entidade
    ])
  }
  
}

retornar Fonte