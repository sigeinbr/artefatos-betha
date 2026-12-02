//PARAMETROS
opcaoIsencao = parametros?.isentoImune?.valor
opcaoIsencao = opcaoIsencao.split(',').join("','")

esquema = [
  codigoImovel			: Esquema.inteiro,
  inscricaoImobiliaria	: Esquema.caracter,
  bairro 	 			: Esquema.caracter,
  logradouro			: Esquema.caracter,
  contribuinte			: Esquema.caracter,
  nroDocumento			: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema);

mapaImoveis = [:];
listaImoveis = [];

dadosCampos = Dados.tributos.v2.imoveis.camposAdicionais.busca(ordenacao: "ano desc", criterio: "campoAdicional.titulo = 'ISENTO/ IMUNE DE IPTU' and opcoes is not null")
for(def item : dadosCampos){
  if(!mapaImoveis[item.idImovel]){
    mapaImoveis[item.idImovel] = ["ano":item.ano, "opcao":item.opcoes]
  }
}

mapaImoveis.each{ k, v ->
  if(v["opcao"] == opcaoIsencao){
    listaImoveis << k;
  }
}

listaImoveis.collate(50).each { ids ->
  dadosImoveis = Dados.tributos.v2.imoveis.busca(criterio: "id in (" + ids.join(',') + ")")
  for(def item : dadosImoveis){
    fonte.inserirLinha(linha = [
      codigoImovel		   : item.codigo,
      inscricaoImobiliaria : item.inscricaoImobiliariaFormatada,
      bairro 	 		   : item.bairro.nome,
      logradouro		   : item.logradouro.nome,
      contribuinte		   : item.responsavel.nome,
      nroDocumento		   : item.responsavel.cpfCnpj
    ])   
  }
}

retornar fonte;   

