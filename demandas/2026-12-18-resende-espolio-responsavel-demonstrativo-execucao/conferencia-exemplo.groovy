// [AGENTE] Conferência - espólio e responsável (volta 3, só leitura)
// Parte dos contribuintes espólio do Tributos que TÊM representante legal, acha as execuções
// deles na Procuradoria (pelo CPF/CNPJ) e um documento de petição para testar o relatório.
ajuizamentoSituacao = importar "ajuizamento_situacao"
fonteTrib = Dados.tributos.v2
fonteProc = Dados.procuradoria.v2

docs = []
fonteTrib.contribuintes.busca(criterio: "nome like '%ESPÓLIO%' or nome like '%ESPOLIO%'", campos: "id, cpfCnpj, pessoaFisica(representanteLegal(nome))").each { c ->
  se (c.cpfCnpj && c.pessoaFisica?.representanteLegal?.nome) { docs << c.cpfCnpj.toString() }
}
pessoasIds = []
se (docs) {
  fonteProc.pessoas.buscar(criterio: "cpfCnpj in (${docs.collect { "'" + it + "'" }.join(',')})", campos: "id").each { pessoasIds << it.id }
}
execs = []
se (pessoasIds) {
  fonteProc.execucoesFiscais.buscar(criterio: "idExecutado in (${pessoasIds.join(',')}) and situacao != 'CANCELADO'", campos: "id, codigoExecucao").each { execs << it.codigoExecucao }
}
confirmados = 0
exemplo = ''
execs.take(10).each { k ->
  aj = ajuizamentoSituacao.getAjuizamentoSituacao(k)
  r = nulo
  se (aj?.contribIdTrib) {
    fonteTrib.contribuintes.busca(criterio: "id = ${aj.contribIdTrib}", campos: "id, pessoaFisica(representanteLegal(nome))").each { r = it }
  }
  se (r?.pessoaFisica?.representanteLegal?.nome) {
    confirmados++
    se (!exemplo) { exemplo = "codigoExecucao=${k}" }
  }
}
docEx = ''
tipos = [:]
se (exemplo) {
  k = exemplo.replace('codigoExecucao=', '')
  fonteProc.documentosDividaScript.buscar(criterio: "codigoExecucaoFiscal = ${k}", campos: "idDocumento, tipoDocumento, anoDocumento, tipoPeticaoIntermediaria").each { d ->
    t = "${d.tipoDocumento}/${d.tipoPeticaoIntermediaria}"
    tipos[t] = (tipos[t] ?: 0) + 1
    se (d.tipoDocumento != 'C' && !docEx) { docEx = "idDocumento=${d.idDocumento} tipoDocumento=${d.tipoDocumento} anoDocumento=${d.anoDocumento} tipoPeticao=${d.tipoPeticaoIntermediaria}" }
  }
}
suspender "conferencia3: espolios_com_rep_cpf=${docs.size()} pessoas_proc=${pessoasIds.size()} execucoes=${execs.size()} confirmados_em_10=${confirmados} exemplo=[${exemplo}] documento=[${docEx}] tipos=${tipos}"
