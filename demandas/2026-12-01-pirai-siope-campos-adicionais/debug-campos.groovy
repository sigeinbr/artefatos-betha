// Diagnóstico só leitura: quais chaves de campos adicionais SIOPE estão preenchidas no funcionário
chaves = ["codigo_do_local_do_exerci", "codigo_do_local_do_exerc", "cod_local_exercicio", "codigo_local_exercicio", "codigo_do_local_de_exercicio", "codigo_do_local_do_exercicio", "local_do_exercicio", "local_de_exercicio", "codigo_local_de_exercici", "codigo_local_do_exercici", "local_exercicio_siope", "codigo_do_local_exercici"]
campos = "id, funcionario(camposAdicionais(padrao(" + chaves.join(", ") + ")))"
lista = Dados.pessoal.v2.matriculas.busca(campos: campos, criterio: "situacao = 'TRABALHANDO'")
cont = [:]
amostra = [:]
total = 0
percorrer(lista) { m ->
  total++
  pad = m.funcionario?.camposAdicionais?.padrao
  percorrer(chaves) { k ->
    v = pad ? pad[k] : null
    se(v != null && v != [:] && v != '') {
      cont[k] = (cont[k] ?: 0) + 1
      se(!amostra[k]) { amostra[k] = "" + v }
    }
  }
}
suspender("debug: total=$total cont=$cont amostra=$amostra")
