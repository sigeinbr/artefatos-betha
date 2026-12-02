fonteTributos = Dados.tributos.v2;

enumerador = importar "enumerador";
montarfiltros = importar "montarfiltros";

esquema = [
  	total: Esquema.inteiro,
	ano: Esquema.inteiro,
  	requerimento: Esquema.inteiro,
  	isencao: Esquema.caracter,
  	dataRequerimento: Esquema.data,
  	situacao: enumerador.esquema,
  	dataDeferimento: Esquema.data,
  	processo: Esquema.caracter,
  	referente: Esquema.lista(Esquema.objeto([
    	descricao: Esquema.caracter,
      	lancamento: Esquema.inteiro,
      	anoLancamento: Esquema.inteiro,
      	bairro : Esquema.caracter
    ])),
  	credito: Esquema.caracter,
  	motivo: Esquema.caracter,
  	parecer: Esquema.caracter,
  	requerente: Esquema.objeto([
    	codigo: Esquema.inteiro,
      	nome: Esquema.caracter
    ]),
  	observacao: Esquema.caracter
];

/**********************************FILTROS******************************************/
criterioSituacao = "";
criterioCredito = "";
criterioReferente = "";
criterioAnoReq = "";
criterioAnoLancamento = "";
criterioRequerentes = "";
criterioRequerimentos = "";
criterioDataRequisicao = "";
criterioDataDeferimento = "";
idsCreditosParam = parametros.idsCreditoTributario?.selecionados?.join(',');
se(idsCreditosParam && idsCreditosParam[0]){
	criterioCredito = "creditoTributario.id in (" + idsCreditosParam + ")";  
}

se(parametros.tipoReferente?.selecionado){
  criterioReferente = "referente.tipoCadastro = '" + parametros.tipoReferente?.selecionado?.valor + "'";
  se (parametros.tipoReferente?.selecionado?.valor == 'IMOVEIS') {
    idsImoveisParam = parametros.idsImoveis.selecionados?.join(',');
    se(idsImoveisParam && idsImoveisParam[0]){
      	criterioReferente =  criterioReferente + " and referente.id in (" + idsImoveisParam + ")";
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'ECONOMICOS') {
    idsEconomicosParam = parametros.idsEconomicos.selecionados?.join(',');
    se(idsEconomicosParam && idsEconomicosParam[0]){
      	criterioReferente = criterioReferente + " and referente.id in (" + idsEconomicosParam + ")";
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'NOTA_FISCAL_AVULSA') {
    idsNotasAvulsasParam = parametros.idsNotasAvulsas.selecionados?.join(',');
    se(idsNotasAvulsasParam && idsNotasAvulsasParam[0]){
      	criterioReferente = criterioReferente + " and referente.id in (" + idsNotasAvulsasParam + ")";
    }
  }
  
  
 se (parametros.tipoReferente?.selecionado?.valor == 'CONTRIBUICAO_MELHORIAS') {
    idsContribuicaoMelhoriaParam = parametros.idsContribuicaoMelhoria.selecionados.join(',');
	se(idsContribuicaoMelhoriaParam && idsContribuicaoMelhoriaParam[0]){
		criterioReferente = criterioReferente + " and referente.id in (" + idsContribuicaoMelhoriaParam + ")";
	}
 }
	
 se (parametros.tipoReferente?.selecionado?.valor == 'TRANSFERENCIA_IMOVEIS') {
   idsTransferenciaImoveisParam = parametros.idsTransferenciaImoveis.selecionados.join(',');
    se(idsTransferenciaImoveisParam && idsTransferenciaImoveisParam[0]){
      	criterioReferente = criterioReferente + " and referente.id in (" + idsTransferenciaImoveisParam + ")";
    }
 }
  
 se (parametros.tipoReferente?.selecionado?.valor == 'RECEITAS_DIVERSAS') {
   	idsReceitaDiversaParam = parametros.idsReceitaDiversa.selecionados.join(',');
    se(idsReceitaDiversaParam && idsReceitaDiversaParam[0]){
      	criterioReferente = criterioReferente + " and referente.id in (" + idsReceitaDiversaParam + ")";
    }
 }
}

se(parametros.anoRequerimento?.valor){
 	 criterioAnoReq = "anoRequerimento = " + parametros.anoRequerimento;
}

se (parametros.anoLancamento?.valor) {
 	 criterioAnoLancamento = "referente.anoLancamento = " + parametros.anoLancamento;
}

se (parametros.requerimentoInicial?.valor && parametros.requerimentoFinal?.valor) {
  	criterioRequerimentos = "idManutencoesCalculos>= " + parametros.requerimentoInicial + " and idManutencoesCalculos<=" + parametros.requerimentoFinal;
}

idsRequerentesParam = parametros.idsRequerentes?.selecionados?.join(',');
se (idsRequerentesParam && idsRequerentesParam[0]) {
  criterioRequerentes = "requerente.id in (" + idsRequerentesParam + ")";
}

se (parametros.dataRequerimentoInicial?.valor && parametros.dataRequerimentoFinal?.valor) {
    dataInicialReq = parametros.dataRequerimentoInicial.valor;
  dataFinalReq = parametros.dataRequerimentoFinal.valor;
  
  diaInicialReq = Datas.dia(dataInicialReq);
  mesInicialReq = Datas.mes(dataInicialReq);
  
  se (Caracteres.tamanho(diaInicialReq + '') == 1) {
    diaInicialReq = '0' + diaInicialReq;
  }
  se (Caracteres.tamanho(mesInicialReq + '') == 1) {
    mesInicialReq = '0' + mesInicialReq;
  }
  
  diaFinalReq = Datas.dia(dataFinalReq);
  mesFinalReq = Datas.mes(dataFinalReq);
  
  se (Caracteres.tamanho(diaFinalReq + '') == 1) {
    diaFinalReq = '0' + diaFinalReq;
  }
  se (Caracteres.tamanho(mesFinalReq + '') == 1) {
    mesFinalReq = '0' + mesFinalReq;
  }
    
  dataInicialReqStr = Datas.ano(dataInicialReq) + '-' + mesInicialReq + '-' + diaInicialReq;
  dataFinalReqStr = Datas.ano(dataFinalReq) + '-' + mesFinalReq + '-' + diaFinalReq;
  
  criterioDataRequisicao = "dataRequerimento >= " +dataInicialReqStr+ " and dataRequerimento <=" +dataFinalReqStr;
}


se (parametros.dataDeferimentoInicial?.valor && parametros.dataDeferimentoFinal?.valor) {
  dataInicialDef = parametros.dataDeferimentoInicial.valor;
  dataFinalDef = parametros.dataDeferimentoFinal.valor;
  
  diaInicialDef = Datas.dia(dataInicialDef);
  mesInicialDef = Datas.mes(dataInicialDef);
  
  se (Caracteres.tamanho(diaInicialDef + '') == 1) {
    diaInicialDef = '0' + diaInicialDef;
  }
  se (Caracteres.tamanho(mesInicialDef + '') == 1) {
    mesInicialDef = '0' + mesInicialDef;
  }
  
  diaFinalDef = Datas.dia(dataFinalDef);
  mesFinalDef = Datas.mes(dataFinalDef);
  
  se (Caracteres.tamanho(diaFinalDef + '') == 1) {
    diaFinalDef = '0' + diaFinalDef;
  }
  se (Caracteres.tamanho(mesFinalDef + '') == 1) {
    mesFinalDef = '0' + mesFinalDef;
  }
    
  dataInicialDefStr = Datas.ano(dataInicialDef) + '-' + mesInicialDef + '-' + diaInicialDef;
  dataFinalDefStr = Datas.ano(dataFinalDef) + '-' + mesFinalDef + '-' + diaFinalDef;
  criterioDataDeferimento = "dataDeferimento >= " +dataInicialDefStr+ " and dataDeferimento <=" +dataFinalDefStr;
}

se(parametros.situacao?.selecionado){
  	criterioSituacao = "situacao = '" + parametros.situacao?.selecionado?.valor + "'";
}
criterioTipoSolicitacao = "tipoSolicitacao = 'ISENCAO'";

criterioAbrangencia = "abrangencia = 'INDIVIDUAL'";

criterio = montarfiltros.juntar([criterioCredito, criterioReferente, criterioAnoReq, criterioAnoLancamento ,criterioRequerentes, criterioDataRequisicao, criterioRequerimentos, criterioDataDeferimento, criterioTipoSolicitacao, criterioSituacao, criterioAbrangencia]);
imprimir criterio;
imprimir "------------------------------------------------------";

/***********************************************************************************/


fonte = Dados.dinamico.v2.novo(esquema);
retornar fonte;
total = 0;
dadosManutencao = fonteTributos.manutencoesCalculos.busca(criterio : criterio);
percorrer (dadosManutencao) { manutencao ->
  total++;
   
  dadosLanctos = fonteTributos.manutencoesCalculos.lancamentos.busca(parametros : [idManutencaoCalculo : manutencao.id]);
  referentes = [];
  percorrer(dadosLanctos) { l->
  	bairro = "";
  	tipoReferente = enumerador.converter(l.referente.tipoCadastro);
  
    se (tipoReferente.valor == "ECONOMICOS") {
      dadosEconomico = fonteTributos.economicos.busca(criterio : "id = " + l.referente.identificador);
      percorrer(dadosEconomico){ e ->
        bairro = e.bairro.nome
      }
    }
    se (tipoReferente.valor == "IMOVEIS") {
      dadosImovel = fonteTributos.imoveis.busca(criterio : "id = " + l.referente.identificador);
      percorrer(dadosImovel){ i ->
        bairro = i.bairro.nome
      }
    }
    
    se (tipoReferente.valor == "RECEITAS_DIVERSAS") {
    	dadosRec = fonteTributos.receitasDiversas.busca(criterio: "id = " + l.referente.identificador);
      percorrer(dadosRec){r->
        dadosContrib = fonteTributos.contribuinte.enderecos.busca(parametros: [idContribuinte: r.contribuinte.id]);
        percorrer(dadosContrib){ d->
          bairro = d.bairro.nome
        }
      }
    }
    
    se (tipoReferente.valor == "NOTA_FISCAL_AVULSA") {
      dadosNota = fonteTributos.notaAvulsa.busca(parametros: [idNota: l.referente.identificador]);
      percorrer(dadosNota){ n ->
        bairro = n.prestador?.endereco?.bairro?.nome;
      }
    }
    
    se (tipoReferente.valor == "CONTRIBUICAO_MELHORIAS") {
      dadosMelhoria = fonteTributos.contribuicoesMelhoriasImoveis.busca(criterio: "contribuicaoMelhoria.id = " + l.referente.identificador);
      c=0;
      percorrer(dadosMelhoria){ m ->
        objImovel = fonteTributos.imoveis.busca(criterio : "id = " + m.imovel.id);
        percorrer(objImovel){ i ->
          bairro = i.bairro?.nome;
        }
      }
    }
	
    if(bairro==""){bairro = nulo}
    

    referente = [
    	descricao: l.referente.descricao,
      	lancamento: l.idLancamento,
      	anoLancamento: l.anoLancamento,
      	bairro: bairro
    ];
    
    referentes << referente;
  }
  
  dadosCredito = fonteTributos.manutencoesCalculos.creditosTributarios.busca(parametros : [idManutencaoCalculo : manutencao.id]);
  
  creditos = "";
  c = 0;
  dl = "";
  percorrer(dadosCredito) { cr ->
    se(c>0){
      dl = ",";
    }
    credito = [
    	descricao: cr.creditoTributario.descricao,
      	abreviatura: cr.creditoTributario.abreviatura
    ];
    creditos = creditos+dl+cr.creditoTributario.abreviatura;
    c++;
  }
  
  
  pagina = [
    total: total,
  	ano: manutencao.anoRequerimento,
    requerimento: manutencao.idManutencoesCalculos,
    isencao: manutencao.beneficioFiscal.descricao,
    dataRequerimento: manutencao.dataRequerimento,
    situacao: enumerador.converter(manutencao.situacao),
  	dataDeferimento: Datas.diferencaDias(Datas.data(2000, 1, 1), manutencao.dataDeferimento) > 0 ? manutencao.dataDeferimento : nulo ,
    processo: manutencao.numeroProcesso,
  	referente: referentes,
    credito: creditos,
    motivo: manutencao.motivo,
    parecer: manutencao.justificativa,
    requerente: [
      codigo: manutencao.requerente.codigo,
      nome: manutencao.requerente.nome
      ],
    observacao: manutencao.observacao
  ]
  fonte.inserirLinha(pagina);
  imprimir pagina;
  imprimir "----------------------------------------------------------------";
}

retornar fonte;