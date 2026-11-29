//Importar Componente
estruturaCidadES = importar("util_cidades_estruturas");
funcoesCidadES = importar("util_cidades_funcoes");

//Definição dos Parametros
mes = parametros.mes.valor;
exercicio = parametros.exercicio.valor;
entidade = parametros.entidade.selecionado.valor;
arquivos = parametros.arquivos.selecionados.valor;
ehPrefeitura = Dados.contabilidade.v1.entidades.busca(criterio: "id = $entidade", campos: "codigoNatureza", primeiro:true).codigoNatureza?:0;

//Variáveis
validacao = 0;
unidadeTce = funcoesCidadES.getUnidadeTCE(entidade);
tipoUnidadeGestora = Caracteres.subTexto(unidadeTce, 4, 2);
dados = [:]
percorrer(arquivos){
  dados[[id:item]] = [nome: item]
}

se(unidadeTce == "    "){
  imprimir "  Código TCE não preenchido.";
  validacao += 1;
}senao{
  se(dados[[id:"ATUALRPC"]] && tipoUnidadeGestora == '07'){
    atualRpc = estruturaCidadES.getXmlAtualRpc(mes, exercicio, entidade, unidadeTce);
    validacao += atualRpc;
  }
  se(dados[[id:"ATUALRPI"]] && tipoUnidadeGestora != '07'){
    atualRpi = estruturaCidadES.getXmlAtualRpi(mes, exercicio, entidade, unidadeTce);
    validacao += atualRpi;
  }
  se(dados[[id:"ATUALDPC"]] && tipoUnidadeGestora == '07'){
    atualDpc = estruturaCidadES.getXmlAtualDpc(mes, exercicio, entidade, unidadeTce);
    validacao += atualDpc;
  }
  se(dados[[id:"ATUALDPI"]] && tipoUnidadeGestora != '07'){
    atualDpi = estruturaCidadES.getXmlAtualDpi(mes, exercicio, entidade, unidadeTce);
    validacao += atualDpi;
  }
  se(dados[[id:"CDDR"]]){
    cddr = estruturaCidadES.getXmlCddr(mes, exercicio, entidade, unidadeTce);
    validacao += cddr;
  }
  se(dados[[id:"CREDFOR"]]){
    credFor = estruturaCidadES.getXmlCredFor(mes, exercicio, entidade, unidadeTce);
    validacao += credFor;
  }
  se(dados[[id:"HISTEMPENHO"]]){
    histEmpenho = estruturaCidadES.getXmlHistEmpenho(mes, exercicio, entidade, unidadeTce);
    validacao += histEmpenho;
  }
  se(dados[[id:"ROLRESP"]]){
    rolResp = estruturaCidadES.getXmlRolResp(mes, exercicio, entidade, unidadeTce);
    validacao += rolResp;
  }
  se(dados[[id:"BALANCONS"]]){//OBS: && tipoUnidadeGestora == '07'
    balanCons = estruturaCidadES.getXmlBalanCons(mes, exercicio, entidade, unidadeTce);
    validacao += balanCons;
  }
  se(dados[[id:"BALANCONT"]]){
    balanCont = estruturaCidadES.getXmlBalanCont(mes, exercicio, entidade, unidadeTce);
    validacao += balanCont;
  }
  se(dados[[id:"BALANCORR"]]){
    balanCorr = estruturaCidadES.getXmlBalanCorr(mes, exercicio, entidade, unidadeTce);
    validacao += balanCorr;
  }
  
}
se(validacao == 1){
  suspender validacao + " Arquivo apresentou erro, favor verificar o log de execução";
}
se(validacao > 1 ){
  suspender validacao + " Arquivos apresentaram erros, favor verificar o log de execução";
}