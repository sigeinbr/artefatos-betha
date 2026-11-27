esquema = [
  nomeEntidade: Esquema.caracter,
  totalProcessos: Esquema.caracter,
  listaResumo: Esquema.lista(
    Esquema.objeto([
      nomeEntidade: Esquema.caracter,
      modalidade: Esquema.caracter,
      modalidadeDesc: Esquema.caracter,
      tipo: Esquema.caracter,
      //detalhamento do Processo
      numProcesso: Esquema.caracter,
      anoProcesso: Esquema.caracter,
      numLicitacao: Esquema.caracter,
      anoLicitacao: Esquema.caracter,
      dataAbertura: Esquema.data,
      valorEstimado: Esquema.numero,
      objeto: Esquema.caracter,
    ])
  )
  
]

fonte = Dados.dinamico.v2.novo(esquema);


p_entidade = parametros.p_entidade?.selecionado?.valor?:null;
p_dataInicio = parametros.p_dataInicio.valor.formatar("yyyy-MM-dd");
p_dataFim = parametros.p_dataFim.valor.formatar("yyyy-MM-dd");
String p_modalidade = parametros.p_modalidade?.selecionado?.valor?:null;

fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;

filtro = "formaContratacao.dataAberturaEnvelope >= '$p_dataInicio 00:00:00' and formaContratacao.dataAberturaEnvelope <= '$p_dataFim 23:59:59' and situacao != 'SUSPENSO'";

se(p_modalidade){
  filtro += " and formaContratacao.modalidade.descricao = '$p_modalidade' "
}

imprimir "filtro ->>"+filtro

se (p_entidade!=null){filtro += "and entidade.id = $p_entidade"}

dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtro,campos: "dataProcesso,id,numeroProcesso, numeroProtocolo, anoProtocolo, valorTotalItens, objeto, entidade(nome), formaContratacao(tipoContratacao ,modalidade(descricao,modalidadeLegal), numeroSequencial, anoSequencial, dataAberturaEnvelope),formaContratacao.processoAdministrativo.formaContratacao.modalidade.sigla ")

listaProcesso = []
percorrer (dadosProcessosAdministrativos) { itemLicita ->
  imprimir itemLicita
  dataAbertura = itemLicita.formaContratacao.dataAberturaEnvelope
  //se(itemLicita.formaContratacao.tipoContratacao in ["LICITACAO","CHAMADA_PUBLICA_CREDENCIAMENTO"] && itemLicita.formaContratacao.modalidade.modalidadeLegal != "DISPENSA_LICITACAO" && itemLicita.formaContratacao.modalidade.modalidadeLegal != "INEXIGIBILIDADE"){
  se(itemLicita.formaContratacao.tipoContratacao in ["LICITACAO","CHAMADA_PUBLICA_CREDENCIAMENTO"] && itemLicita.formaContratacao.modalidade.modalidadeLegal != "INEXIGIBILIDADE"){
    listaProcesso << [
      nomeEntidade: itemLicita.entidade.nome,
      modalidade: itemLicita.formaContratacao.modalidade.modalidadeLegal,
      modalidadeDesc: itemLicita.formaContratacao.modalidade.descricao,
      tipo: itemLicita.formaContratacao.tipoContratacao,
      numProcesso: itemLicita.numeroProcesso,
      anoProcesso: itemLicita.dataProcesso.ano,
      numLicitacao: itemLicita.formaContratacao.numeroSequencial,
      anoLicitacao: itemLicita.formaContratacao.anoSequencial,
      dataAbertura: dataAbertura,
      valorEstimado: itemLicita.valorTotalItens,
      objeto: itemLicita.objeto
    ]
  }
 imprimir listaProcesso
  
}

fonte.inserirLinha(
 // nomeEntidade: listaProcesso[0].nomeEntidade,
  totalProcessos: listaProcesso.size(),
  listaResumo: listaProcesso
  )

retornar fonte;