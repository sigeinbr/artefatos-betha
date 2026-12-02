FonteTributos = Dados. tributos.v2;

arquivo = Arquivo.ler(parametros.arquivo.valor, 'txt');

nroLinha = 0;

percorrer(enquanto: { arquivo.contemProximaLinha() }) {
  nroLinha = nroLinha + 1;
  linha = arquivo.lerLinha();
  
  if (!linha) {
  	return;
  }
  
  CNPJ = linha.subTexto(0, 8);
  dtIni = linha.subTexto(8, 8);
  dataInicio = dtIni.subTexto(0,4)+"-"+dtIni.subTexto(4,2)+"-"+dtIni.subTexto(6,2);
  
  dtFim = linha.subTexto(16, 8);
  se(dtFim.removeEspacos.vazio() || dtFim == '00000000'){
  	dataFim = nulo;  
  }senao{
  	dataFim = dtFim.subTexto(0,4)+"-"+dtFim.subTexto(4,2)+"-"+dtFim.subTexto(6,2);
  }
 
  identificadorCancelamento = linha.subTexto(24, 1);
  nroOpcao = linha.subTexto(25, 9);
  nroOpcaoMei = linha.subTexto(34, 9);

  periodo = [
  	cnpjContribuite : CNPJ,
    dataInicio : dataInicio,
    dataFim : dataFim,
    identificacaoCancelamento : identificadorCancelamento,
    numeroOpcaoSimples : nroOpcao,
    numeroOpcaoMei : nroOpcaoMei
  ];
  
  retorno = FonteTributos.simplesnacional.periodos.cria(conteudo: periodo);

  esperar 200;
  
  imprimir retorno;
}
