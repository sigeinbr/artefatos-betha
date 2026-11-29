utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  dataIni: Esquema.caracter,
  dataFim: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ]))
];
	
fonte = Dados.dinamico.v2.novo(esquema);

codigoAssinatura = parametros.p_assinantes?.selecionado?.valor?:nulo;
dataIni = parametros.dataIni?.valor?:nulo;
dataFim = parametros.dataFim?.valor?:nulo;
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)


// Trata Data
dataIni = dataIni.format("dd/MM/yyyy");
dataFim = dataFim.format("dd/MM/yyyy");

if(codigoAssinatura == nulo || codigoAssinatura == ""){
  criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
}else{
  criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura";
}
camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento)";
ordenacaoAssinantes = "assinante.ordem asc";

assinantes = Dados.contabilidade
		.v1
		.assinatura
		.busca(criterio: criteriosAssinantes,
                       campos: camposAssinantes,
                       ordenacao: ordenacaoAssinantes);

percorrer(assinantes) { a ->
  listaAssinaturas << [
    nome: a.assinante.nome,
    cpf: a.assinante.cpfFormatado,
    funcao: a.assinante.funcao,
    complemento: a.assinante.complemento
  ];
}


fonte.inserirLinha([
  	dataIni: dataIni,
  	dataFim: dataFim,
	listaAssinaturas: listaAssinaturas
]);


retornar fonte;