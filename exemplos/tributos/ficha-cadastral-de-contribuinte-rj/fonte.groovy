idContribuinte = parametros.idContribuinte.selecionado.valor;

esquema = [
  codigo: Esquema.caracter,
  nome: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  endereco: Esquema.caracter,
  telefone: Esquema.caracter,
  email: Esquema.caracter,
  dtObito: Esquema.caracter,
  nroRg: Esquema.caracter,
  situacao: Esquema.caracter,
  inscricaoMunicipal: Esquema.caracter,
  inscricaoEstadual: Esquema.caracter,
  tipoPessoa: Esquema.caracter,
  porteEmpresa: Esquema.caracter,
  nomeMae: Esquema.caracter,
  nomePai: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

contribuinte = Dados.tributos.v2.contribuintes.busca(criterio: "id = $idContribuinte", primeiro:true)
imprimir contribuinte

nomeMae = Dados.tributos.v2.contribuinte.camposAdicionais.busca(criterio: "campoAdicional.titulo = 'Filiação Mãe'",ordenacao: "dhCampo desc",primeiro:true)?.texto?:""

nomePai = Dados.tributos.v2.contribuinte.camposAdicionais.busca(criterio: "campoAdicional.titulo = 'Filiação Pai'",ordenacao: "dhCampo desc",primeiro:true)?.texto?:""

linha = [
  codigo: contribuinte.codigo?:"-",
  nome: contribuinte.nome?:"-",
  cpfCnpj: contribuinte.cpfCnpj?:"-",
  endereco: contribuinte.enderecoPrincipalFormatado?:"-",  
  telefone: contribuinte.telefone?:"-", 
  email: contribuinte.email?:"-", 
  dtObito: Datas.ano(contribuinte.pessoaFisica.dtObito) == 1800 ? "-" : contribuinte.pessoaFisica.dtObito.formatar("dd/MM/yyyy"), 
  nroRg: contribuinte.pessoaFisicaDocumentos?.nroRg?:"-", 
  situacao: contribuinte.situacao?.valor?:"-", 
  inscricaoMunicipal: contribuinte.inscricaoMunicipal?:"-", 
  inscricaoEstadual: contribuinte.pessoaJuridica?.inscricaoEstadual?:"-", 
  tipoPessoa: contribuinte.tipoPessoa?.valor?:"-",
  porteEmpresa: contribuinte.tipoPessoa.valor == 'JURIDICA' ? contribuinte.pessoaJuridica.porteEmpresa.descricao : "-",
  nomeMae: nomeMae,
  nomePai: nomePai
];
imprimir linha
fonte.inserirLinha(linha);

retornar fonte;