esquema = [
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  
  entidadeNome: Esquema.caracter,
  numeroSF_int: Esquema.numero,
  numeroSF: Esquema.caracter,
  sequencial: Esquema.numero,
  dataSF: Esquema.data,
  numeroContrato: Esquema.caracter,
  numeroProcAdm: Esquema.caracter,
  fornecedor: Esquema.caracter,
  status: Esquema.caracter,
  valorSF: Esquema.numero,
];

fonte = Dados.dinamico.v2.novo(esquema);
fonteEntidades = Dados.compras.v1.entidades;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = itemEntidades?.cep ?: "";  
  entidade_telefone = itemEntidades?.telefone ?: "";
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}


pEntidade = parametros.pEntidade.selecionados.valor
pDataInicial = parametros.pDataInicial.valor.format("yyyy-MM-dd")
anoInicial = parametros.pDataInicial.valor.ano
pDataFinal = parametros.pDataFinal.valor.format("yyyy-MM-dd")
anoFinal = parametros.pDataFinal.valor.ano

if(anoInicial != anoFinal){
  suspender "As datas inicial e final devem pertencer ao mesmo exercício. Favor revisar os parâmetros!"
}

criterioInteracoesContabilidade = "interacaoContabilidade.dataReferencia >= $pDataInicial and interacaoContabilidade.dataReferencia <= $pDataFinal"

idsSfsInteracoes = Dados.contratos.v1.interacoesContabilidade.desdobramentos.busca(criterio: criterioInteracoesContabilidade, campos: "interacaoContabilidade(solicitacaoFornecimento(id))").collect{ it.interacaoContabilidade.solicitacaoFornecimento.id }

criterioSolicitacaoFornecimento = "dataSolicitacao >= $pDataInicial and dataSolicitacao <= $pDataFinal"

if(pEntidade){
  criterioSolicitacaoFornecimento += " and entidade.id in (${pEntidade.join(", ")})"
}

dadosSF = Dados.contratos.v1.solicitacoesFornecimento.busca(criterio: criterioSolicitacaoFornecimento, campos: "id, numero, dataSolicitacao, vlTotalSolFornec, contratacao(sequencial, anoProcesso, numeroProcesso, numeroTermo, ano, fornecedor(pessoa(nome))), entidade.nome").each{ itemSF ->
  
  idSf = itemSF.id
  
  if(idsSfsInteracoes && idsSfsInteracoes.contains(idSf)){
    return
  }
  
  numeroSF = "$itemSF.numero/${itemSF.dataSolicitacao.ano()}" 
  numeroContrato = "$itemSF.contratacao.numeroTermo/$itemSF.contratacao.ano"
  numeroProcesso = "$itemSF.contratacao.numeroProcesso/$itemSF.contratacao.anoProcesso"
  
  fonte.inserirLinha(
    entidadeNome: itemSF.entidade.nome,
    numeroSF_int: itemSF.numero,
    numeroSF: numeroSF,
    dataSF: itemSF.dataSolicitacao,
    sequencial: itemSF.contratacao.sequencial,
    numeroContrato: numeroContrato,
    numeroProcAdm: numeroProcesso,
    fornecedor: itemSF.contratacao.fornecedor.pessoa.nome,
    status: "",
    valorSF: itemSF.vlTotalSolFornec,  
    entidade_cnpj: entidade_cnpj,
    entidade_bairro: entidade_bairro,
    entidade_endereco: entidade_endereco,
    entidade_cep: entidade_cep,
    entidade_numero: entidade_numero,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_nomeMunicipio: entidade_nomeMunicipio,
  )
}

retornar fonte;