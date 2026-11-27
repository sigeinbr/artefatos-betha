// Monta o objeto contendo a definição da fonte de dados
esquema=[
  contratoNumero: Esquema.caracter,
  contratoSequencial: Esquema.caracter,
  numeroProcesso: Esquema.caracter,
  fornecedorNome: Esquema.caracter,
  solicitacaoNumero: Esquema.caracter,
  solicitacaoData: Esquema.data,
  valorSolicitacao: Esquema.numero,
  empenho: Esquema.caracter,
  empenhoData: Esquema.data,
  entidade: Esquema.caracter,
  
  valorEmpenho: Esquema.numero,
  situacao: Esquema.caracter,
  fonteRecursoEmp: Esquema.caracter,
  fonteRecursoContr: Esquema.caracter,
  despesaEmp: Esquema.caracter,
  despesaContr: Esquema.caracter,
  naturezaEmp: Esquema.caracter,
  naturezaContr: Esquema.caracter,
  fornecedorCPFCNPJ: Esquema.caracter,
  credorNome: Esquema.caracter,
  credorCPFCNPJ: Esquema.caracter
]

Fonte = Dados.dinamico.v2.novo(esquema)
fonteEmpenhos = Dados.contabilidade.v1.empenhos;
fonteDesdobramentos = Dados.contratos.v1.interacoesContabilidade.desdobramentos;

//Retorno dos parametros informados
p_dataInicial = parametros.p_dataInicial?.valor?.format('yyyy-MM-dd')
p_dataFinal = parametros.p_dataFinal?.valor?.format('yyyy-MM-dd')

p_dataInicialAno = parametros.p_dataInicial?.valor?.format('yyyy')
p_dataFinalAno = parametros.p_dataFinal?.valor?.format('yyyy')

pEntidade = parametros.pEntidade.selecionados?.valor.collect{it.toLong()}

pFornecedor = parametros.pFornecedor?.selecionado?.valor?:""
imprimir pFornecedor

listaEmpenho = [].toSet();
empenhoNumero = nulo;
entidadeID = nulo;
empenhoData = nulo;
empenhoAno = nulo;
credorNome = nulo;
credorCPFCNPJ = nulo;
mapaEmpenho = [:];

pEntidade.each{ idEntidade ->
  
  criterioEmpenhos = "entidade.id = $idEntidade"
  
  if(p_dataInicial){
    criterioEmpenhos += " and data >= $p_dataInicial"
  }
  
  if(p_dataFinal){
    criterioEmpenhos += " and data <= $p_dataFinal"
  }
  
  dadosEmpenhos = fonteEmpenhos.busca(campos: "entidade(id), exercicio(ano), numeroCadastro(numero), data", criterio: criterioEmpenhos).each{ itemEmpenhos ->
    
    chave = [
      empenhoNumero : itemEmpenhos.numeroCadastro.numero,
      entidadeID    : itemEmpenhos.entidade.id,
      empenhoData   : itemEmpenhos.data,
      empenhoAno    : itemEmpenhos.exercicio.ano
    ]
    
    if(!mapaEmpenho[chave]){
      mapaEmpenho[chave] = [
        empenhoNumero : itemEmpenhos.numeroCadastro.numero,
        entidadeID    : itemEmpenhos.entidade.id,
        empenhoData   : itemEmpenhos.data,
        empenhoAno    : itemEmpenhos.exercicio.ano
      ]
    }else{
      mapaEmpenho[chave] << [
        empenhoNumero : itemEmpenhos.numeroCadastro.numero,
        entidadeID    : itemEmpenhos.entidade.id,
        empenhoData   : itemEmpenhos.data,
        empenhoAno    : itemEmpenhos.exercicio.ano
      ]
    }
  }
}

mapaEmpenho.each{ a,b ->
  listaEmpenho << a.empenhoNumero
}

listaEmpenho = listaEmpenho.sort{ it }

contratoNumero = nulo;
contratoSequencial = nulo;
numeroProcesso = nulo;
fornecedorNome = nulo;
solicitacaoNumero = nulo;
solicitacaoData = nulo;
valorSolicitacao = 0;
empenho = nulo;
entidade = nulo;
credorNome = "";
credorCPFCNPJ = "";

mapaSolicitacoes = [:];

//Desdobramentos das solicitações
listaEmpenho.collate(100).each{ item ->
  
  criterioDesdobramentos = "situacao in ('CONTABILIZADO_AUTOMATICAMENTE','CONTABILIZADO_MANUALMENTE') and numeroEmpenho in (${item.join(",")}) and despesa.parametroExercicio.exercicio >= $p_dataInicialAno and despesa.parametroExercicio.exercicio <= $p_dataFinalAno"
  
  dadosDesdobramentos = fonteDesdobramentos.busca(campos: "empenhoContabilidade(valorEmpenho, anoEmpenho, integracaoContabilDados(despesa(natureza, naturezaFormatada), interacaoContratoContabil(despesa(natureza)))), despesa(numeroDespesa, naturezaFormatada, recursoContabil(numero, numeroFormatado)), interacaoContabilidade(situacao, dataReferencia, fornecedor(id, pessoa(id, nome, cpfCnpj)), solicitacaoFornecimento(numero, nomeSolicitante, dataSolicitacao), contratacao(numeroProcesso, anoProcesso, sequencial, numeroTermo, ano)), entidade(id, nome), id, situacao, valorIntegrar, numeroEmpenho, numeroRecurso", criterio: criterioDesdobramentos).each{ itemDesdobramentos ->
    
    if(!(itemDesdobramentos.entidade.id in pEntidade) && !(itemDesdobramentos.entidade.id in pEntidade)){
      return
    }
    
    if((pFornecedor) && !(itemDesdobramentos.interacaoContabilidade.fornecedor.pessoa.id in pFornecedor)){
     return
    }
    
    /*fonteEmpenhos = Dados.contabilidade.v1.empenhos;
    filtroEmpenhos = "numero = $itemDesdobramentos.numeroEmpenho"
    dadosEmpenhos = fonteEmpenhos.busca(criterio: filtroEmpenhos,campos: "credor(nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))), numero")//.collect{it}.unique{it.numero}
    percorrer (dadosEmpenhos) { itemEmpenhos ->*/
      
      chave = [
        contratoNumero : itemDesdobramentos.interacaoContabilidade.contratacao.numeroTermo +"/"+itemDesdobramentos.interacaoContabilidade.contratacao.ano,
        contratoSequencial : itemDesdobramentos.interacaoContabilidade.contratacao.sequencial,
        numeroProcesso : itemDesdobramentos.interacaoContabilidade.contratacao.numeroProcesso +"/"+itemDesdobramentos.interacaoContabilidade.contratacao.anoProcesso,
        fornecedorNome : itemDesdobramentos.interacaoContabilidade.fornecedor.pessoa.nome,
        solicitacaoNumero : itemDesdobramentos.interacaoContabilidade.solicitacaoFornecimento.numero,
        solicitacaoData : itemDesdobramentos.interacaoContabilidade.dataReferencia,
        valorSolicitacao : itemDesdobramentos.valorIntegrar,
        empenho : itemDesdobramentos.numeroEmpenho,
        empenhoAno : itemDesdobramentos.empenhoContabilidade.anoEmpenho,
        entidade : itemDesdobramentos.entidade.nome,
        entidadeID : itemDesdobramentos.entidade.id,
        
        valorEmpenho : itemDesdobramentos.empenhoContabilidade.valorEmpenho,
        situacao : itemDesdobramentos.interacaoContabilidade.situacao,
        fonteRecursoEmp : itemDesdobramentos.despesa.recursoContabil.numero,
        fonteRecursoContr : itemDesdobramentos.despesa.recursoContabil.numero,
        despesaEmp : itemDesdobramentos.despesa.numeroDespesa,
        despesaContr : itemDesdobramentos.despesa.numeroDespesa,
        naturezaEmp : itemDesdobramentos.empenhoContabilidade.integracaoContabilDados.interacaoContratoContabil.despesa.natureza,
        naturezaContr : itemDesdobramentos.empenhoContabilidade.integracaoContabilDados.interacaoContratoContabil.despesa.natureza,
        fornecedorCPFCNPJ : itemDesdobramentos.interacaoContabilidade.fornecedor.pessoa.cpfCnpj,
        /*credorNome : itemEmpenhos.credor.nome,
        credorCPFCNPJ : itemEmpenhos.credor.credorFisica.pessoaFisica.cpf == "" ? itemEmpenhos.credor.credorJuridica.pessoaJuridica.cnpj : itemEmpenhos.credor.credorFisica.pessoaFisica.cpf*/
      ]
      
      if(!mapaSolicitacoes[chave]){
        
        mapaSolicitacoes[chave] = [
          contratoNumero : itemDesdobramentos.interacaoContabilidade.contratacao.numeroTermo +"/"+itemDesdobramentos.interacaoContabilidade.contratacao.ano,
          contratoSequencial : itemDesdobramentos.interacaoContabilidade.contratacao.sequencial,
          numeroProcesso : itemDesdobramentos.interacaoContabilidade.contratacao.numeroProcesso +"/"+itemDesdobramentos.interacaoContabilidade.contratacao.anoProcesso,
          fornecedorNome : itemDesdobramentos.interacaoContabilidade.fornecedor.pessoa.nome,
          solicitacaoNumero : itemDesdobramentos.interacaoContabilidade.solicitacaoFornecimento.numero,
          solicitacaoData : itemDesdobramentos.interacaoContabilidade.dataReferencia,
          valorSolicitacao : itemDesdobramentos.valorIntegrar,
          empenho : itemDesdobramentos.numeroEmpenho,
          empenhoAno : itemDesdobramentos.empenhoContabilidade.anoEmpenho,
          entidade : itemDesdobramentos.entidade.nome,
          entidadeID : itemDesdobramentos.entidade.id,
          
          valorEmpenho : itemDesdobramentos.empenhoContabilidade.valorEmpenho,
          situacao : itemDesdobramentos.interacaoContabilidade.situacao,
          fonteRecursoEmp : itemDesdobramentos.despesa.recursoContabil.numero,
          fonteRecursoContr : itemDesdobramentos.despesa.recursoContabil.numero,
          despesaEmp : itemDesdobramentos.despesa.numeroDespesa,
          despesaContr : itemDesdobramentos.despesa.numeroDespesa,
          naturezaEmp : itemDesdobramentos.empenhoContabilidade.integracaoContabilDados.interacaoContratoContabil.despesa.natureza,
          naturezaContr : itemDesdobramentos.empenhoContabilidade.integracaoContabilDados.interacaoContratoContabil.despesa.natureza,
          fornecedorCPFCNPJ : itemDesdobramentos.interacaoContabilidade.fornecedor.pessoa.cpfCnpj,
          /*credorNome : itemEmpenhos.credor.nome,
          credorCPFCNPJ : itemEmpenhos.credor.credorFisica.pessoaFisica.cpf == "" ? itemEmpenhos.credor.credorJuridica.pessoaJuridica.cnpj : itemEmpenhos.credor.credorFisica.pessoaFisica.cpf*/
        ] 
        
      }else{
        
        mapaSolicitacoes[chave] << [
          contratoNumero : itemDesdobramentos.interacaoContabilidade.contratacao.numeroTermo +"/"+itemDesdobramentos.interacaoContabilidade.contratacao.ano,
          contratoSequencial : itemDesdobramentos.interacaoContabilidade.contratacao.sequencial,
          numeroProcesso : itemDesdobramentos.interacaoContabilidade.contratacao.numeroProcesso +"/"+itemDesdobramentos.interacaoContabilidade.contratacao.anoProcesso,
          fornecedorNome : itemDesdobramentos.interacaoContabilidade.fornecedor.pessoa.nome,
          solicitacaoNumero : itemDesdobramentos.interacaoContabilidade.solicitacaoFornecimento.numero,
          solicitacaoData : itemDesdobramentos.interacaoContabilidade.dataReferencia,
          valorSolicitacao : itemDesdobramentos.valorIntegrar,
          empenho : itemDesdobramentos.numeroEmpenho,
          empenhoAno : itemDesdobramentos.empenhoContabilidade.anoEmpenho,
          entidade : itemDesdobramentos.entidade.nome,
          entidadeID : itemDesdobramentos.entidade.id,
          
          valorEmpenho : itemDesdobramentos.empenhoContabilidade.valorEmpenho,
          situacao : itemDesdobramentos.interacaoContabilidade.situacao,
          fonteRecursoEmp : itemDesdobramentos.despesa.recursoContabil.numero,
          fonteRecursoContr : itemDesdobramentos.despesa.recursoContabil.numero,
          despesaEmp : itemDesdobramentos.despesa.numeroDespesa,
          despesaContr : itemDesdobramentos.despesa.numeroDespesa,
          naturezaEmp : itemDesdobramentos.empenhoContabilidade.integracaoContabilDados.interacaoContratoContabil.despesa.natureza,
          naturezaContr : itemDesdobramentos.empenhoContabilidade.integracaoContabilDados.interacaoContratoContabil.despesa.natureza,
          fornecedorCPFCNPJ : itemDesdobramentos.interacaoContabilidade.fornecedor.pessoa.cpfCnpj,
          /*credorNome : itemEmpenhos.credor.nome,
          credorCPFCNPJ : itemEmpenhos.credor.credorFisica.pessoaFisica.cpf == "" ? itemEmpenhos.credor.credorJuridica.pessoaJuridica.cnpj : itemEmpenhos.credor.credorFisica.pessoaFisica.cpf*/
        ]
      }
    }
  //}
}

listaSolicit = [];

mapaSolicitacoes.each{ c,d ->
  
  mapaEmpenho.each{ a,b -> 
    if(a.empenhoNumero == c.empenho && a.entidadeID == c.entidadeID && a.empenhoAno == c.empenhoAno){
      empenhoData = a.empenhoData
    }
  }
  
  listaSolicit << [
    contratoNumero: c.contratoNumero,
    contratoSequencial: c.contratoSequencial,
    numeroProcesso: c.numeroProcesso,
    fornecedorNome: c.fornecedorNome,
    solicitacaoNumero: c.solicitacaoNumero,
    solicitacaoData: c.solicitacaoData,
    valorSolicitacao: c.valorSolicitacao,
    empenho: c.empenho,
    entidade: c.entidade,
    empenhoData: empenhoData,
    
    valorEmpenho: c.valorEmpenho,
    situacao: c.situacao,
    fonteRecursoEmp: c.fonteRecursoEmp,
    fonteRecursoContr: c.fonteRecursoContr,
    despesaEmp: c.despesaEmp,
    despesaContr: c.despesaContr,
    naturezaEmp: c.naturezaEmp,
    naturezaContr: c.naturezaContr,
    fornecedorCPFCNPJ: c.fornecedorCPFCNPJ,
    credorNome: c.credorNome,
    credorCPFCNPJ: c.credorCPFCNPJ
  ]
}

listaSolicit = listaSolicit.sort{a, b -> a.entidade <=> b.entidade ?: a.empenhoData <=> b.empenhoData ?: a.solicitacaoData <=> b.solicitacaoData ?: a.solicitacaoNumero <=> b.solicitacaoNumero}

listaSolicit.each{ a ->
  
  se(a.empenhoData != null){
    registro = [
      contratoNumero: a.contratoNumero,
      contratoSequencial: a.contratoSequencial,
      numeroProcesso: a.numeroProcesso,
      fornecedorNome: a.fornecedorNome,
      solicitacaoNumero: a.solicitacaoNumero,
      solicitacaoData: a.solicitacaoData,
      valorSolicitacao: a.valorSolicitacao,
      empenho: a.empenho,
      empenhoData: a.empenhoData,
      entidade: a.entidade,
      
      valorEmpenho: a.valorEmpenho,
      situacao: a.situacao,
      fonteRecursoEmp: a.fonteRecursoEmp,
      fonteRecursoContr: a.fonteRecursoContr,
      despesaEmp: a.despesaEmp,
      despesaContr: a.despesaContr,
      naturezaEmp: a.naturezaEmp,
      naturezaContr: a.naturezaContr,
      fornecedorCPFCNPJ: a.fornecedorCPFCNPJ,
      credorNome: a.credorNome,
      credorCPFCNPJ: a.credorCPFCNPJ
    ]
    imprimir registro
    Fonte.inserirLinha(registro)
  }
}

retornar Fonte