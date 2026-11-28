//DESENVOLVIDO POR: JOSÉ VITOR -- DATA:21/01/2019

//COMPONENTES
//utilitarios = Scripts.utilitarios_tesouraria_cloud.importar();
utilitarios = Scripts.util_tesouraria_cloud_custom.importar();

//INICIO DEFINIÇÃO DO ESQUEMA 
esquema = [
  numeroPacote: Esquema.caracter,
  anoPacote: Esquema.caracter,
  dataPacote: Esquema.caracter,
  bancoEntidade: Esquema.caracter,
  bancoNomeEntidade: Esquema.caracter,
  agenciaEntidade: Esquema.caracter,
  agenciaNomeEntidade: Esquema.caracter,
  agenciaDigitoEntidade: Esquema.caracter,
  contaEntidade: Esquema.caracter,
  digitoEntidade: Esquema.caracter,
  tipoDoc: Esquema.caracter,
  numero: Esquema.caracter,
  numeroEmp: Esquema.caracter,
  dotacao_classif: Esquema.caracter,
  recursoNumero: Esquema.caracter,
  recursoDescricao: Esquema.caracter,
  tipoCredor: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  cpfCnpjCredor: Esquema.caracter,
  especificacao: Esquema.caracter,
  bancoCredor: Esquema.caracter,
  bancoNomeCredor: Esquema.caracter,
  agenciaCredor: Esquema.caracter,
  agenciaNomeCredor: Esquema.caracter,
  agenciaDigitoCredor: Esquema.caracter,
  contaCredor: Esquema.caracter,
  digitoCredor: Esquema.caracter,
  transacao: Esquema.caracter,
  numeroDocumento: Esquema.caracter,
  valor: Esquema.numero,
  totalItens: Esquema.numero,
  valorTotal: Esquema.numero,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ]))
];

// FONTE DINAMICA
fonte = Dados.dinamico.v2.novo(esquema);

//PARÂMETROS
listaIdsPacotes = parametros.id.selecionados.valor;
numeroPacote = parametros.numeroPacote.selecionados.valor?:nulo;
exercicio = parametros.exercicio.valor?:nulo;

entidade  = parametros.entidade.valor?:nulo;
assinatura = parametros.assinatura?.valor?:"PAGAMENTO";

imprimir "numeroPacote : $numeroPacote exercicio: $exercicio entidade: $entidade assinatura: $assinatura"
imprimir "listaIdsPacotes: $listaIdsPacotes"
// INICIO DA VERIFICAÇÃO SE É AMBIENTE OU NÃO
ehValido = true;
ehAmbienteSistema = true;
// vamos criar o criterio com base nessa condição.
se(Integer.valueOf(listaIdsPacotes[0]) == 0){
  ehAmbienteSistema = false; // informo se a nota  é de ambiente do sistema ou não.
  // verifica se os parâmeros estão preenchidos.
  se(numeroPacote == nulo || exercicio == 0 || entidade == nulo){
    ehValido = false;
    suspender("Algum parâmetro não foi preenchido")
  }senao{
    exercicio = Dados.contabilidade.v1.loa.busca(criterio: "id = $exercicio", campos: "exercicio.ano", primeiro:true).exercicio?.ano?:0;
    numeroPacote = numeroPacote.unique();
    numeroPacote	= numeroPacote.join(",");
  }
}senao{
  listaIdsPacotes = listaIdsPacotes.join(",");
  pacotesPagamentos = Dados.contabilidade.v1.pacotesPagamentos.busca(criterio: "id in ($listaIdsPacotes)",campos: "exercicio(ano), entidade.id", primeiro: true)
  se(!pacotesPagamentos){
    suspender("Pacote não encontrado!")
  }
  exercicio = pacotesPagamentos.exercicio.ano
  entidade = pacotesPagamentos.entidade.id
}

// MAPAS / LISTAS / VARIAVEIS / CONFIGs
mapaPagEmp = [:];
mapaDespEx = [:];
mapaPrincipal = [:];

listaIDEmp = "";
listaIDDespEx = "";
totalItensPag = 0;
totalItensDesp = 0;
valorTotal = 0;
municipio = "";
entidadeCnpj = "";
dataPacote = "";

listaPagamentos = [];

configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
   
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);


//INICIO DA FONTE DE ASSINATURA
fonteAssinaturas    = Dados.contabilidade.v1.assinatura;
camposAssinatura    = "grupoConfiguracaoAssinatura(id,descricao),assinante(id,nome,cpfFormatado,funcao,complemento)"
criteriosAssinantes = "entidade.id = $entidade and grupoConfiguracaoAssinatura.descricao = '$assinatura'";
ordenacaoAssinatura = "assinante.ordem asc"
fonteAssinaturas    = fonteAssinaturas.busca(campos:camposAssinatura, criterio: criteriosAssinantes, ordenacao: ordenacaoAssinatura);
listaAssinaturas    = [] 
nome                = "";
cpf                 = "";
funcao              = "";
complemento         = "";

//INICIO DO PREENCHIMENTO DA LISTA DE ASSINATURAS
percorrer(fonteAssinaturas){ assinatura ->         
  nome = assinatura.assinante.nome;
  cpf =  assinatura.assinante.cpfFormatado;
  funcao = assinatura.assinante.funcao;
  complemento =  assinatura.assinante.complemento;
  
  listaAssinaturas << [
    nome: assinatura.assinante.nome,
    cpf: assinatura.assinante.cpfFormatado,
    funcao: assinatura.assinante.funcao, 
    complemento: assinatura.assinante.complemento
  ];
}
imprimir "------------------------------------------";
imprimir "Lista de Assinatura: " + listaAssinaturas;

//INICIO DA FONTE DE DOCUMENTOSPAGAMENTOS.EMPENHOS
pacotesEmpenhos = [:]
camposDocEmp = "documentoPagamento.identificadorContabil, pacote(numero, data, exercicio.ano)";
se(!ehAmbienteSistema){
  criteriosDocEmp = "pacote.entidade.id = $entidade and pacote.exercicio.ano = $exercicio and pacote.numero in ($numeroPacote)";
}senao{
  criteriosDocEmp = "pacote.id in ($listaIdsPacotes)";
}
imprimir "Critérios DocPag: " + criteriosDocEmp;

docEmp = Dados.contabilidade.v1.documentosPagamentos.empenhos;
docEmp = docEmp.busca(campos: camposDocEmp, criterio: criteriosDocEmp);

//INICIO DO PREENCHIMENTO DA LISTA DE ID DE EMPENHOS
percorrer(docEmp){ docEmp ->
  se(listaIDEmp == ""){
    listaIDEmp = docEmp.documentoPagamento.identificadorContabil;
  }senao{
    listaIDEmp += ", " + docEmp.documentoPagamento.identificadorContabil;
  }
  
  pacotesEmpenhos[[idEmp: docEmp.documentoPagamento.identificadorContabil]] = [numero: docEmp.pacote.numero, data: docEmp.pacote.data.formatar("dd/MM/yyyy"), ano: docEmp.pacote.exercicio.ano]
}

imprimir "------------------------------------------";
imprimir "Lista ID Empenhos: " + listaIDEmp;

se(listaIDEmp == ""){
  ehValido = false;
}senao{
  ehValido = true;
}
//INICIO DA FONTE DE PAGAMENTOSVINCULOSLIQUIDACOES
se(ehValido){
  pagEmpenhos = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
  camposPagEmp = "pagamento(id, data, valorTotalPagamento)";
  camposPagEmp += ", liquidacao.numeroCadastro.numero, liquidacao.especificacao, liquidacao.empenho.especificacao";
  camposPagEmp += ", pagamento.empenho.numeroCadastro.numero, pagamento.empenho.credor.nome, pagamento.empenho.data";
  camposPagEmp += ", pagamento.baixa.contaBancariaEntidade.conta.banco.numeroBanco, pagamento.baixa.contaBancariaCredor.conta.banco.numeroBanco, pagamento.baixa.contaBancariaEntidade.conta.banco.nome, pagamento.baixa.contaBancariaCredor.conta.banco.nome";
  camposPagEmp += ", pagamento.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia, pagamento.baixa.contaBancariaCredor.conta.agencia.numeroAgencia, pagamento.baixa.contaBancariaEntidade.conta.agencia.nome, pagamento.baixa.contaBancariaCredor.conta.agencia.nome, pagamento.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia, pagamento.baixa.contaBancariaCredor.conta.agencia.digitoAgencia";
  camposPagEmp += ", pagamento.baixa.contaBancariaEntidade.conta(numero, digito)";
  camposPagEmp += ", pagamento.baixa.contaBancariaCredor.conta(numero, digito)";
  camposPagEmp += ", pagamento.baixa.transacaoFinanceiraExercicio.transacaoFinanceira.descricao, pagamento.baixa.numeroDocumento";
  camposPagEmp += ", pagamento.empenho.credor.credorJuridica.pessoaJuridica.cnpj, pagamento.empenho.credor.credorFisica.pessoaFisica.cpf, pagamento.empenho.credor.tipo";
  camposPagEmp += ", pagamento.empenho.recursoVinculo.recurso(numero, descricao) ";
  camposPagEmp += ", pagamento.empenho.despesa.organograma.numero, pagamento.empenho.natureza.numero, pagamento.empenho.despesa.funcao.numero, pagamento.empenho.despesa.subfuncao.numero, pagamento.empenho.despesa.programa.numero, pagamento.empenho.despesa.acao.numero";
  camposPagEmp += ", entidade(cnpj, nome, id), liquidacao.exercicio.ano, pagamento.empenho.exercicio.ano";
  criteriosPagEmp = "pagamento.id in ($listaIDEmp)";
  imprimir "Critérios PagEmp: " + criteriosPagEmp;
  pagEmpenhos = pagEmpenhos.busca(campos: camposPagEmp, criterio: criteriosPagEmp);
  
  //INICIO DO PREENCHIMENTO DO MAPA DE PAGAMENTOS
  percorrer(pagEmpenhos){ pagEmp ->
    
    totalItensPag += 1; 
    valorTotal = pagEmp.pagamento.valorTotalPagamento;
    valor = pagEmp.pagamento.valorTotalPagamento;
    
    organograma = utilitarios.formatarCampo(mascaraOrganograma, (""+pagEmp.pagamento.empenho.despesa.organograma.numero));
    natureza = "0.0.00.00.00.00.00.00";
    se((""+pagEmp.pagamento.empenho.natureza.numero).tamanho > 0){
      natureza = (""+pagEmp.pagamento.empenho.natureza.numero);
      natureza = Caracteres.subTexto(natureza,0,1) + "." + 
        Caracteres.subTexto(natureza,1,1) + "." + 
        Caracteres.subTexto(natureza,2,2) + "." + 
        Caracteres.subTexto(natureza,4,2) + "." + 
        Caracteres.subTexto(natureza,6,2) + "." + 
        Caracteres.subTexto(natureza,8,2) + "." + 
        Caracteres.subTexto(natureza,10,2) + "." + 
        Caracteres.subTexto(natureza,12,2)
    }
    recurso = utilitarios.formatarCampo(mascaraRecurso,(""+pagEmp.pagamento.empenho.recursoVinculo.recurso.numero));
    
    funcao = ("00"+pagEmp.pagamento.empenho.despesa.funcao.numero).direita(2);
    subfuncao = ("000" + pagEmp.pagamento.empenho.despesa.subfuncao.numero).direita(3);
    programa = ("0000"+pagEmp.pagamento.empenho.despesa.programa.numero).direita(4);
    acao= (""+pagEmp.pagamento.empenho.despesa.acao.numero).subTexto(0,1) + "." + (""+pagEmp.pagamento.empenho.despesa.acao.numero).subTexto(1,3);
    
    numeroDotacao = "$organograma.$funcao.$subfuncao.$programa.$acao.$natureza.$recurso";
    
    chavePagEmp = [
      pagamentoID : pagEmp.pagamento.id
    ];
    mapaPagEmp[chavePagEmp] = [
      tipoDoc: "Empenho",
      numeroLiquidacao: pagEmp.liquidacao.numeroCadastro.numero + "/" + pagEmp.liquidacao.exercicio.ano,
      dataEmissao: pagEmp.pagamento.data.formatar("dd/MM/yyyy"),
      numeroEmp: pagEmp.pagamento.empenho.numeroCadastro.numero + "/" + pagEmp.pagamento.empenho.exercicio.ano,
      dotacao: numeroDotacao,
      recursoNumero: pagEmp.pagamento.empenho.recursoVinculo.recurso.numero,
      recursoDescricao: pagEmp.pagamento.empenho.recursoVinculo.recurso.descricao,
      tipoCredor: pagEmp.pagamento.empenho.credor.tipo,
      nomeCredor: pagEmp.pagamento.empenho.credor.nome,
      cpfCnpjCredor: pagEmp.pagamento.empenho.credor.credorFisica?.pessoaFisica?.cpf?:pagEmp.pagamento.empenho.credor.credorJuridica.pessoaJuridica.cnpj,
      especificacao: pagEmp.liquidacao.especificacao?:pagEmp.liquidacao.empenho.especificacao,
      bancoEntidade: pagEmp.pagamento.baixa.contaBancariaEntidade.conta.banco.numeroBanco,
      bancoNomeEntidade: pagEmp.pagamento.baixa.contaBancariaEntidade.conta.banco.nome,
      agenciaEntidade: pagEmp.pagamento.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia,
      agenciaNomeEntidade: pagEmp.pagamento.baixa.contaBancariaEntidade.conta.agencia.nome,
      agenciaDigitoEntidade: pagEmp.pagamento.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia,
      contaEntidade: pagEmp.pagamento.baixa.contaBancariaEntidade.conta.numero,
      digitoEntidade: pagEmp.pagamento.baixa.contaBancariaEntidade.conta.digito,
      bancoCredor: pagEmp.pagamento.baixa.contaBancariaCredor.conta.banco.numeroBanco,
      bancoNomeCredor: pagEmp.pagamento.baixa.contaBancariaCredor.conta.banco.nome,
      agenciaCredor: pagEmp.pagamento.baixa.contaBancariaCredor.conta.agencia.numeroAgencia,
      agenciaNomeCredor: pagEmp.pagamento.baixa.contaBancariaCredor.conta.agencia.nome,
      agenciaDigitoCredor: pagEmp.pagamento.baixa.contaBancariaCredor.conta.agencia.digitoAgencia,
      contaCredor: pagEmp.pagamento.baixa.contaBancariaCredor.conta.numero,
      digitoCredor: pagEmp.pagamento.baixa.contaBancariaCredor.conta.digito,
      transacao: pagEmp.pagamento.baixa.transacaoFinanceiraExercicio.transacaoFinanceira.descricao,
      numeroDocumento: pagEmp.pagamento.baixa.numeroDocumento,
      valor: valor
    ];
  }
}

imprimir "Mapa Pagamentos Empenhos: " + mapaPagEmp;
imprimir "------------------------------------------";

//INICIO DA FONTE DE DOCUMENTOSPAGAMENTOS.DESPESASEXTRAS
pacotesDespesas = [:]
camposDocEmp = "documentoPagamento.identificadorContabil, pacote(numero, data, exercicio.ano)";
se(!ehAmbienteSistema){
  criteriosDocEmp = "pacote.entidade.id = $entidade and pacote.exercicio.ano = $exercicio and pacote.numero in ($numeroPacote)";
}senao{
  criteriosDocEmp = "pacote.id in ($listaIdsPacotes)";
}

imprimir "Critérios DocPag: " + criteriosDocEmp;
docDespExp = Dados.contabilidade.v1.documentosPagamentos.despesasExtras;
docDespExp = docDespExp.busca(campos: camposDocEmp, criterio: criteriosDocEmp);

//INICIO DO PREENCHIMENTO DA LISTA DE ID DE EMPENHOS
percorrer(docDespExp){ docDespExp ->
  se(listaIDDespEx == ""){
    listaIDDespEx = docDespExp.documentoPagamento.identificadorContabil;
  }senao{
    listaIDDespEx += ", " + docDespExp.documentoPagamento.identificadorContabil;
  }
  pacotesDespesas[[idDesp: docDespExp.documentoPagamento.identificadorContabil]] = [numero: docDespExp.pacote.numero, data: docDespExp.pacote.data.formatar("dd/MM/yyyy"), ano: docDespExp.pacote.exercicio.ano]
}

imprimir "Lista ID Despesas Extras: " + listaIDDespEx;

se(listaIDDespEx == ""){
  ehValido = false;
}senao{
  ehValido = true;
}
//INICIO DA FONTE DE DESPESASEXTRAS
se(ehValido){
  despExtras = Dados.contabilidade.v1.recursos.classificacoesDespesasExtras;
  camposDespExtras = "classificacaoDespesaExtra.despesaExtra(id, data, valor, especificacao, numeroCadastro.numero)";
  camposDespExtras += ", classificacaoDespesaExtra.despesaExtra.credor.nome, classificacaoDespesaExtra.despesaExtra.credor.tipo";
  camposDespExtras += ", classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.banco.numeroBanco, classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaCredor.conta.banco.numeroBanco, classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.banco.nome, classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaCredor.conta.banco.nome";
  camposDespExtras += ", classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia, classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaCredor.conta.agencia.numeroAgencia, classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.nome, classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaCredor.conta.agencia.nome, classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia, classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaCredor.conta.agencia.digitoAgencia";
  camposDespExtras += ", classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta(numero, digito)";
  camposDespExtras += ", classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaCredor.conta(numero, digito)";
  camposDespExtras += ", classificacaoDespesaExtra.despesaExtra.baixa.transacaoFinanceiraExercicio.transacaoFinanceira.descricao, classificacaoDespesaExtra.despesaExtra.baixa.numeroDocumento";
  camposDespExtras += ", classificacaoDespesaExtra.retencao.descricao";
  camposDespExtras += ", recursoVinculo.recurso(numero,descricao)";
  camposDespExtras += ", classificacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf, classificacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj, classificacaoDespesaExtra.despesaExtra.exercicio.ano";
  criteriosDespExtras = "classificacaoDespesaExtra.despesaExtra.id in ($listaIDDespEx)";
  imprimir "Critérios DespExtra: " + criteriosDespExtras;
  despExtras = despExtras.busca(campos: camposDespExtras, criterio: criteriosDespExtras);
  
  //INICIO DO PREENCHIMENTO DO MAPA PAGAMENTOS
  percorrer(despExtras){ despExtra ->
    
    totalItensDesp += 1;
    valorTotal += despExtra.classificacaoDespesaExtra.despesaExtra.valor;
    valor = despExtra.classificacaoDespesaExtra.despesaExtra.valor;
    
    chaveDespEx = [
      despExID : despExtra.classificacaoDespesaExtra.despesaExtra.id
    ];
    mapaDespEx[chaveDespEx] = [
      tipoDoc: "Despesa Extra",
      numeroDespesa: despExtra.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero + "/" + despExtra.classificacaoDespesaExtra.despesaExtra.exercicio.ano,
      dataEmissao: despExtra.classificacaoDespesaExtra.despesaExtra.data.formatar("dd/MM/yyyy"),
      numeroEmp: "",
      classificacao: despExtra.classificacaoDespesaExtra.retencao.descricao,
      recursoNumero: despExtra.recursoVinculo.recurso.numero,
      recursoDescricao: despExtra.recursoVinculo.recurso.descricao,
      tipoCredor: despExtra.classificacaoDespesaExtra.despesaExtra.credor.tipo,
      nomeCredor: despExtra.classificacaoDespesaExtra.despesaExtra.credor.nome,
      cpfCnpjCredor: despExtra.classificacaoDespesaExtra.despesaExtra.credor?.credorFisica?.pessoaFisica?.cpf?:despExtra.classificacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj,
      especificacao: despExtra.classificacaoDespesaExtra.despesaExtra.especificacao,
      bancoEntidade: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.banco.numeroBanco,
      bancoNomeEntidade: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.banco.nome,
      agenciaEntidade: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia,
      agenciaNomeEntidade: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.nome,
      agenciaDigitoEntidade: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia,
      contaEntidade: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.numero,
      digitoEntidade: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.digito,
      bancoCredor: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaCredor.conta.banco.numeroBanco,
      bancoNomeCredor: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaCredor.conta.banco.nome,
      agenciaCredor: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaCredor.conta.agencia.numeroAgencia,
      agenciaNomeCredor: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaCredor.conta.agencia.nome,
      agenciaDigitoCredor: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaCredor.conta.agencia.digitoAgencia,
      contaCredor: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaCredor.conta.numero,
      digitoCredor: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaCredor.conta.digito,
      transacao: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.transacaoFinanceiraExercicio.transacaoFinanceira.descricao,
      numeroDocumento: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.numeroDocumento,
      valor: valor
    ];
  }
}

imprimir "------------------------------------------";
imprimir "Mapa Despesas Extras: " + mapaDespEx;

totalItens = totalItensPag + totalItensDesp;
//INICIO DO PREENCHIMENTO DA FONTE COM O MAPA DE PAGAMENTO DE EMPENHO
mapaPagEmp.each{ k, v ->
  pacote = pacotesEmpenhos[[idEmp: k.pagamentoID]]
  fonte.inserirLinha([
    numeroPacote: pacote.numero,
    anoPacote: pacote.ano,
    tipoDoc: v.tipoDoc,
    numero: v.numeroLiquidacao,
    numeroEmp: v.numeroEmp,
    dataPacote: pacote.data,
    bancoEntidade: v.bancoEntidade,
    bancoNomeEntidade: v.bancoNomeEntidade,
    agenciaEntidade: v.agenciaEntidade,
    agenciaNomeEntidade: v.agenciaNomeEntidade,
    agenciaDigitoEntidade: v.agenciaDigitoEntidade,
    contaEntidade: v.contaEntidade,
    digitoEntidade: v.digitoEntidade,
    dotacao_classif: v.dotacao,
    recursoNumero: v.recursoNumero,
    recursoDescricao: v.recursoDescricao,
    tipoCredor: v.tipoCredor,
    nomeCredor: v.nomeCredor,
    cpfCnpjCredor: v.cpfCnpjCredor,
    especificacao: v.especificacao,
    bancoCredor: v.bancoCredor,
    bancoNomeCredor: v.bancoNomeCredor,
    agenciaCredor: v.agenciaCredor,
    agenciaNomeCredor: v.agenciaNomeCredor,
    agenciaDigitoCredor: v.agenciaDigitoCredor,
    contaCredor: v.contaCredor,
    digitoCredor: v.digitoCredor,
    transacao: v.transacao,
    numeroDocumento: v.numeroDocumento,
    valor: v.valor,
    totalItens: totalItens,
    valorTotal: valorTotal,
    listaAssinaturas: listaAssinaturas,
  ]);
}

//INICIO DO PREENCHIMENTO DA FONTE COM O MAPA DE DESPESA EXTRA
mapaDespEx.each{ k, v ->
  pacote = pacotesDespesas[[idDesp: k.despExID]]
  fonte.inserirLinha([
    numeroPacote: pacote.numero,
    anoPacote: pacote.ano,
    tipoDoc: v.tipoDoc,
    numero: v.numeroDespesa,
    numeroEmp: v.numeroEmp,
    dataPacote: pacote.data,
    bancoEntidade: v.bancoEntidade,
    bancoNomeEntidade: v.bancoNomeEntidade,
    agenciaEntidade: v.agenciaEntidade,
    agenciaNomeEntidade: v.agenciaNomeEntidade,
    agenciaDigitoEntidade: v.agenciaDigitoEntidade,
    contaEntidade: v.contaEntidade,
    digitoEntidade: v.digitoEntidade,
    dotacao_classif: v.classificacao,
    recursoNumero: v.recursoNumero,
    recursoDescricao: v.recursoDescricao,
    tipoCredor: v.tipoCredor,
    nomeCredor: v.nomeCredor,
    cpfCnpjCredor: v.cpfCnpjCredor,
    especificacao: v.especificacao,
    bancoCredor: v.bancoCredor,
    bancoNomeCredor: v.bancoNomeCredor,
    agenciaCredor: v.agenciaCredor,
    agenciaNomeCredor: v.agenciaNomeCredor,
    agenciaDigitoCredor: v.agenciaDigitoCredor,
    contaCredor: v.contaCredor,
    digitoCredor: v.digitoCredor,
    transacao: v.transacao,
    numeroDocumento: v.numeroDocumento,
    valor: v.valor,
    totalItens: totalItens,
    valorTotal: valorTotal,
    listaAssinaturas: listaAssinaturas,
  ]);
}

retornar fonte