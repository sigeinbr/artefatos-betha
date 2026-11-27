//-------------------------------------------------------------------------------------------------------------------------
//Este script deve ser criado informando a natureza - Interações Contábeis - Empenhos
//Também é necessário criar um parâmetro obrigatório com as seguintes informações:
//Nome: idInteracao - Descrição: idInteracao - Tipo: Catacter - Obrigatório: Sim

utilitarios = Scripts.utilitario_integracao_contabilidade.importar();

id = parametros.idInteracao.valor;
interacao = Dados.contratos.v1.interacoesContabilidade.busca(criterio:"id = " + id, campos:"tipoAcao, origem");
interacaoDados = Dados.contratos.v1.integracoesContabeisDados;
empenhosContabeis = Dados.contratos.v1.empenhos;

camposInteracao = 'idIntegracaoBloqueio, origemIntegracao, entidade(id), interacaoContratoContabil(id, numeroEmpenho, empenhoContabilidade(id)), contratacao(numeroContratoConversao, origem, processoAdministrativo(registroPreco, descricaoModalidade, tipoObjeto(descricao, tipoObjeto)), tipoObjeto(tipoObjeto, descricao), tipoInstrumento(exigeTermo)), despesa(recursoContabil(numero)), interacaoContabilidade(tipoEmpenho, solicitacaoFornecimento(aditivo(dataAditivo, sequencial, tipoAditivo(classificacao, descricao))), aditivo(sequencial, dataAditivo, tipoAditivo(classificacao, descricao)),fornecedor(pessoa(cpfCnpj))), ';
camposInteracao += 'interacaoContratoContabil(obrasContratacoes(codObra, anoObra, descricao))';
resultInteracaoDados = interacaoDados.busca(criterio:"interacaoContabilidade.id = " + id, campos: camposInteracao);

percorrer(interacao){
  tipoInteracao = item.tipoAcao;
  origemInteracao = item.origem;
  imprimir tipoInteracao;
}
dados = [];
cx = 0;
se (tipoInteracao == 'EMPENHAR' || tipoInteracao == 'EMPENHO_COMPLEMENTAR'){
  
  //Validando dados das obras da interação
  camposIntegracoesContabeisDados = 'contratacao(id), interacaoContratoContabil(obrasContratacoes(codObra, anoObra, descricao))';
  dadosIntegracoesContabeisDados = interacaoDados.busca(criterio: "interacaoContabilidade.id = " + id, campos: camposIntegracoesContabeisDados);
  obrasInteracao = [];
  obrasInconsistentes = [];
  mensagem = '';
  msgErro = '';
  msgNotif = [];
  
  for(def itemValidacao in dadosIntegracoesContabeisDados){
    obrasInteracao << [
    	codObra: itemValidacao.interacaoContratoContabil.obrasContratacoes.codObra,
    	anoCadastro: itemValidacao.interacaoContratoContabil.obrasContratacoes.anoObra,
      	descrObra: itemValidacao.interacaoContratoContabil.obrasContratacoes.descricao,
    	idContrato: itemValidacao.contratacao.id
    ]
  }
  obrasInteracao = obrasInteracao.findAll{it.codObra != 0};
  
  if(!obrasInteracao.isEmpty()){
  	obrasInconsistentes = utilitarios.obrasInconsistentes(obrasInteracao);
    
    if(!obrasInconsistentes.isEmpty()){
      obrasInconsistentes.each{
        if(!it.existeObra){
          mensagem = "A obra ${it.codObra}/${it.anoCadastro} - ${it.descrObra}, informada na Interação Contábil, não existe registrada no sistema Obras Cloud.\n";          
          
          msgErro += '\n-----------------------------------------------------\n';
          msgErro += mensagem;
          msgNotif << mensagem;
        } else {
          if(!it.existeEmpreitadaCNO){
	      	mensagem = "A obra ${it.codObra}/${it.anoCadastro} - ${it.descrObra}, informada na Interação Contábil, está inconsistente: Verifique se as seguintes informações estão preenchidas no sistema Obras Cloud:\n";
            mensagem += "- A obra possui o tipo de empreitada\n";
            mensagem += "- A obra possui o CNO preenchido ou com o contrato vinculado\n";
            mensagem += "- A obra possui o contrato vinculado\n";
            
            msgErro += '\n-----------------------------------------------------\n';
            msgErro += mensagem;
            msgNotif << mensagem;           
          }
        }        
      }
    }
  }  
  if(msgErro != ''){
    msgNotif.each{ msg ->
      Notificacao.nova(msg).para(usuario.id).enviar();
    }
    suspender msgErro;
  }
  //FIM Validação
  
percorrer(resultInteracaoDados){
      cx ++;
      imprimir cx + " - id: "+ item.interacaoContratoContabil.id;
    entidadeId = item.entidade.id;
      dataReferencia = item.interacaoContabilidade.dataReferencia;
      processoAdministrativo = [];
      obra = [];
          
    if(item.interacaoContratoContabil.obrasContratacoes.codObra){
      obra = [
        numero: item.interacaoContratoContabil.obrasContratacoes.codObra,
        ano: item.interacaoContratoContabil.obrasContratacoes.anoObra,
        descricao: item.interacaoContratoContabil.obrasContratacoes.descricao
      ]
    }  
     
especificacaoObjeto = item.interacaoContabilidade.observacao?: item.contratacao.objetoContratacao;
     
       dadoItensDesdobramento = [];
       imprimir "origem interação " + origemInteracao;
  se (origemInteracao != 'APOSTILAMENTO'){
        dadoItensDesdobramento = utilitarios.getItensDesdobramentoContabil(item.interacaoContratoContabil.id, tipoInteracao);
  }
 
    imprimir "itens";
       imprimir dadoItensDesdobramento;
   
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
           //desdobramentoNaturezaDespesa: item.interacaoContratoContabil.desdobramento,  
           recurso: item.despesa.recursoContabil.numero,
           //detalhamentoRecurso
           tipo: item.interacaoContabilidade.tipoEmpenho,
           cpfCnpj: item.interacaoContabilidade.fornecedor.pessoa.cpfCnpj,
          especificacao: especificacaoObjeto.expressao(~/¿|–/).substituirPrimeiroPor("-").expressao(~/’/).substituirPor("'"),
           valor: Numeros.trunca(item.interacaoContratoContabil.valorIntegrar,2),
           itens: dadoItensDesdobramento
           //idIntegracaoBloqueio: item.idIntegracaoBloqueio
       ].plus(item.interacaoContratoContabil.desdobramento ? [desdobramentoNaturezaDespesa: item.interacaoContratoContabil.desdobramento] : []);;
             
    se(tipoInteracao == 'EMPENHO_COMPLEMENTAR'){
    empenhoContabil = empenhosContabeis.busca(criterio:"id = " + item.interacaoContratoContabil.empenhoContabilidade.id,
                                                campos:"integracaoContabilDados(id,idIntegracao)",
                                                primeiro:true);
      dadosInteracao << [idIntegracaoEmpenhoPrincipal : empenhoContabil.integracaoContabilDados.idIntegracao];
     
    }

    se(item.contratacao.origem != "SEM_PROCESSO") {
    dadosInteracao << [
        processoAdministrativo: [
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
        ].plus(obra.isEmpty() ? [] : [obra: obra])
        ];
           
        // Verifica se a origem da interação é de aditivo.
        se (item.contratacao.tipoInstrumento.exigeTermo){
        se (item.interacaoContabilidade.aditivo.sequencial > 0) {
            dadosInteracao.processoAdministrativo << [
                tipoAlteracaoContratual: "ADITIVO",
                  sequencialAlteracaoContratual: item.interacaoContabilidade.aditivo.sequencial,
                  dataAlteracaoContratual: Datas.formatar(item.interacaoContabilidade.aditivo.dataAditivo,'yyyy-MM-dd'),
                  classificacaoTipoAlteracaoContratual: item.interacaoContabilidade.aditivo.tipoAditivo.classificacao,
                  descricaoTipoAlteracaoContratual: item.interacaoContabilidade.aditivo.tipoAditivo.descricao
              ];
          }senao{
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
      }
      se (item.interacaoContabilidade.solicitacaoFornecimento.numero > 0) {
        dadosInteracao.processoAdministrativo << [
          numeroSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.numero,
              anoSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.parametroExercicio.exercicio
        ];
    }
    }senao{
se (item.contratacao.tipoInstrumento.exigeTermo){
dadosInteracao << [
            contrato: [
numeroContrato: item.contratacao.numeroTermo,
anoContrato: item.contratacao.ano,
                    tipoObjeto: item.contratacao.tipoObjeto.tipoObjeto,
        descricaoTipoObjeto: item.contratacao.tipoObjeto.descricao
                    //tipoAlteracaoApostilamento
                ].plus(obra.isEmpty() ? [] : [obra: obra])
            ];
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
    imprimir JSON.escrever(dados);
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
//----------------------------------------------------------------------------------