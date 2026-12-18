// [AGENTE] Conferência - tributos  (reescrito a cada demanda; só leitura)
// Demanda 2026-12-18-porto-real-itbi-rj-filtro-logradouro
// Caminho inverso ao da fonte: parte dos itens de ITBI do ano, busca o logradouro de cada imóvel
// e conta os ITBIs (código distinto) por logradouro. Só leitura; resultado sai pelo suspender.
// Sem parâmetros (o script é reaproveitado entre demandas): ano e logradouro fixos, iguais aos da execução do relatório.

ano = 2025
idLogradouroParam = null  // id do logradouro testado no relatório; null = só o ranking

// 1. Itens de ITBI do ano: código do ITBI por imóvel
itbisAno = [:]
itbisPorImovel = [:]
Dados.tributos.v2.transferenciasImoveis.itens.busca(criterio: "transferenciaImovel.anoCadastro = ${ano}", campos: "imovel(id), transferenciaImovel(codigo)").each { itItem ->
  codigoItbi = itItem.transferenciaImovel.codigo.toString()
  itbisAno[codigoItbi] = true
  idImovel = itItem.imovel?.id
  se (idImovel && idImovel.toString() != "0"){
    chave = idImovel.toString()
    se (!itbisPorImovel[chave]){
      itbisPorImovel[chave] = []
    }
    itbisPorImovel[chave] << codigoItbi
  }
}

// 2. Logradouro de cada imóvel, em lotes de 200 ids
idsImoveis = itbisPorImovel.keySet().toList()
logradouroDoImovel = [:]
nomeLogradouro = [:]
idsImoveis.collate(200).each { loteIds ->
  lote = loteIds.join(',')
  Dados.tributos.v2.imoveis.busca(criterio: "id in (${lote})", campos: "id, logradouro(id, codigo, nome)").each { im ->
    se (im.logradouro?.id){
      logradouroDoImovel[im.id.toString()] = im.logradouro.id.toString()
      nomeLogradouro[im.logradouro.id.toString()] = "${im.logradouro.codigo} ${im.logradouro.nome}"
    }
  }
}

// 3. ITBIs distintos por logradouro
itbisPorLogradouro = [:]
itbisPorImovel.each { idIm, codigos ->
  idL = logradouroDoImovel[idIm]
  se (idL){
    se (!itbisPorLogradouro[idL]){
      itbisPorLogradouro[idL] = [:]
    }
    codigos.each { cod -> itbisPorLogradouro[idL][cod] = true }
  }
}

ranking = itbisPorLogradouro.collect { k, v -> [id: k, nome: nomeLogradouro[k], qtd: v.size()] }.sort { -it.qtd }
texto = "CONFERENCIA ano=${ano} itbis=${itbisAno.size()} imoveis=${idsImoveis.size()} comLogradouro=${logradouroDoImovel.size()} logradouros=${ranking.size()}"

se (idLogradouroParam){
  qtdParam = itbisPorLogradouro[idLogradouroParam.toString()]?.size() ?: 0
  texto += " | logradouroParam=${idLogradouroParam} itbisNoLogradouro=${qtdParam}"
}

texto += " | top: " + ranking.take(6).collect { "${it.id}:${it.nome}=${it.qtd}" }.join('; ')
suspender texto
// 2026-12-18
