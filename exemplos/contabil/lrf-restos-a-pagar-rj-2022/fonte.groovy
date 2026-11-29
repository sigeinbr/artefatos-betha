// desenvolvido por Neemias - CI-63437
// Ajuste da formatação da data do parâmetro - CI-77879 - Gabriel
// Adicionar movimento de liquidação para o mes 12 -  José Vitor - 23/10/2020
// Ajuste no retorno da coluna descriçao da fonte - Gabriel Teixeira - SIGEIN - DEV-158 - 16/03/2022

tabelas_sigfis = Scripts.util_sigfis_tabelas_2022.importar();
esquema = [
  intra				: Esquema.caracter,
  nomeEntidade		: Esquema.caracter,
  anoMovimento  	: Esquema.numero,
  conta 			: Esquema.caracter,/*Processado ou Nao Processado*/
  tipoMovimento		: Esquema.caracter, /*Pagamento (e retencoes), cancelamento e inscricoes */
  numeroFonte		: Esquema.numero, /*fonte de recurso*/
  descricaoFonte	: Esquema.caracter,
  
  natureza 			: Esquema.caracter,
  descricaoNatureza	: Esquema.caracter,
  numeroFuncao		: Esquema.numero,
  descricaoFuncao	: Esquema.caracter,
  mesReferencia		: Esquema.numero,
  anoReferencia		: Esquema.numero,
  valor 			: Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema);
/*PARAMETROS*/

p_entidade = parametros.p_entidade.valor;
p_exercicio = parametros.p_exercicio?.valor?:0;
p_exercicio_posterior = p_exercicio+1;
p_mes = parametros.p_mes?.valor?:0;
p_funcao = parametros.p_funcao?.valor?:"0";
p_conta = parametros.p_conta?.valor?:"T";
p_movimento = parametros.p_movimento?.valor?:"T";

dataInicial = Datas.data(p_exercicio, p_mes>0?p_mes:1, 1).formatar("yyyy-MM-dd");
dataFinal = (Datas.data(p_exercicio, p_mes>0?p_mes:12, 1) + 1.mes - 1.dia).formatar("yyyy-MM-dd");
dataReferencia = Datas.data(p_exercicio_posterior, 1, 1).formatar("yyyy-MM-dd");

/*TABELAS DE RECURSOS DO SIGFIS*/
mapaRecursosTCE = tabelas_sigfis.getMapaRecursosTCE();
/*CADASTRO RECURSOS*/
fonteRecursos = Dados.contabilidade.v1.recursos;
criterio = "configuracao.exercicios = $p_exercicio";
dadosRecursos = fonteRecursos.busca(campos: "camposAdicionais(padrao(recursos_tce)), id, numero, descricao, tipo", criterio:criterio);
mapaRecursos = [:];
mapaRecursosEmpenhosExercicio = [:];
mapaRestosAPagar = [:];

/*PERCORRE O RECURSO E INSERE NO MAPA O NUMERO E DESCRICAO DO RECURSO DO TCE DE CADA UM, SE NAO HOUVER, INSERE O NUMERO DO RECURSO E DESCRICAO DO RECURSO*/
percorrer (dadosRecursos) { r ->
  recursos_tce = r.camposAdicionais?.padrao?.recursos_tce?:r.numero;
  descricao_recursos_tce = mapaRecursosTCE[[item:recursos_tce]]?.descricaoRecurso?:r.descricao;
  chave = [id: r.numero]
  mapaRecursos[chave] = [
    recursoTCE: recursos_tce,
    descricaoRecursoTCE:descricao_recursos_tce ,
    numero: r.numero,
    descricao: r.descricao,
    tipo: r.tipo,
  ]
}

// Mapa de Recursos dos empenhos exercicios

fonteRecursosEmpenhosExercicios = Dados.contabilidade.v1.recursosEmpenhosExercicios;

dadosRecursosEmpenhosExercicios = fonteRecursosEmpenhosExercicios.busca(campos: "empenho.recursoVinculo.recurso.numero,id, empenho(data, valor, numeroCadastro(numero), entidade(id)), recurso(numero), exercicio.ano")

percorrer (dadosRecursosEmpenhosExercicios) { r ->
 
  chave = [id: r.empenho.numeroCadastro.numero, entidade: r.empenho.entidade.id, exercicio: r.exercicio.ano]
  
  mapaRecursosEmpenhosExercicio[chave] = [
    recursoVinculoId 	 : r.empenho.recursoVinculo.recurso.id,
    recursoVinculoNumero : r.empenho.recursoVinculo.recurso.numero,
    recursoNumero 	 	 : r.recurso.numero, 
    numeroCadastro 	 	 : r.empenho.numeroCadastro.numero,
   	valor 		  	 	 : r.empenho.valor,
    
  ]
}

/*MOVIMENTAÇÃO DE EMPENHOS*/
fonteMovEmpenhos = Dados.contabilidade.v1.movimentacaoContabilEmpenho;

criterio = "exercicio.ano = $p_exercicio and dataMovimentacao >= $dataInicial and dataMovimentacao <= $dataFinal and entidade.id = $p_entidade and tipoRegistro = 'RESTO'";
campos = "dataMovimentacao, valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarProcessados, valorCanceladoRestosPagarProcessados,valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,"
campos += "valorCanceladoRestosPagarNaoProcessados,valorPagoRestosPagarNaoProcessados,valorPagoAnuladoRestosPagarNaoProcessados,valorPagoRestosPagarProcessados,valorPagoAnuladoRestosPagarProcessados, valorLiquidadoBruto, valorLiquidadoAnulado,"
campos += "empenho(id, numero, numeroCadastro.numero, data, entidade(id, nome), despesa(funcao(numero), subfuncao(numero), natureza(numero)), recursoVinculo(recurso(numero))), exercicio.ano";

fonteMovEmpenhos = fonteMovEmpenhos.busca(criterio: criterio,campos: campos);
percorrer(fonteMovEmpenhos){ emp ->
  
  chave = [id: emp.empenho.numeroCadastro.numero, entidade: emp.empenho.entidade.id, exercicio: emp.exercicio.ano]
  
  //"Filtros" não existentes na fonte
  se(p_funcao != "0"){
    se(p_funcao in ["10", "17", "18"] && emp.empenho.despesa.funcao.numero != Numeros.numero(p_funcao)){
      continuar();
    }
    se(p_funcao == "12361"){
      se(emp.empenho.despesa.funcao.numero != 12 && [361, 366, 367].contains(emp.empenho.despesa.subfuncao.numero) == false){
        continuar();
      }
    }
    se(p_funcao == "12365" && emp.empenho.despesa.funcao.numero == 12 && emp.empenho.despesa.subfuncao.numero != 365){
      continuar();
    }
    se(p_funcao == "12999" && emp.empenho.despesa.funcao.numero == 12 && [361, 365, 366, 367].contains(emp.empenho.despesa.subfuncao.numero) == true){
      continuar();
    }
    se(p_funcao == "99" && [10, 12, 17, 18].contains(emp.empenho.despesa.funcao.numero) == true){
      continuar();
    }
  }  
  
  modalidade = emp.empenho.despesa.natureza.numero.esquerda(4).direita(2);
  se(modalidade == "91"){
    intra = "Intra-Orcamentária";
  }senao{
    intra = "Exceto intra-orcamentária";
  }
  
  natureza = emp.empenho.despesa.natureza.numero.esquerda(2);
  se(natureza == "31"){
    descricaoNatureza = "Pessoal e encargos";
  }senao {
    natureza = "99";
    descricaoNatureza = "Demais Grupos de Natureza";
  }
  
  recursosEmpenhosExercicio = mapaRecursosEmpenhosExercicio[chave] != nulo ? mapaRecursosEmpenhosExercicio[chave].recursoNumero :  ""
 
  numeroFonte = mapaRecursos[[id:recursosEmpenhosExercicio]]?.recursoTCE?:"";
  descricaoFonte = mapaRecursos[[id:recursosEmpenhosExercicio]]?.descricaoRecursoTCE?:"" 
 
  anoMovimento = emp.empenho.data.formatar("yyyy");
  
  mesReferencia = emp.dataMovimentacao.mes
  anoReferencia = emp.dataMovimentacao.ano
  
  numeroFuncao = "99999";
  descricaoFuncao = "Outras Funções";
  
  se(emp.empenho.despesa.funcao.numero == 10){
    numeroFuncao = "10999";
    descricaoFuncao = "Saúde";
  }
  se(emp.empenho.despesa.funcao.numero == 12){
    numeroFuncao = "12999";
    descricaoFuncao = "Educação/ Outras subfunções";
    se(emp.empenho.despesa.subfuncao.numero == 361 || 
       emp.empenho.despesa.subfuncao.numero == 366 || 
       emp.empenho.despesa.subfuncao.numero == 367){
      numeroFuncao = "12361";
      descricaoFuncao = "Educação/ Ensino Fundamental";
    }
    se(emp.empenho.despesa.subfuncao.numero == 365){
      numeroFuncao = "12365";
      descricaoFuncao = "Educação/ Ensino Infantil";
    }
  }
  se(emp.empenho.despesa.funcao.numero == 17){
    numeroFuncao = "17999";
    descricaoFuncao = "Saneamento";
  }
  se(emp.empenho.despesa.funcao.numero == 18){
    numeroFuncao = "18999";
    descricaoFuncao = "Gestão Ambiental";
  }
  
  // CANCELAMENTO
  se(emp.valorCanceladoRestosPagarProcessados > 0){
    tipoMovimento = "Cancelamento";
    conta = "Processado";
    valor = emp.valorCanceladoRestosPagarProcessados
    chave = [ 
      intra:intra,
      anoMovimento: anoMovimento,
      conta : conta,
      tipoMovimento: tipoMovimento,
      numeroFonte: numeroFonte,
      natureza: natureza,
      numeroFuncao: numeroFuncao,
      mesReferencia: mesReferencia,
      anoReferencia: anoReferencia,
    ]
    
    se(mapaRestosAPagar[chave]){
      mapaRestosAPagar[chave].valor += valor
    }senao{
      mapaRestosAPagar[chave] = [
        nomeEntidade: emp.empenho.entidade.nome,
        descricaoNatureza: descricaoNatureza,
        descricaoFonte: descricaoFonte,
        descricaoFuncao: descricaoFuncao,
        valor: valor
      ]
    }
  }
  se(emp.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao > 0|| emp.valorCanceladoRestosPagarNaoProcessados > 0){
    tipoMovimento = "Cancelamento";
    conta = "Não Processado";
    valor = emp.valorCanceladoRestosPagarNaoProcessados?emp.valorCanceladoRestosPagarNaoProcessados:emp.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao
    chave = [ 
      intra:intra,
      anoMovimento: anoMovimento,
      conta : conta,
      tipoMovimento: tipoMovimento,
      numeroFonte: numeroFonte,
      natureza: natureza,
      numeroFuncao: numeroFuncao,
      mesReferencia: mesReferencia,
      anoReferencia: anoReferencia,
    ]
    
    se(mapaRestosAPagar[chave]){
      mapaRestosAPagar[chave].valor += valor
    }senao{
      mapaRestosAPagar[chave] = [
        nomeEntidade: emp.empenho.entidade.nome,
        descricaoNatureza: descricaoNatureza,
        descricaoFonte: descricaoFonte,
        descricaoFuncao: descricaoFuncao,
        valor: valor
      ]
    }
  }  
  
  // PAGAMENTO
  se(emp.valorPagoRestosPagarNaoProcessados > 0|| emp.valorPagoAnuladoRestosPagarNaoProcessados > 0){
    tipoMovimento = "Pagamento";
    conta = "Não Processado";
    valor = emp.valorPagoRestosPagarNaoProcessados - emp.valorPagoAnuladoRestosPagarNaoProcessados
    chave = [ 
      intra:intra,
      anoMovimento: anoMovimento,
      conta : conta,
      tipoMovimento: tipoMovimento,
      numeroFonte: numeroFonte,
      natureza: natureza,
      numeroFuncao: numeroFuncao,
      mesReferencia: mesReferencia,
      anoReferencia: anoReferencia,
    ]
    
    se(mapaRestosAPagar[chave]){
      mapaRestosAPagar[chave].valor += valor
    }senao{
      mapaRestosAPagar[chave] = [
        nomeEntidade: emp.empenho.entidade.nome,
        descricaoNatureza: descricaoNatureza,
        descricaoFonte: descricaoFonte,
        descricaoFuncao: descricaoFuncao,
        valor: valor
      ]
    }
  }  
  se(emp.valorPagoRestosPagarProcessados > 0|| emp.valorPagoAnuladoRestosPagarProcessados > 0){
    tipoMovimento = "Pagamento";
    conta = "Processado";
    valor = emp.valorPagoRestosPagarProcessados - emp.valorPagoAnuladoRestosPagarProcessados
    chave = [ 
      intra:intra,
      anoMovimento: anoMovimento,
      conta : conta,
      tipoMovimento: tipoMovimento,
      numeroFonte: numeroFonte,
      natureza: natureza,
      numeroFuncao: numeroFuncao,
      mesReferencia: mesReferencia,
      anoReferencia: anoReferencia,
    ]
    
    se(mapaRestosAPagar[chave]){
      mapaRestosAPagar[chave].valor += valor
    }senao{
      mapaRestosAPagar[chave] = [
        nomeEntidade: emp.empenho.entidade.nome,
        descricaoNatureza: descricaoNatureza,
        descricaoFonte: descricaoFonte,
        descricaoFuncao: descricaoFuncao,
        valor: valor
      ]
    }
  }  
}

/*MOVIMENTAÇÃO DE LIQUIDAÇÃO*/
fonteLiquidacao = Dados.contabilidade.v1.liquidacoesEmpenhos;

criterio = "exercicio.ano = $p_exercicio and data >= $dataInicial and data <= $dataFinal and entidade.id = $p_entidade and restoPagar = true";
campos = "data, valor,"
campos += "empenho(numeroCadastro.numero, data, entidade(id, nome), despesa(funcao(numero), subfuncao(numero), natureza(numero)), recursoVinculo(recurso(numero))), exercicio.ano";

fonteLiquidacao = fonteLiquidacao.busca(criterio: criterio,campos: campos);
percorrer(fonteLiquidacao){ liq ->
  
  chave = [id: liq.empenho.numeroCadastro.numero, entidade: liq.empenho.entidade.id, exercicio: liq.exercicio.ano]
  
  //"Filtros" não existentes na fonte
  se(p_funcao != "0"){
    se(p_funcao in ["10", "17", "18"] && liq.empenho.despesa.funcao.numero != Numeros.numero(p_funcao)){
      continuar();
    }
    se(p_funcao == "12361"){
      se(liq.empenho.despesa.funcao.numero != 12 && [361, 366, 367].contains(liq.empenho.despesa.subfuncao.numero) == false){
        continuar();
      }
    }
    se(p_funcao == "12365" && liq.empenho.despesa.funcao.numero == 12 && liq.empenho.despesa.subfuncao.numero != 365){
      continuar();
    }
    se(p_funcao == "12999" && liq.empenho.despesa.funcao.numero == 12 && [361, 365, 366, 367].contains(liq.empenho.despesa.subfuncao.numero) == true){
      continuar();
    }
    se(p_funcao == "99" && [10, 12, 17, 18].contains(liq.empenho.despesa.funcao.numero) == true){
      continuar();
    }
  }  
  
  modalidade = liq.empenho.despesa.natureza.numero.esquerda(4).direita(2);
  se(modalidade == "91"){
    intra = "Intra-Orcamentária";
  }senao{
    intra = "Exceto intra-orcamentária";
  }
  
  natureza = liq.empenho.despesa.natureza.numero.esquerda(2);
  se(natureza == "31"){
    descricaoNatureza = "Pessoal e encargos";
  }senao {
    natureza = "99";
    descricaoNatureza = "Demais Grupos de Natureza";
  }
  
  recursosEmpenhosExercicio = mapaRecursosEmpenhosExercicio[chave] != nulo ? mapaRecursosEmpenhosExercicio[chave].recursoNumero :  ""
 
  numeroFonte = mapaRecursos[[id:recursosEmpenhosExercicio]]?.recursoTCE?:"";
  descricaoFonte = mapaRecursos[[id:recursosEmpenhosExercicio]]?.descricaoRecursoTCE?:""
  
  anoMovimento = liq.empenho.data.formatar("yyyy");
  
  mesReferencia = 12
  anoReferencia = liq.data.ano
  
  numeroFuncao = "99999";
  descricaoFuncao = "Outras Funções";
  
  se(liq.empenho.despesa.funcao.numero == 10){
    numeroFuncao = "10999";
    descricaoFuncao = "Saúde";
  }
  se(liq.empenho.despesa.funcao.numero == 12){
    numeroFuncao = "12999";
    descricaoFuncao = "Educação/ Outras subfunções";
    se(liq.empenho.despesa.subfuncao.numero == 361 || 
       liq.empenho.despesa.subfuncao.numero == 366 || 
       liq.empenho.despesa.subfuncao.numero == 367){
      numeroFuncao = "12361";
      descricaoFuncao = "Educação/ Ensino Fundamental";
    }
    se(liq.empenho.despesa.subfuncao.numero == 365){
      numeroFuncao = "12365";
      descricaoFuncao = "Educação/ Ensino Infantil";
    }
  }
  se(liq.empenho.despesa.funcao.numero == 17){
    numeroFuncao = "17999";
    descricaoFuncao = "Saneamento";
  }
  se(liq.empenho.despesa.funcao.numero == 18){
    numeroFuncao = "18999";
    descricaoFuncao = "Gestão Ambiental";
  }
  
  // LIQUIDAÇÃO
  tipoMovimento = "Liquidação";
  conta = "Não Processado";
  valor = liq.valor
  chave = [ 
    intra:intra,
    anoMovimento: anoMovimento,
    conta : conta,
    tipoMovimento: tipoMovimento,
    numeroFonte: numeroFonte,
    natureza: natureza,
    numeroFuncao: numeroFuncao,
    mesReferencia: mesReferencia,
    anoReferencia: anoReferencia,
  ]
  se(p_mes == 12 || p_mes == 0){
    se(mapaRestosAPagar[chave]){
      mapaRestosAPagar[chave].valor += valor
    }senao{
      mapaRestosAPagar[chave] = [
        nomeEntidade: liq.empenho.entidade.nome,
        descricaoNatureza: descricaoNatureza,
        descricaoFonte: descricaoFonte,
        descricaoFuncao: descricaoFuncao,
        valor: valor
      ]
    }
  }
}

//ANULAÇÃO DE LIQUIDAÇÃO
fonteAnlLiquidacao = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;

criterio = "anulacao.exercicio.ano = $p_exercicio and anulacao.data >= $dataInicial and anulacao.data <= $dataFinal and anulacao.entidade.id = $p_entidade and restoPagar = true and cancelamentoResto = false";
campos = "anulacao.data, anulacao.valor,"
campos += "liquidacao(empenho(numeroCadastro.numero, data, entidade(id, nome), despesa(funcao(numero), subfuncao(numero), natureza(numero)), recursoVinculo(recurso(numero))), exercicio.ano)";

fonteAnlLiquidacao = fonteAnlLiquidacao.busca(criterio: criterio,campos: campos);
percorrer(fonteAnlLiquidacao){ anlLiq ->
 
  chave = [id: anlLiq.liquidacao.empenho.numeroCadastro.numero, entidade: anlLiq.liquidacao.empenho.entidade.id, exercicio: anlLiq.liquidacao.exercicio.ano]

  //"Filtros" não existentes na fonte
  se(p_funcao != "0"){
    se(p_funcao in ["10", "17", "18"] && anlLiq.liquidacao.empenho.despesa.funcao.numero != Numeros.numero(p_funcao)){
      continuar();
    }
    se(p_funcao == "12361"){
      se(anlLiq.liquidacao.empenho.despesa.funcao.numero != 12 && [361, 366, 367].contains(anlLiq.liquidacao.empenho.despesa.subfuncao.numero) == false){
        continuar();
      }
    }
    se(p_funcao == "12365" && anlLiq.liquidacao.empenho.despesa.funcao.numero == 12 && anlLiq.liquidacao.empenho.despesa.subfuncao.numero != 365){
      continuar();
    }
    se(p_funcao == "12999" && anlLiq.liquidacao.empenho.despesa.funcao.numero == 12 && [361, 365, 366, 367].contains(anlLiq.liquidacao.empenho.despesa.subfuncao.numero) == true){
      continuar();
    }
    se(p_funcao == "99" && [10, 12, 17, 18].contains(anlLiq.liquidacao.empenho.despesa.funcao.numero) == true){
      continuar();
    }
  }  
  
  modalidade = anlLiq.liquidacao.empenho.despesa.natureza.numero.esquerda(4).direita(2);
  se(modalidade == "91"){
    intra = "Intra-Orcamentária";
  }senao{
    intra = "Exceto intra-orcamentária";
  }
  
  natureza = anlLiq.liquidacao.empenho.despesa.natureza.numero.esquerda(2);
  se(natureza == "31"){
    descricaoNatureza = "Pessoal e encargos";
  }senao {
    natureza = "99";
    descricaoNatureza = "Demais Grupos de Natureza";
  }
  
  recursosEmpenhosExercicio = mapaRecursosEmpenhosExercicio[chave] != nulo ? mapaRecursosEmpenhosExercicio[chave].recursoNumero :  ""
  
  numeroFonte = mapaRecursos[[id:recursosEmpenhosExercicio]]?.recursoTCE?:"";
  descricaoFonte = mapaRecursos[[id:recursosEmpenhosExercicio]]?.descricaoRecursoTCE?:""
 
  anoMovimento = anlLiq.liquidacao.empenho.data.formatar("yyyy");
  
  mesReferencia = 12
  anoReferencia = anlLiq.anulacao.data.ano
  
  numeroFuncao = "99999";
  descricaoFuncao = "Outras Funções";
  
  se(anlLiq.liquidacao.empenho.despesa.funcao.numero == 10){
    numeroFuncao = "10999";
    descricaoFuncao = "Saúde";
  }
  se(anlLiq.liquidacao.empenho.despesa.funcao.numero == 12){
    numeroFuncao = "12999";
    descricaoFuncao = "Educação/ Outras subfunções";
    se(anlLiq.liquidacao.empenho.despesa.subfuncao.numero == 361 || 
       anlLiq.liquidacao.empenho.despesa.subfuncao.numero == 366 || 
       anlLiq.liquidacao.empenho.despesa.subfuncao.numero == 367){
      numeroFuncao = "12361";
      descricaoFuncao = "Educação/ Ensino Fundamental";
    }
    se(anlLiq.liquidacao.empenho.despesa.subfuncao.numero == 365){
      numeroFuncao = "12365";
      descricaoFuncao = "Educação/ Ensino Infantil";
    }
  }
  se(anlLiq.liquidacao.empenho.despesa.funcao.numero == 17){
    numeroFuncao = "17999";
    descricaoFuncao = "Saneamento";
  }
  se(anlLiq.liquidacao.empenho.despesa.funcao.numero == 18){
    numeroFuncao = "18999";
    descricaoFuncao = "Gestão Ambiental";
  }
  
  // LIQUIDAÇÃO
  tipoMovimento = "Liquidação";
  conta = "Não Processado";
  valor = anlLiq.anulacao.valor
  chave = [ 
    intra:intra,
    anoMovimento: anoMovimento,
    conta : conta,
    tipoMovimento: tipoMovimento,
    numeroFonte: numeroFonte,
    natureza: natureza,
    numeroFuncao: numeroFuncao,
    mesReferencia: mesReferencia,
    anoReferencia: anoReferencia,
  ]
  se(p_mes == 12 || p_mes == 0){
    se(mapaRestosAPagar[chave]){
      mapaRestosAPagar[chave].valor -= valor
    }senao{
      mapaRestosAPagar[chave] = [
        nomeEntidade: anlLiq.liquidacao.empenho.entidade.nome,
        descricaoNatureza: descricaoNatureza,
        descricaoFonte: descricaoFonte,
        descricaoFuncao: descricaoFuncao,
        valor: valor
      ]
    }
  }
}

//PAGAMENTO DE LIQUIDAÇÃO
fontePagLiquidacao = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;

criterio = "pagamento.exercicio.ano = $p_exercicio and pagamento.data >= $dataInicial and pagamento.data <= $dataFinal and pagamento.entidade.id = $p_entidade";
campos = "pagamento.data, pagamento.valorTotalPagamento,"
campos += "liquidacao(empenho(numeroCadastro.numero, data, entidade(id,nome), despesa(funcao(numero), subfuncao(numero), natureza(numero)), recursoVinculo(recurso(numero))), exercicio.ano)";

fontePagLiquidacao = fontePagLiquidacao.busca(criterio: criterio,campos: campos);
percorrer(fontePagLiquidacao){ pagLiq ->
  
  chave = [id: pagLiq.liquidacao.empenho.numeroCadastro.numero, entidade: pagLiq.liquidacao.empenho.entidade.id, exercicio: pagLiq.liquidacao.exercicio.ano]
 
  //"Filtros" não existentes na fonte
  se(p_funcao != "0"){
    se(p_funcao in ["10", "17", "18"] && pagLiq.liquidacao.empenho.despesa.funcao.numero != Numeros.numero(p_funcao)){
      continuar();
    }
    se(p_funcao == "12361"){
      se(pagLiq.liquidacao.empenho.despesa.funcao.numero != 12 && [361, 366, 367].contains(pagLiq.liquidacao.empenho.despesa.subfuncao.numero) == false){
        continuar();
      }
    }
    se(p_funcao == "12365" && pagLiq.liquidacao.empenho.despesa.funcao.numero == 12 && pagLiq.liquidacao.empenho.despesa.subfuncao.numero != 365){
      continuar();
    }
    se(p_funcao == "12999" && pagLiq.liquidacao.empenho.despesa.funcao.numero == 12 && [361, 365, 366, 367].contains(pagLiq.liquidacao.empenho.despesa.subfuncao.numero) == true){
      continuar();
    }
    se(p_funcao == "99" && [10, 12, 17, 18].contains(pagLiq.liquidacao.empenho.despesa.funcao.numero) == true){
      continuar();
    }
  }  
  
  modalidade = pagLiq.liquidacao.empenho.despesa.natureza.numero.esquerda(4).direita(2);
  se(modalidade == "91"){
    intra = "Intra-Orcamentária";
  }senao{
    intra = "Exceto intra-orcamentária";
  }
  
  natureza = pagLiq.liquidacao.empenho.despesa.natureza.numero.esquerda(2);
  se(natureza == "31"){
    descricaoNatureza = "Pessoal e encargos";
  }senao {
    natureza = "99";
    descricaoNatureza = "Demais Grupos de Natureza";
  }
  
  recursosEmpenhosExercicio = mapaRecursosEmpenhosExercicio[chave] != nulo ? mapaRecursosEmpenhosExercicio[chave].recursoNumero :  ""
  
  numeroFonte = mapaRecursos[[id:recursosEmpenhosExercicio]]?.recursoTCE?:"";
  descricaoFonte = mapaRecursos[[id:recursosEmpenhosExercicio]]?.descricaoRecursoTCE?:""
  
  anoMovimento = pagLiq.liquidacao.empenho.data.formatar("yyyy");
  
  mesReferencia = pagLiq.pagamento.data.mes
  anoReferencia = pagLiq.pagamento.data.ano
  
  numeroFuncao = "99999";
  descricaoFuncao = "Outras Funções";
  
  se(pagLiq.liquidacao.empenho.despesa.funcao.numero == 10){
    numeroFuncao = "10999";
    descricaoFuncao = "Saúde";
  }
  se(pagLiq.liquidacao.empenho.despesa.funcao.numero == 12){
    numeroFuncao = "12999";
    descricaoFuncao = "Educação/ Outras subfunções";
    se(pagLiq.liquidacao.empenho.despesa.subfuncao.numero == 361 || 
       pagLiq.liquidacao.empenho.despesa.subfuncao.numero == 366 || 
       pagLiq.liquidacao.empenho.despesa.subfuncao.numero == 367){
      numeroFuncao = "12361";
      descricaoFuncao = "Educação/ Ensino Fundamental";
    }
    se(pagLiq.liquidacao.empenho.despesa.subfuncao.numero == 365){
      numeroFuncao = "12365";
      descricaoFuncao = "Educação/ Ensino Infantil";
    }
  }
  se(pagLiq.liquidacao.empenho.despesa.funcao.numero == 17){
    numeroFuncao = "17999";
    descricaoFuncao = "Saneamento";
  }
  se(pagLiq.liquidacao.empenho.despesa.funcao.numero == 18){
    numeroFuncao = "18999";
    descricaoFuncao = "Gestão Ambiental";
  }
  
  // LIQUIDAÇÃO
  tipoMovimento = "Liquidação";
  conta = "Não Processado";
  valor = pagLiq.pagamento.valorTotalPagamento
  chave = [ 
    intra:intra,
    anoMovimento: anoMovimento,
    conta : conta,
    tipoMovimento: tipoMovimento,
    numeroFonte: numeroFonte,
    natureza: natureza,
    numeroFuncao: numeroFuncao,
    mesReferencia: mesReferencia,
    anoReferencia: anoReferencia,
  ]
  se(p_mes == 12 || p_mes == 0){
    se(mapaRestosAPagar[chave]){
      mapaRestosAPagar[chave].valor -= valor
    }
  }
}

//INSCRIÇÃO DE RESTOS
se(p_mes == 12 && (p_movimento == "I"|| p_movimento == "T")){
  dataInicial = Datas.data(p_exercicio, 1, 1).formatar("yyyy-MM-dd");
  
  /*MOVIMENTAÇÃO DE EMPENHOS*/
  fonteMovEmpenhos = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
  
  criterio = "empenho.data >= $dataInicial and empenho.data <= $dataFinal and entidade.id = $p_entidade and exercicio.ano = $p_exercicio_posterior and dataMovimentacao <= $dataReferencia";
  campos = "tipoRegistro, valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarProcessados, empenho(numeroCadastro(numero), data, entidade(id, nome), despesa(funcao(numero), subfuncao(numero), natureza(numero)), recursoVinculo(recurso(numero))), exercicio(ano)";
  
  se(p_movimento != "I" && p_movimento != "T"){
    criterio += " and entidade.id = 0 ";
  }
  
  fonteMovEmpenhos = fonteMovEmpenhos.busca(criterio: criterio,campos: campos);
  percorrer(fonteMovEmpenhos){ emp ->
    
  chave = [id: emp.empenho.numeroCadastro.numero, entidade: emp.empenho.entidade.id, exercicio: emp.exercicio.ano]
 
    se(p_funcao != "0"){
      se(p_funcao in ["10", "17", "18"] && emp.empenho.despesa.funcao.numero != Numeros.numero(p_funcao)){
        continuar();
      }
      se(p_funcao == "12361"){
        se(emp.empenho.despesa.funcao.numero != 12 && [361, 366, 367].contains(emp.empenho.despesa.subfuncao.numero) == false){
          continuar();
        }
      }
      se(p_funcao == "12365" && emp.empenho.despesa.funcao.numero == 12 && emp.empenho.despesa.subfuncao.numero != 365){
        continuar();
      }
      se(p_funcao == "12999" && emp.empenho.despesa.funcao.numero == 12 && [361, 365, 366, 367].contains(emp.empenho.despesa.subfuncao.numero) == true){
        continuar();
      }
      se(p_funcao == "99" && [10, 12, 17, 18].contains(emp.empenho.despesa.funcao.numero) == true){
        continuar();
      }
    }
    
    modalidade = emp.empenho.despesa.natureza.numero.esquerda(4).direita(2);
    se(modalidade == "91"){
      intra = "Intra-Orcamentária";
    }senao{
      intra = "Exceto intra-orcamentária";
    }
    
    natureza = emp.empenho.despesa.natureza.numero.esquerda(2);
    se(natureza == "31"){
      descricaoNatureza = "Pessoal e encargos";
    }senao {
      natureza = "99";
      descricaoNatureza = "Demais Grupos de Natureza";
    }
    
    tipoMovimento = "Inscrição";
    
    recursosEmpenhosExercicio = mapaRecursosEmpenhosExercicio[chave] != nulo ? mapaRecursosEmpenhosExercicio[chave].recursoNumero :  ""
   
    numeroFonte = mapaRecursos[[id:recursosEmpenhosExercicio]]?.recursoTCE?:"";
    descricaoFonte = mapaRecursos[[id:recursosEmpenhosExercicio]]?.descricaoRecursoTCE?:""
    
    anoMovimento = emp.empenho.data.formatar("yyyy");
    
    mesReferencia = 12
    anoReferencia = p_exercicio
    
    numeroFuncao = "99999";
    descricaoFuncao = "Outras Funções";
    
    se(emp.empenho.despesa.funcao.numero == 10){
      numeroFuncao = "10999";
      descricaoFuncao = "Saúde";
    }
    se(emp.empenho.despesa.funcao.numero == 12){
      numeroFuncao = "12999";
      descricaoFuncao = "Educação/ Outras subfunções";
      se(emp.empenho.despesa.subfuncao.numero == 361 || 
         emp.empenho.despesa.subfuncao.numero == 366 || 
         emp.empenho.despesa.subfuncao.numero == 367){
        numeroFuncao = "12361";
        descricaoFuncao = "Educação/ Ensino Fundamental";
      }
      se(emp.empenho.despesa.subfuncao.numero == 365){
        numeroFuncao = "12365";
        descricaoFuncao = "Educação/ Ensino Infantil";
      }
    }
    se(emp.empenho.despesa.funcao.numero == 17){
      numeroFuncao = "17999";
      descricaoFuncao = "Saneamento";
    }
    se(emp.empenho.despesa.funcao.numero == 18){
      numeroFuncao = "18999";
      descricaoFuncao = "Gestão Ambiental";
    }
    
    se(emp.valorInscritoRestosPagarProcessados>0){
      conta = "Processado";
      valor_processado = emp.valorInscritoRestosPagarProcessados
      
      chave = [ 
        intra:intra,
        anoMovimento: anoMovimento,
        conta : conta,
        tipoMovimento: tipoMovimento,
        numeroFonte: numeroFonte,
        natureza: natureza,
        numeroFuncao: numeroFuncao,
        mesReferencia: mesReferencia,
        anoReferencia: anoReferencia,
      ]
      
      se(mapaRestosAPagar[chave]){
        mapaRestosAPagar[chave].valor += valor_processado
      }senao{
        mapaRestosAPagar[chave] = [
          nomeEntidade: emp.empenho.entidade.nome,
          descricaoNatureza: descricaoNatureza,
          descricaoFonte: descricaoFonte,
          descricaoFuncao: descricaoFuncao,
          valor: valor_processado
        ]
      }
    }
    se(emp.valorInscritoRestosPagarNaoProcessados>0){
      conta = "Não Processado";
      valor_nao_processado = emp.valorInscritoRestosPagarNaoProcessados
      
      chave = [ 
        intra:intra,
        anoMovimento: anoMovimento,
        conta : conta,
        tipoMovimento: tipoMovimento,
        numeroFonte: numeroFonte,
        natureza: natureza,
        numeroFuncao: numeroFuncao,
        mesReferencia: mesReferencia,
        anoReferencia: anoReferencia,
      ]
      
      se(mapaRestosAPagar[chave]){
        mapaRestosAPagar[chave].valor += valor_nao_processado
      }senao{
        mapaRestosAPagar[chave] = [
          nomeEntidade: emp.empenho.entidade.nome,
          descricaoNatureza: descricaoNatureza,
          descricaoFonte: descricaoFonte,
          descricaoFuncao: descricaoFuncao,
          valor: valor_nao_processado
        ]
      }
    }
  }
}

//Preenchimento da fonte
mapaRestosAPagar.each(){ k,v ->
  
 imprimir "$k --- $v"
  
  if(p_conta != "T"){
    if(p_conta == "P" && k.conta!="Processado"){
      return;
    }
    
    if(p_conta == "NP" && k.conta!="Não Processado"){
      return;
    }
  }
  if(p_movimento!="T"){
    if(p_movimento == "P" && k.tipoMovimento!= "Pagamento"){
      return;
    }
    if(p_movimento == "I" && k.tipoMovimento != "Inscrição"){
      return;
    }
    if(p_movimento == "C" && k.tipoMovimento!= "Cancelamento"){
      return;
    }
    if(p_movimento == "L" && k.tipoMovimento!= "Liquidação"){
      return;
    }
  }
  
  fonte.inserirLinha([
    intra: k.intra,
    nomeEntidade: v.nomeEntidade,
    anoMovimento: k.anoMovimento,
    conta: k.conta,
    tipoMovimento: k.tipoMovimento,
    numeroFonte: k.numeroFonte,
    descricaoFonte: v.descricaoFonte,
    
    natureza: k.natureza,
    descricaoNatureza: v.descricaoNatureza,
    numeroFuncao: k.numeroFuncao,
    descricaoFuncao: v.descricaoFuncao,
    mesReferencia: k.mesReferencia,
    anoReferencia: k.anoReferencia,
    valor: v.valor
  ])
}

retornar fonte;