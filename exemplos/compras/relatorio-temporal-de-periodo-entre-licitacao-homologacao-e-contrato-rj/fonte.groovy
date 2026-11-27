//CRIADO POR pedro.correa EM 03/11/2025 com base no ticket 58876

esquema = [
  processo: Esquema.caracter,
  objeto: Esquema.caracter,
  empresaContratada: Esquema.caracter,
  dataLicitacao: Esquema.caracter,
  dataHomologacao: Esquema.caracter,
  dataContrato: Esquema.caracter
]

fonteTemporal = Dados.dinamico.v2.novo(esquema)

p_exercicio = parametros.p_exercicio.selecionado.valor
p_entidade = parametros.p_entidade.selecionado.valor
p_somenteHomologado = parametros.p_somenteHomologado.selecionado.valor

criterioPA = ""

se(p_somenteHomologado == 'S'){
  criterioPA = "situacao = 'HOMOLOGADO' and "
}

fontePA = Dados.compras.v1.processosAdministrativos;
camposPA = "id, dataProcesso, formaContratacao(dataAberturaEnvelope, tipoContratacao), numeroProcesso, parametroExercicio.exercicio, objeto"
criterioPA += "parametroExercicio.exercicio = $p_exercicio and entidade.id = $p_entidade"
dadosPA = fontePA.busca(campos:camposPA, criterio:criterioPA)

percorrer (dadosPA) { ipa ->
  imprimir "$ipa.numeroProcesso/${ipa.parametroExercicio.exercicio} => '$ipa.formaContratacao.tipoContratacao' - ${ipa.formaContratacao.tipoContratacao.getClass()}"
  
  //buscando data da homologação
  fonteAF = Dados.compras.v1.processosAdministrativos.atosFinais;
  criterioAF = "tipoAto in ('HOMOLOGACAO_E_ADJUDICACAO','HOMOLOGACAO_RATIFICACAO') and processoAdministrativo.id = $ipa.id";
  dadosAF = fonteAF.busca(campos: "dhAto", criterio:criterioAF, primeiro:true)
  
  //buscando data da contratação mais antiga
  fonteC = Dados.contratos.v1.contratacoes;
  camposC = "sequencial, dataAssinatura, fornecedor.pessoa.nome "
  criterioC = "processoAdministrativo.id = $ipa.id"
  dadosC = fonteC.busca(campos:camposC, criterio:criterioC, ordenacao:"dataAssinatura").collect{it}
  
  dataLicitacao = ipa.formaContratacao.tipoContratacao == "" ? "-" : ipa.formaContratacao.dataAberturaEnvelope?.formatar('dd/MM/yyyy');
  dataHomologacao = dadosAF?.dhAto?.formatar('dd/MM/yyyy')?:"-";
  dataContrato = dadosC[0]?.dataAssinatura?.formatar('dd/MM/yyyy')?:"-";
  
  fonteTemporal.inserirLinha(
    processo: "$ipa.numeroProcesso/${ipa.parametroExercicio.exercicio}",
    objeto: ipa.objeto,
    empresaContratada: dadosC[0]?.fornecedor?.pessoa?.nome?:"",
    dataLicitacao: dataLicitacao == "01/01/1800" ? ipa.dataProcesso.formatar('dd/MM/yyyy') : dataLicitacao,
    dataHomologacao: dataHomologacao == "01/01/1800" ? "-" : dataHomologacao,
    dataContrato: dataContrato == "01/01/1800" ? "-" : dataContrato
  )
}

retornar fonteTemporal