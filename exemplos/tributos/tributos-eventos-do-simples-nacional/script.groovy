FonteTributos = Dados.tributos.v2;

arquivo = Arquivo.ler(parametros.arquivo.valor, 'txt');

nroLinha = 0;

percorrer(enquanto: { arquivo.contemProximaLinha() }) {
  nroLinha = nroLinha + 1;

  linha = arquivo.lerLinha();

  cnpj = linha.subTexto(0, 8);
  natEvento = linha.subTexto(8, 1);
  codigoEvento = linha.subTexto(9, 3);
  dataFatoGerador = linha.subTexto(12, 8);
  
  se(dataFatoGerador.removeEspacos.vazio()){
  	dtFatoGerador = nulo; 	 
  }senao{
  	dtFatoGerador = dataFatoGerador.subTexto(0,4)+"-"+dataFatoGerador.subTexto(4,2)+"-"+dataFatoGerador.subTexto(6,2);
  }
  dataEfeito = linha.subTexto(20, 8);
  dtEfeito = dataEfeito.subTexto(0,4)+"-"+dataEfeito.subTexto(4,2)+"-"+dataEfeito.subTexto(6,2);
  nroProcessoJudicial = linha.subTexto(28, 49);
  nroProcessoAdministrativo = linha.subTexto(78, 25);
  observacoes = linha.subTexto(103, 249);
  codigoUa = linha.subTexto(353, 8);
  codigoUf = linha.subTexto(360, 2);
  codigoMunicipio = linha.subTexto(362, 4);
  dtOcorrencia = linha.subTexto(366, 8);
  dataOcorrencia = dtOcorrencia.subTexto(0,4)+"-"+dtOcorrencia.subTexto(4,2)+"-"+dtOcorrencia.subTexto(6,2);
  nroOpcao = linha.subTexto(380, 9);
  nroOpcaoMei = linha.subTexto(389, 9);

  natureza = '';
  se (natEvento == '1') {
    natureza = 'MEDIDA_JUDICIAL';
  }
  se (natEvento == '2') {
    natureza = 'ATO_ADMINISTRATIVO';
  }
  se (natEvento == '3') {
    natureza = 'OPCAO_CONTRIBUINTE';
  }
  se (natEvento == '4') {
    natureza = 'EXCLUSAO_COMUNICACAO_OBRIGATORIA';
  }
  se (natureza.vazio()) {
    suspender "A natureza '${natEvento}' na linha ${nroLinha} não é válida.";
  }

  descricao = observacoes;
  se (descricao.vazio()) {
    descricao = 'Descrição padrão';
  }

  responsavel = '';
  se (!codigoMunicipio.vazio()) {
    responsavel += 'Município ' + codigoMunicipio;
  }
  se (!codigoUf.vazio()) {
    responsavel += ' (' + codigoUf + ')';
  }
  
  evento = [
    cnpjContribuinte: cnpj,
    dataEfeito: dtEfeito,
    dataOcorrencia: dataOcorrencia,
    comentario: observacoes,
    naturezaEvento: natureza,
    codigoEvento: codigoEvento,
    dataFatoMotivador: dtFatoGerador,
    codigoUA: codigoUa,
    codigoRelacaoSimples: nroOpcao,
    codigoRelacaoMei: nroOpcaoMei,
    processo: nroProcessoJudicial.removeEspacos.vazio() ? nroProcessoAdministrativo.removeEspacos : nroProcessoJudicial.removeEspacos,
    descricao: descricao,
    responsavel: responsavel
  ];

  retorno = FonteTributos.simplesnacional.eventos.cria(conteudo: evento);

  imprimir retorno;
}