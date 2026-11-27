esquema = [
  
  id: Esquema.inteiro,
  sequencial: Esquema.inteiro,
  dataCadastro: Esquema.data,
  situacao: Esquema.caracter,
  numeroCrc: Esquema.caracter,
  dataEmissao: Esquema.data,
  dataValidade: Esquema.data,
  dataCancelamento: Esquema.data,
  observacao: Esquema.caracter,
  fornecedor_pessoa_id: Esquema.inteiro,
  fornecedor_pessoa_cpfCnpj: Esquema.caracter,
  fornecedor_pessoa_nome: Esquema.caracter,
  fornecedor_porteEmpresa: Esquema.caracter,
  fornecedor_dataInclusao: Esquema.data,
  fornecedor_dataRegistro: Esquema.data,
  fornecedor_orgaoRegistroEmpresa: Esquema.caracter,
  fornecedor_numeroRegistro: Esquema.caracter,
  fornecedor_pessoa_inscricaoMunicipal: Esquema.caracter,
  fornecedorDocumento_sequencial: Esquema.inteiro,
  fornecedorDocumento_responsavel: Esquema.caracter,
  fornecedorDocumento_dataAtualizacao: Esquema.data,
  fornecedor_optanteSimples: Esquema.caracter,
  fornecedor_responsavel_pessoa_nome: Esquema.caracter,
  fornecedor_pessoa_pessoaJuridica_inscricaoEstadual: Esquema.caracter,
  entidade_id: Esquema.inteiro,
  entidade_nome: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_complemento: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  
  documento_dataValidade: Esquema.data,
  documento_dataEmissao: Esquema.data,
  documento_nroDocumento: Esquema.caracter,
  documento_id: Esquema.inteiro,
  tipoDocumento_descricao: Esquema.caracter,
  tipoDocumento_tipoCertidao: Esquema.caracter,
  tipoDocumento_validade: Esquema.inteiro,
  dataAssinatura: Esquema.data,
  
  numero: Esquema.caracter,
  complemento: Esquema.caracter,
  cep: Esquema.caracter,
  municipio_nome: Esquema.caracter,
  bairro_nome: Esquema.caracter,
  logradouro_nome: Esquema.caracter,
  municipio_estado_uf: Esquema.caracter,
  municipio_estado_pais_nome: Esquema.caracter,
  
  numeroTelefone: Esquema.caracter,
  
  email: Esquema.caracter,
  
  listaSocios: Esquema.lista(Esquema.objeto([
    socio_fornecedor_pessoa_nome: Esquema.caracter
  ])),
  
  listaCnaes: Esquema.lista(Esquema.objeto([
    codigo: Esquema.caracter,
    descricao: Esquema.caracter,
    primario: Esquema.caracter
  ])),
  
  assinantes: Esquema.objeto([
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    funcao: Esquema.caracter
  ])
];

fonte = Dados.dinamico.v2.novo(esquema);

/*Organiza os parâmetros recebidos*/
p_entidadeId = parametros.p_entidadeId.selecionado.valor ?: nulo;
p_fornecedorId = parametros.p_fornecedorId.selecionado.valor ?: nulo;
p_crcId = parametros.p_crcId.selecionado.valor ?: nulo;
pAssinantes = parametros.pAssinantes.selecionado ?: nulo;
pDataAssinatura = parametros.pDataAssinatura.valor

/*Percorrer conforme parâmetros*/
bFornecedorCRC = Dados.compras.v1.fornecedores.crc;
fonteGruposAssinantes = Dados.contratos.v1.gruposAssinantes;
fonteCnaes = Dados.contratos.v1.fornecedor.cnaes;

/*Configura as variáveis advindas de parâmetros de seleçao múltipla*/

/*se(p_entidadeId) {
p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("");
}*/

/*Define os campos extraídos da fonte*/
assinantes = []
assinantes << [
  nome: "Assinatura do Responsável",
  cpfCnpj: "",
  funcao: ""
]
if(pAssinantes){
  assinantes.clear()
  fonteGruposAssinantes.busca(criterio:"grupoAssinatura.id = $pAssinantes", ordenacao:"ordem asc", campos: "ordem, grupoAssinatura(nome), responsavel(pessoa(nome), funcao)").each{ itemAssinantes ->
    assinantes << [
	  nome: itemAssinantes.responsavel.pessoa.nome.toUpperCase(),
      cpfCnpj: itemAssinantes.responsavel.pessoa.cpfCnpj,
      funcao: itemAssinantes.responsavel.funcao
    ]
  }
}

listaSocios = [];
listaCnaes = [];


filtroCnaes = "fornecedor.id = $p_fornecedorId"

dadosCnaes = fonteCnaes.busca(criterio: filtroCnaes,campos: "cnae(id, descricao), primario").each{ itemCnaes ->
  
  listaCnaes << [
    codigo: itemCnaes.cnae.id.substring(0,2) + "." + itemCnaes.cnae.id.substring(2,4) + "-" + itemCnaes.cnae.id.substring(4,5) + "/" + itemCnaes.cnae.id.substring(5),
    descricao: itemCnaes.cnae.descricao,
    primario: itemCnaes.primario
  ]
}

criteriosCRC = "fornecedor.id = $p_fornecedorId and entidade.id = $p_entidadeId and id = $p_crcId";

camposCRC = "sequencial, dataCadastro, situacao, numeroCrc, dataEmissao, dataValidade, dataCancelamento, observacao, fornecedor(id,pessoa(id, cpfCnpj, nome, inscricaoMunicipal,pessoaJuridica(inscricaoEstadual)), porteEmpresa, dataInclusao, dataRegistro, orgaoRegistroEmpresa, numeroRegistro, optanteSimples, responsavel(pessoa(nome))), fornecedorDocumento(id, sequencial, responsavel, dataAtualizacao), entidade(id, nome, cnpj, bairro, endereco, cep, numero, complemento, telefone, email, site, nomeEstado, nomeMunicipio)";


buscaFornecedor = bFornecedorCRC.busca(criterio: criteriosCRC, campos: camposCRC)
for(def bFornecedorCRC : buscaFornecedor) {
  
  id = bFornecedorCRC.id ?: 0;
  sequencial = bFornecedorCRC.sequencial ?: 0;
  dataCadastro = bFornecedorCRC.dataCadastro ?: "";
  situacao = bFornecedorCRC.situacao ?: "";
  numeroCrc = bFornecedorCRC.numeroCrc ?: "";
  dataEmissao = bFornecedorCRC.dataEmissao ?: "";
  dataValidade = bFornecedorCRC.dataValidade ?: "";
  dataCancelamento = bFornecedorCRC.dataCancelamento ?: "";
  observacao = bFornecedorCRC.observacao ?: "";
  fornecedor_pessoa_id = bFornecedorCRC.fornecedor.pessoa.id ?: 0;
  fornecedor_pessoa_cpfCnpj = bFornecedorCRC.fornecedor.pessoa.cpfCnpj ?: "";
  fornecedor_pessoa_nome = bFornecedorCRC.fornecedor.pessoa.nome ?: "";
  fornecedor_porteEmpresa = bFornecedorCRC.fornecedor.porteEmpresa ?: "";
  fornecedor_dataInclusao = bFornecedorCRC.fornecedor.dataInclusao ?: "";
  fornecedor_dataRegistro = bFornecedorCRC.fornecedor.dataRegistro ?: "";
  fornecedor_orgaoRegistroEmpresa = bFornecedorCRC.fornecedor.orgaoRegistroEmpresa ?: "";
  fornecedor_numeroRegistro = bFornecedorCRC.fornecedor.numeroRegistro ?: "";
  fornecedor_pessoa_inscricaoMunicipal = bFornecedorCRC.fornecedor.pessoa.inscricaoMunicipal ?: 0;
  fornecedorDocumento_id = bFornecedorCRC.fornecedorDocumento.id ?: 0;
  fornecedorDocumento_sequencial = bFornecedorCRC.fornecedorDocumento.sequencial ?: 0;
  fornecedorDocumento_responsavel = bFornecedorCRC.fornecedorDocumento.responsavel ?: "";
  fornecedorDocumento_dataAtualizacao = bFornecedorCRC.fornecedorDocumento.dataAtualizacao ?: "";
  fornecedor_optanteSimples = bFornecedorCRC.fornecedor.optanteSimples ?: "";
  fornecedor_responsavel_pessoa_nome = bFornecedorCRC.fornecedor.responsavel.pessoa.nome ?: "";
  fornecedor_pessoa_pessoaJuridica_inscricaoEstadual = bFornecedorCRC.fornecedor.pessoa.pessoaJuridica.inscricaoEstadual ?: "";
  
  entidade_id = bFornecedorCRC?.entidade?.id ?: "";
  entidade_nome = bFornecedorCRC?.entidade?.nome ?: "";
  entidade_cnpj = bFornecedorCRC?.entidade?.cnpj ?: "";  
  entidade_endereco = bFornecedorCRC?.entidade?.endereco ?: "";
  entidade_numero = bFornecedorCRC?.entidade?.numero ?: "";
  entidade_bairro = bFornecedorCRC?.entidade?.bairro ?: "";
  entidade_nomeMunicipio = bFornecedorCRC?.entidade?.nomeMunicipio ?: "";
  entidade_nomeEstado = bFornecedorCRC?.entidade?.nomeEstado ?: "";
  entidade_cep = bFornecedorCRC?.entidade?.cep ?: "";  
  entidade_complemento = bFornecedorCRC?.entidade?.complemento ?: "";
  entidade_telefone = bFornecedorCRC?.entidade?.telefone ?: "";
  entidade_email = bFornecedorCRC?.entidade?.email ?: "";
  entidade_site = bFornecedorCRC?.entidade?.site ?: "";
  
  
  
  
  idFornecAux = bFornecedorCRC.fornecedor.id ?: 0;
  idPessoaAux = bFornecedorCRC.fornecedor.pessoa.id ?: 0;
  
  /*--------------------------------------------------------------------------------------------------------*/
  bFornecedorDocumentoItem = Dados.compras.v1.fornecedorDocumentosItem;
  
  criteriosDocumentoItem = "fornecedor.documnento.id = $fornecedorDocumento_id";
  camposDocumentoItem = "dataValidade, dataEmissao, nroDocumento, id, tipoDocumento(descricao, certidao, tipoCertidao, validade)";
  
  buscaFornecedorDocumentoItem = bFornecedorDocumentoItem.busca(criterio: criteriosDocumentoItem, campos: camposDocumentoItem)
  for(def bFornecedorDocumentoItem : buscaFornecedorDocumentoItem) {
    
    documento_dataValidade = bFornecedorDocumentoItem.dataValidade ?: "";
    documento_dataEmissao = bFornecedorDocumentoItem.dataEmissao ?: "";
    documento_nroDocumento = bFornecedorDocumentoItem.nroDocumento ?: "";
    documento_id = bFornecedorDocumentoItem.id ?: 0;
    tipoDocumento_descricao = bFornecedorDocumentoItem.tipoDocumento.descricao ?: "";
    tipoDocumento_tipoCertidao = bFornecedorDocumentoItem.tipoDocumento.tipoCertidao ?: "";
    tipoDocumento_validade = bFornecedorDocumentoItem.tipoDocumento.validade ?: 0;
    
    /*--------------------------------------------------------------------------------------------------------*/
    
    bFornecedorEndereco = Dados.compras.v1.pessoas.enderecos;
    
    criterioFornecEndereco = "pessoa.id = $idPessoaAux";
    camposFornecEndereco = "pessoa(id), numero, complemento, cep, municipio(nome, estado(uf, pais(nome))), bairro(nome), logradouro(nome)";
    
    bFornecEndereco = bFornecedorEndereco.busca(criterio: criterioFornecEndereco, campos: camposFornecEndereco, primeiro: true)
    numero = bFornecEndereco?.numero ?: "";
    complemento = bFornecEndereco?.complemento ?: "";
    cep = bFornecEndereco?.cep ?: "";
    municipio_nome = bFornecEndereco?.municipio?.nome ?: "";
    bairro_nome = bFornecEndereco?.bairro?.nome ?: "";
    logradouro_nome = bFornecEndereco?.logradouro?.nome ?: "";
    municipio_estado_uf = bFornecEndereco?.municipio?.estado?.uf ?: "";
    municipio_estado_pais_nome = bFornecEndereco?.municipio?.estado?.pais?.nome ?: "";
    
    
    /*--------------------------------------------------------------------------------------------------------*/
    
    bFornecedorTelefone = Dados.compras.v1.pessoas.telefones;
    
    criterioFornecTelefone = "pessoa.id = $idPessoaAux";
    camposFornecTelefone = "numero";
    
    bFornecTelefone = bFornecedorTelefone.busca(criterio: criterioFornecTelefone, campos: camposFornecTelefone, primeiro: true)
    numeroTelefone = bFornecTelefone?.numero ?: "";
    
    /*--------------------------------------------------------------------------------------------------------*/
    
    bFornecedorEmail = Dados.compras.v1.pessoas.emails;
    
    criterioFornecEmail = "pessoa.id = $idPessoaAux";
    camposFornecEmail = "email";
    
    bFornecEmail = bFornecedorEmail.busca(criterio: criterioFornecEmail, campos: camposFornecEmail, primeiro: true)
    
    email = bFornecEmail?.email ?: "";
    
    /*--------------------------------------------------------------------------------------------------------*/
    
    bFornecedoresSocios = Dados.compras.v1.fornecedores.socios;
    camposFornecSocios = "pessoa(nome)";
    criterioFornecSocios = "fornecedor.id = $idFornecAux";
    
    buscaFornecedoresSocios = bFornecedoresSocios.busca(criterio: criterioFornecSocios, campos: camposFornecSocios)
    for(def bFornecedoresSocios : buscaFornecedoresSocios) {
      listaSocios << [
        socio_fornecedor_pessoa_nome: bFornecedoresSocios.pessoa.nome ?: ""
      ];
    }
    
    /*--------------------------------------------------------------------------------------------------------*/
    
    fonte.inserirLinha([
      
      id: id,
      sequencial: sequencial,
      dataCadastro: dataCadastro,
      situacao: situacao,
      numeroCrc: numeroCrc,
      dataEmissao: dataEmissao,
      dataValidade: dataValidade,
      dataCancelamento: dataCancelamento,
      observacao: observacao,
      fornecedor_pessoa_id: fornecedor_pessoa_id,
      fornecedor_pessoa_cpfCnpj: fornecedor_pessoa_cpfCnpj,
      fornecedor_pessoa_nome: fornecedor_pessoa_nome,
      fornecedor_porteEmpresa: fornecedor_porteEmpresa,
      fornecedor_dataInclusao: fornecedor_dataInclusao,
      fornecedor_dataRegistro: fornecedor_dataRegistro,
      fornecedor_orgaoRegistroEmpresa: fornecedor_orgaoRegistroEmpresa,
      fornecedor_numeroRegistro: fornecedor_numeroRegistro,
      fornecedor_pessoa_inscricaoMunicipal: fornecedor_pessoa_inscricaoMunicipal,
      fornecedorDocumento_sequencial: fornecedorDocumento_sequencial,
      fornecedorDocumento_responsavel: fornecedorDocumento_responsavel,
      fornecedorDocumento_dataAtualizacao: fornecedorDocumento_dataAtualizacao,
      fornecedor_optanteSimples: fornecedor_optanteSimples,
      fornecedor_responsavel_pessoa_nome: fornecedor_responsavel_pessoa_nome,
      fornecedor_pessoa_pessoaJuridica_inscricaoEstadual: fornecedor_pessoa_pessoaJuridica_inscricaoEstadual,
      entidade_id: entidade_id,
      entidade_nome: entidade_nome,
      entidade_cnpj: entidade_cnpj,
      entidade_bairro: entidade_bairro,
      entidade_endereco: entidade_endereco,
      entidade_cep: entidade_cep,
      entidade_numero: entidade_numero,
      entidade_complemento: entidade_complemento,
      entidade_telefone: entidade_telefone,
      entidade_email: entidade_email,
      entidade_site: entidade_site,
      entidade_nomeEstado: entidade_nomeEstado,
      entidade_nomeMunicipio: entidade_nomeMunicipio,
      
      
      documento_dataValidade: documento_dataValidade,
      documento_dataEmissao: documento_dataEmissao,
      documento_nroDocumento: documento_nroDocumento,
      documento_id: documento_id,
      tipoDocumento_descricao: tipoDocumento_descricao,
      tipoDocumento_tipoCertidao: tipoDocumento_tipoCertidao,
      tipoDocumento_validade: tipoDocumento_validade,
      dataAssinatura: pDataAssinatura,
      
      numero: numero,
      complemento: complemento,
      cep: cep,
      municipio_nome: municipio_nome,
      bairro_nome: bairro_nome,
      logradouro_nome: logradouro_nome,
      municipio_estado_uf: municipio_estado_uf,
      municipio_estado_pais_nome: municipio_estado_pais_nome,
      
      numeroTelefone: numeroTelefone,
      
      email: email,
      
      listaSocios: listaSocios,
      listaCnaes: listaCnaes,
      assinantes: assinantes
    ]);
  }
}

retornar fonte;