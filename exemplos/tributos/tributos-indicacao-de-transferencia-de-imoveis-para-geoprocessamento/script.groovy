/*
Abaixo, algumas informações sobre o script
PARÂMETROS
Existem três parâmetros que podem ser informados, sendo dois obrigatórios, sendo eles:
Rota: Parâmetro obrigatório e refere-se ao EndPont do serviço do sistema de Geo, fornecido por ela, que irá receber as informações referente ao ID da transferência, bem como a data e hora em que ocorreu a transferência dos imóveis
Token: Parâmetro obrigatório e refere-se ao Token fornecido pela empresa de Geo que possibilitará o acesso a rota
Data Inicial: Parâmetro não obrigatório. Este parâmetro poderá ser utilizado caso houver necessidade de enviar ou reenviar dados a partir de uma data específica. Se não informada, será utilizada como data inicial, a dataHora da última 
transferência de imóvel que foi enviada. 
Na primeira execução do script, como não há registro de envio realizado, será considerada a data padrão 01/01/1900 00:00:00.000, caso não for especificada alguma.

TABELA AUXILIAR
Ao executar pela primeira vez o script, será criada uma tabela auxiliar/cadastros gerais, com o nome 'Geo_DataHora_Trasfer'. Esta tabela registrará a data e hora da última transferência enviada. 
Ao gerar a tabela, irá considerar a data inicial como 01/01/1900 00:00:00.000 Por isso, caso houver necessidade de iniciar o envio a partir de uma data específica, esta deverá ser indicada, conforme informações anteriores.
Após a primeira execução, a rotina irá tomar como data e hora inicial a que constar registrada nessa tabela, e ao término da execução, irá atualizá-la com a data e hora da última transferência enviada.
*/

fonteTransferenciasImoveis = Dados.tributos.v2.transferenciasImoveis;
fonteTabelasAuxiliares = Dados.tributos.v2.tabelasAuxiliares;
fonteRegistros = Dados.tributos.v2.tabelaAuxiliar.registros;

TAB_AUX_NAME = 'Geo_DataHora_Trasfer';
DATA_FORMAT = 'yyyy-MM-dd HH:mm:ss.S';
filtroTabAux = "descricao = '${TAB_AUX_NAME}'";

dtUltimaTransfEnviada = Datas.dataHora(1900, 1, 1, 0, 0);
dtParam = parametros.dataInicial.valor;

dadosTabelasAuxiliares = fonteTabelasAuxiliares.busca(criterio: filtroTabAux, primeiro: true);
codTabAux = dadosTabelasAuxiliares.codigoTabelaAuxiliar;

if (!codTabAux) {
  tabUltimaTransferenciaEnviada = [
    descricao: TAB_AUX_NAME,
    campos: [
      [
        descricao: "dtUltimaTransfEnviada",
        index: 0,
        exibe: true,
        tipo: "DATAHORA",
      ]
    ]
  ];
  
  newTabAux = fonteTabelasAuxiliares.cria(conteudo: tabUltimaTransferenciaEnviada);
  imprimir "Tabela Criada"
  codTabAux = newTabAux.codigoTabelaAuxiliar;
  regAux = fonteRegistros.cria(parametros:["codigoTabelaAuxiliar": codTabAux], conteudo: [campo1: dtUltimaTransfEnviada.format(DATA_FORMAT)]);
} else {
  regAux = fonteRegistros.busca(parametros:["codigoTabelaAuxiliar": codTabAux], primeiro: true);
  println "Utilizada tabela já existente"
}

if (!dtParam) {  
  if (regAux.campo1) {
    strUltimaTransfEnviada = regAux.campo1;

    if (strUltimaTransfEnviada.tamanho() == 19) {
      strUltimaTransfEnviada = strUltimaTransfEnviada + '.000';
    }

    dtUltimaTransfEnviada = dtUltimaTransfEnviada.parse(DATA_FORMAT, strUltimaTransfEnviada);
    imprimir "Data da última transferência enviada: ${dtUltimaTransfEnviada.format(DATA_FORMAT)}";
  } else {
    suspender("Não foi possível encontrar a data da última transferência");
  }
} else {
  imprimir "Ignorando data da última trasnferência enviada. Utilizando a data do paramêtro como filtro. PARAM: ${dtParam.format(DATA_FORMAT)}";
  dtUltimaTransfEnviada = dtParam;
}

criterioBusca = "dataHoraTransferencia > '${dtUltimaTransfEnviada.format(DATA_FORMAT)}' and situacao = 'ENCERRADA'";

// FUNÇÃO
getServico = { url ->
  servico = Http.servico(url);
  servico.cabecalho('Content-Type', 'application/json');
  servico.cabecalho('token', parametros.token.valor);
  return servico;
}


servico = getServico(parametros.rota.valor)

itbiItens = [];

dadosTransferenciasImoveis = fonteTransferenciasImoveis.busca(campos: "id, dataHoraTransferencia", criterio: criterioBusca, ordenacao: "dataHoraTransferencia asc");
if(dadosTransferenciasImoveis.size() >= 1){
  percorrer (dadosTransferenciasImoveis) { itemTransferenciasImoveis ->
    itbiItens << [id: itemTransferenciasImoveis.id,
                  data_transferencia: itemTransferenciasImoveis.dataHoraTransferencia.format(DATA_FORMAT)
                 ]
    
    if (itemTransferenciasImoveis.dataHoraTransferencia > dtUltimaTransfEnviada) {
      dtUltimaTransfEnviada = itemTransferenciasImoveis.dataHoraTransferencia;
    }
  }
  
  imprimir "Enviando dados de ${dadosTransferenciasImoveis.size()} transferência(s)";
  resposta = servico.POST(itbiItens, Http.JSON)
  imprimir "Retorno: " + resposta.conteudo();
  se (resposta.codigo() == 200) { //Retorno com sucesso
    imprimir "Atualizando data da última transferência enviada. Valor: ${dtUltimaTransfEnviada.format(DATA_FORMAT)}";
    fonteRegistros.atualiza(parametros:["codigoTabelaAuxiliar": codTabAux, "idRegistro": regAux.id], conteudo: [campo1: dtUltimaTransfEnviada.format(DATA_FORMAT)]);
    imprimir "Dados Enviados: ${itbiItens}"
  } senao {
    msg = "Retornou erro na executação do serviço! Erro: "+ resposta.codigo();
    imprimir resposta.conteudo();
    imprimir msg;
    suspender(msg);
  }
}else{
  imprimir "Não há dados a serem enviados."
}
