/* Atualizado por Pedro Souza - 16/05/2025 - ticket 51998 */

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
anulacaoDados = Dados.contratos.v1.anulacao.itens;
motivo = ""

resultInteracaoDados = interacaoDados.busca(criterio:"interacaoContabilidade.id = " + id, campos: "interacaoContabilidade(solicitacaoFornecimento(numero, ano)), interacaoContratoContabil(empenhoContabilidade(numeroEmpenho, anoEmpenho)), entidade(nome, cnpj), contratacao(entidadePA(nome, cnpj, id))");

percorrer(interacao){
  tipoInteracao = item.tipoAcao
}
dados = [];
if (tipoInteracao == 'ANULAR_EMPENHO'){
  percorrer(resultInteracaoDados){ integracoesContabeis ->
    criterio = "solFornecItem.solicitacaoFornecimento.numero = $integracoesContabeis.interacaoContabilidade.solicitacaoFornecimento.numero"
    imprimir criterio
    dadosAnulacao = anulacaoDados.busca(criterio: criterio, campos: "solFornecItem(solicitacaoFornecimento(ano)), anulacao(motivo)").collect{it}.findAll{it.solFornecItem.solicitacaoFornecimento.ano == integracoesContabeis.interacaoContabilidade.solicitacaoFornecimento.ano}

    percorrer (dadosAnulacao) { itemAnulacao ->
      imprimir "entrou no percorrer de anulação"
      motivo = itemAnulacao.anulacao?.motivo?:""
      imprimir "motivo dentro do percorrer -- $motivo"
    }
    
    se(motivo != ""){
      dadosInteracao = [
        idIntegracao: integracoesContabeis.idIntegracao,
        data: Datas.formatar(integracoesContabeis.interacaoContabilidade.dataReferencia,'yyyy-MM-dd') ,
        valor: Numeros.trunca(integracoesContabeis.interacaoContratoContabil.valorIntegrar,2),
        motivo: motivo
      ];
    }senao{
      dadosInteracao = [
        idIntegracao: integracoesContabeis.idIntegracao,
        data: Datas.formatar(integracoesContabeis.interacaoContabilidade.dataReferencia,'yyyy-MM-dd') ,
        valor: Numeros.trunca(integracoesContabeis.interacaoContratoContabil.valorIntegrar,2),
      ]; 
    }
    imprimir "dadosInteracao -- $dadosInteracao"
    
    if (!integracoesContabeis.interacaoContratoContabil.empenhoContabilidade.integracaoContabilDados.idIntegracao){
      dadosInteracao << [
        empenho: [
          numeroCadastro: integracoesContabeis.interacaoContratoContabil.empenhoContabilidade.numeroEmpenho,
          exercicio: integracoesContabeis.interacaoContratoContabil.empenhoContabilidade.anoEmpenho
        ]
      ];
    } else {
      dadosInteracao << [idIntegracaoOrigem: integracoesContabeis.idIntegracaoOrigem]
    }   
    
    
    dadosInteracao << [
      entidade: [
        nome: integracoesContabeis.entidade.nome,
        cnpj: integracoesContabeis.entidade.cnpj
      ]
    ];
    
    
    if (integracoesContabeis.contratacao.origem == 'PROCESSO_ADMINISTRATIVO'){
      dadosInteracao << [processoAdministrativo: [
        numeroProcesso: integracoesContabeis.contratacao.processoAdministrativo.numeroProcesso,
        anoProcesso: integracoesContabeis.contratacao.processoAdministrativo.parametroExercicio.exercicio
      ]];
    } else{
      dadosInteracao << [contrato: [
        numeroContrato: integracoesContabeis.contratacao?.numeroTermo,
        anoContrato: integracoesContabeis.contratacao?.ano?:1900
      ]];
    };  
      
      dados << dadosInteracao;
  }
} 
imprimir dados;
if (dados != []){
  interacaoDados.cria(parametros: [idInteracao: id], conteudo: dados);
}