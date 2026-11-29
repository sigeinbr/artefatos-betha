   // importando um componente
   utilitarios = Scripts.utilitarios_contabil_cloud.importar();
   def siaficIdentificacao = utilitarios.siaficIdentificacao()

   def descquebra = { quebra ->
      desc = ""
      switch (quebra) {
         case "QO_N1" : desc = "Organograma Nível 1"; break;
         case "QO_N2": desc = "Organograma Nível 2"; break;
         case "QF": desc = "Função"; break;
         case "QS": desc = "Subfunção"; break;
         case "QA": desc = "Ação" ; break;
         case "QP": desc = "Programa"; break;
         case "QE": desc = "Entidade"; break ;
         case "QNPO": desc = "Natureza da despesa (LOA)"; break;
         case "QNPE": desc = "Natureza da despesa (Executada)"; break;
         case "QRO": desc = "Recurso (LOA)"; break;
         case "QRE": desc = "Recurso (Executado)"; break;
         case "QC" : desc = "Credor"; break;
         case "QI" : desc = "Identificador"; break;
         case "QD" : desc = "Número Despesa"; break;
         case "QDT" : desc = "Data"; break;
         case "QTP" : desc = "Tipo"; break;
      }
      return desc
   }

   def defineQuebra = { p_p_quebra,params ->
      quebra = []
      switch (p_p_quebra) {
         case "QO_N1":
               numeroFormatado = utilitarios.formatarCampo(params.mascaraOrganograma, params.numOrganogramaPai)
               quebra = [
                     quebra : numeroFormatado,
                     descricao : params.descOrganogramaPai
               ]
               break; //Quebra por - Organograma Primiero Nivel
         case "QO_N2":
               numeroFormatado = utilitarios.formatarCampo(params.mascaraOrganograma, params.numOrganograma)
               quebra = [
                     quebra : numeroFormatado ,
                     descricao : params.descOrganograma
               ]
               break; //Quebra por - Organograma Segundo Nivel
         case "QF":
               quebra = [
                     quebra : params.numFuncao,
                     descricao : params.descFuncao
               ]
               break; //Quebra por  - Função
         case "QS":
               quebra = [
                     quebra : params.numSubFuncao,
                     descricao : params.descSubFuncao
               ]
               break; //Quebra por  - Subfunção
         case "QA":
               quebra = [
                     quebra : params.numAcao,
                     descricao : params.descAcao
               ]
               break; //Quebra por  - Ação
         case "QP":
               quebra = [
                     quebra : params.numPrograma,
                     descricao : params.descPrograma
               ]
               break; //Quebra por - Programa
         case "QE":
               quebra = [
                     quebra : params.entidadeNumero,
                     descricao : params.entidadeDespesa
               ]
               break; //Quebra por  - Entidade
         case "QNPO":
               numeroFormatado = utilitarios.formatarCampo(params.mascaraNaturezaDespesa, params.numNaturezaDesp)
               quebra = [
                     quebra : numeroFormatado,
                     descricao : params.descNaturezaDesp
               ]
               break; //Quebra por - Natureza da despesa (LOA)
         case "QNPE":
               numeroFormatado = utilitarios.formatarCampo(params.mascaraNaturezaDespesa, params.numNaturezaEmp)
               quebra = [
                     quebra : numeroFormatado,
                     descricao : params.descNaturezaEmp
               ]
               break; //Quebra por - Natureza da despesa (Executada)
         case "QRO":
               numeroFormatado = utilitarios.formatarCampo(params.mascaraRecurso, params.numRecurso)
               quebra = [
                     quebra : numeroFormatado,
                     descricao : params.descRecurso
               ]
               break; //Quebra por  - Recurso (LOA)
         case "QRE":
               numeroFormatado = utilitarios.formatarCampo(params.mascaraRecurso, params.numRecurso.replace(".",""))
               quebra = [
                     quebra : numeroFormatado,
                     descricao : params.descRecurso
               ]
               // imprimir "utilitarios.formatarCampo($params.mascaraRecurso, $params.numRecurso)"
               // imprimir "Quebra : $quebra"
               break; //Quebra por  - Recurso (Executado)
         case "QC":
               quebra = [
                     quebra : params.nomeCredor,
                     descricao : ""
               ]
               break; //Quebra por  - Credor
         case "QI":
               quebra = [
                     quebra : params.identificador,
                     descricao : "Identificador"
               ]
               break; //Quebra por  - Identificador do empenho
         case "QD":
               quebra = [
                     quebra : params.numDespesa,
                     descricao : "Número da Despesa"
               ]
               break; //Quebra por  - Despesa
         case "QDT":
               quebra = [
                     quebra : params.data,
                     descricao : "Data"
               ]
               break; //Quebra por  - Data
         case "QTP":
               quebra = [
                     quebra : params.tipoEmp,
                     descricao : "Tipo Empenho"
               ]
               break; //Quebra por  - Tipo do empenho
      }
      return quebra
   }


   // função para pegar os dados de comprovantes e de retenções
   def GET_COMPRO_RET = { param -> 
   def mapLiq = [:]
   def fonteLiq = Dados.contabilidade.v1.liquidacoesEmpenhos 
   def camposFonte = "empenho.id,id,numeroCadastro.numero,valor,data,exercicio.ano"
   def criterioFonte = "exercicio.ano = $param.exercicio"
   if(!param.entidades.isEmpty()){
      criterioFonte += " and entidade.id in (${param.entidades.join(',')})"
   }
   fonteLiq = fonteLiq.busca(campos : camposFonte , criterio : criterioFonte)
   fonteLiq.groupBy({it.empenho.id}).collect{ emp,liquidacao -> 
      def liq = [:]
      for(it in liquidacao){
         if(param.tipoData == "MOVIMENTACAO"){ // se for movimentação
         if(!(it.data >= param.datas[0] && it.data <= param.datas[1])){
            continue;
         }
         }
         liq[it.id] = [
         numero : it.numeroCadastro.numero,
         valor : it.valor,
         data : it.data,
         comprovantes :[] ,
         retencoes : []
         ]
      }
      if(!liq.isEmpty()){
         mapLiq[emp] = [liquidacoes : liq]
      }
   }
   // busca todos os ids de liquidação necessarios para acessar os comprovantes e retenções
   def listLiquidacoesId = []
   for(i in mapLiq.values()){
      for(y in i.values()){
         listLiquidacoesId += y.keySet()
      }
   }

   for(i in listLiquidacoesId.collate(500)){
      // comprovantes das liquidações
      def fonteComprovante = Dados.contabilidade.v1.comprovantesLiquidacoes    
      camposFonte  = "comprovanteVinculo.comprovante(numero,serie,data,valor,valorDesconto,valorLiquido),comprovanteVinculo.comprovante.tipo.descricao,"
      camposFonte += "comprovanteVinculo.comprovante.credor.nome,"
      camposFonte += "liquidacao.id,liquidacao.empenho.id"
      criterioFonte = "liquidacao.id in (${i.join(',')})"
      for(ln in fonteComprovante.busca(campos : camposFonte , criterio : criterioFonte)){
         def result = mapLiq[ln.liquidacao.empenho.id].liquidacoes[ln.liquidacao.id].comprovantes 
         result << [
               numero : ln.comprovanteVinculo.comprovante.numero,
               data : ln.comprovanteVinculo.comprovante.data.formatar('dd/MM/yyyy'),
               credor : ln.comprovanteVinculo.comprovante.credor.nome?:"" ,
               valor : ln.comprovanteVinculo.comprovante.valor
         ]
      }
      // retenções das liquidações   
      def fonteRetencoes = Dados.contabilidade.v1.retencoes.liquidacoes 
      camposFonte = "retencaoVinculo.retencaoExercicio.retencao.descricao,retencaoVinculo.valor,liquidacao.id,liquidacao.empenho.id"
      for(ln in fonteRetencoes.busca(campos : camposFonte , criterio : criterioFonte)){
         def result = mapLiq[ln.liquidacao.empenho.id].liquidacoes[ln.liquidacao.id].retencoes 
         result << [
               retencao : ln.retencaoVinculo.retencaoExercicio.retencao.descricao,
               valor : ln.retencaoVinculo.valor
         ]
      }
   }
   return mapLiq
   }


   // array de assinturas
   listaAssinaturas = [];
   // funcao para criação da assintura
   geraAssinatura = { codigoAssinatura ->
      listaAssinaturas = []
      // verifica se temos assintura no parâmetro
      if (codigoAssinatura != null){
         criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura";
      }else{
         criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
      }
   //  imprimir "criteriosAssinantes : " + criteriosAssinantes
      // acessa fonte de assintura
      camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento)";
      ordenacaoAssinantes = "assinante.ordem asc";
      assinantes = Dados.contabilidade
               .v1
               .assinatura
               .busca(criterio: criteriosAssinantes,
                     campos: camposAssinantes,
                     ordenacao: ordenacaoAssinantes);

      for(a in assinantes) {
         listaAssinaturas << [
                  nome: a.assinante.nome,
                  cpf: a.assinante.cpfFormatado,
                  funcao: a.assinante.funcao,
                  complemento: a.assinante.complemento
         ];
      }
   //  imprimir "listaAssinaturas 1 : " + listaAssinaturas
      return listaAssinaturas
   }

   // criando esquema
   esquema = [
   quebra: Esquema.caracter,
   descricaoQuebra: Esquema.caracter,
   segundaQuebra: Esquema.caracter,
   descricaoSegundaQuebra: Esquema.caracter,
   terceiraQuebra: Esquema.caracter,
   descricaoTerceiraQuebra: Esquema.caracter,
   isPrimeiraQuebra : Esquema.caracter,
   isSegundaQuebra : Esquema.caracter,
   isTerceiraQuebra : Esquema.caracter,
   q1 : Esquema.caracter,
   q2 : Esquema.caracter,
   q3 : Esquema.caracter,
   idEntidade : Esquema.caracter,
   nomeEntidade : Esquema.caracter,
   numeroEmpenho : Esquema.inteiro,
   anoEmpenho : Esquema.caracter,
   tipoEmpenho : Esquema.caracter,
   numProcesso : Esquema.caracter,
   anoProcesso : Esquema.caracter,
   proc: Esquema.caracter,
   SF: Esquema.caracter,
   especificacao : Esquema.caracter,
   data : Esquema.data,
   numContaCredor : Esquema.caracter,
   digContaCredor : Esquema.caracter,
   ContaCredor: Esquema.caracter,
   numFuncao : Esquema.caracter,
   numSubfuncao : Esquema.caracter,
   numPrograma : Esquema.caracter,
   numFuncional: Esquema.caracter,
   numRecurso : Esquema.caracter,
   numAcao : Esquema.caracter,
   numDespesa : Esquema.caracter,
   numNaturezaDesp : Esquema.caracter,
   numNaturezaEmp : Esquema.caracter,
   idCredor : Esquema.caracter,
   idEmpenho : Esquema.inteiro,
   nomeCredor : Esquema.caracter,
   valorEmpenhadoBruto : Esquema.numero,
   valorEmpenhadoAnulado : Esquema.numero,
   valorLiquidadoBruto : Esquema.numero,
   valorLiquidadoAnulado : Esquema.numero,
   valorBaixadoBruto : Esquema.numero,
   valorBaixadoAnulado : Esquema.numero,
   valorRetidoBruto : Esquema.numero,
   valorRetidoAnulado : Esquema.numero,
   valorPagoRestosPagarProcessados : Esquema.numero,
   valorPagoRestosPagarNaoProcessados : Esquema.numero,
   valorPagoAnuladoRestosPagarProcessados : Esquema.numero,
   valorPagoAnuladoRestosPagarNaoProcessados : Esquema.numero,
   saldoBaixado : Esquema.numero,
   saldoAnulado : Esquema.numero,
   saldoPagar : Esquema.numero,
   saldoLiquidar : Esquema.numero,
   especificacaoEmpenho : Esquema.caracter,
   listaComprovantes: Esquema.lista(
                  Esquema.objeto([
                           numero : Esquema.caracter,
                           data : Esquema.caracter,
                           credor : Esquema.caracter,
                           valor : Esquema.numero
                  ])),
   listaRetencoes: Esquema.lista(
                  Esquema.objeto([
                           retencao : Esquema.caracter,
                           valor : Esquema.numero
                  ])),
   listaAssinaturas: Esquema.lista(
                  Esquema.objeto([
                           nome: Esquema.caracter,
                           cpf: Esquema.caracter,
                           funcao: Esquema.caracter,
                           complemento: Esquema.caracter
                  ])),
   ordenaString : Esquema.caracter , 
   ordenaInteger : Esquema.inteiro,
     siaficIdentificacao : Esquema.caracter
   ];

   // criando fonte dinamica
   fonte = Dados.dinamico.v2.novo(esquema);

   // acessando os dados do parâmetro

   empenhos = parametros.numero?.selecionados?.valor?:nulo;
   consolidado = parametros.consolidado?.selecionado?.valor?:null;
   entidade = parametros.entidade?.selecionados?.valor?:null; 
   credor  = parametros.credor.valor?:null;
   dataIni = parametros.dataIni?.valor?:null;
   dataFim = parametros.dataFim?.valor?:null;
   def datas = [parametros.dataIni?.valor?:Datas.data(exercicio,1,1),parametros.dataFim?.valor?:Datas.data(exercicio,12,31)]
   anoDataIni = Datas.ano(dataIni)
   dataIni = dataIni.format("yyyy-MM-dd");
   //@CON29189 - Adicionado filtro exercício, para restrição do período abrangendo multiplos exercício (data inicial e final)
   //exercicio = Datas.ano(dataFim);
   exercicio = parametros.exercicio?.valor?:Datas.ano(dataFim);
   dataFim = dataFim.format("yyyy-MM-dd");
   p_quebra         = parametros.p_quebra?.valor?:'';
   p_segunda_quebra = parametros.p_segunda_quebra?.valor?:'';
   p_terceira_quebra = parametros.p_terceira_quebra?.valor?:'';
   recurso     = parametros.recurso?.selecionados?.valor?:null;
   numeroDespesa =  parametros.numeroDespesa?.valor?:null;
   p_natureza = parametros.natureza?.valor?:null;
   organograma = parametros.organograma?.selecionados.valor?:null;
   funcao = parametros.funcao?.selecionados?.valor?:null;
   subFuncao = parametros.subFuncao?.selecionados?.valor?:null;
   programa = parametros.programa?.selecionados?.valor?:null;
   acao   = parametros.acao?.selecionados?.valor?:null;
   nao_incluir_empenho_tipo = parametros.nao_incluir_empenho_tipo?.selecionados?.valor?:null;
   anoProcesso = parametros.anoProcesso?.valor?:null;
   numeroProcesso = parametros.numeroProcesso?.valor?:null;
   identificador = parametros.identificador?.selecionados?.valor?:null;
   valorInicial = parametros.valorInicial?.valor?:null;
   valorFinal = parametros.valorFinal?.valor?:null;
   conta = parametros.conta?.selecionados?.valor?:null;
   divida = parametros.divida?.selecionados?.valor?:null;
   emitirPor = parametros.emitirPor?.selecionado?.valor?:null;
   marcador = parametros.marcador?.selecionados?.valor?:null;
   marcadorEmp = "";
   ordena = parametros.ordena?.selecionado?.valor?:null;
   isEmissao = ((parametros.tipoData.selecionado.valor == "EMISSAO") ? true : false)
   isHistorico = ((parametros.especificacaoEmpenho.selecionado.valor == "SIM") ? true : false)
   solicitacaoFornecimento = parametros.solicitacaoFornecimento.valor?:null;
   conveniosFilter = parametros.p_convenio.valor?:null;
   precatorioFilter = parametros.p_precatorio.valor?:null;
   contratosFilter = parametros.p_contrato.valor?:null; 
   isDespesaLancada = parametros?.p_despesa_lancada?.selecionado?.valor?:"N" ;
   isDespesaLancada = ((isDespesaLancada == "S") ? true : false)
   def DESPESA_LANCADA = "\"despesaLancada\":true"  // metodo para identificar a despesa lancada
   isComprovanteRetencao = parametros.p_retencao_comprovante.selecionado.valor
   isComprovanteRetencao = ((isComprovanteRetencao == "S") ? true : false)
   recursoSuperavit = parametros.recursoSuperavit.selecionado.valor

   if(consolidado == 'N' && entidade == null) {
   suspender("Para emissão deste relatório deve ser informado uma ou mais entidades.");
   }

   def RESULT_GET = [:]

   if(isComprovanteRetencao){
      def p_params = [
      exercicio : exercicio , 
      entidades : (entidade == null) ? [] : entidade , 
      datas: datas,
      tipoData : ((isEmissao == true) ? "EMISSAO" : "MOVIMENTACAO")
      ]
      RESULT_GET = GET_COMPRO_RET(p_params)
   }


   // assinatura
   codigoAssinatura = parametros.assinatura?.valor?:null;
   // imprimir "codigoAssinatura : $codigoAssinatura"

   listaAssinaturas = geraAssinatura(codigoAssinatura)  // chama função que gera a assintura dos relatórios
   // imprimir "Assinaturas : " + listaAssinaturas


   // condições para verificar se existe quebras
   def isPrimeiraQuebra = false
   def isSegundaQuebra = false
   def isTerceiraQuebra = false



   // trata o preenchimento dos dados da quebra no paramentro do relatório
   switch ([p_quebra,p_segunda_quebra,p_terceira_quebra]){
      case {it -> it[0] != '' && it[1] != '' && it[2] != ''} :
         isPrimeiraQuebra = true
         isSegundaQuebra = true
         isTerceiraQuebra = true; break;
      case {it -> it[0] != '' && it[1] != '' && it[2] == ''} :
         isPrimeiraQuebra = true
         isSegundaQuebra = true; break;
      case {it -> it[0] == '' && it[1] != '' && it[2] != ''  } :
         isPrimeiraQuebra = true
         isSegundaQuebra = true
         p_quebra = p_segunda_quebra
         p_segunda_quebra = p_terceira_quebra
         p_terceira_quebra = ''; break;
      case {it -> it[0] == '' && it[1] == '' && it[2] != ''} :
         isPrimeiraQuebra = true
         p_quebra = p_terceira_quebra
         p_terceira_quebra = ''; break;
      case {it -> it[0] != '' && it[1] == '' && it[2] != ''} :
         isPrimeiraQuebra = true
         isSegundaQuebra = true
         p_segunda_quebra = p_terceira_quebra
         p_terceira_quebra = ''; break;
      case {it -> it[0] == '' && it[1] != '' && it[2] == ''} :
         isPrimeiraQuebra = true
         p_quebra = p_segunda_quebra
         p_segunda_quebra = ''; break;
      case {it -> it[0] != '' && it[1] == '' && it[2] == ''} :
         isPrimeiraQuebra = true; break;
   }


   if(isPrimeiraQuebra) { // se tivermos um quebra
   // case que trata a igualdade que os campos parametros possuem agora, visto que eles foram alterados no switch de preenchimento
      switch ([p_quebra, p_segunda_quebra, p_terceira_quebra,isPrimeiraQuebra,isSegundaQuebra,isTerceiraQuebra]) {
         case { it -> it[0] == it[1] && it[0] == it[2] }:
               isPrimeiraQuebra = true
               isSegundaQuebra = false
               isTerceiraQuebra = false
               p_segunda_quebra = ''
               p_terceira_quebra = ''; break;
         case { it -> it[0] != it[1] && it[1] == it[2] }:
               isTerceiraQuebra = false
               p_terceira_quebra = ''; break;
         case { it -> it[0] == it[1] && it[1] != it[2] }:
               isPrimeiraQuebra = true
               isSegundaQuebra = true
               isTerceiraQuebra = false
               p_terceira_quebra = ''; break;
      }
   }

   // imprimir "isPrimeiraQuebra : $isPrimeiraQuebra >> conteudo : $p_quebra"
   // imprimir "isSegundaQuebra : $isSegundaQuebra >> conteudo : $p_segunda_quebra"
   // imprimir "isTerceiraQuebra : $isTerceiraQuebra >> conteudo : $p_terceira_quebra"


   p_solicitacaoFornecimento = [];
   se(solicitacaoFornecimento){
   solicitacaoFornecimento = solicitacaoFornecimento.dividir(~/,/)
   percorrer(solicitacaoFornecimento){
      p_solicitacaoFornecimento << Integer.valueOf(item)
   }
   }

   //montando dados para executar o filtro do organograma corretamente
   configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

   // pegando os ids das configurações do exercicio retornada pelo componente anterior
   idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
   idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
      idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
         
         // pegando as formatações das mascaras de configurações do sistema
         mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
   mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
   mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

   idOrganograma = idOrganograma.id;
   if(organograma){
   organograma = organograma.sort{it}
   }
   p_organograma_aux = ""

   if (conta){
   conta = (""+conta).substituir("[","").substituir("]","");  
   }

   if (divida){
   divida = (""+divida).substituir("[","").substituir("]","");  
   }

   fonteMovimentoEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;

   camposFonte  = "dataMovimentacao,tipoRegistro, entidade(id,nome), empenho(id, valor,data, tipo, identificador, especificacao), empenho.numeroCadastro.numero,empenho.despesaLancada,"
   camposFonte += "empenho.recursoVinculo.recurso(numero,descricao), empenho.despesa.numero, empenho.exercicio.ano, empenho.credor(id,nome), "
   camposFonte += "empenho.processoAdministrativo(numeroProcesso,anoProcesso), valorEmpenhadoBruto, valorEmpenhadoAnulado, empenho.credor.tipo, "
   camposFonte += "valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado,valorLiquidadoBruto,"
   camposFonte += "valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarProcessados, valorCanceladoRestosPagarNaoProcessados,"
   camposFonte += "valorCanceladoRestosPagarProcessados, valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados,"
   camposFonte += "valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados, empenho.contaBancariaCredor.conta(numero,digito),"
   camposFonte += "empenho.contaBancariaCredor.credor.nome, empenho.despesa.programa(numero,descricao), empenho.despesa.acao(numero,descricao),"
   camposFonte += "empenho.despesa.funcao(numero,descricao), empenho.despesa.subfuncao(numero,descricao), empenho.despesa.natureza(numero,descricao), empenho.natureza(numero,descricao),empenho(divida(id)),"
   camposFonte += "empenho.despesa.organograma(numero,descricao),empenho.despesa.organograma.organogramaPai(numero,descricao),"
   camposFonte += "empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento,empenho.contrato.numeroSolicitacaoFornecimento,"
   camposFonte += "empenho.contrato.id,empenho.contrato.contratacaoId,empenho.marcadores"

   //@CON29189 - Adicionado filtro exercício, para restrição do período abrangendo multiplos exercício (data inicial e final)
   criterioFonte = "tipoRegistro = 'EMPENHO' and exercicio.ano in ($exercicio)"

  /* if(isEmissao){ 
   criterioFonte += " and (empenho.data >= $dataIni and empenho.data <= $dataFim)";
   }else{
   criterioFonte += " and (dataMovimentacao >= $dataIni and dataMovimentacao <= $dataFim)";
   }
*/
imprimir "data inicio " + dataIni
imprimir "data fim " + dataFim
	criterioFonte += " and empenho.data >= $dataIni and empenho.data <= $dataFim and dataMovimentacao >= $dataIni and dataMovimentacao <= $dataFim"
   if(valorInicial != null && valorFinal != null){
   criterioFonte +=" and (empenho.valor >= $valorInicial and empenho.valor <= $valorFinal)";  
   }else{
   if(valorInicial != null && (valorFinal == null || valorFinal == "")){
      criterioFonte +=" and (empenho.valor >= $valorInicial)";        
   }else{
      if(valorInicial == null && (valorFinal != null || valorFinal == "")){
         criterioFonte +=" and (empenho.valor <= $valorFinal)";      
      }
   }  
   }

   if(nao_incluir_empenho_tipo){
   criterioFonte += " and (";
   percorrer(nao_incluir_empenho_tipo){ tipoEmp ->
      if(indice == 0){
         criterioFonte += "empenho.tipo not in ('$tipoEmp')"; 
      } else {
         criterioFonte +=" and empenho.tipo not in ('$tipoEmp')"; 
      }    
   }
   criterioFonte += ")";
   }

   if(identificador){
   criterioFonte += " and (";
   percorrer(identificador){ ident ->     
      if(indice == 0){
         criterioFonte += "empenho.identificador in ('$ident')"; 
      } else {
         criterioFonte +=" or empenho.identificador in ('$ident')"; 
      }    
   }
   criterioFonte += ")";
   }

   if(anoProcesso){
   criterioFonte += " and processoAdministrativo.anoProcesso in ($anoProcesso)";
   }

   if(numeroProcesso){
   criterioFonte += " and processoAdministrativo.numero in ($numeroProcesso)";
   }

   parametrosCredores = [];
   if(credor){
   credor = credor.dividir(~/,/)
   percorrer(credor){
      parametrosCredores << Integer.valueOf(item)
   }
   }

   if(entidade) { 
   entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
   criterioFonte += " and entidade.id in ($entidade)"; 
   }

   if(credor){
   credorAux = credor.join(",")
   criterioFonte += " and credor.id in ($credorAux)"; 
   }

   if(numeroDespesa) {
   numeroDespesa = ("" + numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("");
   criterioFonte += " and despesa.numero in ($numeroDespesa)";    
   }

   /*if (empenhos){
   empenhos = Caracteres.esquerda(""+empenhos,10000)
   empenhos = Caracteres.substituir(empenhos,"]", "");
   empenhos = Caracteres.substituir(empenhos,"[", "");
   
   empenhos = empenhos.expressao(~/["|~\\n~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor("");
   empenhos = ("" + empenhos).expressao(~/[\[\]]/).substituirPor("");
   criterioFonte += " and empenho.numero in ($empenhos)";
   }*/
   if(empenhos){
     empenhos = utilitarios.numeracaoDocumentosLotesEmp(empenhos);
     criterioFonte += " and $empenhos";
   }

   if(recurso) {
      // recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
      recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("'").replaceAll(", ","','");
      //   criterioFonte += " and recurso.id in ($recurso)";
      criterioFonte += " and recurso.numero in ($recurso)";
   }

   if(recursoSuperavit == "SIM"){
      criterioFonte += " and recurso.superavitFinanceiro = true";
   }

   if(funcao) {
   funcao = ("" + funcao).expressao(~/[\[\]]/).substituirPor("");
   criterioFonte += " and funcao.id in ($funcao)";  
   }

   // Adiciona o filtros opcional de subfunção, caso inseridos pelo usuario
   if(subFuncao) {
   subFuncao = ("" + subFuncao).expressao(~/[\[\]]/).substituirPor("");
   criterioFonte += " and subfuncao.id in ($subFuncao)";    
   }

   // Adiciona o filtros opcional de programa, caso inseridos pelo usuario
   if(programa) {
   programa = ("" + programa).expressao(~/[\[\]]/).substituirPor("");
   criterioFonte += " and programa.id in ($programa)";    
   }

   // Adiciona o filtros opcional de programa, caso inseridos pelo usuario
   if(acao) {
   acao = ("" + acao).expressao(~/[\[\]]/).substituirPor("");
   criterioFonte += " and acao.id in ($acao)";
   }

   if(p_natureza) {
   p_natureza = p_natureza.replace("?", "_")
   natureza = p_natureza.dividir(~/,/);
   criterioFonte += " and (";
   percorrer(natureza) {
      if(indice == 0){
         criterioFonte += "empenho.naturezaDespesa.numero like '$item%'"; 
      } else {
         criterioFonte +=" or empenho.naturezaDespesa.numero like '$item%'"; 
      }    
   }
   criterioFonte += ")";
   }

   if(divida){    
   criterioFonte += " and divida.id in ($divida)"; 
   }

   if(conveniosFilter){
      criterioFonte += " and convenio.convenioId in ($conveniosFilter)"
   }

   if(contratosFilter){
      //Buscando dados para o filtro de Contratos
      fonteEmpContratos = Dados.contratos.v1.empenhos;
      filtroEmpContratos = "contratacao.id in ($contratosFilter)"      
      //imprimir "filtroEmpContratos: $filtroEmpContratos"

      dadosEmpContratos = fonteEmpContratos.busca(criterio: filtroEmpContratos,campos: "integracaoContabilDados(contratacao(id)), id, numeroEmpenho, anoEmpenho") 

      filtroContratosCompras = "";
      filtrosContratosContabil = "contrato.contratoId in ($contratosFilter)"
      
      percorrer (dadosEmpContratos) { itemEmpContratos ->       
         if(indice == 0){
         filtroContratosCompras += "(empenho.numero = $itemEmpContratos.numeroEmpenho and empenho.exercicio = $itemEmpContratos.anoEmpenho)"; 
         } else {
         filtroContratosCompras += " or (empenho.numero = $itemEmpContratos.numeroEmpenho and empenho.exercicio = $itemEmpContratos.anoEmpenho)"; 
         }        
      }
      if(filtroContratosCompras != ""){
          criterioFonte += " and ((${filtroContratosCompras}) or $filtrosContratosContabil)"
      }else{
          criterioFonte += " and $filtrosContratosContabil"
      }

   }

   if(precatorioFilter){
      criterioFonte += " and precatorio.id in ($precatorioFilter)"
   }


   // Configura o parâmetro opcional de organograma no filtro
   if(organograma){
   criterioFonte += " and (";
   percorrer(organograma){
      if(p_organograma_aux != ""){p_organograma_aux += ","}
      p_organograma_aux += "'$item'"
   }
   
   fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
   camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
   criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($p_organograma_aux)"    
   
   //percorre a fonte de organogramas para identificar o numero formatado 
   percorrer(fonteConfigOrganograma.busca(campos:camposConfigOrganograma,criterio:criterioConfigOrganograma,ordenacao:"numero asc")){ configOrganograma ->
      percorrer(organograma){
         if(configOrganograma.numero == item){
         numOrganograma = configOrganograma.numeroFormatadoReduzido;
         o =  Caracteres.substituir(numOrganograma,".", "");
         if(indice == 0){
            criterioFonte += "organograma.numero like '$o%'"; 
         } else {
            criterioFonte +=" or organograma.numero like '$o%'"; 
         }  
         parar();
         }
      }
   }
   criterioFonte += ")";
   }  

   valorEmpenhadoBruto = 0.0;
   valorEmpenhadoAnulado = 0.0;
   valorLiquidadoBruto = 0.0;
   valorLiquidadoAnulado = 0.0;
   valorBaixadoBruto = 0.0;
   valorBaixadoAnulado = 0.0;
   valorRetidoBruto = 0.0;
   valorRetidoAnulado = 0.0;
   valorPagoRestosPagarProcessados = 0.0;
   valorPagoRestosPagarNaoProcessados = 0.0;
   valorPagoAnuladoRestosPagarProcessados = 0.0;
   valorPagoAnuladoRestosPagarNaoProcessados = 0.0;
   valorAnulacaoEmpenho = 0.0;
   saldoBaixado = 0.0;
   saldoAnulado = 0.0;
   saldoPagar = 0.0;
   mapa = [:];
   mapaFin = [:];
   mapaAux = [:];

   if(conta){
   //FONTE PARA PEGAR A CONTA BANCARIA DA BAIXA
   fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
   camposPag = "entidade.id,baixa(contaBancariaEntidade(id,conta(numero, digito, id))), empenho(id)";  

   criterioPagEmpenhos = "exercicio.ano = $exercicio"

   //imprimir "conta: $conta";
   if(entidade) {
      entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
      criterioPagEmpenhos += " and entidade.id in ($entidade)"; 
   }
   criterioPagEmpenhos += " and baixa.contaBancariaEntidade.id in ($conta) and data <= $dataFim and data >= $dataIni";
   
   dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(campos: camposPag, criterio: criterioPagEmpenhos).findAll{0 < 1};
   }

   // imprimir "ordena >> $ordena"
   switch(ordena){
   case "EMPENHO": ordenacaoFonte = "entidade.id asc, empenho.data asc, empenho.numero asc"; break;
   case "ELEMENTO": ordenacaoFonte = "entidade.id asc, empenho.naturezaDespesa.numero asc, empenho.data asc, empenho.numero asc"; break;
   case "RECURSO": ordenacaoFonte = "entidade.id asc, recurso.numero, empenho.data asc, empenho.numero asc"; break;  
   case "CREDOR" : ordenacaoFonte = "entidade.id asc, credor.nome asc, empenho.data asc, empenho.numero asc"; break;
   }

   // imprimir "camposFonte: $camposFonte"
   // imprimir "criterioFonte: $criterioFonte"
   // imprimir "ordenacaoFonte : $ordenacaoFonte"

   arrayEmp = []  // armazena os ids de empenhos para que seja novamente batido na fonte de dados  para buscar os saldos corretos dos empenhos
   percorrer(fonteMovimentoEmpenho.busca(campos:camposFonte,criterio:criterioFonte, ordenacao: ordenacaoFonte)){ emp ->   
   //   imprimir emp.empenho.contrato
   //   imprimir emp.empenho.numeroCadastro.numero
      // quando tiver filtro por despesa lancamento temos que implementar por aqui mesmo o filtro
   if(isDespesaLancada){
         text = String.valueOf(emp.empenho) // convertendo o texto para string para fazer uma checagem por expressao regular
         if(!(text =~/$DESPESA_LANCADA/)){
         continuar(); // colocando aqui ele nem entre nos ids de empenhos consultados depois, e não precisamos colocar esse código na proxima requisição da fonte.  
         }
   } 

    existeMarcador = "false"

    marcadoresRegistro = emp.empenho.marcadores?:"";

    // se não tiver marcador
    if(marcadoresRegistro == "" && marcador != null){
        continuar()
    }else{
        if(marcadoresRegistro != "" && marcador != null){
            for(item2 in marcador){
                if(marcadoresRegistro.expressao(~/$item2/).encontrouPadrao() == true){
                    existeMarcador = "true"; break;
                }
            }
        }
        // se o marcador do parâmetro for diferente de null porem existeMarcador = false (nenhum marcador está de acordo com o parâemtro)
        if(marcador != null && existeMarcador == "false"){continuar()}
        // finaliza a busca por marcador do recurso
    }

   idEmpenho = emp.empenho.id;
   if(!isEmissao && emp.empenho.data < emp.dataMovimentacao) {
      arrayEmp << idEmpenho // armazena os ids de empenhos para que seja novamente batido na fonte de dados  para buscar os saldos corretos dos empenhos
      arrayEmp = arrayEmp.unique()
   }
   saldoBaixado = 0.0;
   saldoAnulado = 0.0;
   saldoPagar = 0.0;
   saldoLiquidar = 0.0;
   idEntidade = emp.entidade.id;
   if(consolidado == 'N'){       
      if(entidade.expressao(~/[,]+/).encontrouPadrao() == false){       
         nomeEntidade = emp.entidade.nome;
      }else{      
            nomeEntidade = "";
      }
   }else{  
      nomeEntidade = "";
   }
   numeroEmpenho = emp.empenho.numeroCadastro.numero;
   anoEmpenho = emp.empenho.exercicio.ano;
   tipoEmpenho = emp.empenho.tipo;
   especificacao = emp.empenho.especificacao;
   numProcesso = emp.empenho.processoAdministrativo.numeroProcesso?:"";
   anoProcesso = emp.empenho.processoAdministrativo.anoProcesso?:"";
   if(numProcesso){    
      proc = numProcesso+"/"+anoProcesso;
   }else{
      proc = "";
   }
   SF = emp.empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento?:emp.empenho.contrato.numeroSolicitacaoFornecimento?:"";
   data = emp.empenho.data;
   numContaCredor = emp.empenho.contaBancariaCredor.conta.numero;
   digContaCredor = emp.empenho.contaBancariaCredor.conta.digito;
   if(digContaCredor){
      ContaCredor = numContaCredor+"-"+digContaCredor
   }else{
      ContaCredor = numContaCredor
   }
   entidadeNumero  = emp.entidade.id
   entidadeDespesa = emp.entidade.nome
   numFuncao = emp.empenho.despesa.funcao.numero;
   descFuncao = emp.empenho.despesa.funcao.descricao;
   numSubfuncao = emp.empenho.despesa.subfuncao.numero;
   descSubFuncao = emp.empenho.despesa.subfuncao.descricao;
   numPrograma = emp.empenho.despesa.programa.numero;
   descPrograma = emp.empenho.despesa.programa.descricao;
   numFuncional = numFuncao+"."+numSubfuncao+"."+numPrograma;  
   numRecurso = utilitarios.formatarCampo(mascaraRecurso,emp.empenho.recursoVinculo.recurso.numero);
   descRecurso = emp.empenho.recursoVinculo.recurso.descricao
   numAcao = emp.empenho.despesa.acao.numero;
   descAcao = emp.empenho.despesa.acao.descricao;
   numDespesa = emp.empenho.despesa.numero;
   numNaturezaDesp = emp.empenho.despesa.natureza.numero;
   descNaturezaDesp = emp.empenho.despesa.natureza.descricao;
   numNaturezaEmp = emp.empenho.natureza.numero;
   descNaturezaEmp = emp.empenho.natureza.descricao;
   numOrganograma = emp.empenho.despesa.organograma.numero ;
   descOrganograma = emp.empenho.despesa.organograma.descricao ;
   numOrganogramaPai = emp.empenho.despesa.organograma.organogramaPai.numero ;
   descOrganogramaPai = emp.empenho.despesa.organograma.organogramaPai.descricao ;
   dataEmp = emp.empenho.data.formatar('dd/MM/yyyy') ;
   identificador = emp.empenho.identificador ;
   

   //numNaturezaEmp = utilitarios.formatarCampo(mascaraNaturezaDespesa,emp.empenho.natureza.numero);
   idCredor = emp?.empenho?.credor?.id?:0;
   nomeCredor = emp?.empenho?.credor?.nome?:"";
   valorEmpenhadoBruto = emp.valorEmpenhadoBruto //((emp.valorEmpenhadoBruto != 0.00) ?  emp.valorEmpenhadoBruto : emp.empenho.valor);
   valorEmpenhadoAnulado = emp.valorEmpenhadoAnulado;
   valorLiquidadoBruto = emp.valorLiquidadoBruto;
   valorLiquidadoAnulado = emp.valorLiquidadoAnulado;
   valorBaixadoBruto = emp.valorBaixadoBruto;
   valorBaixadoAnulado = emp.valorBaixadoAnulado;
   valorRetidoBruto = emp.valorRetidoBruto;
   valorRetidoAnulado = emp.valorRetidoAnulado;
   valorPagoRestosPagarProcessados = emp.valorPagoRestosPagarProcessados;
   valorPagoRestosPagarNaoProcessados = emp.valorPagoRestosPagarNaoProcessados;
   valorPagoAnuladoRestosPagarProcessados = emp.valorPagoAnuladoRestosPagarProcessados;
   valorPagoAnuladoRestosPagarNaoProcessados = emp.valorPagoAnuladoRestosPagarNaoProcessados;

   param = [
      entidadeNumero : entidadeNumero,
      entidadeDespesa : entidadeDespesa,
      numDespesa      : numDespesa,
      numOrganograma  : numOrganograma,
      descOrganograma : descOrganograma,
      numOrganogramaPai  : numOrganogramaPai,
      descOrganogramaPai : descOrganogramaPai,
      numFuncao       : numFuncao,
      descFuncao      : descFuncao,
      numSubFuncao    : numSubfuncao,
      descSubFuncao   : descSubFuncao,
      numPrograma     : numPrograma,
      descPrograma    : descPrograma,
      numAcao         : numAcao,
      descAcao        : descAcao,
      numNaturezaDesp : numNaturezaDesp,
      descNaturezaDesp : descNaturezaDesp,
      numNaturezaEmp : numNaturezaEmp,
      descNaturezaEmp : descNaturezaEmp,
      numRecurso : numRecurso,
      descRecurso : descRecurso,
      mascaraOrganograma : mascaraOrganograma,
      mascaraNaturezaDespesa : mascaraNaturezaDespesa,
      mascaraRecurso : mascaraRecurso,
      idCredor : idCredor,
      nomeCredor : nomeCredor,
      data : dataEmp,
      identificador : identificador,
      tipoEmp : tipoEmpenho
   ]
   
   if(emp.tipoRegistro == "RESTO"){
      valorRetidoBruto = 0.0
      valorRetidoAnulado = 0.0;
   }
   
   saldoBaixado = (valorBaixadoBruto + valorPagoRestosPagarProcessados + valorPagoRestosPagarNaoProcessados + valorRetidoBruto);
   saldoAnulado = (valorBaixadoAnulado + valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarNaoProcessados + valorRetidoAnulado);
   saldoPagar = (valorEmpenhadoBruto - valorEmpenhadoAnulado) - (saldoBaixado - saldoAnulado);
   saldoLiquidar = (valorEmpenhadoBruto - valorEmpenhadoAnulado) - (valorLiquidadoBruto - valorLiquidadoAnulado);
   
   contaId = 0;
   if(conta){ contaId = dadosPagamentosEmpenhos.find{k -> k.empenho.id == idEmpenho}?.baixa?.contaBancariaEntidade?.id?:0}

   // Alimenta a quebra da listagem
   quebraChave = "";
   quebraDescricao = "";
   defquebra = defineQuebra(p_quebra,param);
   quebraChave = defquebra.quebra
   quebraDescricao = defquebra.descricao
   //    imprimir defquebra
   // segunda quebra
   segundaQuebraChave = "";
   segundaQuebraDescricao = "";
   if(isSegundaQuebra) { // verifica se existe segunda quebra para entrar aqui
         defquebra = defineQuebra(p_segunda_quebra,param);
         segundaQuebraChave = defquebra.quebra
         segundaQuebraDescricao = defquebra.descricao
   //        imprimir defquebra
   }
   // terceira quebra
   terceiraQuebraChave = "";
   terceiraQuebraDescricao = "";
   if(isTerceiraQuebra) { // verifica se existe segunda quebra para entrar aqui
         defquebra = defineQuebra(p_terceira_quebra,param);
         terceiraQuebraChave = defquebra.quebra
         terceiraQuebraDescricao = defquebra.descricao
   //        imprimir defquebra
   }

   grupo = [
         idEmpenho: idEmpenho,
         contaId: contaId,
   ];
   // incrementando o agrupamento caso necessário
   if(isPrimeiraQuebra){
      grupo << [quebra : quebraChave, descricaoQuebra: quebraDescricao]
   }
   if(isSegundaQuebra){
         grupo << [segundaQuebra: segundaQuebraChave , descricaoSegundaQuebra: segundaQuebraDescricao]
   }
   if(isTerceiraQuebra){
         grupo << [terceiraQuebra: terceiraQuebraChave , descricaoTerceiraQuebra: terceiraQuebraDescricao]
   }

   if(mapa[grupo]) {
      mapa[grupo] << [
         valorEmpenhadoBruto: mapa[grupo].valorEmpenhadoBruto + valorEmpenhadoBruto,
         valorEmpenhadoAnulado: mapa[grupo].valorEmpenhadoAnulado + valorEmpenhadoAnulado,
         valorLiquidadoBruto: mapa[grupo].valorLiquidadoBruto + valorLiquidadoBruto,
         valorLiquidadoAnulado: mapa[grupo].valorLiquidadoAnulado + valorLiquidadoAnulado,
         valorBaixadoBruto: mapa[grupo].valorBaixadoBruto + valorBaixadoBruto,
         valorBaixadoAnulado: mapa[grupo].valorBaixadoAnulado + valorBaixadoAnulado,
         valorRetidoBruto: mapa[grupo].valorRetidoBruto + valorRetidoBruto,
         valorRetidoAnulado: mapa[grupo].valorRetidoAnulado + valorRetidoAnulado,
         valorPagoRestosPagarProcessados: mapa[grupo].valorPagoRestosPagarProcessados + valorPagoRestosPagarProcessados,
         valorPagoRestosPagarNaoProcessados: mapa[grupo].valorPagoRestosPagarNaoProcessados + valorPagoRestosPagarNaoProcessados,
         valorPagoAnuladoRestosPagarProcessados: mapa[grupo].valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarProcessados,
         valorPagoAnuladoRestosPagarNaoProcessados: mapa[grupo].valorPagoAnuladoRestosPagarNaoProcessados + valorPagoAnuladoRestosPagarNaoProcessados,
         saldoBaixado: mapa[grupo].saldoBaixado + saldoBaixado,
         saldoAnulado: mapa[grupo].saldoAnulado + saldoAnulado,
         saldoPagar: mapa[grupo].saldoPagar + saldoPagar,
         saldoLiquidar: mapa[grupo].saldoLiquidar + saldoLiquidar
      ];
   } else {
      def listaComprovantes = []
      def listaRetencoes = []
      if(isComprovanteRetencao){
         if(RESULT_GET[emp.empenho.id]){
               for(map in RESULT_GET[emp.empenho.id].liquidacoes){
                  listaComprovantes += map.value.comprovantes
                  listaRetencoes += map.value.retencoes 
               }
         }
      }
      mapa[grupo] = [
         idEntidade: idEntidade,
         nomeEntidade: nomeEntidade,
         numeroEmpenho: numeroEmpenho,
         anoEmpenho: anoEmpenho,
         tipoEmpenho: tipoEmpenho,
         especificacao: especificacao,
         numProcesso: numProcesso,
         anoProcesso: anoProcesso,
         proc: proc,
         SF: SF,
         data : data,
         numContaCredor : numContaCredor,
         digContaCredor : digContaCredor,
         ContaCredor: ContaCredor,
         contaId: contaId,
         numFuncao : numFuncao,
         numSubfuncao : numSubfuncao,
         numPrograma : numPrograma,
         numFuncional: numFuncional,
         numRecurso : numRecurso,
         numAcao : numAcao,
         numDespesa : numDespesa,
         numNaturezaDesp : numNaturezaDesp,
         numNaturezaEmp : numNaturezaEmp,
         idCredor : idCredor,
         idEmpenho : idEmpenho,
         nomeCredor : nomeCredor,
         listaComprovantes : listaComprovantes,
         listaRetencoes : listaRetencoes,
         valorEmpenhadoBruto : valorEmpenhadoBruto,
         valorEmpenhadoAnulado : valorEmpenhadoAnulado,
         valorLiquidadoBruto : valorLiquidadoBruto,
         valorLiquidadoAnulado : valorLiquidadoAnulado,
         valorBaixadoBruto : valorBaixadoBruto,
         valorBaixadoAnulado : valorBaixadoAnulado,
         valorRetidoBruto : valorRetidoBruto,
         valorRetidoAnulado : valorRetidoAnulado,
         valorPagoRestosPagarProcessados : valorPagoRestosPagarProcessados,
         valorPagoRestosPagarNaoProcessados : valorPagoRestosPagarNaoProcessados,
         valorPagoAnuladoRestosPagarProcessados : valorPagoAnuladoRestosPagarProcessados,
         valorPagoAnuladoRestosPagarNaoProcessados : valorPagoAnuladoRestosPagarNaoProcessados,
         saldoBaixado : saldoBaixado,
         saldoAnulado : saldoAnulado,
         saldoPagar  : saldoPagar,
         saldoLiquidar : saldoLiquidar
      ];    
   }  
   }//percorrer

   // buscando alimenando os saldos anteriores... 
   if(!isEmissao){
   for(getPage in arrayEmp.collate(300)){
      idPage = getPage.join(",")
      dataInicial = Datas.data(anoDataIni,1,1).formatar('yyyy-MM-dd');
      //@CON29189 - Adicionado filtro exercício, para restrição do período abrangendo multiplos exercício (data inicial e final)
      criterioFonte = "empenho.id in ($idPage) and tipoRegistro = 'EMPENHO' and exercicio.ano in ($exercicio)" 
      criterioFonte += " and dataMovimentacao >= $dataInicial and dataMovimentacao < $dataIni"

      // imprimir "criterioFonte: $criterioFonte"
      
      for(emp in fonteMovimentoEmpenho.busca(campos:camposFonte,criterio:criterioFonte, ordenacao: ordenacaoFonte)){ 
         idEmpenho = emp.empenho.id;
         idEntidade = emp.entidade.id;
         numeroEmpenho = emp.empenho.numeroCadastro.numero;
         anoEmpenho = emp.empenho.exercicio.ano;
         saldoBaixado = 0.0;
         saldoAnulado = 0.0;
         saldoPagar = 0.0;
         saldoLiquidar = 0.0;
         valorEmpenhadoBruto = emp.valorEmpenhadoBruto //((emp.valorEmpenhadoBruto != 0.00) ?  emp.valorEmpenhadoBruto : emp.empenho.valor);
         valorEmpenhadoAnulado = emp.valorEmpenhadoAnulado;
         valorLiquidadoBruto = emp.valorLiquidadoBruto;
         valorLiquidadoAnulado = emp.valorLiquidadoAnulado;
         valorBaixadoBruto = emp.valorBaixadoBruto;
         valorBaixadoAnulado = emp.valorBaixadoAnulado;
         valorRetidoBruto = emp.valorRetidoBruto;
         valorRetidoAnulado = emp.valorRetidoAnulado;
         valorPagoRestosPagarProcessados = emp.valorPagoRestosPagarProcessados;
         valorPagoRestosPagarNaoProcessados = emp.valorPagoRestosPagarNaoProcessados;
         valorPagoAnuladoRestosPagarProcessados = emp.valorPagoAnuladoRestosPagarProcessados;
         valorPagoAnuladoRestosPagarNaoProcessados = emp.valorPagoAnuladoRestosPagarNaoProcessados;

         entidadeNumero  = emp.entidade.id
         entidadeDespesa = emp.entidade.nome
         numFuncao = emp.empenho.despesa.funcao.numero;
         descFuncao = emp.empenho.despesa.funcao.descricao;
         numSubfuncao = emp.empenho.despesa.subfuncao.numero;
         descSubFuncao = emp.empenho.despesa.subfuncao.descricao;
         numPrograma = emp.empenho.despesa.programa.numero;
         descPrograma = emp.empenho.despesa.programa.descricao;
         numFuncional = numFuncao+"."+numSubfuncao+"."+numPrograma;  
         imprimir "utilitarios.formatarCampo($mascaraRecurso,$emp.empenho.recursoVinculo.recurso.numero)"
         numRecurso = utilitarios.formatarCampo(mascaraRecurso,emp.empenho.recursoVinculo.recurso.numero);
         descRecurso = emp.empenho.recursoVinculo.recurso.descricao
         numAcao = emp.empenho.despesa.acao.numero;
         descAcao = emp.empenho.despesa.acao.descricao;
         numDespesa = emp.empenho.despesa.numero;
         numNaturezaDesp = emp.empenho.despesa.natureza.numero;
         descNaturezaDesp = emp.empenho.despesa.natureza.descricao;
         numNaturezaEmp = emp.empenho.natureza.numero;
         descNaturezaEmp = emp.empenho.natureza.descricao;
         numOrganograma = emp.empenho.despesa.organograma.numero ;
         descOrganograma = emp.empenho.despesa.organograma.descricao ;
         numOrganogramaPai = emp.empenho.despesa.organograma.organogramaPai.numero ;
         descOrganogramaPai = emp.empenho.despesa.organograma.organogramaPai.descricao ;
         dataEmp = emp.empenho.data.formatar('dd/MM/yyyyy') ;
         identificador = emp.empenho.identificador ;
         tipoEmpenho = emp.empenho.tipo ;


         param = [
         entidadeNumero : entidadeNumero,
         entidadeDespesa : entidadeDespesa,
         numDespesa      : numDespesa,
         numOrganograma  : numOrganograma,
         descOrganograma : descOrganograma,
         numOrganogramaPai  : numOrganogramaPai,
         descOrganogramaPai : descOrganogramaPai,
         numFuncao       : numFuncao,
         descFuncao      : descFuncao,
         numSubFuncao    : numSubfuncao,
         descSubFuncao   : descSubFuncao,
         numPrograma     : numPrograma,
         descPrograma    : descPrograma,
         numAcao         : numAcao,
         descAcao        : descAcao,
         numNaturezaDesp : numNaturezaDesp,
         descNaturezaDesp : descNaturezaDesp,
         numNaturezaEmp : numNaturezaEmp,
         descNaturezaEmp : descNaturezaEmp,
         numRecurso : numRecurso,
         descRecurso : descRecurso,
         mascaraOrganograma : mascaraOrganograma,
         mascaraNaturezaDespesa : mascaraNaturezaDespesa,
         mascaraRecurso : mascaraRecurso,
         idCredor : idCredor,
         nomeCredor : nomeCredor,
         data : dataEmp,
         identificador : identificador,
         tipoEmp : tipoEmpenho
         ]

         
         if(emp.tipoRegistro == "RESTO"){
         valorRetidoBruto = 0.0
         valorRetidoAnulado = 0.0;
         }
         
         saldoBaixado = (valorBaixadoBruto + valorPagoRestosPagarProcessados + valorPagoRestosPagarNaoProcessados + valorRetidoBruto);
         saldoAnulado = (valorBaixadoAnulado + valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarNaoProcessados + valorRetidoAnulado);
         saldoPagar = (valorEmpenhadoBruto - valorEmpenhadoAnulado) - (saldoBaixado - saldoAnulado);
         saldoLiquidar = (valorEmpenhadoBruto - valorEmpenhadoAnulado) - (valorLiquidadoBruto - valorLiquidadoAnulado);
         
         contaId = 0;
         if(conta){ contaId = dadosPagamentosEmpenhos.find{k -> k.empenho.id == idEmpenho}?.baixa?.contaBancariaEntidade?.id?:0}
         // Alimenta a quebra da listagem
         quebraChave = "";
         quebraDescricao = "";
         defquebra = defineQuebra(p_quebra,param);
         quebraChave = defquebra.quebra
         quebraDescricao = defquebra.descricao
         //    imprimir defquebra
         // segunda quebra
         segundaQuebraChave = "";
         segundaQuebraDescricao = "";
         if(isSegundaQuebra) { // verifica se existe segunda quebra para entrar aqui
            defquebra = defineQuebra(p_segunda_quebra,param);
            segundaQuebraChave = defquebra.quebra
            segundaQuebraDescricao = defquebra.descricao
         //        imprimir defquebra
         }
         // terceira quebra
         terceiraQuebraChave = "";
         terceiraQuebraDescricao = "";
         if(isTerceiraQuebra) { // verifica se existe segunda quebra para entrar aqui
            defquebra = defineQuebra(p_terceira_quebra,param);
            terceiraQuebraChave = defquebra.quebra
            terceiraQuebraDescricao = defquebra.descricao
         //        imprimir defquebra
         }

         grupo = [
            idEmpenho: idEmpenho,
            contaId: contaId,
         ];
         // incrementando o agrupamento caso necessário
         if(isPrimeiraQuebra){
         grupo <<  [quebra : quebraChave, descricaoQuebra: quebraDescricao]
         }
         if(isSegundaQuebra){
            grupo <<  [segundaQuebra: segundaQuebraChave , descricaoSegundaQuebra: segundaQuebraDescricao]
         }
         if(isTerceiraQuebra){
            grupo <<  [terceiraQuebra: terceiraQuebraChave , descricaoTerceiraQuebra: terceiraQuebraDescricao]
         }
         
         if(mapa[grupo]) {
         mapa[grupo] << [
            valorEmpenhadoBruto: mapa[grupo].valorEmpenhadoBruto + valorEmpenhadoBruto,
            valorEmpenhadoAnulado: mapa[grupo].valorEmpenhadoAnulado + valorEmpenhadoAnulado,
            valorLiquidadoBruto: mapa[grupo].valorLiquidadoBruto + valorLiquidadoBruto,
            valorLiquidadoAnulado: mapa[grupo].valorLiquidadoAnulado + valorLiquidadoAnulado,
            valorBaixadoBruto: mapa[grupo].valorBaixadoBruto + valorBaixadoBruto,
            valorBaixadoAnulado: mapa[grupo].valorBaixadoAnulado + valorBaixadoAnulado,
            valorRetidoBruto: mapa[grupo].valorRetidoBruto + valorRetidoBruto,
            valorRetidoAnulado: mapa[grupo].valorRetidoAnulado + valorRetidoAnulado,
            valorPagoRestosPagarProcessados: mapa[grupo].valorPagoRestosPagarProcessados + valorPagoRestosPagarProcessados,
            valorPagoRestosPagarNaoProcessados: mapa[grupo].valorPagoRestosPagarNaoProcessados + valorPagoRestosPagarNaoProcessados,
            valorPagoAnuladoRestosPagarProcessados: mapa[grupo].valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarProcessados,
            valorPagoAnuladoRestosPagarNaoProcessados: mapa[grupo].valorPagoAnuladoRestosPagarNaoProcessados + valorPagoAnuladoRestosPagarNaoProcessados,
            saldoBaixado: mapa[grupo].saldoBaixado + saldoBaixado,
            saldoAnulado: mapa[grupo].saldoAnulado + saldoAnulado,
            saldoPagar: mapa[grupo].saldoPagar + saldoPagar,
            saldoLiquidar: mapa[grupo].saldoLiquidar + saldoLiquidar
         ];
         }
      }
   }
   }

   if(conta){
   mapaAux = mapa.findAll{a -> a.key.get("contaId") != 0};
      }else{
   mapaAux = mapa;
   }

   switch(emitirPor){
   case "EMPENHO":
   mapaFin = mapaAux;
   break;  
   case "PAGOS":
   mapaFin = mapaAux.findAll{a -> a.value.get("saldoPagar") == 0}; 
      break;
   case "PAGAR":
   mapaFin = mapaAux.findAll{a -> a.value.get("saldoPagar") != 0}; 
      break;
   case "LIQUIDAR":
   mapaFin = mapaAux.findAll{a -> ((a.value.get("valorEmpenhadoBruto") - a.value.get("valorEmpenhadoAnulado")) - (a.value.get("valorLiquidadoBruto") - a.value.get("valorLiquidadoAnulado"))) != 0}; 
      break;
   }  

   q1 = (isPrimeiraQuebra == true) ? descquebra(p_quebra) : ''
   q2 = (isSegundaQuebra == true) ? descquebra(p_segunda_quebra) : ''
   q3 = (isTerceiraQuebra == true) ? descquebra(p_terceira_quebra) : ''

   listaDepuracao = []

   mapaFin.each { k, v ->
   def ordenaString = ""
   def ordenaInteger = 0

   switch(ordena){
      case "EMPENHO": ordenaInteger =  Integer.valueOf(String.valueOf(v.numeroEmpenho)) ; break;
      case "ELEMENTO": ordenaString =  v.numNaturezaEmp; break;
      case "RECURSO": ordenaString  =  v.numRecurso; break;  
      case "CREDOR" : ordenaString  =  v.nomeCredor; break;
   }
   se(solicitacaoFornecimento != null){
      se(v.SF in p_solicitacaoFornecimento ){
         listaDepuracao << [
               quebra: k?.quebra?:'',
               descricaoQuebra: k?.descricaoQuebra?:'',
               segundaQuebra: k?.segundaQuebra?:'',
               descricaoSegundaQuebra: k?.descricaoSegundaQuebra?:'',
               terceiraQuebra: k?.terceiraQuebra?:'',
               descricaoTerceiraQuebra: k?.descricaoTerceiraQuebra?:'',
               isPrimeiraQuebra :  isPrimeiraQuebra,
               isSegundaQuebra : isSegundaQuebra,
               isTerceiraQuebra : isTerceiraQuebra,
               q1 : q1,
               q2 : q2,
               q3 : q3,
               idEntidade : v.idEntidade,
               nomeEntidade : v.nomeEntidade,
               numeroEmpenho : Integer.valueOf(String.valueOf(v.numeroEmpenho)),
               anoEmpenho : v.anoEmpenho,
               tipoEmpenho : v.tipoEmpenho,
               especificacao : v.especificacao,
               numProcesso: v.numProcesso,
               anoProcesso: v.anoProcesso,
               proc : v.proc,
               SF: v.SF,
               data : v.data,
               numContaCredor : v.numContaCredor,
               digContaCredor : v.digContaCredor,
               ContaCredor: v.ContaCredor,
               numFuncao : v.numFuncao,
               numSubfuncao : v.numSubfuncao,
               numPrograma : v.numPrograma,
               numFuncional: v.numFuncional,
               numRecurso : v.numRecurso,
               numAcao : v.numAcao,
               numDespesa : v.numDespesa,
               numNaturezaDesp : v.numNaturezaDesp,
               numNaturezaEmp : v.numNaturezaEmp,
               idCredor : v.idCredor,
               idEmpenho : Integer.valueOf(String.valueOf(k.idEmpenho)),
               nomeCredor : v.nomeCredor,
               valorEmpenhadoBruto : v.valorEmpenhadoBruto,
               valorEmpenhadoAnulado : v.valorEmpenhadoAnulado,
               valorLiquidadoBruto : v.valorLiquidadoBruto,
               valorLiquidadoAnulado : v.valorLiquidadoAnulado,
               valorBaixadoBruto : v.valorBaixadoBruto,
               valorBaixadoAnulado : v.valorBaixadoAnulado,
               valorRetidoBruto : v.valorRetidoBruto,
               valorRetidoAnulado : v.valorRetidoAnulado,
               valorPagoRestosPagarProcessados : v.valorPagoRestosPagarProcessados,
               valorPagoRestosPagarNaoProcessados : v.valorPagoRestosPagarNaoProcessados,
               valorPagoAnuladoRestosPagarProcessados : v.valorPagoAnuladoRestosPagarProcessados,
               valorPagoAnuladoRestosPagarNaoProcessados : v.valorPagoAnuladoRestosPagarNaoProcessados,
               valorAnulacaoEmpenho : v.valorAnulacaoEmpenho,
               saldoBaixado : v.saldoBaixado,
               saldoAnulado : v.saldoAnulado,
               saldoPagar : v.saldoPagar,
               saldoLiquidar : v.saldoLiquidar,
               listaComprovantes : v.listaComprovantes ,
               listaRetencoes : v.listaRetencoes,
               listaAssinaturas: listaAssinaturas,
               ordenaString : ordenaString , 
               ordenaInteger : ordenaInteger
         ]
         fonte.inserirLinha([
         quebra: k?.quebra?:'',
         descricaoQuebra: k?.descricaoQuebra?:'',
         segundaQuebra: k?.segundaQuebra?:'',
         descricaoSegundaQuebra: k?.descricaoSegundaQuebra?:'',
         terceiraQuebra: k?.terceiraQuebra?:'',
         descricaoTerceiraQuebra: k?.descricaoTerceiraQuebra?:'',
         isPrimeiraQuebra :  isPrimeiraQuebra,
         isSegundaQuebra : isSegundaQuebra,
         isTerceiraQuebra : isTerceiraQuebra,
         q1 : q1,
         q2 : q2,
         q3 : q3,
         idEntidade : v.idEntidade,
         nomeEntidade : v.nomeEntidade,
         numeroEmpenho : Integer.valueOf(String.valueOf(v.numeroEmpenho)),
         anoEmpenho : v.anoEmpenho,
         tipoEmpenho : v.tipoEmpenho,
         especificacao : v.especificacao,
         numProcesso: v.numProcesso,
         anoProcesso: v.anoProcesso,
         proc : v.proc,
         SF: v.SF,
         data : v.data,
         numContaCredor : v.numContaCredor,
         digContaCredor : v.digContaCredor,
         ContaCredor: v.ContaCredor,
         numFuncao : v.numFuncao,
         numSubfuncao : v.numSubfuncao,
         numPrograma : v.numPrograma,
         numFuncional: v.numFuncional,
         numRecurso : v.numRecurso,
         numAcao : v.numAcao,
         numDespesa : v.numDespesa,
         numNaturezaDesp : v.numNaturezaDesp,
         numNaturezaEmp : v.numNaturezaEmp,
         idCredor : v.idCredor,
         idEmpenho : Integer.valueOf(String.valueOf(k.idEmpenho)),
         nomeCredor : v.nomeCredor,
         valorEmpenhadoBruto : v.valorEmpenhadoBruto,
         valorEmpenhadoAnulado : v.valorEmpenhadoAnulado,
         valorLiquidadoBruto : v.valorLiquidadoBruto,
         valorLiquidadoAnulado : v.valorLiquidadoAnulado,
         valorBaixadoBruto : v.valorBaixadoBruto,
         valorBaixadoAnulado : v.valorBaixadoAnulado,
         valorRetidoBruto : v.valorRetidoBruto,
         valorRetidoAnulado : v.valorRetidoAnulado,
         valorPagoRestosPagarProcessados : v.valorPagoRestosPagarProcessados,
         valorPagoRestosPagarNaoProcessados : v.valorPagoRestosPagarNaoProcessados,
         valorPagoAnuladoRestosPagarProcessados : v.valorPagoAnuladoRestosPagarProcessados,
         valorPagoAnuladoRestosPagarNaoProcessados : v.valorPagoAnuladoRestosPagarNaoProcessados,
         valorAnulacaoEmpenho : v.valorAnulacaoEmpenho,
         saldoBaixado : v.saldoBaixado,
         saldoAnulado : v.saldoAnulado,
         saldoPagar : v.saldoPagar,
         saldoLiquidar : v.saldoLiquidar,
         listaComprovantes : v.listaComprovantes ,
         listaRetencoes : v.listaRetencoes,
         listaAssinaturas: listaAssinaturas,
         ordenaString : ordenaString , 
         ordenaInteger : ordenaInteger,
           siaficIdentificacao : siaficIdentificacao
         ]); // finaliza a inserção das linhas
      }
   }senao{
      listaDepuracao << [
            quebra: k?.quebra?:'',
         descricaoQuebra: k?.descricaoQuebra?:'',
         segundaQuebra: k?.segundaQuebra?:'',
         descricaoSegundaQuebra: k?.descricaoSegundaQuebra?:'',
         terceiraQuebra: k?.terceiraQuebra?:'',
         descricaoTerceiraQuebra: k?.descricaoTerceiraQuebra?:'',
         isPrimeiraQuebra :  isPrimeiraQuebra,
         isSegundaQuebra : isSegundaQuebra,
         isTerceiraQuebra : isTerceiraQuebra,
         q1 : q1,
         q2 : q2,
         q3 : q3,
         idEntidade : v.idEntidade,
         nomeEntidade : v.nomeEntidade,
         numeroEmpenho : Integer.valueOf(String.valueOf(v.numeroEmpenho)),
         anoEmpenho : v.anoEmpenho,
         tipoEmpenho : v.tipoEmpenho,
         especificacao : v.especificacao,
         numProcesso: v.numProcesso,
         anoProcesso: v.anoProcesso,
         proc : v.proc,
         SF: v.SF,
         data : v.data,
         numContaCredor : v.numContaCredor,
         digContaCredor : v.digContaCredor,
         ContaCredor: v.ContaCredor,
         numFuncao : v.numFuncao,
         numSubfuncao : v.numSubfuncao,
         numPrograma : v.numPrograma,
         numFuncional: v.numFuncional,
         numRecurso : v.numRecurso,
         numAcao : v.numAcao,
         numDespesa : v.numDespesa,
         numNaturezaDesp : v.numNaturezaDesp,
         numNaturezaEmp : v.numNaturezaEmp,
         idCredor : v.idCredor,
         idEmpenho : Integer.valueOf(String.valueOf(k.idEmpenho)),
         nomeCredor : v.nomeCredor,
         valorEmpenhadoBruto : v.valorEmpenhadoBruto,
         valorEmpenhadoAnulado : v.valorEmpenhadoAnulado,
         valorLiquidadoBruto : v.valorLiquidadoBruto,
         valorLiquidadoAnulado : v.valorLiquidadoAnulado,
         valorBaixadoBruto : v.valorBaixadoBruto,
         valorBaixadoAnulado : v.valorBaixadoAnulado,
         valorRetidoBruto : v.valorRetidoBruto,
         valorRetidoAnulado : v.valorRetidoAnulado,
         valorPagoRestosPagarProcessados : v.valorPagoRestosPagarProcessados,
         valorPagoRestosPagarNaoProcessados : v.valorPagoRestosPagarNaoProcessados,
         valorPagoAnuladoRestosPagarProcessados : v.valorPagoAnuladoRestosPagarProcessados,
         valorPagoAnuladoRestosPagarNaoProcessados : v.valorPagoAnuladoRestosPagarNaoProcessados,
         valorAnulacaoEmpenho : v.valorAnulacaoEmpenho,
         saldoBaixado : v.saldoBaixado,
         saldoAnulado : v.saldoAnulado,
         saldoPagar : v.saldoPagar,
         saldoLiquidar : v.saldoLiquidar,
         listaComprovantes : v.listaComprovantes ,
         listaRetencoes : v.listaRetencoes,
         listaAssinaturas: listaAssinaturas,
         ordenaString : ordenaString , 
         ordenaInteger : ordenaInteger
      ]
      fonte.inserirLinha([
         quebra: k?.quebra?:'',
         descricaoQuebra: k?.descricaoQuebra?:'',
         segundaQuebra: k?.segundaQuebra?:'',
         descricaoSegundaQuebra: k?.descricaoSegundaQuebra?:'',
         terceiraQuebra: k?.terceiraQuebra?:'',
         descricaoTerceiraQuebra: k?.descricaoTerceiraQuebra?:'',
         isPrimeiraQuebra :  isPrimeiraQuebra,
         isSegundaQuebra : isSegundaQuebra,
         isTerceiraQuebra : isTerceiraQuebra,
         q1 : q1,
         q2 : q2,
         q3 : q3,
         idEntidade : v.idEntidade,
         nomeEntidade : v.nomeEntidade,
         numeroEmpenho : Integer.valueOf(String.valueOf(v.numeroEmpenho)),
         anoEmpenho : v.anoEmpenho,
         tipoEmpenho : v.tipoEmpenho,
         especificacao : v.especificacao,
         numProcesso: v.numProcesso,
         anoProcesso: v.anoProcesso,
         proc : v.proc,
         SF: v.SF,
         data : v.data,
         numContaCredor : v.numContaCredor,
         digContaCredor : v.digContaCredor,
         ContaCredor: v.ContaCredor,
         numFuncao : v.numFuncao,
         numSubfuncao : v.numSubfuncao,
         numPrograma : v.numPrograma,
         numFuncional: v.numFuncional,
         numRecurso : v.numRecurso,
         numAcao : v.numAcao,
         numDespesa : v.numDespesa,
         numNaturezaDesp : v.numNaturezaDesp,
         numNaturezaEmp : v.numNaturezaEmp,
         idCredor : v.idCredor,
         idEmpenho : Integer.valueOf(String.valueOf(k.idEmpenho)),
         nomeCredor : v.nomeCredor,
         valorEmpenhadoBruto : v.valorEmpenhadoBruto,
         valorEmpenhadoAnulado : v.valorEmpenhadoAnulado,
         valorLiquidadoBruto : v.valorLiquidadoBruto,
         valorLiquidadoAnulado : v.valorLiquidadoAnulado,
         valorBaixadoBruto : v.valorBaixadoBruto,
         valorBaixadoAnulado : v.valorBaixadoAnulado,
         valorRetidoBruto : v.valorRetidoBruto,
         valorRetidoAnulado : v.valorRetidoAnulado,
         valorPagoRestosPagarProcessados : v.valorPagoRestosPagarProcessados,
         valorPagoRestosPagarNaoProcessados : v.valorPagoRestosPagarNaoProcessados,
         valorPagoAnuladoRestosPagarProcessados : v.valorPagoAnuladoRestosPagarProcessados,
         valorPagoAnuladoRestosPagarNaoProcessados : v.valorPagoAnuladoRestosPagarNaoProcessados,
         valorAnulacaoEmpenho : v.valorAnulacaoEmpenho,
         saldoBaixado : v.saldoBaixado,
         saldoAnulado : v.saldoAnulado,
         saldoPagar : v.saldoPagar,
         saldoLiquidar : v.saldoLiquidar,
         listaComprovantes : v.listaComprovantes ,
         listaRetencoes : v.listaRetencoes,
         listaAssinaturas: listaAssinaturas,
         ordenaString : ordenaString , 
         ordenaInteger : ordenaInteger,
        siaficIdentificacao : siaficIdentificacao
         ]); // finaliza a inserção das linhas
   }  
   }

   //  for(i in listaDepuracao) imprimir i ;

   // retornar fonte de dados
   retornar fonte

