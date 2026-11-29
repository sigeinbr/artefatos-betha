utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// Monta o objeto contendo a definição da fonte de dados
esquema = [ nomeEntidade: Esquema.caracter,
            idAltOrcamentaria: Esquema.inteiro,
            dataPublicacao: Esquema.caracter,
            atoAbertura: Esquema.caracter,
            atoAutorizativo: Esquema.caracter,
            tipoCredito: Esquema.caracter,
           
            //-- nereu FCSC-180766
			// credito > entrada do recurso
            numDespesa: Esquema.caracter, 
            nroOrgao: Esquema.caracter, 
			nroPrograma: Esquema.caracter,
			nroFuncao: Esquema.caracter,
			nroSubfuncao: Esquema.caracter,
			nroAcao: Esquema.caracter,
			nroNatureza: Esquema.caracter, 
			
           
            listaCreditos: Esquema.objeto([ idRecursoCredito: Esquema.inteiro,
                                            recursoCredito: Esquema.caracter,
                                            valorCredito: Esquema.numero,
                                            numeroDespCred: Esquema.numero]), //-- nereu
											
            totalCredito: Esquema.numero,
            nomeEntidadeOrigem: Esquema.caracter,
            listaOrigens: Esquema.objeto([ tipoOrigem: Esquema.caracter,
                                           recursoOrigem: Esquema.caracter,
                                           idRecursoOrigem: Esquema.inteiro,
                                           valorOrigem: Esquema.numero,
                                           numeroDespOrig: Esquema.numero,
            // origem > saida do recurso
            numDespesaOr: Esquema.caracter,
            nroOrgaoOr: Esquema.caracter, 
			nroProgramaOr: Esquema.caracter,
			nroFuncaoOr: Esquema.caracter,
			nroSubfuncaoOr: Esquema.caracter,
			nroAcaoOr: Esquema.caracter,
			nroNaturezaOr: Esquema.caracter]), //-- nereu
											
            totalOrigens: Esquema.numero,
            listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                               cpf: Esquema.caracter,
                                               funcao: Esquema.caracter,
                                               complemento: Esquema.caracter ]) ];

// Cria a fonte dinâmica propriamente dita
fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros inseridos pelo usuário
consolidado = parametros.consolidado?.selecionado?.valor?:nulo;
p_entidadeId = parametros.p_entidadeId?.selecionados?.valor?:nulo;
dataInicial = parametros.dataInicial.valor;
dataFinal = parametros.dataFinal.valor;

numeroAtoAutorizativo = parametros.numeroAtoAutorizativo?.selecionados.valor?:nulo;
numeroAtoAbertura = parametros.numeroAtoAbertura?.selecionados.valor?:nulo;

p_tipoCredito = parametros.tipoCredito?.valor?:nulo;
p_recursoCredito = parametros.p_recursoCredito?.selecionados?.valor?:nulo;
origemCredito = parametros.origemCredito?.valor?:nulo;
p_recursoOrigem = parametros.p_recursoOrigem?.selecionados?.valor?:nulo;

p_numeroDespesa = parametros.p_numeroDespesa?.selecionados?.valor?:nulo;
p_natureza = parametros.p_natureza?.valor?:nulo;
p_organograma = parametros.p_organograma?.selecionados.valor?:nulo;
p_funcao = parametros.p_funcao?.selecionados?.valor?:nulo;
p_subfuncao = parametros.p_subFuncao?.selecionados?.valor?:nulo;
p_programa = parametros.p_programa?.selecionados?.valor?:nulo;
p_acao = parametros.p_acao?.selecionados?.valor?:nulo;
codigoAssinatura = parametros.codigoAssinatura?.selecionado?.valor?:nulo;

exercicio = Numeros.numero(dataFinal.format("yyyy"));


// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

if(mostraLog){
  imprimir "PARAMETROS DE EMISSAO"
  imprimir"consolidado: $consolidado | p_entidadeId: $p_entidadeId | dataInicial: $dataInicial | dataFinal: $dataFinal | numeroAtoAutorizativo: $numeroAtoAutorizativo | numeroAtoAbertura: $numeroAtoAbertura | p_tipoCredito: $p_tipoCredito | p_recursoCredito: $p_recursoCredito | origemCredito: $origemCredito | p_recursoOrigem: $p_recursoOrigem | p_numeroDespesa: $p_numeroDespesa | p_natureza: $p_natureza | p_organograma: $p_organograma | p_funcao: $p_funcao | p_subfuncao: $p_subfuncao | p_programa: $p_programa | p_acao: $p_acao | codigoAssinatura: $codigoAssinatura | exercicio: $exercicio |"
  imprimir "FIM PARAMETROS DE EMISSAO"
}

//montando dados para executar o filtro do organograma corretamente
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
  idOrganograma = idOrganograma.id;

if(p_organograma){ p_organograma = p_organograma.sort{it} }


idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);

idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);


// Adiciona filtros obrigatórios
periodoIni = Datas.formatar(dataInicial,'dd/MM/yyyy')
periodoFim = Datas.formatar(dataFinal,'dd/MM/yyyy')
  periodo = ("Período de " + (dataInicial) + " a " + (dataFinal));

if(mostraLog){ imprimir "periodo: $periodo" }

dataInicial = Datas.formatar(dataInicial,'yyyy-MM-dd')
dataFinal = Datas.formatar(dataFinal,'yyyy-MM-dd')


if(p_entidadeId){ p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("") }

if(numeroAtoAutorizativo){ numeroAtoAutorizativo = numeroAtoAutorizativo.join(",") }

if(numeroAtoAbertura){ numeroAtoAbertura = numeroAtoAbertura.join(",") }

if(p_tipoCredito){ p_tipoCredito = p_tipoCredito.replace(",","','") }

if(origemCredito){ origemCredito = origemCredito.replace(",","','") }

if(p_numeroDespesa){ p_numeroDespesa = ("" + p_numeroDespesa).expressao(~/[\[\]]/).substituirPor("") }

if(p_natureza){ p_natureza = p_natureza.dividir(~/,/) }

if(p_organograma){ p_organograma = p_organograma.join(",") }

if(p_funcao){ p_funcao = p_funcao.join(",") }

if(p_subfuncao){ p_subfuncao = p_subfuncao.join(",") }

if(p_programa){ p_programa = p_programa.join(",") }

if(p_acao){ p_acao = p_acao.join(",") }


mapa = [:];
listaOrigens = [];
listaCreditos = [];
listaOrigensNI = [];
listaAssinaturas = [];
listaOrigemCreditos = [];
listaIdsAltOrcamentaria = [];


fonteCreditoPropOrcam = Dados.contabilidade.v1.creditoPropostaOrcamentaria; 
camposCreditoPropOrcam = "creditoOrcamentario.despesa.entidade(nome, id), creditoOrcamentario(id, valor, finalidade, dataSancao, situacao, via, tipo, motivo), propostaOrcamentaria.atoAutorizativo(numero, dataSancao, anoCriacao), propostaOrcamentaria.atoAbertura(numero, anoCriacao), propostaOrcamentaria(id, titulo, subtitulo, situacao, dataEnvioLegislativo, dataSancao, dataConclusao)," //-- nereu
camposCreditoPropOrcam += "creditoOrcamentario.despesa(numero), creditoOrcamentario.despesa.organograma(numero), creditoOrcamentario.despesa.programa(numero), creditoOrcamentario.despesa.funcao(numero), creditoOrcamentario.despesa.subfuncao(numero), creditoOrcamentario.despesa.acao(numero), creditoOrcamentario.despesa.natureza(numero)" //-- nereu


criterioCreditoPropOrcam = "(propostaOrcamentaria.dataSancao >= $dataInicial and propostaOrcamentaria.dataSancao <= $dataFinal)"
  
  if(p_entidadeId){ criterioCreditoPropOrcam += " and creditoOrcamentario.despesa.entidade.id in ($p_entidadeId)" }

  if(numeroAtoAutorizativo){ criterioCreditoPropOrcam += " and propostaOrcamentaria.atoAutorizativo.id in ($numeroAtoAutorizativo)" }
  
  if(numeroAtoAbertura){ criterioCreditoPropOrcam += " and propostaOrcamentaria.atoAbertura.id in ($numeroAtoAbertura)" }

  if(p_tipoCredito){ criterioCreditoPropOrcam += " and creditoOrcamentario.via in ('$p_tipoCredito')" }

  if(p_numeroDespesa){ criterioCreditoPropOrcam += " and creditoOrcamentario.despesa.numero in ($p_numeroDespesa)" }
  
  if(p_organograma){ criterioCreditoPropOrcam += " and creditoOrcamentario.despesa.organograma.id in ($p_organograma)" }
  
  if(p_funcao){ criterioCreditoPropOrcam += " and creditoOrcamentario.despesa.funcao.id in ($p_funcao)" }
  
  if(p_subfuncao){ criterioCreditoPropOrcam += " and creditoOrcamentario.despesa.subfuncao.id in ($p_subfuncao)" }
  
  if(p_programa){ criterioCreditoPropOrcam += " and creditoOrcamentario.despesa.programa.id in ($p_programa)" }
  
  if(p_acao){ criterioCreditoPropOrcam += " and creditoOrcamentario.despesa.acao.id in ($p_acao)" }

  if(p_natureza){
    criterioCreditoPropOrcam += " and (";
    percorrer(p_natureza){
      if(indice == 0){
        criterioCreditoPropOrcam += "creditoOrcamentario.despesa.natureza.numero like '$item%'"; 
      }else{
        criterioCreditoPropOrcam +=" or creditoOrcamentario.despesa.natureza.numero like '$item%'"; 
      }    
    }
    criterioCreditoPropOrcam += ")";
  }

ordenacaoCreditoPropOrcam = "creditoOrcamentario.despesa.entidade.id, propostaOrcamentaria.dataSancao"

if(mostraLog){ imprimir "criterioCreditoPropOrcam: $criterioCreditoPropOrcam" }

dadosCreditoPropOrcam = fonteCreditoPropOrcam.busca(campos: camposCreditoPropOrcam, 
                                                    criterio: criterioCreditoPropOrcam, 
                                                    ordenacao: ordenacaoCreditoPropOrcam)

for(itemCreditoPropOrcam in dadosCreditoPropOrcam){

if(mostraLog){ imprimir "itemCreditoPropOrcam: $itemCreditoPropOrcam" }

  nomeEntidade = itemCreditoPropOrcam.creditoOrcamentario.despesa.entidade.nome
  idAltOrcamentaria = itemCreditoPropOrcam.id
  dataPublicacao = itemCreditoPropOrcam.propostaOrcamentaria.dataSancao.formatar('dd/MM/yyyy')
  atoAutorizativo = itemCreditoPropOrcam.propostaOrcamentaria.atoAutorizativo.numero + "/" + itemCreditoPropOrcam.propostaOrcamentaria.atoAutorizativo.anoCriacao
  atoAbertura = itemCreditoPropOrcam.propostaOrcamentaria.atoAbertura.numero + "/" + itemCreditoPropOrcam.propostaOrcamentaria.atoAbertura.anoCriacao
  totalCredito = itemCreditoPropOrcam.creditoOrcamentario.valor
  
  //
            numDespesa = itemCreditoPropOrcam.creditoOrcamentario.despesa.numero;
            nroOrgao = itemCreditoPropOrcam.creditoOrcamentario.despesa.organograma.numero;
            nroPrograma = itemCreditoPropOrcam.creditoOrcamentario.despesa.programa.numero;
			nroFuncao = itemCreditoPropOrcam.creditoOrcamentario.despesa.funcao.numero;
			nroSubfuncao = itemCreditoPropOrcam.creditoOrcamentario.despesa.subfuncao.numero;
			nroAcao = itemCreditoPropOrcam.creditoOrcamentario.despesa.acao.numero;
			nroNatureza = itemCreditoPropOrcam.creditoOrcamentario.despesa.natureza.numero;
    

  gerDados = false;
  
  if(origemCredito){
      fonteOrigensCredOrcamVinculo = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
      camposOrigensCredOrcamVinculo = "creditoOrcamentario.id, origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento"
      criterioOrigensCredOrcamVinculo = "creditoOrcamentario.id in ($idAltOrcamentaria) and origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento in ('$origemCredito')"
     
        dadosOrigensCredOrcamVinculo = fonteOrigensCredOrcamVinculo.busca(campos: camposOrigensCredOrcamVinculo,
                                                                          criterio: criterioOrigensCredOrcamVinculo)

        for(itemOrigensCredOrcamVinculo in dadosOrigensCredOrcamVinculo){
  			listaIdsAltOrcamentaria << idAltOrcamentaria
            gerDados = true;
          	break
        }
  }else{
    listaIdsAltOrcamentaria << idAltOrcamentaria
    gerDados = true;
  }  
  
  if(gerDados){

    tipoCredito = ""
      switch(itemCreditoPropOrcam.creditoOrcamentario.via){
        case "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR": tipoCredito = "Crédito suplementar"
          break
        case "ABERTURA_CREDITO_ADICIONAL_ESPECIAL": tipoCredito = "Crédito especial"
          break
        case "ABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO": tipoCredito = "Crédito extraordinário"
          break
        case "REABERTURA_CREDITO_ADICIONAL_ESPECIAL": tipoCredito = "Reabertura de crédito especial"
          break
        case "REABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO": tipoCredito = "Reabertura de crédito extraord."
          break
        case "REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_ESPECIAL": tipoCredito = "Reab. suplem. de créd. especial"
          break
        case "REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_EXTRAORDINARIO": tipoCredito = "Reab. suplem. de créd. extraord."
          break
        case "REMANEJAMENTO_RECURSOS_ORCAMENTARIOS": tipoCredito = "Remanejamento"
          break
        case "TRANSPOSICAO_RECURSOS_ORCAMENTARIOS": tipoCredito = "Transposição"
          break
        case "TRANSFERENCIAS_RECURSOS_ORCAMENTARIOS": tipoCredito = "Transferência"
          break
        case "ALTERACAO_CLASSIFICATORIA": tipoCredito = "Alteração classificatória"
          break
        default: tipoCredito = "Não identificado"
      }
  
  chave = [ idAltOrcamentaria: idAltOrcamentaria ]
  
  if(mapa[chave]){
        mapa[chave] << [ nomeEntidade: mapa[chave].nomeEntidade,
                         dataPublicacao: mapa[chave].dataPublicacao,
                         atoAutorizativo: mapa[chave].atoAutorizativo,
                         atoAbertura: mapa[chave].atoAbertura,
                         tipoCredito: mapa[chave].tipoCredito,
                         totalCredito: mapa[chave].totalCredito + totalCredito,
            numDespesa: mapa[chave].numDespesa, 
            nroOrgao: mapa[chave].nroOrgao, 
			nroPrograma: mapa[chave].nroPrograma,
			nroFuncao: mapa[chave].nroFuncao,
			nroSubfuncao: mapa[chave].nroSubfuncao,
			nroAcao: mapa[chave].nroAcao,
			nroNatureza: mapa[chave].nroNatureza]
      }else{
        mapa[chave] = [ nomeEntidade: nomeEntidade,
                        dataPublicacao: dataPublicacao,
                        atoAutorizativo: atoAutorizativo,
                        atoAbertura: atoAbertura,
                        tipoCredito: tipoCredito,
                        totalCredito: totalCredito,
                        nomeEntidadeOrigem: "" ,
            numDespesa: numDespesa, 
            nroOrgao: nroOrgao, 
			nroPrograma: nroPrograma,
			nroFuncao: nroFuncao,
			nroSubfuncao: nroSubfuncao,
			nroAcao: nroAcao,
			nroNatureza: nroNatureza  
                     ]
      }
  }
}

listaIdsAltOrcamentaria = listaIdsAltOrcamentaria.unique();

if(mostraLog){ imprimir "listaIdsAltOrcamentaria: " + listaIdsAltOrcamentaria }

if(listaIdsAltOrcamentaria.size() > 0 ){

  for(ids in listaIdsAltOrcamentaria.collate(500)){

    idsAltOrcamentaria = ids.join(",");

      fonteRecCredOrcam = Dados.contabilidade.v1.recursos.creditosOrcamentarios;  
      camposRecCredOrcam = "creditoOrcamentario(id,dataSancao,situacao), creditoOrcamentario.despesa.entidade(id,nome), recursoVinculo(id,valor), recursoVinculo.recurso(id,numero,descricao,tipo,superavitFinanceiro), creditoOrcamentario.despesa(numero), creditoOrcamentario.despesa.organograma(numero), creditoOrcamentario.despesa.programa(numero), creditoOrcamentario.despesa.funcao(numero), creditoOrcamentario.despesa.subfuncao(numero), creditoOrcamentario.despesa.acao(numero), creditoOrcamentario.despesa.natureza(numero)" //-- nereu" 	  
//    camposRecCredOrcam = "creditoOrcamentario(id,dataSancao,situacao), creditoOrcamentario.despesa.entidade(id,nome), recursoVinculo(id,valor), recursoVinculo.recurso(id,numero,descricao,tipo,superavitFinanceiro)" 
//	  camposRecCredOrcam = camposRecCredOrcam + "creditoOrcamentario.despesa(numero), creditoOrcamentario.despesa.organograma(numero), creditoOrcamentario.despesa.programa(numero), creditoOrcamentario.despesa.funcao(numero), creditoOrcamentario.despesa.subfuncao(numero), creditoOrcamentario.despesa.acao(numero), creditoOrcamentario.despesa.natureza(numero)" //-- nereu
  

      criterioRecCredOrcam = "creditoOrcamentario.id in ($idsAltOrcamentaria)"

      ordenacaoRecCredOrcam = "creditoOrcamentario.despesa.entidade.id, creditoOrcamentario.id, recursoVinculo.recurso.numero"

      if(mostraLog){ imprimir "criterioRecCredOrcam: $criterioRecCredOrcam" }

      dadosRecCredOrcam = fonteRecCredOrcam.busca(campos: camposRecCredOrcam, 
                                                  criterio: criterioRecCredOrcam,
                                                  ordenacao: ordenacaoRecCredOrcam)

      for(itemRecCredOrcam in dadosRecCredOrcam){

        listaCreditos = [];
       
        idAltOrcamentaria = itemRecCredOrcam.creditoOrcamentario.id
        idRecursoCredito = itemRecCredOrcam.recursoVinculo.recurso.id
        recursoCredito = utilitarios.formatarCampo(mascaraRecurso, itemRecCredOrcam.recursoVinculo.recurso.numero) + " - " + itemRecCredOrcam.recursoVinculo.recurso.descricao
        valorCredito = itemRecCredOrcam.recursoVinculo.valor

		//--nereu 
		numDespesa = itemRecCredOrcam.creditoOrcamentario.despesa.numero 
		nroOrgao= itemRecCredOrcam.creditoOrcamentario.despesa.organograma.numero
		nroPrograma= itemRecCredOrcam.creditoOrcamentario.despesa.programa.numero
		nroFuncao= itemRecCredOrcam.creditoOrcamentario.despesa.funcao.numero
		nroSubfuncao= itemRecCredOrcam.creditoOrcamentario.despesa.subfuncao.numero
		nroAcao= itemRecCredOrcam.creditoOrcamentario.despesa.acao.numero
		nroNatureza= itemRecCredOrcam.creditoOrcamentario.despesa.natureza.numero		


        chave = [ idAltOrcamentaria: idAltOrcamentaria ]

        if(mapa[chave]){

          if(mapa[chave].listaCreditos){

            listaCreditos = mapa[chave].listaCreditos

            listaCreditos << [ idRecursoCredito: idRecursoCredito,
                               recursoCredito: recursoCredito, 
                               valorCredito: valorCredito,
			numDespesa: numDespesa, 
            nroOrgao: nroOrgao, 
			nroPrograma: nroPrograma,
			nroFuncao: nroFuncao,
			nroSubfuncao: nroSubfuncao,
			nroAcao: nroAcao,
			nroNatureza: nroNatureza] //--nereu
							   
	
              mapa[chave] << [ listaCreditos: listaCreditos ]

          }else{

            listaCreditos << [ idRecursoCredito: idRecursoCredito,
                               recursoCredito: recursoCredito, 
                               valorCredito: valorCredito,
			numDespesa: numDespesa, 
            nroOrgao: nroOrgao, 
			nroPrograma: nroPrograma,
			nroFuncao: nroFuncao,
			nroSubfuncao: nroSubfuncao,
			nroAcao: nroAcao,
			nroNatureza: nroNatureza] //--nereu
							   
		
            mapa[chave] << [ listaCreditos: listaCreditos ]
            
            }
		 }
      } // FIM DA ITERAÇÃO NA FONTE DE RECURSOS CRÉDITOS


    // FAZENDO A BUSCAR DAS ORIGENS DOS CRÉDITOS DE FORMA DIFERENCIADA, QUANDO NÃO HÁ FILTRO POR ENTIDADE
    if(consolidado == "S" || (consolidado == "N" && p_entidadeId == "")){

      // Faz a busca das origens quando não existe recurso vinculado
      fonteOrigensCredOrcamVinculo = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
      camposOrigensCredOrcamVinculo = "valor, id, tipo, motivo, creditoOrcamentario(id,valor,finalidade,dataSancao,via), despesa.entidade(id,nome),"
      camposOrigensCredOrcamVinculo += " origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario(enquadramento, descricao, id)," 
   	  camposOrigensCredOrcamVinculo += " creditoOrcamentario.despesa.numero" //-- nereu

      criterioOrigensCredOrcamVinculo = "creditoOrcamentario.id in ($idsAltOrcamentaria)"

        if(origemCredito){
          criterioOrigensCredOrcamVinculo += " and origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento in ('$origemCredito')"
        }

      if(mostraLog){ imprimir "criterioOrigensCredOrcamVinculo: $criterioOrigensCredOrcamVinculo" }


        ordenacaoOrigensCredOrcamVinculo = "creditoOrcamentario.despesa.entidade.id, creditoOrcamentario.id"

        dadosOrigensCredOrcamVinculo = fonteOrigensCredOrcamVinculo.busca(campos: camposOrigensCredOrcamVinculo,
                                                                          criterio: criterioOrigensCredOrcamVinculo,
                                                                          ordenacao: ordenacaoOrigensCredOrcamVinculo)

        for(itemOrigensCredOrcamVinculo in dadosOrigensCredOrcamVinculo){

          if(itemOrigensCredOrcamVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento in ["OPERACAO_CREDITO","RECURSOS_ORIUNDOS_CREDITO"] == false){

            listaOrigemCreditos << itemOrigensCredOrcamVinculo.id

          }else{

              listaOrigens = []

                idAltOrcamentaria = itemOrigensCredOrcamVinculo.creditoOrcamentario.id
                recursoOrigem = " - "
                idRecursoOrigem = 0
                valorOrigem = itemOrigensCredOrcamVinculo.valor
                nomeEntidadeOrigem = itemOrigensCredOrcamVinculo.despesa?.entidade?.nome?:"Não identificada"
       // Origem
                numDespesaOr = itemOrigensCredOrcamVinculo.creditoOrcamentario.despesa.numero

                tipoOrigem = ""
                switch(itemOrigensCredOrcamVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento){
                  case "ANULACAO_DOTACAO": tipoOrigem = "Anulação de dotação"
                    break
                  case "EXCESSO_ARRECADACAO": tipoOrigem = "Excesso de arrecadação"
                    break
                  case "OPERACAO_CREDITO": tipoOrigem = "Operação de crédito"
                    break
                  case "RECURSOS_ORIUNDOS_CREDITO": tipoOrigem = "Veto, emenda ou rejeição"
                    break
                  case "SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR": tipoOrigem = "Superávit financeiro"
                    break
                  case "RESERVA_CONTINGENCIA": tipoOrigem = "Reserva de contingência"
                    break
                  default: tipoOrigem = "Não identificado"
                }


              chave = [ idAltOrcamentaria: idAltOrcamentaria ]

                if(mapa[chave]){

                  if(mapa[chave].listaOrigens){

                    listaOrigens = mapa[chave].listaOrigens

                    listaOrigens << [ tipoOrigem: tipoOrigem, 
                                      idRecursoOrigem: idRecursoOrigem,
                                      recursoOrigem: recursoOrigem, 
                                      valorOrigem: valorOrigem,
            numDespesaOr: numDespesaOr]

                      mapa[chave] << [ listaOrigens: listaOrigens,
                                       nomeEntidadeOrigem: nomeEntidadeOrigem ]

                  }else{

                    listaOrigens << [ tipoOrigem: tipoOrigem, 
                                      idRecursoOrigem: idRecursoOrigem,
                                      recursoOrigem: recursoOrigem, 
                                      valorOrigem: valorOrigem,
            numDespesaOr: numDespesaOr]

                    mapa[chave] << [ listaOrigens: listaOrigens,
                                     nomeEntidadeOrigem: nomeEntidadeOrigem ]

                    }

                }

            }

          } //FIM DO PERCORRER dadosOrigensCredOrcamVinculo

      } // FIM DA CONDICAO PARA CONSOLIDADO/ENTIDADE INFORMADAS NOS PARAMETROS

  } // Fim do for collate

} // Fecha a condição de listaIdsAltOrcamentaria



// FAZENDO A BUSCAR DAS ORIGENS DOS CRÉDITOS DE FORMA DIFERENCIADA, QUANDO HÁ FILTRO POR ENTIDADE
if(p_entidadeId){

  // Faz a busca das origens quando não existe recurso vinculado
  fonteOrigensCredOrcamVinculo = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
  camposOrigensCredOrcamVinculo = "valor, id, tipo, motivo, creditoOrcamentario(id,valor,finalidade,dataSancao,via), despesa.entidade(id,nome),"
  camposOrigensCredOrcamVinculo += " origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario(enquadramento, descricao, id)"
 // camposOrigensCredOrcamVinculo += " creditoOrcamentario.despesa.numero"
  criterioOrigensCredOrcamVinculo = "(creditoOrcamentario.dataSancao >= $dataInicial and creditoOrcamentario.dataSancao <= $dataFinal)" /*and despesa.entidade.id in ($p_entidadeId)*/
  criterioOrigensCredOrcamVinculo += " and creditoOrcamentario.id in ($idsAltOrcamentaria)"
  
    if(origemCredito){ criterioOrigensCredOrcamVinculo += " and origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento in ('$origemCredito')" }

    //if(numeroAtoAutorizativo){ criterioOrigensCredOrcamVinculo += " and propostaOrcamentaria.atoAutorizativo.id in ($numeroAtoAutorizativo)" }
    //if(numeroAtoAbertura){ criterioOrigensCredOrcamVinculo += " and propostaOrcamentaria.atoAbertura.id in ($numeroAtoAbertura)" }

    if(p_tipoCredito){ criterioOrigensCredOrcamVinculo += " and creditoOrcamentario.via in ('$p_tipoCredito')" }

    if(p_numeroDespesa){ criterioOrigensCredOrcamVinculo += " and creditoOrcamentario.despesa.numero in ($p_numeroDespesa)" }
    
    if(p_organograma){ criterioOrigensCredOrcamVinculo += " and creditoOrcamentario.despesa.organograma.id in ($p_organograma)" }
    
    if(p_funcao){ criterioOrigensCredOrcamVinculo += " and creditoOrcamentario.despesa.funcao.id in ($p_funcao)" }
    
    if(p_subfuncao){ criterioOrigensCredOrcamVinculo += " and creditoOrcamentario.despesa.subfuncao.id in ($p_subfuncao)" }
    
    if(p_programa){ criterioOrigensCredOrcamVinculo += " and creditoOrcamentario.despesa.programa.id in ($p_programa)" }
    
    if(p_acao){ criterioOrigensCredOrcamVinculo += " and creditoOrcamentario.despesa.acao.id in ($p_acao)" }

    if(p_natureza){
      criterioOrigensCredOrcamVinculo += " and (";
      percorrer(p_natureza){
        if(indice == 0){
          criterioOrigensCredOrcamVinculo += "creditoOrcamentario.despesa.natureza.numero like '$item%'"; 
        }else{
          criterioOrigensCredOrcamVinculo +=" or creditoOrcamentario.despesa.natureza.numero like '$item%'"; 
        }    
      }
      criterioOrigensCredOrcamVinculo += ")";
    }

  if(mostraLog){ imprimir "criterioOrigensCredOrcamVinculo: $criterioOrigensCredOrcamVinculo" }


  ordenacaoOrigensCredOrcamVinculo = "creditoOrcamentario.despesa.entidade.id, creditoOrcamentario.id"

  dadosOrigensCredOrcamVinculo = fonteOrigensCredOrcamVinculo.busca(campos: camposOrigensCredOrcamVinculo,
                                                                    criterio: criterioOrigensCredOrcamVinculo,
                                                                    ordenacao: ordenacaoOrigensCredOrcamVinculo)

  for(itemOrigensCredOrcamVinculo in dadosOrigensCredOrcamVinculo){

    if(itemOrigensCredOrcamVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento in ["OPERACAO_CREDITO","RECURSOS_ORIUNDOS_CREDITO"] == false){

      listaOrigemCreditos << itemOrigensCredOrcamVinculo.id

    }else{

      listaOrigens = []

        idAltOrcamentaria = itemOrigensCredOrcamVinculo.creditoOrcamentario.id
        recursoOrigem = " - "
        idRecursoOrigem = 0
        valorOrigem = itemOrigensCredOrcamVinculo.valor
        nomeEntidadeOrigem = itemOrigensCredOrcamVinculo.despesa?.entidade?.nome?:"Não identificada"
        // Origem
        //numDespesaOr = itemOrigensCredOrcamVinculo.creditoOrcamentario.despesa.numero

        tipoOrigem = ""
        switch(itemOrigensCredOrcamVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento){
          case "ANULACAO_DOTACAO": tipoOrigem = "Anulação de dotação"
            break
          case "EXCESSO_ARRECADACAO": tipoOrigem = "Excesso de arrecadação"
            break
          case "OPERACAO_CREDITO": tipoOrigem = "Operação de crédito"
            break
          case "RECURSOS_ORIUNDOS_CREDITO": tipoOrigem = "Veto, emenda ou rejeição"
            break
          case "SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR": tipoOrigem = "Superávit financeiro"
            break
          case "RESERVA_CONTINGENCIA": tipoOrigem = "Reserva de contingência"
            break
          default: tipoOrigem = "Não identificado"
        }


      chave = [ idAltOrcamentaria: idAltOrcamentaria ]

        if(mapa[chave]){

          if(mapa[chave].listaOrigens){

            listaOrigens = mapa[chave].listaOrigens

            listaOrigens << [ tipoOrigem: tipoOrigem, 
                              idRecursoOrigem: idRecursoOrigem,
                              recursoOrigem: recursoOrigem, 
                              valorOrigem: valorOrigem]

              mapa[chave] << [ listaOrigens: listaOrigens,
                               nomeEntidadeOrigem: nomeEntidadeOrigem ]

          }else{

            listaOrigens << [ tipoOrigem: tipoOrigem, 
                              idRecursoOrigem: idRecursoOrigem,
                              recursoOrigem: recursoOrigem, 
                              valorOrigem: valorOrigem]

            mapa[chave] << [ listaOrigens: listaOrigens,
                             nomeEntidadeOrigem: nomeEntidadeOrigem ]

            }

        }else{ // CRIA A ORIGEM SEM VINCULO COM O CRÉDITO ORCAMENTÁRIO

            listaOrigens << [ tipoOrigem: tipoOrigem, 
                              idRecursoOrigem: idRecursoOrigem,
                              recursoOrigem: recursoOrigem, 
                              valorOrigem: valorOrigem]

            mapa[chave] = [ nomeEntidade: "", //"Não identificada"
                            dataPublicacao: itemOrigensCredOrcamVinculo.creditoOrcamentario.dataSancao.formatar('dd/MM/yyyy'),
                            atoAutorizativo: "",
                            atoAbertura: "",
                            tipoCredito: "",
                            totalCredito: 0.00,
                            nomeEntidadeOrigem: itemOrigensCredOrcamVinculo.despesa.entidade.nome,
                            listaOrigens: listaOrigens ]

        }

      } // FIM DO ELSE PARA O ENQUADRAMENTO

    } //FIM DO PERCORRER NA FONTE dadosOrigensCredOrcamVinculo

} // FIM DA CONDICAO DA ENTIDADE 

imprimir "listaOrigemCreditos: " + listaOrigemCreditos

// ELIMINANDO REGISTROS DUPLICADOS
listaOrigemCreditos = listaOrigemCreditos.unique();
if(mostraLog){ imprimir "listaOrigemCreditos: " + listaOrigemCreditos }


if(listaOrigemCreditos.size() > 0 ){

  for(ids in listaOrigemCreditos.collate(500)){

    idOrigensCreditos = ids.join(",");

imprimir "idOrigensCreditos: " + idOrigensCreditos
    
    fonteOrigensCredOrcam = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;
    camposOrigensCredOrcam = "origemCreditoOrcamentarioVinculo(id,valor,tipo,motivo), origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario(descricao,enquadramento),"
    camposOrigensCredOrcam += " recursoVinculo(valor), recursoVinculo.recurso(id,numero,descricao,tipo,id), origemCreditoOrcamentarioVinculo.creditoOrcamentario(id,dataSancao), origemCreditoOrcamentarioVinculo.despesa.entidade(id,nome),"
    camposOrigensCredOrcam += " origemCreditoOrcamentarioVinculo.despesa.numero, origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.organograma(numero), origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.programa(numero), origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.funcao(numero), origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.subfuncao(numero), origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.acao(numero), origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.natureza(numero)" //-- nereu
    //criterioOrigensCredOrcam = "origemCreditoOrcamentarioVinculo.creditoOrcamentario.id in ($idsAltOrcamentaria)"
    criterioOrigensCredOrcam = "origemCreditoOrcamentarioVinculo.id in ($idOrigensCreditos)"

      if(origemCredito){
        criterioOrigensCredOrcam += " and origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento in ('$origemCredito')"
      }
/*
      if(p_entidadeId){
        criterioOrigensCredOrcam += " and origemCreditoOrcamentarioVinculo.despesa.entidade.id in ($p_entidadeId)"
      }
*/
    ordenacaoOrigensCredOrcam = "origemCreditoOrcamentarioVinculo.despesa.entidade.id, origemCreditoOrcamentarioVinculo.creditoOrcamentario.id, recursoVinculo.recurso.numero"

    if(mostraLog){ imprimir "criterioOrigensCredOrcam: $criterioOrigensCredOrcam" }


    dadosOrigensCredOrcam = fonteOrigensCredOrcam.busca(campos: camposOrigensCredOrcam,
                                                        criterio: criterioOrigensCredOrcam,
                                                        ordenacao: ordenacaoOrigensCredOrcam)

    for(itemOrigensCredOrcam in dadosOrigensCredOrcam){

      listaOrigens = []

      idAltOrcamentaria = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.creditoOrcamentario.id
      recursoOrigem = utilitarios.formatarCampo(mascaraRecurso, itemOrigensCredOrcam.recursoVinculo.recurso.numero) + " - " + itemOrigensCredOrcam.recursoVinculo.recurso.descricao
      idRecursoOrigem = itemOrigensCredOrcam.recursoVinculo.recurso.id
      valorOrigem = itemOrigensCredOrcam.recursoVinculo.valor
      nomeEntidadeOrigem = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo?.despesa?.entidade?.nome?:"Não identificada"
      // Origem
        numDespesaOr = itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.despesa.numero

      tipoOrigem = ""
      switch(itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento) {
        case "ANULACAO_DOTACAO": tipoOrigem = "Anulação de dotação"
          break
        case "EXCESSO_ARRECADACAO": tipoOrigem = "Excesso de arrecadação"
          break
        case "OPERACAO_CREDITO": tipoOrigem = "Operação de crédito"
          break
        case "RECURSOS_ORIUNDOS_CREDITO": tipoOrigem = "Veto, emenda ou rejeição"
          break
        case "SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR": tipoOrigem = "Superávit financeiro"
          break
        case "RESERVA_CONTINGENCIA": tipoOrigem = "Reserva de contingência"
          break
        default: tipoOrigem = "Não identificado"
      }

    chave = [idAltOrcamentaria: idAltOrcamentaria]

    if(mapa[chave]){

      if(mapa[chave].listaOrigens){

        listaOrigens = mapa[chave].listaOrigens

        listaOrigens << [ tipoOrigem: tipoOrigem, 
                          idRecursoOrigem: idRecursoOrigem,
                          recursoOrigem: recursoOrigem, 
                          valorOrigem: valorOrigem,
            numDespesaOr: numDespesaOr]

          mapa[chave] << [ listaOrigens: listaOrigens,
                           nomeEntidadeOrigem: nomeEntidadeOrigem ]

      }else{

        listaOrigens << [ tipoOrigem: tipoOrigem, 
                          idRecursoOrigem: idRecursoOrigem,
                          recursoOrigem: recursoOrigem, 
                          valorOrigem: valorOrigem,
            numDespesaOr: numDespesaOr ]

        mapa[chave] << [ listaOrigens: listaOrigens,
                         nomeEntidadeOrigem: nomeEntidadeOrigem ]

        }

      }else{ // CRIA A ORIGEM SEM VINCULO COM O CRÉDITO ORCAMENTÁRIO

            listaOrigens << [ tipoOrigem: tipoOrigem, 
                              idRecursoOrigem: idRecursoOrigem,
                              recursoOrigem: recursoOrigem, 
                              valorOrigem: valorOrigem,
            numDespesaOr: numDespesaOr]

            mapa[chave] = [ nomeEntidade: "", //"Não identificada"
                            dataPublicacao: itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao.formatar('dd/MM/yyyy'),
                            atoAutorizativo: "",
                            atoAbertura: "",
                            tipoCredito: "",
                            totalCredito: 0.00,
                            nomeEntidadeOrigem: itemOrigensCredOrcam.origemCreditoOrcamentarioVinculo?.despesa?.entidade?.nome?:"Não identificada",
                            listaOrigens: listaOrigens ]

      }

    } // FIM DA ITERAÇÃO NA FONTE DE DADOS

  } // Fim do for collate

} // Fecha a condição de listaOrigemCreditos


/*LISTA ASSINATURAS*/
listaAssinaturas = [];
  listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: null)


if(mostraLog){
  imprimir "===============INICIO - MAPA DO DADOS==============="
  imprimir "mapa: " + mapa
  imprimir "===============FIM - MAPA DO DADOS==============="
}

imprimir "numDespesaOr: " + listaOrigens

if((p_recursoCredito == null || p_recursoCredito == nulo) && (p_recursoOrigem == null || p_recursoOrigem == nulo)){

    // INSERIR SEM FILTRO POR RECURSO
      mapa.each{ chave, valor ->
      if(mostraLog){ imprimir "mapa: $chave - $valor"}

      listaOrigensNI = []

      // Retorna os resultados gerados na coleção
      fonte.inserirLinha([ nomeEntidade: (valor.nomeEntidade ? valor.nomeEntidade : "Não identificada"),
                           idAltOrcamentaria: chave.idAltOrcamentaria,
                           dataPublicacao: valor.dataPublicacao,
                           atoAbertura: valor.atoAbertura,                          
                           atoAutorizativo: valor.atoAutorizativo,
                           tipoCredito: valor.tipoCredito,
                           listaCreditos: valor.listaCreditos,
                           totalCredito: valor.totalCredito,
                           nomeEntidadeOrigem: (valor.nomeEntidadeOrigem ? valor.nomeEntidadeOrigem : valor.nomeEntidade),
                           //listaOrigens: (valor.listaOrigens ? valor.listaOrigens : (listaOrigensNI << [tipoOrigem : "Não identificada", recursoOrigem: "", valorOrigem: valor.totalCredito]) ),
                           listaOrigens: (p_entidadeId ? (valor.listaOrigens ? valor.listaOrigens : listaOrigensNI) : (valor.listaOrigens ? valor.listaOrigens : (listaOrigensNI << [tipoOrigem : "Não identificada", recursoOrigem: "", valorOrigem: valor.totalCredito]) ) ),
                           //totalOrigens : (valor.listaOrigens ? valor.listaOrigens.valorOrigem.sum() : valor.totalCredito),
                           totalOrigens : (p_entidadeId ? (valor.listaOrigens ? valor.listaOrigens.valorOrigem.sum() : 0.00) : (valor.listaOrigens ? valor.listaOrigens.valorOrigem.sum() : valor.totalCredito) ),
                           listaAssinaturas: listaAssinaturas,
                           
						   //--nereu
						   numDespesa: valor.numDespesa,   //-- contido na lista
						   nroOrgao: valor.nroOrgao,
						   nroPrograma: valor.nroPrograma,
						   nroFuncao: valor.nroFuncao,
						   nroSubfuncao: valor.nroSubfuncao,
					       nroAcao: valor.nroAcao,
						   nroNatureza: valor.nroNatureza]);
        
       
      } // FIM DO INSERIR SEM FILTRO POR RECURSO

}else{

      mapa.each{ chave, valor ->
        if(mostraLog){ imprimir "mapa: $chave - $valor"}

        listaOrigensNI = []

        if(p_recursoCredito){

          percorrer(p_recursoCredito){ item ->

            lista = valor.listaCreditos
			
            idCredito = lista.idRecursoCredito
			numDespesa = lista.numDespesa

            percorrer(idCredito){ itIdCredito ->

            if("$item" == "$itIdCredito"){
              // Retorna os resultados gerados na coleção
              fonte.inserirLinha([ nomeEntidade: valor.nomeEntidade,
                                   idAltOrcamentaria: chave.idAltOrcamentaria,
                                   dataPublicacao: valor.dataPublicacao,
                                   atoAbertura: valor.atoAbertura,
                                 
                                   atoAutorizativo: valor.atoAutorizativo,
                                   tipoCredito: valor.tipoCredito,
                                   listaCreditos: valor.listaCreditos,
                                   totalCredito: valor.totalCredito,
                                   nomeEntidadeOrigem: (valor.nomeEntidadeOrigem ? valor.nomeEntidadeOrigem : valor.nomeEntidade),
                                   //listaOrigens: (valor.listaOrigens ? valor.listaOrigens : (listaOrigensNI << [tipoOrigem : "Não identificada", recursoOrigem: "", valorOrigem: valor.totalCredito]) ),
                                   listaOrigens:  (p_entidadeId ? (valor.listaOrigens ? valor.listaOrigens : listaOrigensNI) : (valor.listaOrigens ? valor.listaOrigens : (listaOrigensNI << [tipoOrigem : "Não identificada", recursoOrigem: "", valorOrigem: valor.totalCredito]) ) ),
                                   //totalOrigens : (valor.listaOrigens ? valor.listaOrigens.valorOrigem.sum() : valor.totalCredito),
                                   totalOrigens : (p_entidadeId ? (valor.listaOrigens ? valor.listaOrigens.valorOrigem.sum() : 0.00) : (valor.listaOrigens ? valor.listaOrigens.valorOrigem.sum() : valor.totalCredito) ),
                                   listaAssinaturas: listaAssinaturas,
            numDespesaOr: valor.numDespesaOr]);
						   
              }

            } // FIM DO PERCORRER idCredito

          } // FIM DO PERCORRER p_recursoCredito

        } //FIM DA CONDICAO p_recursoCredito


        
        if(p_recursoOrigem && valor.listaOrigens){

          percorrer(p_recursoOrigem){ item ->

            lista = valor.listaOrigens
            idOrigem = lista.idRecursoOrigem

            percorrer(idOrigem){ itIdOrigem ->

              if("$item" == "$itIdOrigem"){
                // Retorna os resultados gerados na coleção
                fonte.inserirLinha([ nomeEntidade: valor.nomeEntidade,
                                     idAltOrcamentaria: chave.idAltOrcamentaria,
                                     dataPublicacao: valor.dataPublicacao,
                                     atoAbertura: valor.atoAbertura,
                                     
                                     atoAutorizativo: valor.atoAutorizativo,
                                     tipoCredito: valor.tipoCredito,
                                     listaCreditos: valor.listaCreditos,
                                     totalCredito: valor.totalCredito,
                                     listaOrigens: valor.listaOrigens,
                                     nomeEntidadeOrigem: (valor.nomeEntidadeOrigem ? valor.nomeEntidadeOrigem : valor.nomeEntidade),
                                     totalOrigens : (valor.listaOrigens ? valor.listaOrigens.valorOrigem.sum() : valor.totalCredito),
                                     listaAssinaturas: listaAssinaturas,
            numDespesaOr: valor.numDespesaOr]); 
							 
              }

            } // FIM DO PERCORRER idOrigem

          } // FIM DO PERCORRER p_recursoOrigem

        } //FIM DA CONDICAO p_recursoOrigem

      } // FIM DA ITERACAO NO MAPA

}

retornar fonte;