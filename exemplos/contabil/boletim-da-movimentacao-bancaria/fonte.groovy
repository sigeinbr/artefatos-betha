utilitarios = Scripts.utilitarios_contabil_cloud.importar();

esquema = [
  entidade : Esquema.caracter,
  contaBancariaEntidadeId: Esquema.inteiro,
  contaBancariaEntidadeDescricao: Esquema.caracter,
  contaNumero : Esquema.caracter,
  contaBanco: Esquema.caracter,
  valorSaida: Esquema.numero,
  valorEntrada: Esquema.numero,
  historico: Esquema.caracter,
  historicoRecurso: Esquema.caracter,
  boletim: Esquema.caracter,
  receitaId: Esquema.inteiro,
  receitaNumero: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ]))
]; 


entradasSaida = { tipo,valor -> 
  se(tipo=="NEGATIVO"){
    valor = (valor*-1)
  }
  retornar valor
}

fonteDinamica = Dados.dinamico.v2.novo(esquema)

entidade = parametros.entidade.selecionado.valor;
data     = parametros.data.valor.format("yyyy-MM-dd");
ano 	 = Datas.ano(parametros.data.valor)
boletim  = parametros.boletim.valor;
conta    = parametros.conta?.selecionados?.valor?:nulo;
se (conta){
  conta = (""+conta).substituir("[","").substituir("]","");
}

codigoAssinatura = parametros.codigoAssinatura?.valor?:nulo;

/*LISTA ASSINATURAS*/
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)
////////

valorTotalSaida   = 0.0;
valorTotalEntrada = 0.0;

fonteFinanceiras  = Dados.tesouraria.v1.movimentacoes.financeiras;
filtroFinanceiras = "entidade.id = $entidade and data = $data and contaBancariaEntidade.id > 0 and exercicio.ano = $ano"
filtroFinanceiras+= " and tipoRegistroDetalhado != 'AJUSTE_RECURSO_ORIGEM' and tipoRegistroDetalhado != 'AJUSTE_RECURSO_DESTINO' and tipoRegistroDetalhado != 'DEPOSITO_DINHEIRO' and tipoRegistroDetalhado != 'SAQUE_DINHEIRO'"
filtroFinanceiras+= " and tipoRegistroDetalhado != 'LIQUIDACAO_RETENCAO' and tipoRegistroDetalhado != 'ANULACAO_LIQUIDACAO_RETENCAO' and tipoRegistroDetalhado != 'PAGAMENTO_RETENCAO' and tipoRegistroDetalhado != 'ANULACAO_PAGAMENTO_RETENCAO'"
filtroFinanceiras+= " and tipoRegistroDetalhado != 'DESPESA_EXTRA_RETENCAO' and tipoRegistroDetalhado != 'ANULACAO_DESPESA_EXTRA_RETENCAO'"
if (conta){   
  filtroFinanceiras += " and contaBancariaEntidade.id in ($conta)"
}
camposMov         = "contaBancariaEntidade(conta(banco(nome, numeroBanco), numero, digito, id), id, descricao), tipoAplicacaoExercicio(tipoAplicacao(id, descricao)),"
camposMov        += "transacaoFinanceiraExercicio(transacaoFinanceira(id, tipo, descricao)), recurso(id, numero, descricao), credor(id, nome), tipoConta, historico, numeroPacote, fator, valor,"
camposMov        += "tipoConta,data, entidade.id,numeroDocumento"

ordenacaoMov      = "data asc,contaBancariaEntidade.id asc"


dadosFinanceiras  = fonteFinanceiras.busca(criterio: filtroFinanceiras,campos: camposMov,ordenacao: ordenacaoMov)


percorrer (dadosFinanceiras) { mov ->
  
    entidade                = mov.entidade.id;
    contaBanco              = mov.contaBancariaEntidade.conta.banco.nome.maiusculo;
    contaNumero             = mov.contaBancariaEntidade.conta.numero + "-" + mov.contaBancariaEntidade.conta.digito;  
    contaBancariaEntidadeId = mov.contaBancariaEntidade.id;
    contaBancariaEntidadeDescricao = mov.contaBancariaEntidade.descricao;
    valorMov                = mov.valor;
    valorSaida              = 0.0;
    valorEntrada            = 0.0;
    tipoEntradaSaida        = mov.fator;
    historico               = mov.historico
    receitaId               = 0;  
    receitaNumero           = "";  
    historicoRecurso        = mov.recurso.numero + ' - ' + mov.recurso.descricao; 
  
    if (tipoEntradaSaida == 'NEGATIVO'){
      valorSaida = valorMov;
    }else{
      valorEntrada = valorMov;
    }    
    
    
    fonteDinamica.inserirLinha([
      entidade :entidade,
      contaBancariaEntidadeId:contaBancariaEntidadeId,
      contaBancariaEntidadeDescricao:contaBancariaEntidadeDescricao,
      contaNumero :contaNumero,
      contaBanco: contaBanco,
      valorSaida: valorSaida,
      valorEntrada: valorEntrada,
      historico: historico,
      boletim: boletim,
      historicoRecurso: historicoRecurso,
      receitaId: receitaId,
      receitaNumero: receitaNumero,
      listaAssinaturas: listaAssinaturas
    ]); 
}

retornar fonteDinamica;