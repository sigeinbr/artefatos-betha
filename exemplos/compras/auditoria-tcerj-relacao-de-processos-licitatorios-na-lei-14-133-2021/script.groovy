
p_entidade = parametros.entidade.selecionado.valor;

arquivo = Arquivo.novo('AUDITORIA_TCE_LEI-14133-2021.csv', 'csv', [ encoding: 'iso-8859-1', delimitador: ';' ]);

arquivo.escrever("N° Proc. Adm")
arquivo.escrever("Data de Abertura")
arquivo.escrever("N° Licitação/ano")
arquivo.escrever("Modalidade")
arquivo.escrever("Objeto da Licitação")
arquivo.escrever("Situação")
arquivo.escrever("Valor")
arquivo.escrever("N° Contrato")
arquivo.novaLinha()

dadosProcessosAdministrativos = Dados.compras.v1.processosAdministrativos.busca(criterio:"entidade.id = $p_entidade and fundamentacaoLegal.lei = 14133 and situacao in ('EM_EDICAO','AG_PARECER_CONTABIL','AG_AUTORIZACAO','AG_FORMALIZACAO','AG_PARECER_JURIDICO_INICIAL','NAO_AUTORIZADO','AG_PUBLICACAO_EDITAL','AG_JULGAMENTO','AG_PARECER_JURIDICO_FINAL','AG_ADJUDICACAO','AG_HOMOLOGACAO','HOMOLOGADO','RATIFICADO')",campos: "id,entidade(id, nome), numeroProcesso, anoProtocolo, dataProcesso, objeto, valorTotalItens, formaContratacao(numeroSequencial, anoSequencial, modalidade(modalidadeLegal), processoAdministrativo(numeroProcesso, numeroProtocolo)),situacao")

percorrer (dadosProcessosAdministrativos) { itemProcessosAdministrativos ->
  
  itemContratacoes = Dados.contratos.v1.contratacoes.busca(criterio: "processoAdministrativo.idProcessoAdministrativo = $itemProcessosAdministrativos.id",campos: "processoAdministrativo(numeroProcesso), sequencial, ano",primeiro:true)
  
  ano = itemProcessosAdministrativos.dataProcesso.format("yyyy")
  objeto = "$itemProcessosAdministrativos.objeto"
  arquivo.escrever("$itemProcessosAdministrativos.numeroProcesso / $ano")
  arquivo.escrever(itemProcessosAdministrativos.dataProcesso.format("dd-MM-yyyy"))
  arquivo.escrever("$itemProcessosAdministrativos.formaContratacao.numeroSequencial / $itemProcessosAdministrativos.formaContratacao.anoSequencial")
  arquivo.escrever(itemProcessosAdministrativos.formaContratacao.modalidade.modalidadeLegal)
  arquivo.escrever(objeto.replace('–','-').replace(';',''))
  arquivo.escrever(itemProcessosAdministrativos.situacao)
  arquivo.escrever(itemProcessosAdministrativos.valorTotalItens+0.00)
  arquivo.escrever("$itemContratacoes.numeroTermo / $itemContratacoes.ano")
  arquivo.novaLinha()
  imprimir itemProcessosAdministrativos
}

Resultado.arquivo(arquivo);
