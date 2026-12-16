// Depuração: o que o script enxerga para uma matrícula (só leitura, sem CPF)
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
dados = Dados.pessoal.v2.matriculas.busca(campos: "id, situacao, pessoa(id, endereco(id))", criterio: "id = 36244589")
msg = 'matricula nao encontrada'
percorrer (dados) { m ->
  p = m.pessoa
  lista = fontePessoaFisica.buscaEndereco(campos: "id", parametros: ["pessoaFisicaId": p.id])
  prim = fontePessoaFisica.buscaEndereco(campos: "id", parametros: ["pessoaFisicaId": p.id], primeiro: true)
  msg = "situacao=${m.situacao} pessoaId=${p.id} enderecoDaMatricula=${p.endereco?.id} lista=${lista} primeiro=${prim}"
}
suspender("debug: ${msg}")
