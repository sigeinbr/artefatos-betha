//DESENVOLVIDO POR: JOSÉ VITOR - DATA: 04/02/2019

//Cria a definição da fonte de dados dinâmica
esquema = [
  exercicio : Esquema.numero,
  numeroDespesaExtra : Esquema.caracter,
  processo_desp : Esquema.caracter,
  ano_processo_desp : Esquema.caracter,
  valorDespesaExtra : Esquema.numero,
  totalAnulacao : Esquema.numero,
  valorTotalDE : Esquema.numero,
  listaOrgaoUnidade : Esquema.caracter,
  listaClassifDE : Esquema.lista(
    Esquema.objeto([
      descricaoClassif: Esquema.caracter,
      valorClassif: Esquema.numero,
      listaRecursosClassifDE: Esquema.lista(
        Esquema.objeto([
          numeroRecursoClassifDE: Esquema.caracter,
          descricaoRecursoClassifDE: Esquema.caracter,
          valorRecursoClassifDE: Esquema.numero
        ]))
    ])),
  nomeCredor : Esquema.caracter,
  cpfCnpjCredor :  Esquema.caracter,
  descricaoCpfCnpjCredor : Esquema.caracter,
  inscricaoEstadualCredor : Esquema.caracter,
  cidadeCredor : Esquema.caracter,
  bairroCredor : Esquema.caracter,
  enderecoCredor : Esquema.caracter,
  cepCredor : Esquema.caracter,
  numeroCredor : Esquema.caracter,
  ufCredor : Esquema.caracter,
  dataDE : Esquema.caracter,
  dataBaixaDE : Esquema.caracter,
  listaLiquidacoesDE : Esquema.lista(
    Esquema.objeto([
      numeroLiquidacao : Esquema.caracter,
      valorLiquidacao : Esquema.numero,
      dataLiquidacao : Esquema.caracter,
      anoLiquidacao : Esquema.numero,
      numeroEmpenho : Esquema.caracter,
      anoEmpenho : Esquema.numero,
      credorOrigem : Esquema.caracter,
      organograma : Esquema.caracter
    ])),
  totalLiquidacoes : Esquema.numero,
  especificacaoDE : Esquema.caracter,
  listaComprovantesDE : Esquema.lista(
    Esquema.objeto([
      descricaoComprovante:Esquema.caracter,
      numeroComprovante : Esquema.caracter,
      dataComprovante : Esquema.caracter,
      valorComprovante: Esquema.numero
    ])),
  listaRetencoesDE : Esquema.lista(
    Esquema.objeto([
      descricaoRetencao:Esquema.caracter,
      valorRetencao: Esquema.numero
    ])),
  totalComprovantes : Esquema.numero,
  totalRetencoes : Esquema.numero,
  liquidoAPagar : Esquema.numero,
  bancoNumero : Esquema.caracter,
  bancoNome : Esquema.caracter,
  agenciaNumero : Esquema.caracter,
  agenciaDigito : Esquema.caracter,
  agenciaNome : Esquema.caracter,
  contaNumero : Esquema.caracter,
  contaDigito : Esquema.caracter,
  transacao : Esquema.caracter,
  numeroDocumento : Esquema.caracter,
  contaGeral : Esquema.caracter,
  contaBancoNome: Esquema.caracter,
  listaRecursosDE : Esquema.lista(
    Esquema.objeto([
      numeroRecursoDE: Esquema.caracter,
      descricaoRecursoDE: Esquema.caracter,
      valorRecursoDE: Esquema.numero
    ])),
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ]))  
];

bancoNumero = "";
bancoNome = "";
agenciaNumero = ""; 
agenciaDigito = "";
agenciaNome = "";
contaNumero = "";
contaDigito = "";
transacao = "";
numeroDocumento = "";

fonte = Dados.dinamico.v2.novo(esquema);

idsDE = parametros.id.selecionados.valor;
nroDE = parametros.numero?.selecionados?.valor?:0;
exercicio = parametros.exercicio?.valor?:0;
exercicio = Dados.contabilidade.v1.loa.busca(criterio: "id = $exercicio", campos: "exercicio.ano", primeiro:true).exercicio?.ano?:0;
assinatura = parametros.assinatura?.valor?:"Pagamento";

entidade = parametros.entidade?.valor?:0;

// verificamos se vamos ou não emitir a nota

ehValido = true;
ehAmbienteSistema = true;
// vamos criar o criterio com base nessa condição.
se(Integer.valueOf(idsDE[0]) == 0){ 
  ehAmbienteSistema = false; // informo se a nota  é de ambiente do sistema ou não.
  // verifica se os parâmeros estão preenchidos.
  se(nroDE == 0 || exercicio == 0 || entidade == 0){
    ehValido = false;
  }senao{
    nroDE = nroDE.join(","); //cria uma lista de numeros de despesas extras
  }	
}senao{
  idsDE = idsDE.join(",");
  assinatura = "PAGAMENTO";
}

// funcao que formata cpf ou cnpj

formataCpfCnpj = { tipo,cpfCnpj ->
  formatado = ""
  se(tipo == 'FISICA'){
    //123.456.789-09
    formatado = cpfCnpj.subTexto(0,3) + "." +
      cpfCnpj.subTexto(3,3) + "." +
      cpfCnpj.subTexto(6,3) + "-" +
      cpfCnpj.subTexto(9,2);
  }senao{
    //"00"."000"."000"/"0000-00
    formatado = cpfCnpj.subTexto(0,2) + "." +
      cpfCnpj.subTexto(2,3) + "." +
      cpfCnpj.subTexto(5,3) + "/" +
      cpfCnpj.subTexto(8,4) + "-" +
      cpfCnpj.subTexto(12,2);
  }
  
  retornar formatado;
};
  
  processo_desp = "";
ano_processo_desp = "";
// verifica se é valida a nota, ou seja, se todos os parametros estão preenchidos corretamente, e caso for geramos os dados;
se(ehValido){
  
  despesaExtra = Dados.contabilidade.v1.despesasExtras
  camposDespesaExtra = "paga, exercicio.ano,entidade.id,entidade.nome, camposAdicionais.padrao(processo_desp, ano_processo_desp),";
  camposDespesaExtra += "id,data,tipo,especificacao,valor,dataVencimento,numeroCadastro.numero,situacao,";
  camposDespesaExtra += "credor.id,credor.nome,credor.tipo,credor.credorFisica.pessoaFisica.cpf,credor.credorJuridica.pessoaJuridica.cnpj,credor.inscricaoEstadual,"
  camposDespesaExtra += "baixa.data,baixa.numeroDocumento,baixa.contaBancariaEntidade.conta.numero,baixa.contaBancariaEntidade.conta.digito,"
  camposDespesaExtra += "baixa.contaBancariaEntidade.conta.banco.nome,baixa.contaBancariaEntidade.conta.banco.numeroBanco,"
  camposDespesaExtra += "baixa.contaBancariaEntidade.conta.agencia.numeroAgencia,baixa.contaBancariaEntidade.conta.agencia.digitoAgencia"
  
  criterioDespesaExtra = "" ; 
  
  se(ehAmbienteSistema){
    criterioDespesaExtra = "id in ($idsDE)";
  }senao{
    criterioDespesaExtra = "exercicio.ano = $exercicio and entidade.id = $entidade and numeroCadastro.numero in ($nroDE)";
  }
  
  imprimir "CRITERIO >> " + criterioDespesaExtra;
  
  
  percorrer(despesaExtra.busca(campos: camposDespesaExtra, criterio: criterioDespesaExtra)){ despesaExtra ->
    //imprimir despesaExtra;
    exercicio = despesaExtra.exercicio.ano;
    processo_desp = despesaExtra.camposAdicionais?.padrao?.processo_desp?:"";
    ano_processo_desp = despesaExtra.camposAdicionais?.padrao?.ano_processo_desp?:"";
    
    entidadeDE = despesaExtra.entidade.id;
    idDE = despesaExtra.id;
    numeroDE = despesaExtra.numeroCadastro.numero;
    valorDE = Numeros.arredonda(despesaExtra.valor,2);
    listaOrgaoUnidade = "";
    totalAnulacao = 0.0;
    idCredor        = despesaExtra.credor.id;
    nomeCredor        = despesaExtra.credor.nome;
    tipoCredor        = despesaExtra.credor.tipo;
    dataDE  =  despesaExtra.data.formatar("dd/MM/yyyy");
    dataBaixaDE = "";
    se(despesaExtra.baixa.data){
      dataBaixaDE  =  despesaExtra.baixa.data.formatar("dd/MM/yyyy")
    }      
    especificacaoDE = despesaExtra.especificacao;
    cpfCnpjCredor = ""; 
    descricaoCpfCnpjCredor = "";
    se(tipoCredor == 'FISICA'){
      cpfCnpjCredor = formataCpfCnpj(tipoCredor,despesaExtra.credor.credorFisica.pessoaFisica.cpf);
      descricaoCpfCnpjCredor = "CPF.:";
    }senao{
      cpfCnpjCredor = formataCpfCnpj(tipoCredor,despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj);
      descricaoCpfCnpjCredor = "CNPJ.:";
    }
    // inscricao estadual
    se(despesaExtra.credor.inscricaoEstadual.tamanho > 0){
      inscricaoEstadualCredor = "S/ Dados"
    }senao{
      inscricaoEstadualCredor = despesaExtra.credor.inscricaoEstadual;
    }
    
    //conta banco nome
    contaBancoNome = ""+despesaExtra.baixa.contaBancariaEntidade.conta.banco.nome;
    
    // conta geral 
    contaGeral = "";
    se(""+despesaExtra.baixa.contaBancariaEntidade.conta.numero.tamanho > 0){
      contaGeral = despesaExtra.baixa.contaBancariaEntidade.conta.numero
      se(""+despesaExtra.baixa.contaBancariaEntidade.conta.digito.tamanho > 0){
        contaGeral += " - $despesaExtra.baixa.contaBancariaEntidade.conta.digito";
      }
    }
    
    //Classificações de Despesas Extras 
    classificacoesDE = Dados.contabilidade.v1.classificacoesDespesasExtras
    camposClassifDE  = "despesaExtra.id,receitaExtra.descricao,valor,retencao.descricao,id"
    criterioClassifDE = "despesaExtra.id = $idDE"
    listaClassifDE = [];
    percorrer(classificacoesDE.busca(campos: camposClassifDE, criterio: criterioClassifDE)){ classificacoesDE ->
      
      idClassifDE = classificacoesDE.id ; 
      // recursos classificacao DE 
      recursoClassifDE = Dados.contabilidade.v1.recursos.classificacoesDespesasExtras;
      camposRecursoClassifDE = "recursoVinculo.recurso.descricao,recursoVinculo.recurso.numero,recursoVinculo.valor"
      criterioRecursoClassifDE = "classificacaoDespesaExtra.id = $idClassifDE"
      listaRecursosClassifDE = [];
      percorrer(recursoClassifDE.busca(campos:camposRecursoClassifDE, criterio: criterioRecursoClassifDE)){ recursoClassifDE ->
        listaRecursosClassifDE << [
          numeroRecursoClassifDE : recursoClassifDE.recursoVinculo.recurso.numero,
          descricaoRecursoClassifDE : recursoClassifDE.recursoVinculo.recurso.descricao,
          valorRecursoClassifDE : Numeros.arredonda(recursoClassifDE.recursoVinculo.valor,2)
        ]
      }
      
      
      // Origens Classificações DE 
      orgensClassifDE = Dados.contabilidade.v1.origensClassificacoesDespesasExtras
      camposOrgensClassifDE  = "despesaExtraOrigem.numeroCadastro.numero,liquidacaoOrigem.numeroCadastro.numero,liquidacaoOrigem.empenho.exercicio.ano,"
      camposOrgensClassifDE += "liquidacaoOrigem.empenho.despesa.organograma.organogramaPai.numero,liquidacaoOrigem.empenho.despesa.organograma.organogramaPai.descricao,"
      camposOrgensClassifDE += "liquidacaoOrigem.empenho.despesa.organograma.numero,liquidacaoOrigem.empenho.despesa.organograma.descricao,"
      camposOrgensClassifDE += "recursoVinculoOrigem.valor,recursoVinculoOrigem.recurso.numero, "
      camposOrgensClassifDE += "liquidacaoOrigem(numeroCadastro.numero,data, exercicio.ano, empenho(numeroCadastro.numero, exercicio.ano,credor.nome)), recursoVinculo.valor"
      
      criteriosOrgensClassifDE = "classificacaoDespesaExtra.id = $idClassifDE";
      listaOrigensClassifDE = [];
      listaLiquidacoesDE = [];
      totalLiquidacoes = 0.0;
      percorrer(orgensClassifDE.busca(campos:camposOrgensClassifDE, criterio:criteriosOrgensClassifDE)){ orgensClassifDE ->
        
        listaOrigensClassifDE << [
          numeroLiquidacaoOrigem: orgensClassifDE.liquidacaoOrigem.numeroCadastro.numero,
          numeroRecursoOrigem: orgensClassifDE.recursoVinculoOrigem.recurso.numero,
          valorRecursoOrigem: Numeros.arredonda(orgensClassifDE.recursoVinculoOrigem.valor,2)
        ]
        
        se(listaOrgaoUnidade.tamanho>0){
          listaOrgaoUnidade[0];
          //listaOrgaoUnidade += ","; 
        }senao{
          listaOrgaoUnidade += orgensClassifDE.liquidacaoOrigem.empenho.despesa.organograma.numero.esquerda(2) + "." + orgensClassifDE.liquidacaoOrigem.empenho.despesa.organograma.numero.direita(3) + " - ";
          listaOrgaoUnidade += orgensClassifDE.liquidacaoOrigem.empenho.despesa.organograma.descricao
        } 
        listaLiquidacoesDE << [
          numeroLiquidacao : orgensClassifDE.liquidacaoOrigem.numeroCadastro.numero,
          valorLiquidacao : orgensClassifDE.recursoVinculo.valor,
          dataLiquidacao : orgensClassifDE.liquidacaoOrigem.data.formatar("dd/MM/yyyy"),
          anoLiquidacao : orgensClassifDE.liquidacaoOrigem.exercicio.ano,
          numeroEmpenho : orgensClassifDE.liquidacaoOrigem.empenho.numeroCadastro.numero,
          anoEmpenho : orgensClassifDE.liquidacaoOrigem.empenho.exercicio.ano,
          credorOrigem : orgensClassifDE.liquidacaoOrigem.empenho.credor.nome,
          organograma : orgensClassifDE.liquidacaoOrigem.empenho.despesa.organograma.descricao
        ]
        imprimir "ListaLiquidacoesDE: $listaLiquidacoesDE"
        totalLiquidacoes += orgensClassifDE.recursoVinculo.valor
      }
      se(classificacoesDE.receitaExtra.descricao.tamanho > 0){
        descricaoClassif = classificacoesDE.receitaExtra.descricao;
      }senao{
        descricaoClassif = classificacoesDE.retencao.descricao;
      }
      listaClassifDE << [
        descricaoClassif: descricaoClassif,
        valorClassif: Numeros.arredonda(classificacoesDE.valor,2),
        listaRecursosClassifDE : listaRecursosClassifDE/*,
listaOrigensClassifDE : listaOrigensClassifDE*/
      ] 
    }
    
    // anulação de despesas extras 
    totalAnulacao = 0.0;
    anulacaoDespesasExtras = Dados.contabilidade.v1.anulacoes.despesasExtras;
    camposAnulacaoDE = "anulacao.valor,anulacao";
    criterioAnulacaoDE = "despesaExtra.id = $idDE";
    percorrer(anulacaoDespesasExtras.busca(campos:camposAnulacaoDE, criterio: criterioAnulacaoDE)){ anulacaoDespesasExtras ->
      totalAnulacao = totalAnulacao + Numeros.arredonda(anulacaoDespesasExtras.anulacao.valor,2);
    }
    
    // retencoes despesas extras
    retencoesDE = Dados.contabilidade.v1.retencoes.despesasExtras
    camposRetencoesDE = "retencaoVinculo.valor,retencaoVinculo.retencaoExercicio.retencao.descricao,despesaExtra.id"
    criterioRetencoesDE = "despesaExtra.id = $idDE"
    listaRetencoesDE = [];
    totalRetencoes = 0.0;
    percorrer(retencoesDE.busca(campos: camposRetencoesDE, criterio: criterioRetencoesDE)){ retencoesDE ->
      
      listaRetencoesDE << [
        descricaoRetencao : retencoesDE.retencaoVinculo.retencaoExercicio.retencao.descricao,
        valorRetencao : Numeros.arredonda(retencoesDE.retencaoVinculo.valor,2)   
      ]
      totalRetencoes = totalRetencoes + Numeros.arredonda(retencoesDE.retencaoVinculo.valor,2);
      imprimir "RetencoesDE: $retencoesDE"
    }
    
    valorTotalDE = 0.0;
    valorTotalDE = (valorDE - totalAnulacao);
    liquidoAPagar = 0.0;
    liquidoAPagar = (valorTotalDE - totalRetencoes)
    
    /*COMPROVANTES*/
    
    comprovantesDE = Dados.contabilidade.v1.comprovantes.despesasExtras;
    camposComprovantesDE = "comprovanteVinculo(valor, comprovante(numero, data, tipo.descricao))"
    criterioComprovantesDE = "despesaExtra.id = $idDE"
    listaComprovantesDE  = [];
    totalComprovantes = 0.0;
    comprovantes = comprovantesDE.busca(campos: camposComprovantesDE, criterio: criterioComprovantesDE);
    percorrer(comprovantes){ comprovante ->
      listaComprovantesDE << [
        descricaoComprovante : comprovante.comprovanteVinculo.comprovante.tipo.descricao,
        numeroComprovante : comprovante.comprovanteVinculo.comprovante.numero,
        dataComprovante : comprovante.comprovanteVinculo.comprovante.data.formatar("dd/MM/yyyy"),
        valorComprovante : comprovante.comprovanteVinculo.valor
      ]
      totalComprovantes += Numeros.arredonda(comprovante.comprovanteVinculo.valor,2); 
    }
    imprimir "$idDE - listaComprovante: " + listaComprovantesDE
    
    imprimir "$idDE - $numeroDE - $valorDE - $totalAnulacao";
    imprimir listaClassifDE;
    imprimir listaRetencoesDE;
    imprimir listaOrgaoUnidade;
    
    ufCredor = "";
    // monta o endereço do credor
    enderecos = Dados.contabilidade.v1.enderecos
    camposEndereco = "municipio.nome,municipio.uf,municipio.estado.nome,logradouro.nome,logradouro.cep,bairro.nome,numero,credor.id,cep"
    criterioEndereco = "credor.id = $idCredor";
    cidadeCredor = "" ;
    bairroCredor = "";
    enderecoCredor = "" ;
    cepCredor = "";
    numeroCredor = "" ;
    percorrer(enderecos.busca(campos: camposEndereco , criterio:criterioEndereco)){ endereco -> 
      cidadeCredor = "" + endereco.municipio.nome;
      bairroCredor = "" + endereco.bairro.nome;
      enderecoCredor = "" + endereco.logradouro.nome;
      cepCredor = "" + endereco.cep;
      numeroCredor = "" + endereco.numero;
      ufCredor = "" + endereco?.municipio?.uf?:"";
    }
    
    // recursos da baixa da DE 
    
    recursosDespesaExtra =  Dados.contabilidade.v1.recursos.despesasExtras;
    camposRecursoDE = "recursoVinculo.valor,recursoVinculo.recurso.numero,recursoVinculo.recurso.descricao";
    criterioRecursoDE = "despesaExtra.id = $idDE";
    listaRecursosDE = [];
    percorrer(recursosDespesaExtra.busca(campos: camposRecursoDE, criterio:criterioRecursoDE)){recursosDespesaExtra ->
      
      listaRecursosDE << [
        numeroRecursoDE : recursosDespesaExtra.recursoVinculo.recurso.numero ,
        descricaoRecursoDE : recursosDespesaExtra.recursoVinculo.recurso.descricao,
        valorRecursoDE : Numeros.arredonda(recursosDespesaExtra.recursoVinculo.valor,2)
      ]
    }
    
    
    // dados do pagamento da DE 
    
    pagamentoDespesaExtra =  Dados.contabilidade.v1.documentosPagamentos.despesasExtras;
    camposPagamentoDE = "contaBancariaEntidade.conta(numero, digito), contaBancariaEntidade.conta.banco(numeroBanco, nome), contaBancariaEntidade.conta.agencia(nome, numeroAgencia, digitoAgencia), documentoPagamento.identificadorContabil, documentoPagamento.numeroDocumento, pacote.transacaoFinanceiraExercicio.transacaoFinanceira.descricao";
    criterioPagamentoDE = "documentoPagamento.identificadorContabil = $idDE";
    percorrer(pagamentoDespesaExtra.busca(campos: camposPagamentoDE, criterio:criterioPagamentoDE)){pagamentoDespesaExtra ->
      bancoNumero = pagamentoDespesaExtra.contaBancariaEntidade.conta.banco.numeroBanco;
      bancoNome = pagamentoDespesaExtra.contaBancariaEntidade.conta.banco.nome;
      agenciaNumero = pagamentoDespesaExtra.contaBancariaEntidade.conta.agencia.numeroAgencia;
      agenciaDigito = pagamentoDespesaExtra.contaBancariaEntidade.conta.agencia.digitoAgencia;
      agenciaNome = pagamentoDespesaExtra.contaBancariaEntidade.conta.agencia.nome;
      contaNumero = pagamentoDespesaExtra.contaBancariaEntidade.conta.numero;
      contaDigito = pagamentoDespesaExtra.contaBancariaEntidade.conta.digito;
      transacao = pagamentoDespesaExtra.pacote.transacaoFinanceiraExercicio.transacaoFinanceira.descricao;
      numeroDocumento = pagamentoDespesaExtra.documentoPagamento.numeroDocumento;
    }
    
    /*PEGANDO DADOS PARA ASSINATURA*/
    // fonte de assinaturas
    fonteAssinaturas    = Dados.contabilidade.v1.assinatura;
    camposAssinatura    = "grupoConfiguracaoAssinatura(id,descricao),assinante(id,nome,cpfFormatado,funcao,complemento)"
    criteriosAssinantes = "entidade.id = $entidadeDE and grupoConfiguracaoAssinatura.descricao = '$assinatura'";
    ordenacaoAssinatura = "assinante.ordem asc"
    fonteAssinaturas    = fonteAssinaturas.busca(campos:camposAssinatura, criterio: criteriosAssinantes, ordenacao: ordenacaoAssinatura);
    listaAssinaturas    = [] 
    nome                = "";
    cpf                 = "";
    funcao              = "";
    complemento         = "";
    
    imprimir criteriosAssinantes;
    // lista de assinantes
    imprimir "começando assinaturas"
    percorrer(fonteAssinaturas){ assinatura ->         
      nome = assinatura.assinante.nome;
      cpf =  assinatura.assinante.cpfFormatado;
      funcao = assinatura.assinante.funcao;
      complemento =  assinatura.assinante.complemento;
      imprimir "NOME: $nome -> CPF: $cpf -> FUNCAO: $funcao -> COMPLEMENTO: $complemento";      	
      listaAssinaturas << [
        nome: assinatura.assinante.nome,
        cpf: assinatura.assinante.cpfFormatado,
        funcao: assinatura.assinante.funcao, 
        complemento: assinatura.assinante.complemento
      ];
    }
    /*FIM DAS ASSINATURAS*/  
    
    imprimir "$processo_desp - $ano_processo_desp"
    fonte.inserirLinha([
      exercicio : exercicio,
      numeroDespesaExtra : ""+numeroDE,
      processo_desp : processo_desp,
      ano_processo_desp : ano_processo_desp,
      valorDespesaExtra : valorDE,
      totalAnulacao : totalAnulacao,
      valorTotalDE : valorTotalDE,
      listaOrgaoUnidade : listaOrgaoUnidade,
      listaClassifDE : listaClassifDE,
      nomeCredor : nomeCredor,
      cpfCnpjCredor :  cpfCnpjCredor,
      descricaoCpfCnpjCredor : descricaoCpfCnpjCredor,
      inscricaoEstadualCredor : inscricaoEstadualCredor,
      cidadeCredor : cidadeCredor,
      bairroCredor : bairroCredor,
      enderecoCredor : enderecoCredor,
      cepCredor : cepCredor,
      numeroCredor : numeroCredor,
      ufCredor : ufCredor,
      dataDE : dataDE,
      dataBaixaDE : dataBaixaDE,
      listaLiquidacoesDE : listaLiquidacoesDE,
      totalLiquidacoes : totalLiquidacoes,
      especificacaoDE : especificacaoDE,
      listaComprovantesDE : listaComprovantesDE,
      listaRetencoesDE : listaRetencoesDE,
      totalComprovantes : totalComprovantes,
      totalRetencoes : totalRetencoes,
      liquidoAPagar : liquidoAPagar,
      bancoNumero : bancoNumero,
      bancoNome : bancoNome,
      agenciaNumero : agenciaNumero,
      agenciaDigito : agenciaDigito,
      agenciaNome : agenciaNome,
      contaNumero : contaNumero,
      contaDigito : contaDigito,
      transacao : transacao,
      numeroDocumento : numeroDocumento,
      contaGeral : contaGeral,
      contaBancoNome: contaBancoNome,
      listaRecursosDE : listaRecursosDE,
      listaAssinaturas: listaAssinaturas
    ]);  
  }
}

retornar fonte;