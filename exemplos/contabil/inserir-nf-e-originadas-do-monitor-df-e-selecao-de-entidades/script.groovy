utilitariosCloud = importar "utilitarios_contabil_cloud";

envio = []
envioOficial = []
contForn = 0
contNfe = 0
contForCad = 0
cpfCnpjNota =""
fornCadastrar = "";
fornCadastrarAux = "";
p_data = parametros.dataBase.valor
pNroDias = parametros.dias.valor
hoje = Datas.hoje()
comprContabilidade = Dados.contabilidade.v1.comprovantes

cnpjDestinatario = Dados.contabilidade.v1.entidades.busca(campos : "cnpj" , criterio : "id = $contextoExecucao.idEntidade",primeiro: true)?.cnpj?:null
if (!cnpjDestinatario){
   Notificacao.nova("Não foi encontrada a liberação do sistema Monitor DF-e para a entidade com o CNPJ: $cnpjDestinatario")
                 .para(usuario.id)
                 .enviar()      
   suspender("Não foi encontrada a liberação do sistema Monitor DF-e para a entidade com o CNPJ: $cnpjDestinatario")
   }

mapaNotas = [:]
mapToken = [:]
notConfig = []
entidValidas = []

//carrega a data do dia anterior a informada, para garantir que notas processadas ao final do dia anterior também sejam inseridas.
ano = Datas.ano(p_data)
mes = Datas.mes(p_data)
dia = Datas.dia(p_data)

dataBase = Datas.data(ano, mes, dia)
dataBase = Datas.removeDias(dataBase, pNroDias)
imprimir "--------------------------------------------------------------------------------";
imprimir "Data do parâmetro: " + p_data.format("dd/MM/yyyy")
imprimir "Menos $pNroDias dia(s): " + dataBase.format("yyyy-MM-dd")
imprimir "Hora da execução: " + hoje.hora
dataformatada = dataBase.format("yyyy-MM-dd") + "T00:00:00" 
destinatarioEmail = parametros.email.valor?:"";
entidEnvio = parametros?.entidades?.selecionados?.valor?:null

// guardando em memoria os tokens de service layer
for(ent in entidEnvio){
  def fonte = Dados.contabilidade.v1.parametroIntegracaoAccessToken.busca(
    criterio: "entidade.id = $ent and integracaoSistemaDestino = 'CONTABILIDADE'" ,
    campos: "accessToken, integracaoSistemaDestino, id, entidade(id, nome)").collect{it}
  for(ft in fonte){
    def result = utilitariosCloud.getToken(ft.accessToken)
    def contexto =  JSON.ler(result.user.attributes.singleAccess)
    if(String.valueOf(ft.entidade.id) != String.valueOf(contexto.entityId)){
      
      notConfig.add(ft.entidade.nome)  
      //imprimir "Chave de acesso com contexto errado: ${ft.entidade.id} - ${ft.entidade.nome} -- ${ft.accessToken}!"      
    }else{
      entidValidas << ft.entidade.id
      mapToken[ft.entidade.id] = [token : ft.accessToken,
                                  nome : ft.entidade.nome]
    }
  }
  if(!fonte){notConfig.add(Dados.contabilidade.v1.entidades.busca(campos: "nome", criterio: "id = $ent", primeiro: true).nome)}
}

idIntegracao = 0
//notae = Dados.monitorDfe.v1.nfe.busca(campos: "dataHoraEmissao, emitente.cpfCnpj, destinatario.cpfCnpj", criterio: "numero in ('49859','49865') and situacao = 'AUTORIZADA' and dataHoraRecebimento >= '$dataformatada'", ordenacao: "cnpjEmitente desc");
notae = Dados.monitorDfe.v1.nfe.busca(campos: "dataHoraEmissao, emitente.cpfCnpj, destinatario.cpfCnpj", criterio: "situacao = 'AUTORIZADA' and dataHoraRecebimento >= '$dataformatada'"); //* ordenacao: "cnpjEmitente desc" // Removida a ordenação por solicitação do Uilian da equipe Contratos 

percorrer (notae) { itemNotae ->  
   idIntegracao++
   //Se o CNPJ não for da entidade principal ele segue
   se (itemNotae.destinatario.cpfCnpj != cnpjDestinatario ){
      continuar()
      }
   escopo = itemNotae.escopoDados.key //variavel que identifica se a nota já possui XML (valor "C" (Completo))
   // se a data de processamento da nota não for igual ou maior a data passada no parãmetro
   anoProcessamento = Numeros.numero(Caracteres.subTexto(itemNotae.dataHoraProcessamento, 0, 4))
   mesProcessamento = Numeros.numero(Caracteres.subTexto(itemNotae.dataHoraProcessamento, 5, 2))
   diaProcessamento = Numeros.numero(Caracteres.subTexto(itemNotae.dataHoraProcessamento, 8, 2))
   dataProcessamento = Datas.data(anoProcessamento,mesProcessamento, diaProcessamento)
  
   //descarta os registros que tem data de processamento menor que a informada ou a nota ainda não tem XML
   se ((dataProcessamento < dataBase) || (escopo == 'R')){
      continuar()
      }
  
   insereForn = 1
   tipoComprovante = [id:nulo];
  //INICIO TIPO
  uf = Dados.contabilidade.v1.entidades.busca(campos : "uf" , criterio : "id = $contextoExecucao.idEntidade",primeiro: true)?.uf?:null

  if(uf.toString() == 'PR'){
    //Busca pelo tipo de comprovante que tem a descrição "Nota Fiscal Eletrônica (NF-e) Mod. 55". Retornará o primeiro registro encontrado.
    dadosTipoComprovante = Dados.contabilidade.v1.tipoComprovante.busca(campos: "descricao")
    
    percorrer(dadosTipoComprovante) { itemTipoComprovante -> 
      se (itemTipoComprovante.descricao.maiusculo == "NOTA FISCAL ELETRÔNICA (NF-E) MOD. 55" || itemTipoComprovante.descricao.maiusculo == "NOTA FISCAL ELETRONICA (NF-E) MOD. 55") {
        tipoComprovante = itemTipoComprovante;
        continuar();
      }
    }
    //se não encontrar o tipo de comprovante de nota fiscal eletronica irá inserir um
    se (tipoComprovante.id == null){   
      dadosTipoComprovante = []
      descricaoTipoCompr = 'Nota Fiscal Eletrônica (NF-e) Mod. 55'
      // Monsta o objeto para inserção de comprovante
      dadosTipoComprovante = [
        idIntegracao: "80f31b2fbb7c888c28a56fed",
        content : [
          descricao: descricaoTipoCompr,
          tipoPadrao: "NOTA_FISCAL"
        ]
      ];
      
      servico = Http.servico('https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/tipos-comprovantes')     
      servico.cabecalho('Authorization', "Bearer ".concat(mapToken[entidEnvio[0].toLong()].token))
      servico.cabecalho('Content-Type', 'application/json')
      resposta = servico.POST(dadosTipoComprovante, Http.JSON);
      
      imprimir "--------------------------------------------------------------------------------";
      imprimir "Foi inserido um tipo de comprovante com o nome 'Nota Fiscal Eletrônica (NF-e) Mod. 55'"
      
      dadosTipoComprovante = Dados.contabilidade.v1.tipoComprovante.busca(campos: "descricao")
      percorrer(dadosTipoComprovante) { itemTipoComprovante -> 
        se (itemTipoComprovante.descricao.maiusculo == "NOTA FISCAL ELETRÔNICA (NF-E) MOD. 55" || itemTipoComprovante.descricao.maiusculo == "NOTA FISCAL ELETRONICA (NF-E) MOD. 55") {
          tipoComprovante = itemTipoComprovante;
          continuar();
        }
      }      
    }
  }else{
    //Busca pelo tipo de comprovante que tem na descrição as expressões "fiscal" e "eletr". Retornará o primeiro registro encontrado.
    dadosTipoComprovante = Dados.contabilidade.v1.tipoComprovante.busca(campos: "descricao")
    
    percorrer(dadosTipoComprovante) { itemTipoComprovante -> 
      se (itemTipoComprovante.descricao.maiusculo == "NOTA FISCAL ELETRÔNICA" || itemTipoComprovante.descricao.maiusculo == "NOTA FISCAL ELETRONICA") {
        tipoComprovante = itemTipoComprovante;
        continuar();
      }
    }  
    
    //se não encontrar o tipo de comprovante de nota fiscal eletronica irá inserir um
    se (tipoComprovante.id == null){   
      dadosTipoComprovante = []
      descricaoTipoCompr = 'Nota fiscal eletrônica'
      // Monsta o objeto para inserção de comprovante
      dadosTipoComprovante = [
        idIntegracao: "80f31b2fbb7c888c28a56fed",
        content : [
          descricao: descricaoTipoCompr,
          tipoPadrao: "NOTA_FISCAL"
        ]
      ];
      
      servico = Http.servico('https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/tipos-comprovantes')     
      servico.cabecalho('Authorization', "Bearer ".concat(mapToken[entidEnvio[0].toLong()].token))
      servico.cabecalho('Content-Type', 'application/json')
      resposta = servico.POST(dadosTipoComprovante, Http.JSON);
      
      imprimir "--------------------------------------------------------------------------------";
      imprimir "Foi inserido um tipo de comprovante com o nome 'Nota fiscal eletrônica'"
      
      dadosTipoComprovante = Dados.contabilidade.v1.tipoComprovante.busca(campos: "descricao")
      percorrer(dadosTipoComprovante) { itemTipoComprovante -> 
        se (itemTipoComprovante.descricao.maiusculo == "NOTA FISCAL ELETRÔNICA" || itemTipoComprovante.descricao.maiusculo == "NOTA FISCAL ELETRONICA") {
          tipoComprovante = itemTipoComprovante;
          continuar();
        }
      }      
    }
  }
  
      //guarda o cpf ou cnpj para comparar com o próximo e não duplicar a mensagem.
	  docAnt = cpfCnpjNota
      cpfCnpjNota = itemNotae.emitente.cpfCnpj;
       
      //Busca o id do fornecedor no sistema Contratos
      fornecedorId = Dados.contabilidade.v1.credores.busca(campos: "id,credorReinf(beneficiarioPagamento,naturezaRendimento)", criterio: "credorJuridica.pessoaJuridica.cnpj = '$cpfCnpjNota'", primeiro: true)
    
      se (fornecedorId.id == null){    
         se (docAnt != cpfCnpjNota){        
            contForn++          
            razaoSocial = itemNotae.emitente.nomeRazaoSocial
            nomeFantasia = itemNotae.emitente.nomeFantasia
        
            imprimir "--------------------------------------------------------------------------------";
            imprimir "Não foi encontrado um Fornecedor com o CPF/CNPJ: $cpfCnpjNota."
        
            //monta informações para mandar mensagem de e-mail  
            se (Caracteres.tamanho(cpfCnpjNota) == 11){
               tipoDocto = '<b>CPF</b>'
            } senao {
               tipoDocto = '<b>CNPJ</b>'
            }
        
            se (contForn ==1){
               fornCadastrar = tipoDocto + ': ' + cpfCnpjNota + ' <br/><b>Razão social:</b> ' +  razaoSocial + '<br/><b>Nome fantasia:</b> ' + nomeFantasia+ '.' 
            }senao{
               fornCadastrar = '<br/><br/>' + tipoDocto + ': ' + cpfCnpjNota + ' <br/><b>Razão social:</b> ' +  razaoSocial + '<br/><b>Nome fantasia:</b> ' + nomeFantasia+ '.'
            }
          
            se (fornCadastrarAux ==""){
               fornCadastrarAux = fornCadastrar        
            }senao{
               fornCadastrarAux = fornCadastrarAux + fornCadastrar 
            }
                  
            //até aqui
            insereForn = 0
         } senao {
           continuar()
         }
	  }      
  
     tpCompr = tipoComprovante.id
     nroComprovante = itemNotae.numero
     codigoValidacao = itemNotae.chaveAcesso           
     idFornecedor = fornecedorId.id;
     isBeneficiarioPagamento = fornecedorId?.credorReinf?.beneficiarioPagamento?:false;
     naturezaRendimento = fornecedorId?.credorReinf?.naturezaRendimento?.value?:"";
     serie = itemNotae.serie      
     dataEmissao = Caracteres.subTexto(itemNotae.dataHoraEmissao, 0, 10);
     valorDesconto =  Numeros.trunca(Numeros.numero(itemNotae.totais.icms.valorTotalDescontos),2)
     valorBruto = Numeros.trunca(Numeros.numero(itemNotae.totais.icms.valorTotalNfe),2) + valorDesconto
     finalidade = "".concat(Caracteres.esquerda(itemNotae?.informacoesAdicionais?.informacoesComplementaresInteresseContribuinte?:" ", 550))
      
     //imprimir "idFornecedor: $idFornecedor | tpCompr: $tpCompr | numeroComprovante: $nroComprovante | serie: $serie | Codigo de validacao: $codigoValidacao | valorBruto: $valorBruto"
        
     dadosComprovante = []
     // Monta o objeto para inserção de comprovante
     dadosComprovante = [
						 idIntegracao: "${idIntegracao}",
						 content : [exercicio: anoProcessamento,
								    credor: [id: idFornecedor],
								    tipo: [id: tpCompr],
								    numero: nroComprovante,
								    data: dataEmissao,        
								    valorDesconto: valorDesconto,
								    valor: valorBruto,
								    serie: serie,
								    codigoValidacao: codigoValidacao,
								    finalidade: finalidade,
								    classificacao: "COMPROVANTE_COMPRAS"
								   ]
						];
          
     if (isBeneficiarioPagamento){
        listaRetencao = [];
        listaRetencao << [ credor: [id: idFornecedor],
                         			naturezaRendimento: naturezaRendimento,
                         			valorBruto: valorBruto,
                                    valorImpostoRenda: 0.0,
                                    valorImpostoRendaBaseCalculo: valorBruto,
                                    valorRendimentoIsento: 0.0,
                                    valorCsll: 0.0,
                                    valorCsllBaseCalculo: 0.0,
                                    valorCofins: 0.0,
                                    valorCofinsBaseCalculo: 0.0,
                                    valorPisPasep: 0.0,
                                    valorPisPasepBaseCalculo: 0.0,
                                    valorAgregado: 0.0,
                                    valorAgregadoBaseCalculo: 0.0 
                         ];
      
     	if (listaRetencao) { 
	    	dadosComprovante.content.put('retencoesFontes', listaRetencao) 
	 	} 
     }  
  
     //somente insere para notas que tenham o fornecedor cadastrada no sistema.
     se (insereForn == 1 && idFornecedor != 0) {
        envio.add(dadosComprovante)           
	 }           
}
                
   for (entid in entidValidas){      
      contNfe = 0
      envioOficial = []
	  
      for (envAux in envio) {           
		 tipCompr	= envAux.content.tipo.id
	     numeroComprovante = envAux.content.numero
         codValidacao = envAux.content.codigoValidacao
         credorId = envAux.content.credor.id
         data = envAux.content.data
         classif = envAux.content.classificacao
         hasComprovante = false;           
         dadosComprovantes = comprContabilidade.busca(campos: "codigoValidacao", criterio: "classificacao = '$classif' and data = $data and credor.id = $credorId and tipo.id = $tipCompr and numero = '$numeroComprovante' and entidade.id = $entid")        		  
         percorrer(dadosComprovantes) { itemDadosComprovantes ->             
            hasComprovante = true;
         }
            
         se (!hasComprovante){               
			envioOficial.add(envAux)		 
         } senao  {
           imprimir "--------------------------------------------------------------------------------";
		   imprimir "A NF-e $numeroComprovante com o Código de validação $codValidacao não foi inserida na entidade $entid - ".concat(mapToken[entid.toLong()].nome + ", pois já está cadastrada.")                   
         }  
	  }     
	  for (env in envioOficial.collate(50)) {		
         imprimir "--------------------------------------------------------------------------------";
	     imprimir "JSON : ${JSON.escrever(env)}"                 
         servico = Http.servico('https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/comprovantes')            
         servico.cabecalho('Authorization', "Bearer ".concat(mapToken[entid.toLong()].token))
         servico.cabecalho('Content-Type', 'application/json')
         resposta = servico.POST(JSON.escrever(env), Http.JSON);
         imprimir "Resposta Comprovante: "
         resposta.imprimir()  
         contNfe = contNfe + env.size()
	   }
     
      se (contNfe == 0) {
         imprimir "--------------------------------------------------------------------------------";
         imprimir "Não foram inseridas Notas Fiscais na entidade $entid - ".concat(mapToken[entid.toLong()].nome + ".")
      } senao {
         se (contNfe == 1){
            imprimir "--------------------------------------------------------------------------------";
            imprimir "Foi inserida 1 Nota Fiscal na entidade $entid - ".concat(mapToken[entid.toLong()].nome + ".")
         } senao {
            imprimir "--------------------------------------------------------------------------------";
            imprimir "Foram inseridas $contNfe Notas Fiscais na entidade $entid - ".concat(mapToken[entid.toLong()].nome + ".")
         }
      }
	}	 

//mostra uma notificação ao usuário caso existam fornecedores com os CPFs ou CNPJs provindos dos emitentes das notas
se (contForn > 0 && destinatarioEmail != ""){  
   mgs = 'Olá! <br/><br/> O processo que realiza a inserção de Notas Fiscais Eletrônicas oriundas do sistema Monitor DF-e não conseguiu inserir algumas notas porque o fornecedor não está cadastrado no sistema Contábil. <br/><br/>De acordo com os documentos relacionados abaixo, realize o cadastro para  que na próxima execução do processo estas notas possam ser inseridas automaticamente:  <br/><br/>'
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

if(notConfig){
  entidades = notConfig.join(', ')
  msg = "\n---\n[ERRO] - As entidades listadas abaixo não estão configuradas para interação de notas do Monitor DF-e: $entidades.\nPara sanar a inconsistência deve ser acessado as entidade listadas e no menu 'Utilitários >> Gerenciador de acessos >> Integrações' inserir uma integração com a 'Natureza da Integração' igual a 'Envio de carga para a contabilidade', 'Sistema de Origem' igual a 'Contábil' e a 'Entidade de Origem' igual a entidade logada.\n---"
  /*emailContexto = Email.novo()
                    .de('betha@betha.com.br','Betha Sistemas')
                    .para ('waldner.viola@betha.com.br')
                    .copiaPara('cleber.santos@betha.com.br')
                    .assunto ('Inserção de NF-e - Configurações para interação multientidades')
                    .mensagemHtml (msg + '\nExecução realizada na entidade: ' + contextoExecucao.idEntidade)
                    emailContexto.enviar()*/
  suspender(msg)
}