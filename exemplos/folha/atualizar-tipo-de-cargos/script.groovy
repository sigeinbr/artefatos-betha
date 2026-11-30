token = Variavel.TOKEN_FOLHA

fonteCargo = Dados.pessoal.v2.cargo;

dadosCargo = fonteCargo.buscaTodos(campos: "id, descricao, acumuloCargos")


cargosProfessor = dadosCargo.findAll{s -> s.descricao.minusculo.expressao(~/professor/).encontrouPadrao()}
percorrer (cargosProfessor) { c ->
  imprimir c
}