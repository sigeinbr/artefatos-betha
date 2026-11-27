//definindo esquema
esquema = [
  ano		           : Esquema.inteiro,
  sequencial           : Esquema.caracter,
  termo                : Esquema.inteiro,
  processo             : Esquema.inteiro,
  licitacao            : Esquema.caracter,
  fornecedor           : Esquema.caracter,
  instrumento          : Esquema.caracter,
  modalidade           : Esquema.caracter,
  tipoObjeto           : Esquema.caracter,
  objeto			   : Esquema.caracter,
  dtAssinatura         : Esquema.caracter,
  dtInicio             : Esquema.caracter,
  vencimentoContrato   : Esquema.data,
  valorContrato        : Esquema.numero,
  listFiscais          : Esquema.lista(Esquema.objeto([
    nome : Esquema.caracter,
    tipo : Esquema.caracter,
    dtInicial : Esquema.caracter,
    dtFinal : Esquema.caracter
  ])),
  emissaoStatus		   : Esquema.caracter	
]
fonte = Dados.dinamico.v2.novo(esquema);

//setando parametros recebidos 
p_entidade     = parametros.p_entidade.valor;
p_ano          = parametros.p_ano.valor?:nulo;
p_fornecedor   = parametros.p_fornecedor.selecionado;
p_termo        = parametros.p_termo.selecionados;
p_processo     = parametros.p_processo.valor?:nulo;
p_tipoObjeto   = parametros.p_tipoObjeto.selecionado;
p_instrumento  = parametros.p_instrumento.selecionados;
p_emissao	   = parametros.p_emissao.selecionado.valor;	

//montando critérios de busca*******************************************************************************************************************************
criterioContratacoes = "entidade.id = $p_entidade"; 

if(p_ano){
  criterioContratacoes += " and ano = $p_ano"
}

if(p_fornecedor){
  criterioContratacoes += " and fornecedor.id = $p_fornecedor"
}

if(p_termo){
  percorrer(p_termo){
    se(indice == 0){
      p_termoAux = ("" + p_termo[indice]).substituir("[","").substituir("]","");  
      criterioContratacoes += " and (numeroTermo = $p_termoAux"
    }senao{
      p_termoAux = ("" + p_termo[indice]).substituir("[","").substituir("]","");
      criterioContratacoes += " or numeroTermo = $p_termoAux"
    }  
  }
  criterioContratacoes += ")"  
}  

if(p_processo){
  criterioContratacoes += " and numeroProcesso = $p_processo"
}

if(p_tipoObjeto){
  criterioContratacoes += " and tipoObjeto.descricao = '$p_tipoObjeto'"
}

if(p_instrumento){
  percorrer(p_instrumento){   
    se(indice == 0){
      p_instrumentoAux = ("" + p_instrumento[indice]).substituir("[","").substituir("]","");
      criterioContratacoes += " and (tipoInstrumento.classificacao = '$p_instrumentoAux'"  
    }senao{
      p_instrumentoAux = ("" + p_instrumento[indice]).substituir("[","").substituir("]","");
      criterioContratacoes += " or tipoInstrumento.classificacao = '$p_instrumentoAux'"  
    }  
  }
  criterioContratacoes += ")"
}


//filtro "Emitir"
dataPadrao 	= Datas.hoje().formatar('yyyy-MM-dd');
emissao = "Listagem de TODOS os contratos";

if(p_emissao == "VENCER"){
  criterioContratacoes += " and ((dataNovaVigenciaFinal is null and dataFimVigencia > $dataPadrao) or (dataNovaVigenciaFinal > $dataPadrao))";
  emissao = "Listagem dos contratos À VENCER";
}
if(p_emissao == "VENCIDOS"){
  criterioContratacoes += " and ((dataNovaVigenciaFinal is null and dataFimVigencia < $dataPadrao) or (dataNovaVigenciaFinal < $dataPadrao))";
  emissao = "Listagem dos contratos VENCIDOS";
}
if(p_emissao == "CANCELADOS"){
  criterioContratacoes += " and situacao = 'CANCELADO'";
  emissao = "Listagem dos contratos CANCELADOS";
}

imprimir criterioContratacoes
//FIM criterios*********************************************************************************************************************************************

r_vlAditivo = 0

//acessando fonte de dados das contratações
camposContratacoes = "entidade(id), ano, numeroTermo, numeroProcesso, processoAdministrativo(modalidadeLegal, descricaoModalidade, numeroSequencial), tipoObjeto.id, tipoObjeto.descricao,";
camposContratacoes += "sequencial, fornecedor.pessoa.nome, fornecedor.id, tipoInstrumento.classificacao, tipoInstrumento.descricao, dataNovaVigenciaFinal, dataFimVigencia, objetoContratacao, situacao, dataAssinatura, dataInicioVigencia, valorOriginal, valorAditivos";

fonteContratacoes = Dados.contratos.v1.contratacoes;
dadosContratacoes = fonteContratacoes.busca(campos: camposContratacoes, criterio: criterioContratacoes);

percorrer (dadosContratacoes) { itemContratacoes ->
  listFiscais = []
  
  //consultando fonte de responsáveis dos contratos para resgatar o nome do fiscal
  r_entidade = itemContratacoes.entidade.id
  r_ano = itemContratacoes.ano
  r_termo = itemContratacoes.numeroTermo
  r_processo = itemContratacoes.numeroProcesso
  r_tipo = "FISCAL";
  r_vlAditivo = itemContratacoes.valorAditivos.collect{it}.sum{it}
  
  criterioResponsaveis = "entidade.id = $r_entidade and contratacao.ano = $r_ano and contratacao.numeroTermo = $r_termo and contratacao.numeroProcesso = $r_processo and tipoResponsavelContrato.classificacao = '$r_tipo'" 
  fonteResponsaveis = Dados.contratos.v1.contratacoes.responsaveis;
  dadosResponsaveis = fonteResponsaveis.busca(campos: "responsavel.pessoa.nome, tipoResponsavelContrato.descricao, dataInicioResponsabilidade, dataFinalResponsabilidade", criterio: criterioResponsaveis)
  
  percorrer (dadosResponsaveis) { itemResponsaveis ->
    
    listFiscais << [
      nome : itemResponsaveis.responsavel.pessoa.nome,
      tipo : itemResponsaveis.tipoResponsavelContrato.descricao,
      dtInicial : itemResponsaveis.dataInicioResponsabilidade.formatar("dd/MM/yyyy"),
      dtFinal : itemResponsaveis.dataFinalResponsabilidade.formatar("dd/MM/yyyy")
    ]
    imprimir listFiscais
  }

  se(listFiscais.size() == 0){
    continuar()
  } senao {
    
    //imprimindo para validação do script
    imprimir "***"+emissao+"***"
    imprimir "Ano: " + itemContratacoes.ano
    imprimir "Sequencial: " + itemContratacoes.sequencial
    imprimir "Termo: " + itemContratacoes.numeroTermo 
    imprimir "Processo: " + itemContratacoes.numeroProcesso
    imprimir "Licitacao: " + itemContratacoes.processoAdministrativo.numeroSequencial
    imprimir "Fornecedor: " + itemContratacoes.fornecedor.pessoa.nome + " | " +itemContratacoes.fornecedor.id  
    imprimir "Instrumento: " + itemContratacoes.tipoInstrumento.descricao
    imprimir "Modalidade: " + itemContratacoes.processoAdministrativo.descricaoModalidade
    imprimir "Data Assinatura: " + itemContratacoes.dataAssinatura
    imprimir "Data Inicio: " + itemContratacoes.dataInicioVigencia
    imprimir "Vencimento: " + ((Datas.ano(itemContratacoes.dataNovaVigenciaFinal) == 1800) ? itemContratacoes.dataFimVigencia : itemContratacoes.dataNovaVigenciaFinal)
    imprimir "Objeto: " + itemContratacoes.objetoContratacao
    imprimir "Tipo objeto: " + itemContratacoes.tipoObjeto.id + " | " + itemContratacoes.tipoObjeto.descricao
    imprimir "Valor Original " + itemContratacoes.valorOriginal
    imprimir "Valor Aditivio " + itemContratacoes.valorAditivos
    imprimir "Valor Contrato " + (itemContratacoes.valorOriginal + r_vlAditivo)
    imprimir "ListFiscais" + listFiscais
    imprimir "---------------------------------------------------------------------------------------"
    
    //inserindo dados no esquema
    registro = [
      ano		           : itemContratacoes.ano,
      sequencial           : itemContratacoes.sequencial,
      termo                : itemContratacoes.numeroTermo,
      processo             : itemContratacoes.numeroProcesso,
      licitacao            : itemContratacoes.processoAdministrativo.numeroSequencial,
      fornecedor           : itemContratacoes.fornecedor.pessoa.nome,
      instrumento          : itemContratacoes.tipoInstrumento.descricao,
      objeto			   : itemContratacoes.objetoContratacao,
      tipoObjeto           : itemContratacoes.tipoObjeto.descricao,
      modalidade		   : itemContratacoes.processoAdministrativo.descricaoModalidade,	
      dtAssinatura         : itemContratacoes.dataAssinatura != null ? itemContratacoes.dataAssinatura.formatar("dd/MM/yyyy") : "",
      dtInicio             : itemContratacoes.dataInicioVigencia.formatar("dd/MM/yyyy"),
      vencimentoContrato   : ((Datas.ano(itemContratacoes.dataNovaVigenciaFinal) == 1800) ? itemContratacoes.dataFimVigencia : itemContratacoes.dataNovaVigenciaFinal),
      valorContrato        : itemContratacoes.valorOriginal + r_vlAditivo,
      listFiscais          : listFiscais,
      emissaoStatus        : emissao
    ]
    imprimir registro
    fonte.inserirLinha(registro) 
  }
}

retornar fonte