//definindo esquema
esquema = [
  ano		           : Esquema.inteiro,
  termo                : Esquema.inteiro,
  processo             : Esquema.inteiro,
  licitacao            : Esquema.caracter,
  fornecedor           : Esquema.caracter,
  instrumento          : Esquema.caracter,
  modalidade           : Esquema.caracter,
  tipoObjeto           : Esquema.caracter,
  objeto			   : Esquema.caracter,	
  vencimentoContrato   : Esquema.data,
  nomeFiscal		   : Esquema.caracter,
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

if(p_ano){criterioContratacoes += " and ano = $p_ano"}

if(p_fornecedor){criterioContratacoes += " and fornecedor.id = $p_fornecedor"}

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

if(p_processo){criterioContratacoes += " and numeroProcesso = $p_processo"}

if(p_tipoObjeto){criterioContratacoes += " and tipoObjeto.descricao = '$p_tipoObjeto'"}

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


//acessando fonte de dados das contratações
camposContratacoes = "entidade(id), ano, numeroTermo, numeroProcesso, processoAdministrativo(modalidadeLegal, numeroSequencial), tipoObjeto.id, tipoObjeto.descricao,";
camposContratacoes += "fornecedor.pessoa.nome, fornecedor.id, tipoInstrumento.classificacao, dataNovaVigenciaFinal, dataFimVigencia, objetoContratacao, situacao";

fonteContratacoes = Dados.contratos.v1.contratacoes;
dadosContratacoes = fonteContratacoes.busca(campos: camposContratacoes, criterio: criterioContratacoes);

percorrer (dadosContratacoes) { itemContratacoes ->
  
	//consultando fonte de responsáveis dos contratos para resgatar o nome do fiscal
    r_entidade = itemContratacoes.entidade.id
    r_ano = itemContratacoes.ano
    r_termo = itemContratacoes.numeroTermo
  	r_processo = itemContratacoes.numeroProcesso
    r_tipo = "FISCAL";	
    
  	criterioResponsaveis = "entidade.id = $r_entidade and contratacao.ano = $r_ano and contratacao.numeroTermo = $r_termo and contratacao.numeroProcesso = $r_processo and tipoResponsavelContrato.classificacao = '$r_tipo'" 
    fonteResponsaveis = Dados.contratos.v1.contratacoes.responsaveis;
	dadosResponsaveis = fonteResponsaveis.busca(campos: "tipoResponsavelContrato.classificacao, responsavel.pessoa.nome, contratacao.numeroTermo, contratacao.numeroProcesso, contratacao.ano, entidade.id", criterio: criterioResponsaveis)
	
	percorrer (dadosResponsaveis) { itemResponsaveis ->
      
      	//imprimindo para validação do script
      	imprimir "***"+emissao+"***"
      	imprimir "Ano: " + itemContratacoes.ano
    	imprimir "Termo: " + itemContratacoes.numeroTermo 
  		imprimir "Processo: " + itemContratacoes.numeroProcesso
      	imprimir "Licitacao: " + itemContratacoes.processoAdministrativo.numeroSequencial
      	imprimir "Fornecedor: " + itemContratacoes.fornecedor.pessoa.nome + " | " +itemContratacoes.fornecedor.id  
      	imprimir "Instrumento: " + itemContratacoes.tipoInstrumento.classificacao
      	imprimir "Modalidade: " + itemContratacoes.processoAdministrativo.modalidadeLegal
      	imprimir "Vencimento: " + ((Datas.ano(itemContratacoes.dataNovaVigenciaFinal) == 1800) ? itemContratacoes.dataFimVigencia : itemContratacoes.dataNovaVigenciaFinal)
        imprimir "Fiscal: " + itemResponsaveis.responsavel.pessoa.nome
      	imprimir "Objeto: " + itemContratacoes.objetoContratacao
      	imprimir "Tipo objeto: " + itemContratacoes.tipoObjeto.id + " | " + itemContratacoes.tipoObjeto.descricao
        imprimir "---------------------------------------------------------------------------------------"
    
       	//inserindo dados no esquema 	
    	fonte.inserirLinha(
				ano		          	 : itemContratacoes.ano,
				termo                : itemContratacoes.numeroTermo,
				processo             : itemContratacoes.numeroProcesso,
				licitacao            : itemContratacoes.processoAdministrativo.numeroSequencial,
				fornecedor           : itemContratacoes.fornecedor.pessoa.nome,
				instrumento          : itemContratacoes.tipoInstrumento.classificacao,
       			objeto			     : itemContratacoes.objetoContratacao,
          		tipoObjeto           : itemContratacoes.tipoObjeto.descricao,
      			modalidade			 : itemContratacoes.processoAdministrativo.modalidadeLegal,	
				vencimentoContrato   : ((Datas.ano(itemContratacoes.dataNovaVigenciaFinal) == 1800) ? itemContratacoes.dataFimVigencia : itemContratacoes.dataNovaVigenciaFinal),
              	nomeFiscal			 : itemResponsaveis.responsavel.pessoa.nome,		
          		emissaoStatus        : emissao
 	 	) 
	}  
}
  
retornar fonte


