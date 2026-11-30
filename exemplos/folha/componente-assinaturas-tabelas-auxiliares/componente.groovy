getAssinaturas = {
  fonteTabelaAuxiliar = Dados.folha.v2.tabelaAuxiliar;
  filtroTabelaAuxiliar = "identificador = 'assinaturas'"
  dadosTabelaAuxiliar = fonteTabelaAuxiliar.busca(criterio: filtroTabelaAuxiliar,campos: "descricao, id, registros(identificador, valores(campo(id, identificador, descricao, tipo, exibir, tamanho), id, valor))")
  
  listaAssinaturas = []
  percorrer (dadosTabelaAuxiliar) { t ->
    percorrer(t.registros){ r ->
      nomeFuncionario = ""
      funcao = ""
      percorrer(r.valores){ v ->
        imprimir "V: $v"
        se(v.campo.descricao.toString().minusculo == "nome funcionario"){
          nomeFuncionario = v.valor
        }
        se(v.campo.descricao.toString().minusculo == "função"){
          funcao = v.valor
        }
      }
      se(nomeFuncionario != "" && funcao != ""){
        listaAssinaturas << [
          nomeFuncionario: nomeFuncionario,
          funcao: funcao,
          ordem: r.identificador
        ]
      }
    }
  }
  listaAssinaturas = listaAssinaturas.sort{a,b -> a.ordem <=> b.ordem}
  imprimir "lista ordenada: $listaAssinaturas"
  return listaAssinaturas
}


Scripts.exportar(
  getAssinaturas:getAssinaturas
)