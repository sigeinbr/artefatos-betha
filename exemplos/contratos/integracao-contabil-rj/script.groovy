//Este script deve ser criado informando a natureza - Interações Contábeis - Empenhos
//Também é necessário criar um parâmetro obrigatório com as seguintes informações:
//Nome: idInteracao - Descrição: idInteracao - Tipo: Catacter - Obrigatório: Sim


id = parametros.idInteracao.valor;
interacao = Dados.contratos.v1.interacoesContabilidade.busca(criterio:"id = " + id, campos:"tipoAcao");
interacaoDados = Dados.contratos.v1.integracoesContabeisDados;

fonteIntegracoesContabeisDados = Dados.contratos.v1.integracoesContabeisDados;
dadosIntegracoesContabeisDados = fonteIntegracoesContabeisDados.busca(campos: "interacaoContabilidade(solicitacaoFornecimento(aditivo(dataAditivo, sequencial, tipoAditivo(classificacao, descricao))),aditivo(sequencial,dataAditivo,tipoAditivo(classificacao,descricao)))");
percorrer (dadosIntegracoesContabeisDados) { itemIntegracoesContabeisDados ->
}

resultInteracaoDados = interacaoDados.busca(criterio:"interacaoContabilidade.id = " + id, campos: "contratacao.origem, entidade.id, contratacao.processoAdministrativo.registroPreco, contratacao.processoAdministrativo.descricaoModalidade, contratacao.processoAdministrativo.tipoObjeto.descricao, contratacao.processoAdministrativo.tipoObjeto.tipoObjeto, contratacao.tipoObjeto.tipoObjeto, contratacao.tipoObjeto.descricao, despesa.recursoContabil.numero, contratacao.tipoInstrumento.exigeTermo, interacaoContabilidade(solicitacaoFornecimento(aditivo(dataAditivo, sequencial, tipoAditivo(classificacao, descricao))),aditivo(sequencial,dataAditivo,tipoAditivo(classificacao,descricao))) , origemIntegracao");

percorrer(interacao){
  tipoInteracao = item.tipoAcao
  imprimir tipoInteracao;
}
dados = [];
se (tipoInteracao == 'EMPENHAR'){
  percorrer(resultInteracaoDados){
    entidadeId = item.entidade.id;
    dataReferencia = item.interacaoContabilidade.dataReferencia;
    processoAdministrativo = [];  
    
    dadosInteracao = [
        idIntegracao:item.idIntegracao,
        entidade: [
          nome: item.entidade.nome,
          cnpj: item.entidade.cnpj
        ],
        data: Datas.formatar(item.interacaoContabilidade.dataReferencia,'yyyy-MM-dd') ,
        organograma: item.despesa.organograma,
        funcao: item.despesa.funcao,
        subfuncao: item.despesa.subFuncao,
        programa: item.despesa.programa,
        acao: item.despesa.acao,
        naturezaDespesa: item.despesa.natureza,
        desdobramentoNaturezaDespesa: item.interacaoContratoContabil.desdobramento,  
        recurso: item.despesa.recursoContabil.numero,
        //detalhamentoRecurso
        cpfCnpj: item.fornecedor.pessoa.cpfCnpj,
        especificacao: item.interacaoContabilidade.observacao?: item.contratacao.objetoContratacao,
        valor: Numeros.trunca(item.interacaoContratoContabil.valorIntegrar,2)
    ];
             
    se(item.contratacao.origem != "SEM_PROCESSO") {
    	dadosInteracao << [processoAdministrativo: [
              numeroProcesso: item.contratacao.processoAdministrativo.numeroProcesso,
              anoProcesso: item.contratacao.processoAdministrativo.parametroExercicio.exercicio,
              formaContratacao: item.contratacao.processoAdministrativo.descricaoFormaJulgamento,
              numeroLicitacao: item.contratacao.processoAdministrativo.numeroSequencial,
              anoLicitacao: item.contratacao.processoAdministrativo.parametroExercicio.exercicio,
              //numeroLicitacaoConversao: xxx,
          	  modalidadeLicitacao: item.contratacao.processoAdministrativo.descricaoModalidade,
              tipoObjeto: item.contratacao.processoAdministrativo.tipoObjeto.tipoObjeto,
              descricaoTipoObjeto: item.contratacao.processoAdministrativo.tipoObjeto.descricao
              //tipoAlteracaoApostilamento
        ]];
	            
        // Verifica se a origem da interação é de aditivo.
        se (item.interacaoContabilidade.aditivo.sequencial > 0) {
        	dadosInteracao.processoAdministrativo << [
        		tipoAlteracaoContratual: "ADITIVO",
          		sequencialAlteracaoContratual: item.interacaoContabilidade.aditivo.sequencial,
          		dataAlteracaoContratual: Datas.formatar(item.interacaoContabilidade.aditivo.dataAditivo,'yyyy-MM-dd'),
          		classificacaoTipoAlteracaoContratual: item.interacaoContabilidade.aditivo.tipoAditivo.classificacao,
          		descricaoTipoAlteracaoContratual: item.interacaoContabilidade.aditivo.tipoAditivo.descricao
        	]; 
        } senao{
     		//Verifica quando a origem é de solicitação e possui aditivo.
          	//se (item.interacaoContabilidade.solicitacaoFornecimento.referenciaAditivo == "S"){  fonte está com problema
      		se (item.interacaoContabilidade.solicitacaoFornecimento.aditivo.sequencial > 0){  
      			dadosInteracao.processoAdministrativo << [
        			tipoAlteracaoContratual: "ADITIVO",
          			sequencialAlteracaoContratual: item.interacaoContabilidade.solicitacaoFornecimento.aditivo.sequencial,
          			dataAlteracaoContratual: Datas.formatar(item.interacaoContabilidade.solicitacaoFornecimento.aditivo.dataAditivo,'yyyy-MM-dd'),
          			classificacaoTipoAlteracaoContratual: item.interacaoContabilidade.solicitacaoFornecimento.aditivo.tipoAditivo.classificacao,
          			descricaoTipoAlteracaoContratual: item.interacaoContabilidade.solicitacaoFornecimento.aditivo.tipoAditivo.descricao
        		];
            }
        };
      
      
        se (item.contratacao.numeroTermo > 0){
          		dadosInteracao.processoAdministrativo << [
          			numeroContrato: item.contratacao.numeroTermo,
            		anoContrato: item.contratacao.ano
                    
            	];
        }
        se (item.contratacao.numeroTermo > 0 && item.contratacao.numeroContratoConversao){
          		dadosInteracao.processoAdministrativo << [
          			numeroContratoConversao: item.contratacao.numeroContratoConversao
            	];
        }
        
        se (item.interacaoContabilidade.solicitacaoFornecimento.numero > 0) {
        		dadosInteracao.processoAdministrativo << [
          			numeroSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.numero,
              		anoSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.parametroExercicio.exercicio
               	];
        }
      
    }senao{
		   	
      	se (item.contratacao.tipoInstrumento.exigeTermo){
				dadosInteracao << [contrato: [
					numeroContrato: item.contratacao.numeroTermo,
					anoContrato: item.contratacao.ano,
                    tipoObjeto: item.contratacao.tipoObjeto.tipoObjeto,
			        descricaoTipoObjeto: item.contratacao.tipoObjeto.descricao 
                    //tipoAlteracaoApostilamento
                ]];
       		se (item.interacaoContabilidade.solicitacaoFornecimento.numero > 0 && item.contratacao.numeroContratoConversao) {
        		dadosInteracao.contrato << [
            		numeroContratoConversao:item.contratacao.numeroContratoConversao
            	];
       		}

            se (item.interacaoContabilidade.aditivo.sequencial > 0) {
            	dadosInteracao.contrato << [
        			tipoAlteracaoContratual: "ADITIVO",
          			sequencialAlteracaoContratual: item.interacaoContabilidade.aditivo.sequencial,
          			dataAlteracaoContratual: Datas.formatar(item.interacaoContabilidade.aditivo.dataAditivo,'yyyy-MM-dd'),
          			classificacaoTipoAlteracaoContratual: item.interacaoContabilidade.aditivo.tipoAditivo.classificacao,
          			descricaoTipoAlteracaoContratual: item.interacaoContabilidade.aditivo.tipoAditivo.descricao
        		];
            }senao {
          		//se (item.interacaoContabilidade.solicitacaoFornecimento.referenciaAditivo == "S"){ --fonte e está com problema
              	se (item.interacaoContabilidade.solicitacaoFornecimento.aditivo.sequencial > 0){  
      				dadosInteracao.contrato << [
        				tipoAlteracaoContratual: "ADITIVO",
          				sequencialAlteracaoContratual: item.interacaoContabilidade.solicitacaoFornecimento.aditivo.sequencial,
          				dataAlteracaoContratual: Datas.formatar(item.interacaoContabilidade.solicitacaoFornecimento.aditivo.dataAditivo,'yyyy-MM-dd'),
          				classificacaoTipoAlteracaoContratual: item.interacaoContabilidade.solicitacaoFornecimento.aditivo.tipoAditivo.classificacao,
          				descricaoTipoAlteracaoContratual: item.interacaoContabilidade.solicitacaoFornecimento.aditivo.tipoAditivo.descricao
        			];
                }
      		}        
      
        	se (item.interacaoContabilidade.solicitacaoFornecimento.numero > 0) {
				dadosInteracao.contrato << [
					numeroSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.numero,
					anoSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.parametroExercicio.exercicio
            	];
        	};
      	}
    };      
    dados << dadosInteracao;
    imprimir dados;
  }
}

// Descobre qual a data do último empenho inserido
/*--dataUltimoEmpenho = Dados.contabilidade.v1.empenhos.busca(criterio: "entidade.id = $entidadeId and numero != 0", ordenacao:"data desc", campos:"data", primeiro:true).data;*/

// Envia para o contábil
se (dados != []){  
	interacaoDados.cria(parametros: [idInteracao: id], conteudo: dados);
// Verifica se a data de referência é maior que do último empenho e faz o cadastro.
/*  se (dataReferencia >= dataUltimoEmpenho) {
    interacaoDados.cria(parametros: [idInteracao: id], conteudo: dados);
  } senao {
    msgNotificacao = "Não é possível empenhar com a data " + Datas.formatar(dataReferencia,"dd/MM/yyyy") + ", pois o último empenho inserido possui data maior (" + Datas.formatar(dataUltimoEmpenho,"dd/MM/yyyy") + ")";             
    Notificacao.nova()
    .para(usuario.id)
    .mensagem(msgNotificacao)
    .enviar();   
    suspender msgNotificacao; 
  } */
}