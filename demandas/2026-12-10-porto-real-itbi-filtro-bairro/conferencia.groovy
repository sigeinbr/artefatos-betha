// [AGENTE] Conferência - tributos  (reescrito a cada demanda; só leitura)
// Demanda 2026-12-10-porto-real-itbi-filtro-bairro
// Caminho inverso ao da fonte: parte dos itens de ITBI do ano, busca o bairro de cada imóvel
// e conta os ITBIs (código distinto) por bairro. Só leitura; resultado sai pelo suspender.
// Sem parâmetros (o script é reaproveitado entre demandas): ano e bairro fixos, iguais aos da execução do relatório.

ano = 2025
idBairroParam = null  // id do bairro testado no relatório; null = só o ranking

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

// 2. Bairro de cada imóvel, em lotes de 200 ids
idsImoveis = itbisPorImovel.keySet().toList()
bairroDoImovel = [:]
nomeBairro = [:]
idsImoveis.collate(200).each { loteIds ->
  lote = loteIds.join(',')
  Dados.tributos.v2.imoveis.busca(criterio: "id in (${lote})", campos: "id, bairro(id, nome)").each { im ->
    se (im.bairro?.id){
      bairroDoImovel[im.id.toString()] = im.bairro.id.toString()
      nomeBairro[im.bairro.id.toString()] = im.bairro.nome
    }
  }
}

// 3. ITBIs distintos por bairro
itbisPorBairro = [:]
itbisPorImovel.each { idIm, codigos ->
  idB = bairroDoImovel[idIm]
  se (idB){
    se (!itbisPorBairro[idB]){
      itbisPorBairro[idB] = [:]
    }
    codigos.each { cod -> itbisPorBairro[idB][cod] = true }
  }
}

ranking = itbisPorBairro.collect { k, v -> [id: k, nome: nomeBairro[k], qtd: v.size()] }.sort { -it.qtd }
texto = "CONFERENCIA ano=${ano} itbis=${itbisAno.size()} imoveis=${idsImoveis.size()} bairros=${ranking.size()}"

se (idBairroParam){
  qtdParam = itbisPorBairro[idBairroParam.toString()]?.size() ?: 0
  texto += " | bairroParam=${idBairroParam} itbisNoBairro=${qtdParam}"
}

texto += " | top: " + ranking.take(5).collect { "${it.id}:${it.nome}=${it.qtd}" }.join('; ')
suspender texto
// 2026-12-10