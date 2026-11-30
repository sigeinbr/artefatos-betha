configuracoesCloud = { exercParametro -> 
  parametrosOrcamentarios = Dados.contabilidade.v1.parametrosOrcamentarios;
  camposParametros = "configNaturezaDespesa(id,descricao),configNaturezaReceita(id,descricao),configOrganograma(id,descricao),configRecurso(id,descricao),configFuncional(id,descricao)";
  criterioParametros = "exercicio.ano = $exercParametro";
  
  parametrosOrcamentarios = parametrosOrcamentarios.busca(campos:camposParametros,
                                                          criterio: criterioParametros);
  
  // Alimentando vazio nas variáveis, para posteriormente alimentar
  idConfigRecurso = "";
  idConfigOrganograma = "";
  idConfigNaturezaReceita = "";
  idConfigNaturezaDespesa = "";
  idConfigFuncional = "";
  
  // Alimentando as variáveis 
  percorrer(parametrosOrcamentarios){ parametrosSistemas ->
    idConfigRecurso = parametrosSistemas.configRecurso.id;
    idConfigOrganograma = parametrosSistemas.configOrganograma.id;
    idConfigNaturezaReceita = parametrosSistemas.configNaturezaReceita.id;
    idConfigNaturezaDespesa = parametrosSistemas.configNaturezaDespesa.id;
    idConfigFuncional = parametrosSistemas.configFuncional.id;
    parar();
  } 
  
  listaConfiguracoes = [:];
  
  listaConfiguracoes[[configuracao : "NATUREZA_DESPESA"]] = [configuracao : "NATUREZA_DESPESA", id: idConfigNaturezaDespesa];
  listaConfiguracoes[[configuracao : "NATUREZA_RECEITA"]] = [configuracao : "NATUREZA_RECEITA", id: idConfigNaturezaReceita];
  listaConfiguracoes[[configuracao : "RECURSO"]] = [configuracao : "RECURSO", id: idConfigRecurso];
  listaConfiguracoes[[configuracao : "ORGANOGRAMA"]] = [configuracao : "ORGANOGRAMA", id: idConfigOrganograma];
  listaConfiguracoes[[configuracao : "FUNCIONAL"]] = [configuracao : "FUNCIONAL", id: idConfigFuncional];
  retornar listaConfiguracoes
}

formatacaoMascara = { listaConfiguracao ->
  listaFormatacao  = [] ;
  
  // pega a mascara das naturezas da despesa
  se(listaConfiguracao.configuracao == "NATUREZA_DESPESA"){
    nivelElemento = Dados.contabilidade.v1.nivelNaturezaDespesa;
    camposNivelElemento = "separador,digitos";
    criterioNivelElemento = "configuracao.id = $listaConfiguracao.id";
    ordenacaoNivelElemento = "nivel asc";
    
    nivelElemento = nivelElemento.busca(campos:camposNivelElemento,
                                        criterio: criterioNivelElemento,
                                        ordenacao: ordenacaoNivelElemento);
    percorrer(nivelElemento){ nivelElemento -> 
      listaFormatacao  << [digitos: nivelElemento.digitos  , separador: nivelElemento.separador];
    }
  }
  // pega a mascara das naturezas da receita
  se(listaConfiguracao.configuracao == "NATUREZA_RECEITA"){
    nivelNaturezaReceita = Dados.contabilidade.v1.nivelNaturezaReceita;
    camposNivelNaturezaReceita = "separador,digitos";
    criterioNivelNaturezaReceita = "configuracao.id = $listaConfiguracao.id";
    ordenacaoNivelNaturezaReceita = "nivel asc";
    
    nivelNaturezaReceita = nivelNaturezaReceita.busca(campos:camposNivelNaturezaReceita,
                                                      criterio: criterioNivelNaturezaReceita,
                                                      ordenacao: ordenacaoNivelNaturezaReceita);
    percorrer(nivelNaturezaReceita){ nivelNaturezaReceita -> 
      listaFormatacao  << [digitos: nivelNaturezaReceita.digitos  , separador: nivelNaturezaReceita.separador];
    }
  }
  // pega a mascara das naturezas da recurso
  se(listaConfiguracao.configuracao == "RECURSO"){
    nivelRecurso = Dados.contabilidade.v1.niveisRecursos;
    camposNivelRecurso = "separador,digitos";
    criterioNivelRecurso = "configuracao.id = $listaConfiguracao.id";
    ordenacaoNivelRecurso = "nivel asc";
    
    nivelRecurso = nivelRecurso.busca(campos:camposNivelRecurso,
                                      criterio: criterioNivelRecurso,
                                      ordenacao: ordenacaoNivelRecurso);
    percorrer(nivelRecurso){ nivelRecurso -> 
      listaFormatacao  << [digitos: nivelRecurso.digitos  , separador: nivelRecurso.separador];
    }
  }  
  // pega a mascara das naturezas da organograma
  se(listaConfiguracao.configuracao == "ORGANOGRAMA"){
    nivelOrganograma = Dados.contabilidade.v1.niveisOrganogramas ;
    camposNivelOrganograma = "separador,digitos";
    criterioNivelOrganograma = "configuracao.id = $listaConfiguracao.id";
    ordenacaoNivelOrganograma = "nivel asc";
    
    nivelOrganograma = nivelOrganograma.busca(campos:camposNivelOrganograma,
                                              criterio: criterioNivelOrganograma,
                                              ordenacao: ordenacaoNivelOrganograma);
    percorrer(nivelOrganograma){ nivelOrganograma -> 
      listaFormatacao  << [digitos: nivelOrganograma.digitos  , separador: nivelOrganograma.separador];
    }
  }
  se(listaConfiguracao.configuracao == "PLANO_CONTAS"){
    fonteNivelConfiguracaoPlanoContas = Dados.contabilidade.v1.nivelConfiguracaoPlanoContas;
    criterioNivelConfiguracaoPlanoContas = "configuracao.id = $listaConfiguracao.id"
    dadosNivelConfiguracaoPlanoContas = fonteNivelConfiguracaoPlanoContas.busca(campos:"separador, digitos",
                                                                                criterio:criterioNivelConfiguracaoPlanoContas,
                                                                               	ordenacao:"nivel asc")
    
    percorrer (dadosNivelConfiguracaoPlanoContas) { incpc ->
      listaFormatacao << [digitos: incpc.digitos, separador: incpc.separador]
    }
  }
  retornar listaFormatacao
}

formatarCampo = { listaConfig ,campo ->
  campoFormatado = "";
  digitosAux = 0;
  
  percorrer(listaConfig){ nivel -> 
    se(campoFormatado.tamanho == 0){
      campoFormatado = campo.subTexto(0,nivel.digitos);
      digitosAux = digitosAux + nivel.digitos;
    }senao{
      campoFormatado += "$nivel.separador" + campo.subTexto(digitosAux,nivel.digitos);
      digitosAux = digitosAux + nivel.digitos;
    }
  }
  
  retornar campoFormatado
}

formatarCampoPadrao = { tipo,campo ->
  campoFormatado = "";
  // verifica os tipos para formatar o campo
  se(tipo == "CNPJ"){
    campoFormatado = campo.subTexto(0,2) + ".";
    campoFormatado += campo.subTexto(2,3) + ".";
    campoFormatado += campo.subTexto(5,3) + "/";
    campoFormatado += campo.subTexto(8,4) + "-";
    campoFormatado += campo.subTexto(12,2);
  }
  se(tipo == "CPF"){
    campoFormatado = campo.subTexto(0,3) + ".";
    campoFormatado += campo.subTexto(3,3) + ".";
    campoFormatado += campo.subTexto(6,3) + "-";
    campoFormatado += campo.subTexto(9,2);
  }
  se(tipo == "CEP"){
    campoFormatado = campo.esquerda(5) + "-" + campo.direita(3);
  }
  se(tipo == "TELEFONE"){
    se(campo.tamanho == 11){
      campoFormatado = "(" + campo.subTexto(0,2) + ")";
      campoFormatado += " "+ campo.subTexto(2,5) + "-";
      campoFormatado += campo.subTexto(7,4);
    }senao{
      campoFormatado = "(" + campo.subTexto(0,2) + ")";
      campoFormatado += " "+ campo.subTexto(2,4) + "-";
      campoFormatado += campo.subTexto(6,4);		
    }
  }
  retornar campoFormatado
}
Scripts.exportar(
  configuracoesCloud : configuracoesCloud,
  formatacaoMascara : formatacaoMascara,
  formatarCampo : formatarCampo,
  formatarCampoPadrao : formatarCampoPadrao
)