fonteCargo = Dados.pessoal.v2.cargo;
dadosCargo = fonteCargo.busca(campos: "id, descricao")

descricoesCargo = dadosCargo*.descricao

fonteMatriculas = Dados.pessoal.v2.matriculas;

filtroMatriculas = "tipo = 'APOSENTADO'"

imprimir "Criterio matriculas: " + filtroMatriculas

dadosMatriculas = fonteMatriculas.busca(criterio: filtroMatriculas, campos: "aposentado(camposAdicionais(padrao(cargo_origem))), id, tipo, dataInicioContrato, codigoMatricula(numero), pessoa(nome)")

percorrer (dadosMatriculas) { itemMatriculas ->
    cargoOrigem = itemMatriculas.aposentado?.camposAdicionais?.padrao?.cargo_origem

    se (cargoOrigem != nulo && cargoOrigem != '' && cargoOrigem != 'aposentado') {
        se (!descricoesCargo.contains(cargoOrigem)) {
            imprimir "Matricula: " + itemMatriculas.id + " | Tipo: " + itemMatriculas.tipo + " | Numero: " + itemMatriculas.codigoMatricula.numero + " | Nome: " + itemMatriculas.pessoa.nome + " | CargoOrigem: " + cargoOrigem
        }
    }
}