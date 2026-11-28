// importando um componente
utilitarios        = Scripts.utilitarios_tesouraria_cloud.importar();

//Tesouraria
listaIdsPagamentos = parametros.id.selecionados.valor;

/*Diferenças entre script Tesouraria e Contabilidade
- Tesouraria emite pelo ambiente com isso há diversos locais que buscam pelo listaIdsPagamentos, que são os ids vindos do ambiente.
- Quando emitido pelo ambiente, há uma forma específica de buscar a assinatura pela descrição com palavas chaves.
- A fonte pagamentosVinculosLiquidacoes traz liquidações e com isso pode haver mais registros para um pagamento, que não é o esperado.
Como solução na Contabilidade foi percorrida a fonte de pagamento de empenho, mas como nesta fonte não há o id do pagamento para buscar listaIdsPagamentos,
então criou-se uma comparação com a variável idPagamentoAnt.

CUIDADO pois não é possível substituir o script do Tesouraria pelo da Contabilidade
*/

// esquema da fonte dinamica

esquema = [
  CNPJEnt: Esquema.caracter,
  nomeEnt: Esquema.caracter,
  num_processo: Esquema.caracter,
  ano_processo: Esquema.caracter,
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
  valorEmpenho: Esquema.numero,
  valorAnulaEmpenho : Esquema.numero,
  numOrdem : Esquema.caracter,
  valorOrdem : Esquema.numero,
  anoOrdem : Esquema.caracter,
  dataPagamento : Esquema.data ,
  totalOrdemRet : Esquema.numero,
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
      complemento: Esquema.caracter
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
  totalAB : Esquema.numero
];
// criando a fonte dinamica

fonteDinamicaOrdemPagamento = Dados.dinamico.v2.novo(esquema);

// fim do esquema

//Parametros 
numEmpenho = "";
valorEmpenho = 0.0;
valorOrdem = 0.0;

entidade         = parametros.entidade?.selecionado?.valor?:contextoExecucao.idEntidade;   //Nem sempre o campo é informado no Tesouraria, pois emite pelo ambiente
exercicio        = parametros.exercicio?.valor?:nulo;               //Nem sempre o campo é informado no Tesouraria, pois emite pelo ambiente
codigoAssinatura = parametros.assinatura?.selecionado?.valor?:nulo; //Nem sempre o campo é informado no Tesouraria, pois emite pelo ambiente
numeroOrdem      = parametros.numeroOrdem?.selecionados?.valor?:nulo;

dataIni = parametros.data?.valor?:nulo;
dataFim = parametros.dataFim?.valor?:nulo;

/****** Tesouraria *********************************************************/
if(Integer.valueOf(listaIdsPagamentos[0]) == 0){
  if((numeroOrdem == nulo && (dataIni == nulo || dataFim == nulo)) || (exercicio == nulo)){
    suspender("Para emissão deste relatório deve ser informado um exercício, um intervalo de datas ou o número de uma ou mais ordens de pagamento!");
  }
}else{
  listaIdsPagamentos = listaIdsPagamentos.join(",")
}
/****** Contabilidade ******************************************************

if(numeroOrdem == nulo && (dataIni == nulo || dataFim == nulo)){
suspender("Para emissão deste relatório deve ser informado um intervalo de datas ou o número de uma ou mais ordens de pagamento!");
}

*/

// pegando os ids das configurações do exercicio retornada pelo componente anterior
if (exercicio != nulo){
  /*No Tesouraria este relatório pode ser emitido pelo ambiente de pagamentos. 
Neste caso não temoms o exercício para buscar neste momento*/  
  
  // pegando os parametros orçamentários do exercicio
  configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
  
  idNaturezaDespesa      = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
    idOrganograma          = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
      idRecurso              = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
        
        // pegando as formatações das mascaras de configurações do sistema
        marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
  marcaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
  marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
}
/*
FIM DOS COMPONENTES
*/

camposFontePag = "entidade(id), exercicio(ano), id, numeroCadastro(numero), data";


dadosPagamentos = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;

camposFonte= "pagamento.empenho.despesa.organograma.numero,"+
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
  "pagamento.empenho.camposAdicionais.padrao.processo_desp," +
  "liquidacao.camposAdicionais.padrao.processo_desp,"+
  "liquidacao.camposAdicionais.padrao.ano_processo_desp,"+
  "pagamento.empenho.camposAdicionais.padrao.ano_processo_desp,";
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
camposFonte +=  "pagamento.exercicio.ano,pagamento.entidade.id"


/*Contabilidade
criterioFonte =  "pagamento.exercicio.ano = $exercicio and pagamento.entidade.id = $entidade and pagamento.numeroCadastro.numero = $numOrdemPag"
*/

/*Tesouraria - Imprime pelo ambiente de pagamentos*/    
if(Integer.valueOf(listaIdsPagamentos[0]) == 0){ //Se emitido pelo Tesouraria pelo ambiente de pagamentos
  criterioFonte = "pagamento.exercicio.ano = $exercicio and pagamento.entidade.id = $entidade";      
  if(numeroOrdem != nulo){
    //numeroOrdem = numeroOrdem.unique();
    //numeroOrdem	= numeroOrdem.join(",");
    //criterioFonte += " and pagamento.numeroCadastro.numero in ($numeroOrdem)"
    numeroOrdemCriterio = utilitarios.numeracaoDocumentosLotesOrdem(numeroOrdem)    
    //numeroOrdem = utilitarios.numeracaoDocumentosLotesOrdem(numeroOrdem)    
    criterioFonte += " and $numeroOrdemCriterio"
    
  }
  if (dataIni != nulo){
    dataIni = dataIni.formatar('yyyy-MM-dd')
    dataFim = dataFim.formatar('yyyy-MM-dd')
    criterioFonte += " and pagamento.data >= $dataIni and pagamento.data <= $dataFim"
  }      
}else{
  criterioFonte = "pagamento.id in ($listaIdsPagamentos)";
}

ordenacaoFonte = "pagamento.entidade.id, pagamento.exercicio.ano, pagamento.numeroCadastro.numero";

exercicioAux = "";
entidadeAux = "";
idPagAnt = 0;

imprimir "criterioFonte $criterioFonte"

idPagamentoAnt = 0 

percorrer(dadosPagamentos.busca(campos:camposFonte,criterio:criterioFonte,ordenacao:ordenacaoFonte)){ pagamentos_emp ->
  
  idPagamento       = pagamentos_emp.pagamento.id;
  
  if (idPagamentoAnt == idPagamento){ //Na fonte de liquidações podem retornar mais de um registro por pagamento. Esta verificação evita registros duplicados
    continuar(); 
  }
  
  if (exercicio == nulo){
    
    /*No Tesouraria este relatório pode ser emitido pelo ambiente de pagamentos. 
Neste caso não temos o exercício para buscar os dados antes de percorrer a fonte, como faz na Contabilidade*/
    
    exercicio = pagamentos_emp.pagamento.exercicio.ano
    
    // pegando os parametros orçamentários do exercicio
    configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
    
    idNaturezaDespesa      = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
      idOrganograma          = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
        idRecurso              = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
          
          // pegando as formatações das mascaras de configurações do sistema
          marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
    marcaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
    marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
  } 
  
  
  
  
  exercicioAux = pagamentos_emp.pagamento.exercicio.ano
  entidadeAux = pagamentos_emp.pagamento.entidade.id;
  
  
  // PEGANDO DADOS DO PAGAMENTO
  ano_processo = pagamentos_emp.pagamento.empenho.camposAdicionais.padrao.ano_processo_desp;
  ano_processoLiquida = pagamentos_emp.liquidacao.camposAdicionais.padrao.ano_processo_desp;
  nomeEnt      = pagamentos_emp.pagamento.entidade.nome;
  num_processo = pagamentos_emp.pagamento.empenho.camposAdicionais.padrao.processo_desp;
  num_processoLiquida = pagamentos_emp.liquidacao?.camposAdicionais?.padrao?.processo_desp?:"";
  imprimir "$ano_processoLiquida ---- $num_processoLiquida"
  se(num_processoLiquida != ""){
  	num_processo = num_processoLiquida
    ano_processo = ano_processoLiquida
  }
  
  CNPJEnt      = pagamentos_emp.pagamento.entidade.cnpj;
  organogramaPaiNome    = pagamentos_emp.pagamento.empenho.despesa.organograma.organogramaPai.descricao;
  orgao             = pagamentos_emp.pagamento.empenho.despesa.organograma.descricao;
  programa        = pagamentos_emp.pagamento.empenho.despesa.programa.descricao;  
  acao          = pagamentos_emp.pagamento.empenho.despesa.acao.descricao;
  natureza        = pagamentos_emp.pagamento.empenho.despesa.natureza.descricao;
  recurso             = pagamentos_emp.pagamento.empenho.recursoVinculo.recurso.descricao;
  numOrgao          = utilitarios.formatarCampo(marcaraOrganograma,pagamentos_emp.pagamento.empenho.despesa.organograma.numero);
  organogramaPaiNum   = utilitarios.formatarCampo(marcaraOrganograma,pagamentos_emp.pagamento.empenho.despesa.organograma.organogramaPai.numero);
  numPrograma       = pagamentos_emp.pagamento.empenho.despesa.programa.numero;
  numAcao         = pagamentos_emp.pagamento.empenho.despesa.acao.numero;
  numNatureza       = utilitarios.formatarCampo(marcaraNaturezaDespesa,pagamentos_emp.pagamento.empenho.despesa.natureza.numero);
  numRecurso          = utilitarios.formatarCampo(marcaraRecurso,pagamentos_emp.pagamento.empenho.recursoVinculo.recurso.numero);
  numFuncao           = pagamentos_emp.pagamento.empenho.despesa.funcao.numero;
  numSubfuncao        = pagamentos_emp.pagamento.empenho.despesa.subfuncao.numero;
  numEmpenho        = ""+pagamentos_emp.pagamento.empenho.numeroCadastro.numero;
  valorEmpenho      = Numeros.arredonda(pagamentos_emp.pagamento.empenho.valor,2);
  valorOrdem        = Numeros.arredonda(pagamentos_emp.pagamento.baixa.valor,2); 
  dataPagamento     = pagamentos_emp.pagamento.data;
  numOrdem        = ""+pagamentos_emp.pagamento.numeroCadastro.numero;
  anoOrdem        = "" + pagamentos_emp.pagamento.exercicio.ano;
  // idCredor       = pagamentos_emp.pagamento.empenho.credor.id;
  // nomeCredor         = pagamentos_emp.pagamento.empenho.credor.nome;
  tipoCredor        = pagamentos_emp.pagamento.empenho.credor.tipo;
  tipoRecursoEmpenho    = pagamentos_emp.pagamento.empenho.recursoVinculo.recurso.tipo;
  numeroDocumentoBaixa    = pagamentos_emp.pagamento.baixa.numeroDocumento;
  valorBaixa              = pagamentos_emp.pagamento.baixa.valor;
  numFuncional      = numFuncao + "." + numSubfuncao + "." + numAcao;
  cnpjEntidade      = utilitarios.formatacoesUtilitarias("CNPJ",pagamentos_emp.pagamento.entidade.cnpj);
  
  // VERIFICANDO SEGUNDO O IDENTIFICADOR DO EMPENHO, QUAL ARVORE EU TENHO QUE ACESSAR PARA PEGAR OS DADOS DO CREDOR
  idCredor = "";
  
  se(pagamentos_emp.pagamento.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
    idCredor = pagamentos_emp.pagamento.empenho.credor.id;
    nomeCredor = pagamentos_emp.pagamento.empenho.credor.nome;
    se(pagamentos_emp.pagamento.empenho.credor.tipo == "FISICA"){ cpfCnpjCredor = pagamentos_emp.pagamento.empenho.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); descricaoCpfCnpjCredor = "CPF.:"; }senao{ cpfCnpjCredor = pagamentos_emp.pagamento.empenho.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor); descricaoCpfCnpjCredor = "CNPJ.:";}
  }senao{
    se(pagamentos_emp.pagamento.empenho.identificador in ["DIARIA"]){
      idCredor = pagamentos_emp.pagamento.empenho.diaria.credor.id;
      nomeCredor = pagamentos_emp.pagamento.empenho.diaria.credor.nome;
      se(pagamentos_emp.pagamento.empenho.diaria.credor.tipo == "FISICA"){ cpfCnpjCredor = pagamentos_emp.pagamento.empenho.diaria.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); descricaoCpfCnpjCredor = "CPF.:"; }senao{ cpfCnpjCredor = pagamentos_emp.pagamento.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor); descricaoCpfCnpjCredor = "CNPJ.:";}   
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
  // cpfCnpjCredor = ""; 
  // descricaoCpfCnpjCredor = "";
  // se(tipoCredor == 'FISICA'){
  // // cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",pagamentos_emp.pagamento.empenho.credor.credorFisica.pessoaFisica.cpf);
  // descricaoCpfCnpjCredor = "CPF.:";
  // }senao{
  // // cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",pagamentos_emp.pagamento.empenho.credor.credorJuridica.pessoaJuridica.cnpj);
  // descricaoCpfCnpjCredor = "CNPJ.:";
  // }
  
  
  datapagamentos = pagamentos_emp.pagamento.data;
  datapagamentos = datapagamentos.formatar('yyyy-MM-dd')
  especificacaoEmpenho = ""
  listaEspecPagamento = []
  //ESPECIFICAÇÕES DOS PAGAMENTOS
  liquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
  camposLiquidacoes = "liquidacao.valor, pagamento.numeroCadastro.numero, liquidacao.data, pagamento.data, liquidacao.especificacao, liquidacao.numeroCadastro.numero ";
  if(Integer.valueOf(listaIdsPagamentos[0]) == 0){ //Se emitido pelo Tesouraria pelo ambiente de pagamentos
    criteriosLiquidacoes = "pagamento.exercicio.ano = $exercicio and pagamento.entidade.id = $entidade";      
    if(numeroOrdem != nulo){
      //numeroOrdem = numeroOrdem.unique();
      //numeroOrdem	= numeroOrdem.join(",");
      //criterioFonte += " and pagamento.numeroCadastro.numero in ($numeroOrdem)"
      
      numeroOrdemCriterio = utilitarios.numeracaoDocumentosLotesOrdem(numeroOrdem)    
      //numeroOrdem = utilitarios.numeracaoDocumentosLotesOrdem(numeroOrdem)    
      criteriosLiquidacoes += " and $numeroOrdemCriterio"
    }
    if (dataIni != nulo){
      dataIni = dataIni.formatar('yyyy-MM-dd')
      dataFim = dataFim.formatar('yyyy-MM-dd')
      criteriosLiquidacoes += " and pagamento.data >= $dataIni and pagamento.data <= $dataFim"
    }      
  }else{
    criteriosLiquidacoes = "pagamento.id in ($listaIdsPagamentos)";
  }
  liquidacoes = liquidacoes.busca(campos:camposLiquidacoes, criterio: criteriosLiquidacoes, ordenacao: "liquidacao.numeroCadastro.numero asc");
  percorrer(liquidacoes){ liquidacoes -> 
    
    if(liquidacoes.liquidacao.especificacao){
      numeroLiquidacao = 'Nº Liquidação:' + liquidacoes.liquidacao.numeroCadastro.numero + "/" + liquidacoes.pagamento.data.formatar("yyyy");
      listaEspecPagamento << [numeroLiquidacao + ' - ' + liquidacoes.liquidacao.especificacao] 
    }else{
      numeroLiquidacao = 'Nº Liquidação:' + liquidacoes.liquidacao.numeroCadastro.numero + "/" + liquidacoes.pagamento.data.formatar("yyyy");
      listaEspecPagamento << [numeroLiquidacao + ' - ' + liquidacoes.pagamento.empenho.especificacao]
    }
  }  
  listaEspecPagamento = listaEspecPagamento.unique()
  especificacaoEmpenho = (""+listaEspecPagamento.join(', ')).substituir('[','').substituir(']','')
  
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
  camposFonteAnul = "pagamento.id, valorAnulacaoBaixa";
  criterioFonteAnul = "pagamento.id = $pagamentos_emp.pagamento.id";
  valorAnulaOrdem = 0.0;
  // PERCORRENDO ANULACOES DE PAGAMENTO
  percorrer(anula_pagamentos.busca(campos:camposFonteAnul,criterio:criterioFonteAnul)){ anula_pagamentos ->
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
    valorAnulaEmpenho = valorAnulaEmpenho + Numeros.arredonda(anula_empenhos.anulacao.valor,2);
  }  
  
  // total do empenho - anulação
  totalEmpAnula = Numeros.arredonda((valorEmpenho - valorAnulaEmpenho),2);  
  
  // percorrer  as retenções DAS LIQUIDAÇÕES 
  ret_pagamentos = Dados.contabilidade.v1.retencoes.liquidacoes;
  camposFonteRet = "liquidacao.id,retencaoVinculo.valor,retencaoVinculo.retencaoExercicio.retencao.descricao";
  criterioFonteRet =  "liquidacao.id = $pagamentos_emp.liquidacao.id";
  
  if(pagamentos_emp.pagamento.id != idPagAnt){
    totalRetencoesLiquidacao = 0.0;  
    listaRetencoes = [];
  }
  idPagAnt = pagamentos_emp.pagamento.id
  // cria lista de retencoes   
  
  //PERCORRENDO RETENCOES DAS LIQUIDAÇÕES 
  percorrer(ret_pagamentos.busca(campos:camposFonteRet,criterio:criterioFonteRet)){ retLiq ->
    
    
    totalRetencoesLiquidacao = Numeros.arredonda((totalRetencoesLiquidacao + retLiq.retencaoVinculo.valor),2);
    listaRetencoes << [
      descricao: retLiq.retencaoVinculo.retencaoExercicio.retencao.descricao,
      valor: Numeros.arredonda(retLiq.retencaoVinculo.valor,2)
    ]    
  } // fechando retenção da Liquidação 
  
  // percorrer  as retenções do pagamento 
  retencaopagamentos = Dados.contabilidade.v1.retencoes.pagamentos;
  camposFonteRetPag = "pagamento(valorTotalRetencao,id),retencaoVinculo.valor,retencaoVinculo.retencaoExercicio.retencao.descricao";
  criterioFonteRetPag =  "pagamento.id = $pagamentos_emp.pagamento.id";
  //totalRetencoesPagamentos = 0.0;  
  // cria lista de retencoes 
  listaRetencoesPag = [];
  
  //PERCORRENDO RETENCOES DOS PAGAMENTOS 
  percorrer(retencaopagamentos.busca(campos:camposFonteRetPag,criterio:criterioFonteRetPag)){ retPag ->
    
    totalRetencoesLiquidacao = Numeros.arredonda((totalRetencoesLiquidacao + retPag.retencaoVinculo.valor),2);
    listaRetencoesPag << [
      descricao: retPag.retencaoVinculo.retencaoExercicio.retencao.descricao,
      valor: Numeros.arredonda(retPag.retencaoVinculo.valor,2)
    ]    
  }
  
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
  percorrer(contas.busca(campos: camposContas , criterio:criterioContas, ordenacao: ordenacaoContas)){ contas -> 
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
  
  dtPag = dataPagamento.formatar('yyyy-MM-dd')
  if(numeroOrdem != nulo){        
    if (dtPag != nulo){
      filtroPagAnt += " and dataMovimentacao <= $dtPag"
    }
  }else{   
    if (dataFim != nulo){      
      filtroPagAnt += " and dataMovimentacao <= $dataFim"
    }else{
      filtroPagAnt += " and dataMovimentacao <= $dtPag"
    }
  }
  
  dadosPagAnt = fontePagAnt.busca(criterio: filtroPagAnt,campos: "empenho.id, dataMovimentacao, tipoRegistro, valorRetidoBruto, valorRetidoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados");
  
  pagamentosAnt = 0.00
  retencoesAnt = 0.00
  percorrer (dadosPagAnt) { pagAnt ->
    /*if(pagAnt.valorRetidoBruto == 0 && pagAnt.valorRetidoAnulado == 0){
pagamentosAnt = pagamentosAnt + ((pagAnt.valorBaixadoBruto + pagAnt.valorPagoRestosPagarNaoProcessados + pagAnt.valorPagoRestosPagarProcessados) - (pagAnt.valorBaixadoAnulado + pagAnt.valorPagoAnuladoRestosPagarNaoProcessados + pagAnt.valorPagoAnuladoRestosPagarProcessados))
}
retencoesAnt = retencoesAnt + (pagAnt.valorRetidoBruto - pagAnt.valorRetidoAnulado) */
    pagamentosAnt = pagamentosAnt + ((pagAnt.valorBaixadoBruto + pagAnt.valorPagoRestosPagarNaoProcessados + pagAnt.valorPagoRestosPagarProcessados ) - 
                                     (pagAnt.valorBaixadoAnulado + pagAnt.valorPagoAnuladoRestosPagarNaoProcessados + pagAnt.valorPagoAnuladoRestosPagarProcessados))
    if(pagAnt.tipoRegistro != "RESTO"){ // quando o movimento for resto, ele joga o valor retido na coluna de valor retido mais também na coluna valor pago resto processado e não processado, com isso o retido já esta implicito no valor total, desnecessitando somar ele porque ai duplicaria o valor de retenções desse totalizador.
      pagamentosAnt += (pagAnt.valorRetidoBruto - pagAnt.valorRetidoAnulado)
    }     
  } 
  //retencoesAnt = retencoesAnt - totalRetencoesLiquidacao
  
  
  //codigoAssinatura = nulo;
  assinaturaAux  = nulo;
  assinaturaNota = nulo;
  // primeiro tentamos achar uma assinatura que atenda as condições abaixo
  percorrer(Dados.contabilidade.v1.assinatura.busca(campos:"grupoConfiguracaoAssinatura.descricao,grupoConfiguracaoAssinatura.id",criterio:"entidade.id = $entidadeAux")){
    // pega a primeira assinatura que ele achar para essa entidade;
    se(assinaturaAux == nulo ){assinaturaAux = item.grupoConfiguracaoAssinatura.id}
    // tenta achar alguma configuração com descrição de notas
    se((item.grupoConfiguracaoAssinatura.descricao.expressao(~/Nota/).encontrouPadrao() == true || 
        item.grupoConfiguracaoAssinatura.descricao.expressao(~/NOTA/).encontrouPadrao() == true ||
        item.grupoConfiguracaoAssinatura.descricao.expressao(~/nota/).encontrouPadrao() == true ||
        item.grupoConfiguracaoAssinatura.descricao.expressao(~/Ord/).encontrouPadrao() == true || 
        item.grupoConfiguracaoAssinatura.descricao.expressao(~/ORD/).encontrouPadrao() == true) && 
       (item.grupoConfiguracaoAssinatura.descricao.expressao(~/Pag/).encontrouPadrao() == true || 
        item.grupoConfiguracaoAssinatura.descricao.expressao(~/pag/).encontrouPadrao() == true || 
        item.grupoConfiguracaoAssinatura.descricao.expressao(~/PAG/).encontrouPadrao() == true)){
      assinaturaNota = item.grupoConfiguracaoAssinatura.id;
    }
    se((assinaturaNota == nulo) && 
       (item.grupoConfiguracaoAssinatura.descricao.expressao(~/Pag/).encontrouPadrao() == true || 
        item.grupoConfiguracaoAssinatura.descricao.expressao(~/pag/).encontrouPadrao() == true || 
        item.grupoConfiguracaoAssinatura.descricao.expressao(~/PAG/).encontrouPadrao() == true)){
      assinaturaNota = item.grupoConfiguracaoAssinatura.id;
    }
  }
  
  // buscar a assinatura de
  listaAssinaturas = [];
  se (codigoAssinatura != nulo){
    criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura and entidade.id = $entidadeAux";
  }senao{
    se ((assinaturaNota != nulo) && (Integer.valueOf(listaIdsPagamentos[0]) != 0 )){ //Se emitido pelo ambiente traz a assinatura automaticamente - Tesouraria
      criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $assinaturaNota and entidade.id = $entidadeAux";
    }senao{
      criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0"
    }
  }
  
  imprimir  criteriosAssinantes  
  fonteAssinaturas = Dados.contabilidade.v1.assinatura;
  camposAssinatura = "grupoConfiguracaoAssinatura(id,descricao),assinante(id,nome,cpfFormatado,funcao,complemento)"
  ordenacaoAssinatura = "assinante.ordem asc"
  fonteAssinaturas = fonteAssinaturas.busca(campos:camposAssinatura,
                                            criterio: criteriosAssinantes,
                                            ordenacao: ordenacaoAssinatura);
  listaAssinaturas = [] 
  nome = "";
  cpf = "";
  funcao = "";
  complemento = "";
  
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
  
  
  
  
  // totalizadores B 
  totalPagAnteriores = (pagamentosAnt - totalOrdemRet) // o valor da ordem é desconsiderado aqui porque o calculo do pagamentoAnt é feito considerando os pagamentos até o dia de emissão, com isso ele pega tmabem o valor dessa ordem em questão.
  totalB = (totalPagAnteriores + totalOrdemRet) - valorAnulaOrdem 
  totalAB = (totalEmpAnula - totalB)
  
  /*$F{totalOrdemRet}.add($F{pagamentosAnt}.subtract($F{valorOrdem}).add($F{retencoesAnt}.subtract($F{totalRetencoesLiquidacao})))
$F{pagamentosAnt}.subtract($F{valorOrdem}).add($F{retencoesAnt}.subtract($F{totalRetencoesLiquidacao}))*/
  
  /*
FIM DAS ASSINTURAS
*/
  
  
  debug = [numOrgao:numOrgao,orgao:orgao, numPrograma:numPrograma,programa:programa, numAcao:numAcao,acao:acao,numNatureza:numNatureza,natureza : natureza,numRecurso:numRecurso,recurso : recurso,numFuncao:numFuncao,numSubfuncao:numSubfuncao,numEmpenho : numEmpenho,valorEmpenho: valorEmpenho,valorAnulaEmpenho : valorAnulaEmpenho,numOrdem : numOrdem,valorOrdem : valorOrdem,anoOrdem:anoOrdem,dataPagamento:dataPagamento,totalOrdemRet : totalOrdemRet,totalRetencoesLiquidacao : totalRetencoesLiquidacao,valorAnulaOrdem : valorAnulaOrdem,totalEmpAnula : totalEmpAnula,cpfCnpjCredor : cpfCnpjCredor,descricaoCpfCnpjCredor : descricaoCpfCnpjCredor,nomeCredor : nomeCredor,tipoCredor : tipoCredor,inscricaoEstadualCredor : inscricaoEstadualCredor,saldoAB : saldoAB,pagamentosAnt : pagamentosAnt,retencoesAnt : retencoesAnt,cidadeCredor : cidadeCredor,bairroCredor : bairroCredor,enderecoCredor : enderecoCredor ,cepCredor : cepCredor,numeroCredor : numeroCredor,ufCredor : ufCredor,contaNumero : contaNumero,contaDigito : contaDigito,agenciaNumero : agenciaNumero,agenciaDigito : agenciaDigito,bancoNumero : bancoNumero,bancoNome : bancoNome,especificacaoEmpenho : especificacaoEmpenho,listaRetencoes : listaRetencoes,listaRetencoesPag: listaRetencoesPag,tipoRecursoEmpenho : tipoRecursoEmpenho,listaRecursosPagamento : listaRecursosPagamento,contaGeral : contaGeral,bancoGeral : bancoGeral,numeroDocumentoBaixa  : numeroDocumentoBaixa,valorBaixa : valorBaixa,numFuncional : numFuncional,organogramaPaiNum : organogramaPaiNum,organogramaPaiNome : organogramaPaiNome,listaAssinaturas : listaAssinaturas,cnpjEntidade : cnpjEntidade,totalPagAnteriores : totalPagAnteriores,totalB : totalB,totalAB : totalAB]
  imprimir debug
  // ADICIONANDO PAGAMENTOS A COLEÇÃO
  fonteDinamicaOrdemPagamento.inserirLinha(
    CNPJEnt: CNPJEnt,
    nomeEnt: nomeEnt,
    num_processo: num_processo,
    ano_processo: ano_processo,
    numOrgao:numOrgao,
    orgao:orgao,        
    numPrograma:numPrograma,
    programa:programa, 
    numAcao:numAcao,
    acao:acao,
    numNatureza:numNatureza,
    natureza : natureza,
    numRecurso:numRecurso,
    recurso : recurso,
    numFuncao:numFuncao,
    numSubfuncao:numSubfuncao,
    numEmpenho : numEmpenho,
    valorEmpenho: valorEmpenho,
    valorAnulaEmpenho : valorAnulaEmpenho,
    numOrdem : numOrdem,
    valorOrdem : valorOrdem,
    anoOrdem:anoOrdem,
    dataPagamento:dataPagamento,
    totalOrdemRet : totalOrdemRet,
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
    listaRetencoesPag: listaRetencoesPag,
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
    totalAB : totalAB
  );
  idPagamentoAnt = idPagamento  
}// fechando 1 percorrer  


retornar fonteDinamicaOrdemPagamento;