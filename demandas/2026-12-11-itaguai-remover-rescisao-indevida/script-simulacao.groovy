// SIMULACAO (nao exclui nada) - Remove a rescisao pendurada em matricula que ja esta TRABALHANDO (ex.: reintegracao que deixou data de saida / folha de rescisao).
// So busca (GET). Nao exclui nada; mostra o que o script real excluiria.
// Ticket de origem: Movidesk 71228 (Betha CI-99860)
numeros = (parametros.p_matriculas.selecionados.valor ?: []).collect { it.toString() }.join(',').split(/[,; ]+/).findAll { it != null && it.trim() != '' }

arquivo = Arquivo.novo("retorno_rescisao.csv", 'csv', [delimitador: ';'])
arquivo.escrever('Matricula')
arquivo.escrever('Id matricula')
arquivo.escrever('Situacao')
arquivo.escrever('Id rescisao')
arquivo.escrever('Data rescisao')
arquivo.escrever('Afastamentos de demissao')
arquivo.escrever('Resultado')
arquivo.escrever('Mensagem')

registrar = { numero, id, situacao, rescisaoId, rescisaoData, afast, resultado, mensagem ->
  arquivo.novaLinha()
  arquivo.escrever("$numero")
  arquivo.escrever("${id ?: ''}")
  arquivo.escrever("${situacao ?: ''}")
  arquivo.escrever("${rescisaoId ?: ''}")
  arquivo.escrever("${rescisaoData ?: ''}")
  arquivo.escrever("${afast ?: ''}")
  arquivo.escrever("$resultado")
  arquivo.escrever("${(mensagem ?: '').toString().replace(';', ',').replace('\n', ' ')}")
}

percorrer(numeros) { numero ->
  matriculas = Dados.pessoal.v2.matriculas.busca(
    campos: "id, situacao, codigoMatricula(numero, contrato), rescisao(id, data)",
    criterio: "codigoMatricula.numero = '${numero.trim()}'"
  ) ?: []
  imprimir "matricula $numero: ${matriculas.size()} registro(s)"

  se (matriculas.size() == 0) {
    registrar(numero, '', '', '', '', '', 'NAO_ENCONTRADA', 'Nenhuma matricula com este numero')
    continuar()
  }

  percorrer(matriculas) { m ->
    rescisaoId = m.rescisao?.id
    rescisaoData = m.rescisao?.data ? m.rescisao.data.formatar('dd/MM/yyyy') : ''

    afastamentos = Dados.pessoal.v2.afastamentos.busca(
      campos: "id, inicioAfastamento, fimAfastamento, decorrente, tipoAfastamento(descricao, classificacao)",
      criterio: "matricula.id = ${m.id}"
    ) ?: []
    demissao = afastamentos.findAll { a -> a.decorrente?.toString() == 'DEMITIDO' || a.tipoAfastamento?.classificacao?.toString() == 'DEMITIDO' }
    textoAfast = demissao.collect { a -> "${a.id}: ${a.inicioAfastamento} a ${a.fimAfastamento ?: 'aberto'}" }.join(' | ')

    se (rescisaoId == nulo) {
      registrar(numero, m.id, m.situacao, '', '', textoAfast, 'SEM_RESCISAO', 'Matricula nao tem rescisao para excluir')
      continuar()
    }
    se (m.situacao.toString() != 'TRABALHANDO') {
      registrar(numero, m.id, m.situacao, rescisaoId, rescisaoData, textoAfast, 'NAO_EXCLUIDA', "Situacao ${m.situacao}: ajuste a situacao para TRABALHANDO antes (rescisao pode ser legitima)")
      continuar()
    }
    folhaRescisao = Dados.folha.v1.remuneracoes.busca(
      campos: "id",
      criterio: "matricula.id = ${m.id} and tipoProcessamento = 'RESCISAO' and subTipoProcessamento = 'INTEGRAL'"
    ) ?: []
    se (folhaRescisao.size() > 0) {
      registrar(numero, m.id, m.situacao, rescisaoId, rescisaoData, textoAfast, 'NAO_EXCLUIDA', "Nao pode excluir a rescisao enquanto houver folha de rescisao calculada (${folhaRescisao.size()} registro(s))")
      continuar()
    }
    se (demissao.size() > 0) {
      imprimir "ATENCAO matricula $numero: ha afastamento de demissao ($textoAfast). Confira se tem a mesma data da rescisao ($rescisaoData)"
    }

    imprimir "EXCLUIRIA rescisao $rescisaoId da matricula $numero"
    registrar(numero, m.id, m.situacao, rescisaoId, rescisaoData, textoAfast, 'SIMULACAO', 'Seria excluida')
  }
}

Resultado.arquivo(arquivo)
