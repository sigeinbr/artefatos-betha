esquema = [
  conta:               Esquema.caracter,  
  contaDescricao:      Esquema.caracter,   
  contaDigito:         Esquema.caracter,  
  agencia:             Esquema.caracter,  
  agenciaDigito:       Esquema.caracter,  
  banco:               Esquema.caracter,  
  bancoNome:           Esquema.caracter, 
  valorEntr:           Esquema.numero,
  valorSaid:           Esquema.numero,
  saldoant:            Esquema.numero,
  saldofinal:          Esquema.numero,
  tipoConta:           Esquema.caracter, 
  entidadeConta: 	   Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ]))
] ;

fonte = Dados.dinamico.v2.novo(esquema);

//Data inicial formatada (string) e data inicial aux para comparação no filtro
p_data         = parametros.p_data.valor; 
p_data         = p_data.formatar("yyyy-MM-dd");


//Data final formatada (string) e data inicial aux para comparação no filtro
p_data_fim     = parametros.p_data_fim.valor?:nulo;
p_data_fim     = p_data_fim.formatar("yyyy-MM-dd");


// parametros entidades
entidades = [];
consolidado = parametros.consolidado.selecionado.valor;
if(consolidado == "S") {
  Dados.contabilidade.v1.entidades.busca(campos: "id").each{
    entidades << it.id
  }
}else{
  if(!parametros?.entidade?.valor){
    suspender("Com o parâmetro de execução não consolidada é necessário que seja informado ao menos uma entidade.")
  }else{
    entidades << parametros?.entidade?.valor
  }
}
/*
entidade   = parametros?.entidade?.valor?:contextoExecucao.idEntidade;
se (entidade != nulo){
  entidade   = entidade.substituir("[","").substituir("]","");
  entidadeAux = entidade.dividir(",");
}
*/
exibirMovimento = parametros.somenteMovimento.valor;
somenteSaldo = parametros.somenteSaldo.selecionado.valor;

saldofinal  = 0

//Assinaturas-----------------------------------------------------------------------------
codigoAssinatura    = parametros.assinatura.valor;
listaAssinaturas    = [];

se (codigoAssinatura != nulo){
  if (consolidado == "S"){
     criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura";
  }else{
     criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura and entidade.id in (${entidades.join(',')})";
  }
}senao{
  criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
}


camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento), entidade.id";
ordenacaoAssinantes = "entidade.id asc, assinante.ordem asc";

assinantes = Dados.contabilidade.v1.assinatura.busca(criterio:  criteriosAssinantes,
                                                     campos:    camposAssinantes,
                                                     ordenacao: ordenacaoAssinantes);

percorrer(assinantes) { a -> 

    listaAssinaturas << [
      nome:        a.assinante.nome,
      cpf:         a.assinante.cpfFormatado,
      funcao:      a.assinante.funcao,
      complemento: a.assinante.complemento
    ];

}    

mapaSaldoContas = [:]

criterioAnterior = "entidadeId in (${entidades.join(',')}) ";

/*
if (consolidado == "N"){
  criterioAnterior += " "
}
*/
imprimir criterioAnterior
camposAnterior   =  "contaBancariaEntidade(id, descricao, conta(numero, digito, agencia(numeroAgencia, digitoAgencia), banco(numeroBanco, nome))), saldoAnterior, saldoEntrada, saldoSaida, saldoAtual, entidade(nome)"
dadosSaldoBancario = Dados.contabilidade.v1.saldoBancario.busca(criterio: criterioAnterior, campos:camposAnterior,parametros:[dataInicial:p_data,dataFinal:p_data_fim]);  

percorrer (dadosSaldoBancario) { itemSaldoBancario ->
  
  
    saldofinal = itemSaldoBancario.saldoAtual
    
    
    se ((exibirMovimento == "S") && (itemSaldoBancario.saldoEntrada == 0) && (itemSaldoBancario.saldoSaida == 0)){
      continuar();
    }  
  
    chave = [
      bancoNome:      itemSaldoBancario.contaBancariaEntidade.conta.banco.nome,
      contaId:        itemSaldoBancario.contaBancariaEntidade.id,
      banco:          itemSaldoBancario.contaBancariaEntidade.conta.banco.numeroBanco,
      agencia:        itemSaldoBancario.contaBancariaEntidade.conta.agencia.numeroAgencia,
      agenciaDigito:  itemSaldoBancario.contaBancariaEntidade.conta.agencia.digitoAgencia,
      conta:          itemSaldoBancario.contaBancariaEntidade.conta.numero,
      contaDigito:    itemSaldoBancario.contaBancariaEntidade.conta.digito,
      entidadeConta:  itemSaldoBancario.entidade.nome
    ];    
    
    // mapa de agrupamento de dados
    se(mapaSaldoContas[chave]){
      mapaSaldoContas[chave] << [
        contaDescricao: itemSaldoBancario.contaBancariaEntidade.descricao,
        entradas:       mapaSaldoContas[chave].entradas      + Numeros.arredonda(itemSaldoBancario.saldoEntrada,2),
        saidas:         mapaSaldoContas[chave].saidas        + Numeros.arredonda(itemSaldoBancario.saldoSaida,2),
        saldoAnterior:  mapaSaldoContas[chave].saldoAnterior + Numeros.arredonda(itemSaldoBancario.saldoAnterior,2),
        saldofim:	    mapaSaldoContas[chave].saldofim      + Numeros.arredonda(itemSaldoBancario.saldoAtual,2),
        tipoContaMapa:  ""
      ]
      
    }senao{
      mapaSaldoContas[chave] = [
        contaDescricao: itemSaldoBancario.contaBancariaEntidade.descricao,
        saldoAnterior:  Numeros.arredonda(itemSaldoBancario.saldoAnterior,2),
        entradas:       Numeros.arredonda(itemSaldoBancario.saldoEntrada,2),
        saidas:         Numeros.arredonda(itemSaldoBancario.saldoSaida,2),
        saldofim:       Numeros.arredonda(itemSaldoBancario.saldoAtual,2),
        tipoContaMapa:  ""
      ]
      
    }  

}

if(somenteSaldo.equals("S")){
  mapaSaldoContas = mapaSaldoContas.findAll{ (it.value.entradas != 0.0 || it.value.saidas != 0.0 || it.value.saldofim != 0.0) }
}
   
mapaSaldoContas.each{ a,b ->
  
  fonte.inserirLinha([
    conta:          a.conta,
    contaDescricao: b.contaDescricao,
    contaDigito:    a.contaDigito,
    agencia:        a.agencia,
    agenciaDigito:  a.agenciaDigito,
    banco:          a.banco,
    bancoNome:      a.bancoNome,
    valorEntr:      b.entradas,
    valorSaid:      b.saidas,
    saldoant:       b.saldoAnterior,
    saldofinal:     b.saldofim,
    tipoConta:      b.tipoContaMapa,
    entidadeConta:  a.entidadeConta,
    listaAssinaturas: listaAssinaturas
  ]);
  
}

retornar fonte;
