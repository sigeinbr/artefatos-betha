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
  se(dados[[id:"CONVENIO"]]){
    convenio = estruturaCidadES.getXmlConvenio(mes, exercicio, entidade, unidadeTce);
    validacao += convenio;
  }
  se(dados[[id:"ADITICONV"]]){
    aditiConv = estruturaCidadES.getXmlAditiConv(mes, exercicio, entidade, unidadeTce);
    validacao += aditiConv;
  }
  se(dados[[id:"FONTESCONV"]]){
    fontesConv = estruturaCidadES.getXmlFontesConv(mes, exercicio, entidade, unidadeTce);
    validacao += fontesConv;
  }
  se(dados[[id:"CONTRATO"]]){
    contrato = estruturaCidadES.getXmlContrato(mes, exercicio, entidade, unidadeTce);
    validacao += contrato;
  }
  se(dados[[id:"ADITICONT"]]){
    aditiCont = estruturaCidadES.getXmlAditiCont(mes, exercicio, entidade, unidadeTce);
    validacao += aditiCont;
  }
  se(dados[[id:"LICITACAO"]]){
    licitacao = estruturaCidadES.getXmlLicitacao(mes, exercicio, entidade, unidadeTce);
    validacao += licitacao;
  }
  se(dados[[id:"ITEMLOTELIC"]]){
    itemlotelic = estruturaCidadES.getXmlItemLotelic(mes, exercicio, entidade, unidadeTce);
    validacao += itemlotelic;
  }
  se(dados[[id:"IDCONSORCIO"]]){
    idConsorcio = estruturaCidadES.getXmlIdConsorcio(mes, exercicio, entidade, unidadeTce);
    validacao += idConsorcio;
  }
}
se(validacao == 1){
  suspender validacao + " Arquivo apresentou erro, favor verificar o log de execução";
}
se(validacao > 1 ){
  suspender validacao + " Arquivos apresentaram erros, favor verificar o log de execução";
}