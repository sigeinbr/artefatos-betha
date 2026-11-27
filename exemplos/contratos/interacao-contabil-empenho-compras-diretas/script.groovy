//-------------------------------------------------------------------------------------------------------------------------
//Este script deve ser criado informando a natureza - Interações Contábeis - Empenhos
//Também é necessário criar um parâmetro obrigatório com as seguintes informações:
//Nome: idInteracao - Descrição: idInteracao - Tipo: Catacter - Obrigatório: Sim

utilitarios = Scripts.utilitario_integracao_contabilidade.importar();

id = parametros.idInteracao.valor;
interacao = Dados.contratos.v1.interacoesContabilidade.busca(criterio: "id = " + id, campos: "tipoAcao, origem");
interacaoDados = Dados.contratos.v1.integracoesContabeisDados;
empenhosContabeis = Dados.contratos.v1.empenhos;
fonteContratacaoDespesaBloqueio = Dados.contratos.v1.contratacaodespesabloqueio;
fonteInteracoesContabeisCompras = Dados.compras.v1.interacoesContabeis.dados;

camposInteracao = 'idIntegracaoBloqueio, origemIntegracao, entidade(id), interacaoContratoContabil(id, numeroEmpenho, empenhoContabilidade(id)), ';
camposInteracao += 'contratacao(entidadePA(nome, cnpj), entidade(nome, cnpj), numeroContratoConversao, origem, processoAdministrativo(idProcessoAdministrativo, registroPreco, descricaoModalidade, tipoObjeto(descricao, tipoObjeto)), tipoObjeto(tipoObjeto, descricao), tipoInstrumento(exigeTermo)), ';
camposInteracao += 'despesa(recursoContabil(numero)), interacaoContabilidade(tipoEmpenho, solicitacaoFornecimento(aditivo(dataAditivo, sequencial, tipoAditivo(classificacao, descricao))), aditivo(sequencial, dataAditivo, tipoAditivo(classificacao, descricao)),fornecedor(pessoa(cpfCnpj))), ';
camposInteracao += 'interacaoContratoContabil(obrasContratacoes(codObra, anoObra, descricao)), interacaoContabilidade.solicitacaoFornecimento.ano';

resultInteracaoDados = interacaoDados.busca(criterio: "interacaoContabilidade.id = " + id, campos: camposInteracao);

for (item in interacao) {
  tipoInteracao = item.tipoAcao;
  origemInteracao = item.origem;
}
dados = [];
cx = 0;
if (tipoInteracao == 'EMPENHAR' || tipoInteracao == 'EMPENHO_COMPLEMENTAR') {
  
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
  
  for (item in resultInteracaoDados) {
    cx++;
    entidadeId = item.entidade.id;
    dataReferencia = item.interacaoContabilidade.dataReferencia;
    processoAdministrativo = [];
    contratoOrigemProcessoAdministrativo = item.contratacao.origem == "PROCESSO_ADMINISTRATIVO";
    possuiIdentificadorIntegracaoBloqueio = !item.idIntegracaoBloqueio.vazio;
    identificadorIntegracaoBloqueio = nulo;
    possuiIntegracaoBloqueioDespesaContrato = false;
    obra = [];
    
    if(item.interacaoContratoContabil.obrasContratacoes.codObra){
      	obra = [
          	numero: item.interacaoContratoContabil.obrasContratacoes.codObra,
            ano: item.interacaoContratoContabil.obrasContratacoes.anoObra,
            descricao: item.interacaoContratoContabil.obrasContratacoes.descricao
          ]
      }
    
    se (possuiIdentificadorIntegracaoBloqueio) {
      se (contratoOrigemProcessoAdministrativo) {
        dadosContratacaoDespesaBloqueio = fonteContratacaoDespesaBloqueio.busca(criterio: "identificadorIntegracao = '${item.idIntegracaoBloqueio}'",campos: "situacao")
        for (bloqueio in dadosContratacaoDespesaBloqueio) {
          possuiIntegracaoBloqueioDespesaContrato = true;
          se (bloqueio.situacao == "CONTABILIZADO" ||
              bloqueio.situacao == "AGUARDANDO_CONTABILIZACAO" ||
              bloqueio.situacao == "EXECUTADO_COM_SUCESSO") {
            identificadorIntegracaoBloqueio = item.idIntegracaoBloqueio;
          }
        }
        se (!possuiIntegracaoBloqueioDespesaContrato) {
          dadosInteracoesContabeisCompras = fonteInteracoesContabeisCompras.busca(criterio: "idIntegracao = '${item.idIntegracaoBloqueio}'");
          for (interacaoContabilCompras in dadosInteracoesContabeisCompras) {
            se (interacaoContabilCompras.situacao == "CONTABILIZADO" ||
                interacaoContabilCompras.situacao == "AGUARDANDO_CONTABILIZACAO") {
              identificadorIntegracaoBloqueio = item.idIntegracaoBloqueio;
            }
          }
        }
      } senao {
        dadosContratacaoDespesaBloqueio = fonteContratacaoDespesaBloqueio.busca(criterio: "identificadorIntegracao = '${item.idIntegracaoBloqueio}'",campos: "situacao");
        for (bloqueio in dadosContratacaoDespesaBloqueio) {
          possuiIntegracaoBloqueioDespesaContrato = true;
          se (bloqueio.situacao == "CONTABILIZADO" ||
              bloqueio.situacao == "AGUARDANDO_CONTABILIZACAO" ||
              bloqueio.situacao == "EXECUTADO_COM_SUCESSO") {
            identificadorIntegracaoBloqueio = item.idIntegracaoBloqueio;
          }
        }
      }
    }
    
    especificacaoObjeto = item.interacaoContabilidade.observacao ? item.interacaoContabilidade.observacao : item.contratacao.objetoContratacao;
    
    if(especificacaoObjeto.tamanho() > 2048){
      especificacaoObjeto = especificacaoObjeto.substring(0,2048)
    }
    
    dadoItensDesdobramento = [];
    if (origemInteracao != 'APOSTILAMENTO') {
      dadoItensDesdobramento = utilitarios.getItensDesdobramentoContabil(item.interacaoContratoContabil.id, tipoInteracao);
    }
    dadosInteracao = [
      idIntegracao: item.idIntegracao,
      entidade: [
        nome: item.entidade.nome,
        cnpj: item.entidade.cnpj
      ],
      data: Datas.formatar(item.interacaoContabilidade.dataReferencia, 'yyyy-MM-dd'),
      organograma: item.despesa.organograma,
      funcao: item.despesa.funcao,
      subfuncao: item.despesa.subFuncao,
      programa: item.despesa.programa,
      acao: item.despesa.acao,
      naturezaDespesa: item.despesa.natureza,
      recurso: item.despesa.recursoContabil.numero.toString()?:' ',
      //detalhamentoRecurso
      tipo: item.interacaoContabilidade.tipoEmpenho,
      especificacao: especificacaoObjeto.expressao(~/¿|–/).substituirPrimeiroPor("-").expressao(~/’/).substituirPor("'"),
      cpfCnpj: item.interacaoContabilidade.fornecedor.pessoa.cpfCnpj,
      valor: Numeros.trunca(item.interacaoContratoContabil.valorIntegrar, 2),
      itens: dadoItensDesdobramento
    ];
    
    if(item.interacaoContratoContabil.desdobramento){
      dadosInteracao['desdobramentoNaturezaDespesa'] = item.interacaoContratoContabil.desdobramento.toString();
    }
    
    if(identificadorIntegracaoBloqueio){
      dadosInteracao['idIntegracaoBloqueio'] = identificadorIntegracaoBloqueio;
    }
    
    if (tipoInteracao == 'EMPENHO_COMPLEMENTAR') {
      empenhoContabil = empenhosContabeis.busca(criterio: "id = " + item.interacaoContratoContabil.empenhoContabilidade.id,
                                                campos: "integracaoContabilDados(id,idIntegracao)",
                                                primeiro: true);
      dadosInteracao << [idIntegracaoEmpenhoPrincipal : empenhoContabil.integracaoContabilDados.idIntegracao];
      
    }
    
    if (item.contratacao.origem != "SEM_PROCESSO") {
      idProcesso = item.contratacao.processoAdministrativo.idProcessoAdministrativo;
      anoLicitacao = Dados.compras.v1.processosAdministrativos.formasContratacao.busca(criterio: "id = $idProcesso",campos: "anoSequencial", primeiro: true).anoSequencial;
      dadosInteracao << [
        processoAdministrativo: [
          numeroProcesso: item.contratacao.processoAdministrativo.numeroProcesso,
          anoProcesso: item.contratacao.processoAdministrativo.parametroExercicio.exercicio,
          formaContratacao: item.contratacao.processoAdministrativo.descricaoFormaJulgamento,
          numeroLicitacao: item.contratacao.processoAdministrativo.numeroSequencial,
          anoLicitacao: anoLicitacao?:item.contratacao.processoAdministrativo.parametroExercicio.exercicio,
          modalidadeLicitacao: item.contratacao.processoAdministrativo.descricaoModalidade,
          tipoObjeto: item.contratacao.processoAdministrativo.tipoObjeto.tipoObjeto,
          descricaoTipoObjeto: item.contratacao.processoAdministrativo.tipoObjeto.descricao,
          entidadeOrigem: [
            cnpj: item.contratacao.entidadePA.cnpj,
            nome: item.contratacao.entidadePA.nome
          ]
        ].plus(obra.isEmpty() ? [] : [obra: obra])
      ];
      
      // Verifica se a origem da interação é de aditivo.
      if (item.contratacao.tipoInstrumento.exigeTermo) {
        if (item.interacaoContabilidade.aditivo.sequencial > 0) {
          dadosInteracao.processoAdministrativo << [
            tipoAlteracaoContratual: "ADITIVO",
            sequencialAlteracaoContratual: item.interacaoContabilidade.aditivo.sequencial,
            dataAlteracaoContratual: Datas.formatar(item.interacaoContabilidade.aditivo.dataAditivo, 'yyyy-MM-dd'),
            classificacaoTipoAlteracaoContratual: item.interacaoContabilidade.aditivo.tipoAditivo.classificacao,
            descricaoTipoAlteracaoContratual: item.interacaoContabilidade.aditivo.tipoAditivo.descricao
          ];
        } else {
          //Verifica quando a origem é de solicitação e possui aditivo.
          //se (item.interacaoContabilidade.solicitacaoFornecimento.referenciaAditivo == "S"){  fonte está com problema
          if (item.interacaoContabilidade.solicitacaoFornecimento.aditivo.sequencial > 0) {
            dadosInteracao.processoAdministrativo << [
              tipoAlteracaoContratual: "ADITIVO",
              sequencialAlteracaoContratual: item.interacaoContabilidade.solicitacaoFornecimento.aditivo.sequencial,
              dataAlteracaoContratual: Datas.formatar(item.interacaoContabilidade.solicitacaoFornecimento.aditivo.dataAditivo, 'yyyy-MM-dd'),
              classificacaoTipoAlteracaoContratual: item.interacaoContabilidade.solicitacaoFornecimento.aditivo.tipoAditivo.classificacao,
              descricaoTipoAlteracaoContratual: item.interacaoContabilidade.solicitacaoFornecimento.aditivo.tipoAditivo.descricao
            ];
          }
        };
          
          if (item.contratacao.numeroTermo > 0) {
            dadosInteracao.processoAdministrativo << [
              numeroContrato: item.contratacao.numeroTermo,
              anoContrato: item.contratacao.ano
            ];
          }
        if (item.contratacao.numeroTermo > 0 && item.contratacao.numeroContratoConversao) {
          dadosInteracao.processoAdministrativo << [
            numeroContratoConversao: item.contratacao.numeroContratoConversao
          ];
        }
      }
      if (item.interacaoContabilidade.solicitacaoFornecimento.numero > 0) {
        dadosInteracao.processoAdministrativo << [
          numeroSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.numero,
          anoSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.ano
        ];
      }
    } else {
      if (item.contratacao.tipoInstrumento.exigeTermo) {
        dadosInteracao << [
          contrato: [
            numeroContrato: item.contratacao.numeroTermo,
            anoContrato: item.contratacao.ano,
            tipoObjeto: item.contratacao.tipoObjeto.tipoObjeto,
            descricaoTipoObjeto: item.contratacao.tipoObjeto.descricao,
            entidadeOrigem: [
              nome: item.contratacao.entidadePA?.nome?:item.contratacao.entidade.nome,
              cnpj:item.contratacao.entidadePA?.cnpj?:item.contratacao.entidade.cnpj
            ]
            //tipoAlteracaoApostilamento
          ].plus(obra.isEmpty() ? [] : [obra: obra])
        ];
        if (item.interacaoContabilidade.solicitacaoFornecimento.numero > 0 && item.contratacao.numeroContratoConversao) {
          dadosInteracao.contrato << [
            numeroContratoConversao: item.contratacao.numeroContratoConversao
          ];
        }
        
        if (item.interacaoContabilidade.aditivo.sequencial > 0) {
          dadosInteracao.contrato << [
            tipoAlteracaoContratual: "ADITIVO",
            sequencialAlteracaoContratual: item.interacaoContabilidade.aditivo.sequencial,
            dataAlteracaoContratual: Datas.formatar(item.interacaoContabilidade.aditivo.dataAditivo, 'yyyy-MM-dd'),
            classificacaoTipoAlteracaoContratual: item.interacaoContabilidade.aditivo.tipoAditivo.classificacao,
            descricaoTipoAlteracaoContratual: item.interacaoContabilidade.aditivo.tipoAditivo.descricao
          ];
        } else {
          //se (item.interacaoContabilidade.solicitacaoFornecimento.referenciaAditivo == "S"){ --fonte e está com problema
          if (item.interacaoContabilidade.solicitacaoFornecimento.aditivo.sequencial > 0) {
            dadosInteracao.contrato << [
              tipoAlteracaoContratual: "ADITIVO",
              sequencialAlteracaoContratual: item.interacaoContabilidade.solicitacaoFornecimento.aditivo.sequencial,
              dataAlteracaoContratual: Datas.formatar(item.interacaoContabilidade.solicitacaoFornecimento.aditivo.dataAditivo, 'yyyy-MM-dd'),
              classificacaoTipoAlteracaoContratual: item.interacaoContabilidade.solicitacaoFornecimento.aditivo.tipoAditivo.classificacao,
              descricaoTipoAlteracaoContratual: item.interacaoContabilidade.solicitacaoFornecimento.aditivo.tipoAditivo.descricao
            ];
          }
        }
        if (item.interacaoContabilidade.solicitacaoFornecimento.numero > 0) {
          dadosInteracao.contrato << [
            numeroSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.numero,
            anoSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.parametroExercicio.exercicio
          ];
        };
          }else {
        // Encaminha um número fictício de processo administrativo para que na contabilidade possa ser identificada a SF
       if (item.interacaoContabilidade.solicitacaoFornecimento.numero > 0) {
          dadosInteracao << [processoAdministrativo: [
            numeroProcesso: 999999,
            anoProcesso: 9999,
            numeroSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.numero,
            anoSolicitacaoFornecimento: item.interacaoContabilidade.solicitacaoFornecimento.parametroExercicio.exercicio
          ]];
        }else {
          dadosInteracao << [processoAdministrativo: [
            numeroProcesso: 999999,
            anoProcesso: 9999
          ].plus(obra.isEmpty() ? [] : [obra: obra])]
        }
      }
  };
    dados << dadosInteracao;
    imprimir JSON.escrever(dados);
}
}


if (dados != []) {
  interacaoDados.cria(parametros: [idInteracao: id], conteudo: dados);
 
}
