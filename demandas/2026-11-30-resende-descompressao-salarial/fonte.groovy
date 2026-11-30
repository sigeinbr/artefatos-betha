// Descompressão salarial: proventos da folha mensal integral, uma linha por servidor x evento
// (o relatório cruza: servidores nas linhas, eventos nas colunas)
esquema = [
  ordem: Esquema.caracter,
  matricula: Esquema.caracter,
  nome: Esquema.caracter,
  dataAdmissao: Esquema.data,
  cargo: Esquema.caracter,
  nivel: Esquema.caracter,
  letra: Esquema.caracter,
  referencia: Esquema.caracter,
  codigoEvento: Esquema.inteiro,
  evento: Esquema.caracter,
  valor: Esquema.numero,
  totalBruto: Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema)

p_competencia = parametros.p_competencia.valor
se (!p_competencia) { suspender('Informe a competência') }
competencia = p_competencia.toString().take(7)

fonteRemuneracoes = Dados.folha.v2.remuneracoes

camposFolha = "id, totalBruto, matricula(id, tipo, dataInicioContrato, codigoMatricula(numero, contrato), pessoa(nome), " +
  "funcionario(cargo(descricao), nivelSalarial(descricao), classeReferencia(classe, referencia)), " +
  "estagiario(cargo(descricao), nivelSalarial(descricao), classeReferencia(classe, referencia)), " +
  "aposentado(nivelSalarial(descricao), classeReferencia(classe, referencia)), " +
  "pensionista(nivelSalarial(descricao), classeReferencia(classe, referencia)))"

folhas = fonteRemuneracoes.busca(
  criterio: "competencia = '${competencia}' and tipoProcessamento = 'MENSAL' and subTipoProcessamento = 'INTEGRAL'",
  campos: camposFolha
)

infoFolha = [:]
percorrer (folhas) { fo ->
  mat = fo.matricula
  sub = mat?.funcionario
  se (mat?.tipo == 'ESTAGIARIO') { sub = mat?.estagiario }
  se (mat?.tipo == 'APOSENTADO') { sub = mat?.aposentado }
  se (mat?.tipo == 'PENSIONISTA') { sub = mat?.pensionista }
  cargo = mat?.funcionario?.cargo?.descricao ?: (mat?.estagiario?.cargo?.descricao ?: '')
  numMat = (mat?.codigoMatricula?.numero ?: '').toString()
  contrato = mat?.codigoMatricula?.contrato ?: 1
  textoMat = numMat
  se (contrato != 1) { textoMat = numMat + '-' + contrato }
  infoFolha[fo.id] = [
    ordem: numMat.padLeft(10, '0') + '-' + contrato.toString().padLeft(3, '0'),
    matricula: textoMat,
    nome: mat?.pessoa?.nome ?: '',
    dataAdmissao: mat?.dataInicioContrato,
    cargo: cargo,
    nivel: sub?.nivelSalarial?.descricao ?: '',
    letra: sub?.classeReferencia?.classe ?: '',
    referencia: sub?.classeReferencia?.referencia ?: '',
    totalBruto: fo.totalBruto ?: 0
  ]
}

// Eventos em lotes de 100 folhas
infoFolha.keySet().toList().collate(100).each { lote ->
  eventos = fonteRemuneracoes.buscaEventosDeFolhas(
    campos: "folhaId, codigoEvento, descricaoEvento, tipo, valorCalculado, replicado",
    parametros: [folhasIds: lote.join(',')]
  )
  percorrer (eventos) { ev ->
    se (ev.tipo == 'VENCIMENTO' && !ev.replicado) {
      inf = infoFolha[ev.folhaId]
      se (inf) {
        fonte.inserirLinha(
          ordem: inf.ordem,
          matricula: inf.matricula,
          nome: inf.nome,
          dataAdmissao: inf.dataAdmissao,
          cargo: inf.cargo,
          nivel: inf.nivel,
          letra: inf.letra,
          referencia: inf.referencia,
          codigoEvento: ev.codigoEvento,
          evento: ev.codigoEvento.toString().padLeft(5, '0') + ' - ' + (ev.descricaoEvento ?: ''),
          valor: ev.valorCalculado ?: 0,
          totalBruto: inf.totalBruto
        )
      }
    }
  }
}

retornar fonte
// 2026-11-30
