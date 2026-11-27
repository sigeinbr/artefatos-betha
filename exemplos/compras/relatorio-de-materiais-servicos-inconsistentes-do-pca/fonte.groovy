utilitarios = Scripts.utilitarios_compras_cloud.importar();

// Gera a definição da fonte de dados dinâmica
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
  
  anoPca: Esquema.caracter,
  entidadePca: Esquema.caracter,
  dataPca: Esquema.caracter,
  situacaoPca: Esquema.caracter,
  valorEstimadoPca: Esquema.numero,
  quantidadeItensPca: Esquema.numero,
  
  listItens: Esquema.objeto([
    idDfd: Esquema.caracter,
    numeroDfd: Esquema.caracter,
    anoDfd: Esquema.caracter,
    numero: Esquema.inteiro,
    descricao: Esquema.caracter,
    especificacao: Esquema.caracter,
    tipoMaterial: Esquema.caracter,
    catalogoUtilizadoPca: Esquema.caracter,
    categoriaPca: Esquema.caracter,
    codigoGrupoClassePca: Esquema.caracter,
    descricaoGrupoClassePca: Esquema.caracter,
    inconsistente: Esquema.caracter,
  ]),
  
  listaAssinaturas: Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
  ]),
]

//FONTES DE DADOS
fonte = Dados.dinamico.v2.novo(esquema);
fonteEntidades = Dados.compras.v1.entidades;
fonteItens = Dados.compras.v1.documentoFormalizacaoDemanda.itens;
fontePlanoContratacaoAnual = Dados.compras.v1.planoContratacaoAnual;
fonteMateriais = Dados.compras.v1.materiais;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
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

//PARÂMETROS E CRITÉRIOS
pEntidade = parametros.pEntidade.selecionado?.valor
pAnoPca = parametros.pAnoPca?.valor
p_assinatura = parametros.pAssinantes.selecionado?.valor
pDemonstrarInconsistentes = parametros.pDemonstrarInconsistentes.selecionado.valor

listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(p_assinatura)

criterioPca = "entidadeGestora.id = $pEntidade and anoPCA = $pAnoPca"

mapPca = fontePlanoContratacaoAnual.busca(criterio: criterioPca, campos: "id, entidade(nome), anoPCA, dataCriacao, situacaoPCA, valorTotalEstimado, quantidadeItens").collectEntries{[
  (it.id): [
    idPca: it.id,
    entidadePca: it.entidade.nome,
    anoPca: it.anoPCA,
    dataPca: it.dataCriacao.format("dd/MM/yyyy"),
    situacaoPca: it.$situacaoPCA.descricao,
    valorEstimadoPca: it.valorTotalEstimado,
    quantidadeItensPca: it.quantidadeItens,
    listItens: [],
    
    listaAssinaturas: listaAssinaturas,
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
  ]
]}

if(mapPca.isEmpty()){
  suspender 'Não existe PCA gerado para o exercício e entidade gestora informados!'
}

mapDfd = [:]
lIdsItensDfds = []
lIdsInconsistentes = []

mapPca.keySet().collate(100).each{ idPca ->
  
  filtroItens = "pca.id in (${idPca.join(', ')})"
  
  dadosItens = fonteItens.busca(criterio: filtroItens, campos: "documentoFormalizacaoDemanda(id, planoContratacaoAnual(id), numeroDocumento, parametroExercicio(exercicio), descricaoObjeto, grauPrioridade, data, dataContratacao, codigoContratacaoFutura, nomeContratacaoFutura), numeroItem, materialEspecificacao(material(id, codigoMaterial, descricao, tipoMaterial, catalogoUtilizadoPca, categoriaPca, codigoGrupoPca, codigoClassePca, descricaoGrupoPca, descricaoClassePca), descricao, unidadeMedida(simbolo)), quantidade, valorUnitario, valorTotal, valorOrcamentario").each{ itemItens ->

    chave = itemItens.documentoFormalizacaoDemanda.planoContratacaoAnual.id
    lIdsItensDfds << itemItens.materialEspecificacao.material.id
    tipoMaterial = itemItens.materialEspecificacao.material.tipoMaterial
    
    catalogoUtilizadoPca = getCatalogoPca(itemItens.materialEspecificacao.material.catalogoUtilizadoPca)
    categoriaPca = getCategoriaPca(itemItens.materialEspecificacao.material.categoriaPca)
    
    codigoGrupoClassePca = tipoMaterial.equals("SERVICO") ? itemItens.materialEspecificacao.material.codigoGrupoPca : itemItens.materialEspecificacao.material.codigoClassePca
    descricaoGrupoClassePca = tipoMaterial.equals("SERVICO") ? itemItens.materialEspecificacao.material.descricaoGrupoPca : itemItens.materialEspecificacao.material.descricaoClassePca

    inconsistente = catalogoUtilizadoPca.equals("") || categoriaPca.equals("") || codigoGrupoClassePca.equals("") || descricaoGrupoClassePca.equals("")

    mapPca[chave]['listItens'] << [
      idDfd: itemItens.documentoFormalizacaoDemanda.id,
      numero: itemItens.documentoFormalizacaoDemanda.numeroDocumento + "/" + itemItens.documentoFormalizacaoDemanda.parametroExercicio.exercicio,
      numeroDfd: itemItens.documentoFormalizacaoDemanda.numeroDocumento,
      anoDfd: itemItens.documentoFormalizacaoDemanda.parametroExercicio.exercicio,
      id: itemItens.materialEspecificacao.material.id,
      numero: itemItens.numeroItem,
      descricao: itemItens.materialEspecificacao.material.codigoMaterial + ' - ' + itemItens.materialEspecificacao.material.descricao,
      especificacao: "(" + itemItens.materialEspecificacao.material.codigoMaterial + ") " + itemItens.materialEspecificacao.descricao,
      tipoMaterial: tipoMaterial,
      catalogoUtilizadoPca: catalogoUtilizadoPca,
      categoriaPca: categoriaPca,
      codigoGrupoClassePca: codigoGrupoClassePca,
      descricaoGrupoClassePca: descricaoGrupoClassePca,
      inconsistente: inconsistente,
    ]
  }
}

imprimir 'mapPca: ' + mapPca

def getCatalogoPca(catalogo){
  switch(catalogo){
    case 'CNBS': dado = 'CNBS';break;
    case 'OUTROS': dado = 'Outros';break;
    default: dado = "";
  }
  
  return dado
}


def getCategoriaPca(categoria){
  switch(categoria){
    case 'MATERIAL': dadoC = 'Material';break;
    case 'SERVICO': dadoC = 'Serviço';break;
    case 'OBRAS': dadoC = 'Obras';break;
    case 'SERVICOS_ENGENHAERIA': dadoC = 'Serviços de Engenharia';break;
    case 'SOLUCOES_TIC': dadoC = 'Soluções de TIC';break;
    case 'LOCACAO_IMOVEIS': dadoC = 'Locação de Imóveis';break;
    case 'ALIENACAO_CONCESSAO_PERMISSAO': dadoC = 'Alienação/Concessão/Permissão';break;
    case 'OBRAS_SERVIÇOS_ENGENHARIA': dadoC = 'Obras e Serviços de Engenharia';break;
    default: dadoC = "";
  }

  return dadoC
}

mapPca = mapPca.sort{a, b -> a.value.get('anoPca') <=> b.value.get('anoPca') ?: a.value.get('numeroDfd') <=> b.value.get('numeroDfd') ?: a.value.get('anoDfd') <=> b.value.get('anoDfd') ?: a.value.get('numero') <=> b.value.get('numero')}

mapPca.each{ chave, valor ->
  
  if(pDemonstrarInconsistentes.equals("S")){
    valor.listItens.removeAll { it.inconsistente == false }
  }

  if(!valor.listItens.isEmpty()){
    fonte.inserirLinha(valor)
  }
}

retornar fonte;    