/*Parâmetros:
Nome: idInteracao
Descrição: idInteracao
Tipo do dado: caracter
Obrigatório: Sim
*/


//Este script deve ser criado informando a natureza - Interações Contábeis - Anulação de empenho
//Também é necessário criar um parâmetro obrigatório com as seguintes informações:
//Nome: idInteracao - Descrição: idInteracao - Tipo: Catacter - Obrigatório: Sim

id = parametros.idInteracao.valor;
interacao = Dados.contratos.v1.interacoesContabilidade.busca(criterio:"id = " + id, campos:"tipoAcao");
interacaoDados = Dados.contratos.v1.integracoesContabeisDados;

resultInteracaoDados = interacaoDados.busca(criterio:"interacaoContabilidade.id = " + id, campos: "interacaoContratoContabil(empenhoContabilidade(numeroEmpenho, anoEmpenho)), entidade(nome, cnpj), contratacao(entidadePA(nome, cnpj, id)), interacaoContabilidade(dataReferencia, solicitacaoFornecimentoAnulacao(motivo))");

percorrer(interacao){
	tipoInteracao = item.tipoAcao
}
dados = [];
if (tipoInteracao == 'ANULAR_EMPENHO'){
  	percorrer(resultInteracaoDados){
     	dadosInteracao = [
        	idIntegracao: item.idIntegracao,
      		data: Datas.formatar(item.interacaoContabilidade.dataReferencia,'yyyy-MM-dd') ,
      		valor: Numeros.trunca(item.interacaoContratoContabil.valorIntegrar,2),
            motivo: item.interacaoContabilidade.solicitacaoFornecimentoAnulacao?.motivo.take(255) ?: "-",
    	];
      
      	if (!item.interacaoContratoContabil.empenhoContabilidade.integracaoContabilDados.idIntegracao){
        	dadosInteracao << [
              	empenho: [
              		numeroCadastro: item.interacaoContratoContabil.empenhoContabilidade.numeroEmpenho,
             		exercicio: item.interacaoContratoContabil.empenhoContabilidade.anoEmpenho
           		]
            ];
        } else {
          	dadosInteracao << [idIntegracaoOrigem: item.idIntegracaoOrigem]
        }   
      

        dadosInteracao << [
          entidade: [
            nome: item.entidade.nome,
            cnpj: item.entidade.cnpj
          ]
        ];
      
      
    	if (item.contratacao.origem == 'PROCESSO_ADMINISTRATIVO'){
    		dadosInteracao << [processoAdministrativo: [
        		numeroProcesso: item.contratacao.processoAdministrativo.numeroProcesso,
        		anoProcesso: item.contratacao.processoAdministrativo.parametroExercicio.exercicio
      		]];
    	} else{
       		dadosInteracao << [contrato: [
        		numeroContrato: item.contratacao?.numeroTermo,
        		anoContrato: item.contratacao?.ano?:1900
       		]];
    	};  
    
    	dados << dadosInteracao;
  	}
} 
imprimir dados;
if (dados != []){
  	interacaoDados.cria(parametros: [idInteracao: id], conteudo: dados);
}