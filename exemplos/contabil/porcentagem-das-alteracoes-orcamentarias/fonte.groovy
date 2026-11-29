esquema = [
dataSancao: Esquema.data,
decretoNumero:Esquema.caracter,
decretoTexto: Esquema.caracter,
tipoMovimentacao: Esquema.caracter,
natureza: Esquema.inteiro,
valorDecreto: Esquema.numero,
valorPrevisto:Esquema.numero
]

listacampos = []

fonte = Dados.dinamico.v2.novo(esquema);

exercicio = parametros.exercicio?.valor?:"";
dataInicial = parametros.dataInicial.valor;
dataFinal = parametros.dataFinal.valor;
p_origens = parametros.p_origens?.selecionados?.valor?:"";
tipoCredito = parametros.tipoCredito?.selecionados?.valor?:"";

/*
dataInicial = dataInicial.formatar("yyyy-MM-dd")
dataFinal = dataFinal.formatar("yyyy-MM-dd")
*/
/*
se(p_origens){
  p_origens = ("" + p_origens).expressao(~/[\[\]]/).substituirPor('');
}*/
imprimir "p_origens: $p_origens -- ${p_origens.getClass()}"

//Datas.data(2023,01,01),Datas.data(2023,02,28)

util = importar("sigein_util_contabil_r")
dados= util.getAlteracoesOrcamentarias(0,exercicio,dataInicial,dataFinal)
//imprimir dados
mapaDecreto = [:]
percorrer(dados){item ->
  se(item.descricaoOrigem in (p_origens) && item.via in (tipoCredito) && item.tipoMovimentacao == 'SUBTRAIR' /*&& item.natureza.subTexto(0, 2) != '31'*/){
    chave =  [item.decretoNumero,
              item.tipoMovimentacao,
             item.dataSancao]
    se(!mapaDecreto[chave]){
      

      mapaDecreto[chave] = [        
        valorPrevisto: "",
        dataSancao: item.dataSancao,
        decretoTexto: item.decretoTexto,
        decretoNumero: item.decretoNumero,   
        tipoMovimentacao: item.tipoMovimentacao,   
        natureza: "",
        valorDecreto: item.valor
      ]
    }senao{
      mapaDecreto[chave].valorPrevisto += "";
      mapaDecreto[chave].valorDecreto +=  item.valor
      
    }
  }
}

 valorPrevisto = 0
 mapaOrçamento = [:]
  fonteRecursosDespesas = Dados.contabilidade.v1.loa.recursosDespesas;
  filtroRecursosDespesas = "despesa.loa.exercicio.ano = $exercicio"
  dadosRecursosDespesas = fonteRecursosDespesas.busca(criterio: filtroRecursosDespesas,campos: "despesa.loa.id,despesa.loa.exercicio.ano,exercicio(ano), detalhe(valor)")
// imprimir "fonteRecursosDespesas: $fonteRecursosDespesas"
  percorrer (dadosRecursosDespesas) { it ->
    valorPrevisto += it.detalhe.valor

  }
    

mapaDecreto.each{k,v -> 
 imprimir "$k -> $v"
  
  fonte.inserirLinha([
    dataSancao:  v.dataSancao,
    decretoTexto: v.decretoTexto,
    decretoNumero: v?.decretoNumero?:0,
    tipoMovimentacao: v?.tipoMovimentacao?:0,
    natureza: v?.natureza?:0,
    valorDecreto: v?.valorDecreto?:0,
    valorPrevisto: valorPrevisto
  ]);
}

retornar fonte;