//Função para retornar lista de assinaturas
listaAssinaturas = [];
// funcao para criação da assintura
geraAssinatura = { codigoAssinatura ->
    listaAssinaturas = []
  	
    // verifica se temos assintura no parâmetro
    if (codigoAssinatura != null){
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura";
    }else{
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
    }
  imprimir codigoAssinatura;
  imprimir "criteriosAssinantes : " + criteriosAssinantes
    // acessa fonte de assintura
    camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento)";
    ordenacaoAssinantes = "assinante.ordem asc";
    assinantes = Dados.contabilidade.v1.assinatura.busca(criterio: criteriosAssinantes,campos: camposAssinantes,ordenacao: ordenacaoAssinantes);

    for(a in assinantes) {
        listaAssinaturas << [
                nome: a.assinante.nome,
                cpf: a.assinante.cpfFormatado,
                funcao: a.assinante.funcao,
                complemento: a.assinante.complemento
        ];
    }
    return listaAssinaturas
}

p_consolidado		= parametros.p_consolidado.selecionado.valor;
p_entidades 		= parametros.p_entidades?.selecionados?.valor?:nulo;
p_exercicio			= parametros.p_exercicio.valor;
p_mesFim 			= parametros.p_mesFim.selecionado.valor;
p_despesas	 		= parametros.p_despesas?.selecionados?.valor?:nulo;
p_naturezas	 		= parametros.p_naturezas?.selecionados?.valor?:nulo;
p_recursos			= parametros.p_recursos?.selecionados?.valor?:nulo;
p_organogramas		= parametros.p_organogramas?.selecionados?.valor?:nulo;
p_programas 		= parametros.p_programas?.selecionados?.valor?:nulo;
p_acoes 			= parametros.p_acoes?.selecionados?.valor?:nulo;
p_funcoes 			= parametros.p_funcoes?.selecionados?.valor?:nulo;
p_subfuncoes 		= parametros.p_subfuncoes?.selecionados?.valor?:nulo;
p_especTCE			= parametros.p_especTCE?.selecionados?.valor?:nulo;
p_naturezasIgnorar 	= parametros.p_naturezasIgnorar?.selecionados?.valor?:nulo;
p_recursosIgnorar 	= parametros.p_recursosIgnorar?.selecionados?.valor?:nulo;
p_considerarIntra	= parametros.p_considerarIntra.selecionado.valor;
p_assinatura        = parametros.p_assinatura?.selecionado?:nulo;
listaDados 			= [];
mapaDespesas		= [:];

// pegando os parametros orçamentários do exercicio
utilitarios 				= Scripts.utilitarios_contabil_cloud.importar();
configuracoesOrcamentarias 	= utilitarios.configuracoesCloud(p_exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
  
// pegando a lista de assinaturas
 

listaAssinaturas = geraAssinatura(p_assinatura);

// pegando as formatações das mascaras de configurações do sistema
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

esquema = [ 
  tipoRegistro: Esquema.caracter,
  orgaoNumero: Esquema.caracter,
  orgaoDesc: Esquema.caracter,
  unidadeNumero: Esquema.caracter,
  unidadeDesc: Esquema.caracter,
  dotacaoNumero: Esquema.caracter,
  dotacaoDesc: Esquema.caracter,
  naturezaNumero: Esquema.caracter,
  naturezaDesc: Esquema.caracter,
  recursoNumero: Esquema.caracter,
  recursoDesc: Esquema.caracter,
  valorPrevisto: Esquema.numero,
  valorAlteracao: Esquema.numero,
  valorOrcadoAtualizado: Esquema.numero,
  valorRealizadoAnterior: Esquema.numero,
  valorRealizadoMes: Esquema.numero,
  valorRealizadoTotal: Esquema.numero,
  naturezaNumeroReduzido: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
  ]))
];

fonte 		= Dados.dinamico.v2.novo(esquema);
critBalDesp = "mes <= $p_mesFim and exercicio.ano = $p_exercicio";

se(p_entidades && p_consolidado == "N"){
  p_entidades = p_entidades.join(", ");
  critBalDesp += " and entidade.id in ($p_entidades)"
}

se(p_considerarIntra == "N"){
  critBalDesp += " and despesa.natureza.numero not like '__91%'"; 
}

se(p_despesas){
  p_despesas = p_despesas.join(", ");
  critBalDesp += " and despesa.numero in ($p_despesas)"
}

se(p_naturezas){
 critBalDesp += " and (";
 percorrer(p_naturezas){ item ->  
   nE = (""+item).expressao(~/0+$/).substituirPor("");
   nO = item.esquerda(4);
   se(indice == 0){
 	critBalDesp += "((tipoRegistro = 'EXECUCAO' and empenho.natureza.numero like '$nE%')";
    critBalDesp += " or (tipoRegistro = 'ORCAMENTO' and despesa.natureza.numero like '$nO%'))"; 
   } senao {
 	critBalDesp += " or ((tipoRegistro = 'EXECUCAO' and empenho.natureza.numero like '$nE%')";
    critBalDesp += " or (tipoRegistro = 'ORCAMENTO' and despesa.natureza.numero like '$nO%'))";         
   }
 }
 critBalDesp += ")";
}

se(p_naturezasIgnorar){
 critBalDesp += " and not (";
 percorrer(p_naturezasIgnorar){ item ->  
   nE = (""+item).expressao(~/0+$/).substituirPor("");
   nO = item.esquerda(4);
   se(indice == 0){
 	critBalDesp += "((tipoRegistro = 'EXECUCAO' and empenho.natureza.numero like '$nE%')";
    critBalDesp += " or (tipoRegistro = 'ORCAMENTO' and despesa.natureza.numero like '$nO%'))"; 
   } senao {
 	critBalDesp += " or ((tipoRegistro = 'EXECUCAO' and empenho.natureza.numero like '$nE%')";
    critBalDesp += " or (tipoRegistro = 'ORCAMENTO' and despesa.natureza.numero like '$nO%'))";         
   }
 }
 critBalDesp += ")";
}

se(p_recursos){
  p_recursos = p_recursos.join(", ");
  critBalDesp += " and recurso.id in ($p_recursos)";
}

se(p_recursosIgnorar){
  p_recursosIgnorar = p_recursosIgnorar.join(", ");
  critBalDesp += " and recurso.id not in ($p_recursosIgnorar)";
}

se(p_organogramas){
  p_organogramas = p_organogramas.join(", ");
  critBalDesp += " and despesa.organograma.id in ($p_organogramas)";
}

se(p_programas){
  p_programas = p_programas.join(", ");
  critBalDesp += " and despesa.programa.id in ($p_programas)";
}

se(p_acoes){
  p_acoes = p_acoes.join(", ");
  critBalDesp += " and despesa.acao.id in ($p_acoes)";
}

se(p_funcoes){
  p_funcoes = p_funcoes.join(", ");
  critBalDesp += " and despesa.funcao.id in ($p_funcoes)";
}

se(p_subfuncoes){
  p_subfuncoes = p_subfuncoes.join(", ");
  critBalDesp += " and despesa.subfuncao.id in ($p_subfuncoes)";
}

se(p_especTCE){
 critBalDesp += " and (";
 percorrer(p_especTCE){ item ->  
   n = item;
   se(indice == 0){
 	critBalDesp += "recurso.numero like '__$n%'";          
   } senao {
 	critBalDesp += " or recurso.numero like '__$n%'";          
   }
 }
 critBalDesp += ")";  
}

fonteBalDesp  = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
camposBalDesp = "empenho.especificacao, recurso.tipo, valorPrevisto, valorAlteracao, valorPago, valorLiquidado, valorEmpenhado, mes, tipoRegistro, empenho(marcadores, estadoCadastro.estado, data, valor, numeroCadastro(numero), natureza(numero, descricao), credor(nome), exercicio(ano)), recurso(numero, descricao), entidade(nome), exercicio(ano), despesa(numero, natureza(numero, descricao), subfuncao(numero, descricao), funcao(numero, descricao), organograma(numero, descricao, organogramaPai(numero, descricao)), acao(descricao, numero), programa(numero, descricao))";
imprimir "critBalDesp = $critBalDesp"

dadosBalDesp = fonteBalDesp.busca(criterio: critBalDesp, campos: camposBalDesp)

percorrer (dadosBalDesp) { bD ->  
  se(bD.tipoRegistro == 'ORCAMENTO'){
    naturezaNumero = bD.despesa.natureza.numero;
    naturezaDesc = bD.despesa.natureza.descricao;
  } senao {
    naturezaNumero = bD.empenho.natureza.numero;
    naturezaDesc = bD.empenho.natureza.descricao;    
  }  
  dotacaoNumero = "${bD.despesa.funcao.numero}.${bD.despesa.subfuncao.numero}.${bD.despesa.programa.numero}.${bD.despesa.acao.numero}";
  chave = [organograma: bD.despesa.organograma.numero, dotacaoNumero: dotacaoNumero, naturezaNumero: naturezaNumero, recurso: bD.recurso.numero];  
  se(!mapaDespesas[chave]){
    mapaDespesas[chave] = [
      tipoRegistro: bD.tipoRegistro,
      orgaoNumero: bD.despesa.organograma.organogramaPai.numero.esquerda(2),
      orgaoDesc: bD.despesa.organograma.organogramaPai.descricao,
      unidadeNumero: utilitarios.formatarCampo(mascaraOrganograma, bD.despesa.organograma.numero),
      unidadeDesc: bD.despesa.organograma.descricao,
      dotacaoNumero: dotacaoNumero,
      dotacaoDesc: bD.despesa.acao.descricao,
      naturezaNumero: utilitarios.formatarCampo(mascaraNaturezaDespesa, naturezaNumero),
      naturezaDesc: naturezaDesc,
      recursoNumero: utilitarios.formatarCampo(mascaraRecurso, bD.recurso.numero),
      recursoDesc: bD.recurso.descricao,
      valorPrevisto: 0.0,
      valorAlteracao: 0.0,
      valorOrcadoAtualizado: 0.0,
      valorRealizadoAnterior: 0.0,
      valorRealizadoMes: 0.0,
      valorRealizadoTotal: 0.0,
      valorTotalNatureza: 0.0,
      naturezaNumeroReduzido: naturezaNumero.esquerda(4),
      listaAssinaturas: listaAssinaturas
    ];
  }
  
  mapaDespesas[chave].valorPrevisto += bD.valorPrevisto;
  mapaDespesas[chave].valorAlteracao += bD.valorAlteracao;
  mapaDespesas[chave].valorOrcadoAtualizado += (bD.valorPrevisto + bD.valorAlteracao);
  
  se(Integer.valueOf(bD.mes.toString()) <= Integer.valueOf(p_mesFim)) {
  	mapaDespesas[chave].valorRealizadoAnterior += bD.valorEmpenhado;
  } 
  se(Integer.valueOf(bD.mes.toString()) == Integer.valueOf(p_mesFim)) {
  	mapaDespesas[chave].valorRealizadoMes += bD.valorEmpenhado;
  }
  mapaDespesas[chave].valorRealizadoTotal += bD.valorEmpenhado;
  se(mapaDespesas[chave].naturezaNumero == (naturezaNumero.esquerda(4) + "0000000000")){ 
  chave = [organograma: bD.despesa.organograma.numero, dotacaoNumero: dotacaoNumero, naturezaNumero: naturezaNumero.esquerda(4) + "0000000000", recurso: bD.recurso.numero];
  se(!mapaDespesas[chave]){
    mapaDespesas[chave] = [
      tipoRegistro: bD.tipoRegistro,
      orgaoNumero: bD.despesa.organograma.organogramaPai.numero.esquerda(2),
      orgaoDesc: bD.despesa.organograma.organogramaPai.descricao,
      unidadeNumero: utilitarios.formatarCampo(mascaraOrganograma, bD.despesa.organograma.numero),
      unidadeDesc: bD.despesa.organograma.descricao,
      dotacaoNumero: dotacaoNumero,
      dotacaoDesc: bD.despesa.acao.descricao,
      naturezaNumero: utilitarios.formatarCampo(mascaraNaturezaDespesa, (naturezaNumero.esquerda(4) + "0000000000")),
      naturezaDesc: naturezaDesc,
      recursoNumero: utilitarios.formatarCampo(mascaraRecurso, bD.recurso.numero),
      recursoDesc: bD.recurso.descricao,
      valorPrevisto: 0.0,
      valorAlteracao: 0.0,
      valorOrcadoAtualizado: 0.0,
      valorRealizadoAnterior: 0.0,
      valorRealizadoMes: 0.0,
      valorRealizadoTotal: 0.0,
      valorTotalNatureza: 0.0,
      naturezaNumeroReduzido: naturezaNumero.esquerda(4),
      listaAssinaturas: listaAssinaturas
    ];
  }
  se(Integer.valueOf(bD.mes.toString()) <= Integer.valueOf(p_mesFim)) {
  	mapaDespesas[chave].valorRealizadoAnterior += bD.valorEmpenhado;
  } 
  se(Integer.valueOf(bD.mes.toString()) == Integer.valueOf(p_mesFim)) {
  	mapaDespesas[chave].valorRealizadoMes += bD.valorEmpenhado;
  }
  mapaDespesas[chave].valorRealizadoTotal += (bD.valorPrevisto + bD.valorAlteracao) - bD.valorEmpenhado;  
  }
}
mapaDespesas.each{ k, v ->
  imprimir "$k  ->   $v";
  fonte.inserirLinha(v);  
}

retornar fonte;