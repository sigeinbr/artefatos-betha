enumerador = importar "enumerador";
DadosPrincipal = Dados.tributos.v2;

esquema = [
  economico: Esquema.objeto([
    codigo: Esquema.inteiro,
    nome: Esquema.caracter,
  ]),
  contribuinte: Esquema.objeto([
    codigo: Esquema.inteiro,
    cpfCnpj: Esquema.caracter,
  	nome: Esquema.caracter,
  ]),
  atividade: Esquema.caracter,
  dtMovimentacao: Esquema.data,
  nroProcesso: Esquema.caracter,
  nroDocumento:Esquema.inteiro,
  
];
fonte = Dados.dinamico.v2.novo(esquema);

certidao = DadosPrincipal.certidaoBaixaAtividade.busca(parametros: [
	ano: parametros.ano.valor, 	
	nroDocumento: parametros.nroDocumento.valor
], primeiro: true);

se (certidao) {
  cnae = DadosPrincipal.economico.atividades.busca(criterio: "principal = 'SIM'", parametros: [
    idEconomico: certidao.economico.id
  ], primeiro: true);
  linha = [
    economico: [
      codigo: certidao.economico.codigo,
      nome: certidao.economico.nomeFantasia
    ],
    contribuinte: [
      codigo: certidao.contribuinte.codigo,
      cpfCnpj: certidao.contribuinte.cpfCnpj,
      nome: certidao.contribuinte.nome
    ],
    atividade: cnae.atividade?.descricao,
     dtMovimentacao: Datas.dataHora(certidao.dtMovimentacao?.ano,certidao.dtMovimentacao?.mes, certidao.dtMovimentacao?.dia, 12, 00),
     nroProcesso:certidao.nroProcesso,
    nroDocumento:certidao.nroDocumento,
    
  ]
  imprimir linha;
  fonte.inserirLinha(linha);
}

retornar fonte;