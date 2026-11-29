utilitarios = Scripts.utilitarios_contabil_cloud.importar();

esquema = [
  entidadeId: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  classificacao: Esquema.caracter,
  recursoNumero: Esquema.caracter,
  recursoDescricao: Esquema.caracter,
  inicial: Esquema.numero,
  inscricao: Esquema.numero,
  baixa: Esquema.numero,
  tipo: Esquema.caracter,
  descAgrupador: Esquema.caracter,
  valorAgrupador: Esquema.caracter,
];

fonte = Dados.dinamico.v2.novo(esquema);

/*Parametros do Relatório*/
exercicio = parametros.exercicio.valor;
mesinicial = parametros.mesinicial.valor;
mesfinal = parametros.mesfinal.valor;
entidade = parametros.entidade?.selecionado?.valor?:nulo;
retencoes = parametros.retencoes?.selecionados?.valor?:nulo;
recursos = parametros.recursos?.selecionados?.valor?:"";
tipoParametro = parametros.tipo?.valor?:"";
agrupador = parametros.agrupador?.valor?:"";

mapaTipoParametro = [:]
mapaTipoParametro['1'] = [descricao: "Despesas"]
mapaTipoParametro['2'] = [descricao: "Receitas"]

/* Carrega o componente de formatação */
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
  mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);

//EXERCICIO IMPLANTACAO
fonteRecursosSaldosIniciaisExtras = Dados.contabilidade.v1.recursosSaldosIniciaisExtras;
exercicioImplantacao = fonteRecursosSaldosIniciaisExtras.busca(campos: "saldoInicialExtra(exercicio(ano))",ordenacao:"saldoInicialExtra.exercicio.ano asc", primeiro: true)?.saldoInicialExtra?.exercicio?.ano?:exercicio

//Filtros Saldos Iniciais
filtroRecursosSaldosIniciaisExtras = "saldoInicialExtra.exercicio.ano = $exercicioImplantacao and saldoInicialExtra.entidade.id = $entidade"

//Ajusta Retenções para Lista
se(retencoes){
  retencoes = ("" + retencoes).expressao(~/[\[\]]/).substituirPor("");
}
se(retencoes){
  filtroRecursosSaldosIniciaisExtras += " and saldoInicialExtra.retencao.id in ($retencoes)"
}senao{
  filtroRecursosSaldosIniciaisExtras += " and saldoInicialExtra.retencao.id is not null"
}            
//Ajusta Recursos para Lista
listaRecursosFiltro = []
se(recursos != ""){
  percorrer(recursos){
    listaRecursosFiltro << "'$item'"
  }
  listaRecursosFiltro = listaRecursosFiltro.join(",")
  filtroRecursosSaldosIniciaisExtras += " and recursoVinculo.recurso.numero in ($listaRecursosFiltro)"
} 

//SALDOS INICIAIS
mapaSaldoInicial = [:]
mapaRecursos = [:]

//Mapa Tipos: Despesas e Receitas

mapaTipoDescricao = [:]
mapaTipoDescricao['ARO'] = [descricao: "", tipo: 'Receitas']
mapaTipoDescricao['TRANSFERENCIA_FINANCEIRA'] = [descricao: "", tipo: "Receitas"]
mapaTipoDescricao['TRANSFERENCIA_DUODECIMO'] = [descricao: "", tipo: "Receitas"]
mapaTipoDescricao['OUTROS'] = [descricao: "", recurso: "", tipo: "Receitas"]
mapaTipoDescricao['DEPOSITO'] = [descricao: "", recurso: "", tipo: "Despesas"]
mapaTipoDescricao['CONSIGNACAO'] = [descricao: "", recurso: "", tipo: "Despesas"]
mapaTipoDescricao['PAGAMENTO_ANTECIPADO'] = [descricao: "", tipo: "Despesas"]


//Mapa agrupador
mapaAgrupador = [:]
mapaAgrupador['CLASSIFICACAO'] = [
  descricao:'Classificação', 
  ordemSaldo: ' saldoInicialExtra.retencao.descricao asc', 
  ordemBalancete: ' retencao.descricao asc'
]
mapaAgrupador['RECURSO'] = [
  descricao:'Recurso', 
  ordemSaldo: ' recursoVinculo.recurso.numero asc, saldoInicialExtra.retencao.descricao asc', 
  ordemBalancete: ' recurso.numero asc, retencao.descricao asc'
]
mapaAgrupador['NENHUM'] = [
  descricao:'NENHUM', 
  ordemSaldo: '  saldoInicialExtra.retencao.descricao asc, recursoVinculo.recurso.numero asc', 
  ordemBalancete: ' retencao.descricao asc, recurso.numero asc'
]
ordemRecursosSaldosIniciaisExtras = "saldoInicialExtra.exercicio.ano asc"
ordemRecursosSaldosIniciaisExtras += ", " + mapaAgrupador[agrupador].ordemSaldo
fonteRecursosSaldosIniciaisExtras = Dados.contabilidade.v1.recursosSaldosIniciaisExtras;
dadosRecursosSaldosIniciaisExtras = fonteRecursosSaldosIniciaisExtras.busca(criterio: filtroRecursosSaldosIniciaisExtras,campos: "recursoVinculo(recurso(numero, descricao),entidade(id), valor,tipoPositivoNegativo), saldoInicialExtra(exercicio.ano, retencao(descricao), receitaExtra(descricao, tipo), entidade(id, nome), tipoClassificacao)",ordenacao: ordemRecursosSaldosIniciaisExtras)
percorrer (dadosRecursosSaldosIniciaisExtras) { e ->
  
  chaveInicial = [
    entidadeId: e.saldoInicialExtra.entidade.id,
    classificacao: e.saldoInicialExtra.retencao.descricao,
    recursoNumero: e.recursoVinculo.recurso.numero
  ];
  comprometidoAnterior = e.recursoVinculo.tipoPositivoNegativo=="POSITIVO"?e.recursoVinculo.valor:-e.recursoVinculo.valor
  se (mapaSaldoInicial[chaveInicial]){
    mapaSaldoInicial[chaveInicial].saldo += comprometidoAnterior
  }senao{
    mapaSaldoInicial[chaveInicial] = [saldo: comprometidoAnterior]
  } 
  saldo = mapaSaldoInicial[chaveInicial].saldo
  valorAgrupadorSaldo = ""
  se(agrupador == "RECURSO"){ valorAgrupadorSaldo =  utilitarios.formatarCampo(mascaraRecurso,(""+e.recursoVinculo.recurso.numero)) + " - " + e.recursoVinculo.recurso.descricao}
  se(agrupador == "CLASSIFICACAO"){ valorAgrupadorSaldo = e.saldoInicialExtra.retencao.descricao}
  se(mapaRecursos[chaveInicial]){
    mapaRecursos[chaveInicial].inicial += saldo
  }senao{
    mapaRecursos[chaveInicial] = [
      entidadeNome: e.saldoInicialExtra.entidade.nome,
      inscricao: 0,
      baixa: 0,
      inicial: saldo,
      recursoDescricao: e.recursoVinculo.recurso.descricao,
      tipo: "Despesas",//mapaTipoDescricao[e.saldoInicialExtra.receitaExtra.tipo]?.tipo?:"",
      valorAgrupador: valorAgrupadorSaldo
    ];
  }
  
}

//Filtros Balancete
filtroBalanceteMensalRecurso = "exercicio.ano >= $exercicioImplantacao and exercicio.ano <= $exercicio and entidade.id = $entidade"
se(retencoes){
  filtroBalanceteMensalRecurso += " and retencao.id in ($retencoes)"
}senao{
  filtroBalanceteMensalRecurso += " and retencao.id is not null"
}
se(recursos != ""){
  filtroBalanceteMensalRecurso += " and recurso.numero in ($listaRecursosFiltro)"
}

filtroBalanceteMensalRecurso += " and (receitaExtraExercicio.id is not null and receitaExtra.tipo not in ('TRANSFERENCIA_FINANCEIRA','TRANSFERENCIA_DUODECIMO') or retencaoExercicio.id is not null)"
ordemBalanceteMensalRecurso = mapaAgrupador[agrupador].ordemBalancete
fonteBalanceteMensalRecurso = Dados.contabilidade.v1.balanceteMensalRecurso;
dadosBalanceteMensalRecurso = fonteBalanceteMensalRecurso.busca(criterio: filtroBalanceteMensalRecurso,campos: "mes, exercicio(ano), entidade(id, nome), recurso(descricao, numero),receitaExtraExercicio(receitaExtra(descricao,tipo, descricao), id), retencaoExercicio(retencao(descricao), id), valorArrecadacaoExtraorcamentaria, valorRetidoEmpenho, valorRetidoDespesaExtra, valorBaixadoDespesaExtra, valorAjusteRecurso, valorArrecadacaoOrcamentaria, valorDevolucaoReceita, valorEmpenhadoLiquidar, valorLiquidadoPagar, valorBaixadoEmpenho, valorDespesaExtra, valorTransferenciaBancaria, valorAplicacaoBancaria, valorResgateAplicacaoBancaria, valorDepositoBancario, valorSaqueBancario, valorAjusteBancario", ordenacao: ordemBalanceteMensalRecurso)
mapaBalancete = [:]

percorrer (dadosBalanceteMensalRecurso) { balancete ->
  
  chave = [
    entidadeId: balancete.entidade.id,
    classificacao: balancete.retencaoExercicio.retencao.descricao,
    recursoNumero: balancete.recurso.numero,
    ano: balancete.exercicio.ano,
    mes: balancete.mes,
  ];
  valorAgrupadorBalancete = ""
  se(agrupador == "RECURSO"){ valorAgrupadorBalancete = utilitarios.formatarCampo(mascaraRecurso,(""+balancete.recurso.numero))+ " - " + balancete.recurso.descricao}
  se(agrupador == "CLASSIFICACAO"){ valorAgrupadorBalancete = balancete.retencaoExercicio.retencao.descricao}
  
  se (mapaBalancete[chave]){
    
    mapaBalancete[chave].valorArrecadacaoExtraorcamentaria += balancete.valorArrecadacaoExtraorcamentaria;
    mapaBalancete[chave].valorRetidoEmpenho += balancete.valorRetidoEmpenho;
    mapaBalancete[chave].valorRetidoDespesaExtra += balancete.valorRetidoDespesaExtra;
    mapaBalancete[chave].valorBaixadoDespesaExtra += balancete.valorBaixadoDespesaExtra;
    mapaBalancete[chave].valorAjusteRecurso += balancete.valorAjusteRecurso;
    mapaBalancete[chave].valorArrecadacaoOrcamentaria += balancete.valorArrecadacaoOrcamentaria;
    mapaBalancete[chave].valorDevolucaoReceita += balancete.valorDevolucaoReceita;
    mapaBalancete[chave].valorEmpenhadoLiquidar += balancete.valorEmpenhadoLiquidar;
    mapaBalancete[chave].valorLiquidadoPagar += balancete.valorLiquidadoPagar;
    mapaBalancete[chave].valorBaixadoEmpenho += balancete.valorBaixadoEmpenho;
    mapaBalancete[chave].valorDespesaExtra += balancete.valorDespesaExtra;
    mapaBalancete[chave].valorTransferenciaBancaria += balancete.valorTransferenciaBancaria;
    mapaBalancete[chave].valorAplicacaoBancaria += balancete.valorAplicacaoBancaria;
    mapaBalancete[chave].valorResgateAplicacaoBancaria += balancete.valorResgateAplicacaoBancaria;
    mapaBalancete[chave].valorDepositoBancario += balancete.valorDepositoBancario;
    mapaBalancete[chave].valorSaqueBancario += balancete.valorSaqueBancario;
    mapaBalancete[chave].valorAjusteBancario += balancete.valorAjusteBancario;
  }senao{
    mapaBalancete[chave] = [
      valorArrecadacaoExtraorcamentaria: balancete.valorArrecadacaoExtraorcamentaria,
      valorRetidoEmpenho: balancete.valorRetidoEmpenho,
      valorRetidoDespesaExtra: balancete.valorRetidoDespesaExtra,
      valorBaixadoDespesaExtra: balancete.valorBaixadoDespesaExtra,
      valorAjusteRecurso: balancete.valorAjusteRecurso,
      valorArrecadacaoOrcamentaria: balancete.valorArrecadacaoOrcamentaria,
      valorDevolucaoReceita: balancete.valorDevolucaoReceita,
      valorEmpenhadoLiquidar: balancete.valorEmpenhadoLiquidar,
      valorLiquidadoPagar: balancete.valorLiquidadoPagar,
      valorBaixadoEmpenho: balancete.valorBaixadoEmpenho,
      valorDespesaExtra: balancete.valorDespesaExtra,
      valorTransferenciaBancaria: balancete.valorTransferenciaBancaria,
      valorAplicacaoBancaria: balancete.valorAplicacaoBancaria,
      valorResgateAplicacaoBancaria: balancete.valorResgateAplicacaoBancaria,
      valorDepositoBancario: balancete.valorDepositoBancario,
      valorSaqueBancario: balancete.valorSaqueBancario,
      valorAjusteBancario: balancete.valorAjusteBancario,
      entidadeNome: balancete.entidade.nome,
      recursoDescricao:balancete.recurso.descricao,
      tipo: "Despesas",//mapaTipoDescricao[balancete.receitaExtraExercicio.receitaExtra.tipo]?.tipo?:"",
      valorAgrupador: valorAgrupadorBalancete
    ]
  }
  
}

mapaBalancete.each{k,v->
  
  //imprimir "$k -> $v"
  chaveRecurso = [
    entidadeId: k.entidadeId,
    classificacao: k.classificacao,
    recursoNumero: k.recursoNumero
  ];
  
  valorSaldo = v.valorArrecadacaoExtraorcamentaria + v.valorRetidoEmpenho + v.valorRetidoDespesaExtra + v.valorDespesaExtra
  valorInscricao = v.valorArrecadacaoExtraorcamentaria + v.valorRetidoEmpenho + v.valorRetidoDespesaExtra
  valorBaixa = v.valorDespesaExtra * -1
  
  saldoInicial = 0
  inscricao = 0
  baixa = 0
  
  //Saldos Iniciais de todos anos anteriores do Exercicio do Parametro
  se(k.ano < exercicio){ 
    saldoInicial = valorSaldo
    
  }senao{
    //Saldos Iniciais do Exercicio do Parametro para mes anterior ao Mes Inicial do parametro 
    //Se Mes Inicial = 1, então saldo inicial é até Mes 12 do ano anterior
    se(k.mes < mesinicial){ 
      saldoInicial = valorSaldo
    }
    
    //Incrições e Baixas
    //Movimentações somente entre Meses e Ano do parametro
    se(k.mes >= mesinicial && k.mes <= mesfinal){
      inscricao = valorInscricao
      baixa = valorBaixa
    }
  }
  
  se(mapaRecursos[chaveRecurso]){ 
    mapaRecursos[chaveRecurso].inicial += saldoInicial 
    mapaRecursos[chaveRecurso].baixa += baixa
    mapaRecursos[chaveRecurso].inscricao += inscricao
    
  }senao{
    mapaRecursos[chaveRecurso] = [
      entidadeNome: v.entidadeNome,
      inscricao: inscricao,
      baixa:  baixa,
      inicial: saldoInicial,
      recursoDescricao: v.recursoDescricao,
      tipo: "Despesas", //v.tipo,
      valorAgrupador: v.valorAgrupador
    ]
  }
}

//Consulta o cadastro de Tipos de Receitas extraorc. para obter o Recurso
fonteReceitasExtrasExercicio = Dados.contabilidade.v1.recursos.receitasExtrasExercicio;
filtroReceitasExtrasExercicio = "receitaExtraExercicio.exercicio.ano = $exercicio and receitaExtraExercicio.entidade.id = $entidade"
dadosReceitasExtrasExercicio = fonteReceitasExtrasExercicio.busca(campos: "recurso(numero, descricao), receitaExtraExercicio(receitaExtra(descricao, tipo), exercicio(ano), entidade(id))")
percorrer (dadosReceitasExtrasExercicio) { tipoRec ->
  
  se(mapaTipoDescricao[tipoRec.receitaExtraExercicio.receitaExtra.tipo]){
    mapaTipoDescricao[tipoRec.receitaExtraExercicio.receitaExtra.tipo].put('recurso',tipoRec.recurso.numero)
    mapaTipoDescricao[tipoRec.receitaExtraExercicio.receitaExtra.tipo].put('recursoDescricao',tipoRec.recurso.descricao)
  }
}
//Receitas Extraorçamentárias
fonteArrecadacoesExtraorcamentarias = Dados.contabilidade.v1.receitas.arrecadacoesExtraorcamentarias;
filtroArrecadacoesExtraorcamentarias = "entidade.id = $entidade and exercicio.ano = $exercicio"
dadosArrecadacoesExtraorcamentarias = fonteArrecadacoesExtraorcamentarias.busca(criterio: filtroArrecadacoesExtraorcamentarias,campos: "entidade(id, nome), exercicio(ano), receitaExtraExercicio(id, receitaExtra(id, descricao, tipo)), id, valor, tipoAditivo, arrecadacao(id, data, numeroDocumento, valor, especificacao, tipoConta, tipoClassificacao, situacao, proprietario)")
percorrer (dadosArrecadacoesExtraorcamentarias) { extra ->
  
  descricaoReceita = extra.receitaExtraExercicio.receitaExtra.descricao
  recursoReceita = mapaTipoDescricao[extra.receitaExtraExercicio.receitaExtra.tipo]?.recurso?:""
  recursoDescricaoReceita = mapaTipoDescricao[extra.receitaExtraExercicio.receitaExtra.tipo]?.recursoDescricao?:""
  tipoReceita = mapaTipoDescricao[extra.receitaExtraExercicio.receitaExtra.tipo].tipo
  
  valorAgrupadorBalancete = ""
  se(agrupador == "RECURSO"){ valorAgrupadorBalancete = utilitarios.formatarCampo(mascaraRecurso,(""+recursoReceita))+ " - " + recursoDescricaoReceita}
  se(agrupador == "CLASSIFICACAO"){ valorAgrupadorBalancete = descricaoReceita}
  
  chaveRecurso = [
    entidadeId: extra.entidade.id,
    classificacao: descricaoReceita,
    recursoNumero: recursoReceita
  ];
  
  saldoInicial = 0
  inscricao = 0
  baixa = 0
  
  se(extra.arrecadacao.data.mes < mesinicial){
    saldoInicial = extra.arrecadacao.valor
  }
  se(extra.arrecadacao.data.mes >= mesinicial && extra.arrecadacao.data.mes <= mesfinal){
    inscricao = extra.arrecadacao.valor
  }
  se(tipoReceita == "Receitas" && extra.arrecadacao.data.mes <= mesfinal){
    se(mapaRecursos[chaveRecurso]){ 
      mapaRecursos[chaveRecurso].inicial += saldoInicial
      mapaRecursos[chaveRecurso].inscricao += inscricao
    }senao{      
      mapaRecursos[chaveRecurso] = [
        entidadeNome: extra.entidade.nome,
        inscricao: inscricao,
        baixa:  baixa,
        inicial: saldoInicial,
        recursoDescricao: recursoDescricaoReceita,
        tipo: tipoReceita,
        valorAgrupador: valorAgrupadorBalancete
      ]
    }
  }
}

//Despesas da Receita Extraorçamentaria
mapaDespesas = [:]
fonteClassificacoesDespesasExtras = Dados.contabilidade.v1.recursos.classificacoesDespesasExtras;
filtroClassificacoesDespesasExtras = "recursoVinculo.entidade.id = $entidade and classificacaoDespesaExtra.exercicio.ano = $exercicio"
dadosClassificacoesDespesasExtras = fonteClassificacoesDespesasExtras.busca(criterio: filtroClassificacoesDespesasExtras,campos: "recursoVinculo(valor, recurso(numero, descricao)), classificacaoDespesaExtra(id, entidade(id, nome), exercicio(ano), tipo, despesaExtra(tipo, id, valor, baixa(data)), receitaExtra(descricao, tipo))")

percorrer (dadosClassificacoesDespesasExtras) { despesa ->
  se(despesa.classificacaoDespesaExtra.tipo == "RECEITA_EXTRA"){
    se(mapaTipoDescricao[despesa.classificacaoDespesaExtra.receitaExtra.tipo].tipo == "Receitas"){
      chaveDespesa = [
        id: despesa.classificacaoDespesaExtra.despesaExtra.id
      ];
      
      se(!mapaDespesas[chaveDespesa]){
        mapaDespesas[chaveDespesa] = [
          entidadeId: despesa.classificacaoDespesaExtra.entidade.id,
          entidadeNome: despesa.classificacaoDespesaExtra.entidade.nome,
          classificacao: despesa.classificacaoDespesaExtra.receitaExtra.descricao,
          data: despesa.classificacaoDespesaExtra.despesaExtra.baixa.data,
          mes: despesa.classificacaoDespesaExtra.despesaExtra.baixa.data.mes,
          valor: despesa.classificacaoDespesaExtra.despesaExtra.valor,
          tipo: despesa.classificacaoDespesaExtra.receitaExtra.tipo
        ];
      }
    }
  }
}

//Busca os Recursos da Despesa separadamente e adiciona ao mapaDespesas(Pois na fonte 'recursos.classificacoesDespesasExtras', os recursos estão incorretos)
fonteClassificacoesDespesasExtras = Dados.contabilidade.v1.recursos.despesasExtras;
filtroClassificacoesDespesasExtras = "recursoVinculo.entidade.id = $entidade and despesaExtra.exercicio.ano = $exercicio"
dadosClassificacoesDespesasExtras = fonteClassificacoesDespesasExtras.busca(criterio: filtroClassificacoesDespesasExtras,campos: "recursoVinculo(valor, recurso(numero, descricao)), despesaExtra(tipo, id, valor, baixa(data))")

percorrer (dadosClassificacoesDespesasExtras) { despesa ->
  
  chaveDespesa = [
    id: despesa.despesaExtra.id
  ];
  se(mapaDespesas[chaveDespesa]){
    mapaDespesas[chaveDespesa].put('recursoNumero', despesa.recursoVinculo.recurso.numero)
    mapaDespesas[chaveDespesa].put('recursoDescricao', despesa.recursoVinculo.recurso.descricao)
  }
}

//Atualiza o mapaRecursos com as Despesas das Receitas Extraorc. obtidas
mapaDespesas.each{k, v ->
  //imprimir "$k -> $v"
  se(v.recursoNumero != nulo){
  chaveRecurso = [
    entidadeId: v.entidadeId,
    classificacao: v.classificacao,
    recursoNumero: v?.recursoNumero?:""
  ];
  recursoNumero = v?.recursoNumero?:""
  recursoDescricao = v?.recursoDescricao?:""
  valorAgrupadorBalancete = ""
  se(agrupador == "RECURSO"){ valorAgrupadorBalancete = utilitarios.formatarCampo(mascaraRecurso,(""+recursoNumero))+ " - " + recursoDescricao}
  se(agrupador == "CLASSIFICACAO"){ valorAgrupadorBalancete = v.classificacao}
  
  inicial = 0
  baixa = 0
  
  se(v.mes < mesinicial){
    inicial = v.valor * -1
  }
  se(v.mes >= mesinicial && v.mes <= mesfinal){
    baixa = v.valor
  }
    se(!mapaRecursos[chaveRecurso]){
      mapaRecursos[chaveRecurso] = [
          entidadeNome: v.entidadeNome,
          inscricao: 0,
          baixa:  baixa,
          inicial: inicial,
          recursoDescricao: v.recursoDescricao,
          tipo: mapaTipoDescricao[v.tipo].tipo,
          valorAgrupador: valorAgrupadorBalancete
        ]
    }senao{ 
      mapaRecursos[chaveRecurso].inicial += inicial
      mapaRecursos[chaveRecurso].baixa += baixa
    }
  }
}

//TO DO: Anulações Receitas
/*fonteArrecadacoesExtraorcamentarias = Dados.contabilidade.v1.receitas.anulacoes.arrecadacoesExtraorcamentarias;
filtroArrecadacoesExtraorcamentarias = "entidade.id = $entidade and exercicio.ano = $exercicio"
dadosArrecadacoesExtraorcamentarias = fonteArrecadacoesExtraorcamentarias.busca(criterio: filtroArrecadacoesExtraorcamentarias,campos: "id, valor")
percorrer (dadosArrecadacoesExtraorcamentarias) { anula ->
}*/

//Insere na fonte
mapaRecursos.each{ k, v->
  imprimir "$k -> $v"
  
  se(tipoParametro == "" || v.tipo == mapaTipoParametro[tipoParametro]?.descricao){
    fonte.inserirLinha([
      entidadeId: k.entidadeId,
      entidadeNome: v.entidadeNome,
      classificacao: k.classificacao,
      recursoNumero: utilitarios.formatarCampo(mascaraRecurso,(""+k.recursoNumero)),
      recursoDescricao: v.recursoDescricao,
      inicial: v.inicial,
      inscricao: v.inscricao,
      baixa: v.baixa,
      tipo: v.tipo,
      descAgrupador: mapaAgrupador[agrupador].descricao,
      valorAgrupador: v.valorAgrupador
    ]);
  }
  
}

retornar fonte;
