//------------------------------ parâmetros e esquema -----------------------------------------------------------
p_exercicio = parametros.p_exercicio.valor;
p_entidade = parametros.p_entidade.selecionado.valor;
p_periodoInicial = parametros.p_periodoInicial?.valor?:nulo;
p_periodoFinal = parametros.p_periodoFinal?.valor?:nulo;
p_fornecedor = parametros.p_fornecedor?.valor?:nulo;
p_organograma = parametros.p_organograma?.valor?:nulo;
p_ordem  = parametros.p_ordem.valor
mapaOrganogramas = [:]

esquema = [
  sequencialSF		 : Esquema.caracter,
  dataSF			 : Esquema.caracter,
  processo			 : Esquema.caracter,
  contratacaoDireta	 : Esquema.caracter,
  sequencialContrato : Esquema.caracter,
  numeroDespesa		 : Esquema.caracter,
  valorSF			 : Esquema.numero,
  fornecedor		 : Esquema.caracter,
  numeroEmpenho		 : Esquema.caracter,
  dataEmpenho		 : Esquema.caracter,
  organogramaNumero  : Esquema.caracter,
  organogramaDesc	 : Esquema.caracter,
]

fonteDinamica = Dados.dinamico.v2.novo(esquema);

filtroEmpenhos = "entidade.id = ${p_entidade} and exercicio.ano = ${p_exercicio}"
filtroSolicitacoesFornecimento = "entidade.id = ${p_entidade} and ano = ${p_exercicio}"

se(p_periodoInicial){
  filtroSolicitacoesFornecimento += " and dataSolicitacao >= ${p_periodoInicial.formatar("yyyy-MM-dd")}"
}
se(p_periodoFinal){
  filtroSolicitacoesFornecimento += " and dataSolicitacao <= ${p_periodoFinal.formatar("yyyy-MM-dd")}"
}
se(p_fornecedor){
  filtroSolicitacoesFornecimento += " and fornecedor.id in (${p_fornecedor})"
}

se(p_organograma){
  filtroEmpenhos += " and organograma.id in (${p_organograma})"
}

getDescOrganograma = { in_nroOrganograma, in_anoSF ->
  out_descOrganograma = "";  
  tentar {
    se(mapaOrganogramas[in_nroOrganograma]){
      out_descOrganograma = mapaOrganogramas[in_nroOrganograma].descricao;
    } senao {      
      descOrganograma = Dados.contratos.v1
      .organogramas
      .busca(criterio: "configuracao.descricao like '%${in_anoSF}' and numero = '${in_nroOrganograma}00000'",
             campos: "descricao", 
             primeiro: true)   
      .descricao?:"?";              
      mapaOrganogramas[in_nroOrganograma] = [descricao: descOrganograma]
      out_descOrganograma = descOrganograma;
    } 
  } tratar {
    imprimir "Erro ao executar função 'getOrganograma'. Erro: $excecao";  
  }  
  retornar out_descOrganograma;
}

getIdSolFornec = {
  out_idSF = []
  tentar {
    out_idSF = Dados.contratos.v1
    .solicitacoesFornecimento
    .busca(criterio: filtroSolicitacoesFornecimento)
    .collect{it.id};
      } tratar {
    imprimir "Erro ao executar função 'getIdSolFornec'. Erro: $excecao";  
  }
  retornar out_idSF;
}

getIdInteracoes = { in_idSF ->
  out_idInteracoes = []
  tentar {
    percorrer(in_idSF.collate(50)){ paginaSF ->
      Dados.contratos.v1
      .interacoesContabilidade
      .busca(criterio: "solicitacaoFornecimento.id in (${paginaSF.join(", ")})")   
      .each{interacao ->
        out_idInteracoes << interacao.id
      };
        }
  } tratar {
    imprimir "Erro ao executar função 'getIdInteracoes'. Erro: $excecao";  
  }  
  retornar out_idInteracoes;
}

geraDadosFonte = { in_idInteracoes ->
  camposDesdobramento = "numeroEmpenho, interacaoContabilidade(solicitacaoFornecimento(numero, dataSolicitacao)), interacaoContabilidade(solicitacaoFornecimento(contratacao.fornecedor.pessoa.nome, contratacao.origem, contratacao(sequencial), dataSolicitacao, processoAdministrativo(numeroProcesso, parametroExercicio(exercicio)))), empenhoContabilidade(numeroEmpenho, id), interacaoContabilidade(sequencial, situacao, dataReferencia, solicitacaoFornecimento(numero, dataSolicitacao, vlTotalSolFornec)), entidade(nome), desdobramento, despesa(numeroDespesa, organograma)";    
  
  percorrer(in_idInteracoes.collate(50)){ paginaInteracoes ->
    dadosDesdobramento = Dados.contratos.v1
    .interacoesContabilidade.desdobramentos
    .busca(criterio: "interacaoContabilidade.id in (${paginaInteracoes.join(", ")})",
           campos: camposDesdobramento);    
    
    percorrer(dadosDesdobramento){ d ->
      numeroEmpenho = (d.empenhoContabilidade.numeroEmpenho)?:(d.numeroEmpenho)?:"-";          

      numeroProcesso = d.interacaoContabilidade.contratacao.origem != "SEM_PROCESSO"
      ? (d.interacaoContabilidade.solicitacaoFornecimento.processoAdministrativo.numeroProcesso + "/" + d.interacaoContabilidade.solicitacaoFornecimento.processoAdministrativo.parametroExercicio.exercicio) 
      : "-";      
      numeroProcesso = numeroProcesso=="0/0"?"-":numeroProcesso;
      
      dataEmpenho = numeroEmpenho == "-" ? "-" : ((d.empenhoContabilidade.dataHoraCriacao == "01/01/1800" ? d.empenhoContabilidade.dataHoraCriacao : d.interacaoContabilidade.dataReferencia).format("dd/MM/yyyy"));      
      
      dadosLinha = [
        sequencialSF	   : d.interacaoContabilidade.solicitacaoFornecimento.numero + "/" + d.interacaoContabilidade.solicitacaoFornecimento.dataSolicitacao.ano(),
        numeroEmpenho	   : numeroEmpenho,
        dataEmpenho	  	   : dataEmpenho,
        processo		   : numeroProcesso,
        dataSF			   : d.interacaoContabilidade.solicitacaoFornecimento.dataSolicitacao.format("dd/MM/yyyy"),
        contratacaoDireta  : d.interacaoContabilidade.contratacao.origem == "SEM_PROCESSO" ? "Sim" : "Não",
        sequencialContrato : d.interacaoContabilidade.solicitacaoFornecimento.contratacao.sequencial,
        numeroDespesa	   : d.despesa.numeroDespesa,
        valorSF			   : d.interacaoContabilidade.solicitacaoFornecimento.vlTotalSolFornec,
        fornecedor  	   : d.interacaoContabilidade.solicitacaoFornecimento.contratacao.fornecedor.pessoa.nome,
        organogramaNumero  : d.despesa.organograma,
        organogramaDesc    : getDescOrganograma(d.despesa.organograma, d.interacaoContabilidade.solicitacaoFornecimento.dataSolicitacao.ano())
      ];
      imprimir "dadosLinha: $dadosLinha"
      fonteDinamica.inserirLinha(dadosLinha);
    }    
  }
}

listaID = getIdSolFornec();
listaInteracoes = getIdInteracoes(listaID)
geraDadosFonte(listaInteracoes);

retornar fonteDinamica