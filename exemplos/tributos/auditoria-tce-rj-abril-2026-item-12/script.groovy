arq = Arquivo.novo("economicos.csv", "csv")
arq.escrever("inscricao;nome;tipo_pessoa;cpf_cnpj;ativ_economica;situacao;regime;data_atualizacao")
arq.novaLinha()

fonteEconomicos = Dados.tributos.v2.economicos;
dadosEconomicos = fonteEconomicos.busca()
percorrer (dadosEconomicos) { iE ->
  ativ_economica = ""
  fonteAtividades = Dados.tributos.v2.economico.atividades;
  dadosAtividades = fonteAtividades.busca(criterio: "principal = 'SIM'", parametros:["idEconomico":iE.id])
  percorrer (dadosAtividades) { iA ->
    ativ_economica = iA.atividade.descricao
  }
  
  arq.escrever("${iE.codigo};'${iE.contribuinte.nome}';'${iE.contribuinte.tipoPessoa.descricao}';'${iE.contribuinte.cpfCnpj}';'${ativ_economica}';'${iE.situacao.descricao}';'${iE.regimeCobrancaIss.valor}';'${iE.dtSituacao.formatar("dd/MM/yyyy")}'")
  arq.novaLinha()
}

Resultado.arquivo(arq)