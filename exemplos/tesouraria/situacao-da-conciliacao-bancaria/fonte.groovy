
esquema = [
  idConta    : Esquema.inteiro,
  status     : Esquema.caracter,
  contaBanco : Esquema.caracter,
  entidadeD  : Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome     : Esquema.caracter,
    cpf      : Esquema.caracter,
    funcao   : Esquema.caracter,
    complemento: Esquema.caracter
  ])),
] ;

dadosContas  = Dados.contabilidade.v1.contasBancariasEntidades;
dadosConcil  = Dados.contabilidade.v1.conciliacoesBancarias;
dadosMovim  = Dados.tesouraria.v1.movimentacoes.financeiras;
dadosVigencia= Dados.contabilidade.v1.contasBancarias.vigencias

fonte            = Dados.dinamico.v2.novo(esquema);
mes              = parametros.mes.selecionado.valor;
ano              = parametros.ano.valor;
entidade         = parametros.entidadeId?.selecionado?.valor?:nulo;
codigoAssinatura = parametros.codigoAssinatura?.selecionado?.valor?:nulo;

status      = "";

se (mes=="01"){
  dataIni = Datas.data(ano,01,01).formatar('yyyy-MM-dd');
  dataFin = Datas.data(ano,01,31).formatar('yyyy-MM-dd')
}
se (mes=="02"){
  dataIni = Datas.data(ano,02,01).formatar('yyyy-MM-dd');
  dataFin = Datas.data(ano,02,29).formatar('yyyy-MM-dd'); //O sistema reconhece a data válida automaticamente. Se for 28/02 irá considerar esta.
}

se (mes=="03"){
  dataIni = ano+"-03-01";
  dataFin = ano+"-03-31";
}
se (mes=="04"){
  dataIni = ano+"-04-01";
  dataFin = ano+"-04-30";
}
se (mes=="05"){
  dataIni = ano+"-05-01";
  dataFin = ano+"-05-31";
}
se (mes=="06"){
  dataIni = ano+"-06-01";
  dataFin = ano+"-06-30";
}
se (mes=="07"){
  dataIni = ano+"-07-01";
  dataFin = ano+"-07-31";
}
se (mes=="08"){
  dataIni = ano+"-08-01";
  dataFin = ano+"-08-31";
}
se (mes=="09"){
  dataIni = ano+"-09-01";
  dataFin = ano+"-09-30";
}
se (mes=="10"){
  dataIni = ano+"-10-01";
  dataFin = ano+"-10-31";
}
se (mes=="11"){
  dataIni = ano+"-11-01";
  dataFin = ano+"-11-30";
}
se (mes=="12"){
  dataIni = ano+"-12-01";
  dataFin = ano+"-12-31";
}


/*LISTA ASSINATURAS*/
listaAssinaturas = [];
se (codigoAssinatura != nulo){
	criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura";
}senao{
	criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
}

camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento)";
ordenacaoAssinantes = "assinante.ordem asc";

assinantes = Dados.contabilidade
.v1
.assinatura
.busca(criterio: criteriosAssinantes,
	 campos: camposAssinantes,
	 ordenacao: ordenacaoAssinantes);

percorrer(assinantes) { a ->
	listaAssinaturas << [
	  nome: a.assinante.nome,
	  cpf: a.assinante.cpfFormatado,
	  funcao: a.assinante.funcao,
	  complemento: a.assinante.complemento
	];
}

datacompara = Datas.data(1800,01,01);

situacao                       = 'ABERTA';
camposConfig                   = "id, conta.situacao,conta.numero,descricao,conta.banco.nome,conta.agencia.numeroAgencia,conta.agencia.digitoAgencia,conta.digito,conta.dataFechamento, entidade.nome";
se (!entidade){criteriosConfig = "conta.situacao = '$situacao'"};
se (entidade){criteriosConfig  = "conta.situacao = '$situacao' and entidade.id = $entidade"};  


percorrer(dadosContas.busca(campos:camposConfig, criterio:criteriosConfig)) { contas ->
  contaBanco      = contas.conta.banco.nome + " " + contas.conta.agencia.numeroAgencia + "-" + contas.conta.agencia.digitoAgencia + " " + contas.conta.numero + "-" + contas.conta.digito + "-" + contas.descricao;
  
  idConta         = contas.id;
  situacaoConta   = contas.conta.situacao;
  idEntidade      = contas.entidade.id;  	
  numeroConta     = contas.conta.numero;
  descricao       = contas.descricao;
  dtFechament     = contas.conta.dataFechamento
  entidadeD       = contas.entidade.nome;  
  contaVigente    = 'S';  

  camposConcil    = "id, entidade.id, exercicio.ano, dataInicial,dataFechamento,";
  camposConcil   += "contaBancariaEntidade.id,dataFinal";

se (!entidade){criteriosConcil = "contaBancariaEntidade.id = $idConta and dataInicial >= $dataIni and dataFinal <= $dataFin"};  
se (entidade){criteriosConcil = "entidade.id = $entidade and contaBancariaEntidade.id = $idConta and dataInicial >= $dataIni and dataFinal <= $dataFin"};  
  
  status = "";
  
  percorrer(dadosConcil.busca(campos:camposConcil, criterio:criteriosConcil)) { concil ->
    status = "";
    se (concil.dataFechamento==datacompara){status = "E"}senao{status = "C"}
    parar();
  }
  se ((status != "E") && (status != "C")){
    camposMov     =  "entidade(id), contaBancariaEntidade(id), data"
        
    se (!entidade){criteriosMov =  "contaBancariaEntidade.id = $idConta and data >= $dataIni and data <= $dataFin"};  
    se (entidade){criteriosMov =  "entidade.id = $entidade and contaBancariaEntidade.id = $idConta and data >= $dataIni and data <= $dataFin"};  
      
    criteriosMov+= " and tipoRegistroDetalhado != 'AJUSTE_RECURSO_ORIGEM' and tipoRegistroDetalhado != 'AJUSTE_RECURSO_DESTINO' and tipoRegistroDetalhado != 'DEPOSITO_DINHEIRO' and tipoRegistroDetalhado != 'SAQUE_DINHEIRO'"
    criteriosMov+= " and tipoRegistroDetalhado != 'LIQUIDACAO_RETENCAO' and tipoRegistroDetalhado != 'ANULACAO_LIQUIDACAO_RETENCAO' and tipoRegistroDetalhado != 'PAGAMENTO_RETENCAO' and tipoRegistroDetalhado != 'ANULACAO_PAGAMENTO_RETENCAO'"
    criteriosMov+= " and tipoRegistroDetalhado != 'DESPESA_EXTRA_RETENCAO' and tipoRegistroDetalhado != 'ANULACAO_DESPESA_EXTRA_RETENCAO'"
    
    haMovimento = 'N';      
    
    percorrer(dadosMovim.busca(campos: camposMov, criterio:criteriosMov)){mov ->
      haMovimento = 'S';
      parar();
    }
   
    se (haMovimento == 'S'){status = "P"};
      
    se (haMovimento == 'N'){
    	status = "S"
      	camposVigencia  = "entidade.id,contaBancariaEntidade.id,dataFinal";
      	se (entidade){criteriosVigencia = "entidade.id = $entidade and contaBancariaEntidade.id = $idConta and dataFinal < $dataIni"};  
      	se (!entidade){criteriosVigencia = "contaBancariaEntidade.id = $idConta and dataFinal < $dataIni"};        
        
        percorrer(dadosVigencia.busca(campos: camposVigencia, criterio:criteriosVigencia)){vigencia ->
				contaVigente = 'N';
            	parar();
          
          } 
        }      
    }      
   
  
  se (status == 'P'){status = "Conciliação não iniciada (conta com movimentação)"}
  se (status == 'S'){status = "Conciliação não iniciada (conta sem movimentação)"}   
  se (status == 'E'){status = "Conciliação em elaboração"}     
  se (status == 'C'){status = "Conciliação concluída"}    
  
  se(contaVigente == 'S'){
      fonte.inserirLinha([
        idConta         : idConta,
        status          :  status,
        contaBanco      : contaBanco,
        entidadeD       : entidadeD,
        listaAssinaturas: listaAssinaturas,
      ]);   
  }    
  
}
retornar fonte;
