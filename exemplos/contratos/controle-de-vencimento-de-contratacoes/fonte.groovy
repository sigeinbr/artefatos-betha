//definindo esquema
esquema = [
  ano		           : Esquema.inteiro,
  termo                : Esquema.inteiro,
  processo             : Esquema.inteiro,
  licitacao            : Esquema.caracter,
  fornecedor           : Esquema.caracter,
  instrumento          : Esquema.caracter,
  modalidade           : Esquema.caracter,
  objeto			   : Esquema.caracter,	
  vencimentoContrato   : Esquema.data,
  vencimentoAditivo    : Esquema.data,
 		
]
fonte = Dados.dinamico.v2.novo(esquema);

//criando variáveis para construção de filtro por "modalidade legal"
modalidadeAux = "";
modalidadeLegal = "";
modalidadeLista = [];
modalidadelistaAux = "";

//setando parametros recebidos 
p_entidade     = parametros.p_entidade.valor?:nulo;
p_ano          = parametros.p_ano.valor?:nulo;
p_termo        = parametros.p_termo.valor?:nulo;
p_processo     = parametros.p_processo.valor?:nulo;
p_instrumento  = parametros.p_instrumento.selecionados;
p_modalidade   = parametros.p_modalidade.selecionados;
p_emissao	   = parametros.p_emissao.selecionado.valor;	
imprimir p_entidade

//montando critérios de busca
criterioContratacoes = "entidade.id = $p_entidade"; 

if(p_ano){criterioContratacoes += " and ano = $p_ano"}

if(p_termo){criterioContratacoes += " and numeroTermo = $p_termo"}

if(p_processo){criterioContratacoes += " and numeroProcesso = $p_processo"}

if(p_instrumento){
	percorrer(p_instrumento){   
      	se(indice == 0){
        p_instrumento1 = ("" + p_instrumento[indice]).substituir("[","").substituir("]","");
		criterioContratacoes += " and (tipoInstrumento.classificacao = '$p_instrumento1'"  
        }senao{
        p_instrumento1 = ("" + p_instrumento[indice]).substituir("[","").substituir("]","");
		criterioContratacoes += " or tipoInstrumento.classificacao = '$p_instrumento1'"  
        }  
    }
criterioContratacoes += ")"
}

percorrer(p_modalidade){
	modalidadeLegal = ("" + p_modalidade[indice]).substituir("[","").substituir("]","");
  	modalidadeLista << modalidadeLegal
} 



dataPadrao 	= Datas.hoje().formatar('yyyy-MM-dd')

if(p_emissao == "VENCER"){
  criterioContratacoes += " and ((dataNovaVigenciaFinal is null and dataFimVigencia > $dataPadrao) or (dataNovaVigenciaFinal > $dataPadrao))"
}

if(p_emissao == "VENCIDOS"){
  criterioContratacoes += " and ((dataNovaVigenciaFinal is null and dataFimVigencia < $dataPadrao) or (dataNovaVigenciaFinal < $dataPadrao))"
}



//acessando fonte de dados das contratações
fonteContratacoes = Dados.contratos.v1.contratacoes;
dadosContratacoes = fonteContratacoes.busca(campos: "entidade(id), ano, numeroTermo, numeroProcesso,processoAdministrativo(modalidadeLegal, numeroSequencial), fornecedor(pessoa(nome)), tipoInstrumento(classificacao), dataNovaVigenciaFinal, dataFimVigencia, objetoContratacao", criterio: criterioContratacoes);

//(não existe filtro padrão nessa fonte para o campo "processoAdministrativo.modalidadeLegal", portanto a seguir criei o filtro manualmente

//inserindo dados no esquema se o parâmetro "p_modalidade" foi selecionado 
if(p_modalidade){ 
	percorrer (dadosContratacoes) { itemContratacoes ->
 	modalidadeAux = itemContratacoes.processoAdministrativo.modalidadeLegal
      
		percorrer (modalidadeLista){
    		modalidadeListaAux = ("" + modalidadeLista[indice]).substituir("[","").substituir("]","");
    		if(modalidadeAux == modalidadeListaAux) {
    			imprimir  itemContratacoes 
  				fonte.inserirLinha(
					ano		          	 : itemContratacoes.ano,
					termo                : itemContratacoes.numeroTermo,
					processo             : itemContratacoes.numeroProcesso,
					licitacao            : itemContratacoes.processoAdministrativo.numeroSequencial,
					fornecedor           : itemContratacoes.fornecedor.pessoa.nome,
					instrumento          : itemContratacoes.tipoInstrumento.classificacao,
       				objeto			     : itemContratacoes.objetoContratacao,
      				modalidade			 : itemContratacoes.processoAdministrativo.modalidadeLegal,	
					vencimentoContrato   : ((Datas.ano(itemContratacoes.dataNovaVigenciaFinal) == 1800) ? itemContratacoes.dataFimVigencia : itemContratacoes.dataNovaVigenciaFinal)
 	 			)      
  			}
		}  
	}	
}

//inserindo dados no esquema se o parâmetro "p_modalidade" NÃO foi selecionado
if(p_modalidade[0] == null){
	percorrer (dadosContratacoes) { itemContratacoes ->
      	imprimir  itemContratacoes
      	fonte.inserirLinha(
					ano		          	 : itemContratacoes.ano,
					termo                : itemContratacoes.numeroTermo,
					processo             : itemContratacoes.numeroProcesso,
					licitacao            : itemContratacoes.processoAdministrativo.numeroSequencial,
					fornecedor           : itemContratacoes.fornecedor.pessoa.nome,
					instrumento          : itemContratacoes.tipoInstrumento.classificacao,
       				objeto			     : itemContratacoes.objetoContratacao,
      				modalidade			 : itemContratacoes.processoAdministrativo.modalidadeLegal,	
					vencimentoContrato   : ((Datas.ano(itemContratacoes.dataNovaVigenciaFinal) == 1800) ? itemContratacoes.dataFimVigencia : itemContratacoes.dataNovaVigenciaFinal)
 	 	) 
    }
}  

retornar fonte


