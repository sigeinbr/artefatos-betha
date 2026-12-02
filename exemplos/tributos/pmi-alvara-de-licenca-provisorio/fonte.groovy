enumerador = importar "enumerador";
enderecoUtils = importar "endereco_utils"

FONTE = Dados.tributos.v2;

camposAdicionais = { pContribuinte, pAno ->
  params =[idContribuinte: pContribuinte, ano: pAno];
  
  retornoCamposAdicionais = Dados.tributos.v2.contribuinte.camposAdicionais.busca(parametros: params)
  
  mapCamposAdicionais = [:]
  retornoCamposAdicionais.each{
    camposAdicionais ->
    chave = camposAdicionais.campoAdicional.titulo
    mapCamposAdicionais[chave] = camposAdicionais
  }
  retornar mapCamposAdicionais
}

esquema = [
  processo: Esquema.caracter,
  ano: Esquema.inteiro,
  socio: Esquema.caracter,
  ehMei: Esquema.caracter,
  nomeFantasia: Esquema.caracter,
  inscricaoImobiliaria: Esquema.caracter,
  dtEmissao: Esquema.caracter,
  dtInicio: Esquema.caracter,
  dataInicio: Esquema.caracter,
  dtValidade: Esquema.caracter,
  informacoesComplementares: Esquema.caracter,
  inscricaoMunicipal: Esquema.caracter,
  inscricaoEstadual: Esquema.caracter,
  nroDocumento: Esquema.inteiro,
  tipoAlvara: Esquema.caracter,
  idEconomico: Esquema.inteiro,
  nomeContribuinte: Esquema.caracter,
  nomeResponsavel: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  nrRegistro: Esquema.caracter,
  endereco: Esquema.caracter,
  tipoPessoa: enumerador.esquema,
  atividades: Esquema.lista(Esquema.objeto([
    cnae: Esquema.caracter,
    descricaoCnae: Esquema.caracter
  ])),
  juntaComercial: Esquema.caracter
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

fonteEntidades = Dados.compras.v1.entidades;
entidade = fonteEntidades.busca(campos: "nome, bairro, endereco, cep, numero, complemento, telefone, email, nomeEstado, nomeMunicipio, sigla", primeiro: true)

// COLETANDO ATIVIDADES ATIVAS DO ECONÔMICO
atividades = [];
dadosAtividades =  Dados.tributos.v2.economico.atividades.busca(parametros:[idEconomico: dados.economico.id])

percorrer (dadosAtividades) { itemAtividades ->
  atividade = [
    cnae: itemAtividades.atividade.codigoCnae,
    descricaoCnae: itemAtividades.atividade.descricao
  ];
  atividades << atividade;
} 
economico = [];
se (dados.economico?.codigo) {
  economico = FONTE.economicos.busca(criterio: "codigo = ${dados.economico.codigo}", primeiro: true);
}

contribuinte = dados.contribuinte ?: economico?.contribuinte;
dadosContribuintes = Dados.tributos.v2.contribuintes.busca(criterio: "id = " + dados.contribuinte.id, primeiro: true)

//PEGANDO DADOS DO SÓCIO E NÚMERO DO PROCESSO
dadosSocios = Dados.tributos.v2.contribuinte.socios.busca(parametros:["idContribuinte":dados.contribuinte.id])
dadosMovimentacoes = Dados.tributos.v2.economicos.movimentacoes.busca(ordenacao: "dhMovimentacao desc", criterio: "idEconomico = $dados.economico.id  and nroProcesso is not null", primeiro: true)

//PEGANDO MOVIMENTAÇÃO QUE TRÁS O NÚMERO DO PROCESSO DE JUNTA COMERCIAL
dadosJuntaComercial = Dados.tributos.v2.economicos.movimentacoes.busca(criterio: "idEconomico = $dados.economico.id").find{it.descricao =~ "Inserido via gerenciador de dados da empresa pelo processo com código de solicitação"}

//PREENCHENDO VARIÁVEL DE ENDEREÇO
endereco = enderecoUtils.alvara(dados, dados.economico.id)

//VERIFICANDO SE A EMPRESA É MEI
ehMei = FONTE.economicos.busca(criterio: "id = $economico.id and porteEmpresa = 'MICROEMPREENDEDOR_INDIVIDUAL'").size() > 0 ? "S" : "N";

//SE EXISTIR AQUELE TEXTO É CONSIDERADO JUNTA COMERCIAL, NÃO IMPORTA SE TENHA TAMBEM O ALTERADO,
//O IMPORTANTE É TER O INSERIDO
processoJuntaComercial = dadosJuntaComercial ? dadosJuntaComercial.descricao.split("'")[1] : ""

imprimir JSON.escrever("dados: $dados")

inicioAtividade = Dados.tributos.v2.economicos.movimentacoes.busca(criterio: "idEconomico = $dados.economico.id").findAll{it.descricao =~ "Início de Atividade Data"}.collect{it.descricao.substituir("Início de Atividade Data:","Início das Atividades:")}

inicioEconomico = inicioAtividade[0]

imprimir inicioEconomico


insc = Dados.tributos.v2.economico.camposAdicionais.busca(criterio:"campoAdicional.titulo = 'Inscrição Municipal'",ordenacao: "dtBase desc",parametros:["idEconomico":economico.id],primeiro:true).texto

proprietario = Dados.tributos.v2.imoveis.busca(criterio: "id = $economico.imovel.id",campos: "responsavel(nome, cpfCnpj)", primeiro:true)?:""

linha = [
  porte: economico.optanteMei?economico.optanteMei:'NAO',
  ano: dados.ano,
  processo: dadosJuntaComercial ? processoJuntaComercial : dadosMovimentacoes.nroProcesso,
  inscricaoImobiliaria: economico.imovel.inscricaoImobiliariaFormatada,
  socio: dadosSocios.collect{it -> it.socio.nome}.join(', '),
  dtEmissao: Datas.formatar(Datas.hoje(), 'dd/MM/yyyy'),
  dataInicio: economico.dhInicioAtividade.formatar("dd/MM/yyyy"),
  dtInicio: inicioEconomico,
  nomeFantasia: dados.economico.nomeFantasia,
  dtValidade: Datas.formatar(dados.dtValidade, 'dd/MM/yyyy'),
  informacoesComplementares: dados.informacoesComplementares,
  nroDocumento: dados.nroDocumento,
  tipoAlvara: dados.tipoAlvara,
  idEconomico: dados.economico.codigo,
  nomeContribuinte: dados.economico.nome,
  nomeResponsavel: proprietario == "" ? "" : "$proprietario.responsavel.nome",
  nomeEntidade: "$entidade.endereco, N° $entidade.numero, $entidade.bairro, $entidade.nomeMunicipio-$entidade.nomeEstado, CEP $entidade.cep, EMAIL: $entidade.email - TELEFONE: $entidade.telefone",
  cpfCnpj: contribuinte?.cpfCnpj,
  nrRegistro: dadosContribuintes?.pessoaJuridica?.nroRegistro?:"",
  endereco: endereco,
  atividades: atividades,
  tipoPessoa: contribuinte.tipoPessoa ? enumerador.converter(contribuinte.tipoPessoa) : [valor:"",descricao:""],
  inscricaoMunicipal: insc?:"",
  inscricaoEstadual: dadosContribuintes?.pessoaJuridica?.inscricaoEstadual,
  ehMei:ehMei,
  juntaComercial: dadosJuntaComercial ? 'S' : 'N'
];

imprimir JSON.escrever(linha)

fonte.inserirLinha(linha);


retornar fonte;