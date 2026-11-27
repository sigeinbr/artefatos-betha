/*
*	Esse script tem como finalidade realizar a interação com sistemas de pregão eletrônico dos seguintes sistemas 
*  - BNC/BLL
*  - ComprasBR
*  - BBMNET
*
*	Parâmetros de emissão:
*
*  > p_tipoExecucao [Importar|Exportar]: Quando selecionado "Importar", o script receberá o arquivo '.exp' gerado pelo sistema
*		do pregão eletrônico, e irá atualizar as propostas no processo adminsitrativo conforme lances realizados no pregão.
*		Quandro selecionado "Exportar", o script irá gerar o arquivo '.imp' que deverá ser importado no sistema do pregão eletrônico
*		contendo a configuração de itens e lotes previstos no processo; - ESTE PARAMETRO ESTA FIXO PARA IMPORTAÇÃO DE ARQUIVOS.
*
*	> p_entidade: Seleciona a entidade qual está criado a licitação no sistema Betha;
*
*  > p_exercicio: Insere o exercício da licitação  no sistema Betha;
*
*	> p_processo:  Insere o número do licitação  no sistema Betha;
*
*	> p_confItens: Permite selecionar o formato que os itens/lotes estão configurados no sistema do pregão eletrônico. Essa opção
*		é importante para cenários onde a configuração do pregão eletrônico foi gerado diretamente no sistema terceiro, e não 
*		através do arquivo '.imp' gerado pelo script;
*
*	> p_arquivoExp: Anexa o arquivo '.exp' gerado pelo pregão eletrônico que será consumido pela rotina;
*
*/

/********************************************************************************************************************************
PARÂMETROS E VARIÁVEIS
********************************************************************************************************************************/
HABILITAR_PRE_VALIDACOES 	= true; 	// [true|false]
CONFIGURAR_ITENS_PENDENTES 	= true; 	// [true|false]
MAXIMO_TENTATIVAS_AJUSTE	= 10;		// Quantidade máxima de tentativas de ajuste de propostas pendentes

p_tipoExecucao	= parametros.p_tipoExecucao.selecionado.valor;
p_entidade 		= parametros.p_entidade.selecionado.valor;
p_exercicio 	= parametros.p_exercicio.valor;
p_processo 		= parametros.p_processo.valor;
p_arquivoExp 	= parametros.p_arquivoExp?.valor?:nulo;
p_confItens		= parametros.p_confItens.selecionado.valor;

delimitador 	= "|";
quebraLinha 	= "\r";
loteAnterior 	= -1;
totalErros		= 0;
totalPropostas  = 0;
totalFornec		= 0;
totalParticip	= 0;
totalPropPend	= 0;

/********************************************************************************************************************************
FUNÇÕES AUXILIARES
********************************************************************************************************************************/
removerCaracteresEspeciais = { t ->
  tentar {
    r = t
    .expressao(~/[à|á|ã]/).substituirPor("a")
    .expressao(~/[Á|Ã|À]/).substituirPor("A")
    .expressao(~/[é|ê]/).substituirPor("e")
    .expressao(~/[É|Ê]/).substituirPor("E")
    .expressao(~/[í]/).substituirPor("i")  
    .expressao(~/[Í]/).substituirPor("I")  
    .expressao(~/[õ|ó|ô]/).substituirPor("o")  
    .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
    .expressao(~/[ü|ú]/).substituirPor("u")
    .expressao(~/[Ú|Ü]/).substituirPor("U")
    .expressao(~/[ç]/).substituirPor("c")
    .expressao(~/[Ç]/).substituirPor("C")
    .expressao(~/[\–]/).substituirPor("-");   
  } tratar {
    totalErros++;
    imprimir "Falha ao executar função 'removerCaracteresEspeciais'. [$excecao]";
    r = t;
  }
  retornar r;    
}

inserirLinhaArquivo = { d ->
  tentar {
    linha = "";
    percorrer(d){ i ->
      linha += (removerCaracteresEspeciais(i.toString()) + delimitador); 
    }
    linha = linha + quebraLinha;
    //imprimir "linha: $linha"
    arquivoImp.escrever(linha);
    arquivoImp.novaLinha();
  } tratar {
    totalErros++;
    imprimir "Falha ao executar função 'inserirLinhaArquivo'. [$excecao]";    
  }
}

retornaIndiceExp = { t, v ->
  r = -1;
  se(t.toString() == "1"){
    switch(v){
      case 'TIPO_REGISTRO': r = 0; break;
      case 'NUMERO_EDITAL': r = 1; break;
      case 'ANO_EDITAL': r = 2; break;
      case 'TIPO_DOCUMENTO': r = 3; break;
      case 'DOCUMENTO': r = 4; break;
      case 'RAZAO_SOCIAL': r = 5; break;
      case 'RUA': r = 6; break;
      case 'NUMERO': r = 7; break;
      case 'BAIRRO': r = 8; break;
      case 'COMPLEMENTO': r = 9; break;
      case 'CIDADE': r = 10; break;
      case 'ESTADO': r = 11; break;
      case 'CEP': r = 12; break;
      case 'CONTATO': r = 13; break;
      case 'TELEFONE': r = 14; break;
      case 'CELULAR': r = 15; break;
      case 'EMAIL': r = 16; break;
      case 'MICRO_EMPRESA': r = 17; break;
    }
  } senao {
    switch(v){
      case 'TIPO_REGISTRO': r = 0; break;
      case 'NUMERO_EDITAL': r = 1; break;
      case 'ANO_EDITAL': r = 2; break;
      case 'NUMERO_LOTE': r = 3; break;
      case 'NUMERO_ITEM': r = 4; break;
      case 'TIPO_DOCUMENTO': r = 5; break;
      case 'DOCUMENTO': r = 6; break;
      case 'PRECO': r = 7; break;
      case 'MARCA': r = 8; break;
      case 'VENCEDOR': r = 9; break;
      case 'SITUACAO_LIC': r = 10; break;
    }    
  }
  retornar r;
}

getIdFornecedor = { in_cpfCnpj ->
  id_fornecedor = "";    
  tentar {
    critBusca = "pessoa.cpfCnpj = '$in_cpfCnpj'";
    id_fornecedor = Dados.compras.v1
    .pessoas.fornecedores
    .busca(criterio: critBusca, primeiro: true)
    .id?:"";
  } tratar {
    totalErros++;
    imprimir "Falha ao buscar o fornecedor para o cpfCnpj $in_cpfCnpj. [$excecao]";  
  }  
  retornar id_fornecedor;
}

getLicitacao = {
  numLicitacao = "";
  
  fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
  camposBusca = " formaContratacao(anoSequencial,numeroSequencial)";
  critProcesso = "formaContratacao.modalidade.sigla = 'PE' and formaContratacao.numeroSequencial = $p_processo and parametroExercicio.exercicio = $p_exercicio and entidade.id = $p_entidade";
  dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: critProcesso,campos: camposBusca);
  
  percorrer (dadosProcessosAdministrativos) { itemProcessosAdministrativos ->
    numLicitacao = itemProcessosAdministrativos.formaContratacao.numeroSequencial + "/" + itemProcessosAdministrativos.formaContratacao.anoSequencial;
  }
  
  retornar numLicitacao;    
}

getIdProcesso = {
  idProcesso = "";
  tentar {
    critProcesso = "formaContratacao.modalidade.sigla = 'PE' and formaContratacao.numeroSequencial = $p_processo and parametroExercicio.exercicio = $p_exercicio and entidade.id = $p_entidade";
    idProcesso = Dados.compras.v1
    .processosAdministrativos
    .busca(criterio: critProcesso, primeiro: true)
    .id?:"";        
  } tratar {
    totalErros++;
    imprimir "Falha ao executar função 'getIdProcesso'. [$excecao]";
  }
  retornar idProcesso;
}

getIdParticipante = { in_cpfCnj ->
  idParticipante = "";
  tentar {    
    idParticipante = Dados.compras.v1
    .processosAdministrativos.participantes
    .busca(criterio: "fornecedor.pessoa.cpfCnpj = '$in_cpfCnj' and entidade.id = $p_entidade and processoAdministrativo.id = ${getIdProcesso()}", primeiro: true)
    .id?:"";
  } tratar {
    totalErros++;
    imprimir "Falha ao executar função 'idParticipante'. [$excecao]"; 
  } 
  retornar idParticipante;
}

getIdSessao = {
  idSessao = "";
  tentar {
    idSessao = Dados.compras.v1
    .processosAdministrativos.sessoesJulgamento
    .busca(criterio: "processoAdministrativo.id = ${getIdProcesso()}", primeiro: true)
    .id?:"";
  } tratar {
    totalErros++;
    imprimir "Falha ao executar função 'getIdSessao'. [$excecao]";
  } 
  retornar idSessao;
}

verificaExistenciaPropostaPendente = {
  r = false;
  tentar {
    r = (Dados.compras.v1
         .processosAdministrativos.participantes.itens
         .busca(criterio: "processoAdministrativo.id = ${getIdProcesso()} and participanteClassificacao.situacao = 'NAO_ANALISADO'",
                primeiro: true)).size() > 0;    
  } tratar {
    totalErros++;
    imprimir "Falha ao executar função 'verificaExistenciaPropostaPendente'. [$excecao]";
  }
  retornar r;
}


gerarArquivoImp = {
  tentar {    
    nomeArquivo = "PREGAO_ELETRONICO_BBL_LICITACAO_${p_processo}_${p_exercicio}.imp";
    arquivoImp = Arquivo.novo(nomeArquivo, 'txt', [encoding: 'UTF-8']);
    
    critBusca = " configuracao.processoAdministrativo.id = ${getIdProcesso()}";
    camposBusca = "loteItem(id(processoAdministrativoLote(descricao))), configuracao(processoAdministrativo(formaContratacao(numeroSequencial, anoSequencial, registroPreco, modalidade(modalidadeLegal)), numeroProcesso)), entidade(id, nome), loteItem(id(processoAdministrativoLote(numeroLote, descricao))), configuracao(processoAdministrativo(localEntrega(descricao), prazoEntrega(descricao))), numero, material(unidadeMedida(nome), descricao),materialEspecificacao.descricao, quantidade, total"
    ordenacaoBusca = "loteItem.id.processoAdministrativoLote.numeroLote, numero asc";
    
    dadosItens = Dados.compras.v1
    .processosAdministrativos.itens
    .busca(criterio: critBusca, campos: camposBusca, ordenacao: ordenacaoBusca);
    
    percorrer (dadosItens) { item, indice ->
      numeroLote = item.loteItem.id.processoAdministrativoLote.numeroLote > 0 ? item.loteItem.id.processoAdministrativoLote.numeroLote : item.numero;
      nomeLote = item.loteItem?.id?.processoAdministrativoLote?.descricao?:"$item.numero - ${item.material.descricao.esquerda(200)}";
      
      se(indice == 0){
        inserirLinhaArquivo([
          /* Tipo de registro */ "1",
          /* Número edital    */ item.configuracao.processoAdministrativo.formaContratacao.numeroSequencial,
          /* Exercício edital */ item.configuracao.processoAdministrativo.formaContratacao.anoSequencial,
          /* Número processo  */ item.configuracao.processoAdministrativo.numeroProcesso,
          /* Entidade         */ item.entidade.nome,
          /* Eh Reg. Preço    */ item.configuracao.processoAdministrativo.formaContratacao.registroPreco?1:0,
          /* Meses            */ item.configuracao.processoAdministrativo.formaContratacao.registroPreco?12:0
        ]);
      }    
      se(indice == 0 || loteAnterior != numeroLote){
        inserirLinhaArquivo([
          /* Tipo de registro */ "2",
          /* Número edital    */ item.configuracao.processoAdministrativo.formaContratacao.numeroSequencial,
          /* Exercício edital */ item.configuracao.processoAdministrativo.formaContratacao.anoSequencial,
          /* Número Lote      */ numeroLote,
          /* Descricao        */ (nomeLote != "" ? nomeLote : "LOTE $numeroLote").esquerda(255),
          /* Local de Entrega */ item.configuracao.processoAdministrativo.localEntrega.descricao.esquerda(500),
          /* Prazo de Entrega */ item.configuracao.processoAdministrativo.prazoEntrega.descricao.esquerda(255),
          /* Garantia         */ "GARANTIA CONFORME EDITAL"  
        ]); 
        loteAnterior = numeroLote;          
      }      
      inserirLinhaArquivo([
        /* Tipo de registro */ "3",
        /* Número edital    */ item.configuracao.processoAdministrativo.formaContratacao.numeroSequencial,
        /* Exercício edital */ item.configuracao.processoAdministrativo.formaContratacao.anoSequencial,
        /* Número Lote      */ numeroLote,
        /* Número Item      */ item.numero,
        /* Un. Medida       */ item.material.unidadeMedida.nome.esquerda(50),
        /* Quantidade       */ Numeros.arredonda(item.quantidade, 4),
        /* Valor Referencia */ Numeros.arredonda(item.total/item.quantidade, 4),
        /* Desc. Material   */ item.material.descricao+item.materialEspecificacao.descricao
      ]);      
    }
    Resultado.arquivo(arquivoImp);
    imprimir "Gerado arquivo '$nomeArquivo' e anexado no resultado da execução."
  } tratar {
    totalErros++;
    imprimir "Falha ao realizar geração do arquivo imp. [$excecao]";  
  }
}

/********************************************************************************************************************************
ROTINA CONSUMIR .EXP
********************************************************************************************************************************/
importarArquivoExp = {
  contadorLinha = 0;
  dadosArquivo = Arquivo.ler(p_arquivoExp, "txt", [encoding: 'iso-8859-1']);
  idProcessoAdministrativo = getIdProcesso();
  imprimir "Iniciando leitura de arquivo .exp:";
  
  percorrer(enquanto: {dadosArquivo.contemProximaLinha()}){    
    camposArquivo = dadosArquivo.lerLinha().dividir(~/\$delimitador/);
    imprimir "---"
    imprimir "--- Linha ${++contadorLinha} | $camposArquivo";
    se(camposArquivo == []){
      imprimir "Linha desconsiderada devido a conteúdo inválido."
      continuar();  
    }
    
    se(camposArquivo[0] == "1"){
      
      processoArquivo = "${camposArquivo[retornaIndiceExp(1, 'NUMERO_EDITAL')]}/${camposArquivo[retornaIndiceExp(1, 'ANO_EDITAL')]}";
      processoParametro = "$p_processo/$p_exercicio";  
      licitacaoSistema = getLicitacao();
      imprimir 'processoArquivo -> '+ processoArquivo;
      imprimir 'licitacaoSistema -> '+ licitacaoSistema;
      imprimir 'NUMERO_EDITAL -> ' + camposArquivo[retornaIndiceExp(1, 'NUMERO_EDITAL')];
      imprimir 'ANO_EDITAL -> '+ camposArquivo[retornaIndiceExp(1, 'ANO_EDITAL')];
      
      
      // Verifica cadastro de fornecedor
      cpfCnpjFornecedor = camposArquivo[retornaIndiceExp(1, 'DOCUMENTO')]; 
      imprimir "Buscando fornecedor de CPF/CNPJ $cpfCnpjFornecedor";
      idFornecedor = getIdFornecedor(cpfCnpjFornecedor);
      se(idFornecedor == ""){
        imprimir "Fornecedor não encontrado no sistema.";
        dadosFornecedor = [
          pessoa: [
            cpfCnpj: camposArquivo[retornaIndiceExp(1, 'DOCUMENTO')],
            nome: camposArquivo[retornaIndiceExp(1, 'RAZAO_SOCIAL')]
          ],
          situacao: "A",
          ativo: true,
          dtInclusao: Datas.hoje().formatar('yyyy-MM-dd'),
          emUso: false,
          optanteSimples: false,
          orgaoRegistroEmpresa: "JUNTA_COMERCIAL",
          porteEmpresa: "NAO_CLASSIFICADA",
          socios:[]
        ];
        imprimir "Realizando cadastro de fornecedor com os dados [$dadosFornecedor]";
        tentar {
          Dados.compras.v1.pessoas.fornecedores.cria(conteudo: dadosFornecedor);
          totalFornec++;
          imprimir "Fornecedor cadastrado com sucesso.";
        } tratar {
          totalErros++;
          suspender("Falha ao cadastrar fornecedor com os dados ${dadosFornecedor}. [$excecao]");
        }        
      } senao {
        imprimir "Fornecedor encontrado com o id $idFornecedor, não é necessário cadastro."; 
      }
      
      // Insere participante no processo
      idFornecedor = getIdFornecedor(cpfCnpjFornecedor);
      imprimir "Verificando se o fornecedor de id $idFornecedor ($cpfCnpjFornecedor) está cadastrado como participante no processo."
      tentar {     
        idParticipante = getIdParticipante(cpfCnpjFornecedor);
        se(idParticipante == "") {
          imprimir "Participante não encontrado, iniciando cadastro do participante do processo.";
          dadosParticipante = [
            processoAdministrativo:[
              entidade: [id: p_entidade],
              id: idProcessoAdministrativo
            ],
            fornecedor: [id: idFornecedor],
            tipoParticipacao: "INDIVIDUAL",
            dhCredenciamento: Datas.hoje().formatar('yyyy-MM-dd hh:mm:dd'),
            representanteLegal: false,
            declaracaoMPE: false,
            situacaoDocumentacao: "NAO_ANALISADO",
            renunciouRecurso: true,
            observacao: "Importação automática pregão eletrônico."
          ];
          imprimir "Realizando cadastro de participante com os dados $dadosParticipante";
          Dados.compras.v1.processosAdministrativos.participantes.cria(conteudo: dadosParticipante);
          totalParticip++;
          imprimir "Participante cadastrado com sucesso.";    
        } senao {
          imprimir "Participante encontrado com o id $idParticipante, não é necessário o cadastro";  
        }
      } tratar {
        totalErros++;
        imprimir "Execução finalizada com erro: [Erro ao cadastrar participante na sessão de julgamento. [$excecao]]";
        suspender("Erro ao cadastrar participante na sessão de julgamento. [$excecao]");
      }         
    }
    
    // Atualiza a proposta do participante
    se(camposArquivo[0] == "2"){      
      // Atualiza proposta do participante
      tentar {
        idFornecedor = getIdFornecedor(camposArquivo[retornaIndiceExp(2, 'DOCUMENTO')])
        // No pregão eletrônico, foi configurado apenas um lote com diversos itens.
        se(p_confItens.equals("1")){
          critProposta = "participante.fornecedor.id = $idFornecedor and processoAdministrativo.id = $idProcessoAdministrativo and item.numero = ${camposArquivo[retornaIndiceExp(2, 'NUMERO_ITEM')]}";
        }
        // No pregão eletrônico, foi configurado diversos lotes com um item cada.
        se(p_confItens.equals("2")){
          critProposta = "participante.fornecedor.id = $idFornecedor and processoAdministrativo.id = $idProcessoAdministrativo and item.numero = ${camposArquivo[retornaIndiceExp(2, 'NUMERO_LOTE')]}";
        }
        // No pregão eltrônico, foi configurado diversos lotes com diversos itens cada.
        se(p_confItens.equals("3")){
          //critProposta = "participante.fornecedor.id = $idFornecedor and processoAdministrativo.id = $idProcessoAdministrativo and participanteClassificacao.lote.numeroLote = ${camposArquivo[retornaIndiceExp(2, 'NUMERO_LOTE')]} and item.numero = ${camposArquivo[retornaIndiceExp(2, 'NUMERO_ITEM')]}";
          critProposta = "participante.fornecedor.id = $idFornecedor and processoAdministrativo.id = $idProcessoAdministrativo and item.numero = ${camposArquivo[retornaIndiceExp(2, 'NUMERO_ITEM')]}";
        }  
        camposProposta = "id, processoAdministrativo.id, participante.id, item.id, quantidade, valorTotal, participanteClassificacao.id, participanteClassificacao.participante.id, participanteClassificacao.classificacao, participanteClassificacao.situacao, item.numero, item.loteItem.id.processoAdministrativoLote.id";
        dadosProposta = Dados.compras.v1
        .processosAdministrativos.participantes.itens
        .busca(criterio: critProposta, campos: camposProposta, primeiro: true);
        dadosPropostaAtt = [
          id: dadosProposta.id,
          processoAdministrativo: [id: dadosProposta.processoAdministrativo.id],
          participante: [id: dadosProposta.participante.id],
          item: [id: dadosProposta.item.id],
          quantidade: dadosProposta.quantidade,
          valorUnitarioPercentual: (Numeros.numero(camposArquivo[retornaIndiceExp(2, 'PRECO')].expressao(~/[,]/).substituirPor(".")) / dadosProposta.quantidade),
          valorTotal: Numeros.numero(camposArquivo[retornaIndiceExp(2, 'PRECO')].expressao(~/[,]/).substituirPor(".")),
          //marca: camposArquivo[retornaIndiceExp(2, 'MARCA')],
          marca: (camposArquivo[retornaIndiceExp(2, 'MARCA')]).esquerda(20),
          classificacao: [
            id: dadosProposta.participanteClassificacao.id,
            processoAdministrativo: [id: dadosProposta.processoAdministrativo.id],
            participante: [id: dadosProposta.participante.id],
            itemPropostaParticipante: [id: dadosProposta.id],
            colocacao: (camposArquivo[retornaIndiceExp(2, 'VENCEDOR')] == "1" ? 1 : 2),
          ],
          //situacao: (camposArquivo[retornaIndiceExp(2, 'SITUACAO_LIC')] == "D" ? "DESCLASSIFICADO" : (camposArquivo[retornaIndiceExp(2, 'VENCEDOR')] == "1" ? "VENCEU" : "PERDEU")) 
          situacao: (camposArquivo[retornaIndiceExp(2, 'VENCEDOR')] == "1" ? "VENCEU" : "PERDEU")
        ];          
        imprimir "Atualizando proposta do participante com os dados $dadosProposta";
        Dados.compras.v1.processosAdministrativos.participantes.itens.atualizarProposta(parametros: [idProposta: dadosPropostaAtt.id], conteudo: dadosPropostaAtt);
        totalPropostas++;
      } tratar {
        totalErros++;
        imprimir "Execução finalizada com erro: [Erro ao cadastrar proposta no item do participante da sessão de julgamento. [$excecao]]";
        suspender("Erro ao cadastrar proposta no item do participante da sessão de julgamento. [$excecao]");        
      }   
    }    
  }
  imprimir "Leitura de arquivo .exp finalizada.";  
}

/*
O arquivo de retorno do pregão eletrônico não contém registros para itens não cotados pelos participantes, fazendo
com que fiquem no status 'Não analisado' no sistema da Betha, o que impede a homologação do processo. A rotina 
abaixo faz a busca dos itens no status 'Não analisado' e altera para 'Não cotou', permitindo assim encerrar o processo.
OBS: Muitas vezes a atualização não é realizada com sucesso porém a fonte não retorna erro, então foi adicionado o loop
verificando a existência de propostas pendentes após a execução da rotina, e caso ainda houver, ele executa a rotina 
novamente até finalizar de configurar todas as pendências;
*/

incluirPropostasPendentes = {
  idProcessoAdministrativo = getIdProcesso();
  imprimir "---";
  imprimir "--- Iniciando configuração de propostas pendentes do status 'Não analisado' para 'Não cotou'.";
  tentar {    
    existePropPendente = verificaExistenciaPropostaPendente()
    contadorInteracao = 1;
    critProposta = "processoAdministrativo.id = $idProcessoAdministrativo and participanteClassificacao.situacao = 'NAO_ANALISADO'";
    camposProposta = "id, item.numero, participante.fornecedor.pessoa.nome, participanteClassificacao.classificacao, valorUnitarioPercentual, marca, processoAdministrativo.id, participante.id, item.id, quantidade, valorTotal, participanteClassificacao.id, participanteClassificacao.participante.id, participanteClassificacao.classificacao, participanteClassificacao.situacao, item.numero, item.loteItem.id.processoAdministrativoLote.id";           
    percorrer(enquanto: { existePropPendente && contadorInteracao <= MAXIMO_TENTATIVAS_AJUSTE}){
      imprimir "Ajuste de propostas pendentes, iteração $contadorInteracao";
      dadosProposta = Dados.compras.v1
      .processosAdministrativos.participantes.itens
      .busca(ordenacao: "participante.id, item.numero asc", criterio: critProposta, campos: camposProposta);    
      percorrer(dadosProposta){ dadosProposta ->
        objDadosProposta = [
          id: dadosProposta.id,
          processoAdministrativo: [id: dadosProposta.processoAdministrativo.id],
          participante: [id: dadosProposta.participante.id],
          item: [id: dadosProposta.item.id],
          quantidade: dadosProposta.quantidade,
          valorUnitarioPercentual: dadosProposta.valorUnitarioPercentual,
          valorTotal: dadosProposta.valorTotal,
          marca: dadosProposta.marca,
          classificacao: [
            id: dadosProposta.participanteClassificacao.id,
            processoAdministrativo: [id: dadosProposta.processoAdministrativo.id],
            participante: [id: dadosProposta.participante.id],
            itemPropostaParticipante: [id: dadosProposta.id],
            colocacao: 0
            // colocacao: dadosProposta.participanteClassificacao.classificacao,
          ],
          situacao: 'NAO_COTOU'
        ];    
        Dados.compras.v1.processosAdministrativos.participantes.itens.atualizarProposta(parametros: [idProposta: dadosProposta.id], conteudo: objDadosProposta);
        totalPropPend++;  
      }  
      existePropPendente = verificaExistenciaPropostaPendente()
      contadorInteracao++;
    }      
    imprimir "Configuração de propostas pendentes finalizada.";
  } tratar {
    totalErros++;
    imprimir "Execução finalizada com erro: [Erro ao cadastrar proposta no item do participante da sessão de julgamento. [$excecao]]";
    suspender("Erro ao cadastrar proposta no item do participante da sessão de julgamento. [$excecao]");      
  }
}

/********************************************************************************************************************************
FLUXO DE EXECUÇÃO
********************************************************************************************************************************/
imprimir "Iniciando execução com parâmetros: [p_tipoExecucao: $p_tipoExecucao, p_entidade: $p_entidade, p_exercicio: $p_exercicio, p_processo: $p_processo, p_arquivoExp: $p_arquivoExp]"

se(p_tipoExecucao == "EXPORTAR"){
  se(HABILITAR_PRE_VALIDACOES && getIdProcesso() == ""){
    imprimir "Execução finalizada com erro: [Não foi encontrato licitação para os parâmetros informados. Verifique os parâmetros inseridos e execute o script novamente.]";
    suspender("Não foi encontrato o processo para os parâmetros informados.");  
  } 
  gerarArquivoImp();
}

se(p_tipoExecucao == "IMPORTAR"){
  se(HABILITAR_PRE_VALIDACOES && !p_arquivoExp){
    imprimir "Execução finalizada com erro: [É obrigatório inserir o arquivo .EXP quando o tipo de execução for 'Importar']";
    suspender("É obrigatório inserir o arquivo .EXP quando o tipo de execução for 'Importar'");  
  }
  se(HABILITAR_PRE_VALIDACOES && getIdProcesso() == ""){
    imprimir "Execução finalizada com erro: [Não foi encontrato a licitação para os parâmetros informados. Verifique os parâmetros inseridos e execute o script novamente.]";
    suspender("Não foi encontrato o processo para os parâmetros informados.");  
  }  
  se(HABILITAR_PRE_VALIDACOES && getIdSessao() == ""){
    imprimir "Execução finalizada com erro: [O processo informado não possui sessão de julgamento cadastrada. Cadastre uma sessão de julgamente no processo $p_processo/$p_exercicio e execute o script novamente.]";
    suspender("O processo informado não possui sessão de julgamento cadastrada.");  
  }  
  importarArquivoExp();  
  se(CONFIGURAR_ITENS_PENDENTES){
    incluirPropostasPendentes();
  } 
}

/********************************************************************************************************************************
FINALIZA O SCRIPT
********************************************************************************************************************************/
imprimir "---";
imprimir "--- Script finalizado com sucesso.";
imprimir "Fornecedores cadastrados: $totalFornec";
imprimir "Participantes cadastrados: $totalParticip";
imprimir "Propostas cadastradas: $totalPropostas";
imprimir "Propostas pendentes cadastradas: $totalPropPend";
imprimir "Erros na execução: $totalErros";/*
*	Esse script tem como finalidade realizar a interação com sistemas de pregão eletrônico dos seguintes sistemas 
*  - BNC/BLL
*  - ComprasBR
*  - BBMNET
*
*	Parâmetros de emissão:
*
*  > p_tipoExecucao [Importar|Exportar]: Quando selecionado "Importar", o script receberá o arquivo '.exp' gerado pelo sistema
*		do pregão eletrônico, e irá atualizar as propostas no processo adminsitrativo conforme lances realizados no pregão.
*		Quandro selecionado "Exportar", o script irá gerar o arquivo '.imp' que deverá ser importado no sistema do pregão eletrônico
*		contendo a configuração de itens e lotes previstos no processo; - ESTE PARAMETRO ESTA FIXO PARA IMPORTAÇÃO DE ARQUIVOS.
*
*	> p_entidade: Seleciona a entidade qual está criado a licitação no sistema Betha;
*
*  > p_exercicio: Insere o exercício da licitação  no sistema Betha;
*
*	> p_processo:  Insere o número do licitação  no sistema Betha;
*
*	> p_confItens: Permite selecionar o formato que os itens/lotes estão configurados no sistema do pregão eletrônico. Essa opção
*		é importante para cenários onde a configuração do pregão eletrônico foi gerado diretamente no sistema terceiro, e não 
*		através do arquivo '.imp' gerado pelo script;
*
*	> p_arquivoExp: Anexa o arquivo '.exp' gerado pelo pregão eletrônico que será consumido pela rotina;
*
*/

/********************************************************************************************************************************
PARÂMETROS E VARIÁVEIS
********************************************************************************************************************************/
HABILITAR_PRE_VALIDACOES 	= true; 	// [true|false]
CONFIGURAR_ITENS_PENDENTES 	= true; 	// [true|false]
MAXIMO_TENTATIVAS_AJUSTE	= 10;		// Quantidade máxima de tentativas de ajuste de propostas pendentes

p_tipoExecucao	= parametros.p_tipoExecucao.selecionado.valor;
p_entidade 		= parametros.p_entidade.selecionado.valor;
p_exercicio 	= parametros.p_exercicio.valor;
p_processo 		= parametros.p_processo.valor;
p_arquivoExp 	= parametros.p_arquivoExp?.valor?:nulo;
p_confItens		= parametros.p_confItens.selecionado.valor;

delimitador 	= "|";
quebraLinha 	= "\r";
loteAnterior 	= -1;
totalErros		= 0;
totalPropostas  = 0;
totalFornec		= 0;
totalParticip	= 0;
totalPropPend	= 0;

/********************************************************************************************************************************
FUNÇÕES AUXILIARES
********************************************************************************************************************************/
removerCaracteresEspeciais = { t ->
  tentar {
    r = t
    .expressao(~/[à|á|ã]/).substituirPor("a")
    .expressao(~/[Á|Ã|À]/).substituirPor("A")
    .expressao(~/[é|ê]/).substituirPor("e")
    .expressao(~/[É|Ê]/).substituirPor("E")
    .expressao(~/[í]/).substituirPor("i")  
    .expressao(~/[Í]/).substituirPor("I")  
    .expressao(~/[õ|ó|ô]/).substituirPor("o")  
    .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
    .expressao(~/[ü|ú]/).substituirPor("u")
    .expressao(~/[Ú|Ü]/).substituirPor("U")
    .expressao(~/[ç]/).substituirPor("c")
    .expressao(~/[Ç]/).substituirPor("C")
    .expressao(~/[\–]/).substituirPor("-");   
  } tratar {
    totalErros++;
    imprimir "Falha ao executar função 'removerCaracteresEspeciais'. [$excecao]";
    r = t;
  }
  retornar r;    
}

inserirLinhaArquivo = { d ->
  tentar {
    linha = "";
    percorrer(d){ i ->
      linha += (removerCaracteresEspeciais(i.toString()) + delimitador); 
    }
    linha = linha + quebraLinha;
    //imprimir "linha: $linha"
    arquivoImp.escrever(linha);
    arquivoImp.novaLinha();
  } tratar {
    totalErros++;
    imprimir "Falha ao executar função 'inserirLinhaArquivo'. [$excecao]";    
  }
}

retornaIndiceExp = { t, v ->
  r = -1;
  se(t.toString() == "1"){
    switch(v){
      case 'TIPO_REGISTRO': r = 0; break;
      case 'NUMERO_EDITAL': r = 1; break;
      case 'ANO_EDITAL': r = 2; break;
      case 'TIPO_DOCUMENTO': r = 3; break;
      case 'DOCUMENTO': r = 4; break;
      case 'RAZAO_SOCIAL': r = 5; break;
      case 'RUA': r = 6; break;
      case 'NUMERO': r = 7; break;
      case 'BAIRRO': r = 8; break;
      case 'COMPLEMENTO': r = 9; break;
      case 'CIDADE': r = 10; break;
      case 'ESTADO': r = 11; break;
      case 'CEP': r = 12; break;
      case 'CONTATO': r = 13; break;
      case 'TELEFONE': r = 14; break;
      case 'CELULAR': r = 15; break;
      case 'EMAIL': r = 16; break;
      case 'MICRO_EMPRESA': r = 17; break;
    }
  } senao {
    switch(v){
      case 'TIPO_REGISTRO': r = 0; break;
      case 'NUMERO_EDITAL': r = 1; break;
      case 'ANO_EDITAL': r = 2; break;
      case 'NUMERO_LOTE': r = 3; break;
      case 'NUMERO_ITEM': r = 4; break;
      case 'TIPO_DOCUMENTO': r = 5; break;
      case 'DOCUMENTO': r = 6; break;
      case 'PRECO': r = 7; break;
      case 'MARCA': r = 8; break;
      case 'VENCEDOR': r = 9; break;
      case 'SITUACAO_LIC': r = 10; break;
    }    
  }
  retornar r;
}

getIdFornecedor = { in_cpfCnpj ->
  id_fornecedor = "";    
  tentar {
    critBusca = "pessoa.cpfCnpj = '$in_cpfCnpj'";
    id_fornecedor = Dados.compras.v1
    .pessoas.fornecedores
    .busca(criterio: critBusca, primeiro: true)
    .id?:"";
  } tratar {
    totalErros++;
    imprimir "Falha ao buscar o fornecedor para o cpfCnpj $in_cpfCnpj. [$excecao]";  
  }  
  retornar id_fornecedor;
}

getLicitacao = {
  numLicitacao = "";
  
  fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
  camposBusca = " formaContratacao(anoSequencial,numeroSequencial)";
  critProcesso = "formaContratacao.modalidade.sigla = 'PE' and formaContratacao.numeroSequencial = $p_processo and parametroExercicio.exercicio = $p_exercicio and entidade.id = $p_entidade";
  dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: critProcesso,campos: camposBusca);
  
  percorrer (dadosProcessosAdministrativos) { itemProcessosAdministrativos ->
    numLicitacao = itemProcessosAdministrativos.formaContratacao.numeroSequencial + "/" + itemProcessosAdministrativos.formaContratacao.anoSequencial;
  }
  
  retornar numLicitacao;    
}

getIdProcesso = {
  idProcesso = "";
  tentar {
    critProcesso = "formaContratacao.modalidade.sigla = 'PE' and formaContratacao.numeroSequencial = $p_processo and parametroExercicio.exercicio = $p_exercicio and entidade.id = $p_entidade";
    idProcesso = Dados.compras.v1
    .processosAdministrativos
    .busca(criterio: critProcesso, primeiro: true)
    .id?:"";        
  } tratar {
    totalErros++;
    imprimir "Falha ao executar função 'getIdProcesso'. [$excecao]";
  }
  retornar idProcesso;
}

getIdParticipante = { in_cpfCnj ->
  idParticipante = "";
  tentar {    
    idParticipante = Dados.compras.v1
    .processosAdministrativos.participantes
    .busca(criterio: "fornecedor.pessoa.cpfCnpj = '$in_cpfCnj' and entidade.id = $p_entidade and processoAdministrativo.id = ${getIdProcesso()}", primeiro: true)
    .id?:"";
  } tratar {
    totalErros++;
    imprimir "Falha ao executar função 'idParticipante'. [$excecao]"; 
  } 
  retornar idParticipante;
}

getIdSessao = {
  idSessao = "";
  tentar {
    idSessao = Dados.compras.v1
    .processosAdministrativos.sessoesJulgamento
    .busca(criterio: "processoAdministrativo.id = ${getIdProcesso()}", primeiro: true)
    .id?:"";
  } tratar {
    totalErros++;
    imprimir "Falha ao executar função 'getIdSessao'. [$excecao]";
  } 
  retornar idSessao;
}

verificaExistenciaPropostaPendente = {
  r = false;
  tentar {
    r = (Dados.compras.v1
         .processosAdministrativos.participantes.itens
         .busca(criterio: "processoAdministrativo.id = ${getIdProcesso()} and participanteClassificacao.situacao = 'NAO_ANALISADO'",
                primeiro: true)).size() > 0;    
  } tratar {
    totalErros++;
    imprimir "Falha ao executar função 'verificaExistenciaPropostaPendente'. [$excecao]";
  }
  retornar r;
}


gerarArquivoImp = {
  tentar {    
    nomeArquivo = "PREGAO_ELETRONICO_BBL_LICITACAO_${p_processo}_${p_exercicio}.imp";
    arquivoImp = Arquivo.novo(nomeArquivo, 'txt', [encoding: 'UTF-8']);
    
    critBusca = " configuracao.processoAdministrativo.id = ${getIdProcesso()}";
    camposBusca = "loteItem(id(processoAdministrativoLote(descricao))), configuracao(processoAdministrativo(formaContratacao(numeroSequencial, anoSequencial, registroPreco, modalidade(modalidadeLegal)), numeroProcesso)), entidade(id, nome), loteItem(id(processoAdministrativoLote(numeroLote, descricao))), configuracao(processoAdministrativo(localEntrega(descricao), prazoEntrega(descricao))), numero, material(unidadeMedida(nome), descricao),materialEspecificacao.descricao, quantidade, total"
    ordenacaoBusca = "loteItem.id.processoAdministrativoLote.numeroLote, numero asc";
    
    dadosItens = Dados.compras.v1
    .processosAdministrativos.itens
    .busca(criterio: critBusca, campos: camposBusca, ordenacao: ordenacaoBusca);
    
    percorrer (dadosItens) { item, indice ->
      numeroLote = item.loteItem.id.processoAdministrativoLote.numeroLote > 0 ? item.loteItem.id.processoAdministrativoLote.numeroLote : item.numero;
      nomeLote = item.loteItem?.id?.processoAdministrativoLote?.descricao?:"$item.numero - ${item.material.descricao.esquerda(200)}";
      
      se(indice == 0){
        inserirLinhaArquivo([
          /* Tipo de registro */ "1",
          /* Número edital    */ item.configuracao.processoAdministrativo.formaContratacao.numeroSequencial,
          /* Exercício edital */ item.configuracao.processoAdministrativo.formaContratacao.anoSequencial,
          /* Número processo  */ item.configuracao.processoAdministrativo.numeroProcesso,
          /* Entidade         */ item.entidade.nome,
          /* Eh Reg. Preço    */ item.configuracao.processoAdministrativo.formaContratacao.registroPreco?1:0,
          /* Meses            */ item.configuracao.processoAdministrativo.formaContratacao.registroPreco?12:0
        ]);
      }    
      se(indice == 0 || loteAnterior != numeroLote){
        inserirLinhaArquivo([
          /* Tipo de registro */ "2",
          /* Número edital    */ item.configuracao.processoAdministrativo.formaContratacao.numeroSequencial,
          /* Exercício edital */ item.configuracao.processoAdministrativo.formaContratacao.anoSequencial,
          /* Número Lote      */ numeroLote,
          /* Descricao        */ (nomeLote != "" ? nomeLote : "LOTE $numeroLote").esquerda(255),
          /* Local de Entrega */ item.configuracao.processoAdministrativo.localEntrega.descricao.esquerda(500),
          /* Prazo de Entrega */ item.configuracao.processoAdministrativo.prazoEntrega.descricao.esquerda(255),
          /* Garantia         */ "GARANTIA CONFORME EDITAL"  
        ]); 
        loteAnterior = numeroLote;          
      }      
      inserirLinhaArquivo([
        /* Tipo de registro */ "3",
        /* Número edital    */ item.configuracao.processoAdministrativo.formaContratacao.numeroSequencial,
        /* Exercício edital */ item.configuracao.processoAdministrativo.formaContratacao.anoSequencial,
        /* Número Lote      */ numeroLote,
        /* Número Item      */ item.numero,
        /* Un. Medida       */ item.material.unidadeMedida.nome.esquerda(50),
        /* Quantidade       */ Numeros.arredonda(item.quantidade, 4),
        /* Valor Referencia */ Numeros.arredonda(item.total/item.quantidade, 4),
        /* Desc. Material   */ item.material.descricao+item.materialEspecificacao.descricao
      ]);      
    }
    Resultado.arquivo(arquivoImp);
    imprimir "Gerado arquivo '$nomeArquivo' e anexado no resultado da execução."
  } tratar {
    totalErros++;
    imprimir "Falha ao realizar geração do arquivo imp. [$excecao]";  
  }
}

/********************************************************************************************************************************
ROTINA CONSUMIR .EXP
********************************************************************************************************************************/
importarArquivoExp = {
  contadorLinha = 0;
  dadosArquivo = Arquivo.ler(p_arquivoExp, "txt", [encoding: 'iso-8859-1']);
  idProcessoAdministrativo = getIdProcesso();
  imprimir "Iniciando leitura de arquivo .exp:";
  
  percorrer(enquanto: {dadosArquivo.contemProximaLinha()}){    
    camposArquivo = dadosArquivo.lerLinha().dividir(~/\$delimitador/);
    imprimir "---"
    imprimir "--- Linha ${++contadorLinha} | $camposArquivo";
    se(camposArquivo == []){
      imprimir "Linha desconsiderada devido a conteúdo inválido."
      continuar();  
    }
    
    se(camposArquivo[0] == "1"){
      
      processoArquivo = "${camposArquivo[retornaIndiceExp(1, 'NUMERO_EDITAL')]}/${camposArquivo[retornaIndiceExp(1, 'ANO_EDITAL')]}";
      processoParametro = "$p_processo/$p_exercicio";  
      licitacaoSistema = getLicitacao();
      imprimir 'processoArquivo -> '+ processoArquivo;
      imprimir 'licitacaoSistema -> '+ licitacaoSistema;
      imprimir 'NUMERO_EDITAL -> ' + camposArquivo[retornaIndiceExp(1, 'NUMERO_EDITAL')];
      imprimir 'ANO_EDITAL -> '+ camposArquivo[retornaIndiceExp(1, 'ANO_EDITAL')];
      
      
      // Verifica cadastro de fornecedor
      cpfCnpjFornecedor = camposArquivo[retornaIndiceExp(1, 'DOCUMENTO')]; 
      imprimir "Buscando fornecedor de CPF/CNPJ $cpfCnpjFornecedor";
      idFornecedor = getIdFornecedor(cpfCnpjFornecedor);
      se(idFornecedor == ""){
        imprimir "Fornecedor não encontrado no sistema.";
        dadosFornecedor = [
          pessoa: [
            cpfCnpj: camposArquivo[retornaIndiceExp(1, 'DOCUMENTO')],
            nome: camposArquivo[retornaIndiceExp(1, 'RAZAO_SOCIAL')]
          ],
          situacao: "A",
          ativo: true,
          dtInclusao: Datas.hoje().formatar('yyyy-MM-dd'),
          emUso: false,
          optanteSimples: false,
          orgaoRegistroEmpresa: "JUNTA_COMERCIAL",
          porteEmpresa: "NAO_CLASSIFICADA",
          socios:[]
        ];
        imprimir "Realizando cadastro de fornecedor com os dados [$dadosFornecedor]";
        tentar {
          Dados.compras.v1.pessoas.fornecedores.cria(conteudo: dadosFornecedor);
          totalFornec++;
          imprimir "Fornecedor cadastrado com sucesso.";
        } tratar {
          totalErros++;
          suspender("Falha ao cadastrar fornecedor com os dados ${dadosFornecedor}. [$excecao]");
        }        
      } senao {
        imprimir "Fornecedor encontrado com o id $idFornecedor, não é necessário cadastro."; 
      }
      
      // Insere participante no processo
      idFornecedor = getIdFornecedor(cpfCnpjFornecedor);
      imprimir "Verificando se o fornecedor de id $idFornecedor ($cpfCnpjFornecedor) está cadastrado como participante no processo."
      tentar {     
        idParticipante = getIdParticipante(cpfCnpjFornecedor);
        se(idParticipante == "") {
          imprimir "Participante não encontrado, iniciando cadastro do participante do processo.";
          dadosParticipante = [
            processoAdministrativo:[
              entidade: [id: p_entidade],
              id: idProcessoAdministrativo
            ],
            fornecedor: [id: idFornecedor],
            tipoParticipacao: "INDIVIDUAL",
            dhCredenciamento: Datas.hoje().formatar('yyyy-MM-dd hh:mm:dd'),
            representanteLegal: false,
            declaracaoMPE: false,
            situacaoDocumentacao: "NAO_ANALISADO",
            renunciouRecurso: true,
            observacao: "Importação automática pregão eletrônico."
          ];
          imprimir "Realizando cadastro de participante com os dados $dadosParticipante";
          Dados.compras.v1.processosAdministrativos.participantes.cria(conteudo: dadosParticipante);
          totalParticip++;
          imprimir "Participante cadastrado com sucesso.";    
        } senao {
          imprimir "Participante encontrado com o id $idParticipante, não é necessário o cadastro";  
        }
      } tratar {
        totalErros++;
        imprimir "Execução finalizada com erro: [Erro ao cadastrar participante na sessão de julgamento. [$excecao]]";
        suspender("Erro ao cadastrar participante na sessão de julgamento. [$excecao]");
      }         
    }
    
    // Atualiza a proposta do participante
    se(camposArquivo[0] == "2"){      
      // Atualiza proposta do participante
      tentar {
        idFornecedor = getIdFornecedor(camposArquivo[retornaIndiceExp(2, 'DOCUMENTO')])
        // No pregão eletrônico, foi configurado apenas um lote com diversos itens.
        se(p_confItens.equals("1")){
          critProposta = "participante.fornecedor.id = $idFornecedor and processoAdministrativo.id = $idProcessoAdministrativo and item.numero = ${camposArquivo[retornaIndiceExp(2, 'NUMERO_ITEM')]}";
        }
        // No pregão eletrônico, foi configurado diversos lotes com um item cada.
        se(p_confItens.equals("2")){
          critProposta = "participante.fornecedor.id = $idFornecedor and processoAdministrativo.id = $idProcessoAdministrativo and item.numero = ${camposArquivo[retornaIndiceExp(2, 'NUMERO_LOTE')]}";
        }
        // No pregão eltrônico, foi configurado diversos lotes com diversos itens cada.
        se(p_confItens.equals("3")){
          //critProposta = "participante.fornecedor.id = $idFornecedor and processoAdministrativo.id = $idProcessoAdministrativo and participanteClassificacao.lote.numeroLote = ${camposArquivo[retornaIndiceExp(2, 'NUMERO_LOTE')]} and item.numero = ${camposArquivo[retornaIndiceExp(2, 'NUMERO_ITEM')]}";
          critProposta = "participante.fornecedor.id = $idFornecedor and processoAdministrativo.id = $idProcessoAdministrativo and item.numero = ${camposArquivo[retornaIndiceExp(2, 'NUMERO_ITEM')]}";
        }  
        camposProposta = "id, processoAdministrativo.id, participante.id, item.id, quantidade, valorTotal, participanteClassificacao.id, participanteClassificacao.participante.id, participanteClassificacao.classificacao, participanteClassificacao.situacao, item.numero, item.loteItem.id.processoAdministrativoLote.id";
        dadosProposta = Dados.compras.v1
        .processosAdministrativos.participantes.itens
        .busca(criterio: critProposta, campos: camposProposta, primeiro: true);
        dadosPropostaAtt = [
          id: dadosProposta.id,
          processoAdministrativo: [id: dadosProposta.processoAdministrativo.id],
          participante: [id: dadosProposta.participante.id],
          item: [id: dadosProposta.item.id],
          quantidade: dadosProposta.quantidade,
          valorUnitarioPercentual: (Numeros.numero(camposArquivo[retornaIndiceExp(2, 'PRECO')].expressao(~/[,]/).substituirPor(".")) / dadosProposta.quantidade),
          valorTotal: Numeros.numero(camposArquivo[retornaIndiceExp(2, 'PRECO')].expressao(~/[,]/).substituirPor(".")),
          //marca: camposArquivo[retornaIndiceExp(2, 'MARCA')],
          marca: (camposArquivo[retornaIndiceExp(2, 'MARCA')]).esquerda(20),
          classificacao: [
            id: dadosProposta.participanteClassificacao.id,
            processoAdministrativo: [id: dadosProposta.processoAdministrativo.id],
            participante: [id: dadosProposta.participante.id],
            itemPropostaParticipante: [id: dadosProposta.id],
            colocacao: (camposArquivo[retornaIndiceExp(2, 'SITUACAO_LIC')] == "D" ? "0" : (camposArquivo[retornaIndiceExp(2, 'VENCEDOR')] == "1" ? "1" : "2")),
          ],
         situacao: (camposArquivo[retornaIndiceExp(2, 'SITUACAO_LIC')] == "D" ? "DESCLASSIFICADO" : (camposArquivo[retornaIndiceExp(2, 'VENCEDOR')] == "1" ? "VENCEU" : "PERDEU")) 
        ];          
        imprimir "Atualizando proposta do participante com os dados $dadosPropostaAtt";
        Dados.compras.v1.processosAdministrativos.participantes.itens.atualizarProposta(parametros: [idProposta: dadosPropostaAtt.id], conteudo: dadosPropostaAtt);
        totalPropostas++;
      } tratar {
        totalErros++;
        imprimir "Execução finalizada com erro: [Erro ao cadastrar proposta no item do participante da sessão de julgamento. [$excecao]]";
        suspender("Erro ao cadastrar proposta no item do participante da sessão de julgamento. [$excecao]");        
      }   
    }    
  }
  imprimir "Leitura de arquivo .exp finalizada.";  
}

/*
O arquivo de retorno do pregão eletrônico não contém registros para itens não cotados pelos participantes, fazendo
com que fiquem no status 'Não analisado' no sistema da Betha, o que impede a homologação do processo. A rotina 
abaixo faz a busca dos itens no status 'Não analisado' e altera para 'Não cotou', permitindo assim encerrar o processo.
OBS: Muitas vezes a atualização não é realizada com sucesso porém a fonte não retorna erro, então foi adicionado o loop
verificando a existência de propostas pendentes após a execução da rotina, e caso ainda houver, ele executa a rotina 
novamente até finalizar de configurar todas as pendências;
*/

incluirPropostasPendentes = {
  idProcessoAdministrativo = getIdProcesso();
  imprimir "---";
  imprimir "--- Iniciando configuração de propostas pendentes do status 'Não analisado' para 'Não cotou'.";
  tentar {    
    existePropPendente = verificaExistenciaPropostaPendente()
    contadorInteracao = 1;
    critProposta = "processoAdministrativo.id = $idProcessoAdministrativo and participanteClassificacao.situacao = 'NAO_ANALISADO'";
    camposProposta = "id, item.numero, participante.fornecedor.pessoa.nome, participanteClassificacao.classificacao, valorUnitarioPercentual, marca, processoAdministrativo.id, participante.id, item.id, quantidade, valorTotal, participanteClassificacao.id, participanteClassificacao.participante.id, participanteClassificacao.classificacao, participanteClassificacao.situacao, item.numero, item.loteItem.id.processoAdministrativoLote.id";           
    percorrer(enquanto: { existePropPendente && contadorInteracao <= MAXIMO_TENTATIVAS_AJUSTE}){
      imprimir "Ajuste de propostas pendentes, iteração $contadorInteracao";
      dadosProposta = Dados.compras.v1
      .processosAdministrativos.participantes.itens
      .busca(ordenacao: "participante.id, item.numero asc", criterio: critProposta, campos: camposProposta);    
      percorrer(dadosProposta){ dadosProposta ->
        objDadosProposta = [
          id: dadosProposta.id,
          processoAdministrativo: [id: dadosProposta.processoAdministrativo.id],
          participante: [id: dadosProposta.participante.id],
          item: [id: dadosProposta.item.id],
          quantidade: dadosProposta.quantidade,
          valorUnitarioPercentual: dadosProposta.valorUnitarioPercentual,
          valorTotal: dadosProposta.valorTotal,
          marca: dadosProposta.marca,
          classificacao: [
            id: dadosProposta.participanteClassificacao.id,
            processoAdministrativo: [id: dadosProposta.processoAdministrativo.id],
            participante: [id: dadosProposta.participante.id],
            itemPropostaParticipante: [id: dadosProposta.id],
            colocacao: 0
            // colocacao: dadosProposta.participanteClassificacao.classificacao,
          ],
          situacao: 'NAO_COTOU'
        ];    
        Dados.compras.v1.processosAdministrativos.participantes.itens.atualizarProposta(parametros: [idProposta: dadosProposta.id], conteudo: objDadosProposta);
        totalPropPend++;  
      }  
      existePropPendente = verificaExistenciaPropostaPendente()
      contadorInteracao++;
    }      
    imprimir "Configuração de propostas pendentes finalizada.";
  } tratar {
    totalErros++;
    imprimir "Execução finalizada com erro: [Erro ao cadastrar proposta no item do participante da sessão de julgamento. [$excecao]]";
    suspender("Erro ao cadastrar proposta no item do participante da sessão de julgamento. [$excecao]");      
  }
}

/********************************************************************************************************************************
FLUXO DE EXECUÇÃO
********************************************************************************************************************************/
imprimir "Iniciando execução com parâmetros: [p_tipoExecucao: $p_tipoExecucao, p_entidade: $p_entidade, p_exercicio: $p_exercicio, p_processo: $p_processo, p_arquivoExp: $p_arquivoExp]"

se(p_tipoExecucao == "EXPORTAR"){
  se(HABILITAR_PRE_VALIDACOES && getIdProcesso() == ""){
    imprimir "Execução finalizada com erro: [Não foi encontrato licitação para os parâmetros informados. Verifique os parâmetros inseridos e execute o script novamente.]";
    suspender("Não foi encontrato o processo para os parâmetros informados.");  
  } 
  gerarArquivoImp();
}

se(p_tipoExecucao == "IMPORTAR"){
  se(HABILITAR_PRE_VALIDACOES && !p_arquivoExp){
    imprimir "Execução finalizada com erro: [É obrigatório inserir o arquivo .EXP quando o tipo de execução for 'Importar']";
    suspender("É obrigatório inserir o arquivo .EXP quando o tipo de execução for 'Importar'");  
  }
  se(HABILITAR_PRE_VALIDACOES && getIdProcesso() == ""){
    imprimir "Execução finalizada com erro: [Não foi encontrato a licitação para os parâmetros informados. Verifique os parâmetros inseridos e execute o script novamente.]";
    suspender("Não foi encontrato o processo para os parâmetros informados.");  
  }  
  se(HABILITAR_PRE_VALIDACOES && getIdSessao() == ""){
    imprimir "Execução finalizada com erro: [O processo informado não possui sessão de julgamento cadastrada. Cadastre uma sessão de julgamente no processo $p_processo/$p_exercicio e execute o script novamente.]";
    suspender("O processo informado não possui sessão de julgamento cadastrada.");  
  }  
  importarArquivoExp();  
  se(CONFIGURAR_ITENS_PENDENTES){
    incluirPropostasPendentes();
  } 
}

/********************************************************************************************************************************
FINALIZA O SCRIPT
********************************************************************************************************************************/
imprimir "---";
imprimir "--- Script finalizado com sucesso.";
imprimir "Fornecedores cadastrados: $totalFornec";
imprimir "Participantes cadastrados: $totalParticip";
imprimir "Propostas cadastradas: $totalPropostas";
imprimir "Propostas pendentes cadastradas: $totalPropPend";
imprimir "Erros na execução: $totalErros";