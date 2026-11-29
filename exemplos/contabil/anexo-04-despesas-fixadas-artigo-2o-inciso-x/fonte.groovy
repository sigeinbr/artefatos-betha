utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [
  entidadeDespesa: Esquema.caracter,
  numDespesa: Esquema.numero,
  numOrganograma: Esquema.caracter,
  descOrganograma: Esquema.caracter,
  numOrganogramaOrgao: Esquema.caracter,
  descOrganogramaOrgao: Esquema.caracter,
  numFuncao: Esquema.caracter,
  descFuncao: Esquema.caracter,
  numSubFuncao: Esquema.caracter,
  descSubFuncao: Esquema.caracter,
  numPrograma: Esquema.caracter,
  descPrograma: Esquema.caracter,
  numAcao: Esquema.caracter,
  descAcao: Esquema.caracter, 
  numNatureza: Esquema.caracter,
  descNatureza: Esquema.caracter,
  numRecurso: Esquema.caracter,
  descRecurso: Esquema.caracter,
  valorDespesa: Esquema.numero,
  nivel: Esquema.caracter,
  nivelDespesa: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([ nome: Esquema.caracter,
                                                   cpf: Esquema.caracter,
                                                   funcao: Esquema.caracter,
                                                   complemento: Esquema.caracter ])),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

p_entidadeId  = parametros.p_entidadeId?.valor?:nulo;
p_exercicio   = parametros.p_exercicio.valor;
p_consolidado =  parametros.p_consolidado.selecionado.valor;
p_nivelElemento = 5//Numeros.numero(parametros.p_nivelElemento.selecionado.valor);
p_recurso     = parametros.p_recurso?.selecionados?.valor?:nulo; 
p_organograma = parametros.p_organograma?.selecionados.valor?:nulo;
p_funcao    = parametros.p_funcao?.selecionados?.valor?:nulo;
p_subfuncao   = parametros.p_subFuncao?.selecionados?.valor?:nulo;
p_programa    = parametros.p_programa?.selecionados?.valor?:nulo;
p_acao      = parametros.p_acao?.selecionados?.valor?:nulo;
codigoAssinatura = parametros.codigoAssinatura?.selecionado?.valor?:nulo;
p_numeroDespesa =  parametros.p_numeroDespesa?.valor?:nulo;
p_tipo = parametros.p_tipo?.selecionado?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

/*ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)		
/* FIM DAS ASSINATURAS */

configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};

mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);

auxConfiguracaoOrganograma = ""

mapaBalanceteDespesa = [:];

criteriosBalDespesa = "exercicio.ano = $p_exercicio";

se(p_numeroDespesa) {
  p_numeroDespesa = ("" + p_numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("");
  criteriosBalDespesa += " and despesa.numero in ($p_numeroDespesa)";    
}

se(p_entidadeId) { 
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and entidade.id in ($p_entidadeId)"; 
}

se(p_recurso) { 
  p_recurso = ("" + p_recurso).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and recurso.id in ($p_recurso)"; 
}

se(p_organograma) {
  criteriosBalDespesa += " and (";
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

ordenacaoBalDespesa = "entidade.id"//, despesa.organograma.numero, despesa.acao.numero, despesa.numero, recurso.numero asc";

camposBalDespesa = "entidade.nome, despesa.organograma(numero, descricao,nivel), despesa.organograma.organogramaPai(numero,nivel,descricao),despesa.funcao(numero, descricao), despesa.subfuncao(numero, descricao), despesa.programa(numero, descricao), despesa.acao(numero, descricao), despesa.natureza(numero, descricao), "
camposBalDespesa += "despesa.numero,recurso(numero, descricao),despesa.tipo, valorPrevisto, despesa.natureza.nivel, "
camposBalDespesa += "naturezaNivel3(numero, nivel, descricao), naturezaNivel4(numero, nivel, descricao), naturezaNivel5(numero, nivel, descricao),naturezaNivel6(numero, nivel, descricao),naturezaNivel7(numero, nivel, descricao),naturezaNivel8(numero, nivel, descricao),naturezaNivel9(numero, nivel, descricao),naturezaNivel10(numero, nivel, descricao),despesa.organograma.configuracao.id";

movimentacaoDespesa = Dados.contabilidade.v1.loaDespesasConsolidadas.busca(criterio: criteriosBalDespesa, campos: camposBalDespesa, ordenacao: ordenacaoBalDespesa);

percorrer(movimentacaoDespesa) { bDespesa ->
  
  for(i = 10 ; i > 2 ; i-- ) {
    switch(i) {
      case 10:
        nivel     = bDespesa.naturezaNivel10.nivel
        numNatureza = bDespesa.naturezaNivel10.numero
        descNatureza  = bDespesa.naturezaNivel10.descricao        
      break ;
      case 9:
        nivel     = bDespesa.naturezaNivel9.nivel
        numNatureza = bDespesa.naturezaNivel9.numero
        descNatureza  = bDespesa.naturezaNivel9.descricao        
      break ;
      case 8:
        nivel     = bDespesa.naturezaNivel8.nivel
        numNatureza = bDespesa.naturezaNivel8.numero
        descNatureza  = bDespesa.naturezaNivel8.descricao        
      break ;
      case 7:
        nivel     = bDespesa.naturezaNivel7.nivel
        numNatureza = bDespesa.naturezaNivel7.numero
        descNatureza  = bDespesa.naturezaNivel7.descricao        
      break ;
      case 6:
        nivel     = bDespesa.naturezaNivel6.nivel
        numNatureza = bDespesa.naturezaNivel6.numero
        descNatureza  = bDespesa.naturezaNivel6.descricao        
      break ;
      case 5:
        nivel     = bDespesa.naturezaNivel5.nivel
        numNatureza = bDespesa.naturezaNivel5.numero
        descNatureza  = bDespesa.naturezaNivel5.descricao        
      break ;
      case 4:
        nivel     = bDespesa.naturezaNivel4.nivel
        numNatureza = bDespesa.naturezaNivel4.numero
        descNatureza  = bDespesa.naturezaNivel4.descricao        
      break ;
      case 3:
        nivel     = bDespesa.naturezaNivel3.nivel
        numNatureza = bDespesa.naturezaNivel3.numero
        descNatureza  = bDespesa.naturezaNivel3.descricao        
      break ;
    }

    if(Integer.valueOf(String.valueOf(nivel)) != Integer.valueOf(String.valueOf(i))) continue;
    
    nivelDespesa    = bDespesa.despesa.natureza.nivel;
    entidadeDespesa = bDespesa.entidade.nome;
    numDespesa      = bDespesa.despesa.numero;
    numFuncao       = String.format("%02d",bDespesa.despesa.funcao.numero);
    descFuncao      = bDespesa.despesa.funcao.descricao;
    numSubFuncao    = String.format("%03d",bDespesa.despesa.subfuncao.numero);
    descSubFuncao   = bDespesa.despesa.subfuncao.descricao;
    numPrograma     = String.format("%04d",bDespesa.despesa.programa.numero);
    descPrograma    = bDespesa.despesa.programa.descricao;
    numAcao         = bDespesa.despesa.acao.numero;
    descAcao        = bDespesa.despesa.acao.descricao;
    numRecurso      = utilitarios.formatarCampo(mascaraRecurso,bDespesa.recurso.numero);
    descRecurso     = bDespesa.recurso.descricao.maiusculo;  
    valorPrevisto   = bDespesa.valorPrevisto?:0.0;
    auxConfiguracaoOrganograma = bDespesa.despesa.organograma.configuracao.id;
    tipoDespesa = bDespesa.despesa.tipo;
    
    //Orgao
    numOrganogramaOrgao  = bDespesa.despesa.organograma.organogramaPai.numero;
    nivelOrganogramaOrgao  = bDespesa.despesa.organograma.organogramaPai.nivel;
    descOrganogramaOrgao = bDespesa.despesa.organograma.organogramaPai.descricao;
    
    //Unidade
    numOrganograma  = bDespesa.despesa.organograma.numero;
    nivelOrganograma  = bDespesa.despesa.organograma.nivel;
    descOrganograma = bDespesa.despesa.organograma.descricao;
    
    valorDespesa = valorPrevisto;
    
    grupo = [
      entidadeDespesa: entidadeDespesa,
      numOrganograma: numOrganograma,
      descOrganograma: descOrganograma,
      numOrganogramaOrgao: numOrganogramaOrgao,
      descOrganogramaOrgao: descOrganogramaOrgao,
      numFuncao: numFuncao,
      descFuncao: descFuncao,
      numSubFuncao: numSubFuncao,
      descSubFuncao: descSubFuncao,    
      numPrograma: numPrograma,
      descPrograma: descPrograma,
      numAcao: numAcao,
      descAcao: descAcao,
      numNatureza: numNatureza,
      descNatureza: descNatureza,
      numRecurso: numRecurso,
      descRecurso: descRecurso,
      nivel: nivel,
      nivelDespesa: nivelDespesa,
      numDespesa: numDespesa,
      tipoDespesa: tipoDespesa
    ];
    
    se(mapaBalanceteDespesa[grupo]) {
      mapaBalanceteDespesa[grupo] = [
        valorDespesa: mapaBalanceteDespesa[grupo].valorDespesa + valorDespesa
      ];    
    } senao {
      mapaBalanceteDespesa[grupo] = [
        valorDespesa: valorDespesa
      ];
    }
    break
  }
}


/*Nivel Organograma*/
niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas
criterioNiveisOrganogramas = "nivel in (1,2)"

se(auxConfiguracaoOrganograma != ""){
  criterioNiveisOrganogramas += " and configuracao.id = $auxConfiguracaoOrganograma";
}

niveisOrganogramas = niveisOrganogramas.busca(campos: "configuracao.id,nivel,digitos",
                                              criterio: criterioNiveisOrganogramas,
                                              ordenacao: "nivel asc");

auxOrgan = "";
auxUnid = "";
percorrer(niveisOrganogramas){ niveis -> 
  se(niveis.nivel == 1){
    auxOrgan = niveis.digitos;
  }senao{
    se(niveis.nivel == 2){
      auxUnid = niveis.digitos;
    }senao{
      parar();
    }
  }
}


mapaBalanceteDespesa.each{ k, v ->

  se(k.numAcao.size() >= 8 && k.numAcao.subTexto(4,4) != "0000"){
    descAcao = mapaBalanceteDespesa?.find{it.key.numAcao.take(4) == k.numAcao.take(4) && it.key.numAcao.subTexto(4,4) == "0000"}?.key?.descAcao?:k.descAcao;
  }senao{
    descAcao = k.descAcao;
  }
  
  se(p_tipo == "T" || (p_tipo != "T" && p_tipo == k.tipoDespesa)){
    fonte.inserirLinha([
      entidadeDespesa: k.entidadeDespesa,
      numOrganograma: k.numOrganograma.subTexto(auxOrgan,auxUnid),
      descOrganograma: k.descOrganograma,
      numOrganogramaOrgao: k.numOrganogramaOrgao.subTexto(0,auxOrgan),
      descOrganogramaOrgao: k.descOrganogramaOrgao,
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
      descRecurso: k.descRecurso,
      valorDespesa: v.valorDespesa,
      nivel: k.nivel,
      nivelDespesa: k.nivelDespesa,
      numDespesa: k.numDespesa,
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao
    ]);
  }       
}

retornar fonte;