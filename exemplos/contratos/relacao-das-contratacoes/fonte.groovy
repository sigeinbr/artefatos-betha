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
  
  sequencial: Esquema.inteiro,
  fornecedor: Esquema.caracter,
  numeroTermo: Esquema.inteiro,
  ano: Esquema.inteiro,
  dataAssinatura: Esquema.caracter,
  dataFimVigencia: Esquema.caracter,
  numeroProcesso: Esquema.inteiro,
  anoProcesso: Esquema.inteiro,
  valorOriginal: Esquema.numero,
  tipoObjeto: Esquema.caracter,
  objetoContratacao: Esquema.caracter,
  
  responsavel: Esquema.objeto([
    id: Esquema.inteiro,
    nome: Esquema.caracter,
    tipo: Esquema.caracter,
    dataInicio: Esquema.caracter,
    dataFim: Esquema.caracter
  ]),
  
  listAditivos: Esquema.objeto([
    sequencial: Esquema.inteiro,
    data:  Esquema.caracter,
    dataFinal:  Esquema.caracter,
    valor: Esquema.numero,
    tipo: Esquema.caracter,
    objeto: Esquema.caracter
  ]),
  
  listApostilamentos: Esquema.objeto([
    sequencial: Esquema.inteiro,
    data: Esquema.caracter,
    dataFinal: Esquema.caracter,
    tipo: Esquema.caracter,
    tipoAlteracao: Esquema.caracter,
    descricao: Esquema.caracter,
  ]),
  
  listRescisoes: Esquema.objeto([
    tipo: Esquema.caracter,
    data: Esquema.caracter,
    valorCancelado: Esquema.numero,
    valorIndenizado: Esquema.numero,
    motivo: Esquema.caracter,
  ]),
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteContratacoes = Dados.contratos.v1.contratacoes;
fonteResponsaveis = Dados.contratos.v1.contratacoes.responsaveis;
fonteAditivos = Dados.contratos.v1.contratacoes.aditivos;
fonteApostilamentos = Dados.contratos.v1.contratacoes.apostilamentos;
fonteRescisoes = Dados.contratos.v1.contratacoes.rescisoes;
fonteEntidades = Dados.contratos.v1.entidades;

pEntidade = parametros.pEntidade.selecionado?.valor
pDataInicial = parametros.pDataInicial?.valor?.format('yyyy-MM-dd')
pDataFinal = parametros.pDataFinal?.valor?.format('yyyy-MM-dd')
pResponsavel = parametros.pResponsavel.selecionados?.valor
pFornecedor = parametros.pFornecedor.selecionados?.valor?:nulo
pTipoObjeto = parametros.pTipoObjeto.selecionados?.valor?:nulo 
pSituacao =   parametros.pSituacao.selecionado?.valor?:nulo
dataAtual =   Datas.hoje().format("yyyy-MM-dd");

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

criterioContratacoes = "tipoInstrumento.exigeTermo = true"
criterioResponsavel = ''

if(pEntidade){
  if(criterioContratacoes.equals('')){
    criterioContratacoes = "entidade.id = $pEntidade"
  }else{
    criterioContratacoes += " and entidade.id = $pEntidade"
  }
}

if(pDataInicial){
  if(criterioContratacoes.equals('')){
    criterioContratacoes = " dataAssinatura >= $pDataInicial"
  }else{
    criterioContratacoes += " and dataAssinatura >= $pDataInicial"
  }
}

if(pDataFinal){
  if(criterioContratacoes.equals('')){
    criterioContratacoes = "(dataAssinatura <= $pDataFinal or (dataNovaVigenciaFinal is not null  and  dataNovaVigenciaFinal <= $pDataFinal) )"
  }else{
    criterioContratacoes += " and (dataAssinatura <= $pDataFinal or (dataNovaVigenciaFinal is not null  and  dataNovaVigenciaFinal <= $pDataFinal))"
  }
}

if(pFornecedor){
   if(criterioContratacoes.equals('')){
    criterioContratacoes =  "fornecedor.id in (${pFornecedor.join(', ')})"
   }else{
    criterioContratacoes += " and fornecedor.id in (${pFornecedor.join(', ')})"
   }
}

if(pTipoObjeto){
   if(criterioContratacoes.equals('')){
    criterioContratacoes =  "tipoObjeto.id in (${pTipoObjeto.join(', ')})"
   }else{
    criterioContratacoes += " and tipoObjeto.id in (${pTipoObjeto.join(', ')})"
   }
}

if(pSituacao){
  if(!criterioContratacoes.equals('')){
     criterioContratacoes += " and "
  }
  if(pSituacao.equals("VENCER")){
   criterioContratacoes += " situacao = 'EXECUCAO' and (dataFimVigencia  >= $dataAtual  or (dataNovaVigenciaFinal is not null  and  dataNovaVigenciaFinal >= $dataAtual))"
  }
  if(pSituacao.equals("VENCIDO")){
    criterioContratacoes += " (dataFimVigencia <= $dataAtual  or (dataNovaVigenciaFinal is not null  and  dataNovaVigenciaFinal <= $dataAtual))"    
  }  
  if(pSituacao.equals("CANCELADO")){
    criterioContratacoes += " situacao = 'CANCELADO' "    
  }  
  
}

camposContratacoes = "id, numeroProcesso, sequencial, anoProcesso, numeroTermo, ano, objetoContratacao, dataAssinatura, dataFimVigencia, valorOriginal, entidade(id, nome, cnpj, bairro, endereco, cep, numero, complemento, telefone, email, site, nomeEstado, nomeMunicipio), tipoInstrumento(exigeTermo), tipoObjeto(descricao), fornecedor(pessoa(nome))"

imprimir 'criterioContratacoes: ' + criterioContratacoes

dadosContratacoes = fonteContratacoes.busca(criterio: criterioContratacoes, campos: camposContratacoes)

mapResponsaveis = [:]
mapContratacoes = [:]
listContratacoesResponsaveis  = []

listIdsContratacoesGeral = dadosContratacoes.collect{it.id}


if (listIdsContratacoesGeral) { 
  
  listIdsContratacoesGeral.collate(100).each{ listItemIds ->
    if(pResponsavel){
      criterioResponsavel = "responsavel.id in (${pResponsavel.join(', ')}) and contratacao.id in (${listItemIds.join(', ')})"
    }else{
      criterioResponsavel = "contratacao.id in (${listItemIds.join(', ')})"
    }
    

    dadosResponsaveis = fonteResponsaveis.busca(criterio: criterioResponsavel, campos: "tipoResponsavelContrato(descricao), responsavel(id, pessoa(nome)), dataInicioResponsabilidade, dataFinalResponsabilidade, contratacao(id)").each{ itemResponsaveis -> 
      
      chave = itemResponsaveis.contratacao.id
      
      objDados = [
        id: itemResponsaveis.responsavel.id,
        nome: itemResponsaveis.responsavel.pessoa.nome,
        tipo: itemResponsaveis.tipoResponsavelContrato.descricao,
        dataInicio: itemResponsaveis.dataInicioResponsabilidade.ano != 1800 ? itemResponsaveis.dataInicioResponsabilidade.format("dd/MM/yyyy") : "",
        dataFim: itemResponsaveis.dataFinalResponsabilidade.ano != 1800 ? itemResponsaveis.dataFinalResponsabilidade.format("dd/MM/yyyy") : ""
      ]
      
      if(!mapResponsaveis[chave]){
        listContratacoesResponsaveis << chave
        mapResponsaveis[chave] = [objDados]
      }else{
        mapResponsaveis[chave] << objDados
      }
    }
  }  
}

if(pResponsavel){
  dadosContratacoes = dadosContratacoes.findAll{it.id in listContratacoesResponsaveis}
}

dadosContratacoes.each{ itemContratacoes ->
  
  chave = itemContratacoes.id
  
  mapContratacoes[chave] = [
    idContrato: itemContratacoes.id,
    sequencial: itemContratacoes.sequencial,
    fornecedor: itemContratacoes.fornecedor.pessoa.nome,
    numeroTermo: itemContratacoes.numeroTermo,
    ano: itemContratacoes.ano,
    dataAssinatura: itemContratacoes.dataAssinatura.ano != 1800 ? itemContratacoes.dataAssinatura.format("dd/MM/yyyy") : "",
    dataFimVigencia: itemContratacoes.dataFimVigencia.ano != 1800 ? itemContratacoes.dataFimVigencia.format("dd/MM/yyyy") : "",
    numeroProcesso: itemContratacoes.numeroProcesso,
    anoProcesso: itemContratacoes.anoProcesso,
    valorOriginal: itemContratacoes.valorOriginal,
    tipoObjeto: itemContratacoes.tipoObjeto.descricao,
    objetoContratacao: itemContratacoes.objetoContratacao,
    
    responsavel: mapResponsaveis[chave],
    listAditivos: [],
    listApostilamentos: [],
    listRescisoes: [],
    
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
}


mapContratacoes.keySet().collate(100).each{ idContratacoes ->
  
  dadosAditivos = fonteAditivos.busca(criterio: "contratacao.id in (${idContratacoes.join(', ')})", campos: "id, sequencial, objeto, dataAditivo, dataFinalNova, valorAditivo, contratacao(id, numeroTermo), tipoAditivo(descricao)").each{ itemAditivos ->
    
    chave = itemAditivos.contratacao.id
    
    mapContratacoes[chave]['listAditivos'] << [
      sequencial: itemAditivos.sequencial,
      data: itemAditivos.dataAditivo.ano != 1800 ? itemAditivos.dataAditivo.format("dd/MM/yyyy") : "",
      dataFinal: itemAditivos.dataFinalNova.ano != 1800 ? itemAditivos.dataFinalNova.format("dd/MM/yyyy") : "",
      valor: itemAditivos.valorAditivo,
      tipo: itemAditivos.tipoAditivo.descricao,
      objeto: itemAditivos.objeto
    ]
  }
  
  dadosApostilamentos = fonteApostilamentos.busca(criterio: "contratacao.id in (${idContratacoes.join(', ')})", campos: "id, sequencial, tipoAlteracaoApostilamento, descricao, dataApostilamento, novaDataFinal, contratacao(id, numeroTermo), tipoApostilamento(descricao)").each{ itemApostilamentos ->
    
    chave = itemApostilamentos.contratacao.id
    
    mapContratacoes[chave]['listApostilamentos'] << [
      sequencial: itemApostilamentos.sequencial,
      data: itemApostilamentos.dataApostilamento.ano != 1800 ? itemApostilamentos.dataApostilamento.format("dd/MM/yyyy") : "",
      dataFinal: itemApostilamentos.novaDataFinal.ano != 1800 ? itemApostilamentos.novaDataFinal.format("dd/MM/yyyy") : "",
      tipo: itemApostilamentos.tipoApostilamento.descricao,
      tipoAlteracao:getTipoAlteracaoApostilamento(itemApostilamentos.tipoAlteracaoApostilamento), 
      descricao: itemApostilamentos.descricao
    ]
  }
  
  dadosRescisoes = fonteRescisoes.busca(criterio: "contratacao.id in (${idContratacoes.join(', ')})", campos: "id, dataRescisao, valorCancelado, valorIndenizado, contratacao(id, numeroTermo), tipoRescisao(descricao), motivoRescisao(descricao)").each{ itemRescisoes ->
    
    chave = itemRescisoes.contratacao.id
    
    mapContratacoes[chave]['listRescisoes'] << [
      tipo: itemRescisoes.tipoRescisao.descricao,
      data: itemRescisoes.dataRescisao.ano != 1800 ? itemRescisoes.dataRescisao.format("dd/MM/yyyy") : "",
      valorCancelado: itemRescisoes.valorCancelado,
      valorIndenizado: itemRescisoes.valorIndenizado,
      motivo: itemRescisoes.motivoRescisao.descricao
    ]
  }
}

//FUNÇÕES AUXILIARES
def getTipoAlteracaoApostilamento(tipo){
  switch(tipo){
    case 'ACRESCIMO': tipoFormatado = 'Acréscimo';break;
    case 'DECRESCIMO': tipoFormatado = 'Decréscimo';break;
    case 'SEM_ALTERACAO': tipoFormatado = 'Sem alteração';break;
  }
  return tipoFormatado
}

mapContratacoes = mapContratacoes.sort{a, b -> a.value.get("sequencial") <=> b.value.get("sequencial")}

mapContratacoes.each{chave, valor ->
  //imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte