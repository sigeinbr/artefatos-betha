// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

// esquema da fonte dinamica

esquema = [
  CNPJEnt: Esquema.caracter,
  nomeEnt: Esquema.caracter,
  numOrgao: Esquema.caracter,
  orgao: Esquema.caracter,        
  numPrograma: Esquema.caracter,
  programa: Esquema.caracter, 
  numAcao: Esquema.caracter,
  acao: Esquema.caracter,
  numNatureza: Esquema.caracter,
  natureza : Esquema.caracter,
  numRecurso: Esquema.caracter,
  recurso : Esquema.caracter,
  numFuncao: Esquema.caracter,
  numSubfuncao: Esquema.caracter,
  numEmpenho : Esquema.caracter,
  anoEmpenho : Esquema.caracter,
  valorEmpenho: Esquema.numero,
  valorAnulaEmpenho : Esquema.numero,
  numOrdem : Esquema.caracter,
  valorOrdem : Esquema.numero,
  anoOrdem : Esquema.caracter,
  dataPagamento : Esquema.data ,
  totalOrdemRet : Esquema.numero,
  totalComplemento: Esquema.numero,
  totalRetencoesLiquidacao : Esquema.numero,
  valorAnulaOrdem : Esquema.numero,
  totalEmpAnula : Esquema.numero,
  cpfCnpjCredor : Esquema.caracter,
  descricaoCpfCnpjCredor : Esquema.caracter,
  nomeCredor : Esquema.caracter,
  tipoCredor : Esquema.caracter,
  inscricaoEstadualCredor : Esquema.caracter,
  saldoAB : Esquema.numero,
  pagamentosAnt : Esquema.numero,
  retencoesAnt : Esquema.numero,
  cidadeCredor : Esquema.caracter,
  bairroCredor : Esquema.caracter,
  enderecoCredor : Esquema.caracter ,
  cepCredor : Esquema.caracter,
  numeroCredor : Esquema.caracter,
  ufCredor : Esquema.caracter,
  contaNumero : Esquema.caracter,
  contaDigito : Esquema.caracter,
  agenciaNumero : Esquema.caracter,
  agenciaDigito : Esquema.caracter,
  bancoNumero : Esquema.caracter,
  bancoNome : Esquema.caracter,
  especificacaoEmpenho : Esquema.caracter,  
  listaRetencoes : Esquema.lista(
    Esquema.objeto([
      descricao: Esquema.caracter,
      valor: Esquema.numero
    ])),   
  listaRetencoesPag:Esquema.lista(
    Esquema.objeto([
      descricao: Esquema.caracter,
      valor: Esquema.numero
    ])), 
  tipoRecursoEmpenho : Esquema.caracter,
  listaRecursosPagamento : Esquema.lista(
    Esquema.objeto([
      numeroRecurso: Esquema.caracter,
      descricaoRecurso: Esquema.caracter,
      valorRecurso: Esquema.numero
    ])),
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter,
      ordem: Esquema.numero
    ])),
  contaGeral : Esquema.caracter,
  bancoGeral : Esquema.caracter,
  numeroDocumentoBaixa  : Esquema.caracter,
  valorBaixa : Esquema.numero,
  numFuncional : Esquema.caracter,
  organogramaPaiNum : Esquema.caracter,
  organogramaPaiNome : Esquema.caracter,
  cnpjEntidade : Esquema.caracter,
  totalPagAnteriores : Esquema.numero,
  totalB : Esquema.numero,
  totalAB : Esquema.numero,
  siaficIdentificacao: Esquema.caracter
];
// criando a fonte dinamica

fonteDinamicaOrdemPagamento = Dados.dinamico.v2.novo(esquema);

// fim do esquema

//Parametros 
numEmpenho = "";
anoEmpenho = "";
valorEmpenho = 0.0;
valorOrdem = 0.0;

idsParametro = parametros.id.selecionados.valor;
entidade = parametros.entidade?.selecionado?.valor?:contextoExecucao.idEntidade;
exercicio = parametros.exercicio?.valor?:nulo;
numeroOrdem = parametros.numeroOrdem?.selecionados?.valor?:nulo;
dataIni = parametros.data?.valor?:nulo;
dataFim = parametros.dataFim?.valor?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:nulo;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

ehCadastro = true;
if(Integer.valueOf(idsParametro[0]) == 0){
  ehCadastro = false; // identifica se a nota é emitida a partir do cadastro ou não.
}

//ASSINTURA 
criterioRegex = ['NOTA DE PAG', 'PAG','ORDE']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                       						 ehCadastro, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)	

 //imprimir 'listaAssinaturas: ' + listaAssinaturas

if(ehCadastro == false){
  if(exercicio == nulo && (numeroOrdem == nulo || (dataIni == nulo || dataFim == nulo))){
    suspender("Para emissão deste relatório devem ser informados Exercício, o número de um ou mais pagamentos ou um intervalo de datas!");
  }else{
    if(numeroOrdem == nulo && (dataIni == nulo || dataFim == nulo)){
      suspender("Para emissão deste relatório devem ser informados Exercício, o número de um ou mais pagamentos ou um intervalo de datas!");
    }
  }
}


fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
camposFontePag = "entidade(id), exercicio(ano), id, numeroCadastro(numero), data";

if(ehCadastro){
  
  idsParametro = idsParametro.toString().replace("[","").replace("]","");
  criterioFontePag = "id in ($idsParametro)"
  
  dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(campos: camposFontePag, 
                                                          criterio: criterioFontePag)
  for(itemPagamentosEmpenhos in dadosPagamentosEmpenhos){
    exercicio = itemPagamentosEmpenhos.exercicio.ano
    entidade = itemPagamentosEmpenhos.entidade.id
    dataFim = itemPagamentosEmpenhos.data.formatar('yyyy-MM-dd')
    break;
  }
  
}else{
  
  criterioFontePag = "exercicio.ano = $exercicio and entidade.id = $entidade"
  if(numeroOrdem != nulo){
    numeroOrdem = utilitarios.numeracaoDocumentosLotes(numeroOrdem)
    criterioFontePag += " and $numeroOrdem"
  }else{  
    dataIni = dataIni.formatar('yyyy-MM-dd')
    dataFim = dataFim.formatar('yyyy-MM-dd')
    criterioFontePag += " and data >= $dataIni and data <= $dataFim"
  }
  
}


// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
      // pegando as formatações das mascaras de configurações do sistema
      marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
marcaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

/*
FIM DOS COMPONENTES
*/
linha = [];

dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(campos: camposFontePag, criterio:criterioFontePag)

percorrer (dadosPagamentosEmpenhos) { itemPag ->
  
  numOrdemPag = itemPag.numeroCadastro.numero
  println "Número da Ordem de Pagamento: $numOrdemPag"
  
  pagamentos_emp = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
  
  camposFonte= "pagamento.empenho.natureza.descricao,"+
    "pagamento.empenho.natureza.numero,"+
    "pagamento.empenho.despesa.organograma.numero,"+
    "pagamento.empenho.despesa.funcao.numero,"+
    "pagamento.empenho.despesa.subfuncao.numero,"+
    "pagamento.empenho.despesa.programa.numero,"+
    "pagamento.empenho.despesa.acao.numero,"+
    "pagamento.empenho.despesa.natureza.numero,"+
    "pagamento.empenho.recursoVinculo.recurso.numero,"+    
    "pagamento.empenho.despesa.organograma.descricao,"+
    "pagamento.empenho.despesa.organograma.organogramaPai.descricao,"+
    "pagamento.empenho.despesa.organograma.organogramaPai.numero,"+
    "pagamento.empenho.despesa.programa.descricao,"+
    "pagamento.empenho.despesa.acao.descricao,"+
    "pagamento.empenho.despesa.natureza.descricao,"+
    "pagamento.empenho.recursoVinculo.recurso.descricao,"+
    "pagamento.baixa.numeroDocumento,"+
    "pagamento.numeroCadastro.numero,"+
    "pagamento.exercicio.ano,"+
    "pagamento.entidade.id," +
    "pagamento.entidade.nome," +
    "pagamento.entidade.cnpj," +
    "pagamento.data," +
    "liquidacao.id,"+
    "liquidacao.numeroCadastro.numero,"+
    "pagamento.empenho.numeroCadastro.numero,"+
    "pagamento.empenho.valor,"+
    "pagamento.id,"+
    "pagamento.empenho.id,"+
    "valor,"+
    "pagamento.empenho.credor.id," + 
    "pagamento.empenho.credor.nome," + 
    "pagamento.empenho.credor.tipo," + 
    "pagamento.empenho.credor.inscricaoEstadual," + 
    "pagamento.empenho.credor.credorJuridica.pessoaJuridica.cnpj," + 
    "pagamento.empenho.credor.credorFisica.pessoaFisica.cpf,"  + 
    "pagamento.empenho.especificacao," + 
    "liquidacao.especificacao," + 
    "pagamento.empenho.recursoVinculo.recurso.tipo," + 
    "pagamento.baixa.contaBancariaEntidade.conta.numero," + 
    "pagamento.baixa.contaBancariaEntidade.conta.banco.numeroBanco," + 
    "pagamento.baixa.contaBancariaCredor.conta.numero,"  + 
    "pagamento.baixa.contaBancariaEntidade.conta.digito," + 
    "pagamento.baixa.contaBancariaCredor.conta.banco.numeroBanco," + 
    "pagamento.baixa.contaBancariaCredor.conta.banco.nome," + 
    "pagamento.baixa.contaBancariaEntidade.conta.banco.nome," + 
    "pagamento.baixa.numeroDocumento," + 
    "pagamento.baixa.valor,"+
    "pagamento.empenho.recursoVinculoDetalhamento.recurso.tipo,"+
    "pagamento.empenho.recursoVinculoDetalhamento.recurso.descricao,"+
    "pagamento.empenho.recursoVinculoDetalhamento.recurso.numero,";
  camposFonte +=  "pagamento.empenho.identificador,pagamento.empenho.credor(id,nome,tipo,inscricaoEstadual),"
  camposFonte +=  "pagamento.empenho.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposFonte +=  "pagamento.empenho.credor.credorJuridica.pessoaJuridica.cnpj,"
  camposFonte +=  "pagamento.empenho.precatorio.credor(id,nome,tipo,inscricaoEstadual),"
  camposFonte +=  "pagamento.empenho.precatorio.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposFonte +=  "pagamento.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj,"
  camposFonte +=  "pagamento.empenho.divida.credor(id,nome,tipo,inscricaoEstadual),"
  camposFonte +=  "pagamento.empenho.divida.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposFonte +=  "pagamento.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj,"
  camposFonte +=  "pagamento.empenho.diaria.credor(id,nome,tipo,inscricaoEstadual),"
  camposFonte +=  "pagamento.empenho.diaria.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposFonte +=  "pagamento.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj, "
  camposFonte +=  "pagamento.entidade.nome, "
  camposFonte +=  "pagamento.entidade.cnpj, "  
  camposFonte +=  "pagamento.exercicio.ano,pagamento.entidade.id,"
  camposFonte +=  "pagamento.restoPagar,pagamento.empenho.exercicio.ano";
  
  criterioFonte =  "pagamento.exercicio.ano = $exercicio and pagamento.entidade.id = $entidade and pagamento.numeroCadastro.numero = $numOrdemPag"
  ordenacaoFonte = "pagamento.entidade.id, pagamento.exercicio.ano, pagamento.numeroCadastro.numero";
  
  exercicioAux = "";
  entidadeAux = "";
  idPagAnt = 0;

  percorrer(pagamentos_emp.busca(campos:camposFonte,criterio:criterioFonte,ordenacao:ordenacaoFonte)){ pagamentos_emp ->
    println "Liquidações encontradas: ${pagamentos_emp.liquidacao.numeroCadastro.numero}" 
    exercicioAux = pagamentos_emp.pagamento.exercicio.ano
    entidadeAux = pagamentos_emp.pagamento.entidade.id;
    
    
    // PEGANDO DADOS DO PAGAMENTO
    idEmpenho = pagamentos_emp.pagamento.empenho.id;
    nomeEnt      = pagamentos_emp.pagamento.entidade.nome; 
    CNPJEnt      = pagamentos_emp.pagamento.entidade.cnpj;
    idPagamento       = pagamentos_emp.pagamento.id;
    organogramaPaiNome    = pagamentos_emp.pagamento.empenho.despesa.organograma.organogramaPai.descricao;
    orgao             = pagamentos_emp.pagamento.empenho.despesa.organograma.descricao;
    programa        = pagamentos_emp.pagamento.empenho.despesa.programa.descricao;  
    acao          = pagamentos_emp.pagamento.empenho.despesa.acao.descricao;
    natureza        = pagamentos_emp.pagamento.empenho.natureza.descricao;
    recurso             = pagamentos_emp.pagamento?.empenho?.recursoVinculoDetalhamento?.recurso?.descricao?:pagamentos_emp.pagamento.empenho.recursoVinculo.recurso.descricao;
    numOrgao          = utilitarios.formatarCampo(marcaraOrganograma,pagamentos_emp.pagamento.empenho.despesa.organograma.numero);
    organogramaPaiNum   = utilitarios.formatarCampo(marcaraOrganograma,pagamentos_emp.pagamento.empenho.despesa.organograma.organogramaPai.numero);
    numPrograma       = pagamentos_emp.pagamento.empenho.despesa.programa.numero;
    numAcao         = pagamentos_emp.pagamento.empenho.despesa.acao.numero;
    numNatureza       = utilitarios.formatarCampo(marcaraNaturezaDespesa,pagamentos_emp.pagamento.empenho.natureza.numero);
    numRecurso       = pagamentos_emp.pagamento?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?utilitarios.formatarCampo(marcaraRecurso,pagamentos_emp.pagamento.empenho.recursoVinculoDetalhamento.recurso.numero):utilitarios.formatarCampo(marcaraRecurso,pagamentos_emp.pagamento.empenho.recursoVinculo.recurso.numero);
    numFuncao           = pagamentos_emp.pagamento.empenho.despesa.funcao.numero;
    numSubfuncao        = pagamentos_emp.pagamento.empenho.despesa.subfuncao.numero;
    numEmpenho        = ""+pagamentos_emp.pagamento.empenho.numeroCadastro.numero;
    anoEmpenho        = ""+pagamentos_emp.pagamento.empenho.exercicio.ano;
    valorEmpenho      = Numeros.arredonda(pagamentos_emp.pagamento.empenho.valor,2);
    valorOrdem        = Numeros.arredonda(pagamentos_emp.pagamento.baixa.valor,2); 
    dataPagamento     = pagamentos_emp.pagamento.data;
    numOrdem        = ""+pagamentos_emp.pagamento.numeroCadastro.numero;
    anoOrdem        = "" + pagamentos_emp.pagamento.exercicio.ano;
    tipoCredor        = pagamentos_emp.pagamento.empenho.credor.tipo;
    tipoRecursoEmpenho    = pagamentos_emp.pagamento.empenho?.recursoVinculoDetalhamento?.recurso?.tipo?:pagamentos_emp.pagamento.empenho.recursoVinculo.recurso.tipo;
    numeroDocumentoBaixa    = pagamentos_emp.pagamento.baixa.numeroDocumento;
    valorBaixa              = pagamentos_emp.pagamento.baixa.valor;
    numFuncional      = numFuncao + "." + numSubfuncao + "." + numAcao;
    cnpjEntidade      = utilitarios.formatacoesUtilitarias("CNPJ",pagamentos_emp.pagamento.entidade.cnpj);
    
    // VERIFICANDO SEGUNDO O IDENTIFICADOR DO EMPENHO, QUAL ARVORE EU TENHO QUE ACESSAR PARA PEGAR OS DADOS DO CREDOR
    idCredor = "";

    se(pagamentos_emp.pagamento.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA", "DIARIA"]){
      idCredor = pagamentos_emp.pagamento.empenho.credor.id;
      nomeCredor = pagamentos_emp.pagamento.empenho.credor.nome;
      se(pagamentos_emp.pagamento.empenho.credor.tipo == "FISICA"){ cpfCnpjCredor = pagamentos_emp.pagamento.empenho.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); descricaoCpfCnpjCredor = "CPF.:"; }senao{ cpfCnpjCredor = pagamentos_emp.pagamento.empenho.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor); descricaoCpfCnpjCredor = "CNPJ.:";}
    }senao{
      se(pagamentos_emp.pagamento.empenho.identificador in ["PRECATORIO"]){
          idCredor = pagamentos_emp.pagamento.empenho.precatorio.credor.id;
          nomeCredor = pagamentos_emp.pagamento.empenho.precatorio.credor.nome;
          se(pagamentos_emp.pagamento.empenho.precatorio.credor.tipo == "FISICA"){ cpfCnpjCredor = pagamentos_emp.pagamento.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); descricaoCpfCnpjCredor = "CPF.:";}senao{ cpfCnpjCredor = pagamentos_emp.pagamento.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor); descricaoCpfCnpjCredor = "CNPJ.:";}   
        }senao{
          se(pagamentos_emp.pagamento.empenho.identificador in ["DIVIDA"]){
            idCredor = pagamentos_emp.pagamento.empenho.divida.credor.id;
            nomeCredor = pagamentos_emp.pagamento.empenho.divida.credor.nome;
            se(pagamentos_emp.pagamento.empenho.divida.credor.tipo == "FISICA"){ cpfCnpjCredor = pagamentos_emp.pagamento.empenho.divida.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); descricaoCpfCnpjCredor = "CPF.:";}senao{ cpfCnpjCredor = pagamentos_emp.pagamento.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor); descricaoCpfCnpjCredor = "CNPJ.:";}          
          }
        }
      }
    
    
    // tipo do recurso do empenho
    se(tipoRecursoEmpenho == "ORDINARIO"){
      tipoRecursoEmpenho = "Ordinário";
    }senao{
      tipoRecursoEmpenho = "Vinculado";
    }
    // inscricao estadual
    if(pagamentos_emp.pagamento.empenho.credor.inscricaoEstadual){
      inscricaoEstadualCredor = "S/ Dados"
    }else{
      inscricaoEstadualCredor = pagamentos_emp.pagamento.empenho.credor.inscricaoEstadual;
    }
    
    especificacaoEmpenho = ""
    
    if(pagamentos_emp.liquidacao.especificacao){
      especificacaoEmpenho = pagamentos_emp.liquidacao.especificacao;
    }else{
      especificacaoEmpenho = pagamentos_emp.pagamento.empenho.especificacao;
    }
    // conta geral 
    contaGeral = "";
    bancoGeral = "";
    if(pagamentos_emp.pagamento.baixa.contaBancariaEntidade.conta.numero){
      contaGeral = pagamentos_emp.pagamento.baixa.contaBancariaEntidade.conta.numero
      if(pagamentos_emp.pagamento.baixa.contaBancariaEntidade.conta.digito){
        contaGeral += " - $pagamentos_emp.pagamento.baixa.contaBancariaEntidade.conta.digito";
      }
    }else{
      contaGeral = pagamentos_emp.pagamento.baixa.contaBancariaCredor.conta.numero
      if(pagamentos_emp.pagamento.baixa.contaBancariaCredor.conta.digito){
        contaGeral += " - $pagamentos_emp.pagamento.baixa.contaBancariaCredor.conta.digito";
      }   
    }
    // banco geral 
    bancoGeral = pagamentos_emp.pagamento.baixa.contaBancariaEntidade.conta.banco.nome;
    se(bancoGeral){
      bancoGeral = "$pagamentos_emp.pagamento.baixa.contaBancariaEntidade.conta.banco.numeroBanco - $pagamentos_emp.pagamento.baixa.contaBancariaEntidade.conta.banco.nome";
    }senao{
      bancoGeral = "$pagamentos_emp.pagamento.baixa.contaBancariaCredor.conta.banco.numeroBanco - $pagamentos_emp.pagamento.baixa.contaBancariaCredor.conta.banco.nome";
    }
    
    //empenhos.data.formatar('dd/MM/yyyy')
    
    //anulação da OP  
    anula_pagamentos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos; 
    camposFonteAnul = "id,pagamento.id, valorAnulacaoBaixa";
    criterioFonteAnul = "pagamento.id = $pagamentos_emp.pagamento.id";
    valorAnulaOrdem = 0.0;
    // PERCORRENDO ANULACOES DE PAGAMENTO
    percorrer(anula_pagamentos.busca(campos:camposFonteAnul,criterio:criterioFonteAnul)){ anula_pagamentos ->
      println "Anulação de pagamento: ${anula_pagamentos.valorAnulacaoBaixa} -- ${anula_pagamentos.id} - ${anula_pagamentos.pagamento.id}"
      valorAnulaOrdem = Numeros.arredonda((valorAnulaOrdem + anula_pagamentos.valorAnulacaoBaixa),2);
    } 
    // FIM DAS ANULAÇÕES
    
    //Anulação de empenhos
    anula_empenhos = Dados.contabilidade.v1.anulacoes.empenhos;
    camposFonteAnEmp = "empenho.id, anulacao.valor";
    criterioFonteAnEmp = "empenho.id = $pagamentos_emp.pagamento.empenho.id";
    valorAnulaEmpenho = 0.0;
    // PERCORRENDO ANULAÇÕES DE EMPENHOS
    percorrer(anula_empenhos.busca(campos:camposFonteAnEmp, criterio:criterioFonteAnEmp)){ anula_empenhos ->
      println "Anulação de empenhos: ${anula_empenhos.anulacao.valor}"
      valorAnulaEmpenho = valorAnulaEmpenho + Numeros.arredonda(anula_empenhos.anulacao.valor,2);
    }  
    
    // total do empenho - anulação
    totalEmpAnula = Numeros.arredonda((valorEmpenho - valorAnulaEmpenho),2);  
    
    // percorrer  as retenções DAS LIQUIDAÇÕES 
    ret_pagamentos = Dados.contabilidade.v1.retencoes.liquidacoes;
    camposFonteRet = "liquidacao.id,retencaoVinculo.valor,retencaoVinculo.retencaoExercicio.retencao.descricao,retencaoVinculo.retencaoExercicio.retencao.id";
    criterioFonteRet =  "liquidacao.id = $pagamentos_emp.liquidacao.id";
    
    if(pagamentos_emp.pagamento.id != idPagAnt){
      totalRetencoesLiquidacao = 0.0;  
      listaRetencoes = [];
    }
    idPagAnt = pagamentos_emp.pagamento.id
    // cria lista de retencoes   
    
    mapaRetencaoLiq = [:];
    chaveRetencaoLiq = "";
    
    //PERCORRENDO RETENCOES DAS LIQUIDAÇÕES 
    percorrer(ret_pagamentos.busca(campos:camposFonteRet,criterio:criterioFonteRet)){ retLiq ->
      println "Retenção de liquidação: ${retLiq.retencaoVinculo.retencaoExercicio.retencao.descricao} - ${retLiq.retencaoVinculo.valor}"
    //   println JSON.escrever([tipo: "RETENCAO_LIQUIDACAO", "conteudo" : JSON.escrever(retLiq)])
      chaveRetencaoLiq = retLiq.retencaoVinculo.retencaoExercicio.retencao.id+"-"+retLiq.liquidacao.id
      mapaRetencaoLiq[chaveRetencaoLiq] = [ idLiquidacao: retLiq.liquidacao.id, descricao: retLiq.retencaoVinculo.retencaoExercicio.retencao.descricao, valor: retLiq.retencaoVinculo.valor ]

    } // fechando retenção da Liquidação 
        
    for(item in mapaRetencaoLiq.values().idLiquidacao.unique().collate(100)){
      Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes.busca(campos: "retencaoVinculo.vinculoOrigem.valor,retencaoVinculo(retencaoExercicio(retencao(id, descricao))), anulacao(liquidacao(id), anulacao(valor))", criterio: "anulacao.liquidacao.id in (${item.join(',')})").each{ itemLiquidacoes ->        
        println "Anulação de retenção de liquidação: ${itemLiquidacoes.retencaoVinculo.retencaoExercicio.retencao.descricao} -- ${itemLiquidacoes.retencaoVinculo.vinculoOrigem.valor}"
        // println JSON.escrever([tipo: "RETENCAO_LIQUIDACAO_ANL", "conteudo" : JSON.escrever(itemLiquidacoes)])
        // mapaRetencaoLiq[itemLiquidacoes.retencaoVinculo.retencaoExercicio.retencao.id+"-"+itemLiquidacoes.anulacao.liquidacao.id]["valor"] -= itemLiquidacoes.anulacao?.anulacao?.valor?:0.0
        mapaRetencaoLiq[itemLiquidacoes.retencaoVinculo.retencaoExercicio.retencao.id+"-"+itemLiquidacoes.anulacao.liquidacao.id]["valor"] -= itemLiquidacoes?.retencaoVinculo?.vinculoOrigem?.valor ?:0        
      }
    }
    
    for(map in mapaRetencaoLiq){
      totalRetencoesLiquidacao += map.value.valor?:0.0
      if(map.value.valor != 0.00){
        listaRetencoes << [
          descricao: map.value.descricao,
          valor: Numeros.arredonda((map.value.valor),2)
        ]   
      }
    }
    // println JSON.escrever([tipo: "LISTA_RETENCOES", "conteudo" : JSON.escrever(listaRetencoes)])
    
    // percorrer  as retenções do pagamento 
    retencaopagamentos = Dados.contabilidade.v1.retencoes.pagamentos;
    camposFonteRetPag = "pagamento(valorTotalRetencao,id),retencaoVinculo.valor,retencaoVinculo.retencaoExercicio.retencao.descricao, retencaoVinculo.retencaoExercicio.retencao.id";
    criterioFonteRetPag =  "pagamento.id = $pagamentos_emp.pagamento.id";
    //totalRetencoesPagamentos = 0.0;  
    // cria lista de retencoes 
    listaRetencoesPagamento = [];
    listaRetencoesPag = [];
    
    mapaRetencaoPag = [:];
    chaveRetencaoPag = "";
    
    //PERCORRENDO RETENCOES DOS PAGAMENTOS 
    percorrer(retencaopagamentos.busca(campos:camposFonteRetPag,criterio:criterioFonteRetPag)){ retPag ->
      println "Retenção de pagamento: ${retPag.retencaoVinculo.retencaoExercicio.retencao.descricao} - ${retPag.retencaoVinculo.valor}"
      listaRetencoesPagamento << [
        descricao: retPag.retencaoVinculo.retencaoExercicio.retencao.descricao,
        valor: Numeros.arredonda(retPag.retencaoVinculo.valor,2)
      ]
      
      chaveRetencaoPag = retPag.retencaoVinculo.retencaoExercicio.retencao.id+"-"+retPag.pagamento.id
      mapaRetencaoPag[chaveRetencaoPag] = [ idPagamento: retPag.pagamento.id, descricao: retPag.retencaoVinculo.retencaoExercicio.retencao.descricao, valor: retPag.retencaoVinculo.valor ]

    }

    for(item in mapaRetencaoPag.values().idPagamento.unique().collate(100)){
      Dados.contabilidade.v1.retencoes.anulacoes.pagamentos.busca(campos: "retencaoVinculo(retencaoExercicio(retencao(id, descricao))), anulacao(pagamento(id), anulacao(valor))", criterio: "anulacao.pagamento.id in (${item.join(',')})").each{ itemPagamentos ->
        println "Anulação de retenção de pagamento: ${itemPagamentos.retencaoVinculo.retencaoExercicio.retencao.descricao} -- ${itemPagamentos.anulacao?.anulacao?.valor?:0}"
        // println JSON.escrever([tipo: "RETENCOES_PAGAMENTO_ANL", "conteudo" : JSON.escrever(itemPagamentos)])
        mapaRetencaoPag[itemPagamentos.retencaoVinculo.retencaoExercicio.retencao.id+"-"+itemPagamentos.anulacao.pagamento.id]["valor"] -= itemPagamentos.anulacao?.anulacao?.valor?:0.0
        
      }
    }

    for(map in mapaRetencaoPag){
      totalRetencoesLiquidacao += map.value.valor

      if(map.value.valor != 0.00){
        listaRetencoesPag << [
          descricao: map.value.descricao,
          valor: Numeros.arredonda((map.value.valor),2)
        ]   
      }
    }
    
    
    fonteComplementosEmpenhos = Dados.contabilidade.v1.complementosEmpenhos;
    filtroComplementosEmpenhos = "empenho.id = $pagamentos_emp.pagamento.empenho.id"    
    vlComplemento = 0.0
    dadosComplementosEmpenhos = fonteComplementosEmpenhos.busca(criterio: filtroComplementosEmpenhos, campos: "valor").each{ itemComplementosEmpenhos ->
      imprimir itemComplementosEmpenhos
      vlComplemento += itemComplementosEmpenhos.valor
    }
    
    totalEmpAnula += vlComplemento
    
    // valor da ordem de pagamento + retencoes
    totalOrdemRet = Numeros.arredonda(((totalRetencoesLiquidacao + valorOrdem) - valorAnulaOrdem),2);
    // saldo A-B
    saldoAB = 0.0;
    saldoAB = Numeros.arredonda((totalEmpAnula - totalOrdemRet),2);
    
    // monta o endereço do credor
    enderecos = Dados.contabilidade.v1.enderecos
    camposEndereco = "municipio.nome,municipio.uf,municipio.estado.nome,logradouro.nome,logradouro.cep,bairro.nome,numero,credor.id,cep"
    criterioEndereco = "credor.id = $idCredor";

    cidadeCredor = "" ;
    bairroCredor = "";
    enderecoCredor = "" ;
    cepCredor = "";
    numeroCredor = "" ;
    ufCredor = ""
                                           
    percorrer(enderecos.busca(campos: camposEndereco , criterio:criterioEndereco)){ endereco -> 
      cidadeCredor = "" + endereco.municipio.nome;
      bairroCredor = "" + endereco.bairro.nome;
      enderecoCredor = "" + endereco.logradouro.nome;
      cepCredor = "" + endereco.cep;
      numeroCredor = "" + endereco.numero;
      ufCredor = "" + endereco.municipio.uf;
    }
    
    // monta as contas do credor 
    
    contas = Dados.contabilidade.v1.contasBancariasCredores 
    camposContas = "id, padrao, conta.numero,conta.digito,conta.agencia.numeroAgencia,conta.agencia.digitoAgencia,conta.banco.nome,conta.banco.numeroBanco, conta(dataAbertura,dataFechamento)"
    criterioContas = "credor.id = $idCredor and (conta.dataFechamento is null or conta.dataFechamento >= ${dataPagamento.format('yyyy-MM-dd')})";
    ordenacaoContas = "padrao desc, conta.dataAbertura, id.contaId, id.credorId asc"
    contaNumero   = "";
    contaDigito   = "";
    agenciaNumero = "";  
    agenciaDigito = ""; 
    bancoNumero   = "";
    bancoNome     = "";
    percorrer(contas.busca(campos: camposContas, criterio:criterioContas, ordenacao: ordenacaoContas)){ contas ->
      contaNumero   = ""+contas.conta.numero;
      contaDigito   = ""+contas.conta.digito;
      agenciaNumero = ""+contas.conta.agencia.numeroAgencia;  
      agenciaDigito = ""+contas.conta.agencia.digitoAgencia; 
      bancoNumero   = ""+contas.conta.banco.numeroBanco;
      bancoNome     = ""+contas.conta.banco.nome;
      parar();
    }
    
    // monstando lista de recursos
    recursosPagamento = Dados.contabilidade.v1.recursos.pagamentos 
    camposRecursosPagamento = "recursoVinculo.recurso.numero,recursoVinculo.recurso.descricao,recursoVinculo.valor"
    criterioRecursosPagamento = "pagamento.id = $idPagamento"; 
    listaRecursosPagamento = [];
    percorrer(recursosPagamento.busca(campos: camposRecursosPagamento, criterio: criterioRecursosPagamento)){ recursosPagamento ->
      listaRecursosPagamento << [
        numeroRecurso : recursosPagamento.recursoVinculo.recurso.numero,
        descricaoRecurso : recursosPagamento.recursoVinculo.recurso.descricao,
        valorRecurso : Numeros.arredonda(recursosPagamento.recursoVinculo.valor,2) - valorAnulaOrdem
      ]
    }
      
    
    //Saldo dos pagamentos anteriores
    fontePagAnt = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
    filtroPagAnt = "empenho.id = $pagamentos_emp.pagamento.empenho.id and (valorRetidoBruto > 0 or valorRetidoAnulado > 0 or valorBaixadoBruto > 0 or valorBaixadoAnulado > 0 or valorPagoRestosPagarNaoProcessados > 0 or valorPagoAnuladoRestosPagarNaoProcessados > 0 or valorPagoRestosPagarProcessados > 0 or valorPagoAnuladoRestosPagarProcessados > 0)";
        
    if(numeroOrdem != nulo){  
      dtPag = dataPagamento.formatar('yyyy-MM-dd')
      filtroPagAnt += " and dataMovimentacao <= $dtPag"
    }else{    
      filtroPagAnt += " and dataMovimentacao <= $dataFim"
    }
    dadosPagAnt = fontePagAnt.busca(criterio: filtroPagAnt,campos: "empenho.id, dataMovimentacao, tipoRegistro, valorRetidoBruto, valorRetidoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados");
    pagamentosAnt = 0.00
    retencoesAnt = 0.00
    percorrer (dadosPagAnt) { pagAnt ->
      
      pagamentosAnt = pagamentosAnt + ((pagAnt.valorBaixadoBruto + pagAnt.valorPagoRestosPagarNaoProcessados + pagAnt.valorPagoRestosPagarProcessados ) - 
                                       (pagAnt.valorBaixadoAnulado + pagAnt.valorPagoAnuladoRestosPagarNaoProcessados + pagAnt.valorPagoAnuladoRestosPagarProcessados))
      if(pagAnt.tipoRegistro != "RESTO"){ // quando o movimento for resto, ele joga o valor retido na coluna de valor retido mais também na coluna valor pago resto processado e não processado, com isso o retido já esta implicito no valor total, desnecessitando somar ele porque ai duplicaria o valor de retenções desse totalizador.
        pagamentosAnt += (pagAnt.valorRetidoBruto - pagAnt.valorRetidoAnulado)
      }
      
    } 
    
    // totalizadores B 
    totalPagAnteriores = (pagamentosAnt - totalOrdemRet) // o valor da ordem é desconsiderado aqui porque o calculo do pagamentoAnt é feito considerando os pagamentos até o dia de emissão, com isso ele pega tmabem o valor dessa ordem em questão.
    totalB = (totalPagAnteriores + totalOrdemRet) - valorAnulaOrdem 
    totalAB = (totalEmpAnula - totalB)
    
    /*FIM DAS ASSINTURAS
    */
    
    println "......"
  }// fechando 1 percorrer
  println "----------------------------"

  // ADICIONANDO PAGAMENTOS A COLEÇÃO
  linha << [
    idEmpenho : idEmpenho,
    CNPJEnt : CNPJEnt,
    nomeEnt : nomeEnt,      
    numOrgao : numOrgao,
    orgao : orgao,        
    numPrograma : numPrograma,
    programa : programa, 
    numAcao : numAcao,
    acao : acao,
    numNatureza : numNatureza,
    natureza : natureza,
    numRecurso : numRecurso,
    recurso : recurso,
    numFuncao : numFuncao,
    numSubfuncao : numSubfuncao,
    numEmpenho : numEmpenho,
    anoEmpenho : anoEmpenho,
    valorEmpenho : valorEmpenho,
    valorAnulaEmpenho : valorAnulaEmpenho,
    numOrdem : numOrdem,
    valorOrdem : valorOrdem,
    anoOrdem : anoOrdem,
    dataPagamento : dataPagamento,
    totalOrdemRet : totalOrdemRet,
    totalComplemento : vlComplemento,
    totalRetencoesLiquidacao : totalRetencoesLiquidacao,
    valorAnulaOrdem : valorAnulaOrdem,
    totalEmpAnula : totalEmpAnula,
    cpfCnpjCredor : cpfCnpjCredor,
    descricaoCpfCnpjCredor : descricaoCpfCnpjCredor,
    nomeCredor : nomeCredor,
    tipoCredor : tipoCredor,
    inscricaoEstadualCredor : inscricaoEstadualCredor,
    saldoAB : saldoAB,
    pagamentosAnt : pagamentosAnt,
    retencoesAnt : retencoesAnt,
    cidadeCredor : cidadeCredor,
    bairroCredor : bairroCredor,
    enderecoCredor : enderecoCredor ,
    cepCredor : cepCredor,
    numeroCredor : numeroCredor,
    ufCredor : ufCredor,
    contaNumero : contaNumero,
    contaDigito : contaDigito,
    agenciaNumero : agenciaNumero,
    agenciaDigito : agenciaDigito,
    bancoNumero : bancoNumero,
    bancoNome : bancoNome,
    especificacaoEmpenho : especificacaoEmpenho,
    listaRetencoes : listaRetencoes,
    listaRetencoesPag : listaRetencoesPag.flatten(),
    tipoRecursoEmpenho : tipoRecursoEmpenho,
    listaRecursosPagamento : listaRecursosPagamento,
    contaGeral : contaGeral,
    bancoGeral : bancoGeral,
    numeroDocumentoBaixa  : numeroDocumentoBaixa,
    valorBaixa : valorBaixa,
    numFuncional : numFuncional,
    organogramaPaiNum : organogramaPaiNum,
    organogramaPaiNome : organogramaPaiNome,
    listaAssinaturas : listaAssinaturas,
    cnpjEntidade : cnpjEntidade,
    totalPagAnteriores : totalPagAnteriores,
    totalB : totalB,
    totalAB : totalAB,
    siaficIdentificacao : siaficIdentificacao,    
    dataRegistro: dataPagamento,
    numeroOrgao : organogramaPaiNum,
    numeroUnidade : numOrgao    
  ];  
  
}// fechando fonte de pagamentos empenhos
mapaRecursos = [:]
mascarasRecursos = [:]
linha.idEmpenho.collate(100).each{ ids ->
  Dados.contabilidade.v1.recursosEmpenhosExercicios.busca(criterio: "empenho.id in (${ids.join(',')})",campos: "exercicio.ano, empenho.id, recurso(descricao, numero, superavitFinanceiro, tipo)").sort{a,b -> a.exercicio.ano <=> b.exercicio.ano}.each{ itemEmpExer ->
    mapaRecursos[itemEmpExer.empenho.id] = [
      exercicioAno: itemEmpExer.exercicio.ano,
      numeroRecurso: itemEmpExer.recurso.numero,
      descricaoRecurso: itemEmpExer.recurso.descricao,
      fonteRecursoEmpenho: itemEmpExer.recurso.tipo == "ORDINARIO"? "Ordinário" : "Vinculado"
    ]
  }
}

mapaRecursos.groupBy{it.value.exercicioAno}.collect{it.key}.each{ ano ->
  mascarasRecursos[ano] = utilitarios.formatacaoMascara(utilitarios.configuracoesCloud(ano).find{item -> item.configuracao == "RECURSO"})
}

linha.each{
  if(mapaRecursos[it.idEmpenho]){
    mapa = mapaRecursos[it.idEmpenho]
  	it['numRecurso'] = utilitarios.formatarCampo(mascarasRecursos[mapa.exercicioAno],mapa.numeroRecurso)
    it['recurso'] = mapa.descricaoRecurso.maiusculo
    it['tipoRecursoEmpenho'] = mapa.fonteRecursoEmpenho
  }


  if(ehCadastro){      
   utilitarios.defineAssinatura(it, ordemAcertividadeAssinatura)   
  }  
  imprimir JSON.escrever(it)
  fonteDinamicaOrdemPagamento.inserirLinha(it); 

}

retornar fonteDinamicaOrdemPagamento;