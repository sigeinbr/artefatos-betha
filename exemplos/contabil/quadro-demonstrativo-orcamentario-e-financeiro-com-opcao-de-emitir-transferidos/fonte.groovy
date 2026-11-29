// Gera a definição da fonte de dados dinâmica
esquema = [
  entidadeId			: Esquema.inteiro,
  entidadeNome			: Esquema.caracter,
  mes 					: Esquema.inteiro,
  valorRealizadoReceita : Esquema.numero,
  valorRealizadoReceita : Esquema.numero,
  valorRealizadoDespesa : Esquema.numero,
  valorOrcamentario		: Esquema.numero,
  tipo_ds_orcamentario	: Esquema.caracter,
  valorAcumuladoOrcamentario	:  Esquema.numero,
  tipo_ds_acumuladoOrcamentario	: Esquema.caracter,
  valorAtivoFinanceiro			: Esquema.numero,
  valorPassivoFinanceiro		: Esquema.numero,
  deficitSuperavitFinanceiro	: Esquema.numero,
  tipo_ds_financeiro			: Esquema.caracter,
  nomeAssinante1 	: Esquema.caracter,
  funcaoAssinante1 	: Esquema.caracter,
  nomeAssinante2 	: Esquema.caracter,
  funcaoAssinante2 	: Esquema.caracter,
  nomeAssinante3 	: Esquema.caracter,
  funcaoAssinante3 	: Esquema.caracter,
  nomeAssinante4 	: Esquema.caracter,
  funcaoAssinante4 	: Esquema.caracter,
  nomeAssinante5 	: Esquema.caracter,
  funcaoAssinante5 	: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema)

/*------PARAMETROS E VARIAVEIS------*/
    // Organiza os parâmetros recebidos;
    p_exercicio       =  parametros.p_exercicio.valor;
    p_consolidado     = parametros.p_consolidado.selecionado.valor;
    p_entidadeId      = parametros.p_entidadeId.valor?:nulo;
    p_periodo_final   = parametros.p_periodo_final.selecionado?.valor?:nulo;
	p_periodo_final   = Numeros.numero(p_periodo_final);
    p_situacaoDespesa = parametros.p_situacaoDespesa.selecionado.valor?:"EMPENHADAS";
    p_recurso         = parametros.p_recurso.valor?:nulo;
    p_assinantes 	  = parametros.p_assinantes?.valor?:nulo;
	p_transferencias  = parametros.p_transferencias.selecionado.valor?:nulo
    // Configura as variáveis advindas de parâmetros de seleção múltipla
    se(p_entidadeId) { 
      p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); }

    se(p_recurso) { 
      p_recurso= ("" + p_recurso).expressao(~/[\[\]]/).substituirPor(""); }

    // Lógica para calcular a vigência do período
    se(p_periodo_final) {
      mesInicio = 1;
      mesFim  = p_periodo_final;  
    }

    despesasEmpenhadas = false;
    se(p_situacaoDespesa) {
      se (p_situacaoDespesa == "EMPENHADAS"){despesasEmpenhadas = true}
    }

    // Declaração de demais variáveis utilizadas na lógica
    mapaComportamento = [:];

    //CRIANDO O MAPA
    percorrer(ate:12){  
      mesMov = (""+indice);
      chaveMapa = [mes: mesMov]; 
      
      se(!mapaComportamento[chaveMapa]){
        mapaComportamento[chaveMapa] = [
          valorRealizadoReceita: 0.00,
          valorRealizadoDespesa: 0.00,
          valorAtivoFinanceiro: 0.00,
          valorPassivoFinanceiro: 0.00  
        ];     
      }
    }
/*------FIM PARAMETROS E VARIAVEIS------*/

/*------FONTE DOS ASSINANTES------*/
    assinantes = Dados.contabilidade.v1.assinatura ;
    camposAssinantes = "assinante.nome,assinante.cpfFormatado,assinante.funcao,assinante.complemento,ordem";

    se (p_assinantes != nulo){
      criterioAssinantes = "grupoConfiguracaoAssinatura.id = $p_assinantes";
    }senao{
      criterioAssinantes = "grupoConfiguracaoAssinatura.id = 0";
    }

    nomeAssinante1 ="";
    funcaoAssinante1 ="";
    nomeAssinante2 ="";
    funcaoAssinante2 ="";
    nomeAssinante3 ="";
    funcaoAssinante3 ="";
    nomeAssinante4 ="";
    funcaoAssinante4 ="";
    nomeAssinante5 ="";
    funcaoAssinante5 ="";

    percorrer(assinantes.busca(campos: camposAssinantes,criterio:criterioAssinantes,ordenacao:"assinante.ordem asc")){ assinatura ->
      
      se(assinatura.ordem == 1){
        nomeAssinante1 = assinatura.assinante.nome;
        funcaoAssinante1 = assinatura.assinante.funcao;
        continuar();
      }
      se(assinatura.ordem == 2){
        nomeAssinante2 = assinatura.assinante?.nome;
        funcaoAssinante2 = assinatura.assinante?.funcao;
        continuar();
      }
      se(assinatura.ordem == 3){
        nomeAssinante3 = assinatura.assinante?.nome;
        funcaoAssinante3 = assinatura.assinante?.funcao;
        continuar();
      }
      se(assinatura.ordem == 4){
        nomeAssinante4 = assinatura.assinante?.nome;
        funcaoAssinante4 = assinatura.assinante?.funcao;
        continuar();
      }
      se(assinatura.ordem == 5){
        nomeAssinante5 = assinatura.assinante?.nome;
        funcaoAssinante5 = assinatura.assinante?.funcao;
        continuar();
      }
    }
/*------FIM FONTE DOS ASSINANTES------*/

/*----------BUSCA EXERCICIO IMPLANTAÇÃO---------------*/
exercicioImplantacao = 9999
if(p_consolidado == 'S'){  
  fonteDados = Dados.contabilidade.v1.entidades.busca(campos : "id");  
}else{
  fonteDados = Dados.contabilidade.v1.entidades.busca(campos : "id", criterio : "id in ($p_entidadeId)");
}
for(entidades in fonteDados) { 
  fonteSaldo = Dados.contabilidade.v1.operacoesBancarias.saldosIniciaisBancarios;
  fonteSaldo = fonteSaldo.busca(campos: "id, operacaoBancaria(exercicio(ano), entidade(id, nome))", criterio : "operacaoBancaria.entidade.id = $entidades.id",ordenacao: "operacaoBancaria.exercicio.ano asc",primeiro : true)
  if(fonteSaldo.isEmpty()){continue;}  
  if(fonteSaldo.operacaoBancaria.exercicio.ano < exercicioImplantacao){    
    exercicioImplantacao = fonteSaldo.operacaoBancaria.exercicio.ano
  }
}
//imprimir "exercicioImplantacao: " + exercicioImplantacao

/*------FIM EXERCICIO IMPLANTAÇÃO------*/

/*----------BUSCA SALDOS INICIAIS---------------*/
    
    /*
    Logica de cálculo  
    Disponivel(ATIVO) >> totalDisponivelInicialBancario + totalDisponivelInicialDinheiro + totalDisponivelInicialExtra;
    Comprometido(PASSIVO) >> totalComprometidoInicialExtra + totalComprometidoMovimentacaoEmpenho */

    //Inicialização das variaveis    
    if(mesFim != 12){
      diaFinal = (Datas.data(p_exercicio,(mesFim+1),1) - 1.dia) 
    }else{
      diaFinal = Datas.data(p_exercicio,mesFim,31) 
    }
    diaFinal = diaFinal.formatar('yyyy-MM-dd')

    
    //Busca ano implantação
    fonteAnoSaldoInicialBancario = Dados.contabilidade.v1.operacoesBancarias.saldosIniciaisBancarios;
    anoSaldoInicialBancario = p_exercicio;
    
    // fonte "Saldos Iniciais Bancários"
    fonteSaldoInicialBancario = Dados.contabilidade.v1.operacoesBancarias.saldosIniciaisBancarios;
    camposSaldoBancario = "operacaoBancaria.id, operacaoBancaria.exercicio.ano, operacaoBancaria.valor";
    //criterioSaldoBancario = "operacaoBancaria.exercicio.ano = $p_exercicio and operacaoBancaria.data <= $diaFinal";
      criterioSaldoBancario = "(operacaoBancaria.exercicio.ano >= $exercicioImplantacao and operacaoBancaria.exercicio.ano < $p_exercicio or (operacaoBancaria.exercicio.ano = $p_exercicio and operacaoBancaria.data <= $diaFinal))";
    se(p_entidadeId) {
      criterioSaldoBancario += " and operacaoBancaria.entidade.id in ($p_entidadeId)"; }
    
    idsOperacoesBancarias = []; 
    percorrer(fonteSaldoInicialBancario.busca(campos:camposSaldoBancario, criterio:criterioSaldoBancario)){ saldoInicialBancario -> 
      
      // Busca ids das Operações bancarias dos saldos iniciais bancarios
      idsOperacoesBancarias << saldoInicialBancario.operacaoBancaria.id;
    } // fim percorrer fonte
    
    //Se houver saldosIniciais Bancarios, percorre os recursos vinculados às operações
    if (!idsOperacoesBancarias.isEmpty()){
      idsOperacoesBancarias = idsOperacoesBancarias.join(',');
      // fonte "Recursos Operações Bancarias"
      fonteRecursoOperacaoBancaria = Dados.contabilidade.v1.recursos.operacoesBancarias;
      campoRecursosSaldoBancario = "operacaoBancaria.id, operacaoBancaria.valor, operacaoBancaria.data, recursoVinculo.recurso.tipo, recursoVinculo.valor, recursoVinculo.tipoPositivoNegativo";
      criterioRecursoSaldoBancario = "operacaoBancaria.id in ($idsOperacoesBancarias)";
      se(p_entidadeId) {
        criterioRecursoSaldoBancario += " and operacaoBancaria.entidade.id in ($p_entidadeId)"; }
      se(p_recurso) {
        criterioRecursoSaldoBancario += " and recursoVinculo.recurso.id in ($p_recurso)"; }
      
      percorrer(fonteRecursoOperacaoBancaria.busca(campos:campoRecursosSaldoBancario, criterio:criterioRecursoSaldoBancario)){ recursoOperacaoBancaria -> 
        tipoPositivoNegativo = recursoOperacaoBancaria.recursoVinculo.tipoPositivoNegativo;
        valorSaldo = 0.0;
        totalDisponivelInicialBancario = 0.0;
        
        if (tipoPositivoNegativo == "POSITIVO"){
          valorSaldo += recursoOperacaoBancaria.recursoVinculo.valor;
        }else if(tipoPositivoNegativo == "NEGATIVO"){
          valorSaldo -= recursoOperacaoBancaria.recursoVinculo.valor;
        }
        totalDisponivelInicialBancario = valorSaldo;
        
        grupo = [
          mes: ""+Datas.mes(recursoOperacaoBancaria.operacaoBancaria.data)
        ];
        se(mapaComportamento[grupo]) {
          mapaComportamento[grupo] << [
            valorAtivoFinanceiro: mapaComportamento[grupo].valorAtivoFinanceiro + totalDisponivelInicialBancario           
          ];
        }senao{
        mapaComportamento[grupo] = [          
          valorAtivoFinanceiro: totalDisponivelInicialBancario
        ];    
      }
        
        
      } // fim percorrer fonte
    }
    
    // fonte "Recursos Saldos Iniciais em Dinheiro"  
    fonteRecursoSaldoInicialDinheiro = Dados.contabilidade.v1.recursoSaldoInicialEmDinheiro;
    camposRecursoSaldoDinheiro = "saldoInicialEmDinheiro.exercicio.ano, saldoInicialEmDinheiro.data, recursoVinculo.recurso.tipo, recursoVinculo.tipoPositivoNegativo, recursoVinculo.valor";
    //criterioRecursoSaldoDinheiro = "exercicio.ano = $anoSaldoInicialBancario and saldoInicialEmDinheiro.data <= $diaFinal";
    criterioRecursoSaldoDinheiro = "(exercicio.ano >= $exercicioImplantacao and exercicio.ano < $anoSaldoInicialBancario or (exercicio.ano = $anoSaldoInicialBancario and saldoInicialEmDinheiro.data <= $diaFinal))";
      se(p_entidadeId) {
      criterioRecursoSaldoDinheiro += " and entidade.id in ($p_entidadeId)"; }
    se(p_recurso) {
        criterioRecursoSaldoDinheiro += " and recursoVinculo.recurso.id in ($p_recurso)"; }

    percorrer(fonteRecursoSaldoInicialDinheiro.busca(campos:camposRecursoSaldoDinheiro, criterio:criterioRecursoSaldoDinheiro)){ recursoSaldoInicialDinheiro -> 
      tipoPositivoNegativo = recursoSaldoInicialDinheiro.recursoVinculo.tipoPositivoNegativo;
      valorSaldo = 0.0;
      totalDisponivelInicialDinheiro = 0.0;
      
      if (tipoPositivoNegativo == "POSITIVO"){
        valorSaldo += recursoSaldoInicialDinheiro.recursoVinculo.valor;
      }else if(tipoPositivoNegativo == "NEGATIVO"){
        valorSaldo -= recursoSaldoInicialDinheiro.recursoVinculo.valor;
      }
      totalDisponivelInicialDinheiro = valorSaldo;
      
      grupo = [
        mes: ""+Datas.mes(recursoSaldoInicialDinheiro.saldoInicialEmDinheiro.data)
      ];
      se(mapaComportamento[grupo]) {
        mapaComportamento[grupo] << [
          valorAtivoFinanceiro: mapaComportamento[grupo].valorAtivoFinanceiro + totalDisponivelInicialDinheiro      
        ];
      }senao{
        mapaComportamento[grupo] = [          
          valorAtivoFinanceiro: totalDisponivelInicialDinheiro
        ];    
      }
      
    } // fim percorrer fonte
    
    // fonte "Recursos Saldos Iniciais Extraorcamentários"
    fonteRecursoSaldoInicialExtra = Dados.contabilidade.v1.recursosSaldosIniciaisExtras;
    camposRecursoSaldoExtra = "saldoInicialExtra.data, recursoVinculo.recurso.tipo, recursoVinculo.tipoPositivoNegativo, recursoVinculo.valor, saldoInicialExtra.retencao.pagamentoAntecipado, saldoInicialExtra.retencao.id, saldoInicialExtra.receitaExtra.tipo, saldoInicialExtra.receitaExtra.id";
    //criterioRecursoSaldoExtra = "saldoInicialExtra.data >= $anoSaldoInicialBancario-01-01 and saldoInicialExtra.data <= $diaFinal";
    criterioRecursoSaldoExtra = "saldoInicialExtra.data >= $exercicioImplantacao-01-01 and saldoInicialExtra.data <= $diaFinal";
      se(p_entidadeId) {
      criterioRecursoSaldoExtra += " and recursoVinculo.entidade.id in ($p_entidadeId)"; }
    se(p_recurso) {
      criterioRecursoSaldoExtra += " and recursoVinculo.recurso.id in ($p_recurso)"; }

    percorrer(fonteRecursoSaldoInicialExtra.busca(campos:camposRecursoSaldoExtra, criterio:criterioRecursoSaldoExtra)){ recursoSaldoInicialExtra -> 
     
      tipoPositivoNegativo = recursoSaldoInicialExtra.recursoVinculo.tipoPositivoNegativo;
      isRetencao = (recursoSaldoInicialExtra.saldoInicialExtra.retencao.id > 0);
      isReceitaExtra = (recursoSaldoInicialExtra.saldoInicialExtra.receitaExtra.id > 0);
      isTipoReceitaComprometido = (recursoSaldoInicialExtra.saldoInicialExtra.receitaExtra.tipo != 'TRANSFERENCIA_FINANCEIRA' && recursoSaldoInicialExtra.saldoInicialExtra.receitaExtra.tipo != 'TRANSFERENCIA_DUODECIMO')
      isRetencaoPagAntecipado =  recursoSaldoInicialExtra.saldoInicialExtra.retencao.pagamentoAntecipado;
      valorSaldo = 0.0;
      totalDisponivelInicialExtra = 0.0;
      totalComprometidoInicialExtra = 0.0;
      
      if (tipoPositivoNegativo == "POSITIVO"){
        valorSaldo += recursoSaldoInicialExtra.recursoVinculo.valor;
      }else if(tipoPositivoNegativo == "NEGATIVO"){
        valorSaldo -= recursoSaldoInicialExtra.recursoVinculo.valor;
      }
      
      if (isRetencao){
        if(isRetencaoPagAntecipado){ 
          totalDisponivelInicialExtra = valorSaldo;
        }else{
          totalComprometidoInicialExtra = valorSaldo;
        };  
          }else if (isReceitaExtra && isTipoReceitaComprometido){
        totalComprometidoInicialExtra = valorSaldo;
      }
      
      grupo = [
        mes: ""+Datas.mes(recursoSaldoInicialExtra.saldoInicialExtra.data)
      ];
      se(mapaComportamento[grupo]) {
        mapaComportamento[grupo] << [
          valorAtivoFinanceiro: mapaComportamento[grupo].valorAtivoFinanceiro + totalDisponivelInicialExtra,
          valorPassivoFinanceiro: mapaComportamento[grupo].valorPassivoFinanceiro + totalComprometidoInicialExtra
        ];
      }senao{
        mapaComportamento[grupo] = [          
          valorAtivoFinanceiro: totalDisponivelInicialExtra,
          valorPassivoFinanceiro: totalComprometidoInicialExtra
        ];    
      }
      
    } // fim percorrer fonte
    
    
    // fonte "Saldos "Movimentacao Empenhos"
    somaPassivoFinanceiroAnt = 0.00
    fonteMovimentacaoEmpenhos = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
    camposMovimentacaoEmpenho = "exercicio(ano), dataMovimentacao, tipoRegistro, valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorInscritoRestosPagarProcessados";
    //criterioMovimentacaoEmpenho  = "(exercicio.ano >= $exercicioImplantacao and exercicio.ano < $exercicioImplantacao or (exercicio.ano = $p_exercicio and dataMovimentacao <= $diaFinal))";
    criterioMovimentacaoEmpenho  = "exercicio.ano = $p_exercicio and dataMovimentacao <= $diaFinal";
    criterioMovimentacaoEmpenho  += " and tipoRegistro = 'RESTO'";
    se(p_entidadeId) {
      criterioMovimentacaoEmpenho += " and entidade.id in ($p_entidadeId)"; }
    se(p_recurso) {
      criterioMovimentacaoEmpenho += " and recurso.id in ($p_recurso)"; }
    
    percorrer(fonteMovimentacaoEmpenhos.busca(campos:camposMovimentacaoEmpenho , criterio:criterioMovimentacaoEmpenho )){ movimentacaoEmpenho -> 
      totalComprometidoMovimentacaoEmpenho = 0.0;
      totalComprometidoMovimentacaoEmpenho = (movimentacaoEmpenho.valorInscritoRestosPagarNaoProcessados + 
                                              movimentacaoEmpenho.valorInscritoRestosPagarNaoProcessadosEmLiquidacao +
                                              movimentacaoEmpenho.valorInscritoRestosPagarProcessados);
      /*if(movimentacaoEmpenho.exercicio.ano != p_exercicio){        
        somaPassivoFinanceiroAnt = somaPassivoFinanceiroAnt + totalComprometidoMovimentacaoEmpenho;
        continuar();
      }*/

      grupo = [
        mes: ""+Datas.mes(movimentacaoEmpenho.dataMovimentacao)
      ];
      se(mapaComportamento[grupo]) {
        mapaComportamento[grupo] << [
          valorPassivoFinanceiro: mapaComportamento[grupo].valorPassivoFinanceiro + totalComprometidoMovimentacaoEmpenho
        ];
      }senao{
        mapaComportamento[grupo] = [          
          valorPassivoFinanceiro: totalComprometidoMovimentacaoEmpenho
        ];    
      }
      
    } // fim percorrer fonte

/*----------FIM BUSCA SALDOS INICIAIS---------------*/

/*----------FONTE RECEITAS----------*/
    criteriosReceitas = "exercicio.ano = $p_exercicio and mes <= $mesFim";

    se(p_entidadeId) {
      criteriosReceitas += " and entidade.id in ($p_entidadeId)"; }

    se(p_recurso) {
      criteriosReceitas += " and recurso.id in ($p_recurso)"; }
    
    camposReceitas = "valorRealizado, mes, entidade(id, nome)";

    ordenacaoReceitas = "mes asc";

    bReceitas = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita.busca(criterio: criteriosReceitas, campos: camposReceitas, ordenacao: ordenacaoReceitas);

    percorrer(bReceitas) { bReceitas ->
      entidadeId      = bReceitas.entidade.id?:"";
      entidadeNome      = bReceitas.entidade.nome?:"";
      mes           = bReceitas.mes?:"";
      valorRealizadoReceita    = bReceitas.valorRealizado?:0.0;

      grupo = [
        mes: ""+mes
      ];

      se(mapaComportamento[grupo]) {
        mapaComportamento[grupo] << [
          entidadeId: entidadeId,
          entidadeNome: entidadeNome,
          valorRealizadoReceita: mapaComportamento[grupo].valorRealizadoReceita + valorRealizadoReceita          
        ];
      }senao{
        mapaComportamento[grupo] = [
          entidadeId: entidadeId,
          entidadeNome: entidadeNome,
          valorRealizadoReceita: valorRealizadoReceita
        ];    
      }
    }
/*----------FIM FONTE RECEITAS----------*/

/*----------FONTE DESPESAS----------*/
    criteriosDespesas = "exercicio.ano = $p_exercicio and mes <= $mesFim";

    se(p_entidadeId) {
      criteriosDespesas += " and entidade.id in ($p_entidadeId)"; }

    se(p_recurso) {
      criteriosDespesas += " and recurso.id in ($p_recurso)"; }

    camposDespesas = "valorEmpenhado, valorLiquidado, mes, entidade(id, nome)";

    ordenacaoDespesas = "mes asc";

    bDespesas = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa.busca(criterio: criteriosDespesas, campos: camposDespesas, ordenacao: ordenacaoDespesas); 
	
    percorrer(bDespesas) { bDespesas ->
      entidadeId            = bDespesas.entidade.id?:"";
      entidadeNome          = bDespesas.entidade.nome?:"";
      mes                   = bDespesas.mes?:"";
      valorRealizadoDespesa = despesasEmpenhadas ? (bDespesas.valorEmpenhado?:0.0) : (bDespesas.valorLiquidado?:0.0);

      grupo = [
        mes: ""+mes
      ];

      se(mapaComportamento[grupo]) {
        mapaComportamento[grupo] << [
          valorRealizadoDespesa: mapaComportamento[grupo].valorRealizadoDespesa + valorRealizadoDespesa         
        ];
      }senao{
        mapaComportamento[grupo] = [          
          valorRealizadoDespesa: valorRealizadoDespesa
        ];    
      }
    }
/*----------FIM FONTE DESPESAS----------*/

/*----------FONTE BALANCETE RECURSOS----------*/
    somaAtivoFinanceiroAnt = 0.00    
    //criteriosRecursos = "exercicio.ano = $p_exercicio" + " and mes <= $mesFim";
    criteriosRecursos = "(exercicio.ano >= $exercicioImplantacao and exercicio.ano < $p_exercicio or (exercicio.ano = $p_exercicio and mes <= $mesFim))";
    se(p_entidadeId) {
      criteriosRecursos += " and entidade.id in ($p_entidadeId)"; }

    se(p_recurso) {
      criteriosRecursos += " and recurso.id in ($p_recurso)"; }

    camposRecursos = "exercicio.ano,enquadramento, mes, entidade(id, nome), valorArrecadacaoOrcamentaria, valorArrecadacaoExtraorcamentaria, valorDevolucaoReceita, valorEmpenhadoLiquidar, valorLiquidadoPagar, valorRetidoEmpenho, valorBaixadoEmpenho, valorDespesaExtra, valorRetidoDespesaExtra, valorBaixadoDespesaExtra, valorTransferenciaBancaria,valorAplicacaoBancaria, valorResgateAplicacaoBancaria, valorDepositoBancario, valorSaqueBancario, valorAjusteBancario, valorAjusteRecurso";

    ordenacaoRecursos = "mes asc";
    
    bRecursos = Dados.contabilidade.v1.balanceteMensalRecurso.busca(criterio: criteriosRecursos, campos: camposRecursos, ordenacao: ordenacaoRecursos);

    percorrer(bRecursos) { bRecursos ->
     
      entidadeId            = bRecursos.entidade.id?:"";
      entidadeNome          = bRecursos.entidade.nome?:"";
      mes                   = bRecursos.mes?:"";
	 def totalRecursos = null
     	 se(p_transferencias == "SIM"){
     		totalRecursos = bRecursos.valorArrecadacaoOrcamentaria + bRecursos.valorArrecadacaoExtraorcamentaria + bRecursos.valorDevolucaoReceita + bRecursos.valorEmpenhadoLiquidar + bRecursos.valorLiquidadoPagar + bRecursos.valorRetidoEmpenho + bRecursos.valorBaixadoEmpenho + bRecursos.valorDespesaExtra + bRecursos.valorRetidoDespesaExtra + bRecursos.valorBaixadoDespesaExtra + bRecursos.valorTransferenciaBancaria + bRecursos.valorAplicacaoBancaria + bRecursos.valorResgateAplicacaoBancaria + bRecursos.valorDepositoBancario + bRecursos.valorSaqueBancario + bRecursos.valorAjusteBancario + bRecursos.valorAjusteRecurso;
     	 }senao{
         	totalRecursos = bRecursos.valorArrecadacaoOrcamentaria + bRecursos.valorArrecadacaoExtraorcamentaria + bRecursos.valorDevolucaoReceita + bRecursos.valorEmpenhadoLiquidar + bRecursos.valorLiquidadoPagar + bRecursos.valorRetidoEmpenho + bRecursos.valorBaixadoEmpenho + bRecursos.valorDespesaExtra + bRecursos.valorRetidoDespesaExtra + bRecursos.valorBaixadoDespesaExtra + bRecursos.valorAplicacaoBancaria + bRecursos.valorResgateAplicacaoBancaria + bRecursos.valorDepositoBancario + bRecursos.valorSaqueBancario + bRecursos.valorAjusteBancario + bRecursos.valorAjusteRecurso;
      	}
      
      valorAtivoFinanceiro = (bRecursos.enquadramento == "DISPONIVEL") ? (totalRecursos?:0.0) : 0.0;
      valorPassivoFinanceiro = (bRecursos.enquadramento == "COMPROMETIDO") ? (totalRecursos?:0.0) : 0.0;
      if(bRecursos.exercicio.ano != p_exercicio){
        somaAtivoFinanceiroAnt = somaAtivoFinanceiroAnt + valorAtivoFinanceiro;
        //somaPassivoFinanceiroAnt = somaPassivoFinanceiroAnt + valorPassivoFinanceiro;
        continuar();
      }
      
      grupo = [
        mes: ""+mes
      ];

      se(mapaComportamento[grupo]) {
        mapaComportamento[grupo] << [
          valorAtivoFinanceiro: mapaComportamento[grupo].valorAtivoFinanceiro + valorAtivoFinanceiro,
          valorPassivoFinanceiro: mapaComportamento[grupo].valorPassivoFinanceiro + valorPassivoFinanceiro
          
        ];
      }senao{
        mapaComportamento[grupo] = [          
          valorAtivoFinanceiro: valorAtivoFinanceiro,
          valorPassivoFinanceiro: valorPassivoFinanceiro
        ];    
      }
    }
/*----------FIM FONTE BALANCETE RECURSOS----------*/

// imprimir "******************"
// imprimir "FIM!!"
// imprimir "******************"

acumuladoRecOrcamentario = 0.0;
acumuladoDespOrcamentario = 0.0;
acumuladoAtivoFin = 0.0;
acumuladoPassivoFin = 0.0;

mapaComportamento.each { k, v ->    
  valorOrcamentario = v.valorRealizadoReceita - v.valorRealizadoDespesa;
  acumuladoRecOrcamentario = acumuladoRecOrcamentario + v.valorRealizadoReceita;
  acumuladoDespOrcamentario = acumuladoDespOrcamentario + v.valorRealizadoDespesa;
  valorAcumuladoOrcamentario = acumuladoRecOrcamentario - acumuladoDespOrcamentario; 
  if(k.mes == "1"){
  	acumuladoAtivoFin = acumuladoAtivoFin + v.valorAtivoFinanceiro + somaAtivoFinanceiroAnt;
    acumuladoPassivoFin = acumuladoPassivoFin + v.valorPassivoFinanceiro + somaPassivoFinanceiroAnt;
  }else{
    acumuladoAtivoFin = acumuladoAtivoFin + v.valorAtivoFinanceiro;
    acumuladoPassivoFin = acumuladoPassivoFin + v.valorPassivoFinanceiro;
  } 
  acumuladoDeficitSuperavitFinanceiro = acumuladoAtivoFin - acumuladoPassivoFin;
  
  // Debug
  /*
  imprimir "MES:"+ k.mes + "; " + 
           "RECEITA:"+ v.valorRealizadoReceita + ";" + 
           "DESPESA:"+ v.valorRealizadoDespesa + ";" +
          
           "RESULTADO_ORCAMENTARIO:"+ Math.abs(valorOrcamentario) + ";" +
           "TIPO_DS_ORCAMENTARIO:"+ ((valorOrcamentario >= 0) ? "S" : "D") + ";" +
          
           "ACUMULADO_ORCAMENTARIO:"+ Math.abs(valorAcumuladoOrcamentario) + ";" +
           "TIPO_DS_ACUMULADO_ORCAMENTARIO:"+ ((valorAcumuladoOrcamentario >= 0) ? "S" : "D") + ";" +
          
           "ATIVO_FINANCEIRO:"+ v.valorAtivoFinanceiro + ";" + 
           "PASSIVO_FINANCEIRO:"+ v.valorPassivoFinanceiro + ";" +
  */
  
  fonte.inserirLinha([
    mes: k.mes,
    entidadeId: v.entidadeId,
    entidadeNome: v.entidadeNome,
    valorRealizadoReceita: v.valorRealizadoReceita,
    valorRealizadoDespesa: v.valorRealizadoDespesa,
    valorOrcamentario: Math.abs(valorOrcamentario),
    tipo_ds_orcamentario: ((valorOrcamentario >= 0) ? "S" : "D"),
    valorAcumuladoOrcamentario: Math.abs(valorAcumuladoOrcamentario),
    tipo_ds_acumuladoOrcamentario: ((valorAcumuladoOrcamentario >= 0) ? "S" : "D"),
    valorAtivoFinanceiro: acumuladoAtivoFin,
    valorPassivoFinanceiro: acumuladoPassivoFin,
    deficitSuperavitFinanceiro: Math.abs(acumuladoDeficitSuperavitFinanceiro),
    tipo_ds_financeiro: ((acumuladoDeficitSuperavitFinanceiro >= 0) ? "S" : "D"),
    nomeAssinante1 : nomeAssinante1,
    funcaoAssinante1 : funcaoAssinante1,
    nomeAssinante2 : nomeAssinante2,
    funcaoAssinante2 : funcaoAssinante2,
    nomeAssinante3 : nomeAssinante3,
    funcaoAssinante3 : funcaoAssinante3,
    nomeAssinante4 : nomeAssinante4,
    funcaoAssinante4 : funcaoAssinante4,
    nomeAssinante5 : nomeAssinante5,
    funcaoAssinante5 : funcaoAssinante5  
  ]);
}

retornar fonte;