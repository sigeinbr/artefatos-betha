//-------------------------------------------------------------------------------------------------------------------------
//Este script deve ser criado informando a natureza - Interações Contábeis - Empenhos
//Também é necessário criar um parâmetro obrigatório com as seguintes informações:
//Nome: idInteracao - Descrição: idInteracao - Tipo: Catacter - Obrigatório: Sim


id = parametros.idInteracao.valor;
interacao = Dados.contratos.v1.interacoesContabilidade.busca(criterio:"id = " + id, campos:"tipoAcao");
interacaoDados = Dados.contratos.v1.integracoesContabeisDados;
empenhosContabeis = Dados.contratos.v1.empenhos;

resultInteracaoDados = interacaoDados.busca(criterio:"interacaoContabilidade.id = " + id,
                                            campos: "idIntegracao, interacaoContratoContabil(recebimento.id,empenhoContabilidade(numeroEmpenho, anoEmpenho, integracaoContabilDados(idIntegracao)), valorIntegrar), contratacao(origem, processoAdministrativo(numeroProcesso, parametroExercicio(exercicio)), numeroTermo, ano), interacaoContabilidade(entidadeEmpenho(id,nome, cnpj), solicitacaoFornecimento(id, dataSolicitacao,  numero, ano), origem, dataReferencia, tipoAcao)");

percorrer(interacao){
  tipoInteracao = item.tipoAcao
  imprimir tipoInteracao;
  imprimir("--------------------------------------");  
}
quantidadeRegistros = resultInteracaoDados.size()
dados = [];
comprovantes = [];
anexos = [];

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
      } senao{
        dadosInteracao << [
          processoAdministrativo: [
            numeroProcesso: item.contratacao.processoAdministrativo.numeroProcesso,
            anoProcesso: item.contratacao.processoAdministrativo.parametroExercicio.exercicio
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
      } senao{
        dadosInteracao << [
          contrato: [
            numeroContrato: item.contratacao?.numeroTermo,
            anoContrato: item.contratacao?.ano?:1900
          ]
        ];
      }
    };
    controle = 0
    comprovantes = []
    fonteComprovantes = Dados.contratos.v1.solicitacoesFornecimento.recebimentos.comprovantes;
    filtroComprovantes = "entidade.id = $item.interacaoContabilidade.entidadeEmpenho.id and solicitacaoFornecimentoRecebimento.id = $item.interacaoContratoContabil.recebimento.id"
    dadosComprovantes = fonteComprovantes.busca(criterio: filtroComprovantes,campos: "valor, solicitacaoFornecimentoRecebimento(solicitacaoFornecimento(id)), comprovante(numeroComprovante, tipoComprovante(tipo,descricao), fornecedor(pessoa(cpfCnpj)), dataEmissao)").collect{it}.findAll{it.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.id == item.interacaoContabilidade.solicitacaoFornecimento.id}.each{ itemComprovantes ->          
      
      dataCorreta = itemComprovantes.comprovante.dataEmissao.format('yyyy-MM-dd')
      tipo = itemComprovantes.comprovante.tipoComprovante.tipo
      switch(tipo){
        case tipo = 'NOTA_FISCAL':
        tipo = 'NF'
        break            
        case tipo = 'SENTENCA_JUDICIAL':
        tipo = 'SJ'
        break
        case tipo = 'GUIA_RECOLHIMENTO':
        tipo = 'GR'
        break            
        case tipo = 'OUTROS':
        tipo = 'OU'
        break        
        case tipo = 'RECIBO':
        tipo = 'RE'
        break    
        case tipo = 'FATURA':
        tipo = 'FA'
        break            
        case tipo = 'BILHETE_PASSAGEM':
        tipo = 'BP'
        break            
        case tipo = 'CUPOM_FISCAL':
        tipo = 'CF'
        break            
        case tipo = 'CONHECIMENTO':
        tipo = 'CN'
        break  
      }
      valorComprovante = 0
      if (quantidadeRegistros > 1){
        valorComprovante = Numeros.trunca(item.interacaoContratoContabil.valorIntegrar, 2)
      } else {
        valorComprovante = itemComprovantes.valor
      }
      comprovantes << [
        numero : itemComprovantes.comprovante.numeroComprovante,
        tipoComprovante : [
          descricao:itemComprovantes.comprovante.tipoComprovante.descricao,
          tipo: tipo
        ],
        cpfCnpj:itemComprovantes.comprovante.fornecedor.pessoa.cpfCnpj,
        dataEmissao: dataCorreta,
        valorComprovante:valorComprovante
      ]
      controle++
    }

    if (comprovantes.size() > 0) { 
      if (quantidadeRegistros == 1){
        dadosInteracao << [
          comprovantes: comprovantes
        ]
      } else if (quantidadeRegistros > 1 && controle > 1){
        dadosInteracao.remove("comprovantes")
      } else {        
        dadosInteracao << [
          comprovantes: comprovantes
        ]
      }
    }      

    fonteAnexos = Dados.contratos.v1.solicitacaofornecimento.recebimento.anexos;
    filtroAnexos = "recebimento.id = $item.interacaoContratoContabil.recebimento.id"
    
    dadosAnexos = fonteAnexos.busca(criterio: filtroAnexos, campos: "urlAnexo, anexo(nome, tamanho)").each{ itemAnexos ->
      anexos << [
        nomeArquivo: itemAnexos.anexo.nome?.replaceAll(/(?i)\.(pdf|doc|docx|rtf|txt|html|htm|xls|xlsx|jpg|png|jpeg)$/,{ it[0].minusculo }),
        tamanhoArquivo: itemAnexos.anexo.tamanho,
        linkDownload: itemAnexos.urlAnexo
      ]
    }
    
    if (anexos.size() > 0){
      dadosInteracao << [
        anexos: anexos
      ]
    }
    
    dados << dadosInteracao;
  }
}

// Envia para o contábil
se (dados != []){  
  interacaoDados.cria(parametros: [idInteracao: id], conteudo: dados);
  imprimir dados
}
