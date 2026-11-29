esquema = [
  nomeEntidade: Esquema.caracter,
  encerradoAte: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

//parametros
p_competencia = parametros.p_competencia.valor.toString()
inicioCompetencia = Datas.data(Numeros.numero(p_competencia.esquerda(4)), Numeros.numero(p_competencia.direita(2)), 1)
fimCompetencia = inicioCompetencia + 1.mes - 1.dia

fonteEnt = Dados.contabilidade.v1.entidades;
dadosEnt = fonteEnt.busca(campos:"id, nome")

percorrer (dadosEnt) { ie ->
  fonteEP = Dados.contabilidade.v1.encerramentoPeriodo
  dadosEP = fonteEP.busca(campos: "data", criterio:"entidade.id = $ie.id and exercicio.ano = ${fimCompetencia.ano} and data >= ${fimCompetencia.formatar('yyyy-MM-dd')}")
  
  percorrer(dadosEP){ iep ->
    fonte.inserirLinha(
      nomeEntidade: ie.nome,
      encerradoAte: iep.data.formatar("dd/MM/yyyy")
    )
  }
}

retornar fonte