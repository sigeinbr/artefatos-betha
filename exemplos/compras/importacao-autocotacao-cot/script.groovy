/*************************************************************************************
  Busca o arquivo do Auto de Cotação anexado e salva os dados dentro da variável r
**************************************************************************************/

id = parametros.idArquivoAutoCotacao.valor;
camposArquivos = "id, idScript, refArquivos, participanteCotacaoPreco.id, participanteCotacaoPreco.cotacao.id, participanteProcessoAdministrativo.id, participanteProcessoAdministrativo.processoAdministrativo.id, participanteProcessoAdministrativo.processoAdministrativo.numeroProcesso, participanteCotacaoPreco(fornecedor(pessoa(cpfCnpj))), participanteProcessoAdministrativo(fornecedor(pessoa(cpfCnpj)))";

arquivos =  Dados.compras.v1.arquivosAutoCotacao.busca(criterio:"id = " + id, campos: camposArquivos, ordenacao: "id desc");

percorrer(arquivos) {
	r = Http.servico('https://api.compras.betha.cloud/compras/support/downloads/'+ item.refArquivos).cabecalho("Content-Type","text/html;charset=UTF-8").GET().conteudo();

	// Verifica se o campo idCotacao está nulo para deduzir se a cotação vem do ProcAdm ou não
  se (item.participanteCotacaoPreco.id != 0) {
  	participanteId = item.participanteCotacaoPreco.id;
  	processoId = item.participanteCotacaoPreco.cotacao.id;
    cpfCnpjParticipante = item.participanteCotacaoPreco.fornecedor.pessoa.cpfCnpj;
    
  } senao {
  	participanteId = item.participanteProcessoAdministrativo.id;
  	processoId = item.participanteProcessoAdministrativo.processoAdministrativo.id;
    cpfCnpjParticipante = item.participanteProcessoAdministrativo.fornecedor.pessoa.cpfCnpj;  
  }
}

/*************************************************************************************
  Separa os dados do arquivo dentro de um lista simples e faz os devidos tratamentos
**************************************************************************************/

// Formata a variável r para simplificar a lógica de separação dos dados
//r = Caracteres.substituir(r,"10|","|10|");
r = Caracteres.substituir(r,"\n20|","\n|20|");
r = Caracteres.substituir(r,"\n90|","\n|90|");

// Descobre a posição de cada separador do arquivo .COT e organiza uma lista
listaIndicesItens = [];
qtdSeparadores = 0;
listaIndicesItens << 0;

percorrer(0..r.tamanho()) {
  se (Caracteres.subTexto(r,indice,1) == "|") {
    listaIndicesItens << indice;
    qtdSeparadores++;
  } 
}

// Filtra o conteúdo entre os separadores e organiza uma nova lista
listaItens = [];

percorrer(0..qtdSeparadores-2) {
  tamanhoCampo = listaIndicesItens[indice+1] - listaIndicesItens[indice] - 1;
  listaItens << 
    Caracteres.subTexto(r, listaIndicesItens[indice]+1,tamanhoCampo);
}

tipoArquivoCot = listaItens[1];

pfpj = 21;

se(listaItens[20] == "F"){
  pfpj = 22;
}

se (tipoArquivoCot == "COLPREC"){
	cnpjAutocotacao = listaItens[pfpj]
}senao{
	cnpjAutocotacao = listaItens[34]
}

se (cnpjAutocotacao == ""){
	cnpjAutocotacao = listaItens[35]
}

se (cnpjAutocotacao == cpfCnpjParticipante) {
  	Notificacao.nova('Importando arquivo para o fornecedor CNPJ/CPF '+cpfCnpjParticipante+'.')
   			   .para(usuario.id)
    		   .enviar()
}senao{
   	imprimir 'Cnpj/CPF do Arquivo do Autocotacao: ' + cnpjAutocotacao;
	imprimir 'Cnpj/CPF do Participante: ' + cpfCnpjParticipante;
  	Notificacao.nova('ATENÇÃO: O arquivo selecionado não pertence ao participante CNPJ/CPF ' + cpfCnpjParticipante + '. CNPJ/CPF informado do arquivo: ' + cnpjAutocotacao + '.')
  			   .para(usuario.id)
    		   .enviar()
  	suspender 'ATENÇÃO: O arquivo selecionado não pertence ao participante CNPJ/CPF ' + cpfCnpjParticipante + '. CNPJ/CPF informado do arquivo: ' + cnpjAutocotacao + '.'
} 	


/***************************************************************************************
  Se a arquivo de cotação é do tipo COLPREC, cria o objeto e faz a atualização de acordo
****************************************************************************************/

se (tipoArquivoCot == "COLPREC") {
  
  qtdItens = Numeros.numero(listaItens[5]);
  cotacoes = Dados.compras.v1.cotacoes.participantes.itens;
  camposCotacao = "id.cotacaoItem.id, id.cotacaoItem.quantidadeCotada, id.cotacaoItem.cotacao.id, entidade.id, valorCotado, valorTotal, id.cotacaoItem.numeroItem";
  
  percorrer(cotacoes.busca(criterio:"id.cotacaoParticipante.id = " + participanteId, campos: camposCotacao, ordenacao: "id.cotacaoItem.numeroItem asc")) {
    // Verifica qual o índice da lista que está a linha do item sendo editado
    // [offset '10|'] + [indice * offset '20|']     
    offset = 33 + (indice * 10);
    
    // Verifica se o item da fonte e o do .cot são os mesmos, caso não, busca o correto
    // e configura o offset de acordo
    itemAtual = item.id.cotacaoItem.numeroItem;
    se ( itemAtual != Numeros.numero(listaItens[33 + (indice * 10) + 1])) {            
      percorrer([de:0,ate:qtdItens-1]) {
        se (itemAtual == Numeros.numero(listaItens[33 + (indice * 10) + 1])) {
          offset = 33 + (indice * 10);
        }       
      }
    }   

    //Configura variavel marca    
    se(Caracteres.tamanho(listaItens[offset + 6]) > 20) {
     	varMarca = Caracteres.esquerda(listaItens[offset + 6], 20);
    } senao {
      varMarca = listaItens[offset + 6];
    }
    
    dadosCotacao = [
      id: item.id.cotacaoParticipante.id,
      participante: item.id.cotacaoParticipante,
      cotacaoItem:[
        id: item.id.cotacaoItem.id,
        qtdCotada: item.id.cotacaoItem.quantidadeCotada
      ],
      entidade: item.entidade,
      marca:[
        descricao: varMarca
      ],
      agrupadorItem : false,
      vlCotado: Numeros.numero(Caracteres.substituir(listaItens[offset + 7],",",".")),
      vlTotal: (Numeros.trunca(item.id.cotacaoItem.quantidadeCotada * Numeros.numero(Caracteres.substituir(listaItens[offset + 7],",",".")),4)),
    ];
    
    imprimir (dadosCotacao);   
    cotacoes.atualizarCotacao(parametros: [idCotacao: item.id.cotacaoItem.cotacao.id], conteudo: dadosCotacao);
    
  }
  mensagemDeTermino = Notificacao.nova('A importação do arquivo da COTAÇÃO do fornecedor CNPJ/CPF '+cpfCnpjParticipante+ ' foi finalizada com sucesso!')
  mensagemDeTermino.para(usuario.id).enviar()
}

/***************************************************************************************
  Se a arquivo de cotação é do tipo PROCOMP, cria o objeto e faz a atualização de acordo
/***************************************************************************************/

se (tipoArquivoCot == "PROCOMP") {
    
  qtdItens = Numeros.numero(listaItens[9]);
  propostas = Dados.compras.v1.processosAdministrativos.participantes.itens;
  criteriosProcAdm = "participante.id = " + participanteId + " and processoAdministrativo.id = " + processoId;
  camposProcAdm = "id, processoAdministrativo.id, participante.id, item.id, quantidade, valorTotal, participanteClassificacao.id, participanteClassificacao.participante.id, participanteClassificacao.classificacao, participanteClassificacao.situacao, item.numero";
  ordenacaoProcAdm = "item.numero asc";
  
  percorrer(propostas.busca(criterio: criteriosProcAdm, campos: camposProcAdm)) {
    // Verifica qual o índice da lista que está a linha do item sendo editado
    // [offset '10|'] + [indice * offset '20|']
    
    offset = 49 + (indice * 16);     
    
    // Verifica se o item da fonte e o do .cot são os mesmos, caso não, busca o correto
    // e configura o offset de acordo
    itemAtual = item.item.numero;                                       
    se ( itemAtual != Numeros.numero(listaItens[49 + (indice * 16) + 1])) {            
      percorrer([de:0,ate:qtdItens-1]) {
        se (itemAtual == Numeros.numero(listaItens[49 + (indice * 16) + 1])) {
          offset = 49 + (indice * 16);
        }       
      }
    }
    
    //Configura variavel marca    
    se(Caracteres.tamanho(listaItens[offset + 6]) > 20) {
     	varMarca = Caracteres.esquerda(listaItens[offset + 6],20);
    } senao {
      varMarca = listaItens[offset + 6];
    }
    
    situacao = item?.participanteClassificacao?.situacao;
    se (!situacao) {
    	situacao = "NAO_ANALISADO";
    }
    
    // Monsta o objeto para atualização
    dadosProposta = [
          id: item.id,
          processoAdministrativo: [
              id: item.processoAdministrativo.id
          ],
          participante: [
              id: item.participante.id
          ],
          item: [
              id: item.item.id
          ],
          quantidade: item.quantidade,
          valorUnitarioPercentual: Numeros.numero(Caracteres.substituir(listaItens[offset + 7],",",".")),
          valorTotal: Numeros.trunca(item.quantidade * Numeros.numero(Caracteres.substituir(listaItens[offset + 7],",",".")),4),
          marca: varMarca,
          classificacao: [
              id: item.participanteClassificacao.id,
              processoAdministrativo: [
                  id: item.processoAdministrativo.id
              ],
              participante: [
                  id: item.participante.id
              ],
              itemPropostaParticipante: [
                  id: item.id
              ],
              colocacao: item.participanteClassificacao.classificacao,
              situacao: situacao
          ]
      ];
  
      imprimir(dadosProposta);
      propostas.atualizarProposta(parametros: [idProposta: item.id], conteudo: dadosProposta);
  }
  mensagemDeTermino = Notificacao.nova('A importação do arquivo da PROPOSTA do fornecedor CNPJ/CPF '+cpfCnpjParticipante+' foi finalizada com sucesso!')
  mensagemDeTermino.para(usuario.id).enviar()
}
