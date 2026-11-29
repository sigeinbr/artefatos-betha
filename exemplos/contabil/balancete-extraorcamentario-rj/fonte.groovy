
//MONTANDO O ESQUEMA DA FONTE DINAMICA
esquema = [
  entidadeId: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  classificacao: Esquema.caracter,
  recursoNumero: Esquema.caracter,
  recursoDescricao: Esquema.caracter,
  inicial: Esquema.numero,
  inscricao: Esquema.numero,
  baixa: Esquema.numero,
  saldo: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

/*Parametros do Relatório*/

//exercicio = parametros.exercicio?.valor?:null;
entidade = parametros.entidadeId?.selecionado?.valor?:"";
dataInicial = parametros.dataInicial?.valor?.formatar("yyyy-MM-dd")?:"";
dataFinal = parametros.dataFinal?.valor?.formatar("yyyy-MM-dd")?:"";
//imprimir "ENTIDADE:$entidade ,$dataInicial "
classificacao = parametros.classificacao?.selecionados?.valor?:"";

se(classificacao){
  classificacao = ("" + classificacao).expressao(~/[\[\]]/).substituirPor('');
}

//imprimir "CLASS:$classificacao"

fonteSaldosDisponibilidadeRecursos = Dados.contabilidade.v1.saldosDisponibilidadeRecursos;
se(classificacao != ''){
filtroSaldosDisponibilidadeRecursos = "retencaoExercicio.retencao.id in ($classificacao) and entidade.id = $entidade and enquadramento = 'COMPROMETIDO' and (retencaoExercicio.id is not null or receitaExtraExercicio.id is not null)"
}senao{filtroSaldosDisponibilidadeRecursos = "entidade.id = $entidade and enquadramento = 'COMPROMETIDO' and (retencaoExercicio.id is not null or receitaExtraExercicio.id is not null)"
}


dadosSaldosDisponibilidadeRecursos = fonteSaldosDisponibilidadeRecursos.busca(criterio: filtroSaldosDisponibilidadeRecursos, campos: "recurso.numero,recurso.descricao,entidade(nome,id),recurso(numero,descricao),saldoAnterior, saldoEntrada, saldoSaida, saldoAtual,receitaExtraExercicio(receitaExtra(descricao)), retencaoExercicio(retencao(descricao))",parametros:["dataInicial":dataInicial,"dataFinal":dataFinal])

mapaBalancete = [:]
percorrer (dadosSaldosDisponibilidadeRecursos) {itemSaldosDisponibilidadeRecursos ->
  chave = [classificacao:itemSaldosDisponibilidadeRecursos.retencaoExercicio?.retencao?.descricao?:itemSaldosDisponibilidadeRecursos.receitaExtraExercicio.receitaExtra.descricao,
           recurso:itemSaldosDisponibilidadeRecursos.recurso.numero
  ]
    se(!mapaBalancete[chave]){
      mapaBalancete[chave] = [
        entidadeId: itemSaldosDisponibilidadeRecursos.entidade.id,
        entidadeNome: itemSaldosDisponibilidadeRecursos.entidade.nome,
        recursoNumero: itemSaldosDisponibilidadeRecursos.recurso.numero,
        recursoDescricao: itemSaldosDisponibilidadeRecursos.recurso.descricao,
        classificacao: itemSaldosDisponibilidadeRecursos.retencaoExercicio?.retencao?.descricao?:itemSaldosDisponibilidadeRecursos.receitaExtraExercicio.receitaExtra.descricao,
        inicial: itemSaldosDisponibilidadeRecursos.saldoAnterior,
        inscricao:  itemSaldosDisponibilidadeRecursos.saldoEntrada,
        baixa:    itemSaldosDisponibilidadeRecursos.saldoSaida,
        saldo:    itemSaldosDisponibilidadeRecursos.saldoAtual]
      
    } senao{
      mapaBalancete[chave].entidadeId += itemSaldosDisponibilidadeRecursos.entidade.id;
      mapaBalancete[chave].entidadeNome += itemSaldosDisponibilidadeRecursos.entidade.nome;
      //mapaBalancete[chave].classificacao += itemSaldosDisponibilidadeRecursos.retencaoExercicio?.retencao?.descricao?:itemSaldosDisponibilidadeRecursos.receitaExtraExercicio.receitaExtra.descricao;
      mapaBalancete[chave].recursoNumero += itemSaldosDisponibilidadeRecursos.recurso.numero;
      mapaBalancete[chave].recursoDescricao += itemSaldosDisponibilidadeRecursos.recurso.descricao;
      mapaBalancete[chave].inicial += itemSaldosDisponibilidadeRecursos.saldoAnterior;
      mapaBalancete[chave].inscricao += itemSaldosDisponibilidadeRecursos.saldoEntrada;
      mapaBalancete[chave].baixa += itemSaldosDisponibilidadeRecursos.saldoSaida;
      mapaBalancete[chave].saldo += itemSaldosDisponibilidadeRecursos.saldoAtual
           
           }
  }
//imprimir "total: $total"
mapaBalancete.each{k,v ->
  imprimir "$k->$v" 
  fonte.inserirLinha([
  entidadeId: v.entidadeId,
  entidadeNome: v.entidadeNome,
  classificacao: v.classificacao,
  recursoNumero: v.recursoNumero,
  recursoDescricao: v.recursoDescricao,
  inicial: v.inicial,
  inscricao: v.inscricao,
  baixa: v.baixa,
  saldo: v.saldo
  ]);
}
 



 retornar fonte; 


  