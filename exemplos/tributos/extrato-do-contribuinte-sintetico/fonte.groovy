//Importações
enumerador = importar "enumerador";
utilitarios = Scripts.utilitarios.extensoes.importar();
buscacontribuinte = Scripts.buscacontribuinte.importar();
buscaidseconomicos = Scripts.buscaidseconomicos.importar();
buscaloteamento = Scripts.buscaloteamento.importar();

//Fontes
//FonteContribuintes = Dados.tributos.v2.contribuintes
FonteGuias = Dados.tributos.v2.guiasEmitidas
FonteBaixa = Dados.tributos.v2.numerosBaixa
FonteDebitos = Dados.tributos.v2.debitos
FonteDividas = Dados.tributos.v2.dividas
FonteParcelas = Dados.tributos.v2.parcelamentos.parcelas
FonteComposicoes = Dados.tributos.v2.parcelamentos.composicoes
//FonteEconomicos = Dados.tributos.v2.economicos
//FonteImoveis = Dados.tributos.v2.imoveis
FonteNotificacaoDebito = Dados.tributos.v2.notificacoesDebitos
FonteNotificacaoDivida = Dados.tributos.v2.notificacoesDividas

//Data
dataBase = Datas.hoje();
dataHoje = Datas.formatar(dataBase, 'yyyy-MM-dd');

//Contadores
countLote = 0;

//Listas
ObjDados = [];
ObjGeral = [];
ObjParcelamentos = [];

//Começo do Esquema
esquema = [
  geral : Esquema.lista(Esquema.objeto([
    idContribuinte: Esquema.inteiro,
  	codigoContribuinte: Esquema.inteiro,
  	inscricaoImo : Esquema.caracter,
  	nomeContribuinte: Esquema.caracter,
  	cpfCnpj : Esquema.caracter,
  	tipoGeral : Esquema.caracter,
    cdDivida: Esquema.inteiro,
    abreviaturaCredito: Esquema.caracter,
    stStatus: Esquema.caracter,
    idParc: Esquema.inteiro,
    nroParcela: Esquema.inteiro,
    unica: Esquema.caracter,
    situacao: Esquema.caracter,
    exercicio: Esquema.inteiro,
    numeroBaixa: Esquema.inteiro,
    valorOriginal: Esquema.numero,
    dtVencimento: Esquema.caracter,
    valorTotal: Esquema.numero
  ]))
]

fonte = Dados.dinamico.v2.novo(esquema);

//CRITERIOS - CONTRIBUINTES
criterioContribuinte = "";
criterioDebito = "";
criterioDivida = "";
criterioParcelas = "";
criterioComposicao = "";

//CRITERIOS - ECONOMICOS
criterioEconomicos = "";
criterioDebitoE = "";
criterioDividaE = "";
criterioParcelasE = "";
criterioComposicaoE = "";

//CRITERIOS - IMÓVEIS
criterioImovel = "";
criterioDebitoI = "";
criterioDividaI = "";
criterioParcelasI = "";
criterioComposicaoI = "";

//Iniciando nroBaixa
retornoNroBaixa = [idDebito:1,idDivida:1,idParcela:1]
retornoNroBaixaE = [idDebito:1,idDivida:1,idParcela:1]
retornoNroBaixaI = [idDebito:1,idDivida:1,idParcela:1]


//============================================================//
//					FILTROS DO CONTRIBUINTE					  //
//============================================================//
//PARAMETRO DE DATA CALCULO ACRESCIMOS
se (parametros.acrescimosAte?.valor){    
  ParamAcresAte = Datas.formatar(parametros.acrescimosAte?.valor, "yyyy-MM-dd")
} senao {
  ParamAcresAte = Datas.formatar(Datas.hoje(), "yyyy-MM-dd")
}
imprimir "Parametro Tipo: " + parametros.tipo?.valor
se (parametros.tipo?.valor == 'CONTRIBUINTES'){
  
  se (parametros.bairro?.valor) {
    ParamBairro = parametros.bairro?.valor;
    
    se(criterioDebito != ''){
      criterioDebito += ' and '
    }
    criterioDebito += "contribuinte.endereco.bairro.id in ($ParamBairro)"
    
    se(criterioDivida != ''){
      criterioDivida += ' and '
    }
    criterioDivida += "contribuinte.endereco.bairro.id in ($ParamBairro)"
    
    se(criterioParcelas != ''){
      criterioParcelas += ' and '
    }
    criterioParcelas += "contribuinte.endereco.bairro.id in ($ParamBairro)"
  }
  
  se (parametros.nomeContribuinte?.valor){
    ParamContribuinte = parametros.nomeContribuinte?.valor;
    
    se (criterioDebito != '') {
      criterioDebito += ' and '
    }
    criterioDebito += "contribuinte.id in ($ParamContribuinte)";
    
    se (criterioDivida != ''){
      criterioDivida += ' and '
    }
    criterioDivida += "contribuinte.id in ($ParamContribuinte)";
    
    se(criterioParcelas != ''){
      criterioParcelas += ' and '
    }
    criterioParcelas += "parcelamento.idContribuinte in ($ParamContribuinte)";
  }
  
  se (parametros.logradouro?.valor) {
    ParamLogradouro = parametros.logradouro?.valor;
    
    se(criterioDebito != ''){
      criterioDebito += ' and '
    }
    criterioDebito += "contribuinte.endereco.logradouro.id in ($ParamLogradouro)"
    
    se(criterioDivida != ''){
      criterioDivida += ' and '
    }
    criterioDivida += "contribuinte.endereco.logradouro.id in ($ParamLogradouro)"
    
    se(criterioParcelas != ''){
      criterioParcelas += ' and '
    }
    criterioParcelas += "contribuinte.endereco.logradouro.id in ($ParamLogradouro)"
  }
  
  se (parametros.parcelaUnica?.valor) {
    ParamparcelaUnica = parametros.parcelaUnica?.valor;
    se(criterioDebito != ''){
      criterioDebito += ' and '
    }
    criterioDebito += "unica = '$ParamparcelaUnica'"
  } senao {
    se(criterioDebito != ''){
      criterioDebito += ' and '
    }
    criterioDebito += "unica = 'NAO'"
  }
  
  //PARAMETROS PELA DATA DE VENCIMENTO
  se (parametros.dtVencimentoInicial?.valor){    
    ParamdtInicial = Datas.formatar(parametros.dtVencimentoInicial?.valor, "yyyy-MM-dd")
    
    se (criterioDebito != ''){
      criterioDebito += ' and '
    }
    criterioDebito += "dtVencimento >= '$ParamdtInicial'"
    
    se (criterioDivida != ''){
      criterioDivida += ' and '
    }
    criterioDivida += "dataVencimento >= '$ParamdtInicial'"
    
    se (criterioParcelas != ''){
      criterioParcelas += ' and '
    }
    criterioParcelas += "dtVencimento >= '$ParamdtInicial'"
  }
  
  se (parametros.dtVencimentoFinal?.valor){
    ParamdtFinal = Datas.formatar(parametros.dtVencimentoFinal?.valor, "yyyy-MM-dd")
    
    se (criterioDebito != ''){
      criterioDebito += ' and '
    }
    criterioDebito += "dtVencimento <= '$ParamdtFinal'"
    
    se (criterioDivida != ''){
      criterioDivida += ' and '
    }
    criterioDivida += "dataVencimento <= '$ParamdtFinal'"
    
    se (criterioParcelas != ''){
      criterioParcelas += ' and '
    }
    criterioParcelas += "dtVencimento <= '$ParamdtFinal'"
  }
  
  //PARAMETROS PELA DATA DE LANÇAMENTO
  se (parametros.LancamentoInicial?.valor){
    ParamLancamentoInicial = Datas.formatar(parametros.LancamentoInicial?.valor, "yyyy-MM-dd")
    se (criterioDebito != ''){
      criterioDebito += ' and '
    }
    criterioDebito += "dtLancamento >= '$ParamLancamentoInicial'"
  }
  
  se (parametros.LancamentoFinal?.valor){
    ParamLancamentoFinal = Datas.formatar(parametros.LancamentoFinal?.valor, "yyyy-MM-dd")
    se (criterioDebito != ''){
      criterioDebito += ' and '
    }
    criterioDebito += "dtLancamento <= '$ParamLancamentoFinal'"
  }
  
  //PARAMETROS PELO ANO DO EXERCICIO
  se (parametros.anoExer?.valor) {
    queryDebitos = [];
    queryDividas = [];
    queryParcelas = [];
    intervalos = (parametros.anoExer?.valor + '').split(',');
    intervalos.each { intervalo ->
      periodos = intervalo.split('-');
      anoInicial = periodos[0];
      anoFinal = nulo;
      if (periodos.length > 1) {
        anoFinal = periodos[1];
      }
      if (anoInicial && anoFinal) {
        queryDebitos << "(ano >= $anoInicial and ano <= $anoFinal)";
        queryDividas << "(ano >= $anoInicial and ano <= $anoFinal)";
        queryParcelas << "(parcelamento.anoLancamento >= $anoInicial and parcelamento.anoLancamento <= $anoFinal)";
      } else if (anoInicial) {
        queryDebitos << "ano = $anoInicial";
        queryDividas << "ano = $anoInicial";
        queryParcelas << "parcelamento.anoLancamento = $anoInicial";
      }
    }
    if (criterioDebito != ''){
      criterioDebito += " and "
    }
    if (criterioDivida != ''){
      criterioDivida += " and "
    }
    if (criterioParcelas != ''){
      criterioParcelas += " and "
    }
    criterioDebito += "(" + queryDebitos.join(' or ') + ")";
    criterioDivida += "(" + queryDividas.join(' or ') + ")";
    criterioParcelas += "(" + queryParcelas.join(' or ') + ")";
  }
  
  //PARAMETROS TIPO DA DÍVIDA  
  se (parametros.tipoDivida?.valor == 'ATIVA NAO AJUIZADA'){
    se(criterioDivida != ''){
      criterioDivida += ' and '
    }
    criterioDivida += "executada = 'NAO'"
  }
  
  se (parametros.tipoDivida?.valor == 'ATIVA AJUIZADA'){
    se(criterioDivida != ''){
      criterioDivida += ' and '
    }
    criterioDivida += "executada = 'SIM'"
  }
  
  //PARAMETROS DA SITUAÇÃO
  se (parametros.situacao?.valor != 'LANCADAS'){
    se (parametros.situacao?.valor) {
      ParamSituacao = parametros.situacao?.valor;
      
      se(criterioDebito != ''){
        criterioDebito += ' and '
      }
      criterioDebito += "situacao in ($ParamSituacao)"
      
      se(criterioDivida != ''){
        criterioDivida += ' and '
      }
      criterioDivida += "situacao in ($ParamSituacao)"
      
      se(criterioParcelas != ''){
        criterioParcelas += ' and '
      }
      criterioParcelas += "situacao in ($ParamSituacao)"
    }
  } senao {
    se ((parametros.LancamentoInicial?.valor) || (parametros.LancamentoFinal?.valor)){
      //NÃO UTILIZA NENHUM FILTRO DE SITUAÇÃO E TRÁS TUDO
      se (criterioDebito != ''){
        criterioDebito += ' and '
      }
      criterioDebito += "situacao != 'ENGLOBADA'";
    } senao {
      //TRÁS TUDO DIFERENTE DE INSCRITA
      se (criterioDebito != ''){
        criterioDebito += ' and '
      }
      criterioDebito += "situacao != 'INSCRITA' and situacao != 'INSCRITA_ENGLOBADA' and situacao != 'ENGLOBADA'";
    }
  }
  
   //PARAMETROS PELO Nº DA BAIXA
  se (parametros.nroBaixa?.valor){
    ParamNroBaixa = parametros.nroBaixa?.valor;
    retornoNroBaixa = utilitarios.funcaoNroBaixa(ParamNroBaixa)
    imprimir "utilitario: " + utilitarios.funcaoNroBaixa(ParamNroBaixa)
    
    if (retornoNroBaixa.size() == 0){
      Notificacao.nova('Numero de baixa não existe, por favor inserir um numero de baixa existente! ').para(usuario.id).enviar()
      suspender "Numero de baixa não existe, por favor inserir um numero de baixa existente! "
    }
    
    se (retornoNroBaixa['idDebito'] != 0){
      se (criterioDebito != ''){
        criterioDebito += ' and '
      }
      criterioDebito += "id in (${retornoNroBaixa['idDebito']})"
    }
    
    se (retornoNroBaixa['idDivida'] != 0){
      se (criterioDivida != ''){
        criterioDivida += ' and '
      }
      criterioDivida += "id in (${retornoNroBaixa['idDivida']})"
    }
    
    se (retornoNroBaixa['idParcela'] != 0){
      se (criterioParcelas != ''){
        criterioParcelas += ' and '
      }
      criterioParcelas += "id in (${retornoNroBaixa['idParcela']})"
    }
  }
  
  //PARAMETROS CÓDIGO DÍVIDA (CRÉDITOS TRIBUTARIOS)
  se (parametros.codigodivida?.valor){
    ParamCodigoDivida = parametros.codigodivida?.valor;
    
    se (criterioDebito != ''){
      criterioDebito += ' and '
    }
    criterioDebito += "idCredito in ($ParamCodigoDivida)"
    
    se (criterioDivida != ''){
      criterioDivida += ' and '
    }
    criterioDivida += "creditoTributario.id in ($ParamCodigoDivida)"
    
    se (criterioParcelas != ''){
      criterioParcelas += ' and '
    }
    criterioParcelas += "parcelamento.creditoTributario.id in ($ParamCodigoDivida)"
  }
}

verificaNotificado = "NAO"
se (parametros.notificados.valor){
  se (parametros.notificados.valor == "DEBITOS NAO NOTIFICADOS"){
    verificaNotificado = "DEBITOS"
  } senao {
    verificaNotificado = "DIVIDAS"
  }
}

//============================================================//
//					FILTROS DO ECONOMICO					  //
//============================================================//
se (parametros.tipo?.valor == 'ECONOMICOS'){  
  se (parametros.nomeEconomico?.valor){
    ParamEconomico = parametros.nomeEconomico?.valor;
    
    se (criterioDebitoE != '') {
      criterioDebitoE += ' and '
    }
    criterioDebitoE += "idEconomico in ($ParamEconomico)";
    
    se(criterioDividaE != ''){
      criterioDividaE += ' and '
    }
    criterioDividaE += "idEconomico in ($ParamEconomico)";
    
    se(criterioParcelasE != ''){
      criterioParcelasE += ' and '
    }
    criterioParcelasE += "parcelamento.idEconomico in ($ParamEconomico)"
  }
  
  se (parametros.bairro?.valor) {
    ParamBairroE = parametros.bairro?.valor;
    countLote += 1;
    
    se(criterioDebitoE != ''){
      criterioDebitoE += ' and '
    }
    criterioDebitoE += "economico.endereco.bairro.id in ($ParamBairroE)"
    
    se(criterioDividaE != ''){
      criterioDividaE += ' and '
    }
    criterioDividaE += "economico.endereco.bairro.id in ($ParamBairroE)"
  }
  
  se (parametros.logradouro?.valor) {
    ParamLogradouroE = parametros.logradouro?.valor;
    countLote += 1;
    
    se(criterioDebitoE != ''){
      criterioDebitoE += ' and '
    }
    criterioDebitoE += "economico.endereco.logradouro.id in ($ParamLogradouroE)"
    
    se(criterioDividaE != ''){
      criterioDividaE += ' and '
    }
    criterioDividaE += "economico.endereco.logradouro.id in ($ParamLogradouroE)"
  }
  
  se (parametros.parcelaUnica?.valor == 'NAO') {
    ParamparcelaUnicaE = parametros.parcelaUnica?.valor;
    se(criterioDebitoE != ''){
      criterioDebitoE += ' and '
    }
    criterioDebitoE += "unica = '$ParamparcelaUnicaE'"
  }
  
  //BUSCA IDS DOS ECONOMICOS
  se (criterioEconomicos != ''){
    retornoIdsEconomicos = buscaidseconomicos.funcaoBuscaIdsEconomicos(criterioEconomicos)
    
    se(criterioDebitoE != ''){
      criterioDebitoE += ' and '
    }
    criterioDebitoE += "idEconomico in ($retornoIdsEconomicos)"
    
    se(criterioDividaE != ''){
      criterioDividaE += ' and '
    }
    criterioDividaE += "idEconomico in ($retornoIdsEconomicos)"
    
    se(criterioParcelasE != ''){
      criterioParcelasE += ' and '
    }
    criterioParcelasE += "parcelamento.idEconomico in ($retornoIdsEconomicos)"
  }
  
  //PARAMETROS PELO Nº DA BAIXA
  se (parametros.nroBaixa?.valor){
    ParamNroBaixaE = parametros.nroBaixa?.valor;
    retornoNroBaixaE = utilitarios.funcaoNroBaixa(ParamNroBaixaE)
    
    if (retornoNroBaixaE.size() == 0){
      Notificacao.nova('Numero de baixa não existe, por favor inserir um numero de baixa existente! ').para(usuario.id).enviar()
      suspender "Numero de baixa não existe, por favor inserir um numero de baixa existente! "
    }
    
    se (retornoNroBaixaE['idDebito'] != 0){
      se (criterioDebitoE != ''){
        criterioDebitoE += ' and '
      }
      criterioDebitoE += "id in (${retornoNroBaixaE['idDebito']})"
    }
    
    se (retornoNroBaixaE['idDivida'] != 0){
      se (criterioDividaE != ''){
        criterioDividaE += ' and '
      }
      criterioDividaE += "id in (${retornoNroBaixaE['idDivida']})"
    }
    
    se (retornoNroBaixaE['idParcela'] != 0){
      se (criterioParcelasE != ''){
        criterioParcelasE += ' and '
      }
      criterioParcelasE += "id in (${retornoNroBaixaE['idParcela']})"
    }
  }
  
  //PARAMETROS PELA DATA DE VENCIMENTO
  //DEBITOS
  se (parametros.dtVencimentoInicial?.valor){
    ParamdtInicial = Datas.formatar(parametros.dtVencimentoInicial?.valor, "yyyy-MM-dd")
    
    se (criterioDebitoE != ''){
      criterioDebitoE += ' and '
    }
    criterioDebitoE += "dtVencimento >= '$ParamdtInicial'"
    
    se (criterioDividaE != ''){
      criterioDividaE += ' and '
    }
    criterioDividaE += "dataVencimento >= '$ParamdtInicial'"
    
    se (criterioParcelasE != ''){
      criterioParcelasE += ' and '
    }
    criterioParcelasE += "dtVencimento >= '$ParamdtInicial'"
  }
  
  se (parametros.dtVencimentoFinal?.valor){
    ParamdtFinal = Datas.formatar(parametros.dtVencimentoFinal?.valor, "yyyy-MM-dd")
    
    se (criterioDebitoE != ''){
      criterioDebitoE += ' and '
    }
    criterioDebitoE += "dtVencimento <= '$ParamdtFinal'"
    
    se (criterioDividaE != ''){
      criterioDividaE += ' and '
    }
    criterioDividaE += "dataVencimento <= '$ParamdtFinal'"
    
    se (criterioParcelasE != ''){
      criterioParcelasE += ' and '
    }
    criterioParcelasE += "dtVencimento <= '$ParamdtFinal'"
  }
  
  //PARAMETROS PELA DATA DE LANÇAMENTO
  se (parametros.LancamentoInicial?.valor){
    ParamLancamentoInicial = Datas.formatar(parametros.LancamentoInicial?.valor, "yyyy-MM-dd")
    se (criterioDebitoE != ''){
      criterioDebitoE += ' and '
    }
    criterioDebitoE += "dtLancamento >= '$ParamLancamentoInicial'"
  }
  
  se (parametros.LancamentoFinal?.valor){
    ParamLancamentoFinal = Datas.formatar(parametros.LancamentoFinal?.valor, "yyyy-MM-dd")
    se (criterioDebitoE != ''){
      criterioDebitoE += ' and '
    }
    criterioDebitoE += "dtLancamento <= '$ParamLancamentoFinal'"
  }
  
  //PARAMETROS PELO ANO DO EXERCICIO
  se (parametros.anoExer?.valor) {
    queryDebitos = [];
    queryDividas = [];
    queryParcelas = [];
    intervalos = (parametros.anoExer?.valor + '').split(',');
    intervalos.each { intervalo ->
      periodos = intervalo.split('-');
      anoInicial = periodos[0];
      anoFinal = nulo;
      if (periodos.length > 1) {
        anoFinal = periodos[1];
      }
      if (anoInicial && anoFinal) {
        queryDebitos << "(ano >= $anoInicial and ano <= $anoFinal)";
        queryDividas << "(ano >= $anoInicial and ano <= $anoFinal)";
        queryParcelas << "(parcelamento.anoLancamento >= $anoInicial and parcelamento.anoLancamento <= $anoFinal)";
      } else if (anoInicial) {
        queryDebitos << "ano = $anoInicial";
        queryDividas << "ano = $anoInicial";
        queryParcelas << "parcelamento.anoLancamento = $anoInicial";
      }
    }
    if (criterioDebitoE != ''){
      criterioDebitoE += " and "
    }
    if (criterioDividaE != ''){
      criterioDividaE += " and "
    }
    if (criterioParcelasE != ''){
      criterioParcelasE += " and "
    }
    criterioDebitoE += "(" + queryDebitos.join(' or ') + ")";
    criterioDividaE += "(" + queryDividas.join(' or ') + ")";
    criterioParcelasE += "(" + queryParcelas.join(' or ') + ")";
  }
  
  //PARAMETROS DA SITUAÇÃO
  se (parametros.situacao?.valor != 'LANCADAS'){
    se (parametros.situacao?.valor) {
      ParamSituacaoE = parametros.situacao?.valor;
      
      se(criterioDebitoE != ''){
        criterioDebitoE += ' and '
      }
      criterioDebitoE += "situacao in ($ParamSituacaoE)"
      
      se(criterioDividaE != ''){
        criterioDividaE += ' and '
      }
      criterioDividaE += "situacao in ($ParamSituacaoE)"
      
      se(criterioParcelasE != ''){
        criterioParcelasE += ' and '
      }
      criterioParcelasE += "situacao in ($ParamSituacaoE)"
    }
  } senao {
    se ((parametros.LancamentoInicial?.valor) || (parametros.LancamentoFinal?.valor)){
      //NÃO UTILIZA NENHUM FILTRO DE SITUAÇÃO E TRÁS TUDO
      se (criterioDebitoE != ''){
        criterioDebitoE += ' and '
      }
      criterioDebitoE += "situacao != 'ENGLOBADA'";
    } senao {
      //TRÁS TUDO DIFERENTE DE INSCRITA
      se (criterioDebitoE != ''){
        criterioDebitoE += ' and '
      }
      criterioDebitoE += "situacao != 'INSCRITA' and situacao != 'INSCRITA_ENGLOBADA' and situacao != 'ENGLOBADA'";
    }
  }
  
  //PARAMETROS TIPO DA DÍVIDA  
  se (parametros.tipoDivida?.valor == 'ATIVA NAO AJUIZADA'){
    se(criterioDividaE != ''){
      criterioDividaE += ' and '
    }
    criterioDividaE += "executada = 'NAO'"
  }
  
  se (parametros.tipoDivida?.valor == 'ATIVA AJUIZADA'){
    se(criterioDividaE != ''){
      criterioDividaE += ' and '
    }
    criterioDividaE += "executada = 'SIM'"
  }
  
  //PARAMETROS CÓDIGO DÍVIDA (CRÉDITOS TRIBUTARIOS)
  se (parametros.codigodivida?.valor){
    ParamCodigoDividaE = parametros.codigodivida?.valor;
    
    se (criterioDebitoE != ''){
      criterioDebitoE += ' and '
    }
    criterioDebitoE += "idCredito in ($ParamCodigoDividaE)"
    
    se (criterioDividaE != ''){
      criterioDividaE += ' and '
    }
    criterioDividaE += "creditoTributario.id in ($ParamCodigoDividaE)"
    
    se (criterioParcelasE != ''){
      criterioParcelasE += ' and '
    }
    criterioParcelasE += "parcelamento.creditoTributario.id in ($ParamCodigoDividaE)"
  }
}

//============================================================//
//					FILTROS DE IMÓVEIS						  //
//============================================================//
se (parametros.tipo?.valor == 'IMOVEIS'){
  se (parametros.loteamento?.valor){
    ParamLoteamentoI = parametros.loteamento?.valor;
    retornoLoteamento = utilitarios.funcaoLoteamento(ParamLoteamentoI)
    
    se(criterioDebitoI != ''){
      criterioDebitoI += ' and '
    }
    criterioDebitoI += "idImovel in ($retornoLoteamento)"
    
    se(criterioDividaI != ''){
      criterioDividaI += ' and '
    }
    criterioDividaI += "idImovel in ($retornoLoteamento)"
    
    se(criterioParcelasI != ''){
      criterioParcelasI += ' and '
    }
    criterioParcelasI += "parcelamento.idImovel in ($retornoLoteamento)"
  }
  
  se (parametros.bairro?.valor) {
    ParamBairroI = parametros.bairro?.valor;
    countLote += 1
    
    se(criterioDebitoI != ''){
      criterioDebitoI += ' and '
    }
    criterioDebitoI += "imovel.endereco.bairro.id in ($ParamBairroI)"
    
    se(criterioDividaI != ''){
      criterioDividaI += ' and '
    }
    criterioDividaI += "imovel.endereco.bairro.id in ($ParamBairroI)"
  }

  se (parametros.responsavelImovel?.valor){
    ParamImovel = parametros.responsavelImovel?.valor;
    
    se (criterioDebitoI != '') {
      criterioDebitoI += ' and '
    }
    criterioDebitoI += "idImovel in ($ParamImovel)";
    
    se (criterioDividaI != ''){
      criterioDividaI += ' and '
    }
    criterioDividaI += "idImovel in ($ParamImovel)"
    
    se (criterioParcelasI != ''){
      criterioParcelasI += ' and '
    }
    criterioParcelasI += "parcelamento.idImovel in ($ParamImovel)"
  }
  
  se (parametros.logradouro?.valor) {
    ParamLogradouroI = parametros.logradouro?.valor;
    countLote += 1
    
    se(criterioDebitoI != ''){
      criterioDebitoI += ' and '
    }
    criterioDebitoI += "imovel.endereco.logradouro.id in ($ParamLogradouroI)";
    
    se(criterioDividaI != ''){
      criterioDividaI += ' and '
    }
    criterioDividaI += "imovel.endereco.logradouro.id in ($ParamLogradouroI)"
  }
  
  se (parametros.parcelaUnica?.valor == 'NAO') {
    ParamparcelaUnicaI = parametros.parcelaUnica?.valor;
    se(criterioDebitoI != ''){
      criterioDebitoI += ' and '
    }
    criterioDebitoI += "unica = '$ParamparcelaUnicaI'"
  }
  
  //PARAMETROS PELA DATA DE VENCIMENTO
  //DEBITOS
  se (parametros.dtVencimentoInicial?.valor){
    ParamdtInicial = Datas.formatar(parametros.dtVencimentoInicial?.valor, "yyyy-MM-dd")
    
    se (criterioDebitoI != ''){
      criterioDebitoI += ' and '
    }
    criterioDebitoI += "dtVencimento >= '$ParamdtInicial'"
    
    se (criterioDividaI != ''){
      criterioDividaI += ' and '
    }
    criterioDividaI += "dataVencimento >= '$ParamdtInicial'"
    
    se (criterioParcelasI != ''){
      criterioParcelasI += ' and '
    }
    criterioParcelasI += "dtVencimento >= '$ParamdtInicial'"
  }
  
  se (parametros.dtVencimentoFinal?.valor){
    ParamdtFinal = Datas.formatar(parametros.dtVencimentoFinal?.valor, "yyyy-MM-dd")
    
    se (criterioDebitoI != ''){
      criterioDebitoI += ' and '
    }
    criterioDebitoI += "dtVencimento <= '$ParamdtFinal'"
    
    se (criterioDividaI != ''){
      criterioDividaI += ' and '
    }
    criterioDividaI += "dataVencimento <= '$ParamdtFinal'"
    
    se (criterioParcelasI != ''){
      criterioParcelasI += ' and '
    }
    criterioParcelasI += "dtVencimento <= '$ParamdtFinal'"
  }
  
  //PARAMETROS PELA DATA DE LANÇAMENTO
  se (parametros.LancamentoInicial?.valor){
    ParamLancamentoInicial = Datas.formatar(parametros.LancamentoInicial?.valor, "yyyy-MM-dd")
    se (criterioDebitoI != ''){
      criterioDebitoI += ' and '
    }
    criterioDebitoI += "dtLancamento >= '$ParamLancamentoInicial'"
  }
  
  se (parametros.LancamentoFinal?.valor){
    ParamLancamentoFinal = Datas.formatar(parametros.LancamentoFinal?.valor, "yyyy-MM-dd")
    se (criterioDebitoI != ''){
      criterioDebitoI += ' and '
    }
    criterioDebitoI += "dtLancamento <= '$ParamLancamentoFinal'"
  }
  
  //PARAMETROS PELO ANO DO EXERCICIO
  se (parametros.anoExer?.valor) {
    queryDebitos = [];
    queryDividas = [];
    queryParcelas = [];
    intervalos = (parametros.anoExer?.valor + '').split(',');
    intervalos.each { intervalo ->
      periodos = intervalo.split('-');
      anoInicial = periodos[0];
      anoFinal = nulo;
      if (periodos.length > 1) {
        anoFinal = periodos[1];
      }
      if (anoInicial && anoFinal) {
        queryDebitos << "(ano >= $anoInicial and ano <= $anoFinal)";
        queryDividas << "(ano >= $anoInicial and ano <= $anoFinal)";
        queryParcelas << "(parcelamento.anoLancamento >= $anoInicial and parcelamento.anoLancamento <= $anoFinal)";
      } else if (anoInicial) {
        queryDebitos << "ano = $anoInicial";
        queryDividas << "ano = $anoInicial";
        queryParcelas << "parcelamento.anoLancamento = $anoInicial";
      }
    }
    if (criterioDebitoI != ''){
      criterioDebitoI += " and "
    }
    if (criterioDividaI != ''){
      criterioDividaI += " and "
    }
    if (criterioParcelasI != ''){
      criterioParcelasI += " and "
    }
    criterioDebitoI += "(" + queryDebitos.join(' or ') + ")";
    criterioDividaI += "(" + queryDividas.join(' or ') + ")";
    criterioParcelasI += "(" + queryParcelas.join(' or ') + ")";
  }
  
  //PARAMETROS DA SITUAÇÃO
  se (parametros.situacao?.valor != 'LANCADAS'){
    se (parametros.situacao?.valor) {
      ParamSituacaoI = parametros.situacao?.valor;
      
      se(criterioDebitoI != ''){
        criterioDebitoI += ' and '
      }
      criterioDebitoI += "situacao in ($ParamSituacaoI)"
      
      se(criterioDividaI != ''){
        criterioDividaI += ' and '
      }
      criterioDividaI += "situacao in ($ParamSituacaoI)"
      
      se(criterioParcelasI != ''){
        criterioParcelasI += ' and '
      }
      criterioParcelasI += "situacao in ($ParamSituacaoI)"
    }
  } senao {
    se ((parametros.LancamentoInicial?.valor) || (parametros.LancamentoFinal?.valor)){
      //NÃO UTILIZA NENHUM FILTRO DE SITUAÇÃO E TRÁS TUDO
      se (criterioDebitoI != ''){
        criterioDebitoI += ' and '
      }
      criterioDebitoI += "situacao != 'ENGLOBADA'";
    } senao {
      //TRÁS TUDO DIFERENTE DE INSCRITA
      se (criterioDebitoI != ''){
        criterioDebitoI += ' and '
      }
      criterioDebitoI += "situacao != 'INSCRITA' and situacao != 'INSCRITA_ENGLOBADA' and situacao != 'ENGLOBADA'";
    }
  }
  
  //PARAMETROS TIPO DA DÍVIDA  
  se (parametros.tipoDivida?.valor == 'ATIVA NAO AJUIZADA'){
    se(criterioDividaI != ''){
      criterioDividaI += ' and '
    }
    criterioDividaI += "executada = 'NAO'"
  }
  
  se (parametros.tipoDivida?.valor == 'ATIVA AJUIZADA'){
    se(criterioDividaI != ''){
      criterioDividaI += ' and '
    }
    criterioDividaI += "executada = 'SIM'"
  }
  
  //PARAMETROS PELO Nº DA BAIXA
  se (parametros.nroBaixa?.valor){
    ParamNroBaixaI = parametros.nroBaixa?.valor;
    retornoNroBaixaI = utilitarios.funcaoNroBaixa(ParamNroBaixaI)
    
    if (retornoNroBaixaI.size() == 0){
      Notificacao.nova('Numero de baixa não existe, por favor inserir um numero de baixa existente! ').para(usuario.id).enviar()
      suspender "Numero de baixa não existe, por favor inserir um numero de baixa existente! '"
    }
    
    se (retornoNroBaixaI['idDebito'] != 0){
      se (criterioDebitoI != ''){
        criterioDebitoI += ' and '
      }
      criterioDebitoI += "id in (${retornoNroBaixaI['idDebito']})"
    }
    
    se (retornoNroBaixaI['idDivida'] != 0){
      se (criterioDividaI != ''){
        criterioDividaI += ' and '
      }
      criterioDividaI += "id in (${retornoNroBaixaI['idDivida']})"
    }
    
    se (retornoNroBaixaI['idParcela'] != 0){
      se (criterioParcelasI != ''){
        criterioParcelasI += ' and '
      }
      criterioParcelasI += "id in (${retornoNroBaixaI['idParcela']})"
    }
  }
  
  //PARAMETROS CÓDIGO DÍVIDA (CRÉDITOS TRIBUTARIOS)
  se (parametros.codigodivida?.valor){
    ParamCodigoDividaI = parametros.codigodivida?.valor;
    
    se (criterioDebitoI != ''){
      criterioDebitoI += ' and '
    }
    criterioDebitoI += "idCredito in ($ParamCodigoDividaI)"
    
    se (criterioDividaI != ''){
      criterioDividaI += ' and '
    }
    criterioDividaI += "creditoTributario.id in ($ParamCodigoDividaI)"
    
    se (criterioParcelasI != ''){
      criterioParcelasI += ' and '
    }
    criterioParcelasI += "parcelamento.creditoTributario.id in ($ParamCodigoDividaI)"
  }
  
  //BUSCA IDS DOS IMOVEIS
  se (criterioImovel != ''){
    imprimir "Criterio Imovel: " + criterioImovel
    retornoIdsImoveis = buscaidseconomicos.funcaoBuscaIdsImoveis(criterioImovel)
    imprimir "Retorno IdsImoveis: " + retornoIdsImoveis
    
    se(criterioDebitoI != ''){
      criterioDebitoI += ' and '
    }
    criterioDebitoI += "idImovel in ($retornoIdsImoveis)"
    
    se(criterioDividaI != ''){
      criterioDividaI += ' and '
    }
    criterioDividaI += "idImovel in ($retornoIdsImoveis)"
    
    se(criterioParcelasI != ''){
      criterioParcelasI += ' and '
    }
    criterioParcelasI += "parcelamento.idImovel in ($retornoIdsImoveis)"
  }
}


//============================================================//
//			  COMEÇO DO RELATÓRIO - CONTRIBUINTE			  //
//============================================================//
se (parametros.tipo?.valor == 'CONTRIBUINTES'){  
  
  imprimir "Entrou no Contribuintes"
  imprimir "Critério Debito: " + criterioDebito
  //Busca pelos Debitos
  se ((verificaNotificado == "NAO" || verificaNotificado == "DEBITOS") && (!parametros.tipoDivida?.valor) && ((retornoNroBaixa['idDebito'].toString()?:'1') != '0')){
    imprimir "Entrou nos Débitos"
    debitos = FonteDebitos.busca(criterio:criterioDebito)
    debitos.each { campDebitos -> 
      
      imprimir "campDebitos: " + campDebitos.id
      
      //Busca pelo CPF/CNPJ se for Contribuinte ou Econômico
      busqContrib = buscacontribuinte.funcaoBuscaContribuintes(campDebitos.idContribuinte);
      
      //Busca pela Inscrição Imobiliaria de for Imóvel
      busqImovel = buscacontribuinte.funcaoBuscaImoveis(campDebitos.idContribuinte)
      
      valorDebContri = 0
      
      //Cria uma lista de situações pagas para verificar se está pago ou não
      ListaSituacao = ["PAGA":1,"PAGA_ENGLOBADA":1]
      
      //Busca acrescimo nos Débitos
      if (campDebitos.dtVencimento <= dataBase && enumerador.converter(campDebitos.situacao).valor == 'ABERTO'){
        valorDebContri = utilitarios.funcaoAcrescimosDebitos(campDebitos.id, ParamAcresAte);
      } else if (ListaSituacao[enumerador.converter(campDebitos.situacao).valor] == 1){
        valorDebContri = (campDebitos.vlPagoCorrecao ?: 0) + (campDebitos.vlPagoJuro ?: 0) + (campDebitos.vlPagoMulta ?: 0) + (campDebitos.vlPagoTributo ?: 0)
      } else {
        valorDebContri = campDebitos.vlLancado - campDebitos.vlDesconto - campDebitos.vlBeneficio;
      }
      
      //Verifica se utilizou o parametro de dtLancamento e se o débito esta inscrito em divida
      if (parametros.LancamentoInicial?.valor && enumerador.converter(campDebitos.situacao).valor == 'INSCRITA' && parametros.situacao?.valor == 'LANCADAS'){
        buscaDivdoDeb = Dados.tributos.v2.dividas.busca(campos:"id",criterio:"idDebito = " + campDebitos.id,primeiro:true)
        valorDebContri = utilitarios.funcaoAcrescimosDividas(buscaDivdoDeb.id, ParamAcresAte);
      }
      
      //Zerar numeroBaixa
      numeroBaixa = 0;
      
      //Busca nº da Baixa na fonte de Guias
      criterioDebBaixa = "idDebito = " + campDebitos.id;
      baixasDeb = FonteGuias.busca(criterio:criterioDebBaixa, campos: "idDebito, numeroBaixa")
      baixasDeb.each { baixaDeb ->
        numeroBaixa = baixaDeb.numeroBaixa;
      }
      
      se (numeroBaixa == 0 || numeroBaixa == null){
        criterioDebBaixa = "debito.id = " + campDebitos.id;
        baixasDeb = FonteBaixa.busca(criterio:criterioDebBaixa)
        baixasDeb.each { baixaDeb ->
          numeroBaixa = baixaDeb.id;
        }
      }
      
      //Formata CPF/CNPJ
      retornoCpfCnpj = utilitarios.formatacaoCpfCnpj(busqContrib['cpfCnpj'])
      
      //Verifica se o parametro 'Notificado' foi preenchido. Se sim, ele verifica se o débito tem notificação
      if (verificaNotificado == "DEBITOS"){
        dadosNotificado = FonteNotificacaoDebito.busca(ordenacao:"dtEmissao desc",parametros:["idsDebitos":campDebitos.id],primeiro:true)
        if (dadosNotificado.size() == 0){
          ObjGeral << [
            idContribuinte : busqContrib['idContribuinte'],
            codigoContribuinte : busqContrib['codigoContribuinte'],
            inscricaoImo : busqImovel['inscricaoImo'] != null ? busqImovel['inscricaoImo'] : "",
            nomeContribuinte : busqContrib['nomeContribuinte'],
            cpfCnpj : busqContrib['cpfCnpj'] != null ? retornoCpfCnpj : "",
            tipoGeral: "CONTRIBUINTE",
            cdDivida : campDebitos.idCredito,
            abreviaturaCredito : campDebitos.abreviaturaCredito,
            stStatus : "DIV. DO ANO",
            idLancamento: campDebitos.idLancamento,
            idParc : campDebitos.id,
            nroParcela : campDebitos.nroParcela,
            unica : enumerador.converter(campDebitos.unica).valor,
            situacao : enumerador.converter(campDebitos.situacao).valor,
            exercicio : campDebitos.ano,
            numeroBaixa : numeroBaixa ?: 0,
            valorOriginal : campDebitos.vlLancado,
            dtVencimento : Datas.formatar(campDebitos.dtVencimento, 'dd-MM-yyyy'),
            valorTotal : valorDebContri
          ];
        }
      } else {
        ObjGeral << [
          idContribuinte : busqContrib['idContribuinte'],
          codigoContribuinte : busqContrib['codigoContribuinte'],
          inscricaoImo : busqImovel['inscricaoImo'] != null ? busqImovel['inscricaoImo'] : "",
          nomeContribuinte : busqContrib['nomeContribuinte'],
          cpfCnpj : busqContrib['cpfCnpj'] != null ? retornoCpfCnpj : "",
          tipoGeral: "CONTRIBUINTE",
          cdDivida : campDebitos.idCredito,
          abreviaturaCredito : campDebitos.abreviaturaCredito,
          stStatus : "DIV. DO ANO",
          idLancamento: campDebitos.idLancamento,
          idParc : campDebitos.id,
          nroParcela : campDebitos.nroParcela,
          unica : enumerador.converter(campDebitos.unica).valor,
          situacao : enumerador.converter(campDebitos.situacao).valor,
          exercicio : campDebitos.ano,
          numeroBaixa : numeroBaixa ?: 0,
          valorOriginal : campDebitos.vlLancado,
          dtVencimento : Datas.formatar(campDebitos.dtVencimento, 'dd-MM-yyyy'),
          valorTotal : valorDebContri
        ];
      }
    }
  }
  
  //Busca pelas Dividas
  se ((verificaNotificado == "NAO" || verificaNotificado == "DIVIDAS") && (!parametros.LancamentoInicial?.valor) && (retornoNroBaixa['idDivida'].toString() != '0') && (!parametros.apenasDebito?.valor)){
    imprimir "Entrou nas Dívidas"
    imprimir "Critério Divida: " + criterioDivida
    dividas = FonteDividas.busca(criterio:criterioDivida)
    dividas.each { campDividas ->
      
      //Cria uma lista de situações pagas para verificar se está pago ou não
      ListaSituacao = ["PAGA":1,"PAGA_ENGLOBADA":1]
      
      //Busca acrescimo nas Dívidas
      if (campDividas.dataVencimento <= dataBase && enumerador.converter(campDividas.situacaoDivida).valor == 'ABERTO'){
        valorDivContri = utilitarios.funcaoAcrescimosDividas(campDividas.id, ParamAcresAte);
      } else if (ListaSituacao[enumerador.converter(campDividas.situacaoDivida).valor] == 1){
        valorDivContri = utilitarios.funcaoPagamentosDividas(campDividas.id)
      } else {
        valorDivContri = campDividas.valorTributoInscrito - campDividas.valorAnistiaConcedido - campDividas.valorRemissao
      }
      
      //Zerar numeroBaixa
      numeroBaixa = 0;
      
      //Busca nº da Baixa na fonte de Guias
      criterioDivBaixa = "idDivida = " + campDividas.id;
      baixasDiv = FonteGuias.busca(criterio:criterioDivBaixa, campos: "idDivida, numeroBaixa")
      baixasDiv.each { baixaDiv ->
        numeroBaixa = baixaDiv.numeroBaixa;
      }
      
      //Formata CPF/CNPJ
      retornoCpfCnpjDiv = utilitarios.formatacaoCpfCnpj(campDividas.contribuinte.cpfCnpj);
      
      //Verifica se o parametro 'Notificado' foi preenchido. Se sim, ele verifica se o débito tem notificação
      if (verificaNotificado == "DIVIDAS"){
        dadosNotificado = FonteNotificacaoDivida.busca(ordenacao:"dtEmissao desc",parametros:["idsDividas":campDividas.id],primeiro:true)
        if (dadosNotificado.size() == 0){
          ObjGeral << [
            idContribuinte : campDividas.contribuinte.id,
            codigoContribuinte : campDividas.contribuinte.codigo,
            inscricaoImo : "",
            nomeContribuinte : campDividas.contribuinte.nome,
            cpfCnpj : retornoCpfCnpjDiv,
            tipoGeral: "CONTRIBUINTE",
            cdDivida : campDividas.idImovel != 0 ? campDividas.referente.codigo : campDividas.codigo,
            abreviaturaCredito : campDividas.creditoTributario.abreviatura,
            stStatus : enumerador.converter(campDividas.executada).valor != 'SIM' ? "DIVIDA ATIVA" : "AJUIZADA",
            idLancamento: 0,
            idParc : campDividas.id,
            nroParcela: campDividas.parcela,
            unica : "",
            situacao : enumerador.converter(campDividas.situacaoDivida).valor,
            exercicio : campDividas.ano,
            numeroBaixa : numeroBaixa ?: 0,
            valorOriginal : campDividas.valorTributoInscrito,
            dtVencimento : Datas.formatar(campDividas.dataVencimento, 'dd-MM-yyyy'),
            valorTotal : valorDivContri
          ];
        }
      } else {
        ObjGeral << [
          idContribuinte : campDividas.contribuinte.id,
          codigoContribuinte : campDividas.contribuinte.codigo,
          inscricaoImo : "",
          nomeContribuinte : campDividas.contribuinte.nome,
          cpfCnpj : retornoCpfCnpjDiv,
          tipoGeral: "CONTRIBUINTE",
          cdDivida : campDividas.idImovel != 0 ? campDividas.referente.codigo : campDividas.codigo,
          abreviaturaCredito : campDividas.creditoTributario.abreviatura,
          stStatus : enumerador.converter(campDividas.executada).valor != 'SIM' ? "DIVIDA ATIVA" : "AJUIZADA",
          idLancamento: 0,
          idParc : campDividas.id,
          nroParcela: campDividas.parcela,
          unica : "",
          situacao : enumerador.converter(campDividas.situacaoDivida).valor,
          exercicio : campDividas.ano,
          numeroBaixa : numeroBaixa ?: 0,
          valorOriginal : campDividas.valorTributoInscrito,
          dtVencimento : Datas.formatar(campDividas.dataVencimento, 'dd-MM-yyyy'),
          valorTotal : valorDivContri
        ];
      }  
    }
  }
  
  //Busca pelas Parcelas do Parcelamento
  se ((verificaNotificado == "NAO") && (!parametros.LancamentoInicial?.valor) && (!parametros.tipoDivida?.valor) && (retornoNroBaixa['idParcela'].toString() != '0') && (!parametros.apenasDebito?.valor)){
    imprimir "Entrou nas Parcelas"
    imprimir "Criterio Parcelas: " + criterioParcelas
    parcelas = FonteParcelas.busca(criterio:criterioParcelas)
    parcelas.each { campParcelas ->
      
      //Busca pelos dados do Contribuinte
      busqContribParc = buscacontribuinte.funcaoBuscaContribuintes(campParcelas.parcelamento.contribuinte.id);
      
      //Cria uma lista de situações pagas para verificar se está pago ou não
      ListaSituacao = ["PAGA":1,"PAGA_ENGLOBADA":1,"PAGA_PARCELAMENTO":1]
      
      //Busca acrescimo na Parcela
      if (campParcelas.dtVencimento <= dataBase && enumerador.converter(campParcelas.situacao).valor == 'ABERTO'){
        dataVencimento = Datas.formatar(campParcelas.dtVencimento, 'yyyy-MM-dd');
        acresParc = utilitarios.funcaoAcrescimo(campParcelas.parcelamento.id, ParamAcresAte);
        valorParcContri = acresParc[dataVencimento];
      } else if (ListaSituacao[enumerador.converter(campParcelas.situacao).valor] == 1){
        valorParcContri = campParcelas.vlPagoTributo + campParcelas.vlPagoCorrecao + campParcelas.vlPagoJuro + campParcelas.vlPagoMulta
      } else {
        valorParcContri = campParcelas.vlParcela - campParcelas.vlDesconto + campParcelas.vlTotalTaxa + campParcelas.vlJuroFinanciamento + campParcelas.vlCorrecaoPrefixada
      }
      
      //Zerar numeroBaixa
      numeroBaixa = 0;
      
      //Zerar Abreviaturas
      abreviaturaDebito = "";
      abreviaturaDivida = "";
      
      //Busca nº da Baixa na fonte de Guias
      criterioParcBaixa = "idParcela = " + campParcelas.id;
      baixasParc = FonteGuias.busca(criterio:criterioParcBaixa, campos: "idParcela, numeroBaixa")
      baixasParc.each { baixaParc ->
        numeroBaixa = baixaParc.numeroBaixa;
      }
      
      //Verifica na fonte de composições a abreviatura da Parcela
      criterioComposicao = "parcelamento.id = " + campParcelas.parcelamento.id;
      composicao = FonteComposicoes.busca(criterio:criterioComposicao)
      composicao.each { campComposicoes ->
        abreviaturaDebito = campComposicoes.debito.abreviaturaCredito;
        abreviaturaDivida = campComposicoes.divida.creditoTributario.abreviatura;
      }
      
      //Formata CPF/CNPJ
      retornoCpfCnpjParce = utilitarios.formatacaoCpfCnpj(busqContribParc['cpfCnpj'])
      
      ObjGeral << [
        idContribuinte : busqContribParc['idContribuinte'],
        codigoContribuinte : busqContribParc['codigoContribuinte'],
        inscricaoImo : "",
        nomeContribuinte : busqContribParc['nomeContribuinte'],
        cpfCnpj : retornoCpfCnpjParce,
        tipoGeral: "CONTRIBUINTE",
        cdDivida : campParcelas.parcelamento.nroParcelamento,
        abreviaturaCredito : abreviaturaDebito ?: abreviaturaDivida,
        stStatus : "PARCELADA",
        idLancamento: 0,
        idParc : campParcelas.id,
        nroParcela : campParcelas.nroParcela,
        unica : "",
        situacao : enumerador.converter(campParcelas.situacao).valor,
        exercicio : Datas.formatar(campParcelas.parcelamento.dhParcelamento, 'yyyy'),
        numeroBaixa : numeroBaixa ?: 0,
        valorOriginal : campParcelas.vlParcela,
        dtVencimento : Datas.formatar(campParcelas.dtVencimento, 'dd-MM-yyyy'),
        valorTotal : valorParcContri
      ];
    }
  }
  
  ObjGeral.sort{a,b -> a.nomeContribuinte <=> b.nomeContribuinte ?: a.idLancamento <=> b.idLancamento ?: a.nroParcela <=> b.nroParcela}
  ObjDados = [
    geral : ObjGeral
  ];
  
  se (ObjGeral.size() > 0){
    fonte.inserirLinha(ObjDados);
  }
}

//============================================================//
//			  COMEÇO DO RELATÓRIO - ECONOMICOS  			  //
//============================================================//
se (parametros.tipo?.valor == 'ECONOMICOS'){
  
  imprimir "Entrou no economicos"
  imprimir "Entrou nos Débitos"
  //Busca pelos Debitos
  se ((verificaNotificado == "NAO" || verificaNotificado == "DEBITOS") && (!parametros.tipoDivida?.valor) && ((retornoNroBaixaE['idDebito'].toString()?:'1') != '0')){
    debitosE = FonteDebitos.busca(criterio:criterioDebitoE)
    debitosE.each { campDebitosE -> 
      
      //Busca pelos dados do Economico
      busqEco = buscacontribuinte.funcaoBuscaEconomicos(campDebitosE.idEconomico);
      
      //Cria uma lista de situações pagas para verificar se está pago ou não
      ListaSituacao = ["PAGA":1,"PAGA_ENGLOBADA":1]
      
      //Busca acrescimo nos Débitos
      if (campDebitosE.dtVencimento <= dataBase && enumerador.converter(campDebitosE.situacao).valor == 'ABERTO'){
        valorDebEco = utilitarios.funcaoAcrescimosDebitos(campDebitosE.id, ParamAcresAte);
      } else if (ListaSituacao[enumerador.converter(campDebitosE.situacao).valor] == 1){
        valorDebEco = (campDebitosE.vlPagoCorrecao ?: 0) + (campDebitosE.vlPagoJuro ?: 0) + (campDebitosE.vlPagoMulta ?: 0) + (campDebitosE.vlPagoTributo ?: 0)
      } else {
        valorDebEco = campDebitosE.vlLancado - campDebitosE.vlDesconto - campDebitosE.vlBeneficio;
      }
      
      //Verifica se utilizou o parametro de dtLancamento e se o débito esta inscrito em divida
      if (parametros.LancamentoInicial?.valor && enumerador.converter(campDebitosE.situacao).valor == 'INSCRITA' && parametros.situacao?.valor == 'LANCADAS'){
        buscaDivdoDeb = Dados.tributos.v2.dividas.busca(campos:"id",criterio:"idDebito = " + campDebitosE.id,primeiro:true)
        valorDebEco = utilitarios.funcaoAcrescimosDividas(buscaDivdoDeb.id, ParamAcresAte);
      }
      
      //Busca pela Inscrição Imobiliaria se for Imóvel
      busqImovel = buscacontribuinte.funcaoBuscaImoveis(campDebitosE.idEconomico)
      
      //Zerar numeroBaixa
      numeroBaixa = 0;
      
      //Busca nº da Baixa na fonte de Guias
      criterioDebBaixaE = "idDebito = " + campDebitosE.id;
      baixasDebE = FonteGuias.busca(criterio:criterioDebBaixaE, campos: "idDebito, numeroBaixa")
      baixasDebE.each { baixaDebE ->
        numeroBaixa = baixaDebE.numeroBaixa;
      }
      
      se (numeroBaixa == 0 || numeroBaixa == null){
        criterioDebBaixaE = "debito.id = " + campDebitosE.id;
        baixasDebE = FonteBaixa.busca(criterio:criterioDebBaixaE)
        baixasDebE.each { baixaDebE ->
          numeroBaixa = baixaDebE.id;
        }
      }
      
      //Formata CPF/CNPJ
      retornoCpfCnpjE = utilitarios.formatacaoCpfCnpj(busqEco['cpfCnpj'])
      
      //Verifica se o parametro 'Notificado' foi preenchido. Se sim, ele verifica se o débito tem notificação
      if (verificaNotificado == "DEBITOS"){
        dadosNotificado = FonteNotificacaoDebito.busca(ordenacao:"dtEmissao desc",parametros:["idsDebitos":campDebitosE.id],primeiro:true)
        if (dadosNotificado.size() == 0){
          ObjGeral << [
            idContribuinte : busqEco['idEconomico'],
            codigoContribuinte : busqEco['codigoEconomico'],
            inscricaoImo : busqImovel['inscricaoImo'] != null ? busqImovel['inscricaoImo'] : "",
            nomeContribuinte : busqEco['nomeEconomico'],
            cpfCnpj : busqEco['cpfCnpj'] != null ? retornoCpfCnpjE : "",
            tipoGeral: "ECONOMICOS",
            cdDivida : campDebitosE.idCredito,
            abreviaturaCredito : campDebitosE.abreviaturaCredito,
            stStatus : "DIV. DO ANO",
            idLancamento : campDebitosE.idLancamento,
            idParc : campDebitosE.id,
            nroParcela : campDebitosE.nroParcela,
            unica : enumerador.converter(campDebitosE.unica).valor,
            situacao : enumerador.converter(campDebitosE.situacao).valor,
            exercicio : campDebitosE.ano,
            numeroBaixa : numeroBaixa ?: 0,
            valorOriginal : campDebitosE.vlLancado,
            dtVencimento : Datas.formatar(campDebitosE.dtVencimento, 'dd-MM-yyyy'),
            valorTotal : valorDebEco
          ];
        }
      } else {
        ObjGeral << [
          idContribuinte : busqEco['idEconomico'],
          codigoContribuinte : busqEco['codigoEconomico'],
          inscricaoImo : busqImovel['inscricaoImo'] != null ? busqImovel['inscricaoImo'] : "",
          nomeContribuinte : busqEco['nomeEconomico'],
          cpfCnpj : busqEco['cpfCnpj'] != null ? retornoCpfCnpjE : "",
          tipoGeral: "ECONOMICOS",
          cdDivida : campDebitosE.idCredito,
          abreviaturaCredito : campDebitosE.abreviaturaCredito,
          stStatus : "DIV. DO ANO",
          idLancamento : campDebitosE.idLancamento,
          idParc : campDebitosE.id,
          nroParcela : campDebitosE.nroParcela,
          unica : enumerador.converter(campDebitosE.unica).valor,
          situacao : enumerador.converter(campDebitosE.situacao).valor,
          exercicio : campDebitosE.ano,
          numeroBaixa : numeroBaixa ?: 0,
          valorOriginal : campDebitosE.vlLancado,
          dtVencimento : Datas.formatar(campDebitosE.dtVencimento, 'dd-MM-yyyy'),
          valorTotal : valorDebEco
        ];
      }
    }
  }
    
  //Busca pelas Dividas
  se ((verificaNotificado == "NAO" || verificaNotificado == "DIVIDAS") && (!parametros.LancamentoInicial?.valor) && ((retornoNroBaixaE['idDebito'].toString()?:'1') != '0') && (!parametros.apenasDebito?.valor)){
    dividasE = FonteDividas.busca(criterio:criterioDividaE)
    dividasE.each { campDividasE ->
      
      //Busca pelos dados do Economico
      busqEcoDiv = buscacontribuinte.funcaoBuscaEconomicos(campDividasE.idEconomico);
      
      //Busca pela Inscrição Imobiliaria se for Imóvel
      busqDivImovel = buscacontribuinte.funcaoBuscaImoveis(campDividasE.idEconomico)
      
      //Cria uma lista de situações pagas para verificar se está pago ou não
      ListaSituacao = ["PAGA":1,"PAGA_ENGLOBADA":1]
      
      //Busca acrescimo nas Dívidas
      if (campDividasE.dataVencimento <= dataBase && enumerador.converter(campDividasE.situacaoDivida).valor == 'ABERTO'){
        valorDivEco = utilitarios.funcaoAcrescimosDividas(campDividasE.id, ParamAcresAte);
      } else if (ListaSituacao[enumerador.converter(campDividasE.situacaoDivida).valor] == 1){
        valorDivEco = utilitarios.funcaoPagamentosDividas(campDividasE.id)
      } else {
        valorDivEco = campDividasE.valorTributoInscrito - campDividasE.valorAnistiaConcedio - campDividasE.valorRemissao
      }
      
      //Zerar numeroBaixa
      numeroBaixa = 0;
      
      //Busca nº da Baixa na fonte de Guias
      criterioDivBaixaE = "idDivida = " + campDividasE.id;
      baixasDivE = FonteGuias.busca(criterio:criterioDivBaixaE, campos: "idDivida, numeroBaixa")
      baixasDivE.each { baixaDivE ->
        numeroBaixa = baixaDivE.numeroBaixa;
      }
      
      //Cria uma lista de situações pagas para verificar se está pago ou não
      ListaSituacao = ["PAGA":1,"PAGA_ENGLOBADA":1]
      
      //Formata CPF/CNPJ
      retornoCpfCnpjEDiv = utilitarios.formatacaoCpfCnpj(busqEcoDiv['cpfCnpj'])
      
      //Verifica se o parametro 'Notificado' foi preenchido. Se sim, ele verifica se o débito tem notificação
      if (verificaNotificado == "DIVIDAS"){
        dadosNotificado = FonteNotificacaoDivida.busca(ordenacao:"dtEmissao desc",parametros:["idsDividas":campDividasE.id],primeiro:true)
        if (dadosNotificado.size() == 0){
          ObjGeral << [
            idContribuinte : busqEcoDiv['idEconomico'],
            codigoContribuinte : busqEcoDiv['codigoEconomico'],
            inscricaoImo : busqDivImovel['inscricaoImo'] != null ? busqDivImovel['inscricaoImo'] : "",
            nomeContribuinte : busqEcoDiv['nomeEconomico'],
            cpfCnpj : busqEcoDiv['cpfCnpj'] != null ? retornoCpfCnpjEDiv : "",
            tipoGeral: "ECONOMICOS",
            cdDivida : campDividasE.codigo,
            abreviaturaCredito : campDividasE.creditoTributario.abreviatura,
            stStatus : enumerador.converter(campDividasE.executada).valor != 'SIM' ? "DIVIDA ATIVA" : "AJUIZADA",
            idLancamento: 0,
            idParc : campDividasE.id,
            nroParcela: campDividasE.parcela,
            unica : "",
            situacao : enumerador.converter(campDividasE.situacaoDivida).valor,
            exercicio : campDividasE.ano,
            numeroBaixa : numeroBaixa ?: 0,
            valorOriginal : campDividasE.valorTributoInscrito,
            dtVencimento : Datas.formatar(campDividasE.dataVencimento, 'dd-MM-yyyy'),
            valorTotal : valorDivEco
          ];
        }
      } else {
        ObjGeral << [
          idContribuinte : busqEcoDiv['idEconomico'],
          codigoContribuinte : busqEcoDiv['codigoEconomico'],
          inscricaoImo : busqDivImovel['inscricaoImo'] != null ? busqDivImovel['inscricaoImo'] : "",
          nomeContribuinte : busqEcoDiv['nomeEconomico'],
          cpfCnpj : busqEcoDiv['cpfCnpj'] != null ? retornoCpfCnpjEDiv : "",
          tipoGeral: "ECONOMICOS",
          cdDivida : campDividasE.codigo,
          abreviaturaCredito : campDividasE.creditoTributario.abreviatura,
          stStatus : enumerador.converter(campDividasE.executada).valor != 'SIM' ? "DIVIDA ATIVA" : "AJUIZADA",
          idLancamento: 0,
          idParc : campDividasE.id,
          nroParcela: campDividasE.parcela,
          unica : "",
          situacao : enumerador.converter(campDividasE.situacaoDivida).valor,
          exercicio : campDividasE.ano,
          numeroBaixa : numeroBaixa ?: 0,
          valorOriginal : campDividasE.valorTributoInscrito,
          dtVencimento : Datas.formatar(campDividasE.dataVencimento, 'dd-MM-yyyy'),
          valorTotal : valorDivEco
        ];
      }
    }
  }
    
  //Busca pelas Parcelas do Parcelamento
  //CountLote verifica se passou algum parametro em lote, se sim, o contador não fica zerado e passa direto pela estrutura de parcelas
  se ((verificaNotificado == "NAO") && (!parametros.LancamentoInicial?.valor) && (!parametros.tipoDivida?.valor) && ((retornoNroBaixaE['idDebito'].toString()?:'1') != '0') && (!parametros.apenasDebito?.valor)){
    se (countLote == 0){
      imprimir "Criterio Parcelas: " + criterioParcelasE
      parcelasE = FonteParcelas.busca(criterio:criterioParcelasE)
      parcelasE.each { campParcelasE ->
        
        //Busca pelos dados do Contribuinte
        busqEcoParc = buscacontribuinte.funcaoBuscaContribuinteEconomicos(campParcelasE.parcelamento.contribuinte.id);
        
        //Busca pela Inscrição Imobiliaria se for Imóvel
        busqPacImovel = buscacontribuinte.funcaoBuscaImoveis(campParcelasE.parcelamento.contribuinte.id)
        
        //Cria uma lista de situações pagas para verificar se está pago ou não
        ListaSituacao = ["PAGA":1,"PAGA_ENGLOBADA":1]
        
        //Busca acrescimo na Parcela
        if (campParcelasE.dtVencimento <= dataBase && enumerador.converter(campParcelasE.situacao).valor == 'ABERTO'){
          dataVencimento = Datas.formatar(campParcelasE.dtVencimento, 'yyyy-MM-dd');
          acresParc = utilitarios.funcaoAcrescimo(campParcelasE.parcelamento.id, ParamAcresAte);
          valorParcEco = acresParc[dataVencimento];
        } else if (ListaSituacao[enumerador.converter(campParcelasE.situacao).valor] == 1){
          valorParcEco = campParcelasE.vlPagoTributo + campParcelasE.vlPagoCorrecao + campParcelasE.vlPagoJuro + campParcelasE.vlPagoMulta
        } else {
          valorParcEco = campParcelasE.vlParcela - campParcelasE.vlDesconto + campParcelasE.vlTotalTaxa + campParcelasE.vlJuroFinanciamento + campParcelasE.vlCorrecaoPrefixada
        }
        
        //Zerar numeroBaixa
        numeroBaixa = 0;
        
        //Zerar Abreviaturas
        abreviaturaDebitoE = "";
        abreviaturaDividaE = "";
        
        //Busca nº da Baixa na fonte de Guias
        criterioParcBaixaE = "idParcela = " + campParcelasE.id;
        baixasParcE = FonteGuias.busca(criterio:criterioParcBaixaE, campos: "idParcela, numeroBaixa")
        baixasParcE.each { baixaParcE ->
          numeroBaixa = baixaParcE.numeroBaixa;
        }
        
        //Verifica na fonte de composições a abreviatura da Parcela
        criterioComposicaoE = "parcelamento.id = " + campParcelasE.parcelamento.id;
        composicaoE = FonteComposicoes.busca(criterio:criterioComposicaoE)
        composicaoE.each { campComposicoesE ->
          abreviaturaDebitoE = campComposicoesE.debito.abreviaturaCredito;
          abreviaturaDividaE = campComposicoesE.divida.creditoTributario.abreviatura;
        }
        
        //Formata CPF/CNPJ
        retornoCpfCnpjEParce = utilitarios.formatacaoCpfCnpj(busqEcoParc['cpfCnpj'])
        
        ObjGeral << [
          idContribuinte : busqEcoParc['idEconomico'],
          codigoContribuinte : busqEcoParc['codigoEconomico'],
          inscricaoImo : busqPacImovel['inscricaoImo'] != null ? busqPacImovel['inscricaoImo'] : "",
          nomeContribuinte : busqEcoParc['nomeEconomico'],
          cpfCnpj : busqEcoParc['cpfCnpj'] != null ? retornoCpfCnpjEParce : "",
          tipoGeral: "ECONOMICOS",
          cdDivida : campParcelasE.parcelamento.nroParcelamento,
          abreviaturaCredito : abreviaturaDebitoE ?: abreviaturaDividaE,
          stStatus : "PARCELADA",
          idLancamento: 0,
          idParc : campParcelasE.id,
          nroParcela : campParcelasE.nroParcela,
          unica : "",
          situacao : enumerador.converter(campParcelasE.situacao).valor,
          exercicio : Datas.formatar(campParcelasE.parcelamento.dhParcelamento, 'yyyy'),
          numeroBaixa : numeroBaixa ?: 0,
          valorOriginal : campParcelasE.vlParcela,
          dtVencimento : Datas.formatar(campParcelasE.dtVencimento, 'dd-MM-yyyy'),
          valorTotal : valorParcEco
        ];
      }
    }
  }
  
  ObjGeral.sort{a,b -> a.nomeContribuinte <=> b.nomeContribuinte ?: a.stStatus <=> b.stStatus ?: a.exercicio <=> b.exercicico ?: a.cdDivida <=> b.cdDivida ?: a.nroParcela <=> b.nroParcela}
  ObjDados = [
    geral : ObjGeral
  ];
  
  se (ObjGeral.size() > 0){
    fonte.inserirLinha(ObjDados);
  }
}

//============================================================//
//			  COMEÇO DO RELATÓRIO - IMÓVEL					  //
//============================================================//
se (parametros.tipo?.valor == 'IMOVEIS'){
  
  imprimir "Entrou nos imóveis"
  //Busca pelos Debitos
  se ((verificaNotificado == "NAO" || verificaNotificado == "DEBITOS") && (!parametros.tipoDivida?.valor) && ((retornoNroBaixaI['idDebito'].toString()?:'1') != '0')){
    se(criterioDebitoI != null){
      imprimir "Entrou nos Débitos"
      imprimir "criterioDebitoI: " + criterioDebitoI
      debitosI = FonteDebitos.busca(criterio:criterioDebitoI)
      debitosI.each { campDebitosI -> 
        
        //Busca pelos dados do Imovel
        busqImoDeb = buscacontribuinte.funcaoBuscaImoveis(campDebitosI.idImovel);
        if (!busqImoDeb){
          buscaContribI = Dados.tributos.v2.contribuintes.busca(campos:"nome",criterio:"id = " + campDebitosI.idContribuinte, primeiro:true)
        }
        
        //Cria uma lista de situações pagas para verificar se está pago ou não
        ListaSituacao = ["PAGA":1,"PAGA_ENGLOBADA":1]
        
        //Busca acrescimo nos Débitos
        if (campDebitosI.dtVencimento <= dataBase && enumerador.converter(campDebitosI.situacao).valor == 'ABERTO'){
          valorDebImo = utilitarios.funcaoAcrescimosDebitos(campDebitosI.id, ParamAcresAte);
        } else if (ListaSituacao[enumerador.converter(campDebitosI.situacao).valor] == 1){
          valorDebImo = (campDebitosI.vlPagoCorrecao ?: 0) + (campDebitosI.vlPagoJuro ?: 0) + (campDebitosI.vlPagoMulta ?: 0) + (campDebitosI.vlPagoTributo ?: 0)
        } else {
          valorDebImo = campDebitosI.vlLancado - campDebitosI.vlDesconto - campDebitosI.vlBeneficio;
        }
        
        //Verifica se utilizou o parametro de dtLancamento e se o débito esta inscrito em divida
        if (parametros.LancamentoInicial?.valor && enumerador.converter(campDebitosI.situacao).valor == 'INSCRITA' && parametros.situacao?.valor == 'LANCADAS'){
          buscaDivdoDeb = Dados.tributos.v2.dividas.busca(campos:"id",criterio:"idDebito = " + campDebitosI.id,primeiro:true)
          valorDebImo = utilitarios.funcaoAcrescimosDividas(buscaDivdoDeb.id, ParamAcresAte);
        }
        
        //Zerar numeroBaixa
        numeroBaixa = 0;
        
        //Busca nº da Baixa na fonte de Guias
        criterioDebBaixaI = "idDebito = " + campDebitosI.id;
        baixasDebI = FonteGuias.busca(criterio:criterioDebBaixaI, campos: "idDebito, numeroBaixa")
        baixasDebI.each { baixaDebI ->
          numeroBaixa = baixaDebI.numeroBaixa;
        }
        
        se (numeroBaixa == 0 || numeroBaixa == null){
          criterioDebBaixaI = "debito.id = " + campDebitosI.id;
          baixasDebI = FonteBaixa.busca(criterio:criterioDebBaixaI)
          baixasDebI.each { baixaDebI ->
            numeroBaixa = baixaDebI.id;
          }
        }
        
        //Verifica se o parametro 'Notificado' foi preenchido. Se sim, ele verifica se o débito tem notificação
        if (verificaNotificado == "DEBITOS"){
          dadosNotificado = FonteNotificacaoDebito.busca(ordenacao:"dtEmissao desc",parametros:["idsDebitos":campDebitosI.id],primeiro:true)
          if (dadosNotificado.size() == 0){
            ObjGeral << [
              idContribuinte : busqImoDeb["idImovel"] ?: campDebitosI.idContribuinte,
              codigoContribuinte : busqImoDeb["codigoImovel"] ?: campDebitosI.referente.codigo,
              inscricaoImo : busqImoDeb["inscricaoImo"] ?: "",
              nomeContribuinte : busqImoDeb["nomeResponsavel"] ?: buscaContribI.nome,
              cpfCnpj : null,
              tipoGeral: "IMOVEIS",
              cdDivida : campDebitosI.idCredito,
              abreviaturaCredito : campDebitosI.abreviaturaCredito,
              stStatus : "DIV. DO ANO",
              idLancamento: campDebitosI.idLancamento,
              idParc : campDebitosI.id,
              nroParcela : campDebitosI.nroParcela,
              unica : enumerador.converter(campDebitosI.unica).valor,
              situacao : enumerador.converter(campDebitosI.situacao).valor,
              exercicio : campDebitosI.ano,
              numeroBaixa : numeroBaixa ?: 0,
              valorOriginal : campDebitosI.vlLancado,
              dtVencimento : Datas.formatar(campDebitosI.dtVencimento, 'dd/MM/yyyy'),
              valorTotal : valorDebImo
            ];
          }
        } else {
          ObjGeral << [
            idContribuinte : busqImoDeb["idImovel"] ?: campDebitosI.idContribuinte,
            codigoContribuinte : busqImoDeb["codigoImovel"] ?: campDebitosI.referente.codigo,
            inscricaoImo : busqImoDeb["inscricaoImo"] ?: "",
            nomeContribuinte : busqImoDeb["nomeResponsavel"] ?: buscaContribI.nome,
            cpfCnpj : null,
            tipoGeral: "IMOVEIS",
            cdDivida : campDebitosI.idCredito,
            abreviaturaCredito : campDebitosI.abreviaturaCredito,
            stStatus : "DIV. DO ANO",
            idLancamento: campDebitosI.idLancamento,
            idParc : campDebitosI.id,
            nroParcela : campDebitosI.nroParcela,
            unica : enumerador.converter(campDebitosI.unica).valor,
            situacao : enumerador.converter(campDebitosI.situacao).valor,
            exercicio : campDebitosI.ano,
            numeroBaixa : numeroBaixa ?: 0,
            valorOriginal : campDebitosI.vlLancado,
            dtVencimento : Datas.formatar(campDebitosI.dtVencimento, 'dd/MM/yyyy'),
            valorTotal : valorDebImo
          ];
        }
      }
    }
  }
  
  //Busca pelas Dividas
  se ((verificaNotificado == "NAO" || verificaNotificado == "DIVIDAS") && (!parametros.LancamentoInicial?.valor) && ((retornoNroBaixaI['idDebito'].toString()?:'1') != '0') && (!parametros.apenasDebito?.valor)){
    se(criterioDividaI != null){
      imprimir "Entrou nas Dívidas"
      dividasI = FonteDividas.busca(criterio:criterioDividaI)
      dividasI.each { campDividasI ->
        
        //Busca pelos dados do Imovel
        busqImoDiv = buscacontribuinte.funcaoBuscaImoveis(campDividasI.idImovel);
        
        //Cria uma lista de situações pagas para verificar se está pago ou não
        ListaSituacao = ["PAGA":1,"PAGA_ENGLOBADA":1]
        
        //Busca acrescimo nas Dívidas
        if (campDividasI.dataVencimento <= dataBase && enumerador.converter(campDividasI.situacaoDivida).valor == 'ABERTO'){
          valorDivImo = utilitarios.funcaoAcrescimosDividas(campDividasI.id, ParamAcresAte);
        } else if (ListaSituacao[enumerador.converter(campDividasI.situacaoDivida).valor] == 1){
          valorDivImo = utilitarios.funcaoPagamentosDividas(campDividasI.id)
        } else {
          valorDivImo = campDividasI.valorTributoInscrito - campDividasI.valorAnistiaConcedido - campDividasI.valorRemissao
        }
        
        //Zerar numeroBaixa
        numeroBaixa = 0;
        
        //Busca nº da Baixa na fonte de Guias
        criterioDivBaixaI = "idDivida = " + campDividasI.id;
        baixasDivI = FonteGuias.busca(criterio:criterioDivBaixaI, campos: "idDivida, numeroBaixa")
        baixasDivI.each { baixaDivI ->
          numeroBaixa = baixaDivI.numeroBaixa;
        }
        
        //Verifica se o parametro 'Notificado' foi preenchido. Se sim, ele verifica se o débito tem notificação
        if (verificaNotificado == "DIVIDAS"){
          dadosNotificado = FonteNotificacaoDivida.busca(ordenacao:"dtEmissao desc",parametros:["idsDividas":campDividas.id],primeiro:true)
          if (dadosNotificado.size() == 0){
            ObjGeral << [
              idContribuinte : busqImoDiv["idImovel"] ?: campDividasI.contribuinte.id,
              codigoContribuinte : busqImoDiv["codigoImovel"] ?: campDividasI.contribuinte.codigo,
              inscricaoImo : busqImoDiv["inscricaoImo"] ?: campDividasI.contribuinte.cpfCnpj,
              nomeContribuinte : busqImoDiv["nomeResponsavel"] ?: campDividasI.contribuinte.nome,
              cpfCnpj : null,
              tipoGeral: "IMOVEIS",
              cdDivida : campDividasI.codigo,
              abreviaturaCredito : campDividasI.creditoTributario.abreviatura,
              stStatus : enumerador.converter(campDividasI.executada).valor != 'SIM' ? "DIVIDA ATIVA" : "AJUIZADA",
              idLancamento: 0,
              idParc : campDividasI.id,
              nroParcela: campDividasI.parcela,
              unica : "",
              situacao : enumerador.converter(campDividasI.situacaoDivida).valor,
              exercicio : campDividasI.ano,
              numeroBaixa : numeroBaixa ?: 0,
              valorOriginal : campDividasI.valorTributoInscrito,
              dtVencimento : Datas.formatar(campDividasI.dataVencimento, 'dd/MM/yyyy'),
              valorTotal : valorDivImo
            ];    
          }
        } else {
          ObjGeral << [
            idContribuinte : busqImoDiv["idImovel"] ?: campDividasI.contribuinte.id,
            codigoContribuinte : busqImoDiv["codigoImovel"] ?: campDividasI.contribuinte.codigo,
            inscricaoImo : busqImoDiv["inscricaoImo"] ?: campDividasI.contribuinte.cpfCnpj,
            nomeContribuinte : busqImoDiv["nomeResponsavel"] ?: campDividasI.contribuinte.nome,
            cpfCnpj : null,
            tipoGeral: "IMOVEIS",
            cdDivida : campDividasI.codigo,
            abreviaturaCredito : campDividasI.creditoTributario.abreviatura,
            stStatus : enumerador.converter(campDividasI.executada).valor != 'SIM' ? "DIVIDA ATIVA" : "AJUIZADA",
            idLancamento: 0,
            idParc : campDividasI.id,
            nroParcela: campDividasI.parcela,
            unica : "",
            situacao : enumerador.converter(campDividasI.situacaoDivida).valor,
            exercicio : campDividasI.ano,
            numeroBaixa : numeroBaixa ?: 0,
            valorOriginal : campDividasI.valorTributoInscrito,
            dtVencimento : Datas.formatar(campDividasI.dataVencimento, 'dd/MM/yyyy'),
            valorTotal : valorDivImo
          ];
        }
      }
    }
  }
  
  //Busca pelas Parcelas do Parcelamento
  //CountLote verifica se passou algum parametro em lote, se sim, o contador não fica zerado e passa direto pela estrutura de parcelas
  se ((verificaNotificado == "NAO") && (!parametros.LancamentoInicial?.valor) && (!parametros.tipoDivida?.valor) && ((retornoNroBaixaI['idDebito'].toString()?:'1') != '0') && (!parametros.apenasDebito?.valor)){
    se(countLote == 0){
      imprimir "Entrou nos parcelamentos"
      parcelasI = FonteParcelas.busca(criterio:criterioParcelasI)
      parcelasI.each { campParcelasI ->
        
        //Busca pelos dados do Imovel
        busqImoParc = buscacontribuinte.funcaoBuscaContribuinteImoveis(campParcelasI.parcelamento.contribuinte.id);
        
        //Cria uma lista de situações pagas para verificar se está pago ou não
        ListaSituacao = ["PAGA":1,"PAGA_ENGLOBADA":1]
        
        //Busca acrescimo na Parcela
        if (campParcelasI.dtVencimento <= dataBase && enumerador.converter(campParcelasI.situacao).valor == 'ABERTO'){
          dataVencimento = Datas.formatar(campParcelasI.dtVencimento, 'yyyy-MM-dd');
          acresParc = utilitarios.funcaoAcrescimo(campParcelasI.parcelamento.id, ParamAcresAte);
          valorParcImo = acresParc[dataVencimento];
        } else if (ListaSituacao[enumerador.converter(campParcelasI.situacao).valor] == 1){
          valorParcImo = campParcelasI.vlPagoTributo + campParcelasI.vlPagoCorrecao + campParcelasI.vlPagoJuro + campParcelasI.vlPagoMulta
        } else {
          valorParcImo = campParcelasI.vlParcela - campParcelasI.vlDesconto + campParcelasI.vlTotalTaxa + campParcelasI.vlJuroFinanciamento + campParcelasI.vlCorrecaoPrefixada
        }
        
        //Zerar numeroBaixa
        numeroBaixa = 0;
        
        //Zerar Abreviaturas
        abreviaturaDebitoI = "";
        abreviaturaDividaI = "";
        
        //Busca nº da Baixa na fonte de Guias
        criterioParcBaixaI = "idParcela = " + campParcelasI.id;
        baixasParcI = FonteGuias.busca(criterio:criterioParcBaixaI, campos: "idParcela, numeroBaixa")
        baixasParcI.each { baixaParcI ->
          numeroBaixa = baixaParcI.numeroBaixa;
        }
        
        //Verifica na fonte de composições a abreviatura da Parcela
        //criterioComposicaoI = "parcelamento.id = ${campParcelasI.parcelamento.id} and parcelamento.creditoTributario.id = in ($ParamCodigoDivida)";
        criterioComposicaoI = "parcelamento.id = ${campParcelasI.parcelamento.id}";
        composicaoI = FonteComposicoes.busca(criterio:criterioComposicaoI)
        composicaoI.each { campComposicoesI ->
          abreviaturaDebitoI = campComposicoesI.debito.abreviaturaCredito;
          abreviaturaDividaI = campComposicoesI.divida.creditoTributario.abreviatura;
        }
        
        ObjGeral << [
          idContribuinte : busqImoParc['idImovel'] ?: campParcelasI.parcelamento.contribuinte.id,
          codigoContribuinte : busqImoParc['codigoImovel'] ?: campParcelasI.parcelamento.contribuinte.codigo,
          inscricaoImo : busqImoParc['inscricaoImo'] ?: campParcelasI.parcelamento.contribuinte.cpfCnpj,
          nomeContribuinte : busqImoParc['nomeResponsavel'] ?: campParcelasI.parcelamento.contribuinte.nome,
          cpfCnpj : "",
          tipoGeral: "IMOVEIS",
          cdDivida : campParcelasI.parcelamento.nroParcelamento,
          abreviaturaCredito : abreviaturaDebitoI ?: abreviaturaDividaI,
          stStatus : "PARCELADA",
          idLancamento: 0,
          idParc : campParcelasI.id,
          nroParcela : campParcelasI.nroParcela,
          unica : "",
          situacao : enumerador.converter(campParcelasI.situacao).valor,
          exercicio : Datas.formatar(campParcelasI.parcelamento.dhParcelamento, 'yyyy'),
          numeroBaixa : numeroBaixa ?: 0,
          valorOriginal : campParcelasI.vlParcela,
          dtVencimento : Datas.formatar(campParcelasI.dtVencimento, 'dd/MM/yyyy'),
          valorTotal : valorParcImo
        ];
      }
    }
  }
  
  ObjGeral.sort{a,b -> a.nomeContribuinte <=> b.nomeContribuinte ?: a.idLancamento <=> b.idLancamento ?: a.nroParcela <=> b.nroParcela}
  ObjDados = [
    geral : ObjGeral
  ];
  
  se (ObjGeral.size() > 0){
    fonte.inserirLinha(ObjDados);
  }
}

imprimir ObjDados;
retornar fonte;