// importando um componente
utilitarios = importar "utilitarios_contabil_cloud";
siaficIdentificacao = utilitarios.siaficIdentificacao();

// MONTANDO O ESQUEMA DA FONTE DINAMICA
esquema = [ restosPagarAnterior: Esquema.numero,
            restosPagarQ1: Esquema.numero,
            restosPagarQ2: Esquema.numero,
            restosPagarQ3: Esquema.numero,
            totalRestosNaoProcessadosAnterior: Esquema.numero,
            totalRestosNaoProcessadosQ1: Esquema.numero,
            totalRestosNaoProcessadosQ2: Esquema.numero,
            totalRestosNaoProcessadosQ3: Esquema.numero,
            listaRestosNaoProcessados: Esquema.lista(Esquema.objeto([ restosNaoProcessadosDescricao: Esquema.caracter,
                                                                      restosNaoProcessadosAnterior: Esquema.numero,
                                                                      restosNaoProcessadosQ1: Esquema.numero,
                                                                      restosNaoProcessadosQ2: Esquema.numero,
                                                                      restosNaoProcessadosQ3: Esquema.numero ])),
            totalRestosProcessadosAnterior: Esquema.numero,
            totalRestosProcessadosQ1: Esquema.numero,
            totalRestosProcessadosQ2: Esquema.numero,
            totalRestosProcessadosQ3: Esquema.numero,
            listaRestosProcessados: Esquema.lista(Esquema.objeto([ restosProcessadosDescricao: Esquema.caracter,
                                                                   restosProcessadosAnterior: Esquema.numero,
                                                                   restosProcessadosQ1: Esquema.numero,
                                                                   restosProcessadosQ2: Esquema.numero,
                                                                   restosProcessadosQ3: Esquema.numero ])),
            totalServicosDividaAnterior: Esquema.numero,
            totalServicosDividaQ1: Esquema.numero,
            totalServicosDividaQ2: Esquema.numero, 
            totalServicosDividaQ3: Esquema.numero,
            listaServicosDivida: Esquema.lista(Esquema.objeto([ servicosDividaDescricao: Esquema.caracter,
                                                                servicosDividaAnterior: Esquema.numero,
                                                                servicosDividaQ1: Esquema.numero,
                                                                servicosDividaQ2: Esquema.numero,
                                                                servicosDividaQ3: Esquema.numero ])),
            totalDepositosAnterior: Esquema.numero,
            totalDepositosQ1: Esquema.numero,
            totalDepositosQ2: Esquema.numero,
            totalDepositosQ3: Esquema.numero,
            listaDepositos: Esquema.lista(Esquema.objeto([ depositosDescricao: Esquema.caracter,
                                                           depositosAnterior: Esquema.numero,
                                                           depositosQ1: Esquema.numero,
                                                           depositosQ2: Esquema.numero,
                                                           depositosQ3: Esquema.numero ])),
            totalGeralAnterior: Esquema.numero,
            totalGeralQ1: Esquema.numero,
            totalGeralQ2: Esquema.numero,
            totalGeralQ3: Esquema.numero,
            siaficIdentificacao: Esquema.caracter,
            listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                               cpf: Esquema.caracter,
                                               funcao: Esquema.caracter,
                                               complemento: Esquema.caracter ]) ];

fonte = Dados.dinamico.v2.novo(esquema); 

exercicio = parametros.exercicio.valor;
consolidado = parametros.consolidado?.selecionado?.valor?:nulo;
entidadesLista = parametros.entidade?.valor?:nulo;
emissao = parametros.emissao.selecionado.valor;
periodo = parametros.periodo.valor;
assinatura = parametros.assinatura?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null;

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

if(mostraLog){
  imprimir "Parametros de emissao:"
  imprimir "exercicio: $exercicio | consolidado: $consolidado | entidadesLista: $entidadesLista | emissao: $emissao | periodo: $periodo | assinatura: $assinatura"
}

listaEntidade = [];

// pré defininndo as entidades conforme os parâmetros
fonteEntidades = Dados.contabilidade.v1.entidades;
criterioEntidades = "";
if(consolidado == "N"){
  criterioEntidades = "id in ($entidadesLista)"
}else{
  criterioEntidades = "id > 0"
}

dadosEntidade = fonteEntidades.busca(campos:"id",
                                     criterio: criterioEntidades)

percorrer(dadosEntidade){ e ->
  listaEntidade << e.id
}

entidadesLista = "";
entidadesLista = listaEntidade.join(",");

// ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                      						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)	

/* DECLARACAO DE VARIAVEIS */
restosPagarAnterior = 0.0;
restosPagarQ1 = 0.0;
restosPagarQ2 = 0.0;
restosPagarQ3 = 0.0;
totalRestosNaoProcessadosAnterior = 0.0;
totalRestosNaoProcessadosQ1 = 0.0;
totalRestosNaoProcessadosQ2 = 0.0;
totalRestosNaoProcessadosQ3 = 0.0;
restosNaoProcessadosAnterior = 0.0;
restosNaoProcessadosQ1 = 0.0;
restosNaoProcessadosQ2 = 0.0;
restosNaoProcessadosQ3 = 0.0;
totalRestosProcessadosAnterior = 0.0;
totalRestosProcessadosQ1 = 0.0;
totalRestosProcessadosQ2 = 0.0;
totalRestosProcessadosQ3 = 0.0;
restosProcessadosAnterior = 0.0;
restosProcessadosQ1 = 0.0;
restosProcessadosQ2 = 0.0;
restosProcessadosQ3 = 0.0;
totalServicosDividaAnterior = 0.0;
totalServicosDividaQ1 = 0.0;
totalServicosDividaQ2 = 0.0;
totalServicosDividaQ3 = 0.0;
servicosDividaAnterior = 0.0;
servicosDividaDescricao = "";
servicosDividaQ1 = 0.0;
servicosDividaQ2 = 0.0;
servicosDividaQ3 = 0.0;
totalDepositosAnterior = 0.0;
totalDepositosQ1 = 0.0;
totalDepositosQ2 = 0.0;
totalDepositosQ3 = 0.0;
depositosDescricao = "";
depositosAnterior = 0.0;
depositosQ1 = 0.0;
depositosQ2 = 0.0;
depositosQ3 = 0.0;
totalGeralAnterior = 0.0;
totalGeralQ1 = 0.0;
totalGeralQ2 = 0.0;
totalGeralQ3 = 0.0;

listaRestosNaoProcessados = [];
listaRestosProcessados = [];
listaServicosDivida = [];
listaDepositos = [];

mapaRestos = [:];
mapaDivida = [:];
mapaDepositos = [:];

/*FIM DAS VARIAVEIS */


/* BUSCANDO DADOS DE RESTOS E DIVIDAS */

  for(ent in listaEntidade){

    // BUSCANDO A FONTE DE DADOS DE RESTOS
    fonteBalanceteRestosMensal = Dados.contabilidade.v1.balanceteRestosMensal;
    camposBalanceteRestosMensal = "valorPagoAnuladoRestosPagarProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarNaoProcessados, valorPagoRestosPagarNaoProcessados, valorCanceladoRestosPagarProcessados, "
    camposBalanceteRestosMensal += "valorCanceladoRestosPagarNaoProcessadosEmLiquidacao, valorCanceladoRestosPagarNaoProcessados, valorInscritoRestosPagarProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, "
    camposBalanceteRestosMensal += "valorInscritoRestosPagarNaoProcessados, valorRetidoAnulado, valorRetidoBruto, valorLiquidadoAnulado, valorLiquidadoBruto, valorEmLiquidadoAnulado, valorEmLiquidadoBruto, mes, exercicioOrigem, "
    camposBalanceteRestosMensal += "empenho(identificador, divida(numero, credor(nome)), precatorio(numero, credor(nome))), entidade(id, nome), exercicio(ano)"
  
    criterioBalanceteRestosMensal = "exercicio.ano = $exercicio and entidade.id = $ent";
  
  
    // BUSCANDO A FONTE DE DADOS DE EMPENHOS
    fonteBalanceteMensalEmpenhos = Dados.contabilidade.v1.balanceteMensalEmpenhos;
    camposBalanceteMensalEmpenhos = "valorEmpenhado, valorLiquidado, valorPago, empenho(exercicio(ano), identificador, divida(numero, credor(nome)), precatorio(numero, credor(nome)))"
  
    criterioBalanceteMensalEmpenhos = "exercicio.ano = $exercicio and entidade.id = $ent and resto = false";
  
  
    for(mes in 1..periodo) {

      criterioRestosPagarPeriodo = criterioBalanceteRestosMensal.concat(" and mes = $mes");
      dadosEmpenhosRestos = fonteBalanceteRestosMensal.busca(campos: camposBalanceteRestosMensal,
                                                             criterio: criterioRestosPagarPeriodo);
  
      for(restoPagar in dadosEmpenhosRestos) {
  
        if(emissao == "S") {

          chaveRestos = [ titulo: exercicio ]
          chaveDivida = [ titulo: exercicio ]
  
        }else{
  
          chaveRestos = [ titulo: restoPagar.exercicioOrigem ]
  
          if(restoPagar.empenho.identificador == "DIVIDA") {
            chaveDivida = [ titulo: restoPagar.empenho.divida.numero + " - " + restoPagar.empenho.divida.credor.nome ]
          }else if(restoPagar.empenho.identificador == "PRECATORIO") {
            chaveDivida = [ titulo: restoPagar.empenho.precatorio.numero + " - " + restoPagar.empenho.precatorio.credor.nome ]
          }
  
        }
  
        restosNaoProcessadosAnterior = 0.0;
        restosNaoProcessadosQ1 = 0.0;
        restosNaoProcessadosQ2 = 0.0;
        restosProcessadosAnterior = 0.0;
        restosProcessadosQ1 = 0.0;
        restosProcessadosQ2 = 0.0;
        servicosDividaAnterior = 0.0;
        servicosDividaQ2 = 0.0;
        servicosDividaQ1 = 0.0;
  
  
        if(restoPagar.empenho.identificador == "DIVIDA" || restoPagar.empenho.identificador == "PRECATORIO") {
  
          servicosDividaQ2 = ((restoPagar.valorPagoRestosPagarNaoProcessados + restoPagar.valorPagoRestosPagarProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao + restoPagar.valorCanceladoRestosPagarProcessados) - (restoPagar.valorPagoAnuladoRestosPagarNaoProcessados + restoPagar.valorPagoAnuladoRestosPagarProcessados));
          servicosDividaAnterior = (restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao + restoPagar.valorInscritoRestosPagarProcessados);
  
          if(mapaDivida[chaveDivida]) {
            mapaDivida[chaveDivida] << [ servicosDividaAnterior: mapaDivida[chaveDivida].servicosDividaAnterior + servicosDividaAnterior,
                                         servicosDividaQ1: mapaDivida[chaveDivida].servicosDividaQ1 + servicosDividaQ1,
                                         servicosDividaQ2: mapaDivida[chaveDivida].servicosDividaQ2 + servicosDividaQ2 ]
          }else{
            mapaDivida[chaveDivida] = [ servicosDividaAnterior: servicosDividaAnterior,
                                        servicosDividaQ1: servicosDividaQ1,
                                        servicosDividaQ2: servicosDividaQ2 ]
          }
  
        }else{
  
              restosNaoProcessadosQ2 = ((restoPagar.valorPagoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessados + restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao) - restoPagar.valorPagoAnuladoRestosPagarNaoProcessados);
              restosProcessadosQ2 = ((restoPagar.valorPagoRestosPagarProcessados + restoPagar.valorCanceladoRestosPagarProcessados) - restoPagar.valorPagoAnuladoRestosPagarProcessados);
  
              restosNaoProcessadosAnterior = (restoPagar.valorInscritoRestosPagarNaoProcessados + restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao);
              restosProcessadosAnterior = restoPagar.valorInscritoRestosPagarProcessados;
  
              //* @CON-80927: Adequação p/ restos não processados liquidados (passagem não processado p/ processado)
              valorPassagemResto = 0;
              if(periodo == 12){
                  valorPassagemResto = (restoPagar.valorLiquidadoBruto + restoPagar.valorPagoAnuladoRestosPagarNaoProcessados) - (restoPagar.valorLiquidadoAnulado + restoPagar.valorPagoRestosPagarNaoProcessados)
                  restosProcessadosQ1 = (restosProcessadosQ1 + valorPassagemResto);
                  restosNaoProcessadosQ2 = (restosNaoProcessadosQ2 + valorPassagemResto);
              }
  
          if(mapaRestos[chaveRestos]){
              mapaRestos[chaveRestos] << [ restosNaoProcessadosAnterior: mapaRestos[chaveRestos].restosNaoProcessadosAnterior + restosNaoProcessadosAnterior,
                                           restosNaoProcessadosQ1: mapaRestos[chaveRestos].restosNaoProcessadosQ1 + restosNaoProcessadosQ1,
                                           restosNaoProcessadosQ2: mapaRestos[chaveRestos].restosNaoProcessadosQ2 + restosNaoProcessadosQ2,
                                           restosProcessadosAnterior: mapaRestos[chaveRestos].restosProcessadosAnterior + restosProcessadosAnterior,
                                           restosProcessadosQ1: mapaRestos[chaveRestos].restosProcessadosQ1 + restosProcessadosQ1,
                                           restosProcessadosQ2: mapaRestos[chaveRestos].restosProcessadosQ2 + restosProcessadosQ2 ]
          }else{
            mapaRestos[chaveRestos] = [ restosNaoProcessadosAnterior: restosNaoProcessadosAnterior,
                                        restosNaoProcessadosQ1: restosNaoProcessadosQ1,
                                        restosNaoProcessadosQ2: restosNaoProcessadosQ2,
                                        restosProcessadosAnterior: restosProcessadosAnterior,
                                        restosProcessadosQ1: restosProcessadosQ1,
                                        restosProcessadosQ2: restosProcessadosQ2 ]
          }
  
        }
  
      } // FIM DA BUSCA NA FONTE DA RESTOS A PAGAR
      
      criterioBalancetePeriodo = criterioBalanceteMensalEmpenhos.concat(" and mes = $mes");
      dadosBalanceteDespesa = fonteBalanceteMensalEmpenhos.busca(campos: camposBalanceteMensalEmpenhos,
                                                                 criterio: criterioBalancetePeriodo);
  
      for(balanceteDespesa in dadosBalanceteDespesa) {
  
        restosNaoProcessadosAnterior = 0.0;
        restosNaoProcessadosQ1 = 0.0;
        restosNaoProcessadosQ2 = 0.0;
        restosProcessadosAnterior = 0.0;
        restosProcessadosQ1 = 0.0;
        restosProcessadosQ2 = 0.0;
        servicosDividaAnterior = 0.0;
        servicosDividaQ1 = 0.0;
        servicosDividaQ2 = 0.0;
  
        if(emissao == "S" ) {
  
          chaveRestos = [ titulo: exercicio ]
          chaveDivida = [ titulo: exercicio ]
  
        }else{
  
          chaveRestos = [ titulo: balanceteDespesa.empenho.exercicio.ano ]
  
          if(balanceteDespesa.empenho.identificador == "DIVIDA"){
            chaveDivida = [ titulo: balanceteDespesa.empenho.divida.numero + " - " + balanceteDespesa.empenho.divida.credor.nome ]
          }else if(balanceteDespesa.empenho.identificador == "PRECATORIO"){
            chaveDivida = [ titulo: balanceteDespesa.empenho.precatorio.numero + " - " + balanceteDespesa.empenho.precatorio.credor.nome ]
          }
  
        }
  
  
        if(balanceteDespesa.empenho.identificador == "DIVIDA" || balanceteDespesa.empenho.identificador == "PRECATORIO") {
  
          servicosDividaQ1 = (balanceteDespesa.valorEmpenhado);
          servicosDividaQ2 = (balanceteDespesa.valorPago);
  
          if(mapaDivida[chaveDivida]) {
            mapaDivida[chaveDivida] << [ servicosDividaAnterior: mapaDivida[chaveDivida].servicosDividaAnterior + servicosDividaAnterior,
                                         servicosDividaQ1: mapaDivida[chaveDivida].servicosDividaQ1 + servicosDividaQ1,
                                         servicosDividaQ2: mapaDivida[chaveDivida].servicosDividaQ2 + servicosDividaQ2 ]
          }else{
            mapaDivida[chaveDivida] = [ servicosDividaAnterior: servicosDividaAnterior,
                                        servicosDividaQ1: servicosDividaQ1,
                                        servicosDividaQ2: servicosDividaQ2 ]
          }
  
        }else{ // IDENTIFICADOR DIFERENTE DE DÍVIDA E PRECATÓRIO
  
          restosNaoProcessadosQ1 = (balanceteDespesa.valorEmpenhado - balanceteDespesa.valorLiquidado);
          restosProcessadosQ1 = (balanceteDespesa.valorLiquidado - balanceteDespesa.valorPago);
  
          if(mapaRestos[chaveRestos]) {
            mapaRestos[chaveRestos] << [ restosNaoProcessadosAnterior: mapaRestos[chaveRestos].restosNaoProcessadosAnterior + restosNaoProcessadosAnterior,
                                         restosProcessadosAnterior: mapaRestos[chaveRestos].restosProcessadosAnterior + restosProcessadosAnterior,
                                         restosNaoProcessadosQ1: mapaRestos[chaveRestos].restosNaoProcessadosQ1 + restosNaoProcessadosQ1,
                                         restosProcessadosQ1: mapaRestos[chaveRestos].restosProcessadosQ1 + restosProcessadosQ1,
                                         restosNaoProcessadosQ2: mapaRestos[chaveRestos].restosNaoProcessadosQ2 + restosNaoProcessadosQ2,
                                         restosProcessadosQ2: mapaRestos[chaveRestos].restosProcessadosQ2 + restosProcessadosQ2 ]
          }else{
            mapaRestos[chaveRestos] = [ restosNaoProcessadosAnterior: restosNaoProcessadosAnterior,
                                        restosProcessadosAnterior: restosProcessadosAnterior,
                                        restosNaoProcessadosQ1 : restosNaoProcessadosQ1,
                                        restosProcessadosQ1 : restosProcessadosQ1,
                                        restosNaoProcessadosQ2: restosNaoProcessadosQ2,
                                        restosProcessadosQ2: restosProcessadosQ2 ]
          }
  
        }
  
      } // FIM DA BUSCA NO BALANCETE DA DESPESA
  
    } // FIM DO FOR NO MESES

  }

  mapRetencoesReceitas = [:];
  
  filtroReceitasExtrasExercicio = "entidade.id in ($entidadesLista)"
  dadosReceitasExtrasExercicio = Dados.contabilidade.v1.receitasExtrasExercicio.busca(criterio: filtroReceitasExtrasExercicio,
                                                                                      campos: "id,receitaExtra(id,descricao,tipo),entidade.id")
  
  for (itemRec in dadosReceitasExtrasExercicio) {
    chave = [id: itemRec.id,
             tipo: "RECEITA_EXTRA",
             entidade: itemRec.entidade.id]
    if(!mapRetencoesReceitas[chave]){
      mapRetencoesReceitas[chave] = [id: itemRec.receitaExtra.id,
                                     descricao: itemRec.receitaExtra.descricao,
                                     tipo: itemRec.receitaExtra.tipo,
                                     pagamentoAntecipado: (itemRec.receitaExtra.tipo == "PAGAMENTO_ANTECIPADO" ? true : false)]
    }
  }

  
  filtroRetencoesExercicios = "entidade.id in ($entidadesLista)"
  dadosRetencoesExercicios = Dados.contabilidade.v1.retencoesExercicios.busca(criterio: filtroRetencoesExercicios,campos: "id,retencao(id,descricao,tipo,pagamentoAntecipado),entidade.id")
  
  for (itemRet in dadosRetencoesExercicios) { 
    chave = [id: itemRet.id,
             tipo: "RETENCAO",
             entidade: itemRet.entidade.id]
    if(!mapRetencoesReceitas[chave]){
      mapRetencoesReceitas[chave] = [id: itemRet.retencao.id,
                                     descricao: itemRet.retencao.descricao,
                                     tipo: itemRet.retencao.tipo,
                                     pagamentoAntecipado: itemRet.retencao.pagamentoAntecipado]
    }
  }

  // BUSCANDO DADOS DE DEPÓSITOS
  fonteSaldosDispRecursos = Dados.contabilidade.v1.saldosDisponibilidadeRecursos;
  camposSaldosDispRecursos = "saldoAnterior, saldoEntrada, saldoSaida, saldoAtual, enquadramento, entidade.id, ";
  camposSaldosDispRecursos += "contaBancariaEntidade.id, dinheiro, retencaoExercicio.id, receitaExtraExercicio.id,id";
  
  parametroData = [ dataInicial: "$exercicio-01-01",
                    dataFinal: utilitarios.ultimoDiaMes(periodo,exercicio).format('yyyy-MM-dd') ]
  
  filtroSaldosDispRecursos = "enquadramento in ('COMPROMETIDO')"
 	
  for(itemEntidade in listaEntidade) {
	def lIdsDuplicados = [].toSet()
    for(map in mapRetencoesReceitas.findAll{it.key.entidade == itemEntidade}.collect{it.key}.collate(100)){

      filtroSaldosDispRecursosEntidade = filtroSaldosDispRecursos.concat(" and (receitaExtraExercicio.id in (${map?.findAll{it.tipo  == "RECEITA_EXTRA"}?.collect{it.id}?.join(',')?:0}) or retencaoExercicio.id in (${map?.findAll{it.tipo  == "RETENCAO"}?.collect{it.id}?.join(',')?:0})) and entidade.id = $itemEntidade");
      println "filtroSaldosDispRecursosEntidade: ${filtroSaldosDispRecursosEntidade}"
      dadosSaldosDispRecursos = fonteSaldosDispRecursos.busca(campos: camposSaldosDispRecursos,
                                                              criterio: filtroSaldosDispRecursosEntidade,
                                                              parametros: parametroData,
                                                              ordenacao: "receitaExtraExercicio.id, retencaoExercicio.id asc");
  
      for(itemSDR in dadosSaldosDispRecursos) {
        if(lIdsDuplicados.contains(itemSDR.id)){continue}
        lIdsDuplicados.add(itemSDR.id) //@CON-XXX - existem registros que possuem tantoi receita extra como retenção na mesma movimentação e não deve duplicar.
        descricao = "";
        tipo = ""
        isPagamentoAntecipado = true;
  
        if(itemSDR.receitaExtraExercicio.id > 0){
          chave = [id: itemSDR.receitaExtraExercicio.id,
                   tipo: "RECEITA_EXTRA",
                   entidade: itemSDR.entidade.id]
          if(mapRetencoesReceitas[chave]){
            descricao = mapRetencoesReceitas[chave].descricao;
            tipo = mapRetencoesReceitas[chave].tipo;
            isPagamentoAntecipado = mapRetencoesReceitas[chave].pagamentoAntecipado;        
          }
        }else{
          chave = [id: itemSDR.retencaoExercicio.id,
                   tipo: "RETENCAO",
                   entidade: itemSDR.entidade.id]
          if(mapRetencoesReceitas[chave]){
            descricao = mapRetencoesReceitas[chave].descricao;
            tipo = mapRetencoesReceitas[chave].tipo;
            isPagamentoAntecipado = mapRetencoesReceitas[chave].pagamentoAntecipado;  
          }
        }
  
        isTransferencia = (itemSDR.receitaExtraExercicio.id > 0 && tipo in ["TRANSFERENCIA_FINANCEIRA","TRANSFERENCIA_DUODECIMO"] ? true : false);
  
        if(/*!isPagamentoAntecipado &&*/ !isTransferencia) {
  
          if(emissao == "S") {
            chaveDepositos = [ titulo: exercicio ]
          }else{
            chaveDepositos = [ titulo: descricao ]
          }
  
          if(mapaDepositos[chaveDepositos]) {
            mapaDepositos[chaveDepositos] << [ depositosAnterior: mapaDepositos[chaveDepositos].depositosAnterior + itemSDR.saldoAnterior,
                                               depositosQ1: mapaDepositos[chaveDepositos].depositosQ1 + itemSDR.saldoEntrada,
                                               depositosQ2: mapaDepositos[chaveDepositos].depositosQ2 + itemSDR.saldoSaida,
                                               depositosQ3: mapaDepositos[chaveDepositos].depositosQ3 + itemSDR.saldoAtual ]
          }else{
            mapaDepositos[chaveDepositos] = [ depositosAnterior: itemSDR.saldoAnterior,
                                              depositosQ1: itemSDR.saldoEntrada,
                                              depositosQ2: itemSDR.saldoSaida,
                                              depositosQ3: itemSDR.saldoAtual ]
          }
  
        }
  
      } // FIM do FOR dadosSaldosDispRecursos
  
    }//FIM do collate

  }// FIM do FOR listaEntidade

/* INSERINDO DADOS NA LISTA DE RESTOS A PAGAR */
  mapaRestos.each{ chaveRestos, valor ->

    if(valor.restosNaoProcessadosAnterior != 0 || valor.restosNaoProcessadosQ1 != 0 || valor.restosNaoProcessadosQ2 != 0) {

      totalRestosNaoProcessadosAnterior += valor.restosNaoProcessadosAnterior;
      totalRestosNaoProcessadosQ1 += valor.restosNaoProcessadosQ1;
      totalRestosNaoProcessadosQ2 += valor.restosNaoProcessadosQ2;
      totalRestosNaoProcessadosQ3 += ((valor.restosNaoProcessadosAnterior + valor.restosNaoProcessadosQ1) - valor.restosNaoProcessadosQ2);

      listaRestosNaoProcessados << [ restosNaoProcessadosDescricao: chaveRestos.titulo,
                                     restosNaoProcessadosAnterior: valor.restosNaoProcessadosAnterior,
                                     restosNaoProcessadosQ1: valor.restosNaoProcessadosQ1,
                                     restosNaoProcessadosQ2: valor.restosNaoProcessadosQ2,
                                     restosNaoProcessadosQ3: ((valor.restosNaoProcessadosAnterior + valor.restosNaoProcessadosQ1) - valor.restosNaoProcessadosQ2) ]

    }

    if(valor.restosProcessadosAnterior != 0 || valor.restosProcessadosQ1 != 0 || valor.restosProcessadosQ2 != 0) {

      totalRestosProcessadosAnterior += valor.restosProcessadosAnterior;
      totalRestosProcessadosQ1 += valor.restosProcessadosQ1;
      totalRestosProcessadosQ2 += valor.restosProcessadosQ2;
      totalRestosProcessadosQ3 += ((valor.restosProcessadosAnterior + valor.restosProcessadosQ1) - valor.restosProcessadosQ2);

      listaRestosProcessados << [ restosProcessadosDescricao: chaveRestos.titulo,
                                  restosProcessadosAnterior: valor.restosProcessadosAnterior,
                                  restosProcessadosQ1: valor.restosProcessadosQ1,
                                  restosProcessadosQ2: valor.restosProcessadosQ2,
                                  restosProcessadosQ3: ((valor.restosProcessadosAnterior + valor.restosProcessadosQ1) - valor.restosProcessadosQ2) ]

    }

  }


/* INSERINDO DADOS NA LISTA DE SERVICOS DA DIVIDA */
  mapaDivida.each{ chaveDivida, valor ->

    if(valor.servicosDividaAnterior != 0 || valor.servicosDividaQ1 != 0 || valor.servicosDividaQ2 != 0) {

      totalServicosDividaAnterior += valor.servicosDividaAnterior;
      totalServicosDividaQ1 += valor.servicosDividaQ1;
      totalServicosDividaQ2 += valor.servicosDividaQ2;
      totalServicosDividaQ3 += ((valor.servicosDividaAnterior + valor.servicosDividaQ1) - valor.servicosDividaQ2);

      listaServicosDivida << [ servicosDividaDescricao: chaveDivida.titulo,
                               servicosDividaAnterior: valor.servicosDividaAnterior,
                               servicosDividaQ1: valor.servicosDividaQ1,
                               servicosDividaQ2: valor.servicosDividaQ2,
                               servicosDividaQ3: ((valor.servicosDividaAnterior + valor.servicosDividaQ1) - valor.servicosDividaQ2) ]

    }

  }


/* INSERINDO OS DADOS NA LISTA DE DEPOSITOS */
  mapaDepositos.each{ chaveDepositos, valor ->

    if(valor.depositosAnterior != 0 || valor.depositosQ1 != 0 || valor.depositosQ2 != 0 || valor.depositosQ3 != 0) {

      totalDepositosAnterior += valor.depositosAnterior;
      totalDepositosQ1 += valor.depositosQ1;
      totalDepositosQ2 += valor.depositosQ2;
      totalDepositosQ3 += valor.depositosQ3;

      listaDepositos << [ depositosDescricao: chaveDepositos.titulo,
                          depositosAnterior: valor.depositosAnterior,
                          depositosQ1: valor.depositosQ1,
                          depositosQ2: valor.depositosQ2,
                          depositosQ3: valor.depositosQ3 ]

    }

  }


/* TOTALIZADORES */
  restosPagarAnterior = (totalRestosNaoProcessadosAnterior + totalRestosProcessadosAnterior);
  restosPagarQ1 = (totalRestosNaoProcessadosQ1 + totalRestosProcessadosQ1);
  restosPagarQ2 = (totalRestosNaoProcessadosQ2 + totalRestosProcessadosQ2);
  restosPagarQ3 = (totalRestosNaoProcessadosQ3 + totalRestosProcessadosQ3);

  totalGeralAnterior = (restosPagarAnterior + totalServicosDividaAnterior + totalDepositosAnterior);
  totalGeralQ1 = (restosPagarQ1 + totalServicosDividaQ1 + totalDepositosQ1);
  totalGeralQ2 = (restosPagarQ2 + totalServicosDividaQ2 + totalDepositosQ2);
  totalGeralQ3 = (restosPagarQ3 + totalServicosDividaQ3 + totalDepositosQ3);
/* TOTALIZADORES */


/* ADICIONANDO LINHA VAZIA PARA ESPAÇAMENTO ENTRE OS QUADROS */
  if(listaRestosProcessados.size() > 0) {
    listaRestosProcessados << [ restosProcessadosDescricao: " ",
                                restosProcessadosAnterior: 0.0,
                                restosProcessadosQ1: 0.0,
                                restosProcessadosQ2: 0.0,
                                restosProcessadosQ3: 0.0 ]
  }

  if(listaServicosDivida.size() > 0) {
    listaServicosDivida = listaServicosDivida.sort{ it.servicosDividaDescricao }
    listaServicosDivida << [ servicosDividaDescricao: " ",
                             servicosDividaAnterior: 0.0,
                             servicosDividaQ1: 0.0,
                             servicosDividaQ2: 0.0,
                             servicosDividaQ3: 0.0 ]
  }

  if(listaDepositos.size() > 0) {
    listaDepositos = listaDepositos.sort{ it.depositosDescricao }
    listaDepositos << [ depositosDescricao: " ",
                        depositosAnterior: 0.0,
                        depositosQ1: 0.0,
                        depositosQ2: 0.0,
                        depositosQ3: 0.0 ]
  }



fonte.inserirLinha([ restosPagarAnterior: restosPagarAnterior,
                     restosPagarQ1: restosPagarQ1,
                     restosPagarQ2: restosPagarQ2,
                     restosPagarQ3: restosPagarQ3,
                     totalRestosNaoProcessadosAnterior: totalRestosNaoProcessadosAnterior,
                     totalRestosNaoProcessadosQ1: totalRestosNaoProcessadosQ1,
                     totalRestosNaoProcessadosQ2: totalRestosNaoProcessadosQ2,
                     totalRestosNaoProcessadosQ3: totalRestosNaoProcessadosQ3,
                     listaRestosNaoProcessados: listaRestosNaoProcessados,
                     totalRestosProcessadosAnterior: totalRestosProcessadosAnterior,
                     totalRestosProcessadosQ1: totalRestosProcessadosQ1,
                     totalRestosProcessadosQ2: totalRestosProcessadosQ2,
                     totalRestosProcessadosQ3: totalRestosProcessadosQ3,
                     listaRestosProcessados: listaRestosProcessados,
                     totalServicosDividaAnterior: totalServicosDividaAnterior,
                     totalServicosDividaQ1: totalServicosDividaQ1,
                     totalServicosDividaQ2: totalServicosDividaQ2,
                     totalServicosDividaQ3: totalServicosDividaQ3,
                     listaServicosDivida: listaServicosDivida,
                     totalDepositosAnterior: totalDepositosAnterior,
                     totalDepositosQ1: totalDepositosQ1,
                     totalDepositosQ2: totalDepositosQ2,
                     totalDepositosQ3: totalDepositosQ3,
                     listaDepositos: listaDepositos,
                     totalGeralAnterior: totalGeralAnterior,
                     totalGeralQ1: totalGeralQ1,
                     totalGeralQ2: totalGeralQ2,
                     totalGeralQ3: totalGeralQ3,
                     listaAssinaturas: listaAssinaturas,
                     siaficIdentificacao: siaficIdentificacao]);

retornar fonte;