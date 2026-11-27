esquema = [
    organograma: Esquema.caracter,
    acao: Esquema.caracter,
    programa: Esquema.caracter,
    funcao: Esquema.caracter,
    subfuncao: Esquema.caracter,
    mascDespesa: Esquema.caracter,
    descricaoDesp: Esquema.caracter,
    recurso: Esquema.caracter,
    data: Esquema.data,
    historico: Esquema.caracter,
    valorBloqueado: Esquema.numero,
    saldoDotacao: Esquema.numero,
    idInteracao: Esquema.inteiro,
  	entidadeCep: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

p_entidadeId = parametros.p_entidadeId.selecionado.valor;
p_processoAno = parametros.p_processoAno.selecionado?.valor?:nulo;
p_nroSolicitacao = parametros.p_nroSolicitacao.valor?:nulo;
p_anoSolicitacao = parametros.p_anoSolicitacao.valor?:nulo;

p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("");

fonteTextos = Dados.compras.v1.processosAdministrativos;

filtroTextos = "";
p_nroProcesso = "";
p_anoProcesso = "";

if(p_processoAno) {
	
  	filtroTextos = "id = $p_processoAno";
  
    dadosTextos = fonteTextos.busca(criterio: filtroTextos,campos: "numeroProcesso, parametroExercicio(exercicio)")
    
    for(def itemTextos : dadosTextos) {
    	p_nroProcesso = itemTextos.numeroProcesso;
        p_anoProcesso = itemTextos.parametroExercicio.exercicio;
    }
}

filtroInteracao = "entidade.id = $p_entidadeId";

if(p_nroSolicitacao){
    filtroInteracao += " and solicitacao.codSolicitacao = $p_nroSolicitacao";
}

if(p_anoSolicitacao){
    filtroInteracao += " and solicitacao.parametroExercicio.exercicio = $p_anoSolicitacao";
}

if(p_nroProcesso){
    filtroInteracao += " and processoAdministrativo.numeroProcesso = $p_nroProcesso";
}

if(p_anoProcesso){
    filtroInteracao += " and processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso";
}

camposInteracao = 'despesa(organograma, acao, programaFormatado, funcaoFormatada, subFuncaoFormatada, mascaraFormatada, descricao, idDespesaCtb, recursoContabil(numero, numeroFormatado, descricao)),';
camposInteracao += ' dataRegistro, origem, solicitacao(codSolicitacao, parametroExercicio(exercicio)), processoAdministrativo(numeroProcesso, parametroExercicio(exercicio)),';
camposInteracao += ' valor, interacaoContabil(id), entidade(cep)';
ordenacaoInteracao = 'interacaoContabil.id asc';

fonteInteracao = Dados.compras.v1.interacoesContabeis.dados;
dadosInteracao = fonteInteracao.busca(criterio: filtroInteracao, campos: camposInteracao,ordenacao: ordenacaoInteracao);

for(def itemInteracao : dadosInteracao) {
    organograma = itemInteracao.despesa.organograma;
    acao = itemInteracao.despesa.acao;
    programa = itemInteracao.despesa.programaFormatado;
    funcao = itemInteracao.despesa.funcaoFormatada;
    subfuncao = itemInteracao.despesa.subFuncaoFormatada;
    mascara = itemInteracao.despesa.mascaraFormatada;
    descrDespesa = itemInteracao.despesa.descricao;
    data = itemInteracao.dataRegistro;
    origem = itemInteracao.origem;
    codSolicitacao = itemInteracao.solicitacao.codSolicitacao;
    anoSolicitacao = itemInteracao.solicitacao.parametroExercicio.exercicio;
    codProcesso = itemInteracao.processoAdministrativo.numeroProcesso;
    anoProcesso = itemInteracao.processoAdministrativo.parametroExercicio.exercicio;
    valor = itemInteracao.valor;
    idInteracao = itemInteracao.interacaoContabil.id;
    idDespCtb = itemInteracao.despesa.idDespesaCtb;
    numRecursoCtb = itemInteracao.despesa.recursoContabil.numero;
    numRecurso = itemInteracao.despesa.recursoContabil.numeroFormatado;
    descrRecurso = itemInteracao.despesa.recursoContabil.descricao;
  	entidadeCep = itemInteracao.entidade.cep;

    recurso = numRecurso + ' - ' + descrRecurso;
    historico = '';

    switch(origem) {
        case 'SOLICITACAO':
            historico = "Bloqueio referente à Solicitação de compra $codSolicitacao/$anoSolicitacao";
            break;
        case 'PROCESSO':
            historico = "Bloqueio referente ao Processo administrativo $codProcesso/$anoProcesso";
            break;
        case 'REMANESCENTE':
            historico = "Bloqueio referente ao Saldo remanescente";
            break;
    }
    saldoDotacao = 0.00;
    valorPrevisto = 0.00;
    valorAlteracao = 0.00;
    valorBloqueado = 0.00;
    valorEmpenhado = 0.00;
    percorrer(1..12){
      fonteContabil = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
      filtroContabil = "entidade.id = $p_entidadeId and despesa.id = $idDespCtb and recurso.numero = '$numRecursoCtb'";
      filtroContabil += " and mes = $item";
  
      if(p_anoSolicitacao || p_anoProcesso){
        
        filtroContabil += " and ("
        
        if(p_anoProcesso){
          filtroContabil += "exercicio.ano = $p_anoProcesso";
        }    
        
        if(p_anoProcesso && p_anoSolicitacao){
          filtroContabil += " or ";
        }
        
        
        if(p_anoSolicitacao){
          filtroContabil += "exercicio.ano = $p_anoSolicitacao";
        }
        filtroContabil += ")";
      }
      
      camposContabil = 'valorPrevisto, valorAlteracao, valorBloqueado, valorEmpenhado';
    
      dadosContabil = fonteContabil.busca(criterio: filtroContabil, campos: camposContabil)
  

      for(def itemContabil : dadosContabil){
          valorPrevisto += itemContabil.valorPrevisto;
          valorAlteracao += itemContabil.valorAlteracao;
          valorBloqueado += itemContabil.valorBloqueado;
          valorEmpenhado += itemContabil.valorEmpenhado;
      }
      saldoDotacao = valorPrevisto+valorAlteracao-valorBloqueado-valorEmpenhado
	}

    fonte.inserirLinha([
        organograma: organograma,
        acao: acao,
        programa: programa,
        funcao: funcao,
        subfuncao: subfuncao,
        mascDespesa: mascara,
        descricaoDesp: descrDespesa,
        recurso: recurso,
        data: data,
        historico: historico,
        valorBloqueado: valor,
        saldoDotacao: saldoDotacao,
        idInteracao: idInteracao,
        entidadeCep: entidadeCep
    ]);
}

return fonte;