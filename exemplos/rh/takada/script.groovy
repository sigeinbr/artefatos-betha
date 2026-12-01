fonteConfiguracaoLicencaPremio = Dados.rh.v1.configuracaoLicencaPremio;
dadosConfiguracaoLicencaPremio = fonteConfiguracaoLicencaPremio.busca(campos: "id, descricao, suspensoes(tipoAfastamento(id)), cancelamentos(tipoAfastamento(id))")
listaID = []
listaSuspensao = []
percorrer (dadosConfiguracaoLicencaPremio) { itemConfiguracaoLicencaPremio ->
  listaID += itemConfiguracaoLicencaPremio.suspensoes.tipoAfastamento.id
  listaSuspensao += itemConfiguracaoLicencaPremio.suspensoes.tipoAfastamento.id
  listaID += itemConfiguracaoLicencaPremio.cancelamentos.tipoAfastamento.id
  imprimir "" + listaID
}
def a = b = c = d = e = f = 0

fonteAfastamentos = Dados.pessoal.v2.afastamentos;
filtroAfastamentos = "matricula.id = null and inicioAfastamento = null and fimAfastamento = null"
afastamentosInicio = []
afastamentosFim = []
afastamentosMotivos = []
retornoaveriguado = ''
dadosAfastamentos = fonteAfastamentos.busca(criterio: filtroAfastamentos,campos: "id, quantidadeDias, inicioAfastamento, observacao, fimAfastamento, tipoAfastamento(id, descricao, classificacao)",ordenacao: "inicioAfastamento asc")
percorrer (dadosAfastamentos) { itemAfastamentos ->
  se(itemAfastamentos.tipoAfastamento.descricao == 'FERIAS PREMIO'){
    retornoaveriguar = itemAfastamentos.fimAfastamento
    se(retornoaveriguar > '01/01/1800'){
      retornoaveriguado = retornoaveriguar +1.dias 	
    } senao {
      retornoaveriguado = ''
    }
    afastamentosInicio << itemAfastamentos.inicioAfastamento.formatar('dd/MM/yyyy')
    afastamentosFim << itemAfastamentos.fimAfastamento.formatar('dd/MM/yyyy')
    afastamentosMotivos << itemAfastamentos.observacao
  }
  se(itemAfastamentos.tipoAfastamento.id in listaID){
    se(itemAfastamentos.tipoAfastamento.id in listaSuspensao){
      a += itemAfastamentos.quantidadeDias
    }
    se(itemAfastamentos.tipoAfastamento.classificacao == 'FALTA'){
      b += itemAfastamentos.quantidadeDias
    }
    se(itemAfastamentos.tipoAfastamento.descricao == 'Licença sem Vencimentos'){
      c += itemAfastamentos.quantidadeDias
    }
    se(itemAfastamentos.tipoAfastamento.descricao == 'Licença p/ acomp. cônjuge s/ venc.'){
      d += itemAfastamentos.quantidadeDias
    }
    se(itemAfastamentos.tipoAfastamento.descricao == 'VACÂNCIA'){
      e += itemAfastamentos.quantidadeDias
    }
    se(itemAfastamentos.tipoAfastamento.descricao == 'Afastado sem frequência (lic sem remuneração)'){
      f += itemAfastamentos.quantidadeDias
    }
  }
}