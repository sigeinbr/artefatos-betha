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
  
  entidadeNome: Esquema.caracter,
  entidadeId: Esquema.caracter,
  processoAdministrativo: Esquema.caracter,
  materialDescricao: Esquema.caracter,
  materialCodigo: Esquema.caracter,
  especificacaoDescricao: Esquema.caracter,
  especificacaoCodigo: Esquema.caracter,
]

//PARÂMETROS
pEntidade = parametros.pEntidade.selecionado.valor
pDataInicial = parametros.pDataInicial.valor.format("yyyy-MM-dd")
pDataFinal = parametros.pDataFinal.valor.format("yyyy-MM-dd")
pProcesso = parametros.pProcesso.selecionados?.valor

//FONTES DE DADOS
fonte = Dados.dinamico.v2.novo(esquema);
fonteEntidades = Dados.compras.v1.entidades;
fonteItens = Dados.compras.v1.processosAdministrativos.itens;
fontePublicacoes = Dados.compras.v1.processosAdministrativos.publicacoes;
fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;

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

dadosItensSemCatMatSer = []

criterioProcessos = "entidade.id = $pEntidade and dataProcesso >= $pDataInicial and dataProcesso <= $pDataFinal"

if(pProcesso){
  criterioProcessos += " and id in (${pProcesso.join(', ')})"
}

//Buscar processos baseado nos parâmetros informados
idsProcessos = fonteProcessosAdministrativos.busca(criterio: criterioProcessos, campos: "id").collect{ it.id }

//Buscar itens dos procesos que estão com CATMAT ou CATSER não preenchidos
idsProcessos.unique().collate(200).each{ idsProcessos ->
  itensProcessos = fonteItens.busca(criterio: "configuracao.processoAdministrativo.id in (${idsProcessos.join(', ')})", campos: "entidade(id, nome), configuracao(processoAdministrativo(numeroProcesso, parametroExercicio(exercicio))), material(codigoMaterial, descricao), materialEspecificacao(identificadorComprasNet, descricao, codigoEspecificacao)").each{ itemItens ->
    
    if(!itemItens.materialEspecificacao.identificadorComprasNet || itemItens.materialEspecificacao.identificadorComprasNet == 0){
      dadosItensSemCatMatSer << itemItens
    }
  }
}

imprimir 'idsProcessos: ' + idsProcessos
imprimir 'dadosItensSemCatMatSer: ' + dadosItensSemCatMatSer

dadosItensSemCatMatSer = dadosItensSemCatMatSer.sort{ a, b -> a.configuracao.processoAdministrativo.parametroExercicio.exercicio <=> b.configuracao.processoAdministrativo.parametroExercicio.exercicio ?: a.configuracao.processoAdministrativo.numeroProcesso <=> b.configuracao.processoAdministrativo.numeroProcesso ?: a.material.codigoMaterial <=> b.material.codigoMaterial ?: a.materialEspecificacao.codigoEspecificacao <=> b.materialEspecificacao.codigoEspecificacao }

//Alimenta a fonte de dados para emitir no relatóio
dadosItensSemCatMatSer.each{ itemMateriais ->
  
  imprimir 'Processo: ' + itemMateriais.configuracao.processoAdministrativo.numeroProcesso + "/" + itemMateriais.configuracao.processoAdministrativo.parametroExercicio.exercicio + " | Material: " + itemMateriais.material.codigoMaterial + " | Especificação: " + itemMateriais.materialEspecificacao.codigoEspecificacao
  
  fonte.inserirLinha([
    entidadeNome: itemMateriais.entidade.nome,
    entidadeId: itemMateriais.entidade.id,
    processoAdministrativo: itemMateriais.configuracao.processoAdministrativo.numeroProcesso + "/" + itemMateriais.configuracao.processoAdministrativo.parametroExercicio.exercicio,
    materialDescricao: itemMateriais.material.descricao,
    materialCodigo: itemMateriais.material.codigoMaterial,
    especificacaoDescricao: itemMateriais.materialEspecificacao.descricao,
    especificacaoCodigo: itemMateriais.materialEspecificacao.codigoEspecificacao,
    
    entidade_cnpj: entidade_cnpj,
    entidade_bairro: entidade_bairro,
    entidade_endereco: entidade_endereco,
    entidade_numero: entidade_numero,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
    entidade_cep: entidade_cep,
    entidade_telefone: entidade_telefone,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_nomeMunicipio: entidade_nomeMunicipio,
  ])
}


retornar fonte