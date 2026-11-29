/*************************************************************************************************************
	AJUSTES INICIAIS
*************************************************************************************************************/
p_consolidado = parametros.p_consolidado.selecionado.valor;
p_entidades = parametros.p_entidades?.selecionados?.valor?:nulo;
p_exercicio = parametros.p_exercicio.valor;
p_despesas = parametros.p_despesas?.selecionados?.valor?:nulo;
p_tipo_recurso = parametros.p_tipo_recurso?.selecionado?.valor?:nulo;
p_recursos = parametros.p_recursos?.selecionados?.valor?:nulo;
p_especTCE = parametros.p_codigoTce?.selecionados?.valor?:nulo;
p_naturezas = parametros.p_naturezas?.selecionados?.valor?:nulo;
p_acoes = parametros.p_acoes?.selecionados?.valor?:nulo;
p_programas = parametros.p_programas?.selecionados?.valor?:nulo;
p_funcoes = parametros.p_funcoes?.selecionados?.valor?:nulo;
p_subfuncoes = parametros.p_subfuncoes?.selecionados?.valor?:nulo;
p_organogramas = parametros.p_organogramas?.selecionados?.valor?:nulo;
p_assinatura  = parametros.p_assinatura?.valor?:nulo;

mapaCronograma = [:];

// pegando os parametros orçamentários do exercicio
utilitarios 				= Scripts.utilitarios_contabil_cloud.importar();
configuracoesOrcamentarias 	= utilitarios.configuracoesCloud(p_exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

// pegando as formatações das mascaras de configurações do sistema
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

//FUNÇÕES UTILIZADAS NA LOGICA
formataMes = { in_mes -> 
  r = "";  
  switch(in_mes){
  	case "JANUARY": case 1: 
    	r = 1; break;
    case "FEBRUARY": case 2: 
    	r = 1; break;
    case "MARCH": case 3: 
    	r = 2; break;
    case "APRIL": case 4: 
    	r = 2; break;
    case "MAY": case 5: 
    	r = 3; break;
    case "JUNE": case 6: 
    	r = 3; break;
    case "JULY": case 7: 
    	r = 4; break;
    case "AUGUST": case 8: 
    	r = 4; break;
    case "SEPTEMBER": case 9: 
    	r = 5; break;
    case "OCTOBER": case 10: 
    	r = 5; break;
    case "NOVEMBER": case 11: 
    	r = 6; break;
    case "DECEMBER": case 12: 
    	r = 6; break;
  }
  retornar r;
}

//ESQUEMA
esquema = [
  nomeEntidade: Esquema.caracter,
  exercicio: Esquema.caracter,
  numeroDespesa: Esquema.caracter,
  numeroNatureza: Esquema.caracter,
  descricaoNatureza: Esquema.caracter,
  numeroAcao: Esquema.caracter,
  descricaoAcao: Esquema.caracter,
  numeroPrograma: Esquema.caracter,
  descricaoPrograma: Esquema.caracter,
  numeroOrganograma: Esquema.caracter,
  descricaoOrganograma: Esquema.caracter,
  numeroFuncao: Esquema.caracter,
  descricaoFuncao:  Esquema.caracter,
  numeroSubfuncao: Esquema.caracter,
  descricaoSubfuncao: Esquema.caracter,
  numeroRecurso: Esquema.caracter,
  descricaoRecurso: Esquema.caracter,
  recursoTipo: Esquema.caracter,
  bimestre: Esquema.numero,
  valorPrevistoTotal: Esquema.numero,
  valorPrevistoBimestre: Esquema.numero,
  valorAlteracao: Esquema.numero,
  valorBloqueado: Esquema.numero,
  valorEmpenhado: Esquema.numero,
  valorLiquidado: Esquema.numero,
  valorPago: Esquema.numero,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ])
];

fonte = Dados.dinamico.v2.novo(esquema);

/*************************************************************************************************************
	COLETA DADOS DA PROGRAMAÇÃO FINANCEITA
*************************************************************************************************************/
critProg = [];
critProg << "despesa.loa.exercicio.ano = $p_exercicio";
se(p_consolidado == "N") { 
  critProg << "despesa.entidade.id in (${p_entidades.join(", ")})";
}
se(p_despesas){
  critProg << "despesa.numero in (${p_despesas.join(", ")})"; 
}
se(p_recursos){
  critProg << "recurso.id in (${p_recursos.join(", ")})"; 
}
se(p_especTCE){
 filtroTce = "(";
 percorrer(p_especTCE){ item ->  
   n = item;
   se(indice == 0){
 	filtroTce += "recurso.numero like '__$n%'";          
   } senao {
 	filtroTce += " or recurso.numero like '__$n%'";          
   }
 }
 filtroTce += ")"; 
 critProg << filtroTce;
}
se(p_naturezas){
  critNaturezas = " (";
  percorrer(p_naturezas){ n ->
    n = utilitarios.formatarCampo(mascaraNaturezaDespesa, n).expressao(~/(\.0{1,2})+$|\./).substituirPor("");
    critNaturezas += (indice == 0) ? "despesa.natureza.numero like '$n%'" : " or despesa.natureza.numero like '$n%'";
  }
  critNaturezas += ")";
  critProg << critNaturezas;
}
se(p_acoes){
  critProg << "despesa.acao.id in (${p_acoes.join(", ")})"; 
}
se(p_programas){
  critProg << "despesa.programa.id in (${p_programas.join(", ")})"; 
}
se(p_funcoes){
  critProg << "despesa.funcao.id in (${p_funcoes.join(", ")})"; 
}
se(p_subfuncoes){
  critProg << "despesa.subfuncao.id in (${p_subfuncoes.join(", ")})"; 
}
se(p_organogramas){
  critProg << "despesa.organograma.id in (${p_organogramas.join(", ")})"; 
}
critProg = critProg.join(" and ");
imprimir "critProg: $critProg"
camposProg = "despesa.id, cronogramaMensal(recurso(id, numero, descricao, tipo), mes, valorMensal), despesa(id), despesa(entidade(nome), loa(exercicio(ano)), acao(numero, descricao), programa(numero, descricao), organograma(numero, descricao), funcao(numero, descricao), subfuncao(numero, descricao), natureza(numero, descricao), numero, metaFinanceira)";

listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(p_assinatura)

tentar{
  dadosProgDespesa = Dados.contabilidade.v1
      .programacaoFinanceiraDespesaLoa
      .busca(criterio: critProg,
            campos: camposProg,
            ordenacao: "despesa.id, recurso.id, cronogramaMensal.mes asc");
  t = 0;
  for(item in dadosProgDespesa){
    se(!item.cronogramaMensal.recurso.id){
    	continuar();  
    }
    grupo = [despesaId: item.despesa.id, recursoId: item.cronogramaMensal.recurso.id, bimestre: formataMes(item.cronogramaMensal.mes)];
    t += item.cronogramaMensal.valorMensal
    if(!mapaCronograma[grupo]){
      mapaCronograma[grupo] = [
        nomeEntidade: item.despesa.entidade.nome,
        exercicio: item.despesa.loa.exercicio.ano,
        numeroDespesa: item.despesa.numero,
        numeroNatureza: item.despesa.natureza.numero,
        descricaoNatureza: item.despesa.natureza.descricao,
        numeroAcao: item.despesa.acao.numero,
        descricaoAcao: item.despesa.acao.descricao,
        numeroPrograma: item.despesa.programa.numero,
        descricaoPrograma:  item.despesa.programa.descricao,
        numeroOrganograma: item.despesa.organograma.numero,
        descricaoOrganograma: item.despesa.organograma.descricao,
        numeroFuncao: item.despesa.funcao.numero,
        descricaoFuncao: item.despesa.funcao.descricao,
        numeroSubfuncao: item.despesa.subfuncao.numero,
        descricaoSubfuncao: item.despesa.subfuncao.descricao,
        numeroRecurso: utilitarios.formatarCampo(mascaraRecurso, item.cronogramaMensal.recurso.numero),
        descricaoRecurso: item.cronogramaMensal.recurso.descricao,
        recursoTipo: item.cronogramaMensal.recurso.tipo,
        bimestre: formataMes(item.cronogramaMensal.mes),
        valorPrevistoTotal: item.despesa.metaFinanceira,
        valorPrevistoBimestre: item.cronogramaMensal.valorMensal,
        valorAlteracao: 0.0,
        valorBloqueado: 0.0,
        valorEmpenhado: 0.0,
        valorLiquidado: 0.0,
        valorPago: 0.0,
        listaAssinaturas: listaAssinaturas
      ];
    }else{
      mapaCronograma[grupo].valorPrevistoTotal += item.despesa.metaFinanceira
      mapaCronograma[grupo].valorPrevistoBimestre += item.cronogramaMensal.valorMensal
    }
  }
  imprimir "t: $t"
} tratar {
	imprimir "Erro ao realizar busca na fonte programacaoFinanceiraDespesaLoa com o critério '$critProg'. [$excecao]";  
}

/*************************************************************************************************************
	COLETA DADOS DO BALANCETE DA DESPESA
*************************************************************************************************************/
critBalDesp = [];
critBalDesp << "exercicio.ano = $p_exercicio";
se(p_consolidado == "N") { 
  critBalDesp << "entidade.id in (${p_entidades.join(", ")})";
}
se(p_despesas){
  critBalDesp << "despesa.numero in (${p_despesas.join(", ")})"; 
}
se(p_recursos){
  critBalDesp << "recurso.id in (${p_recursos.join(", ")})"; 
}
se(p_especTCE){
 filtroTce = "(";
 percorrer(p_especTCE){ item ->  
   n = item;
   se(indice == 0){
 	filtroTce += "recurso.numero like '__$n%'";          
   } senao {
 	filtroTce += " or recurso.numero like '__$n%'";          
   }
 }
 filtroTce += ")"; 
 critProg << filtroTce;
}
se(p_naturezas){
  critNaturezas = " (";
  percorrer(p_naturezas){ n ->
    n = utilitarios.formatarCampo(mascaraNaturezaDespesa, n).expressao(~/(\.0{1,2})+$|\./).substituirPor("");
    critNaturezas += (indice == 0) ? "despesa.natureza.numero like '$n%'" : " or despesa.natureza.numero like '$n%'";
  }
  critNaturezas += ")";
  critProg << critNaturezas;
}
se(p_acoes){
  critBalDesp << "despesa.acao.id in (${p_acoes.join(", ")})"; 
}
se(p_programas){
  critBalDesp << "despesa.programa.id in (${p_programas.join(", ")})"; 
}
se(p_funcoes){
  critBalDesp << "despesa.funcao.id in (${p_funcoes.join(", ")})"; 
}
se(p_subfuncoes){
  critBalDesp << "despesa.subfuncao.id in (${p_subfuncoes.join(", ")})"; 
}
se(p_organogramas){
  critBalDesp << "despesa.organograma.id in (${p_organogramas.join(", ")})"; 
}
critBalDesp = critBalDesp.join(" and ");
imprimir "critBalDesp: $critBalDesp"
camposBalDesp = " mes, tipoRegistro, valorPrevisto, valorAlteracao, valorBloqueado, valorEmLiquidado, valorPago, valorLiquidado, valorEmpenhado, recurso.id, despesa.id";

tentar {
  dadosBalDesp = Dados.contabilidade.v1
      .movimentacaoBalanceteMensalDespesa
      .busca(criterio: critBalDesp,
            campos: camposBalDesp);
  
  for(item in dadosBalDesp){
    grupo = [despesaId: item.despesa.id, recursoId: item.recurso.id, bimestre: formataMes(Integer.valueOf(""+item.mes))];

    se(mapaCronograma[grupo]){
      mapaCronograma[grupo].valorAlteracao += item.valorAlteracao;
      mapaCronograma[grupo].valorBloqueado += item.valorBloqueado;
      mapaCronograma[grupo].valorEmpenhado += item.valorEmpenhado;
      mapaCronograma[grupo].valorLiquidado += item.valorLiquidado;
      mapaCronograma[grupo].valorPago += item.valorPago;
    } 
  }
} tratar {
	imprimir "Erro ao realizar busca na fonte movimentacaoBalanceteMensalDespesa com o critério '$critBalDesp'. [$excecao]";    
}

/*************************************************************************************************************
	FINALIZA O SCRIPT
*************************************************************************************************************/
mapaCronograma.each { k, v ->
  registroEhValido = true;
  
  // Filtro 'manual' tipo de recurso
  se(p_tipo_recurso){ 
    se(p_tipo_recurso != v.recursoTipo ){
    	registroEhValido = false;
    }    
  }
  
  se(registroEhValido){
    //imprimir v;
    fonte.inserirLinha(v);    
  }
}

retornar fonte;