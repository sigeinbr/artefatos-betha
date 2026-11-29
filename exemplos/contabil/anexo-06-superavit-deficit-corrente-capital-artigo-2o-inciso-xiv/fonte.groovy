utilitarios = Scripts.utilitarios_contabil_cloud.importar()
def siaficIdentificacao = utilitarios.siaficIdentificacao()

/*
PARAMETROS
*/
//

p_exercicio = parametros.exercicio.valor;
p_mesFim = parametros.mes.valor;
p_mesFim = Integer.valueOf(p_mesFim);
demonstracaoNivel = 2;
consolidado = parametros.consolidado.valor;
entidade = parametros.entidade?.valor?:"";
assinatura = parametros.assinatura?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

entidadesNomes = "";
se(consolidado == "N" && entidade != ""){
  entid = Dados.contabilidade.v1.entidades
  percorrer(entid.busca(campos:"nome",criterio:"id in ($entidade)")){ e -> 
    imprimir e
    se(entidadesNomes.tamanho > 0){entidadesNomes +=" / "}senao{ entidadesNomes += "Entidades: "}
    entidadesNomes+= e.nome.maiusculo;
  }
}senao{
  entidadesNomes = "Consolidado"
}
/*
FIM DOS PARÂMETROS
*/

/*
DECLARANDO ESQUEMA 
*/
esquema = [
  listaReceitasCorrentes : Esquema.lista(Esquema.objeto([
    numeroNatureza : Esquema.caracter,
    descricaoNatureza : Esquema.caracter,
    valorPrevisao : Esquema.numero,
    valorPrevisaoAtualizada : Esquema.numero,
    valorRealizado : Esquema.numero,
    saldoTotalReceita : Esquema.numero
  ])),
  listaReceitasCapital : Esquema.lista(Esquema.objeto([
    numeroNatureza : Esquema.caracter,
    descricaoNatureza : Esquema.caracter,
    valorPrevisao : Esquema.numero,
    valorPrevisaoAtualizada : Esquema.numero,
    valorRealizado : Esquema.numero,
    saldoTotalReceita : Esquema.numero
  ])),
  listaDespesasCorrentes : Esquema.lista(Esquema.objeto([
    numeroNatureza : Esquema.caracter,
    descricaoNatureza : Esquema.caracter,
    dotacaoInicial : Esquema.numero,
    dotacaoAtualizada : Esquema.numero,
    valorEmpenhado : Esquema.numero,
    valorLiquidado : Esquema.numero,
    valorPago : Esquema.numero
  ])),
  listaDespesasCapital : Esquema.lista(Esquema.objeto([
    numeroNatureza : Esquema.caracter,
    descricaoNatureza : Esquema.caracter,
    dotacaoInicial : Esquema.numero,
    dotacaoAtualizada : Esquema.numero,
    valorEmpenhado : Esquema.numero,
    valorLiquidado : Esquema.numero,
    valorPago : Esquema.numero
  ])),
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ])),
  resumoDespesaCorrenteDescricao : Esquema.caracter,
  resumoDespesaCorrenteValor : Esquema.numero,
  resumoDespesaCapitalDescricao :  Esquema.caracter,
  resumoDespesaCapitalValor :  Esquema.numero,
  resumoReceitaCorrenteDescricao : Esquema.caracter,
  resumoReceitaCorrenteValor : Esquema.numero,
  resumoReceitaCapitalDescricao :  Esquema.caracter,
  resumoReceitaCapitalValor :  Esquema.numero,
  entidadesNomes : Esquema.caracter,
  ehSuperavitCapital : Esquema.caracter,
  ehSuperavitCorrente : Esquema.caracter,
  ehSuperavit : Esquema.caracter,
  superavitCapital : Esquema.numero,
  superavitCorrente : Esquema.numero,
  deficitCapital : Esquema.numero,
  deficitCorrente : Esquema.numero,
  superavit : Esquema.numero,
  deficit : Esquema.numero,
  valorFinalReceitas  : Esquema.numero,
  valorFinalDespesas  : Esquema.numero,
  totalReceitasCorrentes : Esquema.numero,
  totalReceitasCapital   : Esquema.numero,
  totalDespesasCorrentes : Esquema.numero,
  totalDespesasCapital   : Esquema.numero,
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)			
/**/
/*
VARIAVEIS SUBTOTAL RECEITA
*/
subTotalReceitaPrevisao = 0.0;
subTotalReceitaPrevisaoAtualizada = 0.0;
subTotalReceitaRealizada = 0.0;
subTotalReceitaSaldo = 0.0;
/*
FIM DAS VARIAVEIS
*/

// total quadro listaQuadroRestosNaoProcessados
totalRestosPagarNaoProcessadosEmExerciciosAnteriores = 0.0;
totalRestosPagarNaoProcessadosInscritosEm31Dezembro = 0.0;
totalRestosPagarNaoProcessadosLiquidados = 0.0;
totalRestosPagarNaoProcessadosPagos = 0.0;
totalRestosPagarNaoProcessadosCancelados = 0.0;
totalRestosPagarNaoProcessadosSaldoRestoNaoProcessado = 0.0;

//
totalRestosPagarNaoProcessadosLiquidadosInscritosEmExerciciosAnteriores = 0.0;
totalRestosPagarNaoProcessadosLiquidadosInscritosEm31Dezembro = 0.0;
totalRestosPagarNaoProcessadosLiquidadosPagos = 0.0;
totalRestosPagarNaoProcessadosLiquidadosCancelados = 0.0;
totalRestosPagarNaoProcessadosLiquidadosSaldoRPProcessados = 0.0;


/*
FIM 
*/
/*
QUADRO RECEITA ORÇAMENTÁRIA
*/

// Cria o mapa que ficarão salvos os dados a serem inseridos
mapaReceitas = [:];

// Configuração dos filtros da busca 
se(consolidado == "S"){
  criteriosReceitas = "exercicio.ano = $p_exercicio" + 
    " and mes <= $p_mesFim"; 
}senao{
  criteriosReceitas = "exercicio.ano = $p_exercicio and entidade.id in ($entidade)" + 
    " and mes <= $p_mesFim"; 
}

// Lista os campos necessários no retorno da busca
camposReceitas = "receita.natureza(numero, descricao, tipo, nivel), valorPrevisto, valorAlteracao, valorRealizado, deducaoExercicio.deducaoReceita.descricao, recurso(numero, descricao), mes, entidade(id, nome), naturezaNivel1(id,numero, descricao, tipo), naturezaNivel2(id,numero, descricao, tipo), naturezaNivel3(id,numero, descricao, tipo), recurso.marcadores, receita.marcadores,";
camposReceitas += "naturezaNivel4(id,numero, descricao, tipo),naturezaNivel5(id,numero, descricao, tipo),naturezaNivel6(id,numero, descricao, tipo),naturezaNivel7(id,numero, descricao, tipo),naturezaNivel8(id,numero, descricao, tipo),naturezaNivel9(id,numero, descricao, tipo),naturezaNivel10(id,numero, descricao, tipo)"

// Faz a ordenação do resultado da busca
ordenacaoReceitas = "receita.natureza.numero asc, deducaoExercicio.id desc, recurso.id asc";

// Faz a busca propriamente dita
bReceitas = Dados.contabilidade
.v1
.movimentacaoBalanceteMensalReceita
.busca(criterio: criteriosReceitas,
       campos: camposReceitas,
       ordenacao: ordenacaoReceitas);

// codInstituicao  = 1;  
// codPlanilha     = 1;

// Loop com os dados retornados pela busca
percorrer(bReceitas){ bR ->
  // geraOperacaoCredito = "true";
  // regra para não gerar dentro do quadro de receitas valor para as mascaras de natureza da receita 211101,211406,212201,212307
  
  // Percorre cada nível da linha do balancete da receita
  //percorrer(de: 1, ate: 3) { i -> // alterado para funcionar no segundo nível conforme conversar com allan
  percorrer(de: 1, ate: demonstracaoNivel) { i ->
    // verifica se o registro em questão vai gerar valor para a linha Operação de Crédito
    // continuar a geração das linhas
    se(i == 1) {
      se(bR.naturezaNivel1.id == 0){
        continuar();
      }senao{
        switch(bR.naturezaNivel1.numero != nulo){     
          case(bR.naturezaNivel1.numero.subTexto(0,1) == "1") : descNatureza = "Receitas Correntes"  
          break         
          case(bR.naturezaNivel1.numero.subTexto(0,1) == "2") : descNatureza = "Receitas de Capital"  
          break   
          default:
            descNatureza = "Receitas Correntes"
        }
      }
      numeroNatureza = bR.naturezaNivel1.numero; 
      subTotalReceitaPrevisao = subTotalReceitaPrevisao + bR.valorPrevisto;
      subTotalReceitaPrevisaoAtualizada = subTotalReceitaPrevisaoAtualizada + (bR.valorAlteracao +  bR.valorPrevisto);
      subTotalReceitaRealizada = subTotalReceitaRealizada + bR.valorRealizado;
      subTotalReceitaSaldo =  subTotalReceitaSaldo + (bR.valorRealizado - (bR.valorAlteracao +  bR.valorPrevisto));
    }
    se(i == 2 ) {
      se(bR.naturezaNivel2.id == 0){continuar();}senao{numeroNatureza = bR.naturezaNivel2.numero; descNatureza   = Caracteres.repetir(" ", 2) + bR.naturezaNivel2.descricao; }
    }
    // Calcula os valores necessários
    valorPrevisao = bR.valorPrevisto;
    valorAlteracao = bR.valorAlteracao;
    valorReceitas = bR.valorRealizado;
    valorPrevisaoAtualizada = 0.0; // zerando a variavel a cada passada
    valorPrevisaoAtualizada = (valorPrevisao + valorAlteracao);
    
    // Cria o agrupador do mapa
    grupo = [
      numeroNatureza: numeroNatureza,
      descricaoNatureza: descNatureza
    ]; 
    
    // Trata os valores do grupo, esperando primeira ocorrência
    se(mapaReceitas[grupo]) {
      mapaReceitas[grupo] = [
        descNatureza: descNatureza,
        valorPrevisao: mapaReceitas[grupo].valorPrevisao + valorPrevisao,
        valorPrevisaoAtualizada : mapaReceitas[grupo].valorPrevisaoAtualizada  + valorPrevisaoAtualizada,
        valorRealizado: mapaReceitas[grupo].valorRealizado + valorReceitas
      ];
    } senao {
      mapaReceitas[grupo] = [
        descNatureza: descNatureza,
        valorPrevisao: valorPrevisao,
        valorPrevisaoAtualizada : valorPrevisaoAtualizada,
        valorRealizado: valorReceitas
      ];    
    }  
  }
  
  /*
FIM DO QUADRO
*/
  
}


// FIM DOS TOTALIZADORES


// LISTA DO QUADRO DE RECEITAS ORÇAMENTÁRIAS 

listaReceitasCorrentes = [];
listaReceitasCapital = [];

// Escreve os valores deduzidos no .csv
mapaReceitas.each{ k, v ->
  se(v.valorRealizado > 0){
    se(k.numeroNatureza.subTexto(0,1) == "1"){
      listaReceitasCorrentes << [
        numeroNatureza : k.numeroNatureza ,
        descricaoNatureza : k.descricaoNatureza , 
        valorPrevisao : v.valorPrevisao ,
        valorPrevisaoAtualizada : v.valorPrevisaoAtualizada ,
        valorRealizado : v.valorRealizado
      ];	
    }senao{
      listaReceitasCapital << [
        numeroNatureza : k.numeroNatureza ,
        descricaoNatureza : k.descricaoNatureza , 
        valorPrevisao : v.valorPrevisao ,
        valorPrevisaoAtualizada : v.valorPrevisaoAtualizada ,
        valorRealizado : v.valorRealizado
      ];
    }
  }
}

resumoReceitaCorrenteDescricao = ""
resumoReceitaCorrenteValor = 0.0
resumoReceitaCapitalDescricao = ""
resumoReceitaCapitalValor = 0.0;

se(listaReceitasCorrentes.size() > 0){ 
  resumoReceitaCorrenteDescricao = listaReceitasCorrentes[0].descricaoNatureza;
  resumoReceitaCorrenteValor = listaReceitasCorrentes[0].valorRealizado;
}

se(listaReceitasCapital.size() > 0){ 
  resumoReceitaCapitalDescricao = listaReceitasCapital[0].descricaoNatureza;
  resumoReceitaCapitalValor = listaReceitasCapital[0].valorRealizado;
}



/*
FIM DO QUADRO DE RECEITAS ORÇAMENTÁRIAS
*/  

/*
QUADRO DAS DESPESAS ORCAMENTARIAS 
*/
// Cria o mapa que ficarão salvos os dados a serem inseridos
mapaDespesas = [:];
// Configuração dos filtros da busca 
se(consolidado == "S"){
  criteriosDespesas = "exercicio.ano = $p_exercicio and mes <= $p_mesFim" 
}senao{
  criteriosDespesas = "exercicio.ano = $p_exercicio and entidade.id in ($entidade) and mes <= $p_mesFim" 
}

// Cria variável organizando a ordenação da busca na fonte de balancete de despesa
//ordenacaoBalDespesa = "entidade.id, despesa.organograma.numero, despesa.funcao.numero, despesa.subfuncao.numero, despesa.programa.numero, despesa.acao.numero, despesa.natureza.numero,  recurso.numero asc";
ordenacaoBalDespesa = "despesa.natureza.numero asc";
// Campos que serão lidos do balancete de despesas
camposBalDespesa = "entidade.nome,empenho.numeroCadastro.numero,despesa.numero, despesa.organograma(numero, descricao), despesa.funcao(numero, descricao), despesa.subfuncao(numero, descricao), despesa.programa(numero, descricao), despesa.acao(numero, descricao), despesa.natureza(numero, descricao), recurso(numero, descricao), valorPrevisto, valorAlteracao, valorBloqueado, valorEmpenhado, valorEmLiquidado, valorLiquidado, valorPago, mes, tipoRegistro, despesa.natureza.nivel, naturezaNivel1(id,numero, nivel, descricao), naturezaNivel2(id,numero, nivel, descricao), empenho.marcadores, recurso.marcadores, despesa.marcadores, empenho.natureza(numero,nivel), empenho.entidade.nome, empenho.exercicio.ano, empenho(data, valor, numero)";
// Objeto de busca na fonte de balancetes de despesa
movimentacaoDespesa = Dados.contabilidade
.v1
.movimentacaoBalanceteMensalDespesa
.busca(criterio: criteriosDespesas, 
       campos: camposBalDespesa,
       ordenacao: ordenacaoBalDespesa);

// variaveis par ao subtotal da despesa
subTotalDespesaDotacaoInicial = 0.0;
subTotalDespesaDotacaoAtualizada = 0.0;
subTotalDespesaEmpenhada = 0.0;
subTotalDespesaLiquidada = 0.0;
subTotalDespesaPaga = 0.0;
subTotalDespesaSaldoDotacao = 0.0;

percorrer(movimentacaoDespesa){ mD ->
  
  numeroSubfuncao = mD.despesa.subfuncao.numero;      
  valorDotacaoInicial = mD.valorPrevisto?:0.0;
  valorDotacaoAtualizada = (mD.valorPrevisto + mD.valorAlteracao)?:0.0; 
  valorEmpenhado = mD.valorEmpenhado?:0.0;
  valorLiquidado = mD.valorLiquidado?:0.0;
  valorPago = mD.valorPago?:0.0;
  despesaFuncao =  mD.despesa.funcao.numero; 
  despesaSubFuncao = mD.despesa.subfuncao.numero; 
  
  
  // GERA DADOS PARA O RESERVA DE CONTIGENCIA OU RESERVA DO RPPS
  
  
  // FIM DAS RESERVAS 
  
  
  // Feito dessa maneira para possibilitar gerar os níveis sintéticos para analise.
  percorrer(de: 1, ate: 2){ i ->
    // verifica se o registro em questão vai gerar valor para a linha Operação de Crédito
    // se(geraAmortizacaoDivida == "false" || mD.naturezaNivel1.numero.subTexto(0,1) == "9"){parar();}
    
    se(i == 1) {
      se(mD.naturezaNivel1.id == 0){
        continuar();
      }senao{
        switch(mD.naturezaNivel1.numero != nulo){     
          case(mD.naturezaNivel1.numero.subTexto(0,1) == "3") : descNatureza = "DESPESAS CORRENTES"  
          break         
          case(mD.naturezaNivel1.numero.subTexto(0,1) == "4") : descNatureza = "DESPESAS DE CAPITAL"  
          break   
          default:
            descNatureza = "RESERVA DE CONTINGÊNCIA"
        }
      }
      numeroNatureza = mD.naturezaNivel1.numero; 
      // alimentando as variaveis do subtotal do quadro de despesas 
      subTotalDespesaDotacaoInicial = subTotalDespesaDotacaoInicial + valorDotacaoInicial;
      subTotalDespesaDotacaoAtualizada = subTotalDespesaDotacaoAtualizada + valorDotacaoAtualizada;
      subTotalDespesaEmpenhada = subTotalDespesaEmpenhada + valorEmpenhado;
      subTotalDespesaLiquidada =  subTotalDespesaLiquidada + valorLiquidado;
      subTotalDespesaPaga = subTotalDespesaPaga + valorPago;
      subTotalDespesaSaldoDotacao = subTotalDespesaSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);
    }
    se(i == 2) {
      se(mD.naturezaNivel2.id == 0){continuar();}senao{numeroNatureza = mD.naturezaNivel2.numero; descNatureza = Caracteres.repetir(" ", 2) + mD.naturezaNivel2.descricao;}
    } 
    
    grupo = [
      numeroNatureza : numeroNatureza,
      descricaoNatureza : descNatureza
    ];
    
    // Atribui o valor e incremenda os dados do grupo
    se(mapaDespesas[grupo]){
      mapaDespesas[grupo] = [
        dotacaoInicial : mapaDespesas[grupo].dotacaoInicial + valorDotacaoInicial,
        dotacaoAtualizada: mapaDespesas[grupo].dotacaoAtualizada + valorDotacaoAtualizada,
        despesasEmpenhadas: mapaDespesas[grupo].despesasEmpenhadas + valorEmpenhado,
        despesasLiquidadas: mapaDespesas[grupo].despesasLiquidadas + valorLiquidado,
        despesasPagas: mapaDespesas[grupo].despesasPagas + valorPago
      ];     
    }senao{
      mapaDespesas[grupo] = [
        dotacaoInicial : valorDotacaoInicial,
        dotacaoAtualizada: valorDotacaoAtualizada,
        despesasEmpenhadas: valorEmpenhado,
        despesasLiquidadas: valorLiquidado,
        despesasPagas: valorPago
      ];
    }  
  }
  
  // setando zero para as variaveis de valores
  valorDotacaoInicial = 0.0;
  valorDotacaoAtualizada = 0.0;
  valorEmpenhado = 0.0;
  valorLiquidado = 0.0;
  valorPago = 0.0;
}



// listar o mapa 
listaDespesasCorrentes = [];
listaDespesasCapital = [];

mapaDespesas.each{ k,v -> 
  se(v.despesasEmpenhadas > 0){
    se(k.numeroNatureza.subTexto(0,1) == "3"){
      listaDespesasCorrentes << [
        numeroNatureza : k.numeroNatureza,
        descricaoNatureza : k.descricaoNatureza,
        dotacaoInicial : v.dotacaoInicial,
        dotacaoAtualizada : v.dotacaoAtualizada,
        valorEmpenhado : v.despesasEmpenhadas,
        valorLiquidado : v.despesasLiquidadas,
        valorPago : v.despesasPagas
      ];
    }senao{
      listaDespesasCapital << [
        numeroNatureza : k.numeroNatureza,
        descricaoNatureza : k.descricaoNatureza,
        dotacaoInicial : v.dotacaoInicial,
        dotacaoAtualizada : v.dotacaoAtualizada,
        valorEmpenhado : v.despesasEmpenhadas,
        valorLiquidado : v.despesasLiquidadas,
        valorPago : v.despesasPagas
      ];	
    }
  }
}

resumoDespesaCorrenteDescricao = "";
resumoDespesaCorrenteValor = 0.0;
resumoDespesaCapitalDescricao = "";
resumoDespesaCapitalValor = 0.0;

se(listaDespesasCorrentes.size() > 0){
  resumoDespesaCorrenteDescricao =  listaDespesasCorrentes[0].descricaoNatureza;
  resumoDespesaCorrenteValor = listaDespesasCorrentes[0].valorEmpenhado;
}

se(listaDespesasCapital.size() > 0 ){
  resumoDespesaCapitalDescricao =  listaDespesasCapital[0].descricaoNatureza;
  resumoDespesaCapitalValor = listaDespesasCapital[0].valorEmpenhado;
}

ehSuperavitCapital = "true";
ehSuperavitCorrente = "true";
ehSuperavit = "true";
superavitCapital = 0.0;
superavitCorrente = 0.0;
deficitCapital = 0.0;
deficitCorrente = 0.0;
superavit = 0.0
deficit = 0.0;
valorFinalReceitas = 0.0;
valorFinalDespesas = 0.0;
totalReceitasCorrentes = 0.0;
totalReceitasCapital =   0.0;
totalDespesasCorrentes = 0.0;
totalDespesasCapital =   0.0;

imprimir "resumoReceitaCapitalValor >> " + resumoReceitaCapitalValor
imprimir "resumoDespesaCapitalValor >> " + resumoDespesaCapitalValor

se(resumoReceitaCapitalValor == 0.0 && resumoDespesaCapitalValor == 0.0){
  deficitCorrente = 0.0;
  superavitCorrente = 0.0;
}senao{
  se(resumoReceitaCapitalValor < resumoDespesaCapitalValor){ 
    ehSuperavitCapital = "false"; 
    deficitCapital = resumoDespesaCapitalValor - resumoReceitaCapitalValor;
  }senao{  
    superavitCapital = resumoReceitaCapitalValor - resumoDespesaCapitalValor;
  }
}

se(resumoReceitaCorrenteValor == 0.0 && resumoDespesaCorrenteValor == 0.0){
  deficitCorrente = 0.0;
  superavitCorrente = 0.0;
}senao{
  se(resumoReceitaCorrenteValor < resumoDespesaCorrenteValor){
    ehSuperavitCorrente = "false";
    deficitCorrente = resumoDespesaCorrenteValor - resumoReceitaCorrenteValor;	
  }senao{
    superavitCorrente = resumoReceitaCorrenteValor - resumoDespesaCorrenteValor;	
  }
}


// TOTAL COM SUPERAVIT / DEFICIT 

totalReceitasCorrentes = (resumoReceitaCorrenteValor + deficitCorrente)
totalReceitasCapital   = (resumoReceitaCapitalValor + deficitCapital)

imprimir "resumoDespesaCapitalValor >> $resumoDespesaCapitalValor | superavitCapital >> $superavitCapital)"

totalDespesasCorrentes = (resumoDespesaCorrenteValor + superavitCorrente)
totalDespesasCapital   = (resumoDespesaCapitalValor + superavitCapital)
valorTotalReceitas     = resumoReceitaCorrenteValor +  resumoReceitaCapitalValor;
valorTotalDespesas     = resumoDespesaCorrenteValor +  resumoDespesaCapitalValor;


se(valorTotalReceitas == 0.0 && valorTotalDespesas == 0.0){
  deficit = 0.0;
  superavit = 0.0;
}senao{
  se(valorTotalReceitas < valorTotalDespesas){
    ehSuperavit = "false" ;  
    deficit = valorTotalDespesas - valorTotalReceitas;
  }senao{   
    superavit = valorTotalReceitas - valorTotalDespesas;
  }
}

valorFinalReceitas = ( valorTotalReceitas + deficit );
valorFinalDespesas = ( valorTotalDespesas + superavit );

/*
FIM DO QUADRO DAS DESPESAS
*/


//retornar os dados para o relatório  

fonte.inserirLinha([
  listaReceitasCorrentes : listaReceitasCorrentes,
  listaReceitasCapital : listaReceitasCapital,
  listaDespesasCorrentes : listaDespesasCorrentes,
  listaDespesasCapital : listaDespesasCapital,
  entidadesNomes : entidadesNomes,
  resumoReceitaCorrenteDescricao : resumoReceitaCorrenteDescricao,
  resumoReceitaCorrenteValor : resumoReceitaCorrenteValor,
  resumoReceitaCapitalDescricao : resumoReceitaCapitalDescricao,
  resumoReceitaCapitalValor : resumoReceitaCapitalValor,
  resumoDespesaCorrenteDescricao : resumoDespesaCorrenteDescricao,
  resumoDespesaCorrenteValor : resumoDespesaCorrenteValor,
  resumoDespesaCapitalDescricao : resumoDespesaCapitalDescricao,
  resumoDespesaCapitalValor: resumoDespesaCapitalValor,
  ehSuperavitCapital : ehSuperavitCapital,
  ehSuperavitCorrente : ehSuperavitCorrente,
  ehSuperavit : ehSuperavit,
  superavitCapital : superavitCapital,
  superavitCorrente : superavitCorrente,
  deficitCapital : deficitCapital,
  deficitCorrente : deficitCorrente,
  superavit : superavit,
  deficit : deficit,
  valorFinalReceitas : valorFinalReceitas,
  valorFinalDespesas : valorFinalDespesas,
  totalReceitasCorrentes : totalReceitasCorrentes,
  totalReceitasCapital   : totalReceitasCapital,
  totalDespesasCorrentes : totalDespesasCorrentes,
  totalDespesasCapital   : totalDespesasCapital,
  entidadesNomes : entidadesNomes,
  listaAssinaturas : listaAssinaturas, 
  siaficIdentificacao: siaficIdentificacao
]);



retornar fonte




