getToken = { param ->
  API = "https://plataforma-oauth.betha.cloud/auth/oauth2/tokeninfo?access_token=".concat(param)
  def servico = Http.servico(API).GET()
  result = JSON.ler(servico.conteudo())
  retornar result
}


validaChaveAcesso = { chave ->
  if(!chave){
    suspender("\n[ERRO] - Não foi identificado nenhuma chave de integração.\nAcesse o sistema responsável pela integração,\nentre no gerenciador de acessos e cadastre uma chave de integração valida.")
  } 
  result = getToken(chave);
  if(result.expired == true){   
    suspender('\n[ERRO] - A sua chave de acesso expirou, entre em contato com o sua revenda ou filial!')
  }else if(result.error == "not_found"){
    suspender('\n[ERRO] - A chave de acesso não é uma chave valida, entre em contato com o sua revenda ou filial!')
  }
}

// função que replica zeros (para fazer mais generico, temos como passar o que queremos replicar como parâmetro também, e a quantidade a ser replicada)
completarComZeros = { qtd -> 
  zeros = "" 
  percorrer(de:1, ate: qtd){ z ->
    zeros+="0";
  }
  retornar zeros
}

// funcao configuracoes do cloud
configuracoesCloud = { exercParametro -> 
  parametrosOrcamentarios = Dados.contabilidade.v1.parametrosOrcamentarios;
  camposParametros = "configNaturezaDespesa(id,descricao),configNaturezaReceita(id,descricao),configOrganograma(id,descricao),configRecurso(id,descricao),configFuncional(id,descricao)";
  criterioParametros = "exercicio.ano in ($exercParametro)";
  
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
  
  listaConfiguracoes = [];
  listaConfiguracoes << [configuracao : "NATUREZA_DESPESA",id: idConfigNaturezaDespesa];
  listaConfiguracoes << [configuracao : "NATUREZA_RECEITA",id: idConfigNaturezaReceita];
  listaConfiguracoes << [configuracao : "RECURSO",id: idConfigRecurso];
  listaConfiguracoes << [configuracao : "ORGANOGRAMA",id: idConfigOrganograma];
  listaConfiguracoes << [configuracao : "FUNCIONAL",id: idConfigFuncional];
  
  retornar listaConfiguracoes
}

// funcao configuracoes do cloud VERSÃO 2
configuracoesCloudV2 = { exercParametro -> 
  def parametrosOrcamentarios = Dados.contabilidade.v1.parametrosOrcamentarios.busca(
    campos:"configNaturezaDespesa(id,descricao),configNaturezaReceita(id,descricao),configOrganograma(id,descricao),configRecurso(id,descricao),configFuncional(id,descricao)",
    criterio: "exercicio.ano = $exercParametro",
    primeiro : true
  )
  return [
    naturezaDespesa : parametrosOrcamentarios.configNaturezaDespesa.id?:null,
    naturezaReceita : parametrosOrcamentarios.configNaturezaReceita.id?:null,
    recurso         : parametrosOrcamentarios.configRecurso.id?:null, 
    organograma     : parametrosOrcamentarios.configOrganograma.id?:null,
    funcional       : parametrosOrcamentarios.configFuncional.id?:null
  ]
}


// utilitários para formaras campos, 
/*
parâmetros:
tipo -> CNPJ,CPF,CEP,TELEFONE (acrescentar outros tipos caso queira)
campo -> recebe o conteúdo a ser formatado
*/
formatacoesUtilitarias = { tipo,campo ->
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

/*
RECEDE POR PARAMETRO O QUE O USUÁRIO DESEJA FORMATAR E FAZ A FORMATAÇÃO.
*/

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
  retornar listaFormatacao
}

/*
FORMATA DE ACORDO COM AS CONFIGURAÇÕES DO SISTEMA
Parametros:
tipo -> RECURSO, ORGANOGRAMA, NATUREZA_DESPESA, NATUREZA_RECEITA,FUNCAO, CONTA_CONTABIL
listaConfig  -> Recebe uma lista com os dados da configuração a ser formatada;
campo -> Recebe o campo para formatar;
*/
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

/*GET ID PLANO DE CONTAS*/
getPlanoContas = { idEntidade,exercicio ->
  configuracaoPlanoContasId = "";
  identificaParametro = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id ="+ idEntidade + " and exercicio.ano = " + exercicio, campos: "configuracao.id");        
  percorrer(identificaParametro){item2 ->
    configuracaoPlanoContasId = item2.configuracao.id
  }   
  retornar configuracaoPlanoContasId
}

// FORMATAÇÃO PARAMETRO DE NUMERO CONTROLE CON-27565
numeracaoDocumentoNumeroControle = { intervalo ->
  criterioItem = "";
  listaNumeros = [];
  filtroNumeroControle = "";
  filtroNumeroControleIndividual = "";
  filtroIntervaloNumeroControle = [] ;
  // unique retira as duplicidades da lista
  percorrer(intervalo.unique()){   
    // verifica se o item a ser percorrido é de intervalos por meio de expressão regular
    se(item.expressao(~/-/).encontrouPadrao()){ 
      // variaveis auxiliares
      intervaloAux = (""+item); // converte par string o conteúdo do intervalo
      tamanhoAux = intervaloAux.tamanho;
      // lista de posições 
      listaPosicoes = [];
      // percorrendo a string para achar a posição inicial e final
      percorrer(item.expressao(~/-/)){ aux -> 
        listaPosicoes << [posicaoInicialAux: aux.posicaoInicial() , posicaoFinalAux: aux.posicaoFinal()]
      }
      se(Integer.valueOf(listaPosicoes[0].posicaoInicialAux) == 0 ){continuar()} // 
      // intervalo de números de empenhos
      aux1 = Integer.valueOf(intervaloAux.subTexto(0,Integer.valueOf(listaPosicoes[0].posicaoInicialAux)));
      // se a lista de intervalor tiver mais de um item ex: 10-20-30 não vmaos por padrão considerar apenas o primeiro intervado
      se(listaPosicoes.size() > 1){
        aux2 = Integer.valueOf(intervaloAux.subTexto(listaPosicoes[0].posicaoFinalAux,(listaPosicoes[1].posicaoInicialAux - Integer.valueOf(listaPosicoes[0].posicaoFinalAux))));
      }senao{
        aux2 = Integer.valueOf(intervaloAux.subTexto(Integer.valueOf(listaPosicoes[0].posicaoFinalAux),(tamanhoAux - Integer.valueOf(listaPosicoes[0].posicaoFinalAux))));
      }
      // aqui será feito o filtro e inserido o mesmo dentro de uma lista para montar os filtros de intervalo depois
      se(aux1 <= aux2){
        filtroIntervaloNumeroControle << "(documento.documentoEscrituracaoNumeroControle >= $aux1 and documento.documentoEscrituracaoNumeroControle <= $aux2)";
      }senao{
        filtroIntervaloNumeroControle << "(documento.documentoEscrituracaoNumeroControle >= $aux2 and documento.documentoEscrituracaoNumeroControle <= $aux1)";
      }
    }senao{ // caso não seja de intervalos podemos inserir direto na lista de numeros de empenhos.
      listaNumeros << item;
    }  
  } 
  tamanhoListaNumeros = listaNumeros.size(); // pega o numero de itens dentro da lista de números de empenhos
  // retirando a lista de numero de tipo lista e mudando para o tipo string sem as  [ ] 
  listaNumeros = (""+listaNumeros).substituir("[","").substituir("]","");
  
  se(tamanhoListaNumeros > 0){  filtroNumeroControleIndividual += " documento.documentoEscrituracaoNumeroControle in ($listaNumeros) " }
  filtroIntervaloAux = ""; 
  tamanhoListaIntervalosEmpenhos = filtroIntervaloNumeroControle.size(); // tamanho da lista de criterio que temos para intervalos de empenhos
  // percorrer a lista de condições e vamos montando o filtro de intervalos
  percorrer(filtroIntervaloNumeroControle){ aux ->
    se(filtroIntervaloAux == "" ){
      filtroIntervaloAux += aux; // inserindo o primeiro registro de intervalo dentro da variavel auxiliar responsavel por criar o intervalo
      se(tamanhoListaIntervalosEmpenhos > 1){filtroIntervaloAux += " or "}
    }senao{
      filtroIntervaloAux += aux;
      se(indice < (tamanhoListaIntervalosEmpenhos-1) ){ filtroIntervaloAux += " or "} // colocando o or para proxima condição
    }
  }
  // adiciona os ( ) para fechar o escopo dos or's 
  se(tamanhoListaIntervalosEmpenhos > 1){filtroIntervaloAux = "($filtroIntervaloAux)"}
  // verifica se já existe filtros adicionados dentro do criterio de empenhos 
  se(filtroNumeroControleIndividual == ""){
    filtroNumeroControle += filtroIntervaloAux
  }senao{
    se(filtroIntervaloAux == ""){
      filtroNumeroControle += filtroNumeroControleIndividual
    }senao{ 
      filtroNumeroControle += "($filtroNumeroControleIndividual or $filtroIntervaloAux)"
    }
  }
  
  retornar filtroNumeroControle
}


// númeração de documentos em lote
numeracaoDocumentosLotes = { intervalo ->
  //intervalo = parametros.teste.selecionados.valor;
  //imprimir intervalo;
  
  criterioItem = "";
  listaNumeros = [];
  filtroEmpenho = "";
  filtroEmpenhoIndividual = "";
  filtroIntervaloEmpenhos = [] ;
  // unique retira as duplicidades da lista
  percorrer(intervalo.unique()){   
    // verifica se o item a ser percorrido é de intervalos por meio de expressão regular
    se(item.expressao(~/-/).encontrouPadrao()){ 
      // variaveis auxiliares
      intervaloAux = (""+item); // converte par string o conteúdo do intervalo
      tamanhoAux = intervaloAux.tamanho;
      // lista de posições 
      listaPosicoes = [];
      // percorrendo a string para achar a posição inicial e final
      percorrer(item.expressao(~/-/)){ aux -> 
        listaPosicoes << [posicaoInicialAux: aux.posicaoInicial() , posicaoFinalAux: aux.posicaoFinal()]
      }
      se(Integer.valueOf(listaPosicoes[0].posicaoInicialAux) == 0 ){continuar()} // 
      // intervalo de números de empenhos
      aux1 = Integer.valueOf(intervaloAux.subTexto(0,Integer.valueOf(listaPosicoes[0].posicaoInicialAux)));
      // se a lista de intervalor tiver mais de um item ex: 10-20-30 não vmaos por padrão considerar apenas o primeiro intervado
      se(listaPosicoes.size() > 1){
        aux2 = Integer.valueOf(intervaloAux.subTexto(listaPosicoes[0].posicaoFinalAux,(listaPosicoes[1].posicaoInicialAux - Integer.valueOf(listaPosicoes[0].posicaoFinalAux))));
      }senao{
        aux2 = Integer.valueOf(intervaloAux.subTexto(Integer.valueOf(listaPosicoes[0].posicaoFinalAux),(tamanhoAux - Integer.valueOf(listaPosicoes[0].posicaoFinalAux))));
      }
      // aqui será feito o filtro e inserido o mesmo dentro de uma lista para montar os filtros de intervalo depois
      se(aux1 <= aux2){
        filtroIntervaloEmpenhos << "(numeroCadastro.numero >= $aux1 and numeroCadastro.numero <= $aux2)";
      }senao{
        filtroIntervaloEmpenhos << "(numeroCadastro.numero >= $aux2 and numeroCadastro.numero <= $aux1)";
      }
    }senao{ // caso não seja de intervalos podemos inserir direto na lista de numeros de empenhos.
      listaNumeros << item;
    }  
  } 
  tamanhoListaNumeros = listaNumeros.size(); // pega o numero de itens dentro da lista de números de empenhos
  // retirando a lista de numero de tipo lista e mudando para o tipo string sem as  [ ] 
  listaNumeros = (""+listaNumeros).substituir("[","").substituir("]","");
  
  //  se(filtroEmpenhoIndividual == ""){
  se(tamanhoListaNumeros > 0){  filtroEmpenhoIndividual += " numeroCadastro.numero in ($listaNumeros) " }
  //  }senao{
  //    se(tamanhoListaNumeros > 0){  filtroEmpenhoIndividual += " and numeroCadastro.numero in ($listaNumeros) " }
  //  }
  // variavel auxiliar para gerar os números
  filtroIntervaloAux = ""; 
  tamanhoListaIntervalosEmpenhos = filtroIntervaloEmpenhos.size(); // tamanho da lista de criterio que temos para intervalos de empenhos
  // percorrer a lista de condições e vamos montando o filtro de intervalos
  percorrer(filtroIntervaloEmpenhos){ aux ->
    se(filtroIntervaloAux == "" ){
      filtroIntervaloAux += aux; // inserindo o primeiro registro de intervalo dentro da variavel auxiliar responsavel por criar o intervalo
      se(tamanhoListaIntervalosEmpenhos > 1){filtroIntervaloAux += " or "}
    }senao{
      filtroIntervaloAux += aux;
      se(indice < (tamanhoListaIntervalosEmpenhos-1) ){ filtroIntervaloAux += " or "} // colocando o or para proxima condição
    }
  }
  // adiciona os ( ) para fechar o escopo dos or's 
  se(tamanhoListaIntervalosEmpenhos > 1){filtroIntervaloAux = "($filtroIntervaloAux)"}
  // verifica se já existe filtros adicionados dentro do criterio de empenhos 
  se(filtroEmpenhoIndividual == ""){
    filtroEmpenho += filtroIntervaloAux
  }senao{
    se(filtroIntervaloAux == ""){
      filtroEmpenho += filtroEmpenhoIndividual
    }senao{ 
      filtroEmpenho += "($filtroEmpenhoIndividual or $filtroIntervaloAux)"
    }
  }
  
  retornar filtroEmpenho
}

// númeração de documentos em lote (SUBEMPENHOS)
numeracaoDocumentosLotesSubEmpenho = { intervalo ->
  //intervalo = parametros.teste.selecionados.valor;
  //imprimir intervalo;
  
  criterioItem = "";
  listaNumeros = [];
  filtroSubEmpenho = "";
  filtroSubEmpenhoIndividual = "";
  filtroIntervaloSubEmpenhos = [] ;
  // unique retira as duplicidades da lista
  percorrer(intervalo.unique()){   
    // verifica se o item a ser percorrido é de intervalos por meio de expressão regular
    se(item.expressao(~/-/).encontrouPadrao()){ 
      // variaveis auxiliares
      intervaloAux = (""+item); // converte par string o conteúdo do intervalo
      tamanhoAux = intervaloAux.tamanho;
      // lista de posições 
      listaPosicoes = [];
      // percorrendo a string para achar a posição inicial e final
      percorrer(item.expressao(~/-/)){ aux -> 
        listaPosicoes << [posicaoInicialAux: aux.posicaoInicial() , posicaoFinalAux: aux.posicaoFinal()]
      }
      se(Integer.valueOf(listaPosicoes[0].posicaoInicialAux) == 0 ){continuar()} // 
      // intervalo de números de empenhos
      aux1 = Integer.valueOf(intervaloAux.subTexto(0,Integer.valueOf(listaPosicoes[0].posicaoInicialAux)));
      // se a lista de intervalor tiver mais de um item ex: 10-20-30 não vmaos por padrão considerar apenas o primeiro intervado
      se(listaPosicoes.size() > 1){
        aux2 = Integer.valueOf(intervaloAux.subTexto(listaPosicoes[0].posicaoFinalAux,(listaPosicoes[1].posicaoInicialAux - Integer.valueOf(listaPosicoes[0].posicaoFinalAux))));
      }senao{
        aux2 = Integer.valueOf(intervaloAux.subTexto(Integer.valueOf(listaPosicoes[0].posicaoFinalAux),(tamanhoAux - Integer.valueOf(listaPosicoes[0].posicaoFinalAux))));
      }
      // aqui será feito o filtro e inserido o mesmo dentro de uma lista para montar os filtros de intervalo depois
      se(aux1 <= aux2){
        filtroIntervaloSubEmpenhos << "(numero >= $aux1 and numero <= $aux2)";
      }senao{
        filtroIntervaloSubEmpenhos << "(numero >= $aux2 and numero <= $aux1)";
      }
    }senao{ // caso não seja de intervalos podemos inserir direto na lista de numeros de empenhos.
      listaNumeros << item;
    }  
  } 
  tamanhoListaNumeros = listaNumeros.size(); // pega o numero de itens dentro da lista de números de empenhos
  // retirando a lista de numero de tipo lista e mudando para o tipo string sem as  [ ] 
  listaNumeros = (""+listaNumeros).substituir("[","").substituir("]","");
  
  //  se(filtroEmpenhoIndividual == ""){
  se(tamanhoListaNumeros > 0){  filtroSubEmpenhoIndividual += " numero in ($listaNumeros) " }
  //  }senao{
  //    se(tamanhoListaNumeros > 0){  filtroSubEmpenhoIndividual += " and numero in ($listaNumeros) " }
  //  }
  // variavel auxiliar para gerar os números
  filtroIntervaloAux = ""; 
  tamanhoListaIntervalosSubEmpenhos = filtroIntervaloSubEmpenhos.size(); // tamanho da lista de criterio que temos para intervalos de empenhos
  // percorrer a lista de condições e vamos montando o filtro de intervalos
  percorrer(filtroIntervaloSubEmpenhos){ aux ->
    se(filtroIntervaloAux == "" ){
      filtroIntervaloAux += aux; // inserindo o primeiro registro de intervalo dentro da variavel auxiliar responsavel por criar o intervalo
      se(tamanhoListaIntervalosSubEmpenhos > 1){filtroIntervaloAux += " or "}
    }senao{
      filtroIntervaloAux += aux;
      se(indice < (tamanhoListaIntervalosSubEmpenhos-1) ){ filtroIntervaloAux += " or "} // colocando o or para proxima condição
    }
  }
  // adiciona os ( ) para fechar o escopo dos or's 
  se(tamanhoListaIntervalosSubEmpenhos > 1){filtroIntervaloAux = "($filtroIntervaloAux)"}
  // verifica se já existe filtros adicionados dentro do criterio de empenhos 
  se(filtroSubEmpenhoIndividual == ""){
    filtroSubEmpenho += filtroIntervaloAux
  }senao{
    se(filtroIntervaloAux == ""){
      filtroSubEmpenho += filtroSubEmpenhoIndividual
    }senao{ 
      filtroSubEmpenho += "($filtroSubEmpenhoIndividual or $filtroIntervaloAux)"
    }
  }
  
  retornar filtroSubEmpenho
}

// númeração de documentos em lote (ORDEM DE PAGAMENTO)
numeracaoDocumentosLotesOrdem = { intervalo ->
  //intervalo = parametros.teste.selecionados.valor;
  //imprimir intervalo;
  
  criterioItem = "";
  listaNumeros = [];
  filtroOrdem = "";
  filtroOrdemIndividual = "";
  filtroIntervaloOrdem = [] ;
  // unique retira as duplicidades da lista
  percorrer(intervalo.unique()){   
    // verifica se o item a ser percorrido é de intervalos por meio de expressão regular
    se(item.expressao(~/-/).encontrouPadrao()){ 
      // variaveis auxiliares
      intervaloAux = (""+item); // converte par string o conteúdo do intervalo
      tamanhoAux = intervaloAux.tamanho;
      // lista de posições 
      listaPosicoes = [];
      // percorrendo a string para achar a posição inicial e final
      percorrer(item.expressao(~/-/)){ aux -> 
        listaPosicoes << [posicaoInicialAux: aux.posicaoInicial() , posicaoFinalAux: aux.posicaoFinal()]
      }
      se(Integer.valueOf(listaPosicoes[0].posicaoInicialAux) == 0 ){continuar()} // 
      // intervalo de números de ordem
      aux1 = Integer.valueOf(intervaloAux.subTexto(0,Integer.valueOf(listaPosicoes[0].posicaoInicialAux)));
      // se a lista de intervalor tiver mais de um item ex: 10-20-30 não vmaos por padrão considerar apenas o primeiro intervado
      se(listaPosicoes.size() > 1){
        aux2 = Integer.valueOf(intervaloAux.subTexto(listaPosicoes[0].posicaoFinalAux,(listaPosicoes[1].posicaoInicialAux - Integer.valueOf(listaPosicoes[0].posicaoFinalAux))));
      }senao{
        aux2 = Integer.valueOf(intervaloAux.subTexto(Integer.valueOf(listaPosicoes[0].posicaoFinalAux),(tamanhoAux - Integer.valueOf(listaPosicoes[0].posicaoFinalAux))));
      }
      // aqui será feito o filtro e inserido o mesmo dentro de uma lista para montar os filtros de intervalo depois
      se(aux1 <= aux2){
        filtroIntervaloOrdem << "(pagamento.numeroCadastro.numero >= $aux1 and pagamento.numeroCadastro.numero <= $aux2)";
      }senao{
        filtroIntervaloOrdem << "(pagamento.numeroCadastro.numero >= $aux2 and pagamento.numeroCadastro.numero <= $aux1)";
      }
    }senao{ // caso não seja de intervalos podemos inserir direto na lista de numeros de ordem.
      listaNumeros << item;
    }  
  } 
  tamanhoListaNumeros = listaNumeros.size(); // pega o numero de itens dentro da lista de números de ordem
  // retirando a lista de numero de tipo lista e mudando para o tipo string sem as  [ ] 
  listaNumeros = (""+listaNumeros).substituir("[","").substituir("]","");
  
  //  se(filtroOrdemIndividual == ""){
  se(tamanhoListaNumeros > 0){  filtroOrdemIndividual += " pagamento.numeroCadastro.numero in ($listaNumeros) " }
  //  }senao{
  //    se(tamanhoListaNumeros > 0){  filtroOrdemIndividual += " and numeroCadastro.numero in ($listaNumeros) " }
  //  }
  // variavel auxiliar para gerar os números
  filtroIntervaloAux = ""; 
  tamanhoListaIntervalosOrdem = filtroIntervaloOrdem.size(); // tamanho da lista de criterio que temos para intervalos de ordem
  // percorrer a lista de condições e vamos montando o filtro de intervalos
  percorrer(filtroIntervaloOrdem){ aux ->
    se(filtroIntervaloAux == "" ){
      filtroIntervaloAux += aux; // inserindo o primeiro registro de intervalo dentro da variavel auxiliar responsavel por criar o intervalo
      se(tamanhoListaIntervalosOrdem > 1){filtroIntervaloAux += " or "}
    }senao{
      filtroIntervaloAux += aux;
      se(indice < (tamanhoListaIntervalosOrdem-1) ){ filtroIntervaloAux += " or "} // colocando o or para proxima condição
    }
  }
  // adiciona os ( ) para fechar o escopo dos or's 
  se(tamanhoListaIntervalosOrdem > 1){filtroIntervaloAux = "($filtroIntervaloAux)"}
  // verifica se já existe filtros adicionados dentro do criterio de ordem
  se(filtroOrdemIndividual == ""){
    filtroOrdem += filtroIntervaloAux
  }senao{
    se(filtroIntervaloAux == ""){
      filtroOrdem += filtroOrdemIndividual
    }senao{ 
      filtroOrdem += "($filtroOrdemIndividual or $filtroIntervaloAux)"
    }
  }
  
  retornar filtroOrdem
}

// númeração de documentos em lote (LIQUIDAÇÃO)
numeracaoDocumentosLotesLiquidacao = { intervalo ->
  //intervalo = parametros.teste.selecionados.valor;
  //imprimir intervalo;
  
  criterioItem = "";
  listaNumeros = [];
  filtroLiquidacao = "";
  filtroLiquidacaoIndividual = "";
  filtroIntervaloOrdem = [] ;
  // unique retira as duplicidades da lista
  percorrer(intervalo.unique()){   
    // verifica se o item a ser percorrido é de intervalos por meio de expressão regular
    se(item.expressao(~/-/).encontrouPadrao()){ 
      // variaveis auxiliares
      intervaloAux = (""+item); // converte par string o conteúdo do intervalo
      tamanhoAux = intervaloAux.tamanho;
      // lista de posições 
      listaPosicoes = [];
      // percorrendo a string para achar a posição inicial e final
      percorrer(item.expressao(~/-/)){ aux -> 
        listaPosicoes << [posicaoInicialAux: aux.posicaoInicial() , posicaoFinalAux: aux.posicaoFinal()]
      }
      se(Integer.valueOf(listaPosicoes[0].posicaoInicialAux) == 0 ){continuar()} // 
      // intervalo de números de ordem
      aux1 = Integer.valueOf(intervaloAux.subTexto(0,Integer.valueOf(listaPosicoes[0].posicaoInicialAux)));
      // se a lista de intervalor tiver mais de um item ex: 10-20-30 não vmaos por padrão considerar apenas o primeiro intervado
      se(listaPosicoes.size() > 1){
        aux2 = Integer.valueOf(intervaloAux.subTexto(listaPosicoes[0].posicaoFinalAux,(listaPosicoes[1].posicaoInicialAux - Integer.valueOf(listaPosicoes[0].posicaoFinalAux))));
      }senao{
        aux2 = Integer.valueOf(intervaloAux.subTexto(Integer.valueOf(listaPosicoes[0].posicaoFinalAux),(tamanhoAux - Integer.valueOf(listaPosicoes[0].posicaoFinalAux))));
      }
      // aqui será feito o filtro e inserido o mesmo dentro de uma lista para montar os filtros de intervalo depois
      se(aux1 <= aux2){
        filtroIntervaloOrdem << "(liquidacao.numeroCadastro.numero >= $aux1 and liquidacao.numeroCadastro.numero <= $aux2)";
      }senao{
        filtroIntervaloOrdem << "(liquidacao.numeroCadastro.numero >= $aux2 and liquidacao.numeroCadastro.numero <= $aux1)";
      }
    }senao{ // caso não seja de intervalos podemos inserir direto na lista de numeros de ordem.
      listaNumeros << item;
    }  
  } 
  tamanhoListaNumeros = listaNumeros.size(); // pega o numero de itens dentro da lista de números de ordem
  // retirando a lista de numero de tipo lista e mudando para o tipo string sem as  [ ] 
  listaNumeros = (""+listaNumeros).substituir("[","").substituir("]","");
  
  //  se(filtroLiquidacaoIndividual == ""){
  se(tamanhoListaNumeros > 0){  filtroLiquidacaoIndividual += " liquidacao.numeroCadastro.numero in ($listaNumeros) " }
  
  // variavel auxiliar para gerar os números
  filtroIntervaloAux = ""; 
  tamanhoListaIntervalosOrdem = filtroIntervaloOrdem.size(); // tamanho da lista de criterio que temos para intervalos de ordem
  // percorrer a lista de condições e vamos montando o filtro de intervalos
  percorrer(filtroIntervaloOrdem){ aux ->
    se(filtroIntervaloAux == "" ){
      filtroIntervaloAux += aux; // inserindo o primeiro registro de intervalo dentro da variavel auxiliar responsavel por criar o intervalo
      se(tamanhoListaIntervalosOrdem > 1){filtroIntervaloAux += " or "}
    }senao{
      filtroIntervaloAux += aux;
      se(indice < (tamanhoListaIntervalosOrdem-1) ){ filtroIntervaloAux += " or "} // colocando o or para proxima condição
    }
  }
  // adiciona os ( ) para fechar o escopo dos or's 
  se(tamanhoListaIntervalosOrdem > 1){filtroIntervaloAux = "($filtroIntervaloAux)"}
  // verifica se já existe filtros adicionados dentro do criterio de ordem
  se(filtroLiquidacaoIndividual == ""){
    filtroLiquidacao += filtroIntervaloAux
  }senao{
    se(filtroIntervaloAux == ""){
      filtroLiquidacao += filtroLiquidacaoIndividual
    }senao{ 
      filtroLiquidacao += "($filtroLiquidacaoIndividual or $filtroIntervaloAux)"
    }
  }
  
  retornar filtroLiquidacao
}

// númeração de documentos em lote (EMPENHO.NUMERO)
numeracaoDocumentosLotesEmp = { intervalo ->
  
  criterioItem = "";
  listaNumeros = [];
  filtroEmpenho = "";
  filtroEmpenhoIndividual = "";
  filtroIntervaloEmpenho = [] ;
  // unique retira as duplicidades da lista
  percorrer(intervalo.unique()){   
    // verifica se o item a ser percorrido é de intervalos por meio de expressão regular
    se(item.expressao(~/-/).encontrouPadrao()){ 
      // variaveis auxiliares
      intervaloAux = (""+item); // converte par string o conteúdo do intervalo
      tamanhoAux = intervaloAux.tamanho;
      // lista de posições 
      listaPosicoes = [];
      // percorrendo a string para achar a posição inicial e final
      percorrer(item.expressao(~/-/)){ aux -> 
        listaPosicoes << [posicaoInicialAux: aux.posicaoInicial() , posicaoFinalAux: aux.posicaoFinal()]
      }
      se(Integer.valueOf(listaPosicoes[0].posicaoInicialAux) == 0 ){continuar()} // 
      // intervalo de números de ordem
      aux1 = Integer.valueOf(intervaloAux.subTexto(0,Integer.valueOf(listaPosicoes[0].posicaoInicialAux)));
      // se a lista de intervalor tiver mais de um item ex: 10-20-30 não vmaos por padrão considerar apenas o primeiro intervado
      se(listaPosicoes.size() > 1){
        aux2 = Integer.valueOf(intervaloAux.subTexto(listaPosicoes[0].posicaoFinalAux,(listaPosicoes[1].posicaoInicialAux - Integer.valueOf(listaPosicoes[0].posicaoFinalAux))));
      }senao{
        aux2 = Integer.valueOf(intervaloAux.subTexto(Integer.valueOf(listaPosicoes[0].posicaoFinalAux),(tamanhoAux - Integer.valueOf(listaPosicoes[0].posicaoFinalAux))));
      }
      // aqui será feito o filtro e inserido o mesmo dentro de uma lista para montar os filtros de intervalo depois
      se(aux1 <= aux2){
        filtroIntervaloEmpenho << "(empenho.numero >= $aux1 and empenho.numero <= $aux2)";
      }senao{
        filtroIntervaloEmpenho << "(empenho.numero >= $aux2 and empenho.numero <= $aux1)";
      }
    }senao{ // caso não seja de intervalos podemos inserir direto na lista de numeros de ordem.
      listaNumeros << item;
    }  
  } 
  tamanhoListaNumeros = listaNumeros.size(); // pega o numero de itens dentro da lista de números de ordem
  // retirando a lista de numero de tipo lista e mudando para o tipo string sem as  [ ] 
  listaNumeros = (""+listaNumeros).substituir("[","").substituir("]","");  
  
  se(tamanhoListaNumeros > 0){  filtroEmpenhoIndividual += " empenho.numero in ($listaNumeros) " }
  
  // variavel auxiliar para gerar os números
  filtroIntervaloAux = ""; 
  tamanhoListaIntervalosOrdem = filtroIntervaloEmpenho.size(); // tamanho da lista de criterio que temos para intervalos de ordem
  // percorrer a lista de condições e vamos montando o filtro de intervalos
  percorrer(filtroIntervaloEmpenho){ aux ->
    se(filtroIntervaloAux == "" ){
      filtroIntervaloAux += aux; // inserindo o primeiro registro de intervalo dentro da variavel auxiliar responsavel por criar o intervalo
      se(tamanhoListaIntervalosOrdem > 1){filtroIntervaloAux += " or "}
    }senao{
      filtroIntervaloAux += aux;
      se(indice < (tamanhoListaIntervalosOrdem-1) ){ filtroIntervaloAux += " or "} // colocando o or para proxima condição
    }
  }
  // adiciona os ( ) para fechar o escopo dos or's 
  se(tamanhoListaIntervalosOrdem > 1){filtroIntervaloAux = "($filtroIntervaloAux)"}
  // verifica se já existe filtros adicionados dentro do criterio de ordem
  se(filtroEmpenhoIndividual == ""){
    filtroEmpenho += filtroIntervaloAux
  }senao{
    se(filtroIntervaloAux == ""){
      filtroEmpenho += filtroEmpenhoIndividual
    }senao{ 
      filtroEmpenho += "($filtroEmpenhoIndividual or $filtroIntervaloAux)"
    }
  }
  
  retornar filtroEmpenho
}

pontuar = { valorInicial ->
  valor = String.valueOf(Numeros.arredonda(BigDecimal.valueOf(valorInicial), 2) + 0.00).replace('.',',')
  
  pulo = 6
  for(def i = 0; i < valor.length(); i++){
    if(valor.length() - pulo > 0){
      esquerda = valor.esquerda(valor.length() - pulo)
      direita = valor.direita(pulo)
      valor = esquerda + '.' + direita
      pulo += 4
    }
  }
  valorFinal = valor.replace('-.','-')
  retornar valorFinal;
}

// funcao para criação da assintura
geraAssinatura = { params , debug = false ->
  
  entidadeParam = ((params.entidade != null && params.entidade != "") ? (params.entidade.toString().replace("[","").replace("]","")) : params.entidade)
  
  listaAssinaturas = []
  // verifica se temos assintura no parâmetro
  if((params.codigoAssinatura != null && params.codigoAssinatura != "") && (entidadeParam != null && entidadeParam != "")){
    if(entidadeParam.expressao(~/[,]+/).encontrouPadrao() == true){
      criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $params.codigoAssinatura and entidade.id = $contextoExecucao.idEntidade";
    }else{
      criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $params.codigoAssinatura and entidade.id = $entidadeParam";
    }
  }else if(params.codigoAssinatura != null && params.codigoAssinatura != ""){
    criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $params.codigoAssinatura";
  }else{
    criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
  }
  if(debug){
    imprimir "Params Assinatura : ${params}"
    imprimir "Criterio Assinatura : ${criteriosAssinantes}"
  }
  // acessa fonte de assintura
  fonteAssinantes = Dados.contabilidade.v1.assinatura
  camposAssinantes = "assinante(nome, cpfFormatado, funcao, complemento)";
  ordenacaoAssinantes = "assinante.ordem asc";
  
  dadosAssinantes = fonteAssinantes.busca(campos: camposAssinantes,
                                          criterio: criteriosAssinantes,
                                          ordenacao: ordenacaoAssinantes );
  
  for(a in dadosAssinantes){
    
    listaAssinaturas << [ nome: a.assinante.nome,
                         cpf: a.assinante.cpfFormatado,
                         funcao: a.assinante.funcao,
                         complemento: a.assinante.complemento ];
    
  }
  
  return listaAssinaturas
  
}

// funcao para criação da assintura por configuração 
geraAssinaturaPorConfiguracao = { p_assinatura , debug = false ->
  def listaAssinaturas = []
  
  if(p_assinatura){
    def ftConfig = Dados.contabilidade.v1.configuracaoAssinatura.busca(
      campos: "dataFinal, dataInicial, id, grupoConfiguracaoAssinatura(id, descricao), entidade(id, nome)",
      criterio: "id = ${p_assinatura}",
      primeiro: true)
    def camposAssinatura = "grupoConfiguracaoAssinatura(descricao, id),assinante(id,nome,cpfFormatado,funcao,complemento),dataFinal, dataInicial,ordem , organograma(numero, id, descricao, organogramaPai(numero, id, descricao))"
    def criterioAssinatura = "grupoConfiguracaoAssinatura.id = ${ftConfig.grupoConfiguracaoAssinatura.id}"
    criterioAssinatura += " and entidade.id = ${ftConfig.entidade.id}"
    criterioAssinatura += " and assinante.dataInicial = ${ftConfig.dataInicial.formatar('yyyy-MM-dd')}"
    criterioAssinatura += " and assinante.dataFinal ${ftConfig.dataFinal.ano() == 1800 ? "is null" : " = ".concat(ftConfig.dataFinal.formatar('yyyy-MM-dd'))}"
    
    def ordenacaoAssinatura = "assinante.ordem asc"
    gbAssinaturas = Dados.contabilidade.v1.assinatura.busca(
      campos:camposAssinatura,
      criterio: criterioAssinatura,
      ordenacao: ordenacaoAssinatura)
    .collect{ it }
    .groupBy{[
      'id': it.grupoConfiguracaoAssinatura.id, 
      'configuracao': it.grupoConfiguracaoAssinatura.descricao, 
      'dataInicial': it.dataInicial, 
      'dataFinal': it.dataFinal,
      'organograma': "${it.organograma.numero}"
    ]}
    .collect{ k, v -> 
      k + [assinaturas: v.sort{ it.ordem }.collect{ assinatura -> 
        [nome: assinatura.assinante.nome,
         cpf: assinatura.assinante.cpfFormatado,
         funcao: assinatura.assinante.funcao, 
         complemento: assinatura.assinante.complemento,
         ordem: assinatura.ordem ]
      }] 
    }
    
    
    if(!gbAssinaturas.isEmpty()){      
      if(p_assinatura != nulo){
        listaAssinaturas = gbAssinaturas[0].assinaturas // a fonte duplica os dados por causa do organograma, desta foram como foi a configuração que ele selecionou no parametro a gente pega a primeira (independente de quantos organogramas tenham)
      }
    }
  }
  
  retornar listaAssinaturas
}

def converteData ={ param -> 
  return  Datas.data(Integer.valueOf(param.esquerda(4)),
                     Integer.valueOf(param.subTexto(5,2)),
                     Integer.valueOf(param.direita(2)))
}

/*ESTAGIO DE EFETIVACAO DA RETENCAO*/
def estagioRetencao = { params ->
  
  return Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos: "estagioEfetivacaoRetencao",
                                                              criterio: "exercicio.ano = $params.exercicio",
                                                              primeiro: true).estagioEfetivacaoRetencao?:""
  
}

/*ESTAGIO DE EFETIVACAO DA RETENCAO POR ENTIDADES*/
def estagioRetencaoEntidade = { params ->
  
  return Dados.contabilidade.v1.parametrosOrcamentariosEntidades.busca(campos: "estagioEfetivacaoRetencao",
                                                              		   criterio: "exercicio.ano = $params.exercicio",
                                                              		   primeiro: true).estagioEfetivacaoRetencao?:""
  
}


/* OBTEM O NÍVEL DO PLANO DE CONTAS */
def getNivelPlanoContas = { params ->
  nivelMax = 1;
  mascaraFormatada = null
  if(!params.configPlanoContasId){
    if(!params.entidade){
      configPlanoContasId = getPlanoContas(exercicio: params.exercicio, idEntidade: contextoExecucao.idEntidade)
    }else{
      configPlanoContasId = getPlanoContas(exercicio: params.exercicio, idEntidade: params.entidade)
      mascaraFormatada = Dados.contabilidade.v1.contaContabil.busca(campos: "mascaraFormatada",
                                                                    criterio: "configuracao.id = $params.configPlanoContasId and tipo = 'ANALITICO'",
                                                                    primeiro: true).mascaraFormatada?:null
    } 
  }else{
    mascaraFormatada = Dados.contabilidade.v1.contaContabil.busca(campos: "mascaraFormatada",
                                                                  criterio: "configuracao.id = $params.configPlanoContasId and tipo = 'ANALITICO'",
                                                                  primeiro: true).mascaraFormatada?:null  
  }
  
  if(mascaraFormatada){
    for(posicao in 0..(String.valueOf(mascaraFormatada).tamanho() -1)){
      //conteudo = mascaraFormatada.substring(posicao, posicao + 1); //@CON-30548 - problema ao usar o substring
      conteudo = String.valueOf(mascaraFormatada).subTexto(posicao,1);
      if(conteudo == "." || conteudo == "-" || conteudo == "/"){
        nivelMax ++;
      }
    }
  }
  return ((mascaraFormatada == null) ? false : nivelMax)
}

nivelContasUf = {
  map = [:]
  map["SC"] = [nivel : 10]
  map["RS"] = [nivel : 11]
  map["RJ"] = [nivel : 10]
  map["BA"] = [nivel : 13]
  map["PR"] = [nivel : 13]
  map["MT"] = [nivel : 10]
  map["ES"] = [nivel : 10]
  map["MG"] = [nivel : 10]
  map["SP"] = [nivel : 10]
  map["AL"] = [nivel : 10]
  map["MS"] = [nivel : 10]
  map["AC"] = [nivel : 10]
  map["AM"] = [nivel : 10]
  map["RO"] = [nivel : 10]
  map["PA"] = [nivel : 10]
  map["CE"] = [nivel : 10]
  return map
}

/* IDENTIFICA O ANO DE IMPLANTAÇÃO DAS ENTIDADES */
def getExercicioImplantacao = {
  
  mapImplantacao = [:]
  anosImplantacao = []
  
  fonteDados = Dados.contabilidade.v1.entidades.busca(campos: "id");
  
  for(itemEntidades in fonteDados){
    
    fonteSaldo = Dados.contabilidade.v1.operacoesBancarias.saldosIniciaisBancarios;
    
    fonteSaldo = fonteSaldo.busca(campos: "id, operacaoBancaria(exercicio.ano, entidade(id,nome))", criterio: "operacaoBancaria.entidade.id = $itemEntidades.id", ordenacao: "operacaoBancaria.exercicio.ano asc", primeiro: true)
    
    if(fonteSaldo.isEmpty()){
      continue;
    }
    
    mapImplantacao[fonteSaldo.operacaoBancaria.entidade.id] = [ anoImpantacao: fonteSaldo.operacaoBancaria.exercicio.ano ]
    anosImplantacao << fonteSaldo.operacaoBancaria.exercicio.ano
    anosImplantacao = anosImplantacao.unique();
    
  }
  
  anosImplantacao = anosImplantacao.join(',');
  
  return [ mapImplantacao: mapImplantacao, anosImplantacao: anosImplantacao ]
  
}


def siaficIdentificacao = {
  def siafic = "Sistema Contábil - Betha Sistemas. "
  siafic += "Usuário: ${usuario.id}. "
  siafic += "Emissão: ${Datas.hoje().format('dd/MM/yyyy')}, às ${Datas.hoje().format('HH:mm:ss')}. "
  siafic += "Protocolo: "
  return siafic
}

def getTipoConta = { tipo ->
  tipoDescricao = "";
  switch(tipo) {
    case "SALARIO": tipoDescricao = "Salário"; break;
    case "CORRENTE": tipoDescricao = "Corrente"; break;
    case "POUPANCA": tipoDescricao = "Aplicação"; break;
  }
  return tipoDescricao
}

def ultimoDiaMes = { mes, ano ->
  mes = mes.toInteger();
  ano = ano.toInteger();
  return ultimoDia = (mes == 12 ? (Datas.data(ano,mes,31)) : (Datas.data(ano,(mes+1),1) - 1.dia))
}

def configRecursosSTN = { exercicio ->     
  configUF = { uf,recurso -> 
    switch(uf){
      case "SC" : return [fonteDestinacao: recurso.subTexto(0,4), codExecucao: recurso.subTexto(4,4)];
      case "RS" : return [fonteDestinacao: recurso.subTexto(0,4), codExecucao: recurso.subTexto(4,4)];
      case "RJ" : return [fonteDestinacao: recurso.subTexto(0,4), codExecucao: recurso.subTexto(4,4)];
      case "BA" : return [fonteDestinacao: recurso.subTexto(0,4), codExecucao: recurso.subTexto(4,4)];
      case "AM" : return [fonteDestinacao: recurso.subTexto(0,4), codExecucao: recurso.subTexto(4,4)]; // @CON-88667: Para o estado do AM, a emissão passa a ser com base em marcadores e não mais nas fontes de recursos.
      case "AL" : return [fonteDestinacao: recurso.subTexto(0,4), codExecucao: recurso.subTexto(4,4)];
      case "MS" : return [fonteDestinacao: recurso.subTexto(0,4), codExecucao: recurso.subTexto(4,4)];
      case "MT" : return [fonteDestinacao: recurso.subTexto(0,4), codExecucao: recurso.subTexto(4,4)];
      case "AC" : return [fonteDestinacao: recurso.subTexto(0,4), codExecucao: recurso.subTexto(6,4)];
      case "MG" : return [fonteDestinacao: recurso.subTexto(0,4), codExecucao: recurso.subTexto(7,4)];
      case "ES" : return [fonteDestinacao: recurso.subTexto(0,4), codExecucao: recurso.subTexto(8,4)];
      case "RO" : return [fonteDestinacao: recurso.subTexto(0,4), codExecucao: recurso.subTexto(8,4)];
      case "PA" : return [fonteDestinacao: recurso.subTexto(0,4), codExecucao: recurso.subTexto(4,4)];
      case "PR" : return [fonteDestinacao: recurso.subTexto(18,4), codExecucao: recurso.subTexto(22,4)];
      case "CE" : return [fonteDestinacao: recurso.subTexto(0,4), codExecucao: recurso.subTexto(4,4)];
    }
  }
  def uf = Dados.contabilidade.v1.entidades.busca(criterio: "id = ${contextoExecucao.idEntidade}",campos: "uf",primeiro:true)?.uf?:"ZZ";
  def idConfigRec = Dados.contabilidade.v1.parametrosOrcamentarios.busca(criterio: "exercicio.ano = ${exercicio}",campos: "configRecurso(id)",primeiro:true)?.configRecurso?.id?:0;
  def mapRecursosSTN = [:];
  
  if((uf in ["SP","AM"] == false && exercicio <= 2024) || (uf in ["SP"] == false && exercicio >= 2025)) {        
    for(it in  Dados.contabilidade.v1.recursos.busca(criterio: "configuracao.id = ${idConfigRec}",campos: "numero, id")){
      if(!mapRecursosSTN[it.numero]){
        mapRecursosSTN[it.numero] = configUF(uf,it.numero)
      }
    }  
  }
  
  return mapRecursosSTN
}

def retornaIdPorMascaraConta = { arrayMascara,planoContasId,delimitador = '%', tipo = 'ANALITICO' -> 
  def filterAccounts = "(mascara like '".concat(arrayMascara.join("${delimitador}' or mascara like '")).concat("${delimitador}')")
  filterAccounts += " and tipo in ('${tipo}') and configuracao.id = ${planoContasId}"
  def lContas = Dados.contabilidade.v1.contaContabil.busca(campos: "id",criterio: filterAccounts).collect{it.id}
  return lContas
}


def contasBuscaContasPai = { planoContasId -> 
  
  def MAP_CONTAS_RELAC_PAI = [:]
  
  def fonteContaContabil = Dados.contabilidade.v1.contaContabil.busca(
    campos: "contaContabilPai(id, mascara, descricao, tipo, nivel), id, mascara, descricao, tipo, nivel",
    criterio : "configuracao.id = ${planoContasId}"
  )
  for(it in fonteContaContabil){
    if(!MAP_CONTAS_RELAC_PAI[it.id]){
      MAP_CONTAS_RELAC_PAI[it.id] = [
        "id": it.id,
        "mascara": it.mascara,
        "descricao": it.descricao,
        "tipo": it.tipo,
        "nivel": it.nivel,
        "contasPai": [].toSet()
      ]
      if(it?.contaContabilPai?.id?:null){
        MAP_CONTAS_RELAC_PAI[it.id].contasPai.add([
          "id": it.contaContabilPai.id,
          "mascara": it.contaContabilPai.mascara,
          "descricao": it.contaContabilPai.descricao,
          "tipo": it.contaContabilPai.tipo,
          "nivel": it.contaContabilPai.nivel
        ])
      }
    }
  }
  
  for(it in MAP_CONTAS_RELAC_PAI){
    if(it.value.contasPai.size() == 0){continue}
    def abortContaPai = true
    while (abortContaPai){
      for(el in it.value.contasPai) {
        if (MAP_CONTAS_RELAC_PAI[el.id]) {
          if (MAP_CONTAS_RELAC_PAI[el.id].contasPai.isEmpty()) {
            abortContaPai = false
          } else {
            MAP_CONTAS_RELAC_PAI[it.key].contasPai.add(MAP_CONTAS_RELAC_PAI[el.id])
            MAP_CONTAS_RELAC_PAI[it.key].contasPai.add(MAP_CONTAS_RELAC_PAI[el.id].contasPai)
            MAP_CONTAS_RELAC_PAI[it.key].contasPai = MAP_CONTAS_RELAC_PAI[it.key].contasPai.flatten().findAll{ell ->
              ell.mascara != MAP_CONTAS_RELAC_PAI[el.id].mascara ||
                (ell.mascara == MAP_CONTAS_RELAC_PAI[el.id].mascara && !(ell?.contasPai?:[]).isEmpty())
            }
          }
        } else {
          abortContaPai = false
        }
      }
      if(MAP_CONTAS_RELAC_PAI[it.key].contasPai.find{ell -> (ell?.contasPai?:[]).isEmpty()}){
        abortContaPai = false
        MAP_CONTAS_RELAC_PAI[it.key].contasPai = MAP_CONTAS_RELAC_PAI[it.key].contasPai.sort{el -> el.nivel}.collect{el ->
          return [
            "mascara": el.mascara,
            "descricao": el.descricao,
            "nivel" : el.nivel,
            "tipo" : el.tipo
          ]
        }
      }
    }
  }
  
  return MAP_CONTAS_RELAC_PAI
}


def rangeDate = { DataIni, DataFim, qtdDias = 10 -> 
  def AnoIni = DataIni.ano()
  def AnoFim = DataFim.ano()
  def MesIni = DataIni.mes()
  def MesFim = DataFim.mes()
  def DiaIni = DataIni.dia()
  def DiaFim = DataFim.dia()
  if(AnoFim < AnoIni){
    suspender("[ERRO] - Data final menor que data inicial")
  }else if(AnoFim == AnoIni){
    if(MesFim < MesIni){
      suspender("[ERRO] - Data final menor que data inicial")
    }else if(MesFim == MesIni){
      if(DiaFim < DiaIni){
        suspender("[ERRO] - Data final menor que data inicial")
      }
    }
  } 
  dividirIntervalo = { dataInicial,dataFinal,dias -> 
    def intervalos = []
    def dataAtual = dataInicial
    
    while (dataAtual < dataFinal || dataAtual == dataFinal) {
      def proximaData = dataAtual + (dias - 1)
      if (proximaData > dataFinal) {
        proximaData = dataFinal
      }
      intervalos.add([dataAtual.formatar('yyyy-MM-dd'), proximaData.formatar('yyyy-MM-dd')])
      dataAtual = proximaData + 1.dia
    }
    return intervalos
  }
  return dividirIntervalo(DataIni, DataFim, qtdDias)
}

def getExcessoesChaveAssintura = { key -> //! essa função tem como intenção 
  def rx = /xxxxxxxxx.*/
  if(key == "EMP"){
    rx = /ANUL/
  }
  return rx
}

getAssinatura = {p_assinatura, p_ehAmbienteSistema, p_ordemAcertividadeAssinatura, p_criterioRegex, debug = false ->
  def listaAssinaturas = [] 
  def assinatura_fonte = null 
  def gbAssinaturas = [:] //* novo metodo para assinatura
  
  if((p_assinatura == nulo || p_assinatura == null)  && p_ehAmbienteSistema == true){
    if(debug){
      imprimir "Emissão quando ehAmbienteSistema, ou seja, ambiente do sistema"
    }
    
    def camposAssinatura = "grupoConfiguracaoAssinatura(descricao, id),assinante(id,nome,cpfFormatado,funcao,complemento),dataFinal, dataInicial,ordem , organograma(numero, id, descricao, organogramaPai(numero, id, descricao))"
    def criterioAssinatura = "entidade.id = ${contextoExecucao.idEntidade} and assinante.dataInicial is not null"
    def ordenacaoAssinatura = "assinante.ordem asc"
    
    gbAssinaturas = Dados.contabilidade.v1.assinatura.busca(
      campos:camposAssinatura,
      criterio: criterioAssinatura,
      ordenacao: ordenacaoAssinatura)
    .collect{ it }
    .groupBy{[
      'id': it.grupoConfiguracaoAssinatura.id, 
      'configuracao': it.grupoConfiguracaoAssinatura.descricao, 
      'dataInicial': it.dataInicial, 
      'dataFinal': it.dataFinal,
      'organograma': it.organograma?.numero ? "${it.organograma.numero}" : "" //* CORRIGIDO: evita a string "null" quando organograma não vinculado
    ]}
    .collect{ k, v -> 
      k + [assinaturas: v.sort{ it.ordem }.collect{ assinatura -> 
        [nome: assinatura.assinante.nome,
         cpf: assinatura.assinante.cpfFormatado,
         funcao: assinatura.assinante.funcao, 
         complemento: assinatura.assinante.complemento,
         ordem: assinatura.ordem]
      }] 
    }
    
    if(debug){
      imprimir "gbAssinaturas >> ${gbAssinaturas}"
    }
    
    //* 1. tenta achar a que tem organograma e data e respeitando a regra linguistica 
    //* 2. tenta pegar a que ta vigenca na data respeitando a regra linguistica 
    //* 3. tenta pegar a que ta vigenca na data respeitando a regra linguistica     
    for(el in p_criterioRegex){
      def rxExcessao = getExcessoesChaveAssintura(el)
      def arrayRegex = el != "TODAS" ?
        gbAssinaturas.findAll{ii -> ii.configuracao.toUpperCase().expressao(~/$el/).encontrouPadrao() && !ii.configuracao.toUpperCase().expressao(~rxExcessao).encontrouPadrao()}:
          gbAssinaturas;  
      p_ordemAcertividadeAssinatura[el]  = arrayRegex
    }
    
    if(debug){
      imprimir "p_ordemAcertividadeAssinatura (pos filtro regex) >> ${p_ordemAcertividadeAssinatura}"
    }
    
    for(ii=0; ii<=p_criterioRegex.size()-1; ii++){ // distinguindo as assinaturas que já estão na chave 1 para não existir na 2 e assim por diante
      if(ii==0){continue} // não vou ter o index menor que zero
      p_ordemAcertividadeAssinatura[p_criterioRegex[ii]] = p_ordemAcertividadeAssinatura[p_criterioRegex[ii]] - p_ordemAcertividadeAssinatura[p_criterioRegex[ii]].intersect(p_ordemAcertividadeAssinatura[p_criterioRegex[ii-1]])
    }
    
    p_ordemAcertividadeAssinatura = p_ordemAcertividadeAssinatura.findAll{ !it.value.isEmpty() }
    
    if(!p_ordemAcertividadeAssinatura.values().isEmpty()){ // verificando se tem alguma configuração dentro do map, eu preciso pegar a primeira para não quebrar a rotina.      
      listaAssinaturas = p_ordemAcertividadeAssinatura.values().first().first().assinaturas // peguei o primeiro aqui     
      p_ordemAcertividadeAssinatura.keySet().each{ key ->  p_ordemAcertividadeAssinatura[key] = p_ordemAcertividadeAssinatura[key].sort{a,b -> b.dataInicial <=> a.dataInicial}}
      assinatura_fonte = [id : 0]
    }

    if(debug){
      imprimir "listaAssinaturas (auto-detectada, antes do defineAssinatura) >> ${listaAssinaturas}"
    }
  } else{
    if(debug){
      imprimir "Enviando para a rotina de assinatura, o id do parametro que foi informado na emissão pela ferramenta de relatório"
    }
    assinatura_fonte = [id : p_assinatura]
  }
  
  //! parei aqui, eu vou pegar o id da configuração de assinatura e procurar os assinantes dela, 
  //! está vindo registros duplicados porque temos dois organigramas para essa configuração, fazer algo para resolver isso
  if((p_assinatura != "" && p_assinatura != null) || (p_assinatura == nulo && p_ehAmbienteSistema == true) && assinatura_fonte != null){
    
    //* CORRIGIDO: o bloco de re-busca por id especifico (e a sobrescrita de listaAssinaturas)
    //* só deve rodar quando veio um id manual (assinatura_fonte.id != 0). No fluxo de
    //* auto-detecção (id == 0) o listaAssinaturas já foi calculado corretamente acima
    //* a partir do p_ordemAcertividadeAssinatura filtrado por regex, e não pode ser sobrescrito
    //* pelo gbAssinaturas "cru" (sem filtro) que sobrava da busca ampla por entidade.
    if(assinatura_fonte.id != 0){
      def ftConfig = Dados.contabilidade.v1.configuracaoAssinatura.busca(
        campos: "dataFinal, dataInicial, id, grupoConfiguracaoAssinatura(id, descricao), entidade(id, nome)",
        criterio: "id = ${assinatura_fonte.id}",
        primeiro: true)

      if(debug){
        imprimir "ftConfig >> id=${ftConfig?.id}, grupo=${ftConfig?.grupoConfiguracaoAssinatura?.descricao}, entidade=${ftConfig?.entidade?.id}, dataInicial=${ftConfig?.dataInicial}, dataFinal=${ftConfig?.dataFinal}"
      }

      def camposAssinatura = "grupoConfiguracaoAssinatura(descricao, id),assinante(id,nome,cpfFormatado,funcao,complemento),dataFinal, dataInicial,ordem , organograma(numero, id, descricao, organogramaPai(numero, id, descricao))"
      def criterioAssinatura = "grupoConfiguracaoAssinatura.id = ${ftConfig.grupoConfiguracaoAssinatura.id}"
      criterioAssinatura += " and entidade.id = ${ftConfig.entidade.id}"
      criterioAssinatura += " and assinante.dataInicial = ${ftConfig.dataInicial.formatar('yyyy-MM-dd')}"
      criterioAssinatura += " and assinante.dataFinal ${ftConfig.dataFinal.ano() == 1800 ? "is null" : " = ".concat(ftConfig.dataFinal.formatar('yyyy-MM-dd'))}"

      if(debug){
        imprimir "criterioAssinatura >> ${criterioAssinatura}"
      }

      def ordenacaoAssinatura = "assinante.ordem asc"
      gbAssinaturas = Dados.contabilidade.v1.assinatura.busca(
        campos:camposAssinatura,
        criterio: criterioAssinatura,
        ordenacao: ordenacaoAssinatura)
      .collect{ it }
      .groupBy{[
        'id': it.grupoConfiguracaoAssinatura.id, 
        'configuracao': it.grupoConfiguracaoAssinatura.descricao, 
        'dataInicial': it.dataInicial, 
        'dataFinal': it.dataFinal,
        'organograma': it.organograma?.numero ? "${it.organograma.numero}" : "" //* CORRIGIDO: evita a string "null" quando organograma não vinculado
      ]}
      .collect{ k, v -> 
        k + [assinaturas: v.sort{ it.ordem }.collect{ assinatura -> 
          [nome: assinatura.assinante.nome,
           cpf: assinatura.assinante.cpfFormatado,
           funcao: assinatura.assinante.funcao, 
           complemento: assinatura.assinante.complemento,
           ordem: assinatura.ordem ]
        }] 
      }

      if(debug){
        imprimir "gbAssinaturas (apos query) >> ${gbAssinaturas}"
      }

      if(!gbAssinaturas.isEmpty()){
        //* CORRIGIDO: popula o map para o defineAssinatura resolver por organograma em vez de pegar [0] direto
        p_ordemAcertividadeAssinatura["CONFIGURACAO"] = gbAssinaturas.sort{a,b -> b.dataInicial <=> a.dataInicial}
        listaAssinaturas = gbAssinaturas[0].assinaturas //* fallback inicial; defineAssinatura vai sobrescrever por organograma
      }
    }
  }
  
  retornar listaAssinaturas
}

defineAssinatura = { p_ln , p_mAssinatura, debug = false ->   
  
  gerarNiveis = { codigo -> 
    def partes = codigo.toString().split(/\./) 
    def niveis = []
    
    partes.eachWithIndex { parte, idx ->
      def atual = partes[0..idx]
      def zerosRestantes = (idx + 1..<partes.size()).collect { '0' * partes[it].size() }
      def nivel = (atual + zerosRestantes).join('')
      niveis << nivel
    }
    return niveis
  }
  
  def org = "${(p_ln?.numeroOrgao?:"99.999").replaceAll(/\./,'')}" // organograma pai do empenho
  def uni = "${(p_ln?.numeroUnidade?:"99.999").replaceAll(/\./,'')}" // organograma do empenho          	
  def isAssinatura = false     
  
  lOrganogramas = gerarNiveis((p_ln?.numeroUnidade?:p_ln?.numeroOrgao)?:"99.999")
  
  //* CORRIGIDO: o map pode vir com chave "CONFIGURACAO" (lista plana) ou com chaves regex (lista de grupos)
  //* em ambos os casos pega o primeiro grupo disponível como fallback inicial
  if(!p_mAssinatura.isEmpty()){
    def primeiroGrupo = p_mAssinatura.values().first()
    def primeiroAssinantes = (primeiroGrupo instanceof List && !primeiroGrupo.isEmpty()) ? primeiroGrupo.first()?.assinaturas : null
    if(primeiroAssinantes){
      p_ln.put('listaAssinaturas', primeiroAssinantes)
    }
  }
  for(tipo in ["ORGANOGRAMA_DATA","DESCRICAO","DATA"]){ //* tentar fazer a busca por organogamada primeiro, depois chega pela data da config.
    for(el in p_mAssinatura){ 
      for(reg in el.value){
        if (debug){
          imprimir "(${reg.dataFinal.ano} == 1800 || ${reg.dataFinal.formatar('dd/MM/yyyy')} >= ${p_ln.dataRegistro.formatar('dd/MM/yyyy')}) && (${reg.dataInicial.formatar('dd/MM/yyyy')} <= ${p_ln.dataRegistro.formatar('dd/MM/yyyy')}) >> ${reg.configuracao}"
        }
        
        if((reg.dataFinal.ano == 1800 || reg.dataFinal >= p_ln.dataRegistro) && (reg.dataInicial <= p_ln.dataRegistro)){ //* se tiver null(1800) a data final, ou se a data final for maior ou igual a data do cadastro ele entra
          if(tipo == "ORGANOGRAMA_DATA"){
			def ehOrganogramaCorreto = lOrganogramas.contains((reg.organograma?:"").toString())            
            if(ehOrganogramaCorreto){
              //* verifica quais assinaturas comprendem o organograma ou organigrama pai dessa despsa da loa vinculada ao empenho em questão
              if (debug){
                 imprimir "Atualizado assinatura por organograma >> ${lOrganogramas}.contains($reg.organograma)"
              } 
              p_ln.put('listaAssinaturas',reg.assinaturas) //* vai pegar a assinatura (ela será a mais atual a nível de datas devido a ordenação que foi feita anteriormente)
              isAssinatura = true;
              break;
            }else{
              continue; // não foi acertivo no organograma
            }
          }else if(tipo == "DESCRICAO"){ // condição para quando o organograma existe na descrição da configuração
            def organ = lOrganogramas.join('|')
            def desc = "${reg.configuracao.replaceAll(/\./,'')}"
            if (debug){
              imprimir "${organ} >> ${desc}"
            }
            if(desc =~/$organ/){
              if (debug){
                imprimir "lista com organograma na descrição >> ${JSON.escrever(reg)}"
              }  
              p_ln.put('listaAssinaturas',reg.assinaturas) //* vai pegar a assinatura (ela será a mais atual a nível de datas devido a ordenação que foi feita anteriormente)
              isAssinatura = true;
              break;
            }else{
              continue; // não foi acertivo no organograma dentro da descricao
            }
          }else{
            //* CORRIGIDO: no fallback DATA, preferir registro sem organograma
            //* se existir algum sem organograma vigente na mesma chave, ignora os que têm organograma
            def temSemOrganograma = el.value.any{ r ->
              (r.dataFinal.ano == 1800 || r.dataFinal >= p_ln.dataRegistro) &&
              (r.dataInicial <= p_ln.dataRegistro) &&
              (!r.organograma || r.organograma == "")
            }
            if(temSemOrganograma && reg.organograma && reg.organograma != ""){
              if (debug){
                imprimir "Ignorando registro com organograma no fallback DATA pois existe genérico vigente >> ${reg.organograma}"
              }
              continue // existe um sem organograma vigente, não aceita esse com organograma
            }
            if (debug){
              imprimir "Atualizado assinatura por data da configuração >> ${JSON.escrever(reg)}"
            }  
            p_ln.put('listaAssinaturas',reg.assinaturas) //* vai pegar a assinatura (ela será a mais atual a nível de datas devido a ordenação que foi feita anteriormente)
            isAssinatura = true;
            break;
          }
        }else{
          if (debug){
            imprimir "Não caiu na data (${tipo}) >> ${JSON.escrever(reg)}"
          }  
          continue; // não foi acertivo na data
        }
      }
      if(isAssinatura){ 
        break 
      }
    }
    if(isAssinatura){ 
      break 
    }
  }
  if (debug){
    imprimir "Registro atualizado >> ${JSON.escrever(p_ln)}"
  }		
}     

def getChaveAcessoIntegracao = { type = null -> 
  def ftChaves = null
  if(type){
    ftChaves = Dados.contabilidade.v1.parametroIntegracaoAccessToken.busca(
      campos: "accessToken, integracaoSistemaDestino, id, entidade(id)",
      criterio: "entidade.id = ${contextoExecucao.idEntidade} and integracaoSistemaDestino = '${type}'",
      primeiro: true)
  }else{
    ftChaves = Dados.contabilidade.v1.parametroIntegracaoAccessToken.busca(
      campos: "accessToken, integracaoSistemaDestino, id, entidade(id)",
      criterio: "entidade.id = ${contextoExecucao.idEntidade} and integracaoSistemaDestino not in ('PORTAL_GESTOR','MONITOR_DFE')",
      primeiro: true)
  }
  
  return ftChaves?.accessToken?:null 
}

def getNivelOrganogramas = { exercicio ->
  
  return (Dados.contabilidade.v1.niveisOrganogramas.busca(campos: "nivel", criterio: "configuracao.ano = $exercicio", ordenacao: "nivel desc", primeiro:true)?.nivel?:0)
  
}


def formatarParaMoedaBrasil = { strNumero -> 
  def partes = strNumero.toString().split('\\.')
  def inteiro = partes[0]
  def decimal = partes.length > 1 ? partes[1].padRight(2, '0').substring(0, 2) : "00"
  
  // Adiciona separadores de milhar
  def inteiroComSeparador = ""
  int contador = 0
  for (int i = inteiro.length() - 1; i >= 0; i--) {
    inteiroComSeparador = inteiro[i] + inteiroComSeparador
    contador++
      if (contador == 3 && i != 0) {
        inteiroComSeparador = "." + inteiroComSeparador
        contador = 0
      }
  }
  return "${inteiroComSeparador},${decimal}"
}

def encontraPrefeitura = {
  fonteEntidades = Dados.contabilidade.v1.entidades;
  dadosEntidades = fonteEntidades.busca(campos: "id,nome")
  entidadePM = 0
  for(e in dadosEntidades){
    def termosParaExcluir = /SAMAE|SIMAE|[Ss][ai]mae|SEMASA|Semasa|C[ÂA]MARA|[Cc][âa]mara|SA[ÚU]DE|[Ss]a[úu]de|CULTURA|[Cc]ultura|ESPORTE|[Ee]sporte|TURISMO|[Tt]urismo|CRIAN[ÇC]A|[Cc]rian[çc]a|AMBIENTE|[Aa]mbiente|DESENV. SOCIAL|DESENVOLVIMENTO SOCIAL|[Dd]esev. [Ss]ocial|[Dd]esevolvimento [Ss]ocial|ASSIST. SOCIAL|ASSIST[ÊE]NCIA SOCIAL|[Aa]ssist. [Ss]ocial|[Aa]ssist[êe]ncia [Ss]ocial|INST|[Ii]nst|INST.|[Ii]nst.|INSTITUTO|[Ii]nstit|FUNDO|[Ff]undo|FUNDA[CÇ][AÃ]O|[Ff]unda[cç][aã]o|R.P.P.S|RPPS|r.p.p.s|FM|[Ff]m|PREV|[Pp]rev|SOCIAL|[Ss]ocial|EDUC|[Ee]duc/
      if((e.nome =~ /PREFEITURA|[Pp]refeitura|MUNIC[ÍI]PIO|[Mm]unic[íi]pio|PM|[Pp]m/) && !(e.nome =~ termosParaExcluir)) {
        entidadePM = e.id.toInteger()
      }
  }  
  return entidadePM
}

def encontraCamara = {
  fonteEntidades = Dados.contabilidade.v1.entidades;
  dadosEntidades = fonteEntidades.busca(campos: "id,nome")
  entidadeCM = 0
  for(e in dadosEntidades){
    def termosParaExcluir = /PREFEITURA|[Pp]refeitura|MUNIC[ÍI]PIO|[Mm]unic[íi]pio|PM|[Pp]m|SAMAE|SIMAE|[Ss][ai]mae|SEMASA|Semasa|SA[ÚU]DE|[Ss]a[úu]de|CULTURA|[Cc]ultura|ESPORTE|[Ee]sporte|TURISMO|[Tt]urismo|CRIAN[ÇC]A|[Cc]rian[çc]a|AMBIENTE|[Aa]mbiente|DESENV. SOCIAL|DESENVOLVIMENTO SOCIAL|[Dd]esev. [Ss]ocial|[Dd]esevolvimento [Ss]ocial|ASSIST. SOCIAL|ASSIST[ÊE]NCIA SOCIAL|[Aa]ssist. [Ss]ocial|[Aa]ssist[êe]ncia [Ss]ocial|INST|[Ii]nst|INST.|[Ii]nst.|INSTITUTO|[Ii]nstit|FUNDO|[Ff]undo|FUNDA[CÇ][AÃ]O|[Ff]unda[cç][aã]o|R.P.P.S|RPPS|r.p.p.s|FM|[Ff]m|PREV|[Pp]rev|SOCIAL|[Ss]ocial/
      if((e.nome =~ /C[ÂA]MARA|[Cc][âa]mara|[Cc][Mm]/) && !(e.nome =~ termosParaExcluir) && entidadeCM == 0) {
        entidadeCM = e.id.toInteger()
      }
  }  
  return entidadeCM
}

Scripts.exportar(
  getToken: getToken,
  completarComZeros: completarComZeros,
  formatacoesUtilitarias: formatacoesUtilitarias,
  formatacaoMascara: formatacaoMascara , 
  formatarCampo: formatarCampo,
  configuracoesCloud: configuracoesCloud,
  getPlanoContas: getPlanoContas,
  numeracaoDocumentosLotes: numeracaoDocumentosLotes,
  numeracaoDocumentosLotesSubEmpenho: numeracaoDocumentosLotesSubEmpenho,
  numeracaoDocumentosLotesOrdem: numeracaoDocumentosLotesOrdem,
  numeracaoDocumentosLotesLiquidacao: numeracaoDocumentosLotesLiquidacao,
  numeracaoDocumentosLotesEmp: numeracaoDocumentosLotesEmp,
  numeracaoDocumentoNumeroControle:numeracaoDocumentoNumeroControle,
  pontuar: pontuar,
  geraAssinatura: geraAssinatura, 
  geraAssinaturaPorConfiguracao: geraAssinaturaPorConfiguracao,
  getAssinatura: getAssinatura,
  defineAssinatura: defineAssinatura,
  converteData : converteData,
  estagioRetencao: estagioRetencao,
  estagioRetencaoEntidade: estagioRetencaoEntidade,
  getNivelPlanoContas: getNivelPlanoContas,
  nivelContasUf : nivelContasUf,
  getExercicioImplantacao : getExercicioImplantacao,
  siaficIdentificacao : siaficIdentificacao,
  getTipoConta: getTipoConta,
  ultimoDiaMes: ultimoDiaMes,
  configuracoesCloudV2 : configuracoesCloudV2,
  configRecursosSTN: configRecursosSTN,
  retornaIdPorMascaraConta : retornaIdPorMascaraConta,
  contasBuscaContasPai : contasBuscaContasPai,
  rangeDate : rangeDate,
  getChaveAcessoIntegracao : getChaveAcessoIntegracao,
  validaChaveAcesso : validaChaveAcesso,
  getNivelOrganogramas : getNivelOrganogramas,
  formatarParaMoedaBrasil : formatarParaMoedaBrasil,
  encontraPrefeitura : encontraPrefeitura,
  encontraCamara : encontraCamara
)