esquema = [
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  
  tipoSancao: Esquema.caracter,
  periodoInicialSancao: Esquema.caracter,
  periodoFinalSancao: Esquema.caracter,
  contrato: Esquema.caracter,
  processo: Esquema.caracter,
  processoSancionario: Esquema.caracter,
  dataCadastro: Esquema.caracter,
  fornecedor: Esquema.caracter,
  documentoFornecedor: Esquema.caracter,
  fundamentoLegal: Esquema.caracter,
  motivo: Esquema.caracter,
  
  listaAssinaturas: Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ]),
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteEntidades = Dados.frotas.v1.entidades;
fonteSancoes = Dados.compras.v1.sancoes;
fonteGruposAssinantes = Dados.contratos.v1.gruposAssinantes;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = itemEntidades?.cep ?: "";  
  entidade_telefone = itemEntidades?.telefone ?: "";
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}

pEntidade = parametros.pEntidade.selecionado
pContratacao = parametros.pContratacao.selecionados?.valor
pDataInicial = parametros.pDataInicial.valor?.format("yyyy-MM-dd")
pDataFinal = parametros.pDataFinal.valor?.format("yyyy-MM-dd")
pAssinantes = parametros.pAssinantes.selecionado
pFornecedor = parametros.pFornecedor.selecionados?.valor
pDataInicialCadastro = parametros.pDataInicialCadastro.valor?.format("yyyy-MM-dd")
pDataFinalCadastro = parametros.pDataFinalCadastro.valor?.format("yyyy-MM-dd")
pProcesso = parametros.pProcesso.selecionados?.valor

listaAssinaturas = []

if(pAssinantes){
  dadosGruposAssinantes = fonteGruposAssinantes.busca(criterio: "grupoAssinatura.id = $pAssinantes", campos: "responsavel(pessoa(nome, cpfCnpj), funcao, complementoFuncao)").each{ itemGruposAssinantes ->
    
    listaAssinaturas << [
      nome: itemGruposAssinantes.responsavel.pessoa.nome,
      cpf: itemGruposAssinantes.responsavel.pessoa.cpfCnpj,
      funcao: itemGruposAssinantes.responsavel.funcao,
      complemento: itemGruposAssinantes.responsavel.complementoFuncao
    ]
  }
}

criterioSancao = "entidade.id = $pEntidade"

if(pContratacao){
  criterioSancao += " and idContratacao in (${pContratacao.join(', ')})"
}

if(pProcesso){
  criterioSancao += " and idProcessoAdm in (${pProcesso.join(', ')})"
}

if(pDataInicial){
  criterioSancao += " and dataInicialPeriodo >= $pDataInicial"
}

if(pDataFinal){
  criterioSancao += " and dataFinalPeriodo <= $pDataFinal"
}

if(pDataInicialCadastro){
  criterioSancao += " and dataSancao >= $pDataInicialCadastro"
}
if(pDataFinalCadastro){
  criterioSancao += " and dataSancao <= $pDataFinalCadastro"
}

if(pFornecedor){
  criterioSancao += " and contratacao.fornecedor.id in (${pFornecedor.join(', ')})"
}

dadosSancoes = fonteSancoes.busca(ordenacao: "contratacao.fornecedor.pessoa.nome asc", criterio: criterioSancao, campos: "numeroTermoContrato, anoContrato, numeroProcesso, anoProcesso, processoAdministrativoSancao, tipoSancao(descricao), motivoSancao, fundamentoLegal, dataFinalPeriodo, dataInicialPeriodo, dataHoraCriacao, fornecedor(pessoa(cpfCnpj, nome))").each{ itemSancoes ->

  dataJson = JSON.ler(itemSancoes.toString())
  dataHoraCriacao = dataJson.dataHoraCriacao.split(" ")[0].split("-")
  dataHoraCriacao = dataHoraCriacao[2] + "/" + dataHoraCriacao[1] + "/" + dataHoraCriacao[0]

  fonte.inserirLinha(
    tipoSancao: itemSancoes.tipoSancao.descricao,
    periodoInicialSancao: itemSancoes.dataInicialPeriodo.format("dd/MM/yyyy"),
    periodoFinalSancao: itemSancoes.dataFinalPeriodo.ano != 1800 ? itemSancoes.dataFinalPeriodo.format("dd/MM/yyyy") : "",
    contrato: itemSancoes.numeroTermoContrato ? itemSancoes.numeroTermoContrato + "/" + itemSancoes.anoContrato : "",
    processo: itemSancoes.numeroProcesso ? itemSancoes.numeroProcesso + "/" + itemSancoes.anoProcesso : "",
    processoSancionario: itemSancoes.processoAdministrativoSancao ? itemSancoes.processoAdministrativoSancao : "",
    dataCadastro: dataHoraCriacao,
    fornecedor: itemSancoes.fornecedor.pessoa.nome,
    documentoFornecedor: itemSancoes.fornecedor.pessoa.cpfCnpj,
    fundamentoLegal: itemSancoes.fundamentoLegal,
    motivo: itemSancoes.motivoSancao,
    entidade_cnpj: entidade_cnpj,
    entidade_bairro: entidade_bairro,
    entidade_endereco: entidade_endereco,
    entidade_cep: entidade_cep,
    entidade_numero: entidade_numero,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_nomeMunicipio: entidade_nomeMunicipio,
    listaAssinaturas: listaAssinaturas,
  )
}

retornar fonte