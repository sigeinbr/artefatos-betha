FONTE = Dados.tributos.v2;

enumerador = importar "enumerador";

esquema = [
  ano: Esquema.inteiro,
  dtEmissao: Esquema.data,
  dtValidade: Esquema.data,
  informacoesComplementares: Esquema.caracter,
  nroDocumento: Esquema.inteiro,
  tipoAlvara: Esquema.caracter,
  idEconomico: Esquema.inteiro,
  nomeContribuinte: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  nomeLogradouro: Esquema.caracter,
  numero: Esquema.caracter,
  complemento: Esquema.caracter,
  cep: Esquema.caracter,
  nomeBairro: Esquema.caracter,
  nomeCidade: Esquema.caracter,
  uf: Esquema.caracter,
  tipoPessoa: enumerador.esquema,
  atividades: Esquema.lista(Esquema.objeto([
    cnae: Esquema.caracter,
    descricaoCnae: Esquema.caracter
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

dados = FONTE.alvara.busca(
  parametros: [
    tipoAlvara: parametros.tipoAlvara?.valor, 
    ano: parametros.ano?.valor, 
    nroDocumento: parametros.nroDocumento?.valor
  ], 
  primeiro: true
);

subdados = FONTE.alvara.atividades.busca(
  parametros: [
    tipoAlvara: parametros.tipoAlvara?.valor, 
    ano: parametros.ano?.valor, 
    nroDocumento: parametros.nroDocumento?.valor
  ]
);

atividades = [];

percorrer (subdados) {
  se(item.economicoCnae?.situacao?.valor != 'DESATIVADO'){
  atividade = [
    cnae: item.economicoCnae.atividade.codigoCnae,
    descricaoCnae: item.economicoCnae.atividade.descricao
  ];
    atividades << atividade
  }
}

economico = [];
se (dados.economico?.codigo) {
  economico = FONTE.economicos.busca(criterio: "codigo = ${dados.economico.codigo}", primeiro: true);
}

contribuinte = dados.contribuinte ?: economico?.contribuinte;

linha = [
  ano: dados.ano,
  dtEmissao: dados.dtEmissao,
  dtValidade: dados.dtValidade,
  informacoesComplementares: dados.informacoesComplementares,
  nroDocumento: dados.nroDocumento,
  tipoAlvara: dados.tipoAlvara,
  idEconomico: dados.economico.codigo,
  nomeContribuinte: dados.economico.nome,
  cpfCnpj: contribuinte?.cpfCnpj,
  nomeLogradouro: dados.economico.logradouro.tipoLogradouroDescricao + ' ' + dados.economico.logradouro.nome,
  numero: dados.economico.numero,
  complemento: dados.economico.complemento,
  cep: dados.economico.cep,
  nomeBairro: dados.economico.bairro.nome,
  nomeCidade: dados.economico.municipio.nome,
  uf: dados.economico.municipio.estado.uf,
  atividades: atividades,
  tipoPessoa: contribuinte.tipoPessoa ? enumerador.converter(contribuinte.tipoPessoa) : ''
];

imprimir linha;

fonte.inserirLinha(linha);

retornar fonte;