/*Parâmetros:
Nome: idInteracao
Descrição: idInteracao
Tipo do dado: caracter
Obrigatório: Sim
*/


//-------------------------------------------------------------------------------------------------------------------------
//Este script deve ser criado informando a natureza - Interações Contábeis - Empenhos
//Também é necessário criar um parâmetro obrigatório com as seguintes informações:
//Nome: idInteracao - Descrição: idInteracao - Tipo: Catacter - Obrigatório: Sim


id = parametros.idInteracao.valor;
interacao = Dados.contratos.v1.interacoesContabilidade.busca(criterio:"id = " + id, campos:"tipoAcao");
interacaoDados = Dados.contratos.v1.integracoesContabeisDados;
empenhosContabeis = Dados.contratos.v1.empenhos;

resultInteracaoDados = interacaoDados.busca(criterio:"interacaoContabilidade.id = " + id, campos: "idIntegracao, interacaoContratoContabil(empenhoContabilidade(numeroEmpenho, anoEmpenho, integracaoContabilDados(idIntegracao)), valorIntegrar, idSubempenho, numeroSubempenho, anoSubempenho), contratacao(origem, processoAdministrativo(numeroProcesso, parametroExercicio(exercicio)), numeroTermo, ano), interacaoContabilidade(entidadeEmpenho(nome, cnpj), solicitacaoFornecimento(id, dataSolicitacao, numero, ano), origem, dataReferencia, tipoAcao)");

percorrer(interacao){
  tipoInteracao = item.tipoAcao
  imprimir tipoInteracao;
  imprimir("--------------------------------------");  
}

dados = [];

se (tipoInteracao == 'LIQUIDAR'){
  percorrer(resultInteracaoDados){
    dadosInteracao = [
      idIntegracao:item.idIntegracao,
      data: Datas.formatar(item.interacaoContabilidade.dataReferencia, 'yyyy-MM-dd'),
      valor: Numeros.trunca(item.interacaoContratoContabil.valorIntegrar, 2)
    ];
    
    if (!item.interacaoContratoContabil.empenhoContabilidade.integracaoContabilDados.idIntegracao){
      dadosInteracao << [
        empenho: [
          numeroCadastro: item.interacaoContratoContabil.empenhoContabilidade.numeroEmpenho,
          exercicio: item.interacaoContratoContabil.empenhoContabilidade.anoEmpenho
        ]
      ];
    } else {
      dadosInteracao << [idIntegracaoEmpenhoOuEmLiquidacao: item.interacaoContratoContabil.empenhoContabilidade.integracaoContabilDados.idIntegracao]
    }
    se (item.interacaoContabilidade.origem == 'SEM_ORIGEM'){
      dadosInteracao << [
        entidade: [
          nome: item.entidade.nome,
          cnpj: item.entidade.cnpj
        ]
      ];
    } senao{
      dadosInteracao << [
        entidade: [
          nome: item.interacaoContabilidade.entidadeEmpenho.nome,
          cnpj: item.interacaoContabilidade.entidadeEmpenho.cnpj
        ]
      ];
    }
    
    se(item.interacaoContabilidade.solicitacaoFornecimento && item.interacaoContabilidade.solicitacaoFornecimento.id > 0){
      vencimentos = [];
      vencimentos << [
        data: Datas.formatar(item.interacaoContabilidade.solicitacaoFornecimento.dataSolicitacao + 30.dias, 'yyyy-MM-dd'),
        valor: Numeros.trunca(item.interacaoContratoContabil.valorIntegrar, 2)
      ];
      
      dadosInteracao << [vencimentos: vencimentos];
    }
    
    se (item.contratacao.origem == 'PROCESSO_ADMINISTRATIVO'){
      se(item.interacaoContabilidade.solicitacaoFornecimento && item.interacaoContabilidade.solicitacaoFornecimento.id > 0){
        dadosInteracao << [
          processoAdministrativo: [
            numeroProcesso: item.contratacao.processoAdministrativo.numeroProcesso,
            anoProcesso: item.contratacao.processoAdministrativo.parametroExercicio.exercicio,
            numeroSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.numero,
            anoSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.ano,
          ]
        ];
      }senao{
        dadosInteracao << [
          processoAdministrativo: [
            numeroProcesso: item.contratacao.processoAdministrativo.numeroProcesso,
            anoProcesso: item.contratacao.processoAdministrativo.parametroExercicio.exercicio,
          ]
        ];
      }
    } senao{
      se(item.interacaoContabilidade.solicitacaoFornecimento && item.interacaoContabilidade.solicitacaoFornecimento.id > 0){
        dadosInteracao << [
          contrato: [
            numeroContrato: item.contratacao?.numeroTermo,
            anoContrato: item.contratacao?.ano?:1900,
            numeroSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.numero,
            anoSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.ano,
          ]
        ];
      }senao{
        dadosInteracao << [
          contrato: [
            numeroContrato: item.contratacao?.numeroTermo,
            anoContrato: item.contratacao?.ano?:1900,
          ]
        ];
      }
    };
      se (item.interacaoContratoContabil.idSubempenho > 0) {
        dadosInteracao << [
          subempenho: [
            numeroCadastro: item.interacaoContratoContabil.numeroSubempenho,
            exercicio: item.interacaoContratoContabil.anoSubempenho
          ]
        ];
      };
        
        dados << dadosInteracao;
  }
}

// Envia para o contábil
se (dados != []){  
  interacaoDados.cria(parametros: [idInteracao: id], conteudo: dados);
  imprimir dados
}