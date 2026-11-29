// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [
  idContratos : Esquema.inteiro, 
  idEntidade : Esquema.inteiro, 
  entidadeNome : Esquema.caracter, 
  sequencialContrato : Esquema.inteiro, 
  numeroContrato : Esquema.caracter, 
  fornecedorContrato : Esquema.caracter, 
  tipoFornecedor : Esquema.caracter, 
  cpfCnpjFornecedor : Esquema.caracter, 
  mesAnoAssinatura : Esquema.caracter,
  valorContrato: Esquema.numero,
  seqContratoAditivo: Esquema.inteiro,
  idAditivo : Esquema.inteiro, 
  sequencialAditivo : Esquema.inteiro, 
  descricaoAditivo : Esquema.caracter,
  valorAditivo : Esquema.numero,
  dataAtivo : Esquema.caracter,
  numeroContratoAditivo: Esquema.inteiro,
  tipo:Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ])),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

/*PARAMETROS*/
p_exercicio = parametros.p_exercicio?.valor?:nulo;
p_consolidado = parametros.p_consolidado?.selecionado?.valor?:nulo;
p_entidadeId = parametros.p_entidadeId?.valor?:nulo;
p_mes = parametros.p_mes.selecionado?.valor?:nulo;
p_idFornecedor = parametros.p_idFornecedor?.valor?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

//imprimir "codigoAssinatura: $codigoAssinatura"

// LISTA ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)		

/*FONTE DE DADOS*/
fonteContratos = Dados.contratos.v1.contratacoes
camposFonte = "entidade(id,nome),sequencial,numeroTermo,ano,dataAssinatura,valorOriginal,fornecedor.id,fornecedor.pessoa(tipo,nome,cpfCnpj)"
criterioFonte = "ano = $p_exercicio";
ordenacaoFonte = "entidade.id asc"

se(p_mes){ 
  //Identifica a data inicial e final com base no parametro mes
  se(p_mes == "1" || p_mes == "3" || p_mes == "5" || p_mes == "7" || p_mes == "8" || p_mes == "10" || p_mes == "12"){
    dia = 31;
  }
  se(p_mes == "4" || p_mes == "6" || p_mes == "9" || p_mes == "11"){
    dia = 30;
  }
  se(p_mes == "2"){
    data = Datas.data(p_exercicio,3,1);
    data = data.removeDias(1);
    dia = Datas.dia(data);
  }
  se(p_mes != "10" && p_mes != "11" && p_mes != "12"){
    p_mes = "0$p_mes"
  }
  
  dataCriterioInicial = "$p_exercicio-$p_mes-01";
  dataCriterioFinal = "$p_exercicio-$p_mes-$dia";
  //FIM
  
  //criterioFonte += " and dataAssinatura >= $dataCriterioInicial and dataAssinatura <= $dataCriterioFinal";
}senao{
  
  dataCriterioInicial = "$p_exercicio-01-01";
  dataCriterioFinal = "$p_exercicio-12-31";
  //FIM
  
}

criterioFonte += " and dataAssinatura >= $dataCriterioInicial and dataAssinatura <= $dataCriterioFinal";

se(p_entidadeId) { 
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and entidade.id in ($p_entidadeId)"; 
}

se(p_idFornecedor) { 
  p_idFornecedor = ("" + p_idFornecedor).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and fornecedor.id in ($p_idFornecedor)"; 
}

/*PERCORRENDO A FONTE DE DADOS*/
percorrer(fonteContratos.busca(campos:camposFonte, criterio: criterioFonte, ordenacao: ordenacaoFonte  )){ contratos ->
  
  idContratos = contratos.id;
  idEntidade = contratos.entidade.id;
  entidadeNome = contratos.entidade.nome;
  sequencialContrato = contratos.sequencial;
  numeroContrato = contratos.numeroTermo;
  anoContrato = contratos.ano;
  fornecedorContrato = contratos.fornecedor.pessoa.nome;
  tipoFornecedor = contratos.fornecedor.pessoa.tipo;
  se(tipoFornecedor == "JURIDICA"){tipoFornecedor = "CNPJ"}senao{tipoFornecedor = "CPF"}  
  cpfCnpjFornecedor = utilitarios.formatacoesUtilitarias(tipoFornecedor,contratos.fornecedor.pessoa.cpfCnpj);
  tipoContrato = "1";
  mesAnoAssinatura = Datas.formatar(contratos.dataAssinatura,'MM/yyyy');
  valorContrato = contratos.valorOriginal;      
  
  
  fonte.inserirLinha([
    idContratos : idContratos,
    idEntidade  : idEntidade,
    entidadeNome : entidadeNome, 
    sequencialContrato : sequencialContrato, 
    numeroContrato : numeroContrato, 
    fornecedorContrato : fornecedorContrato, 
    tipoFornecedor : tipoFornecedor, 
    cpfCnpjFornecedor : cpfCnpjFornecedor, 
    mesAnoAssinatura : mesAnoAssinatura,
    valorContrato: valorContrato,
    numeroContratoAditivo: 0,
    tipo: "Normal",
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
  ]);
}

//FIM CONTRATOS

fontesAditivos = Dados.contratos.v1.contratacoes.aditivos
camposAditivos = "id,sequencial,dataAditivo,valorAditivo,tipoAditivo.descricao,contratacao(id,sequencial,numeroTermo,dataAssinatura),entidade(id,nome),contratacao.fornecedor.id, contratacao.fornecedor.pessoa(nome,tipo,cpfCnpj)"

criterioAditivos = "contratacao.ano = $p_exercicio and dataAditivo >= $dataCriterioInicial and dataAditivo <= $dataCriterioFinal";

/*se(p_mes){
criterioAditivos += ;
}senao{
criterioAditivos += " and dataAditivo >= $dataCriterioInicial and dataAditivo <= $dataCriterioFinal";
}*/

se(p_idFornecedor) { 
  criterioAditivos += " and contratacao.fornecedor.id in ($p_idFornecedor)"; 
}

se(p_entidadeId) { 
  criterioAditivos += " and entidade.id in ($p_entidadeId)"; 
}

fontesAditivos = fontesAditivos.busca(campos: camposAditivos , criterio: criterioAditivos);

percorrer(fontesAditivos){ aditivos -> 
  idContratos = aditivos.contratacao.id;  
  idEntidade  = aditivos.entidade.id; 
  entidadeNome = aditivos.entidade.nome;
  sequencialContrato = aditivos.contratacao.sequencial; 
  numeroContrato = aditivos.contratacao.numeroTermo;
  numeroContratoAditivo = aditivos.sequencial;
  fornecedorContrato = aditivos.contratacao.fornecedor.pessoa.nome;
  tipoFornecedor = aditivos.contratacao.fornecedor.pessoa.tipo;
  se(tipoFornecedor == "JURIDICA"){tipoFornecedor = "CNPJ"}senao{tipoFornecedor = "CPF"}  
  cpfCnpjFornecedor = utilitarios.formatacoesUtilitarias(tipoFornecedor,aditivos.contratacao.fornecedor.pessoa.cpfCnpj);
  valorContrato = aditivos.valorAditivo;
  mesAnoAssinatura = Datas.formatar(aditivos.dataAditivo,'MM/yyyy');
  
  fonte.inserirLinha([
    idContratos: idContratos,
    idEntidade  : idEntidade, 
    entidadeNome : entidadeNome, 
    sequencialContrato : sequencialContrato, 
    numeroContrato :  numeroContrato,
    fornecedorContrato: fornecedorContrato,
    tipoFornecedor: tipoFornecedor,
    cpfCnpjFornecedor: cpfCnpjFornecedor,
    numeroContratoAditivo: numeroContratoAditivo,
    valorContrato: valorContrato,
    mesAnoAssinatura : mesAnoAssinatura,
    tipo: "Aditivo: ",
    listaAssinaturas: listaAssinaturas, 
    siaficIdentificacao: siaficIdentificacao 
  ]);  
}
//FIM ADITIVOS DE CONTRATOS


/*CADASTRO DE DIVIDAS*/
cpfCnpjFornecedor = "";
fontesDividas = Dados.contabilidade.v1.dividas
camposDividas = "exercicio.ano,entidade.id,entidade.nome,id,data,numero,valor,credor(tipo,nome,id),credor.credorFisica.pessoaFisica.cpf,credor.credorJuridica.pessoaJuridica.cnpj,tipo.complemento"

criterioDividas = "exercicio.ano = $p_exercicio and data >= $dataCriterioInicial and data <= $dataCriterioFinal";

/*se(p_mes){
criterioDividas += " and data >= $dataCriterioInicial and data <= $dataCriterioFinal";
}*/

se(p_idFornecedor) { 
  criterioDividas += " and credor.id in ($p_idFornecedor)"; 
}

se(p_entidadeId) { 
  criterioDividas += " and entidade.id in ($p_entidadeId)"; 
}

fontesDividas = fontesDividas.busca(campos: camposDividas,  criterio: criterioDividas);

percorrer(fontesDividas){ divida -> 
  
  idContratos = 0;  
  idEntidade  = divida.entidade.id; 
  entidadeNome = divida.entidade.nome;
  sequencialContrato = 0; 
  numeroContrato = divida.numero;
  numeroContratoAditivo = 0;
  fornecedorContrato = divida.credor.nome;
  tipoFornecedor = divida.credor.tipo;
  se(tipoFornecedor == "JURIDICA"){
    cpfCnpjFornecedor = utilitarios.formatacoesUtilitarias("CNPJ",divida.credor.credorJuridica.pessoaJuridica.cnpj);
  }
  se(tipoFornecedor == "FISICA"){
    cpfCnpjFornecedor = utilitarios.formatacoesUtilitarias("CPF",divida.credor.credorFisica.pessoaFisica.cpf);
  }
  se(tipoFornecedor == "OUTROS"){
    cpfCnpjFornecedor = "Não informado";
  }
  valorContrato = divida.valor;
  mesAnoAssinatura = Datas.formatar(divida.data,'MM/yyyy');
  tipo = "-";
  se(divida.tipo.complemento == "INTERNO"){
    tipo = "Dívida/Interna"
  }senao{
    tipo = "Dívida/Externa"
  }    
  
  fonte.inserirLinha([
    idContratos: idContratos,
    idEntidade  : idEntidade, 
    entidadeNome : entidadeNome, 
    sequencialContrato : sequencialContrato, 
    numeroContrato :  numeroContrato,
    fornecedorContrato: fornecedorContrato,
    tipoFornecedor: tipoFornecedor,
    cpfCnpjFornecedor: cpfCnpjFornecedor,
    numeroContratoAditivo: numeroContratoAditivo,
    valorContrato: valorContrato,
    mesAnoAssinatura : mesAnoAssinatura,
    tipo: tipo, 
	siaficIdentificacao: siaficIdentificacao,
	listaAssinaturas: listaAssinaturas
  ]);  
}

/*FIM DIVIDA*/

retornar fonte;
