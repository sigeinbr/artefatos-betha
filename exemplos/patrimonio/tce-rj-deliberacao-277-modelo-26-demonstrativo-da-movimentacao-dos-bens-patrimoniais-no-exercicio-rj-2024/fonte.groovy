// Criado por pedro.correa em 25/02/2025 com base no ticket 47800

esquema = [
  respPatriNome: Esquema.caracter,
  respPatriMatricula: Esquema.caracter,
  respContNome: Esquema.caracter,
  respContMatricula: Esquema.caracter,
  respContCRC: Esquema.caracter,
  dataLimite: Esquema.caracter,
  tipo: Esquema.caracter,
  valorInicial: Esquema.numero,
  valorAquisicoes: Esquema.numero,
  valorReavaliacoes: Esquema.numero,
  valorBaixas: Esquema.numero,
  valorDepreciacoes: Esquema.numero,
  linhas: Esquema.numero
];
fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros
dataLimite = parametros.dataLimite.valor?:Datas.hoje();
entidade = parametros.entidade.selecionado.valor;
responsavelPatrimonio = parametros.responsavelPatrimonio.selecionado.valor;
responsavelContabilidade = parametros.responsavelContabilidade.selecionado.valor;

//Variáveis
dataInicial = Datas.dataHora(dataLimite.ano,1,1,0,0);
dataFinal = Datas.dataHora(dataLimite.ano, dataLimite.mes, dataLimite.dia,23,59);
respPatriNome = "";
respPatriMatricula = "";
respNovoNome = "";
respNovoMatricula = "";
respContNome = "";
respContMatricula = "";
respContCRC = "";
valorBensImoveis = 0.0;
valorBensMoveis = 0.0;
mapRelatorio = [:]
linhas = 0;

//Busca dos responsáveis
fonteResponsaveis = Dados.patrimonio.v1.pessoas.responsaveis;
dadosResponsaveis = fonteResponsaveis.busca(criterio: "id in ($responsavelPatrimonio, $responsavelContabilidade)",
                                            campos: "id, matricula, complementoFuncao, pessoa(nome)");
percorrer (dadosResponsaveis) { resp ->
  se(""+resp.id==""+responsavelPatrimonio){
    respPatriNome = resp.pessoa.nome;
    respPatriMatricula = resp.matricula;
  }
  se(""+resp.id==""+responsavelContabilidade){
    respContNome = resp.pessoa.nome;
    respContMatricula = resp.matricula;
    respContCRC = resp.complementoFuncao;
  }
}

//buscando valores
fonteS = Dados.patrimonio.v1.balancete.sintetico;
camposS = "saldoAnterior, entradasPeriodo, saidasPeriodo, vlLiquido, origem, tipoBemDescricao, grupoBemDescricao"
parametrosS = [
  idEntidade:entidade,
  grupoBens:[],
  placas:[],
  nroOrganograma:"",
  dhInicio:dataInicial.formatar('yyyy-MM-dd HH:mm:00'),
  dhFinal:dataFinal.formatar('yyyy-MM-dd HH:mm:59'),
]
valoresAnterior = fonteS.busca(campos:camposS, parametros:parametrosS)
valoresAquisicao = fonteS.busca(campos:camposS, parametros:parametrosS, criterio:"origem in ('AQUISICAO','TRANSFERENCIA_ENTRADA')")
valoresReavaliacao = fonteS.busca(campos:camposS, parametros:parametrosS, criterio:"origem in ('REAVALIACAO','ESTORNO')")
valoresBaixa = fonteS.busca(campos:camposS, parametros:parametrosS, criterio:"origem in ('BAIXA','TRANSFERENCIA_SAIDA')")
valoresDepreciacao = fonteS.busca(campos:camposS, parametros:parametrosS, criterio:"origem in ('REAVALIACAO','DEPRECIACAO')")

lista = []

//BENS MÓVES
fonte.inserirLinha(
  respPatriNome: respPatriNome,
  respPatriMatricula: respPatriMatricula,
  respContNome: respContNome,
  respContMatricula: respContMatricula,
  respContCRC: respContCRC,
  dataLimite: dataLimite.formatar('dd/MM/yyyy'),
  tipo: 'Móveis',
  valorInicial: valoresAnterior.findAll{it.tipoBemDescricao == 'Móveis'}.unique{it.grupoBemDescricao}?.sum{it.saldoAnterior}?:0,
  valorAquisicoes: valoresAquisicao.findAll{it.tipoBemDescricao == 'Móveis'}.unique{it.grupoBemDescricao}?.sum{it.entradasPeriodo}?:0,
  valorReavaliacoes: valoresReavaliacao.findAll{it.tipoBemDescricao == 'Móveis'}.unique{it.grupoBemDescricao}?.sum{it.entradasPeriodo}?:0,
  valorBaixas: valoresBaixa.findAll{it.tipoBemDescricao == 'Móveis'}.unique{it.grupoBemDescricao}?.sum{it.saidasPeriodo}?:0,
  valorDepreciacoes: valoresDepreciacao.findAll{it.tipoBemDescricao == 'Móveis'}.unique{it.grupoBemDescricao}?.sum{it.saidasPeriodo}?:0,
  linhas: 1
)

//BENS IMÓVES
fonte.inserirLinha(
  respPatriNome: respPatriNome,
  respPatriMatricula: respPatriMatricula,
  respContNome: respContNome,
  respContMatricula: respContMatricula,
  respContCRC: respContCRC,
  dataLimite: dataLimite.formatar('dd/MM/yyyy'),
  tipo: 'Imóveis',
  valorInicial: valoresAnterior.findAll{it.tipoBemDescricao == 'Imóveis'}.unique{it.grupoBemDescricao}?.sum{it.saldoAnterior}?:0,
  valorAquisicoes: valoresAquisicao.findAll{it.tipoBemDescricao == 'Imóveis'}.unique{it.grupoBemDescricao}?.sum{it.entradasPeriodo}?:0,
    valorReavaliacoes: valoresReavaliacao.findAll{it.tipoBemDescricao == 'Imóveis'}.unique{it.grupoBemDescricao}?.sum{it.entradasPeriodo}?:0,
    valorBaixas: valoresBaixa.findAll{it.tipoBemDescricao == 'Imóveis'}.unique{it.grupoBemDescricao}?.sum{it.saidasPeriodo}?:0,
    valorDepreciacoes: valoresDepreciacao.findAll{it.tipoBemDescricao == 'Imóveis'}.unique{it.grupoBemDescricao}?.sum{it.saidasPeriodo}?:0,
  linhas: 2
)

retornar fonte