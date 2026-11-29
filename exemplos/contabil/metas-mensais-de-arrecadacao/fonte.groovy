/*******************************************************************************************************************************
  PARÂMETROS E VARIÁVEIS
*******************************************************************************************************************************/
p_consolidado   	= parametros.p_consolidado.selecionado.valor;
p_entidades     	= parametros.p_entidades?.selecionados?.valor?:nulo;
p_considerarIntra 	= parametros.p_considerarIntra.selecionado.valor;
p_exercicio     	= parametros.p_exercicio.valor;
p_mesInicio     	= Integer.valueOf(parametros.p_mesInicio.selecionado.valor);
p_mesFim        	= Integer.valueOf(parametros.p_mesFim.selecionado.valor);
p_receitas      	= parametros.p_receitas?.selecionados?.valor?:nulo;
p_naturezas     	= parametros.p_naturezas?.selecionados?.valor?:nulo;
p_recursos      	= parametros.p_recursos?.selecionados?.valor?:nulo;
p_tipoRecurso     	= parametros.p_tipoRecurso?.selecionado?.valor?:nulo;
p_especTCE      	= parametros.p_especTCE?.selecionados?.valor?:nulo;
p_organogramas    	= parametros.p_organogramas?.selecionados?.valor?:nulo;
objDados      		= [];
COLLATE_SIZE        = 200;

// Adquire parâmetros orçamentários
utilitarios         		= Scripts.utilitarios_contabil_cloud.importar();
configuracoesOrcamentarias  = utilitarios.configuracoesCloud(p_exercicio);

// Adquire id's de configuraões do exercício
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

// Adquire máscaras que serão utilizadas na formatação
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

esquema = [ 
  naturezaNumero: Esquema.caracter,
  naturezaDescricao: Esquema.caracter,
  naturezaAnalitica: Esquema.caracter,
  recursoNumero: Esquema.caracter,
  recursoDescricao: Esquema.caracter,
  mes: Esquema.numero,
  valorOrcadoBruto: Esquema.numero, 
  valorOrcadoDeducoes: Esquema.numero, 
  valorOrcadoLiquido: Esquema.numero, 
  valorArrecadadoBruto: Esquema.numero, 
  valorArrecadadoDeducoes: Esquema.numero, 
  valorArrecadadoLiquido: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

/*******************************************************************************************************************************
  FUNÇÕES
*******************************************************************************************************************************/
formataMes = { in_mes -> 
  r = "";  
  tentar { 
    switch(in_mes){
      case "JANUARY": 
        r = 1; break;
      case "FEBRUARY": 
        r = 2; break;
      case "MARCH": 
        r = 3; break;
      case "APRIL": 
        r = 4; break;
      case "MAY": 
        r = 5; break;
      case "JUNE": 
        r = 6; break;
      case "JULY": 
        r = 7; break;
      case "AUGUST": 
        r = 8; break;
      case "SEPTEMBER": 
        r = 9; break;
      case "OCTOBER": 
        r = 10; break;
      case "NOVEMBER": 
        r = 11; break;
      case "DECEMBER": 
        r = 12; break;
    }
  } tratar {
    imprimir "Falha ao executar função 'formataMes'. [$excecao]"
  }
  retornar r;
}

/*******************************************************************************************************************************
  REUNE OS DADOS
*******************************************************************************************************************************/
critReceitas 	= [];
critArrecadacao = [];

se(p_exercicio){
  critReceitas << "receita.loa.exercicio.ano = $p_exercicio";
  critArrecadacao << "exercicio.ano = $p_exercicio";
}

se(p_entidades && p_consolidado == "N"){
  critReceitas << "receita.entidade.id in (${p_entidades.join(", ")})";
  critArrecadacao << "entidade.id in (${p_entidades.join(", ")})";
}

se(p_considerarIntra == "N"){
  critReceitas << "receita.natureza.numero not like '__91%'"; 
  critArrecadacao << "receita.natureza.numero not like '__91%'";
}

se(p_receitas){
  critReceitas << "receita.numero in (${p_receitas.join(", ")})";
  critArrecadacao << "receita.numero in (${p_receitas.join(", ")})";
}

se(p_recursos){
  critReceitas << "recurso.id in (${p_recursos.join(", ")})";
  critArrecadacao << "recurso.id in (${p_recursos.join(", ")})";
}

se(p_tipoRecurso != "TODOS"){
  critReceitas << "recurso.tipo = '$p_tipoRecurso'";
  critArrecadacao << "recurso.tipo = '$p_tipoRecurso'";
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
 critReceitas << filtroTce;
 critArrecadacao << filtroTce;
}

se(p_organogramas){
  critReceitas << "receita.organograma.id in (${p_organogramas.join(", ")})";
  critArrecadacao << "receita.organograma.id in (${p_organogramas.join(", ")})";
}

se(p_naturezas){
  critNaturezas = " (";
  percorrer(p_naturezas){ n ->
    n = utilitarios.formatarCampo(mascaraNaturezaDespesa, n).expressao(~/(\.0{1,2})+$|\./).substituirPor("");
    critNaturezas += (indice == 0) ? "receita.natureza.numero like '$n%'" : " or receita.natureza.numero like '$n%'";
  }
  critNaturezas += ")";
  critReceitas << critNaturezas;
  critArrecadacao << critNaturezas;
}

critReceitas 	= critReceitas.join(" and ");
critArrecadacao = critArrecadacao.join(" and ");
//camposBusca = "natureza(numero, descricao, tipo), organograma(numero, descricao), entidade(nome), metaFinanceira, numero, tipo, situacao";

imprimir "critReceitas: $critReceitas";
imprimir "critArrecadacao: $critArrecadacao";

mapaReceitas = [:];
mapaMetasFinanceiras = [:];
listaReceitas = [];

// Gera mapa de valores dos recursos das receitas
tentar {
  dadosRecursosReceitas = Dados.contabilidade.v1
  .loa.recursosReceitas
  .busca(criterio: "exercicio.ano = $p_exercicio", 
         campos: "detalhe(valor, percentual, recurso(id)), receita(id)",
         ordenacao: "id asc");
  
  percorrer (dadosRecursosReceitas) {
    listaReceitas << item.receita.id;
    grupo = [
      idReceita: item.receita.id,
      idRecurso: item.detalhe.recurso.id
    ];
    se(!mapaMetasFinanceiras[grupo]){
      mapaMetasFinanceiras[grupo] = [ 
        valorBrutoRecurso: item.detalhe.valor,
        valorDeducaoRecurso: 0.0,
        valorLiquidoRecurso: item.detalhe.valor,
        percentual: item.detalhe.percentual
      ]
    }
  }
} tratar {
  imprimir "Falha ao realizar busca de dados na fonte 'loa.recursosReceitas'. [$excecao]";
}

//Corrige valor dedução dos recursos receitas
tentar {
  percorrer(listaReceitas.collate(COLLATE_SIZE)){ item ->
    dadosDeducoesReceitas = Dados.contabilidade.v1
    .loa.recursosDeducoesReceitas
    .busca(criterio: "deducao.receita.id in (${item.join(", ")})",
           campos: "detalhe(valor, recurso(id)), deducao(receita(id))",
           ordenacao: "id asc")  
    percorrer (dadosDeducoesReceitas) { deducao ->
      grupo = [idReceita: deducao.deducao.receita.id, idRecurso: deducao.detalhe.recurso.id];
      se(mapaMetasFinanceiras[grupo]){
        mapaMetasFinanceiras[grupo] << [
          valorDeducaoRecurso: deducao.detalhe.valor,
          valorLiquidoRecurso: (mapaMetasFinanceiras[grupo].valorBrutoRecurso - deducao.detalhe.valor)];
      }    
    }
  }
} tratar {
  imprimir "Falha ao realizar busca de dados na fonte 'loa.recursosDeducoesReceitas'. [$excecao]";  
}

// Gera o mapa de valor mensal das receitas
tentar {
  camposReceitaLoa = "cronogramaMensal(deducao.id, mes, valorMensal, recurso(id, numero, descricao)), receita(id, situacao, numero, metaFinanceira, natureza(numero, descricao), organograma(numero, descricao), entidade(nome))";
  receitasLoa = Dados.contabilidade.v1
  .programacaoFinanceiraReceitaLoa
  .busca(criterio: critReceitas,
         campos: camposReceitaLoa,
         ordenacao: "receita.id, recurso.id, cronogramaMensal.mes asc");
  percorrer (receitasLoa) { receita ->
    grupo = [idReceita: receita.receita.id, idRecurso: receita.cronogramaMensal.recurso.id];
    se(!receita.cronogramaMensal.recurso.id) { 
      imprimir "Desconsiderado registro por não haver configuração de cronograma mensal: [$receita]";
      continuar();
    }
    valorOrcadoBruto = (receita.cronogramaMensal.valorMensal * 100 / mapaMetasFinanceiras[grupo].valorLiquidoRecurso) * mapaMetasFinanceiras[grupo].valorBrutoRecurso / 100;  
    valorOrcadoDecucao = (valorOrcadoBruto - receita.cronogramaMensal.valorMensal);
    mes = formataMes(receita.cronogramaMensal.mes);
    //imprimir "mes: $mes (${mes.getClass()})"
    grupo = [
      idReceita: receita.receita.id,
      idRecurso: receita.cronogramaMensal.recurso.id,
      mes: mes
    ];
    imprimir receita
    imprimir "[Recurso: $receita.cronogramaMensal.recurso.numero][Mes: $mes] [Valor: $receita.cronogramaMensal.valorMensal]"
    se(!mapaReceitas[grupo]){
      mapaReceitas[grupo] = [
        naturezaNumero: utilitarios.formatarCampo(mascaraNaturezaDespesa, receita.receita.natureza.numero),
        naturezaDescricao: receita.receita.natureza.descricao,
        naturezaAnalitica: receita.receita.natureza.tipo,
        recursoNumero: receita.cronogramaMensal.recurso.numero,
        recursoDescricao: receita.cronogramaMensal.recurso.descricao,
        mes: mes,
        valorOrcadoBruto: 0.0,
        valorOrcadoDeducoes: 0.0, 
        valorOrcadoLiquido: 0.0,
        valorArrecadadoBruto: 0.0,
        valorArrecadadoDeducoes: 0.0,
        valorArrecadadoLiquido: 0.0
      ]    
    }    
    se(receita.cronogramaMensal.deducao?.id?:nulo){      
      mapaReceitas[grupo].valorOrcadoDeducoes += receita.cronogramaMensal.valorMensal;
      mapaReceitas[grupo].valorOrcadoLiquido -= receita.cronogramaMensal.valorMensal;
    } senao {
      mapaReceitas[grupo].valorOrcadoBruto += receita.cronogramaMensal.valorMensal;
      mapaReceitas[grupo].valorOrcadoLiquido += receita.cronogramaMensal.valorMensal;
    }
  }
} tratar {
  imprimir "Falha ao realizar busca de dados na fonte 'programacaoFinanceiraReceitaLoa'. [$excecao]";
}

// Busca os dados de execução da receita
tentar {
  percorrer(p_mesInicio..p_mesFim){ itemMes ->
    critBalRec = critArrecadacao.concat(" and mes = $itemMes");
    dadosBalRec = Dados.contabilidade.v1
    .movimentacaoBalanceteMensalReceita
    .busca(criterio: critBalRec, 
           campos: "mes, valorRealizado, deducaoExercicio.id, recurso(numero, id), receita(id, numero, metaFinanceira, natureza(numero, descricao), organograma(numero, descricao)), entidade(nome), exercicio(ano)");       
    percorrer (dadosBalRec) { itemBalRec ->
      mesBalRec = Integer.valueOf(itemBalRec.mes.toString());
      ehDeducao = (itemBalRec.deducaoExercicio.id) ? true : false;
      grupo 	= [idReceita: itemBalRec.receita.id, idRecurso: itemBalRec.recurso.id, mes: mesBalRec]; 
      se(mapaReceitas[grupo]){
    	mapaReceitas[grupo].valorArrecadadoBruto += (!ehDeducao ? itemBalRec.valorRealizado : 0.0);
        mapaReceitas[grupo].valorArrecadadoDeducoes += (ehDeducao ? itemBalRec.valorRealizado.abs() : 0.0);
        mapaReceitas[grupo].valorArrecadadoLiquido +=  itemBalRec.valorRealizado;
      } senao {
        mapaReceitas[grupo] = [
          naturezaNumero: utilitarios.formatarCampo(mascaraNaturezaDespesa, itemBalRec.receita.natureza.numero),
          naturezaDescricao: itemBalRec.receita.natureza.descricao,
          naturezaAnalitica: itemBalRec.receita.natureza.tipo,
          recursoNumero: itemBalRec.recurso.numero,
          recursoDescricao: itemBalRec.recurso.descricao,
          mes: mesBalRec,
          valorOrcadoBruto: 0.0,
          valorOrcadoDeducoes: 0.0, 
          valorOrcadoLiquido: 0.0,
          valorArrecadadoBruto: (!ehDeducao ? itemBalRec.valorRealizado : 0.0),
          valorArrecadadoDeducoes: (ehDeducao ? itemBalRec.valorRealizado.abs() : 0.0),
          valorArrecadadoLiquido: itemBalRec.valorRealizado,      
        ]; 
      }
    }     
  }
} tratar {
  imprimir "Falha ao realizar busca de dados na fonte 'movimentacaoBalanceteMensalReceita'. [$excecao]"; 
}

mapaReceitas.each{ k, v ->
  objDados << v;
}

/*******************************************************************************************************************************
  FINALIZA O SCRIPT
*******************************************************************************************************************************/
percorrer(objDados){ item -> 
  //imprimir item
  fonte.inserirLinha(item);  
}

retornar fonte;