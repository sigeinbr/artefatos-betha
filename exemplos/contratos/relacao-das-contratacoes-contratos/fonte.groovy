/* Criado por Gabriel Teixeira - DEV-342 - 09/08/2022 */

esquema = [
  
  // Dados da entidade
  entidadeId								: Esquema.caracter,
  entidadeNome								: Esquema.caracter,
  entidadeCnpj								: Esquema.caracter,
  entidadeBairro							: Esquema.caracter,
  entidadeEndereco							: Esquema.caracter,
  entidadeCep								: Esquema.caracter,
  entidadeNumero							: Esquema.caracter,
  entidadeComplemento						: Esquema.caracter,
  entidadeTelefone							: Esquema.caracter,
  entidadeEmail								: Esquema.caracter,
  entidadeSite								: Esquema.caracter,
  entidadeUfEstado							: Esquema.caracter,
  entidadeNomeMunicipio						: Esquema.caracter,
  totalRecebido							: Esquema.numero,//ticket 34335
  sequencialContratacao						: Esquema.numero,
  nomeFornecedor							: Esquema.caracter,
  numeroContratoAditivo						: Esquema.caracter,
  objetoContratacao							: Esquema.caracter,
  dataAssinatura							: Esquema.caracter,
  dataVencimento							: Esquema.caracter,
  tipoContratacao							: Esquema.caracter,
  valorContrato								: Esquema.numero,
  totalContrato								: Esquema.numero,
  saldoLiquidadoDoContrato					: Esquema.numero, // Valor executado
  saldoRestanteLiquidadoValorTotalContrato	: Esquema.numero,
];

fonte = Dados.dinamico.v2.novo(esquema);

/*Organiza os parâmetros recebidos*/
pEntidadeId				= parametros.pEntidadeId.valor?:nulo;
dataInicialContratacao	= parametros.dataInicial.valor?:nulo;
dataFinalContratacao	= parametros.dataFinal.valor?:nulo;
fornecedoresId	= parametros.fornecedores.selecionados.valor?:nulo;

criterios = "";
ordenacao = "";

se(pEntidadeId != nulo){
  criterios = "entidade.id in ($pEntidadeId)";
}

se(pEntidadeId != nulo && fornecedoresId != nulo){
  fornecedoresId = ("" + fornecedoresId).expressao(~/[\[\]]/).substituirPor("");
  criterios += " and fornecedor.id in ($fornecedoresId)";
}
se(pEntidadeId == nulo && fornecedoresId != nulo){
  fornecedoresId = ("" + fornecedoresId).expressao(~/[\[\]]/).substituirPor("");
  criterios += "fornecedor.id in ($fornecedoresId)";
}
imprimir criterios

ordenacao = "sequencial asc";

// Criar mapa de aditivos para pegar o valor aditivo
mapa = [:]

fonteAditivos = Dados.contratos.v1.contratacoes.aditivos;

dadosAditivos = fonteAditivos.busca(criterio: "entidade.id in ($pEntidadeId)", campos: "entidade(id, nome, cnpj, bairro, endereco, cep, numero, complemento, telefone, email, site, nomeEstado, nomeMunicipio), contratacao(id,sequencial,dataNovaVigenciaFinal, fornecedor(pessoa(nome)), numeroTermo, ano, objetoContratacao, dataAssinatura, dataFimVigencia, tipoObjeto(descricao), valorOriginal, valorSolFornec), valorAditivo",ordenacao: "contratacao.sequencial asc")

percorrer (dadosAditivos) { itemAditivos ->
  
  chave = [
    entidade: itemAditivos.entidade.id,
    sequencial: itemAditivos.contratacao.sequencial
  ]
  
  numeroContrato =  "$itemAditivos.contratacao.numeroTermo/$itemAditivos.contratacao.ano"
  
  se(mapa[chave]){
    mapa[chave].valorAditivo += itemAditivos.valorAditivo
    
  }senao {
    mapa[chave] = [
      entidadeId								: itemAditivos.entidade.id,
      entidadeNome								: itemAditivos.entidade.nome,
      entidadeCnpj								: itemAditivos.entidade.cnpj,
      entidadeBairro							: itemAditivos.entidade.bairro,
      entidadeEndereco							: itemAditivos.entidade.endereco,
      entidadeCep								: itemAditivos.entidade.cep,
      entidadeNumero							: itemAditivos.entidade.numero,
      entidadeComplemento						: itemAditivos.entidade.complemento,
      entidadeTelefone							: itemAditivos.entidade.telefone,
      entidadeEmail								: itemAditivos.entidade.email,
      entidadeSite								: itemAditivos.entidade.site,
      entidadeUfEstado							: itemAditivos.entidade.nomeEstado,
      entidadeNomeMunicipio						: itemAditivos.entidade.nomeMunicipio,
      sequencialContratacao						: itemAditivos.contratacao.sequencial,
      nomeFornecedor							: itemAditivos.contratacao.fornecedor.pessoa.nome,
      numeroContratoAditivo						: numeroContrato,
      objetoContratacao							: itemAditivos.contratacao.objetoContratacao,
      dataAssinatura							: itemAditivos.contratacao.dataAssinatura.formatar("dd/MM/yyyy") ,
      tipoContratacao							: itemAditivos.contratacao.tipoObjeto.descricao,
      valorContrato								: itemAditivos.contratacao.valorOriginal,
      valorAditivo								: itemAditivos.valorAditivo,
      saldoLiquidadoDoContrato					: itemAditivos.contratacao.valorSolFornec, // Valor executado	
      saldoRestanteLiquidadoValorTotalContrato	: 0,
    ]
  }  
}

// Lista de contratações
listaFonteLinha = []

saldoRestanteLiquidadoValorTotalContrato = 0

fonteContratacoes = Dados.contratos.v1.contratacoes;

dadosContratacoes = fonteContratacoes.busca(criterio: criterios,campos: "id, entidade(id, nome, cnpj, bairro, endereco, cep, numero, complemento, telefone, email, site, nomeEstado, nomeMunicipio), id, sequencial, anoProcesso, numeroProcesso, numeroTermo, objetoContratacao, dataAssinatura, valorOriginal, observacao, situacao, dataFimVigencia, dataNovaVigenciaFinal, ano,valorSolFornec,valorAditivos, fornecedor(pessoa(nome)), tipoObjeto(tipoObjeto, descricao), processoAdministrativo(numeroSequencial)")

percorrer (dadosContratacoes) { iContratacoes ->
  
  // TICKET 34335 >v
  
  totalRecebido =  Dados.contratos.v1.solicitacoesFornecimento.recebimentos.busca(criterio: "solicitacaoFornecimento.contratacao.id = $iContratacoes.id",campos: "valorTotal")
  totalRecebido = totalRecebido.collect{it.valorTotal}.sum()?:0//<<
  
  // TICKET 34335 >^
  
  chave = [
    entidade: iContratacoes.entidade.id,
    sequencial: iContratacoes.sequencial
  ]
  
  se(mapa[chave]) {
    valorAditivo = mapa[chave].valorAditivo
  }senao {
    valorAditivo = 0
  }
  
  dataVigenciaFinal = iContratacoes.dataNovaVigenciaFinal.formatar("dd/MM/yyyy") != '01/01/1800' ? iContratacoes.dataNovaVigenciaFinal : iContratacoes.dataFimVigencia
  
  se(dataInicialContratacao != nulo && dataFinalContratacao != nulo) {
    
    se(dataInicialContratacao <= iContratacoes.dataAssinatura && dataFinalContratacao >= iContratacoes.dataAssinatura) {
      
      numeroContrato =  "$iContratacoes.numeroTermo/$iContratacoes.ano"
      
      numeroContrato = numeroContrato == "0/0" ? "" : numeroContrato
      
      imprimir "numeroContrato: $numeroContrato"
      
      saldoRestanteLiquidadoValorTotalContrato = iContratacoes.valorOriginal - iContratacoes.valorSolFornec
      
      listaFonteLinha << [
        
        entidadeId									: iContratacoes.entidade.id,
        entidadeNome								: iContratacoes.entidade.nome,
        entidadeCnpj								: iContratacoes.entidade.cnpj,
        entidadeBairro								: iContratacoes.entidade.bairro,
        entidadeEndereco							: iContratacoes.entidade.endereco,
        entidadeCep									: iContratacoes.entidade.cep,
        entidadeNumero								: iContratacoes.entidade.numero,
        entidadeComplemento							: iContratacoes.entidade.complemento,
        entidadeTelefone							: iContratacoes.entidade.telefone,
        entidadeEmail								: iContratacoes.entidade.email,
        entidadeSite								: iContratacoes.entidade.site,
        entidadeUfEstado							: iContratacoes.entidade.nomeEstado,
        entidadeNomeMunicipio						: iContratacoes.entidade.nomeMunicipio,
        totalRecebido								: totalRecebido,//ticket 34335
        sequencialContratacao						: iContratacoes.sequencial,
        nomeFornecedor								: iContratacoes.fornecedor.pessoa.nome,
        numeroContratoAditivo						: numeroContrato,
        objetoContratacao							: iContratacoes.objetoContratacao,
        dataAssinatura								: iContratacoes.dataAssinatura.formatar("dd/MM/yyyy") ,
        dataVencimento								: dataVigenciaFinal.formatar("dd/MM/yyyy") != '01/01/1800' ? dataVigenciaFinal.formatar("dd/MM/yyyy") : "",
        tipoContratacao								: iContratacoes.tipoObjeto.descricao,
        valorContrato								: iContratacoes.valorOriginal,
        valorAditivoAcrescimos						: valorAditivo,
        saldoLiquidadoDoContrato					: iContratacoes.valorSolFornec, // Valor executado	
        saldoRestanteLiquidadoValorTotalContrato	: saldoRestanteLiquidadoValorTotalContrato,
        
      ]
    }
  }senao{
    numeroContrato =  "$iContratacoes.numeroTermo/$iContratacoes.ano"
    
    numeroContrato = numeroContrato == "0/0" ? "" : numeroContrato
    
    imprimir "numeroContrato: $numeroContrato"
    
    saldoRestanteLiquidadoValorTotalContrato = iContratacoes.valorOriginal - iContratacoes.valorSolFornec
    
    listaFonteLinha << [
      entidadeId									: iContratacoes.entidade.id,
      entidadeNome								: iContratacoes.entidade.nome,
      entidadeCnpj								: iContratacoes.entidade.cnpj,
      entidadeBairro								: iContratacoes.entidade.bairro,
      entidadeEndereco							: iContratacoes.entidade.endereco,
      entidadeCep									: iContratacoes.entidade.cep,
      entidadeNumero								: iContratacoes.entidade.numero,
      entidadeComplemento							: iContratacoes.entidade.complemento,
      entidadeTelefone							: iContratacoes.entidade.telefone,
      entidadeEmail								: iContratacoes.entidade.email,
      entidadeSite								: iContratacoes.entidade.site,
      entidadeUfEstado							: iContratacoes.entidade.nomeEstado,
      entidadeNomeMunicipio						: iContratacoes.entidade.nomeMunicipio,
      totalRecebido								: totalRecebido,//ticket 34335
      sequencialContratacao						: iContratacoes.sequencial,
      nomeFornecedor								: iContratacoes.fornecedor.pessoa.nome,
      numeroContratoAditivo						: numeroContrato,
      objetoContratacao							: iContratacoes.objetoContratacao,
      dataAssinatura								: iContratacoes.dataAssinatura.formatar("dd/MM/yyyy") ,
      dataVencimento								: dataVigenciaFinal.formatar("dd/MM/yyyy") != '01/01/1800' ? dataVigenciaFinal.formatar("dd/MM/yyyy") : "",
      tipoContratacao								: iContratacoes.tipoObjeto.descricao,
      valorContrato								: iContratacoes.valorOriginal,
      valorAditivoAcrescimos						: valorAditivo,  
      saldoLiquidadoDoContrato					: iContratacoes.valorSolFornec, // Valor executado	
      saldoRestanteLiquidadoValorTotalContrato	: saldoRestanteLiquidadoValorTotalContrato,
    ]
  }
}

percorrer(listaFonteLinha) { i ->
  
  imprimir "==========================="
  imprimir "i: $i"
  imprimir "ia: $i.sequencialContratacao"
  imprimir "ia: $i.dataVencimento"
  
  totalContrato =  i.valorContrato + i.valorAditivoAcrescimos
  saldoRestanteLiquidadoValorTotalContrato = totalContrato - i.saldoLiquidadoDoContrato
  
  imprimir totalContrato
  imprimir saldoRestanteLiquidadoValorTotalContrato
  
  fonte.inserirLinha([
    entidadeId									: i.entidadeId,
    entidadeNome								: i.entidadeNome,
    entidadeCnpj								: i.entidadeCnpj,
    entidadeBairro								: i.entidadeBairro,
    entidadeEndereco							: i.entidadeEndereco,
    entidadeCep								: i.entidadeCep,
    entidadeNumero								: i.entidadeNumero,
    entidadeComplemento						: i.entidadeComplemento,
    entidadeTelefone							: i.entidadeTelefone,
    entidadeEmail								: i.entidadeEmail,
    entidadeSite								: i.entidadeSite,
    entidadeUfEstado							: i.entidadeUfEstado,
    entidadeNomeMunicipio						: i.entidadeNomeMunicipio,
    totalRecebido								: i.totalRecebido, //ticket 34335
    sequencialContratacao						: i.sequencialContratacao,
    nomeFornecedor 								: i.nomeFornecedor,
    numeroContratoAditivo 						: i.numeroContratoAditivo,
    objetoContratacao 							: i.objetoContratacao,
    dataAssinatura 								: i.dataAssinatura,
    dataVencimento 								: i.dataVencimento,
    tipoContratacao 							: i.tipoContratacao,
    valorContrato 								: i.valorContrato,
    totalContrato 								: totalContrato,
    saldoLiquidadoDoContrato 				  	: i.saldoLiquidadoDoContrato, // Valor executado	
    saldoRestanteLiquidadoValorTotalContrato 	: saldoRestanteLiquidadoValorTotalContrato,
  ]);
}
retornar fonte;