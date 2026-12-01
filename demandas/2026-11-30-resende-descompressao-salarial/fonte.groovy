// Descompressão salarial: proventos das folhas mensais integrais do período, por servidor x competência x evento
// (o relatório cruza: servidor e competência nas linhas, eventos nas colunas)
// p_eventos vazio = uma coluna por evento; com eventos = esses detalhados e o resto em "DEMAIS EVENTOS"
esquema = [
  ordem: Esquema.caracter,
  matricula: Esquema.caracter,
  competencia: Esquema.caracter,
  nome: Esquema.caracter,
  dataAdmissao: Esquema.data,
  cargo: Esquema.caracter,
  nivel: Esquema.caracter,
  letra: Esquema.caracter,
  referencia: Esquema.caracter,
  codigoEvento: Esquema.inteiro,
  evento: Esquema.caracter,
  valor: Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema)

CHAVE_DEMAIS = '99999 - DEMAIS EVENTOS'

p_ini = parametros.p_competenciaInicial.valor
p_fim = parametros.p_competenciaFinal.valor
se (!p_ini || !p_fim) { suspender('Informe a competência inicial e a final') }
compIni = p_ini.toString().take(7)
compFim = p_fim.toString().take(7)
se (compIni > compFim) { suspender('A competência inicial deve ser menor ou igual à final') }

eventosDetalhar = [:]
(parametros.p_eventos?.selecionados ?: []).each { sel ->
  eventosDetalhar[sel.valor.toString().trim()] = 1
}
agrupar = eventosDetalhar.size() > 0

fonteRemuneracoes = Dados.folha.v2.remuneracoes

camposFolha = "id, competencia, matricula(id, tipo, dataInicioContrato, codigoMatricula(numero, contrato), pessoa(nome), " +
  "funcionario(cargo(descricao), nivelSalarial(descricao), classeReferencia(classe, referencia)), " +
  "estagiario(cargo(descricao), nivelSalarial(descricao), classeReferencia(classe, referencia)), " +
  "aposentado(nivelSalarial(descricao), classeReferencia(classe, referencia)), " +
  "pensionista(nivelSalarial(descricao), classeReferencia(classe, referencia)))"

// 1) Folhas do período: uma linha do relatório por folha (servidor x competência), com os dados da matrícula daquela folha
folhas = fonteRemuneracoes.busca(
  criterio: "competencia >= '${compIni}' and competencia <= '${compFim}' and tipoProcessamento = 'MENSAL' and subTipoProcessamento = 'INTEGRAL'",
  campos: camposFolha
)
infoFolha = [:]
percorrer (folhas) { fo ->
  mat = fo.matricula
  sub = mat?.funcionario
  se (mat?.tipo == 'ESTAGIARIO') { sub = mat?.estagiario }
  se (mat?.tipo == 'APOSENTADO') { sub = mat?.aposentado }
  se (mat?.tipo == 'PENSIONISTA') { sub = mat?.pensionista }
  numMat = (mat?.codigoMatricula?.numero ?: '').toString()
  contrato = mat?.codigoMatricula?.contrato ?: 1
  textoMat = numMat
  se (contrato != 1) { textoMat = numMat + '-' + contrato }
  comp = fo.competencia.toString().take(7)
  // ordem = chave única da linha (ordenação + colunas fixas separadas por |), para o crosstab não mesclar células
  textoComp = comp.drop(5) + '/' + comp.take(4)
  nome = (mat?.pessoa?.nome ?: '').replace('|', '/')
  admissao = mat?.dataInicioContrato ? mat.dataInicioContrato.format('dd/MM/yyyy') : ''
  cargo = (mat?.funcionario?.cargo?.descricao ?: (mat?.estagiario?.cargo?.descricao ?: '')).replace('|', '/')
  nivel = (sub?.nivelSalarial?.descricao ?: '').replace('|', '/')
  letra = sub?.classeReferencia?.classe ?: ''
  referencia = sub?.classeReferencia?.referencia ?: ''
  chaveOrdem = numMat.padLeft(10, '0') + '-' + contrato.toString().padLeft(3, '0') + '-' + comp + '-' + fo.id
  infoFolha[fo.id] = [
    ordem: [chaveOrdem, textoMat, textoComp, nome, admissao, cargo, nivel, letra, referencia].join('|'),
    matricula: textoMat,
    competencia: textoComp,
    nome: nome,
    dataAdmissao: mat?.dataInicioContrato,
    cargo: cargo,
    nivel: nivel,
    letra: letra,
    referencia: referencia
  ]
}

// 2) Soma por folha x coluna (evento ou DEMAIS EVENTOS); no máximo 100 folhas por chamada
somas = [:]
codigoColuna = [:]
infoFolha.keySet().toList().collate(100).each { lote ->
  eventos = fonteRemuneracoes.buscaEventosDeFolhas(
    campos: "folhaId, codigoEvento, descricaoEvento, tipo, valorCalculado, replicado",
    parametros: [folhasIds: lote.join(',')]
  )
  percorrer (eventos) { ev ->
    se (ev.tipo == 'VENCIMENTO' && !ev.replicado && infoFolha[ev.folhaId]) {
      chave = ev.codigoEvento.toString().padLeft(5, '0') + ' - ' + (ev.descricaoEvento ?: '')
      codigo = ev.codigoEvento
      se (agrupar && !eventosDetalhar[ev.codigoEvento.toString()]) {
        chave = CHAVE_DEMAIS
        codigo = 99999
      }
      codigoColuna[chave] = codigo
      se (!somas[ev.folhaId]) { somas[ev.folhaId] = [:] }
      somas[ev.folhaId][chave] = (somas[ev.folhaId][chave] ?: 0) + (ev.valorCalculado ?: 0)
    }
  }
}

somas.each { idFolha, colunas ->
  inf = infoFolha[idFolha]
  colunas.each { chave, valor ->
    fonte.inserirLinha(
      ordem: inf.ordem,
      matricula: inf.matricula,
      competencia: inf.competencia,
      nome: inf.nome,
      dataAdmissao: inf.dataAdmissao,
      cargo: inf.cargo,
      nivel: inf.nivel,
      letra: inf.letra,
      referencia: inf.referencia,
      codigoEvento: codigoColuna[chave],
      evento: chave,
      valor: valor
    )
  }
}

retornar fonte

// 2026-12-01