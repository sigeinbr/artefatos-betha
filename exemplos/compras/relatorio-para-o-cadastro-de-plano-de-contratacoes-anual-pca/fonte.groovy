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
  
  idDfd: Esquema.caracter,
  numero: Esquema.caracter,
  numeroDfd: Esquema.caracter,
  anoDfd: Esquema.caracter,
  objeto: Esquema.caracter,
  grauPrioridade: Esquema.caracter,
  dataContratacao: Esquema.caracter,
  codigoContratacao: Esquema.caracter,
  nomeContratacaoFutura: Esquema.caracter,
   
  listItens: Esquema.objeto([
    numero: Esquema.inteiro,
    descricao: Esquema.caracter,
    especificacao: Esquema.caracter,
    unidade: Esquema.caracter,
    quantidade: Esquema.numero,
    valorUnitario: Esquema.numero,
    valorTotal: Esquema.numero,
    valorOrcamentario: Esquema.numero,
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
idPCA = parametros.id.selecionados.valor

ehAmbiente = true

if(Integer.valueOf(idPCA[0]) == 0){
  ehAmbiente = false 
}

criterioRegex = ['PCA']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinatura,
                                             ehAmbiente, 
                                             criterioRegex,
                                             debug = true)  

if(!ehAmbiente){
  if(!pEntidade && !pAnoPca){
    suspender "Deve ser informado Entidade ou Ano do PCA desejado para emissão!"
  }else{
    if(pAnoPca && !pEntidade){
      criterioPca = "anoPCA = $pAnoPca"
    }else if(pEntidade && !pAnoPca){
      criterioPca = "entidadeGestora.id = $pEntidade"
    }else{
      criterioPca = "entidadeGestora.id = $pEntidade and anoPCA = $pAnoPca"
    }
  }
}else{
  criterioPca = "id in (${idPCA.join(', ')})"
}

mapPca = fontePlanoContratacaoAnual.busca(criterio: criterioPca, campos: "id, entidade(nome), anoPCA, dataCriacao, situacaoPCA, valorTotalEstimado, quantidadeItens").collectEntries{[
  (it.id): [
    idPca: it.id,
    entidadePca: it.entidade.nome,
    anoPca: it.anoPCA,
    dataPca: it.dataCriacao.format("dd/MM/yyyy"),
    situacaoPca: it.$situacaoPCA.descricao,
    valorEstimadoPca: it.valorTotalEstimado,
    quantidadeItensPca: it.quantidadeItens,
    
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

mapDfd = [:]

mapPca.keySet().collate(100).each{ idPca ->
  
  filtroItens = "pca.id in (${idPca.join(', ')})"
  
  dadosItens = fonteItens.busca(criterio: filtroItens, campos: "documentoFormalizacaoDemanda(id, planoContratacaoAnual(id), numeroDocumento, parametroExercicio(exercicio), descricaoObjeto, grauPrioridade, data, dataContratacao, codigoContratacaoFutura, nomeContratacaoFutura), numeroItem, materialEspecificacao(material(descricao), descricao, unidadeMedida(simbolo)), quantidade, valorUnitario, valorTotal, valorOrcamentario").each{ itemItens ->
    
    chave = itemItens.documentoFormalizacaoDemanda.id
    idPca = itemItens.documentoFormalizacaoDemanda.planoContratacaoAnual.id
    
    if(!mapDfd[chave]){
      mapDfd[chave] = mapPca[idPca]
      mapDfd[chave] += [
        idDfd: itemItens.documentoFormalizacaoDemanda.id,
        numero: itemItens.documentoFormalizacaoDemanda.numeroDocumento + "/" + itemItens.documentoFormalizacaoDemanda.parametroExercicio.exercicio,
        numeroDfd: itemItens.documentoFormalizacaoDemanda.numeroDocumento,
        anoDfd: itemItens.documentoFormalizacaoDemanda.parametroExercicio.exercicio,
        objeto: itemItens.documentoFormalizacaoDemanda.descricaoObjeto,
        grauPrioridade: itemItens.documentoFormalizacaoDemanda.grauPrioridade.equals("BAIXO") ? "Baixo" :
        				itemItens.documentoFormalizacaoDemanda.grauPrioridade.equals("MEDIO") ? "Médio" : "Alto",
        dataContratacao: itemItens.documentoFormalizacaoDemanda.dataContratacao.ano != 1800 ? itemItens.documentoFormalizacaoDemanda.dataContratacao.format("dd/MM/yyyy") : "",
        codigoContratacao: itemItens.documentoFormalizacaoDemanda.codigoContratacaoFutura,
        nomeContratacaoFutura: itemItens.documentoFormalizacaoDemanda.nomeContratacaoFutura,
        listItens: [[
          numero: itemItens.numeroItem,
          descricao: itemItens.materialEspecificacao.material.codigoMaterial + ' - ' + itemItens.materialEspecificacao.material.descricao,
          especificacao: itemItens.materialEspecificacao.descricao,
          unidade: itemItens.materialEspecificacao.unidadeMedida.simbolo,
          quantidade: itemItens.quantidade,
          valorUnitario: itemItens.valorUnitario,
          valorTotal: itemItens.valorTotal,
          valorOrcamentario: itemItens.valorOrcamentario,
        ]]
      ]
    }else{
      mapDfd[chave]['listItens'] << [
        numero: itemItens.numeroItem,
        descricao: itemItens.materialEspecificacao.material.codigoMaterial + ' - ' + itemItens.materialEspecificacao.material.descricao,
        especificacao: itemItens.materialEspecificacao.descricao,
        unidade: itemItens.materialEspecificacao.unidadeMedida.simbolo,
        quantidade: itemItens.quantidade,
        valorUnitario: itemItens.valorUnitario,
        valorTotal: itemItens.valorTotal,
        valorOrcamentario: itemItens.valorOrcamentario,
      ]
    }
  }
}

mapDfd = mapDfd.sort{a, b -> a.value.get('anoPca') <=> b.value.get('anoPca') ?: a.value.get('numeroDfd') <=> b.value.get('numeroDfd') ?: a.value.get('anoDfd') <=> b.value.get('anoDfd')}

mapDfd.each{ chave, valor ->
  imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte;    