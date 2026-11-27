contForn = 0
contNfe = 0
contForCad = 0
cpfCnpjNota =""
fornCadastrar = "";
fornCadastrarAux = "";
p_data = parametros.dataBase.valor
pNroDias = parametros.dias.valor
hoje = Datas.hoje()
comprContratos = Dados.contratos.v1.comprovantes

//carrega a data do dia anterior a informada, para garantir que notas processadas ao final do dia anterior também sejam inseridas.
ano = Datas.ano(p_data)
mes = Datas.mes(p_data)
dia = Datas.dia(p_data)

dataBase = Datas.data(ano, mes, dia - pNroDias )
imprimir "--------------------------------------------------------------------------------";
imprimir "Data do parâmetro: " + p_data.format("dd/MM/yyyy")
imprimir "Menos $pNroDias dia(s): " + dataBase.format("yyyy-MM-dd")
imprimir "Hora da execução: " + hoje.hora

dataformatada = dataBase.format("yyyy-MM-dd") + "T00:00:00" 
imprimir "'$dataformatada'"

destinatarioEmail = parametros.email.valor?:"";

//Parametro de seleção de entidade
entidEnvio = parametros?.entidades?.selecionados?.valor?:null

// guardando em memoria os tokens de service layer
if(entidEnvio){
  fonte = Dados.contabilidade.v1.fonteAdicionalServiceLayerTokens;
  fonte = fonte.busca(campos: "entidadeToken, token",parametros:["exercicio":2020])
  mapToken = [:]
  percorrer(fonte){ 
    mapToken[Integer.valueOf(item.entidadeToken)] = [token : item.token]
  }
  imprimir mapToken
}

notae = Dados.monitorDfe.v1.nfe.busca(campos: "dataHoraEmissao, emitente.cpfCnpj, destinatario.cpfCnpj", criterio: "situacao = 'AUTORIZADA' and dataHoraRecebimento >= '$dataformatada'");

percorrer (notae){
  
  escopo = item.escopoDados.key //variavel que identifica se a nota já possui XML (valor "C" (Completo))
  
  // se a data de processamento da nota não for igual ou maior a data passada no parãmetro
  anoProcessamento = Numeros.numero(Caracteres.subTexto(item.dataHoraProcessamento, 0, 4))
  mesProcessamento = Numeros.numero(Caracteres.subTexto(item.dataHoraProcessamento, 5, 2))
  diaProcessamento = Numeros.numero(Caracteres.subTexto(item.dataHoraProcessamento, 8, 2))
  dataProcessamento = Datas.data(anoProcessamento,mesProcessamento, diaProcessamento)
  
  //descarta os registros que tem data de processamento menor que a informada ou a nota ainda não tem XML
  
   
  se ((dataProcessamento < dataBase) || (escopo == 'R')){
    continuar()
  }
  
  	insereForn = 1
  	
  
  	//Busca o id da entidade
  	 cnpjDestinatario = item.destinatario.cpfCnpj
   	 entidadeMonitor = Dados.contratos.v1.entidades.busca(campos: "id", criterio: "cnpj = '$cnpjDestinatario'", primeiro: true)
 
    se (entidadeMonitor == [:]){
        Notificacao.nova("Não foi encontrada a liberação do sistema Monitor DF-e para a entidade com o CNPJ: $cnpjDestinatario")
                 .para(usuario.id)
                 .enviar()
      
      	suspender("Não foi encontrada a liberação do sistema Monitor DF-e para a entidade com o CNPJ: $cnpjDestinatario")
    }

	//Busca pelo tipo de comprovante que tem na descrição as expressões "fiscal" e "eletr". Retornará o primeiro registro encontrado.
	tipoComprovante = Dados.contratos.v1.tiposComprovante.busca(campos: "id", criterio: "descricao like '%fiscal%' and descricao like '%eletr%'", primeiro: true)
	
  
  //se não encontrar o tipo de comprovante de nota fiscal eletronica irá inserir um
  se (tipoComprovante == [:]) {
    
      dadosTipoComprovante = []
      descricaoTipoCompr = 'Nota fiscal eletrônica'
    // Monsta o objeto para inserção de comprovante
    dadosComprovante = [
          entidade: [
              id: entidadeMonitor
          ],
          descricao: descricaoTipoCompr,
          tipo: "NOTA_FISCAL"
          
      ];
    
    tipoComprovante = Dados.contratos.v1.tiposComprovante.cria (conteudo: dadosComprovante)
        
    imprimir "--------------------------------------------------------------------------------";
    imprimir "Foi inserido um tipo de comprovante com o nome 'Nota fiscal eletrônica'"
    
  }
  
    //guarda o cpf ou cnpj para comparar com o próximo e não duplicar a mensagem.
    docAnt = cpfCnpjNota
    cpfCnpjNota = item.emitente.cpfCnpj;
       
	//Busca o id do fornecedor no sistema Contratos
	fornecedorId = Dados.contratos.v1.pessoas.fornecedores.busca(campos: "id", criterio: "pessoa.cpfCnpj = '$cpfCnpjNota'", primeiro: true)
    
    se (fornecedorId == [:]) {
    	se(docAnt != cpfCnpjNota) {
        contForn++
          
        razaoSocial = item.emitente.nomeRazaoSocial
        nomeFantasia = item.emitente.nomeFantasia
      	
	    imprimir "--------------------------------------------------------------------------------";
        imprimir "Não foi encontrado um Fornecedor com o CPF/CNPJ: $cpfCnpjNota."
        
        //monta informações para mandar mensagem de e-mail  
        se (Caracteres.tamanho(cpfCnpjNota) == 11) {
        	tipoDocto = '<b>CPF</b>'
        } senao {
        	tipoDocto = '<b>CNPJ</b>'
        }
        
          se (contForn == 1) {
          	fornCadastrar = tipoDocto + ': ' + cpfCnpjNota + ' <br/><b>Razão social:</b> ' +  razaoSocial + '<br/><b>Nome fantasia:</b> ' + nomeFantasia+ '.'	
          } senao {
          	fornCadastrar = '<br/><br/>' + tipoDocto + ': ' + cpfCnpjNota + ' <br/><b>Razão social:</b> ' +  razaoSocial + '<br/><b>Nome fantasia:</b> ' + nomeFantasia+ '.'
          }
          
          se (fornCadastrarAux == "") {
          	fornCadastrarAux = fornCadastrar        
          } senao {
          	fornCadastrarAux = fornCadastrarAux + fornCadastrar	
          }
          
        

        //até aqui
        insereForn = 0
        } senao {
          	continuar()
        }
    } 
  	
    
    //Busca dados de comprovantes para ver se o mesmo já existe no sistema Contratos, para que não seja feita a inserção do mesmo.
    
    tpCompr = tipoComprovante.id
	nroComprovante = item.numero
    codigoValidacao = item.chaveAcesso
    
   
    comprRepet = comprContratos.busca(campos: "id", criterio: "tipoComprovante.id = $tpCompr and numeroComprovante = '$nroComprovante' and codigoValidacao = '$codigoValidacao'", primeiro: true)
    
    se (comprRepet != [:] && comprRepet.id != null) {
      
    imprimir "--------------------------------------------------------------------------------";
    imprimir "A NF-e $nroComprovante com o Código de validação $codigoValidacao não foi inserida pois já está cadastrada."
    	continuar ()
    }
	
    idFornecedor = fornecedorId.id;
	serie = item.serie
	
    dataEmissao = Caracteres.subTexto(item.dataHoraEmissao, 0, 10);
    valorDesconto =  Numeros.trunca(Numeros.numero(item.totais.icms.valorTotalDescontos),2)
	valorBruto = Numeros.trunca(Numeros.numero(item.totais.icms.valorTotalNfe),2) + valorDesconto
	finalidade = Caracteres.esquerda(item.informacoesAdicionais.informacoesComplementaresInteresseContribuinte, 2048)
	
	//imprimir "idFornecedor: $idFornecedor | tpCompr: $tpCompr | numeroComprovante: $nroComprovante | serie: $serie | Codigo de validacao: $codigoValidacao | valorBruto: $valorBruto"
    
	dadosComprovante = []
    // Monsta o objeto para inserção de comprovante
    dadosComprovante = [
          entidade: [
              id: entidadeMonitor
          ],
          fornecedor: [
              id: idFornecedor
          ],
          tipoComprovante: [
              id: tpCompr
          ],
          numeroComprovante: nroComprovante,
          dataEmissao: dataEmissao,
      	  valorBruto: valorBruto,
      	  valorDesconto: valorDesconto,
      	  valorLiquido: valorBruto - valorDesconto,
      	  serie: serie,
      	  codigoValidacao: codigoValidacao,
          finalidade: finalidade
          
      ];
    
   
    //somente insere para notas que tenham o fornecedor cadastrada no sistema.
  
  
    se (insereForn == 1) {
          if (!entidEnvio) {
		
        contNfe++
        imprimir "--------------------------------------------------------------------------------";
        imprimir "Sequencial: $contNfe"
        imprimir(dadosComprovante);
      	comprContratos.cria(conteudo: dadosComprovante);
          }else{
             for(entid in entidEnvio){
               (mapToken[Integer.valueOf(entid)].token)
               contNfe++
        imprimir "--------------------------------------------------------------------------------";
        imprimir "Sequencial: $contNfe"
        imprimir(dadosComprovante);
      	comprContratos.cria(conteudo: dadosComprovante);
               
               
             }
          }
    }
}



se (contNfe == 0) {
  
  	imprimir "--------------------------------------------------------------------------------";
	imprimir "Não foram inseridas Notas Fiscais."
  
} senao {
  se (contNfe == 1) {
   	  	imprimir "--------------------------------------------------------------------------------";
  		imprimir "Foi inserida 1 Nota Fiscal."
  } senao {
   	  	imprimir "--------------------------------------------------------------------------------";
  		imprimir "Foram inseridas $contNfe Notas Fiscais."	
  }
}



//mostra uma notificação ao usuário caso existam fornecedores com os CPFs ou CNPJs provindos dos emitentes das notas
se (contForn > 0 && destinatarioEmail != ""){
	
  		mgs = 'Olá! <br/><br/> O processo que realiza a inserção de Notas Fiscais Eletrônicas oriundas do sistema Monitor DF-e não conseguiu inserir algumas notas porque o fornecedor não está cadastrado no sistema Contratos. <br/><br/>De acordo com os documentos relacionados abaixo, realize o cadastro para  que na próxima execução do processo estas notas possam ser inseridas automaticamente:  <br/><br/>'
  		msgFinal = '<br/><br/><b>Observações</b>:<br/><br/>1- Para mais informações sobre os dados cadastrais deste(s) fornecedor(es), consulte por notas fiscais eletrônicas desse(s) no sistema Monitor DF-e. <br/>2- Este e-mail será enviado a cada execução do processo, conforme agendamento feito pelo seu canal de atendimento. <br/> 3- Caso não queira mais recebê-lo ou alterar a frequência, entre em contato com o seu canal de suporte.'
  
  se (hoje.hora < 10){ //realiza o envio de e-mails apenas em horário menor que o estimado aqui, para não encher a caixa de e-mail do cliente.
  		email = Email.novo()
          .de('betha@betha.com.br','Betha Sistemas')
          .para (destinatarioEmail)
  		  .assunto ('Inserção de NF-e - Cadastrar Fornecedor')
          .mensagemHtml (mgs + fornCadastrarAux + msgFinal)
          email.enviar()
  }
        
}