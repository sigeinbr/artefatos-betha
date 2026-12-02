//***********************************************************************
// VARIAVEIS
mDados 		= [:];
mConvenios 	= [:];
lConvenios 	= [];
mCadConvenios = [:];
mCreditos	= [:];
mReceitas 	= [:];
mReceita	= [:];
mCadReceitas = [:];
lReceitasUtilizadas = []
mCreditosTributarios = [:];
tipoBaixa 	= '';
fontePagamentos = Dados.tributos.v2.pagamentos.detalhes;
nuTotal = 0;

schemaReceita = Esquema.lista(
    				Esquema.objeto([
                          codigoReduzido : Esquema.caracter
                        , natureza : Esquema.caracter
                        , descricao : Esquema.caracter
                        , valor : Esquema.numero
                      ])
    			);

schemaTotalizadorNatureza = Esquema.lista(
  								Esquema.objeto([
                                  	codigo : Esquema.caracter
                                  	, valor : Esquema.numero
                                  ])
  							);

schemaConvenio = Esquema.lista(
    				Esquema.objeto([
                          nroConvenio : Esquema.caracter
                        , banco: Esquema.caracter
                        , agencia: Esquema.caracter
                        , conta: Esquema.caracter
                        , descricao: Esquema.caracter
                        , receitas : schemaReceita
                      ])
    			);

esquema = [ 
	data: Esquema.data
  , convenio : schemaConvenio
  , totalizadorNatureza	 : schemaTotalizadorNatureza
];

fonte = Dados.dinamico.v2.novo(esquema);
//-----------------------------------------------------------------------

//***********************************************************************
// FUNÇÕES
buscaContasContabeis = { stReceitas ->
  	//imprimir '1 - BUSCANDO AS VINCULAÇÕES DE CONTAS X RECEITAS';
  	mRetorno = [:];
	stTabelaAuxiliar = 'tabelaContaContabilReceita';
//  	codigoTabelaAuxiliar = 8;
  	codigoTabelaAuxiliar = 999999;
  	lCodigos = [];
  	fonteRegistros = Dados.tributos.v2.tabelaAuxiliar.registros;
  	filtroRegistros = "campo1int = 2021";
  	se(stReceitas != '' ){
    	filtroRegistros += " and campo2int in ($stReceitas) ";
  	}
    dadosRegistros = fonteRegistros.busca(campos: "id, idTabelaAuxiliar, codigoTabelaAuxiliar, campo1, campo2, campo3, campo4, campo5, campo6, campo7, campo8, campo9",
                                          parametros:["codigoTabelaAuxiliar": codigoTabelaAuxiliar],
                                          criterio: filtroRegistros);
    dadosRegistros.each { itemContaContabil ->
      lCodigos << itemContaContabil.campo2;
     
      se(!(itemContaContabil.campo6) || (itemContaContabil.campo6 == '') || (itemContaContabil.campo6 == null)){
      	conta = '0'; 
      }senao{
       	conta = itemContaContabil.campo6;
      }
      mRetorno[itemContaContabil.campo2+'_PrincipalCorrecao'] = conta;
      
      se(!(itemContaContabil.campo7) || (itemContaContabil.campo7 == '') || (itemContaContabil.campo7 == null)){
      	conta = '0'; 
      }senao{
       	conta = itemContaContabil.campo7;
      }
      mRetorno[itemContaContabil.campo2+'_PrincipalJurosMulta'] = conta;
      
      se(!(itemContaContabil?.campo8) || (itemContaContabil?.campo8 == '') || (itemContaContabil.campo8 == null)){
      	conta = '0'; 
      }senao{
       	conta = itemContaContabil?.campo8?:'0';
      }
      mRetorno[itemContaContabil.campo2+'_DividaCorrecao'] = conta;
      
      se(!(itemContaContabil.campo9) || (itemContaContabil.campo9 == '') || (itemContaContabil.campo9 == null)){
      	conta = '0'; 
      }senao{
       	conta = itemContaContabil.campo9;
      }
      mRetorno[itemContaContabil.campo2+'_DividaJurosMulta'] = conta;
    }
  	//imprimir '1 - OK';
  	retornar mRetorno;
}


buscaConvenios = {stConvenios ->
  mRetorno = [:];
  //imprimir '2 - BUSCANDO CONVÊNIOS';
  fonteConvenios = Dados.tributos.v2.convenios;
  filtroConvenios = " id in ($stConvenios) "
  imprimir "Filtro (Convenio): ${filtroConvenios}";
  dadosConvenios = fonteConvenios.busca(campos: "id, nroConvenio, contaBancaria, agenciaBancaria.nroAgencia, agenciaBancaria.banco.numero, descricao",
                                        criterio: filtroConvenios);
  dadosConvenios.each{ itemConvenio ->
  	mRetorno[itemConvenio.id] = [
    	numero 	: itemConvenio.nroConvenio,
    	conta	: itemConvenio.contaBancaria,
    	agencia	: itemConvenio.agenciaBancaria.nroAgencia,
    	banco	: itemConvenio.agenciaBancaria.banco.numero,
      	descricao : itemConvenio.descricao
    ]  
  }
  //imprimir '2 - OK';
  retornar mRetorno;
}

getTotaisNatureza = { lConvenios ->
  lNaturezas = [];
  mNaturezas = [:];
  lConvenios.each{ mConvenio ->
    lReceitas = mConvenio.receitas;
    lReceitas.each{ mReceita ->
      if(!mNaturezas[mReceita.natureza]){
        mNaturezas[mReceita.natureza] = 0;
      }
      mNaturezas[mReceita.natureza] += mReceita.valor;
    }
  }
  
  mNaturezas.each{ stNatureza, nuValor ->
   	mNatureza = [:];
    mNatureza = [codigo : stNatureza, valor : nuValor];
    lNaturezas << mNatureza;
  }
  
  return lNaturezas;
}
//-----------------------------------------------------------------------

//***********************************************************************
// CRITÉRIOS
criterio = " pagamento.id is not null and dataHoraEstorno is null"; // PADRÃO APRESENTARÁ APENAS OS DÉBITOS

se (parametros.tipoBaixa?.selecionados?.valor.size() > 0) {
  se (criterio!='') {
    criterio += ' and ';
  }
  tipoBaixa = ("" + parametros.tipoBaixa?.selecionados?.valor).expressao(~/[\[\]]/).substituirPor("").substituir(",","','").substituir(' ','');
  //tipoBaixa = parametros.tipoBaixa?.selecionados.toString().substituir('[','').substituir(']','').substituir(",","','").substituir(' ','');
  criterio +=  "tipoBaixa in ('$tipoBaixa')";
}

se (parametros.dataCreditoInicial?.valor) {
  	se (criterio!='') {
	    criterio += ' and ';
  	}
  	criterio += "dataCreditoString >= '" + Datas.formatar(parametros.dataCreditoInicial.valor, "yyyy-MM-dd") + "'";
}

se (parametros.dataCreditoFinal?.valor) {
  	se (criterio!='') {
	    criterio += ' and ';
  	}
	criterio +=  "dataCreditoString <= '" + Datas.formatar(parametros.dataCreditoFinal.valor, "yyyy-MM-dd") + "'"
}

se (parametros.convenio?.selecionados) {
  	stSubGrupo = parametros.convenio.selecionados.toString().substituir('[', '').substituir(']','');
  	se(stSubGrupo!=''){
      	se (criterio!='') {
            criterio += ' and ';
        }
    	criterio +=  "pagamento.idConvenio in ($stSubGrupo)";
    }
}
//-----------------------------------------------------------------------
imprimir criterio;
pagamentos = fontePagamentos.busca(criterio: criterio, parametros:["incluirEstornados":true]);
if(pagamentos.size() > 0){
  pagamentos.each { pgto ->

    //dataCredito = Datas.formatar(pgto.pagamento.dataCredito, 'dd/MM/yyyy')
    dataCredito = Datas.formatar(pgto.pagamento.dataCredito, 'yyyy-MM-dd');
    idConvenio = pgto.pagamento.idConvenio;
    idCredito = pgto.creditoTributario.id;
    //--------alteração para evitar id nulo para a receita
    se (pgto.tipoReceitaPagamento.valor == 'JURO_FINANCIAMENTO'){
    	idReceita = 218712;
      	descricaoReceita = 'JURO DE FINANCIAMENTO';
        //auxReceitaAbrev = 'J.FIN';
    }senao{
      	descricaoReceita = pgto.receita.descricao;
    	idReceita = pgto.receita.id;
    }
	//--------alteração para evitar id nulo para a receita
    
    //if(idReceita == 0){ imprimir pgto; suspender()}
    
    if(!mDados[dataCredito]){
       mDados[dataCredito] = [:] 
    }
    if(!mDados[dataCredito][idConvenio]){
      mDados[dataCredito][idConvenio] = [:]
      lConvenios << idConvenio;
    }
    /*if(!mDados[dataCredito][idConvenio]){
      mDados[dataCredito][idConvenio] = [:]
    }*/
    if(!mDados[dataCredito][idConvenio][idReceita]){
      mDados[dataCredito][idConvenio][idReceita] = [principal : 0, divida : 0, jurosMultaP : 0, jurosMultaD : 0]
      mCadReceitas[idReceita] = descricaoReceita;
      lReceitasUtilizadas << idReceita;
    }
    valor = pgto.valorPagoLancado + pgto.valorPagoMultaParcelada + pgto.valorPagoJurosParcelado + pgto.valorPagoCorrecaoParcelada + pgto.valorPagoCorrecao;
    valorJurosMulta = pgto.valorPagoJuros + pgto.valorPagoMulta;
    se(pgto.divida.size() > 0){
       mDados[dataCredito][idConvenio][idReceita]['divida'] 		+= valor;
       mDados[dataCredito][idConvenio][idReceita]['jurosMultaD'] 	+= valorJurosMulta;
    }senao{
      mDados[dataCredito][idConvenio][idReceita]['principal'] 	+= valor;
       mDados[dataCredito][idConvenio][idReceita]['jurosMultaP'] 	+= valorJurosMulta;
    }
    nuTotal += valor+valorJurosMulta;
  }
  lConvenios = lConvenios.unique();
  mCadConvenios = buscaConvenios(lConvenios.join(','));
  
  lReceitasUtilizadas = lReceitasUtilizadas.unique();
  mContaReceita = buscaContasContabeis(lReceitasUtilizadas.join(','));
  
  mDados.each{ sData, mDatas -> //data
    totalData = 0;
	lData = sData.tokenize('-');
    dtData = Datas.data(lData[0].toInteger(), lData[1].toInteger(), lData[2].toInteger());
    lConvenios = [];
    mDatas.each{ idConvenio, mConvenios -> //Convenio
      lReceitas 	= [];
      mConvenios.each{ idReceita, mReceitas -> //Receita
        if(mReceitas.principal > 0){
          mReceita = [codigoReduzido: idReceita, natureza : mContaReceita[idReceita+'_PrincipalCorrecao'], descricao : "${mCadReceitas[idReceita]} - Principal", valor : mReceitas.principal];
          lReceitas << mReceita;
          totalData += mReceitas.principal;
        }
        if(mReceitas.jurosMultaP > 0){
          mReceita = [codigoReduzido: idReceita, natureza : mContaReceita[idReceita+'_PrincipalJurosMulta'], descricao : "${mCadReceitas[idReceita]} - Juros/Multa", valor : mReceitas.jurosMultaP];
          lReceitas << mReceita;
          totalData += mReceitas.jurosMultaP;
        }
        if(mReceitas.divida > 0){
          mReceita = [codigoReduzido: idReceita, natureza : mContaReceita[idReceita+'_DividaCorrecao'], descricao : "${mCadReceitas[idReceita]} - D.A.", valor : mReceitas.divida];
          lReceitas << mReceita;
          totalData += mReceitas.divida;
        }
        if(mReceitas.jurosMultaD > 0){
          mReceita = [codigoReduzido: idReceita, natureza : mContaReceita[idReceita+'_DividaJurosMulta'], descricao : "${mCadReceitas[idReceita]} - Juros/Mulda D.A", valor : mReceitas.jurosMultaD];
          lReceitas << mReceita;
          totalData += mReceitas.jurosMultaD;
        }
      }
      mConvenio = [
        	  nroConvenio 	: mCadConvenios[idConvenio]?.numero?:'0'
            , banco			: mCadConvenios[idConvenio]?.banco?:''
            , agencia		: mCadConvenios[idConvenio]?.agencia?:''
            , conta			: mCadConvenios[idConvenio]?.conta?:''
            , descricao		: mCadConvenios[idConvenio]?.descricao?:''
        	, receitas		: lReceitas
        ];
      lConvenios << mConvenio;
    }
    mLinha = [
      data : dtData
      , convenio : lConvenios
      , totalizadorNatureza : getTotaisNatureza(lConvenios)
    ];
    fonte.inserirLinha(mLinha);   
    imprimir  "${sData} >> ${totalData}";
  }
}

imprimir JSON.escrever(mCadConvenios);
imprimir JSON.escrever(mCadReceitas);
imprimir JSON.escrever(mDados);
imprimir "Total: ${nuTotal}";
retornar fonte;