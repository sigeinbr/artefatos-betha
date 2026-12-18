// [AGENTE] Conferência - espólio e responsável (só leitura)
// Volta 2: para uma amostra de execuções cujo executado (Procuradoria) tem "ESPÓLIO" no nome,
// refaz o mesmo caminho da fonte (ajuizamento_situacao -> contribCodigo -> contribuinte do Tributos)
// e conta quantos o Tributos reconhece como espólio e quantos têm representante legal.
ajuizamentoSituacao = importar "ajuizamento_situacao"
fonteTrib = Dados.tributos.v2
fonteProc = Dados.procuradoria.v2

pessoasEsp = fonteProc.pessoas.buscar(criterio: "nome like '%ESPÓLIO%' or nome like '%ESPOLIO%'", campos: "id")
idsPessoas = pessoasEsp.collect { it.id }.take(400)

amostra = 0
semCodigo = 0
naoAchouTrib = 0
tribComEspolioNoNome = 0
tribNomeDifSemEspolio = 0
comRep = 0
semRep = 0
exemploCom = ''
exemploSem = ''
execs = fonteProc.execucoesFiscais.buscar(criterio: "idExecutado in (${idsPessoas.join(',')}) and situacao != 'CANCELADO'", campos: "id, codigoExecucao, idPeticao, anoPeticao")
execs.take(30).each { e ->
  amostra++
  aj = ajuizamentoSituacao.getAjuizamentoSituacao(e.codigoExecucao)
  cod = aj?.contribIdTrib
  se (!cod) {
    semCodigo++
  } senao {
    c = nulo
    fonteTrib.contribuintes.busca(criterio: "id = ${cod}", campos: "id, nome, nomeSemEspolio").each { c = it }
    r = nulo
    fonteTrib.contribuintes.busca(criterio: "id = ${cod}", campos: "id, pessoaFisica(tipoRepresentanteLegal, representanteLegal(nome, cpfCnpj))").each { r = it }
    se (!c?.nome) {
      naoAchouTrib++
    } senao {
      n = (c.nome ?: '').toString().toUpperCase()
      se (n.contains('ESPÓLIO') || n.contains('ESPOLIO')) { tribComEspolioNoNome++ }
      se (c.nomeSemEspolio && c.nomeSemEspolio.toString() != c.nome.toString()) { tribNomeDifSemEspolio++ }
      se (r?.pessoaFisica?.representanteLegal?.nome) {
        comRep++
        se (!exemploCom) { exemploCom = "codigoExecucao=${e.codigoExecucao} idPeticao=${e.idPeticao} anoPeticao=${e.anoPeticao}" }
      } senao {
        semRep++
        se (!exemploSem) { exemploSem = "codigoExecucao=${e.codigoExecucao} idPeticao=${e.idPeticao} anoPeticao=${e.anoPeticao}" }
      }
    }
  }
}

suspender "conferencia2: amostra=${amostra} sem_contribIdTrib=${semCodigo} nao_achou_no_tributos=${naoAchouTrib} espolio_no_nome_tributos=${tribComEspolioNoNome} nome_dif_nomeSemEspolio=${tribNomeDifSemEspolio} com_representante=${comRep} sem_representante=${semRep} exemplo_com=[${exemploCom}] exemplo_sem=[${exemploSem}]"
// 2026-12-18
// 2026-12-18