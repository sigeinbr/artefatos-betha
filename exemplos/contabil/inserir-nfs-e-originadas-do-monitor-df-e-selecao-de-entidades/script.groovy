utilitariosCloud = importar "utilitarios_contabil_cloud";

//seleção de entidades
getCodigoServico = { itemLista ->
    codigo = "";
    switch(itemLista){
        case ~/^010[0-9]|^2301/: 
            codigo = "PDP"; //Preparação de dados para processamento
            break;
        case ~/^0201|^080[12]/:
            codigo = "TEN"; //Treinamento e ensino
            break;
        case ~/^030[24]|^130[1-5]|^3301/: 
            codigo = "DIS"; //Distribuição
            break;
        case ~/^030[35]|^120[1-9]|^121[1-7]|^1706|^171[13]|^1724|^1901|^250[25]|^3[5789]01|^4001/: 
            codigo = "PVE"; //Promoção de vendas ou de eventos
            break;
        case ~/^040[1-9]|^041[0-9]|^042[0-3]|^060[1-6]|^2701/: 
            codigo = "SAU"; //Saúde
            break;
        case ~/^050[1-9]/:  
            codigo = "SNR"; //Serviços de natureza rural
            break;
        case ~/^070[1-5]|^071[79]|^072[0-2]/: 
            codigo = "CCI"; //Construção civil
            break;
        case ~/^070[6-8]|^071[0-3|5|8]|^2504/: 
            codigo = "LCZ"; //Limpeza, conservação ou zeladoria
            break; 
        case ~/^090[1-3]/: 
            codigo = "HOT"; //Hotelaria
            break;
        case ~/^100[1-9]|^1010|^150[1-9]|^151[0-8]|^170[13489]|^171[02|4-9]|^172[013]|^1801|^2[1489]01|^2503|^3[01246]01/: 
            codigo = "SEC"; //Secretaria e expediente
            break;
        case ~/^110[1-5]/: 
            codigo = "VSE"; //Vigilância ou segurança
            break;
        case ~/^140[1-6]/: 
            codigo = "MIM"; //Manutenção de instalações, de máquinas ou de equipamentos 
            break;
        case ~/^140[7-9]/: 
            codigo = "MON"; //Montagem
            break;
        case ~/^141[0-3]/: 
            codigo = "ACA"; //Acabamento
            break;
        case ~/^1414/: 
            codigo = "OME"; //Operação de máquinas, de equipamentos e de veículos
            break;
        case ~/^160[12]|^200[1-3]/: 
            codigo = "OTP"; //Operação de transporte de passageiros
            break;
        case ~/^2201/: 
            codigo = "OPT"; //Operação de pedágio ou de terminal de transporte
            break;
        case ~/^0709/:
            codigo = "CRL"//Coleta ou reciclagem de lixo ou de resíduos
            break; 
        case ~/^1702/: 
            codigo = "DIG" //Digitação
            break;
        case ~/^1705/:
            codigo = "TTL" //Trabalho temporário na forma da Lei nº 6.019, de janeiro de 1974
            break;
        case ~/^1722/: 
            codigo = "COB" //Cobrança
            break;
        case ~/^2601/: 
            codigo = "ECD" //Entrega de contas e de documentos
            break;
    }
    return codigo;
}

mapToken = [:]
notConfig = []
entidValidas = []
envio = []
contForn = 0
contNfse = 0
contForCad = 0
cpfCnpjNota =""
fornCadastrar = "";
fornCadastrarAux = "";
p_data = parametros.dataBase.valor
pNroDias = parametros.dias.valor
hoje = Datas.hoje()
comprContabilidade = Dados.contabilidade.v1.comprovantes


cnpjDestinatario = Dados.contabilidade.v1.entidades.busca(campos : "cnpj" , criterio : "id = $contextoExecucao.idEntidade",primeiro: true)?.cnpj?:null
if(!cnpjDestinatario){
  Notificacao.nova("Não foi encontrada a liberação do sistema Monitor DF-e para a entidade com o CNPJ: $cnpjDestinatario")
                 .para(usuario.id)
                 .enviar()      
  suspender("Não foi encontrada a liberação do sistema Monitor DF-e para a entidade com o CNPJ: $cnpjDestinatario")
}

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
notaS = Dados.monitorDfe.v1.nfs.busca(campos: "dataHoraEmissao, prestador.cpf_cnpj, tomador.cpf_cnpj, servicos, impostos_federais.vl_ir", criterio: "situacao = 'NORMAL' and dataHoraEmissao >= '$dataformatada'", ordenacao: "dataHoraEmissao asc");

percorrer (notaS) { itemNotaS ->
   idIntegracao++
    
   se(itemNotaS.tomador.cpf_cnpj != cnpjDestinatario ){
     continuar()
   }
  
   vl_bruto = 0.00
	
   for(it in itemNotaS.servicos){
      vl_bruto += JSON.ler(String.valueOf(it)).vl_servico
   }
  
   anoProcessamento = Numeros.numero(Caracteres.subTexto(itemNotaS.dataHoraEmissao, 0, 4))
   insereForn = 1
    
   tipoComprovante = [id:nulo];
  
  uf = Dados.contabilidade.v1.entidades.busca(campos : "uf" , criterio : "id = $contextoExecucao.idEntidade",primeiro: true)?.uf?:null

  if(uf.toString() == 'PR'){
    //Busca pelo tipo de comprovante que tem a descrição "Nota Fiscal de Serviço Eletrônica (NFS-e)". Retornará o primeiro registro encontrado.
    dadosTipoComprovante = Dados.contabilidade.v1.tipoComprovante.busca(campos: "descricao")
    
    percorrer(dadosTipoComprovante) { itemTipoComprovante -> 
      se (itemTipoComprovante.descricao.maiusculo == "NOTA FISCAL DE SERVIÇO ELETRÔNICA (NFS-E)" || itemTipoComprovante.descricao.maiusculo == "NOTA FISCAL DE SERVIÇO ELETRONICA (NFS-E)") {
        tipoComprovante = itemTipoComprovante;
        continuar();
      }
    }
    //se não encontrar o tipo de comprovante de nota fiscal eletronica irá inserir um
    se (tipoComprovante.id == null){   
      dadosTipoComprovante = []
      descricaoTipoCompr = 'Nota Fiscal de Serviço Eletrônica (NFS-e)'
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
      imprimir "Foi inserido um tipo de comprovante com o nome 'Nota Fiscal de Serviço Eletrônica (NFS-e)'"
      
      dadosTipoComprovante = Dados.contabilidade.v1.tipoComprovante.busca(campos: "descricao")
      percorrer(dadosTipoComprovante) { itemTipoComprovante -> 
        se (itemTipoComprovante.descricao.maiusculo == "NOTA FISCAL DE SERVIÇO ELETRÔNICA (NFS-E)" || itemTipoComprovante.descricao.maiusculo == "NOTA FISCAL DE SERVIÇO ELETRONICA (NFS-E)") {
          tipoComprovante = itemTipoComprovante;
          continuar();
        }
      }      
    }
  }else{
    //Busca pelo tipo de comprovante que tem na descrição as expressões "fiscal" e "eletr". Retornará o primeiro registro encontrado.
    dadosTipoComprovante = Dados.contabilidade.v1.tipoComprovante.busca(campos: "descricao")
    
    percorrer(dadosTipoComprovante) { itemTipoComprovante -> 
      se (itemTipoComprovante.descricao.maiusculo == "NOTA FISCAL DE SERVIÇO ELETRÔNICA") {
        tipoComprovante = itemTipoComprovante;
        continuar();
      }
    }  
    
    //se não encontrar o tipo de comprovante de nota fiscal de serviço eletronica irá inserir um
    se (tipoComprovante.id == null){
      
      dadosTipoComprovante = []
      descricaoTipoCompr = 'Nota fiscal de serviço eletrônica'
      // Monsta o objeto para inserção de comprovante
      dadosTipoComprovante = [
        idIntegracao: "80f31b2fbb7c888c28a56fed",
        content : [
          descricao: descricaoTipoCompr,
          tipoPadrao: "NOTA_FISCAL"
        ]
      ];
      
      servico = Http.servico('https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/tipos-comprovantes')
      //tokenTipoComprovantes = "Bearer " + token //servico.cabecalho('Authorization', 'Bearer <REDIGIDO>')
      servico.cabecalho('Authorization', "Bearer ".concat(mapToken[entidEnvio[0].toLong()].token))
      servico.cabecalho('Content-Type', 'application/json')
      resposta = servico.POST(dadosTipoComprovante, Http.JSON);      
      
      imprimir "--------------------------------------------------------------------------------";
      imprimir "Foi inserido um tipo de comprovante com o nome 'Nota fiscal de serviço eletrônica'"
      
      dadosTipoComprovante = Dados.contabilidade.v1.tipoComprovante.busca(campos: "descricao")
      
      //percorre novamente pra não dar erro na execução
      percorrer(dadosTipoComprovante) { itemTipoComprovante -> 
        se (itemTipoComprovante.descricao.maiusculo == "NOTA FISCAL DE SERVIÇO ELETRÔNICA") {
          tipoComprovante = itemTipoComprovante;
          continuar();
        }
      } 
    }
  }

   //guarda o cpf ou cnpj para comparar com o próximo e não duplicar a mensagem.
   docAnt = cpfCnpjNota
   cpfCnpjNota = itemNotaS.prestador.cpf_cnpj;  
  
   //condição adicionada EFD-Reinf
   isPrestadorServico = false;
   contribuiReceitaBruta = false; 
   isBeneficiarioPagamento = false;
   naturezaRendimento = "";
  
   filtroContabil = ((cpfCnpjNota.size() == 11) ? "credorFisica.pessoaFisica.cpf = '$cpfCnpjNota'" : "credorJuridica.pessoaJuridica.cnpj = '$cpfCnpjNota'")  
   //Busca o id do fornecedor no sistema Contábil
   fornecedorId = Dados.contabilidade.v1.credores.busca(campos: "id, credorReinf(prestadorServico,contribuicaoReceitaBruta,beneficiarioPagamento,naturezaRendimento)", criterio: filtroContabil, primeiro: true)  
  
   se (fornecedorId.id == null){    
      se(docAnt != cpfCnpjNota){        
         contForn++          
         razaoSocial = itemNotaS.prestador.nome
         nomeFantasia = itemNotaS.prestador.nome_fantasia
        
         imprimir "--------------------------------------------------------------------------------";
         imprimir "Não foi encontrado um Fornecedor com o CPF/CNPJ: $cpfCnpjNota."
        
         //monta informações para mandar mensagem de e-mail  
         se (Caracteres.tamanho(cpfCnpjNota) == 11){
            tipoDocto = '<b>CPF</b>'
         }senao{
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
         
         insereForn = 0
      }senao{
         continuar()
      }
   }senao{
      isPrestadorServico = fornecedorId.credorReinf.prestadorServico;
      contribuiReceitaBruta = fornecedorId.credorReinf.contribuicaoReceitaBruta;
      isBeneficiarioPagamento = fornecedorId.credorReinf.beneficiarioPagamento;
      naturezaRendimento = fornecedorId.credorReinf.naturezaRendimento.value;
   }  
  
   tpCompr = tipoComprovante.id
   nroComprovante = itemNotaS.numero
   codigoValidacao = itemNotaS.codigoVerificacao  
   idFornecedor = fornecedorId.id;
   dataEmissao = Caracteres.subTexto(itemNotaS.dataHoraEmissao, 0, 10);
   valorBruto = itemNotaS.valor;
   finalidade = "".concat(Caracteres.esquerda(itemNotaS?.outras_informacoes?:" ", 550));
 
   //imprimir "idFornecedor: $idFornecedor | tpCompr: $tpCompr | numeroComprovante: $nroComprovante | Codigo de validacao: $codigoValidacao | valorBruto: $valorBruto"
      
   dadosComprovante = [];
   listaServicos = [];
   valorInss = 0.0;
   baseCalculoInss = 0.0;
   isPrimeiroServico = true;
   vl_bruto = Numeros.arredonda(vl_bruto,2);
  
   if(isPrestadorServico){
      for(servico in itemNotaS.servicos){
         leitura = JSON.ler(String.valueOf(itemNotaS.impostos_federais))  
         valorInss = (isPrimeiroServico == true ? (leitura?.vl_inss?:0.0) : 0.0);
         isPrimeiroServico = false;

         if(valorInss != 0){
            if(contribuiReceitaBruta){
               baseCalculoInss = Numeros.arredonda(((valorInss * 100) / 3.5),2);
            }else{
               baseCalculoInss = Numeros.arredonda(((valorInss * 100) / 11),2);
            }
         }else{
            baseCalculoInss = 0.0; 
         }

         leitura = JSON.ler(String.valueOf(servico))  
         itemLista = leitura?.itemLista?:"";
         if((itemLista == "") || (getCodigoServico(itemLista) == "")){continue}    

         if(listaServicos.size() > 0){
            index = listaServicos.findIndexOf{it.codigoServico == getCodigoServico(itemLista)}
           
            if(index != -1){
                listaServicos[index] << [
                                          codigoServico: getCodigoServico(itemLista),
                                          valorInss: listaServicos[index].valorInss + valorInss,
                                          baseCalculoInss: listaServicos[index].baseCalculoInss + baseCalculoInss,
                                          valorRetSubContratados: 0.0,
                                          valorServico15Anos: 0.0,
                                          valorServico20Anos: 0.0,
                                          valorServico25Anos: 0.0
                                      	];
            }else{
                listaServicos << [
                                  codigoServico: getCodigoServico(itemLista),
                                  valorInss: valorInss,
                                  baseCalculoInss: baseCalculoInss,
                                  valorRetSubContratados: 0.0,
                                  valorServico15Anos: 0.0,
                                  valorServico20Anos: 0.0,
                                  valorServico25Anos: 0.0
                              	 ];
            }

         }else{
            listaServicos << [
                              codigoServico: getCodigoServico(itemLista),
                              valorInss: valorInss,
                              baseCalculoInss: baseCalculoInss,
                              valorRetSubContratados: 0.0,
                              valorServico15Anos: 0.0,
                              valorServico20Anos: 0.0,
                              valorServico25Anos: 0.0
                             ];
         } 
      }  

      dadosComprovante = [
                          idIntegracao: "${idIntegracao}",
                          content : [
                          			 exercicio: anoProcessamento,
                            		 credor: [id: idFornecedor],
                            		 tipo: [id: tpCompr],
                            		 numero: nroComprovante,
                            		 data: dataEmissao,        
                            		 valorDesconto:  ((vl_bruto == valorBruto) ? 0.00 : vl_bruto - valorBruto) ,
                            	  	 valor: vl_bruto,                            
                            		 codigoValidacao: codigoValidacao,
                            		 finalidade: finalidade,
                            		 classificacao: "COMPROVANTE_COMPRAS"
                        			]
                      	 ];
    
      if(listaServicos){ dadosComprovante.content.put('retencoesPrevidenciariasPrestadorServico', listaServicos)}

   }else{
      dadosComprovante = [
                           idIntegracao: "${idIntegracao}",
                           content : [exercicio: anoProcessamento,
                              		  credor: [id: idFornecedor],
                              		  tipo: [id: tpCompr],
                              		  numero: nroComprovante,
                                      data: dataEmissao,        
                                      valorDesconto:  ((vl_bruto == valorBruto) ? 0.00 : vl_bruto - valorBruto) ,
                                      valor: vl_bruto,                              
                              		  codigoValidacao: codigoValidacao,
                              		  finalidade: finalidade,
                              		  classificacao: "COMPROVANTE_COMPRAS"
                          			 ]
                         ];
   }

   leitura = JSON.ler(String.valueOf(itemNotaS.impostos_federais)) 
   hasRetencao = (leitura.vl_pis_pasep > 0 || leitura.vl_cofins > 0 || leitura.vl_inss > 0 || leitura.vl_ir > 0 || leitura.vl_csll > 0 || leitura.vl_outras_retencoes > 0)

   if(isBeneficiarioPagamento){
      valorIr = (leitura?.vl_ir?:0.0);  
      listaRetencao = [];
      listaRetencao << [ credor: [id: idFornecedor],
                         naturezaRendimento: naturezaRendimento,
                         valorBruto: vl_bruto,
                         valorImpostoRenda: valorIr,
                         valorImpostoRendaBaseCalculo: vl_bruto, //* @CON-95710: Alterado para que a sugestão da base de cálculo do IR pelo valor bruto da nota fiscal.
                         valorRendimentoIsento: 0.0,
                         valorCsll: 0.0,
                         valorCsllBaseCalculo: 0.0,
                         valorCofins: 0.0,
                         valorCofinsBaseCalculo: 0.0,
                         valorPisPasep: 0.0,
                         valorPisPasepBaseCalculo: 0.0,
                         valorAgregado: 0.0,
                         valorAgregadoBaseCalculo: 0.0 ];
  
      if(listaRetencao){dadosComprovante.content.put('retencoesFontes', listaRetencao) }     
   }
  
    
  //somente insere para notas que tenham o fornecedor cadastrada no sistema.
  se (insereForn == 1 && idFornecedor != 0) {
     envio.add(dadosComprovante)           
  }  
  
}
               
   for (entid in entidValidas){ 
      contNfse = 0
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
		   imprimir "A NFS-e $numeroComprovante com o Código de validação $codValidacao não foi inserida na entidade $entid - ".concat(mapToken[entid.toLong()].nome + ", pois já está cadastrada.")                 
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
         contNfse = contNfse + env.size()
	   }
     
      se (contNfse == 0) {
         imprimir "--------------------------------------------------------------------------------";
         imprimir "Não foram inseridas Notas Fiscais na entidade $entid - ".concat(mapToken[entid.toLong()].nome + ".")
      } senao {
         se (contNfse == 1){
            imprimir "--------------------------------------------------------------------------------";
            imprimir "Foi inserida 1 Nota Fiscal na entidade $entid - ".concat(mapToken[entid.toLong()].nome + ".")
         } senao {
            imprimir "--------------------------------------------------------------------------------";
            imprimir "Foram inseridas $contNfse Notas Fiscais na entidade $entid - ".concat(mapToken[entid.toLong()].nome + ".")
         }
      }
	}	 



//mostra uma notificação ao usuário caso existam fornecedores com os CPFs ou CNPJs provindos dos emitentes das notas
se (contForn > 0 && destinatarioEmail != ""){  
   mgs = 'Olá! <br/><br/> O processo que realiza a inserção de Notas Fiscais de Serviços Eletrônicas oriundas do sistema Monitor DF-e não conseguiu inserir algumas notas porque o fornecedor não está cadastrado no sistema Contábil. <br/><br/>De acordo com os documentos relacionados abaixo, realize o cadastro para  que na próxima execução do processo estas notas possam ser inseridas automaticamente:  <br/><br/>'
   msgFinal = '<br/><br/><b>Observações</b>:<br/><br/>1- Para mais informações sobre os dados cadastrais deste(s) fornecedor(es), consulte por notas fiscais de serviço eletrônicas desse(s) no sistema Monitor DF-e. <br/>2- Este e-mail será enviado a cada execução do processo, conforme agendamento feito pelo seu canal de atendimento. <br/> 3- Caso não queira mais recebê-lo ou alterar a frequência, entre em contato com o seu canal de suporte.'
  
   se (hoje.hora < 10){ //realiza o envio de e-mails apenas em horário menor que o estimado aqui, para não encher a caixa de e-mail do cliente.
      email = Email.novo()
          .de('betha@betha.com.br','Betha Sistemas')
          .para (destinatarioEmail)
      	  .assunto ('Inserção de NFS-e - Cadastrar Fornecedor')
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
                    .assunto ('Inserção de NFS-e - Configurações para interação multientidades')
                    .mensagemHtml (msg + '\nExecução realizada na entidade: ' + contextoExecucao.idEntidade)
                    emailContexto.enviar()*/
  suspender(msg)
}