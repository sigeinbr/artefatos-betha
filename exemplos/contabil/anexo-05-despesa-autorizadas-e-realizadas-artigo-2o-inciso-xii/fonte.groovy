utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  entidadeDespesa: Esquema.caracter,
  numOrgao: Esquema.caracter,
  descOrgao: Esquema.caracter,
  numUnidade: Esquema.caracter,
  descUnidade: Esquema.caracter,
  numFuncao: Esquema.caracter,
  descFuncao: Esquema.caracter,
  numSubFuncao: Esquema.caracter,
  descSubFuncao: Esquema.caracter,
  numPrograma: Esquema.caracter,
  descPrograma: Esquema.caracter,
  numAcao: Esquema.caracter,
  descAcao: Esquema.caracter,
  numDespesa: Esquema.caracter,
  numNatureza: Esquema.caracter,
  descNatureza: Esquema.caracter,
  numRecurso: Esquema.caracter,
  descRecurso: Esquema.caracter,
  valorPrevisto: Esquema.numero,
  valorAlteracao: Esquema.numero,
  valorBloqueado: Esquema.numero,
  valorEmpenhado: Esquema.numero,
  valorEmLiquidado: Esquema.numero,
  valorLiquidado: Esquema.numero,
  valorPago: Esquema.numero,
  creditoOrcado: Esquema.numero,
  creditoSuplementado: Esquema.numero,
  creditoAnulado: Esquema.numero,
  creditoTotal: Esquema.numero,
  despesaInicioPeriodo: Esquema.numero,
  despesaFimPeriodo: Esquema.numero,
  despesaInicioPeriodoEmpenhado: Esquema.numero,
  despesaFimPeriodoEmpenhado: Esquema.numero,
  valorPeriodo: Esquema.numero, 
  valorPeriodoEmpenhado: Esquema.numero,
  saldo: Esquema.numero,
  saldoEmpenhar: Esquema.numero,
  nivel: Esquema.caracter,
  nivelDespesa: Esquema.caracter,
  mesInicio : Esquema.caracter,
  mesFim : Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                               cpf: Esquema.caracter,
                                               funcao: Esquema.caracter,
                                               complemento: Esquema.caracter ]),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

p_entidadeId  = parametros.p_entidadeId?.valor?:nulo;
p_exercicio   = parametros.p_exercicio.valor;
p_tipoPeriodo   = parametros.p_tipoPeriodo.selecionado.valor;
p_periodo     = parametros.p_periodo.valor?:nulo;
p_despesa     = parametros.p_despesa.valor?:nulo;
p_nivelElemento = parametros.p_nivelElemento.valor?:nulo;
p_recurso     = parametros.p_recurso?.valor?:nulo; 
p_organograma = parametros.p_organograma?.valor?:nulo;
p_funcao    = parametros.p_funcao?.valor?:nulo;
p_subfuncao   = parametros.p_subFuncao?.valor?:nulo;
p_programa    = parametros.p_programa?.valor?:nulo;
p_acao      = parametros.p_acao?.valor?:nulo;
p_assinantes = parametros.p_assinantes?.valor?:nulo;
p_num_despesa = parametros.p_num_despesa?.valor?:nulo;
p_marcador = parametros.p_marcador?.selecionados?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

// LISTA ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinantes,
                          					 false, 
       										 ordemAcertividadeAssinatura,
                                             criterioRegex)	

// Lógica para calcular a vigência do período
se(p_tipoPeriodo == "M") {
  mesInicio = p_periodo;
  mesFim  = p_periodo; 
  
  se(!mesInicio) { mesInicio = 1;}
  se(!mesFim) { mesFim  = 12;}
  
} senao {
  se(p_tipoPeriodo == "B") { auxPeriodo = 2; }     
  mesInicio = auxPeriodo * (p_periodo - 1) + 1;
  mesFim  = (p_periodo * auxPeriodo);   
}


configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma 	   = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
								

mapaBalanceteDespesa = [:];

criteriosBalDespesa = "exercicio.ano = $p_exercicio" +
                      " and mes <= $mesFim";

se(p_entidadeId) { 
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and entidade.id in ($p_entidadeId)"; 
}senao{
  
  //consolidado adiciona as entidades no WHERE devido performance na utilização do Limit  
  entidadesConsolidada = nulo;
  percorrer(Dados.contabilidade.v1.entidades.busca(campos: "id")){ entidade ->
    if(indice == 0){
         entidadesConsolidada = "$entidade.id"; 
      } else {
         entidadesConsolidada += ",$entidade.id"; 
      }        
  }  
  se (entidadesConsolidada){
    criteriosBalDespesa += " and entidade.id in ($entidadesConsolidada)";   
  }  
}

se(p_recurso) { 
  p_recurso = ("" + p_recurso).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and recurso.id in ($p_recurso)"; 
}

se(p_organograma) {
  criteriosBalDespesa += " and (";

  p_organograma = Caracteres.dividir(p_organograma, ~/\,/); 

  percorrer(p_organograma) {
    o = ( "" + item).expressao(~/(0+$)/).substituirPor("");
    se(indice == 0){
      criteriosBalDespesa += "despesa.organograma.numero like '$o%'"; 
    } senao {
      criteriosBalDespesa +=" or despesa.organograma.numero like '$o%'"; 
    }    
  }
  criteriosBalDespesa += ")";
}

se(p_funcao) {
  p_funcao = ("" + p_funcao).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and despesa.funcao.id in ($p_funcao)";  
}

se(p_subfuncao) {
  p_subfuncao = ("" + p_subfuncao).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and despesa.subfuncao.id in ($p_subfuncao)";    
}

se(p_programa) {
  p_programa = ("" + p_programa).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and despesa.programa.id in ($p_programa)";    
}

se(p_acao) {
  p_acao = ("" + p_acao).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and despesa.acao.id in ($p_acao)";    
}

se(p_num_despesa) {
  p_num_despesa = ("" + p_num_despesa).expressao(~/[\[\]\"]/).substituirPor("");
  criteriosBalDespesa += " and despesa.numero in ($p_num_despesa)";    
}

auxConfiguracaoOrganograma = ""

ordenacaoBalDespesa = "entidade.id, despesa.organograma.numero, despesa.funcao.numero, despesa.subfuncao.numero, despesa.programa.numero, despesa.acao.numero, despesa.natureza.numero,  recurso.numero asc";
camposBalDespesa = "empenho.numeroCadastro.numero,despesa(id,marcadores,numero),recurso.marcadores,empenho.marcadores,entidade.nome, despesa.organograma(numero, descricao, configuracao.id), despesa.funcao(numero, descricao),"
camposBalDespesa += "despesa.subfuncao(numero, descricao), despesa.programa(numero, descricao), despesa.acao(numero, descricao), despesa.natureza(numero, descricao), recurso(numero, descricao), valorPrevisto, valorAlteracao, valorBloqueado, valorEmpenhado, valorEmLiquidado, valorLiquidado, valorPago, mes, tipoRegistro, despesa.natureza.nivel, naturezaNivel3(numero, nivel, descricao), naturezaNivel4(numero, nivel, descricao), naturezaNivel5(numero, nivel, descricao), naturezaNivel6(numero, nivel, descricao), naturezaNivel7(numero, nivel, descricao), naturezaNivel8(numero, nivel,descricao),despesa.organograma.organogramaPai(numero,descricao)";

movimentacaoDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa.busca(criterio: criteriosBalDespesa, campos: camposBalDespesa, ordenacao: ordenacaoBalDespesa);

percorrer(movimentacaoDespesa) { bDespesa ->

existeMarcadorExecucao = "false";
existeMarcadorOrcamento = "false";
marcadoresRegistroOrcamento = "";
marcadoresRegistroExecucao = "";

se(p_marcador){

	// pega marcador do da despesa ou do recurso  
	marcadoresRegistroOrcamento = bDespesa.despesa.marcadores?:"";
	se(marcadoresRegistroOrcamento == "") { marcadoresRegistroOrcamento = bDespesa.recurso.marcadores?:"";}
	// marcadores da execução 
	marcadoresRegistroExecucao = bDespesa.empenho.marcadores?:"";

	// se não tiver marcador continua
	se(marcadoresRegistroOrcamento == "" && marcadoresRegistroExecucao == ""){
	    continuar();
	}senao{

	  	// verificar se os marcadores que estão no parâmetro, estão disponiveis no cadastro da despesa ou do recurso para a parte do orcamento
		percorrer(p_marcador){ parametroMarcador ->
	        se(marcadoresRegistroOrcamento.expressao(~/$parametroMarcador/).encontrouPadrao() == true){
	          existeMarcadorOrcamento = "true"; parar();
	        }    
	    }
	  	// verificar se os marcadores que estão no parâmetro, estão disponiveis no cadastro de empenho referente a parte de execução
		percorrer(p_marcador){ parametroMarcadorExecucao ->
	        se(marcadoresRegistroExecucao.expressao(~/$parametroMarcadorExecucao/).encontrouPadrao() == true){
	          existeMarcadorExecucao = "true"; parar();
	        }    
	    }
	}
}


  percorrer(de: 3, ate: p_nivelElemento) {

    switch(indice){
        case 3: 
          nivel     = bDespesa.naturezaNivel3.nivel;
          numNatureza = bDespesa.naturezaNivel3.numero;
          descNatureza  = bDespesa.naturezaNivel3.descricao;
          break;
        case 4: 
          nivel     = bDespesa.naturezaNivel4.nivel;
          numNatureza = bDespesa.naturezaNivel4.numero;
          descNatureza  = bDespesa.naturezaNivel4.descricao;
          break;
        case 5: 
          nivel     = bDespesa.naturezaNivel5.nivel;
          numNatureza = bDespesa.naturezaNivel5.numero;
          descNatureza  = bDespesa.naturezaNivel5.descricao;
          break;
        case 6: 
          nivel     = bDespesa.naturezaNivel6.nivel;
          numNatureza = bDespesa.naturezaNivel6.numero;
          descNatureza  = bDespesa.naturezaNivel6.descricao;
          break;
        case 7: 
          nivel     = bDespesa.naturezaNivel7.nivel;
          numNatureza = bDespesa.naturezaNivel7.numero;
          descNatureza  = bDespesa.naturezaNivel7.descricao;
          break;
        case 8: 
          nivel     = bDespesa.naturezaNivel8.nivel;
          numNatureza = bDespesa.naturezaNivel8.numero;
          descNatureza  = bDespesa.naturezaNivel8.descricao;
          break;
    }
    
    se(nivel != indice) { continuar(); }
    
    mes             = bDespesa.mes;    
    nivelDespesa    = bDespesa.despesa.natureza.nivel;
    entidadeDespesa = bDespesa.entidade.nome;
    numDespesa      = bDespesa.despesa.numero;
    numOrgao        = utilitarios.formatarCampo(mascaraOrganograma,bDespesa.despesa.organograma.organogramaPai.numero);
	descOrgao       = bDespesa.despesa.organograma.organogramaPai.descricao.maiusculo;
	numUnidade      = utilitarios.formatarCampo(mascaraOrganograma,bDespesa.despesa.organograma.numero);
	descUnidade     = bDespesa.despesa.organograma.descricao.maiusculo;    
    numFuncao       = String.format("%02d",bDespesa.despesa.funcao.numero);
    descFuncao      = bDespesa.despesa.funcao.descricao;
    numSubFuncao    = String.format("%03d",bDespesa.despesa.subfuncao.numero);
    descSubFuncao   = bDespesa.despesa.subfuncao.descricao;
    numPrograma     = String.format("%04d",bDespesa.despesa.programa.numero);
    descPrograma    = bDespesa.despesa.programa.descricao;
    numAcao         = bDespesa.despesa.acao.numero;
    descAcao        = bDespesa.despesa.acao.descricao;
    numRecurso      = utilitarios.formatarCampo(mascaraRecurso,bDespesa.recurso.numero);
    descRecurso     = bDespesa.recurso.descricao;  
    valorPrevisto   = bDespesa.valorPrevisto?:0.0;
    valorAlteracao  = bDespesa.valorAlteracao?:0.0;
    valorBloqueado  = bDespesa.valorBloqueado?:0.0;
    valorEmpenhado  = bDespesa.valorEmpenhado?:0.0;
    valorEmLiquidado = bDespesa.valorEmLiquidado?:0.0;
    valorLiquidado  = bDespesa.valorLiquidado?:0.0;
    valorPago       = bDespesa.valorPago?:0.0;

    auxConfiguracaoOrganograma = bDespesa.despesa.organograma.configuracao.id;

    creditoOrcado     = 0.0;
    creditoSuplementado  = 0.0;
    creditoAnulado    = 0.0;
    creditoTotal      = 0.0;
    despesaInicioPeriodo  = 0; 
    despesaInicioPeriodoEmpenhado = 0; 
    despesaFimPeriodo = 0; 
    despesaFimPeriodoEmpenhado = 0.0; 
    valorPeriodo = 0.0;
    valorPeriodoEmpenhado = 0.0;
    
    se(existeMarcadorOrcamento == "true" || (existeMarcadorOrcamento == "false" && p_marcador == nulo)){
      creditoOrcado = valorPrevisto; 
      creditoSuplementado = valorAlteracao; 
      creditoAnulado = valorBloqueado; 
      creditoTotal = (creditoOrcado + creditoSuplementado); 
    }

    switch(p_despesa){
      //case "E": valor = bDespesa.valorEmpenhado; break;
      case "L": valor = bDespesa.valorLiquidado; break;
      case "P": valor = bDespesa.valorPago; break;
    }

    se(mes < mesFim && (existeMarcadorExecucao == "true" || (existeMarcadorExecucao == "false" && p_marcador == nulo))) {
      despesaInicioPeriodoEmpenhado = bDespesa.valorEmpenhado;
      despesaInicioPeriodo = valor; 
    }
    
    se(mes <= mesFim && (existeMarcadorExecucao == "true" || (existeMarcadorExecucao == "false" && p_marcador == nulo))) {
      despesaFimPeriodoEmpenhado = bDespesa.valorEmpenhado;
      despesaFimPeriodo = valor;  
    }
    
    se(mes >= mesInicio && mes <= mesFim) {
      se(existeMarcadorExecucao == "true" || (existeMarcadorExecucao == "false" && p_marcador == nulo)){
        valorPeriodoEmpenhado = bDespesa.valorEmpenhado;
        valorPeriodo = valor;
      }
    }
  
    se(mes == 1) { 
      despesaInicioPeriodo = despesaFimPeriodo; 
      despesaInicioPeriodoEmpenhado = despesaFimPeriodoEmpenhado;
    }
    
    saldo = despesaFimPeriodoEmpenhado - despesaFimPeriodo;
    saldoEmpenhar = creditoTotal - despesaFimPeriodoEmpenhado;
    
    grupo = [
      entidadeDespesa: entidadeDespesa,
      numOrgao: numOrgao,
      descOrgao: descOrgao,
      numUnidade: numUnidade,
      descUnidade: descUnidade,
      numFuncao: numFuncao,
      descFuncao: descFuncao,
      numSubFuncao: numSubFuncao,
      descSubFuncao: descSubFuncao,    
      numPrograma: numPrograma,
      descPrograma: descPrograma,
      numAcao: numAcao,
      descAcao: descAcao,
      numDespesa: numDespesa,
      numNatureza: numNatureza,
      descNatureza: descNatureza,
      numRecurso: numRecurso,
      descRecurso: descRecurso,
      nivel: nivel,
      nivelDespesa: nivelDespesa
    ];
    
    se(mapaBalanceteDespesa[grupo]) {
      mapaBalanceteDespesa[grupo] = [
        valorPrevisto: mapaBalanceteDespesa[grupo].valorPrevisto + valorPrevisto,
        valorAlteracao: mapaBalanceteDespesa[grupo].valorAlteracao + valorAlteracao,
        valorBloqueado: mapaBalanceteDespesa[grupo].valorBloqueado + valorBloqueado,
        valorEmpenhado: mapaBalanceteDespesa[grupo].valorEmpenhado + valorEmpenhado,
        valorEmLiquidado: mapaBalanceteDespesa[grupo].valorEmLiquidado + valorEmLiquidado,
        valorLiquidado: mapaBalanceteDespesa[grupo].valorLiquidado + valorLiquidado,
        valorPago: mapaBalanceteDespesa[grupo].valorPago + valorPago,   
        creditoOrcado: mapaBalanceteDespesa[grupo].creditoOrcado + creditoOrcado,
        creditoSuplementado: mapaBalanceteDespesa[grupo].creditoSuplementado + creditoSuplementado,
        creditoAnulado: mapaBalanceteDespesa[grupo].creditoAnulado + creditoAnulado,
        creditoTotal: mapaBalanceteDespesa[grupo].creditoTotal + creditoTotal,
        despesaInicioPeriodo: mapaBalanceteDespesa[grupo].despesaInicioPeriodo + despesaInicioPeriodo,
        despesaFimPeriodo: mapaBalanceteDespesa[grupo].despesaFimPeriodo + despesaFimPeriodo,
        despesaInicioPeriodoEmpenhado: mapaBalanceteDespesa[grupo].despesaInicioPeriodoEmpenhado + despesaInicioPeriodoEmpenhado,
        despesaFimPeriodoEmpenhado: mapaBalanceteDespesa[grupo].despesaFimPeriodoEmpenhado + despesaFimPeriodoEmpenhado,
        saldo:  mapaBalanceteDespesa[grupo].saldo + saldo,
        saldoEmpenhar: mapaBalanceteDespesa[grupo].saldoEmpenhar + saldoEmpenhar,
        valorPeriodo:  mapaBalanceteDespesa[grupo].valorPeriodo + valorPeriodo,
        valorPeriodoEmpenhado: mapaBalanceteDespesa[grupo].valorPeriodoEmpenhado + valorPeriodoEmpenhado
      ];    
    } senao {
      mapaBalanceteDespesa[grupo] = [
        valorPrevisto: valorPrevisto,
        valorAlteracao: valorAlteracao,
        valorBloqueado: valorBloqueado,
        valorEmpenhado: valorEmpenhado,
        valorEmLiquidado: valorEmLiquidado,
        valorLiquidado: valorLiquidado,
        valorPago: valorPago,
        creditoOrcado: creditoOrcado,
        creditoSuplementado: creditoSuplementado,
        creditoAnulado: creditoAnulado,
        creditoTotal: creditoTotal,
        despesaInicioPeriodo: despesaInicioPeriodo,
        despesaFimPeriodo: despesaFimPeriodo,
        despesaInicioPeriodoEmpenhado: despesaInicioPeriodoEmpenhado,
        despesaFimPeriodoEmpenhado: despesaFimPeriodoEmpenhado,
        saldo: saldo,
        saldoEmpenhar: saldoEmpenhar,
        valorPeriodo: valorPeriodo,
        valorPeriodoEmpenhado: valorPeriodoEmpenhado
      ];
    }
  }
}

niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas
criterioNiveisOrganogramas = "nivel <= 2"

se(auxConfiguracaoOrganograma != ""){
  criterioNiveisOrganogramas += " and configuracao.id = $auxConfiguracaoOrganograma";
}

niveisOrganogramas = niveisOrganogramas.busca(campos: "configuracao.id,nivel,digitos",criterio: criterioNiveisOrganogramas,ordenacao: "nivel asc");

auxOrgan = 0;
percorrer(niveisOrganogramas){ niveis -> 
  auxOrgan += niveis.digitos;
}

mapaBalanceteDespesa.each{ k, v ->

  se(k.numAcao.size() >= 8 && k.numAcao.subTexto(4,4) != "0000"){
    descAcao = mapaBalanceteDespesa?.find{it.key.numAcao.take(4) == k.numAcao.take(4) && it.key.numAcao.subTexto(4,4) == "0000"}?.key?.descAcao?:k.descAcao;
  }senao{
    descAcao = k.descAcao;
  }

  permissiveis = true;

  // ========================================================================
  // MODIFICAÇÃO PRINCIPAL - NOVA LÓGICA DE FILTRO
  // ========================================================================
  // Exibe o elemento se:
  // 1. Houver movimentação no período (valorPeriodo > 0 OU valorPeriodoEmpenhado > 0) OU
  // 2. Houver saldo acumulado até o período (despesaFimPeriodo > 0 OU despesaFimPeriodoEmpenhado > 0) OU
  // 3. Houver crédito orçamentário (creditoOrcado > 0 OU creditoTotal > 0)
  // Isso garante que TODOS os elementos com valores relevantes sejam exibidos
  
  se(v.valorPeriodo == 0 && v.valorPeriodoEmpenhado == 0 && 
     v.despesaFimPeriodo == 0 && v.despesaFimPeriodoEmpenhado == 0 &&
     v.creditoOrcado == 0 && v.creditoTotal == 0) { 
    permissiveis = false; 
  }
  // ========================================================================

  se(permissiveis) {
    fonte.inserirLinha([
      entidadeDespesa: k.entidadeDespesa,
      numOrgao: k.numOrgao.subTexto(0,auxOrgan+1),
      descOrgao: k.descOrgao,
      numUnidade: k.numUnidade.subTexto(0,auxOrgan+1),
      descUnidade: k.descUnidade,
      numFuncao: k.numFuncao,
      descFuncao: k.descFuncao,
      numSubFuncao: k.numSubFuncao,
      descSubFuncao: k.descSubFuncao,
      numPrograma: k.numPrograma,
      descPrograma: k.descPrograma,
      numAcao: k.numAcao.take(4),
      descAcao: descAcao,
      numNatureza: utilitarios.formatarCampo(mascaraNaturezaDespesa,k.numNatureza),
      descNatureza: k.descNatureza,
      numRecurso: k.numRecurso,
      numDespesa: k.numDespesa,
      descRecurso: k.descRecurso,
      valorPrevisto: v.valorPrevisto,
      valorAlteracao: v.valorAlteracao,
      valorBloqueado: v.valorBloqueado,
      valorEmpenhado: v.valorEmpenhado,
      valorEmLiquidado: v.valorEmLiquidado,
      valorLiquidado: v.valorLiquidado,
      valorPago: v.valorPago,
      creditoOrcado: v.creditoOrcado,
      creditoSuplementado: v.creditoSuplementado,
      creditoAnulado: v.creditoAnulado,
      creditoTotal: v.creditoTotal,
      despesaInicioPeriodo: v.despesaInicioPeriodo,
      despesaFimPeriodo: v.despesaFimPeriodo,
      despesaInicioPeriodoEmpenhado: v.despesaInicioPeriodoEmpenhado,
      despesaFimPeriodoEmpenhado: v.despesaFimPeriodoEmpenhado,
      saldo: v.saldo,
      saldoEmpenhar: v.saldoEmpenhar,
      nivel: k.nivel,
      nivelDespesa: k.nivelDespesa,
      valorPeriodo: v.valorPeriodo,
      valorPeriodoEmpenhado : v.valorPeriodoEmpenhado,
      mesInicio: "" + mesInicio,
      mesFim: "" + mesFim, 
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao
    ]);
  }
}

retornar fonte;